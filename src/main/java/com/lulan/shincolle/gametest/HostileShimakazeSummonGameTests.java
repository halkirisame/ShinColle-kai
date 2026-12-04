package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.destroyer.EntityDestroyerShimakazeMob;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityRensouhouMob;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModSounds;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.CombatHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileShimakazeSummonGameTests {
    private HostileShimakazeSummonGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_hostile_shimakaze_summon")
    public static void hostileLightSummonsWithHostHealthAndRandomSafeOffset(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                EntityDestroyerShimakazeMob ship = ship(helper, entities);
                Cow target = entities.add(EntityType.COW.create(helper.getLevel()));
                helper.assertTrue(target != null, "Could not create target");
                target.moveTo(ship.position().add(0D, 0D, 10D));
                helper.assertTrue(helper.getLevel().addFreshEntity(target), "Could not register target");
                ship.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200D);
                ship.numRensouhou = 1;
                helper.assertTrue(ship.getMaxHealth() == 200F && ship.numRensouhou == 1, "Fixture was not applied");
                helper.assertTrue(ship.attackEntityWithAmmo(target), "Hostile light attack must summon");
                List<EntityRensouhouMob> summons = helper.getLevel().getEntitiesOfClass(EntityRensouhouMob.class,
                        ship.getBoundingBox().inflate(4D));
                summons.forEach(entities::add);
                helper.assertTrue(summons.size() == 1, "Expected one hostile turret");
                EntityRensouhouMob summon = summons.get(0);
                helper.assertTrue(summon.getType() == ModEntities.RENSOUHOU_MOB.get()
                        && summon.getEntityTarget() == target, "Hostile summon type or target changed");
                helper.assertTrue(Math.abs(summon.getMaxHealth() - 30F) < 0.001F,
                        "Hostile turret HP must be 15% of host maximum health");
                helper.assertTrue(summon.getY() == ship.getY() + 0.5D
                        && Math.abs(summon.getX() - ship.getX()) <= 3D
                        && Math.abs(summon.getZ() - ship.getZ()) <= 3D
                        && (summon.getX() != ship.getX() || summon.getZ() != ship.getZ()),
                        "Safe hostile spawn must use a random offset within three blocks");
                helper.assertTrue(ship.numRensouhou == 0 && !ship.attackEntityWithAmmo(target),
                        "Empty hostile stock must reject summoning");
                helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityRensouhouMob.class,
                        ship.getBoundingBox().inflate(4D)).size() == 1, "Empty stock spawned another turret");
                helper.succeed();
            }
        }, new Vec3(4D, 8D, 4D));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_hostile_shimakaze_unsafe")
    public static void unsafeHostileSummonFallsBackToHostPosition(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Map<BlockPos, BlockState> previous = new HashMap<>();
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                EntityDestroyerShimakazeMob ship = ship(helper, entities);
                BlockPos center = ship.blockPosition();
                for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, 0, -4), center.offset(4, 1, 4))) {
                    previous.put(pos.immutable(), helper.getLevel().getBlockState(pos));
                    helper.getLevel().setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
                }
                ship.numRensouhou = 1;
                helper.assertTrue(ship.attackEntityWithAmmo(ship), "Hostile light attack must summon");
                List<EntityRensouhouMob> summons = helper.getLevel().getEntitiesOfClass(EntityRensouhouMob.class,
                        ship.getBoundingBox().inflate(4D));
                summons.forEach(entities::add);
                helper.assertTrue(summons.size() == 1 && summons.get(0).position().equals(ship.position()),
                        "Unsafe candidate must fall back to the host position");
                helper.succeed();
            } finally {
                previous.forEach((pos, state) -> helper.getLevel().setBlock(pos, state, 3));
            }
        }, new Vec3(4D, 8D, 4D));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void hostileTurretAppliesPlayerDamageReductionWithoutRateRolls(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            EntityDestroyerShimakazeMob ship = ship(helper, entities);
            EntityRensouhouMob summon = entities.add(ModEntities.RENSOUHOU_MOB.get().create(helper.getLevel()));
            helper.assertTrue(summon != null, "Could not create hostile turret");
            RecordingPlayer target = entities.add(new RecordingPlayer(helper));
            target.moveTo(ship.position().add(1D, 0D, 0D));
            summon.initAttrs(ship, target, 0);
            summon.getAttrs().setAttrsBuffed(ID.Attrs.ATK_L, 8F);
            helper.assertTrue(summon.getAttrs().getAttackDamage() == 8F, "Turret fixture attack must be eight");
            summon.attackTarget(target);
            helper.assertTrue(target.damage == 2F, "Player must receive the reduced damage, not eight");
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_hostile_shimakaze_heavy")
    public static void hostileHeavyFiresFiveTorpedoesWithScaleSpread(GameTestHelper helper) {
        verifyHeavy(helper, false, false);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_hostile_shimakaze_miss")
    public static void hostileHeavyMissUsesCurrentHorizontalAimPoint(GameTestHelper helper) {
        verifyHeavy(helper, true, false);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_hostile_shimakaze_near")
    public static void hostileHeavyExtendsNearbyAimToSixBlocks(GameTestHelper helper) {
        verifyHeavy(helper, false, true);
    }

    private static void verifyHeavy(GameTestHelper helper, boolean miss, boolean near) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                EntityDestroyerShimakazeMob ship = ship(helper, entities);
                ship.setScaleLevel(2);
                Cow target = entities.add(EntityType.COW.create(helper.getLevel()));
                helper.assertTrue(target != null, "Could not create target");
                target.moveTo(ship.position().add(0D, 0D, near ? 2D : 10D));
                ship.getAttrs().setAttrsBuffed(ID.Attrs.ATK_H, 20F);
                ship.getAttrs().setAttrsBuffed(ID.Attrs.MISS, 0F);
                float damage = ship.getAttackBaseDamage(2, target) * 0.9F;
                helper.assertTrue(damage > 0F && target.getBbWidth() <= 0.98F, "Heavy fixture must be narrow and armed");
                setRandom(helper, ship, miss);
                helper.assertTrue(ship.attackEntityWithHeavyAmmo(target), "Hostile heavy attack failed");
                List<EntityAbyssMissile> missiles = helper.getLevel().getEntitiesOfClass(EntityAbyssMissile.class,
                        ship.getBoundingBox().inflate(4D));
                missiles.forEach(entities::add);
                helper.assertTrue(missiles.size() == 5, "Hostile heavy attack must fire five torpedoes");
                QuietShimakaze quiet = (QuietShimakaze) ship;
                helper.assertTrue(quiet.heavyPitches.equals(List.of(0.85F, 0.8F, 0.9F))
                        && quiet.heavyVolumes.equals(java.util.Collections.nCopies(3, (float) ConfigHandler.volumeAttack())),
                        "Each salvo must play exactly three heavy sounds at the specified pitches and configured volume");
                double x = target.getX();
                float y = (float) target.getY() + target.getBbHeight() * 0.1F;
                double z = ship.getZ() + (near ? 6D : 10D);
                if (miss) {
                    double[] aim = CombatHelper.calcMissAimPoint(x, y, z, ship.getX(), ship.getZ(),
                            target.getBbWidth(), 0.5F, 0.5F, 0.5F);
                    x = aim[0];
                    y = (float) aim[1];
                    z = aim[2];
                }
                double spread = 3D + ship.getScaleLevel() * 0.5D;
                double[][] offsets = {{0, 0}, {spread, spread}, {spread, -spread},
                        {-spread, spread}, {-spread, -spread}};
                for (double[] offset : offsets) {
                    EntityAbyssMissile expected = new EntityAbyssMissile(ModEntities.ABYSS_MISSILE.get(), helper.getLevel());
                    expected.initMissile(ship, 0, 0, damage, 0.08F,
                            (float) ship.getY() + ship.getBbHeight() * 0.7F, x + offset[0], y, z + offset[1],
                            160, 0.25F, 0.5F, 1.04F, 1.04F);
                    helper.assertTrue(missiles.stream().anyMatch(real -> real.getMissileType() == 0
                            && real.moveType == 0 && real.life == 160 && real.getHostEntity() == ship
                            && Math.abs(real.getAttrs().getAttackDamage() - damage) < 0.0001F
                            && Math.abs(real.velX - expected.velX) < 1E-9
                            && Math.abs(real.velY - expected.velY) < 1E-9
                            && Math.abs(real.velZ - expected.velZ) < 1E-9
                            && real.accY1 == expected.accY1 && real.accY2 == expected.accY2),
                            "Missing torpedo with the required aim, damage, lifetime and acceleration");
                }
                helper.succeed();
            }
        }, new Vec3(4D, 8D, 4D));
    }

    private static EntityDestroyerShimakazeMob ship(GameTestHelper helper, GameTestEntities entities) {
        EntityDestroyerShimakazeMob ship = entities.add(new QuietShimakaze(helper.getLevel()));
        ship.moveTo(helper.absoluteVec(new Vec3(4D, 8D, 4D)));
        return ship;
    }

    private static void setRandom(GameTestHelper helper, Entity entity, boolean miss) {
        LegacyRandomSource random = new LegacyRandomSource(42L) {
            private int draws;

            @Override
            public float nextFloat() {
                return this.draws++ == 0 ? (miss ? 0F : 1F) : 0.5F;
            }
        };
        try {
            Field field = Entity.class.getDeclaredField("random");
            field.setAccessible(true);
            field.set(entity, random);
            helper.assertTrue(field.get(entity) == random, "Fixed random source was not applied");
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Cannot install fixed random source", error);
        }
    }

    private static final class QuietShimakaze extends EntityDestroyerShimakazeMob {
        final List<Float> heavyPitches = new ArrayList<>();
        final List<Float> heavyVolumes = new ArrayList<>();

        QuietShimakaze(Level level) {
            super(ModEntities.DESTROYER_SHIMAKAZE_MOB.get(), level);
        }

        @Override
        public float getVoicePitch() {
            return 1F;
        }

        @Override
        public void playSound(SoundEvent sound, float volume, float pitch) {
            if (sound == ModSounds.SHIP_FIREHEAVY.get()) {
                this.heavyPitches.add(pitch);
                this.heavyVolumes.add(volume);
            }
        }
    }

    private static final class RecordingPlayer extends FakePlayer {
        float damage = Float.NaN;

        RecordingPlayer(GameTestHelper helper) {
            super(helper.getLevel(), new GameProfile(UUID.randomUUID(), "TurretTarget"));
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            this.damage = amount;
            return false;
        }
    }
}
