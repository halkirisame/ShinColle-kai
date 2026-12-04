package com.lulan.shincolle.entity.other;

import com.lulan.shincolle.api.equipment.ShipAttackEffect;
import com.lulan.shincolle.ai.domain.combat.ProjectileTrailDelay;
import com.lulan.shincolle.ai.domain.combat.ClusterProjectileRules;
import com.lulan.shincolle.ai.domain.combat.ClusterProjectileRules.LaunchCombatSnapshot;
import com.lulan.shincolle.ai.domain.combat.ClusterProjectileRules.RawVelocity;
import com.lulan.shincolle.client.visual.ClientVisualDispatch;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.entity.*;
import com.lulan.shincolle.equip.ShipOnHitEffects;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.utility.CombatHelper;
import com.lulan.shincolle.utility.ParticleHelper;
import com.lulan.shincolle.utility.TeamHelper;
import com.lulan.shincolle.utility.TargetHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.entity.IEntityAdditionalSpawnData;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkHooks;

import java.util.HashMap;
import java.util.List;

/**
 * Abyss missile projectile entity.
 * Supports multiple movement types: direct, parabolic, torpedo, etc.
 * <p>
 * type:
 * 0: white smoke, 1: unused, 2: railgun, 3: cluster main, 4: cluster sub, 5:
 * black hole
 * <p>
 * moveType:
 * 0: direct without gravity
 * 1: parabola
 * 2: sim-torpedo
 * 3: direct with gravity
 * <p>
 * Ported from 1.10.2 EntityAbyssMissile.
 */
