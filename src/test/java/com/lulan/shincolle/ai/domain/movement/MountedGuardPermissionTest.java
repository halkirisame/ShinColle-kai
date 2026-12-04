package com.lulan.shincolle.ai.domain.movement;

import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import org.junit.jupiter.api.Test;

import java.util.EnumMap;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class MountedGuardPermissionTest {
    private static final DimensionKey DIMENSION = new DimensionKey("minecraft", "overworld");
    private static final CommandPos POSITION = new CommandPos(3, 64, 9);

    @Test
    void composesOnlyForTheThreeGuardIntentsOnAValidFleeingPair() {
        List<MovementIntent> guards = List.of(new MovementIntent.GuardPosition(DIMENSION, POSITION),
                new MovementIntent.MoveTo(DIMENSION, POSITION),
                new MovementIntent.GuardEntity(new TargetHandle(UUID.randomUUID(), DIMENSION)));
        for (MovementIntent intent : guards) {
            MovementDecision standing = decision(intent, Set.of(MovementInhibitReason.LEASHED,
                    MovementInhibitReason.NO_GRUDGE));
            for (boolean valid : List.of(false, true)) {
                for (MovementIntent ship : List.of(new MovementIntent.Flee(), new MovementIntent.FollowOwner())) {
                    MovementDecision composed = MountedGuardPermission.compose(standing, valid, ship);
                    boolean suppressed = valid && ship instanceof MovementIntent.Flee;
                    assertSame(intent, composed.intent());
                    assertEquals(suppressed
                            ? Set.of(MovementInhibitReason.LEASHED, MovementInhibitReason.NO_GRUDGE,
                                    MovementInhibitReason.FLEEING)
                            : standing.get(MovementActivity.COMMANDED_MOVE).reasons(),
                            composed.get(MovementActivity.COMMANDED_MOVE).reasons());
                    for (MovementActivity activity : MovementActivity.values()) {
                        if (activity != MovementActivity.COMMANDED_MOVE) {
                            assertSame(standing.get(activity), composed.get(activity));
                        }
                    }
                    if (!suppressed) assertSame(standing, composed);
                }
            }
        }
    }

    @Test
    void otherwiseAllowedGuardIsInhibitedAndRepeatedCompositionIsIdempotent() {
        MovementDecision standing = decision(new MovementIntent.GuardPosition(DIMENSION, POSITION), Set.of());
        MovementDecision result = MountedGuardPermission.compose(standing, true, new MovementIntent.Flee());
        assertFalse(result.allows(MovementActivity.COMMANDED_MOVE));
        assertEquals(Set.of(MovementInhibitReason.FLEEING), result.get(MovementActivity.COMMANDED_MOVE).reasons());
        assertEquals(result, MountedGuardPermission.compose(result, true, new MovementIntent.Flee()));
    }

    @Test
    void followCraneAndOtherIntentsRemainUntouchedEvenDuringFlee() {
        for (MovementIntent intent : List.of(new MovementIntent.FollowOwner(), new MovementIntent.Sit(),
                new MovementIntent.Flee(), new MovementIntent.CranePosition(DIMENSION,
                        new MovementPoint(3, 64, 9), 1D, MovementReason.COMMAND_APPLIED))) {
            MovementDecision standing = decision(intent, Set.of());
            assertSame(standing, MountedGuardPermission.compose(standing, true, new MovementIntent.Flee()));
        }
    }

    private static MovementDecision decision(MovementIntent intent, Set<MovementInhibitReason> reasons) {
        EnumMap<MovementActivity, MovementPermission> permissions = new EnumMap<>(MovementActivity.class);
        for (MovementActivity activity : MovementActivity.values()) permissions.put(activity, MovementPermission.ALLOWED);
        permissions.put(MovementActivity.COMMANDED_MOVE, MovementPermission.inhibited(reasons));
        return new MovementDecision(intent, permissions);
    }
}
