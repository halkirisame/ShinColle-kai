package com.lulan.shincolle.gametest;

import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntityLightBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * The water light block must behave like the water source it replaces and put that water back
 * when it expires.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class LightBlockStateGameTests {

    private LightBlockStateGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void liquidLightIsIntangibleWaterAndRestoresTheSource(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, Blocks.WATER.defaultBlockState(), 3);
        helper.getLevel().setBlock(pos, ModBlocks.LIGHT_LIQUID.get().defaultBlockState(), 3);
        BlockState state = helper.getLevel().getBlockState(pos);
        helper.assertTrue(state.is(ModBlocks.LIGHT_LIQUID.get()), "Fixture must place the liquid light block");
        helper.assertTrue(state.getShape(helper.getLevel(), pos).isEmpty(),
                "The liquid light block must have no shape");
        helper.assertTrue(state.getCollisionShape(helper.getLevel(), pos).isEmpty(),
                "The liquid light block must not collide");
        helper.assertTrue(state.getFluidState().is(Fluids.WATER) && state.getFluidState().isSource(),
                "The liquid light block must report a water source");
        helper.assertTrue(state.getRenderShape() == RenderShape.INVISIBLE,
                "The liquid light block must not render");
        helper.assertTrue(state.canBeReplaced(), "The liquid light block must be replaceable");

        TileEntityLightBlock tile = (TileEntityLightBlock) helper.getLevel().getBlockEntity(pos);
        tile.setTicksRemaining(0);
        TileEntityLightBlock.serverTick(helper.getLevel(), pos, state, tile);
        helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.WATER),
                "An expired liquid light block must restore the water source instead of opening a hole");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void airLightIsInvisibleAndClearsToAir(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, ModBlocks.LIGHT_AIR.get().defaultBlockState(), 3);
        BlockState state = helper.getLevel().getBlockState(pos);
        helper.assertTrue(state.getShape(helper.getLevel(), pos).isEmpty(), "The air light block must have no shape");
        helper.assertTrue(state.getRenderShape() == RenderShape.INVISIBLE, "The air light block must not render");
        helper.assertTrue(state.canBeReplaced(), "The air light block must be replaceable");

        TileEntityLightBlock tile = (TileEntityLightBlock) helper.getLevel().getBlockEntity(pos);
        tile.setTicksRemaining(0);
        TileEntityLightBlock.serverTick(helper.getLevel(), pos, state, tile);
        helper.assertTrue(helper.getLevel().getBlockState(pos).isAir(),
                "An expired air light block must clear to air");
        helper.succeed();
    }
}
