package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipAircraftAttackGoal;
import com.lulan.shincolle.entity.BasicEntityAirplane;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityAirplaneTMob;
import com.lulan.shincolle.entity.other.EntityAirplaneZeroMob;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A hostile aircraft stops attacking an admiral once it drops the lock on that admiral for turning
 * invisible. The aircraft's attack goal stays registered in every test; only the hostile host's
 * goals are removed, to keep the host's own target empty so the aircraft cannot inherit it.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileAircraftAttackStopGameTests {

    private static final Vec3 HOST_POSITION = new Vec3(2.5D, 2D, 2.5D);
    private static final Vec3 ADMIRAL_POSITION = new Vec3(8.5D, 2D, 2.5D);
    private static final Vec3 AIRCRAFT_POSITION = new Vec3(12.5D, 2D, 2.5D);
    /** A tick that is not a 64-tick boundary, so the invisible lock must survive until one. */
    private static final int INVISIBLE_AT_TICK = 30;
    /** The hostile aircraft drops an invisible lock on this boundary. */
    private static final int RELEASE_TICK = 64;
    /** The window in which the released lock must keep the aircraft from attacking the admiral. */
    private static final int OBSERVATION_TICKS = 40;
    /** Enough ammunition for the aircraft to outlast the observation window in either fixture. */
    private static final int AMMO = 9;

    private HostileAircraftAttackStopGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 250,
            batch = "isolated_hostile_heavy_aircraft_attack_stop")
    public static void hostileHeavyAircraftStopsAttackingInvisibleAdmiralAfterRelease(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer admiral = admiral(helper, entities, "aircraft_attack_stop_t", ADMIRAL_POSITION);
            AttackLog attacks = new AttackLog();
            RecordingAirplaneT aircraft = new RecordingAirplaneT(helper.getLevel(), attacks);
            prepareAircraft(helper, entities, aircraft, host, admiral);
            stopsAfterRelease(helper, host, admiral, aircraft, attacks);
        }, HOST_POSITION, ADMIRAL_POSITION, AIRCRAFT_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 250,
            batch = "isolated_hostile_heavy_aircraft_attack_control")
    public static void hostileHeavyAircraftKeepsAttackingVisibleAdmiralInTheSameWindow(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer admiral = admiral(helper, entities, "aircraft_attack_control_t", ADMIRAL_POSITION);
            AttackLog attacks = new AttackLog();
            RecordingAirplaneT aircraft = new RecordingAirplaneT(helper.getLevel(), attacks);
            prepareAircraft(helper, entities, aircraft, host, admiral);
            keepsAttacking(helper, host, admiral, aircraft, attacks);
        }, HOST_POSITION, ADMIRAL_POSITION, AIRCRAFT_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 250,
            batch = "isolated_hostile_light_aircraft_attack_stop")
    public static void hostileLightAircraftStopsAttackingInvisibleAdmiralAfterRelease(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer admiral = admiral(helper, entities, "aircraft_attack_stop_zero", ADMIRAL_POSITION);
            AttackLog attacks = new AttackLog();
            RecordingAirplaneZero aircraft = new RecordingAirplaneZero(helper.getLevel(), attacks);
            prepareAircraft(helper, entities, aircraft, host, admiral);
            stopsAfterRelease(helper, host, admiral, aircraft, attacks);
        }, HOST_POSITION, ADMIRAL_POSITION, AIRCRAFT_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 250,
            batch = "isolated_hostile_light_aircraft_attack_control")
    public static void hostileLightAircraftKeepsAttackingVisibleAdmiralInTheSameWindow(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer admiral = admiral(helper, entities, "aircraft_attack_control_zero", ADMIRAL_POSITION);
            AttackLog attacks = new AttackLog();
            RecordingAirplaneZero aircraft = new RecordingAirplaneZero(helper.getLevel(), attacks);
            prepareAircraft(helper, entities, aircraft, host, admiral);
            keepsAttacking(helper, host, admiral, aircraft, attacks);
        }, HOST_POSITION, ADMIRAL_POSITION, AIRCRAFT_POSITION);
    }

    /**
     * Makes the admiral invisible and checks that the aircraft attacks it no more once the lock is
     * dropped. The attack goal is left registered: the visible admiral must be attacked before the
     * release, so a green test cannot come from an attack goal the fixture never ran.
     */
    private static void stopsAfterRelease(GameTestHelper helper, BasicEntityShipHostile host,
            ServerPlayer admiral, BasicEntityAirplane aircraft, AttackLog attacks) {
        int ammoBefore = ammo(aircraft);
        int[] invisibleAt = {-1};
        int[] releasedAt = {-1};
        int[] stoppedAfter = {-1};
        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0]) {
                return;
            }
            hold(helper, host, HOST_POSITION);
            hold(helper, aircraft, AIRCRAFT_POSITION);
            helper.assertTrue(host.isAlive() && aircraft.isAlive() && admiral.isAlive(),
                    "Fixture: an entity died before the observation ended at aircraft tick "
                            + aircraft.tickCount);
            helper.assertTrue(host.getEntityTarget() == null,
                    "Fixture: the hostile host acquired a target: " + host.getEntityTarget());
            if (invisibleAt[0] < 0) {
                helper.assertTrue(aircraft.getEntityTarget() == admiral,
                        "Fixture: the aircraft lost the visible admiral at aircraft tick "
                                + aircraft.tickCount + ": " + aircraft.getEntityTarget());
                if (aircraft.tickCount < INVISIBLE_AT_TICK) {
                    return;
                }
                admiral.setInvisible(true);
                invisibleAt[0] = aircraft.tickCount;
                helper.assertTrue(admiral.isInvisible(), "Fixture: the admiral did not become invisible");
                return;
            }
            if (releasedAt[0] < 0) {
                if (aircraft.getEntityTarget() != admiral) {
                    releasedAt[0] = aircraft.tickCount;
                    helper.assertTrue(attacks.size() > 0 && attacks.lastTick() < releasedAt[0],
                            "Fixture: the aircraft never attacked the visible admiral before the lock was "
                                    + "released (attacks " + attacks.size() + ", ammo " + ammoBefore + " -> "
                                    + ammo(aircraft) + ")");
                    helper.assertTrue(ammo(aircraft) < ammoBefore,
                            "Fixture: the recorded attacks consumed no ammunition");
                    LogUtils.getLogger().info("HOSTILE_AIRCRAFT_ATTACK_MEASURE stop releasedAt={} attacks={}",
                            releasedAt[0], attacks.size());
                    return;
                }
                helper.assertTrue(aircraft.tickCount - invisibleAt[0] <= RELEASE_TICK,
                        "The hostile aircraft kept the invisible admiral as its target for "
                                + (aircraft.tickCount - invisibleAt[0]) + " ticks");
                return;
            }
            int attackTick = attacks.lastTickAgainst(admiral);
            helper.assertTrue(attackTick <= releasedAt[0],
                    "The hostile aircraft attacked the invisible admiral again after dropping the lock at "
                            + "aircraft tick " + releasedAt[0] + " (attack at " + attackTick + " on "
                            + attacks.lastTarget() + ", ammo " + ammoBefore + " -> " + ammo(aircraft) + ")");
            helper.assertTrue(aircraft.getEntityTarget() != admiral,
                    "The hostile aircraft re-targeted the invisible admiral at aircraft tick "
                            + aircraft.tickCount);
            if (stoppedAfter[0] < 0 && !attackGoalRunning(aircraft)) {
                stoppedAfter[0] = aircraft.tickCount - releasedAt[0];
                helper.assertTrue(stoppedAfter[0] <= 2,
                        "The hostile aircraft's attack goal ran for " + stoppedAfter[0]
                                + " ticks after the lock was released");
                LogUtils.getLogger().info("HOSTILE_AIRCRAFT_ATTACK_MEASURE stop stoppedAfter={}",
                        stoppedAfter[0]);
            }
            if (aircraft.tickCount - releasedAt[0] >= OBSERVATION_TICKS) {
                done[0] = true;
                helper.assertTrue(stoppedAfter[0] >= 0, "The hostile aircraft's attack goal never stopped");
                LogUtils.getLogger().info(
                        "HOSTILE_AIRCRAFT_ATTACK_MEASURE stop observed releasedAt={} observedTicks={} attacks={} stoppedAfter={}",
                        releasedAt[0], aircraft.tickCount - releasedAt[0], attacks.size(), stoppedAfter[0]);
                helper.succeed();
            }
        });
    }

    /**
     * The same fixture with the admiral left visible. The attack recorded in the release window
     * shows that the observation changes when the aircraft attacks, and that its ammunition drop
     * comes from those attacks.
     */
    private static void keepsAttacking(GameTestHelper helper, BasicEntityShipHostile host,
            ServerPlayer admiral, BasicEntityAirplane aircraft, AttackLog attacks) {
        int ammoBefore = ammo(aircraft);
        boolean[] done = {false};
        helper.onEachTick(() -> {
            if (done[0]) {
                return;
            }
            hold(helper, host, HOST_POSITION);
            hold(helper, aircraft, AIRCRAFT_POSITION);
            helper.assertTrue(host.isAlive() && aircraft.isAlive() && admiral.isAlive(),
                    "Fixture: an entity died before the control window ended at aircraft tick "
                            + aircraft.tickCount);
            helper.assertTrue(host.getEntityTarget() == null,
                    "Fixture: the hostile host acquired a target: " + host.getEntityTarget());
            helper.assertTrue(!admiral.isInvisible(), "Fixture: the control admiral became invisible");
            helper.assertTrue(aircraft.getEntityTarget() == admiral,
                    "The hostile aircraft lost its visible admiral at aircraft tick "
                            + aircraft.tickCount + ": " + aircraft.getEntityTarget());
            if (aircraft.tickCount >= RELEASE_TICK + OBSERVATION_TICKS) {
                done[0] = true;
                int attackTick = attacks.lastTickAgainst(admiral);
                helper.assertTrue(attackTick >= RELEASE_TICK,
                        "The control aircraft did not attack the visible admiral between aircraft ticks "
                                + RELEASE_TICK + " and " + (RELEASE_TICK + OBSERVATION_TICKS)
                                + " (last attack " + attacks.lastTick() + ")");
                helper.assertTrue(ammo(aircraft) < ammoBefore,
                        "Fixture: the recorded attacks consumed no ammunition");
                LogUtils.getLogger().info(
                        "HOSTILE_AIRCRAFT_ATTACK_MEASURE control observedTicks={} attackAt={} ammo={}",
                        aircraft.tickCount, attackTick, ammo(aircraft));
                helper.succeed();
            }
        });
    }

    private static BasicEntityShipHostile hostile(
            GameTestHelper helper, GameTestEntities entities, Vec3 position) {
        BasicEntityShipHostile hostile = (BasicEntityShipHostile) ModEntities.BB_KIRISHIMA_MOB.get()
                .create(helper.getLevel());
        helper.assertTrue(hostile != null, "Failed to create the hostile host fixture");
        entities.add(hostile);
        hostile.initAttrs(3);
        hostile.setInvulnerable(true);
        hostile.setNoGravity(true);
        hostile.setHealth(hostile.getMaxHealth());
        move(helper, hostile, position);
        helper.assertTrue(helper.getLevel().addFreshEntity(hostile), "Failed to add the hostile host fixture");
        // The aircraft must inherit no target from its host, so the host acquires none at all.
        GameTestEntities.removeAllGoalsEachTick(helper, hostile);
        GameTestEntities.assertRegistered(helper, hostile);
        return hostile;
    }

    private static ServerPlayer admiral(
            GameTestHelper helper, GameTestEntities entities, String name, Vec3 position) {
        ServerPlayer admiral = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), name));
        entities.add(admiral);
        admiral.getAbilities().invulnerable = false;
        admiral.setInvulnerable(true);
        admiral.setNoGravity(true);
        move(helper, admiral, position);
        admiral.setInvisible(false);
        helper.getLevel().addNewPlayer(admiral);
        GameTestEntities.assertRegistered(helper, admiral);
        GameTestEntities.onCompletion(helper, () -> helper.getLevel().removePlayerImmediately(
                admiral, RemovalReason.DISCARDED), "aircraft attack admiral cleanup");
        return admiral;
    }

    private static void prepareAircraft(GameTestHelper helper, GameTestEntities entities,
            BasicEntityAirplane aircraft, BasicEntityShipHostile host, Entity target) {
        entities.add(aircraft);
        aircraft.initAttrs(host, target, 1, (float) host.getY());
        // Keep the attack interval short enough that the observation window covers the next attack.
        aircraft.getAttrs().setAttrsBuffed(ID.Attrs.SPD, 1000F);
        helper.assertTrue(aircraft.getAttrs().getAttackSpeed() == 1000F,
                "Aircraft attack speed was not applied");
        if (aircraft.useAmmoLight()) {
            aircraft.setAmmoLight(AMMO);
        }
        if (aircraft.useAmmoHeavy()) {
            aircraft.setAmmoHeavy(AMMO);
        }
        helper.assertTrue(ammo(aircraft) == AMMO, "Fixture: the aircraft ammunition was not set");
        aircraft.setInvulnerable(true);
        move(helper, aircraft, AIRCRAFT_POSITION);
        helper.assertTrue(helper.getLevel().addFreshEntity(aircraft),
                "Failed to add the hostile aircraft fixture");
        GameTestEntities.assertRegistered(helper, aircraft);
        helper.assertTrue(aircraft.getEntityTarget() == target,
                "Fixture: the aircraft must start with the visible admiral as its target");
        helper.assertTrue(!target.isInvisible(), "Fixture: the admiral must start visible");
    }

    private static int ammo(BasicEntityAirplane aircraft) {
        return aircraft.useAmmoHeavy() ? aircraft.getAmmoHeavy() : aircraft.getAmmoLight();
    }

    /** Whether the aircraft's own attack goal is running, read without changing it. */
    private static boolean attackGoalRunning(BasicEntityAirplane aircraft) {
        try {
            Field field = Mob.class.getDeclaredField("goalSelector");
            field.setAccessible(true);
            GoalSelector selector = (GoalSelector) field.get(aircraft);
            return selector.getRunningGoals()
                    .anyMatch(goal -> goal.getGoal() instanceof ShipAircraftAttackGoal);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Cannot inspect the aircraft goal selector", error);
        }
    }

    private static void move(GameTestHelper helper, Entity entity, Vec3 position) {
        Vec3 absolute = helper.absoluteVec(position);
        entity.moveTo(absolute.x, absolute.y, absolute.z, 0F, 0F);
    }

    /** Keeps a fixture at its place: the aircraft's own travel would otherwise carry it away. */
    private static void hold(GameTestHelper helper, Entity entity, Vec3 position) {
        move(helper, entity, position);
        entity.setDeltaMovement(Vec3.ZERO);
    }

    /** The attack calls the aircraft's own attack goal made, in order, with the target of each. */
    private static final class AttackLog {
        private final List<Attack> attacks = new ArrayList<>();

        private void record(Entity target, int tick) {
            this.attacks.add(new Attack(target, tick));
        }

        private int size() {
            return this.attacks.size();
        }

        private int lastTick() {
            return this.attacks.isEmpty() ? -1 : this.attacks.get(this.attacks.size() - 1).tick();
        }

        private Entity lastTarget() {
            return this.attacks.isEmpty() ? null : this.attacks.get(this.attacks.size() - 1).target();
        }

        private int lastTickAgainst(Entity target) {
            for (int i = this.attacks.size() - 1; i >= 0; i--) {
                Attack attack = this.attacks.get(i);
                if (attack.target() == target) {
                    return attack.tick();
                }
            }
            return -1;
        }
    }

    private record Attack(Entity target, int tick) {
    }

    private static final class RecordingAirplaneT extends EntityAirplaneTMob {
        private final AttackLog attacks;

        private RecordingAirplaneT(Level level, AttackLog attacks) {
            super(ModEntities.AIRPLANE_T_MOB.get(), level);
            this.attacks = attacks;
        }

        @Override
        public boolean attackEntityWithAmmo(Entity target) {
            this.attacks.record(target, this.tickCount);
            return super.attackEntityWithAmmo(target);
        }

        @Override
        public boolean attackEntityWithHeavyAmmo(Entity target) {
            this.attacks.record(target, this.tickCount);
            boolean attacked = super.attackEntityWithHeavyAmmo(target);
            // Remove the projectile the real attack launched: another test's fixture may look for
            // missiles around itself in the shared world.
            this.level().getEntitiesOfClass(EntityAbyssMissile.class, this.getBoundingBox().inflate(2D),
                    missile -> missile.getHostEntity() == this).forEach(Entity::discard);
            return attacked;
        }
    }

    private static final class RecordingAirplaneZero extends EntityAirplaneZeroMob {
        private final AttackLog attacks;

        private RecordingAirplaneZero(Level level, AttackLog attacks) {
            super(ModEntities.AIRPLANE_ZERO_MOB.get(), level);
            this.attacks = attacks;
        }

        @Override
        public boolean attackEntityWithAmmo(Entity target) {
            this.attacks.record(target, this.tickCount);
            return super.attackEntityWithAmmo(target);
        }

        @Override
        public boolean attackEntityWithHeavyAmmo(Entity target) {
            this.attacks.record(target, this.tickCount);
            return super.attackEntityWithHeavyAmmo(target);
        }
    }
}
