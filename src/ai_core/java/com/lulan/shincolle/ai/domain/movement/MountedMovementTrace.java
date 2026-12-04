package com.lulan.shincolle.ai.domain.movement;

import java.util.Optional;
import java.util.function.Predicate;

/**
 * Fixed-size execution bookkeeping. Path assignment, target adoption and permission to continue are
 * independent observations; neither a path reference nor an executor's last result implies another one.
 */
public record MountedMovementTrace(Optional<MountedMovementToken> guardGoal,
                                   Optional<MountedMovementToken> guardCommand,
                                   Optional<MountedMovementToken> flee,
                                   Optional<MountedMovementToken> path,
                                   Target target) {
    public static final MountedMovementTrace EMPTY = new MountedMovementTrace(
            Optional.empty(), Optional.empty(), Optional.empty(), Optional.empty(), Untracked.INSTANCE);

    public sealed interface Target permits Untracked, Live, Cancelled { }

    /** Includes pre-existing targets whose provenance has not been observed. */
    public enum Untracked implements Target { INSTANCE }

    public record Live(MountedMovementToken token) implements Target { }

    /** Kept until an explicit target adoption, including across a load of the same navigation. */
    public record Cancelled(MountedMovementToken token) implements Target { }

    /** Side effects for the adapter to apply only to its originally bound navigation. */
    public record Cancellation(MountedMovementTrace trace, boolean stopPath, boolean cancelRecomputation) { }

    public boolean tracked() {
        return this.guardGoal.isPresent() || this.guardCommand.isPresent() || this.flee.isPresent()
                || this.path.isPresent() || !(this.target instanceof Untracked);
    }

    /** Opening a request does not assign a path or adopt a target. */
    public MountedMovementTrace open(MountedMovementToken token) {
        Optional<MountedMovementToken> request = Optional.of(token);
        return switch (token.origin()) {
            case GUARD_GOAL -> new MountedMovementTrace(request, this.guardCommand, this.flee, this.path, this.target);
            case GUARD_COMMAND -> new MountedMovementTrace(this.guardGoal, request, this.flee, this.path, this.target);
            case FLEE -> new MountedMovementTrace(this.guardGoal, this.guardCommand, request, this.path, this.target);
        };
    }

    public boolean canContinue(MountedMovementToken expected) {
        Optional<MountedMovementToken> current = switch (expected.origin()) {
            case GUARD_GOAL -> this.guardGoal;
            case GUARD_COMMAND -> this.guardCommand;
            case FLEE -> this.flee;
        };
        return current.filter(token -> token == expected).isPresent();
    }

    /** Empty means an external assignment or an actual null path, never an inferred owner. */
    public MountedMovementTrace pathAssigned(Optional<MountedMovementToken> owner) {
        return new MountedMovementTrace(this.guardGoal, this.guardCommand, this.flee, owner, this.target);
    }

    /** Only an actual target write or an explicit same-target adoption calls this. */
    public MountedMovementTrace targetAdopted(Optional<MountedMovementToken> owner) {
        Target adopted = owner.<Target>map(Live::new).orElse(Untracked.INSTANCE);
        return new MountedMovementTrace(this.guardGoal, this.guardCommand, this.flee, this.path, adopted);
    }

    /** An external request revokes future detour writes even when its own move fails and retains the path. */
    public MountedMovementTrace interrupt() {
        return new MountedMovementTrace(Optional.empty(), Optional.empty(), Optional.empty(), this.path, this.target);
    }

    public Cancellation cancel(MountedMovementToken expected) {
        return cancelMatching(token -> token == expected);
    }

    /** An in-period stop drops owned artifacts without ending that period's future explicit requests. */
    public Cancellation stopOwned(MountedMovementToken expected) {
        Cancellation cancelled = cancel(expected);
        MountedMovementTrace artifacts = cancelled.trace();
        return new Cancellation(new MountedMovementTrace(this.guardGoal, this.guardCommand, this.flee,
                artifacts.path, artifacts.target), cancelled.stopPath(), cancelled.cancelRecomputation());
    }

    /** Also finds a path/target whose old request is no longer in a continuation slot. */
    public Cancellation cancelOrigin(MountedMovementToken.Origin origin) {
        return cancelMatching(token -> token.origin() == origin);
    }

    /** Lifecycle invalidation must not forget a cancelled target that vanilla still stores. */
    public Cancellation invalidate() {
        return cancelMatching(token -> true);
    }

    private Cancellation cancelMatching(Predicate<MountedMovementToken> matches) {
        boolean stop = this.path.filter(matches).isPresent();
        MountedMovementToken targetToken = this.target instanceof Live live ? live.token()
                : this.target instanceof Cancelled cancelled ? cancelled.token() : null;
        boolean cancelTarget = targetToken != null && matches.test(targetToken);
        MountedMovementTrace next = new MountedMovementTrace(this.guardGoal.filter(matches.negate()),
                this.guardCommand.filter(matches.negate()), this.flee.filter(matches.negate()),
                stop ? Optional.empty() : this.path, cancelTarget ? new Cancelled(targetToken) : this.target);
        return new Cancellation(next, stop, cancelTarget);
    }
}
