package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.other.EntityAirplaneTMob;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/** A hostile-hosted aircraft drops a lock on a player who turns invisible. */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileAircraftInvisibleLockGameTests {

    private static final Vec3 HOST_POSITION = new Vec3(2.5D, 2D, 2.5D);
    private static final Vec3 PLAYER_POSITION = new Vec3(8.5D, 2D, 2.5D);
    private static final Vec3 AIRCRAFT_POSITION = new Vec3(18.5D, 2D, 2.5D);
    /** A tick that is not a 64-tick boundary, so the invisible lock must survive until one. */
    private static final int INVISIBLE_AT_TICK = 30;
    private static final int RELEASE_DEADLINE = 64;
    private static final int RELEASE_OBSERVATION_TICKS = 40;

    private HostileAircraftInvisibleLockGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200,
            batch = "isolated_hostile_aircraft_invisible_release")
    public static void hostileAircraftDropsInvisibleTargetWithin64Ticks(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer player = player(helper, entities, "aircraft_invisible_target", PLAYER_POSITION);
            EntityAirplaneTMob aircraft = aircraft(helper, entities, host, player, AIRCRAFT_POSITION);
            helper.assertTrue(aircraft.getEntityTarget() == player,
                    "Fixture: the aircraft must start with the visible player as its target");
            helper.assertTrue(!player.isInvisible(), "Fixture: the target must start visible");
            int[] invisibleAt = {-1};
            int[] releasedAt = {-1};
            boolean[] done = {false};
            helper.onEachTick(() -> {
                if (done[0]) {
                    return;
                }
                hold(helper, host, HOST_POSITION);
                hold(helper, aircraft, AIRCRAFT_POSITION);
                helper.assertTrue(host.isAlive() && aircraft.isAlive() && player.isAlive(),
                        "Fixture: an entity died before the observation ended at aircraft tick "
                                + aircraft.tickCount);
                helper.assertTrue(host.getEntityTarget() == null,
                        "Fixture: the hostile host acquired a target: " + host.getEntityTarget());
                if (invisibleAt[0] < 0) {
                    helper.assertTrue(aircraft.getEntityTarget() == player,
                            "Fixture: the aircraft lost the visible player at aircraft tick "
                                    + aircraft.tickCount + ": " + aircraft.getEntityTarget());
                    if (aircraft.tickCount < INVISIBLE_AT_TICK) {
                        return;
                    }
                    player.setInvisible(true);
                    invisibleAt[0] = aircraft.tickCount;
                    helper.assertTrue(player.isInvisible(), "Fixture: the player did not become invisible");
                    return;
                }
                if (releasedAt[0] < 0) {
                    if (aircraft.getEntityTarget() != player) {
                        int releaseAfter = aircraft.tickCount - invisibleAt[0];
                        releasedAt[0] = aircraft.tickCount;
                        helper.assertTrue(releaseAfter <= RELEASE_DEADLINE,
                                "The aircraft dropped the invisible lock only after " + releaseAfter + " ticks");
                        LogUtils.getLogger().info("HOSTILE_AIRCRAFT_INVISIBLE_MEASURE release releaseAfter={}",
                                releaseAfter);
                        return;
                    }
                    helper.assertTrue(aircraft.tickCount - invisibleAt[0] <= RELEASE_DEADLINE,
                            "The hostile aircraft kept the invisible player as its target for "
                                    + (aircraft.tickCount - invisibleAt[0]) + " ticks");
                    return;
                }
                helper.assertTrue(aircraft.getEntityTarget() != player,
                        "The hostile aircraft re-targeted the invisible player after dropping the lock at aircraft tick "
                                + aircraft.tickCount);
                if (aircraft.tickCount - releasedAt[0] >= RELEASE_OBSERVATION_TICKS) {
                    done[0] = true;
                    LogUtils.getLogger().info(
                            "HOSTILE_AIRCRAFT_INVISIBLE_MEASURE observed releasedAt={} observedTicks={}",
                            releasedAt[0], aircraft.tickCount - releasedAt[0]);
                    helper.succeed();
                }
            });
        }, HOST_POSITION, PLAYER_POSITION, AIRCRAFT_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200,
            batch = "isolated_hostile_aircraft_visible_control")
    public static void hostileAircraftKeepsVisibleTargetForTheSameWindow(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile host = hostile(helper, entities, HOST_POSITION);
            ServerPlayer player = player(helper, entities, "aircraft_visible_control", PLAYER_POSITION);
            EntityAirplaneTMob aircraft = aircraft(helper, entities, host, player, AIRCRAFT_POSITION);
            int observedTicks = INVISIBLE_AT_TICK + RELEASE_DEADLINE + RELEASE_OBSERVATION_TICKS;
            boolean[] done = {false};
            helper.onEachTick(() -> {
                if (done[0]) {
                    return;
                }
                hold(helper, host, HOST_POSITION);
                hold(helper, aircraft, AIRCRAFT_POSITION);
                helper.assertTrue(host.isAlive() && aircraft.isAlive() && player.isAlive(),
                        "Fixture: an entity died before the control window ended at aircraft tick "
                                + aircraft.tickCount);
                helper.assertTrue(host.getEntityTarget() == null,
                        "Fixture: the hostile host acquired a target: " + host.getEntityTarget());
                helper.assertTrue(!player.isInvisible(), "Fixture: the control player became invisible");
                helper.assertTrue(aircraft.getEntityTarget() == player,
                        "The hostile aircraft lost its visible target at aircraft tick "
                                + aircraft.tickCount + ": " + aircraft.getEntityTarget());
                if (aircraft.tickCount >= observedTicks) {
                    done[0] = true;
                    LogUtils.getLogger().info("HOSTILE_AIRCRAFT_INVISIBLE_MEASURE control heldTicks={}",
                            aircraft.tickCount);
                    helper.succeed();
                }
            });
        }, HOST_POSITION, PLAYER_POSITION, AIRCRAFT_POSITION);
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

    private static ServerPlayer player(
            GameTestHelper helper, GameTestEntities entities, String name, Vec3 position) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), name));
        entities.add(player);
        player.getAbilities().invulnerable = false;
        player.setInvulnerable(true);
        player.setNoGravity(true);
        move(helper, player, position);
        player.setInvisible(false);
        helper.getLevel().addNewPlayer(player);
        GameTestEntities.assertRegistered(helper, player);
        GameTestEntities.onCompletion(helper, () -> helper.getLevel().removePlayerImmediately(
                player, RemovalReason.DISCARDED), "aircraft target player cleanup");
        return player;
    }

    private static EntityAirplaneTMob aircraft(
            GameTestHelper helper, GameTestEntities entities,
            BasicEntityShipHostile host, Entity target, Vec3 position) {
        EntityAirplaneTMob aircraft = ModEntities.AIRPLANE_T_MOB.get().create(helper.getLevel());
        helper.assertTrue(aircraft != null, "Failed to create the hostile aircraft fixture");
        entities.add(aircraft);
        aircraft.initAttrs(host, target, 1, (float) host.getY());
        move(helper, aircraft, position);
        helper.assertTrue(helper.getLevel().addFreshEntity(aircraft), "Failed to add the hostile aircraft fixture");
        // Movement is not under test; the target handling in the aircraft's own tick is.
        GameTestEntities.removeAllGoalsEachTick(helper, aircraft);
        GameTestEntities.assertRegistered(helper, aircraft);
        return aircraft;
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
}
