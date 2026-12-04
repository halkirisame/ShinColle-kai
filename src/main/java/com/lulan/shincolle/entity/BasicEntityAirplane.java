package com.lulan.shincolle.entity;

import com.lulan.shincolle.ai.ShipAircraftAttackGoal;
import com.lulan.shincolle.ai.ShipTargetAuthorityGoal;
import com.lulan.shincolle.ai.ShipOwnerAssistGate;
import com.lulan.shincolle.ai.domain.AircraftPriorityTarget;
import com.lulan.shincolle.ai.domain.TargetEligibilityEvaluator;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.observation.MinecraftTargetClassificationAdapter;
import com.lulan.shincolle.ai.observation.MinecraftTargetResolver;
import com.lulan.shincolle.ai.path.ShipMoveControl;
import com.lulan.shincolle.api.equipment.ShipAttackEffect;
import com.lulan.shincolle.client.visual.ClientVisualDispatch;
import com.lulan.shincolle.equip.ShipOnHitEffects;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.reference.unitclass.MissileData;
import com.lulan.shincolle.utility.CombatHelper;
import com.lulan.shincolle.utility.TargetHelper;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Base class for airplane (carrier aircraft) entities.
 * Extends BasicEntitySummon for host tracking, lifetime, and summon mechanics.
 * Implements IShipCannonAttack for attack capabilities and IShipFlyable marker.
 * <p>
 * Ported from 1.10.2 BasicEntityAirplane.
 */
