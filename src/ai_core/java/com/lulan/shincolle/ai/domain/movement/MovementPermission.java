package com.lulan.shincolle.ai.domain.movement;

import java.util.EnumSet;
import java.util.Set;

public record MovementPermission(boolean allowed, Set<MovementInhibitReason> reasons) {
    public static final MovementPermission ALLOWED = new MovementPermission(true, Set.of());
    private static final MovementInhibitReason[] ALL_REASONS = MovementInhibitReason.values();
    private static final MovementPermission[] MASK_CACHE = new MovementPermission[1 << ALL_REASONS.length];

    static {
        MASK_CACHE[0] = ALLOWED;
    }

    public MovementPermission {
        reasons = Set.copyOf(reasons);
        if (allowed != reasons.isEmpty()) {
            throw new IllegalArgumentException("A permission is allowed exactly when it has no reasons");
        }
    }

    public static MovementPermission inhibited(Set<MovementInhibitReason> reasons) {
        return reasons.isEmpty() ? ALLOWED : new MovementPermission(false, reasons);
    }

    static MovementPermission fromMask(int mask) {
        if (mask == 0) {
            return ALLOWED;
        }
        MovementPermission cached = MASK_CACHE[mask];
        if (cached != null) {
            return cached;
        }
        EnumSet<MovementInhibitReason> set = EnumSet.noneOf(MovementInhibitReason.class);
        int bits = mask;
        while (bits != 0) {
            int bit = Integer.numberOfTrailingZeros(bits);
            set.add(ALL_REASONS[bit]);
            bits &= bits - 1;
        }
        MovementPermission created = new MovementPermission(false, set);
        MASK_CACHE[mask] = created;
        return created;
    }
}
