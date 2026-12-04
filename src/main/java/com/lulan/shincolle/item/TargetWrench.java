package com.lulan.shincolle.item;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.tileentity.ITileWaypoint;
import com.lulan.shincolle.tileentity.TileEntityCrane;
import com.lulan.shincolle.utility.TileEntityHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.List;

/**
 * Target Wrench - used for pairing waypoints, cranes and chests.
 * <p>
 * Sneaking + right-click on Crane, Chest (IInventory), or Waypoint
 * blocks to pair them together. Two blocks must be selected in sequence.
 */
public class TargetWrench extends BasicItem {

    public TargetWrench() {
        super(new Properties().stacksTo(1));
    }

    // ===== NBT-backed per-stack state =====

    /**
     * Get a stored tile point position from the ItemStack's NBT
     */
    public static BlockPos getTilePoint(ItemStack stack, int index) {
        CompoundTag tag = stack.getTag();
        if (tag != null && tag.contains("TilePoint" + index)) {
            return BlockPos.of(tag.getLong("TilePoint" + index));
        }
        return BlockPos.ZERO;
    }

    /**
     * Set a tile point position in the ItemStack's NBT
     */
    public static void setTilePoint(ItemStack stack, int index, BlockPos pos) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putLong("TilePoint" + index, pos.asLong());
        tag.putBoolean("TilePointSet" + index, true);
    }

    /**
     * Whether a point was explicitly selected. Legacy stacks only treated non-origin positions as
     * selected because the original used `this.tilePoint = new BlockPos[] {BlockPos.ORIGIN,
     * BlockPos.ORIGIN};` as its reset state.
     */
    public static boolean hasTilePoint(ItemStack stack, int index) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("TilePoint" + index)) {
            return false;
        }
        if (tag.contains("TilePointSet" + index)) {
            return tag.getBoolean("TilePointSet" + index);
        }
        return !BlockPos.of(tag.getLong("TilePoint" + index)).equals(BlockPos.ZERO);
    }

    /**
     * Get the current point selection index from the ItemStack's NBT
     */
    public static int getPointID(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            return tag.getInt("PointID");
        }
        return 0;
    }

    /**
     * Set the current point selection index in the ItemStack's NBT
     */
    public static void setPointID(ItemStack stack, int pointID) {
        stack.getOrCreateTag().putInt("PointID", pointID);
    }

    /**
     * Right-click on block: pair Crane, Chest, and Waypoint.
     * <p>
     * The selection lives in the stack's NBT, so it must be written on the server: a client-side
     * write is overwritten by the next inventory sync and would also disagree with the pairing
     * the server performs. The client only reports success and waits for the sync.
     */
    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();

        if (player == null || !player.isShiftKeyDown())
            return InteractionResult.PASS;

        if (level.isClientSide())
            return InteractionResult.SUCCESS;

        if (!(player instanceof ServerPlayer serverPlayer))
            return InteractionResult.PASS;

        BlockEntity tile = level.getBlockEntity(pos);
        if (!(tile instanceof TileEntityCrane)
                && !(tile instanceof net.minecraft.world.Container)
                && !(tile instanceof ITileWaypoint)) {
            // wrong tile entity
            player.displayClientMessage(
                    Component.translatable("chat.shincolle_kai.wrench.wrongtile"), false);
            resetPos(stack);
            return InteractionResult.PASS;
        }

        setTilePoint(stack, getPointID(stack), pos);
        switchPoint(stack);
        setPair(stack, serverPlayer);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("gui.shincolle_kai.wrench3").withStyle(ChatFormatting.YELLOW));
    }

    private void switchPoint(ItemStack stack) {
        setPointID(stack, getPointID(stack) == 0 ? 1 : 0);
    }

    private void resetPos(ItemStack stack) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.remove("TilePoint0");
        tag.remove("TilePoint1");
        tag.remove("TilePointSet0");
        tag.remove("TilePointSet1");
        setPointID(stack, 0);
    }

    /**
     * Crane/Waypoint/Chest pairing logic (SERVER SIDE ONLY).
     */
    private boolean setPair(ItemStack stack, ServerPlayer player) {
        BlockPos point0 = getTilePoint(stack, 0);
        BlockPos point1 = getTilePoint(stack, 1);

        // valid point positions (not unset)
        if (!hasTilePoint(stack, 0) || !hasTilePoint(stack, 1))
            return false;

        // get player UID
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null)
            return false;
        int uid = capa.getPlayerUID();
        if (uid <= 0)
            return false;

        Level level = player.level();

        // get tile entities
        BlockEntity[] tiles = new BlockEntity[2];
        tiles[0] = level.getBlockEntity(point0);
        tiles[1] = level.getBlockEntity(point1);

        // same point check
        if (point0.equals(point1)) {
            player.displayClientMessage(
                    Component.translatable("chat.shincolle_kai.wrench.samepoint"), false);
            resetPos(stack);
            return false;
        }

        // chest + waypoint pairing
        if (tiles[0] instanceof net.minecraft.world.Container && !(tiles[0] instanceof ITileWaypoint)
                && tiles[1] instanceof ITileWaypoint
                || tiles[1] instanceof net.minecraft.world.Container && !(tiles[1] instanceof ITileWaypoint)
                && tiles[0] instanceof ITileWaypoint) {
            BlockPos wpPos;
            BlockPos chestPos;

            if (tiles[0] instanceof ITileWaypoint) {
                wpPos = point0;
                chestPos = point1;
            } else {
                wpPos = point1;
                chestPos = point0;
            }

            TileEntityHelper.pairingWaypointAndChest(player, uid, level, wpPos, chestPos);

            resetPos(stack);
            return true;
        }
        else if (tiles[0] instanceof ITileWaypoint && tiles[1] instanceof ITileWaypoint) {
            int pid = getPointID(stack);
            BlockPos posF = pid == 0 ? point0 : point1;
            switchPoint(stack);
            pid = getPointID(stack);
            BlockPos posT = pid == 0 ? point0 : point1;

            TileEntityHelper.pairingWaypoints(player, uid, level, posF, posT);

            resetPos(stack);
            return true;
        } else {
            player.displayClientMessage(
                    Component.translatable("chat.shincolle_kai.wrench.wrongtile")
                            .withStyle(ChatFormatting.YELLOW),
                    false);
            resetPos(stack);
            return false;
        }
    }
}
