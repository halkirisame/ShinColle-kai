package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipFleeGoal;
import com.lulan.shincolle.ai.ShipGuardingGoal;
import com.lulan.shincolle.ai.ShipMovementGate;
import com.lulan.shincolle.ai.ShipMovementExecutor;
import com.lulan.shincolle.ai.ShipWanderGoal;
import com.lulan.shincolle.ai.MountedMovementHandle;
import com.lulan.shincolle.ai.path.ShipPathNavigation;
import com.lulan.shincolle.ai.domain.movement.MountedMovementToken;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.ai.domain.movement.MovementIntent;
import com.lulan.shincolle.ai.domain.movement.MovementActivity;
import com.lulan.shincolle.ai.domain.movement.MovementInhibitReason;
import com.lulan.shincolle.ai.domain.movement.MovementReason;
import com.lulan.shincolle.ai.domain.movement.MovementBody;
import com.lulan.shincolle.ai.domain.movement.MovementPlan;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.MovementStep;
import com.lulan.shincolle.ai.domain.movement.MovementTarget;
import com.lulan.shincolle.ai.domain.movement.PathOutcome;
import com.lulan.shincolle.ai.domain.movement.StuckDetector;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.LogHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.AmphibiousPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.common.util.ITeleporter;

import java.util.UUID;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;

