package com.lulan.shincolle.ai.path;

import com.lulan.shincolle.ai.diag.TickStallProbe;
import com.lulan.shincolle.ai.MountedMovementHandle;
import com.lulan.shincolle.ai.domain.movement.MountedMovementToken;
import com.lulan.shincolle.ai.domain.movement.MountedMovementTrace;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipNavigator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.Optional;
import java.util.function.Supplier;

/** Amphibious path generation with the original ships' waypoint lookahead. */
public final class ShipPathNavigation extends AmphibiousPathNavigation {
    /** What vanilla adds to the follow range for the region a search for a block reads. */
    private static final int BLOCK_SEARCH_REGION_OFFSET = 8;
    /** Diagnostics only, off unless a test sets it: every stop and path request, with its tick. */
    private @Nullable List<String> callLog;
    /** Diagnostics only, off unless a test sets it: every path search, with how it ended. */
    private @Nullable List<String> searchLog;
    private MountedMovementTrace mountedTrace = MountedMovementTrace.EMPTY;
    private @Nullable MountedMovementHandle.Binding mountedBinding;
    private @Nullable MountedMovementToken requestContext;
    private int contextDepth;
    private int moveDepth;

    /** Internal typed entry: opening a generation neither adopts a target nor assigns a path. */
    public MountedMovementHandle beginMountedRequest(BasicEntityShip ship, MountedMovementToken.Origin origin) {
        if (!(this.mob instanceof com.lulan.shincolle.entity.BasicEntityMount body)
                || !MountedMovementHandle.matches(ship, body)) return null;
        if (this.mountedBinding == null || this.mountedBinding.ship() != ship || !this.mountedBinding.valid()) {
            invalidateMountedMovement();
            this.mountedBinding = new MountedMovementHandle.Binding(ship, body,
                    (net.minecraft.server.level.ServerLevel) this.level, this, new MountedMovementToken.PairEpoch());
            ship.shipMovementExecutor().bindMountedNavigation(this);
        }
        MountedMovementToken token = new MountedMovementToken(this.mountedBinding.epoch(), origin);
        this.mountedTrace = this.mountedTrace.open(token);
        return new MountedMovementHandle(this.mountedBinding, token);
    }

    public boolean canContinueMounted(MountedMovementHandle handle) {
        return this.mountedBinding == handle.binding() && this.mountedTrace.canContinue(handle.token());
    }

    public boolean hasMountedBinding(MountedMovementHandle handle) {
        return this.mountedBinding == handle.binding();
    }

    /** The adopted command path can arrive before the guard goal starts its own period. */
    public MountedMovementHandle mountedGuardPath() {
        if (this.mountedBinding == null) return null;
        return this.mountedTrace.path().filter(token -> token.origin() != MountedMovementToken.Origin.FLEE)
                .map(token -> new MountedMovementHandle(this.mountedBinding, token)).orElse(null);
    }

    /** Run synchronous nested overloads and searches under one explicit provenance. */
    public <T> T withMountedRequest(MountedMovementHandle handle, Supplier<T> operation, T refused) {
        refreshMountedMovement();
        if (!handle.canIssue()) return refused;
        this.mountedTrace = this.mountedTrace.interrupt().open(handle.token());
        MountedMovementToken previous = this.requestContext;
        this.requestContext = handle.token();
        this.contextDepth++;
        try {
            return operation.get();
        } finally {
            this.contextDepth--;
            this.requestContext = previous;
        }
    }

    public void cancelMountedRequest(MountedMovementHandle handle) {
        applyCancellation(this.mountedTrace.cancel(handle.token()));
    }

    public void stopMountedPath(MountedMovementHandle handle) {
        applyCancellation(this.mountedTrace.stopOwned(handle.token()));
    }

    public void invalidateMountedMovement() {
        applyCancellation(this.mountedTrace.invalidate());
        MountedMovementHandle.Binding previous = this.mountedBinding;
        this.mountedBinding = null;
        if (previous != null) previous.ship().shipMovementExecutor().unbindMountedNavigation(this);
    }

    private void applyCancellation(MountedMovementTrace.Cancellation cancellation) {
        this.mountedTrace = cancellation.trace();
        if (cancellation.stopPath()) {
            super.stop();
            logStop();
        }
        if (cancellation.cancelRecomputation()) this.hasDelayedRecomputation = false;
    }

