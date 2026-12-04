package com.lulan.shincolle.entity;

import com.lulan.shincolle.gametest.GameTestEntities;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.HostileEggLifetime;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.levelgen.LegacyRandomSource;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EggDropChanceGameTests {

    private EggDropChanceGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void defaultEggDropChancesMatchExistingProbabilities(GameTestHelper helper) {
        helper.assertTrue(ConfigHandler.COMMON.eggDropChanceMobSmall.getDefault() == 0.2D,
                "Small hostile ship default must be 1/5");
        helper.assertTrue(ConfigHandler.COMMON.eggDropChanceMobLarge.getDefault() == 1.0D / 3.0D,
                "Large hostile ship default must be exactly 1/3");
        helper.assertTrue(ConfigHandler.COMMON.eggDropChanceBossSmall.getDefault() == 0.9D,
                "Small boss default must be 9/10");
        helper.assertTrue(ConfigHandler.COMMON.eggDropChanceBossLarge.getDefault() == 1.0D,
                "Large boss default must be certain");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void eggDropRollUsesStrictBoundaryAndSkipsCertainRolls(GameTestHelper helper) {
        FixedRandom below = new FixedRandom(0.4999D);
        helper.assertTrue(BasicEntityShipHostile.rollEggDrop(below, 0.5D), "A roll below the chance must succeed");
        helper.assertTrue(below.calls == 1, "An intermediate chance must draw exactly once");
        FixedRandom equal = new FixedRandom(0.5D);
        helper.assertTrue(!BasicEntityShipHostile.rollEggDrop(equal, 0.5D), "A roll equal to the chance must fail");
        helper.assertTrue(equal.calls == 1, "An intermediate chance must draw exactly once");
        FixedRandom certain = new FixedRandom(0.5D);
        helper.assertTrue(BasicEntityShipHostile.rollEggDrop(certain, 1.0D), "Chance 1 must always succeed");
        helper.assertTrue(!BasicEntityShipHostile.rollEggDrop(certain, 0.0D), "Chance 0 must always fail");
        helper.assertTrue(certain.calls == 0, "Certain outcomes must not consume randomness");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void eggDropChanceReadsTheSettingForEachScale(GameTestHelper helper) {
        double[] chances = {0.1D, 0.4D, 0.7D, 0.8D};
        withEggDropChances(helper, chances, () -> {
            for (int scale = 0; scale < chances.length; scale++) {
                helper.assertTrue(ConfigHandler.eggDropChance(scale) == chances[scale],
                        "Wrong configured chance at scale " + scale);
            }
        });
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void zeroEggDropChanceDisablesDeathEggsAtEveryScale(GameTestHelper helper) {
        assertConfiguredEggDrops(helper, false);
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void certainEggDropChanceGivesMatchingDeathEggsAtEveryScale(GameTestHelper helper) {
        assertConfiguredEggDrops(helper, true);
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_enemy_egg_lifetime")
    public static void hostileEggDropUsesConfiguredLifetime(GameTestHelper helper) {
        int previous = ConfigHandler.despawnEgg;
        try {
            withEggDropChances(helper, new double[]{1, 1, 1, 1}, () -> {
                try (GameTestEntities entities = GameTestEntities.open(helper)) {
                    ConfigHandler.despawnEgg = 2;
                    ItemEntity finite = dropEnemyEgg(helper, entities);
                    finite.tick();
                    helper.assertTrue(!finite.isRemoved(), "Egg must survive until the configured age");
                    finite.tick();
                    helper.assertTrue(finite.isRemoved(), "Egg must expire at its configured age");

                    ConfigHandler.despawnEgg = -1;
                    ItemEntity unlimited = dropEnemyEgg(helper, entities);
                    int age = unlimited.getAge();
                    unlimited.tick();
                    helper.assertTrue(!unlimited.isRemoved() && unlimited.getAge() == age,
                            "Unlimited egg must not age");
                }
            });
        } finally {
            ConfigHandler.despawnEgg = previous;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_enemy_egg_lifetime")
    public static void longHostileEggLifetimeSurvivesSaving(GameTestHelper helper) {
        int previous = ConfigHandler.despawnEgg;
        try {
            ConfigHandler.despawnEgg = Short.MAX_VALUE + 4;
            withEggDropChances(helper, new double[]{1, 1, 1, 1}, () -> {
                try (GameTestEntities entities = GameTestEntities.open(helper)) {
                    ItemEntity drop = dropEnemyEgg(helper, entities);
                    CompoundTag nearFirstExpiry = drop.saveWithoutId(new CompoundTag());
                    nearFirstExpiry.putShort("Age", Short.MAX_VALUE);
                    drop.load(nearFirstExpiry);
                    drop.tick();
                    helper.assertTrue(!drop.isRemoved() && drop.getAge() == Short.MAX_VALUE + 1,
                            "A long-lived egg must retain its actual age");
                    CompoundTag saved = drop.saveWithoutId(new CompoundTag());
                    drop.discard();
                    var loaded = entities.add(EntityType.ITEM.create(helper.getLevel()));
                    loaded.load(saved);
                    helper.assertTrue(loaded.getAge() == drop.getAge(), "Reload must preserve the full age");
                    for (int tick = 0; tick < 2; tick++) loaded.tick();
                    helper.assertTrue(!loaded.isRemoved(), "Reload must preserve the remaining lifetime");
                    loaded.tick();
                    helper.assertTrue(loaded.isRemoved(), "Reloaded egg must expire on the original boundary");
                }
            });
        } finally {
            ConfigHandler.despawnEgg = previous;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_enemy_egg_lifetime")
    public static void longLivedEggCannotExpireAFreshDropThroughMerging(GameTestHelper helper) {
        var origin = new Vec3(2.5, 3, 2.5);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var level = helper.getLevel();
                Vec3 pos = helper.absoluteVec(origin);
                var egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
                var old = entities.add(new ItemEntity(level, pos.x, pos.y, pos.z, egg.copyWithCount(2), 0, 0, 0));
                var fresh = entities.add(new ItemEntity(level, pos.x, pos.y, pos.z, egg, 0, 0, 0));
                old.setNoGravity(true);
                fresh.setNoGravity(true);
                HostileEggLifetime.apply(old, Short.MAX_VALUE + 4);
                HostileEggLifetime.apply(fresh, Short.MAX_VALUE + 4);
                var saved = old.saveWithoutId(new CompoundTag());
                saved.putShort("Age", (short) (Short.MAX_VALUE - 1));
                old.load(saved);
                old.tick();
                helper.assertTrue(level.addFreshEntity(old) && level.addFreshEntity(fresh), "Both egg stacks must spawn");
                fresh.tick();
                helper.assertTrue(!fresh.isRemoved() && old.getItem().getCount() == 2,
                        "An old egg must not become eligible to merge with a fresh egg");
                for (int tick = 0; tick < 4; tick++) old.tick();
                helper.assertTrue(old.isRemoved() && !fresh.isRemoved(), "Only the old egg must expire");

                var ordinary = entities.add(new ItemEntity(level, pos.x, pos.y, pos.z, egg.copyWithCount(2), 0, 0, 0));
                ordinary.setNoGravity(true);
                helper.assertTrue(ordinary.lifespan != fresh.lifespan && level.addFreshEntity(ordinary),
                        "An ordinary stack with a different lifespan must spawn");
                fresh.tick();
                helper.assertTrue(!fresh.isRemoved() && ordinary.getItem().getCount() == 2,
                        "Merging must not replace the configured lifespan with the ordinary item's lifespan");
            }
            helper.succeed();
        }, origin);
    }

    private static ItemEntity dropEnemyEgg(GameTestHelper helper, GameTestEntities entities) {
        var level = helper.getLevel();
        var ship = entities.add(ModEntities.DESTROYER_AKATSUKI_MOB.get().create(level));
        ship.initAttrs(0);
        ship.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 2.5)));
        ship.setStateFlag(ID.F.CanDrop, true);
        helper.assertTrue(level.addFreshEntity(ship), "Hostile ship fixture must spawn");
        ship.hurt(ship.damageSources().genericKill(), ship.getMaxHealth() * 10);
        var drops = level.getEntitiesOfClass(ItemEntity.class, new AABB(ship.blockPosition()).inflate(2),
                item -> item.getItem().is(ModItems.SHIP_SPAWN_EGG.get()));
        drops.forEach(entities::add);
        helper.assertTrue(drops.size() == 1, "Hostile ship must drop one egg");
        return drops.get(0);
    }

    private static void assertConfiguredEggDrops(GameTestHelper helper, boolean shouldDrop) {
        double chance = shouldDrop ? 1.0D : 0.0D;
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShipHostile ship = ModEntities.DESTROYER_AKATSUKI_MOB.get().create(helper.getLevel());
            helper.assertTrue(ship != null, "Hostile ship fixture missing");
            entities.add(ship);
            withEggDropChances(helper, new double[]{chance, chance, chance, chance}, () -> {
                for (int scale = 0; scale < 4; scale++) {
                    ship.initAttrs(scale);
                    helper.assertTrue(ship.getScaleLevel() == scale, "Scale fixture was not applied");
                    for (int attempt = 0; attempt < 256; attempt++) {
                        ItemStack egg = ship.getDropEgg();
                        helper.assertTrue(egg.isEmpty() != shouldDrop,
                                "Wrong egg outcome at scale " + scale + ", attempt " + attempt);
                        if (shouldDrop) {
                            helper.assertTrue(ShipSpawnEgg.getShipClass(egg) == ship.getShipClass(),
                                    "Death egg must match the hostile ship class");
                        }
                    }
                }
            });
        }
    }

    private static void withEggDropChances(GameTestHelper helper, double[] chances, Runnable assertion) {
        double[] previous = {ConfigHandler.eggDropChanceMobSmall, ConfigHandler.eggDropChanceMobLarge,
                ConfigHandler.eggDropChanceBossSmall, ConfigHandler.eggDropChanceBossLarge};
        try {
            setEggDropChances(chances);
            for (int scale = 0; scale < chances.length; scale++) {
                helper.assertTrue(ConfigHandler.eggDropChance(scale) == chances[scale],
                        "Chance fixture was not applied at scale " + scale);
            }
            assertion.run();
        } finally {
            setEggDropChances(previous);
        }
    }

    private static void setEggDropChances(double[] chances) {
        ConfigHandler.eggDropChanceMobSmall = chances[0];
        ConfigHandler.eggDropChanceMobLarge = chances[1];
        ConfigHandler.eggDropChanceBossSmall = chances[2];
        ConfigHandler.eggDropChanceBossLarge = chances[3];
    }

    private static final class FixedRandom extends LegacyRandomSource {
        private final double value;
        private int calls;

        private FixedRandom(double value) {
            super(731);
            this.value = value;
        }

        @Override
        public double nextDouble() {
            calls++;
            return value;
        }
    }
}
