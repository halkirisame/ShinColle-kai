package com.lulan.shincolle.ai.domain.task;

import com.lulan.shincolle.ai.domain.action.ActionInhibitReason;
import java.util.EnumSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

/** Value-only rules for ship resource rewards and the independent liquid and experience pump. */
public final class ShipResourceRules {
    private static final Decision ALLOWED_NONE = new Decision(Set.of(), false, false);
    private static final Decision ALLOWED_XP = new Decision(Set.of(), false, true);
    private static final Decision ALLOWED_LIQUID = new Decision(Set.of(), true, false);
    private static final Decision ALLOWED_BOTH = new Decision(Set.of(), true, true);
    private static final Decision[] BLOCKED_DECISIONS = buildBlockedDecisions();

    private ShipResourceRules() { }

    private static Decision[] buildBlockedDecisions() {
        Decision[] table = new Decision[64];
        for (int mask = 1; mask < 64; mask++) {
            EnumSet<InhibitReason> reasons = EnumSet.noneOf(InhibitReason.class);
            if ((mask & 1) != 0) reasons.add(InhibitReason.DISABLED);
            if ((mask & 2) != 0) reasons.add(InhibitReason.SITTING);
            if ((mask & 4) != 0) reasons.add(InhibitReason.STOPPED);
            if ((mask & 8) != 0) reasons.add(InhibitReason.DEAD);
            if ((mask & 16) != 0) reasons.add(InhibitReason.NO_FUEL);
            if ((mask & 32) != 0) reasons.add(InhibitReason.MISSING_DRUM);
            table[mask] = new Decision(reasons, false, false);
        }
        return table;
    }

    public enum InhibitReason { DISABLED, SITTING, STOPPED, DEAD, NO_FUEL, MISSING_DRUM }

    /** Stored units from one all-or-nothing pickup, not an experience multiplier. */
    public record PickupResult(int storedCount) {
        public PickupResult {
            if (storedCount < 0) throw new IllegalArgumentException("Stored item count must be nonnegative");
        }
    }

    public record PumpFacts(boolean enabled, boolean sitting, boolean stopped,
                            Set<ActionInhibitReason> actionReasons, boolean transport, boolean married,
                            boolean fluidDrum, int level, int tick) {
        public PumpFacts {
            actionReasons = Set.copyOf(actionReasons);
        }
    }

    public record Decision(Set<InhibitReason> reasons, boolean liquidDue, boolean xpDue) {
        public Decision {
            reasons = Set.copyOf(reasons);
        }

        public boolean allowed() { return reasons.isEmpty(); }
    }

    public static Decision decide(PumpFacts facts) {
        Set<ActionInhibitReason> actionReasons = facts.actionReasons();
        int mask = (!facts.enabled() ? 1 : 0)
                | (facts.sitting() ? 2 : 0)
                | (facts.stopped() ? 4 : 0)
                | (actionReasons.contains(ActionInhibitReason.DEAD) ? 8 : 0)
                | (actionReasons.contains(ActionInhibitReason.NO_FUEL) ? 16 : 0)
                | (!(facts.transport() && facts.married()) && !facts.fluidDrum() ? 32 : 0);
        if (mask != 0) {
            return BLOCKED_DECISIONS[mask];
        }
        int tick = facts.tick();
        if ((tick & 3) != 0) {
            return ALLOWED_NONE;
        }
        int periodMask = facts.level() >= 145 ? 3 : facts.level() >= 115 ? 7 : facts.level() >= 75 ? 15
                : facts.level() >= 30 ? 31 : 63;
        return (tick & periodMask) == 0 ? ALLOWED_BOTH : ALLOWED_XP;
    }

    public static boolean infinite(int depth, List<Boolean> columns) {
        return depth > 0 && columns.size() == 3 && columns.get(0) && columns.get(1) && columns.get(2);
    }

    public static int liquidReward(boolean committed, boolean transport, int configuredExperience) {
        return committed && transport ? configuredExperience : 0;
    }

    public static int pickupReward(PickupResult result, int configuredExperience) {
        return result.storedCount() > 0 ? configuredExperience : 0;
    }

    public static OptionalInt collectedXp(int remainder, int value, int count) {
        if (remainder < 0 || value <= 0 || count <= 0) return OptionalInt.empty();
        long total = (long) remainder + (long) value * count;
        return total <= Integer.MAX_VALUE ? OptionalInt.of((int) total) : OptionalInt.empty();
    }

    public static boolean canBottle(int remainder) { return remainder >= 8; }
}