    /** No historical requests or world scans: three fixed origins and the current binding only. */
    private void refreshMountedMovement() {
        if (this.mountedBinding == null || !this.mountedTrace.tracked()) return;
        if (!this.mountedBinding.valid()) {
            invalidateMountedMovement();
            return;
        }
        for (MountedMovementToken.Origin origin : MountedMovementToken.Origin.values()) {
            if (!MountedMovementHandle.permitted(this.mountedBinding, origin)) {
                applyCancellation(this.mountedTrace.cancelOrigin(origin));
            }
        }
    }

    private void beginMove() {
        if (this.moveDepth++ == 0 && this.contextDepth == 0 && this.mountedTrace.tracked()) {
            this.mountedTrace = this.mountedTrace.interrupt();
        }
    }

    public ShipPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    @Override
    protected PathFinder createPathFinder(int maxVisitedNodes) {
        this.nodeEvaluator = new ShipAmphibiousNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new PathFinder(this.nodeEvaluator, maxVisitedNodes);
    }

    /** Starts appending "tick:call" entries to {@code log}, or stops when it is null. */
    public void recordCalls(@Nullable List<String> log) {
        this.callLog = log;
    }

    /**
     * Starts appending "tick:search(targets)=reached|partial|null" entries to {@code log}, one per path search
     * however it was asked for, or stops when it is null.
     */
    public void recordSearches(@Nullable List<String> log) {
        this.searchLog = log;
    }

    @Override
    public boolean moveTo(double x, double y, double z, double speed) {
        beginMove();
        try {
            return this.logMoveTo(x, y, z, speed, super.moveTo(x, y, z, speed));
        } finally {
            this.moveDepth--;
        }
    }

    /**
     * As {@link #moveTo(double, double, double, double)}, with the path searched by {@link #createPathAfresh}.
     */
    public boolean moveToAfresh(double x, double y, double z, double speed) {
        beginMove();
        try {
            return this.logMoveTo(x, y, z, speed,
                    this.moveTo(this.createPathAfresh(BlockPos.containing(x, y, z), 1), speed));
        } finally {
            this.moveDepth--;
        }
    }

    @Override
    public boolean moveTo(@Nullable Path path, double speed) {
        beginMove();
        try {
            boolean issued = super.moveTo(path, speed);
            if (this.mountedTrace.tracked()) {
                this.mountedTrace = this.mountedTrace.pathAssigned(this.path == null
                        ? Optional.empty() : Optional.ofNullable(this.requestContext));
            }
            return issued;
        } finally {
            this.moveDepth--;
        }
    }

    private boolean logMoveTo(double x, double y, double z, double speed, boolean issued) {
        if (this.callLog != null) {
            this.callLog.add(this.mob.tickCount + ":moveTo(" + fmt(x) + "," + fmt(y) + "," + fmt(z) + ")x"
                    + speed + "=" + issued);
        }
        return issued;
    }

    /**
     * A search for {@code target} as if no path were being followed: vanilla answers a search for where the
     * unfinished path goes with that path, and this one is never answered so. Otherwise vanilla's own search.
     */
    public @Nullable Path createPathAfresh(BlockPos target, int reach) {
        Path following = this.path;
        this.path = null;
        try {
            return this.createPath(target, reach);
        } finally {
            this.path = following;
        }
    }

