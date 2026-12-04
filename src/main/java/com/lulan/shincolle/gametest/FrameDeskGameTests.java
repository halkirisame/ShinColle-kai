package com.lulan.shincolle.gametest;

import com.lulan.shincolle.block.BlockFrame;
import com.lulan.shincolle.client.gui.inventory.ContainerDesk;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.tileentity.TileEntityDesk;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FrameDeskGameTests {
    private FrameDeskGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void frameContactClampsVelocityAndClearsFallDistance(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        var block = ModBlocks.FRAME.get();
        var state = block.defaultBlockState();
        helper.getLevel().setBlock(pos, state, 3);
        var bounds = state.getCollisionShape(helper.getLevel(), pos, CollisionContext.empty()).bounds();
        helper.assertTrue(bounds.minX == 1D / 16 && bounds.maxX == 15D / 16
                        && bounds.minZ == 1D / 16 && bounds.maxZ == 15D / 16
                        && bounds.minY == 0 && bounds.maxY == 1, "frame must have the inset collision shape");
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            var pig = entities.add(EntityType.PIG.create(helper.getLevel()));
            pig.moveTo(pos.getX() - 0.2, pos.getY(), pos.getZ() + 0.5);
            helper.assertTrue(!pig.isNoGravity() && pig.getBoundingBox().maxX > pos.getX(),
                    "gravity fixture must intersect the edge of the block cell");
            helper.assertTrue(state.isLadder(helper.getLevel(), pos, pig), "frame must be a Forge ladder");
            for (double[] sample : new double[][]{{-2, -0.1}, {2, 0.4}, {0.2, 0.2}}) {
                pig.setDeltaMovement(0.1, sample[0], -0.1);
                pig.fallDistance = 20;
                block.entityInside(state, helper.getLevel(), pos, pig);
                helper.assertTrue(Math.abs(pig.getDeltaMovement().y - sample[1]) < 1e-9
                                && pig.getDeltaMovement().x == 0.1 && pig.getDeltaMovement().z == -0.1
                                && pig.fallDistance == 0, "contact-time clamp must preserve horizontal velocity");
            }
            pig.setShiftKeyDown(true);
            block.entityInside(state, helper.getLevel(), pos, pig);
            helper.assertTrue(pig.getDeltaMovement().y == 0.08, "sneaking must set contact velocity to 0.08");
            pig.setShiftKeyDown(false);
            pig.tick();
            helper.assertTrue(Double.isFinite(pig.getDeltaMovement().y),
                    "post-gravity tick velocity is separate from the contact-time clamp");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void framePlacementUsesSixDirectionsFromHorizontalCenter(GameTestHelper helper) {
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "frame_place"));
        BlockPos pos = helper.absolutePos(new BlockPos(1, 3, 1));
        Vec3 center = Vec3.atCenterOf(pos);
        for (Direction direction : Direction.values()) {
            player.moveTo(pos.getX() + 0.5 + direction.getStepX() * 3,
                    pos.getY() + direction.getStepY() * 3,
                    pos.getZ() + 0.5 + direction.getStepZ() * 3);
            BlockPlaceContext context = new BlockPlaceContext(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(center, Direction.UP, pos, false)));
            helper.assertTrue(ModBlocks.FRAME.get().getStateForPlacement(context).getValue(BlockFrame.FACING)
                    == direction, "placement must face the placer in all six directions: " + direction);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void deskStatePacketValidatesAllValuesDistanceAndPersists(GameTestHelper helper) throws Exception {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlock(pos, ModBlocks.DESK.get().defaultBlockState(), 3);
        TileEntityDesk tile = (TileEntityDesk) helper.getLevel().getBlockEntity(pos);
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "desk_state"));
        player.moveTo(Vec3.atCenterOf(pos));
        openDesk(player, tile);
        apply(player, pos, new int[]{4, 6, 123, 2});
        // The desk state is reachable only through its open menu, and every value is
        // clamped to what the desk and the book can actually show.
        assertState(helper, tile, 4, 6, 4, 2);
        TileEntityDesk loaded = new TileEntityDesk(pos, tile.getBlockState());
        loaded.load(tile.saveWithFullMetadata());
        assertState(helper, loaded, 4, 6, 4, 2);
        apply(player, pos, new int[]{-1, -1, -1, -1});
        assertState(helper, tile, 0, 0, 0, 0);
        apply(player, pos, new int[]{9, 9, 999, 9});
        assertState(helper, tile, 4, 6, 4, 2);
        player.moveTo(Vec3.atCenterOf(pos).add(9, 0, 0));
        apply(player, pos, new int[]{0, 0, 0, 0});
        assertState(helper, tile, 4, 6, 4, 2);
        player.containerMenu = player.inventoryMenu;
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void deskOpeningPayloadRestoresFourValuesAndPreservesItemShape(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlock(pos, ModBlocks.DESK.get().defaultBlockState(), 3);
        TileEntityDesk tile = (TileEntityDesk) helper.getLevel().getBlockEntity(pos);
        FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "desk_open"));
        tile.setGuiFunc(2);
        tile.setBookChap(5);
        tile.setBookPage(17);
        tile.setRadarZoomLv(1);
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            tile.writeScreenOpeningData(buffer);
            tile.setGuiFunc(0);
            tile.setBookChap(0);
            tile.setBookPage(0);
            tile.setRadarZoomLv(0);
            ContainerDesk menu = new ContainerDesk(1, player.getInventory(), buffer);
            helper.assertTrue(menu.getGuiType() == 0 && menu.getTile() == tile && !buffer.isReadable(),
                    "block menu must consume the full opening payload");
            assertState(helper, tile, 2, 5, 17, 1);
            for (int type : new int[]{1, 2}) {
                buffer.clear();
                buffer.writeInt(type);
                buffer.writeBlockPos(BlockPos.ZERO);
                menu = new ContainerDesk(1, player.getInventory(), buffer);
                helper.assertTrue(menu.getGuiType() == type && menu.getTile() == null && !buffer.isReadable(),
                        "item opening must not read four extra values");
            }
            buffer.clear();
            buffer.writeInt(0);
            buffer.writeBlockPos(BlockPos.ZERO);
            for (int i = 0; i < 4; i++) buffer.writeInt(0);
            new ContainerDesk(1, player.getInventory(), buffer);
            helper.assertTrue(!buffer.isReadable(), "block at ZERO must still consume four values");
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    private static void assertState(GameTestHelper helper, TileEntityDesk tile, int function, int chapter,
                                    int page, int zoom) {
        helper.assertTrue(tile.getGuiFunc() == function && tile.getBookChap() == chapter
                        && tile.getBookPage() == page && tile.getRadarZoomLv() == zoom,
                "desk must retain all four GUI state values");
    }

    private static void openDesk(ServerPlayer player, TileEntityDesk tile) {
        player.containerMenu = new ContainerDesk(1, player.getInventory(), 0, tile);
    }

    private static void apply(ServerPlayer player, BlockPos pos, int[] state) throws Exception {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new C2SGUIInputPacket(C2SGUIInputPacket.Desk_StateSync,
                    new int[]{pos.getX(), pos.getY(), pos.getZ(), state[0], state[1], state[2], state[3]}).encode(buffer);
            C2SGUIInputPacket decoded = new C2SGUIInputPacket(buffer);
            Method handler = C2SGUIInputPacket.class.getDeclaredMethod("handleDeskStateSync", ServerPlayer.class);
            handler.setAccessible(true);
            handler.invoke(decoded, player);
        } finally {
            buffer.release();
        }
    }
}
