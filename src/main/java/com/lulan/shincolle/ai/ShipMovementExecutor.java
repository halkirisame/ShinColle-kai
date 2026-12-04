package com.lulan.shincolle.ai;

import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.movement.CombatMove;
import com.lulan.shincolle.ai.domain.movement.FollowRecallRequest;
import com.lulan.shincolle.ai.domain.movement.LookRequest;
import com.lulan.shincolle.ai.domain.movement.MountedMovementToken;
import com.lulan.shincolle.ai.domain.movement.MovementIntent;
import com.lulan.shincolle.ai.domain.movement.MovementBody;
import com.lulan.shincolle.ai.domain.movement.MovementPlan;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.MovementReason;
import com.lulan.shincolle.ai.domain.movement.MovementStep;
import com.lulan.shincolle.ai.domain.movement.MovementTarget;
import com.lulan.shincolle.ai.domain.movement.PathOutcome;
import com.lulan.shincolle.ai.domain.movement.RecallRequestKey;
import com.lulan.shincolle.ai.domain.movement.StuckDetector;
import com.lulan.shincolle.ai.domain.movement.TeleportDenial;
import com.lulan.shincolle.ai.domain.movement.TeleportSafety;
import com.lulan.shincolle.ai.path.ShipPathNavigation;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.utility.LogHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;

/**
 * The one place the movement goals stop, request paths and teleport under NEW. A host has one; it
 * keeps the last request and why the last teleport was refused, for inspection, and when the host
 * last teleported, for the cooldown. Server only, never saved.
 */
public final class ShipMovementExecutor {
    /** What a movement goal's stop does: drop the host's path. */
    public static final MovementPlan GOAL_STOPPED = MovementPlan.of(
            new MovementStep.Stop(MovementBody.SELF, MovementReason.GOAL_STOPPED));
    /** A detour skips points this close to where the body already stands. */
    private static final double DETOUR_SKIP_SQ = 1.5D * 1.5D;

    /** A step carried out, with the combat move behind it if an attack goal asked for it. */
    public record Request(int tick, MovementStep step, Optional<CombatMove.Reason> combat, PathOutcome outcome) {
    }

    private Request last;
    private LookRequest lastLook;
    private Set<TeleportDenial> lastDenials = Set.of();
    private boolean teleported;
    private int lastTeleportAt;
    private FollowRecallRequest followRecall;
    private Detour detour;
    private ShipPathNavigation mountedNavigation;
    Optional<com.lulan.shincolle.ai.domain.movement.VerticalSeparation.State> separation = Optional.empty();
    Optional<com.lulan.shincolle.ai.domain.movement.VoidRescue.State> voidRescue = Optional.empty();

    /** One cached request-time navigation, not a lookup of the ship's current vehicle at cancellation. */
    public void bindMountedNavigation(ShipPathNavigation navigation) {
        if (this.mountedNavigation != null && this.mountedNavigation != navigation) {
            this.mountedNavigation.invalidateMountedMovement();
        }
        this.mountedNavigation = navigation;
    }

    public void invalidateMountedMovement() {
        if (this.mountedNavigation != null) this.mountedNavigation.invalidateMountedMovement();
        this.mountedNavigation = null;
        if (this.detour != null && this.detour.mounted != null) this.detour = null;
    }

    public void unbindMountedNavigation(ShipPathNavigation navigation) {
        if (this.mountedNavigation == navigation) this.mountedNavigation = null;
        if (this.detour != null && this.detour.mounted != null
                && this.detour.mounted.binding().navigation() == navigation) this.detour = null;
    }

    /** Explicit, newly planned work may re-adopt the same period; a pending detour may not. */
    public static PathOutcome runMounted(Mob host, MovementPlan plan, MountedMovementHandle handle) {
        if (handle == null) return PathOutcome.UNRESOLVED;
        if (plan.steps().isEmpty()) return PathOutcome.NONE;
        return handle.binding().navigation().withMountedRequest(handle,
                () -> of(host).execute(host, plan, Optional.empty(), handle), PathOutcome.UNRESOLVED);
    }

    /** Command acceptance/projection has already happened; only its mounted move is gated here. */
    public static PathOutcome runGuardCommand(BasicEntityShip ship, MovementPlan plan) {
        if (!(ship.getVehicle() instanceof BasicEntityMount body)
                || ShipMovementGate.intent(body) instanceof MovementIntent.CranePosition) return run(ship, plan);
        MountedMovementHandle handle = MountedMovementHandle.begin(ship, MountedMovementToken.Origin.GUARD_COMMAND);
        return runMounted(ship, plan, handle);
    }

