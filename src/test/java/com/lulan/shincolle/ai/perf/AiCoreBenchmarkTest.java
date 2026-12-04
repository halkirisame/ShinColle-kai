package com.lulan.shincolle.ai.perf;

import com.lulan.shincolle.ai.domain.AiRandom;
import com.lulan.shincolle.ai.domain.ClassifiedTargetObservation;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.EntityClassification;
import com.lulan.shincolle.ai.domain.RelationClassification;
import com.lulan.shincolle.ai.domain.TargetCandidate;
import com.lulan.shincolle.ai.domain.TargetCandidateSelector;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.TargetLock;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.domain.TargetSource;
import com.lulan.shincolle.ai.domain.TargetState;
import com.lulan.shincolle.ai.domain.TargetTraitClassification;
import com.lulan.shincolle.ai.domain.TargetTraitKind;
import com.lulan.shincolle.ai.domain.action.ActionConstraintPolicy;
import com.lulan.shincolle.ai.domain.action.ActionConstraints;
import com.lulan.shincolle.ai.domain.action.ActionFacts;
import com.lulan.shincolle.ai.domain.action.ActionKind;
import com.lulan.shincolle.ai.domain.combat.AttackPlan;
import com.lulan.shincolle.ai.domain.combat.CombatContext;
import com.lulan.shincolle.ai.domain.combat.CombatDecision;
import com.lulan.shincolle.ai.domain.combat.CombatIntent;
import com.lulan.shincolle.ai.domain.combat.CombatLoadout;
import com.lulan.shincolle.ai.domain.combat.CombatTimingReducer;
import com.lulan.shincolle.ai.domain.combat.CombatTimingState;
import com.lulan.shincolle.ai.domain.combat.WeaponChannel;
import com.lulan.shincolle.ai.domain.combat.WeaponReadiness;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.formation.FormationProjection;
import com.lulan.shincolle.ai.domain.formation.FormationProjector;
import com.lulan.shincolle.ai.domain.movement.FollowMovePlanner;
import com.lulan.shincolle.ai.domain.movement.FollowRange;
import com.lulan.shincolle.ai.domain.movement.FormationSlot;
import com.lulan.shincolle.ai.domain.movement.GuardMovePlanner;
import com.lulan.shincolle.ai.domain.movement.MovementActivity;
import com.lulan.shincolle.ai.domain.movement.MovementDecision;
import com.lulan.shincolle.ai.domain.movement.MovementFacts;
import com.lulan.shincolle.ai.domain.movement.MovementIntentResolver;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.MovementState;
import com.lulan.shincolle.ai.domain.movement.PlannedMove;
import com.lulan.shincolle.ai.domain.movement.RecallLoadQueue;
import com.lulan.shincolle.ai.domain.movement.RecallRequestKey;
import com.lulan.shincolle.ai.domain.movement.StuckState;
import com.lulan.shincolle.ai.domain.movement.TeleportRule;
import com.lulan.shincolle.ai.domain.movement.TeleportSafety;
import com.lulan.shincolle.ai.observation.TargetTraitAssignment;
import com.lulan.shincolle.api.experimental.target.TargetTrait;
import com.lulan.shincolle.api.experimental.target.TargetTraitRegistries;
import com.lulan.shincolle.api.target.CoreTargetTraits;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Deterministic wall-clock and thread-allocation microbenchmark suite for the pure AI core
 * and lightweight AI bridge entry points. Runs a quick sanity pass in normal {@code test}
 * invocations and full warmup/measurement rounds under {@code -Dai.bench=true}.
 */
class AiCoreBenchmarkTest {
    private static final boolean FULL = Boolean.parseBoolean(System.getProperty("ai.bench", "false"));
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");