    /**
     * Which of {@code targets} a search from where the mob stands now cannot reach with reach 0, known without
     * searching. A search reaches a target only by taking the node at its position from the open set, and while
     * the start node has no negative malus it enters only nodes with none. The node evaluator gives such a node
     * to no position it types open, which it falls through to the ground below, or with a negative malus, which
     * is walled up. So those positions are proven, but never the start's own, and nothing when the start has a
     * negative malus. The types are read as the search would read them, in the same region.
     */
    public boolean[] provenUnreachable(List<BlockPos> targets) {
        int count = targets.size();
        boolean[] proven = new boolean[count];
        if (count == 0) return proven;
        int range = (int) ((float) this.mob.getAttributeValue(Attributes.FOLLOW_RANGE) + BLOCK_SEARCH_REGION_OFFSET);
        BlockPos at = this.mob.blockPosition();
        int minX = at.getX(), maxX = at.getX();
        int minY = at.getY(), maxY = at.getY();
        int minZ = at.getZ(), maxZ = at.getZ();
        for (int i = 0; i < count; i++) {
            BlockPos t = targets.get(i);
            if (t.getX() < minX) minX = t.getX();
            if (t.getX() > maxX) maxX = t.getX();
            if (t.getY() < minY) minY = t.getY();
            if (t.getY() > maxY) maxY = t.getY();
            if (t.getZ() < minZ) minZ = t.getZ();
            if (t.getZ() > maxZ) maxZ = t.getZ();
        }
        int pad = Math.max(2, (int) Math.ceil(this.mob.getBbWidth() + 1.0F));
        BlockPos regionMin = new BlockPos(
                Math.max(at.getX() - range, minX - pad),
                Math.max(at.getY() - range, minY - pad),
                Math.max(at.getZ() - range, minZ - pad));
        BlockPos regionMax = new BlockPos(
                Math.min(at.getX() + range, maxX + pad),
                Math.min(at.getY() + range, maxY + pad),
                Math.min(at.getZ() + range, maxZ + pad));
        PathNavigationRegion region = new PathNavigationRegion(this.level, regionMin, regionMax);
        this.nodeEvaluator.prepare(region, this.mob);
        try {
            Node start = this.nodeEvaluator.getStart();
            if (start == null || start.costMalus < 0.0F) return proven;
            for (int i = 0; i < count; i++) {
                BlockPos target = targets.get(i);
                if (target.getX() == start.x && target.getY() == start.y && target.getZ() == start.z) continue;
                BlockPathTypes type = this.nodeEvaluator.getBlockPathType(region, target.getX(), target.getY(),
                        target.getZ(), this.mob);
                proven[i] = type == BlockPathTypes.OPEN || this.mob.getPathfindingMalus(type) < 0.0F;
            }
            return proven;
        } finally {
            this.nodeEvaluator.done();
        }
    }

    @Override
    public boolean moveTo(Entity entity, double speed) {
        beginMove();
        try {
            return moveToEntity(entity, speed);
        } finally {
            this.moveDepth--;
        }
    }

    private boolean moveToEntity(Entity entity, double speed) {
        boolean issued = super.moveTo(entity, speed);
        if (this.callLog != null) {
            this.callLog.add(this.mob.tickCount + ":moveTo(" + entity.getType().getDescriptionId() + "@"
                    + fmt(entity.getX()) + "," + fmt(entity.getY()) + "," + fmt(entity.getZ()) + ")x" + speed
                    + "=" + issued);
        }
        return issued;
    }

    @Override
    public void stop() {
        super.stop();
        if (this.mountedTrace.tracked()) {
            this.mountedTrace = this.mountedTrace.interrupt().pathAssigned(Optional.empty());
        }
        logStop();
    }

    private void logStop() {
        if (this.callLog != null) {
            this.callLog.add(this.mob.tickCount + ":stop");
        }
    }

