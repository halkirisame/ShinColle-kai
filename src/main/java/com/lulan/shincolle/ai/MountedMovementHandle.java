package com.lulan.shincolle.ai;

import com.lulan.shincolle.ai.domain.action.ActionKind;
import com.lulan.shincolle.ai.domain.movement.MountedMovementToken;
import com.lulan.shincolle.ai.domain.movement.MovementActivity;
import com.lulan.shincolle.ai.domain.movement.MovementDecision;
import com.lulan.shincolle.ai.path.ShipPathNavigation;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/** Internal execution handle. Cancellation always addresses the body bound at request time. */
public final class MountedMovementHandle {
    private final Binding binding;
    private final MountedMovementToken token;
    private boolean closed;

    public MountedMovementHandle(Binding binding, MountedMovementToken token) {
        this.binding = binding;
        this.token = token;
    }

    public Binding binding() { return this.binding; }

    public MountedMovementToken token() { return this.token; }
    /** A live binding is never persisted or recovered from a UUID alone. */
    public record Binding(BasicEntityShip ship, BasicEntityMount body, ServerLevel level,
                          ShipPathNavigation navigation, MountedMovementToken.PairEpoch epoch) {
        public boolean valid() {
            return body.level() == level && body.getNavigation() == navigation && matches(ship, body);
        }
    }

    public static boolean matches(BasicEntityShip ship, BasicEntityMount body) {
        return ship.level() instanceof ServerLevel server && body.level() == server
                && ship.isAlive() && body.isAlive() && !ship.isRemoved() && !body.isRemoved()
                && ship.getVehicle() == body && body.isMovementHost(ship)
                && server.getEntity(ship.getUUID()) == ship && server.getEntity(body.getUUID()) == body;
    }

    public static MountedMovementHandle begin(Mob host, MountedMovementToken.Origin origin) {
        BasicEntityShip ship = host instanceof BasicEntityShip s ? s
                : host instanceof BasicEntityMount mount ? mount.getHost() : null;
        if (ship == null || !(ship.getVehicle() instanceof BasicEntityMount body) || !matches(ship, body)
                || !(body.getNavigation() instanceof ShipPathNavigation navigation)) return null;
        return navigation.beginMountedRequest(ship, origin);
    }

    /** Permission is observed anew; continuation ownership is a separate navigation check. */
    public static boolean permitted(Binding binding, MountedMovementToken.Origin origin) {
        if (!binding.valid()) return false;
        if (origin == MountedMovementToken.Origin.FLEE) {
            return !ShipActionGate.blocked(binding.ship(), ActionKind.MOVEMENT)
                    && ShipMovementGate.mountedFleeWalking(binding.ship());
        }
        MovementDecision decision = ShipMovementGate.decision(binding.body());
        return !ShipActionGate.blocked(binding.body(), ActionKind.MOVEMENT) && decision != null
                && decision.intent().isGuard() && decision.allows(MovementActivity.COMMANDED_MOVE);
    }

    public boolean canIssue() {
        return !this.closed && binding.navigation().hasMountedBinding(this) && permitted(binding, token.origin());
    }

    public boolean canContinue() {
        return canIssue() && binding.navigation().canContinueMounted(this);
    }

    public void cancel() {
        this.closed = true;
        binding.navigation().cancelMountedRequest(this);
    }

    /** Called before lifecycle changes, while the original navigation can still be addressed. */
    public static void invalidate(Entity entity) {
        if (entity instanceof ShipMovementHost host && host.shipMovementExecutor() != null) {
            host.shipMovementExecutor().invalidateMountedMovement();
        }
        if (entity instanceof BasicEntityMount body && body.getNavigation() instanceof ShipPathNavigation navigation) {
            navigation.invalidateMountedMovement();
        }
    }
}
