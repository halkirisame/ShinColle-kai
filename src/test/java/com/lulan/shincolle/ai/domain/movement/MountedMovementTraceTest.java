package com.lulan.shincolle.ai.domain.movement;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static com.lulan.shincolle.ai.domain.movement.MountedMovementToken.Origin.FLEE;
import static com.lulan.shincolle.ai.domain.movement.MountedMovementToken.Origin.GUARD_COMMAND;
import static com.lulan.shincolle.ai.domain.movement.MountedMovementToken.Origin.GUARD_GOAL;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MountedMovementTraceTest {
    private final MountedMovementToken.PairEpoch epoch = new MountedMovementToken.PairEpoch();

    @Test
    void newGenerationAndNewPairHaveDistinctOpaqueIdentities() {
        MountedMovementToken first = token(GUARD_GOAL);
        MountedMovementToken second = token(GUARD_GOAL);
        assertNotSame(first, second);
        assertSame(first.epoch(), second.epoch());
        MountedMovementToken loaded = new MountedMovementToken(new MountedMovementToken.PairEpoch(), GUARD_GOAL);
        assertNotSame(first.epoch(), loaded.epoch());
        MountedMovementTrace trace = MountedMovementTrace.EMPTY.open(first).open(second);
        assertFalse(trace.canContinue(first));
        assertTrue(trace.canContinue(second));
        assertEquals(Optional.empty(), trace.path());
        assertSame(MountedMovementTrace.Untracked.INSTANCE, trace.target());
    }

    @Test
    void oldGuardStopDoesNotCancelNewFleeAndOldFleeStopDoesNotCancelRecoveredGuard() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementToken flee = token(FLEE);
        MountedMovementTrace both = assigned(MountedMovementTrace.EMPTY, guard).open(flee);
        MountedMovementTrace.Cancellation guardStop = assigned(both, flee).cancel(guard);
        assertFalse(guardStop.stopPath());
        assertFalse(guardStop.cancelRecomputation());
        assertTrue(guardStop.trace().canContinue(flee));
        assertFalse(guardStop.trace().canContinue(guard));
        assertEquals(Optional.of(flee), guardStop.trace().path());
        assertEquals(new MountedMovementTrace.Live(flee), guardStop.trace().target());

        MountedMovementToken recovered = token(GUARD_GOAL);
        MountedMovementTrace.Cancellation fleeStop = assigned(guardStop.trace(), recovered).cancel(flee);
        assertFalse(fleeStop.stopPath());
        assertFalse(fleeStop.cancelRecomputation());
        assertTrue(fleeStop.trace().canContinue(recovered));
        assertEquals(Optional.of(recovered), fleeStop.trace().path());
        assertEquals(new MountedMovementTrace.Live(recovered), fleeStop.trace().target());
    }

    @Test
    void samePathReadoptedByAnotherIssuerIsNoLongerCancelledByItsFormerIssuer() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementTrace adopted = assigned(MountedMovementTrace.EMPTY, guard).interrupt()
                .pathAssigned(Optional.empty());
        MountedMovementTrace.Cancellation stop = adopted.cancel(guard);
        assertFalse(stop.stopPath());
        assertTrue(stop.cancelRecomputation(), "A direct path assignment does not also adopt the target");
    }

    @Test
    void failedExternalMoveDropsContinuationButOldHandleCanStillCancelTheRetainedPath() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementTrace failed = assigned(MountedMovementTrace.EMPTY, guard).interrupt();
        assertFalse(failed.canContinue(guard));
        assertEquals(Optional.of(guard), failed.path());
        MountedMovementTrace.Cancellation stop = failed.cancel(guard);
        assertTrue(stop.stopPath());
        assertTrue(stop.cancelRecomputation());
        assertEquals(new MountedMovementTrace.Cancelled(guard), stop.trace().target());
    }

    @Test
    void currentExternalTargetSurvivesCancellationRegardlessOfWhoReservedRecomputation() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementTrace externalTarget = assigned(MountedMovementTrace.EMPTY, guard)
                .targetAdopted(Optional.empty());
        MountedMovementTrace.Cancellation stop = externalTarget.cancel(guard);
        assertTrue(stop.stopPath());
        assertFalse(stop.cancelRecomputation());
        assertSame(MountedMovementTrace.Untracked.INSTANCE, stop.trace().target());
    }

    @Test
    void currentGuardTargetIsCancelledEvenWithAnExternalPathAndExternalReservation() {
        MountedMovementToken guard = token(GUARD_COMMAND);
        MountedMovementTrace trace = MountedMovementTrace.EMPTY.open(guard).targetAdopted(Optional.of(guard));
        MountedMovementTrace.Cancellation stop = trace.cancel(guard);
        assertFalse(stop.stopPath());
        assertTrue(stop.cancelRecomputation());
        assertEquals(new MountedMovementTrace.Cancelled(guard), stop.trace().target());
    }

    @Test
    void cancellationAndLoadKeepTombstoneUntilExplicitTargetReadoption() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementTrace cancelled = assigned(MountedMovementTrace.EMPTY, guard).cancel(guard).trace();
        MountedMovementTrace loaded = cancelled.invalidate().trace();
        assertEquals(new MountedMovementTrace.Cancelled(guard), loaded.target());
        assertEquals(Optional.empty(), loaded.path());
        assertFalse(loaded.canContinue(guard));
        assertEquals(loaded, loaded.cancel(guard).trace());
        assertSame(MountedMovementTrace.Untracked.INSTANCE, loaded.targetAdopted(Optional.empty()).target());
        MountedMovementToken next = token(GUARD_GOAL);
        assertEquals(new MountedMovementTrace.Live(next), loaded.targetAdopted(Optional.of(next)).target());
    }

    @Test
    void policyCancellationFindsOldPathAndTargetAfterTheirContinuationWasSuperseded() {
        MountedMovementToken old = token(GUARD_GOAL);
        MountedMovementToken next = token(GUARD_GOAL);
        MountedMovementToken flee = token(FLEE);
        MountedMovementTrace trace = assigned(MountedMovementTrace.EMPTY, old).open(next).open(flee);
        MountedMovementTrace.Cancellation stop = trace.cancelOrigin(GUARD_GOAL);
        assertTrue(stop.stopPath());
        assertTrue(stop.cancelRecomputation());
        assertFalse(stop.trace().canContinue(next));
        assertTrue(stop.trace().canContinue(flee));
    }

    @Test
    void lifecycleDropsAllThreeContinuationSlotsButDoesNotStopAnExternalPathOrTarget() {
        MountedMovementToken goal = token(GUARD_GOAL);
        MountedMovementToken command = token(GUARD_COMMAND);
        MountedMovementToken flee = token(FLEE);
        MountedMovementTrace.Cancellation reset = MountedMovementTrace.EMPTY.open(goal).open(command).open(flee)
                .invalidate();
        assertFalse(reset.stopPath());
        assertFalse(reset.cancelRecomputation());
        assertFalse(reset.trace().canContinue(goal));
        assertFalse(reset.trace().canContinue(command));
        assertFalse(reset.trace().canContinue(flee));
        assertEquals(MountedMovementTrace.EMPTY, reset.trace());
    }

    private MountedMovementToken token(MountedMovementToken.Origin origin) {
        return new MountedMovementToken(this.epoch, origin);
    }

    @Test
    void inPeriodStopKeepsExplicitRequestRightButEndAndExternalInterruptDoNot() {
        MountedMovementToken guard = token(GUARD_GOAL);
        MountedMovementTrace trace = assigned(MountedMovementTrace.EMPTY, guard);
        MountedMovementTrace.Cancellation stopped = trace.stopOwned(guard);
        assertTrue(stopped.stopPath());
        assertTrue(stopped.cancelRecomputation());
        assertTrue(stopped.trace().canContinue(guard));
        assertEquals(new MountedMovementTrace.Cancelled(guard), stopped.trace().target());
        assertFalse(stopped.trace().cancel(guard).trace().canContinue(guard));
        assertFalse(stopped.trace().interrupt().canContinue(guard));
        assertFalse(MountedMovementTrace.EMPTY.tracked());
        assertTrue(stopped.trace().tracked());
        assertFalse(stopped.trace().interrupt().targetAdopted(Optional.empty()).tracked());
    }

    private static MountedMovementTrace assigned(MountedMovementTrace trace, MountedMovementToken token) {
        return trace.open(token).pathAssigned(Optional.of(token)).targetAdopted(Optional.of(token));
    }
}
