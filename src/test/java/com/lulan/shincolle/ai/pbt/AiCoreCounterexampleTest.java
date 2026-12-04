package com.lulan.shincolle.ai.pbt;

import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.ManualOrderObservation;
import com.lulan.shincolle.ai.domain.OwnerAssistObservation;
import com.lulan.shincolle.ai.domain.OwnerAssistRejection;
import com.lulan.shincolle.ai.domain.RecentOwnerAttack;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.combat.CombatIntent;
import com.lulan.shincolle.ai.domain.combat.CombatTimingReducer;
import com.lulan.shincolle.ai.domain.combat.CombatTimingState;
import com.lulan.shincolle.ai.domain.combat.WeaponChannel;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.formation.FormationProjection;
import com.lulan.shincolle.ai.domain.formation.FormationProjector;
import com.lulan.shincolle.ai.domain.movement.FollowMovePlanner;
import com.lulan.shincolle.ai.domain.movement.FollowRange;
import com.lulan.shincolle.ai.domain.movement.FormationSlot;
import com.lulan.shincolle.ai.domain.movement.GuardMovePlanner;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.MovementState;
import com.lulan.shincolle.ai.domain.movement.PlannedMove;
import com.lulan.shincolle.ai.domain.movement.RecallLoadQueue;
import com.lulan.shincolle.ai.domain.movement.ShoreFacts;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingAttempt;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingDecision;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingRules;
import com.lulan.shincolle.ai.domain.movement.StuckDetector;
import com.lulan.shincolle.ai.domain.movement.StuckState;
import com.lulan.shincolle.ai.domain.movement.TeleportRule;
import com.lulan.shincolle.ai.domain.movement.VerticalSeparation;
import com.lulan.shincolle.ai.domain.waypoint.WaypointFacts;
import com.lulan.shincolle.ai.domain.waypoint.WaypointLinks;
import com.lulan.shincolle.ai.domain.waypoint.WaypointProgress;
import com.lulan.shincolle.ai.domain.waypoint.WaypointSkipReason;
import com.lulan.shincolle.ai.domain.waypoint.WaypointStep;
import com.lulan.shincolle.ai.domain.waypoint.WaypointTraversal;
import com.lulan.shincolle.ai.domain.TargetSource;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Minimal counterexample regression suite for implicit-invariant violations discovered in
 * {@code src/ai_core/java} (NaN bypasses, negative speed acceptance, signed int/long overflow).
 */
class AiCoreCounterexampleTest {
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");
    private static final TargetHandle TARGET = new TargetHandle(new UUID(1L, 2L), OVERWORLD);

    /** BUG-1: NaN or infinite retentionRange must never bypass OwnerAssistObservation distance bound. */
    @Test
    void ownerAssistRejectsNonFiniteRetentionRange() {
        RecentOwnerAttack attack = new RecentOwnerAttack(TARGET, 100L, 1L);
        OwnerAssistObservation nanRange = new OwnerAssistObservation(
                attack, 100L, 1_000_000_000D, Double.NaN, true, true, true, true);
        assertFalse(nanRange.valid(), "NaN retentionRange must not allow arbitrary distance");
        assertTrue(nanRange.rejections().contains(OwnerAssistRejection.DISTANCE));

        OwnerAssistObservation infRange = new OwnerAssistObservation(
                attack, 100L, 1_000_000_000D, Double.POSITIVE_INFINITY, true, true, true, true);
        assertFalse(infRange.valid(), "Infinite retentionRange must not allow arbitrary distance");
        assertTrue(infRange.rejections().contains(OwnerAssistRejection.DISTANCE));
    }

    /** BUG-2: NaN or negative distanceSq in WaypointTraversal must NOT count as arrived. */
    @Test
    void waypointTraversalRejectsNaNAndNegativeDistance() {
        CommandPos pos = new CommandPos(10, 64, 10);
        WaypointLinks links = new WaypointLinks(Optional.of(new CommandPos(20, 64, 20)), Optional.empty());
        for (double badDist : new double[] {Double.NaN, -1D, Double.NEGATIVE_INFINITY, Double.POSITIVE_INFINITY}) {
            WaypointFacts facts = new WaypointFacts(
                    true, true, false, false, false, false, false, false,
                    pos, true, links, 0, 0, badDist, WaypointProgress.NONE);
            WaypointStep step = WaypointTraversal.step(facts);
            WaypointStep.Skip skip = assertInstanceOf(WaypointStep.Skip.class, step,
                    "Non-finite or negative distance must skip with NOT_ARRIVED: " + badDist);
            assertTrue(skip.reasons().contains(WaypointSkipReason.NOT_ARRIVED));
        }
    }

