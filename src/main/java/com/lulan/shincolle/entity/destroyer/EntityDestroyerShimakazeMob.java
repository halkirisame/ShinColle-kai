package com.lulan.shincolle.entity.destroyer;

import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityRensouhouMob;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.utility.CombatHelper;
import com.lulan.shincolle.utility.ParticleHelper;

import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * model state:
 * 0:rensouhou type, 1:cannon, 2:hair anchor, 3:hat1, 4:hat2, 5:hat3
 * if 3 & 4 false = no hat
 */
public class EntityDestroyerShimakazeMob extends BasicEntityShipHostile {

    public int numRensouhou;
    private float entityWidth = 0.5F;
    private float entityHeight = 1.6F;

    public EntityDestroyerShimakazeMob(EntityType<? extends EntityDestroyerShimakazeMob> type, Level level) {
        super(type, level);

        // init values
        this.setStateMinor(ID.M.ShipClass, ID.ShipClass.DDShimakaze);
        this.setStateMinor(ID.M.ShipType, ID.ShipType.DESTROYER);
        this.setStateMinor(ID.M.DamageType, ID.ShipDmgType.DESTROYER);
        this.setStateMinor(ID.M.NumState, 6);
        this.numRensouhou = 10;

        // hostile flags: no air attacks
        this.StateFlag[ID.F.AtkType_AirLight] = false;
        this.StateFlag[ID.F.AtkType_AirHeavy] = false;

        // unlimited ammo/grudge for hostile entity
        this.StateMinor[ID.M.NumAmmoLight] = 999;
        this.StateMinor[ID.M.NumAmmoHeavy] = 999;
        this.StateMinor[ID.M.NumGrudge] = 999;
        this.setAmmoConsumption(1);

        this.bossBarColor = BossEvent.BossBarColor.YELLOW;

        // model display
        this.setStateEmotion(ID.S.State, this.random.nextInt(64), false);

        this.postInit();
    }

    @Override
    public void setSizeWithScaleLevel() {
        switch (this.getScaleLevel()) {
            case 3:
                this.entityWidth = 1.7F;
                this.entityHeight = 6.4F;
                break;
            case 2:
                this.entityWidth = 1.3F;
                this.entityHeight = 4.8F;
                break;
            case 1:
                this.entityWidth = 0.9F;
                this.entityHeight = 3.2F;
                break;
            default:
                this.entityWidth = 0.5F;
                this.entityHeight = 1.6F;
                break;
        }
        this.refreshDimensions();
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        return EntityDimensions.fixed(this.entityWidth, this.entityHeight);
    }

    @Override
    public boolean attackEntityWithAmmo(Entity target) {
        if (this.numRensouhou <= 0) return false;
        this.numRensouhou--;
        if (this.random.nextInt(10) > 7) {
            this.playSound(ModSounds.SHIP_HIT.get(), this.getSoundVolume(), this.getVoicePitch());
        }
        triggerAttackAnimation();
        EntityRensouhouMob summon = new EntityRensouhouMob(ModEntities.RENSOUHOU_MOB.get(), this.level());
        summon.initAttrs(this, target, this.getScaleLevel());
        this.level().addFreshEntity(summon);
        applyEmotesReaction(3);
        return true;
    }

    @Override
    public boolean attackEntityWithHeavyAmmo(Entity target) {
        float damage = getAttackBaseDamage(2, target) * 0.9F;
        float launchY = (float) this.getY() + this.getBbHeight() * 0.7F;
        int moveType = CombatHelper.calcMissileMoveType(this, target.getY(), 2);
        if (moveType == 1) moveType = 0;

        this.playSound(ModSounds.SHIP_FIREHEAVY.get(), (float) ConfigHandler.volumeAttack(), this.getVoicePitch() * 0.85F);
        this.playSound(ModSounds.SHIP_FIREHEAVY.get(), (float) ConfigHandler.volumeAttack(), this.getVoicePitch() * 0.8F);
        this.playSound(ModSounds.SHIP_FIREHEAVY.get(), (float) ConfigHandler.volumeAttack(), this.getVoicePitch() * 0.9F);
        if (this.random.nextInt(10) > 7) {
            this.playSound(ModSounds.SHIP_HIT.get(), this.getSoundVolume(), this.getVoicePitch());
        }

        Vec3 distance = target.position().subtract(this.position());
        double length = distance.length();
        double tarX = target.getX();
        float tarY = (float) target.getY();
        double tarZ = target.getZ();
        if (length < 6D) {
            Vec3 extension = distance.normalize().scale(6D - length);
            tarX += extension.x;
            tarY += (float) extension.y;
            tarZ += extension.z;
        }
        tarY += target.getBbHeight() * 0.1F;
        if (this.random.nextFloat() <= CombatHelper.calcMissRate(this, (float) length)) {
            double[] aim = CombatHelper.calcMissAimPoint(tarX, tarY, tarZ, this.getX(), this.getZ(),
                    target.getBbWidth(), this.random.nextFloat(), this.random.nextFloat(), this.random.nextFloat());
            tarX = aim[0];
            tarY = (float) aim[1];
            tarZ = aim[2];
            ParticleHelper.spawnAttackTextParticle(this, 0);
        }
        triggerAttackAnimation();

        double spread = 3D + this.getScaleLevel() * 0.5D;
        double[][] offsets = {{0D, 0D}, {spread, spread}, {spread, -spread},
                {-spread, spread}, {-spread, -spread}};
        for (double[] offset : offsets) {
            EntityAbyssMissile missile = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), this.level());
            missile.initMissile(this, 0, moveType, damage, 0.08F, launchY,
                    tarX + offset[0], tarY, tarZ + offset[1], 160, 0.25F, 0.5F, 1.04F, 1.04F);
            this.level().addFreshEntity(missile);
        }
        applyEmotesReaction(3);
        return true;
    }

    // num rensouhou regeneration
    @Override
    public void aiStep() {
        super.aiStep();

        if (!this.level().isClientSide()) {
            // regenerate rensouhou every 128 ticks
            if (this.tickCount % 128 == 0) {
                if (this.numRensouhou < 10) {
                    this.numRensouhou++;
                }
            }
        }
    }

}
