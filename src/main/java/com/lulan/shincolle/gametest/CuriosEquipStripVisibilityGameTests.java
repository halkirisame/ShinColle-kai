package com.lulan.shincolle.gametest;

import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.equip.ShipEquipSlots;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * The appended third-party equipment strip exists only when Curios supplies
 * the storage and some installed source can supply items for it. Curios alone
 * must not leave a column of unusable wells on the ship screen.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CuriosEquipStripVisibilityGameTests {
    private CuriosEquipStripVisibilityGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void stripSlotsRequireACuriosEquipSource(GameTestHelper helper) {
        if (!ModList.get().isLoaded("curios")) {
            helper.succeed();
            return;
        }
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = entities.add(ModEntities.DESTROYER_I.get().create(helper.getLevel()));
            helper.assertTrue(ship != null, "ship fixture must exist");
            FakePlayer owner = FakePlayerFactory.get(helper.getLevel(),
                    new GameProfile(UUID.randomUUID(), "strip_visibility"));
            ContainerShipInventory menu = new ContainerShipInventory(1, owner.getInventory(), ship);

            int baseSlots = ContainerShipInventory.VISIBLE_SHIP_SLOTS + 36;
            int stripSlots = 0;
            for (Slot slot : menu.slots) {
                if (ShipEquipSlots.isOurSlot(slot)) {
                    stripSlots++;
                }
            }
            boolean visible = ShipEquipSlots.stripVisible();
            int expectedStrip = visible ? ShipEquipSlots.slotCount() : 0;
            helper.assertTrue(menu.slots.size() == baseSlots + expectedStrip,
                    "menu slot count must follow the strip visibility check");
            helper.assertTrue(stripSlots == expectedStrip,
                    "appended strip slots must follow the strip visibility check");

            if (ModList.get().isLoaded("tconstruct")) {
                helper.assertTrue(visible && ShipEquipSlots.slotCount() > 0,
                        "Tinkers' Construct must make the addon equipment strip visible");
            } else {
                helper.assertTrue(!visible,
                        "Curios without an equipment source must not add the strip");
            }
        }
        helper.succeed();
    }
}
