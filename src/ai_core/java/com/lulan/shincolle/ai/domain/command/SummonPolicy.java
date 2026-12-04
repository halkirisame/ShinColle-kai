package com.lulan.shincolle.ai.domain.command;

import java.util.Optional;

public final class SummonPolicy {
    private SummonPolicy() { }

    public static Optional<SummonRefusal> refusal(SummonFacts facts) {
        if (!facts.teleportEnabled()) return Optional.of(SummonRefusal.DISABLED);
        if (!facts.recordExists()) return Optional.of(SummonRefusal.NOT_FOUND);
        if (!facts.owned()) return Optional.of(SummonRefusal.NOT_OWNED);
        if (facts.sunk()) return Optional.of(SummonRefusal.SUNK);
        if (facts.gone()) return Optional.of(SummonRefusal.GONE);
        return Optional.empty();
    }
}