    /** End only this generation, even if another issuer has already adopted its path or target. */
    public static void stopMounted(Mob host, MountedMovementHandle handle, MovementReason reason) {
        if (handle == null) return;
        handle.cancel();
        ShipMovementExecutor executor = of(host);
        if (executor.detour != null && executor.detour.mounted == handle) executor.detour = null;
        MovementBody body = host == handle.binding().body() ? MovementBody.SELF : MovementBody.VEHICLE;
        executor.last = new Request(host.tickCount, new MovementStep.Stop(body, reason), Optional.empty(), PathOutcome.NONE);
    }

    public void requestFollowRecall(FollowRecallRequest request) {
        this.followRecall = request;
    }

    void clearFollowRecall() {
        FollowRecallRequest previous = this.followRecall;
        this.followRecall = null;
        if (previous != null) com.lulan.shincolle.handler.ShipFollowRecallHandler.issuedFinished(previous.key());
    }

    public Optional<FollowRecallRequest> followRecallRequest() {
        return Optional.ofNullable(this.followRecall);
    }

    /** An old cancellation must not clear the ship's newer request. */
    public void cancelFollowRecall(RecallRequestKey expected) {
        if (this.followRecall != null && this.followRecall.key().equals(expected)) clearFollowRecall();
    }

    /** Reads a short wait only while that owner's original jump is still current. */
    public OptionalLong followRecallRemaining(TargetHandle owner, long now) {
        if (this.followRecall == null) return OptionalLong.empty();
        if (!com.lulan.shincolle.handler.ShipFollowRecallHandler.isCurrent(this.followRecall.key())) {
            clearFollowRecall();
            return OptionalLong.empty();
        }
        OptionalLong remaining = this.followRecall.remaining(owner, now);
        if (remaining.isEmpty()) clearFollowRecall();
        return remaining;
    }

    public Optional<Request> last() {
        return Optional.ofNullable(this.last);
    }

    /** The last look asked for; for inspection, not saved. */
    public Optional<LookRequest> lastLook() {
        return Optional.ofNullable(this.lastLook);
    }

    /**
     * Turns the host's head as {@code request} asks; an entity that is gone or in another dimension
     * is not looked at, and the head is left as it was.
     */
    public static void look(Mob host, LookRequest request) {
        look(host, MovementBody.SELF, request);
    }

    /** As {@link #look(Mob, LookRequest)}, with the head of {@code body}; nothing happens when the ship has no such body. */
    public static void look(Mob host, MovementBody body, LookRequest request) {
        Mob head = body(host, body);
        if (head == null) return;
        if (request.target() instanceof MovementTarget.Point point) {
            MovementPoint at = point.point();
            head.getLookControl().setLookAt(at.x(), at.y(), at.z(), request.yawSpeed(), request.pitchSpeed());
        } else {
            Entity target = resolve(host, ((MovementTarget.Entity) request.target()).handle());
            if (target == null) return;
            head.getLookControl().setLookAt(target, request.yawSpeed(), request.pitchSpeed());
        }
        of(host).lastLook = request;
    }

    /** Why the last teleport asked for was not carried out; empty when it was. */
    public Set<TeleportDenial> lastDenials() {
        return this.lastDenials;
    }

    /** Carries out {@code plan} for {@code host} and returns what became of its path request. */
    public static PathOutcome run(Mob host, MovementPlan plan) {
        return of(host).execute(host, plan, Optional.empty());
    }

    static PathOutcome run(Mob host, MovementPlan plan, CombatMove.Reason combat) {
        return of(host).execute(host, plan, Optional.of(combat));
    }

    private static ShipMovementExecutor of(Mob host) {
        return host instanceof ShipMovementHost movementHost ? movementHost.shipMovementExecutor()
                : new ShipMovementExecutor();
    }

    private PathOutcome execute(Mob host, MovementPlan plan, Optional<CombatMove.Reason> combat) {
        return execute(host, plan, combat, null);
    }

    private PathOutcome execute(Mob host, MovementPlan plan, Optional<CombatMove.Reason> combat,
            MountedMovementHandle mounted) {
        PathOutcome outcome = PathOutcome.NONE;
        for (MovementStep step : plan.steps()) {
            // a later move of the host's, in this plan or a later one, takes the place of a detour still
            // looking for its point
            this.detour = null;
            PathOutcome result = this.step(host, step, mounted);
            if (this.detour != null && this.detour.step == step) this.detour.combat = combat;
            if (step instanceof MovementStep.PathTo) outcome = result;
            this.last = new Request(host.tickCount, step, combat, result);
        }
        return outcome;
    }

