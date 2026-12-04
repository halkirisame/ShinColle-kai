package com.lulan.shincolle.entity.hime;

import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShipSmall;
import com.lulan.shincolle.entity.IShipInvisible;
import com.lulan.shincolle.entity.ShipSupportAbilities;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/**
 * Submarine New Hime (SSNH) entity - stealthy submarine type with invisibility.
 * Provides INVISIBILITY to owner player and maintains self-invisible state.
 */
public class EntitySSNH extends BasicEntityShipSmall implements IShipRiderType, IShipInvisible {

    private int riderType;
    private final HimeRiding riding = new HimeRiding(this);
    private float invisibleLevel = 0.35F;

    @Override
    public void calcShipAttributesAddEquip() {
        super.calcShipAttributesAddEquip();
        com.lulan.shincolle.ai.ShipClassAttackGate.finalizeEquipment(this);
    }

    public EntitySSNH(EntityType<? extends EntitySSNH> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.HIME);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.SSNH);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.SUBMARINE);
        this.setStateMinor(ID.M.NumState, 3);
        this.setGrudgeConsumption(ConfigHandler.consumeGrudgeShip[ID.ShipConsume.SS]);
        this.setAmmoConsumption(ConfigHandler.consumeAmmoShip[ID.ShipConsume.SS]);
        this.ModelPos = new float[]{0F, 10F, 0F, 45F};

        // cannon only
        this.StateFlag[ID.F.AtkType_AirLight] = false;
        this.StateFlag[ID.F.AtkType_AirHeavy] = false;
        this.StateFlag[ID.F.CanPickItem] = true;

        this.postInit();
    }

    public int getEquipType() {
        return 1;
    }

    @Override
    public int getRiderType() {
        return this.riderType;
    }

    @Override
    public void setRiderType(int type) {
        this.riderType = type;
    }

    @Override
    public float getInvisibleLevel() {
        return this.invisibleLevel;
    }

    @Override
    public void setInvisibleLevel(float level) {
        this.invisibleLevel = level;
    }

    @Override
    public void setAIList() {
        super.setAIList();
        this.goalSelector.addGoal(11, new ShipRangeAttackGoal(this));
        this.goalSelector.addGoal(20, new ShipPickItemGoal(this, 4.0F));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            this.riding.tick();
        }

        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                ShipSupportAbilities.applySubmarineInvisibility(this, 80);
            }
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (com.lulan.shincolle.handler.AllySpellDamageGuard.shouldBlock(source, this)) {
            return false;
        }
        if (!this.level().isClientSide() && !source.is(DamageTypes.IN_WALL)) {
            this.riding.dismount();
        }
        return super.hurt(source, amount);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag nbt) {
        this.riding.beforeSave();
        super.addAdditionalSaveData(nbt);
    }

    @Override
    public double getPassengersRidingOffset() {
        if (this.isOrderedToSit()) {
            return this.getBbHeight() * 0.16F;
        } else {
            return this.getBbHeight() * 0.67F;
        }
    }
}
