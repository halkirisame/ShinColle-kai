package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipTargetAuthorityGoal;
import com.lulan.shincolle.ai.domain.ShipAiCompatibilityRules;
import com.lulan.shincolle.ai.domain.TargetLock;
import com.lulan.shincolle.ai.domain.TargetPredicateEvaluator;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.domain.TargetSource;
import com.lulan.shincolle.ai.observation.MinecraftTargetClassificationAdapter;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.handler.ConfigHandler;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/** Hostile automatic targeting and revenge against a player made invisible. */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileInvisiblePlayerTargetingGameTests {

    private static final Vec3 SHIP_POSITION = new Vec3(2.5D, 2D, 2.5D);
    private static final Vec3 PLAYER_POSITION = new Vec3(8.5D, 2D, 2.5D);
    private static final Vec3 CONTROL_SHIP_POSITION = new Vec3(2.5D, 2D, 40.5D);
    private static final Vec3 CONTROL_PLAYER_POSITION = new Vec3(8.5D, 2D, 40.5D);
    private static final int ACQUISITION_DEADLINE = 120;
    private static final int AUTOMATIC_OBSERVATION_TICKS = 120;
    private static final int REACQUISITION_OBSERVATION_TICKS = 40;

    private HostileInvisiblePlayerTargetingGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200,
            batch = "isolated_hostile_invisible_player_automatic")
    public static void hostileDoesNotAcquireInvisiblePlayer(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile invisibleHostile = hostile(helper, entities, SHIP_POSITION);
            BasicEntityShipHostile controlHostile = hostile(helper, entities, CONTROL_SHIP_POSITION);
            ServerPlayer invisiblePlayer = player(helper, entities,
                    "hostile_invisible_target", PLAYER_POSITION, true);
            ServerPlayer controlPlayer = player(helper, entities,
                    "hostile_visible_control", CONTROL_PLAYER_POSITION, false);
            Set<UUID> fixtureIds = Set.of(invisibleHostile.getUUID(), controlHostile.getUUID(),
                    invisiblePlayer.getUUID(), controlPlayer.getUUID());
            clearStrayAutomaticTargets(helper, invisibleHostile, fixtureIds);
            clearStrayAutomaticTargets(helper, controlHostile, fixtureIds);
            helper.assertTrue(ConfigHandler.mobShipsAttackPlayer(),
                    "Fixture: hostile ships must be allowed to attack players");
            helper.assertTrue(invisiblePlayer.isInvisible() && !controlPlayer.isInvisible(),
                    "Fixture: player visibility does not match the fixture");
            helper.assertTrue(!invisiblePlayer.getAbilities().invulnerable
                            && !controlPlayer.getAbilities().invulnerable,
                    "Fixture: the player ability must not mark these players invulnerable");
            int[] elapsed = {0};
            helper.onEachTick(() -> {
                elapsed[0]++;
                if (elapsed[0] < 40) {
                    return;
                }
                boolean acquiredInvisible = invisibleHostile.currentTargetLock()
                        .filter(lock -> lock.target().uuid().equals(invisiblePlayer.getUUID()))
                        .isPresent()
                        || invisibleHostile.getTarget() == invisiblePlayer;
                helper.assertTrue(!acquiredInvisible,
                        "Hostile automatically selected the invisible player: "
                                + describeLock(helper, invisibleHostile, fixtureIds));
                helper.assertTrue(invisibleHostile.currentTargetLock().isEmpty(),
                        "Hostile acquired a target while only the invisible player was in range: "
                                + describeLock(helper, invisibleHostile, fixtureIds));
                if (elapsed[0] < AUTOMATIC_OBSERVATION_TICKS) {
                    return;
                }
                helper.assertTrue(controlHostile.currentTargetLock()
                                .filter(lock -> lock.source() == TargetSource.AUTO
                                        && lock.target().uuid().equals(controlPlayer.getUUID()))
                                .isPresent()
                                && controlHostile.getTarget() == controlPlayer,
                        "Fixture: hostile did not acquire the visible control player: "
                                + describeLock(helper, controlHostile, fixtureIds));
                helper.succeed();
            });
        }, SHIP_POSITION, PLAYER_POSITION, CONTROL_SHIP_POSITION, CONTROL_PLAYER_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 300,
            batch = "isolated_hostile_invisible_player_lock_drop")
    public static void hostileDropsInvisibleLockWithoutReselecting(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile hostile = hostile(helper, entities, SHIP_POSITION);
            ServerPlayer player = player(helper, entities,
                    "hostile_invisible_lock", PLAYER_POSITION, false);
            Set<UUID> fixtureIds = Set.of(hostile.getUUID(), player.getUUID());
            clearStrayAutomaticTargets(helper, hostile, fixtureIds);
            helper.assertTrue(ConfigHandler.mobShipsAttackPlayer(),
                    "Fixture: hostile ships must be allowed to attack players");
            int[] elapsed = {0};
            int[] invisibleAt = {-1};
            int[] dropAfter = {-1};
            int[] observeLeft = {-1};
            boolean[] reacquired = {false};
            helper.onEachTick(() -> {
                elapsed[0]++;
                if (invisibleAt[0] < 0) {
                    boolean acquired = hostile.currentTargetLock()
                            .filter(lock -> lock.source() == TargetSource.AUTO
                                    && lock.target().uuid().equals(player.getUUID()))
                            .isPresent()
                            && hostile.getTarget() == player;
                    if (acquired) {
                        invisibleAt[0] = hostile.getTickExisted();
                        player.setInvisible(true);
                        helper.assertTrue(player.isInvisible(), "Fixture: player did not become invisible");
                        return;
                    }
                    helper.assertTrue(elapsed[0] < ACQUISITION_DEADLINE,
                            "Fixture: hostile did not acquire the visible player: "
                                    + describeLock(helper, hostile, fixtureIds));
                    return;
                }
                if (dropAfter[0] < 0) {
                    if (hostile.currentTargetLock().isEmpty()) {
                        dropAfter[0] = hostile.getTickExisted() - invisibleAt[0];
                        helper.assertTrue(dropAfter[0] <= 64,
                                "The invisible lock took more than 64 ticks to drop: " + dropAfter[0]);
                        observeLeft[0] = REACQUISITION_OBSERVATION_TICKS;
                        return;
                    }
                    helper.assertTrue(elapsed[0] < ACQUISITION_DEADLINE + 100,
                            "Fixture: the invisible lock never dropped: "
                                    + describeLock(helper, hostile, fixtureIds));
                    return;
                }
                observeLeft[0]--;
                boolean selectedAgain = hostile.currentTargetLock()
                        .filter(lock -> lock.target().uuid().equals(player.getUUID()))
                        .isPresent()
                        || hostile.getTarget() == player;
                reacquired[0] |= selectedAgain;
                helper.assertTrue(!selectedAgain,
                        "Hostile automatically re-selected the invisible player after the lock dropped: "
                                + describeLock(helper, hostile, fixtureIds));
                if (observeLeft[0] <= 0) {
                    Entity vanillaTarget = hostile.getTarget();
                    helper.assertTrue(vanillaTarget == null,
                            "Hostile kept a vanilla target after the invisible lock dropped: "
                                    + (vanillaTarget == null ? "none" : describe(helper, vanillaTarget, fixtureIds)));
                    LogUtils.getLogger().info("INVISIBLE_HOSTILE_MEASURE lockDrop dropAfter={} reacquired={}",
                            dropAfter[0], reacquired[0]);
                    helper.succeed();
                }
            });
        }, SHIP_POSITION, PLAYER_POSITION);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 260,
            batch = "isolated_hostile_invisible_player_revenge")
    public static void invisiblePlayerAttackStillLocksRevenge(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            BasicEntityShipHostile hostile = hostile(helper, entities, SHIP_POSITION);
            ServerPlayer player = player(helper, entities,
                    "hostile_invisible_attacker", PLAYER_POSITION, true);
            helper.assertTrue(ConfigHandler.mobShipsAttackPlayer(),
                    "Fixture: hostile ships must be allowed to attack players");
            helper.assertTrue(player.isInvisible(), "Fixture: the attacker must be invisible");
            helper.assertTrue(!player.getAbilities().invulnerable,
                    "Fixture: the attacker's ability must not be invulnerable");
            hostile.setInvulnerable(false);
            hostile.setHealth(hostile.getMaxHealth());
            hostile.getAttrs().setAttrsBuffed(ID.Attrs.DODGE, 0F);
            helper.assertTrue(hostile.getAttrs().getAttrsBuffed(ID.Attrs.DODGE) == 0F,
                    "Fixture: the hostile must not dodge the hit");
            // Before the first scan at tick 16, so the hit is recorded as revenge, not an automatic lock.
            hostile.tickCount = 4;
            helper.assertTrue(!hostile.isInvulnerableTo(hostile.damageSources().playerAttack(player)),
                    "Fixture: the hostile must be hurtable by the invisible player");
            float health = hostile.getHealth();
            helper.assertTrue(hostile.hurt(hostile.damageSources().playerAttack(player), 1F)
                            && hostile.getHealth() < health,
                    "The invisible player's hit must land on the hostile");
            helper.assertTrue(hostile.getEntityRevengeTarget() == player
                            && hostile.getEntityRevengeTime() == hostile.getTickExisted(),
                    "The hit did not record the invisible player as a revenge target");
            int hitTick = hostile.getTickExisted();
            int[] elapsed = {0};
            int[] acquiredAfter = {-1};
            int[] droppedAfter = {-1};
            int[] dropElapsed = {-1};
            String[] reacquiredSource = {""};
            helper.onEachTick(() -> {
                elapsed[0]++;
                var lock = hostile.currentTargetLock();
                if (acquiredAfter[0] < 0) {
                    if (lock.filter(current -> current.source() == TargetSource.REVENGE
                            && current.target().uuid().equals(player.getUUID())).isPresent()) {
                        acquiredAfter[0] = hostile.getTickExisted() - hitTick;
                        helper.assertTrue(hostile.getTarget() == player,
                                "The revenge lock was not projected to the hostile's target");
                    } else {
                        helper.assertTrue(elapsed[0] < 80,
                                "Fixture: hostile did not lock the invisible attacker as revenge: " + lock);
                    }
                } else if (droppedAfter[0] < 0) {
                    if (lock.isEmpty()) {
                        droppedAfter[0] = hostile.getTickExisted() - hitTick;
                        dropElapsed[0] = elapsed[0];
                    }
                } else {
                    if (reacquiredSource[0].isEmpty() && lock.isPresent()) {
                        reacquiredSource[0] = lock.get().source().name();
                    }
                    if (elapsed[0] - dropElapsed[0] >= REACQUISITION_OBSERVATION_TICKS) {
                        LogUtils.getLogger().info(
                                "INVISIBLE_HOSTILE_MEASURE revenge acquiredAfter={} droppedAfter={} reacquiredSource={}",
                                acquiredAfter[0], droppedAfter[0],
                                reacquiredSource[0].isEmpty() ? "none" : reacquiredSource[0]);
                        helper.succeed();
                    }
                }
            });
        }, SHIP_POSITION, PLAYER_POSITION);
    }

    private static BasicEntityShipHostile hostile(
            GameTestHelper helper, GameTestEntities entities, Vec3 position) {
        BasicEntityShipHostile hostile = entities.add(
                ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
        helper.assertTrue(hostile != null, "Failed to create hostile ship fixture");
        hostile.initAttrs(3);
        hostile.setInvulnerable(true);
        hostile.setNoGravity(true);
        move(helper, hostile, position);
        helper.assertTrue(helper.getLevel().addFreshEntity(hostile), "Failed to add hostile ship fixture");
        GameTestEntities.removeGoalsEachTick(helper, hostile,
                goal -> !(goal instanceof ShipTargetAuthorityGoal));
        return hostile;
    }

    private static ServerPlayer player(
            GameTestHelper helper, GameTestEntities entities, String name, Vec3 position,
            boolean invisible) {
        ServerPlayer player = entities.add(FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), name)));
        player.getAbilities().invulnerable = false;
        player.setInvulnerable(true);
        player.setNoGravity(true);
        move(helper, player, position);
        player.setInvisible(invisible);
        helper.getLevel().addNewPlayer(player);
        GameTestEntities.onCompletion(helper, () -> helper.getLevel().removePlayerImmediately(
                player, RemovalReason.DISCARDED), "targeting player cleanup");
        return player;
    }

    private static void move(GameTestHelper helper, Entity entity, Vec3 position) {
        Vec3 absolute = helper.absoluteVec(position);
        entity.moveTo(absolute.x, absolute.y, absolute.z, 0F, 0F);
    }

    /**
     * Removes the entities another test left inside the hostile's automatic search volume that the
     * hostile-automatic predicate accepts, so this fixture can promise that nothing but its own
     * subjects is lockable there. Forge starts the next GameTest batch only after every test in the
     * current batch has finished (GameTestBatchRunner#runBatch), and every test here has its own
     * batch, so no other test is running at this point; GameTestEntities only cleans up what it
     * tracks. The volume and the predicate are the ones ShipTargetAuthorityGoal#scan uses.
     */
    private static void clearStrayAutomaticTargets(
            GameTestHelper helper, BasicEntityShipHostile hostile, Set<UUID> fixtureIds) {
        int range = ShipAiCompatibilityRules.hostileTargetSearchRange(
                hostile.getAttrs().getAttackRange(), hostile.getStateMinor(ID.M.FollowMax));
        AABB volume = hostile.getBoundingBox().inflate(range,
                ShipAiCompatibilityRules.targetSearchVerticalInflation(range), range);
        TargetPredicatePolicy policy = ShipTargetAuthorityGoal.targetPolicy(hostile);
        List<Entity> strays = helper.getLevel().getEntities(hostile, volume, entity ->
                !fixtureIds.contains(entity.getUUID())
                        && TargetPredicateEvaluator.test(TargetPredicateKind.HOSTILE_AUTOMATIC,
                                MinecraftTargetClassificationAdapter.classifyDirect(hostile, entity,
                                        TargetPredicateKind.HOSTILE_AUTOMATIC, policy), policy));
        for (Entity stray : strays) {
            helper.assertTrue(!(stray instanceof Player),
                    "Fixture: a player this test did not create is inside the hostile's search range: "
                            + describe(helper, stray, fixtureIds));
            stray.discard();
        }
        if (!strays.isEmpty()) {
            LogUtils.getLogger().info("INVISIBLE_HOSTILE_MEASURE clearedStray count={} {}", strays.size(),
                    strays.stream().map(stray -> describe(helper, stray, fixtureIds)).toList());
        }
    }

    /** Type, position, and whether this test made it, for a failure message about a lock. */
    private static String describeLock(
            GameTestHelper helper, BasicEntityShipHostile hostile, Set<UUID> fixtureIds) {
        return hostile.currentTargetLock()
                .map(lock -> describeLock(helper, lock, fixtureIds))
                .orElse("no lock");
    }

    private static String describeLock(GameTestHelper helper, TargetLock lock, Set<UUID> fixtureIds) {
        Entity target = helper.getLevel().getEntity(lock.target().uuid());
        return lock.source() + " lock on " + (target == null
                ? "an entity no longer in the level (" + lock.target().uuid() + ")"
                : describe(helper, target, fixtureIds));
    }

    private static String describe(GameTestHelper helper, Entity entity, Set<UUID> fixtureIds) {
        Vec3 relative = entity.position().subtract(helper.absoluteVec(Vec3.ZERO));
        return EntityType.getKey(entity.getType())
                + String.format(Locale.ROOT, " at relative (%.2f, %.2f, %.2f), ",
                        relative.x, relative.y, relative.z)
                + (fixtureIds.contains(entity.getUUID()) ? "created by this test" : "not created by this test");
    }
}