    private PathOutcome step(Mob host, MovementStep step, MountedMovementHandle mounted) {
        if (mounted != null && !mounted.canIssue()) return PathOutcome.UNRESOLVED;
        Mob body = mounted == null ? body(host, step.body()) : mounted.binding().body();
        if (body == null) return PathOutcome.UNRESOLVED;
        if (step instanceof MovementStep.SkillMotion motion) {
            MovementPoint velocity = motion.velocity();
            net.minecraft.world.phys.Vec3 vector = new net.minecraft.world.phys.Vec3(velocity.x(), velocity.y(), velocity.z());
            net.minecraft.world.phys.Vec3 destination = body.position().add(vector);
            BlockPos destinationBlock = BlockPos.containing(destination);
            if (vector.lengthSqr() == 0D || ShipSkillAttackGate.running(host)
                    && ShipMovementGate.skillDestination(host, destination)
                    && body.level().hasChunkAt(destinationBlock)
                    && body.level().getWorldBorder().isWithinBounds(destinationBlock)) {
                body.getNavigation().stop();
                body.setDeltaMovement(vector);
                body.hurtMarked = true;
                com.lulan.shincolle.network.ModNetworking.sendToAllTracking(
                        com.lulan.shincolle.network.S2CEntitySyncPacket.syncMotion(body), body);
            } else {
                body.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
            }
            return PathOutcome.NONE;
        }
        if (step instanceof MovementStep.Stop) {
            if (mounted == null) body.getNavigation().stop();
            else mounted.binding().navigation().stopMountedPath(mounted);
            return PathOutcome.NONE;
        }
        if (step instanceof MovementStep.Teleport teleport) {
            this.teleport(host, body, teleport, mounted);
            return PathOutcome.NONE;
        }
        MovementStep.PathTo path = (MovementStep.PathTo) step;
        boolean issued;
        if (path.target() instanceof MovementTarget.Point point) {
            MovementPoint at = point.point();
            issued = body.getNavigation().moveTo(at.x(), at.y(), at.z(), path.speed());
        } else if (path.target() instanceof MovementTarget.Around around) {
            this.detour = new Detour(path, body, around.center(), mounted);
            DetourProgress progress = this.advanceDetour(host);
            // still looking: the request is taken and the path in hand goes on meanwhile
            if (progress == DetourProgress.SEARCHING) return PathOutcome.ISSUED;
            issued = progress == DetourProgress.ISSUED;
        } else {
            Entity target = resolve(host, ((MovementTarget.Entity) path.target()).handle());
            // never a path into another dimension or toward what is gone
            if (target == null) return PathOutcome.UNRESOLVED;
            issued = body.getNavigation().moveTo(target, path.speed());
        }
        if (issued) return PathOutcome.ISSUED;
        if (mounted == null || mounted.canContinue()) {
            path.onFailure().ifPresent(jump -> this.teleport(host,
                    mounted == null ? body(host, jump.body()) : mounted.binding().body(), jump, mounted));
        }
        return PathOutcome.FAILED;
    }

    /** How a detour's searches went this tick. */
    private enum DetourProgress { SEARCHING, ISSUED, FAILED, DROPPED }

    /**
     * A detour still looking for its point: to the first point beside the center, in the detector's order, that
     * the body can reach and is not already standing at; to the center itself when there is none. Server only,
     * never saved; any later move of the host's drops it.
     */
    private static final class Detour {
        private final MovementStep.PathTo step;
        private final Mob body;
        private final Level level;
        private final MovementPoint center;
        private final MountedMovementHandle mounted;
        private final List<MovementPoint> points = new ArrayList<>();
        private final List<BlockPos> blocks = new ArrayList<>();
        private Optional<CombatMove.Reason> combat = Optional.empty();
        /** The next point to look at. */
        private int next;
        /** The tick of the last search made for a point, which allows no other that tick. */
        private int searchedAt = Integer.MIN_VALUE;

        private Detour(MovementStep.PathTo step, Mob body, MovementPoint center, MountedMovementHandle mounted) {
            this.step = step;
            this.body = body;
            this.level = body.level();
            this.center = center;
            this.mounted = mounted;
            for (MovementPoint point : StuckDetector.detourPoints(center)) {
                double dx = point.x() - body.getX();
                double dz = point.z() - body.getZ();
                if (dx * dx + dz * dz < DETOUR_SKIP_SQ) continue;
                BlockPos pos = BlockPos.containing(point.x(), point.y(), point.z());
                if (!body.level().hasChunkAt(pos)) continue;
                this.points.add(point);
                this.blocks.add(pos);
            }
        }
    }

