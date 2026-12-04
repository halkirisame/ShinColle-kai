package com.lulan.shincolle.entity.destroyer;

import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShipSmall;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Values;
import com.lulan.shincolle.utility.CalcHelper;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Destroyer Inazuma entity.
 * model state: 0:cannon
 */
public class EntityDestroyerInazuma extends BasicEntityShipSmall implements IShipRiderType {

    public EntityDestroyerInazuma(EntityType<? extends EntityDestroyerInazuma> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.DESTROYER);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.DDInazuma);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.DESTROYER);
        this.setStateMinor(ID.M.NumState, 1);
        this.setGrudgeConsumption(ConfigHandler.consumeGrudgeShip[ID.ShipConsume.DD]);
        this.setAmmoConsumption(ConfigHandler.consumeAmmoShip[ID.ShipConsume.DD]);
        this.ModelPos = new float[]{0F, 25F, 0F, 45F};

        // set attack type
        this.StateFlag[ID.F.AtkType_AirLight] = false;
        this.StateFlag[ID.F.AtkType_AirHeavy] = false;
        this.StateFlag[ID.F.CanPickItem] = true;

        this.postInit();
    }

    /**
     * Equip type: 1=cannon+misc, 2=cannon+airplane+misc, 3=airplane+misc
     */
    public int getEquipType() {
        return 1;
    }

    @Override
    protected float getStandingEyeHeight(Pose pose, EntityDimensions size) {
        return 1.4F;
    }

    @Override
    public int getRiderType() {
        return DivisionSixRiding.riderType(this);
    }

    @Override
    public void setRiderType(int type) {
    }

    public boolean isRaiden() {
        var passengers = this.getPassengers();
        for (int i = 0, n = passengers.size(); i < n; i++) {
            if (passengers.get(i) instanceof EntityDestroyerIkazuchi) {
                return true;
            }
        }
        return false;
    }

    @Override
    public int getRidingState() {
        return getRiderType() == 7 ? 3 : isRaiden() ? 2 : getRiderType() == 3 ? 1 : 0;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        LivingEntity passenger = super.getControllingPassenger();
        return passenger instanceof EntityDestroyerIkazuchi ? null : passenger;
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        Entity vehicle = this.getVehicle();
        boolean accepted = super.hurt(source, amount);
        if (accepted && !this.level().isClientSide()) DivisionSixRiding.dismount(this, vehicle);
        return accepted;
    }

    @Override
    public void setStateFlag(int id, boolean value) {
        super.setStateFlag(id, value);
        if (id == ID.F.NoFuel && value && !this.level().isClientSide()) {
            DivisionSixRiding.dismount(this, this.getVehicle());
        }
    }

    @Override
    public void setStateMinor(int id, int value) {
        super.setStateMinor(id, value);
        if (id == ID.M.CraneState && this.getStateMinor(id) > 0 && !this.level().isClientSide()) {
            DivisionSixRiding.dismount(this, this.getVehicle());
        }
    }

    @Override
    public void setAIList() {
        super.setAIList();

        this.goalSelector.addGoal(11, new ShipRangeAttackGoal(this));

        // pick item
        this.goalSelector.addGoal(20, new ShipPickItemGoal(this, 4.0F));
    }

    @Override
    public void aiStep() {
        super.aiStep();
        DivisionSixRiding.tick(this);

        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                // marriage aura: speed boost to owner
                java.util.UUID ownerUUID = this.getOwnerUUID();
                Player player = ownerUUID != null ? this.level().getPlayerByUUID(ownerUUID) : null;
                if (player != null && getStateFlag(ID.F.IsMarried) && getStateFlag(ID.F.UseRingEffect) &&
                        getStateMinor(ID.M.NumGrudge) > 0 &&
                        this.distanceToSqr(player) < 256.0D) {
                    int level = getStateMinor(ID.M.ShipLevel) / 45;
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED,
                            80 + getStateMinor(ID.M.ShipLevel), level, false, false));
                }
            }
        }
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        if (passenger instanceof EntityDestroyerIkazuchi) {
            double y = this.getY() + passenger.getMyRidingOffset()
                    + (this.isOrderedToSit() ? 0.26F : 0.68F)
                    + (this.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED ? -0.6D : -0.45D);
            float[] rotated = CalcHelper.rotateXZByAxis(-0.2F, 0F, this.yBodyRot * Values.N.DIV_PI_180, 1F);
            callback.accept(passenger, this.getX() + rotated[1], y, this.getZ() + rotated[0]);
            DivisionSixRiding.alignPassenger(this, passenger);
        } else {
            super.positionRider(passenger, callback);
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        if (this.isOrderedToSit()) {
            if (getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                return this.getBbHeight() * -0.04F;
            } else {
                return this.getBbHeight() * 0.16F;
            }
        } else {
            return this.getBbHeight() * 0.67F;
        }
    }
}
