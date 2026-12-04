package com.lulan.shincolle.client.network;

import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipAttrs;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.IShipOwner;
import com.lulan.shincolle.entity.IShipProjectile;
import com.lulan.shincolle.network.S2CEntitySyncPacket;
import com.lulan.shincolle.network.ShipAttributeSyncV2Codec;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.unitclass.AttrsAdv;
import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.PacketHelper;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Applies {@link S2CEntitySyncPacket} sub-types on the client copy of an entity.
 * <p>
 * Only referenced from the packet's {@code DistExecutor} supplier.
 */
public final class ClientEntitySyncHandler {

    private static final Set<String> REPORTED_ATTRIBUTE_SYNC_ERRORS = ConcurrentHashMap.newKeySet();
    private static final Set<String> REPORTED_PACKET_DECODE_ERRORS = ConcurrentHashMap.newKeySet();

    private ClientEntitySyncHandler() {
    }

    public static void handle(S2CEntitySyncPacket msg) {
        if (msg.decodeError() != null) {
            reportPacketDecodeError(msg.decodeError());
            return;
        }
        byte type = msg.getType();
        int entityId = msg.getEntityId();
        byte[] payload = msg.getPayload();
        if (payload.length == 0 && type != S2CEntitySyncPacket.SyncEntity_PlayerUID) {
            return;
        }

        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }

