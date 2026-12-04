package com.lulan.shincolle.client.gui.inventory;

import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.equip.ShipEquipSlots;
import com.lulan.shincolle.equip.ShipEquipmentResolver;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.equip.curios.ShipCuriosIntegration;
import com.lulan.shincolle.init.ModMenuTypes;
import com.lulan.shincolle.utility.TeamHelper;
import com.lulan.shincolle.utility.ShipInventoryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.Container;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * Container/Menu for ship entity inventory.
 * 6 canonical equipment slots + 18 inventory slots per page (visible).
 * Supports 3 inventory pages via paging offset in the wrapper.
 */
public class ContainerShipInventory extends AbstractContainerMenu {

    /**
     * Number of equipment slots
     */
    public static final int EQUIP_SLOTS = 6;
    /**
     * Number of inventory slots per page
     */
    public static final int INV_SLOTS_PER_PAGE = 18;
    /**
     * Number of inventory pages
     */
    public static final int INV_PAGES = 3;
    /**
     * Total ship slots matches CapaShipInventory.SlotMax
     */
    public static final int TOTAL_SHIP_SLOTS = CapaShipInventory.SlotMax;
    /**
     * Number of visible ship slots (equip + one page)
     */
    public static final int VISIBLE_SHIP_SLOTS = EQUIP_SLOTS + INV_SLOTS_PER_PAGE;

    private final BasicEntityShip ship;
    private final double maxDistanceSqr;
    private final PagedShipContainerWrapper shipInv;

    /**
     * Client-side constructor (from network)
     */
    public ContainerShipInventory(int containerId, Inventory playerInv, FriendlyByteBuf buf) {
        this(containerId, playerInv, getShipFromBuf(playerInv.player, buf));
    }

    /**
     * Server-side constructor
     */
    public ContainerShipInventory(int containerId, Inventory playerInv, BasicEntityShip ship) {
        this(containerId, playerInv, ship, 64.0);
    }