    /**
     * Every path request, however it was made, ends in this vanilla method. It is overridden only to time the
     * request for the tick diagnostics; the result is vanilla's, unchanged.
     */
    @Override
    protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int distance,
            float followRange) {
        Path result = searchPath(targets, regionOffset, offsetUpward, distance, followRange);
        // A non-null result either writes vanilla's target or explicitly re-adopts its early-return path.
        // A null search writes no target. Afresh's temporary path field is deliberately not observed here.
        if (result != null && result.getTarget() != null
                && this.mountedTrace.tracked()) {
            this.mountedTrace = this.mountedTrace.targetAdopted(Optional.ofNullable(this.requestContext));
        }
        return result;
    }

    private Path searchPath(Set<BlockPos> targets, int regionOffset, boolean offsetUpward, int distance,
            float followRange) {
        if (!TickStallProbe.isEnabled() || this.mob.level().isClientSide()) {
            return this.logSearch(targets, super.createPath(targets, regionOffset, offsetUpward, distance,
                    followRange));
        }
        TickStallProbe.Aggregator.PathOutcome early = TickStallProbe.classifyRequest(
                targets.isEmpty(),
                this.mob.getY() < this.level.getMinBuildHeight(),
                !this.canUpdatePath(),
                this.path != null && !this.path.isDone() && targets.contains(this.getTargetPos()));
        long start = TickStallProbe.pathRequestBegin();
        Path result = super.createPath(targets, regionOffset, offsetUpward, distance, followRange);
        TickStallProbe.pathRequestEnd(this.mob, start, early, result != null, result != null && result.canReach(),
                result == null ? -1 : result.getNodeCount());
        return this.logSearch(targets, result);
    }

    private @Nullable Path logSearch(Set<BlockPos> targets, @Nullable Path result) {
        if (this.searchLog != null) {
            this.searchLog.add(this.mob.tickCount + ":search(" + targets.size() + ")="
                    + (result == null ? "null" : result.canReach() ? "reached" : "partial"));
        }
        return result;
    }

    @Override
    public void tick() {
        refreshMountedMovement();
        if (!TickStallProbe.isEnabled() || this.mob.level().isClientSide()) {
            super.tick();
            return;
        }
        long start = TickStallProbe.followBegin();
        super.tick();
        TickStallProbe.followEnd(this.mob, start);
    }

    @Override
    public void recomputePath() {
        refreshMountedMovement();
        if (this.mountedTrace.target() instanceof MountedMovementTrace.Cancelled) {
            this.hasDelayedRecomputation = false;
            return;
        }
        if (!this.mountedTrace.tracked()) {
            super.recomputePath();
            return;
        }
        MountedMovementToken previous = this.requestContext;
        this.requestContext = this.mountedTrace.target() instanceof MountedMovementTrace.Live live ? live.token() : null;
        this.contextDepth++;
        boolean assigns = this.getTargetPos() != null && this.level.getGameTime() - this.timeLastRecompute > 20L;
        try {
            super.recomputePath();
            if (assigns) {
                this.mountedTrace = this.mountedTrace.pathAssigned(this.path == null
                        ? Optional.empty() : Optional.ofNullable(this.requestContext));
            }
        } finally {
            this.contextDepth--;
            this.requestContext = previous;
        }
    }

    private static String fmt(double value) {
        return String.format(Locale.ROOT, "%.3f", value);
    }

    @Override
    protected void followThePath() {
        Vec3 mobPos = this.getTempMobPos();
        this.maxDistanceToWaypoint = Math.max(this.mob.getBbWidth() * 0.75F, 0.75F);

        int sameHeightEnd = this.path.getNodeCount();
        // Upstream compares against floor(feet Y + 0.5), not the amphibious body midpoint.
        double pathHeight = Math.floor(this.mob.getY() + 0.5D);
        for (int index = this.path.getNextNodeIndex(); index < this.path.getNodeCount(); index++) {
            if (this.path.getNode(index).y != pathHeight) {
                sameHeightEnd = index;
                break;
            }
        }

        BlockPos nextPos = this.path.getNextNodePos();
        if (Math.abs(this.mob.getX() - nextPos.getX() - 0.5D) < this.maxDistanceToWaypoint
                && Math.abs(this.mob.getZ() - nextPos.getZ() - 0.5D) < this.maxDistanceToWaypoint) {
            this.path.advance();
        }

        for (int index = sameHeightEnd - 1; index >= this.path.getNextNodeIndex(); index--) {
            // canMoveDirectly rejects dry land; use the shared collision check in both media.
            Vec3 target = this.path.getEntityPosAtNode(this.mob, index);
            if (isClearForMovementBetween(this.mob, mobPos, target, false)
                    && this.hasSupportBetween(target, (int) pathHeight)) {
                this.path.setNextNodeIndex(index);
                break;
            }
        }

        this.doStuckDetection(mobPos);
    }

    /** Visit every horizontal grid cell of the shortcut at waypoint feet height. */
    private boolean hasSupportBetween(Vec3 target, int feetY) {
        if (this.mob instanceof IShipNavigator ship && ship.canFly()) {
            return true;
        }
        // Preserve the non-air predicate, including water, at waypoint feet height. An
        // unloaded chunk is not a support check the ship may force-load for.
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        return HorizontalSupportScan.hasSupportBetween(this.mob.getX(), this.mob.getZ(), target.x, target.z,
                (x, z) -> {
                    cursor.set(x, feetY, z);
                    return this.level.hasChunkAt(cursor) && this.isStableDestination(cursor);
                });
    }
}