    /**
     * Looks for the detour's point, one search per point in the detector's order, as far as this tick allows.
     * A search that reaches nothing runs to the search limit, so a host's detour makes at most one search a
     * tick and goes on in its next ticks; points no search could reach are passed over without one. A host
     * without its own executor cannot go on later, so its detour looks at every point at once.
     */
    private DetourProgress advanceDetour(Mob host) {
        Detour detour = this.detour;
        if (detour.mounted != null && !detour.mounted.canContinue()) {
            this.detour = null;
            return DetourProgress.DROPPED;
        }
        Mob body = detour.mounted == null ? body(host, detour.step.body()) : detour.mounted.binding().body();
        if (body != detour.body || !host.isAlive() || !body.isAlive() || body.level() != detour.level) {
            this.detour = null;
            return DetourProgress.DROPPED;
        }
        boolean oneSearchATick = host instanceof ShipMovementHost;
        int now = host.tickCount;
        if (oneSearchATick && detour.searchedAt == now) return DetourProgress.SEARCHING;
        PathNavigation navigation = body.getNavigation();
        ShipPathNavigation ship = navigation instanceof ShipPathNavigation shipNavigation ? shipNavigation : null;
        boolean[] proven = ship == null ? new boolean[detour.blocks.size()] : ship.provenUnreachable(detour.blocks);
        // a search for where the unfinished path goes is answered with that path; one point at a time only the
        // first point's search could be, so that point is searched as it always was
        if (detour.next == 0 && proven.length > 0 && !navigation.isDone()
                && detour.blocks.get(0).equals(navigation.getTargetPos())) {
            proven[0] = false;
        }
        double speed = detour.step.speed();
        for (; detour.next < detour.blocks.size(); detour.next++) {
            int i = detour.next;
            if (proven[i]) continue;
            if (oneSearchATick && detour.searchedAt == now) return DetourProgress.SEARCHING;
            // after the first point the search is the one each point always had, the previous point's search
            // having moved vanilla's target off this point
            Path path = i == 0 || ship == null ? navigation.createPath(detour.blocks.get(i), 0)
                    : ship.createPathAfresh(detour.blocks.get(i), 0);
            detour.searchedAt = now;
            if (path != null && path.canReach()) {
                this.detour = null;
                MovementPoint point = detour.points.get(i);
                return navigation.moveTo(point.x(), point.y(), point.z(), speed)
                        ? DetourProgress.ISSUED : DetourProgress.FAILED;
            }
        }
        if (oneSearchATick && detour.searchedAt == now) return DetourProgress.SEARCHING;
        this.detour = null;
        MovementPoint center = detour.center;
        boolean issued = ship != null && !detour.blocks.isEmpty()
                ? ship.moveToAfresh(center.x(), center.y(), center.z(), speed)
                : navigation.moveTo(center.x(), center.y(), center.z(), speed);
        return issued ? DetourProgress.ISSUED : DetourProgress.FAILED;
    }

    /**
     * Goes on with the host's detour if it is still looking for its point. The host calls this at the end of
     * each of its server ticks, after its goals.
     */
    public static void continueDetour(Mob host) {
        if (!(host instanceof ShipMovementHost movementHost)) return;
        ShipMovementExecutor executor = movementHost.shipMovementExecutor();
        Detour detour = executor.detour;
        if (detour == null) return;
        if (detour.mounted != null && !detour.mounted.canContinue()) {
            executor.detour = null;
            return;
        }
        DetourProgress progress = detour.mounted == null ? executor.advanceDetour(host)
                : detour.mounted.binding().navigation().withMountedRequest(detour.mounted,
                        () -> detour.mounted.canContinue() ? executor.advanceDetour(host) : DetourProgress.DROPPED,
                        DetourProgress.DROPPED);
        if (progress == DetourProgress.DROPPED && executor.detour == detour) executor.detour = null;
        if (progress == DetourProgress.SEARCHING || progress == DetourProgress.DROPPED) return;
        PathOutcome outcome = progress == DetourProgress.ISSUED ? PathOutcome.ISSUED : PathOutcome.FAILED;
        if (outcome == PathOutcome.FAILED && (detour.mounted == null || detour.mounted.canContinue())) {
            detour.step.onFailure().ifPresent(jump -> executor.teleport(host,
                    detour.mounted == null ? body(host, jump.body()) : detour.mounted.binding().body(), jump,
                    detour.mounted));
        }
        executor.last = new Request(host.tickCount, detour.step, detour.combat, outcome);
    }

