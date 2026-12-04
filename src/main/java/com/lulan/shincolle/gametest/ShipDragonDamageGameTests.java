package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.boss.EnderDragonPart;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.enderdragon.phases.EnderDragonPhase;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipDragonDamageGameTests {
    static final ResourceKey<DamageType> SHIP_SPLASH = ResourceKey.create(Registries.DAMAGE_TYPE,
            ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "ship_splash"));
    private static final Vec3 HOST = new Vec3(2, 10, 2);
    private static final Vec3 TARGET = new Vec3(20, 10, 2);

    private ShipDragonDamageGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipSplashHurtsDragonButMobAttackDoesNot(GameTestHelper helper) {
        run(helper, (entities, host, dragon) -> {
            TestMissile direct = entities.add(new TestMissile(helper.getLevel()));
            float before = dragon.getHealth();
            helper.assertTrue(body(dragon).hurt(new DamageSource(
                    helper.getLevel().damageSources().mobAttack(host).typeHolder(), direct, host), 10),
                    "Dragon body must accept the old hit");
            helper.assertTrue(dragon.getHealth() == before, "Old mob_attack unexpectedly hurt dragon");
            dragon.invulnerableTime = 0;
            helper.assertTrue(body(dragon).hurt(splash(helper, direct, host), 10), "Dragon rejected ship splash");
            helper.assertTrue(dragon.getHealth() < before, "Ship splash did not hurt dragon");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void heavyMissileImpactHurtsDragonBody(GameTestHelper helper) {
        run(helper, (entities, host, dragon) -> {
            TestMissile missile = entities.add(new TestMissile(helper.getLevel()));
            missile.initMissile(host, 0, 0, 10, 0.15F, (float) host.getY(),
                    body(dragon).getX(), (float) body(dragon).getY(), body(dragon).getZ(),
                    160, 0, 0.5F, 0, 0);
            missile.setPos(body(dragon).position());
            float before = dragon.getHealth();
            missile.impact();
            helper.assertTrue(missile.isRemoved(), "Heavy impact must consume missile");
            helper.assertTrue(dragon.getHealth() < before, "Actual heavy missile did not hurt dragon");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void lightMissileImpactHurtsDragonBody(GameTestHelper helper) {
        run(helper, (entities, host, dragon) -> {
            host.summonMissile(1, 10, body(dragon).getX(), (float) body(dragon).getY(), body(dragon).getZ(), 1F);
            var missiles = helper.getLevel().getEntitiesOfClass(EntityAbyssMissile.class,
                    host.getBoundingBox().inflate(4));
            helper.assertTrue(missiles.size() == 1, "Light cannon must create one missile");
            EntityAbyssMissile missile = entities.add(missiles.get(0));
            missile.setPos(body(dragon).position());
            missile.velX = missile.velY = missile.velZ = 0;
            missile.tickCount = missile.life + 1;
            float before = dragon.getHealth();
            missile.tick();
            helper.assertTrue(missile.isRemoved(), "Light impact must consume missile");
            helper.assertTrue(dragon.getHealth() < before, "Actual light missile did not hurt dragon");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipSplashRetainsKnockbackAndMobDeathMessage(GameTestHelper helper) {
        run(helper, (entities, host, dragon) -> {
            Zombie zombie = entities.add(EntityType.ZOMBIE.create(helper.getLevel()));
            zombie.setPos(helper.absoluteVec(TARGET.add(0, 0, 3)));
            zombie.setNoAi(true);
            TestMissile direct = entities.add(new TestMissile(helper.getLevel()));
            DamageSource source = splash(helper, direct, host);
            helper.assertTrue(source.is(DamageTypeTags.ALWAYS_HURTS_ENDER_DRAGONS)
                    && !source.is(DamageTypeTags.IS_EXPLOSION), "Splash must not inherit explosion side effects");
            helper.assertTrue(source.getDirectEntity() == direct && source.getEntity() == host,
                    "Splash source ownership changed");
            helper.assertTrue(zombie.hurt(source, 1), "Zombie rejected splash");
            helper.assertTrue(zombie.getDeltaMovement().horizontalDistanceSqr() > 0,
                    "Splash lost ordinary mob knockback");
            helper.assertTrue(host.getMainHandItem().isEmpty(), "Death message fixture must have empty hand");
            helper.assertTrue(source.getLocalizedDeathMessage(zombie).getContents() instanceof TranslatableContents text
                    && text.getKey().equals("death.attack.mob"), "Splash death message changed");
        });
    }

    private static DamageSource splash(GameTestHelper helper, Entity direct, BasicEntityShip host) {
        return new DamageSource(helper.getLevel().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(SHIP_SPLASH), direct, host);
    }

    private static EnderDragonPart body(EnderDragon dragon) {
        return java.util.Arrays.stream(dragon.getSubEntities()).filter(part -> part.name.equals("body"))
                .findFirst().orElseThrow();
    }

    private static void run(GameTestHelper helper, Check check) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                BasicEntityShip host = entities.add(ModEntities.SS_YO.get().create(helper.getLevel()));
                host.setPos(helper.absoluteVec(HOST));
                host.setPlayerUID(7_466_001);
                host.setStateMinor(ID.M.NumGrudge, 100_000);
                host.setStateFlag(ID.F.NoFuel, false);
                host.getAttrs().setAttrsBuffed(ID.Attrs.MISS, 1);
                host.getAttrs().setAttrsBuffed(ID.Attrs.CRI, 0);
                host.getRand().setSeed(7);
                EnderDragon dragon = entities.add(EntityType.ENDER_DRAGON.create(helper.getLevel()));
                dragon.setPos(helper.absoluteVec(TARGET));
                dragon.setNoAi(true);
                dragon.getPhaseManager().setPhase(EnderDragonPhase.HOLDING_PATTERN);
                dragon.setHealth(dragon.getMaxHealth());
                for (Entity part : dragon.getSubEntities()) part.setPos(dragon.position().add(0, 30, 0));
                body(dragon).setPos(dragon.position());
                helper.assertTrue(helper.getLevel().addFreshEntity(dragon), "Dragon registration failed");
                helper.assertTrue(dragon.getHealth() == 200 && !dragon.isInvulnerable()
                        && dragon.getPhaseManager().getCurrentPhase().getPhase() == EnderDragonPhase.HOLDING_PATTERN,
                        "Dragon damage fixture invalid");
                check.accept(entities, host, dragon);
                helper.succeed();
            }
        }, HOST, TARGET);
    }

    private interface Check {
        void accept(GameTestEntities entities, BasicEntityShip host, EnderDragon dragon);
    }

    private static final class TestMissile extends EntityAbyssMissile {
        private TestMissile(Level level) { super(ModEntities.ABYSS_MISSILE.get(), level); }
        private void impact() { onImpact(null); }
    }
}
