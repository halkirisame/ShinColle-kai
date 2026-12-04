package com.lulan.shincolle.entity.battleship;

import com.lulan.shincolle.ai.ShipCarrierAttackGoal;
import com.lulan.shincolle.ai.ShipPickItemGoal;
import com.lulan.shincolle.ai.ShipRangeAttackGoal;
import com.lulan.shincolle.entity.BasicEntityShipCV;
import com.lulan.shincolle.entity.ShipInnateAttackEffects;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.utility.CombatHelper;
import com.lulan.shincolle.utility.TargetHelper;
import com.lulan.shincolle.utility.TeamHelper;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.ParticlePacketRoute;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.UUID;

/**
 * Battleship Re-class entity (carrier-type battleship).
 * model state: 0:head, 1:bag, 2:ear
 */
public class EntityBattleshipRe extends BasicEntityShipCV {

    public EntityBattleshipRe(EntityType<? extends EntityBattleshipRe> type, Level level) {
        super(type, level);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.BATTLESHIP);
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.BBRE);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.AVIATION);
        this.setStateMinor(ID.M.NumState, 3);
        this.setGrudgeConsumption(ConfigHandler.consumeGrudgeShip[ID.ShipConsume.BBV]);
        this.setAmmoConsumption(ConfigHandler.consumeAmmoShip[ID.ShipConsume.BBV]);
        this.ModelPos = new float[]{-6F, 25F, 0F, 40F};

        // set attack type: can use air attacks
        this.StateFlag[ID.F.AtkType_AirLight] = true;
        this.StateFlag[ID.F.AtkType_AirHeavy] = true;
        this.StateFlag[ID.F.CanPickItem] = true;

        // airplanes leave from the same point on the model as in 1.10.2
        this.launchHeight = 1.55F * 0.8F;

        this.postInit();
    }

    @Override
    public void calcShipAttributesAddRaw() {
        super.calcShipAttributesAddRaw();
        this.maxAircraftLight += this.getLevel() * 0.1F;
        this.maxAircraftHeavy += this.getLevel() * 0.05F;
        this.shipAttrs.setAttrsRaw(ID.Attrs.DHIT, this.shipAttrs.getAttrsRaw(ID.Attrs.DHIT) + 0.1F);
        this.shipAttrs.setAttrsRaw(ID.Attrs.THIT, this.shipAttrs.getAttrsRaw(ID.Attrs.THIT) + 0.1F);
    }

    /**
     * Equip type: 2=cannon+airplane+misc
     */
    @Override
    public int getEquipType() {
        return 2;
    }

    @Override
    public void calcShipAttributesAddEffect() {
        super.calcShipAttributesAddEffect();
        int level = this.getLevel();
        ShipInnateAttackEffects.put(this, ShipInnateAttackEffects.MINING_FATIGUE,
                level / 100, 100 + level, level);
    }

    @Override
    public void setAIList() {
        super.setAIList();

        // carrier attack (aircraft)
        this.goalSelector.addGoal(11, new ShipCarrierAttackGoal(this));

        // range attack (cannon)
        this.goalSelector.addGoal(12, new ShipRangeAttackGoal(this));

        // pick item
        this.goalSelector.addGoal(20, new ShipPickItemGoal(this, 4.0F));
    }

    @Override
    public void applyAttackPostMotion(int type, Entity target, boolean isTargetHurt, float atk) {
        if (type != 1 || !isTargetHurt) return;
        int remaining = (int) (this.getLevel() * 0.05F);
        for (Entity candidate : this.level().getEntities(this, target.getBoundingBox().inflate(3.5D))) {
            if (remaining <= 0) break;
            if (candidate == target || !candidate.isPickable() || TargetHelper.isEntityInvulnerable(candidate)
                    || TeamHelper.checkSameOwner(this, candidate)) continue;
            float damage = CombatHelper.applyCombatRateToDamage(this, candidate, true, 3F, atk * 0.2F);
            damage = CombatHelper.applyDamageReduceOnPlayer(candidate, damage);
            if (!TeamHelper.doFriendlyFire(this, candidate) || damage <= 0F) continue;
            remaining--;
            candidate.hurt(this.damageSources().mobAttack(this), damage);
            ModNetworking.sendToAllTracking(S2CSpawnParticlePacket.targetParameters(
                    ParticlePacketRoute.PURPLE_BEAM_TYPE, target.getId(), candidate.getId(),
                    target.getBbHeight() * 0.5D, 0.025D, 0.008D), this);
            candidate.playSound(this.getCustomSound(1, this), (float) ConfigHandler.volumeAttack(), 1F);
            applyParticleAtTarget(1, candidate);
        }
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (!this.level().isClientSide()) {
            if (this.tickCount % 128 == 0) {
                // marriage ring aura: damage resistance to owner only
                UUID ownerUUID = this.getOwnerUUID();
                Player player = ownerUUID != null ? this.level().getPlayerByUUID(ownerUUID) : null;
                if (player != null && getStateFlag(ID.F.IsMarried) && getStateFlag(ID.F.UseRingEffect) &&
                        getStateMinor(ID.M.NumGrudge) > 0 &&
                        this.distanceToSqr(player) < 256.0D) {
                    int shipLevel = getStateMinor(ID.M.ShipLevel);
                    int amp = shipLevel / 50;
                    int dur = 50 + shipLevel;
                    player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, dur, amp, false, false));
                }
            }
        }
    }

    @Override
    public double getPassengersRidingOffset() {
        if (this.isOrderedToSit()) {
            if (getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                return this.getBbHeight() * 0.35D;
            } else {
                return 0D;
            }
        } else {
            return this.getBbHeight() * 0.55D;
        }
    }

}
