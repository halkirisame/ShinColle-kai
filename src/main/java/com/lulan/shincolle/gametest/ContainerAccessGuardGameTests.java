package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerCrane;
import com.lulan.shincolle.client.gui.inventory.ContainerDesk;
import com.lulan.shincolle.client.gui.inventory.ContainerLargeShipyard;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.client.gui.inventory.ContainerSmallShipyard;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntityCrane;
import com.lulan.shincolle.tileentity.TileEntityDesk;
import com.lulan.shincolle.tileentity.TileEntitySmallShipyard;
import com.lulan.shincolle.tileentity.TileMultiGrudgeHeavy;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Server-side guards for the ship and block menus: a closed, removed, distant, or
 * unopened-page menu must stop accepting operations.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ContainerAccessGuardGameTests {

    private ContainerAccessGuardGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void blockMenusRejectRemovedTilesAndDistance(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), "container_guard"));
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        helper.assertTrue(capa != null, "Guard player must have a capability");
        capa.setPlayerUID(7501);

        BlockPos deskPos = helper.absolutePos(new BlockPos(1, 2, 1));
        level.setBlock(deskPos, ModBlocks.DESK.get().defaultBlockState(), 3);
        TileEntityDesk desk = (TileEntityDesk) level.getBlockEntity(deskPos);
        ContainerDesk deskMenu = new ContainerDesk(1, player.getInventory(), 0, desk);
        assertMenuRange(helper, player, deskPos, deskMenu::stillValid, "desk", () ->
                level.removeBlock(deskPos, false));

        BlockPos smallPos = helper.absolutePos(new BlockPos(3, 2, 1));
        level.setBlock(smallPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        TileEntitySmallShipyard small = (TileEntitySmallShipyard) level.getBlockEntity(smallPos);
        ContainerSmallShipyard smallMenu = new ContainerSmallShipyard(1, player.getInventory(), small);
        assertMenuRange(helper, player, smallPos, smallMenu::stillValid, "small shipyard", () ->
                level.removeBlock(smallPos, false));

        BlockPos cranePos = helper.absolutePos(new BlockPos(5, 2, 1));
        level.setBlock(cranePos, ModBlocks.CRANE.get().defaultBlockState(), 3);
        TileEntityCrane crane = (TileEntityCrane) level.getBlockEntity(cranePos);
        helper.assertTrue(crane.claimOrVerifyOwner(player), "Fixture must claim the crane");
        ContainerCrane craneMenu = new ContainerCrane(1, player.getInventory(), crane);
        assertMenuRange(helper, player, cranePos, craneMenu::stillValid, "crane", () ->
                level.removeBlock(cranePos, false));

        BlockPos largePos = helper.absolutePos(new BlockPos(7, 2, 1));
        level.setBlock(largePos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        TileMultiGrudgeHeavy large = (TileMultiGrudgeHeavy) level.getBlockEntity(largePos);
        ContainerLargeShipyard largeMenu = new ContainerLargeShipyard(1, player.getInventory(), large);
        assertMenuRange(helper, player, largePos, largeMenu::stillValid, "large shipyard", () ->
                level.removeBlock(largePos, false));

        helper.succeed();
    }

    private static void assertMenuRange(GameTestHelper helper, FakePlayer player, BlockPos pos,
                                        java.util.function.Predicate<net.minecraft.world.entity.player.Player> valid,
                                        String name, Runnable remove) {
        player.moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        helper.assertTrue(valid.test(player), name + " menu must be valid at its block");
        player.moveTo(pos.getX() + 9.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        helper.assertTrue(!valid.test(player), name + " menu must reject a player beyond eight blocks");
        player.moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        helper.assertTrue(valid.test(player), name + " menu must be valid again back at its block");
        remove.run();
        helper.assertTrue(!valid.test(player), name + " menu must reject a removed tile");
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipInventoryPageClampsToUnlockedPages(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = ship(entities, helper);
            FakePlayer player = FakePlayerFactory.get(helper.getLevel(),
                    new GameProfile(UUID.randomUUID(), "page_guard"));
            ContainerShipInventory menu = new ContainerShipInventory(1, player.getInventory(), ship, 64.0D);

            ship.setStateMinor(ID.M.DrumState, 0);
            menu.setInventoryPage(1);
            helper.assertTrue(menu.getInventoryPage() == 0, "No drums: page 1 is not unlocked");
            menu.setInventoryPage(2);
            helper.assertTrue(menu.getInventoryPage() == 0, "No drums: page 2 is not unlocked");

            ship.setStateMinor(ID.M.DrumState, 1);
            menu.setInventoryPage(2);
            helper.assertTrue(menu.getInventoryPage() == 1, "One drum: page 2 must clamp to page 1");
            menu.setInventoryPage(1);
            helper.assertTrue(menu.getInventoryPage() == 1, "One drum: page 1 is unlocked");

            ship.setStateMinor(ID.M.DrumState, 2);
            menu.setInventoryPage(2);
            helper.assertTrue(menu.getInventoryPage() == 2, "Two drums: page 2 is unlocked");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void removingFromAnEquipSlotRecalculatesEquipment(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = ship(entities, helper);
            FakePlayer player = FakePlayerFactory.get(helper.getLevel(),
                    new GameProfile(UUID.randomUUID(), "equip_guard"));
            CapaShipInventory inventory = ship.getCapaShipInventory();
            inventory.setStackInSlot(0, new ItemStack(ModItems.EQUIP_CANNON.get(), 2));
            ship.calcShipAttributes(2, true);
            ContainerShipInventory menu = new ContainerShipInventory(1, player.getInventory(), ship, 64.0D);
            Container wrapper = menu.getShipInv();

            ship.getAttrs().setAttrsEquip(ID.Attrs.HP, 1234F);
            ItemStack split = wrapper.removeItem(0, 1);
            helper.assertTrue(split.getCount() == 1 && wrapper.getItem(0).getCount() == 1,
                    "A partial removal must leave the rest in the equipment slot");
            helper.assertTrue(ship.getAttrs().getAttrsEquip(ID.Attrs.HP) != 1234F,
                    "Removing part of an equipped stack must recalculate equipment attributes");

            ship.getAttrs().setAttrsEquip(ID.Attrs.HP, 1234F);
            ItemStack emptied = wrapper.removeItem(0, 1);
            helper.assertTrue(emptied.getCount() == 1 && wrapper.getItem(0).isEmpty(),
                    "The last item must leave the equipment slot empty");
            helper.assertTrue(ship.getAttrs().getAttrsEquip(ID.Attrs.HP) != 1234F,
                    "Emptying an equipment slot must recalculate equipment attributes");
        }
        helper.succeed();
    }

    private static BasicEntityShip ship(GameTestEntities entities, GameTestHelper helper) {
        BasicEntityShip ship = ModEntities.DESTROYER_SHIMAKAZE.get().create(helper.getLevel());
        if (ship == null) {
            throw new AssertionError("Failed to create a test ship");
        }
        ship.moveTo(helper.absoluteVec(new Vec3(2.5D, 2D, 2.5D)));
        ship.setPlayerUID(7502);
        ship.setShipUID(750200);
        ship.setStateMinor(ID.M.NumGrudge, 100);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setInvulnerable(true);
        entities.add(ship);
        helper.getLevel().addFreshEntity(ship);
        return ship;
    }
}