        Entity entity = (entityId >= 0) ? level.getEntity(entityId) : null;

        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));
        try {
            switch (type) {
                case S2CEntitySyncPacket.SyncShip_Definition:
                    if (entity instanceof com.lulan.shincolle.shipdata.DefinitionBackedShip ship) {
                        ship.definitionState().receive(buf.readUtf(64), buf.readVarLong(), buf.readBoolean());
                        var individual = new com.lulan.shincolle.shipdata.ShipIndividual.Presentation(buf.readUtf(128),
                                buf.readEnum(com.lulan.shincolle.shipdata.HostileVariants.Rarity.class),
                                buf.readUtf(128), buf.readBoolean());
                        if (entity instanceof com.lulan.shincolle.entity.GenericHostileShipEntity hostile) {
                            hostile.receiveIndividualPresentation(individual);
                        } else if (entity instanceof com.lulan.shincolle.entity.GenericShipEntity friendly) {
                            friendly.receiveIndividualPresentation(individual);
                        }
                        entity.refreshDimensions();
                        if (entity instanceof IShipEmotion emotion) {
                            emotion.setStateMinor(ID.M.ShipType, ship.definitionState().shipType(true));
                        }
                    }
                    break;
                case S2CEntitySyncPacket.SyncShip_HeldItems:
                    if (entity instanceof BasicEntityShip ship) {
                        S2CEntitySyncPacket.readHeldItems(buf, ship);
                    }
                    break;
                case S2CEntitySyncPacket.SyncShip_AllMisc:
                    handleSyncAllMisc(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Emo:
                case S2CEntitySyncPacket.SyncEntity_Emo:
                    handleSyncEmotion(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Flag:
                    handleSyncFlags(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Minor:
                    handleSyncMinor(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Formation:
                    handleSyncFormation(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Guard:
                    handleSyncGuard(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_ID:
                    handleSyncID(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Scale:
                    handleSyncScale(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Timer:
                    handleSyncTimer(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Attrs:
                    handleSyncAttrs(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Buffmap:
                    handleSyncBuffmap(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_UnitName:
                    handleSyncUnitName(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncShip_Riders:
                    handleSyncRiders(entity, buf, level);
                    break;
                case S2CEntitySyncPacket.SyncProjectile:
                    handleSyncProjectile(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncEntity_PosRot:
                    handleSyncPosRot(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncEntity_Rot:
                    handleSyncRot(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncEntity_Motion:
                    handleSyncMotion(entity, buf);
                    break;
                case S2CEntitySyncPacket.SyncEntity_PlayerUID:
                    handleSyncPlayerUID(buf, level);
                    break;
                default:
                    LogHelper.debug("S2CEntitySyncPacket: unknown type=" + type);
                    break;
            }
        } catch (Exception e) {
            if (type == S2CEntitySyncPacket.SyncShip_Attrs) {
                reportAttributeSyncError(e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage());
            } else {
                LogHelper.debug("S2CEntitySyncPacket: handler error type=" + type
                        + " eid=" + entityId + " err=" + e.getMessage());
            }
        } finally {
            buf.release();
        }
    }

    private static void handleSyncAllMisc(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateMinor(ID.M.ShipLevel, buf.readInt());
        ship.setStateMinor(ID.M.Kills, buf.readInt());
        ship.setStateMinor(ID.M.ExpCurrent, buf.readInt());
        ship.setStateMinor(ID.M.NumAmmoLight, buf.readInt());
        ship.setStateMinor(ID.M.NumAmmoHeavy, buf.readInt());
        ship.setStateMinor(ID.M.NumGrudge, buf.readInt());
        ship.setStateMinor(ID.M.NumAirLight, buf.readInt());
        ship.setStateMinor(ID.M.NumAirHeavy, buf.readInt());
        ship.setStateMinor(ID.M.FollowMin, buf.readInt());
        ship.setStateMinor(ID.M.FollowMax, buf.readInt());
        ship.setStateMinor(ID.M.FleeHP, buf.readInt());
        ship.setStateMinor(ID.M.GuardX, buf.readInt());
        ship.setStateMinor(ID.M.GuardY, buf.readInt());
        ship.setStateMinor(ID.M.GuardZ, buf.readInt());
        ship.setStateMinor(ID.M.GuardDim, buf.readInt());
        ship.setStateMinor(ID.M.GuardID, buf.readInt());
        ship.setStateMinor(ID.M.GuardType, buf.readInt());
        S2CEntitySyncPacket.readGuardMetadata(buf, ship);
        ship.setStateMinor(ID.M.PlayerUID, buf.readInt());
        ship.setStateMinor(ID.M.ShipUID, buf.readInt());
        ship.setStateMinor(ID.M.PlayerEID, buf.readInt());
        ship.setStateMinor(ID.M.FormatType, buf.readInt());
        ship.setStateMinor(ID.M.FormatPos, buf.readInt());
        ship.setStateMinor(ID.M.Morale, buf.readInt());
        ship.setStateMinor(ID.M.DrumState, buf.readInt());
        ship.setStateMinor(ID.M.LevelChunkLoader, buf.readInt());
        ship.setStateMinor(ID.M.LevelFlare, buf.readInt());
        ship.setStateMinor(ID.M.LevelSearchlight, buf.readInt());
        ship.setStateMinor(ID.M.WpStay, buf.readInt());
        ship.setStateMinor(ID.M.UseCombatRation, buf.readInt());
        ship.setStateTimer(ID.T.CraneTime, buf.readInt());
        ship.setStateMinor(ID.M.SensBody, buf.readInt());
        ship.setStateMinor(ID.M.NumState, buf.readInt());
        ship.setStateMinor(ID.M.Task, buf.readInt());
        ship.setStateMinor(ID.M.TaskSide, buf.readInt());

        ship.setStateEmotion(ID.S.State, buf.readInt(), false);
        ship.setStateEmotion(ID.S.HPState, buf.readInt(), false);
        ship.setStateEmotion(ID.S.Emotion, buf.readInt(), false);
        ship.setStateEmotion(ID.S.Emotion4, buf.readInt(), false);
        ship.setStateEmotion(ID.S.Phase, buf.readInt(), false);

        ship.setStateFlag(ID.F.CanFloatUp, buf.readBoolean());
        ship.setStateFlag(ID.F.IsMarried, buf.readBoolean());
        ship.setStateFlag(ID.F.NoFuel, buf.readBoolean());
        ship.setStateFlag(ID.F.UseMelee, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAmmoLight, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAmmoHeavy, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAirLight, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAirHeavy, buf.readBoolean());
        ship.setStateFlag(ID.F.UseRingEffect, buf.readBoolean());
        ship.setStateFlag(ID.F.OnSightChase, buf.readBoolean());
        ship.setStateFlag(ID.F.PVPFirst, buf.readBoolean());
        ship.setStateFlag(ID.F.AntiAir, buf.readBoolean());
        ship.setStateFlag(ID.F.AntiSS, buf.readBoolean());
        ship.setStateFlag(ID.F.PassiveAI, buf.readBoolean());
        ship.setStateFlag(ID.F.TimeKeeper, buf.readBoolean());
        ship.setStateFlag(ID.F.PickItem, buf.readBoolean());
        ship.setStateFlag(ID.F.CanPickItem, buf.readBoolean());
        ship.setStateFlag(ID.F.ShowHeldItem, buf.readBoolean());
        ship.setStateFlag(ID.F.AutoPump, buf.readBoolean());
        ship.setStateFlag(ID.F.RetaliatePlayer, buf.readBoolean());
        ship.setTextureID(buf.readInt());
        S2CEntitySyncPacket.readHeldItems(buf, ship);
    }

    private static void handleSyncEmotion(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof IShipEmotion emo)) {
            return;
        }

        emo.setStateEmotion(ID.S.State, buf.readInt(), false);
        emo.setStateEmotion(ID.S.HPState, buf.readInt(), false);
        emo.setStateEmotion(ID.S.Emotion, buf.readInt(), false);
        emo.setStateEmotion(ID.S.Emotion4, buf.readInt(), false);
        emo.setStateEmotion(ID.S.Phase, buf.readInt(), false);
        emo.setStateFlag(ID.F.NoFuel, buf.readBoolean());
        emo.setEntitySit(buf.readBoolean());
    }

    private static void handleSyncFlags(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateFlag(ID.F.CanFloatUp, buf.readBoolean());
        ship.setStateFlag(ID.F.IsMarried, buf.readBoolean());
        ship.setStateFlag(ID.F.NoFuel, buf.readBoolean());
        ship.setStateFlag(ID.F.UseMelee, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAmmoLight, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAmmoHeavy, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAirLight, buf.readBoolean());
        ship.setStateFlag(ID.F.UseAirHeavy, buf.readBoolean());
        ship.setStateFlag(ID.F.UseRingEffect, buf.readBoolean());
        ship.setStateFlag(ID.F.OnSightChase, buf.readBoolean());
        ship.setStateFlag(ID.F.PVPFirst, buf.readBoolean());
        ship.setStateFlag(ID.F.AntiAir, buf.readBoolean());
        ship.setStateFlag(ID.F.AntiSS, buf.readBoolean());
        ship.setStateFlag(ID.F.PassiveAI, buf.readBoolean());
        ship.setStateFlag(ID.F.TimeKeeper, buf.readBoolean());
        ship.setStateFlag(ID.F.PickItem, buf.readBoolean());
        ship.setStateFlag(ID.F.CanPickItem, buf.readBoolean());
        ship.setStateFlag(ID.F.ShowHeldItem, buf.readBoolean());
        ship.setStateFlag(ID.F.AutoPump, buf.readBoolean());
        ship.setStateFlag(ID.F.RetaliatePlayer, buf.readBoolean());
    }

    private static void handleSyncMinor(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateMinor(ID.M.ShipLevel, buf.readInt());
        ship.setStateMinor(ID.M.Kills, buf.readInt());
        ship.setStateMinor(ID.M.ExpCurrent, buf.readInt());
        ship.setStateMinor(ID.M.NumAmmoLight, buf.readInt());
        ship.setStateMinor(ID.M.NumAmmoHeavy, buf.readInt());
        ship.setStateMinor(ID.M.NumGrudge, buf.readInt());
        ship.setStateMinor(ID.M.NumAirLight, buf.readInt());
        ship.setStateMinor(ID.M.NumAirHeavy, buf.readInt());
        ship.setStateMinor(ID.M.FollowMin, buf.readInt());
        ship.setStateMinor(ID.M.FollowMax, buf.readInt());
        ship.setStateMinor(ID.M.FleeHP, buf.readInt());
        ship.setStateMinor(ID.M.GuardX, buf.readInt());
        ship.setStateMinor(ID.M.GuardY, buf.readInt());
        ship.setStateMinor(ID.M.GuardZ, buf.readInt());
        ship.setStateMinor(ID.M.GuardDim, buf.readInt());
        ship.setStateMinor(ID.M.GuardID, buf.readInt());
        ship.setStateMinor(ID.M.GuardType, buf.readInt());
        S2CEntitySyncPacket.readGuardMetadata(buf, ship);
        ship.setStateMinor(ID.M.PlayerUID, buf.readInt());
        ship.setStateMinor(ID.M.ShipUID, buf.readInt());
        ship.setStateMinor(ID.M.PlayerEID, buf.readInt());
        ship.setStateMinor(ID.M.FormatType, buf.readInt());
        ship.setStateMinor(ID.M.FormatPos, buf.readInt());
        ship.setStateMinor(ID.M.Morale, buf.readInt());
        ship.setStateMinor(ID.M.DrumState, buf.readInt());
        ship.setStateMinor(ID.M.LevelChunkLoader, buf.readInt());
        ship.setStateMinor(ID.M.LevelFlare, buf.readInt());
        ship.setStateMinor(ID.M.LevelSearchlight, buf.readInt());
        ship.setStateMinor(ID.M.WpStay, buf.readInt());
        ship.setStateMinor(ID.M.UseCombatRation, buf.readInt());
        ship.setStateMinor(ID.M.SensBody, buf.readInt());
    }

    private static void handleSyncFormation(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateMinor(ID.M.GuardX, buf.readInt());
        ship.setStateMinor(ID.M.GuardY, buf.readInt());
        ship.setStateMinor(ID.M.GuardZ, buf.readInt());
        ship.setStateMinor(ID.M.GuardDim, buf.readInt());
        ship.setStateMinor(ID.M.GuardType, buf.readInt());
        S2CEntitySyncPacket.readGuardMetadata(buf, ship);
        ship.setStateMinor(ID.M.FormatType, buf.readInt());
        ship.setStateMinor(ID.M.FormatPos, buf.readInt());
        float minMOV = buf.readFloat();
        if (ship.getAttrs() instanceof AttrsAdv adv) {
            adv.setMinMOV(minMOV);
        }
    }

    private static void handleSyncGuard(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateMinor(ID.M.GuardX, buf.readInt());
        ship.setStateMinor(ID.M.GuardY, buf.readInt());
        ship.setStateMinor(ID.M.GuardZ, buf.readInt());
        ship.setStateMinor(ID.M.GuardDim, buf.readInt());
        ship.setStateMinor(ID.M.GuardID, buf.readInt());
        ship.setStateMinor(ID.M.GuardType, buf.readInt());
        S2CEntitySyncPacket.readGuardMetadata(buf, ship);
    }

    private static void handleSyncID(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }

        ship.setStateMinor(ID.M.PlayerUID, buf.readInt());
        ship.setStateMinor(ID.M.ShipUID, buf.readInt());
        ship.setStateMinor(ID.M.PlayerEID, buf.readInt());
    }

    private static void handleSyncScale(Entity entity, FriendlyByteBuf buf) {
        if (entity instanceof IShipEmotion emo) {
            emo.setScaleLevel(buf.readInt());
        }
    }

    private static void handleSyncTimer(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }
        ship.setStateTimer(ID.T.CraneTime, buf.readInt());
    }

    private static void handleSyncAttrs(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof IShipAttrs ship)) {
            return;
        }
        if (!(ship.getAttrs() instanceof AttrsAdv attrs)) {
            return;
        }

        ShipAttributeSyncV2Codec.decode(buf).applyTo(attrs);
    }

    private static void handleSyncBuffmap(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }
        Map<Integer, Integer> map = PacketHelper.readIntMap(buf);
        ship.setBuffMap(new HashMap<>(map));
    }

    private static void handleSyncUnitName(Entity entity, FriendlyByteBuf buf) {
        if (!(entity instanceof BasicEntityShip ship)) {
            return;
        }
        ship.unitNames = new ArrayList<>(PacketHelper.readStringList(buf));
    }

    private static void handleSyncRiders(Entity entity, FriendlyByteBuf buf, Level level) {
        if (entity == null) {
            return;
        }

        int riderCount = buf.readInt();
        for (int i = 0; i < riderCount; i++) {
            int riderId = buf.readInt();
            Entity rider = level.getEntity(riderId);
            if (rider != null) {
                rider.startRiding(entity, true);
            }
        }

        int hostId = buf.readInt();
        if (entity instanceof BasicEntityMount mount && hostId > 0) {
            Entity host = level.getEntity(hostId);
            LogHelper.diag("DIAG: mount host sync received mount=" + mount.getId()
                    + " host=" + hostId + " hostPresent=" + (host != null));
            if (host instanceof BasicEntityShip hostShip) {
                mount.setHost(hostShip);
            } else {
                mount.setClientHostId(hostId);
            }
            if (riderCount > 1) {
                mount.setStateEmotion(ID.S.Emotion, 1, false);
            }
        }

        int vehicleId = buf.readInt();
        if (vehicleId > 0) {
            Entity vehicle = level.getEntity(vehicleId);
            if (vehicle != null) {
                entity.startRiding(vehicle, true);
            }
        } else {
            entity.stopRiding();
        }
    }

    private static void handleSyncProjectile(Entity entity, FriendlyByteBuf buf) {
        if (entity instanceof IShipProjectile proj) {
            proj.setProjectileType(buf.readInt());
        }
    }

    private static void handleSyncPosRot(Entity entity, FriendlyByteBuf buf) {
        if (entity == null) {
            return;
        }

        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        float yaw = buf.readFloat();
        float pitch = buf.readFloat();
        float bodyYaw = buf.readFloat();
        float headYaw = buf.readFloat();

        entity.setPos(x, y, z);
        entity.setYRot(yaw);
        entity.setXRot(pitch);
        if (entity instanceof LivingEntity living) {
            living.yBodyRot = bodyYaw;
            living.yHeadRot = headYaw;
        }
    }

    private static void handleSyncRot(Entity entity, FriendlyByteBuf buf) {
        if (entity == null) {
            return;
        }

        float headYaw = buf.readFloat();
        float yaw = buf.readFloat();
        float pitch = buf.readFloat();

        entity.setYRot(yaw);
        entity.setXRot(pitch);
        if (entity instanceof LivingEntity living) {
            living.yHeadRot = headYaw;
        }

        if (entity.getVehicle() instanceof BasicEntityMount mount) {
            mount.yHeadRot = headYaw;
            mount.setYRot(yaw);
            mount.setXRot(pitch);
        }

        for (Entity rider : entity.getPassengers()) {
            rider.setYRot(headYaw);
            rider.setXRot(pitch);
            if (rider instanceof LivingEntity living) {
                living.yHeadRot = headYaw;
            }
        }
    }

    private static void handleSyncMotion(Entity entity, FriendlyByteBuf buf) {
        if (entity == null) {
            return;
        }
        float mx = buf.readFloat();
        float my = buf.readFloat();
        float mz = buf.readFloat();
        entity.setDeltaMovement(mx, my, mz);
    }

    private static void handleSyncPlayerUID(FriendlyByteBuf buf, Level level) {
        int id0 = buf.readInt();
        int id1 = buf.readInt();
        int id2 = buf.readInt();
        int uid = buf.readInt();

        if (id1 == -1) {
            Entity ent = level.getEntity(id0);
            if (ent instanceof IShipOwner owner) {
                owner.setPlayerUID(uid);
            }
        } else {
            // Tile entity UID sync: id0=x, id1=y, id2=z
            BlockPos pos = new BlockPos(id0, id1, id2);
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof com.lulan.shincolle.tileentity.TileEntityCrane crane) {
                crane.setPlayerUID(uid);
            } else if (be instanceof com.lulan.shincolle.tileentity.TileEntityWaypoint waypoint) {
                waypoint.setPlayerUID(uid);
            }
        }
    }

    private static void reportAttributeSyncError(String error) {
        if (REPORTED_ATTRIBUTE_SYNC_ERRORS.add(error)) {
            LogHelper.warn("Rejected ship attribute synchronization packet: " + error);
        }
    }

    private static void reportPacketDecodeError(String error) {
        if (REPORTED_PACKET_DECODE_ERRORS.add(error)) {
            LogHelper.warn("Rejected entity synchronization packet: " + error);
        }
    }
}
