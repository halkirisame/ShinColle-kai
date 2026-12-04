package com.lulan.shincolle.ai.domain.riding;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Stateless fleet membership rules for the division-six stack. */
public final class DivisionSixFleetRules {
    public enum Passenger {
        HIBIKI, INAZUMA, IKAZUCHI
    }

    public record Fleet(boolean containsAkatsuki, Set<Passenger> members) {
        public Fleet {
            members = Set.copyOf(members);
        }
    }

    private DivisionSixFleetRules() {
    }

    public static boolean isValid(Set<Passenger> passengers) {
        return passengers.isEmpty() || passengers.equals(Set.of(Passenger.HIBIKI))
                || passengers.equals(Set.of(Passenger.HIBIKI, Passenger.INAZUMA))
                || passengers.size() == Passenger.values().length;
    }

    public static boolean canJoin(List<Fleet> fleets, Set<Passenger> aboard, Passenger candidate) {
        var required = EnumSet.noneOf(Passenger.class);
        required.addAll(aboard);
        required.add(candidate);
        return fleets.stream().anyMatch(fleet -> fleet.containsAkatsuki()
                && fleet.members().containsAll(required));
    }

    /** Fleets arrive in ascending team-number order; the first maximum wins ties. */
    public static Set<Passenger> retained(List<Fleet> fleets, Set<Passenger> aboard) {
        Set<Passenger> best = Set.of();
        for (Fleet fleet : fleets) {
            if (!fleet.containsAkatsuki()) continue;
            var remaining = EnumSet.noneOf(Passenger.class);
            remaining.addAll(aboard);
            remaining.retainAll(fleet.members());
            if (isValid(remaining) && remaining.size() > best.size()) {
                best = Set.copyOf(remaining);
            }
        }
        return best;
    }
}
