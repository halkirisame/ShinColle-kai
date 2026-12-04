package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.PointerItem;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PointerSingleModeGameTests {

    private static final int TEAM_ID = 0;
    /** Corners of the area where the synchronous fixtures place the admiral, ships and targets. */
    private static final Vec3[] FIXTURE_CORNERS = {
            new Vec3(1.5D, 2D, 1.5D), new Vec3(10.5D, 2D, 1.5D),
            new Vec3(1.5D, 2D, 4.5D), new Vec3(10.5D, 2D, 4.5D)};

    private PointerSingleModeGameTests() {
    }

    @GameTest(template = "arena")
    public static void singleModeAffectsOnlyLowestSelectedRealShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "single_first", 21)) {
                verifySingleModeAffectsOnlyLowestSelectedRealShip(helper, context);
            }
        });
    }

    static void verifySingleModeAffectsOnlyLowestSelectedRealShip(
            GameTestHelper helper, TestContext context) {
        BasicEntityShip first = addShip(context, 1, 2101, new Vec3(4.5D, 2D, 1.5D));
        BasicEntityShip second = addShip(context, 3, 2103, new Vec3(6.5D, 2D, 1.5D));
        BasicEntityShip third = addShip(context, 5, 2105, new Vec3(8.5D, 2D, 1.5D));
        select(context.capa(), 1, 3, 5);

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetSitting,
                new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, second.getId()}),
                "handleSetSitting", context.player());

        helper.assertTrue(first.isOrderedToSit(),
                "Single mode did not affect the lowest selected real ship.");
        helper.assertTrue(!second.isOrderedToSit() && !third.isOrderedToSit(),
                "Single mode affected a selected ship after the lowest selected real slot.");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void singleModeOutOfRangeFirstShipDoesNotFallBack(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "single_range", 22)) {
                verifySingleModeOutOfRangeFirstShipDoesNotFallBack(helper, context);
            }
        });
    }

    static void verifySingleModeOutOfRangeFirstShipDoesNotFallBack(
            GameTestHelper helper, TestContext context) {
        Vec3 playerPos = context.player().position();
        BasicEntityShip first = addShip(context, 0, 2200,
                new Vec3(playerPos.x, playerPos.y + 65D, playerPos.z), false);
        BasicEntityShip second = addShip(context, 2, 2202, new Vec3(5.5D, 2D, 1.5D));
        BasicEntityShip third = addShip(context, 4, 2204, new Vec3(7.5D, 2D, 1.5D));
        select(context.capa(), 0, 2, 4);
        Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.AttackTarget,
                new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, target.getId()}),
                "handleAttackTarget", context.player());

        helper.assertTrue(first.getTarget() == null && second.getTarget() == null && third.getTarget() == null,
                "Single mode fell back after the lowest selected real ship was out of range.");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void singleModeSkipsSelectedSlotWithoutRealShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "single_missing", 23)) {
                verifySingleModeSkipsSelectedSlotWithoutRealShip(helper, context);
            }
        });
    }

    static void verifySingleModeSkipsSelectedSlotWithoutRealShip(
            GameTestHelper helper, TestContext context) {
        context.capa().setTeamMember(TEAM_ID, 0, 2300);
        context.capa().setTeamSID(TEAM_ID, 0, -1);
        context.capa().setShipSelected(TEAM_ID, 0, true);
        BasicEntityShip ship = addShip(context, 2, 2302, new Vec3(5.5D, 2D, 1.5D));
        context.capa().setShipSelected(TEAM_ID, 2, true);
        Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.GuardEntity,
                new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, target.getId()}),
                "handleGuardEntity", context.player());

        helper.assertTrue(ship.getGuardedEntity() == target,
                "Single mode did not advance past a selected slot without a real ship.");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void groupModeAffectsEverySelectedShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "group", 24)) {
                verifyGroupModeAffectsEverySelectedShip(helper, context);
            }
        });
    }

    static void verifyGroupModeAffectsEverySelectedShip(GameTestHelper helper, TestContext context) {
        BasicEntityShip first = addShip(context, 0, 2400, new Vec3(4.5D, 2D, 1.5D));
        BasicEntityShip second = addShip(context, 2, 2402, new Vec3(6.5D, 2D, 1.5D));
        BasicEntityShip third = addShip(context, 4, 2404, new Vec3(8.5D, 2D, 1.5D));
        select(context.capa(), 0, 2, 4);
        BlockPos destination = helper.absolutePos(new BlockPos(9, 2, 4));

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetMove,
                new int[]{context.player().getId(), 0, PointerItem.MODE_GROUP, 1,
                        destination.getX(), destination.getY(), destination.getZ()}),
                "handleSetMove", context.player());

        assertGuardDestination(helper, first, destination, "first selected group ship");
        assertGuardDestination(helper, second, destination, "second selected group ship");
        assertGuardDestination(helper, third, destination, "third selected group ship");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void formationModeAffectsWholeTeamWithoutSelection(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "formation", 25)) {
                verifyFormationModeAffectsWholeTeamWithoutSelection(helper, context);
            }
        });
    }

    static void verifyFormationModeAffectsWholeTeamWithoutSelection(
            GameTestHelper helper, TestContext context) {
        BasicEntityShip first = addShip(context, 0, 2500, new Vec3(4.5D, 2D, 1.5D));
        BasicEntityShip second = addShip(context, 2, 2502, new Vec3(6.5D, 2D, 1.5D));
        BasicEntityShip third = addShip(context, 4, 2504, new Vec3(8.5D, 2D, 1.5D));

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetSitting,
                new int[]{context.player().getId(), 0, PointerItem.MODE_FORMATION, second.getId()}),
                "handleSetSitting", context.player());

        helper.assertTrue(first.isOrderedToSit() && second.isOrderedToSit() && third.isOrderedToSit(),
                "Formation mode did not affect the whole team when no ships were selected.");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void singleModeOtherDimensionFirstShipDoesNotFallBack(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "single_dimension", 26)) {
                verifySingleModeOtherDimensionFirstShipDoesNotFallBack(helper, context);
            }
        });
    }

    static void verifySingleModeOtherDimensionFirstShipDoesNotFallBack(
            GameTestHelper helper, TestContext context) {
        ServerLevel otherLevel = context.level().getServer().getLevel(Level.NETHER);
        if (otherLevel == null) {
            throw new AssertionError("Nether level is unavailable for pointer dimension test.");
        }

        BasicEntityShip remote = context.entities().add(ModEntities.BB_KONGOU.get().create(otherLevel));
        if (remote == null) {
            throw new AssertionError("Failed to create remote-dimension ship.");
        }
        remote.setNoAi(true);
        remote.setPlayerUID(context.capa().getPlayerUID());
        int remoteUid = 260000 + remote.getId();
        remote.setShipUID(remoteUid);
        remote.moveTo(0.5D, 64D, 0.5D, 0F, 0F);
        if (!otherLevel.addFreshEntity(remote)) {
            throw new AssertionError("Failed to add remote-dimension ship.");
        }
        ServerDataManager.updateShipID(remote);
        context.capa().setTeamMember(TEAM_ID, 0, remoteUid);
        context.capa().setTeamSID(TEAM_ID, 0, remote.getId());
        context.capa().setShipSelected(TEAM_ID, 0, true);

        BasicEntityShip local = addShip(context, 2, 2602, new Vec3(5.5D, 2D, 1.5D));
        context.capa().setShipSelected(TEAM_ID, 2, true);
        Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.AttackTarget,
                new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, target.getId()}),
                "handleAttackTarget", context.player());

        boolean localUntargeted = local.getTarget() == null;
        ServerDataManager.removeShipData(remoteUid);
        helper.assertTrue(localUntargeted,
                "Single mode fell back to a local ship after the first selected ship was in another dimension.");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void marriageRingLivingEntityHookPerformsWedding(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "marriage_hook", 27)) {
                verifyMarriageRingLivingEntityHookPerformsWedding(helper, context);
            }
        });
    }

    private static void verifyMarriageRingLivingEntityHookPerformsWedding(
            GameTestHelper helper, TestContext context) {
        BasicEntityShip ship = addShip(context, 0, 2700, new Vec3(4.5D, 2D, 1.5D));
        ItemStack ring = new ItemStack(ModItems.MARRIAGE_RING.get(), 64);
        helper.assertTrue(ring.getMaxStackSize() == 64 && ring.getCount() == 64,
                "Marriage ring stack limit fixture failed.");
        context.player().setItemInHand(InteractionHand.MAIN_HAND, ring);
        context.player().setShiftKeyDown(true);

        InteractionResult result = ring.interactLivingEntity(
                context.player(), ship, InteractionHand.MAIN_HAND);

        helper.assertTrue(result.consumesAction(),
                "Marriage ring living-entity hook did not consume a valid wedding interaction.");
        helper.assertTrue(ship.getStateFlag(com.lulan.shincolle.reference.ID.F.IsMarried),
                "Marriage ring living-entity hook did not marry the owned ship.");
        helper.assertTrue(context.capa().getMarriageNum() == 1,
                "Marriage ring living-entity hook did not increment the admiral marriage count.");
        helper.assertTrue(ring.getCount() == 63, "Wedding did not consume exactly one ring from the stack.");
        ring.interactLivingEntity(context.player(), ship, InteractionHand.MAIN_HAND);
        helper.assertTrue(ring.getCount() == 63 && context.capa().getMarriageNum() == 1,
                "A second wedding consumed a ring or changed the marriage count.");
        helper.succeed();
    }

    @GameTest(template = "arena", timeoutTicks = 240)
    public static void plainMoveReleasesDestinationAndRestoresFollow(GameTestHelper helper) {
        verifyArrivalCommand(helper, false, false, 28);
    }

    @GameTest(template = "arena", timeoutTicks = 240)
    public static void shiftGuardRetainsDestinationAfterArrival(GameTestHelper helper) {
        verifyArrivalCommand(helper, true, false, 29);
    }

    @GameTest(template = "arena", timeoutTicks = 240)
    public static void entityGuardSurvivesCompletedPath(GameTestHelper helper) {
        verifyArrivalCommand(helper, false, true, 30);
    }

    private static void verifyArrivalCommand(GameTestHelper helper, boolean persistent,
                                             boolean entityGuard, int id) {
        // The arena's implicit ground is below relative Y=0. Build the floor whose
        // top actually matches the commanded feet Y=1 instead of guessing its height.
        for (int x = 2; x <= 11; x++) {
            for (int z = 2; z <= 8; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        TestContext context = createContext(helper, "arrival_" + id, id);
        BasicEntityShip ship = addShip(context, 0, 2800 + id, new Vec3(4.5D, 1D, 4.5D));
        select(context.capa(), 0);
        ship.calcShipAttributes(31, false);
        ship.setStateMinor(com.lulan.shincolle.reference.ID.M.NumGrudge, 1000);
        ship.setStateMinor(com.lulan.shincolle.reference.ID.M.FollowMin, 0);
        ship.setStateMinor(com.lulan.shincolle.reference.ID.M.FollowMax, 0);
        ship.setStateFlag(com.lulan.shincolle.reference.ID.F.PassiveAI, true);
        if (entityGuard) {
            ship.setStateFlag(com.lulan.shincolle.reference.ID.F.PickItem, false);
        }
        BlockPos destination = helper.absolutePos(new BlockPos(9, 1, 4));
        boolean[] reached = {false};
        boolean[] guardRanBeforeArrival = {false};
        Zombie[] guardTarget = {null};
        boolean[] hadPath = {false};
        String[] firstNull = {null};
        // Commands are issued after the entity's tick-16 deferred AI registration.
        helper.runAtTickTime(25, () -> {
            helper.assertTrue(ship.tickCount > 16,
                    "Arrival command fixture issued commands before deferred AI registration");
            ship.goalSelector.removeAllGoals(goal -> goal instanceof com.lulan.shincolle.ai.ShipWanderGoal);
            // Discard any wandering path or motion from before the deferred registration.
            ship.getNavigation().stop();
            Vec3 start = helper.absoluteVec(new Vec3(4.5D, 1D, 4.5D));
            ship.moveTo(start.x, start.y, start.z, 0F, 0F);
            ship.setDeltaMovement(Vec3.ZERO);
            if (entityGuard) {
                Zombie target = addTarget(context, new Vec3(9.5D, 1D, 4.5D));
                guardTarget[0] = target;
                target.setInvulnerable(true);
                helper.assertTrue(!ship.getStateFlag(com.lulan.shincolle.reference.ID.F.PickItem),
                        "Entity guard fixture must disable item pickup");
                helper.assertTrue(ship.getStateMinor(com.lulan.shincolle.reference.ID.M.FormatType) == 0,
                        "Entity guard fixture must not have a formation");
                double startRange = ship.getStateMinor(com.lulan.shincolle.reference.ID.M.FollowMax)
                        + ship.getBbWidth() * 0.75D;
                helper.assertTrue(ship.distanceToSqr(target) > startRange * startRange,
                        "Entity guard target must be outside the guard start range: distanceSq="
                                + ship.distanceToSqr(target) + ", startRange=" + startRange);
            }
            helper.assertTrue(ship.getStateMinor(com.lulan.shincolle.reference.ID.M.FollowMin) == 0
                            && ship.getStateMinor(com.lulan.shincolle.reference.ID.M.FollowMax) == 0,
                    "Arrival command fixture must have zero follow distances");
            helper.assertTrue(ship.getStateMinor(com.lulan.shincolle.reference.ID.M.NumGrudge) > 0
                            && !ship.getStateFlag(com.lulan.shincolle.reference.ID.F.NoFuel),
                    "Arrival command fixture must have fuel");
            for (var goal : ship.goalSelector.getAvailableGoals()) {
                helper.assertTrue(!(goal.getGoal() instanceof com.lulan.shincolle.ai.ShipWanderGoal),
                        "Arrival command fixture still has a wander goal");
            }
            invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetMove,
                    new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, 1,
                            destination.getX(), destination.getY(), destination.getZ(), persistent ? 0 : 1}),
                    "handleSetMove", context.player());
            if (entityGuard) {
                invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.GuardEntity,
                        new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, guardTarget[0].getId()}),
                        "handleGuardEntity", context.player());
            }
        });
        helper.onEachTick(() -> {
            var path = ship.getNavigation().getPath();
            if (entityGuard && guardTarget[0] != null && !reached[0]) {
                for (var goal : ship.goalSelector.getAvailableGoals()) {
                    if (goal.isRunning()
                            && goal.getGoal() instanceof com.lulan.shincolle.ai.ShipGuardingGoal) {
                        guardRanBeforeArrival[0] = true;
                    }
                }
            }
            if (entityGuard && guardTarget[0] != null && path == null && firstNull[0] == null) {
                firstNull[0] = "tick=" + ship.tickCount + ", hadPath=" + hadPath[0]
                        + ", zombieAlive=" + guardTarget[0].isAlive()
                        + ", zombieRemoval=" + guardTarget[0].getRemovalReason()
                        + ", guardType=" + ship.getStateMinor(com.lulan.shincolle.reference.ID.M.GuardType)
                        + ", canFollow=" + ship.getStateFlag(com.lulan.shincolle.reference.ID.F.CanFollow);
            }
            if (entityGuard) {
                hadPath[0] |= path != null;
            }
            if (path != null && path.isDone() && path.canReach()
                    && path.getTarget().equals(destination)) {
                reached[0] = true;
            }
        });
        helper.runAtTickTime(220, () -> {
            try (context) {
                var path = ship.getNavigation().getPath();
                StringBuilder movementGoals = new StringBuilder();
                for (var goal : ship.goalSelector.getAvailableGoals()) {
                    if (goal.isRunning()
                            && goal.getFlags().contains(net.minecraft.world.entity.ai.goal.Goal.Flag.MOVE)) {
                        movementGoals.append(goal.getGoal().getClass().getSimpleName()).append(';');
                    }
                }
                helper.assertTrue(reached[0], "Ship never completed a reachable path to " + destination
                        + ": " + ship.position() + ", path=" + ship.getNavigation().getPath()
                        + ", pathTarget=" + (path == null ? null : path.getTarget())
                        + ", cursor=" + (path == null ? -1 : path.getNextNodeIndex())
                        + ", nodeCount=" + (path == null ? 0 : path.getNodeCount())
                        + ", done=" + (path != null && path.isDone())
                        + ", reachable=" + (path != null && path.canReach())
                        + ", movementGoals=" + movementGoals
                        + (entityGuard ? ", firstNull={" + firstNull[0] + "}"
                                + ", finalGuardType=" + ship.getStateMinor(com.lulan.shincolle.reference.ID.M.GuardType)
                                + ", finalZombieAlive=" + guardTarget[0].isAlive()
                                + ", finalZombieRemoval=" + guardTarget[0].getRemovalReason()
                                + ", targetPosition=" + guardTarget[0].position() : ""));
                if (entityGuard) {
                    helper.assertTrue(guardRanBeforeArrival[0],
                            "Entity guard goal never ran before arrival");
                    helper.assertTrue(ship.getStateMinor(com.lulan.shincolle.reference.ID.M.GuardType) == 2
                                    && ship.getGuardedEntity() != null
                                    && !ship.getStateFlag(com.lulan.shincolle.reference.ID.F.CanFollow),
                            "Entity guard was released by move completion");
                } else {
                    helper.assertTrue(ship.hasGuardDestination() == persistent,
                            "Arrival guard state: expected active=" + persistent
                                    + ", actual=" + ship.hasGuardDestination());
                    helper.assertTrue(ship.getStateFlag(com.lulan.shincolle.reference.ID.F.CanFollow) != persistent,
                            "Arrival did not restore the expected follow state");
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void shiftLeftAddsUnassignedShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_add", 41)) {
                BasicEntityShip ship = addShip(context, 0, 4100, new Vec3(4.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                clickPointer(context, ship, true);
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 4100
                                && context.capa().isShipSelected(TEAM_ID, 0),
                        "Shift-left did not add and select the unassigned owned ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void shiftLeftRemovesSelectedShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_remove", 42)) {
                BasicEntityShip ship = addShip(context, 0, 4200, new Vec3(4.5D, 2D, 1.5D));
                select(context.capa(), 0);
                clickPointer(context, ship, true);
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0
                                && !context.capa().isShipSelected(TEAM_ID, 0),
                        "Shift-left did not remove and deselect the selected ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void shiftLeftSelectsUnselectedTeamShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_select", 43)) {
                BasicEntityShip ship = addShip(context, 0, 4300, new Vec3(4.5D, 2D, 1.5D));
                clickPointer(context, ship, true);
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 4300
                                && context.capa().isShipSelected(TEAM_ID, 0),
                        "Shift-left removed an unselected team ship instead of selecting it");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void plainLeftLeavesTeamAndSelectionUnchanged(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_plain", 44)) {
                BasicEntityShip ship = addShip(context, 0, 4400, new Vec3(4.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                clickPointer(context, ship, false);
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                        "Plain left changed team membership");
                context.capa().setTeamMember(TEAM_ID, 0, 4400);
                context.capa().setTeamSID(TEAM_ID, 0, ship.getId());
                clickPointer(context, ship, false);
                helper.assertTrue(!context.capa().isShipSelected(TEAM_ID, 0),
                        "Plain left changed the selected ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void explicitTeamInputAddsSelectedAndRemovesWithoutSneaking(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "key_team", 10201)) {
                BasicEntityShip ship = addShip(context, 0, 1020100, new Vec3(4.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                context.player().setShiftKeyDown(false);
                C2SGUIInputPacket command = new C2SGUIInputPacket(C2SGUIInputPacket.AddTeam,
                        new int[]{context.player().getId(), 0, ship.getId(), 1});
                invokePacketHandler(command, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 1020100
                                && context.capa().isShipSelected(TEAM_ID, 0),
                        "Explicit team input without sneak did not add and select the owned ship");
                invokePacketHandler(command, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0
                                && !context.capa().isShipSelected(TEAM_ID, 0),
                        "Explicit team input without sneak did not remove the selected ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void singleModeAddingShipSelectsOnlyAddedShip(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "add_single", 47)) {
                addShip(context, 0, 4700, new Vec3(4.5D, 2D, 1.5D));
                BasicEntityShip added = addShip(context, 1, 4701, new Vec3(5.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 1, 0);
                context.capa().setTeamSID(TEAM_ID, 1, 0);
                select(context.capa(), 0);
                PointerItem.setMode(context.player().getMainHandItem(), PointerItem.MODE_SINGLE);

                clickPointer(context, added, true);

                helper.assertTrue(!context.capa().isShipSelected(TEAM_ID, 0)
                                && context.capa().isShipSelected(TEAM_ID, 1),
                        "Single mode did not select only the newly added ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void groupModeAddingShipPreservesExistingSelection(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "add_group", 48)) {
                addShip(context, 0, 4800, new Vec3(4.5D, 2D, 1.5D));
                BasicEntityShip added = addShip(context, 1, 4801, new Vec3(5.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 1, 0);
                context.capa().setTeamSID(TEAM_ID, 1, 0);
                select(context.capa(), 0);
                PointerItem.setMode(context.player().getMainHandItem(), PointerItem.MODE_GROUP);

                clickPointer(context, added, true);

                helper.assertTrue(context.capa().isShipSelected(TEAM_ID, 0)
                                && context.capa().isShipSelected(TEAM_ID, 1),
                        "Group mode did not preserve selection while selecting the newly added ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void moveCommandReachesShipImmediatelyAfterAdding(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "add_move", 49)) {
                BasicEntityShip ship = addShip(context, 0, 4900, new Vec3(4.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                PointerItem.setMode(context.player().getMainHandItem(), PointerItem.MODE_SINGLE);
                clickPointer(context, ship, true);
                BlockPos destination = helper.absolutePos(new BlockPos(9, 2, 4));

                invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetMove,
                        new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, 1,
                                destination.getX(), destination.getY(), destination.getZ(), 1}),
                        "handleSetMove", context.player());

                assertGuardDestination(helper, ship, destination, "newly added ship");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void teamInputRetainsLegacyAndAuthorizationChecks(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "key_checks", 10202)) {
                BasicEntityShip ship = addShip(context, 0, 1020200, new Vec3(4.5D, 2D, 1.5D));
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                context.player().setShiftKeyDown(true);
                for (int flag : new int[]{0, -1, 2}) {
                    invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.AddTeam,
                            new int[]{context.player().getId(), 0, ship.getId(), flag}),
                            "handleAddTeam", context.player());
                    helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                            "Inactive/invalid explicit input bypassed rejection while sneaking: " + flag);
                }
                C2SGUIInputPacket legacy = new C2SGUIInputPacket(C2SGUIInputPacket.AddTeam,
                        new int[]{context.player().getId(), 0, ship.getId()});
                context.player().setShiftKeyDown(false);
                invokePacketHandler(legacy, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                        "Legacy packet acted without sneak");

                C2SGUIInputPacket explicit = new C2SGUIInputPacket(C2SGUIInputPacket.AddTeam,
                        new int[]{context.player().getId(), 0, ship.getId(), 1});
                context.player().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                invokePacketHandler(explicit, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                        "Explicit input bypassed the held pointer check");
                context.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));
                ship.setPlayerUID(context.capa().getPlayerUID() + 1);
                invokePacketHandler(explicit, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                        "Explicit input bypassed ownership");
                ship.setPlayerUID(context.capa().getPlayerUID());
                Vec3 originalPos = ship.position();
                ship.moveTo(originalPos.x, originalPos.y + 65D, originalPos.z);
                invokePacketHandler(explicit, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 0,
                        "Explicit input bypassed pointer range");
                ship.moveTo(originalPos.x, originalPos.y, originalPos.z);
                context.player().setShiftKeyDown(true);
                invokePacketHandler(legacy, "handleAddTeam", context.player());
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 1020200,
                        "Legacy packet no longer works with sneak");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void everyModeChangePreservesSelectionAndGuard(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_mode", 45)) {
                BasicEntityShip ship = addShip(context, 0, 4500, new Vec3(4.5D, 2D, 1.5D));
                addShip(context, 1, 4501, new Vec3(5.5D, 2D, 1.5D));
                BlockPos destination = helper.absolutePos(new BlockPos(9, 2, 4));
                select(context.capa(), 0);
                invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetMove,
                        new int[]{context.player().getId(), 0, PointerItem.MODE_SINGLE, 1,
                                destination.getX(), destination.getY(), destination.getZ(), 0}),
                        "handleSetMove", context.player());
                for (int oldMode = 0; oldMode < 6; oldMode++) {
                    for (int newMode = 0; newMode < 6; newMode++) {
                        PointerItem.setMode(context.player().getMainHandItem(), oldMode);
                        select(context.capa(), 0, 1);
                        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SyncPlayerItem,
                                new int[]{context.player().getId(), 0, newMode}),
                                "handleSyncPlayerItem", context.player());
                        helper.assertTrue(context.capa().isShipSelected(TEAM_ID, 0)
                                        && context.capa().isShipSelected(TEAM_ID, 1)
                                        && PointerItem.getMode(context.player().getMainHandItem()) == newMode,
                                "Mode selection mismatch: " + oldMode + " -> " + newMode);
                        assertGuardDestination(helper, ship, destination, "mode-switch guard");
                    }
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "arena")
    public static void leftOnOtherEntitySendsNoCommand(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createContext(helper, "left_other", 46)) {
                Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));
                context.player().setShiftKeyDown(false);
                invokeLeftClick(context, target, packet -> {
                    throw new AssertionError("Plain left click on another entity emitted a command");
                });
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shiftLeftTogglesLivingTargetClass(GameTestHelper helper) {
        verifyTargetClassToggle(helper, false, 34401);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shiftSprintLeftTogglesLivingTargetClass(GameTestHelper helper) {
        verifyTargetClassToggle(helper, true, 34402);
    }

    private static void verifyTargetClassToggle(GameTestHelper helper, boolean sprint, int id) {
        whenFixtureTicking(helper, () -> {
            TestContext context = createTargetClassContext(helper, id);
            Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));
            target.setNoGravity(true);
            target.setInvulnerable(true);
            context.player().setSprinting(sprint);
            helper.assertTrue(context.player().hasLineOfSight(target), "Toggle fixture needs line of sight");
            clickTargetClass(context, target);
            helper.assertTrue(ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                    "Modified left click did not add the living target class");
            assertTargetClassNotice(helper, context, 1, "add", "Zombie");
            clickTargetClass(context, target);
            helper.assertTrue(ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                    "Target class rate limit allowed an immediate toggle");
            assertTargetClassNotice(helper, context, 1, "add", "Zombie");
            helper.runAfterDelay(5, () -> {
                try (context) {
                    clickTargetClass(context, target);
                    helper.assertTrue(!ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                            "Modified left click did not remove the registered target class after cooldown");
                    assertTargetClassNotice(helper, context, 2, "remove", "Zombie");
                    helper.succeed();
                }
            });
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shiftLeftSkipsPlayerAndNonLivingTargetsAndKeepsTeamInput(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34403)) {
                context.player().setShiftKeyDown(true);
                var frame = context.entities().add(EntityType.ITEM_FRAME.create(context.level()));
                helper.assertTrue(frame != null, "Non-living fixture was not created");
                var rejectPacket = (java.util.function.Consumer<C2SGUIInputPacket>) packet ->
                        helper.assertTrue(false, "Excluded target emitted a pointer command");
                invokeLeftClick(context, context.player(), rejectPacket);
                invokeLeftClick(context, frame, rejectPacket);
                BasicEntityShip ship = addTargetClassShip(context, 3440300);
                context.capa().setTeamMember(TEAM_ID, 0, 0);
                context.capa().setTeamSID(TEAM_ID, 0, 0);
                clickPointer(context, ship, true);
                helper.assertTrue(context.capa().getTeamMember(TEAM_ID, 0) == 3440300
                                && context.capa().isShipSelected(TEAM_ID, 0),
                        "Owned-ship input no longer adds and selects the ship");
                helper.assertTrue(ServerDataManager.getPlayerTargetClass(context.capa().getPlayerUID()).isEmpty(),
                        "Excluded target changed the attack target classes");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void targetClassAddRetainsObservationAndPointerChecks(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34404)) {
                Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));
                var command = targetClassPacket(context, target);
                context.player().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                assertTargetClassRejected(helper, context, command, "Missing pointer");
                context.player().setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));
                Vec3 position = target.position();
                target.moveTo(position.x, position.y + 65D, position.z);
                helper.assertTrue(context.level().getEntity(target.getId()) == target
                                && context.player().distanceToSqr(target) > 64D * 64D,
                        "Out-of-range fixture must be indexed and beyond pointer range");
                assertTargetClassRejected(helper, context, command, "Out-of-range target");
                target.moveTo(position.x, position.y, position.z);
                helper.assertTrue(context.player().hasLineOfSight(target), "Unblocked fixture needs line of sight");
                List<net.minecraft.world.level.block.state.BlockState> previous = new ArrayList<>();
                for (int y = 1; y <= 5; y++) {
                    BlockPos wall = new BlockPos(2, y, 3);
                    previous.add(context.level().getBlockState(helper.absolutePos(wall)));
                    helper.setBlock(wall, Blocks.STONE);
                }
                try {
                    helper.assertTrue(!context.player().hasLineOfSight(target), "Wall did not block line of sight");
                    assertTargetClassRejected(helper, context, command, "Occluded target");
                } finally {
                    for (int y = 1; y <= 5; y++) {
                        helper.setBlock(new BlockPos(2, y, 3), previous.get(y - 1));
                    }
                }
                target.setInvisible(true);
                helper.assertTrue(target.isInvisible(), "Invisible fixture must be invisible");
                assertTargetClassRejected(helper, context, command, "Invisible target");
                target.setInvisible(false);
                assertTargetClassRejected(helper, context, new C2SGUIInputPacket(C2SGUIInputPacket.SetTarClass,
                        new int[]{context.player().getId(), 0, target.getId()}, "Cow"), "Mismatched class name");
                invokePacketHandler(command, "handleSetTarClass", context.player());
                helper.assertTrue(ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                        "Valid observed target was rejected after the negative checks");
                assertTargetClassNotice(helper, context, 1, "add", "Zombie");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void targetClassAddRejectsPlayerPacket(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34405)) {
                context.level().addNewPlayer(context.player());
                try {
                    helper.assertTrue(context.level().getEntity(context.player().getId()) == context.player(),
                            "Player fixture must be indexed by entity id");
                    assertTargetClassRejected(helper, context, targetClassPacket(context, context.player()),
                            "Player target");
                } finally {
                    context.level().removePlayerImmediately(context.player(),
                            net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void targetClassAddRejectsOwnedShipPacket(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34406)) {
                BasicEntityShip ship = addTargetClassShip(context, 3440600);
                helper.assertTrue(com.lulan.shincolle.utility.TeamHelper.checkSameOwner(context.player(), ship)
                                && context.player().hasLineOfSight(ship),
                        "Owned ship fixture must be owned and visible");
                assertTargetClassRejected(helper, context, targetClassPacket(context, ship), "Owned ship target");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shiftLeftCanRegisterOtherOwnersShipClass(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34407)) {
                BasicEntityShip ship = addTargetClassShip(context, 3440700);
                ship.setPlayerUID(context.capa().getPlayerUID() + 1);
                helper.assertTrue(!com.lulan.shincolle.utility.TeamHelper.checkSameOwner(context.player(), ship)
                                && context.player().hasLineOfSight(ship),
                        "Other-owner fixture must be unowned by the caller and visible");
                clickTargetClass(context, ship);
                String name = ship.getClass().getSimpleName();
                helper.assertTrue(ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), name),
                        "Modified left click rejected another owner's ship class");
                assertTargetClassNotice(helper, context, 1, "add", name);
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void targetClassDeskRemovalStillWorksWithoutObservationOrPointer(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34408)) {
                ServerDataManager.setPlayerTargetClass(context.capa().getPlayerUID(), "Zombie");
                helper.assertTrue(ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                        "Desk removal fixture must start with a registered class");
                context.player().setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetTarClass, new int[0], "Zombie"),
                        "handleSetTarClass", context.player());
                helper.assertTrue(!ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie"),
                        "Desk removal started requiring an observed entity or held pointer");
                assertTargetClassNotice(helper, context, 1, "remove", "Zombie");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void targetClassCapacityRejectionSendsNoNotice(GameTestHelper helper) {
        whenFixtureTicking(helper, () -> {
            try (TestContext context = createTargetClassContext(helper, 34409)) {
                HashMap<Integer, String> full = new HashMap<>();
                for (int i = 0; i < ServerDataManager.MAX_CUSTOM_TARGET_CLASSES; i++) {
                    String name = "TargetClass" + i;
                    full.put(name.hashCode(), name);
                }
                ServerDataManager.setPlayerTargetClass(context.capa().getPlayerUID(), full);
                helper.assertTrue(ServerDataManager.getPlayerTargetClass(context.capa().getPlayerUID()).size()
                                == ServerDataManager.MAX_CUSTOM_TARGET_CLASSES,
                        "Capacity fixture must fill the target-class list");
                Zombie target = addTarget(context, new Vec3(2.5D, 2D, 4.5D));
                helper.assertTrue(context.player().hasLineOfSight(target), "Capacity fixture needs line of sight");
                invokePacketHandler(targetClassPacket(context, target), "handleSetTarClass", context.player());
                helper.assertTrue(!ServerDataManager.hasPlayerTargetClass(context.capa().getPlayerUID(), "Zombie")
                                && ((TargetClassPlayer) context.player()).notices.isEmpty(),
                        "Rejected addition changed the list or emitted a success notice");
                helper.succeed();
            }
        });
    }

    private static TestContext createTargetClassContext(GameTestHelper helper, int id) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new TargetClassPlayer(level, new GameProfile(
                UUID.fromString(String.format("6b00b41e-2c24-45a1-9d20-%012d", id)), "target_" + id));
        Vec3 pos = helper.absoluteVec(new Vec3(2.5D, 2D, 1.5D));
        player.moveTo(pos.x, pos.y, pos.z, 0F, 0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        helper.assertTrue(capa != null, "Target-class player has no admiral capability");
        capa.setPlayerUID(200000 + id);
        capa.setSelectTeam(TEAM_ID);
        ServerDataManager.setPlayerTargetClass(capa.getPlayerUID(), new HashMap<>());
        GameTestEntities.onCompletion(helper,
                () -> ServerDataManager.getAllPlayerTargetClassList().remove(capa.getPlayerUID()),
                "target-class state cleanup");
        return new TestContext(helper, level, player, capa, GameTestEntities.open(helper));
    }

    private static BasicEntityShip addTargetClassShip(TestContext context, int uid) {
        BasicEntityShip ship = addShip(context, 0, uid, new Vec3(4.5D, 2D, 1.5D));
        ship.setStateMinor(com.lulan.shincolle.reference.ID.M.NumGrudge, 1000);
        ship.setStateFlag(com.lulan.shincolle.reference.ID.F.NoFuel, false);
        context.helper().assertTrue(ship.getStateMinor(com.lulan.shincolle.reference.ID.M.NumGrudge) > 0
                        && !ship.getStateFlag(com.lulan.shincolle.reference.ID.F.NoFuel),
                "Target-class ship fixture needs fuel");
        return ship;
    }

    private static C2SGUIInputPacket targetClassPacket(TestContext context, net.minecraft.world.entity.Entity target) {
        return new C2SGUIInputPacket(C2SGUIInputPacket.SetTarClass,
                new int[]{context.player().getId(), 0, target.getId()}, target.getClass().getSimpleName());
    }

    private static void clickTargetClass(TestContext context, net.minecraft.world.entity.Entity target) {
        context.player().setShiftKeyDown(true);
        int[] sent = {0};
        int noticesBefore = ((TargetClassPlayer) context.player()).notices.size();
        invokeLeftClick(context, target, packet -> {
            sent[0]++;
            try {
                var type = C2SGUIInputPacket.class.getDeclaredField("type");
                type.setAccessible(true);
                context.helper().assertTrue(type.getByte(packet) == C2SGUIInputPacket.SetTarClass,
                        "Modified left click sent the wrong packet type");
            } catch (ReflectiveOperationException e) {
                throw new net.minecraft.gametest.framework.GameTestAssertException("Cannot inspect pointer packet: " + e);
            }
            context.helper().assertTrue(((TargetClassPlayer) context.player()).notices.size() == noticesBefore,
                    "Client input emitted a notification before server acceptance");
            invokePacketHandler(packet, "handleSetTarClass", context.player());
        });
        context.helper().assertTrue(sent[0] == 1, "Modified left click must send exactly one target-class packet");
    }

    private static void assertTargetClassRejected(GameTestHelper helper, TestContext context,
                                                C2SGUIInputPacket command, String reason) {
        invokePacketHandler(command, "handleSetTarClass", context.player());
        helper.assertTrue(ServerDataManager.getPlayerTargetClass(context.capa().getPlayerUID()).isEmpty()
                        && ((TargetClassPlayer) context.player()).notices.isEmpty(),
                reason + " was accepted or emitted a success notice");
    }

    private static void assertTargetClassNotice(GameTestHelper helper, TestContext context, int count,
                                              String action, String name) {
        TargetClassPlayer player = (TargetClassPlayer) context.player();
        helper.assertTrue(player.notices.size() == count, "Unexpected target-class notification count");
        Component notice = player.notices.get(count - 1);
        helper.assertTrue(notice.getContents() instanceof TranslatableContents, "Notice must be translatable");
        TranslatableContents contents = (TranslatableContents) notice.getContents();
        helper.assertTrue(contents.getKey().equals("chat.shincolle_kai.pointer.targetclass." + action)
                        && contents.getArgs().length == 1 && name.equals(contents.getArgs()[0])
                        && player.actionBars.stream().allMatch(Boolean::booleanValue),
                "Target-class notice must use the matching action-bar translation and simple class name");
    }

    private static final class TargetClassPlayer extends FakePlayer {
        private final List<Component> notices = new ArrayList<>();
        private final List<Boolean> actionBars = new ArrayList<>();

        private TargetClassPlayer(ServerLevel level, GameProfile profile) {
            super(level, profile);
        }

        @Override
        public void displayClientMessage(Component message, boolean actionBar) {
            notices.add(message);
            actionBars.add(actionBar);
        }
    }

    private static void clickPointer(TestContext context, net.minecraft.world.entity.Entity target,
                                     boolean shift) {
        context.player().setShiftKeyDown(shift);
        invokeLeftClick(context, target, packet -> {
            try {
                var field = C2SGUIInputPacket.class.getDeclaredField("type");
                field.setAccessible(true);
                String handler = switch (field.getByte(packet)) {
                    case C2SGUIInputPacket.AddTeam -> "handleAddTeam";
                    case C2SGUIInputPacket.SetSelect -> "handleSetSelect";
                    default -> throw new AssertionError("Unexpected left-click packet");
                };
                invokePacketHandler(packet, handler, context.player());
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Cannot dispatch pointer packet", e);
            }
        });
    }

    private static void invokeLeftClick(TestContext context, net.minecraft.world.entity.Entity target,
                                       java.util.function.Consumer<C2SGUIInputPacket> sendPacket) {
        try {
            Method method = PointerItem.class.getDeclaredMethod("handleLeftClick", ItemStack.class,
                    net.minecraft.world.entity.player.Player.class,
                    net.minecraft.world.phys.EntityHitResult.class, net.minecraft.world.phys.HitResult.class,
                    boolean.class, java.util.function.Consumer.class);
            method.setAccessible(true);
            method.invoke(ModItems.POINTER.get(), context.player().getMainHandItem(), context.player(),
                    new net.minecraft.world.phys.EntityHitResult(target), null,
                    context.player().isSprinting(), sendPacket);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Cannot execute pointer left-click input", e);
        }
    }

    /**
     * Runs a synchronous pointer fixture once every chunk it may use can index entities. The
     * packet handlers look ships and targets up by entity id in the same tick they are added, and a
     * ship placed into a chunk that is not ticking yet is not indexed, so the command misses it.
     */
    static void whenFixtureTicking(GameTestHelper helper, Runnable fixture) {
        GameTestEntities.whenPositionsTicking(helper, fixture, FIXTURE_CORNERS);
    }

    static TestContext createContext(GameTestHelper helper, String name, int id) {
        ServerLevel level = helper.getLevel();
        UUID uuid = UUID.fromString(String.format("6b00b41e-2c24-45a1-9d20-%012d", id));
        ServerPlayer player = FakePlayerFactory.get(level, new GameProfile(uuid, "pointer_" + name));
        Vec3 playerPos = helper.absoluteVec(new Vec3(2.5D, 2D, 1.5D));
        player.moveTo(playerPos.x, playerPos.y, playerPos.z, 0F, 0F);
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) {
            throw new AssertionError("Pointer test player has no CapaTeitoku capability.");
        }
        capa.setPlayerUID(2000 + id);
        capa.setSelectTeam(TEAM_ID);
        capa.clearShipSelection(TEAM_ID);
        return new TestContext(helper, level, player, capa, GameTestEntities.open(helper));
    }

    static BasicEntityShip addShip(TestContext context, int slot, int shipUid, Vec3 relativePos) {
        return addShip(context, slot, shipUid, relativePos, true);
    }

    static BasicEntityShip addShip(TestContext context, int slot, int shipUid, Vec3 pos,
                                           boolean relativePos) {
        Vec3 worldPos = relativePos ? context.helper().absoluteVec(pos) : pos;
        BasicEntityShip ship = context.entities().add(ModEntities.BB_KONGOU.get().create(context.level()));
        if (ship == null) {
            throw new AssertionError("Failed to create ship for pointer mode test.");
        }
        ship.setPlayerUID(context.capa().getPlayerUID());
        ship.setShipUID(shipUid);
        ship.moveTo(worldPos.x, worldPos.y, worldPos.z, 0F, 0F);
        if (!context.level().addFreshEntity(ship)) {
            throw new AssertionError("Failed to add ship for pointer mode test.");
        }
        context.capa().setTeamMember(TEAM_ID, slot, shipUid);
        context.capa().setTeamSID(TEAM_ID, slot, ship.getId());
        return ship;
    }

    static Zombie addTarget(TestContext context, Vec3 relativePos) {
        Zombie target = context.entities().add(EntityType.ZOMBIE.create(context.level()));
        if (target == null) {
            throw new AssertionError("Failed to create target for pointer mode test.");
        }
        Vec3 pos = context.helper().absoluteVec(relativePos);
        target.setNoAi(true);
        target.setPersistenceRequired();
        target.moveTo(pos.x, pos.y, pos.z, 0F, 0F);
        if (!context.level().addFreshEntity(target)) {
            throw new AssertionError("Failed to add target for pointer mode test.");
        }
        return target;
    }

    static void select(CapaTeitoku capa, int... slots) {
        for (int slot : slots) {
            capa.setShipSelected(TEAM_ID, slot, true);
        }
    }

    static void assertGuardDestination(GameTestHelper helper, BasicEntityShip ship,
                                               BlockPos expected, String description) {
        helper.assertTrue(ship.hasGuardDestination()
                        && ship.getGuardedPos(0) == expected.getX()
                        && ship.getGuardedPos(1) == expected.getY()
                        && ship.getGuardedPos(2) == expected.getZ(),
                "Move command did not reach " + description + ".");
    }

    static void invokePacketHandler(C2SGUIInputPacket packet, String methodName, ServerPlayer player) {
        try {
            Method method = C2SGUIInputPacket.class.getDeclaredMethod(methodName, ServerPlayer.class);
            method.setAccessible(true);
            method.invoke(packet, player);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke pointer packet handler: " + methodName, e);
        }
    }

    record TestContext(GameTestHelper helper, ServerLevel level, ServerPlayer player, CapaTeitoku capa,
                       GameTestEntities entities) implements AutoCloseable {
        @Override
        public void close() {
            this.entities.close();
        }
    }
}