    /** Carries out a guarded teleport and reports success to the transient recall state. */
    public static boolean tryTeleport(Mob host, MovementStep.Teleport teleport) {
        ShipMovementExecutor executor = of(host);
        executor.detour = null;
        boolean success = executor.teleport(host, body(host, teleport.body()), teleport);
        executor.last = new Request(host.tickCount, teleport, Optional.empty(), PathOutcome.NONE);
        return success;
    }

    /**
     * Only when {@link TeleportSafety} allows it, onto the first spot with room for the body, and
     * without the path the body was on.
     */
    private boolean teleport(Mob host, Mob body, MovementStep.Teleport teleport) {
        return teleport(host, body, teleport, null);
    }

    private boolean teleport(Mob host, Mob body, MovementStep.Teleport teleport, MountedMovementHandle mounted) {
        if (mounted != null && !mounted.canIssue()) return false;
        if (body == null) return false;
        if (teleport.reason() == MovementReason.SKILL_ATTACK && !ShipSkillAttackGate.teleportAuthorized(host)) {
            this.lastDenials = Set.of(TeleportDenial.SKILL_NOT_AUTHORIZED);
            return false;
        }
        MovementPoint at = teleport.destination();
        BlockPos pos = BlockPos.containing(at.x(), at.y(), at.z());
        Level level = body.level();
        boolean sameDimension = ShipCommandStateAdapter.handle(body).dimension().equals(teleport.dimension());
        int sinceLast = this.teleported ? host.tickCount - this.lastTeleportAt : Integer.MAX_VALUE;
        boolean loaded = level.hasChunkAt(pos);
        boolean inside = level.getWorldBorder().isWithinBounds(pos);
        Set<TeleportDenial> denied = TeleportSafety.denials(
                new TeleportSafety.Facts(sameDimension, sinceLast, loaded, inside, true), teleport.reason());
        Optional<MovementPoint> landing = Optional.empty();
        if (denied.isEmpty()) {
            landing = landing(host, body, at, teleport.reason());
            denied = TeleportSafety.denials(
                    new TeleportSafety.Facts(true, sinceLast, true, true, landing.isPresent()), teleport.reason());
        }
        this.lastDenials = denied;
        if (!denied.isEmpty()) {
            LogHelper.debug("DEBUG: movement: " + body + " " + teleport.reason() + " teleport refused: " + denied);
            return false;
        }
        MovementPoint to = landing.get();
        LogHelper.debug("DEBUG: movement: " + body + " " + teleport.reason() + " teleport");
        if (mounted == null) body.getNavigation().stop();
        else mounted.binding().navigation().stopMountedPath(mounted);
        body.teleportTo(to.x(), to.y(), to.z());
        this.teleported = true;
        this.lastTeleportAt = host.tickCount;
        clearFollowRecall();
        return true;
    }

    /** The first of the safety rule's spots, in its order, in a loaded chunk and with room for the body. */
    private static Optional<MovementPoint> landing(Mob host, Mob body, MovementPoint destination, MovementReason reason) {
        Level level = body.level();
        AABB box = body.getBoundingBox();
        for (MovementPoint point : TeleportSafety.landings(destination)) {
            if (reason == MovementReason.SKILL_ATTACK && !ShipMovementGate.skillDestination(host,
                    new net.minecraft.world.phys.Vec3(point.x(), point.y(), point.z()))) continue;
            BlockPos pos = BlockPos.containing(point.x(), point.y(), point.z());
            if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)) continue;
            if (level.noCollision(body, box.move(point.x() - body.getX(), point.y() - body.getY(),
                    point.z() - body.getZ()))) {
                return Optional.of(point);
            }
        }
        return Optional.empty();
    }

    /** The host, or the mount it rides. */
    private static Mob body(Mob host, MovementBody body) {
        if (body == MovementBody.SELF) return host;
        return host.getVehicle() instanceof BasicEntityMount mount ? mount : null;
    }

    private static Entity resolve(Mob host, TargetHandle handle) {
        if (!(host.level() instanceof ServerLevel level)) return null;
        if (!ShipCommandStateAdapter.handle(host).dimension().equals(handle.dimension())) return null;
        return level.getEntity(handle.uuid());
    }

    /** An attack's instantaneous body/head turn, executed alongside its movement. */
    public static void skillFacing(Mob host, net.minecraft.world.phys.Vec3 direction) {
        if (!ShipSkillAttackGate.running(host)) return;
        float yaw = (float) Math.toDegrees(Math.atan2(-direction.x, direction.z));
        host.setYRot(yaw);
        host.yBodyRot = yaw;
        host.setYHeadRot(yaw);
        com.lulan.shincolle.network.ModNetworking.sendToAllTracking(
                com.lulan.shincolle.network.S2CEntitySyncPacket.syncRotation(host), host);
    }
}
