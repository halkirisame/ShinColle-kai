package com.lulan.shincolle.ai.perf;

import com.lulan.shincolle.ai.ShipResourceGate;
import com.lulan.shincolle.ai.domain.ClassifiedTargetObservation;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.RelationClassification;
import com.lulan.shincolle.ai.domain.RelationClassifier;
import com.lulan.shincolle.ai.domain.RelationIdentity;
import com.lulan.shincolle.ai.domain.RelationPolicy;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.TargetObservationProfiler;
import com.lulan.shincolle.ai.domain.TargetPredicateFacts;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.domain.TargetTraitClassification;
import com.lulan.shincolle.ai.domain.TargetTraitClassifier;
import com.lulan.shincolle.ai.domain.TargetTraitKind;
import com.lulan.shincolle.ai.domain.TeamRelationSnapshot;
import com.lulan.shincolle.ai.domain.action.ActionInhibitReason;
import com.lulan.shincolle.ai.domain.task.ShipResourceRules;
import com.lulan.shincolle.ai.observation.MinecraftTargetClassificationAdapter;
import com.lulan.shincolle.ai.observation.MinecraftTargetResolver;
import com.lulan.shincolle.ai.observation.TargetTraitAssignment;
import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipFloating;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.team.TeamData;
import com.lulan.shincolle.utility.EntityHelper;
import com.lulan.shincolle.utility.TeamHelper;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryObject;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntFunction;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exhaustive equivalence and boundary tests verifying that optimized server hotpaths
 * (TeamHelper, TargetTraitClassifier, MinecraftTargetClassificationAdapter,
 * MinecraftTargetResolver, EntityHelper, ShipResourceRules, and ShipResourceGate)
 * preserve exact behavior across all edge cases.
 */
class Wave3OptimizationEquivalenceTest {
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");
    private static final DimensionKey NETHER = new DimensionKey("minecraft", "the_nether");