    @BeforeAll
    static void bootstrapRegistries() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        var bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (!bootstrapped.getBoolean(null)) {
            bootstrapped.setBoolean(null, true);
            BuiltInRegistries.bootStrap();
        }
    }

    @Test
    void benchmarkAiCoreHotpaths() {
        List<BenchResult> results = new ArrayList<>();

        results.add(benchActionConstraintPolicy());
        results.add(benchMovementIntentResolver());
        results.add(benchTargetCandidateSelectorFull());
        results.add(benchTargetCandidateSelectorPreemption());
        results.add(benchRecallLoadQueueScale());
        results.add(benchCombatTimingReducerTick());
        results.add(benchCombatDecisionTick());
        results.add(benchTargetTraitAssignment());
        results.add(benchTeleportSafetyLandings());
        results.add(benchFormationProjector());
        results.add(benchFollowAndGuardMovePlanners());

        if (FULL) {
            StringBuilder out = new StringBuilder();
            out.append("\n=== AI CORE BENCHMARK RESULTS ===\n");
            out.append(String.format(Locale.ROOT,
                    "%-40s | %10s | %12s | %10s%n",
                    "Benchmark", "ns/op", "ops/sec", "bytes/op"));
            out.append("-".repeat(82)).append('\n');
            for (BenchResult r : results) {
                out.append(String.format(Locale.ROOT,
                        "%-40s | %10.1f | %12.0f | %10.1f%n",
                        r.name, r.nsPerOp, r.opsPerSec(), r.bytesPerOp));
            }
            out.append("=== END AI CORE BENCHMARK RESULTS ===\n");
            System.out.print(out);
        }

        for (BenchResult r : results) {
            assertTrue(r.sink != Integer.MIN_VALUE || r.nsPerOp >= 0D);
        }
    }

    private BenchResult benchActionConstraintPolicy() {
        ActionFacts[] samples = new ActionFacts[] {
                new ActionFacts(false, false, false),
                new ActionFacts(false, false, true),
                new ActionFacts(true, false, false),
                new ActionFacts(false, true, true)
        };
        int warmup = FULL ? 100_000 : 200;
        int iters = FULL ? 500_000 : 400;
        return measure("ActionConstraintPolicy.evaluate", warmup, iters, () -> {
            int acc = 0;
            for (ActionFacts f : samples) {
                ActionConstraints c = ActionConstraintPolicy.evaluate(f);
                acc += c.allows(ActionKind.MOVEMENT) ? 1 : 0;
                acc += c.allows(ActionKind.FIRING) ? 2 : 0;
            }
            return acc;
        }, samples.length);
    }

    private BenchResult benchMovementIntentResolver() {
        MovementFacts[] samples = new MovementFacts[] {
                new MovementFacts(new MovementOrder.Follow(), false, false, false,
                        0.85F, 0.2F, true, 16D, true, false, false, false, false, false, true, true),
                new MovementFacts(new MovementOrder.GuardPosition(OVERWORLD, new CommandPos(10, 64, 20), false, false),
                        false, false, false, 0.15F, 0.2F, true, 25D, true, false, false, false, false, false, true, false),
                new MovementFacts(new MovementOrder.MoveTo(OVERWORLD, new CommandPos(30, 64, 40), true),
                        false, true, false, 0.9F, 0.2F, true, 400D, false, true, true, true, true, true, false, true),
                new MovementFacts(new MovementOrder.Follow(), true, true, false,
                        0.5F, 0.2F, false, 0D, true, false, false, false, false, false, false, false)
        };
        int warmup = FULL ? 80_000 : 200;
        int iters = FULL ? 400_000 : 400;
        return measure("MovementIntentResolver.resolve", warmup, iters, () -> {
            int acc = 0;
            for (MovementFacts f : samples) {
                MovementDecision d = MovementIntentResolver.resolve(f);
                acc += d.intent().hashCode();
                acc += d.allows(MovementActivity.COMMANDED_MOVE) ? 1 : 0;
            }
            return acc;
        }, samples.length);
    }

    private BenchResult benchTargetCandidateSelectorFull() {
        TargetHandle source = new TargetHandle(new UUID(1L, 1L), OVERWORLD);
        TargetPredicatePolicy policy = new TargetPredicatePolicy(false, true, true, 0, true);
        List<TargetCandidate> candidates = buildCandidates(48, 6);
        AiRandom random = bound -> 1;
        int warmup = FULL ? 20_000 : 50;
        int iters = FULL ? 100_000 : 100;
        return measure("TargetCandidateSelector.select(48)", warmup, iters, () -> {
            TargetState state = TargetCandidateSelector.select(
                    100L, source, candidates, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy, random);
            return state.orderedEligibleCandidates().size() + (state.selectedTarget().isPresent() ? 1 : 0);
        }, 1);
    }

    private BenchResult benchTargetCandidateSelectorPreemption() {
        TargetHandle source = new TargetHandle(new UUID(1L, 1L), OVERWORLD);
        TargetPredicatePolicy policy = new TargetPredicatePolicy(false, true, true, 0, true);
        List<TargetCandidate> candidates = buildCandidates(48, 4);
        Optional<TargetLock> lock = Optional.of(new TargetLock(
                new TargetHandle(new UUID(99L, 99L), OVERWORLD), TargetSource.AUTO, 50L));
        AiRandom random = bound -> 0;
        int warmup = FULL ? 20_000 : 50;
        int iters = FULL ? 100_000 : 100;
        return measure("TargetCandidateSelector.selectAuto(AA)", warmup, iters, () -> {
            TargetState state = TargetCandidateSelector.selectAutomatic(
                    100L, source, candidates, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy, lock, random);
            return state.orderedEligibleCandidates().size() + (state.selectedTarget().isPresent() ? 1 : 0);
        }, 1);
    }

    private BenchResult benchRecallLoadQueueScale() {
        UUID serverRun = new UUID(42L, 42L);
        int ownerCount = 16;
        int shipsPerOwner = 32;
        UUID[] owners = new UUID[ownerCount];
        RecallRequestKey[][] keys = new RecallRequestKey[ownerCount][shipsPerOwner];
        RecallLoadQueue.Chunk[][] chunks = new RecallLoadQueue.Chunk[ownerCount][shipsPerOwner];
        for (int o = 0; o < ownerCount; o++) {
            owners[o] = new UUID(1000L + o, o);
            for (int s = 0; s < shipsPerOwner; s++) {
                keys[o][s] = new RecallRequestKey(serverRun, owners[o], 1L, new UUID(2000L + o, s), o * 100 + s, 1L);
                chunks[o][s] = new RecallLoadQueue.Chunk(OVERWORLD, o * 4 + (s % 8), s / 4);
            }
        }
        RecallLoadQueue.Budget budget = new RecallLoadQueue.Budget(1200L, 120_000_000_000L, 4, 16, 64);
        int warmup = FULL ? 25 : 2;
        int iters = FULL ? 100 : 3;
        return measure("RecallLoadQueue(16x32 cycle)", warmup, iters, () -> {
            RecallLoadQueue queue = new RecallLoadQueue(budget);
            RecallLoadQueue.Clock t0 = new RecallLoadQueue.Clock(0L, 0L);
            int acc = 0;
            for (int o = 0; o < ownerCount; o++) {
                for (int s = 0; s < shipsPerOwner; s++) {
                    if (queue.enqueue(keys[o][s], chunks[o][s], t0)) {
                        acc++;
                    }
                }
            }
            for (int step = 0; step < 32; step++) {
                RecallLoadQueue.Clock now = new RecallLoadQueue.Clock(step * 5L, step * 50_000_000L);
                queue.promote(now);
                for (int o = 0; o < ownerCount; o++) {
                    acc += queue.ownerLeases(owners[o]);
                    RecallRequestKey k = keys[o][step];
                    if (queue.observe(k, RecallLoadQueue.Observation.REGISTERED, now)
                            == RecallLoadQueue.Result.REGISTERED) {
                        acc++;
                    }
                }
            }
            return acc;
        }, 1);
    }

    private BenchResult benchCombatTimingReducerTick() {
        TargetHandle targetA = new TargetHandle(new UUID(10L, 1L), OVERWORLD);
        TargetHandle targetB = new TargetHandle(new UUID(10L, 2L), OVERWORLD);
        CombatIntent.Engage engageA = new CombatIntent.Engage(targetA, TargetSource.AUTO);
        CombatIntent.Engage engageB = new CombatIntent.Engage(targetB, TargetSource.MANUAL);
        Set<WeaponChannel> cannons = EnumSet.of(WeaponChannel.LIGHT, WeaponChannel.HEAVY);
        int warmup = FULL ? 40_000 : 100;
        int iters = FULL ? 200_000 : 200;
        return measure("CombatTimingReducer(full cycle)", warmup, iters, () -> {
            CombatTimingState s = CombatTimingReducer.initial(100);
            s = CombatTimingReducer.onIntent(s, engageA, 101, 20);
            s = CombatTimingReducer.onCannonSight(s, true, true, 102, 20);
            s = CombatTimingReducer.pauseForSkill(s);
            s = CombatTimingReducer.onFired(s, WeaponChannel.LIGHT, 15, 103);
            s = CombatTimingReducer.onStuckReset(s, cannons, 140);
            s = CombatTimingReducer.onIntent(s, engageB, 141, 20);
            return s.readyAt(WeaponChannel.LIGHT) + s.readyAt(WeaponChannel.HEAVY) + s.aimTicks();
        }, 1);
    }

    private BenchResult benchCombatDecisionTick() {
        TargetHandle target = new TargetHandle(new UUID(10L, 1L), OVERWORLD);
        CombatIntent.Engage engage = new CombatIntent.Engage(target, TargetSource.AUTO);
        CombatTimingState timing = CombatTimingReducer.initial(100);
        CombatLoadout loadout = new CombatLoadout(EnumSet.allOf(WeaponChannel.class));
        WeaponReadiness readiness = new WeaponReadiness(
                true, true, true, true, true, true, true, true, true, true, false, true, false, false);
        CombatContext ctxReady = new CombatContext(
                engage, timing, loadout, 100D, 64D, 256D, 9D, true, 0, readiness, false, 0.7D, 150);
        CombatContext ctxWaiting = new CombatContext(
                engage, timing, loadout, 400D, 64D, 256D, 9D, false, 20, readiness, false, 0.7D, 105);
        int warmup = FULL ? 50_000 : 100;
        int iters = FULL ? 250_000 : 200;
        return measure("CombatDecision.decide", warmup, iters, () -> {
            AttackPlan p1 = CombatDecision.decide(ctxReady);
            AttackPlan p2 = CombatDecision.decide(ctxWaiting);
            return p1.fire().size() + p2.holds().size();
        }, 2);
    }

    private BenchResult benchTargetTraitAssignment() {
        List<Map.Entry<ResourceKey<TargetTrait>, TargetTrait>> entries = new ArrayList<>(18);
        entries.add(new AbstractMap.SimpleImmutableEntry<>(
                ResourceKey.create(TargetTraitRegistries.REGISTRY_KEY, CoreTargetTraits.ANTI_AIR_ELIGIBLE), null));
        entries.add(new AbstractMap.SimpleImmutableEntry<>(
                ResourceKey.create(TargetTraitRegistries.REGISTRY_KEY, CoreTargetTraits.ANTI_SUBMARINE_ELIGIBLE), null));
        for (int i = 0; i < 16; i++) {
            ResourceLocation extraId = ResourceLocation.tryBuild("addon", "trait_" + i);
            entries.add(new AbstractMap.SimpleImmutableEntry<>(
                    ResourceKey.create(TargetTraitRegistries.REGISTRY_KEY, extraId), null));
        }
        int warmup = FULL ? 50_000 : 100;
        int iters = FULL ? 300_000 : 300;
        return measure("TargetTraitAssignment.kindsOfEntries(18)", warmup, iters, () -> {
            Set<TargetTraitKind> s1 = TargetTraitAssignment.kindsOfEntries(entries, trait -> true);
            Set<TargetTraitKind> s2 = TargetTraitAssignment.kindsOfEntries(entries, trait -> false);
            return s1.size() + s2.size();
        }, 2);
    }

    private BenchResult benchTeleportSafetyLandings() {
        MovementPoint dest = new MovementPoint(128.5D, 64.75D, -42.25D);
        int warmup = FULL ? 20_000 : 50;
        int iters = FULL ? 100_000 : 100;
        return measure("TeleportSafety.landings", warmup, iters, () -> {
            List<MovementPoint> pts = TeleportSafety.landings(dest);
            return pts.size() + (int) pts.get(pts.size() - 1).x();
        }, 1);
    }

    private BenchResult benchFormationProjector() {
        List<FormationProjector.Member> members = List.of(
                new FormationProjector.Member(new FormationSlot(0), 101, FormationProjector.Resolution.ALIVE, 0.45F),
                new FormationProjector.Member(new FormationSlot(1), 102, FormationProjector.Resolution.ALIVE, 0.42F),
                new FormationProjector.Member(new FormationSlot(2), 103, FormationProjector.Resolution.ALIVE, 0.48F),
                new FormationProjector.Member(new FormationSlot(3), 104, FormationProjector.Resolution.ALIVE, 0.39F),
                new FormationProjector.Member(new FormationSlot(4), 105, FormationProjector.Resolution.ALIVE, 0.41F),
                new FormationProjector.Member(new FormationSlot(5), 106, FormationProjector.Resolution.ALIVE, 0.50F));
        FormationProjector.Observation obs = new FormationProjector.Observation(
                true, FormationProjector.Membership.MEMBER, 2, 104, members);
        int warmup = FULL ? 50_000 : 100;
        int iters = FULL ? 300_000 : 300;
        return measure("FormationProjector.project(6)", warmup, iters, () -> {
            FormationProjection p = FormationProjector.project(obs);
            return p instanceof FormationProjection.Active a ? a.slot().index() : 0;
        }, 1);
    }

    private BenchResult benchFollowAndGuardMovePlanners() {
        MovementPoint origin = new MovementPoint(0D, 64D, 0D);
        MovementPoint dest = new MovementPoint(20D, 64D, 15D);
        FollowRange range = FollowMovePlanner.range(false, false, 2, 10, 0.8F);
        TeleportRule rule = new TeleportRule(true, 100, 1024);
        MovementState.Follow followInit = FollowMovePlanner.toOwner(FollowMovePlanner.initial(origin), dest);
        FollowMovePlanner.Facts followFacts = new FollowMovePlanner.Facts(
                625D, range, Optional.of(dest), OVERWORLD, rule, StuckState.NONE, 625D);
        MovementState.Guard guardInit = GuardMovePlanner.toPoint(GuardMovePlanner.initial(), dest);
        GuardMovePlanner.Facts guardFacts = new GuardMovePlanner.Facts(
                625D, range, false, OVERWORLD, rule, StuckState.NONE, false);
        int warmup = FULL ? 50_000 : 100;
        int iters = FULL ? 300_000 : 300;
        return measure("Follow+GuardMovePlanner.move", warmup, iters, () -> {
            PlannedMove<MovementState.Follow> f = FollowMovePlanner.move(
                    FollowMovePlanner.count(followInit, false), followFacts);
            PlannedMove<MovementState.Guard> g = GuardMovePlanner.move(
                    GuardMovePlanner.count(guardInit, false), guardFacts);
            return f.plan().steps().size() + g.plan().steps().size();
        }, 2);
    }

    private static List<TargetCandidate> buildCandidates(int total, int aaCount) {
        List<TargetCandidate> list = new ArrayList<>(total);
        EntityClassification validMob = new EntityClassification(true, false, false, false, false, true, true);
        RelationClassification hostileRel = new RelationClassification(false, false, true);
        TargetTraitClassification normalTraits = new TargetTraitClassification(
                false, false, false, false, false, false, true, false, false, false, Set.of());
        TargetTraitClassification aaTraits = new TargetTraitClassification(
                true, false, false, false, false, false, false, false, false, false,
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE));
        TargetTraitClassification ineligibleTraits = new TargetTraitClassification(
                false, false, false, true, false, false, false, true, true, false, Set.of());
        for (int i = 0; i < total; i++) {
            TargetHandle handle = new TargetHandle(new UUID(500L, i + 10L), OVERWORLD);
            TargetTraitClassification traits = i < aaCount ? aaTraits
                    : (i % 3 == 0 ? ineligibleTraits : normalTraits);
            ClassifiedTargetObservation obs = new ClassifiedTargetObservation(validMob, hostileRel, traits);
            list.add(new TargetCandidate(handle, obs, 16D + (total - i) * 3.5D));
        }
        return list;
    }

    private static BenchResult measure(String name, int warmup, int iterations, IntSupplier body, int opsPerIter) {
        int sink = 0;
        for (int i = 0; i < warmup; i++) {
            sink ^= body.getAsInt();
        }
        long allocBefore = currentThreadAllocatedBytes();
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            sink ^= body.getAsInt();
        }
        long elapsed = System.nanoTime() - start;
        long allocAfter = currentThreadAllocatedBytes();
        long totalOps = (long) iterations * opsPerIter;
        double nsPerOp = (double) elapsed / totalOps;
        double bytesPerOp = (allocBefore >= 0L && allocAfter >= allocBefore)
                ? (double) (allocAfter - allocBefore) / totalOps : -1D;
        return new BenchResult(name, nsPerOp, bytesPerOp, sink);
    }

    private static long currentThreadAllocatedBytes() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean sunBean && sunBean.isThreadAllocatedMemorySupported()) {
            return sunBean.getCurrentThreadAllocatedBytes();
        }
        return -1L;
    }

    private record BenchResult(String name, double nsPerOp, double bytesPerOp, int sink) {
        double opsPerSec() {
            return nsPerOp > 0D ? 1_000_000_000D / nsPerOp : 0D;
        }
    }
}
