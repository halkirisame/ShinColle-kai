package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerFormation;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.utility.TeamHelper;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.network.NetworkDirection;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class FleetShipNameGameTests {
    private FleetShipNameGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void unloadedFleetNameUsesSavedComponentAndMissingRecordClearsName(GameTestHelper helper) {
        int uid = ServerDataManager.getNextShipID();
        ServerDataManager.setNextShipID(uid + 2);
        Component expected = Component.literal("遠方の艦").withStyle(net.minecraft.ChatFormatting.AQUA);
        CompoundTag saved = new CompoundTag();
        saved.putString("CustomName", Component.Serializer.toJson(expected));
        CacheDataShip record = new CacheDataShip(-1, helper.getLevel().dimension(), ID.ShipClass.BBKongou,
                true, -16.5, 64, -0.5, saved);
        ServerDataManager.setShipWorldData(uid, record);
        try {
            CapaTeitoku source = new CapaTeitoku();
            source.setTeamMember(3, 0, uid);
            source.setTeamMember(3, 1, uid + 1);
            source.setTeamSID(3, 0, -1);
            source.setShipSelected(3, 0, true);
            CapaTeitoku target = new CapaTeitoku();
            target.setSyncedShipName(3, 1, uid + 1, Component.literal("old"));
            receive(helper, S2CGUISyncPacket.syncShipsInTeam(source, 3), target,
                    S2CGUISyncPacket.SyncPlayerProp_ShipsInTeam, "readShipsInTeam");
            helper.assertTrue(expected.equals(target.getSyncedShipName(3, 0)),
                    "Unloaded fleet must receive the saved name, including its style");
            helper.assertTrue(target.getSyncedShipName(3, 1) == null && target.getSyncedShipName(3, 2) == null,
                    "Missing and empty slots must have no name, including after replacement");
            helper.assertTrue(target.getTeamMember(3, 0) == uid && target.getTeamSID(3, 0) == -1
                            && target.isShipSelected(3, 0), "Names must not shift the existing slot fields");
        } finally {
            ServerDataManager.removeShipData(uid);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200)
    public static void loadedNameWinsOverBackupAndStaleEntityIdUsesUuid(GameTestHelper helper) {
        Vec3 position = new Vec3(1, 2, 1);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            int uid = ServerDataManager.getNextShipID();
            ServerDataManager.setNextShipID(uid + 2);
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
                ship.moveTo(helper.absoluteVec(position));
                ship.setShipUID(uid);
                ship.setStateMinor(ID.M.NumGrudge, 1000);
                ship.setStateFlag(ID.F.NoFuel, false);
                ship.setInvulnerable(true);
                Component liveName = Component.literal("Live name");
                ship.setCustomName(liveName);
                helper.assertTrue(helper.getLevel().addFreshEntity(ship), "Named ship must enter level");
                ServerDataManager.updateShipID(ship);
                CacheDataShip record = ServerDataManager.getShipWorldData(uid);
                helper.assertTrue(record != null && ServerDataManager.getShipByUID(uid) == ship
                                && ship.getGrudge() > 0 && !ship.getStateFlag(ID.F.NoFuel),
                        "Loaded ship lookup and fuel must be applied");
                Component backupName = Component.literal("Older saved name");
                record.entityNBT.putString("CustomName", Component.Serializer.toJson(backupName));
                CapaTeitoku source = new CapaTeitoku();
                source.setTeamMember(0, 0, uid);
                CapaTeitoku target = new CapaTeitoku();
                for (boolean staleId : new boolean[]{false, true}) {
                    if (staleId) {
                        record.entityID = -1;
                        helper.assertTrue(ServerDataManager.getShipByUID(uid) == null
                                        && helper.getLevel().getEntity(ship.getUUID()) == ship,
                                "UUID fallback must be tested with a stale runtime entity ID");
                    }
                    receive(helper, S2CGUISyncPacket.syncShipsInTeam(source, 0), target,
                            S2CGUISyncPacket.SyncPlayerProp_ShipsInTeam, "readShipsInTeam");
                    helper.assertTrue(ship.getDisplayName().equals(target.getSyncedShipName(0, 0)),
                            "Loaded ship display name must override its older backup");
                }
                CacheDataShip wrongUid = new CacheDataShip(-1, record.dimension, record.classID, false,
                        0, 64, 0, record.entityNBT.copy());
                ServerDataManager.setShipWorldData(uid + 1, wrongUid);
                source.setTeamMember(0, 0, uid + 1);
                receive(helper, S2CGUISyncPacket.syncShipsInTeam(source, 0), target,
                        S2CGUISyncPacket.SyncPlayerProp_ShipsInTeam, "readShipsInTeam");
                helper.assertTrue(backupName.equals(target.getSyncedShipName(0, 0)),
                        "UUID lookup must not use a loaded entity with a different ShipUID");
            } finally {
                ServerDataManager.removeShipData(uid);
                ServerDataManager.removeShipData(uid + 1);
            }
            helper.succeed();
        }, position);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void namesStayBoundToUidsAcrossFullSyncAllSyncAndLocalSwap(GameTestHelper helper) {
        for (boolean full : new boolean[]{false, true}) {
            CapaTeitoku source = new CapaTeitoku();
            source.setSelectTeam(4);
            CapaTeitoku target = new CapaTeitoku();
            for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
                for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                    int uid = 800000 + team * CapaTeitoku.SLOT_NUM + slot;
                    source.setTeamMember(team, slot, slot == 1 ? -1 : uid + 100);
                    target.setTeamMember(team, slot, uid);
                    target.setSyncedShipName(team, slot, uid, Component.literal("Old " + uid));
                }
            }
            receive(helper, full ? S2CGUISyncPacket.syncPlayerFull(source) : S2CGUISyncPacket.syncShipsAll(source),
                    target, full ? S2CGUISyncPacket.SyncPlayerProp : S2CGUISyncPacket.SyncPlayerProp_ShipsAll,
                    full ? "readPlayerProp" : "readShipsAll");
            for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
                for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                    boolean changed = !full || team == 4;
                    helper.assertTrue((target.getSyncedShipName(team, slot) == null) == changed,
                            "UID replacement and empty slots must not expose a previous occupant's name");
                }
            }
        }
        CapaTeitoku target = new CapaTeitoku();
        target.setTeamMember(0, 0, 101);
        target.setTeamMember(0, 1, 102);
        target.setSyncedShipName(0, 0, 101, Component.literal("First"));
        target.setSyncedShipName(0, 1, 102, Component.literal("Second"));
        target.setTeamMember(0, 0, 102);
        target.setTeamMember(0, 1, 101);
        helper.assertTrue(target.getSyncedShipName(0, 0) == null && target.getSyncedShipName(0, 1) == null,
                "Local slot swap must fall back to numbers rather than move or reuse old names");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void namesAreTransientAndFreshCapabilityRequiresNamedSync(GameTestHelper helper) {
        CapaTeitoku source = new CapaTeitoku();
        CompoundTag before;
        for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
            for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                source.setTeamMember(team, slot, 900000 + team * CapaTeitoku.SLOT_NUM + slot);
                source.setTeamSID(team, slot, 10 + slot);
            }
        }
        before = source.serializeNBT();
        for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
            for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                source.setSyncedShipName(team, slot, source.getTeamMember(team, slot), Component.literal("Transient"));
                helper.assertTrue(Component.literal("Transient").equals(source.getSyncedShipName(team, slot)),
                        "Fixture must have a received name before capability recreation");
            }
        }
        helper.assertTrue(before.equals(source.serializeNBT()), "Received names must not change the save format");
        CapaTeitoku loaded = new CapaTeitoku();
        loaded.deserializeNBT(source.serializeNBT());
        CapaTeitoku respawn = new CapaTeitoku();
        respawn.copyFrom(source);
        CapaTeitoku recreated = new CapaTeitoku();
        receive(helper, S2CGUISyncPacket.syncPlayerFull(source), recreated,
                S2CGUISyncPacket.SyncPlayerProp, "readPlayerProp");
        receive(helper, S2CGUISyncPacket.syncShipsAll(source), recreated,
                S2CGUISyncPacket.SyncPlayerProp_ShipsAll, "readShipsAll");
        for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
            for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                helper.assertTrue(loaded.getSyncedShipName(team, slot) == null
                                && respawn.getSyncedShipName(team, slot) == null,
                        "Login and respawn must start with empty name snapshots");
                helper.assertTrue(recreated.getTeamMember(team, slot) == source.getTeamMember(team, slot)
                                && recreated.getSyncedShipName(team, slot) == null,
                        "Full and all sync must restore UIDs without names in a fresh capability");
            }
        }
        int uid = source.getTeamMember(0, 0);
        helper.assertTrue(ServerDataManager.getShipWorldData(uid) == null, "Fixture UID must have no existing record");
        Component resent = Component.literal("Re-sent");
        CompoundTag saved = new CompoundTag();
        saved.putString("CustomName", Component.Serializer.toJson(resent));
        ServerDataManager.setShipWorldData(uid, new CacheDataShip(-1, helper.getLevel().dimension(),
                ID.ShipClass.BBKongou, true, 0, 64, 0, saved));
        try {
            receive(helper, S2CGUISyncPacket.syncShipsInTeam(source, 0), recreated,
                    S2CGUISyncPacket.SyncPlayerProp_ShipsInTeam, "readShipsInTeam");
            helper.assertTrue(resent.equals(recreated.getSyncedShipName(0, 0)),
                    "Named team sync must repopulate the fresh capability from the server record");
        } finally {
            ServerDataManager.removeShipData(uid);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void malformedSavedCustomNameFallsBackToShipType(GameTestHelper helper) {
        CompoundTag nbt = new CompoundTag();
        CacheDataShip record = new CacheDataShip(-1, helper.getLevel().dimension(), ID.ShipClass.BBKongou,
                true, 0, 64, 0, nbt);
        Component expected = Component.translatable(ShipSpawnEgg.getEntityTypeForClass(record.classID).getDescriptionId());
        helper.assertTrue(expected.equals(record.savedName()), "Missing custom name must use the translated ship type");
        nbt.putString("CustomName", "{invalid json");
        helper.assertTrue(expected.equals(record.savedName()), "Malformed external name must fall back safely");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void openingFormationSendsFullThenNamedTeamWithoutLoadedShip(GameTestHelper helper) {
        ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "fleet_names"));
        player.closeContainer();
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        helper.assertTrue(capa != null, "Formation player must have a capability");
        capa.setSelectTeam(4);
        int uid = ServerDataManager.getNextShipID();
        ServerDataManager.setNextShipID(uid + 1);
        CompoundTag nbt = new CompoundTag();
        nbt.putString("CustomName", Component.Serializer.toJson(Component.literal("Distant")));
        ServerDataManager.setShipWorldData(uid, new CacheDataShip(-1, helper.getLevel().dimension(),
                ID.ShipClass.BBKongou, true, 0, 64, 0, nbt));
        capa.setTeamMember(4, 0, uid);
        TeamHelper.updateTeamList(player, capa);
        ServerGamePacketListenerImpl previous = player.connection;
        FormationPackets packets = new FormationPackets(capa);
        player.connection = new ServerGamePacketListenerImpl(player.getServer(), packets, player);
        try {
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));
            PointerSingleModeGameTests.invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.OpenItemGUI,
                    new int[]{player.getId(), 0, 0}), "handleOpenItemGUI", player);
            helper.assertTrue(player.containerMenu instanceof ContainerFormation,
                    "The real pointer entry must open formation");
            helper.assertTrue(packets.order.equals(List.of(1, 2)),
                    "Opening must send full then named team; received order: " + packets.order);
        } finally {
            player.closeContainer();
            player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
            player.connection = previous;
            ServerDataManager.removeShipData(uid);
        }
        helper.succeed();
    }

    private static final class FormationPackets extends Connection {
        private final ClientboundCustomPayloadPacket full;
        private final ClientboundCustomPayloadPacket team;
        private final List<Integer> order = new ArrayList<>();

        private FormationPackets(CapaTeitoku capa) {
            super(PacketFlow.CLIENTBOUND);
            full = (ClientboundCustomPayloadPacket) ModNetworking.CHANNEL.toVanillaPacket(
                    S2CGUISyncPacket.syncPlayerFull(capa), NetworkDirection.PLAY_TO_CLIENT);
            team = (ClientboundCustomPayloadPacket) ModNetworking.CHANNEL.toVanillaPacket(
                    S2CGUISyncPacket.syncShipsInTeam(capa, capa.getSelectTeam()), NetworkDirection.PLAY_TO_CLIENT);
        }

        @Override
        public void send(Packet<?> packet) {
            if (packet instanceof ClientboundCustomPayloadPacket payload) {
                if (payload.getIdentifier().equals(full.getIdentifier()) && payload.getData().equals(full.getData())) {
                    order.add(1);
                } else if (payload.getIdentifier().equals(team.getIdentifier()) && payload.getData().equals(team.getData())) {
                    order.add(2);
                }
            }
        }

        @Override
        public void send(Packet<?> packet, PacketSendListener listener) {
            send(packet);
        }
    }

    private static void receive(GameTestHelper helper, S2CGUISyncPacket packet, CapaTeitoku target,
                                byte expectedType, String reader) {
        FriendlyByteBuf wire = new FriendlyByteBuf(Unpooled.buffer());
        FriendlyByteBuf forwarded = new FriendlyByteBuf(Unpooled.buffer());
        FriendlyByteBuf payload = null;
        try {
            packet.encode(wire);
            new S2CGUISyncPacket(wire).encode(forwarded);
            helper.assertTrue(!wire.isReadable() && forwarded.readByte() == expectedType,
                    "Product envelope decoder must consume the packet and retain its type");
            int length = forwarded.readVarInt();
            payload = new FriendlyByteBuf(Unpooled.wrappedBuffer(forwarded.readByteArray(length)));
            Method method = S2CGUISyncPacket.class.getDeclaredMethod(reader, FriendlyByteBuf.class, CapaTeitoku.class);
            method.setAccessible(true);
            method.invoke(null, payload, target);
            helper.assertTrue(!payload.isReadable() && !forwarded.isReadable(),
                    "Product fleet reader must consume every byte");
        } catch (ReflectiveOperationException error) {
            throw new GameTestAssertException("Cannot invoke fleet reader: " + error);
        } finally {
            if (payload != null) payload.release();
            forwarded.release();
            wire.release();
        }
    }
}
