package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.TargetWrench;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntityWaypoint;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Wrench selections belong to the server: the first use stores the point and the second one pairs
 * the two waypoints, and both survive because the server owns the stack NBT.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TargetWrenchServerStateGameTests {

    private TargetWrenchServerStateGameTests() {
    }

    @GameTest(template = "arena")
    public static void serverUseStoresPointsAndPairsWaypoints(GameTestHelper helper) {
        BlockPos first = helper.absolutePos(new BlockPos(2, 2, 1));
        BlockPos second = helper.absolutePos(new BlockPos(2, 2, 3));
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            helper.getLevel().setBlock(first, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
            helper.getLevel().setBlock(second, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
            TileEntityWaypoint firstWaypoint = (TileEntityWaypoint) helper.getLevel().getBlockEntity(first);
            TileEntityWaypoint secondWaypoint = (TileEntityWaypoint) helper.getLevel().getBlockEntity(second);

            FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(
                    UUID.fromString("00000000-0000-0000-0000-000000005197"), "wrench_server_test"));
            player.setShiftKeyDown(true);
            player.moveTo(first.getX() + 0.5D, first.getY(), first.getZ() + 0.5D);
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElseThrow(
                    () -> new IllegalStateException("The fixture player must have admiral data"));
            capa.setPlayerUID(5197);
            firstWaypoint.setPlayerUID(5197);
            firstWaypoint.setOwnerUUID(player.getUUID());
            secondWaypoint.setPlayerUID(5197);
            secondWaypoint.setOwnerUUID(player.getUUID());
            ItemStack wrench = new ItemStack(ModItems.TARGET_WRENCH.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, wrench);

            helper.assertTrue(useOn(helper, player, first) == InteractionResult.SUCCESS,
                    "The first server-side use must report success");
            helper.assertTrue(TargetWrench.hasTilePoint(wrench, 0)
                            && TargetWrench.getTilePoint(wrench, 0).equals(first),
                    "The server must store the first selected point in the wrench");
            helper.assertTrue(TargetWrench.getPointID(wrench) == 1,
                    "The server must advance the selection to the second point");
            helper.assertTrue(firstWaypoint.getNextWaypoint() == null || !firstWaypoint.hasNextWaypoint(),
                    "One point must not pair anything yet");

            helper.assertTrue(useOn(helper, player, second) == InteractionResult.SUCCESS,
                    "The second server-side use must report success");
            helper.assertTrue(firstWaypoint.hasNextWaypoint() && firstWaypoint.getNextWaypoint().equals(second),
                    "The second point must pair the first waypoint to the second");
            helper.assertTrue(secondWaypoint.getLastWaypoint().equals(first),
                    "The paired second waypoint must point back to the first");
            helper.assertTrue(!TargetWrench.hasTilePoint(wrench, 0) && !TargetWrench.hasTilePoint(wrench, 1)
                            && TargetWrench.getPointID(wrench) == 0,
                    "A completed pairing must clear the stored selection");
        }
        helper.succeed();
    }

    private static InteractionResult useOn(GameTestHelper helper, FakePlayer player, BlockPos pos) {
        ItemStack stack = player.getMainHandItem();
        UseOnContext context = new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));
        return stack.useOn(context);
    }
}
