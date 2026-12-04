package com.lulan.shincolle.entity.destroyer;

import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShipSmall;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;

import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Destroyer Hibiki entity.
 * model state: 0:cannon, 1:armor, 2:hat1, 3:hat2, 4:hat3
 */
public class EntityDestroyerHibiki extends BasicEntityShipSmall implements IShipRiderType {

    public EntityDestroyerHibiki(EntityType<? extends EntityDestroyerHibiki> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.DESTROYER);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.DDHibiki);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.DESTROYER);
        this.setStateMinor(ID.M.NumState, 5);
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

    @Override
    public int getRidingState() {
        return getRiderType() > 1 ? 2 : getRiderType() == 1 ? 1 : 0;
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
    public void calcShipAttributesAddRaw() {
        super.calcShipAttributesAddRaw();
        // add 30% dodge
        this.shipAttrs.setAttrsRaw(ID.Attrs.DODGE, this.shipAttrs.getAttrsRaw(ID.Attrs.DODGE) + 0.3F);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        DivisionSixRiding.tick(this);

        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                // marriage aura: jump boost to owner
                java.util.UUID ownerUUID = this.getOwnerUUID();
                Player player = ownerUUID != null ? this.level().getPlayerByUUID(ownerUUID) : null;
                if (player != null && getStateFlag(ID.F.IsMarried) && getStateFlag(ID.F.UseRingEffect) &&
                        getStateMinor(ID.M.NumGrudge) > 0 &&
                        this.distanceToSqr(player) < 256.0D) {
                    int level = getStateMinor(ID.M.ShipLevel) / 45 + 1;
                    player.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                            net.minecraft.world.effect.MobEffects.JUMP,
                            80 + getStateMinor(ID.M.ShipLevel), level, false, false));
                }
            }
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
