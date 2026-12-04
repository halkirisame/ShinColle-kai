package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntitySmallShipyard;
import com.lulan.shincolle.tileentity.TileMultiGrudgeHeavy;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/**
 * Shipyards and heavy grudge cores must drop their saved contents exactly once, and only through
 * the block-drop path. Commands, pistons, disabled block drops and creative breaks must not spawn
 * a second copy.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipyardDropSafetyGameTests {

    private ShipyardDropSafetyGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void destroyedShipyardKeepsContentsInProtectedDrop(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        TileEntitySmallShipyard tile = (TileEntitySmallShipyard) helper.getLevel().getBlockEntity(pos);
        tile.setMatStock(0, 11);
        tile.setMatStock(3, 7);
        tile.setPowerRemained(321);

        helper.assertTrue(helper.getLevel().destroyBlock(pos, true), "Shipyard must be destroyed");
        List<BasicEntityItem> drops = protectedDrops(helper, pos, ModBlocks.SMALL_SHIPYARD.get());
        helper.assertTrue(drops.size() == 1, "Expected exactly one protected shipyard drop, got " + drops.size());
        ItemStack dropped = drops.get(0).getEntityItem();
        CompoundTag tag = dropped.getTag();
        helper.assertTrue(tag != null && tag.getIntArray("Mats")[0] == 11 && tag.getIntArray("Mats")[3] == 7
                        && tag.getInt("Fuel") == 321,
                "The protected drop must keep the saved contents");
        helper.assertTrue(plainDrops(helper, pos, ModBlocks.SMALL_SHIPYARD.get()).isEmpty(),
                "The block must not also leave a plain item entity behind");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipyardRemovalWithoutDropsSpawnsNothing(GameTestHelper helper) {
        Block block = ModBlocks.SMALL_SHIPYARD.get();
        BlockState air = Blocks.AIR.defaultBlockState();

        // /setblock replaces the state without the block-drop path.
        BlockPos commandPos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlock(commandPos, block.defaultBlockState(), 3);
        helper.getLevel().setBlock(commandPos, air, 3);
        helper.assertTrue(protectedDrops(helper, commandPos, block).isEmpty()
                        && plainDrops(helper, commandPos, block).isEmpty(),
                "A command replacement must not drop a shipyard");

        // destroyBlock(pos, false) removes without drops.
        BlockPos silentPos = helper.absolutePos(new BlockPos(3, 2, 1));
        helper.getLevel().setBlock(silentPos, block.defaultBlockState(), 3);
        helper.getLevel().destroyBlock(silentPos, false);
        helper.assertTrue(protectedDrops(helper, silentPos, block).isEmpty()
                        && plainDrops(helper, silentPos, block).isEmpty(),
                "A silent destroy must not drop a shipyard");

        // A moving removal (piston / block snapshot) reports isMoving.
        BlockPos movingPos = helper.absolutePos(new BlockPos(1, 2, 3));
        helper.getLevel().setBlock(movingPos, block.defaultBlockState(), 3);
        BlockState movingState = helper.getLevel().getBlockState(movingPos);
        block.onRemove(movingState, helper.getLevel(), movingPos, air, true);
        helper.getLevel().removeBlock(movingPos, false);
        helper.assertTrue(protectedDrops(helper, movingPos, block).isEmpty()
                        && plainDrops(helper, movingPos, block).isEmpty(),
                "A moving removal must not drop a shipyard");

        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "shipyard_do_tile_drops")
    public static void disabledBlockDropsSuppressShipyardDrop(GameTestHelper helper) {
        Block block = ModBlocks.SMALL_SHIPYARD.get();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, block.defaultBlockState(), 3);
        GameRules.BooleanValue rule = helper.getLevel().getGameRules().getRule(GameRules.RULE_DOBLOCKDROPS);
        boolean previous = rule.get();
        try {
            rule.set(false, helper.getLevel().getServer());
            helper.assertTrue(!rule.get(), "doTileDrops fixture must apply");
            helper.getLevel().destroyBlock(pos, true);
        } finally {
            rule.set(previous, helper.getLevel().getServer());
        }
        helper.assertTrue(protectedDrops(helper, pos, block).isEmpty()
                        && plainDrops(helper, pos, block).isEmpty(),
                "doTileDrops=false must suppress the shipyard drop");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void creativeBreakDropsOnlyNonEmptyBlocks(GameTestHelper helper) {
        FakePlayer player = creativePlayer(helper);
        Level level = helper.getLevel();

        BlockPos emptyShipyardPos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockPos fullShipyardPos = helper.absolutePos(new BlockPos(3, 2, 1));
        BlockPos emptyCorePos = helper.absolutePos(new BlockPos(1, 2, 3));
        BlockPos fullCorePos = helper.absolutePos(new BlockPos(3, 2, 3));

        placeShipyard(level, emptyShipyardPos);
        placeShipyard(level, fullShipyardPos);
        TileEntitySmallShipyard fullShipyard = (TileEntitySmallShipyard) level.getBlockEntity(fullShipyardPos);
        fullShipyard.setMatStock(1, 9);
        placeCore(level, emptyCorePos);
        placeCore(level, fullCorePos);
        TileMultiGrudgeHeavy fullCore = (TileMultiGrudgeHeavy) level.getBlockEntity(fullCorePos);
        fullCore.setMatStock(2, 4);

        breakInCreative(helper, player, emptyShipyardPos);
        breakInCreative(helper, player, fullShipyardPos);
        breakInCreative(helper, player, emptyCorePos);
        breakInCreative(helper, player, fullCorePos);

        helper.assertTrue(protectedDrops(helper, emptyShipyardPos, ModBlocks.SMALL_SHIPYARD.get()).isEmpty(),
                "An empty shipyard must not drop on a creative break");
        helper.assertTrue(protectedDrops(helper, fullShipyardPos, ModBlocks.SMALL_SHIPYARD.get()).size() == 1,
                "A creative break of a stocked shipyard must drop its saved stack once");
        helper.assertTrue(protectedDrops(helper, emptyCorePos, ModBlocks.GRUDGE_HEAVY.get()).isEmpty(),
                "An empty core must not drop on a creative break");
        helper.assertTrue(protectedDrops(helper, fullCorePos, ModBlocks.GRUDGE_HEAVY.get()).size() == 1,
                "A creative break of a stocked core must drop its saved stack once");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void grudgeCoreRemovalWithoutDropsSpawnsNothing(GameTestHelper helper) {
        Block block = ModBlocks.GRUDGE_HEAVY.get();
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        placeCore(helper.getLevel(), pos);
        TileMultiGrudgeHeavy tile = (TileMultiGrudgeHeavy) helper.getLevel().getBlockEntity(pos);
        tile.setMatStock(0, 3);
        tile.setPowerRemained(50);

        helper.getLevel().setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        helper.assertTrue(protectedDrops(helper, pos, block).isEmpty()
                        && plainDrops(helper, pos, block).isEmpty(),
                "Replacing the core without drops must not spawn it");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void survivalDestroyedShipyardKeepsContentsAfterCapabilityInvalidation(GameTestHelper helper) {
        Level level = helper.getLevel();
        FakePlayer player = survivalPlayer(helper, "shipyard_survival_small");
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        placeShipyard(level, pos);
        TileEntitySmallShipyard tile = (TileEntitySmallShipyard) level.getBlockEntity(pos);
        tile.setMatStock(0, 11);
        tile.setMatStock(3, 7);
        tile.setPowerRemained(321);
        tile.readFuelFluid(new FluidStack(Fluids.LAVA, 500).writeToNBT(new CompoundTag()));

        BlockState state = level.getBlockState(pos);
        state.getBlock().playerWillDestroy(level, pos, state, player);
        level.removeBlock(pos, false);
        helper.assertTrue(tile.isRemoved(), "Survival destroy must remove the block entity before playerDestroy");
        helper.assertTrue(!tile.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent(),
                "Survival destroy must invalidate the fluid capability before playerDestroy");

        state.getBlock().playerDestroy(level, player, pos, state, tile, ItemStack.EMPTY);

        List<BasicEntityItem> drops = protectedDrops(helper, pos, ModBlocks.SMALL_SHIPYARD.get());
        helper.assertTrue(drops.size() == 1, "Expected exactly one protected shipyard drop, got " + drops.size());
        helper.assertTrue(plainDrops(helper, pos, ModBlocks.SMALL_SHIPYARD.get()).isEmpty(),
                "The survival drop must not leave a plain item entity behind");
        ItemStack dropped = drops.get(0).getEntityItem();
        CompoundTag tag = dropped.getTag();
        helper.assertTrue(tag != null && tag.getIntArray("Mats")[0] == 11 && tag.getIntArray("Mats")[3] == 7
                        && tag.getInt("Fuel") == 321,
                "The survival drop must keep the saved materials and fuel");
        FluidStack lava = FluidStack.loadFluidStackFromNBT(tag.getCompound("FuelFluid"));
        helper.assertTrue(lava.getFluid() == Fluids.LAVA && lava.getAmount() == 500,
                "The survival drop must keep the unconverted 500mB lava");

        BlockState placedState = ModBlocks.SMALL_SHIPYARD.get().defaultBlockState();
        level.setBlock(pos, placedState, 3);
        placedState.getBlock().setPlacedBy(level, pos, placedState, player, dropped.copy());
        TileEntitySmallShipyard restored = (TileEntitySmallShipyard) level.getBlockEntity(pos);
        helper.assertTrue(restored != null && restored.getMatStock(0) == 11 && restored.getMatStock(3) == 7
                        && restored.getPowerRemained() == 321,
                "Placing the survival drop must restore materials and fuel");
        FluidStack restoredLava = FluidStack.loadFluidStackFromNBT(restored.writeFuelFluid());
        helper.assertTrue(restoredLava.getFluid() == Fluids.LAVA && restoredLava.getAmount() == 500,
                "Placing the survival drop must restore the 500mB unconverted lava");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void survivalDestroyedCoreKeepsContentsAfterCapabilityInvalidation(GameTestHelper helper) {
        Level level = helper.getLevel();
        FakePlayer player = survivalPlayer(helper, "shipyard_survival_core");
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        placeCore(level, pos);
        TileMultiGrudgeHeavy tile = (TileMultiGrudgeHeavy) level.getBlockEntity(pos);
        tile.setMatStock(0, 10);
        tile.setMatStock(3, 40);
        tile.setPowerRemained(1234);
        IFluidHandler tank = tile.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(
                () -> new IllegalStateException("Core must expose its lava tank."));
        helper.assertTrue(tank.fill(new FluidStack(Fluids.LAVA, 500), IFluidHandler.FluidAction.EXECUTE) == 500,
                "Fixture must fill 500mB lava.");

        BlockState state = level.getBlockState(pos);
        state.getBlock().playerWillDestroy(level, pos, state, player);
        level.removeBlock(pos, false);
        helper.assertTrue(tile.isRemoved(), "Survival destroy must remove the block entity before playerDestroy");
        helper.assertTrue(!tile.getCapability(ForgeCapabilities.FLUID_HANDLER).isPresent(),
                "Survival destroy must invalidate the fluid capability before playerDestroy");

        state.getBlock().playerDestroy(level, player, pos, state, tile, ItemStack.EMPTY);

        List<BasicEntityItem> drops = protectedDrops(helper, pos, ModBlocks.GRUDGE_HEAVY.get());
        helper.assertTrue(drops.size() == 1, "Expected exactly one protected core drop, got " + drops.size());
        helper.assertTrue(plainDrops(helper, pos, ModBlocks.GRUDGE_HEAVY.get()).isEmpty(),
                "The survival drop must not leave a plain item entity behind");
        ItemStack dropped = drops.get(0).getEntityItem();
        CompoundTag tag = dropped.getTag();
        helper.assertTrue(tag != null && tag.getIntArray("Mats")[0] == 10 && tag.getIntArray("Mats")[3] == 40
                        && tag.getInt("Fuel") == 1234,
                "The survival drop must keep the saved materials and fuel");
        FluidStack lava = FluidStack.loadFluidStackFromNBT(tag.getCompound("FuelFluid"));
        helper.assertTrue(lava.getFluid() == Fluids.LAVA && lava.getAmount() == 500,
                "The survival drop must keep the unconverted 500mB lava");

        BlockState placedState = ModBlocks.GRUDGE_HEAVY.get().defaultBlockState();
        level.setBlock(pos, placedState, 3);
        placedState.getBlock().setPlacedBy(level, pos, placedState, player, dropped.copy());
        TileMultiGrudgeHeavy restored = (TileMultiGrudgeHeavy) level.getBlockEntity(pos);
        helper.assertTrue(restored != null && restored.getMatStock(0) == 10 && restored.getMatStock(3) == 40
                        && restored.getPowerRemained() == 1234,
                "Placing the survival drop must restore materials and fuel");
        FluidStack restoredLava = FluidStack.loadFluidStackFromNBT(restored.writeFuelFluid());
        helper.assertTrue(restoredLava.getFluid() == Fluids.LAVA && restoredLava.getAmount() == 500,
                "Placing the survival drop must restore the 500mB unconverted lava");
        helper.succeed();
    }

    private static void placeShipyard(Level level, BlockPos pos) {
        level.setBlock(pos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
    }

    private static void placeCore(Level level, BlockPos pos) {
        level.setBlock(pos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
    }

    private static void breakInCreative(GameTestHelper helper, FakePlayer player, BlockPos pos) {
        BlockState state = helper.getLevel().getBlockState(pos);
        state.getBlock().playerWillDestroy(helper.getLevel(), pos, state, player);
        helper.getLevel().removeBlock(pos, false);
    }

    private static FakePlayer survivalPlayer(GameTestHelper helper, String name) {
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(
                UUID.fromString("00000000-0000-0000-0000-000000005199"), name));
        player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
        return player;
    }

    private static FakePlayer creativePlayer(GameTestHelper helper) {
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(
                UUID.fromString("00000000-0000-0000-0000-000000005198"), "shipyard_creative_test"));
        player.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        return player;
    }

    private static List<BasicEntityItem> protectedDrops(GameTestHelper helper, BlockPos pos, Block block) {
        return helper.getLevel().getEntitiesOfClass(BasicEntityItem.class, new AABB(pos).inflate(0.75D),
                entity -> entity.getEntityItem().is(block.asItem()));
    }

    private static List<ItemEntity> plainDrops(GameTestHelper helper, BlockPos pos, Block block) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(0.75D),
                entity -> entity.getItem().is(block.asItem()));
    }
}
