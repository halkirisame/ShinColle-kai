package com.lulan.shincolle.ai.domain.movement;

import com.lulan.shincolle.ai.domain.command.MovementOrder;

/**
 * Decides the movement intent once, in the order the original goal priorities gave it:
 * sit, then flee, then the standing order. Each activity keeps the set of inhibitors its
 * original goal checked, except that a leash now stops every commanded move and a fleeing
 * ship stays beside its owner instead of wandering off.
 */
public final class MovementIntentResolver {
    /** The original flee goal never ran for an owner this far away. */
    static final double FLEE_MAX_DISTANCE_SQ = 3600D;

    private static final int BIT_SITTING = 1 << MovementInhibitReason.SITTING.ordinal();
    private static final int BIT_RIDING = 1 << MovementInhibitReason.RIDING.ordinal();
    private static final int BIT_RIDING_SHIP = 1 << MovementInhibitReason.RIDING_SHIP.ordinal();
    private static final int BIT_LEASHED = 1 << MovementInhibitReason.LEASHED.ordinal();
    private static final int BIT_CRANE = 1 << MovementInhibitReason.CRANE.ordinal();
    private static final int BIT_FISHING = 1 << MovementInhibitReason.FISHING.ordinal();
    private static final int BIT_NO_GRUDGE = 1 << MovementInhibitReason.NO_GRUDGE.ordinal();
    private static final int BIT_PICK_ITEM_OFF = 1 << MovementInhibitReason.PICK_ITEM_OFF.ordinal();
    private static final int BIT_FLEEING = 1 << MovementInhibitReason.FLEEING.ordinal();
    private static final int BIT_ENGAGED = 1 << MovementInhibitReason.ENGAGED.ordinal();

    private MovementIntentResolver() { }

    public static MovementDecision resolve(MovementFacts facts) {
        MovementIntent intent = intent(facts);
        boolean fleeing = intent == MovementIntent.Flee.INSTANCE || intent instanceof MovementIntent.Flee;
        int commandedMask = (facts.sittingPose() ? BIT_SITTING : 0)
                | (facts.riding() ? BIT_RIDING : 0)
                | (facts.crane() ? BIT_CRANE : 0)
                | (!facts.hasGrudge() ? BIT_NO_GRUDGE : 0)
                | (facts.leashed() ? BIT_LEASHED : 0);
        int sharedIdleMask = (fleeing ? BIT_FLEEING : 0)
                | (facts.orderedToSit() ? BIT_SITTING : 0)
                | (facts.riding() ? BIT_RIDING : 0)
                | (facts.fishing() ? BIT_FISHING : 0)
                | (facts.crane() ? BIT_CRANE : 0);
        int pickItemMask = sharedIdleMask | (!facts.pickItemEnabled() ? BIT_PICK_ITEM_OFF : 0);
        int idleLookMask = (facts.ridingShip() ? BIT_RIDING_SHIP : 0)
                | (facts.engaged() ? BIT_ENGAGED : 0);
        return MovementDecision.of(
                intent,
                MovementPermission.fromMask(commandedMask),
                MovementPermission.fromMask(sharedIdleMask),
                MovementPermission.fromMask(pickItemMask),
                MovementPermission.fromMask(idleLookMask));
    }

    public static MovementIntent intent(MovementFacts facts) {
        if (facts.orderedToSit()) return MovementIntent.Sit.INSTANCE;
        if (flees(facts)) return MovementIntent.Flee.INSTANCE;
        MovementOrder order = facts.order();
        if (order instanceof MovementOrder.MoveTo move) {
            return new MovementIntent.MoveTo(move.dimension(), move.position());
        }
        if (order instanceof MovementOrder.GuardPosition guard) {
            return guard.releaseOnArrival()
                    ? new MovementIntent.MoveTo(guard.dimension(), guard.position())
                    : new MovementIntent.GuardPosition(guard.dimension(), guard.position());
        }
        if (order instanceof MovementOrder.GuardEntity guard) {
            return new MovementIntent.GuardEntity(guard.target());
        }
        return MovementIntent.FollowOwner.INSTANCE;
    }

    private static boolean flees(MovementFacts facts) {
        return !facts.hostIsMount() && !facts.leashed() && facts.hasGrudge() && facts.ownerPresent()
                && facts.hpRatio() <= facts.fleeThreshold()
                && facts.ownerDistanceSq() < FLEE_MAX_DISTANCE_SQ;
    }
}