    @BeforeAll
    static void bootstrapRegistries() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (!bootstrapped.getBoolean(null)) {
            bootstrapped.setBoolean(null, true);
            BuiltInRegistries.bootStrap();
        }
        Blocks.AIR.defaultBlockState().initCache();
        Blocks.WATER.defaultBlockState().initCache();
        Blocks.LAVA.defaultBlockState().initCache();
        Blocks.STONE.defaultBlockState().initCache();
    }

    @Test
    void teamHelperMatchesPureRelationClassifierAcrossAllPidCombinations() throws Exception {
        HashMap<Integer, TeamData> prevTeams = swapStaticField(
                ServerDataManager.class, "mapTeamID", new HashMap<Integer, TeamData>());
        try {
            TeamData t100 = new TeamData(100, "T100", "L100");
            List<Integer> allies100 = new ArrayList<>();
            allies100.add(null);
            allies100.add(300);
            t100.setTeamAllyList(allies100);
            List<Integer> banned100 = new ArrayList<>();
            banned100.add(null);
            banned100.add(400);
            t100.setTeamBannedList(banned100);

            TeamData t200 = new TeamData(200, "T200", "L200");
            TeamData t300 = new TeamData(300, "T300", "L300");
            TeamData t400 = new TeamData(400, "T400", "L400");
            TeamData t500 = new TeamData(500, "T500", "L500");
            t500.setTeamBannedList(new ArrayList<>(List.of(500)));

            Map<Integer, TeamData> worldTeams = ServerDataManager.getAllTeamWorldData();
            worldTeams.put(100, t100);
            worldTeams.put(200, t200);
            worldTeams.put(300, t300);
            worldTeams.put(400, t400);
            worldTeams.put(500, t500);

            int[] pids = {
                    Integer.MIN_VALUE, -1000, -100, -2, -1, 0, 1, 100, 200, 300, 400, 500, Integer.MAX_VALUE
            };
            for (int hostPid : pids) {
                for (int targetPid : pids) {
                    RelationClassification refAlly = referenceClassify(worldTeams, hostPid, targetPid, hostPid != targetPid);
                    RelationClassification refBan = referenceClassify(worldTeams, hostPid, targetPid, true);
                    assertEquals(refAlly.allied(), TeamHelper.checkIsAlly(hostPid, targetPid),
                            "checkIsAlly mismatch for (" + hostPid + ", " + targetPid + ")");
                    assertEquals(refBan.banned(), TeamHelper.checkIsBanned(hostPid, targetPid),
                            "checkIsBanned mismatch for (" + hostPid + ", " + targetPid + ")");
                }
            }
        } finally {
            swapStaticField(ServerDataManager.class, "mapTeamID", prevTeams);
        }
    }

    @Test
    void targetTraitClassifierMatchesReferenceAcrossAllFlagAndTraitCombinations() {
        List<Set<TargetTraitKind>> registeredCases = List.of(
                Set.of(),
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE),
                Set.of(TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE),
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE, TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE));

        for (int mask = 0; mask < 32; mask++) {
            boolean airplane = (mask & 1) != 0;
            boolean missile = (mask & 2) != 0;
            boolean submarine = (mask & 4) != 0;
            boolean friendlyShip = (mask & 8) != 0;
            boolean hostileShip = (mask & 16) != 0;

            TargetPredicateFacts facts = new TargetPredicateFacts(
                    true, true, true, false, false, false, false, false, false,
                    false, true, airplane, missile, submarine, friendlyShip, false,
                    hostileShip, false, false, false, false);

            for (Set<TargetTraitKind> registered : registeredCases) {
                EnumSet<TargetTraitKind> expected = registered.isEmpty()
                        ? EnumSet.noneOf(TargetTraitKind.class)
                        : EnumSet.copyOf(registered);
                if (airplane) {
                    expected.add(TargetTraitKind.AIRBORNE);
                    expected.add(TargetTraitKind.ANTI_AIR_ELIGIBLE);
                    expected.add(TargetTraitKind.SUMMONED);
                }
                if (missile) {
                    expected.add(TargetTraitKind.ANTI_AIR_ELIGIBLE);
                    expected.add(TargetTraitKind.SPECIAL);
                }
                if (submarine) {
                    expected.add(TargetTraitKind.SUBMARINE);
                    expected.add(TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE);
                }
                if (friendlyShip || hostileShip) {
                    expected.add(TargetTraitKind.SHIP);
                }

                TargetTraitClassification actual = TargetTraitClassifier.classify(facts, registered);
                assertEquals(expected, actual.traits(),
                        "Trait mismatch for mask=" + mask + " registered=" + registered);
            }
        }
    }

    @Test
    void classifyDirectMatchesFullClassifyAcrossAllKindsAndPolicies() throws Exception {
        HashMap<Integer, String> prevUnattackable = swapStaticField(
                ServerDataManager.class, "unattackableTargetClass", new HashMap<Integer, String>());
        HashMap<Integer, HashMap<Integer, String>> prevCustom = swapStaticField(
                ServerDataManager.class, "customTargetClass", new HashMap<Integer, HashMap<Integer, String>>());
        try (AutoCloseable ignored = TargetTraitAssignment.overrideForTest(type -> Set.of())) {
            ColumnLevel level = ColumnLevel.create(Level.OVERWORLD, y -> Blocks.AIR.defaultBlockState());
            TestShip source = TestShip.create(level, 100, false, 0);
            TestZombie normalTarget = TestZombie.create(level, UUID.randomUUID(), true, false);
            TestZombie invisibleTarget = TestZombie.create(level, UUID.randomUUID(), true, true);
            TestZombie deadTarget = TestZombie.create(level, UUID.randomUUID(), false, false);

            TargetPredicatePolicy[] policies = {
                    new TargetPredicatePolicy(false, false, false, 0, false),
                    new TargetPredicatePolicy(true, true, true, 1, true),
                    new TargetPredicatePolicy(false, true, false, 2, false)
            };
            Entity[] targets = {normalTarget, invisibleTarget, deadTarget, source};

            for (TargetPredicateKind kind : TargetPredicateKind.values()) {
                for (TargetPredicatePolicy policy : policies) {
                    for (Entity target : targets) {
                        ClassifiedTargetObservation expected = MinecraftTargetClassificationAdapter.classify(
                                source, target, kind, policy, 42L, TargetObservationProfiler.NOOP)
                                .classification().value();
                        ClassifiedTargetObservation actual = MinecraftTargetClassificationAdapter.classifyDirect(
                                source, target, kind, policy);
                        assertEquals(expected, actual,
                                "classifyDirect diverged for kind=" + kind + " target=" + target.getClass().getSimpleName());
                    }
                }
            }

            // Unattackable class list hit via cached simpleNameHash
            ServerDataManager.getUnattackableTargetClass().put(
                    TestZombie.class.getSimpleName().hashCode(), TestZombie.class.getSimpleName());
            ClassifiedTargetObservation blockedExpected = MinecraftTargetClassificationAdapter.classify(
                    source, normalTarget, TargetPredicateKind.FRIENDLY_AUTOMATIC, policies[0],
                    42L, TargetObservationProfiler.NOOP).classification().value();
            ClassifiedTargetObservation blockedActual = MinecraftTargetClassificationAdapter.classifyDirect(
                    source, normalTarget, TargetPredicateKind.FRIENDLY_AUTOMATIC, policies[0]);
            assertTrue(blockedActual.entity().entityInvulnerable());
            assertEquals(blockedExpected, blockedActual);
        } finally {
            swapStaticField(ServerDataManager.class, "unattackableTargetClass", prevUnattackable);
            swapStaticField(ServerDataManager.class, "customTargetClass", prevCustom);
        }
    }

    @Test
    void targetResolverStaticMatchesValidatingInstanceAcrossEdgeCases() throws Exception {
        ColumnLevel level = ColumnLevel.create(Level.OVERWORLD, y -> Blocks.AIR.defaultBlockState());
        UUID aliveId = UUID.randomUUID();
        UUID deadId = UUID.randomUUID();
        UUID missingId = UUID.randomUUID();
        UUID mismatchedId = UUID.randomUUID();

        TestZombie alive = TestZombie.create(level, aliveId, true, false);
        TestZombie dead = TestZombie.create(level, deadId, false, false);
        TestZombie wrongUuidEntity = TestZombie.create(level, UUID.randomUUID(), true, false);
        level.registerEntity(aliveId, alive);
        level.registerEntity(deadId, dead);
        level.registerEntity(mismatchedId, wrongUuidEntity);

        MinecraftTargetResolver resolver = new MinecraftTargetResolver(level);
        TargetHandle[] handles = {
                new TargetHandle(aliveId, OVERWORLD),
                new TargetHandle(aliveId, NETHER),
                new TargetHandle(deadId, OVERWORLD),
                new TargetHandle(missingId, OVERWORLD),
                new TargetHandle(mismatchedId, OVERWORLD)
        };

        for (TargetHandle handle : handles) {
            Entity expected = resolver.resolve(handle).orElse(null);
            Entity actual = MinecraftTargetResolver.resolveEntity(level, handle);
            assertSame(expected, actual, "resolveEntity diverged for handle=" + handle);
        }
        assertSame(alive, MinecraftTargetResolver.resolveEntity(level, handles[0]));
        assertNull(MinecraftTargetResolver.resolveEntity(level, handles[1]));
        assertNull(MinecraftTargetResolver.resolveEntity(level, handles[2]));
        assertNull(MinecraftTargetResolver.resolveEntity(level, handles[3]));
        assertNull(MinecraftTargetResolver.resolveEntity(level, handles[4]));
    }

    @Test
    void dimensionKeyCacheEnforcesStrictCapacityAndReturnsEqualKeys() throws Exception {
        Field cacheField = com.lulan.shincolle.ai.observation.MinecraftEntityObservationAdapter.class
                .getDeclaredField("DIMENSION_KEY_CACHE");
        cacheField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<net.minecraft.resources.ResourceLocation, DimensionKey> cache =
                (Map<net.minecraft.resources.ResourceLocation, DimensionKey>) cacheField.get(null);
        Map<net.minecraft.resources.ResourceLocation, DimensionKey> snapshot = new HashMap<>(cache);
        cache.clear();
        try {
            for (int i = 0; i < 80; i++) {
                net.minecraft.resources.ResourceLocation id =
                        new net.minecraft.resources.ResourceLocation("test_dim", "dim_" + i);
                DimensionKey key = com.lulan.shincolle.ai.observation.MinecraftEntityObservationAdapter
                        .dimensionKey(id);
                assertEquals("test_dim", key.namespace());
                assertEquals("dim_" + i, key.path());
            }
            assertEquals(64, cache.size(), "DimensionKey cache must never exceed 64 entries");
            DimensionKey firstAgain = com.lulan.shincolle.ai.observation.MinecraftEntityObservationAdapter
                    .dimensionKey(new net.minecraft.resources.ResourceLocation("test_dim", "dim_0"));
            assertSame(cache.get(new net.minecraft.resources.ResourceLocation("test_dim", "dim_0")), firstAgain);
        } finally {
            cache.clear();
            cache.putAll(snapshot);
        }
    }

    @Test
    void entityHelperSinglePassMatchesTwoPassAcrossAllColumnTopologiesAndHalvesWorldLookups() throws Exception {
        // 1. Deep 16-block water with air above
        verifyNavigatorTopology(
                y -> (y >= 48 && y < 64) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                48.25D, 48.25D, 48);

        // 2. Water capped by stone (CanFloatUp must be false)
        verifyNavigatorTopology(
                y -> {
                    if (y >= 50 && y < 55) return Blocks.WATER.defaultBlockState();
                    if (y == 55) return Blocks.STONE.defaultBlockState();
                    return Blocks.AIR.defaultBlockState();
                },
                50.5D, 50.5D, 50);

        // 3. Mixed fluid column: water below lava below air (depth counts both; surface stops at water)
        verifyNavigatorTopology(
                y -> {
                    if (y == 60) return Blocks.WATER.defaultBlockState();
                    if (y == 61) return Blocks.LAVA.defaultBlockState();
                    return Blocks.AIR.defaultBlockState();
                },
                60.1D, 60.1D, 60);

        // 4. Dry air (no liquid)
        verifyNavigatorTopology(y -> Blocks.AIR.defaultBlockState(), 64.0D, 64.0D, 64);

        // 5. Build height ceiling boundary (water up to maxBuildHeight - 1)
        verifyNavigatorTopology(
                y -> (y >= 316 && y < 320) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(),
                316.75D, 316.75D, 316);

        // 6. Feet Y differs from blockPosition().getY() across distinct fluids:
        // feet at Y=49 (water) vs blockPosition at Y=50..51 (lava) -> fallback must choose lava top Y=51, not water Y=49.
        verifyNavigatorTopology(
                y -> {
                    if (y == 49) return Blocks.WATER.defaultBlockState();
                    if (y == 50 || y == 51) return Blocks.LAVA.defaultBlockState();
                    return Blocks.AIR.defaultBlockState();
                },
                50.0D, 49.0D, 50);
        ColumnLevel distinctLevel = ColumnLevel.create(Level.OVERWORLD, y -> {
            if (y == 49) return Blocks.WATER.defaultBlockState();
            if (y == 50 || y == 51) return Blocks.LAVA.defaultBlockState();
            return Blocks.AIR.defaultBlockState();
        });
        TestFloatingMob distinctMob = TestFloatingMob.create(distinctLevel, 0.5D, 50.0D, 0.5D, 49.0D, 50);
        EntityHelper.updateShipNavigator(distinctMob);
        assertEquals(1.1D, distinctMob.getShipFloatingDepth(), 1.0e-9D,
                "Fallback surface must come from blockPosition (lava top Y=51 -> 51.1 - 50.0 = 1.1), not feet water Y=49");

        // Verify world lookup halving on the 16-block water column
        ColumnLevel countingLevel = ColumnLevel.create(Level.OVERWORLD,
                y -> (y >= 48 && y < 64) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
        TestFloatingMob mob = TestFloatingMob.create(countingLevel, 0.5D, 48.25D, 0.5D, 48.25D, 48);
        countingLevel.resetCounters();
        EntityHelper.updateShipNavigator(mob);
        int singlePassReads = countingLevel.blockReads + countingLevel.fluidReads;

        countingLevel.resetCounters();
        EntityHelper.updateShipDepth(mob);
        EntityHelper.updateShipFloatingGeneric(mob, mob);
        int twoPassReads = countingLevel.blockReads + countingLevel.fluidReads;

        assertEquals(17, singlePassReads, "Single-pass 16-block water column should read exactly 17 blocks");
        assertTrue(singlePassReads * 2 <= twoPassReads,
                "Expected single-pass reads (" + singlePassReads + ") to be <= half of two-pass (" + twoPassReads + ")");
    }

    @Test
    void moveEntityInFluidSkipsAboveFluidLookupWhenNotColliding() throws Exception {
        ColumnLevel level = ColumnLevel.create(Level.OVERWORLD,
                y -> (y >= 48 && y <= 65) ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState());
        TestFloatingMob mob = TestFloatingMob.create(level, 0.5D, 60.0D, 0.5D, 60.0D, 60);
        mob.inWater = true;
        mob.setShipDepth(5.0D);
        mob.setShipFloatingDepth(0.0D);
        mob.horizontalCollision = false;

        level.resetCounters();
        EntityHelper.moveEntityInFluid(mob, mob, Vec3.ZERO);
        assertEquals(0, level.fluidReads, "Should not query above fluid when horizontalCollision is false");

        mob.horizontalCollision = true;
        level.resetCounters();
        EntityHelper.moveEntityInFluid(mob, mob, Vec3.ZERO);
        assertEquals(1, level.fluidReads, "Should query above fluid once when horizontalCollision is true");
    }

    @Test
    void shipResourceRulesDecideMatchesReferenceAndTickPumpStepSkipsEarly() throws Exception {
        int[] levels = {1, 29, 30, 74, 75, 114, 115, 144, 145, 150};
        for (int mask = 0; mask < 64; mask++) {
            boolean enabled = (mask & 1) == 0;
            boolean sitting = (mask & 2) != 0;
            boolean stopped = (mask & 4) != 0;
            boolean dead = (mask & 8) != 0;
            boolean noFuel = (mask & 16) != 0;
            boolean drum = (mask & 32) == 0;

            EnumSet<ActionInhibitReason> actionReasons = EnumSet.noneOf(ActionInhibitReason.class);
            if (dead) actionReasons.add(ActionInhibitReason.DEAD);
            if (noFuel) actionReasons.add(ActionInhibitReason.NO_FUEL);

            for (int level : levels) {
                for (int tick : new int[]{0, 1, 3, 4, 8, 16, 32, 63, 64}) {
                    for (boolean transport : new boolean[]{false, true}) {
                        for (boolean married : new boolean[]{false, true}) {
                            ShipResourceRules.PumpFacts facts = new ShipResourceRules.PumpFacts(
                                    enabled, sitting, stopped, actionReasons, transport, married, drum, level, tick);
                            ShipResourceRules.Decision actual = ShipResourceRules.decide(facts);

                            EnumSet<ShipResourceRules.InhibitReason> expectedReasons =
                                    EnumSet.noneOf(ShipResourceRules.InhibitReason.class);
                            if (!enabled) expectedReasons.add(ShipResourceRules.InhibitReason.DISABLED);
                            if (sitting) expectedReasons.add(ShipResourceRules.InhibitReason.SITTING);
                            if (stopped) expectedReasons.add(ShipResourceRules.InhibitReason.STOPPED);
                            if (dead) expectedReasons.add(ShipResourceRules.InhibitReason.DEAD);
                            if (noFuel) expectedReasons.add(ShipResourceRules.InhibitReason.NO_FUEL);
                            if (!(transport && married) && !drum) {
                                expectedReasons.add(ShipResourceRules.InhibitReason.MISSING_DRUM);
                            }
                            int periodMask = level >= 145 ? 3 : level >= 115 ? 7 : level >= 75 ? 15
                                    : level >= 30 ? 31 : 63;
                            boolean allowed = expectedReasons.isEmpty();
                            assertEquals(expectedReasons, actual.reasons());
                            assertEquals(allowed, actual.allowed());
                            assertEquals(allowed && (tick & periodMask) == 0, actual.liquidDue());
                            assertEquals(allowed && (tick & 3) == 0, actual.xpDue());
                        }
                    }
                }
            }
        }

        // Verify tickPumpStep short-circuits before touching inventory when AutoPump is OFF or (tick & 3) != 0
        Field roValueField = RegistryObject.class.getDeclaredField("value");
        roValueField.setAccessible(true);
        Object prevDrum = roValueField.get(ModItems.EQUIP_DRUM);
        roValueField.set(ModItems.EQUIP_DRUM, Items.BUCKET);
        try {
            ColumnLevel level = ColumnLevel.create(Level.OVERWORLD, y -> Blocks.AIR.defaultBlockState());
            TestShip shipOff = TestShip.create(level, 100, false, 0);
            ShipResourceGate.tickPumpStep(shipOff);
            assertEquals(0, shipOff.slotReads, "AutoPump OFF must not scan inventory slots");

            TestShip shipOffTick = TestShip.create(level, 100, true, 5);
            ShipResourceGate.tickPumpStep(shipOffTick);
            assertEquals(0, shipOffTick.slotReads, "Non-multiple-of-4 tick must not scan inventory slots");

            TestShip shipDueTick = TestShip.create(level, 100, true, 8);
            ShipResourceGate.tickPumpStep(shipDueTick);
            assertTrue(shipDueTick.slotReads > 0, "Due tick with AutoPump ON must evaluate drum inventory");

            // Married transport ship skips drum scan even in permission()
            TestShip marriedTransport = TestShip.create(level, 100, true, 8);
            marriedTransport.shipType = ID.ShipType.TRANSPORT;
            marriedTransport.married = true;
            ShipResourceRules.Decision perm = ShipResourceGate.permission(marriedTransport);
            assertTrue(perm.allowed());
            assertEquals(0, marriedTransport.slotReads, "Married transport ship should skip drum scan");
            assertFalse(ShipResourceRules.infinite(1, List.of(true, false, true)));
            assertTrue(ShipResourceRules.infinite(1, List.of(true, true, true)));
        } finally {
            roValueField.set(ModItems.EQUIP_DRUM, prevDrum);
        }
    }

    private void verifyNavigatorTopology(
            IntFunction<BlockState> column, double entityY, double bbMinY, int blockPosY) throws Exception {
        ColumnLevel level = ColumnLevel.create(Level.OVERWORLD, column);
        TestFloatingMob singlePass = TestFloatingMob.create(level, 0.5D, entityY, 0.5D, bbMinY, blockPosY);
        EntityHelper.updateShipNavigator(singlePass);

        TestFloatingMob twoPass = TestFloatingMob.create(level, 0.5D, entityY, 0.5D, bbMinY, blockPosY);
        EntityHelper.updateShipDepth(twoPass);
        EntityHelper.updateShipFloatingGeneric(twoPass, twoPass);

        assertEquals(twoPass.getShipDepth(), singlePass.getShipDepth(),
                "ShipDepth mismatch at y=" + entityY + " bbMinY=" + bbMinY + " bpY=" + blockPosY);
        assertEquals(twoPass.getShipFloatingDepth(), singlePass.getShipFloatingDepth(),
                "ShipFloatingDepth mismatch at y=" + entityY + " bbMinY=" + bbMinY + " bpY=" + blockPosY);
        assertEquals(twoPass.getStateFlag(ID.F.CanFloatUp), singlePass.getStateFlag(ID.F.CanFloatUp),
                "CanFloatUp mismatch at y=" + entityY + " bbMinY=" + bbMinY + " bpY=" + blockPosY);
    }

    private static RelationClassification referenceClassify(
            Map<Integer, TeamData> teams, int hostPid, int targetPid, boolean captureTeams) {
        RelationPolicy policy;
        if (captureTeams) {
            Map<Integer, TeamRelationSnapshot> map = new HashMap<>();
            addSnapshot(map, teams, hostPid);
            addSnapshot(map, teams, targetPid);
            policy = new RelationPolicy(map);
        } else {
            policy = RelationPolicy.empty();
        }
        return RelationClassifier.classify(
                RelationIdentity.fromLegacyPlayerUid(hostPid),
                RelationIdentity.fromLegacyPlayerUid(targetPid),
                policy);
    }

    private static void addSnapshot(Map<Integer, TeamRelationSnapshot> out, Map<Integer, TeamData> teams, int uid) {
        if (uid <= 0 || out.containsKey(uid)) {
            return;
        }
        TeamData data = teams.get(uid);
        if (data == null) {
            return;
        }
        Set<Integer> allies = new HashSet<>(data.getTeamAllyList());
        Set<Integer> banned = new HashSet<>(data.getTeamBannedList());
        allies.remove(null);
        banned.remove(null);
        out.put(uid, new TeamRelationSnapshot(data.getTeamID(), allies, banned));
    }

    private static sun.misc.Unsafe unsafe() throws ReflectiveOperationException {
        Field field = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return (sun.misc.Unsafe) field.get(null);
    }

    private static void writeField(Class<?> owner, Object target, String name, Object value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T swapStaticField(Class<?> owner, String name, T value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        T prev = (T) field.get(null);
        field.set(null, value);
        return prev;
    }

    private static final class ColumnLevel extends ServerLevel {
        private ResourceKey<Level> dimKey;
        private IntFunction<BlockState> column;
        private Map<UUID, Entity> byUuid;
        int blockReads;
        int fluidReads;

        private ColumnLevel() {
            super(null, null, null, null, null, null, null, false, 0L, null, false, null);
        }

        static ColumnLevel create(ResourceKey<Level> dimKey, IntFunction<BlockState> column)
                throws ReflectiveOperationException {
            ColumnLevel level = (ColumnLevel) unsafe().allocateInstance(ColumnLevel.class);
            level.dimKey = dimKey;
            level.column = column;
            level.byUuid = new HashMap<>();
            writeField(Level.class, level, "isClientSide", false);
            return level;
        }

        void resetCounters() {
            this.blockReads = 0;
            this.fluidReads = 0;
        }

        void registerEntity(UUID id, Entity entity) {
            this.byUuid.put(id, entity);
        }

        @Override
        public ResourceKey<Level> dimension() {
            return this.dimKey;
        }

        @Override
        public Entity getEntity(UUID uuid) {
            return this.byUuid.get(uuid);
        }

        @Override
        public int getMinBuildHeight() {
            return -64;
        }

        @Override
        public int getMaxBuildHeight() {
            return 320;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            this.blockReads++;
            return this.column.apply(pos.getY());
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            this.fluidReads++;
            BlockState state = this.column.apply(pos.getY());
            return state == null ? Fluids.EMPTY.defaultFluidState() : state.getFluidState();
        }
    }

    private static final class TestZombie extends Zombie {
        private boolean alive;
        private boolean invisible;

        private TestZombie() {
            super(null);
        }

        static TestZombie create(ServerLevel level, UUID uuid, boolean alive, boolean invisible)
                throws ReflectiveOperationException {
            TestZombie z = (TestZombie) unsafe().allocateInstance(TestZombie.class);
            writeField(Entity.class, z, "level", level);
            writeField(Entity.class, z, "uuid", uuid);
            writeField(Entity.class, z, "type", EntityType.ZOMBIE);
            writeField(Entity.class, z, "position", Vec3.ZERO);
            writeField(Entity.class, z, "blockPosition", BlockPos.ZERO);
            writeField(Entity.class, z, "bb", new AABB(0D, 0D, 0D, 0.6D, 1.95D, 0.6D));
            writeField(Entity.class, z, "deltaMovement", Vec3.ZERO);
            z.alive = alive;
            z.invisible = invisible;
            return z;
        }

        @Override
        public boolean isAlive() {
            return this.alive;
        }

        @Override
        public boolean isInvisible() {
            return this.invisible;
        }
    }

    private static final class TestFloatingMob extends Mob implements IShipFloating {
        private double depth;
        private double floatingDepth;
        private boolean canFloatUp;
        boolean inWater;

        private TestFloatingMob() {
            super(null, null);
        }

        static TestFloatingMob create(ServerLevel level, double x, double y, double z, double bbMinY, int bpY)
                throws ReflectiveOperationException {
            TestFloatingMob mob = (TestFloatingMob) unsafe().allocateInstance(TestFloatingMob.class);
            writeField(Entity.class, mob, "level", level);
            writeField(Entity.class, mob, "position", new Vec3(x, y, z));
            writeField(Entity.class, mob, "blockPosition", new BlockPos((int) Math.floor(x), bpY, (int) Math.floor(z)));
            writeField(Entity.class, mob, "bb", new AABB(x - 0.3D, bbMinY, z - 0.3D, x + 0.3D, bbMinY + 1.6D, z + 0.3D));
            writeField(Entity.class, mob, "deltaMovement", Vec3.ZERO);
            return mob;
        }

        @Override
        public boolean isInWater() {
            return this.inWater;
        }

        @Override
        public boolean isInLava() {
            return false;
        }

        @Override
        public double getShipDepth() {
            return this.depth;
        }

        @Override
        public void setShipDepth(double par1) {
            this.depth = par1;
        }

        @Override
        public double getShipFloatingDepth() {
            return this.floatingDepth;
        }

        @Override
        public void setShipFloatingDepth(double par1) {
            this.floatingDepth = par1;
        }

        @Override
        public int getStateMinor(int id) {
            return 0;
        }

        @Override
        public void setStateMinor(int state, int par1) {
        }

        @Override
        public boolean getStateFlag(int flag) {
            return flag == ID.F.CanFloatUp && this.canFloatUp;
        }

        @Override
        public void setStateFlag(int id, boolean flag) {
            if (id == ID.F.CanFloatUp) {
                this.canFloatUp = flag;
            }
        }

        @Override
        public boolean getUpdateFlag(int id) {
            return false;
        }

        @Override
        public void setUpdateFlag(int id, boolean value) {
        }
    }

    private static final class TestShip extends BasicEntityShip {
        private int uid;
        private boolean autoPump;
        boolean married;
        byte shipType = ID.ShipType.DESTROYER;
        int slotReads;
        private CapaShipInventory inv;

        private TestShip() {
            super(null, null);
        }

        static TestShip create(ServerLevel level, int uid, boolean autoPump, int tickCount)
                throws ReflectiveOperationException {
            TestShip ship = (TestShip) unsafe().allocateInstance(TestShip.class);
            writeField(Entity.class, ship, "level", level);
            writeField(Entity.class, ship, "uuid", UUID.randomUUID());
            writeField(Entity.class, ship, "type", EntityType.ZOMBIE);
            writeField(Entity.class, ship, "position", Vec3.ZERO);
            writeField(Entity.class, ship, "blockPosition", BlockPos.ZERO);
            writeField(Entity.class, ship, "bb", new AABB(0D, 0D, 0D, 0.5D, 1.6D, 0.5D));
            writeField(Entity.class, ship, "deltaMovement", Vec3.ZERO);
            ship.uid = uid;
            ship.autoPump = autoPump;
            ship.tickCount = tickCount;
            ship.inv = new CapaShipInventory(24, ship) {
                @Override
                public int getSlots() {
                    return 24;
                }

                @Override
                public ItemStack getStackInSlot(int slot) {
                    ship.slotReads++;
                    return ItemStack.EMPTY;
                }
            };
            return ship;
        }

        @Override
        public int getEquipType() {
            return 1;
        }

        @Override
        public int getPlayerUID() {
            return this.uid;
        }

        @Override
        public int getStateMinor(int id) {
            return 0;
        }

        @Override
        public boolean getStateFlag(int id) {
            if (id == ID.F.AutoPump) {
                return this.autoPump;
            }
            if (id == ID.F.IsMarried) {
                return this.married;
            }
            return false;
        }

        @Override
        public boolean isOrderedToSit() {
            return false;
        }

        @Override
        public boolean isDeadOrDying() {
            return false;
        }

        @Override
        public boolean isAlive() {
            return true;
        }

        @Override
        public boolean isInvisible() {
            return false;
        }

        @Override
        public int getLevel() {
            return 50;
        }

        @Override
        public byte getShipType() {
            return this.shipType;
        }

        @Override
        public CapaShipInventory getCapaShipInventory() {
            return this.inv;
        }
    }
}
