package com.lulan.shincolle.equip;

import com.lulan.shincolle.api.equipment.IShipEquipment;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.handler.ConfigHandler;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.Slot;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Layout of the third-party equipment strip appended to ShinColle's ship
 * inventory screen, next to its own {@value ContainerShipInventory#EQUIP_SLOTS}
 * built-in equip slots.
 *
 * <p>Deliberately holds no reference to Curios types: this class is safe to
 * load even when Curios is absent, since only geometry, the config value and
 * the optional-source check live here. The actual slot contents are only
 * ever touched from
 * {@code com.lulan.shincolle.equip.curios}, which is loaded solely behind a
 * {@code ModList.get().isLoaded("curios")} guard.
 *
 * <p>A single slot type holds every kind of third-party ship equipment,
 * mirroring how ShinColle's own six equip slots take anything - splitting it
 * per equipment family would need a slot type each and a screen far taller
 * than the GUI.
 */
public final class ShipEquipSlots {

    private ShipEquipSlots() {
    }

    /** The one Curios slot type ship equipment goes in. */
    public static final String SLOT_ID = "ship_equip";

    /** Hard ceiling, so the strip can never run off the bottom of the screen. */
    public static final int MAX_SLOTS = 10;

    /** X of the strip, just past ShinColle's 256-wide screen. */
    public static final int STRIP_X = 262;
    /** Y of the first slot. */
    public static final int STRIP_Y = 21;
    /** Width of the drawn panel. */
    public static final int PANEL_WIDTH = 26;
    /** Vertical distance between slots, which is also the height of one panel row. */
    public static final int SLOT_PITCH = 18;

    public static int slotCount() {
        return Math.min(ConfigHandler.shipEquipSlotsCurios(), MAX_SLOTS);
    }

    /**
     * Whether the appended strip should be shown at all. Curios supplies the
     * storage, but with no third-party equipment source every configured slot
     * would be a dead well, so the strip - and the hints that explain it -
     * stays hidden until something can actually go in it. Both sides compute
     * this from the same mod list and registries, so the slot counts agree.
     */
    public static boolean stripVisible() {
        return ModList.get().isLoaded("curios") && slotCount() > 0 && ThirdPartySource.PRESENT;
    }

    /**
     * Lazily evaluated once, on the first {@link #stripVisible()} call: the
     * provider and item registries are frozen by the time any menu or screen
     * asks.
     */
    private static final class ThirdPartySource {
        private static final boolean PRESENT = computePresent();
    }

    private static boolean computePresent() {
        if (!ShipEquipmentProviderIndex.global().ids().isEmpty()) {
            return true;
        }
        for (Item item : ForgeRegistries.ITEMS.getValues()) {
            if (item instanceof IShipEquipment) {
                return true;
            }
        }
        return false;
    }

    public static int slotX() {
        return STRIP_X;
    }

    public static int slotY(int index) {
        return STRIP_Y + index * SLOT_PITCH;
    }

    public static boolean accepts(ItemStack stack) {
        return ShipEquipmentResolver.hasDynamicSource(stack);
    }

    /** True if the slot sits in our appended strip rather than ShinColle's own. */
    public static boolean isOurSlot(Slot slot) {
        return slot.x == STRIP_X
                && slot.y >= STRIP_Y
                && slot.y < STRIP_Y + slotCount() * SLOT_PITCH
                && (slot.y - STRIP_Y) % SLOT_PITCH == 0;
    }
}
