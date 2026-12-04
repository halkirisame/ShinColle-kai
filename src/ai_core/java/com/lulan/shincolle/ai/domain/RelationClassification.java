package com.lulan.shincolle.ai.domain;

public record RelationClassification(boolean sameOwner, boolean allied, boolean banned) {
    private static final RelationClassification[] TABLE = buildTable();

    private static RelationClassification[] buildTable() {
        RelationClassification[] table = new RelationClassification[8];
        for (int mask = 0; mask < 8; mask++) {
            table[mask] = new RelationClassification((mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0);
        }
        return table;
    }

    public static RelationClassification of(boolean sameOwner, boolean allied, boolean banned) {
        return TABLE[(sameOwner ? 1 : 0) | (allied ? 2 : 0) | (banned ? 4 : 0)];
    }
}
