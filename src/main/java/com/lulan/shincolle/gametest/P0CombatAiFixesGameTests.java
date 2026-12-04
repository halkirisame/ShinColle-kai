package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipOpenDoorGoal;
import com.lulan.shincolle.ai.ShipSkillAttackGate;
import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.diag.TickStallProbe;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipCV;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.IShipNavigator;
import com.lulan.shincolle.entity.battleship.EntityBattleshipTa;
import com.lulan.shincolle.entity.cruiser.EntityCLTenryuu;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerRo;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerShimakaze;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityProjectileStatic;
import com.lulan.shincolle.entity.other.EntityRensouhou;
import com.lulan.shincolle.entity.other.EntityRensouhouMob;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.BasicEquip;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.reference.unitclass.Attrs;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class P0CombatAiFixesGameTests {

    private P0CombatAiFixesGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void carrierMaxAircraftIsStableAcrossEquipRecalculations(GameTestHelper helper) {
        BasicEntityShipCV carrier = (BasicEntityShipCV) ModEntities.CV_AKAGI.get().create(helper.getLevel());
        helper.assertTrue(carrier != null, "Fixture: carrier");
        carrier.setShipLevel(100, true);
        int baseLight = readIntField(carrier, "maxAircraftLight");
        int baseHeavy = readIntField(carrier, "maxAircraftHeavy");
        helper.assertTrue(baseLight == 56 && baseHeavy == 32,
                "Fixture: level 100 Akagi without aircraft was " + baseLight + "/" + baseHeavy);

        // Placing the stack recalculates equipment attributes; two more recalcs follow.
        carrier.getCapaShipInventory().setStackInSlot(0,
                ((BasicEquip) ModItems.EQUIP_AIRPLANE.get()).createStack(0));
        helper.assertTrue(carrier.getNumOfAircraftEquip() == 1, "Fixture: aircraft equipment was not resolved");

        int expectedLight = baseLight + 4;
        int expectedHeavy = baseHeavy + 2;
        for (int recalc = 0; recalc < 3; recalc++) {
            carrier.calcShipAttributes(2, false);
            int light = readIntField(carrier, "maxAircraftLight");
            int heavy = readIntField(carrier, "maxAircraftHeavy");
            helper.assertTrue(light == expectedLight && heavy == expectedHeavy,
                    "Equipment recalculation " + recalc + " produced " + light + "/" + heavy
                            + ", expected " + expectedLight + "/" + expectedHeavy);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void missileParabolaFallsBackWhenItsPhaseOrAccelerationIsNotFinite(GameTestHelper helper) {
        BasicEntityShip host = (BasicEntityShip) ModEntities.BB_KONGOU.get().create(helper.getLevel());
        helper.assertTrue(host != null, "Fixture: missile host");
        host.setPos(2D, 4D, 2D);

        // Zero launch speed makes both phase lengths infinite, and the target below used to
        // turn that into NaN vertical velocity that passed the old acceleration check.
        EntityAbyssMissile zeroSpeed = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), helper.getLevel());
        zeroSpeed.initMissile(host, 0, 1, 10F, 0.1F, 4F, 12D, 2F, 2D, 160, 10F, 0F, 0F, 0F);
        assertFiniteLaunch(helper, zeroSpeed, "zero launch speed");

        // A very short phase floors to zero ticks, which divided the acceleration by zero.
        EntityAbyssMissile zeroPhase = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), helper.getLevel());
        zeroPhase.initMissile(host, 0, 1, 10F, 0.1F, 4F, 12D, 2F, 2D, 160, 10F, 50F, 0F, 0F);
        assertFiniteLaunch(helper, zeroPhase, "zero phase length");

        helper.succeed();
    }

    private static void assertFiniteLaunch(GameTestHelper helper, EntityAbyssMissile missile, String label) {
        helper.assertTrue(missile.getMovementType() == 0, label + " did not fall back to a direct shot");
        helper.assertTrue(Double.isFinite(missile.velX) && Double.isFinite(missile.velY)
                && Double.isFinite(missile.velZ) && Double.isFinite(missile.accY1)
                && Double.isFinite(missile.accY2) && Double.isFinite(missile.t0)
                && Double.isFinite(missile.t1), label + " produced a non-finite trajectory");
        helper.assertTrue(Double.isFinite(missile.getX()) && Double.isFinite(missile.getY())
                && Double.isFinite(missile.getZ()), label + " produced a non-finite position");
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void staticEffectWithoutHostIsDiscardedOnItsFirstServerTick(GameTestHelper helper) {
        EntityProjectileStatic effect = new EntityProjectileStatic(
                ModEntities.PROJECTILE_STATIC.get(), helper.getLevel());
        effect.tick();
        helper.assertTrue(effect.isRemoved(), "A static effect whose owner did not reload must be discarded");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void staticEffectDoesNotPreApplyShipDefense(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip attacker = (BasicEntityShip) ModEntities.BB_KONGOU.get().create(helper.getLevel());
            helper.assertTrue(attacker != null, "Fixture: effect owner");
            attacker.setPlayerUID(901001);
            attacker.setPos(2D, 4D, 2D);

            DefenseProbe probe = new DefenseProbe(ModEntities.DESTROYER_RO.get(), helper.getLevel());
            probe.setPlayerUID(902002);
            probe.setPos(2D, 4D, 2D);
            probe.calcShipAttributes(31, false);
            probe.getAttrs().setAttrsBuffed(ID.Attrs.DEF, 10F);
            entities.add(probe);
            helper.getLevel().addFreshEntity(probe);

            EntityProjectileStatic effect = new EntityProjectileStatic(
                    ModEntities.PROJECTILE_STATIC.get(), helper.getLevel());
            effect.initEffect(attacker, 1, 10F, 3F, 200);
            effect.setPos(probe.position());
            entities.add(effect);
            helper.getLevel().addFreshEntity(effect);
            for (int tick = 0; tick < 20; tick++) {
                effect.tick();
            }

            // The effect passes the falloff-adjusted damage through; the ship's own hurt()
            // applies its defense exactly once. A pre-applied defense would see DEF 10 here
            // and record a negative amount.
            helper.assertTrue(Math.abs(probe.received - 10F) < 0.001F,
                    "The static effect pre-applied defense; the probe received " + probe.received);
            helper.succeed();
        }
    }

    private static final class DefenseProbe extends EntityDestroyerRo {
        private float received = Float.NaN;

        private DefenseProbe(EntityType<? extends EntityDestroyerRo> type, Level level) {
            super(type, level);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            this.received = amount;
            return true;
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shimakazeAndTaSpendNoAmmoWithoutSummonSlots(GameTestHelper helper) {
        Entity target = EntityType.COW.create(helper.getLevel());
        helper.assertTrue(target != null, "Fixture: target");

        EntityDestroyerShimakaze shimakaze = (EntityDestroyerShimakaze) ModEntities.DESTROYER_SHIMAKAZE.get()
                .create(helper.getLevel());
        helper.assertTrue(shimakaze != null, "Fixture: Shimakaze");
        shimakaze.setAmmoLight(1000);
        shimakaze.setNumServant(0);
        helper.assertTrue(!shimakaze.attackEntityWithAmmo(target) && shimakaze.getAmmoLight() == 1000,
                "Shimakaze spent light ammo with no turret slot");

        EntityBattleshipTa ta = (EntityBattleshipTa) ModEntities.BB_TA.get().create(helper.getLevel());
        helper.assertTrue(ta != null, "Fixture: Ta");
        ta.setAmmoLight(1000);
        helper.assertTrue(ta.getNumServant() == 0, "Fixture: Ta starts with turret slots");
        helper.assertTrue(!ta.attackEntityWithAmmo(target) && ta.getAmmoLight() == 1000,
                "Ta spent light ammo with no turret slot");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void rensouhouReportsTheHostMoveSpeed(GameTestHelper helper) {
        BasicEntityShip host = (BasicEntityShip) ModEntities.DESTROYER_SHIMAKAZE.get().create(helper.getLevel());
        helper.assertTrue(host != null, "Fixture: turret host");
        host.calcShipAttributes(31, false);
        float hostSpeed = host.getAttrs().getMoveSpeed();
        helper.assertTrue(hostSpeed > 0F, "Fixture: host has no move speed");

        EntityRensouhou turret = new EntityRensouhou(ModEntities.RENSOUHOU.get(), helper.getLevel());
        turret.initAttrs(host, null, 0);
        helper.assertTrue(turret.getMoveSpeed() == hostSpeed,
                "Friendly rensouhou reported " + turret.getMoveSpeed() + ", host speed is " + hostSpeed);

        BasicEntityShipHostile hostile = (BasicEntityShipHostile) ModEntities.DESTROYER_SHIMAKAZE_MOB.get()
                .create(helper.getLevel());
        helper.assertTrue(hostile != null, "Fixture: hostile turret host");
        hostile.calcShipAttributes(31, false);
        float hostileSpeed = hostile.getAttrs().getMoveSpeed();
        helper.assertTrue(hostileSpeed > 0F, "Fixture: hostile host has no move speed");
        EntityRensouhouMob mobTurret = new EntityRensouhouMob(ModEntities.RENSOUHOU_MOB.get(), helper.getLevel());
        mobTurret.initAttrs(hostile, null, 0);
        helper.assertTrue(mobTurret.getMoveSpeed() == hostileSpeed,
                "Hostile rensouhou reported " + mobTurret.getMoveSpeed() + ", host speed is " + hostileSpeed);
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void attrsBonusKeepsItsFixedLengthForShortLongAndNullArrays(GameTestHelper helper) {
        Attrs attrs = new Attrs();
        attrs.setAttrsBonus(new byte[]{1, 2, 3});
        helper.assertTrue(attrs.getAttrsBonus().length == 6, "Short array changed the fixed length");
        helper.assertTrue(attrs.getAttrsBonus()[0] == 1 && attrs.getAttrsBonus()[1] == 2
                && attrs.getAttrsBonus()[2] == 3 && attrs.getAttrsBonus()[3] == 0, "Short array was not copied");

        attrs.setAttrsBonus(new byte[]{1, 2, 3, 4, 5, 6, 7, 8});
        helper.assertTrue(attrs.getAttrsBonus().length == 6 && attrs.getAttrsBonus()[5] == 6,
                "Long array was not truncated into the fixed storage");

        attrs.setAttrsBonus(null);
        helper.assertTrue(attrs.getAttrsBonus().length == 6 && attrs.getAttrsBonus()[0] == 0
                && attrs.getAttrsBonus()[5] == 0, "Null array did not clear the fixed storage");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void tickStallProbeTracksNothingAfterDisable(GameTestHelper helper) {
        Entity cow = EntityType.COW.create(helper.getLevel());
        helper.assertTrue(cow != null, "Fixture: probe entity");
        try {
            TickStallProbe.enable(50);
            TickStallProbe.disable();
            long start = TickStallProbe.entityTickBegin();
            TickStallProbe.entityTickEnd(cow, start);
            helper.assertTrue(trackedMobs().isEmpty(), "A disabled probe kept an entity alive in its tick map");
        } finally {
            TickStallProbe.disable();
            TickStallProbe.reset();
        }
        helper.succeed();
    }

    @SuppressWarnings("unchecked")
    private static Map<String, ?> trackedMobs() {
        try {
            Field field = TickStallProbe.class.getDeclaredField("TICK_MOBS");
            field.setAccessible(true);
            return (Map<String, ?>) field.get(null);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot read the tick probe map", exception);
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void commandStateAdapterReconcilesFishingBeforeItsFirstInitialization(GameTestHelper helper) {
        BasicEntityShip ship = (BasicEntityShip) ModEntities.DESTROYER_RO.get().create(helper.getLevel());
        helper.assertTrue(ship != null, "Fixture: command ship");
        ShipCommandStateAdapter adapter = commandAdapter(ship);
        // This is the first server access, so the adapter must decode its state itself.
        adapter.reconcileFishing();
        helper.assertTrue(ship.getCommandState() != null, "The command state was not initialized");
        helper.succeed();
    }

    private static ShipCommandStateAdapter commandAdapter(BasicEntityShip ship) {
        try {
            Field field = BasicEntityShip.class.getDeclaredField("commandState");
            field.setAccessible(true);
            return (ShipCommandStateAdapter) field.get(ship);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot read the command state adapter", exception);
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void refusedHeavySkillSpendsNoAmmoGrudgeOrMorale(GameTestHelper helper) {
        EntityCLTenryuu tenryuu = (EntityCLTenryuu) ModEntities.CL_TENRYUU.get().create(helper.getLevel());
        helper.assertTrue(tenryuu != null, "Fixture: Tenryuu");
        tenryuu.calcShipAttributes(31, false);
        tenryuu.setAmmoHeavy(1000);
        tenryuu.setStateMinor(ID.M.NumGrudge, 1000);
        tenryuu.setEntitySit(true);
        helper.assertTrue(ShipSkillAttackGate.supported(tenryuu) && !ShipSkillAttackGate.running(tenryuu),
                "Fixture: the ship does not use the skill gate");
        helper.assertTrue(tenryuu.getIsSitting(), "Fixture: the ship is not sitting");

        Entity target = EntityType.COW.create(helper.getLevel());
        helper.assertTrue(target != null, "Fixture: target");
        float ammo = tenryuu.getAmmoHeavy();
        int grudge = tenryuu.getStateMinor(ID.M.NumGrudge);
        int morale = tenryuu.getMorale();

        helper.assertTrue(!tenryuu.attackEntityWithHeavyAmmo(target), "A refused skill gate still fired");
        helper.assertTrue(tenryuu.getAmmoHeavy() == ammo && tenryuu.getStateMinor(ID.M.NumGrudge) == grudge
                && tenryuu.getMorale() == morale,
                "A refused skill gate spent ammo=" + (ammo - tenryuu.getAmmoHeavy())
                        + " grudge=" + (grudge - tenryuu.getStateMinor(ID.M.NumGrudge))
                        + " morale=" + (morale - tenryuu.getMorale()));
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void openDoorGoalDoesNotCloseAfterADimensionChange(GameTestHelper helper) {
        EntityDestroyerRo ship = (EntityDestroyerRo) ModEntities.DESTROYER_RO.get().create(helper.getLevel());
        helper.assertTrue(ship != null, "Fixture: door ship");
        BlockPos gatePos = helper.absolutePos(new BlockPos(3, 3, 3));
        helper.getLevel().setBlockAndUpdate(gatePos, Blocks.OAK_FENCE_GATE.defaultBlockState());
        helper.assertTrue(!helper.getLevel().getBlockState(gatePos).getValue(FenceGateBlock.OPEN),
                "Fixture: the gate starts closed");

        ShipOpenDoorGoal goal = new ShipOpenDoorGoal((IShipNavigator) ship, true);
        setDoorPositions(goal, List.of(gatePos));
        goal.start();
        helper.assertTrue(helper.getLevel().getBlockState(gatePos).getValue(FenceGateBlock.OPEN),
                "The goal did not open its own gate");

        // Simulate the ship changing dimension before the goal stops: the gate at the same
        // coordinates in the old dimension must stay untouched.
        setDoorDimension(goal, Level.NETHER);
        goal.stop();
        helper.assertTrue(helper.getLevel().getBlockState(gatePos).getValue(FenceGateBlock.OPEN),
                "The goal closed a gate left behind in another dimension");

        setDoorPositions(goal, List.of(gatePos));
        goal.start();
        goal.stop();
        helper.assertTrue(!helper.getLevel().getBlockState(gatePos).getValue(FenceGateBlock.OPEN),
                "The goal did not close its gate in its own dimension");
        helper.succeed();
    }

    private static void setDoorPositions(ShipOpenDoorGoal goal, List<BlockPos> positions) {
        try {
            Field field = ShipOpenDoorGoal.class.getDeclaredField("doorPositions");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<BlockPos> list = (List<BlockPos>) field.get(goal);
            list.clear();
            list.addAll(positions);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot set the door positions", exception);
        }
    }

    private static void setDoorDimension(ShipOpenDoorGoal goal, ResourceKey<Level> dimension) {
        try {
            Field field = ShipOpenDoorGoal.class.getDeclaredField("doorDimension");
            field.setAccessible(true);
            field.set(goal, dimension);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot set the door dimension", exception);
        }
    }

    private static int readIntField(BasicEntityShipCV carrier, String name) {
        try {
            Field field = BasicEntityShipCV.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.getInt(carrier);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError("Cannot read " + name, exception);
        }
    }
}
