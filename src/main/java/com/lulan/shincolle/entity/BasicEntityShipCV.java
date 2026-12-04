package com.lulan.shincolle.entity;

import com.lulan.shincolle.api.equipment.ResolvedShipEquipment;
import com.lulan.shincolle.equip.ShipEquipmentResolver;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.entity.other.EntityAirplane;
import com.lulan.shincolle.entity.other.EntityAirplaneTakoyaki;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.utility.BlockHelper;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Base class for carrier-type ships with aircraft attacks.
 * Manages aircraft counts and provides light/heavy aircraft spawn methods.
 * Subclasses can override getAttackAirplane() to change airplane types.
 * <p>
 * Aircraft counts are stored in StateMinor[ID.M.NumAirLight] and
 * StateMinor[ID.M.NumAirHeavy] to unify with save/load.
 * <p>
 * Ported from 1.10.2 BasicEntityShipCV.
 */
public abstract class BasicEntityShipCV extends BasicEntityShip implements IShipAircraftAttack {

    protected double launchHeight = 2.0D;

    /**
     * Max aircraft counts - dynamically recalculated from level and equipment
     */
    protected int maxAircraftLight = 6;
    protected int maxAircraftHeavy = 3;

    /**
     * Aircraft recovery delay counter (ticks down each tick, restocks when <= 0)
     */
    protected int delayAircraft = 0;

    /**
     * Equipment contribution already folded into the max aircraft counts, so an equipment-only
     * recalculation can replace it instead of adding to it again.
     */
    private int aircraftEquipLightBonus;
    private int aircraftEquipHeavyBonus;

    protected BasicEntityShipCV(EntityType<? extends BasicEntityShipCV> type, Level level) {
        super(type, level);
    }

    // ========== Aircraft Count (delegates to StateMinor) ==========

    @Override
    public int getNumAircraftLight() {
        return getStateMinor(ID.M.NumAirLight);
    }

    @Override
    public void setNumAircraftLight(int par1) {
        if (this.level().isClientSide()) {
            // client side has no max value reference, set directly
            setStateMinor(ID.M.NumAirLight, par1);
        } else {
            setStateMinor(ID.M.NumAirLight, par1);
            if (getNumAircraftLight() > maxAircraftLight) setStateMinor(ID.M.NumAirLight, maxAircraftLight);
            if (getNumAircraftLight() < 0) setStateMinor(ID.M.NumAirLight, 0);
        }
    }

    @Override
    public int getNumAircraftHeavy() {
        return getStateMinor(ID.M.NumAirHeavy);
    }

    @Override
    public void setNumAircraftHeavy(int par1) {
        if (this.level().isClientSide()) {
            setStateMinor(ID.M.NumAirHeavy, par1);
        } else {
            setStateMinor(ID.M.NumAirHeavy, par1);
            if (getNumAircraftHeavy() > maxAircraftHeavy) setStateMinor(ID.M.NumAirHeavy, maxAircraftHeavy);
            if (getNumAircraftHeavy() < 0) setStateMinor(ID.M.NumAirHeavy, 0);
        }
    }

    @Override
    public boolean hasAirLight() {
        return getStateMinor(ID.M.NumAirLight) > 0;
    }

    @Override
    public boolean hasAirHeavy() {
        return getStateMinor(ID.M.NumAirHeavy) > 0;
    }

    /**
     * Carrier requires 6x ammo consumption for light aircraft launch
     */
    @Override
    public boolean hasAmmoLight() {
        return getStateMinor(ID.M.NumAmmoLight) >= 6 * getAmmoConsumption();
    }

    /**
     * Carrier requires 2x ammo consumption for heavy aircraft launch
     */
    @Override
    public boolean hasAmmoHeavy() {
        return getStateMinor(ID.M.NumAmmoHeavy) >= 2 * getAmmoConsumption();
    }

    public double getLaunchHeight() {
        return this.launchHeight;
    }

    // ========== Aircraft Restocking (attack-speed-based delay) ==========

    @Override
    public void aiStep() {
        super.aiStep();

        // server-side aircraft restocking with attack-speed-based delay
        if (!this.level().isClientSide()) {
            delayAircraft--;
            if (this.delayAircraft <= 0) {
                // calc delay from attack speed (original formula)
                float atkSpd = this.getAttrs().getAttackSpeed();
                delayAircraft = (int) ((float) ConfigHandler.cdAirplaneRecovery() / Math.max(atkSpd, 0.01F));
                if (delayAircraft > ConfigHandler.cdAirplaneRecovery()) {
                    delayAircraft = ConfigHandler.cdAirplaneRecovery();
                }
                // base delay
                delayAircraft += 20;

                this.setNumAircraftLight(this.getNumAircraftLight() + 1);
                this.setNumAircraftHeavy(this.getNumAircraftHeavy() + 1);
            }
        }
    }

    // ========== Dynamic Max Aircraft Calculation ==========

    @Override
    public void calcShipAttributesAddRaw() {
        super.calcShipAttributesAddRaw();

        // calc basic airplane max from level
        this.maxAircraftLight = 8 + getLevel() / 5;
        this.maxAircraftHeavy = 4 + getLevel() / 10;
        // the equipment contribution is no longer part of these values
        this.aircraftEquipLightBonus = 0;
        this.aircraftEquipHeavyBonus = 0;
    }

