package com.lulan.shincolle.client.network;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.GuiDesk;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.PacketHelper;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Applies {@link S2CGUISyncPacket} payloads to client caches and open screens.
 * <p>
 * Only referenced from the packet's {@code DistExecutor} supplier.
 */
public final class ClientGuiSyncHandler {

    private ClientGuiSyncHandler() {
    }

    public static void handle(S2CGUISyncPacket msg) {
        byte type = msg.getType();
        byte[] payload = msg.getPayload();
        if (payload.length == 0) {
            return;
        }

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));
        try {
            switch (type) {
                // tile entity syncs
                case S2CGUISyncPacket.TileSmallSY:
                case S2CGUISyncPacket.TileLargeSY:
                case S2CGUISyncPacket.TileDesk:
                case S2CGUISyncPacket.TileVolCore:
                case S2CGUISyncPacket.TileWaypoint:
                case S2CGUISyncPacket.TileCrane:
                    handleTileSync(type, buf);
                    break;

                // player capability syncs
                case S2CGUISyncPacket.SyncPlayerProp:
                    handleSyncPlayerProp(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_Misc:
                    handleSyncPlayerMisc(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_Formation:
                    handleSyncFormation(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_UnitName:
                    handleSyncUnitName(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_ShipsAll:
                    handleSyncShipsAll(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_ShipsInTeam:
                    handleSyncShipsInTeam(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_ColledShip:
                case S2CGUISyncPacket.SyncPlayerProp_ColledEquip:
                case S2CGUISyncPacket.SyncGUI_ShipList:
                    handleSyncIntList(type, buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_TargetClass:
                    handleSyncTargetClass(buf);
                    break;
                case S2CGUISyncPacket.SyncPlayerProp_TeamData:
                    handleSyncTeamData(buf);
                    break;

                // flags
                case S2CGUISyncPacket.FlagInitSID:
                case S2CGUISyncPacket.FlagShowPlayerSkill:
                    handleSyncFlag(type, buf);
                    break;

                // GUI syncs
                case S2CGUISyncPacket.SyncGUI_ShipInv:
                    handleSyncShipInv(buf);
                    break;
                case S2CGUISyncPacket.SyncGUI_EntityItemList:
                    handleSyncEntityItemList(buf);
                    break;

                default:
                    LogHelper.debug("S2CGUISyncPacket: unknown type=" + type);
                    break;
            }
        } catch (Exception e) {
            LogHelper.debug("S2CGUISyncPacket: handler error type=" + type
                    + " err=" + e.getMessage());
        } finally {
            buf.release();
        }
    }

    private static CapaTeitoku getClientCapa() {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return null;
        }
        return player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
    }

    private static List<Integer> buildFallbackKnownTeamIds(CapaTeitoku capa,
                                                           List<Integer> allyList, List<Integer> banList) {
        List<Integer> known = new ArrayList<>();

        if (capa != null && capa.getPlayerUID() > 0) {
            known.add(capa.getPlayerUID());
        }

        if (allyList != null) {
            for (Integer tid : allyList) {
                if (tid != null && tid > 0 && !known.contains(tid)) {
                    known.add(tid);
                }
            }
        }

        if (banList != null) {
            for (Integer tid : banList) {
                if (tid != null && tid > 0 && !known.contains(tid)) {
                    known.add(tid);
                }
            }
        }

        Collections.sort(known);
        return known;
    }

    private static void handleTileSync(byte type, FriendlyByteBuf buf) {
        // Tile entity GUI data sync - log the received payload
        // Full tile entity field sync will be implemented when tile entities
        // have per-type power/progress fields (e.g., build progress, fuel remaining)
        LogHelper.debug("S2CGUISyncPacket: tile sync type=" + type + " payload=" + buf.readableBytes() + " bytes");
    }

    private static void handleSyncPlayerProp(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        S2CGUISyncPacket.readPlayerProp(buf, capa);
    }

    private static void handleSyncPlayerMisc(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        S2CGUISyncPacket.readPlayerMisc(buf, capa);
    }

    private static void handleSyncFormation(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        for (int i = 0; i < CapaTeitoku.TEAM_NUM; i++) {
            capa.setFormatID(i, buf.readByte());
        }
    }

    private static void handleSyncUnitName(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        List<String> names = PacketHelper.readStringList(buf);
        for (int i = 0; i < Math.min(names.size(), CapaTeitoku.TEAM_NUM); i++) {
            String name = names.get(i);
            capa.setUnitName(i, (name != null && !name.trim().isEmpty()) ? name : "");
        }
    }

    private static void handleSyncShipsAll(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        S2CGUISyncPacket.readShipsAll(buf, capa);
    }

    private static void handleSyncShipsInTeam(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }

        S2CGUISyncPacket.readShipsInTeam(buf, capa);
    }

    private static void handleSyncTargetClass(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }
        capa.setTargetClassNames(PacketHelper.readStringList(buf));
        if (Minecraft.getInstance().screen instanceof GuiDesk desk) {
            desk.updateTargetClassList();
        }
    }

    private static void handleSyncTeamData(FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }
        // TeamData format: team name (string), ally list (int list), ban list (int
        // list), known team id list (int list)
        String teamName = PacketHelper.readNullableString(buf);
        List<Integer> allyList = PacketHelper.readIntList(buf);
        List<Integer> banList = PacketHelper.readIntList(buf);
        List<Integer> knownTeamIds = buf.readableBytes() > 0
                ? PacketHelper.readIntList(buf)
                : buildFallbackKnownTeamIds(capa, allyList, banList);
        capa.setTeamName(teamName != null ? teamName : "");
        capa.setAllyList(allyList);
        capa.setBanList(banList);
        capa.setKnownTeamIds(knownTeamIds);
    }

    private static void handleSyncIntList(byte type, FriendlyByteBuf buf) {
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }
        List<Integer> list = PacketHelper.readIntList(buf);
        switch (type) {
            case S2CGUISyncPacket.SyncPlayerProp_ColledShip:
                capa.setColledShipList(list);
                break;
            case S2CGUISyncPacket.SyncPlayerProp_ColledEquip:
                capa.setColledEquipList(list);
                break;
            case S2CGUISyncPacket.SyncGUI_ShipList:
                capa.setShipList(list);
                break;
            default:
                LogHelper.debug("S2CGUISyncPacket: unhandled int list type=" + type);
                break;
        }
    }

    private static void handleSyncFlag(byte type, FriendlyByteBuf buf) {
        boolean value = buf.readBoolean();
        CapaTeitoku capa = getClientCapa();
        if (capa == null) {
            return;
        }
        switch (type) {
            case S2CGUISyncPacket.FlagInitSID:
                capa.setInitSID(value);
                break;
            case S2CGUISyncPacket.FlagShowPlayerSkill:
                capa.setShowPlayerSkill(value);
                break;
            default:
                break;
        }
    }

    private static void handleSyncShipInv(FriendlyByteBuf buf) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        int entityId = buf.readInt();
        int kills = buf.readInt();
        int grudge = buf.readInt();
        int ammoLight = buf.readInt();
        int ammoHeavy = buf.readInt();
        int invPage = buf.readInt();

        Entity entity = level.getEntity(entityId);
        if (entity instanceof BasicEntityShip ship) {
            ship.setStateMinor(ID.M.Kills, kills);
            ship.setStateMinor(ID.M.NumGrudge, grudge);
            ship.setStateMinor(ID.M.NumAmmoLight, ammoLight);
            ship.setStateMinor(ID.M.NumAmmoHeavy, ammoHeavy);
            ship.getCapaShipInventory().setInventoryPage(invPage);
        }
    }

    private static void handleSyncEntityItemList(FriendlyByteBuf buf) {
        float[] items = PacketHelper.readFloatArray(buf);
        CapaTeitoku capa = getClientCapa();
        if (capa != null) {
            capa.setEntityItemList(items);
        }
    }
}
