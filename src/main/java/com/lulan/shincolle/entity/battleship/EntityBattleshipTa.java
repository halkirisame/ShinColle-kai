package com.lulan.shincolle.entity.battleship;

import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipSummonAttack;
import com.lulan.shincolle.entity.other.EntityRensouhou;
import com.lulan.shincolle.entity.other.EntityRensouhouS;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;


/**
 * Battleship Ta-class entity (full-size base, summon attack).
 * model state: 0:unused (always summons the abyssal rensouhou), 1:cape, 2:armor
 */
public class EntityBattleshipTa extends BasicEntityShip implements IShipSummonAttack {

    public int numRensouhou;

    public EntityBattleshipTa(EntityType<? extends EntityBattleshipTa> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.BATTLESHIP);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.BBTA);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.BATTLESHIP);
        this.setStateMinor(ID.M.NumState, 3);
        this.setGrudgeConsumption(ConfigHandler.consumeGrudgeShip[ID.ShipConsume.BB]);
        this.setAmmoConsumption(ConfigHandler.consumeAmmoShip[ID.ShipConsume.BB]);
        this.ModelPos = new float[]{0F, 25F, 0F, 40F};
        this.numRensouhou = 0;

        // set attack type
        this.StateFlag[ID.F.AtkType_AirLight] = false;
        this.StateFlag[ID.F.AtkType_AirHeavy] = false;
        this.StateFlag[ID.F.CanPickItem] = true;

        this.postInit();
    }

    /**
     * Equip type: 1=cannon+misc
     */
    @Override
    public int getEquipType() {
        return 1;
    }

    @Override
    public int getNumServant() {
        return this.numRensouhou;
    }

    @Override
    public void setNumServant(int num) {
        this.numRensouhou = num;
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
        // bonus stats: +0.1 CRI, +0.1 MISS
        if (this.shipAttrs != null) {
            this.shipAttrs.setAttrsRaw(ID.Attrs.CRI, this.shipAttrs.getAttrsRaw(ID.Attrs.CRI) + 0.1F);
            this.shipAttrs.setAttrsRaw(ID.Attrs.MISS, this.shipAttrs.getAttrsRaw(ID.Attrs.MISS) + 0.1F);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                // regenerate rensouhou
                if (this.numRensouhou < 6) {
                    this.numRensouhou++;
                }

                // marriage ring aura: movement speed to the same-owner ships around, this one included
                int shipLevel = getStateMinor(ID.M.ShipLevel);
                this.applyMarriageFleetAura(shipLevel / 80, 50 + shipLevel, MobEffects.MOVEMENT_SPEED);
            }
        }
    }

    @Override
    public boolean attackEntityWithAmmo(Entity target) {
        // A turret slot is required before any ammo is spent; at zero slots the shot never fires.
        if (this.numRensouhou <= 0) return false;
        if (!decrAmmoNum(0, 4 * this.getAmmoConsumption())) return false;
        this.numRensouhou--;

        if (this.random.nextInt(10) > 7) {
            this.playVoice(getCustomSound(1, this), this.getSoundVolume(), this.getVoicePitch());
        }
        addShipExp(ConfigHandler.expGain[1] * 2);
        decrGrudgeNum(ConfigHandler.consumeGrudgeAction[0] * 4);
        decrMorale(1);
        setCombatTick(this.tickCount);
        triggerAttackAnimation();

        EntityRensouhou summon = createRensouhou();
        summon.initAttrs(this, target, 0);
        this.level().addFreshEntity(summon);
        applyEmotesReaction(3);
        if (ConfigHandler.canFlare()) this.flareTarget(target);
        return true;
    }

    private EntityRensouhou createRensouhou() {
        return new EntityRensouhouS(ModEntities.RENSOUHOU_S.get(), this.level());
    }

    @Override
    public int getHiddenAppearanceBits() {
        return 1;
    }

    @Override
    public double getPassengersRidingOffset() {
        if (this.isOrderedToSit()) {
            if (getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                return 0D;
            } else {
                return this.getBbHeight() * 0.47D;
            }
        } else {
            return this.getBbHeight() * 0.76D;
        }
    }
}
