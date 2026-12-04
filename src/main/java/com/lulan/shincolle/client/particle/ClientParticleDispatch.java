package com.lulan.shincolle.client.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/**
 * Client-only particle bodies that used to live on {@link com.lulan.shincolle.utility.ParticleHelper}.
 * <p>
 * The common helper keeps its public signatures and reaches this class only through a
 * {@code DistExecutor} supplier, so dedicated servers never resolve it.
 */
public final class ClientParticleDispatch {

    private static final float TEAM_CIRCLE_ENTITY_SCALE = 0.35F;

    private ClientParticleDispatch() {
    }

    public static void spawnAttackParticleAt(Level level, double x, double y, double z,
                                             double lookX, double lookY, double lookZ, int type) {
        PositionParticleVisuals.spawn((ClientLevel) level, x, y, z, lookX, lookY, lookZ, type);
    }

    public static void spawnEmotionParticle(Entity entity, float height, int entityType, int emotionType) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleEmotion(level, entity,
                        entity.getX(), entity.getY() + entity.getBbHeight(),
                        entity.getZ(), height, entityType, emotionType));
    }

    public static void spawnSprayParticle(Level level, double x, double y, double z, int count) {
        ClientLevel clientLevel = (ClientLevel) level;
        for (int i = 0; i < count; i++) {
            double offsetX = (level.random.nextDouble() - 0.5) * 0.5;
            double offsetZ = (level.random.nextDouble() - 0.5) * 0.5;
            double speedY = level.random.nextDouble() * 0.2 + 0.1;
            Minecraft.getInstance().particleEngine.add(
                    new ParticleSpray(clientLevel, x + offsetX, y, z + offsetZ, 0, speedY, 0, 0));
        }
    }

    public static void spawnTextParticle(Level level, double x, double y, double z,
                                         float scale, int type) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleTexts((ClientLevel) level, x, y, z, scale, type));
    }

    public static void spawnTargetLine(LivingEntity host, Entity target, int type) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleLaserNoTexture((ClientLevel) host.level(), host, target, 0D, 0D, 0D, 0.1F, type));
    }

    public static void spawnGuardLineTo(LivingEntity host, double x, double y, double z) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleLaserNoTexture((ClientLevel) host.level(), host, x, y, z, 0.1F, 3));
    }

    public static void spawnTeamCircle(Entity entity, int indicatorType) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleTeam(level, entity, TEAM_CIRCLE_ENTITY_SCALE, indicatorType));
    }

    public static void spawnTeamCircleAt(Level level, double x, double y, double z, int indicatorType) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleTeam((ClientLevel) level, TEAM_CIRCLE_ENTITY_SCALE, indicatorType, x, y, z));
    }

    public static void spawnCaressPosition(Entity target, float height) {
        Minecraft.getInstance().particleEngine.add(new ParticleDebugPlane(target, 0, height));
    }

    public static void spawnCaressBody(Entity target, float top, float bottom, int band, boolean sensitive) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleDebugPlane(target, sensitive ? 2 : 1, top, bottom, band));
    }

    public static void spawnOrderRejectedParticle(Level level, double x, double y, double z,
                                                  double vx, double vy, double vz) {
        PositionParticleVisuals.spray((ClientLevel) level, x, y, z, vx, vy, vz, 4);
    }

    public static void spawnLaserParticle(Level level, double x, double y, double z,
                                          double tarX, double tarY, double tarZ, float scale, int type) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleLaser((ClientLevel) level, x, y, z, tarX, tarY, tarZ, scale, type));
    }

    public static void spawnLightningParticle(Entity entity, float scale, int type) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleLightning(level, entity, scale, type));
    }

    public static void spawnChiParticle(Entity entity, float scale, int type) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleChi(level, entity, scale, type));
    }

    public static void spawnCubeParticle(LivingEntity entity, float scale, int type) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleCube(level, entity,
                        entity.getX(), entity.getY(), entity.getZ(), scale, type));
    }

    public static void spawnGradientParticle(Entity entity, int type, float... parms) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleGradient(level, entity, type, parms));
    }

    public static void spawnSphereLightParticle(Entity entity, int type, float... parms) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleSphereLight(entity, type, parms));
    }

    public static void spawnStickyLightningParticle(Entity entity, float scale, int life, int type) {
        ClientLevel level = (ClientLevel) entity.level();
        // Keep legacy visual density: railgun beam emitted 4 sticky-lightning strips
        // per tick.
        for (int i = 0; i < 4; i++) {
            Minecraft.getInstance().particleEngine.add(
                    new ParticleStickyLightning(level, entity, scale, life, type));
        }
    }

    public static void spawnSparkleParticle(Entity entity, int type, float... parms) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleSparkle(entity, type, parms));
    }

    public static void spawnLineParticle(Level level, int type, float[] parms) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleLine((ClientLevel) level, type, parms));
    }

    public static void spawnSweepParticle(Entity entity, int type, float... parms) {
        ClientLevel level = (ClientLevel) entity.level();
        Minecraft.getInstance().particleEngine.add(
                new ParticleSweep(level, entity, type, parms));
    }

    public static void spawnCraningParticle(Level level, double x, double y, double z,
                                            double lengthMax, double par1, double scale, int type) {
        Minecraft.getInstance().particleEngine.add(
                new ParticleCraning((ClientLevel) level, x, y, z, lengthMax, par1, scale, type));
    }
}
