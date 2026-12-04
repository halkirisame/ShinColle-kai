package com.lulan.shincolle.entity;

import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.ShinColle;
import com.lulan.shincolle.ai.*;
import com.lulan.shincolle.ai.diag.TickStallProbe;
import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.domain.TargetLock;
import com.lulan.shincolle.ai.domain.traits.ShipInnateTraits;
import com.lulan.shincolle.ai.domain.traits.ShipInnateTraits.TrainingRemainder;
import com.lulan.shincolle.ai.domain.action.ActionKind;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.CommandStateChange;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.LegacyCommandCodec;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.ai.domain.command.ShipCommandState;
import com.lulan.shincolle.ai.domain.command.ShipTransitionReason;
import com.lulan.shincolle.ai.domain.waypoint.WaypointCheck;
import com.lulan.shincolle.ai.domain.waypoint.WaypointStep;
import com.lulan.shincolle.ai.observation.MinecraftTargetResolver;
import com.lulan.shincolle.ai.path.ShipMoveControl;
import com.lulan.shincolle.ai.path.ShipNavigation;
import com.lulan.shincolle.api.attribute.ShipAttributeLayer;
import com.lulan.shincolle.api.attribute.ShipAttributeLayout;
import com.lulan.shincolle.api.attribute.ShipAttributeValues;
import com.lulan.shincolle.api.equipment.ResolvedShipEquipment;
import com.lulan.shincolle.api.equipment.ShipAttackEffect;
import com.lulan.shincolle.equip.ShipEquipmentResolver;
import com.lulan.shincolle.api.ship.PlayerOwnedShip;
import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.capability.CapaShipSavedValues;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.client.visual.ClientVisualDispatch;
import com.lulan.shincolle.entity.hime.EntityNorthernHime;
import com.lulan.shincolle.entity.hime.EntitySSNH;
import com.lulan.shincolle.entity.hime.HimeRiding;
import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityShipFishingHook;
import com.lulan.shincolle.equip.ShipOnHitEffects;
import com.lulan.shincolle.equip.ShipEquipmentAttributeMath;
import com.lulan.shincolle.equip.curios.ShipCuriosIntegration;
import com.lulan.shincolle.equip.ShipEquipmentInternalEffects;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.item.PointerItem;
import com.lulan.shincolle.network.*;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Values;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.reference.unitclass.AttrsAdv;
import com.lulan.shincolle.reference.unitclass.MissileData;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.utility.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkHooks;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SHIP DATA
 * Core abstract class for all friendly ship entities.
 * Ported from 1.10.2 EntityTameable to 1.20.1 TamableAnimal.`
 */
public abstract class BasicEntityShip extends TamableAnimal
        implements IShipCannonAttack, IShipGuardian, IShipFloating, IShipNavigator, IShipCustomTexture,
        PlayerOwnedShip, MenuProvider, ShipCombatHost, ShipMovementHost {

    // ========== Fields ==========

    /**
     * Death-egg NBT key holding the ship's Curios-slot equipment, so it
     * survives death alongside the ship's own inventory.
     */
    public static final String CURIOS_EGG_TAG = "ShinColleCuriosEquip";
    private static final String DEATH_CURIOS_SNAPSHOT_TAG = "DeathCuriosSnapshot";
    /** Minimum final movement speed as a ratio of the ship's raw MOV. */
    public static final float MIN_MOV_RATIO = 0.1F;
    private static final float OWNER_ACCIDENTAL_DAMAGE_LIMIT = 1.0F;
    private static final Set<String> REPORTED_INVALID_EQUIPMENT = ConcurrentHashMap.newKeySet();
    private static final Set<String> REPORTED_INVALID_EQUIPMENT_SCALE = ConcurrentHashMap.newKeySet();
    private final Set<net.minecraft.world.level.ChunkPos> forcedShipChunks = new java.util.HashSet<>();

    // misc flags
    public static boolean stopAI = false;
    /**
     * GoalSelector iterates its available-goal set while a goal is ticking.
     * Fuel can be consumed from inside those ticks, so selector rebuilding is
     * deferred until the current server AI step has finished.
     */
    private boolean fuelAiRefreshPending;
    /** NEW only: fuel state seen by the last refresh; null until observed after load. */
    private Boolean lastObservedNoFuel;
    @Nullable
    private net.minecraft.nbt.ListTag deathCuriosSnapshot;
    private long nextDeathEggAttempt;
    /**
     * owner name
     */
    public String ownerName;
    /**
     * unit names
     */
    public ArrayList<String> unitNames;
    public EntityShipFishingHook fishHook;
    protected CapaShipInventory itemHandler;
    private ItemStack lastSyncedMainHand = ItemStack.EMPTY;
    private ItemStack lastSyncedOffHand = ItemStack.EMPTY;
    private boolean hasSyncedHeldItems;
    protected LivingEntity aiTarget;
    protected Entity guardedEntity;
    @Nullable
    protected UUID guardedEntityUuid;
    @Nullable
    protected ResourceKey<Level> guardedDimension;
    private boolean releaseGuardOnArrival;
    /** Client copy of whether the synchronized guard coordinates represent an active destination. */
    private boolean clientGuardDestinationActive;
    private final ShipCommandStateAdapter commandState = new ShipCommandStateAdapter(this);
    private final com.lulan.shincolle.ai.ShipFormationStateAdapter formationState =
            new com.lulan.shincolle.ai.ShipFormationStateAdapter(this);

    public com.lulan.shincolle.ai.ShipFormationStateAdapter formationState() { return this.formationState; }
    @Nullable
    private Entity recentlyDismountedVanillaVehicle;
    protected Entity atkTarget;
    protected Entity rvgTarget;
    /** Server-only command, separate from the temporary current combat target; never persisted. */
    @Nullable
    private Entity manualTarget;
    @Nullable
    private ShipTargetAuthorityGoal targetAuthorityGoal;
    // AI calculation
    protected double ShipDepth;
    protected double ShipFloatingDepth;
    protected double ShipPrevX;
    protected double ShipPrevY;
    protected double ShipPrevZ;
    private boolean hasPreviousTravelSample = false;
    private float grudgeCarry;
    /**
     * ship attributes: hp, def, atk, ...
     */
    protected AttrsAdv shipAttrs;
    private transient long nextHealSynergyTick;
    /** Domain-owned state storage. Minecraft-facing methods delegate to it. */
    private final ShipStateAggregate shipState;
    /**
     * Transitional alias for subclasses that still initialize legacy indexed state directly.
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
     * BodyHeightRange
     */
    protected byte[] BodyHeightStand;
    protected byte[] BodyHeightSit;
    /**
     * ModelPos: posX, posY, posZ, scale (in ship inventory)
     */
    protected float[] ModelPos;
    /**
     * Update Flag, index by {@link ID.FlagUpdate}
     */
    protected final boolean[] UpdateFlag;
    /**
     * waypoints: 0:last wp
     */
    protected BlockPos[] waypoints;
    /** Session-only waypoint history; deliberately not serialized. */
    protected boolean hasLastWaypoint;
    private WaypointCheck lastWaypointCheck;
    /** Where the current waypoint stay began; session only, read by the new traversal. */
    private BlockPos wpStayAt;
    /** The waypoint the last traversal check found this ship passing through; session only, read by the guard goal. */
    private CommandPos passThroughWaypoint;
    /** The item pickup goal is running; session only, read by the guard goal. */
    private boolean pickingItem;
    /**
     * attack attributes
     */
    protected HashMap<Integer, Integer> BuffMap;
    /** The server map changed since the last periodic send. */
    private boolean buffMapSyncPending;
    protected HashMap<ResourceLocation, ShipAttackEffect> AttackEffectMap;
    protected MissileData[] MissileData;
    // model render
    protected float[] rotateAngle;
    protected int textureID;
    protected int ridingState;
    protected int scaleLevel;
    // initialization
    private boolean initAI, initWaitAI;
    private final ShipCombatState shipCombatState = new ShipCombatState();
    private final ShipMovementExecutor shipMovementExecutor = new ShipMovementExecutor();
    private boolean isUpdated;
    private int updateTime = 16;
    /** Non-persistent count of combat actions that reached resource spending; see {@link #setCombatTick}. */
    private int combatActionSeq;
    protected BasicEntityShip(EntityType<? extends BasicEntityShip> type, Level level) {
        super(type, level);
        this.noCulling = true;
        this.invulnerableTime = 2;
        this.ownerName = "";
        this.unitNames = new ArrayList<>();

        // init value
        this.itemHandler = new CapaShipInventory(CapaShipInventory.SlotMax, this);
        this.shipState = new ShipStateAggregate();
        this.StateMinor = this.shipState.legacyMinorStorage();
        this.StateTimer = this.shipState.legacyTimerStorage();
        this.StateFlag = this.shipState.legacyFlagStorage();
        this.UpdateFlag = this.shipState.legacyUpdateFlagStorage();
        // Original 1.10.2 EntityAIShipGuarding#updateGuardPosition repaired the cleared
        // coordinate sentinel before it could become a live guard command:
        // if (pos[1] <= 0 || this.host2.dimension != this.host.getGuardedPos(3))
        // host.setGuardedPos(-1, -1, -1, 0, 0);
        // host.setStateFlag(ID.F.CanFollow, true);
        // Negative Y is valid in 1.20.1, so initialize the equivalent state explicitly.
        this.shipState.setFlag(ID.F.CanFollow, true);
        this.BodyHeightStand = new byte[]{92, 78, 73, 58, 47, 37};
        this.BodyHeightSit = new byte[]{64, 49, 44, 29, 23, 12};
        this.ModelPos = new float[]{0F, 0F, 0F, 50F};
        this.waypoints = new BlockPos[]{BlockPos.ZERO};
        this.hasLastWaypoint = false;
        this.BuffMap = new HashMap<>();
        this.AttackEffectMap = new HashMap<>();
        this.resetMissileData();

        // AI
        this.ShipDepth = 0D;
        this.ShipFloatingDepth = 0D;
        this.ShipPrevX = getX();
        this.ShipPrevY = getY();
        this.ShipPrevZ = getZ();
        this.setMaxUpStep(1.0F);
        this.moveControl = new ShipMoveControl(this, 60F, 1.5F);

        // render
        this.rotateAngle = new float[3];
        this.textureID = 0;
        this.ridingState = 0;
        this.scaleLevel = 0;

        this.initAI = false;
        this.initWaitAI = false;
        this.isUpdated = false;
    }

    // ========== Constructor ==========

    public static AttributeSupplier.Builder createShipAttributes() {
        return TamableAnimal.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 4.0D)
                .add(Attributes.MOVEMENT_SPEED, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.0D)
                .add(Attributes.ARMOR, 0.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 0.0D)
                .add(Attributes.ATTACK_DAMAGE, 1.0D)
                .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected @NotNull PathNavigation createNavigation(@NotNull Level level) {
        return ShipNavigation.create(this, level);
    }

    // ========== Static Attribute Builder (1.20.1) ==========

    /**
     * init values, called at the end of subclass constructor
     */
    protected void postInit() {
        // [PORT] 1.10.2 -> 1.20.1: restore legacy ship turn-rate cap (60 deg/tick).
        this.shipAttrs = new AttrsAdv(this.getShipClass());
    }

    // ========== Abstract Methods ==========

    /**
     * 1:cannon only, 2:both, 3:aircraft only
     */
    public abstract int getEquipType();

    // ========== Fire Immunity ==========

    @Override
    public boolean fireImmune() {
        return true;
    }

    // ========== Despawn Control ==========

    @Override
    public boolean removeWhenFarAway(double distanceSq) {
        return false;
    }

    // ========== Invulnerability ==========

    @Override
    public boolean isInvulnerableTo(DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return false;
        // Always allow void damage
        if (source == damageSources().fellOutOfWorld())
            return false;
        // Check immunity timer
        if (getStateTimer(ID.T.ImmuneTime) > 0)
            return true;
        return super.isInvulnerableTo(source);
    }

    // ========== Visual Effects ==========

    @Override
    public boolean isOnFire() {
        return this.getStateEmotion(ID.S.HPState) == ID.HPState.HEAVY;
    }

    // ========== Breeding (N/A) ==========

    @Nullable
    @Override
    public AgeableMob getBreedOffspring(ServerLevel level, AgeableMob other) {
        return null;
    }

    // ========== Sound Methods ==========

    @Override
    protected float getSoundVolume() {
        return (float) ConfigHandler.volumeShip();
    }

    @Override
    public float getVoicePitch() {
        return (this.random.nextFloat() - this.random.nextFloat()) * 0.1F + 1F;
    }

    public void playVoice(@Nullable SoundEvent sound, float volume, float pitch) {
        if (sound == null || this.isSilent()) {
            return;
        }
        this.level().playSound(null, this, sound, this.getSoundSource(), volume, pitch);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        // Ships are normally silent; custom ambient sounds are played via
        // playAmbientSound override
        return null;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.getCustomSound(2, this.getShipClass(), this.getRandom());
    }

    @Override
    protected void playHurtSound(DamageSource source) {
        if (this.getStateTimer(ID.T.SoundTime) > 0) {
            return;
        }
        this.setStateTimer(ID.T.SoundTime, 20 + this.random.nextInt(30));
        this.playVoice(this.getHurtSound(source), this.getSoundVolume(), this.getVoicePitch());
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return null;
    }

    @Override
    public void playAmbientSound() {
        // 30% chance to play sound; silent if no fuel
        if (this.getStateFlag(ID.F.NoFuel) || this.random.nextInt(10) > 3)
            return;

        SoundEvent sound;

        // married ship: 20% chance to play marriage sound instead of ambient
        if (this.getStateFlag(ID.F.IsMarried)) {
            if (this.random.nextInt(5) == 0) {
                sound = getCustomSound(4, this);
            } else {
                sound = ModSounds.getCustomSound(0, this.getShipClass(), this.getRandom());
            }
        }
        // normal ship
        else {
            sound = ModSounds.getCustomSound(0, this.getShipClass(), this.getRandom());
        }

        if (sound != null) {
            this.playVoice(sound, this.getSoundVolume(), this.getVoicePitch());
        }
    }

    // ========== Movement ==========

    @Override
    public void travel(Vec3 travelVec) {
        if (this.isInWater() || !this.canFly() && this.isInLava()) {
            EntityHelper.moveEntityInFluid(this, travelVec);
            // Apply position change from deltaMovement; don't call super.travel()
            // to avoid vanilla water buoyancy stacking with custom fluid motion
            this.move(MoverType.SELF, this.getDeltaMovement());
            // travel() is where vanilla advances the walk animation; the water
            // branch skips super.travel(), so it has to be done here or the
            // ship glides along with its legs frozen.
            this.calculateEntityAnimation(false);
        } else {
            super.travel(travelVec);
        }
    }

    @Override
    public boolean canBeLeashed(Player player) {
        if (!player.level().isClientSide()) {
            return this.getPlayerUID() > 0 && this.isOwnedBy(player);
        }
        return true;
    }

    public boolean shouldPassengerFaceForward() {
        return false;
    }

    // ========== Name Tag ==========

    @Override
    public void setCustomName(@Nullable Component name) {
        // Allow programmatic name setting (from NBT load, spawn egg, commands, etc.)
        // Vanilla name tag usage is blocked in mobInteract instead
        super.setCustomName(name);
    }

    // ========== AI Setup ==========

    protected void setAIList() {
        // high priority
        // NOTE: attack goals belong to the subclasses, not here. Every concrete
        // ship overrides setAIList(), calls super, then adds its own attack
        // goal at the priority the 1.10.2 original used (11 for most, 12 for
        // hime/carrier hulls that also run ShipCarrierAttackGoal at 11).
        // Adding ShipRangeAttackGoal/ShipSkillAttackGoal here too gave every
        // ship two competing instances of the same goal, each with its own
        // aim timer and fire cooldown, fighting over the MOVE mutex - which
        // showed up in play as sluggish, erratic engagement.
        this.goalSelector.addGoal(1, new ShipSitGoal(this));
        if (ShipSkillAttackGate.supported(this)) this.goalSelector.addGoal(0, new ShipSpecialAttackGoal(this));
        this.goalSelector.addGoal(2, new ShipFleeGoal(this));
        this.goalSelector.addGoal(3, new com.lulan.shincolle.ai.ShipCranePositionGoal(this));
        this.goalSelector.addGoal(3, new ShipGuardingGoal(this));
        this.goalSelector.addGoal(4, new ShipFollowOwnerGoal(this));
        this.goalSelector.addGoal(5, new ShipOpenDoorGoal(this, true));
        // NEW: fires with every weapon on one timer, whatever goal moves the ship
        this.goalSelector.addGoal(10, new ShipFireControlGoal(this));

        // Keep melee registered; the goal reads the flag.
        this.goalSelector.addGoal(15, new ShipAttackOnCollideGoal(this, 1.0D));

        // idle AI
        this.goalSelector.addGoal(23, new ShipFloatingGoal(this));
        this.goalSelector.addGoal(24, new ShipWanderGoal(this, 10, 5, 0.8D));
        this.goalSelector.addGoal(25,
                new ShipWatchClosestGoal(this, Player.class, 4.0F, 0.06F));
        // Replace: ShipLookIdleGoal -> RandomLookAroundGoal
        this.goalSelector.addGoal(26, new RandomLookAroundGoal(this) {
            @Override
            public boolean canUse() {
                if (BasicEntityShip.this.getStateFlag(ID.F.NoFuel)) return false;
                return super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                if (ShipActionGate.blocked(BasicEntityShip.this, ActionKind.MOVEMENT)) return false;
                return super.canContinueToUse();
            }
        });
    }

    public void setAITargetList() {
        this.targetAuthorityGoal = new ShipTargetAuthorityGoal(this);
        this.targetSelector.addGoal(1, this.targetAuthorityGoal);
    }

    protected void clearAITasks() {
        boolean wasOrderedToSit = this.isOrderedToSit();
        GoalSelectorHelper.stopAndClear(this.goalSelector);
        ShipSkillAttackGate.cancel(this);
        this.shipCombatState.clearWeapons();
        RuBurstAttackGate.cancel(this);
        if (wasOrderedToSit) {
            this.setOrderedToSit(true);
            this.setInSittingPose(true);
        }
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
        this.formationState.invalidate();
        GoalSelectorHelper.stopAndClear(this.targetSelector);
        this.setTarget(null);
        this.setEntityTarget(null);
        this.targetAuthorityGoal = null;
    }

    public void addAdditionalSaveData(CompoundTag nbt) {
        super.addAdditionalSaveData(nbt);

        // save ship attributes
        CapaShipSavedValues.saveNBTData(nbt, this);

        // save ship inventory
        nbt.put(CapaShipInventory.InvName, itemHandler.serializeNBT());
        if (this.deathCuriosSnapshot != null) {
            nbt.put(DEATH_CURIOS_SNAPSHOT_TAG, this.deathCuriosSnapshot.copy());
        }
        if (this.guardedEntityUuid != null) {
            nbt.putUUID("GuardEntityUUID", this.guardedEntityUuid);
        }
        if (this.guardedDimension != null) {
            nbt.putString("GuardDimension", this.guardedDimension.location().toString());
        }
        nbt.putBoolean("ReleaseGuardOnArrival", shouldReleaseGuardOnArrival());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag nbt) {
        com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        if (this.targetAuthorityGoal != null) this.targetAuthorityGoal.clearOwnerAssist();
        this.hasPreviousTravelSample = false;
        this.grudgeCarry = 0F;
        super.readAdditionalSaveData(nbt);
        this.setManualTarget(null);
        this.formationState.invalidate();

        // load ship attributes
        CapaShipSavedValues.loadNBTData(nbt, this);

        // load ship inventory
        if (nbt.contains(CapaShipInventory.InvName)) {
            itemHandler.deserializeNBT(nbt.getCompound(CapaShipInventory.InvName));
        }
        this.deathCuriosSnapshot = nbt.contains(DEATH_CURIOS_SNAPSHOT_TAG, Tag.TAG_LIST)
                ? nbt.getList(DEATH_CURIOS_SNAPSHOT_TAG, Tag.TAG_COMPOUND).copy() : null;

        this.guardedEntityUuid = nbt.hasUUID("GuardEntityUUID")
                ? nbt.getUUID("GuardEntityUUID") : null;
        if (nbt.contains("GuardDimension")) {
            ResourceLocation dimensionId = ResourceLocation.tryParse(nbt.getString("GuardDimension"));
            this.guardedDimension = dimensionId == null
                    ? null : ResourceKey.create(Registries.DIMENSION, dimensionId);
        } else {
            this.guardedDimension = null;
        }
        // Entity IDs are runtime-only and must never be restored from NBT.
        setStateMinor(ID.M.GuardID, -1);
        repairUnassignedGuardState();
        this.releaseGuardOnArrival = nbt.getBoolean("ReleaseGuardOnArrival") && hasGuardDestination();
        ShipSkillAttackGate.loaded(this);

        // Derived attributes depend on the equipment inventory. Recalculate only
        // after every persisted dependency has been restored; doing this from
        // CapaShipSavedValues ran before deserializeNBT and produced an empty
        // equipment layer until the next periodic update.
        this.calcShipAttributes(31, false);
    }

    @Override
    protected void setLevel(Level level) {
        if (this.level() != level) com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        if (this.level() != null && !this.level().dimension().equals(level.dimension())) {
            this.hasPreviousTravelSample = false;
            com.lulan.shincolle.ai.ShipCraneStateAdapter.reset(this);
        }
        super.setLevel(level);
    }

    // ========== Tick / aiStep (Update Loop) ==========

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
        if (!this.level().isClientSide()) {
            Entity vehicle = this.recentlyDismountedVanillaVehicle;
            this.recentlyDismountedVanillaVehicle = null;
            if (vehicle != null && !this.isRemoved() && !this.isPassenger()
                    && this.getCommandState().sitting()
                    && vehicle.getRemovalReason() != null && vehicle.getRemovalReason().shouldDestroy()) {
                this.applyCommandState(new CommandIssuer.Ship(ShipTransitionReason.VEHICLE_LOST),
                        new CommandStateOp.StandUp());
            }
            this.setNoAi(stopAI);
        }
        super.tick();
        if (!this.level().isClientSide()) {
            ShipMovementExecutor.continueDetour(this);
        }
        this.tickBuffMapSync();
        this.syncRotationToMount();

        updateSwingTime();

        // client side
        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.shipAmbientTick(this));
            // Pointer visualization (legacy behavior): owner holding pointer mode 0-2
            // periodically shows team circles on this ship and guard target.
            updateClientPointerIndicator();
        }
    }

    private static final float MOUNT_HEAD_TURN_LIMIT = 35F;
    private static final double MOUNT_HEAD_WATCH_RANGE = 12D;
    private static final float MOUNT_BODY_LEAN = 0.4F;

    /**
     * A ship sitting on its mount keeps the mount's facing and does not turn her body on her own
     * (upstream tied the rider's yaw to the mount). The head faces the front and leans toward a nearby player
     * (within {@link #MOUNT_HEAD_TURN_LIMIT} degrees); the body follows a little ({@link #MOUNT_BODY_LEAN}).
     */
    private void syncRotationToMount() {
        if (this.getVehicle() instanceof BasicEntityMount mount) {
            float wanted = 0F;
            Player watched = this.level().getNearestPlayer(this, MOUNT_HEAD_WATCH_RANGE);
            if (watched != null) {
                float toPlayer = (float) (Mth.atan2(watched.getZ() - this.getZ(), watched.getX() - this.getX())
                        * Mth.RAD_TO_DEG) - 90F;
                wanted = Mth.clamp(Mth.wrapDegrees(toPlayer - mount.yBodyRot), -MOUNT_HEAD_TURN_LIMIT,
                        MOUNT_HEAD_TURN_LIMIT);
            }
            // The face leans toward the player, and the body follows a little less.
            float head = Mth.wrapDegrees(this.yHeadRot - mount.yBodyRot);
            head += (wanted - head) * 0.3F;
            float body = Mth.wrapDegrees(this.yBodyRot - mount.yBodyRot);
            body += (wanted * MOUNT_BODY_LEAN - body) * 0.3F;
            this.yRotO = mount.yBodyRotO + body;
            this.setYRot(mount.yBodyRot + body);
            this.yBodyRotO = mount.yBodyRotO + body;
            this.yBodyRot = mount.yBodyRot + body;
            this.yHeadRot = mount.yBodyRot + head;
        }
    }

    private void updateClientPointerIndicator() {
        if ((this.tickCount & 31) != 0) {
            return;
        }

        Player clientPlayer = ClientRuntimeHelper.getClientPlayer();
        if (clientPlayer == null || clientPlayer.level() != this.level() || !this.isOwnedBy(clientPlayer)) {
            return;
        }

        ItemStack pointer = getClientPointerInUse(clientPlayer);
        if (pointer.isEmpty()) {
            return;
        }
        int mode = PointerItem.getMode(pointer);
        CapaTeitoku capa = clientPlayer.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) {
            return;
        }

        int teamId = capa.getSelectTeam();
        for (int i = 0; i < CapaTeitoku.SLOT_NUM; i++) {
            if (capa.getTeamMember(teamId, i) == this.getStateMinor(ID.M.ShipUID)
                    && capa.isShipSelected(teamId, i)) {
                int circleType = switch (PointerItem.baseMode(mode)) {
                    case PointerItem.MODE_GROUP -> 2;
                    case PointerItem.MODE_FORMATION -> 3;
                    default -> 1;
                };
                ParticleHelper.spawnTeamCircle(this, circleType);
                break;
            }
        }

        if (mode > PointerItem.MODE_FORMATION) {
            return;
        }
        if (!this.getStateFlag(ID.F.CanFollow)) {
            updateClientGuardedEntity();
            Entity guarded = this.getGuardedEntity();
            if (guarded != null && guarded.level() == this.level()) {
                ParticleHelper.spawnTeamCircle(guarded, 6);
                ParticleHelper.spawnGuardLineToEntity(this, guarded);
            }
        }
    }

    private void updateClientGuardedEntity() {
        int guardedId = this.getStateMinor(ID.M.GuardID);
        if (guardedId > 0) {
            this.setGuardedEntity(this.level().getEntity(guardedId));
        } else {
            this.setGuardedEntity(null);
        }
    }

    private ItemStack getClientPointerInUse(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() == ModItems.POINTER.get()) {
            return mainHand;
        }

        ItemStack offHand = player.getOffhandItem();
        if (!offHand.isEmpty() && offHand.getItem() == ModItems.POINTER.get()) {
            return offHand;
        }

        return ItemStack.EMPTY;
    }

    private ItemStack getPointerInUse(Player player) {
        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() == ModItems.POINTER.get()) {
            return mainHand;
        }

        ItemStack offHand = player.getOffhandItem();
        if (!offHand.isEmpty() && offHand.getItem() == ModItems.POINTER.get()) {
            return offHand;
        }

        return ItemStack.EMPTY;
    }

    /**
     * Marriage ring aura of the ships that strengthen their fleet. When this ship is married, has the ring
     * switch on and some grudge left, every living ship of the same owner whose box touches the cube 16 blocks
     * around this ship's box receives the effects, this ship included. Callers run it on the server once per
     * aura period.
     */
    protected final void applyMarriageFleetAura(int amplifier, int duration, MobEffect... effects) {
        UUID ownerUUID = this.getOwnerUUID();
        if (ownerUUID == null || !getStateFlag(ID.F.IsMarried) || !getStateFlag(ID.F.UseRingEffect) ||
                getStateMinor(ID.M.NumGrudge) <= 0) {
            return;
        }

        for (BasicEntityShip ship : this.level().getEntitiesOfClass(BasicEntityShip.class,
                this.getBoundingBox().inflate(16D), e -> e.isAlive() && ownerUUID.equals(e.getOwnerUUID()))) {
            for (MobEffect effect : effects) {
                ship.addEffect(new MobEffectInstance(effect, duration, amplifier, false, false));
            }
        }
    }

    @Override
    public void aiStep() {
        if (this.tickCount == 5) {
            this.random.setSeed(((long) this.getShipUID() << 4) + System.currentTimeMillis());
            this.initAI = false;
            this.initWaitAI = false;
        }

        // server side
        if (!level().isClientSide()) {
            this.commandState.initialize();
            this.commandState.reconcileFishing();
            ShipSkillAttackGate.observe(this);
            RuBurstAttackGate.observe(this);
            resolveGuardedEntity();
            EntityHelper.updateShipNavigator(this);
            TargetHelper.updateTarget(this);

            super.aiStep();
            RuBurstAttackGate.tick(this);
            if ((this.tickCount & 7) == 0) {
                S2CEntitySyncPacket heldItems = createHeldItemUpdate();
                if (heldItems != null) {
                    ModNetworking.sendToAllTracking(heldItems, this);
                }
            }
            if (stopAI) {
                this.commandState.assertProjection();
                return;
            }

            // timer ticking
            updateServerTimer();
            updateBothSideTimer();

            com.lulan.shincolle.ai.ShipResourceGate.tickPumpStep(this);

            // register/update ship ID and owner ID in ServerDataManager
            updateShipCacheData(false);

            // Timekeeping: play hourly voice announcements
            if (ConfigHandler.canTimekeeping() && this.getStateFlag(ID.F.TimeKeeper) && this.isAlive()) {
                playTimeSound();
            }

            updateSearchlight();

            // check every 8 ticks
            if ((tickCount & 7) == 0) {
                // reset AI and sync once
                if (!this.initAI && tickCount > 10) {
                    setStateFlag(ID.F.CanDrop, true);
                    // check fuel state first (sets NoFuel flag but won't clear
                    // goals since none are registered yet)
                    decrGrudgeNum(0);
                    clearAITasks();
                    clearAITargetTasks();
                    // Keep goals while out of fuel and forbid actions instead.
                    setAIList();
                    setAITargetList();
                    updateChunkLoader();
                    this.initAI = true;
                }

                // formation buff fast update: recalc when flag is set
                if (this.getUpdateFlag(ID.FlagUpdate.FormationBuff)) {
                    this.calcShipAttributes(16, true);
                    this.setUpdateFlag(ID.FlagUpdate.FormationBuff, false);
                }

                // [PORT] 1.10.2 -> 1.20.1: restore periodic task update hook.
                TaskHelper.onUpdateTask(this);

                // check every 16 ticks
                if ((tickCount & 15) == 0) {
                    if (this.isAlive()) {
                        EntityHelper.updateWaypointMove(this);

                        if (this.hasShipMounts() && !this.canSummonMounts()) {
                            if (this.isPassenger() && this.getVehicle() instanceof BasicEntityMount mount) {
                                if (this.getStateFlag(ID.F.NoFuel)) {
                                    LogHelper.diag("DIAG: mount dismount host=" + this + " reason=noFuel");
                                }
                                if ((this.getStateEmotion(ID.S.State) & 1) == 0) {
                                    LogHelper.diag("DIAG: mount dismount host=" + this + " reason=stateDisabled");
                                }
                                this.stopRiding();
                                mount.clearRider();
                            }
                        }

                        // recalc potion attrs
                        this.calcShipAttributes(8, true);
                    }

                    // check every 32 ticks
                    if ((tickCount & 31) == 0) {
                        if (this.isAlive()) {
                            // apply periodic buff effects (regen, wither, saturation)
                            BuffHelper.applyBuffOnTicks(this);

                            // auto bucket: if missing health > threshold, use bucket
                            if ((getMaxHealth() - getHealth()) > (getMaxHealth() * 0.1F + 5F)) {
                                if (decrSupplies(7)) {
                                    this.heal(this.getMaxHealth() * 0.08F + 15F);
                                    // recover airplane for CV ships
                                    if (this instanceof BasicEntityShipCV cv) {
                                        cv.setNumAircraftLight(cv.getNumAircraftLight() + 1);
                                        cv.setNumAircraftHeavy(cv.getNumAircraftHeavy() + 1);
                                    }
                                }
                            }

                            updateMountSummon();

                            // update chunk loader based on compass equip
                            updateChunkLoader();
                        }

                        // check every 64 ticks
                        if ((tickCount & 63) == 0) {
                            updateEmotionState();

                            // check every 128 ticks
                            if ((tickCount & 127) == 0) {
                                this.calcShipAttributes(31, false);

                                if (!this.initWaitAI && tickCount >= 128) {
                                    setUpdateFlag(ID.FlagUpdate.FormationBuff, true);
                                    this.initWaitAI = true;
                                }

                                if (this.isAlive()) {
                                    // fuel consumption based on movement distance
                                    updateConsumeItem();

                                    // auto combat ration: use when current morale level is at or worse than setting
                                    // getMoraleLevel returns 0=Excited..4=Exhausted (higher = worse)
                                    // UseCombatRation stores a morale level ID (e.g. 3=Tired)
                                    int moraleLevel = BuffHelper.getMoraleLevel(getMorale());
                                    if (moraleLevel >= getStateMinor(ID.M.UseCombatRation)
                                            && getFoodSaturation() < getFoodSaturationMax()) {
                                        useCombatRation();
                                    }

                                    // update morale
                                    if (!getStateFlag(ID.F.NoFuel)) {
                                        updateMorale();
                                    }
                                }

                                // Periodic sync every 128 ticks
                                S2CEntitySyncPacket pkt = S2CEntitySyncPacket.syncAllMisc(this);
                                ModNetworking.sendToAllTracking(pkt, this);

                                // check every 256 ticks
                                if ((this.tickCount & 255) == 0) {
                                    if (com.lulan.shincolle.utility.ShipNameTagHelper.refresh(this)) {
                                        this.sendSyncPacketUnitName();
                                    }
                                    if (this.isAlive()) {
                                        // HP regen
                                        if (this.getHealth() < this.getMaxHealth()) {
                                            this.heal(this.getMaxHealth() * 0.03F + 1F);
                                        }

                                        // idle emotes
                                        if (!getStateFlag(ID.F.NoFuel)) {
                                            applyEmotesReaction(4);
                                        }
                                    }

                                    // food saturation--
                                    int f = this.getFoodSaturation();
                                    if (f > 0) {
                                        this.setFoodSaturation(--f);
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Fuel may have been consumed from a ticking goal. Rebuild only
            // after GoalSelector has finished iterating for this tick.
            applyPendingFuelAiRefresh();
            this.commandState.assertProjection();
        }
        // client side
        else {
            super.aiStep();

            // client-side timers (attack animation, emotion3 timer)
            updateClientTimer();
            ShipSkillAttackGate.clientTick(this);

            // both-side timers (mount skill cooldowns)
            updateBothSideTimer();

            // body rotation from movement direction
            updateClientBodyRotate();
        }

        // both sides: prevent suffocation underwater
        if ((this.tickCount & 127) == 0) {
            this.setAirSupply(300);
        }
    }

    /**
     * update server side timers
     */
    protected void updateServerTimer() {
        // decrement timers
        if (StateTimer[ID.T.ImmuneTime] > 0)
            StateTimer[ID.T.ImmuneTime]--;
        if (StateTimer[ID.T.CrandDelay] > 0)
            StateTimer[ID.T.CrandDelay]--;
        if (StateTimer[ID.T.SoundTime] > 0)
            StateTimer[ID.T.SoundTime]--;
        this.shipState.emotion().tickReactionCooldown();
    }

    // ========== Attribute Calculation ==========

    /**
     * Calc ship attributes.
     * flag bits: A(1)=raw, B(2)=equips, C(4)=morale, D(8)=potion, E(16)=formation
     */
    public void calcShipAttributes(int flag, boolean sync) {
        if (this.shipAttrs == null)
            this.shipAttrs = new AttrsAdv(this.getShipClass());

        if (!this.level().isClientSide()) {
            // recalc raw attrs
            if ((flag & 1) == 1) {
                this.updateRawAttributes();
                this.calcShipAttributesAddRaw();
                this.setUpdateFlag(ID.FlagUpdate.AttrsRaw, true);
                this.setUpdateFlag(ID.FlagUpdate.AttrsBonus, true);
            }
            // recalc equips
            if ((flag & 2) == 2) {
                // Equipment attribute bonuses are applied via calcShipAttributesAddEquip(),
                // which subclasses override to add equip-specific stat modifiers.
                // EquipCalc handles equipment roll/construction only, not runtime attr updates.
                this.calcShipAttributesAddEquip();
                this.setUpdateFlag(ID.FlagUpdate.AttrsEquip, true);
            }
            // recalc morale buff
            if ((flag & 4) == 4) {
                BuffHelper.updateBuffMorale(this.shipAttrs, this.getMorale());
                this.setUpdateFlag(ID.FlagUpdate.AttrsMorale, true);
            }
            // recalc potion buff
            if ((flag & 8) == 8) {
                BuffHelper.updateBuffPotion(this);
                this.setUpdateFlag(ID.FlagUpdate.AttrsPotion, true);
            }
            // recalc formation buff
            if ((flag & 16) == 16) {
                BuffHelper.updateBuffFormation(this, this.shipAttrs,
                        getStateMinor(ID.M.FormatType), getStateMinor(ID.M.FormatPos));
                this.setUpdateFlag(ID.FlagUpdate.AttrsFormation, true);
            }
            BuffHelper.applyBuffOnAttrs(this);
            this.calcShipAttributesAdd();
            this.setUpdateFlag(ID.FlagUpdate.AttrsBuffed, true);
        }

        // set attrs to MC entity attributes (server-side only)
        if (!this.level().isClientSide()) {
            if (this.getAttribute(Attributes.MAX_HEALTH) != null) {
                Objects.requireNonNull(this.getAttribute(Attributes.MAX_HEALTH)).setBaseValue(
                        this.shipAttrs.getAttrsBuffed(ID.Attrs.HP));
            }
            if (this.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
                float rawMov = this.shipAttrs.getAttrsRaw(ID.Attrs.MOV);
                float buffedMov = this.shipAttrs.getAttrsBuffed(ID.Attrs.MOV);
                float finalMov = Math.max(buffedMov, rawMov * MIN_MOV_RATIO);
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

            // DIAG: final attribute verification. Enabled by the debugMode config.
            // Logged here rather than in calcShipAttributesAddEquip because the
            // buffed layer - the one the configured limits clamp - is only
            // finalized after applyBuffOnAttrs above.
            if (LogHelper.diagEnabled()) {
                LogHelper.diag("DIAG: final attrs ship=" + this.getClass().getSimpleName()
                        + " id=" + this.getId()
                        + " level=" + this.getLevel()
                        + " HIT=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.HIT)
                        + " ATK_L=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.ATK_L)
                        + " DEF=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.DEF)
                        + " DODGE=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.DODGE)
                        + " MOV=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.MOV)
                        + " HP=" + this.shipAttrs.getAttrsBuffed(ID.Attrs.HP)
                        // Ranged attacks abort as blocked:no_valid_ammo when these
                        // run out, which looks like a broken AI in the logs.
                        + " ammoLight=" + getStateMinor(ID.M.NumAmmoLight)
                        + " grudge=" + getStateMinor(ID.M.NumGrudge));
            }

            // sync to client if requested
            if (sync) {
                this.sendSyncPacketAttrs();
            }
        }
    }

    /**
     * calc additional attributes - override in subclass
     */
    public void calcShipAttributesAdd() {
    }

    protected void updateRawAttributes() {
        BuffHelper.updateAttrsRaw(this.shipAttrs, this.getShipClass(), this.getLevel());
    }

    public void calcShipAttributesAddRaw() {
    }

    protected ItemStack createDeathEggStack() {
        return new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
    }

    public void calcShipAttributesAddEquip() {
        if (this.shipAttrs == null)
            return;

        // reset equip-related values
        this.shipAttrs.resetAttrsEquip();
        this.resetMissileData();
        this.calcShipAttributesAddEffect();
        this.setStateMinor(ID.M.DrumState, 0);
        this.setStateMinor(ID.M.LevelChunkLoader, 0);
        this.setStateMinor(ID.M.LevelFlare, 0);
        this.setStateMinor(ID.M.LevelSearchlight, 0);

        // iterate over equip slots (0-5)
        CapaShipInventory inv = this.getCapaShipInventory();
        if (inv == null)
            return;

        ShipAttributeValues equipment = ShipAttributeValues.defaults(
                ShipAttributeLayout.current(), ShipAttributeLayer.EQUIPMENT);
        for (int i = 0; i < ContainerShipInventory.EQUIP_SLOTS; i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (stack.isEmpty())
                continue;

            ResolvedShipEquipment resolved = ShipEquipmentResolver.resolveServer(stack).orElse(null);
            if (resolved == null || !isEquipmentCompatible(resolved))
                continue;

            try {
                equipment = ShipEquipmentAttributeMath.addScaled(equipment, resolved.attributes());
            } catch (RuntimeException exception) {
                reportInvalidEquipment(resolved, stack, exception);
                continue;
            }
            ShipEquipmentInternalEffects.apply(this, this, stack, resolved);
        }

        this.shipAttrs.setShipAttributes(ShipAttributeLayer.EQUIPMENT, equipment);

        // fold in equipment worn in the Curios-backed slot, if Curios is present
        if (ModList.get().isLoaded("curios")) {
            ShipCuriosIntegration.applyEquipStats(this, this);
        }

        // DIAG: equipment verification. Enabled by the debugMode config.
        // Checked before building the message: this runs on every recalculation.
        if (!this.level().isClientSide() && LogHelper.diagEnabled()) {
            StringBuilder slots = new StringBuilder();
            int equipped = 0;
            for (int i = 0; i < ContainerShipInventory.EQUIP_SLOTS; i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack.isEmpty()) {
                    continue;
                }
                equipped++;
                slots.append(slots.length() == 0 ? "" : ",").append(i).append('=')
                        .append(ForgeRegistries.ITEMS.getKey(stack.getItem()));
            }
            LogHelper.diag("DIAG: equip recalc ship=" + this.getClass().getSimpleName()
                    + " id=" + this.getId()
                    + " level=" + this.getLevel()
                    + " equipped=" + equipped
                    + " slots=[" + slots + "]"
                    + " equipATK_L=" + this.shipAttrs.getAttrsEquip(ID.Attrs.ATK_L)
                    + " equipDEF=" + this.shipAttrs.getAttrsEquip(ID.Attrs.DEF)
                    + " equipMOV=" + this.shipAttrs.getAttrsEquip(ID.Attrs.MOV)
                    + " equipHIT=" + this.shipAttrs.getAttrsEquip(ID.Attrs.HIT)
                    + " effects=" + this.AttackEffectMap.keySet());
        }
    }

    /**
     * reset attack effect map
     */
    public void calcShipAttributesAddEffect() {
        this.AttackEffectMap = new HashMap<>();
    }

    // ========== Level / Experience ==========

    /**
     * Experience required to reach the next level, derived from the current level.
     * ExpNext is never synced to the client, so any display code must derive it
     * instead of reading the stale {@code StateMinor[ID.M.ExpNext]} field.
     */
    public int getExpNextValue() {
        int expMod = ConfigHandler.expModifier();
        return StateMinor[ID.M.ShipLevel] * expMod + expMod;
    }

    public void setExpNext() {
        StateMinor[ID.M.ExpNext] = getExpNextValue();
    }

    public void addShipExp(int exp) {
        exp = (int) ((float) exp * this.shipAttrs.getAttrsBuffed(ID.Attrs.XP));

        if (!ShipLevelRules.canGainExperience(StateMinor[ID.M.ShipLevel],
                getStateFlag(ID.F.IsMarried), ConfigHandler.maxLevelUnmarried, ConfigHandler.maxLevel)) {
            return;
        }

        boolean training = exp > 0 && ShipInnateTraitsGate.trainingSupported(this);
        if (training) {
            var remainder = new TrainingRemainder(getPersistentData().getInt(TrainingRemainder.KEY));
            var award = ShipInnateTraits.trainingAward(exp, remainder);
            exp = award.experience();
            getPersistentData().putInt(TrainingRemainder.KEY, award.remainder().fifths());
        }

        // a ship that was never restored from NBT still carries ExpNext == 0,
        // which would let any gain skip a level
        if (StateMinor[ID.M.ExpNext] <= 0) {
            setExpNext();
        }

        StateMinor[ID.M.ExpCurrent] = training
                ? (int) Math.min(Integer.MAX_VALUE, (long) StateMinor[ID.M.ExpCurrent] + exp)
                : StateMinor[ID.M.ExpCurrent] + exp;

        // a single gain can cover more than one level, and leftover experience
        // above the new threshold must level the ship again instead of sitting
        // in the bar until the next gain
        boolean leveledUp = false;
        while (StateMinor[ID.M.ExpCurrent] >= StateMinor[ID.M.ExpNext]
                && ShipLevelRules.canGainExperience(StateMinor[ID.M.ShipLevel],
                        getStateFlag(ID.F.IsMarried), ConfigHandler.maxLevelUnmarried,
                        ConfigHandler.maxLevel)) {
            StateMinor[ID.M.ExpCurrent] -= StateMinor[ID.M.ExpNext];
            setShipLevel(++StateMinor[ID.M.ShipLevel], true);
            setExpNext();
            leveledUp = true;
        }

        if (leveledUp) {
            if (this.random.nextInt(4) == 0) {
                this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                        SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), 0.75F, 1F);
            } else {
                this.playVoice(ModSounds.SHIP_LEVEL.get(), 0.75F, 1F);
            }
        }
    }

    public void setShipLevel(int par1, boolean update) {
        if (ShipLevelRules.acceptsLevel(par1, ConfigHandler.maxLevel)) {
            StateMinor[ID.M.ShipLevel] = par1;
        }
        if (update) {
            this.calcShipAttributes(31, true);
            this.setHealth(this.getMaxHealth());
        }
    }

    /** Returns the configured natural level cap for this ship's marriage state. */
    public int getShipLevelCap() {
        return ShipLevelRules.naturalLevelCap(getStateFlag(ID.F.IsMarried),
                ConfigHandler.maxLevelUnmarried, ConfigHandler.maxLevel);
    }

    // ========== Combat Methods ==========

    @Override
    public boolean doHurtTarget(Entity target) {
        float atk = getAttackBaseDamage(0, target);
        addShipExp(ConfigHandler.expGain[0]);
        decrMorale(0);
        setCombatTick(this.tickCount);
        if (com.lulan.shincolle.ai.ShipClassAttackGate.carrierMelee(this, target, atk)) {
            applyEmotesReaction(3);
            if (ConfigHandler.canFlare()) flareTarget(target);
            return true;
        }
        triggerAttackAnimation();

        boolean isTargetHurt = target.hurt(this.damageSources().mobAttack(this), atk);

        if (isTargetHurt) {
            applyEmotesReaction(3);
            ShipSkillAttackGate.ordinaryHit(this, target, 0);
            applyParticleAtTarget(0, target);
            ShipOnHitEffects.dispatch(this, target, atk);
        }

        return isTargetHurt;
    }

    @Override
    public boolean attackEntityWithAmmo(Entity target) {
        int ammoBefore = this.StateMinor[ID.M.NumAmmoLight];
        if (!decrAmmoNum(0, this.getAmmoConsumption())) {
            LogHelper.debug("DEBUG: light attack: " + this + " -> " + target
                    + " BLOCKED: insufficient light ammo (have=" + ammoBefore
                    + " need=" + this.getAmmoConsumption() + ")");
            return false;
        }
        LogHelper.debug("DEBUG: light attack: " + this + " -> " + target
                + " ammo " + ammoBefore + " -> " + this.StateMinor[ID.M.NumAmmoLight]
                + " (consumed " + this.getAmmoConsumption() + ")");

        // consume resources first (always consumed even on miss)
        addShipExp(ConfigHandler.expGain[1]);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[0]);
        decrMorale(1);
        setCombatTick(this.tickCount);

        if (com.lulan.shincolle.ai.ShipClassAttackGate.lightMissile(this, target)) {
            applyEmotesReaction(3);
            if (ConfigHandler.canFlare()) flareTarget(target);
            return true;
        }

        float atk = getAttackBaseDamage(1, target);

        // calc distance for miss rate
        float dist = (float) Math.sqrt(this.distanceToSqr(target));

        // apply combat rate (miss/crit/dhit/thit)
        atk = CombatHelper.applyCombatRateToDamage(this, target, true, dist, atk);

        // play attack sound
        applySoundAtAttacker(1, target);
        applyParticleAtAttacker(1, target, target);

        // if missed (damage is 0), still return true (attack was attempted)
        if (atk <= 0F) {
            LogHelper.debug("DEBUG: light attack: " + this + " -> " + target + " result: MISS (0 dmg after combat rate)");
            return true;
        }

        // check friendly fire - set damage to 0 but still animate
        if (CombatHelper.isFriendlyFire(this, target)) {
            LogHelper.debug("DEBUG: light attack: " + this + " -> " + target
                    + " atk=" + atk + " zeroed: friendly fire");
            atk = 0F;
        }

        // apply player damage cap
        float atkBeforeCap = atk;
        atk = CombatHelper.applyDamageReduceOnPlayer(target, atk);
        if (atk != atkBeforeCap) {
            LogHelper.debug("DEBUG: light attack: " + this + " -> " + target
                    + " player damage cap applied: " + atkBeforeCap + " -> " + atk);
        }

        if (atk <= 0F) {
            LogHelper.debug("DEBUG: light attack: " + this + " -> " + target + " result: zero damage after friendly-fire/cap checks");
            return true;
        }

        // direct damage for light attack (projectile type)
        float targetHpBefore = target instanceof LivingEntity le ? le.getHealth() : -1F;
        boolean isTargetHurt = target.hurt(this.damageSources().mobProjectile(this, this), atk);
        float targetHpAfter = target instanceof LivingEntity le2 ? le2.getHealth() : -1F;
        if (isTargetHurt) {
            ShipSkillAttackGate.ordinaryHit(this, target, 1);
            applyParticleAtTarget(1, target);
        }
        LogHelper.debug("DEBUG: light attack: " + this + " -> " + target
                + " dealt atk=" + atk + " hurtAccepted=" + isTargetHurt
                + " targetHP " + targetHpBefore + " -> " + targetHpAfter);

        if (isTargetHurt) {
            applyEmotesReaction(3);

            ShipOnHitEffects.dispatch(this, target, atk);
            applyAttackPostMotion(1, target, true, atk);
        }

        return isTargetHurt;
    }

    @Override
    public boolean attackEntityWithHeavyAmmo(Entity target) {
        if (RuBurstAttackGate.supported(this)) return RuBurstAttackGate.start(this, target);
        if (ShipSkillAttackGate.running(this)) return false;
        if (ShipSkillAttackGate.supported(this)) {
            // The skill gate decides before the shot is charged: a refused gate (for example
            // the manual heavy skill used from a mount) must spend no ammo, grudge or morale.
            if (!ShipSkillAttackGate.heavy(this, target)) return false;
            if (!decrAmmoNum(1, this.getAmmoConsumption())) {
                // Lost the race for ammo after the sequence started; leave no running skill.
                ShipSkillAttackGate.cancel(this);
                return false;
            }
            addShipExp(ConfigHandler.expGain[2]);
            decrGrudgeNum(ConfigHandler.consumeGrudgeAction[1]);
            decrMorale(2);
            setCombatTick(this.tickCount);
            applyEmotesReaction(3);
            flareTarget(target);
            return true;
        }
        if (!decrAmmoNum(1, this.getAmmoConsumption()))
            return false;

        addShipExp(ConfigHandler.expGain[2]);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[1]);
        decrMorale(2);
        setCombatTick(this.tickCount);

        float atk = getAttackBaseDamage(2, target);

        // play attack sound
        applySoundAtAttacker(2, target);
        applyParticleAtAttacker(2, target, target);

        if (launchHeavyEntity(target)) {
            applyParticleAtTarget(2, target);
            applyEmotesReaction(3);
            if (ConfigHandler.canFlare()) flareTarget(target);
            return true;
        }

        // target position: x and z are doubles, the height stays a float
        double tarX = target.getX();
        float tarY = (float) target.getY();
        double tarZ = target.getZ();

        // heavy shots can miss their aim point (the AoE splash at onImpact
        // still rolls its own hit/crit independently) - on a miss, offset the
        // impact point instead of guaranteeing a dead-on hit every time.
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
        summonMissile(2, atk, tarX, tarY, tarZ, target.getBbHeight());

        applyEmotesReaction(3);

        return true;
    }

    /**
     * A hull whose heavy cannon shot is not the shared missile launches its own projectile here.
     *
     * @return true if the shot was launched; the caller has already charged for it
     */
    protected boolean launchHeavyEntity(Entity target) {
        return false;
    }

    /**
     * Spawn a missile entity targeting the given position
     */
    public void summonMissile(int attackType, float atk, double tarX, float tarY, double tarZ, float targetHeight) {
        if (com.lulan.shincolle.ai.ShipClassAttackGate.dualMissiles(this, attackType, atk, tarX, tarY, tarZ, targetHeight)) return;
        float launchPos = (float) this.getY() + this.getBbHeight() * 0.5F;
        int moveType = CombatHelper.calcMissileMoveType(this, tarY, attackType);
        if (moveType == 0) {
            launchPos = (float) this.getY() + this.getBbHeight() * 0.3F;
        }

        MissileData md = this.getMissileData(attackType);
        EntityAbyssMissile missile = new EntityAbyssMissile(
                ModEntities.ABYSS_MISSILE.get(), this.level());
        missile.initMissile(this, md.type, moveType,
                atk, 0.15F, launchPos,
                tarX, tarY + targetHeight * 0.1F, tarZ,
                140, 0.25F, md.vel0, md.accY1, md.accY2);
        this.level().addFreshEntity(missile);
    }

    /** The deliberate hammer action keeps the normal virtual hurt chain, but not the owner's damage cap. */
    public boolean dismantleWithHammer(Player player) {
        return this.hurt(new DismantlingDamageSource(player), this.getMaxHealth() * 1.1F);
    }

    /** An action-local marker with the same damage type and attribution as the ordinary player attack. */
    private static final class DismantlingDamageSource extends DamageSource {
        DismantlingDamageSource(Player player) {
            super(player.damageSources().playerAttack(player).typeHolder(), player);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (this.level().isClientSide())
            return false;

        if (source.is(DamageTypes.GENERIC_KILL))
            return super.hurt(source, amount);

        // spell damage from the owner or an ally never reaches this ship, so it also
        // leaves no revenge target, stand-up or morale loss behind
        if (com.lulan.shincolle.handler.AllySpellDamageGuard.shouldBlock(source, this))
            return false;

        boolean checkDEF = true;

        // randomize sensitive body (10% chance)
        if (this.random.nextInt(10) == 0)
            randomSensitiveBody();

        // damage disabled: immune sources
        if (source == this.damageSources().inWall() || source == this.damageSources().starve()
                || source == this.damageSources().cactus() || source == this.damageSources().fall()) {
            return false;
        }
        // magic/dragonBreath: bypass all DEF/dodge/resist/light/repair goddess
        else if (source.is(DamageTypes.MAGIC)
                || source.is(DamageTypes.DRAGON_BREATH)) {
            // ignore tiny magic damage (< 1% max HP)
            if (amount < this.getMaxHealth() * 0.01F)
                return false;

            this.setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, true);
            return super.hurt(source, amount);
        }
        // out of world: rescue teleport
        else if (source == this.damageSources().fellOutOfWorld()) {
            standAfterDamage();
            this.stopRiding();
            this.teleportTo(this.getX(), 4D, this.getZ());
            return false;
        }

        // check if attacker is a potion source → recalculate damage, bypass DEF
        float potionAtk = BuffHelper.getPotionDamage(this, source, amount);
        if (potionAtk > 0F) {
            amount = potionAtk;
            checkDEF = false;
        }

        // owner damage bypass: skip DEF, dodge, friendly fire, SvS, resist, light
        if (source.getEntity() instanceof Player &&
                TeamHelper.checkSameOwner(source.getEntity(), this)) {
            standAfterDamage();
            this.setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, true);
            return super.hurt(source, source instanceof DismantlingDamageSource
                    ? amount : Math.min(amount, OWNER_ACCIDENTAL_DAMAGE_LIMIT));
        }

        // invulnerable check (Repair Goddess immunity timer)
        if (this.isInvulnerableTo(source)) {
            return false;
        }

        if (source.getEntity() != null) {
            Entity attacker = source.getEntity();

            // self damage immunity
            if (attacker.equals(this)) {
                standAfterDamage();
                return false;
            }

            // friendly fire check (player attacker + config)
            if (attacker instanceof Player) {
                if (!ConfigHandler.friendlyFire()) {
                    return false;
                }
            }

            // dodge calculation
            float distSq = (float) this.distanceToSqr(attacker);
            if (CombatHelper.canDodge(this, distSq)) {
                return false;
            }

            // DEF calculation (skipped for potion damage)
            float reducedAtk = amount;
            if (checkDEF) {
                reducedAtk = CombatHelper.applyDamageReduceByDEF(this.random, this.shipAttrs, reducedAtk);
            }

            // ship vs ship config damage scaling (friendly ships only)
            reducedAtk = CombatHelper.applyShipVsShipDamage(reducedAtk, attacker, this);

            // resist potion modifier
            reducedAtk = BuffHelper.applyBuffOnDamageByResist(this, source, reducedAtk);

            // light / night vision modifier (ship vs ship only)
            reducedAtk = BuffHelper.applyBuffOnDamageByLight(this, source, reducedAtk);

            // minimum damage clamp
            if (reducedAtk < 1F && reducedAtk > 0F)
                reducedAtk = 1F;
            else if (reducedAtk <= 0F)
                reducedAtk = 0F;

            // cancel sitting
            standAfterDamage();

            this.setEntityRevengeTarget(attacker);
            this.setEntityRevengeTime();

            // repair goddess check: if damage would kill or leave at 1 HP
            if (reducedAtk >= (this.getHealth() - 1F)) {
                if (tryRepairGoddess()) {
                    return false;
                }
            }

            // morale penalty
            decrMorale(5);
            setCombatTick(this.tickCount);

            // hit cosmetics (20% chance)
            if (this.random.nextInt(5) == 0) {
                applyEmotesReaction(2);
            }

            // set hurt face
            this.setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, true);

            return super.hurt(source, reducedAtk);
        }

        // attackerless damage (fire, lightning, etc.) with no special source: ignored
        return false;
    }

    /**
     * Check inventory for a Repair Goddess item.
     * If found, consume it, restore HP to max, and set immunity timer.
     * Uses decrSupplies(8) to search entire inventory (not just equip slots).
     *
     * @return true if a Repair Goddess was consumed and death was prevented
     */
    private boolean tryRepairGoddess() {
        if (this.decrSupplies(8)) {
            this.setHealth(this.getMaxHealth());
            this.StateTimer[ID.T.ImmuneTime] = 120;
            if (this.deathCuriosSnapshot != null) {
                List<ItemStack> overflow;
                if (ModList.get().isLoaded("curios")) {
                    overflow = ShipCuriosIntegration.loadEquippedWithOverflow(this, this.deathCuriosSnapshot);
                } else {
                    overflow = new ArrayList<>();
                    for (int i = 0; i < this.deathCuriosSnapshot.size(); i++) {
                        ItemStack stack = ItemStack.of(this.deathCuriosSnapshot.getCompound(i));
                        if (!stack.isEmpty()) overflow.add(stack);
                    }
                }
                for (ItemStack stack : overflow) {
                    this.level().addFreshEntity(new ItemEntity(this.level(),
                            this.getX(), this.getY(), this.getZ(), stack));
                }
                this.deathCuriosSnapshot = null;
            }
            ModNetworking.sendToAllTracking(new S2CSpawnParticlePacket(
                    com.lulan.shincolle.network.ParticlePacketRoute.REPAIR_GODDESS_TYPE,
                    this.getId(), null), this);
            return true;
        }
        return false;
    }

    /**
     * get base attack damage. type: 0=melee, 1=light, 2=heavy, 3=light air, 4=heavy
     * air
     */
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
            case 2 -> // heavy cannon
                    this.shipAttrs.getAttackDamageHeavy();
            case 3 -> // light aircraft
                    this.shipAttrs.getAttackDamageAir();
            case 4 -> // heavy aircraft
                    this.shipAttrs.getAttackDamageAirHeavy();
            default -> // melee
                    this.shipAttrs.getAttackDamage() * 0.125F;
        };
    }

    /**
     * decr morale value, type: 0:melee, 1:light, 2:heavy, 3:light air, 4:light
     * heavy, 5:damaged
     */
    public void decrMorale(int type) {
        switch (type) {
            case 0 -> this.addMorale(-2);
            case 1 -> this.addMorale(-4);
            case 2 -> this.addMorale(-6);
            case 3 -> this.addMorale(-6);
            case 4 -> this.addMorale(-8);
            case 5 -> this.addMorale(-5);
        }
    }

    /**
     * decr ammo, type: 0:light, 1:heavy. Refills from inventory items if needed.
     */
    public boolean decrAmmoNum(int type, int amount) {
        int ammoType = ID.M.NumAmmoLight;
        boolean useItem = !hasAmmoLight();
        float modAmmo = this.shipAttrs != null ? this.shipAttrs.getAttrsBuffed(ID.Attrs.AMMO) : 1F;

        if (type == 1) {
            ammoType = ID.M.NumAmmoHeavy;
            useItem = !hasAmmoHeavy();
        }

        // first check: try to refill from inventory if ammo low
        if (StateMinor[ammoType] <= amount || useItem) {
            int addAmmo = 0;

            if (ammoType == ID.M.NumAmmoLight) {
                // try single light ammo item first
                if (decrSupplies(0)) {
                    addAmmo = (int) (Values.N.BaseLightAmmo * modAmmo);
                }
                // try light ammo container (gives 9x)
                else if (decrSupplies(2)) {
                    addAmmo = (int) (Values.N.BaseLightAmmo * 9 * modAmmo);
                }
            } else {
                // try single heavy ammo item first
                if (decrSupplies(1)) {
                    addAmmo = (int) (Values.N.BaseHeavyAmmo * modAmmo);
                }
                // try heavy ammo container (gives 9x)
                else if (decrSupplies(3)) {
                    addAmmo = (int) (Values.N.BaseHeavyAmmo * 9 * modAmmo);
                }
            }

            if (ConfigHandler.easyMode()) {
                addAmmo *= 10;
            }

            StateMinor[ammoType] += addAmmo;
        }

        // second check: consume ammo
        if (StateMinor[ammoType] < amount) {
            return false;
        } else {
            StateMinor[ammoType] -= amount;
            return true;
        }
    }

    /**
     * Load ammo from inventory proactively (called by updateConsumeItem). type:
     * 0=light, 1=heavy
     */
    public void loadAmmoFromInventory(int type) {
        // simply delegate to decrAmmoNum with amount=0 to trigger refill logic
        decrAmmoNum(type, 0);
    }

    /**
     * consume grudge with buff and item calculation
     */
    public void decrGrudgeNum(int value) {
        // get grudge magnification from buffs
        float modGrudge = 1F;
        if (this.shipAttrs != null) {
            modGrudge = this.shipAttrs.getAttrsBuffed(ID.Attrs.GRUDGE);
            if (modGrudge <= 0F)
                modGrudge = 1F;
        }

        // if grudge--, check buff: hunger (potion effect increases consumption)
        if (value > 0) {
            int level = 0;
            MobEffectInstance hunger = this.getEffect(MobEffects.HUNGER);
            if (hunger != null)
                level = hunger.getAmplifier() + 1;
            value = (int) ((float) value * (1F + level * 2F));
            float scaled = (float) (value * ConfigHandler.grudgeConsumptionScale + this.grudgeCarry);
            value = (int) scaled;
            this.grudgeCarry = scaled - value;
        }
        // if grudge++, apply grudge modifier
        else if (value < 0) {
            value = (int) ((float) value * modGrudge);
        }

        // consume grudge
        if (!getStateFlag(ID.F.NoFuel)) {
            this.addGrudge(-value);
        }

        // auto-refuel: eat grudge items from inventory when grudge reaches 0
        if (this.getGrudge() <= 0) {
            // try grudge item first
            if (decrSupplies(4)) {
                if (ConfigHandler.easyMode()) {
                    this.addGrudge((int) (Values.N.BaseGrudge * 10F * modGrudge));
                } else {
                    this.addGrudge((int) (Values.N.BaseGrudge * modGrudge));
                }
            }
            // try grudge block
            else if (decrSupplies(5)) {
                if (ConfigHandler.easyMode()) {
                    this.addGrudge((int) (Values.N.BaseGrudge * 90F * modGrudge));
                } else {
                    this.addGrudge((int) (Values.N.BaseGrudge * 9F * modGrudge));
                }
            }
        }

        // update fuel state
        if (StateMinor[ID.M.NumGrudge] <= 0) {
            if (!getStateFlag(ID.F.NoFuel)) {
                setStateFlag(ID.F.NoFuel, true);
            }
        } else {
            if (getStateFlag(ID.F.NoFuel)) {
                setStateFlag(ID.F.NoFuel, false);
            }
        }

        // Never mutate GoalSelector from a goal tick. The refresh is applied
        // at the end of the server AI step.
        updateFuelStateByAITaskPresence();
    }

    private void updateFuelStateByAITaskPresence() {
        if (this.level().isClientSide()) {
            return;
        }

        boolean noFuel = this.getStateFlag(ID.F.NoFuel);
        boolean hasGoals = !this.goalSelector.getAvailableGoals().isEmpty();
        boolean hasTargetGoals = !this.targetSelector.getAvailableGoals().isEmpty();

        if (!hasGoals || !hasTargetGoals || !Boolean.valueOf(noFuel).equals(this.lastObservedNoFuel)) {
            this.fuelAiRefreshPending = true;
        }
    }

    private boolean isEquipmentCompatible(ResolvedShipEquipment equipment) {
        boolean cannon = equipment.isCompatibleWith(ResolvedShipEquipment.CANNON_COMPATIBILITY);
        boolean aircraft = equipment.isCompatibleWith(ResolvedShipEquipment.AIRCRAFT_COMPATIBILITY);
        int shipType = this.getEquipType();
        if (shipType == 2 || (cannon && aircraft)) {
            return true;
        }
        if (cannon) {
            return shipType == 1;
        }
        if (aircraft) {
            return shipType == 3;
        }
        return shipType == 0;
    }

    private static void reportInvalidEquipment(ResolvedShipEquipment equipment, ItemStack stack,
                                               RuntimeException exception) {
        CompoundTag tag = stack.getTag();
        int variant = tag == null ? 0 : tag.getInt(ShipEquipmentResolver.EQUIP_META_TAG);
        String source = equipment.definitionId().map(ResourceLocation::toString)
                .orElseGet(() -> equipment.providerId().map(ResourceLocation::toString).orElse("item"));
        String key = source + "#" + stack.getItem() + "#" + variant;
        if (REPORTED_INVALID_EQUIPMENT.add(key)) {
            ShinColle.LOGGER.warn("Ignoring invalid ship equipment contribution {} item {} variant {}: {}",
                    source, stack.getItem(), variant, exception.toString());
        }
    }

    static void addFiniteEquipmentContribution(float[] target, float[] contribution) {
        if (target.length != Attrs.AttrsLength || contribution.length != Attrs.AttrsLength) {
            throw new IllegalArgumentException("Equipment contribution must contain exactly "
                    + Attrs.AttrsLength + " legacy attributes");
        }
        float[] combined = target.clone();
        for (int index = 0; index < Attrs.AttrsLength; index++) {
            combined[index] += contribution[index];
            if (!Float.isFinite(combined[index])) {
                throw new IllegalArgumentException("equipment sum is non-finite at legacy index " + index);
            }
        }
        System.arraycopy(combined, 0, target, 0, Attrs.AttrsLength);
    }

    private static void applyFiniteEquipmentScale(float[] values, int attributeIndex, int scaleIndex,
                                                  ResourceLocation attributeId) {
        double scale = ConfigHandler.scaleShip[scaleIndex];
        applyFiniteEquipmentScale(values, attributeIndex, scale, attributeId);
    }

    static boolean applyFiniteEquipmentScale(float[] values, int attributeIndex, double scale,
                                             ResourceLocation attributeId) {
        double candidate = values[attributeIndex] * scale;
        if (Double.isFinite(candidate) && candidate <= Float.MAX_VALUE && candidate >= -Float.MAX_VALUE) {
            values[attributeIndex] = (float) candidate;
            return true;
        }
        String key = attributeId + "#" + Double.toString(scale);
        if (REPORTED_INVALID_EQUIPMENT_SCALE.add(key)) {
            ShinColle.LOGGER.warn("Ignoring non-finite equipment scale result for {} with scale {}",
                    attributeId, scale);
        }
        return false;
    }

    private void applyPendingFuelAiRefresh() {
        if (!this.fuelAiRefreshPending) {
            return;
        }
        this.fuelAiRefreshPending = false;

        boolean noFuel = this.getStateFlag(ID.F.NoFuel);
        boolean hasGoals = !this.goalSelector.getAvailableGoals().isEmpty();
        boolean hasTargetGoals = !this.targetSelector.getAvailableGoals().isEmpty();

        applyNewFuelTransition(noFuel, hasGoals && hasTargetGoals);
    }

    /**
     * NEW keeps every goal registered while out of fuel; ShipActionGate stops them. The
     * one-shot effects of running dry happen once, when the fuel state changes.
     */
    private void applyNewFuelTransition(boolean noFuel, boolean goalsRegistered) {
        Boolean previous = this.lastObservedNoFuel;
        this.lastObservedNoFuel = noFuel;
        if (!goalsRegistered) {
            clearAITasks();
            clearAITargetTasks();
            setAIList();
            setAITargetList();
            if (this.getVehicle() instanceof BasicEntityMount mount) {
                mount.clearAITasks();
                mount.setAIList();
            }
        }
        if (Boolean.valueOf(noFuel).equals(previous) || (previous == null && !noFuel)) {
            return;
        }
        if (noFuel) {
            this.applyCommandState(new CommandIssuer.Ship(ShipTransitionReason.NO_FUEL),
                    new CommandStateOp.ClearManualAttack());
            this.setMorale(0);
            this.getNavigation().stop();
            this.setDeltaMovement(Vec3.ZERO);
            this.setTarget(null);
            this.setEntityTarget(null);
            if (this.getVehicle() instanceof BasicEntityMount mount) {
                mount.getNavigation().stop();
            }
        }
        sendSyncPacketEmotion();
    }

    /**
     * Find item in inventory (excluding equipment slots), respecting page
     * boundaries.
     *
     * @param target item to search for
     * @return slot index or -1 if not found
     */
    public int findItemInSlot(ItemStack target) {
        int startSlot = ContainerShipInventory.EQUIP_SLOTS; // skip equipment slots (0-5)
        int maxSlot = this.itemHandler.getSlots();

        // respect inventory page size boundaries
        int pageSize = getInventoryPageSize();
        // page 2 = all slots
        maxSlot = switch (pageSize) {
            case 0 -> Math.min(maxSlot, startSlot + 18);
            case 1 -> Math.min(maxSlot, startSlot + 36);
            default -> maxSlot;
        };

        for (int i = startSlot; i < maxSlot; i++) {
            ItemStack stack = this.itemHandler.getStackInSlot(i);
            // [PORT] 1.10.2 -> 1.20.1: the original compared getItemDamage() only and
            // never looked at NBT. Metadata is gone in 1.20.1 and variants became
            // separate items, so matching the item alone is the faithful equivalent.
            // Comparing tags here is stricter than the original and hides renamed or
            // NBT-tagged supplies from the ship.
            if (!stack.isEmpty() && stack.getItem() == target.getItem()) {
                return i;
            }
        }
        return -1;
    }

    /**
     * use supplies from inventory. type: 0=ammoL, 1=ammoH, 2=ammoL container,
     * 3=ammoH container,
     * 4=grudge, 5=grudge block, 6=grudge block heavy, 7=bucket, 8=goddess
     */
    public boolean decrSupplies(int type) {
        ItemStack itemType;

        switch (type) {
            case 0: // light ammo (meta 0)
                itemType = new ItemStack(ModItems.AMMO.get());
                break;
            case 1: // heavy ammo (meta 2)
                itemType = new ItemStack(ModItems.AMMO_2.get());
                break;
            case 2: // light ammo container (meta 1)
                itemType = new ItemStack(ModItems.AMMO_1.get());
                break;
            case 3: // heavy ammo container (meta 3)
                itemType = new ItemStack(ModItems.AMMO_3.get());
                break;
            case 4:
                itemType = new ItemStack(ModItems.GRUDGE.get());
                break;
            case 5:
                itemType = new ItemStack(ModBlocks.GRUDGE.get());
                break;
            case 6:
                itemType = new ItemStack(ModBlocks.GRUDGE_HEAVY.get());
                break;
            case 7:
                itemType = new ItemStack(ModItems.BUCKET_REPAIR.get());
                break;
            case 8:
                itemType = new ItemStack(ModItems.REPAIR_GODDESS.get());
                break;
            default:
                return false;
        }

        // search item in ship inventory
        int slot = findItemInSlot(itemType);
        if (slot == -1)
            return false;

        // decr item stacksize
        ItemStack getItem = this.itemHandler.getStackInSlot(slot);
        if (getItem.getCount() < 1)
            return false;

        getItem.shrink(1);
        if (getItem.isEmpty()) {
            this.itemHandler.setStackInSlot(slot, ItemStack.EMPTY);
        } else {
            // [PORT] 1.10.2 -> 1.20.1: keep legacy behavior by writing back decremented
            // stacks so inventory handlers can observe content changes.
            this.itemHandler.setStackInSlot(slot, getItem);
        }

        return true;
    }

    /**
     * auto use combat ration from inventory when morale triggers
     */
    protected void useCombatRation() {
        // try all 6 variants (COMBAT_RATION through COMBAT_RATION_5)
        int slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION.get()));
        if (slot < 0)
            slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION_1.get()));
        if (slot < 0)
            slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION_2.get()));
        if (slot < 0)
            slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION_3.get()));
        if (slot < 0)
            slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION_4.get()));
        if (slot < 0)
            slot = findItemInSlot(new ItemStack(ModItems.COMBAT_RATION_5.get()));

        if (slot >= 0) {
            ItemStack getItem = this.itemHandler.getStackInSlot(slot);

            // use full feed pipeline (morale, grudge, saturation, debuff removal, sounds)
            InteractHelper.interactFeed(this, null, getItem);

            // decr item
            getItem.shrink(1);
            if (getItem.isEmpty()) {
                this.itemHandler.setStackInSlot(slot, ItemStack.EMPTY);
            } else {
                // [PORT] 1.10.2 -> 1.20.1: write back modified stack to preserve
                // inventory update semantics used by older implementation.
                this.itemHandler.setStackInSlot(slot, getItem);
            }
        }
    }

    /**
     * check if ship has mounts
     */
    public boolean hasShipMounts() {
        return false;
    }

    /**
     * check if ship can summon mounts
     */
    public boolean canSummonMounts() {
        return (this.getStateEmotion(ID.S.State) & 1) != 0 && !this.getStateFlag(ID.F.NoFuel);
    }

    @Override
    public boolean updateSkillAttack(Entity target) {
        return false;
    }

    public void applyAttackPostMotion(int type, Entity target, boolean isTargetHurt, float atk) {
    }

    // ========== Emotion / Reaction ==========

    protected void updateEmotionState() {
        // update HP state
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

        this.shipState.emotion().updatePeriodic(ShipEmotionDecision.Policy.FRIENDLY,
                getStateFlag(ID.F.NoFuel), hpRatio, this.random::nextInt);

        if (!this.level().isClientSide()) {
            this.sendSyncPacketEmotion();
        }
    }

    /**
     * update morale over time. called every 128 ticks
     */
    protected void updateMorale() {
        int m = this.getMorale();
        // out of combat: last combat > 128 ticks ago (~6.4 sec)
        boolean outOfCombat = (this.tickCount - this.getCombatTick()) > 128;

        if (outOfCombat) {
            if (m < ID.Morale.L_Normal + 1000) {
                // recover toward 3100 (takes ~5 min from 0)
                this.setStateMinor(ID.M.Morale, m + 40);
            } else if (m > ID.Morale.L_Happy) {
                // decrease high morale slowly
                this.setStateMinor(ID.M.Morale, m - 10);
            }
        } else {
            // in combat: morale always decreases
            if (m < ID.Morale.L_Tired) {
                this.setStateMinor(ID.M.Morale, m - 11);
            } else if (m < ID.Morale.L_Normal) {
                this.setStateMinor(ID.M.Morale, m - 7);
            } else if (m < ID.Morale.L_Happy) {
                this.setStateMinor(ID.M.Morale, m - 5);
            } else {
                this.setStateMinor(ID.M.Morale, m - 11);
            }
        }
    }

    /**
     * Apply emotes reaction.
     * type: 0=normal, 1=stranger, 2=damaged, 3=attack, 4=idle, 5=command, 6=shock
     */
    public void applyEmotesReaction(int type) {
        ShipEmotionDecision.Reaction reaction = this.shipState.emotion().tryReaction(
                ShipEmotionDecision.Policy.FRIENDLY, type, this.random::nextInt);
        switch (reaction) {
            case NORMAL -> this.reactionNormal();
            case STRANGER -> this.reactionStranger();
            case DAMAGED -> this.reactionDamaged();
            case ATTACK -> this.reactionAttack();
            case IDLE -> this.reactionIdle();
            case COMMAND -> this.reactionCommand();
            case SHOCK -> this.reactionShock();
            case NONE -> {
                // No reaction was selected by the pure trigger decision.
            }
        }
    }

    /**
     * play sound at attacker position. type: 0=light,1=heavy_near,2=heavy_far
     * <p>
     * Light cannon uses SHIP_LASER at 25% volume (upstream EntityBattleshipRe:
     * {@code playSound(ModSounds.SHIP_LASER, volumeFire * 0.25F, ...)}) rather
     * than the full-volume SHIP_FIRELIGHT - the quieter laser sound is what
     * distinguishes a light cannon shot from a heavy one in the original.
     */
    public void applySoundAtAttacker(int type, Entity target) {
        if (ShipSkillAttackGate.ordinarySound(this, type)) return;
        if (!this.level().isClientSide()) {
            SoundEvent sound = switch (type) {
                case 1 -> ModSounds.SHIP_LASER.get();
                case 2 -> ModSounds.SHIP_FIREHEAVY.get();
                default -> ModSounds.SHIP_HIT.get();
            };
            float volume = type == 1
                    ? (float) ConfigHandler.volumeAttack() * 0.25F
                    : (float) ConfigHandler.volumeAttack();
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    sound, this.getSoundSource(), volume, this.getVoicePitch() * 0.85F);

            if (this.random.nextInt(8) == 0) {
                this.playVoice(this.getCustomSound(1, this), this.getSoundVolume(), this.getVoicePitch());
            }
        }
    }

    /**
     * get custom sound for this entity. type index varies by entity
     */
    public SoundEvent getCustomSound(int type, BasicEntityShip ship) {
        SoundEvent sound = ModSounds.getCustomSound(type, ship.getShipClass(), ship.getRandom());
        return sound != null ? sound : SoundEvents.GENERIC_HURT;
    }

    /**
     * mark target with flare for visibility
     */
    public void flareTarget(Entity target) {
        if (target != null && !this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CReactPacket.flareEffect(Mth.floor(target.getX()), Mth.floor(target.getY()), Mth.floor(target.getZ())),
                    this);
        }
    }

    /**
     * mark target with flare (position variant)
     */
    public void flareTarget(BlockPos target) {
        if (target != null && !this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CReactPacket.flareEffect(target.getX(), target.getY(), target.getZ()),
                    this);
        }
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

    /**
     * randomize sensitive body part
     */
    public void randomSensitiveBody() {
        this.setStateMinor(ID.M.SensBody, this.random.nextInt(11));
    }

    // ========== Reset Missile Data ==========

    public void resetMissileData() {
        this.MissileData = new MissileData[5];
        for (int i = 0; i < 5; i++) {
            this.MissileData[i] = new MissileData();
        }
    }

    // ========== Network Sync ==========

    /**
     * Send full misc state sync (minor + emotion + flags) to all tracking clients.
     */
    public void sendSyncPacketAll() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncAllMisc(this), this);
        }
    }

    /**
     * Send attribute layers sync to all tracking clients.
     */
    public void sendSyncPacketAttrs() {
        if (!this.level().isClientSide()) {
            int fieldMask = S2CEntitySyncPacket.attributeFieldMask(this);
            S2CEntitySyncPacket packet = S2CEntitySyncPacket.syncAttrs(this);
            ModNetworking.sendToAllTracking(packet, this);
            S2CEntitySyncPacket.clearSyncedAttributeFlags(this, fieldMask);
        }
    }

    /**
     * Send minor states sync to all tracking clients.
     */
    public void sendSyncPacketMinor() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncMinor(this), this);
        }
    }

    /**
     * Send emotion/model state sync to all tracking clients.
     */
    public void sendSyncPacketEmotion() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncEmotion(this), this);
        }
    }

    /**
     * Send rider list sync to all tracking clients.
     */
    public void sendSyncPacketRiders() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncRiders(this), this);
        }
    }

    /**
     * Send flags sync to all tracking clients.
     */
    public void sendSyncPacketFlags() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncFlags(this), this);
        }
    }

    /**
     * Send formation sync to all tracking clients.
     */
    public void sendSyncPacketFormation() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncFormation(this), this);
        }
    }

    /**
     * Send guard position sync to all tracking clients.
     */
    public void sendSyncPacketGuard() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncGuard(this), this);
        }
    }

    /**
     * Send ID fields sync to all tracking clients.
     */
    public void sendSyncPacketID() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncID(this), this);
        }
    }

    /**
     * Send timer sync to all tracking clients.
     */
    public void sendSyncPacketTimer() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncTimer(this), this);
        }
    }

    /**
     * Send unit name sync to all tracking clients.
     */
    public void sendSyncPacketUnitName() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncUnitName(this), this);
        }
    }

    /**
     * Send buff map sync to all tracking clients.
     */
    public void sendSyncPacketBuffmap() {
        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    S2CEntitySyncPacket.syncBuffMap(this), this);
        }
    }

    /**
     * Client-side: send a sync request to the server.
     * type: 0=model sync, 1=unit name, 2=buff map
     */
    public void sendSyncRequest(int type) {
        if (this.level().isClientSide()) {
            switch (type) {
                case 0:
                    ModNetworking.sendToServer(
                            new C2SInputPacket(C2SInputPacket.Request_SyncModel, this.getId()));
                    break;
                case 1:
                    ModNetworking.sendToServer(
                            new C2SInputPacket(C2SInputPacket.Request_UnitName, this.getId()));
                    break;
                case 2:
                    ModNetworking.sendToServer(
                            new C2SInputPacket(C2SInputPacket.Request_Buffmap, this.getId()));
                    break;
            }
        }
    }

    // ========== IShipNavigator Implementation ==========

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

    public float getAiMoveSpeed() {
        return getMoveSpeed();
    }

    // ========== IShipFlags Implementation ==========

    @Override
    public int getStateMinor(int id) {
        return this.shipState.getMinor(id);
    }

    @Override
    public void setStateMinor(int id, int par1) {
        switch (id) {
            case ID.M.Morale:
                if (par1 < 0)
                    par1 = 0;
                break;
            case ID.M.CraneState:
                if (par1 > 0) {
                    if (getStateTimer(ID.T.CrandDelay) > 0)
                        return;
                    else
                        setStateTimer(ID.T.CrandDelay, 20);
                }
                break;
        }
        this.shipState.setMinor(id, par1);
        if (id == ID.M.FormatType || id == ID.M.FormatPos) this.formationState.invalidate();
    }

    @Override
    public boolean getStateFlag(int flag) {
        if (flag == ID.F.NoFuel && (this.isDeadOrDying() || this.deathTime > 0))
            return true;
        return this.shipState.getFlag(flag);
    }

    @Override
    public void setStateFlag(int id, boolean par1) {
        this.shipState.setFlag(id, par1);

        if (!this.level().isClientSide()) {
            if (id == ID.F.UseMelee) {
                // Rebuilding would throw away the running goals' state.
                if (par1) addMeleeGoalIfMissing();
            } else if (id == ID.F.PassiveAI && this.targetAuthorityGoal == null) {
                // the target authority reads the flag itself
                clearAITargetTasks();
                setAITargetList();
            }
        }
    }

    /** Partial goal registration may still lack the melee executor. */
    private void addMeleeGoalIfMissing() {
        var goals = this.goalSelector.getAvailableGoals();
        if (goals.isEmpty()) return;
        for (var wrapped : goals) {
            if (wrapped.getGoal() instanceof ShipAttackOnCollideGoal) {
                return;
            }
        }
        this.goalSelector.addGoal(15, new ShipAttackOnCollideGoal(this, 1.0D));
    }

    @Override
    public void setUpdateFlag(int id, boolean par1) {
        this.shipState.setUpdateFlag(id, par1);
    }

    @Override
    public boolean getUpdateFlag(int id) {
        return this.shipState.getUpdateFlag(id);
    }

    // ========== IShipEmotion Implementation ==========

    @Override
    public int getStateEmotion(int id) {
        return this.shipState.getEmotion(id);
    }

    @Override
    public void setStateEmotion(int id, int value, boolean sync) {
        this.shipState.setEmotion(id, value);
        if (sync && !this.level().isClientSide()) {
            this.sendSyncPacketEmotion();
        }
    }

    /** Appearance-state bits that have no visible effect on this ship and must not stay set. */
    public int getHiddenAppearanceBits() {
        return 0;
    }

    /** Whether the appearance toggle for {@code bit} may be shown and changed. */
    public boolean isAppearanceBitToggleable(int bit) {
        return bit >= 0 && bit < Mth.clamp(getStateMinor(ID.M.NumState), 0, 16)
                && (getHiddenAppearanceBits() & (1 << bit)) == 0;
    }

    @Override
    public int getStateTimer(int id) {
        return this.shipState.getTimer(id);
    }

    @Override
    public void setStateTimer(int id, int value) {
        this.shipState.setTimer(id, value);
    }

    @Override
    public int getFaceTick() {
        return this.StateTimer[ID.T.FaceTime];
    }

    @Override
    public void setFaceTick(int par1) {
        this.StateTimer[ID.T.FaceTime] = par1;
    }

    @Override
    public int getHeadTiltTick() {
        return this.StateTimer[ID.T.HeadTilt];
    }

    @Override
    public void setHeadTiltTick(int par1) {
        this.StateTimer[ID.T.HeadTilt] = par1;
    }

    @Override
    public int getAttackTick() {
        return this.StateTimer[ID.T.AttackTime];
    }

    @Override
    public void setAttackTick(int par1) {
        this.StateTimer[ID.T.AttackTime] = par1;
    }

    @Override
    public int getAttackTick2() {
        return this.StateTimer[ID.T.AttackTime2];
    }

    @Override
    public void setAttackTick2(int par1) {
        this.StateTimer[ID.T.AttackTime2] = par1;
    }

    @Override
    public int getDeathTick() {
        return this.deathTime;
    }

    @Override
    public void setDeathTick(int par1) {
        this.deathTime = par1;
    }

    @Override
    public float getModelRotate(int par1) {
        if (par1 >= 0 && par1 < rotateAngle.length)
            return rotateAngle[par1];
        return rotateAngle[0];
    }

    @Override
    public void setModelRotate(int par1, float par2) {
        if (par1 >= 0 && par1 < rotateAngle.length)
            rotateAngle[par1] = par2;
    }

    @Override
    public int getTickExisted() {
        return this.tickCount;
    }

    @Override
    public float getSwingTime(float partialTick) {
        return this.getAttackAnim(partialTick);
    }

    @Override
    public boolean getIsRiding() {
        return this.isPassenger();
    }

    @Override
    public boolean getIsSprinting() {
        return this.isSprinting() || this.walkAnimation.speed() > 0.9F;
    }

    @Override
    public boolean getIsSitting() {
        return this.isInSittingPose();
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
        this.setOrderedToSit(sit);
        this.setInSittingPose(sit);
        if (sit) {
            this.setManualTarget(null);
            this.jumping = false;
            this.getNavigation().stop();
            this.setTarget(null);
            this.setEntityTarget(null);
        }
    }

    @Override
    public int getRidingState() {
        return this.ridingState;
    }

    @Override
    public void setRidingState(int state) {
        this.ridingState = state;
    }

    @Override
    public int getScaleLevel() {
        return this.scaleLevel;
    }

    @Override
    public void setScaleLevel(int par1) {
        this.scaleLevel = par1;
        setSizeWithScaleLevel();
    }

    /** Recalculate dimensions from the registered size and scale level. */
    public void setSizeWithScaleLevel() {
        this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = this.getType().getDimensions();
        return this.scaleLevel == 0 ? base : base.scale(1.0F + this.scaleLevel * 0.5F);
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return size.height * 0.8F;
    }

    @Override
    public RandomSource getRand() {
        return this.random;
    }

    @Override
    public double getShipDepth(int type) {
        switch (type) {
            case 1:
                if (this.getVehicle() instanceof IShipEmotion) {
                    return ((IShipEmotion) this.getVehicle()).getShipDepth(0);
                } else {
                    return this.ShipDepth;
                }
            case 2:
                return 0D;
            default:
                return this.ShipDepth;
        }
    }

    // ========== IShipOwner Implementation ==========

    @Override
    public boolean isOwnedByPlayer(Player player) {
        return TeamHelper.checkSameOwner(player, this);
    }

    @Override
    public int getPlayerUID() {
        return getStateMinor(ID.M.PlayerUID);
    }

    @Override
    public void setPlayerUID(int par1) {
        this.setStateMinor(ID.M.PlayerUID, par1);
    }

    @Override
    public Entity getHostEntity() {
        int uid = this.getPlayerUID();
        if (uid > 0) {
            if (this.level().isClientSide()) {
                return this.getOwner();
            }

            ServerPlayer player = ServerDataManager.getPlayerByUID(uid);
            if (player != null) {
                return player;
            }
        }

        return this.getOwner();
    }

    // ========== IShipAttrs Implementation ==========

    @Override
    public Attrs getAttrs() {
        return this.shipAttrs;
    }

    @Override
    public void setAttrs(Attrs data) {
        if (data instanceof AttrsAdv) {
            this.shipAttrs = (AttrsAdv) data;
        }
    }

    // ========== IShipAttackBase Implementation ==========

    @Nullable
    public Entity getManualTarget() {
        return this.manualTarget;
    }

    public void setManualTarget(@Nullable Entity target) {
        if (!this.level().isClientSide()) {
            this.manualTarget = target;
        }
    }

    @Override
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

    @Override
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

    @Override
    public Entity getEntityRevengeTarget() {
        return this.rvgTarget;
    }

    @Override
    public void setEntityRevengeTarget(Entity target) {
        this.rvgTarget = target;
    }

    @Override
    public int getEntityRevengeTime() {
        return this.StateTimer[ID.T.RevengeTime];
    }

    @Override
    public void setEntityRevengeTime() {
        this.StateTimer[ID.T.RevengeTime] = this.tickCount;
    }

    @Override
    public int getDamageType() {
        return getStateMinor(ID.M.DamageType);
    }

    @Override
    public boolean getAttackType(int par1) {
        return this.getStateFlag(par1);
    }

    @Override
    public int getAmmoLight() {
        return this.StateMinor[ID.M.NumAmmoLight];
    }

    @Override
    public void setAmmoLight(int num) {
        this.StateMinor[ID.M.NumAmmoLight] = num;
    }

    @Override
    public int getAmmoHeavy() {
        return this.StateMinor[ID.M.NumAmmoHeavy];
    }

    @Override
    public void setAmmoHeavy(int num) {
        this.StateMinor[ID.M.NumAmmoHeavy] = num;
    }

    @Override
    public boolean hasAmmoLight() {
        return StateMinor[ID.M.NumAmmoLight] >= StateMinor[ID.M.AmmoCon];
    }

    @Override
    public boolean hasAmmoHeavy() {
        return StateMinor[ID.M.NumAmmoHeavy] >= StateMinor[ID.M.AmmoCon];
    }

    @Override
    public boolean useAmmoLight() {
        return StateFlag[ID.F.UseAmmoLight];
    }

    @Override
    public boolean useAmmoHeavy() {
        return StateFlag[ID.F.UseAmmoHeavy];
    }

    @Override
    public int getLevel() {
        return StateMinor[ID.M.ShipLevel];
    }

    @Override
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
            this.buffMapSyncPending = true;
        }
    }

    private void tickBuffMapSync() {
        if (!this.level().isClientSide() && (this.tickCount & 15) == 0) {
            this.refreshBuffMap();
            if (this.buffMapSyncPending) {
                this.buffMapSyncPending = false;
                this.sendSyncPacketBuffmap();
            }
        }
    }

    @Override
    public void setBuffMap(HashMap<Integer, Integer> map) {
        this.BuffMap = map;
    }

    @Override
    public HashMap<ResourceLocation, ShipAttackEffect> getAttackEffectMap() {
        return this.AttackEffectMap;
    }

    @Override
    public void setAttackEffectMap(HashMap<ResourceLocation, ShipAttackEffect> map) {
        this.AttackEffectMap = map;
    }

    @Override
    public MissileData getMissileData(int type) {
        if (type >= 0 && type < this.MissileData.length) {
            return this.MissileData[type];
        }
        return new MissileData();
    }

    @Override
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

    // ========== IShipGuardian Implementation ==========

    @Override
    public Entity getGuardedEntity() {
        return this.guardedEntity;
    }

    @Nullable
    public UUID getGuardedEntityUuid() {
        return this.guardedEntityUuid;
    }

    public void projectGuardIdentity(UUID uuid, ResourceKey<Level> dimension) {
        this.guardedEntityUuid = uuid;
        this.guardedDimension = dimension;
    }

    @Override
    public void setGuardedEntity(Entity entity) {
        this.guardedEntity = entity;
        if (!this.level().isClientSide()) {
            this.guardedEntityUuid = entity == null ? null : entity.getUUID();
            if (entity != null) {
                this.guardedDimension = entity.level().dimension();
            }
            setStateMinor(ID.M.GuardID, entity == null ? -1 : entity.getId());
        }
    }

    @Override
    public int getGuardedPos(int vec) {
        return switch (vec) {
            case 0 -> getStateMinor(ID.M.GuardX);
            case 1 -> getStateMinor(ID.M.GuardY);
            case 2 -> getStateMinor(ID.M.GuardZ);
            case 3 -> getStateMinor(ID.M.GuardDim);
            case 4 -> getStateMinor(ID.M.GuardType);
            default -> 0;
        };
    }

    @Override
    public void setGuardedPos(int x, int y, int z, int dim, int type) {
        this.releaseGuardOnArrival = false;
        setStateMinor(ID.M.GuardX, x);
        setStateMinor(ID.M.GuardY, y);
        setStateMinor(ID.M.GuardZ, z);
        setStateMinor(ID.M.GuardDim, dim);
        setStateMinor(ID.M.GuardType, type);
        if (type != 2) {
            this.guardedEntityUuid = null;
        }
        if (type == 0) {
            this.guardedDimension = null;
        }
    }

    public void setGuardedPos(int x, int y, int z, ResourceKey<Level> dimension, int type) {
        int legacyDimension = dimension.equals(Level.NETHER) ? -1 : dimension.equals(Level.END) ? 1 : 0;
        setGuardedPos(x, y, z, legacyDimension, type);
        this.guardedDimension = dimension;
    }

    /**
     * Whether the guard coordinates are an active block destination rather than cleared state or
     * an entity-guard placeholder. The server derives this from authoritative flags; clients use
     * the explicit value carried by guard synchronization packets.
     */
    public boolean hasGuardDestination() {
        if (this.level().isClientSide()) {
            return this.clientGuardDestinationActive;
        }
        return !getStateFlag(ID.F.CanFollow) && getStateMinor(ID.M.GuardType) != 2;
    }

    public boolean shouldReleaseGuardOnArrival() {
        return this.releaseGuardOnArrival && hasGuardDestination();
    }

    public void setReleaseGuardOnArrival(boolean release) {
        this.releaseGuardOnArrival = release && hasGuardDestination();
    }

    public void setClientGuardDestinationActive(boolean active) {
        if (this.level().isClientSide()) {
            this.clientGuardDestinationActive = active;
        }
    }

    /**
     * Migrates only the exact cleared legacy tuple. A real negative-Y destination has a saved
     * dimension, so it must remain an active command after loading.
     */
    private void repairUnassignedGuardState() {
        if (!getStateFlag(ID.F.CanFollow)
                && LegacyCommandCodec.isClearedTuple(getStateMinor(ID.M.GuardType), getStateMinor(ID.M.GuardX),
                getStateMinor(ID.M.GuardY), getStateMinor(ID.M.GuardZ), getStateMinor(ID.M.GuardID),
                this.guardedDimension != null, this.guardedEntityUuid != null)) {
            setStateFlag(ID.F.CanFollow, true);
        }
    }

    @Nullable
    public ResourceKey<Level> getGuardedDimension() {
        return this.guardedDimension;
    }

    public void setGuardedDimension(@Nullable ResourceKey<Level> dimension) {
        this.guardedDimension = dimension;
    }

    @Override
    public boolean isGuardedInCurrentDimension() {
        return this.guardedDimension == null || this.guardedDimension.equals(this.level().dimension());
    }

    private void resolveGuardedEntity() {
        if (this.guardedEntity != null || this.guardedEntityUuid == null
                || this.guardedDimension == null || !this.level().dimension().equals(this.guardedDimension)
                || !(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        Entity resolved = serverLevel.getEntity(this.guardedEntityUuid);
        if (resolved != null) {
            this.guardedEntity = resolved;
            setStateMinor(ID.M.GuardID, resolved.getId());
        }
    }

    @Override
    public BlockPos getLastWaypoint() {
        return this.waypoints[0];
    }

    @Override
    public boolean hasLastWaypoint() {
        return this.hasLastWaypoint;
    }

    @Override
    public void setLastWaypoint(BlockPos pos) {
        this.waypoints[0] = pos == null ? BlockPos.ZERO : pos.immutable();
        this.hasLastWaypoint = pos != null;
    }

    @Override
    public int getWpStayTime() {
        return this.StateTimer[ID.T.WpStayTime];
    }

    @Override
    public void setWpStayTime(int time) {
        this.StateTimer[ID.T.WpStayTime] = time;
    }

    @Override
    public int getWpStayTimeMax() {
        return wpStayTime2Ticks(getStateMinor(ID.M.WpStay));
    }

    /** The waypoint the current stay counts at, or null when it counts at none. */
    public BlockPos getWpStayAt() {
        return this.wpStayAt;
    }

    public void setWpStayAt(BlockPos pos) {
        this.wpStayAt = pos == null ? null : pos.immutable();
    }

    /** The waypoint the last traversal check found this ship passing through, with its place; empty when none. */
    public Optional<CommandPos> passThroughWaypoint() {
        return Optional.ofNullable(this.passThroughWaypoint);
    }

    public void setPassThroughWaypoint(Optional<CommandPos> waypoint) {
        this.passThroughWaypoint = waypoint.orElse(null);
    }

    /** Whether the item pickup goal is running. */
    public boolean isPickingItem() {
        return this.pickingItem;
    }

    public void setPickingItem(boolean pickingItem) {
        this.pickingItem = pickingItem;
    }

    /** The last waypoint check made under NEW, for inspection; not saved. */
    public Optional<WaypointCheck> lastWaypointCheck() {
        return Optional.ofNullable(this.lastWaypointCheck);
    }

    public void recordWaypointCheck(WaypointStep step) {
        this.lastWaypointCheck = new WaypointCheck(this.tickCount, step);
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

    // ========== Convenience Getters/Setters ==========

    public LivingEntity getAITarget() {
        return aiTarget;
    }

    public void setAITarget(LivingEntity target) {
        this.aiTarget = target;
    }

    public byte getShipType() {
        return (byte) getStateMinor(ID.M.ShipType);
    }

    public short getShipClass() {
        return (short) getStateMinor(ID.M.ShipClass);
    }

    public int getShipUID() {
        return getStateMinor(ID.M.ShipUID);
    }

    public void setShipUID(int par1) {
        this.setStateMinor(ID.M.ShipUID, par1);
    }

    public int getMorale() {
        return this.StateMinor[ID.M.Morale];
    }

    public void setMorale(int value) {
        this.StateMinor[ID.M.Morale] = value;
    }

    public void addMorale(int value) {
        this.StateMinor[ID.M.Morale] += value;
        if (this.StateMinor[ID.M.Morale] < 0)
            this.StateMinor[ID.M.Morale] = 0;
        else if (this.StateMinor[ID.M.Morale] > 16000)
            this.StateMinor[ID.M.Morale] = 16000;
    }

    public void addAmmoLight(int value) {
        this.StateMinor[ID.M.NumAmmoLight] += value;
        if (this.StateMinor[ID.M.NumAmmoLight] < 0)
            this.StateMinor[ID.M.NumAmmoLight] = 0;
    }

    public void addAmmoHeavy(int value) {
        this.StateMinor[ID.M.NumAmmoHeavy] += value;
        if (this.StateMinor[ID.M.NumAmmoHeavy] < 0)
            this.StateMinor[ID.M.NumAmmoHeavy] = 0;
    }

    public void addGrudge(int value) {
        this.StateMinor[ID.M.NumGrudge] += value;
        if (this.StateMinor[ID.M.NumGrudge] < 0)
            this.StateMinor[ID.M.NumGrudge] = 0;
    }

    public void addKills() {
        StateMinor[ID.M.Kills]++;
    }

    public int getEmotesTick() {
        return this.shipState.emotion().reactionCooldown();
    }

    public void setEmotesTick(int par1) {
        this.shipState.emotion().setReactionCooldown(par1);
    }

    public int getCombatTick() {
        return this.StateTimer[ID.T.LastCombat];
    }

    public void setCombatTick(int par1) {
        this.StateTimer[ID.T.LastCombat] = par1;
        this.combatActionSeq++;
    }

    /**
     * Counts the combat actions that reached resource spending. A caller that receives a failed
     * attack can compare this before and after to tell a pre-spend refusal from a spent action.
     */
    public int getCombatActionSeq() {
        return this.combatActionSeq;
    }

    public int getHitHeight() {
        return this.StateMinor[ID.M.HitHeight];
    }

    public void setHitHeight(int par1) {
        this.StateMinor[ID.M.HitHeight] = par1;
    }

    public int getHitAngle() {
        return this.StateMinor[ID.M.HitAngle];
    }

    public void setHitAngle(int par1) {
        this.StateMinor[ID.M.HitAngle] = par1;
    }

    public int getGrudgeConsumption() {
        return getStateMinor(ID.M.GrudgeCon);
    }

    public void setGrudgeConsumption(int par1) {
        this.setStateMinor(ID.M.GrudgeCon, par1);
    }

    public int getAmmoConsumption() {
        return getStateMinor(ID.M.AmmoCon);
    }

    public void setAmmoConsumption(int par1) {
        this.setStateMinor(ID.M.AmmoCon, par1);
    }

    public int getFoodSaturation() {
        return getStateMinor(ID.M.Food);
    }

    public void setFoodSaturation(int par1) {
        setStateMinor(ID.M.Food, par1);
    }

    public int getFoodSaturationMax() {
        return getStateMinor(ID.M.FoodMax);
    }

    public void setFoodSaturationMax(int par1) {
        setStateMinor(ID.M.FoodMax, par1);
    }

    public CapaShipInventory getCapaShipInventory() {
        return this.itemHandler;
    }

    public float[] getModelPos() {
        return ModelPos;
    }

    public byte getStateFlagI(int flag) {
        return StateFlag[flag] ? (byte) 1 : (byte) 0;
    }

    public void setStateFlagI(int id, int par1) {
        setStateFlag(id, par1 > 0);
    }

    public void setRiderAndMountSit() {
        if (!this.level().isClientSide()) {
            setRiderAndMountSit(new CommandIssuer.Ship(ShipTransitionReason.HELPER_COMMAND));
            return;
        }
        // Client-side projection only; server recipients receive typed sitting orders.
        if (this.getVehicle() instanceof BasicEntityShip mountShip) {
            mountShip.setEntitySit(this.isOrderedToSit());
            if (mountShip.getRidingState() > 0) {
                for (Entity r : mountShip.getPassengers()) {
                    if (r instanceof BasicEntityShip bs) {
                        bs.setEntitySit(this.isOrderedToSit());
                    }
                }
            }
        }
        for (Entity r : this.getPassengers()) {
            if (r instanceof BasicEntityShip bs) {
                bs.setEntitySit(this.isOrderedToSit());
            }
        }
    }

    @Override
    public void removeVehicle() {
        com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        Entity vehicle = this.getVehicle();
        this.recentlyDismountedVanillaVehicle = null;
        super.removeVehicle();
        if (vehicle != null && (vehicle instanceof Boat || vehicle instanceof AbstractMinecart)
                && !this.isPassenger() && !this.level().isClientSide()
                && this.getCommandState().sitting()) {
            if (vehicle.getRemovalReason() != null && vehicle.getRemovalReason().shouldDestroy()) {
                this.recentlyDismountedVanillaVehicle = null;
                this.applyCommandState(new CommandIssuer.Ship(ShipTransitionReason.VEHICLE_LOST),
                        new CommandStateOp.StandUp());
            } else {
                this.recentlyDismountedVanillaVehicle = vehicle;
            }
        }
    }

    public void applyCommandState(CommandIssuer issuer, CommandStateOp operation) {
        this.commandState.apply(issuer, operation);
    }

    /** Shared AI save boundary, including saves that do not serialize the whole entity. */
    public void saveCommandData(CompoundTag nbt) {
        this.commandState.save(nbt);
    }

    /** Drop old authority now; projection waits until all caller-owned guard fields have loaded. */
    public void loadCommandData(CompoundTag nbt) {
        this.commandState.onLoad(nbt);
    }

    public void applyCommandState(CommandIssuer issuer, CommandStateOp operation, long sequence) {
        this.commandState.apply(issuer, operation, sequence);
    }

    public ShipCommandState getCommandState() {
        return this.commandState.state();
    }

    public CommandStateChange getLastCommandStateChange() {
        return this.commandState.lastChange();
    }

    public void assertCommandProjection() {
        this.commandState.assertProjection();
    }

    public void enableCommandProjectionCheckForTest() {
        this.commandState.enableProjectionCheckForTest();
    }

    public void setRiderAndMountSit(CommandIssuer issuer) {
        boolean sitting = this.getCommandState().sitting();
        if (this.getVehicle() instanceof BasicEntityShip mountShip) {
            mountShip.applyCommandState(issuer, new CommandStateOp.Apply(new ShipCommand.SetSitting(sitting)));
            if (mountShip.getRidingState() > 0) {
                for (Entity rider : mountShip.getPassengers()) {
                    if (rider instanceof BasicEntityShip ship) {
                        ship.applyCommandState(issuer, new CommandStateOp.Apply(new ShipCommand.SetSitting(sitting)));
                    }
                }
            }
        }
        for (Entity rider : this.getPassengers()) {
            if (rider instanceof BasicEntityShip ship) {
                ship.applyCommandState(issuer, new CommandStateOp.Apply(new ShipCommand.SetSitting(sitting)));
            }
        }
    }

    // ========== Array Accessors (for NBT save/load) ==========

    public int[] getStateMinorArray() {
        return this.shipState.copyMinor();
    }

    public boolean[] getStateFlagArray() {
        return this.shipState.copyFlags();
    }

    public int[] getStateEmotionArray() {
        return this.shipState.copyEmotion();
    }

    // ========== Container Fields (for GUI sync) ==========

    public int getFieldCount() {
        return 35;
    }

    public int getField(int id) {
        return switch (id) {
            case 0 -> this.StateMinor[ID.M.ExpCurrent];
            case 1 -> this.StateMinor[ID.M.NumAmmoLight];
            case 2 -> this.StateMinor[ID.M.NumAmmoHeavy];
            case 3 -> this.StateMinor[ID.M.NumAirLight];
            case 4 -> this.StateMinor[ID.M.NumAirHeavy];
            case 5 -> this.getStateFlagI(ID.F.UseMelee);
            case 6 -> this.getStateFlagI(ID.F.UseAmmoLight);
            case 7 -> this.getStateFlagI(ID.F.UseAmmoHeavy);
            case 8 -> this.getStateFlagI(ID.F.UseAirLight);
            case 9 -> this.getStateFlagI(ID.F.UseAirHeavy);
            case 10 -> this.getStateFlagI(ID.F.IsMarried);
            case 11 -> this.StateMinor[ID.M.FollowMin];
            case 12 -> this.StateMinor[ID.M.FollowMax];
            case 13 -> this.StateMinor[ID.M.FleeHP];
            case 14 -> this.getStateFlagI(ID.F.PassiveAI);
            case 15 -> this.getStateFlagI(ID.F.UseRingEffect);
            case 16 -> this.getStateFlagI(ID.F.OnSightChase);
            case 17 -> this.getStateFlagI(ID.F.PVPFirst);
            case 18 -> this.getStateFlagI(ID.F.AntiAir);
            case 19 -> this.getStateFlagI(ID.F.AntiSS);
            case 20 -> this.getStateFlagI(ID.F.TimeKeeper);
            case 21 -> this.getMorale();
            case 22 -> this.StateMinor[ID.M.DrumState];
            case 23 -> this.getStateFlagI(ID.F.PickItem);
            case 24 -> this.StateMinor[ID.M.WpStay];
            case 25 -> this.StateMinor[ID.M.Kills];
            case 26 -> this.StateMinor[ID.M.NumGrudge];
            case 27 -> this.itemHandler.getInventoryPage();
            case 28 -> this.getStateFlagI(ID.F.ShowHeldItem);
            case 29 -> this.StateMinor[ID.M.UseCombatRation];
            case 30 -> this.getStateFlagI(ID.F.AutoPump);
            case 31 -> this.getStateEmotion(ID.S.State);
            case 32 -> this.StateMinor[ID.M.Task];
            case 33 -> this.StateMinor[ID.M.TaskSide];
            case 34 -> this.getStateFlagI(ID.F.NoFuel);
            default -> 0;
        };
    }

    public void setField(int id, int value) {
        switch (id) {
            case 0:
                this.StateMinor[ID.M.ExpCurrent] = value;
                break;
            case 1:
                this.StateMinor[ID.M.NumAmmoLight] = value;
                break;
            case 2:
                this.StateMinor[ID.M.NumAmmoHeavy] = value;
                break;
            case 3:
                this.StateMinor[ID.M.NumAirLight] = value;
                break;
            case 4:
                this.StateMinor[ID.M.NumAirHeavy] = value;
                break;
            case 5:
                this.setStateFlagI(ID.F.UseMelee, value);
                break;
            case 6:
                this.setStateFlagI(ID.F.UseAmmoLight, value);
                break;
            case 7:
                this.setStateFlagI(ID.F.UseAmmoHeavy, value);
                break;
            case 8:
                this.setStateFlagI(ID.F.UseAirLight, value);
                break;
            case 9:
                this.setStateFlagI(ID.F.UseAirHeavy, value);
                break;
            case 10:
                this.setStateFlagI(ID.F.IsMarried, value);
                break;
            case 11:
                this.StateMinor[ID.M.FollowMin] = value;
                break;
            case 12:
                this.StateMinor[ID.M.FollowMax] = value;
                break;
            case 13:
                this.StateMinor[ID.M.FleeHP] = value;
                break;
            case 14:
                this.setStateFlagI(ID.F.PassiveAI, value);
                break;
            case 15:
                this.setStateFlagI(ID.F.UseRingEffect, value);
                break;
            case 16:
                this.setStateFlagI(ID.F.OnSightChase, value);
                break;
            case 17:
                this.setStateFlagI(ID.F.PVPFirst, value);
                break;
            case 18:
                this.setStateFlagI(ID.F.AntiAir, value);
                break;
            case 19:
                this.setStateFlagI(ID.F.AntiSS, value);
                break;
            case 20:
                this.setStateFlagI(ID.F.TimeKeeper, value);
                break;
            case 21:
                this.StateMinor[ID.M.Morale] = value;
                break;
            case 22:
                this.StateMinor[ID.M.DrumState] = value;
                break;
            case 23:
                this.setStateFlagI(ID.F.PickItem, value);
                break;
            case 24:
                this.StateMinor[ID.M.WpStay] = value;
                break;
            case 25:
                this.StateMinor[ID.M.Kills] = value;
                break;
            case 26:
                this.StateMinor[ID.M.NumGrudge] = value;
                break;
            case 27:
                this.itemHandler.setInventoryPage(value);
                break;
            case 28:
                this.setStateFlagI(ID.F.ShowHeldItem, value);
                break;
            case 29:
                this.StateMinor[ID.M.UseCombatRation] = value;
                break;
            case 30:
                this.setStateFlagI(ID.F.AutoPump, value);
                break;
            case 31:
                this.setStateEmotion(ID.S.State, value, false);
                break;
            case 32:
                this.StateMinor[ID.M.Task] = value;
                break;
            case 33:
                this.StateMinor[ID.M.TaskSide] = value;
                break;
            case 34:
                this.setStateFlagI(ID.F.NoFuel, value);
                break;
        }
    }

    // ========== MenuProvider Implementation ==========

    @Override
    public Component getDisplayName() {
        return this.getCustomName() != null ? this.getCustomName() : this.getName();
    }

    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) {
        if (!ShipInventoryAccess.isAvailable(this)) return null;
        return new ContainerShipInventory(containerId, playerInv, this);
    }

    /**
     * Open this ship's GUI for a server player.
     */
    public void openGUI(ServerPlayer player) {
        if (!ShipInventoryAccess.isAvailable(this)) return;
        NetworkHooks.openScreen(player, this,
                buf -> buf.writeInt(this.getId()));
    }

    protected void closeInventoryMenus() {
        for (ServerPlayer viewer : ((ServerLevel) level()).players()) {
            if (viewer.containerMenu instanceof ContainerShipInventory menu && menu.getShip() == this) {
                viewer.closeContainer();
            }
        }
    }

    // ========== Simple Overrides ==========

    @SuppressWarnings("deprecation")
    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    public boolean canPassengerSteer() {
        return false;
    }

    @Override
    public double getPassengersRidingOffset() {
        return this.getBbHeight();
    }

    @Override
    public int getPortalCooldown() {
        return 40;
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    @Override
    public int getExperienceReward() {
        return 0;
    }

    public int getGrudge() {
        return this.StateMinor[ID.M.NumGrudge];
    }

    // ========== Player Interaction (Right-Click) ==========

    /**
     * Capture the actual pointer contact position before the normal entity interaction runs.
     *
     * <p>Original 1.10.2 sent {@code HitHeight} and {@code HitAngle} from the client immediately
     * before its pointer interaction packet. In 1.20.1, vanilla already sends the relative hit
     * vector through {@code interactAt} before {@code mobInteract}, so both logical sides can
     * derive the same state without a second custom packet.</p>
     */
    @Override
    public InteractionResult interactAt(Player player, Vec3 hitPos, InteractionHand hand) {
        // Original 1.10.2:
        // this.setHitHeight(CalcHelper.getEntityHitHeightByClientPlayer(this));
        // this.setHitAngle(CalcHelper.getEntityHitSideByClientPlayer(this));
        ItemStack stack = player.getItemInHand(hand);
        if (hand == InteractionHand.MAIN_HAND
                && !stack.isEmpty() && stack.getItem() == ModItems.POINTER.get()
                && !player.isShiftKeyDown()
                && PointerItem.getMode(stack) > PointerItem.MODE_FORMATION) {
            double height = this.getBbHeight();
            int hitHeight = height > 0D ? (int) (hitPos.y / height * 100D) : 50;
            this.setHitHeight(Mth.clamp(hitHeight, 0, 100));

            double dx = player.getX() - this.getX();
            double dz = player.getZ() - this.getZ();
            int hitAngle = (int) (Math.toDegrees(Math.atan2(dz, dx)) - this.getYRot()) % 360;
            if (hitAngle < 0) {
                hitAngle += 360;
            }
            this.setHitAngle(hitAngle);

            if (this.level().isClientSide()) {
                this.checkCaressed();
            }
        }

        return super.interactAt(player, hitPos, hand);
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()
                && player.getItemInHand(hand).getItem() instanceof com.lulan.shincolle.item.SafariNetItem net) {
            return net.capture(player, this, hand);
        }
        if (hand == InteractionHand.MAIN_HAND && !player.isShiftKeyDown()
                && player.getItemInHand(hand).getItem() instanceof com.lulan.shincolle.item.SoulTalismanItem talisman) {
            return talisman.capture(player, this, hand);
        }
        // disable off-hand, dead entities don't respond
        if (hand == InteractionHand.OFF_HAND || !this.isAlive())
            return InteractionResult.FAIL;

        // server side
        if (!this.level().isClientSide()) {
            this.resyncOwnerUid(player);
            if ((this instanceof EntityNorthernHime || this instanceof EntitySSNH)
                    && HimeRiding.canRideOwner(this, player, hand)) {
                this.rideOwner(player);
                return InteractionResult.SUCCESS;
            }
            ItemStack stack = player.getItemInHand(hand);

            // use item
            if (!stack.isEmpty()) {
                // use name tag, owner only
                if (stack.getItem() == Items.NAME_TAG && TeamHelper.checkSameOwner(player, this)) {
                    if (stack.hasCustomHoverName()) {
                        this.setCustomName(stack.getHoverName());
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        return InteractionResult.SUCCESS;
                    }
                }
                // use repair bucket, owner only
                else if (stack.getItem() == ModItems.BUCKET_REPAIR.get()
                        && TeamHelper.checkSameOwner(player, this)) {
                    if (InteractHelper.interactBucket(this, player, stack))
                        return InteractionResult.SUCCESS;
                }
                // use owner paper, owner only
                else if (stack.getItem() == ModItems.OWNER_PAPER.get()
                        && TeamHelper.checkSameOwner(this, player) && player.isShiftKeyDown()) {
                    if (InteractHelper.interactOwnerPaper(this, player, stack))
                        return InteractionResult.SUCCESS;
                }
                // use modernization kit, owner only
                else if (stack.getItem() == ModItems.MODERN_KIT.get()
                        && TeamHelper.checkSameOwner(player, this)) {
                    if (InteractHelper.interactModernKit(this, player, stack))
                        return InteractionResult.SUCCESS;
                }
                // use pointer item (caress head mode server side)
                else if (stack.getItem() == ModItems.POINTER.get() && !player.isShiftKeyDown()) {
                    // [PORT] Keep pointer command modes (0-2) in PointerItem packet flow.
                    // Only consume direct entity interaction in caress mode (>2).
                    if (PointerItem.getMode(stack) > PointerItem.MODE_FORMATION) {
                        InteractHelper.interactPointer(this, player, stack);
                        return InteractionResult.SUCCESS;
                    }
                }
                // use kaitai hammer, OWNER and OP only
                else if (stack.getItem() == ModItems.KAITAI_HAMMER.get() && player.isShiftKeyDown()
                        && (TeamHelper.checkSameOwner(this, player) || ServerDataManager.checkOP(player))) {
                    InteractHelper.interactKaitaiHammer(this, player, stack);
                    return InteractionResult.SUCCESS;
                }
                // use wedding ring: requires not married, sneaking, same owner
                else if (stack.getItem() == ModItems.MARRIAGE_RING.get() && !this.getStateFlag(ID.F.IsMarried)
                        && player.isShiftKeyDown() && TeamHelper.checkSameOwner(this, player)) {
                    InteractHelper.interactWeddingRing(this, player, stack);
                    return InteractionResult.SUCCESS;
                }
                // use training book, owner only
                else if (stack.getItem() == ModItems.TRAINING_BOOK.get()
                        && TeamHelper.checkSameOwner(player, this)) {
                    if (ShipLevelRules.canUseTrainingBook(this.getLevel(), this.getStateFlag(ID.F.IsMarried),
                            ConfigHandler.maxLevelUnmarried, ConfigHandler.maxLevel)) {
                        int gainedLevels = 5 + this.random.nextInt(6);
                        int lv = ShipLevelRules.trainingBookResult(this.getLevel(), gainedLevels,
                                this.getStateFlag(ID.F.IsMarried),
                                ConfigHandler.maxLevelUnmarried, ConfigHandler.maxLevel);

                        this.setShipLevel(lv, true);
                        this.setExpNext();
                        this.sendSyncPacketMinor();

                        // level up sound
                        this.playVoice(ModSounds.SHIP_LEVEL.get(), 0.75F, 1F);
                        this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                                SoundEvents.PLAYER_LEVELUP, this.getSoundSource(), 0.75F, 1F);

                        // item--
                        if (!player.getAbilities().instabuild) {
                            stack.shrink(1);
                        }
                        return InteractionResult.SUCCESS;
                    }
                    return InteractionResult.PASS;
                }
                // use lead: clear path
                else if (stack.getItem() == Items.LEAD) {
                    this.getNavigation().stop();
                    return InteractionResult.SUCCESS;
                }
                // feed
                else if (InteractHelper.interactFeed(this, player, stack)) {
                    return InteractionResult.SUCCESS;
                }
            }

            // owner right click
            // [PORT] 1.10.2 -> 1.20.1: allow UUID ownership fallback when UID capability
            // has not synced yet, so sit toggle does not silently fail.
            if (TeamHelper.checkSameOwner(this, player) || this.isOwnedBy(player)) {
                // The owner's client preference swaps only these two fallback actions.
                if (player.isShiftKeyDown() != com.lulan.shincolle.handler.ShipInteractionPreferences
                        .swapClicks(player.getUUID())) {
                    if (player instanceof ServerPlayer sp) {
                        this.openGUI(sp);
                    }
                    return InteractionResult.SUCCESS;
                } else {
                    // [PORT] 1.10.2 parity: pointer in use should not toggle sit here.
                    if (getPointerInUse(player).isEmpty()) {
                        // toggle sitting (bare hand / non-pointer interaction)
                        CommandIssuer issuer = new CommandIssuer.Player(player.getUUID());
                        this.applyCommandState(issuer, new CommandStateOp.Apply(
                                new ShipCommand.SetSitting(!this.getCommandState().sitting())));
                        this.setRiderAndMountSit(issuer);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
        }

        return InteractionResult.PASS;
    }

    /** Stand and board the owner from an already validated interaction. */
    public void rideOwner(Player player) {
        this.applyCommandState(new CommandIssuer.Player(player.getUUID()), new CommandStateOp.StandUp());
        if (this.startRiding(player, true)) {
            this.getNavigation().stop();
            this.sendSyncPacketRiders();
        }
    }

    // ========== Death ==========

    @Override
    public void die(DamageSource source) {
        com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        this.clearChunkLoader();
        com.lulan.shincolle.ai.ShipCraneStateAdapter.reset(this);
        RuBurstAttackGate.ended(this, com.lulan.shincolle.ai.domain.combat.RuBurstDecision.Reason.NOT_ALIVE);
        ShipSkillAttackGate.cancel(this);
        boolean wasDead = this.dead;
        this.setManualTarget(null);
        // The inventory is deliberately left alone: tickDeath() folds it into the
        // saved ship egg, so equipment and cargo come back with the ship instead
        // of scattering across the water where it is easily lost.

        // Curios handles and clears death drops from super.die(). Capture the
        // capability first so the delayed ship egg can restore these stacks.
        // A later lethal hit must not replace an already captured snapshot.
        if (this.deathCuriosSnapshot == null && !this.level().isClientSide() && ModList.get().isLoaded("curios")) {
            this.deathCuriosSnapshot = ShipCuriosIntegration.saveAndClearEquipped(this);
        }

        super.die(source);
        if (!wasDead && this.dead) {
            if (!this.level().isClientSide()) {
                com.lulan.shincolle.handler.ShipFollowRecallHandler.cancelShip(this,
                        com.lulan.shincolle.ai.domain.movement.RecallCancellation.SHIP_DIED);
                this.sendSunkLocationMessage();
                this.updateSunkLocation(BlockPos.containing(this.getX(), this.getY(), this.getZ()));
            }
            this.playVoice(ModSounds.getCustomSound(3, this.getShipClass(), this.getRandom()),
                    this.getSoundVolume(), this.getVoicePitch());
        }
        LogHelper.info("Ship died: class=" + this.getShipClass() + " source=" + source.getMsgId());
    }

    private void standAfterDamage() {
        if (!this.level().isClientSide()) {
            this.applyCommandState(new CommandIssuer.Ship(ShipTransitionReason.DAMAGED),
                    new CommandStateOp.StandUp());
        } else {
            this.setEntitySit(false);
        }
    }

    // ========== Death Update ==========

    @Override
    protected void tickDeath() {
        ++this.deathTime;

        if (this.level().isClientSide()) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientVisualDispatch.shipAmbientDeath(this));
        }

        if (this.deathTime >= ConfigHandler.deathTime()) {
            // spawn ship egg
            if (!this.level().isClientSide() && this.getStateFlag(ID.F.CanDrop)) {
                long now = this.level().getGameTime();
                if (now < this.nextDeathEggAttempt) {
                    return;
                }
                // prevent multiple drops
                this.setStateFlag(ID.F.CanDrop, false);

                // save ship attributes to ship spawn egg
                ItemStack egg = createDeathEggStack();
                CompoundTag eggNbt = egg.getOrCreateTag();
                CapaShipSavedValues.saveNBTData(eggNbt, this);
                eggNbt.putInt("ShipClass", this.getShipClass());
                eggNbt.put(CapaShipInventory.InvName, this.itemHandler.serializeNBT());
                // Curios keeps its slots on the entity capability, which dies
                // with the entity - fold it into the egg too, or third-party
                // equipment is lost outright on death.
                ListTag curios = this.deathCuriosSnapshot;
                if (curios == null && ModList.get().isLoaded("curios")) {
                    curios = ShipCuriosIntegration.saveEquipped(this);
                }
                if (curios != null && !curios.isEmpty()) {
                    eggNbt.put(CURIOS_EGG_TAG, curios);
                }
                // [PORT] 1.10.2 -> 1.20.1: keep legacy pickup-protection tags used by
                // BasicEntityItem (owner only for saved ship eggs).
                if (this.getOwnerUUID() != null) {
                    eggNbt.putString("owner", this.getOwnerUUID().toString());
                }
                if (this.ownerName != null && !this.ownerName.isEmpty()) {
                    eggNbt.putString("ownername", this.ownerName);
                } else if (this.getOwner() != null) {
                    eggNbt.putString("ownername", this.getOwner().getName().getString());
                }
                egg.setTag(eggNbt);

                // DIAG: death-egg verification. Enabled by the debugMode config.
                int savedEquip = 0;
                for (int i = 0; i < ContainerShipInventory.EQUIP_SLOTS; i++) {
                    if (!this.itemHandler.getStackInSlot(i).isEmpty()) {
                        savedEquip++;
                    }
                }
                LogHelper.diag("DIAG: death egg saved ship=" + this.getClass().getSimpleName()
                        + " id=" + this.getId()
                        + " level=" + this.getLevel()
                        + " shipClass=" + this.getShipClass()
                        + " equipSlotsSaved=" + savedEquip
                        + " curios=" + eggNbt.contains(CURIOS_EGG_TAG)
                        + " married=" + getStateFlag(ID.F.IsMarried));

                // [PORT] 1.10.2 -> 1.20.1: use custom item entity to preserve legacy
                // fire-proof/non-push/owner-check behavior and reduce loss risk.
                BasicEntityItem entityItem = new BasicEntityItem(
                        ModEntities.BASIC_ENTITY_ITEM.get(),
                        this.level(),
                        this.getX(),
                        this.getY() + 0.5D,
                        this.getZ(),
                        egg);
                if (!this.level().addFreshEntity(entityItem)) {
                    this.setStateFlag(ID.F.CanDrop, true);
                    // Keep the death timer representable by vanilla's NBT short while waiting.
                    this.deathTime = Math.max(1, ConfigHandler.deathTime());
                    this.nextDeathEggAttempt = now + 20;
                    return;
                }
                this.updateSunkLocation(BlockPos.containing(
                        entityItem.getX(), entityItem.getY(), entityItem.getZ()));
            }

            // set dead
            this.discard();

            // spawn smoke particle
            if (this.level().isClientSide()) {
                for (int k = 0; k < 20; ++k) {
                    double d2 = this.random.nextGaussian() * 0.02D;
                    double d0 = this.random.nextGaussian() * 0.02D;
                    double d1 = this.random.nextGaussian() * 0.02D;
                    this.level().addParticle(ParticleTypes.EXPLOSION,
                            this.getX() + (this.random.nextFloat() * this.getBbWidth() * 2.0F) - this.getBbWidth(),
                            this.getY() + (this.random.nextFloat() * this.getBbHeight()),
                            this.getZ() + (this.random.nextFloat() * this.getBbWidth() * 2.0F) - this.getBbWidth(),
                            d2, d0, d1);
                }
            }
        }
    }

    private void sendSunkLocationMessage() {
        if (!this.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)
                || this.getOwnerUUID() == null) {
            return;
        }
        ServerPlayer owner = this.getServer().getPlayerList().getPlayer(this.getOwnerUUID());
        if (owner != null) {
            BlockPos position = BlockPos.containing(this.getX(), this.getY(), this.getZ());
            boolean sameDimension = owner.level().dimension().equals(this.level().dimension());
            String key = sameDimension ? "chat.shincolle_kai.ship.sunk_location"
                    : "chat.shincolle_kai.ship.sunk_location_dimension";
            if (sameDimension) {
                owner.sendSystemMessage(Component.translatable(key, this.getDisplayName(),
                        position.getX(), position.getY(), position.getZ()));
            } else {
                owner.sendSystemMessage(Component.translatable(key, this.getDisplayName(),
                        position.getX(), position.getY(), position.getZ(),
                        this.level().dimension().location().toString()));
            }
        }
    }

    private void updateSunkLocation(BlockPos position) {
        if (this.level().isClientSide()) {
            return;
        }
        int uid = this.getShipUID();
        if (uid <= 0 || ServerDataManager.getShipWorldData(uid) == null) {
            ServerDataManager.updateShipID(this);
            uid = this.getShipUID();
        }
        CacheDataShip record = ServerDataManager.getShipWorldData(uid);
        if (record != null) {
            record.setSunkLocation(this.level().dimension(), position.getX(), position.getY(), position.getZ());
            ServerDataManager.setShipWorldData(uid, record);
        }
    }

    // ========== Custom Heal ==========

    @Override
    public void heal(float healAmount) {
        float hpres = this.shipAttrs == null ? 1F : this.shipAttrs.getAttrsBuffed(ID.Attrs.HPRES);
        // server side
        if (!this.level().isClientSide()) {
            // apply heal particle
            ModNetworking.sendToAllTracking(
                    new S2CSpawnParticlePacket((byte) 23, this.getId(), null), this);
            healAmount = this.addNearbyPotionHeal(healAmount, hpres);
        }

        // apply HPRES buff multiplier
        healAmount *= hpres;

        super.heal(healAmount);
    }

    private float addNearbyPotionHeal(float base, float hpres) {
        float maxHealth = this.getMaxHealth();
        if (!this.isAlive() || this.isRemoved() || this.getHealth() <= 0F || this.getHealth() >= maxHealth
                || !Float.isFinite(base) || base <= 0F || !Float.isFinite(maxHealth) || maxHealth <= 0F
                || !Float.isFinite(hpres) || hpres <= 0F || this.tickCount < this.nextHealSynergyTick) {
            return base;
        }
        this.nextHealSynergyTick = (long) this.tickCount + 20L;
        float hp1p = Math.max(maxHealth * 0.01F, 1F);
        float bonus = 0F;
        Comparator<Entity> order = Comparator.comparingDouble((Entity source) -> this.distanceToSqr(source))
                .thenComparing(Entity::getUUID);
        List<AreaEffectCloud> clouds = this.level().getEntitiesOfClass(AreaEffectCloud.class,
                this.getBoundingBox().inflate(3D), cloud -> !cloud.isRemoved() && cloud.getRadius() > 0F
                        && cloud.tickCount >= cloud.getWaitTime()
                        && (long) cloud.tickCount < (long) cloud.getWaitTime() + cloud.getDuration());
        clouds.sort(order);
        for (AreaEffectCloud cloud : clouds) {
            List<MobEffectInstance> effects = new ArrayList<>(cloud.getPotion().getEffects());
            ListTag custom = cloud.saveWithoutId(new CompoundTag()).getList("Effects", Tag.TAG_COMPOUND);
            for (int i = 0; i < custom.size(); i++) {
                MobEffectInstance effect = MobEffectInstance.load(custom.getCompound(i));
                if (effect != null) effects.add(effect);
            }
            int level = healingPotionLevel(effects);
            if (level > 0) {
                bonus = (hp1p + 3F) * (1F + level * 0.5F);
                break;
            }
        }
        if (bonus == 0F) {
            List<ThrownPotion> potions = this.level().getEntitiesOfClass(ThrownPotion.class,
                    this.getBoundingBox().inflate(3D), potion -> !potion.isRemoved());
            potions.sort(order);
            for (ThrownPotion potion : potions) {
                int level = healingPotionLevel(PotionUtils.getMobEffects(potion.getItem()));
                if (level > 0) {
                    bonus = (hp1p + 6F) * (1F + level * 0.5F);
                    break;
                }
            }
        }
        float combined = base + bonus;
        return Float.isFinite(bonus) && Float.isFinite(combined) && Float.isFinite(combined * hpres) ? combined : base;
    }

    private static int healingPotionLevel(List<MobEffectInstance> effects) {
        for (MobEffectInstance effect : effects) {
            if (effect.getEffect() == MobEffects.HEAL || effect.getEffect() == MobEffects.REGENERATION) {
                long level = (long) effect.getAmplifier() + 1L;
                if (level > 0L) return (int) Math.min(level, 5L);
            }
        }
        return 0;
    }

    // ========== Remove / Cleanup ==========

    @Override
    public void setOwnerUUID(@javax.annotation.Nullable UUID owner) {
        UUID previous = this.getOwnerUUID();
        super.setOwnerUUID(owner);
        if (!java.util.Objects.equals(previous, owner) && this.targetAuthorityGoal != null) {
            this.targetAuthorityGoal.clearOwnerAssist();
        }
        if (previous != null && !java.util.Objects.equals(previous, owner)) {
            com.lulan.shincolle.handler.ShipFollowRecallHandler.cancelOwnedShip(this, previous,
                    com.lulan.shincolle.ai.domain.movement.RecallCancellation.OWNER_CHANGED);
        }
    }

    /** Move directly to an explicit destination while retaining the source if the transfer is refused. */
    public boolean teleportForCommand(ServerLevel destination, Vec3 position) {
        if (this.isRemoved() || !(this.level() instanceof ServerLevel source)) {
            return false;
        }
        if (source == destination) {
            this.teleportTo(position.x, position.y, position.z);
            return this.position().equals(position);
        }
        if (!net.minecraftforge.common.ForgeHooks.onTravelToDimension(this, destination.dimension())
                || !(this.getType().create(destination) instanceof BasicEntityShip transferred)) {
            return false;
        }
        transferred.restoreFrom(this);
        transferred.moveTo(position.x, position.y, position.z, this.getYRot(), this.getXRot());
        if (!transferred.position().equals(position) || !destination.addWithUUID(transferred)) {
            transferred.invalidateCaps();
            return false;
        }
        this.unRide();
        this.removeAfterChangingDimensions();
        ServerDataManager.updateShipID(transferred);
        source.resetEmptyTime();
        destination.resetEmptyTime();
        return true;
    }

    @Override
    protected void removeAfterChangingDimensions() {
        com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        this.clearChunkLoader();
        if (this.targetAuthorityGoal != null) this.targetAuthorityGoal.clearOwnerAssist();
        com.lulan.shincolle.handler.ShipFollowRecallHandler.cancelShip(this,
                com.lulan.shincolle.ai.domain.movement.RecallCancellation.DIMENSION_CHANGED);
        RuBurstAttackGate.ended(this, com.lulan.shincolle.ai.domain.combat.RuBurstDecision.Reason.DIMENSION_CHANGED);
        super.removeAfterChangingDimensions();
    }

    @Override
    public void remove(RemovalReason reason) {
        com.lulan.shincolle.ai.MountedMovementHandle.invalidate(this);
        if (this.targetAuthorityGoal != null) this.targetAuthorityGoal.clearOwnerAssist();
        com.lulan.shincolle.ai.ShipCraneStateAdapter.reset(this);
        if (reason.shouldDestroy()) {
            com.lulan.shincolle.handler.ShipFollowRecallHandler.cancelShip(this,
                    com.lulan.shincolle.ai.domain.movement.RecallCancellation.SHIP_REMOVED);
        }
        RuBurstAttackGate.ended(this, com.lulan.shincolle.ai.domain.combat.RuBurstDecision.Reason.REMOVED);
        this.setManualTarget(null);
        // clear chunk loader
        this.clearChunkLoader();

        super.remove(reason);

        // update ship cache
        this.updateShipCacheDataWithoutNewID();
    }

    // ========== Ship Cache Data ==========

    /**
     * Re-align the numeric owner UID with the player's current UID when the player
     * is this ship's vanilla UUID owner. Returns true when the UID was changed.
     */
    public boolean resyncOwnerUid(Player player) {
        if (this.level().isClientSide() || player == null
                || this.getOwnerUUID() == null || !this.getOwnerUUID().equals(player.getUUID())) {
            return false;
        }
        CapaTeitoku capa = ServerDataManager.getTeitokuCapability(player);
        if (capa == null) {
            return false;
        }
        int uid = capa.getPlayerUID();
        if (uid <= 0 || uid == this.getPlayerUID()) {
            return false;
        }

        int old = this.getPlayerUID();
        this.setPlayerUID(uid);
        this.ownerName = player.getName().getString();
        ServerDataManager.updateShipID(this);
        this.sendSyncPacketAll();
        LogHelper.info("resync ship owner uid: " + old + " -> " + uid + " on " + this);
        return true;
    }

    /**
     * Register or update ship ID and owner ID in ServerDataManager.
     */
    public void updateShipCacheData(boolean forceUpdate) {
        if (!this.isUpdated && tickCount % updateTime == 0 || forceUpdate) {
            LogHelper.debug("DEBUG: update ship: initial SID, PID  cd: " + updateTime + " force: " + forceUpdate);

            // update owner uid
            if (this.getPlayerUID() <= 0) {
                ServerDataManager.updateShipOwnerID(this);
            } else if (this.getOwner() instanceof Player owner) {
                this.resyncOwnerUid(owner);
            }

            // update ship uid
            ServerDataManager.updateShipID(this);

            // update success
            if (getPlayerUID() > 0 && getShipUID() > 0) {
                this.sendSyncPacketAll();
                this.isUpdated = true;
            }

            // prolong update time
            if (updateTime > 4096) {
                updateTime = 4096;
            } else {
                updateTime *= 2;
            }
        }
    }

    /**
     * Update ship cache data without assigning new ID (for removal/death).
     */
    public void updateShipCacheDataWithoutNewID() {
        if (!this.level().isClientSide()) {
            int uid = this.getShipUID();

            if (uid > 0) {
                // ship dupe bug checking
                BasicEntityShip ship = ServerDataManager.checkShipIsDupe(this, uid);

                if (this.equals(ship)) {
                    // update cache with current data
                    ServerDataManager.updateShipID(this);
                } else {
                    this.discard();
                }
            }
        }
    }

    // ========== Consume Items (Fuel) ==========

    /**
     * Update fuel/resource consumption. Called every 128 ticks.
     */
    protected void updateConsumeItem() {
        // try to load ammo from inventory if empty
        if (!this.hasAmmoLight()) {
            this.loadAmmoFromInventory(0);
        }
        if (!this.hasAmmoHeavy()) {
            this.loadAmmoFromInventory(1);
        }

        // calc move distance
        double distX = getX() - ShipPrevX;
        double distY = getY() - ShipPrevY;
        double distZ = getZ() - ShipPrevZ;

        // calc total consumption
        int valueConsume = (int) Mth.sqrt((float) (distX * distX + distY * distY + distZ * distZ));
        if (!hasPreviousTravelSample)
            valueConsume = 0; // The first sample has no previous endpoint to charge.

        // morale-- per 2 blocks
        int m = (int) ((float) valueConsume * 0.5F);
        if (m < 5)
            m = 5;
        if (m > 50)
            m = 50;
        this.addMorale(-m);

        // moving grudge cost per block
        valueConsume *= ConfigHandler.consumeGrudgeAction[ID.ShipConsume.Move];

        // get exp if transport
        if (this.getShipType() == ID.ShipType.TRANSPORT && this.tickCount > 200) {
            int moveExp = (int) (valueConsume * 0.2F);
            addShipExp(moveExp);
        }

        // add idle grudge cost
        valueConsume += this.getGrudgeConsumption();

        // eat grudge
        decrGrudgeNum(this.isOrderedToSit() ? 0 : valueConsume);

        // update pos
        ShipPrevX = getX();
        ShipPrevY = getY();
        ShipPrevZ = getZ();
        hasPreviousTravelSample = true;
    }

    // ========== Body / Outfit ==========

    @Override
    public boolean isCurrentlyGlowing() {
        if (this.level().isClientSide() && this.isInvisible()) {
            Player player = ClientRuntimeHelper.getClientPlayer();
            if (player != null && TeamHelper.checkSameOwner(this, player)) {
                return true;
            }
        }
        return super.isCurrentlyGlowing();
    }

    /**
     * Get body height stand for scale level.
     */
    public byte getBodyHeightStand(int par1) {
        if (par1 >= 0 && par1 < BodyHeightStand.length)
            return BodyHeightStand[par1];
        return BodyHeightStand[0];
    }

    /**
     * Get body height sit for scale level.
     */
    public byte getBodyHeightSit(int par1) {
        if (par1 >= 0 && par1 < BodyHeightSit.length)
            return BodyHeightSit[par1];
        return BodyHeightSit[0];
    }

    /** Height band, from the top (0) through the legs (6), using the current pose. */
    public int getBodyHeightBand(int hitHeight) {
        byte[] heights = this.getIsSitting() ? this.BodyHeightSit : this.BodyHeightStand;
        for (int band = 0; band < heights.length; band++) {
            if (hitHeight > heights[band]) {
                return band;
            }
        }
        return heights.length;
    }

    /** Upper and lower debug bounds in percent, including the space above and below the body. */
    public int[] getBodyRangeFromHeight(int hitHeight) {
        byte[] heights = this.getIsSitting() ? this.BodyHeightSit : this.BodyHeightStand;
        int band = this.getBodyHeightBand(hitHeight);
        return new int[]{band == 0 ? 120 : heights[band - 1],
                band == heights.length ? -20 : heights[band]};
    }

    public int getHitBodyID() {
        return this.getHitBodyID(this.getHitHeight(), this.getHitAngle());
    }

    /** Resolve a contact without changing the saved contact or sensitive part. */
    public int getHitBodyID(int hitHeight, int hitAngle) {
        int angle = (hitAngle + 90) % 360;
        boolean front = angle >= 110 && angle < 250;
        boolean back = angle < 70 || angle >= 290;
        return switch (this.getBodyHeightBand(hitHeight)) {
            case 0 -> ID.Body.Top;
            case 1 -> front ? ID.Body.Face : ID.Body.Head;
            case 2 -> ID.Body.Neck;
            case 3 -> front ? ID.Body.Chest : back ? ID.Body.Back : ID.Body.Arm;
            case 4 -> front ? ID.Body.Belly : back ? ID.Body.Butt : ID.Body.Arm;
            case 5 -> front ? ID.Body.UBelly : ID.Body.Butt;
            default -> ID.Body.Leg;
        };
    }

    /**
     * Check if ship can show held item.
     */
    public boolean canShowHeldItem() {
        return this.getStateFlag(ID.F.ShowHeldItem) && !this.getStateFlag(ID.F.NoFuel);
    }

    /**
     * Get sensitive body part.
     */
    public int getSensitiveBody() {
        return this.getStateMinor(ID.M.SensBody);
    }

    /**
     * Set sensitive body part.
     */
    public void setSensitiveBody(int par1) {
        this.setStateMinor(ID.M.SensBody, par1);
    }

    /**
     * Set ship outfit. Override in subclass for custom outfits.
     */
    public void setShipOutfit(boolean update) {
        // default: no outfit change
    }

    // ========== Chunk Loader ==========

    @Override
    public void onRemovedFromWorld() {
        clearChunkLoader();
        // Chunk unload and its earlier HIDDEN transition are the last points where the saved
        // position is the entity's real one; death, discard and dimension transfer keep their
        // own cache updates and are excluded.
        if (!this.level().isClientSide() && ServerDataManager.isInitialized() && this.getShipUID() > 0
                && (this.getRemovalReason() == null || this.getRemovalReason() == RemovalReason.UNLOADED_TO_CHUNK)) {
            ServerDataManager.updateShipID(this, true);
        }
        super.onRemovedFromWorld();
    }

    /**
     * Clear chunk loader ticket.
     */
    public void clearChunkLoader() {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            for (net.minecraft.world.level.ChunkPos chunk : forcedShipChunks) {
                ForgeChunkManager.forceChunk(serverLevel, Reference.MOD_ID, this.getUUID(), chunk.x, chunk.z, false, true);
            }
            forcedShipChunks.clear();
        }
    }

    /**
     * Update chunk loader based on config and level.
     */
    public void updateChunkLoader() {
        if (ConfigHandler.chunkLoaderMode() == 0 || this.getStateMinor(ID.M.LevelChunkLoader) <= 0
                || this.getStateFlag(ID.F.NoFuel) || !this.isAlive()) {
            clearChunkLoader();
            return;
        }

        applyChunkLoader();
    }

    /**
     * Set chunk loader for this ship.
     */
    public void setChunkLoader(boolean enable) {
        if (enable) updateChunkLoader();
        else clearChunkLoader();
    }

    /**
     * Apply the configured chunk range, releasing chunks left behind.
     */
    public void applyChunkLoader() {
        if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            int chunkX = Mth.floor(this.getX()) >> 4;
            int chunkZ = Mth.floor(this.getZ()) >> 4;
            int mode = ConfigHandler.chunkLoaderMode();
            if (mode == 0) {
                clearChunkLoader();
                return;
            }
            int radius = mode == 2 ? 1 : 0;
            Set<net.minecraft.world.level.ChunkPos> desired = new java.util.HashSet<>();
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    desired.add(new net.minecraft.world.level.ChunkPos(chunkX + dx, chunkZ + dz));
                }
            }
            for (net.minecraft.world.level.ChunkPos chunk : Set.copyOf(forcedShipChunks)) {
                if (!desired.contains(chunk)) {
                    ForgeChunkManager.forceChunk(serverLevel, Reference.MOD_ID, this.getUUID(), chunk.x, chunk.z, false, true);
                    forcedShipChunks.remove(chunk);
                }
            }
            for (net.minecraft.world.level.ChunkPos chunk : desired) {
                if (!forcedShipChunks.contains(chunk)
                        && ForgeChunkManager.forceChunk(serverLevel, Reference.MOD_ID, this.getUUID(), chunk.x, chunk.z, true, true)) {
                    forcedShipChunks.add(chunk);
                }
            }
        }
    }

    // ========== Caress / Emotion Check ==========

    /**
     * Check if player is caressing the ship's body.
     */
    public void checkCaressed() {
        int band = this.getBodyHeightBand(this.getHitHeight());
        if (band <= 3) {
            this.setStateEmotion(ID.S.Emotion3, ID.Emotion3.CARESS, false);
            this.setStateTimer(ID.T.Emotion3Time, 80);
        }
    }

    /**
     * Push the current AI target in the ship's facing direction without replacing it.
     */
    public void pushAITarget() {
        // Original 1.10.2:
        // this.aiTarget.addVelocity(-MathHelper.sin(rotationYaw * (float)Math.PI / 180.0F) * 0.5F,
        //     0.5D, MathHelper.cos(rotationYaw * (float)Math.PI / 180.0F) * 0.5F);
        if (this.aiTarget != null) {
            this.swing(InteractionHand.MAIN_HAND);
            float yaw = this.getYRot() * ((float) Math.PI / 180F);
            this.aiTarget.push(-Mth.sin(yaw) * 0.5D, 0.5D, Mth.cos(yaw) * 0.5D);
            if (!this.level().isClientSide) {
                this.aiTarget.hurtMarked = true;
            }
        }
    }

    // ========== Misc Methods ==========

    /** Create a hand delta only when a copied server inventory snapshot changes. */
    @Nullable
    private S2CEntitySyncPacket createHeldItemUpdate() {
        ItemStack mainHand = this.getMainHandItemShip();
        ItemStack offHand = this.getOffHandItemShip();
        if (this.hasSyncedHeldItems && ItemStack.matches(mainHand, this.lastSyncedMainHand)
                && ItemStack.matches(offHand, this.lastSyncedOffHand)) {
            return null;
        }
        S2CEntitySyncPacket packet = S2CEntitySyncPacket.syncHeldItems(this);
        this.lastSyncedMainHand = mainHand.copy();
        this.lastSyncedOffHand = offHand.copy();
        this.hasSyncedHeldItems = true;
        return packet;
    }

    /**
     * Get main hand item (from ship inventory slot 22).
     */
    public ItemStack getMainHandItemShip() {
        return this.itemHandler.getStackInSlot(22);
    }

    /**
     * Get off hand item (from ship inventory slot 23).
     */
    public ItemStack getOffHandItemShip() {
        return this.itemHandler.getStackInSlot(23);
    }

    @Override
    public void push(Entity entity) {
        // ships don't push each other
        if (entity instanceof BasicEntityShip || entity instanceof BasicEntityMount)
            return;
        super.push(entity);
    }

    /**
     * convert WpStay value to ticks
     */
    public static int wpStayTime2Ticks(int wpStay) {
        return WaypointStayTime.toTicks(wpStay);
    }

    /** Day time of the last timekeeping announcement; see {@link TimekeepingRules}. */
    private long lastTimeSoundDayTime = TimekeepingRules.NONE;

    /**
     * Play timekeeping sound for the current hour.
     * Called every tick from aiStep; plays once per hour boundary even while
     * the day time is frozen on it.
     * Sound type = hour + 10 (types 10-33 for hours 0-23).
     */
    public void playTimeSound() {
        long dayTime = this.level().getDayTime();
        int hour = TimekeepingRules.hourToAnnounce(dayTime, this.lastTimeSoundDayTime);
        if (hour >= 0) {
            this.lastTimeSoundDayTime = dayTime;
            SoundEvent sound = ModSounds.getCustomSound(hour + 10, this.getShipClass(), this.getRandom());
            if (sound != null) {
                this.playVoice(sound, (float) ConfigHandler.volumeTimekeeping(), this.getVoicePitch());
            }
        }
    }

    /**
     * Update searchlight block placement.
     */
    public void updateSearchlight() {
        if (!ConfigHandler.canSearchlight()
                || this.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) != 0) {
            return;
        }
        if (this.getStateMinor(ID.M.LevelSearchlight) <= 0)
            return;
        if (this.getStateFlag(ID.F.NoFuel) || !this.isAlive())
            return;

        BlockPos pos = this.blockPosition();
        if (this.level().getMaxLocalRawBrightness(pos) < 11)
            BlockHelper.placeLightBlock(this.level(), pos);
        else
            BlockHelper.updateNearbyLightBlock(this.level(), pos);
    }

    /**
     * Update mount entity summoning.
     */
    public void updateMountSummon() {
        if (!(this.level() instanceof ServerLevel serverLevel) || !this.isAlive()
                || !this.hasShipMounts() || !this.canSummonMounts())
            return;

        // check if already riding
        if (this.isPassenger())
            return;

        // A dismounted or just-loaded orphan may not have ticked yet. Do not
        // create a duplicate in that interval, even when it is far from us.
        for (Entity entity : serverLevel.getAllEntities()) {
            if (entity instanceof BasicEntityMount existing && existing.isAlive() && existing.hasHost(this)) {
                return;
            }
        }

        BasicEntityMount mount = this.summonMountEntity();
        if (mount == null) {
            return;
        }
        mount.setPos(this.getX(), this.getY(), this.getZ());
        mount.setHost(this);
        this.level().addFreshEntity(mount);

        for (Entity passenger : new ArrayList<>(this.getPassengers())) {
            passenger.stopRiding();
        }
        this.startRiding(mount, true);
        LogHelper.diag("DIAG: mount summon host=" + this + " mount=" + mount);
        mount.sendSyncPacket(4);
        LogHelper.diag("DIAG: mount summon sync sent mount=" + mount.getId()
                + " host=" + mount.getHostEntity());
    }

    /**
     * Summon mount entity for this ship. Override in subclass for specific mount.
     */
    @Nullable
    public BasicEntityMount summonMountEntity() {
        return null;
    }

    /**
     * Get inventory page size.
     */
    public int getInventoryPageSize() {
        return Mth.clamp(this.getStateMinor(ID.M.DrumState), 0, ContainerShipInventory.INV_PAGES - 1);
    }

    /**
     * Set inventory page size.
     */
    public void setInventoryPageSize(int par1) {
        // [PORT] 1.10.2 parity: the original writes StateMinor[DrumState], which is
        // what getInventoryPageSize() reads back. The port wrote the capability's own
        // inventoryPage field instead, so this setter never changed the page count.
        this.setStateMinor(ID.M.DrumState, par1);
    }

    // ========== Batch 2: Timer/Update Methods ==========

    /**
     * Update client-side timers for animation.
     */
    protected void updateClientTimer() {
        // attack motion timer
        if (this.StateTimer[ID.T.AttackTime] > 0)
            this.StateTimer[ID.T.AttackTime]--;

        // caress reaction time
        if (this.StateTimer[ID.T.Emotion3Time] > 0) {
            this.StateTimer[ID.T.Emotion3Time]--;

            if (this.StateTimer[ID.T.Emotion3Time] == 0) {
                this.setStateEmotion(ID.S.Emotion3, 0, false);
            }
        }
    }

    /**
     * Update both-side timers (mount skill cooldowns).
     */
    protected void updateBothSideTimer() {
        if (this.StateTimer[ID.T.MountSkillCD1] > 0)
            this.StateTimer[ID.T.MountSkillCD1]--;
        if (this.StateTimer[ID.T.MountSkillCD2] > 0)
            this.StateTimer[ID.T.MountSkillCD2]--;
        if (this.StateTimer[ID.T.MountSkillCD3] > 0)
            this.StateTimer[ID.T.MountSkillCD3]--;
        if (this.StateTimer[ID.T.MountSkillCD4] > 0)
            this.StateTimer[ID.T.MountSkillCD4]--;
        if (this.StateTimer[ID.T.MountSkillCD5] > 0)
            this.StateTimer[ID.T.MountSkillCD5]--;
    }

    /**
     * Update client body rotation based on movement direction.
     */
    protected void updateClientBodyRotate() {
        if (!this.isPassenger()) {
            if (Math.abs(this.getX() - this.xOld) > 0.1F
                    || Math.abs(this.getZ() - this.zOld) > 0.1F) {
                double dx = this.getX() - this.xOld;
                double dz = this.getZ() - this.zOld;
                float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90F;
                this.setYRot(yaw);
            }
        }
    }

    // ========== Batch 3: Emotion/Reaction System ==========

    /**
     * Full applyParticleEmotion - sends particle packets.
     */
    public void applyParticleEmotion(int type) {
        float h = this.isOrderedToSit() ? this.getBbHeight() * 0.4F : this.getBbHeight() * 0.45F;

        if (!this.level().isClientSide()) {
            ModNetworking.sendToAllTracking(
                    new S2CSpawnParticlePacket((byte) 36, this.getId(),
                            new byte[]{(byte) (((int) (h * 100)) >> 8), (byte) ((int) (h * 100) & 0xFF),
                                    0, (byte) type}),
                    this);
        } else {
            ParticleHelper.spawnEmotionParticle(this, h, 0, type);
        }
    }

    /**
     * Reaction when owner caresses the ship (normal mode).
     * Shows different emotions based on morale level and hit body part.
     */
    public void reactionNormal() {
        int m = this.getMorale();
        int body = this.getHitBodyID();
        int baseMorale = (int) ((float) ConfigHandler.caressBaseMorale() * 2.5F);

        switch (BuffHelper.getMoraleLevel(m)) {
            case ID.Morale.Excited:
                if (body == getSensitiveBody()) {
                    this.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);
                    if (this.random.nextInt(2) == 0)
                        applyParticleEmotion(31); // shy
                    else
                        applyParticleEmotion(10); // dizzy
                    if (m < (int) (ID.Morale.L_Excited * 1.5F))
                        this.addMorale(baseMorale * 3 + this.random.nextInt(baseMorale + 1));
                } else {
                    this.setStateEmotion(ID.S.Emotion, ID.Emotion.XD, true);
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            if (this.getStateFlag(ID.F.IsMarried))
                                applyParticleEmotion(15); // kiss
                            else
                                applyParticleEmotion(1); // heart
                            break;
                        default:
                            if (this.random.nextInt(2) == 0)
                                applyParticleEmotion(1); // heart
                            else
                                applyParticleEmotion(7); // note
                            break;
                    }
                }
                break;
            case ID.Morale.Happy:
                this.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);
                if (body == getSensitiveBody()) {
                    if (this.getStateFlag(ID.F.IsMarried)) {
                        if (this.random.nextInt(2) == 0)
                            applyParticleEmotion(31);
                        else
                            applyParticleEmotion(10);
                    } else {
                        applyParticleEmotion(10);
                    }
                    this.addMorale(baseMorale + this.random.nextInt(baseMorale + 1));
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            if (this.getStateFlag(ID.F.IsMarried))
                                applyParticleEmotion(1);
                            else
                                applyParticleEmotion(16); // haha
                            break;
                        default:
                            if (this.random.nextInt(2) == 0)
                                applyParticleEmotion(1);
                            else
                                applyParticleEmotion(7);
                            break;
                    }
                }
                break;
            case ID.Morale.Normal:
                if (body == getSensitiveBody()) {
                    this.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);
                    if (this.getStateFlag(ID.F.IsMarried))
                        applyParticleEmotion(19); // lick
                    else
                        applyParticleEmotion(18); // sigh
                    this.addMorale(baseMorale + this.random.nextInt(baseMorale + 1));
                    if (this.random.nextInt(6) == 0) {
                        this.pushAITarget();
                        this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(), this.getVoicePitch());
                    }
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            if (this.getStateFlag(ID.F.IsMarried))
                                applyParticleEmotion(1);
                            else
                                applyParticleEmotion(27); // -w-
                            if (this.random.nextInt(8) == 0) {
                                this.pushAITarget();
                                this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(),
                                        this.getVoicePitch());
                            }
                            break;
                        default:
                            switch (this.random.nextInt(7)) {
                                case 1 -> applyParticleEmotion(30); // pif
                                case 3 -> applyParticleEmotion(7); // note
                                case 4 -> applyParticleEmotion(26); // ya
                                case 6 -> applyParticleEmotion(11); // find
                                default -> applyParticleEmotion(29); // blink
                            }
                            break;
                    }
                }
                break;
            case ID.Morale.Tired:
                if (body == getSensitiveBody()) {
                    this.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);
                    applyParticleEmotion(32); // hmm
                    this.addMorale(this.random.nextInt(baseMorale + 1));
                    if (this.random.nextInt(2) == 0) {
                        this.pushAITarget();
                        this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(), this.getVoicePitch());
                    } else if (this.aiTarget != null && this.random.nextInt(8) == 0) {
                        switch (this.random.nextInt(3)) {
                            case 0 -> attackEntityWithAmmo(this.aiTarget);
                            case 1 -> attackEntityWithHeavyAmmo(this.aiTarget);
                            default -> doHurtTarget(this.aiTarget);
                        }
                    }
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, true);
                            applyParticleEmotion(32);
                            if (this.random.nextInt(4) == 0) {
                                this.pushAITarget();
                                this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(),
                                        this.getVoicePitch());
                            }
                            break;
                        default:
                            switch (this.random.nextInt(5)) {
                                case 1 -> applyParticleEmotion(30);
                                case 2 -> applyParticleEmotion(2); // panic
                                case 4 -> applyParticleEmotion(3); // ?
                                default -> applyParticleEmotion(0); // sweat
                            }
                            break;
                    }
                }
                break;
            default: // exhausted
                if (body == getSensitiveBody()) {
                    this.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);
                    applyParticleEmotion(6); // angry
                    this.addMorale((baseMorale * 10 + this.random.nextInt(baseMorale * 5 + 1)) * -1);
                    this.pushAITarget();
                    this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(), this.getVoicePitch());
                    if (this.aiTarget != null && this.random.nextInt(3) == 0) {
                        switch (this.random.nextInt(3)) {
                            case 0 -> attackEntityWithAmmo(this.aiTarget);
                            case 1 -> attackEntityWithHeavyAmmo(this.aiTarget);
                            default -> doHurtTarget(this.aiTarget);
                        }
                    }
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            setStateEmotion(ID.S.Emotion, ID.Emotion.T_T, true);
                            if (this.random.nextInt(3) == 0)
                                applyParticleEmotion(6);
                            else
                                applyParticleEmotion(32);
                            if (this.random.nextInt(2) == 0) {
                                this.pushAITarget();
                                this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(),
                                        this.getVoicePitch());
                            } else if (this.aiTarget != null && this.random.nextInt(5) == 0) {
                                switch (this.random.nextInt(3)) {
                                    case 0 -> attackEntityWithAmmo(this.aiTarget);
                                    case 1 -> attackEntityWithHeavyAmmo(this.aiTarget);
                                    default -> doHurtTarget(this.aiTarget);
                                }
                            }
                            break;
                        default:
                            switch (this.random.nextInt(5)) {
                                case 1 -> applyParticleEmotion(8); // cry
                                case 2 -> applyParticleEmotion(2); // panic
                                case 3 -> applyParticleEmotion(20); // orz
                                case 4 -> applyParticleEmotion(5); // ...
                                default -> applyParticleEmotion(34); // lll
                            }
                            break;
                    }
                }
                break;
        }
    }

    /**
     * Reaction when stranger caresses the ship.
     */
    public void reactionStranger() {
        int body = this.getHitBodyID();

        if (body == getSensitiveBody()) {
            this.setStateEmotion(ID.S.Emotion, ID.Emotion.ANGRY, true);
            if (this.random.nextInt(2) == 0)
                applyParticleEmotion(6);
            else
                applyParticleEmotion(22); // x
            if (this.random.nextInt(2) == 0) {
                this.pushAITarget();
                this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(), this.getVoicePitch());
            } else if (this.aiTarget != null && this.random.nextInt(4) == 0) {
                switch (this.random.nextInt(3)) {
                    case 0 -> attackEntityWithAmmo(this.aiTarget);
                    case 1 -> attackEntityWithHeavyAmmo(this.aiTarget);
                    default -> doHurtTarget(this.aiTarget);
                }
            }
        } else {
            this.setStateEmotion(ID.S.Emotion, ID.Emotion.O_O, true);
            switch (body) {
                case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                    if (this.random.nextInt(2) == 0)
                        applyParticleEmotion(6);
                    else
                        applyParticleEmotion(5); // ...
                    if (this.random.nextInt(4) == 0) {
                        this.pushAITarget();
                        this.playVoice(this.getCustomSound(5, this), this.getSoundVolume(), this.getVoicePitch());
                    } else if (this.aiTarget != null && this.random.nextInt(8) == 0) {
                        switch (this.random.nextInt(3)) {
                            case 0 -> attackEntityWithAmmo(this.aiTarget);
                            case 1 -> attackEntityWithHeavyAmmo(this.aiTarget);
                            default -> doHurtTarget(this.aiTarget);
                        }
                    }
                    break;
                default:
                    switch (this.random.nextInt(7)) {
                        case 1 -> applyParticleEmotion(9); // hungry
                        case 2 -> applyParticleEmotion(2); // panic
                        case 3 -> applyParticleEmotion(20); // orz
                        case 4 -> applyParticleEmotion(8); // cry
                        case 5 -> applyParticleEmotion(0); // sweat
                        default -> applyParticleEmotion(34); // lll
                    }
                    break;
            }
        }
    }

    /**
     * Reaction emotes when attacking.
     */
    public void reactionAttack() {
        if (BuffHelper.getMoraleLevel(this.getMorale()) == ID.Morale.Excited) {
            this.setStateEmotion(ID.S.Emotion, ID.Emotion.XD, true);
            switch (this.random.nextInt(8)) {
                case 1 -> applyParticleEmotion(33); // :p
                case 2 -> applyParticleEmotion(17); // gg
                case 3 -> applyParticleEmotion(19); // lick
                case 4 -> applyParticleEmotion(16); // ha
                default -> applyParticleEmotion(7); // note
            }
        } else {
            switch (this.random.nextInt(8)) {
                case 1 -> applyParticleEmotion(14); // +_+
                case 2 -> applyParticleEmotion(30); // pif
                case 3 -> applyParticleEmotion(7); // note
                case 4 -> applyParticleEmotion(4); // !
                case 5 -> applyParticleEmotion(7); // note
                default -> applyParticleEmotion(6); // angry
            }
        }
    }

    /**
     * Reaction emotes when damaged.
     */
    public void reactionDamaged() {
        int body = this.getHitBodyID();

        switch (BuffHelper.getMoraleLevel(this.getMorale())) {
            case ID.Morale.Excited, ID.Morale.Happy, ID.Morale.Normal:
                if (body == getSensitiveBody()) {
                    applyParticleEmotion(6);
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            applyParticleEmotion(6);
                            break;
                        default:
                            switch (this.random.nextInt(7)) {
                                case 1 -> applyParticleEmotion(30);
                                case 2 -> applyParticleEmotion(5);
                                case 3 -> applyParticleEmotion(2);
                                case 4 -> applyParticleEmotion(3);
                                default -> applyParticleEmotion(8);
                            }
                            break;
                    }
                }
                break;
            default: // tired, exhausted
                if (body == getSensitiveBody()) {
                    applyParticleEmotion(10);
                } else {
                    switch (body) {
                        case ID.Body.UBelly, ID.Body.Butt, ID.Body.Chest, ID.Body.Face:
                            applyParticleEmotion(10);
                            break;
                        default:
                            switch (this.random.nextInt(7)) {
                                case 1 -> applyParticleEmotion(30);
                                case 2 -> applyParticleEmotion(5);
                                case 3 -> applyParticleEmotion(2);
                                case 4 -> applyParticleEmotion(3);
                                case 5 -> applyParticleEmotion(0);
                                default -> applyParticleEmotion(8);
                            }
                            break;
                    }
                }
                break;
        }
    }

    /**
     * Reaction emotes when idle.
     */
    public void reactionIdle() {
        switch (BuffHelper.getMoraleLevel(this.getMorale())) {
            case ID.Morale.Excited, ID.Morale.Happy:
                if (this.getStateFlag(ID.F.IsMarried) && this.random.nextInt(2) == 0) {
                    if (this.random.nextInt(3) == 1) {
                        applyParticleEmotion(31);
                    } else {
                        applyParticleEmotion(15);
                    }
                    return;
                }
                switch (this.random.nextInt(10)) {
                    case 1 -> applyParticleEmotion(33);
                    case 2 -> applyParticleEmotion(17);
                    case 3 -> applyParticleEmotion(19);
                    case 4 -> applyParticleEmotion(9);
                    case 5 -> applyParticleEmotion(1);
                    case 6 -> applyParticleEmotion(15);
                    case 7 -> applyParticleEmotion(16);
                    case 8 -> applyParticleEmotion(14);
                    default -> applyParticleEmotion(7);
                }
                break;
            case ID.Morale.Normal:
                if (this.getStateFlag(ID.F.IsMarried) && this.random.nextInt(2) == 0) {
                    if (this.random.nextInt(3) == 1) {
                        applyParticleEmotion(1);
                    } else {
                        applyParticleEmotion(15);
                    }
                    return;
                }
                switch (this.random.nextInt(8)) {
                    case 1 -> applyParticleEmotion(11);
                    case 2 -> applyParticleEmotion(3);
                    case 3 -> applyParticleEmotion(13);
                    case 4 -> applyParticleEmotion(9);
                    case 5 -> applyParticleEmotion(18);
                    case 7 -> applyParticleEmotion(16);
                    default -> applyParticleEmotion(29);
                }
                break;
            default: // tired, exhausted
                switch (this.random.nextInt(8)) {
                    case 1 -> applyParticleEmotion(0);
                    case 2 -> applyParticleEmotion(2);
                    case 3 -> applyParticleEmotion(3);
                    case 4 -> applyParticleEmotion(8);
                    case 5 -> applyParticleEmotion(10);
                    case 6 -> applyParticleEmotion(20);
                    default -> applyParticleEmotion(32);
                }
                break;
        }
    }

    /**
     * Reaction emotes on command.
     */
    public void reactionCommand() {
        switch (BuffHelper.getMoraleLevel(this.getMorale())) {
            case ID.Morale.Excited, ID.Morale.Happy, ID.Morale.Normal:
                switch (this.random.nextInt(7)) {
                    case 1 -> applyParticleEmotion(21); // o
                    case 2 -> applyParticleEmotion(4); // !
                    case 3 -> applyParticleEmotion(14); // +_+
                    case 4 -> applyParticleEmotion(11); // find
                    default -> applyParticleEmotion(13); // nod
                }
                break;
            default: // tired, exhausted
                switch (this.random.nextInt(8)) {
                    case 1 -> applyParticleEmotion(0);
                    case 2 -> applyParticleEmotion(33);
                    case 3 -> applyParticleEmotion(3);
                    case 5 -> applyParticleEmotion(10);
                    case 6 -> applyParticleEmotion(13);
                    default -> applyParticleEmotion(32);
                }
                break;
        }
    }

    /**
     * Reaction emotes on shock.
     */
    public void reactionShock() {
        switch (this.random.nextInt(8)) {
            case 1 -> applyParticleEmotion(0); // drop
            case 2 -> applyParticleEmotion(8); // cry
            case 3 -> applyParticleEmotion(4); // !
            default -> applyParticleEmotion(12); // omg
        }
    }

    // ========== Batch 4: Coordinate-based Heavy Attack ==========

    /**
     * Heavy ammo attack on coordinate position (for naval bombardment).
     */
    public boolean attackEntityWithHeavyAmmo(BlockPos target) {
        if (RuBurstAttackGate.supported(this)) return RuBurstAttackGate.start(this, target);
        if (target == null)
            return false;
        if (!decrAmmoNum(1, this.getAmmoConsumption()))
            return false;

        addShipExp(ConfigHandler.expGain[2]);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[1]);
        decrMorale(2);
        setCombatTick(this.tickCount);

        // play attack sound
        applySoundAtAttacker(2, this);
        applyParticleAtAttacker(2, this, this);

        double tarX = target.getX();
        float tarY = (float) target.getY();
        double tarZ = target.getZ();

        // heavy shots can miss their aim point (see attackEntityWithHeavyAmmo(Entity))
        float dist = (float) Math.sqrt(this.distanceToSqr(
                target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D));
        if (this.random.nextFloat() <= CombatHelper.calcMissRate(this, dist)) {
            double[] aim = CombatHelper.calcMissAimPoint(tarX, tarY, tarZ, this.getX(), this.getZ(),
                    0F, this.random.nextFloat(), this.random.nextFloat(), this.random.nextFloat());
            tarX = aim[0];
            tarY = (float) aim[1];
            tarZ = aim[2];
            ParticleHelper.spawnAttackTextParticle(this, 0); // miss indicator
        }

        // get attack value
        float atk = getAttackBaseDamage(2, null);

        // spawn missile
        summonMissile(2, atk, tarX, tarY, tarZ, 1F);

        applyEmotesReaction(3);

        if (ConfigHandler.canFlare())
            flareTarget(target);

        return true;
    }
}
