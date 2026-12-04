package com.lulan.shincolle.block;

import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.init.ModBlockEntities;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.tileentity.TileEntitySmallShipyard;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraftforge.network.NetworkHooks;

import javax.annotation.Nullable;
import java.util.List;

public class BlockSmallShipyard extends BasicBlockFacingContainer {

    public static final BooleanProperty ACTIVE = BooleanProperty.create("active");

    public BlockSmallShipyard() {
        super(Properties.of().mapColor(MapColor.METAL).strength(3.0F).noOcclusion().lightLevel(s -> s.getValue(ACTIVE) ? 15 : 4));
        this.registerDefaultState(this.defaultBlockState().setValue(ACTIVE, false));
    }

    /**
     * Update the ACTIVE blockstate property to match the tile entity's active status.
     * Called from TileEntitySmallShipyard when the active state changes.
     */
    public static void updateBlockState(boolean active, Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BlockSmallShipyard && state.getValue(ACTIVE) != active) {
            level.setBlock(pos, state.setValue(ACTIVE, active), 3);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ACTIVE);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @SuppressWarnings("deprecation")
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof TileEntitySmallShipyard tile && tile.canUse(player)) {
                NetworkHooks.openScreen(serverPlayer, tile, pos);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntitySmallShipyard(pos, state);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        return level.isClientSide ? null
                : createTickerHelper(type, ModBlockEntities.SMALL_SHIPYARD.get(), TileEntitySmallShipyard::serverTick);
    }

    /**
     * The block item with its saved contents. Removal by any non-player path (command, piston,
     * explosion) yields this through {@link #getDrops}, so the block never spawns its own copy
     * of the item on top of the vanilla drop path.
     */
    private ItemStack createSavedStack(TileEntitySmallShipyard tile) {
        int[] mats = new int[4];
        boolean hasMats = false;
        for (int i = 0; i < mats.length; i++) {
            mats[i] = tile.getMatStock(i);
            hasMats |= mats[i] != 0;
        }
        int fuel = tile.getPowerRemained();
        CompoundTag fuelFluid = tile.writeFuelFluid();

        ItemStack dropStack = new ItemStack(this);
        if (hasMats || fuel != 0 || !fuelFluid.isEmpty()) {
            CompoundTag tag = dropStack.getOrCreateTag();
            tag.putIntArray("Mats", mats);
            tag.putInt("Fuel", fuel);
            tag.put("FuelFluid", fuelFluid);
        }
        return dropStack;
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        BlockEntity be = builder.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (be instanceof TileEntitySmallShipyard tile) {
            return List.of(createSavedStack(tile));
        }
        return List.of(new ItemStack(this));
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Creative breaks skip the drop path, so an otherwise non-empty shipyard would lose its
        // materials. Mirror vanilla's shulker box: drop the saved stack only when there is one.
        if (!level.isClientSide() && player.isCreative()
                && level.getBlockEntity(pos) instanceof TileEntitySmallShipyard tile) {
            ItemStack dropStack = createSavedStack(tile);
            if (dropStack.hasTag()) {
                level.addFreshEntity(new BasicEntityItem(
                        ModEntities.BASIC_ENTITY_ITEM.get(),
                        level,
                        pos.getX() + 0.5D,
                        pos.getY() + 0.25D,
                        pos.getZ() + 0.5D,
                        dropStack));
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);

        BlockEntity be = level.getBlockEntity(pos);
        if (be instanceof TileEntitySmallShipyard tile) {
            if (!level.isClientSide() && placer instanceof Player player) tile.setOwner(player);
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                if (tag.contains("Mats")) {
                    int[] mats = tag.getIntArray("Mats");
                    if (mats.length == 4) {
                        for (int i = 0; i < mats.length; i++) {
                            tile.setMatStock(i, mats[i]);
                        }
                    }
                }
                if (tag.contains("Fuel")) {
                    tile.setPowerRemained(tag.getInt("Fuel"));
                }
                if (tag.contains("FuelFluid")) {
                    tile.readFuelFluid(tag.getCompound("FuelFluid"));
                }
            }
        }
    }

    // Chimney smoke positions in the block's north-facing frame: main, middle, small.
    private static final double[] SMOKE_MAIN = {0.72D, 1.1D, 0.55D};
    private static final double[] SMOKE_MIDDLE = {0.22D, 0.8D, 0.7D};
    private static final double[] SMOKE_SMALL = {0.47D, 0.6D, 0.25D};

    /** Turn a north-facing offset by the block's facing (north, south, west, east). */
    private static double[] rotateByFace(double[] pos, Direction face) {
        return switch (face) {
            case EAST -> new double[] {1D - pos[2], pos[1], pos[0]};
            case SOUTH -> new double[] {1D - pos[0], pos[1], 1D - pos[2]};
            case WEST -> new double[] {pos[2], pos[1], 1D - pos[0]};
            default -> new double[] {pos[0], pos[1], pos[2]};
        };
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!state.getValue(ACTIVE)) {
            return;
        }
        Direction face = state.getValue(FACING);
        double[] main = rotateByFace(SMOKE_MAIN, face);
        double[] middle = rotateByFace(SMOKE_MIDDLE, face);
        double[] small = rotateByFace(SMOKE_SMALL, face);
        // The three chimneys smoke in turn.
        switch (random.nextInt(3)) {
            case 0 -> {
                chimneySmoke(level, pos, main, 3);
                chimneySmoke(level, pos, small, 2);
            }
            case 1 -> {
                chimneySmoke(level, pos, main, 3);
                chimneySmoke(level, pos, middle, 2);
            }
            default -> {
                chimneySmoke(level, pos, middle, 2);
                chimneySmoke(level, pos, small, 2);
            }
        }
    }

    private static void chimneySmoke(Level level, BlockPos pos, double[] at, int puffs) {
        double[] rise = {0D, 0.005D, 0.01D};
        for (int i = 0; i < puffs; i++) {
            level.addParticle(ParticleTypes.SMOKE, pos.getX() + at[0], pos.getY() + at[1] + 0.1D * i,
                    pos.getZ() + at[2], 0D, puffs == 3 ? rise[i] : (i == 0 ? 0D : 0.01D), 0D);
        }
    }
}