    /** BUG-3: NaN ledge/target/water heights in ShoreLandingRules must NOT emit LIFT. */
    @Test
    void shoreLandingRulesNeverLiftsOnNaNHeights() {
        ShoreLandingAttempt init = ShoreLandingAttempt.start(1L);
        ShoreFacts nanLedge = new ShoreFacts(true, false, false, false, true,
                64D, true, OptionalDouble.of(Double.NaN), true, 64.5D, 0.6D, 10L, 1L);
        assertEquals(ShoreLandingDecision.Action.NONE, ShoreLandingRules.decide(nanLedge, init).action());

        ShoreFacts nanWanted = new ShoreFacts(true, false, false, false, true,
                64D, true, OptionalDouble.of(64.5D), true, Double.NaN, 0.6D, 10L, 1L);
        assertEquals(ShoreLandingDecision.Action.NONE, ShoreLandingRules.decide(nanWanted, init).action());

        ShoreFacts nanWater = new ShoreFacts(true, false, false, false, true,
                Double.NaN, true, OptionalDouble.of(64.5D), true, 64.5D, 0.6D, 10L, 1L);
        assertEquals(ShoreLandingDecision.Action.NONE, ShoreLandingRules.decide(nanWater, init).action());
    }

    /** BUG-4: Stuck/Follow/Guard counters must saturate instead of wrapping around int MAX/MIN. */
    @Test
    void movementCountersSaturateWithoutSignedOverflow() {
        MovementPoint p = new MovementPoint(0D, 64D, 0D);
        StuckState maxStuck = new StuckState(true, p, 0, Integer.MAX_VALUE, false);
        StuckState nextStuck = StuckDetector.observe(maxStuck, true, p, 40);
        assertTrue(nextStuck.stuck(), "stuckWindows must not overflow to negative");
        assertTrue(nextStuck.gaveUp());
        assertEquals(Integer.MAX_VALUE, nextStuck.stuckWindows());

        MovementState.Follow followMax = new MovementState.Follow(
                Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, 0, p, p);
        MovementState.Follow followCounted = FollowMovePlanner.count(followMax, true);
        assertEquals(Integer.MAX_VALUE, followCounted.timeTimer());
        assertTrue(followCounted.repathIn() <= 0, "repathIn must not underflow to Integer.MAX_VALUE");

        FollowRange range = FollowMovePlanner.range(false, false, 2, 10, 0.8F);
        TeleportRule rule = new TeleportRule(true, 100, 64);
        FollowMovePlanner.Facts airborneFar = new FollowMovePlanner.Facts(
                1000D, range, Optional.of(p), OVERWORLD, rule, StuckState.NONE, 1000D, Double.POSITIVE_INFINITY, true);
        PlannedMove<MovementState.Follow> heldFar = FollowMovePlanner.move(followMax, airborneFar);
        assertEquals(Integer.MAX_VALUE, heldFar.state().farTimer(), "farTimer must not wrap while airborne");

        MovementState.Guard guardMax = new MovementState.Guard(
                Integer.MIN_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE, 0, p, p, true);
        MovementState.Guard guardCounted = GuardMovePlanner.count(guardMax, true);
        assertEquals(Integer.MAX_VALUE, guardCounted.stillTimer());
        assertTrue(guardCounted.repathIn() <= 0);
    }

