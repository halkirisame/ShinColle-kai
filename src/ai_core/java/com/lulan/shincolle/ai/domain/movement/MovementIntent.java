package com.lulan.shincolle.ai.domain.movement;

import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.command.CommandPos;

/** What the ship is moving for right now. Combat positioning is not an intent. */
public sealed interface MovementIntent {
    record Sit() implements MovementIntent {
        public static final Sit INSTANCE = new Sit();
    }
    /** Run to the owner; the flee goal resolves the destination. */
    record Flee() implements MovementIntent {
        public static final Flee INSTANCE = new Flee();
    }
    record MoveTo(DimensionKey dimension, CommandPos position) implements MovementIntent { }
    record GuardPosition(DimensionKey dimension, CommandPos position) implements MovementIntent { }
    record GuardEntity(TargetHandle target) implements MovementIntent { }
    record FollowOwner() implements MovementIntent {
        public static final FollowOwner INSTANCE = new FollowOwner();
    }
    record CranePosition(DimensionKey dimension, MovementPoint destination, double speed,
                         MovementReason reason) implements MovementIntent { }

    /** The intents the guarding goal walks for. */
    default boolean isGuard() {
        return this instanceof MoveTo || this instanceof GuardPosition || this instanceof GuardEntity;
    }
}
