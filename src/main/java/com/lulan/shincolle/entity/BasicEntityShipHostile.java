package com.lulan.shincolle.entity;

import com.lulan.shincolle.api.equipment.ShipAttackEffect;
import com.lulan.shincolle.ai.*;
import com.lulan.shincolle.client.visual.ClientVisualDispatch;
import com.lulan.shincolle.ai.diag.TickStallProbe;
import com.lulan.shincolle.ai.observation.MinecraftTargetResolver;
import com.lulan.shincolle.ai.domain.TargetLock;
import com.lulan.shincolle.ai.path.ShipMoveControl;
import com.lulan.shincolle.ai.path.ShipNavigation;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.equip.ShipOnHitEffects;
import com.lulan.shincolle.equip.curios.ShipCuriosIntegration;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.item.HostileEggLifetime;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CAttackAnimationPacket;
import com.lulan.shincolle.network.S2CEntitySyncPacket;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.reference.unitclass.AttrsAdv;
import com.lulan.shincolle.reference.unitclass.MissileData;
import com.lulan.shincolle.utility.*;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.BossEvent;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;

/**
 * Base class for hostile/enemy ship entities (mob variants).
 * Extends Mob (equivalent to EntityMob in 1.10.2).
 */
public abstract class BasicEntityShipHostile extends Mob
        implements Enemy, IShipCannonAttack, IShipFloating, IShipNavigator, IShipCustomTexture, ShipCombatHost, ShipMovementHost {

    // ========== Fields ==========

    private static final int HOSTILE_PLAYER_UID = -100;

    protected LivingEntity aiTarget;
    protected Entity atkTarget;
    protected Entity rvgTarget;
    // AI calculation
    protected double ShipDepth;
    protected double ShipFloatingDepth;
    /**
     * ship attributes
     */
    protected AttrsAdv shipAttrs;
    /** Domain-owned state storage. Minecraft-facing methods delegate to it. */
    private final ShipStateAggregate shipState;
    /**
     * minor states, index by {@link ID.M}
     */
    protected final int[] StateMinor;
    /**
     * timer array, index by {@link ID.T}
     */
    protected final int[] StateTimer;
    /**
     * EntityFlag, index by {@link ID.F}
     */
    protected final boolean[] StateFlag;
    /**
     * ModelPos: posX, posY, posZ, scale
     */
    protected float[] ModelPos;
    /**
     * Update Flag
     */
    protected final boolean[] UpdateFlag;
    /**
     * attack attributes
     */
    protected HashMap<Integer, Integer> BuffMap;
    protected HashMap<ResourceLocation, ShipAttackEffect> AttackEffectMap;
    protected MissileData[] MissileData;
    // model render
    protected float[] rotateAngle;
    protected int textureID;
    protected int ridingState;
    // Transient pose state used by local previews; intentionally not saved or synchronized.
    private boolean sitting;
    // scale level: 0=small mob, 1=large mob, 2=small boss, 3=large boss
    protected int scaleLevel;
    // boss bar
    protected ServerBossEvent bossEvent;
    protected BossEvent.BossBarColor bossBarColor = BossEvent.BossBarColor.RED;
    // smoke particle positions (for client rendering)
    protected float smokeX, smokeY;
    // initialization
    private boolean initAI;
    private final ShipCombatState shipCombatState = new ShipCombatState();
    private final ShipMovementExecutor shipMovementExecutor = new ShipMovementExecutor();
    private int revengeTime;
    @Nullable
    private ShipTargetAuthorityGoal targetAuthorityGoal;
    protected ItemStack dropItem = ItemStack.EMPTY;

    protected BasicEntityShipHostile(EntityType<? extends BasicEntityShipHostile> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.invulnerableTime = 2;

        // init arrays through the shared state ownership boundary
        this.shipState = new ShipStateAggregate();
        this.StateMinor = this.shipState.legacyMinorStorage();
        this.StateTimer = this.shipState.legacyTimerStorage();
        this.StateFlag = this.shipState.legacyFlagStorage();
        this.UpdateFlag = this.shipState.legacyUpdateFlagStorage();
        this.ModelPos = new float[]{0F, 0F, 0F, 50F};
        this.BuffMap = new HashMap<>();
        this.AttackEffectMap = new HashMap<>();
        this.resetMissileData();

        // AI
        this.ShipDepth = 0D;
        this.ShipFloatingDepth = 0D;
        this.setMaxUpStep(1.0F);

        // render
        this.rotateAngle = new float[3];
        this.textureID = 0;
        this.ridingState = 0;
        this.scaleLevel = 0;

        this.initAI = false;
        this.revengeTime = 0;
    }

    public static AttributeSupplier.Builder createHostileShipAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 40.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.3D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D);
    }

    // ========== Fields ==========
    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return ShipNavigation.create(this, level);
    }

    // ========== Static Attribute Builder ==========

    /**
     * init values, called at the end of subclass constructor
     */
    protected void postInit() {
        // [PORT] 1.10.2 -> 1.20.1: restore legacy hostile ship turn-rate cap.
        this.moveControl = new ShipMoveControl(this, 60F, 1.5F);
        this.shipAttrs = new AttrsAdv(this.getShipClass());
        if (!this.level().isClientSide()) {
            this.dropItem = ((ShipSpawnEgg) ModItems.SHIP_SPAWN_EGG.get()).createStack(this.getShipClass());
        }

    }

    /**
     * Return this hostile ship's legacy scale-level-dependent spawn egg drop.
     */
    public ItemStack getDropEgg() {
        if (this.dropItem.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return rollEggDrop(this.random, ConfigHandler.eggDropChance(this.getScaleLevel()))
                ? this.dropItem.copy() : ItemStack.EMPTY;
    }

    /** chance 1.0 以上は乱数を引かずに必ず、0.0 以下は引かずに出さない。 */
    static boolean rollEggDrop(RandomSource random, double chance) {
        if (chance >= 1.0D) {
            return true;
        }
        if (chance <= 0.0D) {
            return false;
        }
        return random.nextDouble() < chance;
    }

    @Override
    protected void dropCustomDeathLoot(DamageSource source, int looting, boolean recentlyHit) {
        super.dropCustomDeathLoot(source, looting, recentlyHit);

        if (!this.getStateFlag(ID.F.CanDrop)) {
            return;
        }

        ItemStack egg = this.getDropEgg();
        if (!egg.isEmpty()) {
            this.setStateFlag(ID.F.CanDrop, false);
            var drop = this.spawnAtLocation(egg);
            if (drop != null) {
                HostileEggLifetime.apply(drop, ConfigHandler.despawnEgg());
            }
        }
    }

    @Override
    public int getExperienceReward() {
        return 10 + this.scaleLevel * 30 + this.random.nextInt(1 + this.scaleLevel * 30);
    }

    @Nullable
    @Override
    public SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty,
                                        MobSpawnType spawnType, @Nullable SpawnGroupData spawnData, @Nullable CompoundTag dataTag) {
        SpawnGroupData result = super.finalizeSpawn(level, difficulty, spawnType, spawnData, dataTag);

        if (!level.isClientSide()) {
            int initScale;
            if (dataTag != null && dataTag.contains("ScaleLevel", Tag.TAG_INT)) {
                initScale = Mth.clamp(dataTag.getInt("ScaleLevel"), 0, 3);
            } else {
                // [PORT] 1.10.2 -> 1.20.1: keep naturally spawned hostile ships larger
                // than regular ships by default.
                initScale = 1 + this.random.nextInt(3);
            }
            this.initAttrs(initScale);
        }

        return result;
    }

    // ========== Init / Abstract Methods ==========

    /**
     * Initialize attributes for a hostile ship entity.
     * Sets scale level, adjusts entity size, and recalculates ship attributes.
     * Called when spawning from a spawn egg.
     *
     * @param scaleLevel 0=small mob, 1=large mob, 2=small boss, 3=large boss
     */
    public void initAttrs(int scaleLevel) {
        setScaleLevel(scaleLevel);
        if (!this.level().isClientSide()) {
            calcShipAttributes(31, false);
        }
        creatBossEvent();
        setHealth(this.getMaxHealth());
    }

    /**
     * Set size based on scale level
     */
    public abstract void setSizeWithScaleLevel();

    // ========== Fire Immunity ==========

    @Override
    public boolean fireImmune() {
        return true;
    }

    // ========== Despawn Control ==========

    @Override
    public boolean removeWhenFarAway(double distanceSq) {
        return canRemoveWhenFarAway(this.scaleLevel, this.tickCount,
                ConfigHandler.despawnBoss());
    }

    /**
     * Minions are removable whenever far away. Bosses are removable only once they have
     * existed longer than {@code despawnBoss} ticks (-1 = never), so a boss left behind
     * eventually frees its slot while a fresh one is never lost.
     */
    public static boolean canRemoveWhenFarAway(int scaleLevel, int ticksExisted, int despawnBoss) {
        if (scaleLevel < 2) {
            return true;
        }
        return despawnBoss > -1 && ticksExisted > despawnBoss;
    }

    /**
     * [PORT] 1.10.2 parity: hostile ships must vanish on Peaceful.
     * <p>
     * The original extends {@code EntityMob}, whose {@code onUpdate} kills the entity
     * outright while the difficulty is Peaceful. This port extends {@link Mob} rather
     * than {@code Monster}, and vanilla only overrides this to {@code true} on
     * {@code Monster} - so registering as {@code MobCategory.MONSTER} was not enough
     * and hostile ships survived Peaceful indefinitely.
     */
    @Override
    protected boolean shouldDespawnInPeaceful() {
        return true;
    }

    // ========== Invulnerability ==========

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return false;
        if (source == damageSources().fellOutOfWorld())
            return false;
        if (StateTimer[ID.T.ImmuneTime] > 0)
            return true;
        return super.isInvulnerableTo(source);
    }

    // ========== Visual Effects ==========

    @Override
    public boolean isOnFire() {
        return this.getStateEmotion(ID.S.HPState) == ID.HPState.HEAVY;
    }

    // ========== Sound Methods ==========

    @Override
    protected float getSoundVolume() {
        return 0.8F;
    }

    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + 1F;
    }

    private void playVoice(@Nullable SoundEvent sound, float volume, float pitch) {
        if (sound == null || this.isSilent()) {
            return;
        }
        this.level().playSound(null, this, sound, this.getSoundSource(), volume, pitch);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        // Hostile ships are normally silent
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.SHIP_HURT.get();
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        this.playVoice(this.getHurtSound(source), this.getSoundVolume(), this.getVoicePitch());
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public void die(DamageSource source) {
        ShipSkillAttackGate.cancel(this);
        boolean wasDead = this.dead;
        super.die(source);
        if (!wasDead && this.dead) {
            this.playVoice(ModSounds.SHIP_DEATH.get(), this.getSoundVolume(), this.getVoicePitch());
        }
    }

    @Override
    protected void tickDeath() {
        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.hostileAmbientDeath(this));
        }
        super.tickDeath();
    }

    // ========== Movement ==========

    @Override
    public void travel(Vec3 travelVec) {
        if (this.isInWater()) {
            // Vanilla water movement is swimmer physics and barely moves a ship,
            // which also left the walk animation with no amplitude to play.
            EntityHelper.moveEntityInFluid(this, this, travelVec);
            this.move(MoverType.SELF, this.getDeltaMovement());
            // travel() is where vanilla advances the walk animation; the water
            // branch skips super.travel(), so it has to be done here or the
            // ship glides along with its legs frozen.
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVec);
        }
    }

    // ========== AI Setup ==========

    protected void setAIList() {
        // floating (highest priority, no mutex)
        this.goalSelector.addGoal(0, new ShipFloatingGoal(this));
        // NEW: fires with every weapon on one timer
        this.goalSelector.addGoal(10, new ShipFireControlGoal(this));
        if (ShipSkillAttackGate.supported(this)) this.goalSelector.addGoal(0, new ShipSpecialAttackGoal(this));
        // [PORT] 1.10.2 -> 1.20.1: restore legacy hostile mobility goals
        this.goalSelector.addGoal(21, new ShipOpenDoorGoal(this, true));
        this.goalSelector.addGoal(23, new ShipHostileWanderGoal(this, 12, 1, 0.8D));
        // Every 1.10.2 hostile Mob subclass (battleship, cruiser, destroyer,
        // submarine) picks EntityAIShipRangeAttack for its own attack goal; none
        // ever added EntityAIShipAttackOnCollide, so it never runs here either.
        // Carrier hostiles override usesCannonAttack() below to swap this out for
        // ShipCarrierAttackGoal instead, matching the original per-class choice.
        if (this.usesCannonAttack()) {
            this.goalSelector.addGoal(11, new ShipRangeAttackGoal(this));
        }
        // watch + look idle
        this.goalSelector.addGoal(25,
                new ShipWatchClosestGoal(this, Player.class, 8.0F, 0.1F));
        this.goalSelector.addGoal(26, new RandomLookAroundGoal(this));
    }

    /**
     * Whether this hostile attacks with its cannons (ShipRangeAttackGoal) rather
     * than a different attack goal it adds itself, such as carrier hostiles
     * adding ShipCarrierAttackGoal for aircraft attacks.
     */
    protected boolean usesCannonAttack() {
        return true;
    }

    public void setAITargetList() {
        this.targetAuthorityGoal = new ShipTargetAuthorityGoal(this);
        this.targetSelector.addGoal(1, this.targetAuthorityGoal);
    }

    protected void clearAITasks() {
        GoalSelectorHelper.stopAndClear(this.goalSelector);
        ShipSkillAttackGate.cancel(this);
        this.shipCombatState.clearWeapons();
    }

    @Override
    public ShipCombatState shipCombatState() {
        return this.shipCombatState;
    }

    @Override
    public ShipMovementExecutor shipMovementExecutor() {
        return this.shipMovementExecutor;
    }

    protected void clearAITargetTasks() {
        GoalSelectorHelper.stopAndClear(this.targetSelector);
        this.setTarget(null);
        this.setEntityTarget(null);
        this.targetAuthorityGoal = null;
    }

    // ========== NBT Save/Load ==========

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);
        nbt.putInt("ScaleLevel", this.scaleLevel);
        nbt.putIntArray("StateMinor", this.shipState.copyMinor());
        nbt.putIntArray("StateEmotion", this.shipState.copyEmotion());
        // Save StateFlag as byte array (boolean[] -> byte[])
        boolean[] stateFlags = this.shipState.copyFlags();
        byte[] flagBytes = new byte[stateFlags.length];
        for (int i = 0; i < stateFlags.length; i++)
            flagBytes[i] = (byte) (stateFlags[i] ? 1 : 0);
        nbt.putByteArray("StateFlag", flagBytes);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        super.readAdditionalSaveData(nbt);
        if (nbt.contains("ScaleLevel")) {
            this.scaleLevel = Mth.clamp(nbt.getInt("ScaleLevel"), 0, 3);
            this.setMaxUpStep(1.0F + this.scaleLevel);
            setSizeWithScaleLevel();
        }
        if (nbt.contains("StateMinor")) {
            this.shipState.loadMinor(nbt.getIntArray("StateMinor"));
        }
        if (nbt.contains("StateEmotion")) {
            this.shipState.loadEmotion(nbt.getIntArray("StateEmotion"));
        }
        // Load StateFlag from byte array (byte[] -> boolean[])
        if (nbt.contains("StateFlag")) {
            this.shipState.loadFlags(nbt.getByteArray("StateFlag"));
        }

        // recalc attributes
        ShipSkillAttackGate.loaded(this);
        calcShipAttributes(31, false);
        // ServerBossEvent is runtime-only and is not restored by vanilla NBT.
        // Recreate it after scale/health have been loaded so chunk reloads and
        // server restarts do not permanently lose a boss's health bar.
        creatBossEvent();
    }

    // ========== Boss Bar ==========

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncScale(this, this.getScaleLevel()), player);
        if (this.bossEvent != null) {
            this.bossEvent.addPlayer(player);
        }
    }

    public void creatBossEvent() {
        if (this.level().isClientSide()) {
            return;
        }

        if (this.scaleLevel >= 2) {
            if (this.bossEvent == null) {
                this.bossEvent = new ServerBossEvent(
                        this.getDisplayName(), bossBarColor, BossEvent.BossBarOverlay.PROGRESS);
            } else {
                this.bossEvent.setName(this.getDisplayName());
                this.bossEvent.setColor(this.bossBarColor);
                this.bossEvent.setOverlay(BossEvent.BossBarOverlay.PROGRESS);
            }
            float maxHealth = this.getMaxHealth();
            this.bossEvent.setProgress(maxHealth > 0F
                    ? Mth.clamp(this.getHealth() / maxHealth, 0F, 1F)
                    : 0F);
        } else if (this.bossEvent != null) {
            this.bossEvent.removeAllPlayers();
            this.bossEvent = null;
        }
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        if (this.bossEvent != null) {
            this.bossEvent.removePlayer(player);
        }
    }

    // ========== Tick / aiStep ==========

    @Override
    public void tick() {
        boolean probing = TickStallProbe.isEnabled() && !this.level().isClientSide();
        long probeStart = probing ? TickStallProbe.entityTickBegin() : 0L;
        try {
            this.tickMeasured();
        } finally {
            if (probing) {
                TickStallProbe.entityTickEnd(this, probeStart);
            }
        }
    }

    private void tickMeasured() {
        // Mob.tick() runs the AI step for us. Calling super.aiStep() again from
        // here ran every goal, the look control and the walk animation twice per
        // tick, which showed up as shaking heads and double-speed run cycles.
        if (!this.level().isClientSide()) {
            this.setNoAi(BasicEntityShip.stopAI);
            ShipSkillAttackGate.observe(this);
        }
        super.tick();
        if (!this.level().isClientSide()) {
            ShipMovementExecutor.continueDetour(this);
        }
        if (!this.level().isClientSide() && (this.tickCount & 15) == 0) {
            this.refreshBuffMap();
            if (this.isAlive()) {
                this.calcShipAttributes(8, false);
                if ((this.tickCount & 31) == 0) {
                    BuffHelper.applyBuffOnTicks(this);
                }
            }
        }

        // Boss bar display must remain live even when ship AI is globally paused.
        if (!this.level().isClientSide() && this.bossEvent != null) {
            float maxHealth = this.getMaxHealth();
            this.bossEvent.setProgress(maxHealth > 0F
                    ? Mth.clamp(this.getHealth() / maxHealth, 0F, 1F)
                    : 0F);
        }
        if (BasicEntityShip.stopAI) {
            return;
        }
        if (!this.level().isClientSide() && this.isAlive()) {
            updateSearchlight();
        }
        updateSwingTime();
        this.shipState.emotion().tickReactionCooldown();
        if (this.tickCount == 5) {
            this.initAI = false;
        }

        // server side
        if (!level().isClientSide()) {
            EntityHelper.updateShipNavigator(this);
            TargetHelper.updateTarget(this);

            // [PORT] 1.10.2 -> 1.20.1: keep legacy bridge from vanilla target AI.
            // Some hostile targeting paths only update Mob#getTarget; mirror it to
            // custom entityTarget so ship attack goals can engage.
            if (this.targetAuthorityGoal == null && this.getTarget() != null) {
                this.setEntityTarget(this.getTarget());
            }

            // timer ticking
            updateServerTimer();

            // check every 8 ticks
            if ((tickCount & 7) == 0) {
                // reset AI once
                if (!this.initAI && tickCount > 10) {
                    clearAITasks();
                    clearAITargetTasks();
                    setAIList();
                    setAITargetList();
                    this.initAI = true;
                }

                // check every 64 ticks
                if ((tickCount & 63) == 0) {
                    updateEmotionState();

                    // check every 128 ticks
                    if ((tickCount & 127) == 0) {
                        this.calcShipAttributes(31, false);

                        // check every 256 ticks
                        if ((tickCount & 255) == 0) {
                            if (this.isAlive()) {
                                // HP regen
                                if (this.getHealth() < this.getMaxHealth()) {
                                    this.heal(this.getMaxHealth() * 0.04F + 1F);
                                }
                            }
                        }
                    }
                }
            }

        }
        // client side
        else {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.hostileAmbientTick(this));
            ShipSkillAttackGate.clientTick(this);
            if (StateTimer[ID.T.AttackTime] > 0) {
                StateTimer[ID.T.AttackTime]--;
            }
        }

        // both sides: prevent suffocation underwater
        if ((this.tickCount & 127) == 0) {
            this.setAirSupply(300);
        }
    }

    protected void updateServerTimer() {
        if (StateTimer[ID.T.ImmuneTime] > 0)
            StateTimer[ID.T.ImmuneTime]--;
        if (StateTimer[ID.T.SoundTime] > 0)
            StateTimer[ID.T.SoundTime]--;
    }

    // ========== Attribute Calculation ==========

    public void calcShipAttributes(int flag, boolean sync) {
        if (this.shipAttrs == null)
            this.shipAttrs = new AttrsAdv(this.getShipClass());

        if (!this.level().isClientSide()) {
            // recalc raw attrs from level-based stat tables
            if ((flag & 1) == 1) {
                this.updateRawAttributes();
                this.calcShipAttributesAddRaw();
            }
            if ((flag & 2) == 2) {
                this.calcShipAttributesAddEquip();
            }
            if ((flag & 8) == 8) {
                BuffHelper.updateBuffPotion(this);
            }
            BuffHelper.applyBuffOnAttrs(this);
            this.calcShipAttributesAdd();
        }

        // set MC entity attributes
        if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
            Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(
                    this.shipAttrs.getAttrsBuffed(ID.Attrs.HP));
        }
        if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            float rawMov = this.shipAttrs.getAttrsRaw(ID.Attrs.MOV);
            float buffedMov = this.shipAttrs.getAttrsBuffed(ID.Attrs.MOV);
            float finalMov = Math.max(buffedMov, rawMov * BasicEntityShip.MIN_MOV_RATIO);
            Objects.requireNonNull(this.getAttribute(Attributes.MOVEMENT_SPEED)).setBaseValue(
                    finalMov);
        }
        if (this.getAttribute(Attributes.FOLLOW_RANGE) != null) {
            Objects.requireNonNull(this.getAttribute(Attributes.FOLLOW_RANGE)).setBaseValue(64);
        }
        if (this.getAttribute(Attributes.KNOCKBACK_RESISTANCE) != null) {
            Objects.requireNonNull(this.getAttribute(Attributes.KNOCKBACK_RESISTANCE)).setBaseValue(
                    this.shipAttrs.getAttrsBuffed(ID.Attrs.KB));
        }
    }

    public void calcShipAttributesAdd() {
    }

    protected void updateRawAttributes() {
        BuffHelper.updateAttrsRawHostile(this.shipAttrs, this.getScaleLevel(), this.getShipClass());
    }

    public void calcShipAttributesAddRaw() {
    }

    public void calcShipAttributesAddEquip() {
        if (this.shipAttrs == null) {
            return;
        }

        // Curios contributions are reapplied on every equipment recalculation.
        // Reset all equipment-owned state first, matching BasicEntityShip, so
        // a periodic recalculation cannot accumulate values or retain effects
        // from a removed Curio.
        this.shipAttrs.resetAttrsEquip();
        this.AttackEffectMap = new HashMap<>();
        this.resetMissileData();
        this.calcShipAttributesAddEffect();

        // fold in equipment worn in the Curios-backed slot, if Curios is present
        if (ModList.get().isLoaded("curios")) {
            ShipCuriosIntegration.applyEquipStats(this, this);
        }
    }

    /** Rebuild intrinsic attack effects before equipment contributions are applied. */
    public void calcShipAttributesAddEffect() {
    }

    // ========== Combat Methods ==========

    @Override
    public boolean doHurtTarget(Entity target) {
        float atk = getAttackBaseDamage(0, target);
        setCombatTick(this.tickCount);
        triggerAttackAnimation();
        boolean isTargetHurt = target.hurt(this.damageSources().mobAttack(this), atk);
        if (isTargetHurt) {
            applyEmotesReaction(3);
            ShipSkillAttackGate.ordinaryHit(this, target, 0);
            applyParticleAtTarget(0, target);
        }
        return isTargetHurt;
    }

    @Override
    public boolean attackEntityWithAmmo(Entity target) {
        ProfilerFiller profiler = DebugProfiler.push(this.level(), "shincolle.hostile.attack.light");
        try {
            setCombatTick(this.tickCount);
            if (com.lulan.shincolle.ai.ShipClassAttackGate.lightMissile(this, target)) {
                applyEmotesReaction(3);
                return true;
            }
            float atk = getAttackBaseDamage(1, target);

            // calc distance for miss rate
            float dist = (float) Math.sqrt(this.distanceToSqr(target));

            // apply combat rate (miss/crit/dhit/thit)
            atk = CombatHelper.applyCombatRateToDamage(this, target, true, dist, atk);
            atk = CombatHelper.applyDamageReduceOnPlayer(target, atk);

            // hostile light attack uses direct damage (not missiles)
            applySoundAtAttacker(1, target);
            // [PORT] 1.10.2 -> 1.20.1: friendly ships also fire a muzzle particle
            // here (BasicEntityShip#attackEntityWithAmmo); hostiles were missing it,
            // so a light attack landed with a sound but no visible shot.
            applyParticleAtAttacker(1, target, target);

            // if missed
            if (atk <= 0F) {
                DebugProfiler.count(profiler, "shincolle.hostile.attack.light.missed_or_zero");
                return true;
            }

            // check friendly fire
            if (CombatHelper.isFriendlyFire(this, target)) {
                atk = 0F;
                DebugProfiler.count(profiler, "shincolle.hostile.attack.light.friendly_fire_blocked");
            }

            if (atk <= 0F)
                return true;

            boolean isTargetHurt = target.hurt(this.damageSources().mobProjectile(this, this), atk);
            if (isTargetHurt) {
                DebugProfiler.count(profiler, "shincolle.hostile.attack.light.hit_success");
                ShipSkillAttackGate.ordinaryHit(this, target, 1);
                applyParticleAtTarget(1, target);
                applyEmotesReaction(3);

                ShipOnHitEffects.dispatch(this, target, atk);
            } else {
                DebugProfiler.count(profiler, "shincolle.hostile.attack.light.hit_fail");
            }
            return isTargetHurt;
        } finally {
            DebugProfiler.pop(profiler);
        }
    }

    @Override
    public boolean attackEntityWithHeavyAmmo(Entity target) {
        if (ShipSkillAttackGate.supported(this)) {
            setCombatTick(this.tickCount);
            boolean attacked = ShipSkillAttackGate.heavy(this, target);
            if (attacked) applyEmotesReaction(3);
            return attacked;
        }
        setCombatTick(this.tickCount);
        float atk = getAttackBaseDamage(2, target);
        float kbValue = 0.15F;

        // launch position
        float launchPos = (float) this.getY() + this.getBbHeight() * 0.5F;

        // play attack sound
        applySoundAtAttacker(2, target);
        // [PORT] 1.10.2 -> 1.20.1: matches BasicEntityShip#attackEntityWithHeavyAmmo,
        // which fires this alongside the missile entity.
        applyParticleAtAttacker(2, target, target);

        // target position: x and z are doubles, the height stays a float
        double tarX = target.getX();
        float tarY = (float) target.getY() + target.getBbHeight() * 0.1F;
        double tarZ = target.getZ();

        // heavy shots can miss their aim point (see BasicEntityShip#attackEntityWithHeavyAmmo)
        float dist = (float) Math.sqrt(this.distanceToSqr(target));
        if (this.random.nextFloat() <= CombatHelper.calcMissRate(this, dist)) {
            double[] aim = CombatHelper.calcMissAimPoint(tarX, tarY, tarZ, this.getX(), this.getZ(),
                    target.getBbWidth(), this.random.nextFloat(), this.random.nextFloat(), this.random.nextFloat());
            tarX = aim[0];
            tarY = (float) aim[1];
            tarZ = aim[2];
            ParticleHelper.spawnAttackTextParticle(this, 0); // miss indicator
        }

        // spawn missile
        MissileData md = this.getMissileData(2);
        int moveType = CombatHelper.calcMissileMoveType(this, target.getY(), 2);
        if (moveType == 0) {
            launchPos = (float) this.getY() + this.getBbHeight() * 0.3F;
        }
        EntityAbyssMissile missile = new EntityAbyssMissile(
                ModEntities.ABYSS_MISSILE.get(), this.level());
        missile.initMissile(this, md.type, moveType,
                atk, kbValue, launchPos, tarX, tarY, tarZ,
                160, 0.25F, md.vel0, md.accY1, md.accY2);
        this.level().addFreshEntity(missile);

        applyEmotesReaction(3);

        return true;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide())
            return false;

        if (source.is(DamageTypes.GENERIC_KILL))
            return super.hurt(source, amount);

        // damage disabled
        if (source == this.damageSources().inWall() || source == this.damageSources().starve()
                || source == this.damageSources().cactus() || source == this.damageSources().fall()) {
            return false;
        }
        if (source == this.damageSources().fellOutOfWorld()) {
            this.teleportTo(this.getX(), 4D, this.getZ());
            return false;
        }
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        Entity attacker = source.getEntity();
        if (attacker != null) {
            if (attacker == this)
                return false;
            float distSq = (float) this.distanceToSqr(attacker);
            if (CombatHelper.canDodge(this, distSq))
                return false;
        }

        // apply defense
        float reducedAtk = amount;
        reducedAtk = CombatHelper.applyDamageReduceByDEF(reducedAtk, this);

        // ship vs ship damage scaling
        if (source.getEntity() != null) {
            reducedAtk = CombatHelper.applyShipVsShipDamage(reducedAtk, source.getEntity(), this);
        }

        if (reducedAtk < 1F && reducedAtk > 0F)
            reducedAtk = 1F;
        else if (reducedAtk <= 0F)
            reducedAtk = 0F;

        if (source.getEntity() != null) {
            this.setEntityRevengeTarget(source.getEntity());
            this.setEntityRevengeTime();
        }

        setCombatTick(this.tickCount);
        this.setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, false);

        return super.hurt(source, reducedAtk);
    }

    public float getAttackBaseDamage(int type, Entity target) {
        if (this.shipAttrs == null)
            return 1F;
        java.util.Optional<Float> skillDamage = ShipSkillAttackGate.baseDamage(this, type);
        if (skillDamage.isPresent()) return skillDamage.get();

        java.util.Optional<Float> classDamage = com.lulan.shincolle.ai.ShipClassAttackGate.baseDamage(this, type);
        if (classDamage.isPresent()) return classDamage.get();

        return switch (type) {
            case 1 -> // light cannon: apply AA/ASM bonus
                    CombatHelper.modDamageByAdditionAttrs(this, target, this.shipAttrs.getAttackDamage(), 0);
            case 2 -> this.shipAttrs.getAttackDamageHeavy();
            case 3 -> this.shipAttrs.getAttackDamageAir();
            case 4 -> this.shipAttrs.getAttackDamageAirHeavy();
            default -> this.shipAttrs.getAttackDamage() * 0.125F;
        };
    }

    public boolean decrAmmoNum(int type, int amount) {
        int ammoType = (type == 1) ? ID.M.NumAmmoHeavy : ID.M.NumAmmoLight;
        if (StateMinor[ammoType] >= amount) {
            StateMinor[ammoType] -= amount;
            return true;
        }
        return false;
    }

    public void decrGrudgeNum(int amount) {
        if (amount > 0) {
            StateMinor[ID.M.NumGrudge] -= amount;
            if (StateMinor[ID.M.NumGrudge] < 0)
                StateMinor[ID.M.NumGrudge] = 0;
        }
    }

    public void decrMorale(int type) {
    }

    @Override
    public boolean updateSkillAttack(Entity target) {
        return false;
    }

    // ========== Emotion / Reaction ==========

    protected void updateEmotionState() {
        float hpRatio = this.getHealth() / this.getMaxHealth();
        if (hpRatio > 0.75F) {
            this.setStateEmotion(ID.S.HPState, ID.HPState.NORMAL, false);
        } else if (hpRatio > 0.5F) {
            this.setStateEmotion(ID.S.HPState, ID.HPState.MINOR, false);
        } else if (hpRatio > 0.25F) {
            this.setStateEmotion(ID.S.HPState, ID.HPState.MODERATE, false);
        } else {
            this.setStateEmotion(ID.S.HPState, ID.HPState.HEAVY, false);
        }

        this.shipState.emotion().updatePeriodic(ShipEmotionDecision.Policy.HOSTILE,
                getStateFlag(ID.F.NoFuel), hpRatio, this.random::nextInt);

        if (!this.level().isClientSide()) {
            this.sendSyncPacket(0);
        }
    }

    public void applyEmotesReaction(int type) {
        ShipEmotionDecision.Reaction reaction = this.shipState.emotion().tryReaction(
                ShipEmotionDecision.Policy.HOSTILE, type, this.random::nextInt);
        switch (reaction) {
            case DAMAGED -> this.reactionDamaged();
            case ATTACK -> this.reactionAttack();
            case IDLE -> this.reactionIdle();
            case SHOCK -> this.reactionShock();
            case NONE -> {
                // No reaction was selected by the pure trigger decision.
            }
            case NORMAL, STRANGER, COMMAND -> {
                // These reactions are not selected by the hostile policy.
            }
        }
    }

    public void applyParticleEmotion(int type) {
        float h = this.getBbHeight() * 0.6F;

        if (!this.level().isClientSide()) {
            S2CSpawnParticlePacket packet = new S2CSpawnParticlePacket(
                    (byte) 36, this.getId(),
                    new byte[]{(byte) (((int) (h * 100)) >> 8), (byte) ((int) (h * 100) & 0xFF), 0, (byte) type});
            ModNetworking.sendToAllTracking(packet, this);
        } else {
            ParticleHelper.spawnEmotionParticle(this, h, 0, type);
        }
    }

    protected void reactionShock() {
        switch (this.random.nextInt(6)) {
            case 1 -> applyParticleEmotion(0); // drop
            case 2 -> applyParticleEmotion(8); // cry
            case 3 -> applyParticleEmotion(4); // !
            default -> applyParticleEmotion(12); // omg
        }
    }

    protected void reactionAttack() {
        switch (this.random.nextInt(15)) {
            case 1 -> applyParticleEmotion(33); // :p
            case 2 -> applyParticleEmotion(17); // gg
            case 3 -> applyParticleEmotion(7); // note
            case 4 -> applyParticleEmotion(9); // hungry
            case 5 -> applyParticleEmotion(1); // love
            case 7 -> applyParticleEmotion(16); // haha
            case 8 -> applyParticleEmotion(14); // +_+
            case 10 -> applyParticleEmotion(18); // sigh
            default -> applyParticleEmotion(4); // !
        }
    }

    protected void reactionDamaged() {
        switch (this.random.nextInt(15)) {
            case 1 -> applyParticleEmotion(4); // !
            case 2 -> applyParticleEmotion(5); // ...
            case 3 -> applyParticleEmotion(2); // panic
            case 4 -> applyParticleEmotion(3); // ?
            case 5 -> applyParticleEmotion(8); // cry
            case 7 -> applyParticleEmotion(10); // dizzy
            case 8 -> applyParticleEmotion(0); // sweat
            default -> applyParticleEmotion(6); // angry
        }
    }

    protected void reactionIdle() {
        switch (this.random.nextInt(15)) {
            case 3 -> applyParticleEmotion(7); // note
            case 6 -> applyParticleEmotion(3); // ?
            case 7 -> applyParticleEmotion(16); // haha
            case 9 -> applyParticleEmotion(29); // blink
            case 10 -> applyParticleEmotion(18); // sigh
            default -> applyParticleEmotion(11); // find
        }
    }

    public void applySoundAtAttacker(int type, Entity target) {
        if (ShipSkillAttackGate.ordinarySound(this, type)) return;
    }

    /** Sends the visuals for an attack whose combat execution is already complete. */
    public void applyParticleAtAttacker(int type, Entity target, Entity target2) {
        if (ShipSkillAttackGate.ordinaryVisual(this, type)) return;
        if (target != null && !this.level().isClientSide()) {
            triggerAttackAnimation();
            com.lulan.shincolle.utility.ShipAttackParticleSender.muzzle(this, target, type);
        }
    }

    /** Sends hit effects only after damage was accepted; skills own their dedicated visuals. */
    public void applyParticleAtTarget(int type, Entity target) {
        if (!ShipSkillAttackGate.supported(this)) {
            com.lulan.shincolle.utility.ShipAttackParticleSender.hit(this, target, type);
        }
    }

    /** Notifies tracking clients that this entity started a standard attack. */
    protected final void triggerAttackAnimation() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    new S2CAttackAnimationPacket(
                            this.getId(), S2CAttackAnimationPacket.STANDARD_DURATION_TICKS),
                    this);
        }
    }

    public SoundEvent getCustomSound(int type, BasicEntityShipHostile ship) {
        return SoundEvents.GENERIC_HURT;
    }

    // ========== Missile Data ==========

    public void resetMissileData() {
        this.MissileData = new MissileData[5];
        for (int i = 0; i < 5; i++) {
            this.MissileData[i] = new MissileData();
        }
    }

    // ========== Network Sync ==========

    /**
     * Send sync packet to tracking clients.
     * type: 0=emotion, 1=motion, 2=rotation, 3=posrot
     */
    public void sendSyncPacket(int type) {
        if (!this.level().isClientSide()) {
            switch (type) {
                case 0:
                    ModNetworking.sendToAllTracking(
                            S2CEntitySyncPacket.syncEmotion(this), this);
                    break;
                case 1:
                    ModNetworking.sendToAllTracking(
                            S2CEntitySyncPacket.syncMotion(this), this);
                    break;
                case 2:
                    ModNetworking.sendToAllTracking(
                            S2CEntitySyncPacket.syncRotation(this), this);
                    break;
                case 3:
                    ModNetworking.sendToAllTracking(
                            S2CEntitySyncPacket.syncPosRot(this), this);
                    break;
            }
        }
    }

    // ========== IShipNavigator Implementation ==========

    // No getNavigation() override here on purpose. Mob.serverAiStep() ticks the
    // navigation *field* directly, so returning a second, separately created
    // navigation left the goals building paths on an object nothing ever ticked:
    // the path existed but was never followed. createNavigation() below already
    // gives the Mob constructor the ship navigation.

    @Override
    public ShipMoveControl getShipMoveControl() {
        return (ShipMoveControl) this.moveControl;
    }

    @Override
    public boolean canFly() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return !ShipSkillAttackGate.running(this) && super.isPushable();
    }

    @Override
    public boolean isJumping() {
        return this.jumping;
    }

    @Override
    public float getMoveSpeed() {
        if (this.shipAttrs == null)
            return 0.3F;
        return this.shipAttrs.getMoveSpeed(false);
    }

    @Override
    public float getJumpSpeed() {
        return 1F;
    }

    // ========== IShipFlags Implementation ==========

    public int getStateMinor(int id) {
        return this.shipState.getMinor(id);
    }

    public void setStateMinor(int id, int par1) {
        this.shipState.setMinor(id, par1);
    }

    public boolean getStateFlag(int flag) {
        if (flag == ID.F.NoFuel && (this.isDeadOrDying() || this.deathTime > 0))
            return true;
        return this.shipState.getFlag(flag);
    }

    public void setStateFlag(int id, boolean par1) {
        this.shipState.setFlag(id, par1);
    }

    public void setUpdateFlag(int id, boolean par1) {
        this.shipState.setUpdateFlag(id, par1);
    }

    public boolean getUpdateFlag(int id) {
        return this.shipState.getUpdateFlag(id);
    }

    // ========== IShipEmotion Implementation ==========

    public int getStateEmotion(int id) {
        return this.shipState.getEmotion(id);
    }

    public void setStateEmotion(int id, int value, boolean sync) {
        this.shipState.setEmotion(id, value);
        if (sync && !this.level().isClientSide()) {
            this.sendSyncPacket(0);
        }
    }

    public int getStateTimer(int id) {
        return this.shipState.getTimer(id);
    }

    public void setStateTimer(int id, int value) {
        this.shipState.setTimer(id, value);
    }

    public int getFaceTick() {
        return this.StateTimer[ID.T.FaceTime];
    }

    public void setFaceTick(int par1) {
        this.StateTimer[ID.T.FaceTime] = par1;
    }

    public int getHeadTiltTick() {
        return this.StateTimer[ID.T.HeadTilt];
    }

    public void setHeadTiltTick(int par1) {
        this.StateTimer[ID.T.HeadTilt] = par1;
    }

    public int getAttackTick() {
        return this.StateTimer[ID.T.AttackTime];
    }

    public void setAttackTick(int par1) {
        this.StateTimer[ID.T.AttackTime] = par1;
    }

    public int getAttackTick2() {
        return this.StateTimer[ID.T.AttackTime2];
    }

    public void setAttackTick2(int par1) {
        this.StateTimer[ID.T.AttackTime2] = par1;
    }

    public int getDeathTick() {
        return this.deathTime;
    }

    public void setDeathTick(int par1) {
        this.deathTime = par1;
    }

    public float getModelRotate(int par1) {
        if (par1 >= 0 && par1 < rotateAngle.length)
            return rotateAngle[par1];
        return rotateAngle[0];
    }

    public void setModelRotate(int par1, float par2) {
        if (par1 >= 0 && par1 < rotateAngle.length)
            rotateAngle[par1] = par2;
    }

    public int getTickExisted() {
        return this.tickCount;
    }

    public float getSwingTime(float partialTick) {
        return this.getAttackAnim(partialTick);
    }

    public boolean getIsRiding() {
        return this.isPassenger();
    }

    public boolean getIsSprinting() {
        return this.isSprinting() || this.walkAnimation.speed() > 0.9F;
    }

    public boolean getIsSitting() {
        return this.sitting;
    }

    public boolean getIsSneaking() {
        return this.isShiftKeyDown();
    }

    public boolean getIsLeashed() {
        return false;
    }

    public void setEntitySit(boolean sit) {
        this.sitting = sit;
    }

    public int getRidingState() {
        return this.ridingState;
    }

    public void setRidingState(int state) {
        this.ridingState = state;
    }

    public int getScaleLevel() {
        return this.scaleLevel;
    }

    public void setScaleLevel(int par1) {
        this.scaleLevel = Mth.clamp(par1, 0, 3);
        this.setMaxUpStep(1.0F + this.scaleLevel);
        setSizeWithScaleLevel();

        if (!this.level().isClientSide()) {
            creatBossEvent();
            ModNetworking.sendToAllTrackingAndSelf(S2CEntitySyncPacket.syncScale(this, this.scaleLevel), this);
        }
    }

    public RandomSource getRand() {
        return this.random;
    }

    public double getShipDepth(int type) {
        return this.ShipDepth;
    }

    // ========== IShipOwner Implementation ==========

    public int getPlayerUID() {
        return HOSTILE_PLAYER_UID;
    }

    public void setPlayerUID(int par1) {
    }

    public Entity getHostEntity() {
        return this;
    }

    // ========== IShipAttrs Implementation ==========

    public Attrs getAttrs() {
        return this.shipAttrs;
    }

    public void setAttrs(Attrs data) {
        if (data instanceof AttrsAdv) {
            this.shipAttrs = (AttrsAdv) data;
        }
    }

    // ========== IShipAttackBase Implementation ==========

    public Entity getEntityTarget() {
        if (!this.level().isClientSide() && this.targetAuthorityGoal != null
                && this.level() instanceof ServerLevel serverLevel) {
            return this.targetAuthorityGoal.currentLock()
                    .flatMap(lock -> new MinecraftTargetResolver(serverLevel).resolve(lock.target()))
                    .orElse(null);
        }
        return this.getTarget();
    }

    public boolean hasTargetAuthority() {
        return this.targetAuthorityGoal != null;
    }

    public Optional<TargetLock> currentTargetLock() {
        return this.targetAuthorityGoal == null ? Optional.empty() : this.targetAuthorityGoal.currentLock();
    }

    public void setEntityTarget(Entity target) {
        if (this.targetAuthorityGoal != null) {
            if (target == null) {
                this.targetAuthorityGoal.clearLock();
                this.setTarget(null);
            } else {
                LogHelper.diag("DIAG: target authority ignored external target ship="
                        + this + " target=" + target);
            }
            return;
        }
        this.setTarget(target instanceof LivingEntity living ? living : null);
    }

    public void projectTargetLock(Entity target) {
        this.setTarget(target instanceof LivingEntity living ? living : null);
    }

    public Entity getEntityRevengeTarget() {
        return this.rvgTarget;
    }

    public void setEntityRevengeTarget(Entity target) {
        this.rvgTarget = target;
    }

    public int getEntityRevengeTime() {
        return this.revengeTime;
    }

    public void setEntityRevengeTime() {
        this.revengeTime = this.tickCount;
    }

    public int getDamageType() {
        return getStateMinor(ID.M.DamageType);
    }

    public boolean getAttackType(int par1) {
        return this.getStateFlag(par1);
    }

    public int getAmmoLight() {
        return this.StateMinor[ID.M.NumAmmoLight];
    }

    public void setAmmoLight(int num) {
        this.StateMinor[ID.M.NumAmmoLight] = num;
    }

    public int getAmmoHeavy() {
        return this.StateMinor[ID.M.NumAmmoHeavy];
    }

    public void setAmmoHeavy(int num) {
        this.StateMinor[ID.M.NumAmmoHeavy] = num;
    }

    public boolean hasAmmoLight() {
        return true;
    }

    public boolean hasAmmoHeavy() {
        return true;
    }

    public boolean useAmmoLight() {
        return true;
    }

    public boolean useAmmoHeavy() {
        return true;
    }

    public int getLevel() {
        return StateMinor[ID.M.ShipLevel];
    }

    public HashMap<Integer, Integer> getBuffMap() {
        if (!this.level().isClientSide()) {
            this.refreshBuffMap();
        }
        return this.BuffMap;
    }

    /** Replace the server map with the current effects; a dead or removed ship has none. */
    private void refreshBuffMap() {
        HashMap<Integer, Integer> current = this.isAlive()
                ? BuffHelper.snapshotLegacyBuffMap(this) : new HashMap<>();
        if (!current.equals(this.BuffMap)) {
            this.BuffMap = current;
        }
    }

    public void setBuffMap(HashMap<Integer, Integer> map) {
        this.BuffMap = map;
    }

    public HashMap<ResourceLocation, ShipAttackEffect> getAttackEffectMap() {
        return this.AttackEffectMap;
    }

    public void setAttackEffectMap(HashMap<ResourceLocation, ShipAttackEffect> map) {
        this.AttackEffectMap = map;
    }

    public MissileData getMissileData(int type) {
        if (type >= 0 && type < this.MissileData.length) {
            return this.MissileData[type];
        }
        return new MissileData();
    }

    public void setMissileData(int type, MissileData data) {
        if (type >= 0 && type < this.MissileData.length) {
            this.MissileData[type] = data;
        }
    }

    // ========== IShipFloating Implementation ==========

    @Override
    public double getShipDepth() {
        return this.ShipDepth;
    }

    @Override
    public void setShipDepth(double par1) {
        this.ShipDepth = par1;
    }

    @Override
    public double getShipFloatingDepth() {
        return this.ShipFloatingDepth;
    }

    @Override
    public void setShipFloatingDepth(double par1) {
        this.ShipFloatingDepth = par1;
    }

    // ========== IShipCustomTexture Implementation ==========

    @Override
    public int getTextureID() {
        return this.textureID;
    }

    @Override
    public void setTextureID(int id) {
        this.textureID = id;
    }

    // ========== Convenience ==========

    public byte getShipType() {
        return (byte) getStateMinor(ID.M.ShipType);
    }

    public short getShipClass() {
        return (short) getStateMinor(ID.M.ShipClass);
    }

    public int getAmmoConsumption() {
        return getStateMinor(ID.M.AmmoCon);
    }

    public void setAmmoConsumption(int par1) {
        this.setStateMinor(ID.M.AmmoCon, par1);
    }

    public int getCombatTick() {
        return this.StateTimer[ID.T.LastCombat];
    }

    public void setCombatTick(int par1) {
        this.StateTimer[ID.T.LastCombat] = par1;
    }

    public float[] getModelPos() {
        return ModelPos;
    }

    @SuppressWarnings("deprecation")
    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    // ========== Equip Type (for AI) ==========

    public int getEquipType() {
        return 1;
    }

    // ========== Searchlight stubs ==========

    public void updateSearchlight() {
        if (!ConfigHandler.canSearchlight()
                || this.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) != 0) {
            return;
        }
        if (!this.hasSearchlight())
            return;
        if (this.getStateFlag(ID.F.NoFuel))
            return;
        if (!this.isAlive())
            return;

        BlockPos pos = this.blockPosition();
        if (this.level().getMaxLocalRawBrightness(pos) < 11)
            BlockHelper.placeLightBlock(this.level(), pos);
        else
            BlockHelper.updateNearbyLightBlock(this.level(), pos);
    }

    /**
     * Whether this ship places a searchlight light block. Invisible-target detection still reads
     * {@link ID.M#LevelSearchlight}.
     */
    protected boolean hasSearchlight() {
        return this.getStateMinor(ID.M.LevelSearchlight) > 0;
    }
}