    /** BUG-5: FormationProjector must reject negative movement values as INVALID_OBSERVATION. */
    @Test
    void formationProjectorRejectsNegativeMemberMovement() {
        List<FormationProjector.Member> members = List.of(
                new FormationProjector.Member(new FormationSlot(0), 101, FormationProjector.Resolution.ALIVE, 0.4F),
                new FormationProjector.Member(new FormationSlot(1), 102, FormationProjector.Resolution.ALIVE, -1.0F),
                new FormationProjector.Member(new FormationSlot(2), 103, FormationProjector.Resolution.ALIVE, 0.4F),
                new FormationProjector.Member(new FormationSlot(3), 104, FormationProjector.Resolution.ALIVE, 0.4F),
                new FormationProjector.Member(new FormationSlot(4), 105, FormationProjector.Resolution.ALIVE, 0.4F));
        FormationProjection result = FormationProjector.project(
                new FormationProjector.Observation(true, FormationProjector.Membership.MEMBER, 1, 101, members));
        assertEquals(new FormationProjection.Pending(FormationProjection.Reason.INVALID_OBSERVATION), result);
    }

    /** BUG-6: ManualOrderObservation.inChaseRange rejects negative/NaN distance and NaN retentionRange. */
    @Test
    void manualChaseRangeRejectsNegativeAndNaNInputs() {
        assertFalse(ManualOrderObservation.inChaseRange(-1D, 64D));
        assertFalse(ManualOrderObservation.inChaseRange(Double.NaN, 64D));
        assertTrue(ManualOrderObservation.inChaseRange(0D, Double.NaN));
        assertFalse(ManualOrderObservation.inChaseRange(1_000_000D, Double.NaN));
    }

    /** BUG-7: VerticalSeparation.observe must ignore non-finite relativeY rather than polluting history. */
    @Test
    void verticalSeparationIgnoresNaNRelativeY() {
        VerticalSeparation.State init = VerticalSeparation.State.empty();
        VerticalSeparation.Observation obs = VerticalSeparation.observe(init, TARGET, Double.NaN, 10L);
        assertFalse(obs.notifyOwner());
        assertTrue(obs.state().history().isEmpty(), "NaN relativeY must not pollute separation history");
    }

    /** BUG-8: CombatTimingReducer must saturate int arithmetic rather than wrapping on large ticks/aimTime. */
    @Test
    void combatTimingReducerSaturatesAgainstIntOverflow() {
        CombatTimingState nearMax = CombatTimingReducer.initial(Integer.MAX_VALUE - 5);
        assertEquals(Integer.MAX_VALUE, nearMax.readyAt(WeaponChannel.LIGHT));
        assertEquals(Integer.MAX_VALUE, nearMax.readyAt(WeaponChannel.HEAVY));

        CombatTimingState paused = CombatTimingReducer.pauseForSkill(nearMax);
        assertEquals(Integer.MAX_VALUE, paused.readyAt(WeaponChannel.LIGHT));

        CombatTimingState fired = CombatTimingReducer.onFired(nearMax, WeaponChannel.LIGHT, 50, Integer.MAX_VALUE - 5);
        assertEquals(Integer.MAX_VALUE, fired.readyAt(WeaponChannel.LIGHT));

        CombatTimingState hugeAim = CombatTimingReducer.onIntent(
                CombatTimingReducer.initial(100), new CombatIntent.Engage(TARGET, TargetSource.AUTO),
                100, 1_500_000_000);
        assertEquals(Integer.MAX_VALUE, hugeAim.readyAt(WeaponChannel.HEAVY),
                "aimTime * 2 must not overflow to negative");

        CombatTimingState negativeReady = CombatTimingReducer.initial(-1_000_000_000);
        assertTrue(CombatTimingReducer.stuck(negativeReady, Set.of(WeaponChannel.LIGHT), 2_000_000_000, 200),
                "stuck() subtraction must not wrap to negative");
    }

    /** BUG-9: RecallLoadQueue.Clock.elapsed handles tick overflow safely and nanoTime wraparound accurately. */
    @Property(tries = 1000)
    void recallLoadQueueClockElapsedExactOverAllLongs(
            @ForAll long startTick,
            @ForAll long nowTick,
            @ForAll long startNanos,
            @ForAll long nowNanos) {
        RecallLoadQueue.Budget budget = new RecallLoadQueue.Budget(50L, 500L, 2, 4, 4);
        RecallLoadQueue.Clock start = new RecallLoadQueue.Clock(startTick, startNanos);
        RecallLoadQueue.Clock now = new RecallLoadQueue.Clock(nowTick, nowNanos);
        boolean expectedTick = java.math.BigInteger.valueOf(nowTick)
                .subtract(java.math.BigInteger.valueOf(startTick))
                .compareTo(java.math.BigInteger.valueOf(budget.ticks())) >= 0;
        boolean expectedNanos = (nowNanos - startNanos) >= budget.nanos();
        assertEquals(expectedTick || expectedNanos, now.elapsed(start, budget));
    }

