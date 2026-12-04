package com.lulan.shincolle.ai.domain.action;

import java.util.EnumSet;
import java.util.Set;

public final class ActionConstraintPolicy {
    private static final ActionConstraints[] TABLE = buildTable();

    private ActionConstraintPolicy() { }

    private static ActionConstraints[] buildTable() {
        ActionConstraints[] table = new ActionConstraints[8];
        for (int mask = 0; mask < 8; mask++) {
            Set<ActionInhibitReason> all = EnumSet.noneOf(ActionInhibitReason.class);
            if ((mask & 1) != 0) all.add(ActionInhibitReason.NO_FUEL);
            if ((mask & 2) != 0) all.add(ActionInhibitReason.DEAD);
            Set<ActionInhibitReason> movement = EnumSet.copyOf(all);
            if ((mask & 4) != 0) movement.add(ActionInhibitReason.PLAYER_CONTROL);
            ActionPermission everything = ActionPermission.inhibited(all);
            table[mask] = new ActionConstraints(ActionPermission.inhibited(movement), everything, everything,
                    everything, everything);
        }
        return table;
    }

    /**
     * An exhausted or dead ship does nothing at all, as the original did by clearing its AI.
     * A body steered by a player keeps every action except its own movement.
     */
    public static ActionConstraints evaluate(ActionFacts facts) {
        int index = (facts.noFuel() ? 1 : 0)
                | (facts.dead() ? 2 : 0)
                | (facts.playerControlled() ? 4 : 0);
        return TABLE[index];
    }
}