/** Natural selector ticks on the two bodies sharing the mount's navigation. */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class MountedFleeGuardGameTests {
    private MountedFleeGuardGameTests() {
    }

    @GameTest(template = "arena", batch = "isolated_mounted_flee_guard_stay", timeoutTicks = 160)
    public static void guardingMountWaitsWhileItsShipFleesAndStays(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
            BasicEntityMount mount = entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
            FakePlayer owner = FakePlayerFactory.get(helper.getLevel(),
                    new GameProfile(UUID.randomUUID(), "mounted_flee_owner"));
            GameTestEntities.onCompletion(helper, () -> helper.getLevel().removePlayerImmediately(owner,
                    Entity.RemovalReason.DISCARDED), "owner cleanup");
            owner.moveTo(helper.absoluteVec(new Vec3(1.5D, 1D, 5.5D)));
            helper.getLevel().addNewPlayer(owner);
            boolean[] staying = {false};
            Consumer<LivingEvent.LivingTickEvent> keepOwnerBesideShip = event -> {
                if (staying[0] && event.getEntity() == ship) {
                    owner.moveTo(ship.getX() - 1D, ship.getY(), ship.getZ());
                }
            };
            MinecraftForge.EVENT_BUS.addListener(keepOwnerBesideShip);
            GameTestEntities.onCompletion(helper, () -> MinecraftForge.EVENT_BUS.unregister(keepOwnerBesideShip),
                    "FleeStay positioning cleanup");
            ship.setOwnerUUID(owner.getUUID());
            ship.setEntitySit(false);
            ship.setStateMinor(ID.M.NumGrudge, 100_000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setStateFlag(ID.F.PickItem, false);
            ship.setStateMinor(ID.M.FleeHP, 35);
            ship.setStateMinor(ID.M.FollowMin, 1);
            ship.setStateMinor(ID.M.FollowMax, 2);
            ship.setStateMinor(ID.M.FormatType, 0);
            ship.calcShipAttributes(31, false);
            ship.setHealth(ship.getMaxHealth());
            ship.setInvulnerable(true);
            ship.moveTo(helper.absoluteVec(new Vec3(5.5D, 1D, 5.5D)));
            mount.moveTo(ship.position());
            helper.getLevel().addFreshEntity(ship);
            helper.getLevel().addFreshEntity(mount);
            mount.setHost(ship);
            helper.assertTrue(ship.startRiding(mount, true), "Fixture ship must board its mount");
            ShipFleeGoal[] flee = {null};
            ShipGuardingGoal[] guard = {null};
            GameTestEntities.removeGoalsEachTick(helper, ship, goal -> {
                if (goal instanceof ShipFleeGoal current) flee[0] = current;
                return goal instanceof ShipWanderGoal;
            });
            GameTestEntities.removeGoalsEachTick(helper, mount, goal -> {
                if (goal instanceof ShipGuardingGoal current) guard[0] = current;
                return goal instanceof ShipWanderGoal;
            });
            helper.startSequence().thenWaitUntil(() ->
                    helper.assertTrue(ship.tickCount >= 24, "Waiting for the final goal registration"))
                    .thenExecute(() -> {
                        Vec3 start = helper.absoluteVec(new Vec3(5.5D, 1D, 5.5D));
                        mount.teleportTo(start.x, start.y, start.z);
                        BlockPos destination = helper.absolutePos(new BlockPos(11, 1, 5));
                        var dimension = helper.getLevel().dimension().location();
                        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                                new CommandStateOp.Apply(new ShipCommand.GuardPosition(
                                        new DimensionKey(dimension.getNamespace(), dimension.getPath()),
                                        new CommandPos(destination.getX(), destination.getY(), destination.getZ()), false)));
                        helper.assertTrue(ship.getOwner() == owner && mount.getHost() == ship
                                && ship.getVehicle() == mount, "Fixture owner and both sides of the pair must resolve");
                        helper.assertTrue(ship.getHealth() / ship.getMaxHealth() > 0.35F
                                && ship.getStateMinor(ID.M.FleeHP) == 35
                                && ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel),
                                "Fixture must start healthy and fueled at the configured threshold");
                    }).thenWaitUntil(() -> helper.assertTrue(mount.shipMovementExecutor().last()
                            .filter(request -> request.tick() >= 24 && request.step().reason() == MovementReason.GUARD)
                            .isPresent()
                            && !mount.getNavigation().isDone(), "Waiting for natural guarding movement"))
                    .thenExecute(() -> ship.setHealth(ship.getMaxHealth() * 0.25F))
                    .thenWaitUntil(() -> helper.assertTrue(ship.shipMovementExecutor().last()
                            .filter(request -> request.step().reason() == MovementReason.FLEE_TO_OWNER).isPresent(),
                            "Waiting for natural flee start"))
                    .thenExecute(() -> {
                        helper.assertTrue(ShipMovementGate.intent(ship) instanceof MovementIntent.Flee,
                                "Low HP must resolve to Flee");
                        staying[0] = true;
                        owner.moveTo(ship.getX() - 1D, ship.getY(), ship.getZ());
                        helper.assertTrue(ship.distanceToSqr(owner) <= 6D,
                                "Fixture must actually place the fake owner in FleeStay range");
                    }).thenIdle(6)
                    .thenExecute(() -> {
                        helper.assertTrue(ShipMovementGate.intent(ship) instanceof MovementIntent.Flee
                                && ship.distanceToSqr(owner) <= 6D && !flee[0].canContinueToUse(),
                                "Fixture must enter FleeStay through natural selector ticks, distanceSq="
                                        + ship.distanceToSqr(owner));
                        helper.assertTrue(!guard[0].canUse(),
                                "Mount guard must not keep moving while the carried ship is in FleeStay");
                        helper.assertTrue(mount.getNavigation().getPath() == null,
                                "FleeStay must cancel the old guard and flee paths");
                        helper.assertTrue(ship.getCommandState().movement() instanceof MovementOrder.GuardPosition,
                                "FleeStay must retain the standing guard command");
                        var dimension = helper.getLevel().dimension().location();
                        DimensionKey key = new DimensionKey(dimension.getNamespace(), dimension.getPath());
                        BlockPos point = helper.absolutePos(new BlockPos(11, 1, 9));
                        CommandPos destination = new CommandPos(point.getX(), point.getY(), point.getZ());
                        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                                new CommandStateOp.Apply(new ShipCommand.GuardEntity(
                                        com.lulan.shincolle.ai.command.ShipCommandStateAdapter.handle(owner))));
                        helper.assertTrue(ship.getCommandState().movement() instanceof MovementOrder.GuardEntity
                                && mount.getNavigation().getPath() == null, "Entity guard is accepted without moving");
                        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                                new CommandStateOp.Apply(new ShipCommand.GuardPosition(key, destination, false)));
                        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                                new CommandStateOp.Apply(new ShipCommand.GuardPosition(key, destination, false)));
                        helper.assertTrue(ship.getCommandState().movement() instanceof MovementOrder.GuardPosition
                                && mount.getNavigation().getPath() == null, "Position guard and re-projection must wait");
                        ship.applyCommandState(new CommandIssuer.Waypoint(),
                                new CommandStateOp.Apply(new ShipCommand.Move(key, destination, true)));
                        helper.assertTrue(ship.getCommandState().movement() instanceof MovementOrder.MoveTo
                                && mount.getNavigation().getPath() == null, "Latest waypoint move is retained without arrival");
                        staying[0] = false;
                        ship.setHealth(ship.getMaxHealth());
                    }).thenWaitUntil(() -> helper.assertTrue(mount.shipMovementExecutor().last()
                            .filter(request -> request.step().reason() == MovementReason.GUARD).isPresent()
                            && !mount.getNavigation().isDone()
                            && ship.getCommandState().movement() instanceof MovementOrder.MoveTo,
                            "Recovery must resume the latest command, not the pre-flee guard")).thenSucceed();
        }, new Vec3(1.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_entity_flee_cycle", timeoutTicks = 180)
    public static void entityGuardNaturallyWaitsThroughFleeStayAndResumesItsOrder(GameTestHelper helper) {
        naturalFleeCycle(helper, true);
    }

    @GameTest(template = "arena", batch = "isolated_mounted_move_flee_cycle", timeoutTicks = 180)
    public static void temporaryMoveNaturallyWaitsThroughFleeStayAndResumesItsOrder(GameTestHelper helper) {
        naturalFleeCycle(helper, false);
    }

    @GameTest(template = "arena", batch = "isolated_mounted_non_hp_release", timeoutTicks = 100)
    public static void nonHpReleaseCancelsFleeWithoutClearingOtherMovementInhibitors(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (String release : List.of("sitting", "leashed", "noGrudge", "ownerDead", "ownerAbsent",
                    "ownerOtherLevel", "distanceLimit")) {
                Pair pair = stationaryPair(helper);
                FakePlayer owner = registeredOwner(helper, pair);
                pair.ship().setStateMinor(ID.M.FleeHP, 35);
                pair.ship().setHealth(pair.ship().getMaxHealth() * 0.25F);
                MovementOrder command = pair.ship().getCommandState().movement();
                helper.assertTrue(ShipMovementGate.intent(pair.ship()) instanceof MovementIntent.Flee
                                && ShipMovementGate.decision(pair.mount()).get(MovementActivity.COMMANDED_MOVE)
                                        .reasons().contains(MovementInhibitReason.FLEEING),
                        "Every non-HP release must start with real mounted Flee suppression: " + release);
                MountedMovementHandle flee = MountedMovementHandle.begin(pair.ship(), MountedMovementToken.Origin.FLEE);
                helper.assertTrue(move(flee, pair.first()) && flee.canContinue(),
                        "Release fixture must own an actual Flee path: " + release);
                try {
                    switch (release) {
                        case "sitting" -> pair.ship().setEntitySit(true);
                        case "leashed" -> pair.ship().setLeashedTo(owner, false);
                        case "noGrudge" -> pair.ship().setStateMinor(ID.M.NumGrudge, 0);
                        case "ownerDead" -> owner.setHealth(0F);
                        case "ownerAbsent" -> pair.ship().setOwnerUUID(UUID.randomUUID());
                        case "ownerOtherLevel" -> {
                            ServerLevel other = helper.getLevel().getServer().getLevel(Level.NETHER);
                            helper.assertTrue(other != null && other != helper.getLevel(), "Other level must exist");
                            owner.setServerLevel(other);
                        }
                        case "distanceLimit" -> owner.moveTo(pair.ship().getX() + 60D,
                                pair.ship().getY(), pair.ship().getZ());
                        default -> throw new IllegalArgumentException(release);
                    }
                    helper.assertTrue(switch (release) {
                        case "sitting" -> pair.ship().isOrderedToSit() && pair.mount().getIsSitting();
                        case "leashed" -> pair.ship().getIsLeashed();
                        case "noGrudge" -> pair.mount().getStateMinor(ID.M.NumGrudge) == 0;
                        case "ownerDead" -> !owner.isAlive();
                        case "ownerAbsent" -> pair.ship().getOwner() == null;
                        case "ownerOtherLevel" -> pair.ship().getOwner() == owner && owner.level() != pair.ship().level();
                        case "distanceLimit" -> pair.ship().distanceToSqr(owner) == 3600D;
                        default -> false;
                    }, "Fixture must actually establish the selected non-HP release: " + release);
                    var permission = ShipMovementGate.decision(pair.mount()).get(MovementActivity.COMMANDED_MOVE);
                    helper.assertTrue(!(ShipMovementGate.intent(pair.ship()) instanceof MovementIntent.Flee)
                                    && !permission.reasons().contains(MovementInhibitReason.FLEEING)
                                    && pair.ship().getHealth() / pair.ship().getMaxHealth() <= 0.35F,
                            "Suppression must release without healing: " + release);
                    if (release.equals("sitting") || release.equals("noGrudge")) {
                        MovementInhibitReason remaining = release.equals("sitting")
                                ? MovementInhibitReason.SITTING : MovementInhibitReason.NO_GRUDGE;
                        MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
                        helper.assertTrue(permission.reasons().contains(remaining) && !permission.allowed()
                                        && guard != null && !guard.canIssue(),
                                "Removing FLEEING must not force movement past another inhibitor: " + release);
                    }
                    pair.navigation().tick();
                    helper.assertTrue(pair.navigation().getPath() == null && !flee.canContinue()
                                    && pair.ship().getCommandState().movement().equals(command),
                            "Non-HP release cancels the actual Flee path, not the standing order: " + release);
                    List<String> searches = new ArrayList<>();
                    pair.navigation().recordSearches(searches);
                    pair.navigation().recomputePath();
                    helper.assertTrue(searches.isEmpty(), "Released Flee target must not regenerate: " + release);
                } finally {
                    owner.setServerLevel(helper.getLevel());
                }
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_request_paths", timeoutTicks = 80)
    public static void mountedPathAdoptionAndFailedMovesKeepIndependentProvenance(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            ShipPathNavigation navigation = pair.navigation();
            MountedMovementHandle first = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(first, pair.first()), "Guard path must be issued");
            Path path = navigation.getPath();
            helper.assertTrue(navigation.moveTo(path, 1D), "External caller must adopt the identical Path");
            helper.assertTrue(!first.canContinue(), "External adoption revokes pending detour rights");
            first.cancel();
            helper.assertTrue(navigation.getPath() == path, "Old stop must not remove an externally adopted path");
            MountedMovementHandle second = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(second, pair.second()), "Second guard must explicitly adopt a new target");
            Path retained = navigation.getPath();
            Vec3 start = pair.mount().position();
            pair.mount().setPos(start.x, helper.getLevel().getMinBuildHeight() - 1D, start.z);
            helper.assertTrue(!navigation.moveTo(pair.ship(), 1D), "Below-world entity search must fail");
            pair.mount().setPos(start);
            helper.assertTrue(navigation.getPath() == retained && !second.canContinue(),
                    "Failed entity search retains the old path but not detour continuation");
            second.cancel();
            helper.assertTrue(navigation.getPath() == null, "Original handle can still cancel its retained path");
            MountedMovementHandle third = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(third, pair.first()), "Third guard must issue");
            Path empty = new Path(List.of(), pair.second(), false);
            helper.assertTrue(!navigation.moveTo(empty, 1D) && navigation.getPath() == empty,
                    "False after Path assignment is not no change");
            third.cancel();
            helper.assertTrue(navigation.getPath() == empty, "Old stop must keep a false-return external assignment");
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_external_target", timeoutTicks = 90)
    public static void mountedCancellationKeepsReservationForCurrentExternalTarget(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            ShipPathNavigation navigation = pair.navigation();
            List<String> searches = new ArrayList<>();
            navigation.recordSearches(searches);
            MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(guard, pair.first()), "Guard path must issue");
            navigation.recomputePath();
            navigation.recomputePath();
            helper.assertTrue(navigation.createPathAfresh(pair.second(), 1) != null, "External search adopts its target");
            guard.cancel();
            helper.assertTrue(navigation.getPath() == null && pair.second().equals(navigation.getTargetPos()),
                    "Cancel the guard path, not the current external target");
            int count = searches.size();
            helper.startSequence().thenIdle(22).thenExecute(() -> {
                navigation.tick();
                helper.assertTrue(searches.size() == count + 1 && navigation.getPath() != null
                                && pair.second().equals(navigation.getPath().getTarget()),
                        "The original reservation recomputes exactly once toward the current external target");
                helper.succeed();
            });
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_cancelled_target", timeoutTicks = 90)
    public static void externalReservationCannotReviveCancelledMountedTarget(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            ShipPathNavigation navigation = pair.navigation();
            List<String> searches = new ArrayList<>();
            navigation.recordSearches(searches);
            helper.assertTrue(navigation.moveTo(pair.first().getX(), pair.first().getY(), pair.first().getZ(), 1D),
                    "External control path must issue");
            navigation.recomputePath();
            navigation.recomputePath();
            MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(guard, pair.second()), "Guard replaces the current target, not the reservation time");
            guard.cancel();
            int count = searches.size();
            helper.startSequence().thenIdle(22).thenExecute(() -> {
                navigation.tick();
                navigation.recomputePath();
                helper.assertTrue(searches.size() == count && navigation.getPath() == null,
                        "Cancelled current target must not be revived by either delayed or explicit recompute");
                helper.assertTrue(navigation.createPathAfresh(pair.second(), 1) != null,
                        "A new explicit external adoption may replace the cancellation mark");
                navigation.recomputePath();
                helper.assertTrue(navigation.getPath() != null && searches.size() == count + 2,
                        "Explicit same-coordinate re-adoption restores ordinary recomputation without extra searches");
                helper.succeed();
            });
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_load_binding", timeoutTicks = 80)
    public static void mountedLoadAndDismountInvalidateOldBindingWithoutRevivingTarget(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            ShipPathNavigation navigation = pair.navigation();
            List<String> searches = new ArrayList<>();
            navigation.recordSearches(searches);
            MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(guard, pair.first()), "Initial path must issue");
            CompoundTag saved = new CompoundTag();
            pair.mount().addAdditionalSaveData(saved);
            pair.mount().readAdditionalSaveData(saved);
            helper.assertTrue(!guard.canIssue() && navigation.getPath() == null, "Same-instance load ends the old epoch");
            int count = searches.size();
            navigation.recomputePath();
            helper.assertTrue(searches.size() == count, "Load must retain the cancelled-target mark");
            saved.putUUID("HostUUID", UUID.randomUUID());
            pair.mount().readAdditionalSaveData(saved);
            helper.assertTrue(MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL) == null,
                    "A cached host inconsistent with the saved HostUUID is not a resolved binding");
            saved.putUUID("HostUUID", pair.ship().getUUID());
            pair.mount().readAdditionalSaveData(saved);
            MountedMovementHandle next = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(next != null && next.token().epoch() != guard.token().epoch() && move(next, pair.second()),
                    "Resolved load uses a fresh epoch");
            guard.cancel();
            helper.assertTrue(navigation.getPath() != null, "Old epoch cannot stop the new epoch's path");
            pair.ship().stopRiding();
            helper.assertTrue(navigation.getPath() == null && !next.canIssue(), "Dismount ends the request-time binding");
            count = searches.size();
            navigation.recomputePath();
            helper.assertTrue(searches.size() == count, "Dismount cannot revive the old target");
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_stop_orders", timeoutTicks = 80)
    public static void lateStopsFromBothGoalsKeepTheNewIssuersPathAndTarget(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            registeredOwner(helper, pair);
            MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(guard, pair.first()), "Guard must own the initial path");
            pair.ship().setStateMinor(ID.M.FleeHP, 35);
            pair.ship().setHealth(pair.ship().getMaxHealth() * 0.25F);
            MountedMovementHandle flee = MountedMovementHandle.begin(pair.ship(), MountedMovementToken.Origin.FLEE);
            helper.assertTrue(move(flee, pair.second()), "Flee must replace the guard path");
            Path fleeing = pair.navigation().getPath();
            ShipMovementExecutor.stopMounted(pair.mount(), guard, MovementReason.GOAL_STOPPED);
            helper.assertTrue(pair.navigation().getPath() == fleeing
                            && pair.second().equals(pair.navigation().getTargetPos()) && flee.canContinue(),
                    "Late guard stop must preserve the flee path, target and continuation");
            pair.ship().setHealth(pair.ship().getMaxHealth());
            MountedMovementHandle recovered = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(recovered, pair.first()), "Recovery must issue the current guard");
            Path guarding = pair.navigation().getPath();
            ShipMovementExecutor.stopMounted(pair.ship(), flee, MovementReason.GOAL_STOPPED);
            helper.assertTrue(pair.navigation().getPath() == guarding
                            && pair.first().equals(pair.navigation().getTargetPos()) && recovered.canContinue(),
                    "Late flee stop must preserve the recovered guard path, target and continuation");
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_path_variants", timeoutTicks = 80)
    public static void equalShapePathsAndAfreshSearchesKeepPathAndTargetIndependent(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(guard, pair.first()), "Guard must issue before external adoption");
            Path original = pair.navigation().getPath();
            List<Node> nodes = new ArrayList<>();
            for (int i = 0; i < original.getNodeCount(); i++) {
                Node node = original.getNode(i);
                nodes.add(new Node(node.x, node.y, node.z));
            }
            Path equal = new Path(nodes, original.getTarget(), original.canReach());
            helper.assertTrue(equal != original && equal.sameAs(original) && pair.navigation().moveTo(equal, 1D)
                            && pair.navigation().getPath() == original,
                    "Vanilla must reuse the original reference when adopting an equal-shape new Path");
            guard.cancel();
            helper.assertTrue(pair.navigation().getPath() == original,
                    "External adoption owns the path even when vanilla reuses the original reference");
            MountedMovementHandle next = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(next, pair.first()), "Next guard must explicitly re-adopt its target");
            Path retained = pair.navigation().getPath();
            helper.assertTrue(pair.navigation().createPathAfresh(pair.second(), 1) != null
                            && pair.navigation().getPath() == retained,
                    "Afresh search changes the target but restores the followed path");
            next.cancel();
            helper.assertTrue(pair.navigation().getPath() == null
                            && pair.second().equals(pair.navigation().getTargetPos()),
                    "Afresh search must not acquire the guard's followed path");
            MountedMovementHandle last = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(last, pair.first()), "Last guard must issue before a failed coordinate request");
            Vec3 start = pair.mount().position();
            pair.mount().setPos(start.x, helper.getLevel().getMinBuildHeight() - 1D, start.z);
            helper.assertTrue(!pair.navigation().moveTo(pair.second().getX(), pair.second().getY(), pair.second().getZ(), 1D)
                            && pair.navigation().getPath() == null,
                    "Failed coordinate search must clear the path, unlike failed entity search");
            pair.mount().setPos(start);
            last.cancel();
            List<String> searches = new ArrayList<>();
            pair.navigation().recordSearches(searches);
            pair.navigation().recomputePath();
            helper.assertTrue(searches.isEmpty(), "Failed search must not replace the cancelled old target's provenance");
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_detour_interrupt", timeoutTicks = 80)
    public static void externalMoveRevokesRealPendingDetoursOnBothExecutors(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            Vec3 ground = MovementPlanParityGameTests.ground(helper, new Vec3(5.5D, 0D, 5.5D));
            List<BlockPos> floatingCandidates = StuckDetector.detourPoints(new MovementPoint(
                    pair.first().getX() + 0.5D, pair.first().getY(), pair.first().getZ() + 0.5D)).stream()
                    .map(at -> BlockPos.containing(at.x(), at.y(), at.z())).toList();
            LogHelper.info("Mounted detour fixture: floatingY=" + pair.mount().getY() + ", groundY=" + ground.y
                    + ", provenBefore=" + java.util.Arrays.toString(pair.navigation().provenUnreachable(floatingCandidates)));
            pair.ship().moveTo(ground);
            pair.mount().moveTo(ground);
            registeredOwner(helper, pair);
            for (boolean fleeing : List.of(false, true)) {
                pair.navigation().stop();
                pair.ship().setStateMinor(ID.M.FleeHP, 35);
                pair.ship().setHealth(pair.ship().getMaxHealth() * (fleeing ? 0.25F : 1F));
                net.minecraft.world.entity.Mob issuer = fleeing ? pair.ship() : pair.mount();
                MovementBody body = fleeing ? MovementBody.VEHICLE : MovementBody.SELF;
                MountedMovementHandle handle = MountedMovementHandle.begin(issuer, fleeing
                        ? MountedMovementToken.Origin.FLEE : MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(handle != null && handle.canIssue(), "Both executor fixtures must be permitted");
                Vec3 center = new Vec3(pair.first().getX() + 0.5D, ground.y, pair.first().getZ() + 0.5D);
                MovementPoint point = new MovementPoint(center.x, center.y, center.z);
                List<BlockPos> candidates = StuckDetector.detourPoints(point).stream()
                        .map(at -> BlockPos.containing(at.x(), at.y(), at.z())).toList();
                boolean[] proven = pair.navigation().provenUnreachable(candidates);
                helper.assertTrue(candidates.stream().allMatch(helper.getLevel()::hasChunkAt) && !proven[0] && !proven[1],
                        "Grounded detour must retain searchable candidates: " + java.util.Arrays.toString(proven));
                var location = helper.getLevel().dimension().location();
                MovementStep.Teleport fallback = new MovementStep.Teleport(body, point, MovementReason.FLEE_TO_OWNER,
                        new DimensionKey(location.getNamespace(), location.getPath()));
                MovementPlan plan = MovementPlan.of(new MovementStep.PathTo(body, new MovementTarget.Around(point),
                        1D, MovementReason.STUCK_DETOUR, Optional.of(fallback)));
                pair.navigation().setMaxVisitedNodesMultiplier(0.001F);
                List<String> searches = new ArrayList<>();
                List<String> calls = new ArrayList<>();
                pair.navigation().recordSearches(searches);
                pair.navigation().recordCalls(calls);
                PathOutcome outcome = ShipMovementExecutor.runMounted(issuer, plan, handle);
                String observed = "fleeing=" + fleeing + ", outcome=" + outcome + ", searches=" + searches
                        + ", calls=" + calls + ", canIssue=" + handle.canIssue() + ", canContinue=" + handle.canContinue();
                helper.assertTrue(outcome == PathOutcome.ISSUED,
                        "Partial search must leave a pending detour: " + observed);
                helper.assertTrue(searches.size() == 1 && searches.get(0).endsWith("=partial"),
                        "Pending detour must search exactly one unreachable point: " + observed);
                helper.assertTrue(calls.isEmpty(), "Pending detour must not assign or stop a path: " + observed);
                helper.assertTrue(handle.canContinue(), "Pending detour must retain continuation: " + observed);
                pair.navigation().resetMaxVisitedNodesMultiplier();
                helper.assertTrue(pair.navigation().moveToAfresh(pair.second().getX(), ground.y,
                        pair.second().getZ(), 1D), "External move must issue its own path");
                Path external = pair.navigation().getPath();
                helper.assertTrue(external != null && external.canReach(), "External path must really reach its target");
                Vec3 position = pair.mount().position();
                int searched = searches.size();
                int called = calls.size();
                helper.assertTrue(handle.canIssue() && !handle.canContinue(),
                        "External adoption revokes detour continuation, not pure permission or explicit re-planning");
                for (int i = 0; i < 20; i++) {
                    issuer.tickCount++;
                    ShipMovementExecutor.continueDetour(issuer);
                }
                helper.assertTrue(searches.size() == searched && calls.size() == called
                                && pair.navigation().getPath() == external && pair.mount().position().equals(position),
                        "Invalidated detour must neither search, overwrite the external path nor fallback teleport");
                handle.cancel();
                helper.assertTrue(pair.navigation().getPath() == external, "Old detour stop must preserve external adoption");
                pair.navigation().recordSearches(null);
                pair.navigation().recordCalls(null);
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_fallback_control", timeoutTicks = 80)
    public static void failedDetourReallyTeleportsOnlyWhileItsContinuationIsCurrent(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (boolean fleeing : List.of(false, true)) {
                for (boolean interrupted : List.of(false, true)) {
                    PendingDetour pending = pendingDetour(helper, fleeing);
                    Pair pair = pending.pair();
                    Path external = null;
                    if (interrupted) {
                        helper.assertTrue(pair.navigation().moveToAfresh(pair.second().getX(), pair.mount().getY(),
                                pair.second().getZ(), 1D), "External control must issue before the failure input");
                        external = pair.navigation().getPath();
                        helper.assertTrue(external != null && external.canReach(), "External control must really reach");
                    }
                    // The same boundary input makes every remaining search, including the center move, return null.
                    // No world tick occurs below the build height; fallback still has a loaded, clear ground landing.
                    pair.mount().setPos(pair.mount().getX(), helper.getLevel().getMinBuildHeight() - 1D, pair.mount().getZ());
                    Vec3 before = pair.mount().position();
                    int searched = pending.searches().size();
                    int called = pending.calls().size();
                    helper.assertTrue(pending.handle().canIssue() && pending.handle().canContinue() != interrupted,
                            "Only external adoption must differ between the permitted and revoked controls");
                    for (int i = 0; i < 20; i++) {
                        pending.issuer().tickCount++;
                        ShipMovementExecutor.continueDetour(pending.issuer());
                    }
                    if (interrupted) {
                        helper.assertTrue(pending.searches().size() == searched && pending.calls().size() == called
                                        && pair.navigation().getPath() == external && pair.mount().position().equals(before),
                                "Revoked failure must not search, replace the external path or fallback teleport");
                    } else {
                        ShipMovementExecutor executor = pending.issuer() == pair.ship()
                                ? pair.ship().shipMovementExecutor() : pair.mount().shipMovementExecutor();
                        helper.assertTrue(executor.last().filter(request -> request.outcome() == PathOutcome.FAILED
                                        && request.step().reason() == MovementReason.STUCK_DETOUR).isPresent()
                                        && pending.calls().stream().anyMatch(call -> call.contains(":moveTo(") && call.endsWith("=false")),
                                "The live control must really exhaust its detour and fail its center move: " + pending.calls());
                        helper.assertTrue(pair.mount().getX() == pending.center().x()
                                        && pair.mount().getZ() == pending.center().z() && pair.mount().getY() >= pending.center().y()
                                        && !pair.mount().position().equals(before) && pair.navigation().getPath() == null
                                        && executor.lastDenials().isEmpty(),
                                "A real failed live detour must execute its safe fallback teleport on the bound body");
                    }
                    pending.handle().cancel();
                    helper.assertTrue(!interrupted || pair.navigation().getPath() == external,
                            "Late stop must preserve the externally adopted path after rejected fallback");
                    pair.ship().discard();
                    pair.mount().discard();
                }
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_pending_rebind", timeoutTicks = 80)
    public static void pendingDetoursCannotSurviveLoadDismountOrVehicleReplacement(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (boolean fleeing : List.of(false, true)) {
                for (String boundary : List.of("shipLoad", "mountLoad", "dismount", "switch")) {
                    PendingDetour pending = pendingDetour(helper, fleeing);
                    Pair pair = pending.pair();
                    BlockPos target = pair.navigation().getTargetPos();
                    BasicEntityMount current = pair.mount();
                    if (boundary.endsWith("Load")) {
                        Entity loading = boundary.equals("shipLoad") ? pair.ship() : pair.mount();
                        CompoundTag saved = new CompoundTag();
                        if (loading == pair.ship()) {
                            pair.ship().addAdditionalSaveData(saved);
                            pair.ship().readAdditionalSaveData(saved);
                        } else {
                            pair.mount().addAdditionalSaveData(saved);
                            pair.mount().readAdditionalSaveData(saved);
                        }
                    } else {
                        pair.ship().stopRiding();
                        if (boundary.equals("switch")) {
                            current = GameTestEntities.open(helper).add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
                            GameTestEntities.removeAllGoalsEachTick(helper, current);
                            current.moveTo(pair.mount().position());
                            helper.assertTrue(helper.getLevel().addFreshEntity(current), "Replacement must register");
                            current.setHost(pair.ship());
                            helper.assertTrue(pair.ship().startRiding(current, true), "Ship must board the new body");
                        }
                    }
                    assertPendingEnded(helper, pending, target, boundary);
                    if (boundary.equals("dismount")) {
                        helper.assertTrue(pair.ship().startRiding(current, true), "Dismounted ship may board again");
                    }
                    pair.ship().setHealth(pair.ship().getMaxHealth());
                    MountedMovementHandle next = MountedMovementHandle.begin(current, MountedMovementToken.Origin.GUARD_GOAL);
                    helper.assertTrue(next != null && next.token().epoch() != pending.handle().token().epoch()
                                    && move(next, pair.second()), "A resolved new binding must issue under a fresh epoch");
                    Path adopted = current.getNavigation().getPath();
                    ShipMovementExecutor.stopMounted(pending.issuer(), pending.handle(), MovementReason.GOAL_STOPPED);
                    helper.assertTrue(current.getNavigation().getPath() == adopted && next.canContinue(),
                            "Pre-lifecycle detour stop must not touch the reloaded or replacement body's new path");
                }
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_pending_terminal", timeoutTicks = 80)
    public static void eitherEntityDeathOrRemovalEndsBothExecutorsPendingDetours(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (boolean fleeing : List.of(false, true)) {
                for (boolean shipEnds : List.of(false, true)) {
                    for (boolean removed : List.of(false, true)) {
                        PendingDetour pending = pendingDetour(helper, fleeing);
                        Pair pair = pending.pair();
                        BlockPos target = pair.navigation().getTargetPos();
                        net.minecraft.world.entity.LivingEntity ending = shipEnds ? pair.ship() : pair.mount();
                        if (removed) ending.remove(Entity.RemovalReason.DISCARDED);
                        else {
                            pair.ship().setStateFlag(ID.F.CanDrop, false);
                            ending.setHealth(0F);
                            ending.die(helper.getLevel().damageSources().generic());
                        }
                        helper.assertTrue(removed ? ending.isRemoved() : !ending.isAlive(),
                                "Selected lifecycle transition must actually end the selected entity");
                        assertPendingEnded(helper, pending, target, (shipEnds ? "ship" : "mount") + (removed ? "Remove" : "Death"));
                    }
                }
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_pending_dimension", timeoutTicks = 100)
    public static void realDimensionClonesCannotInheritEitherExecutorsPendingDetour(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            ServerLevel destination = helper.getLevel().getServer().getLevel(Level.NETHER);
            helper.assertTrue(destination != null && destination != helper.getLevel(), "Destination must differ");
            for (boolean fleeing : List.of(false, true)) {
                for (boolean shipTravels : List.of(false, true)) {
                    PendingDetour pending = pendingDetour(helper, fleeing);
                    Pair pair = pending.pair();
                    BlockPos target = pair.navigation().getTargetPos();
                    Entity source = shipTravels ? pair.ship() : pair.mount();
                    Vec3 arrival = new Vec3(source.getX(), 32D, source.getZ());
                    destination.getChunk(BlockPos.containing(arrival));
                    Entity moved = source.changeDimension(destination, new ITeleporter() {
                        @Override
                        public PortalInfo getPortalInfo(Entity entity, ServerLevel level, Function<ServerLevel, PortalInfo> vanilla) {
                            return new PortalInfo(arrival, Vec3.ZERO, 0F, 0F);
                        }

                        @Override
                        public Entity placeEntity(Entity entity, ServerLevel from, ServerLevel to, float yaw,
                                Function<Boolean, Entity> repositionEntity) {
                            return repositionEntity.apply(false);
                        }
                    });
                    if (moved != null) GameTestEntities.open(helper).add(moved);
                    helper.assertTrue(moved instanceof Mob && moved != source && source.isRemoved()
                                    && moved.level() == destination && moved.position().equals(arrival),
                            "Selected entity must really be cloned into the other dimension");
                    Mob clone = (Mob) moved;
                    Path clonePath = clone.getNavigation().getPath();
                    assertPendingEnded(helper, pending, target, shipTravels ? "shipDimension" : "mountDimension");
                    ShipMovementExecutor.continueDetour(clone);
                    ShipMovementExecutor.stopMounted(pending.issuer(), pending.handle(), MovementReason.GOAL_STOPPED);
                    helper.assertTrue(clone.getNavigation().getPath() == clonePath && clone.position().equals(arrival)
                                    && MountedMovementHandle.begin(clone, MountedMovementToken.Origin.GUARD_GOAL) == null,
                            "Clone must inherit neither a riding epoch nor its old detour, fallback or late stop");
                }
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_ship_load", timeoutTicks = 80)
    public static void sameShipLoadCancelsTheEpochBeforeNavigationTicks(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            MountedMovementHandle old = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(move(old, pair.first()), "Ship-load fixture must own a real path");
            pair.navigation().recomputePath();
            pair.navigation().recomputePath();
            CompoundTag saved = new CompoundTag();
            pair.ship().addAdditionalSaveData(saved);
            pair.ship().readAdditionalSaveData(saved);
            helper.assertTrue(pair.navigation().getPath() == null && !old.canIssue()
                            && pair.first().equals(pair.navigation().getTargetPos())
                            && MountedMovementHandle.matches(pair.ship(), pair.mount()),
                    "Same ship instance load cancels its old epoch without requiring another navigation tick");
            List<String> searches = new ArrayList<>();
            pair.navigation().recordSearches(searches);
            pair.navigation().recomputePath();
            helper.assertTrue(searches.isEmpty(), "Ship load must not forget the cancelled target");
            MountedMovementHandle next = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
            helper.assertTrue(next != null && next.token().epoch() != old.token().epoch() && move(next, pair.second()),
                    "Loaded command and resolved pair can issue under a new epoch");
            Path current = pair.navigation().getPath();
            ShipMovementExecutor.stopMounted(pair.mount(), old, MovementReason.GOAL_STOPPED);
            helper.assertTrue(pair.navigation().getPath() == current && next.canContinue(),
                    "Pre-load stop must not cancel the same instances' new epoch");
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_switch_body", timeoutTicks = 80)
    public static void lateStopsStayBoundToTheOldMountAfterSwitchingVehicles(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            for (boolean fleeing : List.of(false, true)) {
                Pair pair = stationaryPair(helper);
                registeredOwner(helper, pair);
                pair.ship().setStateMinor(ID.M.FleeHP, 35);
                pair.ship().setHealth(pair.ship().getMaxHealth() * (fleeing ? 0.25F : 1F));
                Mob issuer = fleeing ? pair.ship() : pair.mount();
                MountedMovementHandle old = MountedMovementHandle.begin(issuer, fleeing
                        ? MountedMovementToken.Origin.FLEE : MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(move(old, pair.first()), "Old vehicle must have an owned path before switching");
                BasicEntityMount replacement = entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
                replacement.moveTo(pair.mount().position());
                helper.assertTrue(helper.getLevel().addFreshEntity(replacement), "Replacement mount must register");
                replacement.setHost(pair.ship());
                pair.ship().stopRiding();
                helper.assertTrue(pair.ship().startRiding(replacement, true), "Ship must actually board the replacement");
                helper.assertTrue(pair.navigation().getPath() == null && !old.canIssue()
                                && pair.first().equals(pair.navigation().getTargetPos()),
                        "Switch cancels the old binding before its navigation ticks");
                List<String> oldSearches = new ArrayList<>();
                pair.navigation().recordSearches(oldSearches);
                pair.navigation().recomputePath();
                helper.assertTrue(oldSearches.isEmpty(), "Old body's cancelled target cannot revive after the switch");
                pair.ship().setHealth(pair.ship().getMaxHealth());
                MountedMovementHandle next = MountedMovementHandle.begin(replacement, MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(next != null && next.binding().body() == replacement
                                && next.binding().navigation() != old.binding().navigation()
                                && next.token().epoch() != old.token().epoch() && move(next, pair.second()),
                        "New body must receive a separate valid epoch and path");
                Path current = replacement.getNavigation().getPath();
                ShipMovementExecutor.stopMounted(issuer, old, MovementReason.GOAL_STOPPED);
                helper.assertTrue(replacement.getNavigation().getPath() == current && next.canContinue(),
                        "Late stop from either old issuer must never rediscover and stop the new vehicle");
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_death_boundary", timeoutTicks = 80)
    public static void eitherEntityDeathCancelsOwnedArtifactsWithoutALaterTick(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (boolean shipDies : List.of(false, true)) {
                Pair pair = stationaryPair(helper);
                MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(move(guard, pair.first()), "Death fixture must own a real path");
                pair.navigation().recomputePath();
                pair.navigation().recomputePath();
                net.minecraft.world.entity.LivingEntity dying = shipDies ? pair.ship() : pair.mount();
                pair.ship().setStateFlag(ID.F.CanDrop, false);
                dying.setHealth(0F);
                dying.die(helper.getLevel().damageSources().generic());
                assertEndedBinding(helper, pair, guard, "death of " + (shipDies ? "ship" : "mount"));
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_remove_boundary", timeoutTicks = 80)
    public static void eitherEntityRemovalCancelsOwnedArtifactsWithoutALaterTick(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            for (boolean shipRemoved : List.of(false, true)) {
                Pair pair = stationaryPair(helper);
                MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(move(guard, pair.first()), "Removal fixture must own a real path");
                pair.navigation().recomputePath();
                pair.navigation().recomputePath();
                Entity removed = shipRemoved ? pair.ship() : pair.mount();
                removed.remove(Entity.RemovalReason.DISCARDED);
                helper.assertTrue(removed.isRemoved(), "Fixture must actually remove the selected entity");
                assertEndedBinding(helper, pair, guard, "removal of " + (shipRemoved ? "ship" : "mount"));
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_dimension_boundary", timeoutTicks = 100)
    public static void eitherEntityDimensionCloneLeavesNoLiveOldRequest(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            ServerLevel destination = helper.getLevel().getServer().getLevel(Level.NETHER);
            helper.assertTrue(destination != null && destination != helper.getLevel(), "Different destination must exist");
            for (boolean shipTravels : List.of(false, true)) {
                Pair pair = stationaryPair(helper);
                MountedMovementHandle guard = MountedMovementHandle.begin(pair.mount(), MountedMovementToken.Origin.GUARD_GOAL);
                helper.assertTrue(move(guard, pair.first()), "Travel fixture must own a real path");
                pair.navigation().recomputePath();
                pair.navigation().recomputePath();
                Entity source = shipTravels ? pair.ship() : pair.mount();
                Vec3 arrival = new Vec3(source.getX(), 32D, source.getZ());
                destination.getChunk(BlockPos.containing(arrival));
                Entity moved = source.changeDimension(destination, new ITeleporter() {
                    @Override
                    public PortalInfo getPortalInfo(Entity entity, ServerLevel level,
                            Function<ServerLevel, PortalInfo> vanilla) {
                        return new PortalInfo(arrival, Vec3.ZERO, 0F, 0F);
                    }

                    @Override
                    public Entity placeEntity(Entity entity, ServerLevel from, ServerLevel to, float yaw,
                            Function<Boolean, Entity> repositionEntity) {
                        return repositionEntity.apply(false);
                    }
                });
                if (moved != null) entities.add(moved);
                helper.assertTrue(moved != null && moved != source && source.isRemoved()
                                && moved.level() == destination && moved.position().equals(arrival),
                        "Fixture must really clone the selected entity into the other dimension");
                assertEndedBinding(helper, pair, guard, "dimension travel of " + (shipTravels ? "ship" : "mount"));
                Mob clone = (Mob) moved;
                helper.assertTrue(MountedMovementHandle.begin(clone, MountedMovementToken.Origin.GUARD_GOAL) == null,
                        "A dimension clone without a resolved riding pair cannot inherit the old epoch");
                Path clonePath = clone.getNavigation().getPath();
                ShipMovementExecutor.stopMounted(pair.mount(), guard, MovementReason.GOAL_STOPPED);
                helper.assertTrue(clone.getNavigation().getPath() == clonePath,
                        "Old stop cannot touch the dimension clone's different navigation");
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_invalid_binding", timeoutTicks = 80)
    public static void emptyWrongHostAndUnindexedPairsCannotAcquireMountedRequests(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityMount empty = entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
            helper.assertTrue(MountedMovementHandle.begin(empty, MountedMovementToken.Origin.GUARD_GOAL) == null,
                    "An empty mount cannot open a request");
            Pair wrong = stationaryPair(helper);
            registeredOwner(helper, wrong);
            wrong.ship().setStateMinor(ID.M.FleeHP, 35);
            wrong.ship().setHealth(wrong.ship().getMaxHealth() * 0.25F);
            helper.assertTrue(ShipMovementGate.intent(wrong.ship()) instanceof MovementIntent.Flee
                            && ShipMovementGate.decision(wrong.mount()).get(MovementActivity.COMMANDED_MOVE)
                                    .reasons().contains(MovementInhibitReason.FLEEING),
                    "Correct indexed pair must supply a real Flee suppression control");
            BasicEntityShip other = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
            other.moveTo(wrong.ship().position());
            helper.assertTrue(helper.getLevel().addFreshEntity(other), "Other host must register");
            other.setOwnerUUID(wrong.ship().getOwnerUUID());
            other.setEntitySit(false);
            other.setStateMinor(ID.M.NumGrudge, 100_000);
            other.setStateFlag(ID.F.NoFuel, false);
            other.setStateMinor(ID.M.FleeHP, 35);
            other.setHealth(other.getMaxHealth() * 0.25F);
            var dimension = helper.getLevel().dimension().location();
            other.applyCommandState(new CommandIssuer.Waypoint(), new CommandStateOp.Apply(new ShipCommand.GuardPosition(
                    new DimensionKey(dimension.getNamespace(), dimension.getPath()),
                    new CommandPos(wrong.first().getX(), wrong.first().getY(), wrong.first().getZ()), false)));
            wrong.mount().setHost(other);
            helper.assertTrue(wrong.ship().getVehicle() == wrong.mount() && wrong.mount().getHost() == other
                            && ShipMovementGate.intent(other) instanceof MovementIntent.Flee
                            && ShipMovementGate.intent(wrong.mount()).isGuard()
                            && !MountedMovementHandle.matches(wrong.ship(), wrong.mount())
                            && MountedMovementHandle.begin(wrong.mount(), MountedMovementToken.Origin.GUARD_GOAL) == null
                            && !ShipMovementGate.decision(wrong.mount()).get(MovementActivity.COMMANDED_MOVE)
                                    .reasons().contains(MovementInhibitReason.FLEEING),
                    "Another ship's cached host must not borrow the passenger's Flee or binding");
            for (boolean shadowShip : List.of(false, true)) {
                Pair indexed = stationaryPair(helper);
                indexed.ship().stopRiding();
                BasicEntityShip ship = shadowShip
                        ? entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel())) : indexed.ship();
                BasicEntityMount body = shadowShip ? indexed.mount()
                        : entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
                Entity shadow = shadowShip ? ship : body;
                Entity original = shadowShip ? indexed.ship() : indexed.mount();
                shadow.setUUID(original.getUUID());
                shadow.moveTo(original.position());
                body.setHost(ship);
                helper.assertTrue(ship.startRiding(body, true) && body.isMovementHost(ship)
                                && shadow.isAlive() && !shadow.isRemoved()
                                && helper.getLevel().getEntity(shadow.getUUID()) == original && shadow != original,
                        "Only server-index identity, not UUID or structural pairing, must differ in this fixture");
                helper.assertTrue(!MountedMovementHandle.matches(ship, body)
                                && MountedMovementHandle.begin(ship, MountedMovementToken.Origin.GUARD_GOAL) == null
                                && MountedMovementHandle.begin(body, MountedMovementToken.Origin.GUARD_GOAL) == null,
                        "An unindexed same-UUID ship or body is not the server's registered entity");
            }
            helper.succeed();
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_mounted_different_levels", timeoutTicks = 100)
    public static void registeredEntitiesInDifferentLevelsCannotAcquireMountedRequests(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper);
            registeredOwner(helper, pair);
            pair.ship().setStateMinor(ID.M.FleeHP, 35);
            pair.ship().setHealth(pair.ship().getMaxHealth() * 0.25F);
            ServerLevel destination = helper.getLevel().getServer().getLevel(Level.NETHER);
            helper.assertTrue(destination != null && destination != pair.ship().level(), "Other level must exist");
            BasicEntityMount foreign = GameTestEntities.open(helper).add(ModEntities.MOUNT_BAH.get().create(destination));
            GameTestEntities.removeAllGoalsEachTick(helper, foreign);
            foreign.moveTo(pair.mount().getX(), 64D, pair.mount().getZ());
            net.minecraft.world.level.ChunkPos chunk = foreign.chunkPosition();
            net.minecraft.server.level.TicketType<Integer> ticket = net.minecraft.server.level.TicketType.create(
                    "shincolle_kai_mounted_foreign_fixture", Integer::compare);
            destination.getChunkSource().addRegionTicket(ticket, chunk, 2, foreign.getId());
            GameTestEntities.onCompletion(helper, () -> destination.getChunkSource().removeRegionTicket(
                    ticket, chunk, 2, foreign.getId()), "foreign fixture chunk release");
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) destination.getChunk(chunk.x + dx, chunk.z + dz);
            }
            helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                    destination.isPositionEntityTicking(foreign.blockPosition()), "Waiting for other-level entity indexing"))
                    .thenExecute(() -> {
                        helper.assertTrue(destination.addFreshEntity(foreign), "Other-level mount must register");
                        foreign.setHost(pair.ship());
                        pair.ship().stopRiding();
                        // Force riding builds the inconsistent boundary input; cleanup precedes any natural tick.
                        helper.assertTrue(pair.ship().startRiding(foreign, true), "Force riding must establish the foreign vehicle");
                        helper.assertTrue(foreign.isMovementHost(pair.ship()), "Foreign vehicle must retain the saved host identity");
                        helper.assertTrue(helper.getLevel().getEntity(pair.ship().getUUID()) == pair.ship(),
                                "Original level must still index the ship");
                        helper.assertTrue(destination.getEntity(foreign.getUUID()) == foreign,
                                "Other level must index the foreign vehicle");
                        helper.assertTrue(pair.ship().isAlive() && foreign.isAlive(),
                                "Both different-level entities must be alive: ship=" + pair.ship().isAlive()
                                        + ", mount=" + foreign.isAlive() + ", removed=" + foreign.isRemoved());
                        helper.assertTrue(!MountedMovementHandle.matches(pair.ship(), foreign)
                                        && MountedMovementHandle.begin(pair.ship(), MountedMovementToken.Origin.FLEE) == null
                                        && MountedMovementHandle.begin(foreign, MountedMovementToken.Origin.GUARD_GOAL) == null
                                        && !ShipMovementGate.decision(foreign).get(MovementActivity.COMMANDED_MOVE)
                                                .reasons().contains(MovementInhibitReason.FLEEING),
                                "Different-level pair must neither acquire a request nor add mounted Flee suppression");
                        pair.ship().stopRiding();
                        helper.succeed();
                    });
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    @GameTest(template = "arena", batch = "isolated_untracked_recompute_control", timeoutTicks = 100)
    public static void untrackedReservationsMatchVanillaTimingTargetsAndSearchCalls(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            // The body is deliberately unregistered: neither its own navigation nor the control ticks naturally.
            BasicEntityMount body = GameTestEntities.open(helper).add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
            for (int x = 2; x <= 14; x++) {
                for (int z = 2; z <= 14; z++) {
                    helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
                    for (int y = 1; y <= 4; y++) helper.setBlock(new BlockPos(x, y, z), Blocks.AIR);
                }
            }
            body.moveTo(helper.absoluteVec(new Vec3(5.5D, 1D, 5.5D)));
            ShipPathNavigation tested = (ShipPathNavigation) body.getNavigation();
            VanillaRecomputeControl control = new VanillaRecomputeControl(body, helper.getLevel());
            List<String> searches = new ArrayList<>();
            tested.recordSearches(searches);
            BlockPos first = helper.absolutePos(new BlockPos(11, 1, 5));
            BlockPos second = helper.absolutePos(new BlockPos(5, 1, 11));
            helper.assertTrue(helper.getLevel().getEntity(body.getUUID()) == null
                            && body.getNavigation() == tested && helper.getLevel().getGameTime() > 20L,
                    "Unregistered body must retain its real navigation; the reference is never installed");
            helper.assertTrue(tested.moveTo(first.getX(), first.getY(), first.getZ(), 1D)
                            && control.moveTo(first.getX(), first.getY(), first.getZ(), 1D),
                    "Both ordinary, untracked controls must issue on the dry flat platform");
            tested.recomputePath();
            control.recomputePath();
            helper.assertTrue(searches.size() == 2 && control.searches == 2, "Immediate recompute searches once each");
            long reservedAt = helper.getLevel().getGameTime();
            tested.recomputePath();
            control.recomputePath();
            tested.recomputePath();
            control.recomputePath();
            helper.assertTrue(tested.createPath(second, 1) != null && control.createPath(second, 1) != null,
                    "External search must replace both current targets while the reservation remains pending");
            tested.stop();
            control.stop();
            helper.assertTrue(searches.size() == 3 && control.searches == 3 && tested.getPath() == null
                            && control.getPath() == null && second.equals(tested.getTargetPos())
                            && second.equals(control.getTargetPos()), "Ordinary stop keeps current target and reservation");
            helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                    helper.getLevel().getGameTime() - reservedAt >= 20L, "Waiting for the strict recompute boundary"))
                    .thenExecute(() -> {
                        helper.assertTrue(helper.getLevel().getGameTime() - reservedAt == 20L,
                                "Fixture must sample the exact non-executing boundary");
                        tested.tick();
                        control.tick();
                        helper.assertTrue(searches.size() == 3 && control.searches == 3
                                        && tested.getPath() == null && control.getPath() == null,
                                "Neither navigation may search at elapsed 20");
                    }).thenIdle(1).thenExecute(() -> {
                        helper.assertTrue(helper.getLevel().getGameTime() - reservedAt == 21L,
                                "Fixture must sample the first executing tick");
                        tested.tick();
                        control.tick();
                        helper.assertTrue(searches.size() == 4 && control.searches == 4
                                        && tested.getPath() != null && control.getPath() != null
                                        && tested.getPath().canReach() && control.getPath().canReach()
                                        && tested.getPath().sameAs(control.getPath())
                                        && second.equals(tested.getPath().getTarget())
                                        && second.equals(control.getPath().getTarget()),
                                "First eligible tick searches once toward the current target with the vanilla result");
                        tested.tick();
                        control.tick();
                        helper.assertTrue(searches.size() == 4 && control.searches == 4,
                                "Consumed reservation cannot add another search at the same world time");
                        helper.succeed();
                    });
        }, new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 11.5D));
    }

    private static void naturalFleeCycle(GameTestHelper helper, boolean entityGuard) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Pair pair = stationaryPair(helper, false);
            BasicEntityShip ship = pair.ship();
            BasicEntityMount mount = pair.mount();
            FakePlayer owner = registeredOwner(helper, pair);
            Mob guarded = GameTestEntities.open(helper).add(net.minecraft.world.entity.EntityType.COW.create(helper.getLevel()));
            guarded.setNoAi(true);
            guarded.setInvulnerable(true);
            guarded.moveTo(Vec3.atBottomCenterOf(pair.first()));
            helper.assertTrue(helper.getLevel().addFreshEntity(guarded), "Guarded entity must register");
            ship.setStateFlag(ID.F.PickItem, false);
            ship.setStateMinor(ID.M.FleeHP, 35);
            ship.setStateMinor(ID.M.FollowMin, 1);
            ship.setStateMinor(ID.M.FollowMax, 2);
            ship.setStateMinor(ID.M.FormatType, 0);
            ShipFleeGoal[] flee = {null};
            ShipGuardingGoal[] guard = {null};
            boolean[] staying = {false};
            Consumer<LivingEvent.LivingTickEvent> keepOwnerBesideShip = event -> {
                if (staying[0] && event.getEntity() == ship) owner.moveTo(ship.getX() - 1D, ship.getY(), ship.getZ());
            };
            MinecraftForge.EVENT_BUS.addListener(keepOwnerBesideShip);
            GameTestEntities.onCompletion(helper, () -> MinecraftForge.EVENT_BUS.unregister(keepOwnerBesideShip),
                    "natural FleeStay positioning cleanup");
            GameTestEntities.removeGoalsEachTick(helper, ship, goal -> {
                if (goal instanceof ShipFleeGoal current) flee[0] = current;
                return goal instanceof ShipWanderGoal;
            });
            GameTestEntities.removeGoalsEachTick(helper, mount, goal -> {
                if (goal instanceof ShipGuardingGoal current) guard[0] = current;
                return goal instanceof ShipWanderGoal;
            });
            MovementOrder[] order = {null};
            int[] changedAt = {0};
            helper.startSequence().thenWaitUntil(() -> helper.assertTrue(ship.tickCount >= 24,
                    "Waiting for final natural goal registration"))
                    .thenExecute(() -> {
                        Vec3 start = MovementPlanParityGameTests.ground(helper, new Vec3(5.5D, 0D, 5.5D));
                        Vec3 destination = MovementPlanParityGameTests.ground(helper,
                                new Vec3(entityGuard ? 19.5D : 11.5D, 0D, 5.5D));
                        mount.teleportTo(start.x, start.y, start.z);
                        owner.moveTo(start.x - 5D, ship.getY(), start.z);
                        guarded.moveTo(destination);
                        var location = helper.getLevel().dimension().location();
                        ShipCommand command = entityGuard ? new ShipCommand.GuardEntity(
                                com.lulan.shincolle.ai.command.ShipCommandStateAdapter.handle(guarded))
                                : new ShipCommand.Move(new DimensionKey(location.getNamespace(), location.getPath()),
                                        new CommandPos(BlockPos.containing(destination).getX(), BlockPos.containing(destination).getY(),
                                                BlockPos.containing(destination).getZ()), true);
                        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()), new CommandStateOp.Apply(command));
                        order[0] = ship.getCommandState().movement();
                        helper.assertTrue((entityGuard ? order[0] instanceof MovementOrder.GuardEntity
                                        : order[0] instanceof MovementOrder.MoveTo)
                                        && MountedMovementHandle.matches(ship, mount) && ship.getOwner() == owner
                                        && ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel)
                                        && ship.getStateMinor(ID.M.FleeHP) == 35 && ship.getHealth() / ship.getMaxHealth() > 0.35F,
                                "Natural cycle must start with its own order and a healthy, fueled, resolved pair");
                    }).thenWaitUntil(() -> helper.assertTrue(mount.shipMovementExecutor().last()
                            .filter(request -> request.tick() >= 24 && request.step().reason() == MovementReason.GUARD).isPresent()
                            && !mount.getNavigation().isDone(), "Waiting for natural execution of the initial order"))
                    .thenExecute(() -> {
                        changedAt[0] = ship.tickCount;
                        ship.setHealth(ship.getMaxHealth() * 0.25F);
                    }).thenWaitUntil(() -> helper.assertTrue(ship.shipMovementExecutor().last()
                            .filter(request -> request.tick() >= changedAt[0]
                                    && request.step().reason() == MovementReason.FLEE_TO_OWNER).isPresent(),
                            "Waiting for natural mounted Flee issuance"))
                    .thenExecute(() -> {
                        staying[0] = true;
                        owner.moveTo(ship.getX() - 1D, ship.getY(), ship.getZ());
                        helper.assertTrue(ship.distanceToSqr(owner) <= 6D, "Fake owner must really enter FleeStay range");
                    }).thenIdle(6).thenExecute(() -> {
                        helper.assertTrue(flee[0] != null && guard[0] != null
                                        && ShipMovementGate.intent(ship) instanceof MovementIntent.Flee
                                        && ship.distanceToSqr(owner) <= 6D && !flee[0].canContinueToUse()
                                        && !guard[0].canUse() && mount.getNavigation().getPath() == null
                                        && ship.getCommandState().movement().equals(order[0]),
                                "Natural FleeStay must stop both paths without arriving or losing the initial order");
                        if (entityGuard) {
                            var range = com.lulan.shincolle.ai.domain.movement.GuardMovePlanner.range(false, true, false,
                                    ship.getStateMinor(ID.M.FollowMin), ship.getStateMinor(ID.M.FollowMax), mount.getBbWidth());
                            helper.assertTrue(mount.distanceToSqr(guarded) > range.maxSq(),
                                    "Recovery fixture must still require guard movement beyond its normal outer range");
                        }
                        staying[0] = false;
                        changedAt[0] = mount.tickCount;
                        ship.setHealth(ship.getMaxHealth());
                    }).thenWaitUntil(() -> helper.assertTrue(mount.shipMovementExecutor().last()
                            .filter(request -> request.tick() > changedAt[0] && request.step().reason() == MovementReason.GUARD)
                            .isPresent() && !mount.getNavigation().isDone()
                            && ship.getCommandState().movement().equals(order[0]),
                            "Recovery must naturally resume the same guarded entity or temporary move: now="
                                    + mount.tickCount + ", released=" + changedAt[0] + ", last="
                                    + mount.shipMovementExecutor().last() + ", intent=" + ShipMovementGate.intent(mount)
                                    + ", permission=" + ShipMovementGate.decision(mount).get(MovementActivity.COMMANDED_MOVE)
                                    + ", sameOrder=" + ship.getCommandState().movement().equals(order[0])
                                    + ", guarded=" + (mount.getGuardedEntity() == guarded) + ", distanceSq="
                                    + mount.distanceToSqr(guarded) + ", mount=" + mount.position() + ", target="
                                    + guarded.position() + ", pathDone=" + mount.getNavigation().isDone())).thenSucceed();
        }, new Vec3(0.5D, 1D, 5.5D), new Vec3(5.5D, 1D, 5.5D), new Vec3(11.5D, 1D, 5.5D),
                new Vec3(5.5D, 1D, 11.5D), new Vec3(19.5D, 1D, 5.5D));
    }

    private record PendingDetour(Pair pair, Mob issuer, MountedMovementHandle handle, MovementPoint center,
                                 List<String> searches, List<String> calls) { }

    /** A real first partial search, retaining an owned path while the bound executor waits for its next tick. */
    private static PendingDetour pendingDetour(GameTestHelper helper, boolean fleeing) {
        Pair pair = stationaryPair(helper);
        Vec3 ground = MovementPlanParityGameTests.ground(helper, new Vec3(5.5D, 0D, 5.5D));
        pair.ship().moveTo(ground);
        pair.mount().moveTo(ground);
        registeredOwner(helper, pair);
        pair.ship().setStateMinor(ID.M.FleeHP, 35);
        pair.ship().setHealth(pair.ship().getMaxHealth() * (fleeing ? 0.25F : 1F));
        Mob issuer = fleeing ? pair.ship() : pair.mount();
        MovementBody body = fleeing ? MovementBody.VEHICLE : MovementBody.SELF;
        MountedMovementHandle handle = MountedMovementHandle.begin(issuer, fleeing
                ? MountedMovementToken.Origin.FLEE : MountedMovementToken.Origin.GUARD_GOAL);
        helper.assertTrue(handle != null && handle.canIssue() && move(handle, new BlockPos(pair.second().getX(),
                        BlockPos.containing(ground).getY(), pair.second().getZ())), "Pending fixture must first own a real path");
        Path retained = pair.navigation().getPath();
        helper.assertTrue(retained != null && retained.canReach(), "Retained path must actually reach its original target");
        MovementPoint center = new MovementPoint(pair.first().getX() + 0.5D, ground.y, pair.first().getZ() + 0.5D);
        List<BlockPos> candidates = StuckDetector.detourPoints(center).stream()
                .map(point -> BlockPos.containing(point.x(), point.y(), point.z())).toList();
        boolean[] proven = pair.navigation().provenUnreachable(candidates);
        helper.assertTrue(candidates.stream().allMatch(helper.getLevel()::hasChunkAt) && !proven[0] && !proven[1],
                "Grounded pending fixture must retain real, loaded searchable candidates");
        var location = helper.getLevel().dimension().location();
        MovementStep.Teleport fallback = new MovementStep.Teleport(body, center, MovementReason.FLEE_TO_OWNER,
                new DimensionKey(location.getNamespace(), location.getPath()));
        List<String> searches = new ArrayList<>();
        List<String> calls = new ArrayList<>();
        pair.navigation().recordSearches(searches);
        pair.navigation().recordCalls(calls);
        pair.navigation().setMaxVisitedNodesMultiplier(0.001F);
        PathOutcome outcome = ShipMovementExecutor.runMounted(issuer, MovementPlan.of(new MovementStep.PathTo(body,
                new MovementTarget.Around(center), 1D, MovementReason.STUCK_DETOUR, Optional.of(fallback))), handle);
        pair.navigation().resetMaxVisitedNodesMultiplier();
        helper.assertTrue(outcome == PathOutcome.ISSUED && searches.size() == 1 && searches.get(0).endsWith("=partial")
                        && calls.isEmpty() && pair.navigation().getPath() == retained && handle.canContinue(),
                "Fixture must really leave a pending detour on the selected executor: fleeing=" + fleeing
                        + ", outcome=" + outcome + ", searches=" + searches + ", calls=" + calls);
        return new PendingDetour(pair, issuer, handle, center, searches, calls);
    }

    private static void assertPendingEnded(GameTestHelper helper, PendingDetour pending, BlockPos target, String boundary) {
        Pair pair = pending.pair();
        helper.assertTrue(!pending.handle().canIssue() && !pending.handle().canContinue()
                        && pair.navigation().getPath() == null && target.equals(pair.navigation().getTargetPos()),
                "Lifecycle must synchronously cancel the bound path and pending continuation: " + boundary);
        Vec3 position = pair.mount().position();
        int searched = pending.searches().size();
        int called = pending.calls().size();
        for (int i = 0; i < 20; i++) {
            pending.issuer().tickCount++;
            ShipMovementExecutor.continueDetour(pending.issuer());
        }
        pair.navigation().recomputePath();
        helper.assertTrue(pending.searches().size() == searched && pending.calls().size() == called
                        && pair.navigation().getPath() == null && pair.mount().position().equals(position),
                "Ended detour must neither search, revive the target, assign a path nor fallback teleport: " + boundary);
    }

    private static void assertEndedBinding(GameTestHelper helper, Pair pair, MountedMovementHandle old, String boundary) {
        helper.assertTrue(pair.navigation().getPath() == null && pair.first().equals(pair.navigation().getTargetPos())
                        && !old.canIssue() && !old.canContinue(),
                "Owned path and continuation must end synchronously at " + boundary);
        List<String> searches = new ArrayList<>();
        pair.navigation().recordSearches(searches);
        pair.navigation().recomputePath();
        helper.assertTrue(searches.isEmpty() && pair.navigation().getPath() == null,
                "Cancelled target cannot be regenerated after " + boundary);
        old.cancel();
    }

    /** Standalone vanilla scheduling reference on dry land, never substituted for a mob's navigation. */
    private static final class VanillaRecomputeControl extends AmphibiousPathNavigation {
        private int searches;

        private VanillaRecomputeControl(Mob mob, Level level) {
            super(mob, level);
        }

        @Override
        protected Path createPath(Set<BlockPos> targets, int regionOffset, boolean upward, int reach, float range) {
            this.searches++;
            return super.createPath(targets, regionOffset, upward, reach, range);
        }
    }

    private static FakePlayer registeredOwner(GameTestHelper helper, Pair pair) {
        FakePlayer owner = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "mounted_boundary_owner"));
        owner.moveTo(Vec3.atBottomCenterOf(pair.second()));
        helper.getLevel().addNewPlayer(owner);
        GameTestEntities.onCompletion(helper, () -> helper.getLevel().removePlayerImmediately(owner,
                Entity.RemovalReason.DISCARDED), "boundary owner cleanup");
        pair.ship().setOwnerUUID(owner.getUUID());
        helper.assertTrue(pair.ship().getOwner() == owner && pair.ship().distanceToSqr(owner) > 6D
                        && pair.ship().distanceToSqr(owner) < 3600D,
                "Boundary fixture owner must resolve within walking Flee range");
        return owner;
    }

    private record Pair(BasicEntityShip ship, BasicEntityMount mount, ShipPathNavigation navigation,
                        BlockPos first, BlockPos second) { }

    /** Navigation-boundary tests deliberately keep both bodies stationary, not their selectors. */
    private static Pair stationaryPair(GameTestHelper helper) {
        return stationaryPair(helper, true);
    }

    private static Pair stationaryPair(GameTestHelper helper, boolean removeAllGoals) {
        GameTestEntities entities = GameTestEntities.open(helper);
        BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
        BasicEntityMount mount = entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
        if (removeAllGoals) {
            GameTestEntities.removeAllGoalsEachTick(helper, ship);
            GameTestEntities.removeAllGoalsEachTick(helper, mount);
        }
        ship.setEntitySit(false);
        ship.setStateMinor(ID.M.NumGrudge, 100_000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.calcShipAttributes(31, false);
        ship.setHealth(ship.getMaxHealth());
        ship.setInvulnerable(true);
        Vec3 start = helper.absoluteVec(new Vec3(5.5D, 1D, 5.5D));
        ship.moveTo(start);
        mount.moveTo(start);
        helper.getLevel().addFreshEntity(ship);
        helper.getLevel().addFreshEntity(mount);
        mount.setHost(ship);
        helper.assertTrue(ship.startRiding(mount, true), "Ship must ride its registered saved host");
        BlockPos first = helper.absolutePos(new BlockPos(11, 1, 5));
        BlockPos second = helper.absolutePos(new BlockPos(5, 1, 11));
        var dimension = helper.getLevel().dimension().location();
        ship.applyCommandState(new CommandIssuer.Waypoint(), new CommandStateOp.Apply(new ShipCommand.GuardPosition(
                new DimensionKey(dimension.getNamespace(), dimension.getPath()),
                new CommandPos(first.getX(), first.getY(), first.getZ()), false)));
        helper.assertTrue(MountedMovementHandle.matches(ship, mount), "Both registered entities and saved HostUUID must agree");
        return new Pair(ship, mount, (ShipPathNavigation) mount.getNavigation(), first, second);
    }

    private static boolean move(MountedMovementHandle handle, BlockPos target) {
        return handle != null && handle.binding().navigation().withMountedRequest(handle,
                () -> handle.binding().navigation().moveTo(target.getX(), target.getY(), target.getZ(), 1D), false);
    }
}
