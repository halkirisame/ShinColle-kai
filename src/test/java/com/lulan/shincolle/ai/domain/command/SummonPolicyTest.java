package com.lulan.shincolle.ai.domain.command;

import com.lulan.shincolle.ai.domain.movement.MovementReason;
import com.lulan.shincolle.ai.domain.movement.TeleportDenial;
import com.lulan.shincolle.ai.domain.movement.TeleportSafety;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

final class SummonPolicyTest {
    @Test
    void refusalPriorityIsStableAtAcceptanceAndExecution() {
        assertEquals(Optional.of(SummonRefusal.DISABLED),
                SummonPolicy.refusal(new SummonFacts(false, false, false, true, true)));
        assertEquals(Optional.of(SummonRefusal.NOT_FOUND),
                SummonPolicy.refusal(new SummonFacts(true, false, false, true, true)));
        assertEquals(Optional.of(SummonRefusal.NOT_OWNED),
                SummonPolicy.refusal(new SummonFacts(true, true, false, true, true)));
        assertEquals(Optional.of(SummonRefusal.SUNK),
                SummonPolicy.refusal(new SummonFacts(true, true, true, true, true)));
        assertEquals(Optional.of(SummonRefusal.GONE),
                SummonPolicy.refusal(new SummonFacts(true, true, true, false, true)));
        assertEquals(Optional.empty(), SummonPolicy.refusal(new SummonFacts(true, true, true, false, false)));
    }

    @Test
    void ownerSummonBypassesOnlyCooldownNotDimensionOrLandingSafety() {
        assertEquals(Set.of(), TeleportSafety.denials(new TeleportSafety.Facts(true, 0, true, true, true),
                MovementReason.OWNER_SUMMON));
        assertEquals(Set.of(TeleportDenial.OTHER_DIMENSION, TeleportDenial.CHUNK_NOT_LOADED,
                        TeleportDenial.OUTSIDE_WORLD_BORDER, TeleportDenial.NO_FREE_SPACE),
                TeleportSafety.denials(new TeleportSafety.Facts(false, 0, false, false, false), MovementReason.OWNER_SUMMON));
    }
}