    /** Regression: System.nanoTime() sign-boundary wraparound (Long.MAX_VALUE -> Long.MIN_VALUE) expires on time. */
    @Test
    void recallLoadQueueNanoTimeSignBoundaryWraparoundExpiresAtDeadline() {
        RecallLoadQueue.Budget budget = RecallLoadQueue.DEFAULT;
        long startNanos = Long.MAX_VALUE - 59_999_999_999L;
        RecallLoadQueue.Clock start = new RecallLoadQueue.Clock(10L, startNanos);
        RecallLoadQueue.Clock justBefore = new RecallLoadQueue.Clock(11L, Long.MIN_VALUE + 59_999_999_999L);
        RecallLoadQueue.Clock exactDeadline = new RecallLoadQueue.Clock(11L, Long.MIN_VALUE + 60_000_000_000L);
        RecallLoadQueue.Clock pastDeadline = new RecallLoadQueue.Clock(11L, Long.MIN_VALUE + 60_000_000_001L);

        assertFalse(justBefore.elapsed(start, budget), "1ns before wrapped 120s deadline must not expire");
        assertTrue(exactDeadline.elapsed(start, budget), "Exact wrapped 120s deadline must expire");
        assertTrue(pastDeadline.elapsed(start, budget), "1ns past wrapped 120s deadline must expire");
    }

    /** Regression: TargetState public constructor must never bypass validation when reusing validated lists. */
    @Test
    void targetStatePublicConstructorRejectsMismatchedSourceOrSelectionOnReusedList() {
        com.lulan.shincolle.ai.domain.TargetHandle source =
                new com.lulan.shincolle.ai.domain.TargetHandle(new UUID(1L, 1L), OVERWORLD);
        com.lulan.shincolle.ai.domain.TargetHandle enemy =
                new com.lulan.shincolle.ai.domain.TargetHandle(new UUID(2L, 2L), OVERWORLD);
        com.lulan.shincolle.ai.domain.TargetPredicatePolicy policy =
                new com.lulan.shincolle.ai.domain.TargetPredicatePolicy(true, true, true, 0, true);
        com.lulan.shincolle.ai.domain.EntityClassification mob =
                new com.lulan.shincolle.ai.domain.EntityClassification(true, false, false, false, false, true, true);
        com.lulan.shincolle.ai.domain.RelationClassification hostile =
                new com.lulan.shincolle.ai.domain.RelationClassification(false, false, true);
        com.lulan.shincolle.ai.domain.TargetTraitClassification traits =
                new com.lulan.shincolle.ai.domain.TargetTraitClassification(
                        false, false, false, false, false, false, true, false, false, false, Set.of());
        com.lulan.shincolle.ai.domain.TargetCandidate candidate =
                new com.lulan.shincolle.ai.domain.TargetCandidate(
                        enemy, new com.lulan.shincolle.ai.domain.ClassifiedTargetObservation(mob, hostile, traits), 4D);

        com.lulan.shincolle.ai.domain.TargetState selected =
                com.lulan.shincolle.ai.domain.TargetCandidateSelector.selectAutomatic(
                        1L, source, List.of(candidate),
                        com.lulan.shincolle.ai.domain.TargetPredicateKind.FRIENDLY_AUTOMATIC,
                        policy, Optional.empty(), bound -> 0);

        assertThrows(IllegalArgumentException.class, () -> new com.lulan.shincolle.ai.domain.TargetState(
                1L, source, selected.orderedEligibleCandidates(), Optional.of(source)));
        assertThrows(IllegalArgumentException.class, () -> new com.lulan.shincolle.ai.domain.TargetState(
                1L, enemy, selected.orderedEligibleCandidates(), Optional.of(enemy)));
    }
}
