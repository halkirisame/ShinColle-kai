package com.lulan.shincolle.ai.domain.movement;

import java.util.EnumMap;
import java.util.EnumSet;

/** Adds the carried ship's retreat constraint without replacing the mount's intent. */
public final class MountedGuardPermission {
    private MountedGuardPermission() { }

    public static MovementDecision compose(MovementDecision standing, boolean validPair, MovementIntent shipIntent) {
        if (!validPair || !(shipIntent instanceof MovementIntent.Flee) || !standing.intent().isGuard()) {
            return standing;
        }
        EnumSet<MovementInhibitReason> reasons = EnumSet.noneOf(MovementInhibitReason.class);
        reasons.addAll(standing.get(MovementActivity.COMMANDED_MOVE).reasons());
        reasons.add(MovementInhibitReason.FLEEING);
        EnumMap<MovementActivity, MovementPermission> permissions = new EnumMap<>(standing.permissions());
        permissions.put(MovementActivity.COMMANDED_MOVE, MovementPermission.inhibited(reasons));
        return new MovementDecision(standing.intent(), permissions);
    }
}