    @Override
    public void calcShipAttributesAddEquip() {
        super.calcShipAttributesAddEquip();

        // Replace the previous equipment contribution instead of adding to it again, so an
        // equipment-only recalculation cannot grow the caps on every equipment change.
        this.maxAircraftLight -= this.aircraftEquipLightBonus;
        this.maxAircraftHeavy -= this.aircraftEquipHeavyBonus;

        int numair = getNumOfAircraftEquip();
        this.aircraftEquipLightBonus = numair * 4;
        this.aircraftEquipHeavyBonus = numair * 2;
        this.maxAircraftLight += this.aircraftEquipLightBonus;
        this.maxAircraftHeavy += this.aircraftEquipHeavyBonus;

        // keep the current stock within the recalculated caps
        if (getNumAircraftLight() > this.maxAircraftLight) {
            setStateMinor(ID.M.NumAirLight, this.maxAircraftLight);
        }
        if (getNumAircraftHeavy() > this.maxAircraftHeavy) {
            setStateMinor(ID.M.NumAirHeavy, this.maxAircraftHeavy);
        }
    }

    /**
     * Count number of airplane equipment in equip slots
     */
    public int getNumOfAircraftEquip() {
        int airNum = 0;

        for (int i = 0; i < ContainerShipInventory.EQUIP_SLOTS; i++) {
            ItemStack stack = this.itemHandler.getStackInSlot(i);
            ResolvedShipEquipment equipment = ShipEquipmentResolver.resolveServer(stack).orElse(null);
            if (equipment != null
                    && equipment.isCompatibleWith(ResolvedShipEquipment.AIRCRAFT_COMPATIBILITY)
                    && !equipment.isCompatibleWith(ResolvedShipEquipment.CANNON_COMPATIBILITY)) {
                airNum++;
            }
        }

        return airNum;
    }

    // ========== Airplane Factory ==========

    /**
     * Air, liquid and blocks without collision leave room to launch, as in 1.10.2.
     */
    private boolean isLaunchPointSafe() {
        return BlockHelper.checkBlockSafe(this.level(), Mth.floor(this.getX()),
                Mth.floor(this.getY() + launchHeight), Mth.floor(this.getZ()));
    }

    /**
     * Create an airplane entity for attacking.
     * Subclasses can override to change airplane types.
     *
     * @param isLight true for light airplane, false for heavy (takoyaki)
     * @return new airplane entity (not yet spawned)
     */
    protected BasicEntityAirplane getAttackAirplane(boolean isLight) {
        if (isLight) {
            return new EntityAirplane(ModEntities.AIRPLANE.get(), this.level());
        } else {
            return new EntityAirplaneTakoyaki(ModEntities.AIRPLANE_TAKOYAKI.get(), this.level());
        }
    }

    // ========== Light Aircraft Attack ==========

    @Override
    public boolean attackEntityWithAircraft(Entity target) {
        // check aircraft and ammo availability
        // light air: costs 6 ammo light per launch
        if (this.getNumAircraftLight() <= 0
                || !decrAmmoNum(0, 6 * this.getAmmoConsumption())) {
            return false;
        }

        // 50% chance to clear target each attack (forces retargeting)
        if (this.random.nextInt(2) == 0) {
            this.setEntityTarget(null);
        }

        // consume aircraft slot (returned when airplane despawns)
        this.setNumAircraftLight(this.getNumAircraftLight() - 1);

        // experience, grudge, morale
        addShipExp(ConfigHandler.expGain[3]);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[ID.ShipConsume.LAir]);
        decrMorale(3);
        setCombatTick(this.tickCount);

        // calculate launch position
        float summonHeight = (float) (this.getY() + launchHeight);

        // check if launch position is safe - if not, spawn just above ship
        if (!isLaunchPointSafe()) {
            summonHeight = (float) this.getY() + 1F;
        }

        // adjust for riding mount
        if (this.getVehicle() instanceof BasicEntityMount) {
            summonHeight -= 1.5F;
        }

        // spawn airplane
        BasicEntityAirplane plane = getAttackAirplane(true);
        plane.initAttrs(this, target, 0, summonHeight);
        this.level().addFreshEntity(plane);

        // play sounds and particles
        applySoundAtAttacker(3, target);
        triggerAttackAnimation();
        applyEmotesReaction(3);

        return true;
    }

    // ========== Heavy Aircraft Attack ==========

    @Override
    public boolean attackEntityWithHeavyAircraft(Entity target) {
        // check aircraft and ammo availability
        // heavy air: costs 2 ammo heavy per launch
        if (this.getNumAircraftHeavy() <= 0
                || !decrAmmoNum(1, 2 * this.getAmmoConsumption())) {
            return false;
        }

        // 50% chance to clear target each attack
        if (this.random.nextInt(2) == 0) {
            this.setEntityTarget(null);
        }

        // consume aircraft slot
        this.setNumAircraftHeavy(this.getNumAircraftHeavy() - 1);

        // experience, grudge, morale
        addShipExp(ConfigHandler.expGain[4]);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[ID.ShipConsume.HAir]);
        decrMorale(4);
        setCombatTick(this.tickCount);

        // calculate launch position
        float summonHeight = (float) (this.getY() + launchHeight);

        if (!isLaunchPointSafe()) {
            summonHeight = (float) this.getY() + 0.5F;
        }

        if (this.getVehicle() instanceof BasicEntityMount) {
            summonHeight -= 1.5F;
        }

        // spawn heavy airplane
        BasicEntityAirplane plane = getAttackAirplane(false);
        plane.initAttrs(this, target, 0, summonHeight);
        this.level().addFreshEntity(plane);

        // play sounds and particles
        applySoundAtAttacker(4, target);
        triggerAttackAnimation();
        applyEmotesReaction(3);

        return true;
    }
}
