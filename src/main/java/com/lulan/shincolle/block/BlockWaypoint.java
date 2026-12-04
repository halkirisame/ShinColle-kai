package com.lulan.shincolle.block;

import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.tileentity.TileEntityWaypoint;
import com.lulan.shincolle.utility.TeamHelper;
import com.lulan.shincolle.utility.WaypointStayTime;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

public class BlockWaypoint extends BasicBlockContainer {

    public BlockWaypoint() {
        super(Properties.of().mapColor(MapColor.NONE).strength(1.0F).noOcclusion().noCollission());
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityWaypoint(pos, state);
    }

    /**
     * Stops the break before vanilla spends tool durability on a removal that {@link #onDestroyedByPlayer}
     * refuses. The client reads the same owner from the block entity update tag, so both sides show no crack.
     */
    @Override
    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof TileEntityWaypoint waypoint
                && waypoint.getOwnerUUID() != null && !waypoint.getOwnerUUID().equals(player.getUUID())
                && !player.hasPermissions(2)) return 0.0F;
        return super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player,
                                       boolean willHarvest, net.minecraft.world.level.material.FluidState fluid) {
        if (level.getBlockEntity(pos) instanceof TileEntityWaypoint waypoint
                && waypoint.getOwnerUUID() != null && !waypoint.getOwnerUUID().equals(player.getUUID())
                && !com.lulan.shincolle.server.ServerDataManager.checkOP(player)) return false;
        return super.onDestroyedByPlayer(state, level, pos, player, willHarvest, fluid);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
            Level level, BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
        return level.isClientSide()
                ? createTickerHelper(type, com.lulan.shincolle.init.ModBlockEntities.WAYPOINT.get(),
                        TileEntityWaypoint::clientTick)
                : null;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown() || player.getItemInHand(hand).getItem() != ModItems.TARGET_WRENCH.get()
                || !(level.getBlockEntity(pos) instanceof TileEntityWaypoint waypoint)) {
            return InteractionResult.PASS;
        }

        boolean owned = waypoint.getOwnerUUID() != null
                && waypoint.getOwnerUUID().equals(player.getUUID())
                && player.getCapability(CapaTeitokuProvider.CAPABILITY)
                .map(capa -> TeamHelper.checkSameOwner(capa.getPlayerUID(), waypoint.getPlayerUID()))
                .orElse(false);
        if (!owned) {
            return InteractionResult.PASS;
        }

        waypoint.nextWpStayTime();
        player.sendSystemMessage(stayMessage(waypoint.getWpStayTime()));
        return InteractionResult.SUCCESS;
    }

    /** The message for a stay setting, with the time as seconds or minutes. */
    public static net.minecraft.network.chat.Component stayMessage(int rawStay) {
        WaypointStayTime.Display shown = WaypointStayTime.display(rawStay);
        return net.minecraft.network.chat.Component.translatable("message.shincolle_kai.waypoint_stay",
                net.minecraft.network.chat.Component.translatable(shown.translationKey(), shown.amount()));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer,
                            ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level.isClientSide() || !(placer instanceof Player player)
                || !(level.getBlockEntity(pos) instanceof TileEntityWaypoint waypoint)) {
            return;
        }

        waypoint.setOwnerUUID(player.getUUID());
        player.getCapability(CapaTeitokuProvider.CAPABILITY).ifPresent(capa -> {
            if (capa.getPlayerUID() > 0) {
                waypoint.setPlayerUID(capa.getPlayerUID());
            }
        });
    }
}