public abstract class BasicEntityAirplane extends BasicEntitySummon
        implements IShipCannonAttack, IShipFlyable, IShipNavigator {

    protected boolean backHome;
    protected boolean canFindTargetFlag;
    private Optional<AircraftPriorityTarget> priorityTarget = Optional.empty();

    // IShipAttackBase fields
    private Entity revengeTarget;
    private int revengeTime;
    private HashMap<Integer, Integer> buffMap = new HashMap<>();
    private HashMap<ResourceLocation, ShipAttackEffect> attackEffectMap = new HashMap<>();

    protected BasicEntityAirplane(EntityType<? extends BasicEntityAirplane> type, Level level) {
        super(type, level);
        this.backHome = false;
        this.canFindTargetFlag = true;
        this.setNoGravity(true);
        this.numAmmoLight = 9;
        this.numAmmoHeavy = 0;
    }

    // ========== Static Attributes ==========

    public static AttributeSupplier.Builder createAirplaneAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.5D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 1.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D);
    }

    // ========== AI Setup ==========

    @Override
    protected void setAIList() {
        Entity initialTarget = this.getEntityTarget();
        this.clearAITasks();
        this.clearAITargetTasks();
        this.goalSelector.addGoal(1, new ShipAircraftAttackGoal(this));
        this.setEntityTarget(initialTarget);
    }

    // ========== Target Finding ==========

    @Override
    public boolean canFindTarget() {
        return this.canFindTargetFlag && (this.numAmmoLight > 0 || this.numAmmoHeavy > 0);
    }

    public boolean activeForOwnerAssist() {
        return this.isAlive() && !this.isRemoved() && this.canFindTarget() && !this.backHome && this.tickCount < 1200;
    }

    /** Limited diagnostic view; no client synchronization or persistence. */
    public Optional<AircraftPriorityTarget> priorityTarget() {
        return this.priorityTarget;
    }

    @Override
    protected boolean canInheritHostTarget() {
        return !(this.host instanceof BasicEntityShip ship && ship.hasTargetAuthority()) || activeForOwnerAssist();
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.priorityTarget = Optional.empty();
    }

    @Override
    public void remove(RemovalReason reason) {
        this.priorityTarget = Optional.empty();
        super.remove(reason);
    }

    // ========== Lifetime ==========

    @Override
    public int getLifeLength() {
        return 1800; // 90 seconds
    }

    // ========== Movement ==========

    /**
     * Custom travel for flying entities - no gravity, 0.91 friction,
     * rise when colliding horizontally.
     */
    @Override
    public void travel(Vec3 travelVector) {
        // Keep flight speed tied to the copied ship attributes.  A fixed value
        // ignored equipment and attribute modifiers after launch.
        this.moveRelative(this.shipAttrs.getMoveSpeed() * 0.4F, travelVector);
        this.move(net.minecraft.world.entity.MoverType.SELF, this.getDeltaMovement());

        // apply friction
        Vec3 motion = this.getDeltaMovement();
        this.setDeltaMovement(motion.x * 0.91D, motion.y * 0.91D, motion.z * 0.91D);

        // rise when colliding horizontally
        if (this.horizontalCollision) {
            this.setDeltaMovement(
                    this.getDeltaMovement().add(0, 0.2D, 0));
        }

        // limb swing animation
        this.calculateEntityAnimation(false);
    }

    // ========== No Collision Push ==========

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected void pushEntities() {
        // airplanes don't collide with other entities
    }

    // ========== No Fall Damage ==========

    @Override
    public boolean causeFallDamage(float fallDistance, float multiplier,
                                   net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }

    @Override
    public boolean onClimbable() {
        return false;
    }

    // ========== Tick / Update ==========

    @Override
    public void tick() {
        if (this.isDeadOrDying()) {
            super.tick();
            return;
        }
        // server side airplane logic (before super.tick which handles host/lifetime
        // checks)
        if (!this.level().isClientSide()) {
            if (this.host instanceof BasicEntityShip ship && ship.hasTargetAuthority()
                    && (!ship.isAlive() || ship.isRemoved() || ship.level() != this.level() || this.isOwnerLost())) {
                this.priorityTarget = Optional.empty();
                this.setEntityTarget(null);
                this.returnSummonResource();
                this.discard();
                return;
            }
            this.priorityTarget = this.priorityTarget.filter(priority ->
                    ShipOwnerAssistGate.aircraft(this).filter(priority::equals).isPresent());
            if (this.host != null && ((Entity) this.host).isAlive()) {
                Entity hostEnt = (Entity) this.host;

                // return home behavior
                if (this.backHome && this.isAlive()) {
                    float dist = this.distanceTo(hostEnt);

                    if (dist > 2F + hostEnt.getBbHeight()) {
                        // fly toward host every 16 ticks
                        this.getNavigation().moveTo(
                                hostEnt.getX(),
                                hostEnt.getY() + hostEnt.getBbHeight() + 1D,
                                hostEnt.getZ(), 1D);
                        // host is too far away - just despawn
                        if (this.getNavigation().isDone()
                                && this.distanceToSqr(hostEnt) >= 4095F) {
                            this.returnSummonResource();
                            this.discard();
                            return;
                        }
                    } else {
                        // reached home - return resources and despawn
                        this.returnSummonResource();
                        this.discard();
                        return;
                    }
                }

                // initial straight-line movement toward target
                Entity initialTarget = this.getEntityTarget();
                if (this.tickCount < 34 && initialTarget != null) {
                    double distX = initialTarget.getX() - this.getX();
                    double distZ = initialTarget.getZ() - this.getZ();
                    double distSqrt = Math.sqrt(distX * distX + distZ * distZ);

                    if (distSqrt > 0.01D) {
                        this.setDeltaMovement(
                                distX / distSqrt * 0.375D,
                                0.1D,
                                distZ / distSqrt * 0.375D);
                    }
                }

                // hostile aircraft drop an invisible lock on the same 64-tick cadence as hostile ships
                if (this.host instanceof BasicEntityShipHostile hostile && (this.tickCount & 63) == 0) {
                    Entity currentTarget = this.getEntityTarget();
                    if (currentTarget != null && currentTarget.isInvisible()
                            && hostile.getStateMinor(ID.M.LevelFlare) < 1
                            && hostile.getStateMinor(ID.M.LevelSearchlight) < 1) {
                        this.setEntityTarget(null);
                    }
                }

                if (this.tickCount % 16 == 0 && this.canFindTarget() && !this.backHome) {
                    this.priorityTarget = ShipOwnerAssistGate.aircraft(this);
                    if (this.level() instanceof ServerLevel level && this.priorityTarget.isPresent()) {
                        Entity resolved = MinecraftTargetResolver.resolveEntity(level, this.priorityTarget.get().target());
                        if (resolved != null) {
                            this.setEntityTarget(resolved);
                        }
                    }
                    boolean findNewTarget = false;

                    if (this.tickCount < 1200) {
                        Entity currentTarget = this.getEntityTarget();
                        if (currentTarget == null || !currentTarget.isAlive()) {
                            findNewTarget = true;
                        }
                    }

                    if (this.tickCount >= 20 && findNewTarget) {
                        Entity newTarget = findNearbyTarget();

                        if (newTarget == null && this.host != null) {
                            newTarget = this.host.getEntityTarget();
                        }

                        if (newTarget != null) {
                            this.setEntityTarget(newTarget);
                            this.backHome = false;
                        } else {
                            this.setEntityTarget(null);
                            this.backHome = true;
                        }
                    }
                }

                // auto-return home at 1200 ticks (60 seconds)
                if (this.tickCount >= 1200) {
                    this.setEntityTarget(null);
                    this.backHome = true;
                }
            }

            // check ammo - if out of ammo, set back home
            if (!this.hasAmmoLight() && !this.hasAmmoHeavy()) {
                this.backHome = true;
                this.setEntityTarget(null);
            }
            if (!activeForOwnerAssist()) this.priorityTarget = Optional.empty();
        }

        // facing calculation (both sides, every 2 ticks)
        Vec3 motion = this.getDeltaMovement();
        double dx = motion.x;
        double dy = motion.y;
        double dz = motion.z;
        double xzDist = Math.sqrt(dx * dx + dz * dz);

        if (xzDist > 0.01D) {
            float yaw = (float) (Mth.atan2(dz, dx) * (180D / Math.PI)) - 90F;
            this.setYRot(yaw);
            this.setXRot((float) -(Mth.atan2(dy, xzDist) * (180D / Math.PI)));
        }

        super.tick();
        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.airplaneAmbientTick(this));
        }
    }

    /**
     * Find a valid hostile entity nearby for targeting
     */
    private Entity findNearbyTarget() {
        double range = 24D;
        boolean modern = this.host instanceof BasicEntityShip ship && ship.hasTargetAuthority()
                || this.host instanceof BasicEntityShipHostile hostile && hostile.hasTargetAuthority();
        Predicate<Entity> selector;
        if (modern) {
            Entity source = (Entity) this.host;
            TargetPredicateKind kind = this.host instanceof BasicEntityShipHostile
                    ? TargetPredicateKind.HOSTILE_AUTOMATIC : TargetPredicateKind.FRIENDLY_AUTOMATIC;
            TargetPredicatePolicy policy = ShipTargetAuthorityGoal.targetPolicy(this.host);
            selector = candidate -> candidate != this && TargetEligibilityEvaluator.test(kind,
                    MinecraftTargetClassificationAdapter.classifyDirect(source, candidate, kind, policy), policy);
        } else {
            selector = this.host instanceof BasicEntityShipHostile
                    ? new TargetHelper.SelectorForHostile(this)
                    : new TargetHelper.Selector(this);
        }

        // if host has anti-air flag, search wider for airplanes first
        if (this.host != null && this.host.getStateFlag(ID.F.AntiAir)) {
            AABB searchBox = this.getBoundingBox().inflate(32D, 32D, 32D);
            List<BasicEntityAirplane> airTargets = this.level().getEntitiesOfClass(
                    BasicEntityAirplane.class, searchBox,
                    selector::test);

            if (!airTargets.isEmpty()) {
                airTargets.sort(Comparator.comparingDouble(this::distanceToSqr));
                return airTargets.get(0);
            }
        }

        // search for general targets
        AABB searchBox = this.getBoundingBox().inflate(range, range, range);
        List<? extends Entity> targets = modern
                ? this.level().getEntitiesOfClass(Entity.class, searchBox, selector::test)
                : this.level().getEntitiesOfClass(LivingEntity.class, searchBox, selector::test);

        if (!targets.isEmpty()) {
            targets.sort(Comparator.comparingDouble(this::distanceToSqr));
            return targets.get(0);
        }

        return null;
    }

    /**
     * Check if entity is a valid attack target
     */
    // ========== Death Animation ==========

    @Override
    public boolean isOnFire() {
        // display fire effect when dying
        if (this.deathTime > 30)
            return true;
        return super.isOnFire();
    }

    @Override
    protected void tickDeath() {
        ++this.deathTime;
        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.airplaneDeath(this));
        } else {
            this.setDeltaMovement(this.getDeltaMovement().add(0D, -0.08D, 0D));
            if (this.deathTime == 90) {
                this.playSound(ModSounds.SHIP_EXPLODE.get(), (float) ConfigHandler.volumeAttack(),
                        0.7F / (this.random.nextFloat() * 0.4F + 0.8F));
                this.level().broadcastEntityEvent(this, (byte) 60);
                this.remove(RemovalReason.KILLED);
            }
        }
    }

    // ========== Damage Source ==========

    @Override
    public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        if (this.level().isClientSide())
            return false;

        // 33% dodge chance against heavy damage
        if (amount > this.getMaxHealth() * 0.5F && this.random.nextInt(3) == 0) {
            if (this instanceof com.lulan.shincolle.entity.other.EntityAirplane) {
                com.lulan.shincolle.utility.ParticleHelper.spawnAttackTextParticle(this, 4);
            }
            return false;
        }

        return super.hurt(source, amount);
    }

    // ========== Attack ==========

    @Override
    public boolean attackEntityWithAmmo(Entity target) {
        if (this.host == null) {
            this.discard();
            return false;
        }

        // consume ammo
        if (numAmmoLight > 0)
            numAmmoLight--;

        if (!this.level().isClientSide()) {
            com.lulan.shincolle.network.ModNetworking.sendToAllTracking(
                    com.lulan.shincolle.network.S2CSpawnParticlePacket.position(8, this.getId(),
                            this.getX(), this.getY(), this.getZ(), 0D, 0D, 0D), this);
        }

        // get attack value
        float atk = this.shipAttrs.getAttackDamageAir();

        // calc distance for combat rate
        float dist = (float) Math.sqrt(this.distanceToSqr(target));

        // apply combat rate (miss/crit/dhit/thit)
        atk = CombatHelper.applyCombatRateToDamage(this, target, false, dist, atk);
        atk = CombatHelper.applyDamageReduceOnPlayer(target, atk);

        // check friendly fire
        if (CombatHelper.isFriendlyFire(this, target))
            return false;

        // if missed
        if (atk <= 0F)
            return true;

        // deal damage
        boolean isHurt = target.hurt(this.damageSources().mobAttack(this), atk);

        if (isHurt && this.host instanceof LivingEntity hostEntity) {
            ShipOnHitEffects.dispatch(hostEntity, target, atk);
        }

        return isHurt;
    }

    @Override
    public boolean attackEntityWithHeavyAmmo(Entity target) {
        if (this.host == null) {
            this.discard();
            return false;
        }

        // consume ammo
        if (numAmmoHeavy > 0)
            numAmmoHeavy--;

        float atk = this.shipAttrs.getAttackDamageAirHeavy();
        int moveType = CombatHelper.calcMissileMoveTypeForAirplane(this, target, 4);
        float dist = (float) Math.sqrt(this.distanceToSqr(target));
        double tarX = target.getX();
        float tarY = (float) target.getY();
        double tarZ = target.getZ();

        if (this.random.nextFloat() <= CombatHelper.calcMissRate(this, dist)) {
            tarX += -5F + this.random.nextFloat() * 10F;
            tarY += this.random.nextFloat() * 5F;
            tarZ += -5F + this.random.nextFloat() * 10F;
            com.lulan.shincolle.utility.ParticleHelper.spawnAttackTextParticle(this, 0);
        }

        MissileData data = this.getMissileData(4);
        com.lulan.shincolle.entity.other.EntityAbyssMissile missile =
                new com.lulan.shincolle.entity.other.EntityAbyssMissile(
                        com.lulan.shincolle.init.ModEntities.ABYSS_MISSILE.get(), this.level());
        missile.initMissile(this, data.type, moveType, atk, 0.15F, (float) (this.getY() - 0.8F),
                tarX, tarY + target.getBbHeight() * 0.2F, tarZ, 160, 0F, data.vel0, data.accY1, data.accY2);
        this.level().addFreshEntity(missile);
        return true;
    }

    // ========== Resource Return ==========

    @Override
    protected void returnSummonResource() {
        // only return resources to friendly CV ships
        if (this.host instanceof BasicEntityShipCV ship) {
            // light cost 6, plane gets 9 => net cost -3
            this.numAmmoLight -= 3;
            if (this.numAmmoLight < 0)
                this.numAmmoLight = 0;

            // heavy cost 2, plane gets 3 => net cost -1
            this.numAmmoHeavy -= 1;
            if (this.numAmmoHeavy < 0)
                this.numAmmoHeavy = 0;

            // return ammo to host
            int ammoConsumption = ship.getAmmoConsumption();
            ship.setStateMinor(ID.M.NumAmmoLight,
                    ship.getStateMinor(ID.M.NumAmmoLight) + this.numAmmoLight * ammoConsumption);
            ship.setStateMinor(ID.M.NumAmmoHeavy,
                    ship.getStateMinor(ID.M.NumAmmoHeavy) + this.numAmmoHeavy * ammoConsumption);

            // return airplane slot to host
            if (this.useAmmoLight() && !this.useAmmoHeavy()) {
                ship.setNumAircraftLight(ship.getNumAircraftLight() + 1);
            } else {
                ship.setNumAircraftHeavy(ship.getNumAircraftHeavy() + 1);
            }
        }
    }

    // ========== Init Attributes (called by concrete subclass) ==========

    /**
     * Abstract initAttrs is implemented by concrete airplane classes.
     * This base helper can be called from subclass initAttrs for friendly ships.
     */
    protected void initAttrsFromHost(BasicEntityShip ship, Entity target, int scaleLevel, float launchY) {
        this.host = ship;
        this.setEntityTarget(target);
        this.setScaleLevel(scaleLevel);

        // set spawn position
        this.setPos(ship.getX(), launchY, ship.getZ());

        this.shipAttrs = Attrs.copyAttrs(ship.getAttrs());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.HP,
                ship.getLevel() + ship.getAttrs().getAttrsBuffed(ID.Attrs.HP) * 0.1F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_AL,
                ship.getAttrs().getAttackDamageAir());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_AH,
                ship.getAttrs().getAttackDamageAirHeavy());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_L,
                ship.getAttrs().getAttackDamageAir());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_H,
                ship.getAttrs().getAttackDamageAirHeavy());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.DEF,
                ship.getAttrs().getDefense() * 0.5F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.SPD,
                ship.getAttrs().getAttackSpeed() * 3F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.MOV,
                ship.getAttrs().getMoveSpeed() * 0.2F + 0.3F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.HIT, 16F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.DODGE,
                this.shipAttrs.getAttrsBuffed(ID.Attrs.DODGE) + 0.3F);

        applyInitAttrs();

        // setup navigator and AI
        this.navigation = this.createNavigation(this.level());
        this.moveControl = new ShipMoveControl(this, 60F, 1.5F);
        this.setAIList();
    }

    /**
     * Init attrs from a hostile ship host.
     */
    protected void initAttrsFromHostile(BasicEntityShipHostile hostile, Entity target, int scaleLevel, float launchY) {
        this.host = hostile;
        this.setEntityTarget(target);
        this.setScaleLevel(scaleLevel);

        this.setPos(hostile.getX(), launchY, hostile.getZ());

        this.shipAttrs = Attrs.copyAttrs(hostile.getAttrs());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.HP,
                hostile.getAttrs().getAttrsBuffed(ID.Attrs.HP) * 0.1F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_AL,
                hostile.getAttrs().getAttackDamageAir());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_AH,
                hostile.getAttrs().getAttackDamageAirHeavy());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_L,
                hostile.getAttrs().getAttackDamageAir());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.ATK_H,
                hostile.getAttrs().getAttackDamageAirHeavy());
        this.shipAttrs.setAttrsBuffed(ID.Attrs.DEF,
                hostile.getAttrs().getDefense() * 0.5F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.SPD,
                hostile.getAttrs().getAttackSpeed() * 3F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.MOV,
                hostile.getAttrs().getMoveSpeed() * 0.2F + 0.3F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.HIT, 16F);
        this.shipAttrs.setAttrsBuffed(ID.Attrs.DODGE,
                this.shipAttrs.getAttrsBuffed(ID.Attrs.DODGE) + 0.3F);

        applyInitAttrs();

        this.navigation = this.createNavigation(this.level());
        this.moveControl = new ShipMoveControl(this, 36F, 1.5F);
        this.setAIList();
    }

    /**
     * Apply computed attrs to entity attributes. Called from both init helpers.
     */
    private void applyInitAttrs() {
        Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH))
                .setBaseValue(this.shipAttrs.getAttrsBuffed(ID.Attrs.HP));
        Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED))
                .setBaseValue(this.shipAttrs.getAttrsBuffed(ID.Attrs.MOV));
        Objects.requireNonNull(this.getAttribute(Attributes.FOLLOW_RANGE)).setBaseValue(64D);
        Objects.requireNonNull(this.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(1D);

        if (this.getHealth() < this.getMaxHealth()) {
            this.setHealth(this.getMaxHealth());
        }
    }

    // ========== IShipCannonAttack ==========

    @Override
    public boolean useAmmoLight() {
        return true;
    }

    @Override
    public boolean useAmmoHeavy() {
        return false;
    }

    // ========== IShipAttackBase ==========

    @Override
    public Entity getEntityRevengeTarget() {
        return this.revengeTarget;
    }

    @Override
    public void setEntityRevengeTarget(Entity target) {
        this.revengeTarget = target;
    }

    @Override
    public int getEntityRevengeTime() {
        return this.revengeTime;
    }

    @Override
    public void setEntityRevengeTime() {
        this.revengeTime = this.tickCount;
    }

    @Override
    public int getDamageType() {
        return ID.ShipDmgType.AIRPLANE;
    }

    @Override
    public boolean getAttackType(int par1) {
        return false;
    }

    @Override
    public int getAmmoLight() {
        return this.numAmmoLight;
    }

    @Override
    public void setAmmoLight(int num) {
        this.numAmmoLight = num;
    }

    @Override
    public int getAmmoHeavy() {
        return this.numAmmoHeavy;
    }

    @Override
    public void setAmmoHeavy(int num) {
        this.numAmmoHeavy = num;
    }

    @Override
    public boolean hasAmmoLight() {
        return this.numAmmoLight > 0;
    }

    @Override
    public boolean hasAmmoHeavy() {
        return this.numAmmoHeavy > 0;
    }

    @Override
    public int getLevel() {
        if (this.host instanceof BasicEntityShip ship) {
            return ship.getLevel();
        }
        return 1;
    }

    @Override
    public boolean updateSkillAttack(Entity target) {
        return false;
    }

    @Override
    public HashMap<Integer, Integer> getBuffMap() {
        if (this.host != null) {
            return this.host.getBuffMap();
        }
        return this.buffMap;
    }

    @Override
    public void setBuffMap(HashMap<Integer, Integer> map) {
        this.buffMap = map;
    }

    @Override
    public HashMap<ResourceLocation, ShipAttackEffect> getAttackEffectMap() {
        if (this.host != null) {
            return this.host.getAttackEffectMap();
        }
        return this.attackEffectMap;
    }

    @Override
    public void setAttackEffectMap(HashMap<ResourceLocation, ShipAttackEffect> map) {
        this.attackEffectMap = map;
    }

    @Override
    public MissileData getMissileData(int type) {
        if (this.host != null) {
            return this.host.getMissileData(type);
        }
        return new MissileData();
    }

    @Override
    public void setMissileData(int type, MissileData data) {
        if (this.host != null) {
            this.host.setMissileData(type, data);
        }
    }

    // ========== IShipNavigator ==========

    @Override
    public boolean canFly() {
        return true;
    }

    @Override
    public boolean isJumping() {
        return false;
    }

    @Override
    public float getMoveSpeed() {
        return this.shipAttrs != null ? this.shipAttrs.getMoveSpeed() : 0.5F;
    }

    @Override
    public float getJumpSpeed() {
        return 2F;
    }

    // ========== IShipEmotion ==========

    @Override
    public int getStateEmotion(int id) {
        return 0;
    }

    @Override
    public void setStateEmotion(int id, int value, boolean sync) {
    }

    @Override
    public int getStateTimer(int id) {
        return 0;
    }

    @Override
    public void setStateTimer(int id, int value) {
    }

    @Override
    public int getFaceTick() {
        return 0;
    }

    @Override
    public void setFaceTick(int par1) {
    }

    @Override
    public int getHeadTiltTick() {
        return 0;
    }

    @Override
    public void setHeadTiltTick(int par1) {
    }

    @Override
    public int getAttackTick() {
        return 0;
    }

    @Override
    public void setAttackTick(int par1) {
    }

    @Override
    public int getAttackTick2() {
        return 0;
    }

    @Override
    public void setAttackTick2(int par1) {
    }

    @Override
    public int getDeathTick() {
        return 0;
    }

    @Override
    public void setDeathTick(int par1) {
    }

    @Override
    public float getModelRotate(int par1) {
        return 0;
    }

    @Override
    public void setModelRotate(int par1, float par2) {
    }

    @Override
    public int getTickExisted() {
        return this.tickCount;
    }

    @Override
    public float getSwingTime(float partialTick) {
        return 0;
    }

    @Override
    public boolean getIsRiding() {
        return this.isPassenger();
    }

    @Override
    public boolean getIsSprinting() {
        return this.isSprinting();
    }

    @Override
    public boolean getIsSitting() {
        return false;
    }

    @Override
    public boolean getIsSneaking() {
        return this.isShiftKeyDown();
    }

    @Override
    public boolean getIsLeashed() {
        return this.isLeashed();
    }

    @Override
    public void setEntitySit(boolean sit) {
    }

    @Override
    public int getRidingState() {
        return 0;
    }

    @Override
    public void setRidingState(int state) {
    }

    @Override
    public RandomSource getRand() {
        return this.random;
    }

    @Override
    public double getShipDepth(int type) {
        return 0;
    }

    // ========== IShipFlags ==========

    @Override
    public int getStateMinor(int id) {
        return 0;
    }

    @Override
    public void setStateMinor(int state, int par1) {
    }

    @Override
    public boolean getStateFlag(int flag) {
        // for attack AI check
        return flag != ID.F.OnSightChase;
    }

    @Override
    public void setStateFlag(int id, boolean flag) {
    }

    @Override
    public void setUpdateFlag(int id, boolean value) {
    }

    @Override
    public boolean getUpdateFlag(int id) {
        return false;
    }

    // ========== IShipAttrs ==========

    @Override
    public void setAttrs(Attrs data) {
        this.shipAttrs = data;
    }
}
