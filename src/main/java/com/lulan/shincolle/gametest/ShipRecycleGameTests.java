package com.lulan.shincolle.gametest;

import com.lulan.shincolle.crafting.ShipCalc;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.InteractHelper;
import com.lulan.shincolle.tileentity.TileEntitySmallShipyard;
import com.lulan.shincolle.tileentity.TileMultiGrudgeHeavy;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipRecycleGameTests {
    private ShipRecycleGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ship_recycle_config")
    public static void recycleTableUsesClassResourcesAndConfiguredRanges(GameTestHelper helper) {
        boolean easy = ConfigHandler.easyMode;
        int small = ConfigHandler.recycleSmall;
        int large = ConfigHandler.recycleLarge;
        try {
            ConfigHandler.easyMode = false;
            ConfigHandler.recycleSmall = 20;
            ConfigHandler.recycleLarge = 20;
            assertRow(helper, -2, false, 10, 17);
            assertRow(helper, -1, false, 90, 97);
            assertRow(helper, ID.ShipClass.DDI, false, 12, 19);
            assertRow(helper, ID.ShipClass.DDRO, false, 12, 19);
            assertRow(helper, Integer.MAX_VALUE, false, 12, 19);
            assertRow(helper, ID.ShipClass.CVWO, true, 10, 12);
            assertRow(helper, ID.ShipClass.DDHibiki, false, 20, 25);
            assertRow(helper, ID.ShipClass.CAAtago, true, 20, 25);
            assertRow(helper, ID.ShipClass.BBKongou, true, 20, 40);
            ConfigHandler.recycleSmall = 40;
            assertRow(helper, ID.ShipClass.DDHibiki, false, 40, 50);
            ConfigHandler.recycleLarge = 1000;
            assertRow(helper, ID.ShipClass.BBKongou, true, 1000, 2000);
            ConfigHandler.easyMode = true;
            assertRow(helper, ID.ShipClass.CVWO, true, 1, 1);
            ConfigHandler.recycleSmall = 0;
            for (ItemStack stack : ShipCalc.getKaitaiItems(ID.ShipClass.DDHibiki, RandomSource.create(0))) {
                helper.assertTrue(stack.isEmpty(), "zero configuration must return empty stacks");
            }
        } finally {
            ConfigHandler.easyMode = easy;
            ConfigHandler.recycleSmall = small;
            ConfigHandler.recycleLarge = large;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ship_recycle_config")
    public static void hammerSplitsLargeReturnsIntoPersistableStacks(GameTestHelper helper) {
        int small = ConfigHandler.recycleSmall;
        int large = ConfigHandler.recycleLarge;
        try {
            ConfigHandler.recycleSmall = 20;
            ConfigHandler.recycleLarge = 1000;
            assertHammer(helper, ModEntities.DESTROYER_HIBIKI.get(), false, 20, 25);
            assertHammer(helper, ModEntities.BB_KONGOU.get(), true, 1000, 2000);
        } finally {
            ConfigHandler.recycleSmall = small;
            ConfigHandler.recycleLarge = large;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void eggRecycleIdsDistinguishRandomSpecificAndHostileEggs(GameTestHelper helper) {
        ItemStack egg = ModItems.SHIP_SPAWN_EGG.get().getDefaultInstance();
        helper.assertTrue(ShipSpawnEgg.getRecycleId(egg) == -2, "default egg is small random");
        egg.getOrCreateTag().putByte("BuildType", (byte) 1);
        helper.assertTrue(ShipSpawnEgg.getRecycleId(egg) == -1, "BuildType-only egg is large random");
        ShipSpawnEgg.setShipClass(egg, ID.ShipClass.CVWO + ShipSpawnEgg.MOB_OFFSET);
        helper.assertTrue(ShipSpawnEgg.getRecycleId(egg) == ID.ShipClass.CVWO, "hostile egg uses its class");
        egg.getOrCreateTag().remove("ShipClass");
        egg.getOrCreateTag().putInt("ShipType", ID.ShipClass.CVWO + 2);
        helper.assertTrue(ShipSpawnEgg.getRecycleId(egg) == ID.ShipClass.CVWO, "legacy class takes precedence");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ship_recycle_config")
    public static void shipyardsRecycleRandomAndCompressedEggsWithoutChangingYieldPolicy(GameTestHelper helper) {
        boolean easy = ConfigHandler.easyMode;
        try {
            for (boolean mode : new boolean[]{false, true}) {
                ConfigHandler.easyMode = mode;
                ItemStack smallEgg = ModItems.SHIP_SPAWN_EGG.get().getDefaultInstance();
                ItemStack largeEgg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
                largeEgg.getOrCreateTag().putByte("BuildType", (byte) 1);
                ItemStack specific = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
                ShipSpawnEgg.setShipClass(specific, ID.ShipClass.CVWO);
                ItemStack hostile = specific.copy();
                ShipSpawnEgg.setShipClass(hostile, ID.ShipClass.CVWO + ShipSpawnEgg.MOB_OFFSET);
                assertShipyard(helper, smallEgg, false, mode ? 100 : 10, mode ? 170 : 17);
                assertShipyard(helper, smallEgg, true, mode ? 100 : 10, mode ? 170 : 17);
                assertShipyard(helper, largeEgg, true, mode ? 900 : 90, mode ? 970 : 97);
                assertShipyard(helper, specific, true, 90, mode ? 90 : 108);
                assertShipyard(helper, hostile, true, 90, mode ? 90 : 108);
            }
        } finally {
            ConfigHandler.easyMode = easy;
        }
        helper.succeed();
    }

    private static void assertShipyard(GameTestHelper helper, ItemStack egg, boolean large, int min, int max) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().removeBlock(pos, false);
        helper.getLevel().setBlock(pos, (large ? ModBlocks.GRUDGE_HEAVY.get() : ModBlocks.SMALL_SHIPYARD.get())
                .defaultBlockState(), 3);
        int[] stock = new int[4];
        if (large) {
            TileMultiGrudgeHeavy tile = (TileMultiGrudgeHeavy) helper.getLevel().getBlockEntity(pos);
            tile.setCorePos(pos);
            tile.setInvMode(0);
            helper.assertTrue(tile.hasCorePos() && tile.getInvMode() == 0, "fixture must be a formed input core");
            tile.getInventory().setStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START, egg.copy());
            TileMultiGrudgeHeavy.serverTick(helper.getLevel(), pos, tile.getBlockState(), tile);
            helper.assertTrue(tile.getInventory().getStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START).isEmpty(),
                    "large yard must consume the egg");
            for (int i = 0; i < 4; i++) stock[i] = tile.getMatStock(i);
        } else {
            TileEntitySmallShipyard tile = (TileEntitySmallShipyard) helper.getLevel().getBlockEntity(pos);
            tile.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START, egg.copy());
            TileEntitySmallShipyard.serverTick(helper.getLevel(), pos, tile.getBlockState(), tile);
            helper.assertTrue(tile.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START).isEmpty(),
                    "small yard must consume the egg");
            for (int i = 0; i < 4; i++) stock[i] = tile.getMatStock(i);
        }
        for (int value : stock) {
            helper.assertTrue(value >= min && value <= max, "yard stock must match resource amount: " + value);
            if (ConfigHandler.easyMode) helper.assertTrue(value % 10 == 0, "easy multiplier must apply once");
        }
    }

    private static Item[] items(boolean compressed) {
        return compressed ? new Item[]{ModItems.GRUDGE_BLOCK_ITEM.get(), ModItems.ABYSSIUM_BLOCK_ITEM.get(),
            ModItems.AMMO_1.get(), ModItems.POLYMETAL_BLOCK_ITEM.get()}
            : new Item[]{ModItems.GRUDGE.get(), ModItems.ABYSS_METAL.get(),
                ModItems.AMMO.get(), ModItems.POLYMETAL_NODULE.get()};
    }

    private static void assertRow(GameTestHelper helper, int id, boolean compressed, int min, int max) {
        Item[] expected = items(compressed);
        for (int seed = 0; seed < 200; seed++) {
            RandomSource random = RandomSource.create(seed);
            RandomSource oracle = RandomSource.create(seed);
            ItemStack[] actual = ShipCalc.getKaitaiItems(id, random);
            for (int i = 0; i < 4; i++) {
                int count = min == max ? min : min + oracle.nextInt(max - min + 1);
                helper.assertTrue(actual[i].is(expected[i]) && actual[i].getCount() == count,
                        "resource item/count and independent roll order must match for class " + id);
            }
        }
    }

    private static void assertHammer(GameTestHelper helper, EntityType<? extends BasicEntityShip> type,
                                     boolean compressed, int min, int max) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = entities.add(type.create(helper.getLevel()));
            ship.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 2.5)));
            ship.setStateMinor(ID.M.NumGrudge, 100000);
            ship.setStateFlag(ID.F.NoFuel, false);
            FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "recycle"));
            player.getAbilities().instabuild = false;
            ship.tame(player);
            InteractHelper.interactKaitaiHammer(ship, player, new ItemStack(ModItems.KAITAI_HAMMER.get()));
            int[] totals = new int[4];
            Item[] expected = items(compressed);
            for (ItemEntity drop : helper.getLevel().getEntitiesOfClass(ItemEntity.class,
                    ship.getBoundingBox().inflate(2))) {
                entities.add(drop);
                ItemStack stack = drop.getItem();
                helper.assertTrue(stack.getCount() <= stack.getMaxStackSize(), "every drop must fit a stack");
                for (int i = 0; i < 4; i++) {
                    if (stack.is(expected[i])) totals[i] += stack.getCount();
                }
            }
            helper.assertTrue(ship.isRemoved(), "hammer must dismantle the ship");
            for (int total : totals) {
                helper.assertTrue(total >= min && total <= max, "total return must match the class row: " + total);
            }
        }
    }
}
