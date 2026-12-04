package com.lulan.shincolle.ai.domain.movement;

import java.util.Objects;

/** An internal request identity, not a saved identifier or movement priority. */
public final class MountedMovementToken {
    public enum Origin { GUARD_GOAL, GUARD_COMMAND, FLEE }

    /** A new identity for one validated ship/body/level/navigation binding; holds no live objects. */
    public static final class PairEpoch { }

    private final PairEpoch epoch;
    private final Origin origin;

    /** Each construction starts a distinct request generation, even within the same epoch and origin. */
    public MountedMovementToken(PairEpoch epoch, Origin origin) {
        this.epoch = Objects.requireNonNull(epoch);
        this.origin = Objects.requireNonNull(origin);
    }

    public PairEpoch epoch() {
        return this.epoch;
    }

    public Origin origin() {
        return this.origin;
    }
}
