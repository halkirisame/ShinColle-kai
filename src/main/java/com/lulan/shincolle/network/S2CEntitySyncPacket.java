package com.lulan.shincolle.network;

import com.lulan.shincolle.client.network.ClientPacketHandlers;
import com.lulan.shincolle.entity.*;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.unitclass.AttrsAdv;
import com.lulan.shincolle.utility.PacketHelper;
import io.netty.buffer.Unpooled;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.function.Supplier;

/**
 * Server-to-Client entity synchronization packet.
 * <p>
 * Uses a type byte to multiplex 20+ sub-types for syncing various
 * entity fields (attributes, state flags, formation data, equipment, etc.).
 * <p>
 * Ported from 1.10.2 S2CEntitySync.
 */
public class S2CEntitySyncPacket {

    public static final int MAX_PAYLOAD_BYTES = 1_048_576;

    // ========== Packet IDs ==========

    public static final byte SyncShip_AllMisc = 0;
    public static final byte SyncShip_Emo = 1;
    public static final byte SyncShip_Flag = 2;
    public static final byte SyncShip_Minor = 3;
    public static final byte SyncShip_Riders = 4;
    public static final byte SyncShip_Scale = 5;
    public static final byte SyncShip_Formation = 6;
    public static final byte SyncShip_Buffmap = 7;
    public static final byte SyncShip_Timer = 8;
    public static final byte SyncShip_Guard = 9;
    public static final byte SyncShip_ID = 10;
    public static final byte SyncShip_UnitName = 11;
    public static final byte SyncShip_Attrs = 12;
    public static final byte SyncShip_Definition = 13;
    public static final byte SyncShip_HeldItems = 14;

    public static final byte SyncEntity_Emo = 50;
    public static final byte SyncEntity_PlayerUID = 51;
    public static final byte SyncEntity_PosRot = 52;
    public static final byte SyncEntity_Rot = 53;
    public static final byte SyncEntity_Motion = 54;

    public static final byte SyncProjectile = 80;

    // ========== Fields ==========

    private final byte type;
    private final int entityId;
    private final byte[] payload;
    private final String decodeError;

    // ========== Constructors ==========

    public S2CEntitySyncPacket(byte type, int entityId, byte[] payload) {
        this.type = type;
        this.entityId = entityId;
        this.payload = payload != null ? payload : new byte[0];
        if (this.payload.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("Entity synchronization payload exceeds " + MAX_PAYLOAD_BYTES);
        }
        this.decodeError = null;
    }

    /**
     * Decoder constructor
     */
    public S2CEntitySyncPacket(FriendlyByteBuf buf) {
        byte decodedType = 0;
        int decodedEntityId = -1;
        byte[] decodedPayload = new byte[0];
        String error = null;
        try {
            decodedType = buf.readByte();
            decodedEntityId = buf.readInt();
            int declaredLength = buf.readVarInt();
            if (declaredLength < 0 || declaredLength > MAX_PAYLOAD_BYTES) {
                throw new IllegalArgumentException("Invalid entity synchronization payload length "
                        + declaredLength);
            }
            decodedPayload = buf.readByteArray(declaredLength);
            if (decodedPayload.length != declaredLength) {
                throw new IllegalArgumentException("Entity synchronization payload length mismatch");
            }
        } catch (RuntimeException exception) {
            error = exception.getMessage() == null ? exception.getClass().getSimpleName() : exception.getMessage();
        }
        this.type = decodedType;
        this.entityId = decodedEntityId;
        this.payload = decodedPayload;
        this.decodeError = error;
    }

