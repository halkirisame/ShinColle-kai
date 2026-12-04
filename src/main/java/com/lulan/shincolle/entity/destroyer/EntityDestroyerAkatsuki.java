package com.lulan.shincolle.entity.destroyer;

import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShipSmall;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Values;
import com.lulan.shincolle.utility.CalcHelper;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Destroyer Akatsuki entity.
 * model state: 0:cannon, 1:head, 2:weapon, 3:armor
 */
public class EntityDestroyerAkatsuki extends BasicEntityShipSmall implements IShipRiderType {

    public EntityDestroyerAkatsuki(EntityType<? extends EntityDestroyerAkatsuki> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.DESTROYER);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.DDAkatsuki);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.DESTROYER);
        this.setStateMinor(ID.M.NumState, 4);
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
    public int getRiderType() {
        int type = 0;
        for (Entity rider : this.getPassengers()) {
            if (rider instanceof EntityDestroyerHibiki) type |= 1;
            else if (rider instanceof EntityDestroyerInazuma) type |= 2;
            else if (rider instanceof EntityDestroyerIkazuchi) type |= 4;
        }
        return type;
    }

    @Override
    public void setRiderType(int type) {
    }

    @Override
    public int getRidingState() {
        return (getRiderType() & 1) != 0 ? 1 : 0;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        var member = DivisionSixRiding.passenger(passenger);
        if (member != null && allPassengersDivisionSix(this.getPassengers())) {
            return !DivisionSixRiding.aboard(this).contains(member);
        }
        return super.canAddPassenger(passenger);
    }

    private static boolean allPassengersDivisionSix(java.util.List<Entity> passengers) {
        for (int i = 0, n = passengers.size(); i < n; i++) {
            if (DivisionSixRiding.passenger(passengers.get(i)) == null) {
                return false;
            }
        }
        return true;
    }

    @Override
    public LivingEntity getControllingPassenger() {
        LivingEntity passenger = super.getControllingPassenger();
        return DivisionSixRiding.passenger(passenger) != null ? null : passenger;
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
    public void calcShipAttributesAddEquip() {
        super.calcShipAttributesAddEquip();
        if (getStateFlag(ID.F.IsMarried) && getStateFlag(ID.F.UseRingEffect)) {
            this.setStateMinor(ID.M.LevelSearchlight, 1);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        DivisionSixRiding.tick(this);

        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                // marriage aura: haste (dig speed) to owner
                java.util.UUID ownerUUID = this.getOwnerUUID();
                Player player = ownerUUID != null ? this.level().getPlayerByUUID(ownerUUID) : null;
                if (player != null && getStateFlag(ID.F.IsMarried) && getStateFlag(ID.F.UseRingEffect) &&
                        getStateMinor(ID.M.NumGrudge) > 0 &&
                        this.distanceToSqr(player) < 256.0D) {
                    int level = getStateMinor(ID.M.ShipLevel) / 30;
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.DIG_SPEED,
                            80 + getStateMinor(ID.M.ShipLevel), level, false, false));
                }
            }
        }
    }

    @Override
    protected void positionRider(Entity passenger, MoveFunction callback) {
        if (!this.hasPassenger(passenger)) return;
        double y = this.getY() + passenger.getMyRidingOffset();
        float z;
        if (passenger instanceof EntityDestroyerHibiki) {
            y += (this.isOrderedToSit() ? 0.22F : 0.68F) - 0.45D;
            z = -0.2F;
        } else if (passenger instanceof EntityDestroyerInazuma lightning) {
            lightning.setStateEmotion(ID.S.Emotion, this.getStateEmotion(ID.S.Emotion), false);
            y += (this.isOrderedToSit() ? -0.08F : 0.68F) + 0.1D;
            z = -0.48F;
        } else if (passenger instanceof EntityDestroyerIkazuchi) {
            EntityDestroyerInazuma lightning = null;
            var passengers = this.getPassengers();
            for (int i = 0, n = passengers.size(); i < n; i++) {
                if (passengers.get(i) instanceof EntityDestroyerInazuma found) {
                    lightning = found;
                    break;
                }
            }
            if (lightning == null) {
                super.positionRider(passenger, callback);
                DivisionSixRiding.alignPassenger(this, passenger);
                return;
            }
            y += this.isOrderedToSit() ? -0.08F : 0.68F;
            y += lightning.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED ? 0.5F : 0.6F;
            z = -0.68F;
        } else {
            super.positionRider(passenger, callback);
            DivisionSixRiding.alignPassenger(this, passenger);
            return;
        }
        float[] rotated = CalcHelper.rotateXZByAxis(z, 0F, this.yBodyRot * Values.N.DIV_PI_180, 1F);
        callback.accept(passenger, this.getX() + rotated[1], y, this.getZ() + rotated[0]);
        DivisionSixRiding.alignPassenger(this, passenger);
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
