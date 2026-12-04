package com.lulan.shincolle.client.visual;

import com.lulan.shincolle.client.particle.BlockWaypointVisuals;
import com.lulan.shincolle.client.particle.ProjectileParticleVisuals;
import com.lulan.shincolle.client.particle.ShipAmbientVisuals;
import com.lulan.shincolle.client.particle.VolCoreClientEffects;
import com.lulan.shincolle.entity.BasicEntityAirplane;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityRensouhou;
import com.lulan.shincolle.entity.other.EntityRensouhouMob;
import com.lulan.shincolle.tileentity.TileEntityCrane;
import com.lulan.shincolle.tileentity.TileEntityWaypoint;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/**
 * Client-only visual entry points for common entities and block entities.
 * <p>
 * Callers reach this class only through a {@code DistExecutor} supplier, so their own class files
 * no longer reference client-only types while still loading on a dedicated server.
 */
public final class ClientVisualDispatch {

    private ClientVisualDispatch() {
    }

    public static void shipAmbientTick(BasicEntityShip ship) {
        ShipAmbientVisuals.tick(ship);
    }

    public static void shipAmbientDeath(BasicEntityShip ship) {
        ShipAmbientVisuals.death(ship);
    }

    public static void airplaneAmbientTick(BasicEntityAirplane airplane) {
        ShipAmbientVisuals.tick(airplane);
    }

    public static void airplaneDeath(BasicEntityAirplane airplane) {
        ProjectileParticleVisuals.airplaneDeath(airplane);
    }

    public static void hostileAmbientTick(BasicEntityShipHostile ship) {
        ShipAmbientVisuals.tick(ship);
    }

    public static void hostileAmbientDeath(BasicEntityShipHostile ship) {
        ShipAmbientVisuals.death(ship);
    }

    public static void mountAmbientTick(BasicEntityMount mount) {
        ShipAmbientVisuals.tick(mount);
    }

    public static void missileAmbientTick(EntityAbyssMissile missile) {
        ShipAmbientVisuals.tick(missile);
    }

    public static void rensouhouAmbientTick(EntityRensouhou turret) {
        ShipAmbientVisuals.tick(turret);
    }

    public static void rensouhouMobAmbientTick(EntityRensouhouMob turret) {
        ShipAmbientVisuals.tick(turret);
    }

    public static void volCoreParticles(Level level, BlockPos pos) {
        VolCoreClientEffects.spawnParticles(level, pos);
    }

    public static void waypointTick(Level level, BlockPos pos, TileEntityWaypoint tile) {
        BlockWaypointVisuals.tick(level, pos, tile);
    }

    public static void craneTick(Level level, BlockPos pos, TileEntityCrane tile) {
        BlockWaypointVisuals.tick(level, pos, tile);
    }
}