    public ContainerShipInventory(int containerId, Inventory playerInv, BasicEntityShip ship, double maxDistanceSqr) {
        super(ModMenuTypes.SHIP_INVENTORY.get(), containerId);
        this.ship = ship;
        this.maxDistanceSqr = maxDistanceSqr;
        this.shipInv = (ship != null)
                ? new PagedShipContainerWrapper(ship.getCapaShipInventory())
                : new PagedShipContainerWrapper(new CapaShipInventory(TOTAL_SHIP_SLOTS, null));
        boolean clientSide = playerInv.player.level().isClientSide;

        // Equipment slots (0-5): right column
        for (int i = 0; i < EQUIP_SLOTS; i++) {
            addSlot(new SlotShipInventory(shipInv, i, 144, 18 + i * 18, true, clientSide));
        }

        // Inventory slots page 0 (6-23): 6 rows x 3 columns (matching original layout)
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 3; col++) {
                addSlot(new SlotShipInventory(shipInv, EQUIP_SLOTS + col + row * 3,
                        8 + col * 18, 18 + row * 18, false, clientSide));
            }
        }

        // Player inventory (matching original: y=132, hotbar y=190)
        addPlayerInventory(playerInv, 8, 132);

        // Third-party equipment slots (Curios-backed), appended past the player
        // inventory slots so ShinColle's own slot-index math above is untouched.
        if (ShipEquipSlots.stripVisible()) {
            for (Slot equipSlot : ShipCuriosIntegration.buildEquipSlots(ship)) {
                addSlot(equipSlot);
            }
        }
    }

    private static BasicEntityShip getShipFromBuf(Player player, FriendlyByteBuf buf) {
        int entityId = buf.readInt();
        Entity e = player.level().getEntity(entityId);
        return e instanceof BasicEntityShip s ? s : null;
    }

    protected void addPlayerInventory(Inventory inv, int x, int y) {
        // Main inventory (3 rows of 9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inv, 9 + row * 9 + col, x + col * 18, y + row * 18));
            }
        }
        // Hotbar (1 row of 9, 58px below main inventory top = y+58)
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inv, col, x + col * 18, y + 58));
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return ship != null
                && ShipInventoryAccess.isAvailable(ship)
                && ship.isAlive()
                && !ship.isRemoved()
                && player.level() == ship.level()
                && player.distanceToSqr(ship) <= maxDistanceSqr
                && (TeamHelper.checkSameOwner(player, ship) || ship.isOwnedBy(player));
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (ShipInventoryAccess.isAvailable(ship)) super.clicked(slotId, button, clickType, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!ShipInventoryAccess.isAvailable(ship)) return ItemStack.EMPTY;
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);

        // Third-party equipment slots aren't covered by the index math below
        // (that only knows ShinColle's own slots); block shift-clicking them
        // rather than mishandling the transfer. Drag instead.
        if (ShipEquipSlots.stripVisible() && ShipCuriosIntegration.isCuriosSlot(slot)) {
            return ItemStack.EMPTY;
        }

        if (slot.hasItem()) {
            ItemStack slotStack = slot.getItem();
            result = slotStack.copy();

            if (index < EQUIP_SLOTS) {
                // From equip slots to player inventory
                if (!this.moveItemStackTo(slotStack, VISIBLE_SHIP_SLOTS, VISIBLE_SHIP_SLOTS + 36, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (index < VISIBLE_SHIP_SLOTS) {
                // From ship inventory slots
                if (isNativeEquipment(slotStack, player.level().isClientSide)) {
                    // equip items: try equip slots first, then player
                    if (!this.moveItemStackTo(slotStack, 0, EQUIP_SLOTS, false)) {
                        if (!this.moveItemStackTo(slotStack, VISIBLE_SHIP_SLOTS, VISIBLE_SHIP_SLOTS + 36, true)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else {
                    // non-equip: player only
                    if (!this.moveItemStackTo(slotStack, VISIBLE_SHIP_SLOTS, VISIBLE_SHIP_SLOTS + 36, true)) {
                        return ItemStack.EMPTY;
                    }
                }
            } else {
                // From player inventory to ship
                if (isNativeEquipment(slotStack, player.level().isClientSide)) {
                    // equip items: try equip slots first, then ship inventory
                    if (!this.moveItemStackTo(slotStack, 0, EQUIP_SLOTS, false)) {
                        if (!this.moveItemStackTo(slotStack, EQUIP_SLOTS, VISIBLE_SHIP_SLOTS, false)) {
                            return ItemStack.EMPTY;
                        }
                    }
                } else {
                    // non-equip: ship inventory only
                    if (!this.moveItemStackTo(slotStack, EQUIP_SLOTS, VISIBLE_SHIP_SLOTS, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (slotStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }

        return result;
    }

    /** Shared native-slot/shift-click candidate check with explicit logical side. */
    public static boolean isNativeEquipment(ItemStack stack, boolean clientSide) {
        return clientSide ? ShipEquipmentResolver.canResolveClient(stack)
                : ShipEquipmentResolver.canResolveServer(stack);
    }

    public int getInventoryPage() {
        return this.shipInv.getPage();
    }

    /**
     * Set the inventory page and force resync all slots.
     * Pages the ship has not unlocked (one page per drum) are unreachable, so the
     * request is clamped there rather than trusted.
     */
    public void setInventoryPage(int page) {
        int maxPage = ship != null ? Math.max(0, ship.getInventoryPageSize()) : 0;
        this.shipInv.setPage(Mth.clamp(page, 0, maxPage));
        // force resync all inventory slots
        this.broadcastFullState();
    }

    public BasicEntityShip getShip() {
        return ship;
    }

    public Container getShipInv() {
        return shipInv;
    }

    // ========== Inner class: paged wrapper around CapaShipInventory ==========

    /**
     * Wraps a CapaShipInventory as a Container with inventory page support.
     * Equip slots (0-5) map directly. Inventory slots (6-23) are offset by page * 18.
     */
    static class PagedShipContainerWrapper implements Container {
        private final CapaShipInventory inv;
        private int page = 0;

        PagedShipContainerWrapper(CapaShipInventory inv) {
            this.inv = inv;
        }

        public int getPage() {
            return page;
        }

        public void setPage(int page) {
            this.page = page;
        }

        /**
         * Map container slot index to actual CapaShipInventory slot index
         */
        private int mapSlot(int slot) {
            if (slot < CapaShipInventory.EquipSlots) {
                return slot; // equip slots: direct
            }
            // inventory slots: offset by page
            return slot + page * INV_SLOTS_PER_PAGE;
        }

        @Override
        public int getContainerSize() {
            return VISIBLE_SHIP_SLOTS;
        }

        @Override
        public boolean isEmpty() {
            for (int i = 0; i < getContainerSize(); i++) {
                if (!getItem(i).isEmpty()) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public ItemStack getItem(int slot) {
            return inv.getStackInSlot(mapSlot(slot));
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            int mapped = mapSlot(slot);
            ItemStack stack = inv.getStackInSlot(mapped);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            if (amount >= stack.getCount()) {
                ItemStack result = stack.copy();
                inv.setStackInSlot(mapped, ItemStack.EMPTY);
                return result;
            } else {
                // Split through the canonical setter: it is what triggers the
                // equipment recalculation for an equip slot.
                ItemStack result = stack.split(amount);
                inv.setStackInSlot(mapped, stack);
                return result;
            }
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            int mapped = mapSlot(slot);
            ItemStack stack = inv.getStackInSlot(mapped);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            inv.setStackInSlot(mapped, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            inv.setStackInSlot(mapSlot(slot), stack);
        }

        @Override
        public void setChanged() {
            // CapaShipInventory is saved via entity NBT
        }

        @Override
        public boolean stillValid(Player player) {
            return true;
        }

        @Override
        public void clearContent() {
            for (int i = 0; i < inv.getSlots(); i++) {
                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
        }
    }
}
