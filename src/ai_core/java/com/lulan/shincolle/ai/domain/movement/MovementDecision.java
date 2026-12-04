package com.lulan.shincolle.ai.domain.movement;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

public record MovementDecision(MovementIntent intent, Map<MovementActivity, MovementPermission> permissions) {
    private static final MovementActivity[] ACTIVITIES = MovementActivity.values();

    public MovementDecision {
        if (!(permissions instanceof ActivityPermissionMap)) {
            MovementPermission commanded = require(permissions, MovementActivity.COMMANDED_MOVE);
            MovementPermission wander = require(permissions, MovementActivity.WANDER);
            MovementPermission pickItem = require(permissions, MovementActivity.PICK_ITEM);
            MovementPermission idleLook = require(permissions, MovementActivity.IDLE_LOOK);
            permissions = new ActivityPermissionMap(commanded, wander, pickItem, idleLook);
        }
    }

    static MovementDecision of(MovementIntent intent, MovementPermission commandedMove,
                               MovementPermission wander, MovementPermission pickItem,
                               MovementPermission idleLook) {
        return new MovementDecision(intent,
                new ActivityPermissionMap(commandedMove, wander, pickItem, idleLook));
    }

    private static MovementPermission require(Map<MovementActivity, MovementPermission> map,
                                              MovementActivity activity) {
        MovementPermission permission = map.get(activity);
        if (permission == null) {
            throw new IllegalArgumentException("Missing permission for " + activity);
        }
        return permission;
    }

    public MovementPermission get(MovementActivity activity) {
        return ((ActivityPermissionMap) this.permissions).getActivity(activity);
    }

    public boolean allows(MovementActivity activity) {
        return get(activity).allowed();
    }

    private static final class ActivityPermissionMap extends AbstractMap<MovementActivity, MovementPermission> {
        private final MovementPermission commandedMove;
        private final MovementPermission wander;
        private final MovementPermission pickItem;
        private final MovementPermission idleLook;
        private Set<Entry<MovementActivity, MovementPermission>> entrySetCache;

        private ActivityPermissionMap(MovementPermission commandedMove, MovementPermission wander,
                                      MovementPermission pickItem, MovementPermission idleLook) {
            this.commandedMove = Objects.requireNonNull(commandedMove, "commandedMove");
            this.wander = Objects.requireNonNull(wander, "wander");
            this.pickItem = Objects.requireNonNull(pickItem, "pickItem");
            this.idleLook = Objects.requireNonNull(idleLook, "idleLook");
        }

        private MovementPermission getActivity(MovementActivity activity) {
            return switch (activity) {
                case COMMANDED_MOVE -> this.commandedMove;
                case WANDER -> this.wander;
                case PICK_ITEM -> this.pickItem;
                case IDLE_LOOK -> this.idleLook;
            };
        }

        @Override
        public MovementPermission get(Object key) {
            return key instanceof MovementActivity activity ? getActivity(activity) : null;
        }

        @Override
        public boolean containsKey(Object key) {
            return key instanceof MovementActivity;
        }

        @Override
        public int size() {
            return ACTIVITIES.length;
        }

        @Override
        public Set<Entry<MovementActivity, MovementPermission>> entrySet() {
            Set<Entry<MovementActivity, MovementPermission>> cached = this.entrySetCache;
            if (cached == null) {
                cached = Set.of(
                        Map.entry(MovementActivity.COMMANDED_MOVE, this.commandedMove),
                        Map.entry(MovementActivity.WANDER, this.wander),
                        Map.entry(MovementActivity.PICK_ITEM, this.pickItem),
                        Map.entry(MovementActivity.IDLE_LOOK, this.idleLook));
                this.entrySetCache = cached;
            }
            return cached;
        }
    }
}