    /**
     * Create a payload buffer, serialize data, return raw bytes.
     */
    private static byte[] toBytes(java.util.function.Consumer<FriendlyByteBuf> writer) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            writer.accept(buf);
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return data;
        } finally {
            buf.release();
        }
    }

    private static void writeGuardMetadata(FriendlyByteBuf buf, BasicEntityShip ship) {
        buf.writeBoolean(ship.hasGuardDestination());
        buf.writeBoolean(ship.getStateFlag(ID.F.CanFollow));
        ResourceKey<Level> dimension = ship.getGuardedDimension();
        buf.writeBoolean(dimension != null);
        if (dimension != null) {
            buf.writeResourceLocation(dimension.location());
        }
    }

    public static void readGuardMetadata(FriendlyByteBuf buf, BasicEntityShip ship) {
        ship.setClientGuardDestinationActive(buf.readBoolean());
        ship.setStateFlag(ID.F.CanFollow, buf.readBoolean());
        ship.setGuardedDimension(buf.readBoolean()
                ? ResourceKey.create(Registries.DIMENSION, buf.readResourceLocation())
                : null);
    }

    public static boolean roundTripGuardFollowForTest(BasicEntityShip ship) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            boolean original = ship.getStateFlag(ID.F.CanFollow);
            writeGuardMetadata(buf, ship);
            ship.setStateFlag(ID.F.CanFollow, !original);
            readGuardMetadata(buf, ship);
            return ship.getStateFlag(ID.F.CanFollow) == original;
        } finally {
            buf.release();
        }
    }

    // ========== Factory Methods ==========

    public static S2CEntitySyncPacket syncShipDefinition(Entity entity) {
        com.lulan.shincolle.shipdata.GenericShipState state =
                ((com.lulan.shincolle.shipdata.DefinitionBackedShip) entity).definitionState();
        return new S2CEntitySyncPacket(SyncShip_Definition, entity.getId(), toBytes(buf -> {
            buf.writeUtf(state.shipId(), 64);
            buf.writeVarLong(state.generation());
            buf.writeBoolean(state.dormant());
            var individual = entity instanceof com.lulan.shincolle.entity.GenericHostileShipEntity hostile
                    ? hostile.individualPresentation()
                    : entity instanceof com.lulan.shincolle.entity.GenericShipEntity friendly
                    ? friendly.individualPresentation() : com.lulan.shincolle.shipdata.ShipIndividual.Presentation.NORMAL;
            buf.writeUtf(individual.name(), 128);
            buf.writeEnum(individual.rarity());
            buf.writeUtf(individual.visual(), 128);
            buf.writeBoolean(individual.redAura());
        }));
    }

    /**
     * Sync all misc states: minor + emotion + flags
     */
    public static S2CEntitySyncPacket syncAllMisc(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(ship.getStateMinor(ID.M.ShipLevel));
            buf.writeInt(ship.getStateMinor(ID.M.Kills));
            buf.writeInt(ship.getStateMinor(ID.M.ExpCurrent));
            buf.writeInt(ship.getStateMinor(ID.M.NumAmmoLight));
            buf.writeInt(ship.getStateMinor(ID.M.NumAmmoHeavy));
            buf.writeInt(ship.getStateMinor(ID.M.NumGrudge));
            buf.writeInt(ship.getStateMinor(ID.M.NumAirLight));
            buf.writeInt(ship.getStateMinor(ID.M.NumAirHeavy));
            buf.writeInt(ship.getStateMinor(ID.M.FollowMin));
            buf.writeInt(ship.getStateMinor(ID.M.FollowMax));
            buf.writeInt(ship.getStateMinor(ID.M.FleeHP));
            buf.writeInt(ship.getStateMinor(ID.M.GuardX));
            buf.writeInt(ship.getStateMinor(ID.M.GuardY));
            buf.writeInt(ship.getStateMinor(ID.M.GuardZ));
            buf.writeInt(ship.getStateMinor(ID.M.GuardDim));
            buf.writeInt(ship.getStateMinor(ID.M.GuardID));
            buf.writeInt(ship.getStateMinor(ID.M.GuardType));
            writeGuardMetadata(buf, ship);
            buf.writeInt(ship.getStateMinor(ID.M.PlayerUID));
            buf.writeInt(ship.getStateMinor(ID.M.ShipUID));
            buf.writeInt(ship.getStateMinor(ID.M.PlayerEID));
            buf.writeInt(ship.getStateMinor(ID.M.FormatType));
            buf.writeInt(ship.getStateMinor(ID.M.FormatPos));
            buf.writeInt(ship.getStateMinor(ID.M.Morale));
            buf.writeInt(ship.getStateMinor(ID.M.DrumState));
            buf.writeInt(ship.getStateMinor(ID.M.LevelChunkLoader));
            buf.writeInt(ship.getStateMinor(ID.M.LevelFlare));
            buf.writeInt(ship.getStateMinor(ID.M.LevelSearchlight));
            buf.writeInt(ship.getStateMinor(ID.M.WpStay));
            buf.writeInt(ship.getStateMinor(ID.M.UseCombatRation));
            buf.writeInt(ship.getStateTimer(ID.T.CraneTime));
            buf.writeInt(ship.getStateMinor(ID.M.SensBody));
            buf.writeInt(ship.getStateMinor(ID.M.NumState));
            buf.writeInt(ship.getStateMinor(ID.M.Task));
            buf.writeInt(ship.getStateMinor(ID.M.TaskSide));
            buf.writeInt(ship.getStateEmotion(ID.S.State));
            buf.writeInt(ship.getStateEmotion(ID.S.HPState));
            buf.writeInt(ship.getStateEmotion(ID.S.Emotion));
            buf.writeInt(ship.getStateEmotion(ID.S.Emotion4));
            buf.writeInt(ship.getStateEmotion(ID.S.Phase));
            buf.writeBoolean(ship.getStateFlag(ID.F.CanFloatUp));
            buf.writeBoolean(ship.getStateFlag(ID.F.IsMarried));
            buf.writeBoolean(ship.getStateFlag(ID.F.NoFuel));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseMelee));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAmmoLight));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAmmoHeavy));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAirLight));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAirHeavy));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseRingEffect));
            buf.writeBoolean(ship.getStateFlag(ID.F.OnSightChase));
            buf.writeBoolean(ship.getStateFlag(ID.F.PVPFirst));
            buf.writeBoolean(ship.getStateFlag(ID.F.AntiAir));
            buf.writeBoolean(ship.getStateFlag(ID.F.AntiSS));
            buf.writeBoolean(ship.getStateFlag(ID.F.PassiveAI));
            buf.writeBoolean(ship.getStateFlag(ID.F.TimeKeeper));
            buf.writeBoolean(ship.getStateFlag(ID.F.PickItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.CanPickItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.ShowHeldItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.AutoPump));
            buf.writeBoolean(ship.getStateFlag(ID.F.RetaliatePlayer));
            buf.writeInt(ship.getTextureID());
            writeHeldItems(buf, ship);
        });
        return new S2CEntitySyncPacket(SyncShip_AllMisc, ship.getId(), data);
    }

    /** Sync custom inventory hands without replacing vanilla combat equipment. */
    public static S2CEntitySyncPacket syncHeldItems(BasicEntityShip ship) {
        return new S2CEntitySyncPacket(SyncShip_HeldItems, ship.getId(),
                toBytes(buf -> writeHeldItems(buf, ship)));
    }

    private static void writeHeldItems(FriendlyByteBuf buf, BasicEntityShip ship) {
        buf.writeItem(ship.getMainHandItemShip());
        buf.writeItem(ship.getOffHandItemShip());
    }

    /** Reads the custom inventory hands; shared with the server-side wire tests. */
    public static void readHeldItems(FriendlyByteBuf buf, BasicEntityShip ship) {
        ItemStack mainHand = buf.readItem();
        ItemStack offHand = buf.readItem();
        ship.getCapaShipInventory().setStackInSlot(22, mainHand);
        ship.getCapaShipInventory().setStackInSlot(23, offHand);
    }

    /**
     * Sync emotion state
     */
    public static S2CEntitySyncPacket syncEmotion(Entity entity) {
        IShipEmotion emo = (IShipEmotion) entity;
        byte[] data = toBytes(buf -> {
            buf.writeInt(emo.getStateEmotion(ID.S.State));
            buf.writeInt(emo.getStateEmotion(ID.S.HPState));
            buf.writeInt(emo.getStateEmotion(ID.S.Emotion));
            buf.writeInt(emo.getStateEmotion(ID.S.Emotion4));
            buf.writeInt(emo.getStateEmotion(ID.S.Phase));
            buf.writeBoolean(emo.getStateFlag(ID.F.NoFuel));
            buf.writeBoolean(emo.getIsSitting());
        });
        byte packetType = (entity instanceof BasicEntityShip) ? SyncShip_Emo : SyncEntity_Emo;
        return new S2CEntitySyncPacket(packetType, entity.getId(), data);
    }

    /**
     * Sync flags only
     */
    public static S2CEntitySyncPacket syncFlags(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeBoolean(ship.getStateFlag(ID.F.CanFloatUp));
            buf.writeBoolean(ship.getStateFlag(ID.F.IsMarried));
            buf.writeBoolean(ship.getStateFlag(ID.F.NoFuel));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseMelee));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAmmoLight));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAmmoHeavy));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAirLight));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseAirHeavy));
            buf.writeBoolean(ship.getStateFlag(ID.F.UseRingEffect));
            buf.writeBoolean(ship.getStateFlag(ID.F.OnSightChase));
            buf.writeBoolean(ship.getStateFlag(ID.F.PVPFirst));
            buf.writeBoolean(ship.getStateFlag(ID.F.AntiAir));
            buf.writeBoolean(ship.getStateFlag(ID.F.AntiSS));
            buf.writeBoolean(ship.getStateFlag(ID.F.PassiveAI));
            buf.writeBoolean(ship.getStateFlag(ID.F.TimeKeeper));
            buf.writeBoolean(ship.getStateFlag(ID.F.PickItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.CanPickItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.ShowHeldItem));
            buf.writeBoolean(ship.getStateFlag(ID.F.AutoPump));
            buf.writeBoolean(ship.getStateFlag(ID.F.RetaliatePlayer));
        });
        return new S2CEntitySyncPacket(SyncShip_Flag, ship.getId(), data);
    }

    /**
     * Sync minor states only
     */
    public static S2CEntitySyncPacket syncMinor(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(ship.getStateMinor(ID.M.ShipLevel));
            buf.writeInt(ship.getStateMinor(ID.M.Kills));
            buf.writeInt(ship.getStateMinor(ID.M.ExpCurrent));
            buf.writeInt(ship.getStateMinor(ID.M.NumAmmoLight));
            buf.writeInt(ship.getStateMinor(ID.M.NumAmmoHeavy));
            buf.writeInt(ship.getStateMinor(ID.M.NumGrudge));
            buf.writeInt(ship.getStateMinor(ID.M.NumAirLight));
            buf.writeInt(ship.getStateMinor(ID.M.NumAirHeavy));
            buf.writeInt(ship.getStateMinor(ID.M.FollowMin));
            buf.writeInt(ship.getStateMinor(ID.M.FollowMax));
            buf.writeInt(ship.getStateMinor(ID.M.FleeHP));
            buf.writeInt(ship.getStateMinor(ID.M.GuardX));
            buf.writeInt(ship.getStateMinor(ID.M.GuardY));
            buf.writeInt(ship.getStateMinor(ID.M.GuardZ));
            buf.writeInt(ship.getStateMinor(ID.M.GuardDim));
            buf.writeInt(ship.getStateMinor(ID.M.GuardID));
            buf.writeInt(ship.getStateMinor(ID.M.GuardType));
            writeGuardMetadata(buf, ship);
            buf.writeInt(ship.getStateMinor(ID.M.PlayerUID));
            buf.writeInt(ship.getStateMinor(ID.M.ShipUID));
            buf.writeInt(ship.getStateMinor(ID.M.PlayerEID));
            buf.writeInt(ship.getStateMinor(ID.M.FormatType));
            buf.writeInt(ship.getStateMinor(ID.M.FormatPos));
            buf.writeInt(ship.getStateMinor(ID.M.Morale));
            buf.writeInt(ship.getStateMinor(ID.M.DrumState));
            buf.writeInt(ship.getStateMinor(ID.M.LevelChunkLoader));
            buf.writeInt(ship.getStateMinor(ID.M.LevelFlare));
            buf.writeInt(ship.getStateMinor(ID.M.LevelSearchlight));
            buf.writeInt(ship.getStateMinor(ID.M.WpStay));
            buf.writeInt(ship.getStateMinor(ID.M.UseCombatRation));
            buf.writeInt(ship.getStateMinor(ID.M.SensBody));
        });
        return new S2CEntitySyncPacket(SyncShip_Minor, ship.getId(), data);
    }

    /**
     * Sync formation data
     */
    public static S2CEntitySyncPacket syncFormation(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(ship.getStateMinor(ID.M.GuardX));
            buf.writeInt(ship.getStateMinor(ID.M.GuardY));
            buf.writeInt(ship.getStateMinor(ID.M.GuardZ));
            buf.writeInt(ship.getStateMinor(ID.M.GuardDim));
            buf.writeInt(ship.getStateMinor(ID.M.GuardType));
            writeGuardMetadata(buf, ship);
            buf.writeInt(ship.getStateMinor(ID.M.FormatType));
            buf.writeInt(ship.getStateMinor(ID.M.FormatPos));
            float minMOV = (ship.getAttrs() instanceof AttrsAdv adv) ? adv.getMinMOV() : 0F;
            buf.writeFloat(minMOV);
        });
        return new S2CEntitySyncPacket(SyncShip_Formation, ship.getId(), data);
    }

    /**
     * Sync guard position
     */
    public static S2CEntitySyncPacket syncGuard(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(ship.getStateMinor(ID.M.GuardX));
            buf.writeInt(ship.getStateMinor(ID.M.GuardY));
            buf.writeInt(ship.getStateMinor(ID.M.GuardZ));
            buf.writeInt(ship.getStateMinor(ID.M.GuardDim));
            buf.writeInt(ship.getStateMinor(ID.M.GuardID));
            buf.writeInt(ship.getStateMinor(ID.M.GuardType));
            writeGuardMetadata(buf, ship);
        });
        return new S2CEntitySyncPacket(SyncShip_Guard, ship.getId(), data);
    }

    /**
     * Sync ID fields
     */
    public static S2CEntitySyncPacket syncID(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(ship.getStateMinor(ID.M.PlayerUID));
            buf.writeInt(ship.getStateMinor(ID.M.ShipUID));
            buf.writeInt(ship.getStateMinor(ID.M.PlayerEID));
        });
        return new S2CEntitySyncPacket(SyncShip_ID, ship.getId(), data);
    }

    /**
     * Sync scale level
     */
    public static S2CEntitySyncPacket syncScale(Entity entity, int scaleLevel) {
        byte[] data = toBytes(buf -> buf.writeInt(scaleLevel));
        return new S2CEntitySyncPacket(SyncShip_Scale, entity.getId(), data);
    }

    /**
     * Sync crane timer
     */
    public static S2CEntitySyncPacket syncTimer(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> buf.writeInt(ship.getStateTimer(ID.T.CraneTime)));
        return new S2CEntitySyncPacket(SyncShip_Timer, ship.getId(), data);
    }

    /**
     * Sync buff map
     */
    public static S2CEntitySyncPacket syncBuffMap(BasicEntityShip ship) {
        byte[] data = toBytes(buf -> PacketHelper.writeIntMap(buf, ship.getBuffMap()));
        return new S2CEntitySyncPacket(SyncShip_Buffmap, ship.getId(), data);
    }

    /**
     * Sync unit names
     */
    public static S2CEntitySyncPacket syncUnitName(BasicEntityShip ship) {
        com.lulan.shincolle.utility.ShipNameTagHelper.refresh(ship);
        byte[] data = toBytes(buf -> PacketHelper.writeStringList(buf, ship.unitNames));
        return new S2CEntitySyncPacket(SyncShip_UnitName, ship.getId(), data);
    }

    /**
     * Sync ship attributes
     */
    public static S2CEntitySyncPacket syncAttrs(BasicEntityShip ship) {
        AttrsAdv attrs = (AttrsAdv) ship.getAttrs();
        int fieldMask = attributeFieldMask(ship);
        return new S2CEntitySyncPacket(SyncShip_Attrs, ship.getId(),
                ShipAttributeSyncV2Codec.encode(attrs, attrs.nextAttributeSyncRevision(), fieldMask));
    }

    /**
     * Create a complete attribute snapshot for a player that begins tracking an existing ship.
     * Unlike the delta factory, this does not read or consume update flags.
     */
    public static S2CEntitySyncPacket syncAllAttrs(Entity entity) {
        if (!(entity instanceof IShipAttrs ship) || !(ship.getAttrs() instanceof AttrsAdv attrs)) {
            throw new IllegalArgumentException("Full ship attribute sync requires an entity with AttrsAdv");
        }
        return new S2CEntitySyncPacket(SyncShip_Attrs, entity.getId(),
                ShipAttributeSyncV2Codec.encode(attrs, attrs.nextAttributeSyncRevision(),
                        ShipAttributeSyncV2Codec.ALL_FIELDS_MASK));
    }

    public static void clearSyncedAttributeFlags(BasicEntityShip ship, int fieldMask) {
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.BONUS_MASK, ID.FlagUpdate.AttrsBonus);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.RAW_MASK, ID.FlagUpdate.AttrsRaw);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.EQUIPMENT_MASK, ID.FlagUpdate.AttrsEquip);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.MORALE_MASK, ID.FlagUpdate.AttrsMorale);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.POTION_MASK, ID.FlagUpdate.AttrsPotion);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.FORMATION_MASK, ID.FlagUpdate.AttrsFormation);
        clearAttributeFlag(ship, fieldMask, ShipAttributeSyncV2Codec.BUFFED_MASK, ID.FlagUpdate.AttrsBuffed);
    }

    public static int attributeFieldMask(BasicEntityShip ship) {
        int result = 0;
        result |= flagMask(ship, ID.FlagUpdate.AttrsBonus, ShipAttributeSyncV2Codec.BONUS_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsRaw, ShipAttributeSyncV2Codec.RAW_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsEquip, ShipAttributeSyncV2Codec.EQUIPMENT_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsMorale, ShipAttributeSyncV2Codec.MORALE_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsPotion, ShipAttributeSyncV2Codec.POTION_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsFormation, ShipAttributeSyncV2Codec.FORMATION_MASK);
        result |= flagMask(ship, ID.FlagUpdate.AttrsBuffed, ShipAttributeSyncV2Codec.BUFFED_MASK);
        return result;
    }

    private static int flagMask(BasicEntityShip ship, int flag, int mask) {
        return ship.getUpdateFlag(flag) ? mask : 0;
    }

    private static void clearAttributeFlag(BasicEntityShip ship, int fieldMask, int mask, int flag) {
        if ((fieldMask & mask) != 0) {
            ship.setUpdateFlag(flag, false);
        }
    }

    /**
     * Sync rider list
     */
    public static S2CEntitySyncPacket syncRiders(Entity entity) {
        byte[] data = toBytes(buf -> {
            List<Entity> passengers = entity.getPassengers();
            buf.writeInt(passengers.size());

            for (Entity rider : passengers) {
                buf.writeInt(rider.getId());
            }

            if (entity instanceof BasicEntityMount mount && mount.getHostEntity() != null) {
                buf.writeInt(mount.getHostEntity().getId());
            } else {
                buf.writeInt(0);
            }

            if (entity.getVehicle() != null) {
                buf.writeInt(entity.getVehicle().getId());
            } else {
                buf.writeInt(0);
            }
        });
        return new S2CEntitySyncPacket(SyncShip_Riders, entity.getId(), data);
    }

    /**
     * Sync entity position and rotation
     */
    public static S2CEntitySyncPacket syncPosRot(Entity entity) {
        byte[] data = toBytes(buf -> {
            buf.writeDouble(entity.getX());
            buf.writeDouble(entity.getY());
            buf.writeDouble(entity.getZ());
            buf.writeFloat(entity.getYRot());
            buf.writeFloat(entity.getXRot());
            if (entity instanceof LivingEntity living) {
                buf.writeFloat(living.yBodyRot);
                buf.writeFloat(living.yHeadRot);
            } else {
                buf.writeFloat(0F);
                buf.writeFloat(0F);
            }
        });
        return new S2CEntitySyncPacket(SyncEntity_PosRot, entity.getId(), data);
    }

    /**
     * Sync entity rotation
     */
    public static S2CEntitySyncPacket syncRotation(Entity entity) {
        byte[] data = toBytes(buf -> {
            if (entity instanceof LivingEntity living) {
                buf.writeFloat(living.yHeadRot);
                buf.writeFloat(entity.getYRot());
                buf.writeFloat(entity.getXRot());
            } else {
                buf.writeFloat(entity.getYRot());
                buf.writeFloat(entity.getYRot());
                buf.writeFloat(entity.getXRot());
            }
        });
        return new S2CEntitySyncPacket(SyncEntity_Rot, entity.getId(), data);
    }

    /**
     * Sync entity motion
     */
    public static S2CEntitySyncPacket syncMotion(Entity entity) {
        byte[] data = toBytes(buf -> {
            buf.writeFloat((float) entity.getDeltaMovement().x);
            buf.writeFloat((float) entity.getDeltaMovement().y);
            buf.writeFloat((float) entity.getDeltaMovement().z);
        });
        return new S2CEntitySyncPacket(SyncEntity_Motion, entity.getId(), data);
    }

    /**
     * Sync projectile type
     */
    public static S2CEntitySyncPacket syncProjectile(Entity entity, int projectileType) {
        byte[] data = toBytes(buf -> buf.writeInt(projectileType));
        return new S2CEntitySyncPacket(SyncProjectile, entity.getId(), data);
    }

    /**
     * Sync player UID for an entity
     */
    public static S2CEntitySyncPacket syncPlayerUID(Entity entity, int playerUID) {
        byte[] data = toBytes(buf -> {
            buf.writeInt(entity.getId());
            buf.writeInt(-1);
            buf.writeInt(-1);
            buf.writeInt(playerUID);
        });
        return new S2CEntitySyncPacket(SyncEntity_PlayerUID, -1, data);
    }

    /**
     * Encode
     */
    public void encode(FriendlyByteBuf buf) {
        if (decodeError != null) {
            throw new IllegalStateException("Cannot encode invalid entity synchronization packet");
        }
        if (payload.length > MAX_PAYLOAD_BYTES) {
            throw new IllegalArgumentException("Entity synchronization payload exceeds " + MAX_PAYLOAD_BYTES);
        }
        buf.writeByte(type);
        buf.writeInt(entityId);
        buf.writeVarInt(payload.length);
        buf.writeByteArray(payload);
    }

    public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleEntitySync(this)));
        ctx.setPacketHandled(true);
    }

    // ========== Getters ==========

    public byte getType() {
        return type;
    }

    public int getEntityId() {
        return entityId;
    }

    public byte[] getPayload() {
        return payload;
    }

    /** {@code null} unless the payload could not be decoded; the packet is then never applied. */
    public String decodeError() {
        return decodeError;
    }
}
