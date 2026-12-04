package com.lulan.shincolle.client.gui.inventory;

import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.init.ModMenuTypes;
import com.lulan.shincolle.tileentity.TileEntityDesk;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Container/Menu for the Admiral's Desk.
 * Can be opened from the desk block (type 0), radar item (type 1), or book item
 * (type 2).
 * No container-specific slots -- only player inventory is shown.
 * The GUI content is driven by data, not inventory slots.
 */
public class ContainerDesk extends AbstractContainerMenu {

    /**
     * GUI type: 0=block, 1=radar item, 2=book item
     */
    private final int guiType;
    private final TileEntityDesk tile;

    /**
     * Client-side constructor (from network)
     */
    public ContainerDesk(int containerId, Inventory playerInv, FriendlyByteBuf buf) {
        super(ModMenuTypes.DESK.get(), containerId);
        this.guiType = buf.readInt();
        BlockPos pos = buf.readBlockPos();
        BlockEntity be = guiType == 0 ? playerInv.player.level().getBlockEntity(pos) : null;
        this.tile = be instanceof TileEntityDesk desk ? desk : null;
        if (guiType == 0) {
            int function = buf.readInt();
            int chapter = buf.readInt();
            int page = buf.readInt();
            int zoom = buf.readInt();
            if (tile != null) {
                tile.setGuiFunc(function);
                tile.setBookChap(chapter);
                tile.setBookPage(page);
                tile.setRadarZoomLv(zoom);
            }
        }
    }

    /**
     * Server-side constructor
     */
    public ContainerDesk(int containerId, Inventory playerInv, int guiType, TileEntityDesk tile) {
        super(ModMenuTypes.DESK.get(), containerId);
        this.guiType = guiType;
        this.tile = tile;
    }

    @Override
    public boolean stillValid(Player player) {
        if (guiType == 0) {
            if (tile == null)
                return false;
            Level tileLevel = tile.getLevel();
            if (tile.isRemoved() || tileLevel == null || tileLevel != player.level())
                return false;
            BlockPos pos = tile.getBlockPos();
            return player.distanceToSqr(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5) <= 64.0;
        }
        // Item-based (radar/book): the menu stays open only while its item is in hand.
        if (guiType == 1)
            return player.isAlive() && isHolding(player, ModItems.DESK_ITEM_RADAR.get());
        if (guiType == 2)
            return player.isAlive() && isHolding(player, ModItems.DESK_ITEM_BOOK.get());
        return false;
    }

    private static boolean isHolding(Player player, Item item) {
        return player.getMainHandItem().is(item) || player.getOffhandItem().is(item);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        // No container-specific slots to shift-click into
        return ItemStack.EMPTY;
    }

    public int getGuiType() {
        return guiType;
    }

    public TileEntityDesk getTile() {
        return tile;
    }
}
