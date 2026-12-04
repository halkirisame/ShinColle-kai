package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.RecipePaperData;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntityWaypoint;
import com.lulan.shincolle.utility.TaskHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * Task stations must not withdraw a partial craft and must not take from equipment or locked
 * inventory pages.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TaskHelperSafetyGameTests {

    private TaskHelperSafetyGameTests() {
    }

    /**
     * The recipe needs six glass. With three in the chest the task must leave the chest and the
     * crafting grid untouched instead of moving what it can find.
     */
    @GameTest(template = "arena")
    public static void missingIngredientWithdrawsNothing(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            BlockPos waypointPos = helper.absolutePos(new BlockPos(2, 2, 2));
            BlockPos chestPos = helper.absolutePos(new BlockPos(3, 2, 2));
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                helper.getLevel().setBlock(waypointPos, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
                helper.getLevel().setBlock(chestPos, Blocks.CHEST.defaultBlockState(), 3);
                TileEntityWaypoint waypoint = (TileEntityWaypoint) helper.getLevel().getBlockEntity(waypointPos);
                ChestBlockEntity chest = (ChestBlockEntity) helper.getLevel().getBlockEntity(chestPos);
                waypoint.setPairedChest(chestPos);
                chest.setItem(0, new ItemStack(Items.GLASS, 3));

                BasicEntityShip ship = craftShip(helper, entities, chestPos, waypointPos);
                List<ItemStack> inputs = new ArrayList<>();
                for (int slot = 0; slot < 9; slot++) {
                    inputs.add(slot < 6 ? new ItemStack(Items.GLASS) : ItemStack.EMPTY);
                }
                ItemStack paper = new ItemStack(ModItems.RECIPE_PAPER.get());
                RecipePaperData.write(paper, inputs, new ItemStack(Items.GLASS_PANE, 16));
                ship.getCapaShipInventory().setStackInSlot(22, paper);
                helper.assertTrue(ship.hasGuardDestination() && waypoint.hasPairedChest(),
                        "Crafting fixture must have a waypoint with a paired chest");

                TaskHelper.onUpdateCrafting(ship);

                helper.assertTrue(chest.getItem(0).is(Items.GLASS) && chest.getItem(0).getCount() == 3,
                        "A craft that cannot finish must not withdraw ingredients, chest has "
                                + chest.getItem(0));
                for (int slot = 12; slot <= 20; slot++) {
                    helper.assertTrue(ship.getCapaShipInventory().getStackInSlot(slot).isEmpty(),
                            "A craft that cannot finish left an ingredient in grid slot " + slot);
                }
            } finally {
                helper.getLevel().removeBlock(waypointPos, false);
                helper.getLevel().removeBlock(chestPos, false);
            }
            helper.succeed();
        }, new Vec3(3, 2, 2));
    }

    /**
     * The only matching furnace input ore sits in an equipment slot and in a locked page. Neither
     * may be carried to the furnace.
     */
    @GameTest(template = "arena")
    public static void cookingIgnoresEquipmentAndLockedSlots(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            BlockPos waypointPos = helper.absolutePos(new BlockPos(2, 2, 2));
            BlockPos furnacePos = helper.absolutePos(new BlockPos(3, 2, 2));
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                helper.getLevel().setBlock(waypointPos, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
                helper.getLevel().setBlock(furnacePos, Blocks.FURNACE.defaultBlockState(), 3);
                TileEntityWaypoint waypoint = (TileEntityWaypoint) helper.getLevel().getBlockEntity(waypointPos);
                AbstractFurnaceBlockEntity furnace =
                        (AbstractFurnaceBlockEntity) helper.getLevel().getBlockEntity(furnacePos);
                waypoint.setPairedChest(furnacePos);

                BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
                ship.moveTo(furnacePos.getX() + 0.5D, furnacePos.getY(), furnacePos.getZ() + 0.5D);
                ship.setStateMinor(ID.M.NumGrudge, 10000);
                // Input faces enabled: only the face mask bits exist, so the furnace would take
                // the first matching stack it is offered.
                ship.setStateMinor(ID.M.TaskSide, 1 << 1);
                ship.setGuardedPos(waypointPos.getX(), waypointPos.getY(), waypointPos.getZ(),
                        helper.getLevel().dimension(), 1);
                ship.setStateFlag(ID.F.CanFollow, false);
                ship.getCapaShipInventory().setStackInSlot(22, new ItemStack(Items.RAW_IRON));
                ship.getCapaShipInventory().setStackInSlot(0, new ItemStack(Items.RAW_IRON));
                helper.assertTrue(!ship.getCapaShipInventory().isSlotAvailable(24),
                        "Fixture must leave the second inventory page locked");
                ship.getCapaShipInventory().setStackInSlot(24, new ItemStack(Items.RAW_IRON));
                helper.assertTrue(ship.hasGuardDestination() && waypoint.hasPairedChest(),
                        "Cooking fixture must have a waypoint with a paired furnace");

                TaskHelper.onUpdateCooking(ship);

                helper.assertTrue(furnace.getItem(0).isEmpty(),
                        "Cooking took material from an equipment or locked slot");
                helper.assertTrue(ship.getCapaShipInventory().getStackInSlot(0).is(Items.RAW_IRON)
                                && ship.getCapaShipInventory().getStackInSlot(24).is(Items.RAW_IRON),
                        "Equipment and locked-page stacks must stay in their slots");
            } finally {
                helper.getLevel().removeBlock(waypointPos, false);
                helper.getLevel().removeBlock(furnacePos, false);
            }
            helper.succeed();
        }, new Vec3(3, 2, 2));
    }

    private static BasicEntityShip craftShip(GameTestHelper helper, GameTestEntities entities,
                                             BlockPos stationPos, BlockPos waypointPos) {
        BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
        ship.moveTo(stationPos.getX() + 0.5D, stationPos.getY(), stationPos.getZ() + 0.5D);
        ship.setStateMinor(ID.M.NumGrudge, 10000);
        ship.setGuardedPos(waypointPos.getX(), waypointPos.getY(), waypointPos.getZ(),
                helper.getLevel().dimension(), 1);
        ship.setStateFlag(ID.F.CanFollow, false);
        return ship;
    }
}
