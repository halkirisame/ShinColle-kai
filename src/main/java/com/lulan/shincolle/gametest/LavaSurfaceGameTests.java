package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipFloatingGoal;
import com.lulan.shincolle.ai.ShipWanderGoal;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LavaSurfaceGameTests {
    private LavaSurfaceGameTests() {
    }

    @GameTest(template = "shore_path_arena", batch = "lava_float", timeoutTicks = 180)
    public static void lavaFloatsLikeWaterWithoutFireDamage(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            pool(helper, Blocks.WATER, 1);
            pool(helper, Blocks.LAVA, 11);
            var entities = GameTestEntities.open(helper);
            BasicEntityShip water = ship(helper, entities, 24.5, 5.1, 4.5);
            BasicEntityShip lava = ship(helper, entities, 24.5, 5.1, 14.5);
            GameTestEntities.removeGoalsEachTick(helper, water, goal -> !(goal instanceof ShipFloatingGoal));
            GameTestEntities.removeGoalsEachTick(helper, lava, goal -> !(goal instanceof ShipFloatingGoal));
            helper.onEachTick(() -> {
                if (water.tickCount < 100 || lava.tickCount < 100) {
                    // timeoutTicks 180: report on the last tick the framework runs before it times the test out.
                    if (helper.getTick() >= 179) {
                        helper.assertTrue(false, "Ships had not both ticked 100 times at the deadline: "
                                + floatState(helper, "water", water) + ", " + floatState(helper, "lava", lava));
                    }
                    return;
                }
                helper.assertTrue(Math.abs(lava.getY() - water.getY()) <= 0.3,
                        "Lava/water height difference: lava=" + lava.getY() + " water=" + water.getY());
                helper.assertTrue(lava.getHealth() == lava.getMaxHealth() && lava.getRemainingFireTicks() <= 0,
                        "Lava must not damage or ignite the ship");
                helper.succeed();
            });
        }, new Vec3(10, 5, 1), new Vec3(46, 5, 18),
                new Vec3(24.5, 5, 4.5), new Vec3(24.5, 5, 14.5));
    }

    @GameTest(template = "shore_path_arena", batch = "lava_water_control", timeoutTicks = 420)
    public static void waterCrossingProvidesArrivalControl(GameTestHelper helper) {
        cross(helper, Blocks.WATER, false);
    }

    @GameTest(template = "shore_path_arena", batch = "lava_crossing", timeoutTicks = 420)
    public static void lavaCrossingReachesOppositeBank(GameTestHelper helper) {
        cross(helper, Blocks.LAVA, false);
    }

    @GameTest(template = "shore_path_arena", batch = "lava_start", timeoutTicks = 420)
    public static void lavaSurfaceStartReachesBank(GameTestHelper helper) {
        cross(helper, Blocks.LAVA, true);
    }

    @GameTest(template = "shore_path_arena", batch = "lava_hostile", timeoutTicks = 120)
    public static void hostileStillCannotRouteAcrossLava(GameTestHelper helper) {
        routeOnly(helper, false);
    }

    @GameTest(template = "shore_path_arena", batch = "lava_mount", timeoutTicks = 120)
    public static void friendlyMountCanRouteAcrossLava(GameTestHelper helper) {
        routeOnly(helper, true);
    }

    private static void pool(GameTestHelper helper, Block fluid, int zFrom) {
        for (int x = 10; x <= 46; x++) {
            for (int z = zFrom; z <= zFrom + 7; z++) {
                for (int y = 4; y <= 13; y++) {
                    boolean wall = x == 10 || x == 46 || z == zFrom || z == zFrom + 7;
                    boolean bank = x < 22 || x >= 30;
                    helper.setBlock(new BlockPos(x, y, z), y == 4 || wall || bank && y <= 8
                            ? Blocks.STONE : !bank && y <= 7 ? fluid : Blocks.AIR);
                }
            }
        }
    }

    private static BasicEntityShip ship(GameTestHelper helper, GameTestEntities entities,
                                       double x, double y, double z) {
        BasicEntityShip ship = entities.add(ModEntities.DESTROYER_HIBIKI.get().create(helper.getLevel()));
        ship.setOwnerUUID(UUID.randomUUID());
        ship.setEntitySit(false);
        ship.setStateMinor(ID.M.NumGrudge, 100_000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setStateFlag(ID.F.PassiveAI, true);
        ship.setStateFlag(ID.F.PickItem, false);
        ship.setStateMinor(ID.M.FollowMin, 1);
        ship.setStateMinor(ID.M.FollowMax, 2);
        ship.calcShipAttributes(31, false);
        ship.setHealth(ship.getMaxHealth());
        ship.moveTo(helper.absoluteVec(new Vec3(x, y, z)));
        GameTestEntities.removeGoalsEachTick(helper, ship, goal -> goal instanceof ShipWanderGoal);
        helper.assertTrue(helper.getLevel().addFreshEntity(ship), "Ship must spawn");
        helper.assertTrue(!ship.isOrderedToSit() && !ship.getStateFlag(ID.F.NoFuel), "Standing fueled fixture");
        return ship;
    }

    private static String floatState(GameTestHelper helper, String name, BasicEntityShip ship) {
        BlockPos feet = ship.blockPosition();
        return name + "[tick=" + ship.tickCount
                + " pos=" + ship.position()
                + " delta=" + ship.getDeltaMovement()
                + " onGround=" + ship.onGround()
                + " inWater=" + ship.isInWater()
                + " inLava=" + ship.isInLava()
                + " feet=" + fluidName(helper.getLevel().getFluidState(feet))
                + " above=" + fluidName(helper.getLevel().getFluidState(feet.above()))
                + " health=" + ship.getHealth() + "/" + ship.getMaxHealth()
                + " fire=" + ship.getRemainingFireTicks()
                + " ticking=" + helper.getLevel().isPositionEntityTicking(feet) + "]";
    }

    private static String fluidName(FluidState state) {
        if (state.is(FluidTags.LAVA)) return "lava";
        if (state.is(FluidTags.WATER)) return "water";
        return state.isEmpty() ? "air" : "other";
    }

    private static void cross(GameTestHelper helper, Block fluid, boolean startInFluid) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            pool(helper, fluid, 1);
            var entities = GameTestEntities.open(helper);
            BasicEntityShip ship = ship(helper, entities, startInFluid ? 25.5 : 18.5,
                    startInFluid ? 7.1 : 9, 4.5);
            ship.setInvulnerable(true);
            int[] issued = {-1};
            helper.onEachTick(() -> {
                if (ship.tickCount < 24) return;
                if (issued[0] < 0) {
                    ship.moveTo(helper.absoluteVec(new Vec3(startInFluid ? 25.5 : 18.5,
                            startInFluid ? 7.1 : 9, 4.5)));
                    ship.setDeltaMovement(Vec3.ZERO);
                    ship.baseTick();
                    BlockPos target = helper.absolutePos(new BlockPos(38, 9, 4));
                    Path path = ship.getNavigation().createPath(target, 0);
                    helper.assertTrue(path != null && path.canReach(), "Initial path must reach opposite bank");
                    var dim = helper.getLevel().dimension().location();
                    ship.applyCommandState(new CommandIssuer.Player(ship.getOwnerUUID()), new CommandStateOp.Apply(
                            new ShipCommand.GuardPosition(new DimensionKey(dim.getNamespace(), dim.getPath()),
                                    new CommandPos(target.getX(), target.getY(), target.getZ()), false)));
                    issued[0] = ship.tickCount;
                }
                boolean landed = ship.getX() > helper.absoluteVec(new Vec3(30.5, 9, 4.5)).x
                        && ship.getY() >= helper.absolutePos(new BlockPos(30, 9, 4)).getY() && ship.onGround();
                if (landed || ship.tickCount - issued[0] >= 86) {
                    helper.assertTrue(landed, "Must land within twice the measured water control (43 ticks)");
                    com.lulan.shincolle.ShinColle.LOGGER.info("Fluid crossing {} inside={} arrived after {} ticks",
                            fluid, startInFluid, ship.tickCount - issued[0]);
                    helper.succeed();
                }
            });
        }, new Vec3(10, 5, 1), new Vec3(46, 5, 8));
    }

    private static void routeOnly(GameTestHelper helper, boolean mounted) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            pool(helper, Blocks.LAVA, 1);
            var entities = GameTestEntities.open(helper);
            Mob body;
            if (mounted) {
                BasicEntityShip host = entities.add(ModEntities.HARBOUR_HIME.get().create(helper.getLevel()));
                host.setStateMinor(ID.M.NumGrudge, 100_000);
                var mount = entities.add(ModEntities.MOUNT_HBH.get().create(helper.getLevel()));
                mount.setHost(host);
                body = mount;
            } else {
                body = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
            }
            body.moveTo(helper.absoluteVec(new Vec3(18.5, 9, 4.5)));
            body.baseTick();
            Path path = body.getNavigation().createPath(helper.absolutePos(new BlockPos(38, 9, 4)), 0);
            helper.assertTrue(mounted ? path != null && path.canReach() : path == null || !path.canReach(),
                    "Lava route must be available only to a friendly body");
            helper.succeed();
        }, new Vec3(10, 5, 1), new Vec3(46, 5, 8));
    }
}
