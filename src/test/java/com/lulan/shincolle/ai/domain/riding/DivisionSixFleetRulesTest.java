package com.lulan.shincolle.ai.domain.riding;

import com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Fleet;
import com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Passenger;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Passenger.HIBIKI;
import static com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Passenger.INAZUMA;
import static com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Passenger.IKAZUCHI;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DivisionSixFleetRulesTest {
    private static final Set<Passenger> FULL = Set.of(HIBIKI, INAZUMA, IKAZUCHI);

    @Test
    void removingThunderOrAkatsukiToSameRosterHasSameResult() {
        var current = List.of(new Fleet(true, Set.of(HIBIKI, INAZUMA)), new Fleet(false, FULL));
        assertEquals(Set.of(HIBIKI, INAZUMA), DivisionSixFleetRules.retained(current, FULL));
    }

    @Test
    void validThreeCompositionBeatsInvalidFiveComposition() {
        var fleets = List.of(new Fleet(true, Set.of(HIBIKI, IKAZUCHI)),
                new Fleet(true, Set.of(HIBIKI, INAZUMA)));
        assertEquals(Set.of(HIBIKI, INAZUMA), DivisionSixFleetRules.retained(fleets, FULL));
    }

    @Test
    void fullFleetWinsAndNoAkatsukiRetainsNobody() {
        assertEquals(FULL, DivisionSixFleetRules.retained(List.of(
                new Fleet(true, Set.of(HIBIKI)), new Fleet(true, FULL)), FULL));
        assertEquals(Set.of(), DivisionSixFleetRules.retained(List.of(new Fleet(false, FULL)), FULL));
    }

    @Test
    void candidateMustShareOneFleetWithAllCurrentPassengers() {
        var fleets = List.of(new Fleet(true, Set.of(HIBIKI, INAZUMA)),
                new Fleet(true, Set.of(HIBIKI, IKAZUCHI)));
        assertFalse(DivisionSixFleetRules.canJoin(fleets, Set.of(HIBIKI, INAZUMA), IKAZUCHI));
        assertTrue(DivisionSixFleetRules.canJoin(fleets, Set.of(HIBIKI), INAZUMA));
    }

    @Test
    void onlyZeroOneThreeAndSevenAreValid() {
        for (int mask = 0; mask < 8; mask++) {
            var passengers = java.util.EnumSet.noneOf(Passenger.class);
            for (Passenger passenger : Passenger.values()) {
                if ((mask & (1 << passenger.ordinal())) != 0) passengers.add(passenger);
            }
            assertEquals(mask == 0 || mask == 1 || mask == 3 || mask == 7,
                    DivisionSixFleetRules.isValid(passengers));
        }
    }
}