public class EntityAbyssMissile extends Entity implements IShipOwner, IShipAttrs, IShipCustomTexture,
        IShipFlyable, IShipProjectile, IEntityAdditionalSpawnData {
    private static final ResourceKey<DamageType> SHIP_SPLASH = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "ship_splash"));
    /** Synchronized torpedo water state, so the client stops predicting dry-surface motion once the server enters. */
    private static final EntityDataAccessor<Boolean> DATA_IN_WATER = SynchedEntityData
            .defineId(EntityAbyssMissile.class, EntityDataSerializers.BOOLEAN);

    public int moveType;
    public int life;
    public HashMap<ResourceLocation, ShipAttackEffect> effectMap;
    // velocity
    public double velX, velY, velZ;
    public double vel0;
    /** Client-local presentation latch; neither saved nor synchronized. */
    public boolean clientEnteredLiquidForTrail;
    public double accY1, accY2;
    public double t0, t1;
    protected IShipAttackBase host;
    protected LivingEntity hostEntity;
    protected int playerUID;
    protected Attrs attrs;
    protected int type;
    private boolean impacting;
    private Vec3 launchAim = Vec3.ZERO;
    private boolean torpedoEnteredLiquid;
    private int torpedoStartDelay;
    private ProjectileTrailDelay trailDelay = ProjectileTrailDelay.NONE;
    private java.util.Optional<LaunchCombatSnapshot> launchCombat = java.util.Optional.empty();

    public EntityAbyssMissile(EntityType<? extends EntityAbyssMissile> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.attrs = new Attrs();
        this.life = 160;
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(0.5F, 0.5F);
    }

    /**
     * Initialize missile with host, attack data, target position and movement
     * parameters.
     *
     * @param host        the attacking entity
     * @param missileType missile visual/behavior type (0-5)
     * @param moveType    movement type (0=direct, 1=parabola, 2=torpedo,
     *                    3=direct+gravity)
     * @param atk         attack damage
     * @param kbValue     knockback value
     * @param launchY     Y position to launch from
     * @param tarX        target X position
     * @param tarY        target Y position
     * @param tarZ        target Z position
     * @param lifetime    max ticks before expiring
     * @param addHeight   additional height for parabola
     * @param initVel     initial velocity
     * @param initAccY1   acceleration Y phase 1
     * @param initAccY2   acceleration Y phase 2
     */
    public void initMissile(IShipAttackBase host, int missileType, int moveType,
                            float atk, float kbValue, float launchY,
                            double tarX, float tarY, double tarZ,
                            int lifetime, float addHeight,
                            float initVel, float initAccY1, float initAccY2) {
        Vec3 origin = host instanceof LivingEntity entity
                ? new Vec3(entity.getX(), launchY, entity.getZ()) : position();
        initAtOrigin(host, missileType, moveType, atk, kbValue, origin, tarX, tarY, tarZ,
                lifetime, addHeight, initVel, initAccY1, initAccY2, ProjectileTrailDelay.NONE);
    }

    /** Built-in launch adapter only; not an equipment or public extension contract. */
    public static EntityAbyssMissile createBuiltInLaunch(Level level, IShipAttackBase host, int missileType, int moveType,
                                                        float attack, float knockback, Vec3 origin,
                                                        double tarX, float tarY, double tarZ, int lifetime, float addHeight,
                                                        float speed, float acc1, float acc2, ProjectileTrailDelay delay) {
        EntityAbyssMissile missile = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), level);
        missile.initAtOrigin(host, missileType, moveType, attack, knockback, origin, tarX, tarY, tarZ,
                lifetime, addHeight, speed, acc1, acc2, delay);
        return missile;
    }

    private void initAtOrigin(IShipAttackBase host, int missileType, int moveType, float atk, float kbValue,
                              Vec3 origin, double tarX, float tarY, double tarZ, int lifetime, float addHeight,
                              float initVel, float initAccY1, float initAccY2, ProjectileTrailDelay delay) {
        initLaunch(host, missileType, moveType, atk, kbValue, origin, lifetime, initVel, initAccY1, initAccY2, delay);
        initTargetTrajectory(tarX, tarY, tarZ, addHeight);
    }

    private void initRawChild(IShipAttackBase host, Vec3 origin, ClusterProjectileRules.ChildLaunch child) {
        initLaunch(host, 4, 4, child.combat().attack(), child.combat().knockback(), origin,
                child.lifetime(), child.speed(), child.acceleration1(), child.acceleration2(), child.trailDelay());
        this.velX = child.velocity().x();
        this.velY = child.velocity().y();
        this.velZ = child.velocity().z();
    }

    private void initLaunch(IShipAttackBase host, int missileType, int moveType, float atk, float kbValue,
                            Vec3 origin, int lifetime, double initVel, double initAccY1, double initAccY2,
                            ProjectileTrailDelay delay) {
        this.trailDelay = java.util.Objects.requireNonNull(delay, "delay");
        this.launchCombat = java.util.Optional.of(new LaunchCombatSnapshot(atk, kbValue));
        this.host = host;
        this.hostEntity = host instanceof LivingEntity le ? le : null;
        this.effectMap = new HashMap<>(host.getAttackEffectMap());
        this.setPlayerUID(host.getPlayerUID());
        this.type = missileType;
        this.moveType = moveType;
        this.life = lifetime;

        // set attrs
        this.attrs = new Attrs();
        this.attrs.copyRaw2Buffed();
        this.attrs.setAttrsBuffed(ID.Attrs.ATK_L, atk);
        this.attrs.setAttrsBuffed(ID.Attrs.ATK_H, atk);
        this.attrs.setAttrsBuffed(ID.Attrs.ATK_AL, atk);
        this.attrs.setAttrsBuffed(ID.Attrs.ATK_AH, atk);
        this.attrs.setAttrsBuffed(ID.Attrs.DODGE, 0.5F);
        this.attrs.setAttrsBuffed(ID.Attrs.KB, kbValue);

        // Resolve the launch origin before calculating any direction or trajectory.
        this.setPos(origin);

        // init velocity
        this.vel0 = initVel;
        this.accY1 = initAccY1;
        this.accY2 = initAccY2;
        this.t0 = 0;
        this.t1 = 0;
    }

    private void initTargetTrajectory(double tarX, float tarY, double tarZ, float addHeight) {
        this.launchAim = new Vec3(tarX, tarY, tarZ);
        // calc direction vector to target
        double dx = tarX - this.getX();
        double dy = tarY - this.getY();
        double dz = tarZ - this.getZ();
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);

        // if target too close, force direct mode
        if (dist < 4D) {
            this.moveType = 0;
        }

        // normalize
        if (dist > 0.01D) {
            dx /= dist;
            dy /= dist;
            dz /= dist;
        }

        // set velocity based on move type
        switch (this.moveType) {
            case 0: // direct without gravity
                this.velX = dx * this.vel0;
                this.velY = dy * this.vel0;
                this.velZ = dz * this.vel0;
                this.accY1 = 0;
                this.accY2 = 0;
                break;
            case 1: // parabola
            {
                double dxRaw = tarX - this.getX();
                double dzRaw = tarZ - this.getZ();
                double dxz = Math.sqrt(dxRaw * dxRaw + dzRaw * dzRaw);

                if (addHeight <= 0 || dxz <= 4D) {
                    fallbackToDirect(dx, dy, dz);
                } else {
                    double dxNorm = dxRaw / dxz;
                    double dzNorm = dzRaw / dxz;
                    double t = dxz / this.vel0;
                    double aHeight = dist * addHeight;
                    double dyAbs = Math.abs(this.getY() - tarY);

                    this.velX = dxNorm * this.vel0;
                    this.velZ = dzNorm * this.vel0;

                    if (this.getY() - tarY < 1D) {
                        // target higher
                        double hy = Mth.sqrt((float) (aHeight / (aHeight + dyAbs)));
                        this.t0 = Math.floor(t / (1 + hy));
                        this.t1 = Math.floor(t * hy / (1 + hy));
                        this.velY = 2D * (aHeight + dyAbs) / t0;
                        this.accY1 = -this.velY / t0;
                        this.accY2 = -2D * aHeight / (t1 * t1);
                    } else {
                        // target lower
                        double hy = Mth.sqrt((float) (aHeight / (aHeight + dyAbs)));
                        this.t0 = Math.floor(t * hy / (1 + hy));
                        this.t1 = Math.floor(t / (1 + hy));
                        this.accY1 = -2D * aHeight / (t0 * t0);
                        this.velY = -this.accY1 * t0;
                        this.accY2 = -2D * (aHeight + dyAbs) / (t1 * t1);
                    }

                    // A zero, infinite or NaN phase or acceleration must never reach setPos.
                    if (this.t0 < 1D || this.t1 < 1D
                            || !Double.isFinite(this.t0) || !Double.isFinite(this.t1)
                            || !Double.isFinite(this.velX) || !Double.isFinite(this.velY)
                            || !Double.isFinite(this.velZ)
                            || !Double.isFinite(this.accY1) || !Double.isFinite(this.accY2)
                            || Math.abs(this.accY1) > 0.15D || Math.abs(this.accY2) > 0.15D) {
                        fallbackToDirect(dx, dy, dz);
                    }
                }
            }
            break;
            case 2: // torpedo
                this.velX = dx * 0.6D;
                this.velY = 0.1D;
                this.velZ = dz * 0.6D;
                this.accY1 = -0.035D;
                break;
            case 3: // direct with gravity
                this.velX = dx * this.vel0;
                this.velY = dy * this.vel0;
                this.velZ = dz * this.vel0;
                this.accY1 = -0.035D;
                this.accY2 = -0.035D;
                break;
            default:
                this.velX = dx * this.vel0;
                this.velY = dy * this.vel0;
                this.velZ = dz * this.vel0;
                break;
        }
    }

    /** Straight, gravity-free trajectory used whenever the parabola cannot produce finite phases. */
    private void fallbackToDirect(double dx, double dy, double dz) {
        this.moveType = 0;
        this.t0 = 0D;
        this.t1 = 0D;
        this.velX = dx * this.vel0;
        this.velY = dy * this.vel0;
        this.velZ = dz * this.vel0;
        this.accY1 = 0;
        this.accY2 = 0;
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(DATA_IN_WATER, false);
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    @Override
    public void writeSpawnData(FriendlyByteBuf buffer) {
        MissileSpawnCodec.write(buffer, new MissileSpawnCodec.Snapshot(this.type, this.moveType, this.life, this.playerUID,
                this.velX, this.velY, this.velZ, this.vel0, this.accY1, this.accY2, this.t0, this.t1, this.trailDelay));
    }

    @Override
    public void readSpawnData(FriendlyByteBuf buffer) {
        MissileSpawnCodec.Snapshot state = MissileSpawnCodec.read(buffer);
        this.type = state.type();
        this.moveType = state.move();
        this.life = state.life();
        this.playerUID = state.owner();
        this.velX = state.x();
        this.velY = state.y();
        this.velZ = state.z();
        this.vel0 = state.speed();
        this.accY1 = state.acc1();
        this.accY2 = state.acc2();
        this.t0 = state.t0();
        this.t1 = state.t1();
        this.trailDelay = state.delay();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        compound.putInt("MissileType", this.type);
        compound.putInt("MovementType", this.moveType);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        this.trailDelay = ProjectileTrailDelay.NONE;
        this.launchCombat = java.util.Optional.empty();
        this.host = null;
        this.hostEntity = null;
        this.type = compound.getInt("MissileType");
        this.moveType = compound.getInt("MovementType");
    }

    @Override
    public void tick() {
        super.tick();

        // ===== BOTH SIDES: update position =====
        this.setDeltaMovement(this.velX, this.velY, this.velZ);
        Vec3 pos = this.position().add(this.velX, this.velY, this.velZ);
        this.setPos(pos.x, pos.y, pos.z);

        // update velocity
        handleMissileMovement();
        this.trailDelay = this.trailDelay.afterUpdate();

        // ===== SERVER SIDE =====
        if (!this.level().isClientSide()) {
            // no host => discard silently
            if (this.host == null) {
                this.discard();
                return;
            }

            // lifetime check
            if (this.tickCount > this.life) {
                this.onImpact(null);
                return;
            }

            if (this.type == 3 && ClusterProjectileRules.emitsChildAtAge(this.tickCount)) {
                this.launchCombat.ifPresent(launch -> {
                    Vec3 displacement = this.getDeltaMovement();
                    RawVelocity raw = new RawVelocity(displacement.x, displacement.y, displacement.z);
                    Vec3 origin = this.position().add(0D, ClusterProjectileRules.childVerticalOffset(raw), 0D);
                    EntityAbyssMissile child = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), this.level());
                    child.initRawChild(this.host, origin, ClusterProjectileRules.child(launch, raw));
                    this.level().addFreshEntity(child);
                });
            }

            // collision checks after 5 ticks (let missile leave host)
            if (this.tickCount > 5) {
                // block collision: current position is solid
                BlockPos blockPos = BlockPos.containing(this.getX(), this.getY(), this.getZ());
                if (this.level().getBlockState(blockPos).isSuffocating(this.level(), blockPos)) {
                    this.onImpact(null);
                    return;
                }

                // ray trace for block collision in movement path
                Vec3 posStart = this.position();
                Vec3 posEnd = posStart.add(this.velX, this.velY, this.velZ);
                BlockHitResult raytrace = this.level().clip(new ClipContext(
                        posStart, posEnd, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

                if (raytrace.getType() == HitResult.Type.BLOCK) {
                    this.onImpact(null);
                    return;
                }

                // entity collision: check entities in expanded bounding box
                AABB hitBox = this.getBoundingBox().inflate(1D, 1.5D, 1D);
                List<Entity> hitList = this.level().getEntities(this, hitBox);

                for (Entity ent : hitList) {
                    if (ent.isPickable() && isNotHost(ent) && !isSameOwner(ent)) {
                        this.onImpact(ent);
                        return;
                    }
                }
            }
        }

        // ===== CLIENT SIDE: facing =====
        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.missileAmbientTick(this));
            float f1 = Mth.sqrt((float) (this.velX * this.velX + this.velZ * this.velZ));
            this.setXRot((float) (Math.atan2(this.velY, f1) * Mth.RAD_TO_DEG));

            // Entity yaw/pitch are degrees; the model converts them back to radians.
            float yawRad = (float) Math.atan2(this.velX, this.velZ);
            if (this.velX > 0) {
                yawRad -= (float) Math.PI;
            } else {
                yawRad += (float) Math.PI;
            }
            this.setYRot(yawRad * Mth.RAD_TO_DEG);
        }
    }

    /** Water state for a torpedo: the server owns the transition, the client reads the synced value. */
    private boolean isTorpedoInWater() {
        return this.level().isClientSide() ? this.entityData.get(DATA_IN_WATER) : this.torpedoEnteredLiquid;
    }

    /**
     * Update velocity based on movement type
     */
    protected void handleMissileMovement() {
        if (this.type == 4) {
            RawVelocity next = new RawVelocity(this.velX, this.velY, this.velZ).afterChildUpdate(this.accY1);
            this.velX = next.x();
            this.velY = next.y();
            this.velZ = next.z();
            return;
        }
        switch (this.moveType) {
            case 1: // parabola
                if (this.tickCount <= this.t0) {
                    this.velY += this.accY1;
                } else {
                    this.velY += this.accY2;
                }
                break;
            case 2: // torpedo
                if (this.isTorpedoInWater()) {
                    if (!this.level().isClientSide()) {
                        if (this.torpedoStartDelay >= 0) {
                            if (--this.torpedoStartDelay < 0) {
                                Vec3 velocity = this.launchAim.subtract(this.position()).normalize().scale(this.vel0 * 0.25D);
                                this.velX = velocity.x;
                                this.velY = Math.min(0.003D, velocity.y);
                                this.velZ = velocity.z;
                            }
                        } else if (this.velX * this.velX + this.velY * this.velY + this.velZ * this.velZ < 2D) {
                            this.velX *= this.accY2;
                            this.velY *= this.accY2;
                            this.velZ *= this.accY2;
                        }
                    }
                } else {
                    this.velX *= 0.85D;
                    this.velY += this.accY1;
                    this.velZ *= 0.85D;
                    if (!this.level().isClientSide() && com.lulan.shincolle.utility.BlockHelper.checkBlockIsLiquid(
                            this.level().getBlockState(this.blockPosition()))) {
                        this.torpedoEnteredLiquid = true;
                        this.entityData.set(DATA_IN_WATER, true);
                        this.torpedoStartDelay = 3;
                    }
                }
                break;
            case 3: // direct with gravity
                this.velY += this.accY1;
                break;
        }
    }

    /**
     * Called when missile hits something or expires
     */
    protected void onImpact(Entity hitEntity) {
        if (this.impacting)
            return;
        this.impacting = true;

        // upstream (1.10.2 EntityAbyssMissile#onImpact) plays SHIP_EXPLODE on
        // every impact unconditionally, before the null/side checks below.
        this.playSound(ModSounds.SHIP_EXPLODE.get(), (float) (ConfigHandler.volumeAttack() * 1.5F),
                0.7F / (this.random.nextFloat() * 0.4F + 0.8F));

        if (this.host == null) {
            this.discard();
            return;
        }

        if (!this.level().isClientSide()) {
            CombatHelper.specialAttackEffect(this.host, this.type,
                    new float[]{(float) this.getX(), (float) this.getY(), (float) this.getZ()});

            // AoE damage in 3.5 block radius
            AABB aoeBox = this.getBoundingBox().inflate(3.5D, 3.5D, 3.5D);
            List<Entity> hitList = this.level().getEntities(this, aoeBox);

            for (Entity ent : hitList) {
                if (ent.isPickable() && isNotHost(ent) && !TargetHelper.isEntityInvulnerable(ent)) {
                    // recompute from base each iteration, matching upstream
                    float dmg = this.attrs.getAttackDamage();

                    // skip same owner (upstream: zeroes damage and continues,
                    // same net effect as skipping outright)
                    if (isSameOwner(ent))
                        continue;

                    // AA/ASM equip bonus vs this specific target
                    dmg = CombatHelper.modDamageByAdditionAttrs(this, ent, dmg, 0);

                    // roll miss/critical/double-hit/triple-hit (upstream passes
                    // canMultiHit=false for missile splash, and a flat 1F for
                    // the "distance" miss-rate input since this is AoE, not a
                    // ranged shot at a single point)
                    if (this.host != null) {
                        dmg = CombatHelper.applyCombatRateToDamage(this.host, ent, false, 1F, dmg);
                    }

                    // damage limit on player target
                    dmg = CombatHelper.applyDamageReduceOnPlayer(ent, dmg);

                    // check friendly fire
                    if (this.hostEntity != null && CombatHelper.isFriendlyFire(this.hostEntity, ent))
                        dmg = 0F;

                    // deal damage - DEF reduction and the day/night type
                    // modifier both happen inside the target's own hurt()
                    // (BasicEntityShip#hurt) when the target is a ship, so
                    // they must NOT be applied again here.
                    if (this.hostEntity != null) {
                        boolean isTargetHurt = ent.hurt(
                                new DamageSource(this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                                        .getHolderOrThrow(SHIP_SPLASH),
                                        this, this.hostEntity), dmg);
                        com.lulan.shincolle.utility.LogHelper.debug("DEBUG: heavy impact: " + this.hostEntity
                                + " -> " + ent + " dmg=" + dmg + " hurtAccepted=" + isTargetHurt);
                        if (isTargetHurt && !isSameOwner(ent)) {
                            LivingEntity effectHost = this.hostEntity instanceof BasicEntityAirplane airplane
                                    && airplane.getHost() instanceof LivingEntity mother ? mother : this.hostEntity;
                            ShipOnHitEffects.dispatch(effectHost, ent, dmg, this.effectMap);
                        }
                    }
                }
            }

            // spawn explosion particles
            if (this.level() instanceof ServerLevel serverLevel) {
                double px = this.getX();
                double py = this.getY();
                double pz = this.getZ();
                serverLevel.sendParticles(ParticleTypes.EXPLOSION,
                        px, py, pz, 1, 0D, 0D, 0D, 0D);
                // smoke particles surrounding the impact
                serverLevel.sendParticles(ParticleTypes.LARGE_SMOKE,
                        px, py, pz, 8, 0.5D, 0.5D, 0.5D, 0.02D);
                // flame particles for visual effect
                serverLevel.sendParticles(ParticleTypes.FLAME,
                        px, py, pz, 6, 0.4D, 0.4D, 0.4D, 0.05D);
            }

            this.discard();
        }
    }

    /**
     * Check if entity is not this missile's host
     */
    private boolean isNotHost(Entity ent) {
        if (ent == this)
            return false;
        return this.hostEntity == null || ent != this.hostEntity;
    }

    /**
     * Check if entity has same owner as this missile
     */
    private boolean isSameOwner(Entity ent) {
        return TeamHelper.checkSameOwner(this, ent);
    }

    @Override
    public boolean isPickable() {
        return true;
    }

    @Override
    public boolean canBeCollidedWith() {
        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide())
            return false;
        if (this.impacting)
            return false;

        // spell damage from the owner or an ally must not detonate this missile
        if (com.lulan.shincolle.handler.AllySpellDamageGuard.shouldBlock(source, this))
            return false;

        if (this.host == null) {
            this.discard();
            return false;
        }

        // ignore environmental damage
        if (source.is(DamageTypes.IN_WALL)
                || source.is(DamageTypes.STARVE)
                || source.is(DamageTypes.CACTUS)
                || source.is(DamageTypes.FALL)
                || source.is(DamageTypes.LAVA)
                || source.is(DamageTypes.IN_FIRE)
                || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.FALLING_ANVIL)
                || source.is(DamageTypes.FALLING_BLOCK)
                || source.is(DamageTypes.ON_FIRE)) {
            return false;
        }

        if (source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.DRAGON_BREATH)
                || source.is(DamageTypes.WITHER)
                || source.is(DamageTypes.FELL_OUT_OF_WORLD)) {
            this.onImpact(null);
            return true;
        }

        if (this.canDodge()) {
            return false;
        }

        if (this.isInvulnerableTo(source)) {
            return false;
        }

        // high damage causes immediate explosion
        if (this.isAlive() && amount > 8F) {
            this.onImpact(null);
            return true;
        }

        return super.hurt(source, amount);
    }

    private boolean canDodge() {
        float dodge = this.attrs == null ? 0F : this.attrs.getAttrsBuffed(ID.Attrs.DODGE);
        if (dodge > 0F && this.random.nextFloat() <= dodge) {
            ParticleHelper.spawnAttackTextParticle(this, 4);
            return true;
        }
        return false;
    }

    // ========== IShipOwner ==========

    @Override
    public int getPlayerUID() {
        return this.playerUID;
    }

    @Override
    public void setPlayerUID(int uid) {
        this.playerUID = uid;
    }

    @Override
    public Entity getHostEntity() {
        return this.hostEntity;
    }

    // ========== IShipAttrs ==========

    @Override
    public Attrs getAttrs() {
        return this.attrs;
    }

    @Override
    public void setAttrs(Attrs data) {
        this.attrs = data;
    }

    // ========== IShipCustomTexture ==========

    @Override
    public int getTextureID() {
        return ID.ShipMisc.AbyssalMissile;
    }

    @Override
    public void setTextureID(int id) {
    }

    // ========== IShipProjectile ==========

    @Override
    public int getProjectileType() {
        return this.type;
    }

    @Override
    public void setProjectileType(int type) {
        this.type = type;
    }

    // ========== Missile-specific ==========

    public ProjectileTrailDelay getTrailDelay() {
        return this.trailDelay;
    }

    public int getMissileType() {
        return this.type;
    }

    public void setMissileType(int missileType) {
        this.type = missileType;
    }

    public int getMovementType() {
        return this.moveType;
    }

    public void setMovementType(int movementType) {
        this.moveType = movementType;
    }
}
