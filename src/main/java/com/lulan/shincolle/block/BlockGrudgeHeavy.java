package com.lulan.shincolle.block;

import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.init.ModBlockEntities;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.tileentity.TileMultiGrudgeHeavy;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.List;

public class BlockGrudgeHeavy extends BasicBlockMulti {

    public BlockGrudgeHeavy() {
        super(Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0F).noOcclusion().lightLevel(s -> 15));
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        if (state.getValue(MBS) > 0) {
            return RenderShape.ENTITYBLOCK_ANIMATED;
        }
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileMultiGrudgeHeavy(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.GRUDGE_HEAVY_MULTI.get(), TileMultiGrudgeHeavy::serverTick);
    }

    /**
     * The core block item carrying the saved stock, fuel and unconverted fluid.
     */
    private ItemStack createSavedStack(TileMultiGrudgeHeavy tile) {
        int[] mats = new int[4];
        for (int i = 0; i < 4; i++) {
            mats[i] = tile.getMatStock(i);
        }
        ItemStack dropStack = new ItemStack(this);
        CompoundTag tag = dropStack.getOrCreateTag();
        tag.putIntArray("Mats", mats);
        tag.putInt("Fuel", tile.getPowerRemained());
        // Read the tank directly: on a survival break the capability is invalidated before
        // playerDestroy/getDrops runs, so the fluid handler would report an empty tank.
        tag.put("FuelFluid", tile.writeFuelFluid());
        return dropStack;
    }

    /** Whether breaking the core has anything worth saving. */
    private static boolean hasSavedContents(TileMultiGrudgeHeavy tile) {
        for (int i = 0; i < 4; i++) {
            if (tile.getMatStock(i) != 0) {
                return true;
            }
        }
        return tile.getPowerRemained() != 0 || tile.hasFuelFluid();
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof TileMultiGrudgeHeavy tile) {
            return List.of(createSavedStack(tile));
        }
        return List.of(new ItemStack(this));
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Creative breaks skip the drop path. Mirror vanilla's shulker box: only a core that
        // still holds something is dropped, so an empty one does not duplicate on placement.
        if (!level.isClientSide() && player.isCreative()
                && level.getBlockEntity(pos) instanceof TileMultiGrudgeHeavy tile
                && hasSavedContents(tile)) {
            level.addFreshEntity(new BasicEntityItem(
                    ModEntities.BASIC_ENTITY_ITEM.get(),
                    level,
                    pos.getX() + 0.5D,
                    pos.getY() + 0.25D,
                    pos.getZ() + 0.5D,
                    createSavedStack(tile)));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        // The core item (with its saved contents) comes from playerDestroy/getDrops. Drop the
        // inventory slots here and clear them only for a real removal, before the parent's
        // onRemove runs. The parent drops the remaining inventory without checking isMoving,
        // so a moving removal still reaches that path; this block only avoids a second copy
        // of the same slots for a normal break.
        if (!state.is(newState.getBlock()) && !isMoving && !level.isClientSide()
                && level.getBlockEntity(pos) instanceof TileMultiGrudgeHeavy tile) {
            // Drop any items in inventory slots
            ItemStackHandler inv = tile.getInventory();
            for (int i = 0; i < inv.getSlots(); i++) {
                ItemStack stack = inv.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
                }
            }

            // Clear inventory to prevent double-drop from parent onRemove
            for (int i = 0; i < inv.getSlots(); i++) {
                inv.setStackInSlot(i, ItemStack.EMPTY);
            }
        }

        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileMultiGrudgeHeavy tile) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                // Restore mats to matsStock
                int[] mats = ItemBlockGrudgeHeavy.getStoredMaterials(stack);
                for (int i = 0; i < 4; i++) {
                    tile.setMatStock(i, mats[i]);
                }
                // Restore fuel
                if (tag.contains("Fuel")) {
                    tile.setPowerRemained(tag.getInt("Fuel"));
                }
                if (tag.contains("FuelFluid")) {
                    FluidStack fluid = FluidStack.loadFluidStackFromNBT(tag.getCompound("FuelFluid"));
                    tile.getCapability(ForgeCapabilities.FLUID_HANDLER).ifPresent(tank ->
                            tank.fill(fluid, IFluidHandler.FluidAction.EXECUTE));
                }
            }
        }
    }
}
