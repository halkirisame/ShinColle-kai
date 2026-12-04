package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerDesk;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.tileentity.TileEntityDesk;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * The desk GUI commands are only reachable from the desk menu. Without that gate a
 * client could send them while standing anywhere in the world, or point the state
 * packet at somebody else's desk block.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DeskMenuAuthorizationGameTests {

    private DeskMenuAuthorizationGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void deskTeamCommandsRequireTheOpenDesk(GameTestHelper helper) throws Exception {
        BlockPos pos = helper.absolutePos(new BlockPos(1, 2, 1));
        helper.getLevel().setBlock(pos, ModBlocks.DESK.get().defaultBlockState(), 3);
        TileEntityDesk tile = (TileEntityDesk) helper.getLevel().getBlockEntity(pos);
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "desk_team"));
        player.moveTo(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        helper.assertTrue(capa != null, "Desk player must have a capability");
        int teamId = 7301;
        capa.setPlayerUID(teamId);
        try (GameTestPacketCapture capture = GameTestPacketCapture.open(player)) {
            player.containerMenu = player.inventoryMenu;
            invoke(new C2SGUIInputPacket(C2SGUIInputPacket.Desk_Create, new int[0], "DeskTeam"),
                    "handleDeskCreate", player);
            helper.assertTrue(ServerDataManager.getTeamData(teamId) == null
                            && capture.modPacketCount() == 0,
                    "A desk command without the desk menu must be dropped silently");

            player.containerMenu = new ContainerDesk(1, player.getInventory(), 0, tile);
            invoke(new C2SGUIInputPacket(C2SGUIInputPacket.Desk_Create, new int[0], "DeskTeam"),
                    "handleDeskCreate", player);
            helper.assertTrue(ServerDataManager.getTeamData(teamId) != null,
                    "The same command must work while the desk menu is open");
            helper.assertTrue(capture.modPacketCount() > 0,
                    "An accepted desk command must answer its sender");
        } finally {
            ServerDataManager.removeTeamData(teamId);
            player.containerMenu = player.inventoryMenu;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void deskStateSyncWritesOnlyTheOpenDesk(GameTestHelper helper) throws Exception {
        BlockPos openPos = helper.absolutePos(new BlockPos(1, 2, 1));
        BlockPos otherPos = helper.absolutePos(new BlockPos(4, 2, 1));
        helper.getLevel().setBlock(openPos, ModBlocks.DESK.get().defaultBlockState(), 3);
        helper.getLevel().setBlock(otherPos, ModBlocks.DESK.get().defaultBlockState(), 3);
        TileEntityDesk open = (TileEntityDesk) helper.getLevel().getBlockEntity(openPos);
        TileEntityDesk other = (TileEntityDesk) helper.getLevel().getBlockEntity(otherPos);
        helper.assertTrue(open != null && other != null, "Both desk blocks must exist");
        other.setGuiFunc(1);
        other.setBookChap(2);
        other.setBookPage(3);
        other.setRadarZoomLv(1);

        FakePlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "desk_state"));
        player.moveTo(openPos.getX() + 0.5D, openPos.getY() + 0.5D, openPos.getZ() + 0.5D);

        player.containerMenu = player.inventoryMenu;
        apply(player, otherPos, new int[]{4, 3, 2, 2});
        helper.assertTrue(other.getGuiFunc() == 1 && other.getBookChap() == 2
                        && other.getBookPage() == 3 && other.getRadarZoomLv() == 1,
                "State without the desk menu must not reach any desk");

        player.containerMenu = new ContainerDesk(1, player.getInventory(), 0, open);
        apply(player, otherPos, new int[]{4, 3, 2, 2});
        helper.assertTrue(open.getGuiFunc() == 4 && open.getBookChap() == 3
                        && open.getBookPage() == 2 && open.getRadarZoomLv() == 2,
                "The open desk must receive the state");
        helper.assertTrue(other.getGuiFunc() == 1 && other.getBookChap() == 2
                        && other.getBookPage() == 3 && other.getRadarZoomLv() == 1,
                "Coordinates in the packet must not let the sender write another desk");

        player.containerMenu = player.inventoryMenu;
        apply(player, openPos, new int[]{0, 0, 0, 0});
        helper.assertTrue(open.getGuiFunc() == 4 && open.getBookChap() == 3,
                "Closing the desk must stop the state from being written");
        helper.succeed();
    }

    private static void apply(ServerPlayer player, BlockPos pos, int[] state) throws Exception {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new C2SGUIInputPacket(C2SGUIInputPacket.Desk_StateSync,
                    new int[]{pos.getX(), pos.getY(), pos.getZ(), state[0], state[1], state[2], state[3]})
                    .encode(buffer);
            C2SGUIInputPacket decoded = new C2SGUIInputPacket(buffer);
            invoke(decoded, "handleDeskStateSync", player);
        } finally {
            buffer.release();
        }
    }

    private static void invoke(C2SGUIInputPacket packet, String methodName, ServerPlayer player) throws Exception {
        Method handler = C2SGUIInputPacket.class.getDeclaredMethod(methodName, ServerPlayer.class);
        handler.setAccessible(true);
        handler.invoke(packet, player);
    }
}
