package com.lulan.shincolle.network;

import com.lulan.shincolle.client.network.ClientPacketHandlers;
import com.lulan.shincolle.utility.PacketHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server-to-Client reaction packet.
 * <p>
 * Sent by the server to inform the client about command reactions,
 * status updates, and server-side event results.
 * <p>
 * Ported from 1.10.2 S2CReactPackets.
 */
public class S2CReactPacket {

    // ========== Packet IDs ==========

    public static final byte CmdChOwner = 0;
    public static final byte CmdShipInfo = 1;
    public static final byte CmdShipAttr = 2;
    public static final byte CmdShipList = 3;
    public static final byte FlareEffect = 20;

    // ========== Fields ==========

    private final byte type;
    private final int[] values;

    // ========== Constructors ==========

    public S2CReactPacket(byte type, int... values) {
        this.type = type;
        this.values = values != null ? values : new int[0];
    }

    /**
     * Decoder constructor
     */
    public S2CReactPacket(FriendlyByteBuf buf) {
        this.type = buf.readByte();
        this.values = PacketHelper.readIntArray(buf);
    }

    /**
     * Create a flare effect packet
     */
    public static S2CReactPacket flareEffect(int x, int y, int z) {
        return new S2CReactPacket(FlareEffect, x, y, z);
    }

    // ========== Handler ==========

    /**
     * Create a change owner reaction packet
     */
    public static S2CReactPacket cmdChOwner(int senderEid, int ownerEid) {
        return new S2CReactPacket(CmdChOwner, senderEid, ownerEid);
    }

    /**
     * Create a ship info reaction packet
     */
    public static S2CReactPacket cmdShipInfo(int senderEid) {
        return new S2CReactPacket(CmdShipInfo, senderEid);
    }

    // ========== Handler Methods ==========

    /**
     * Create a set ship attrs reaction packet
     */
    public static S2CReactPacket cmdShipAttr(int... values) {
        return new S2CReactPacket(CmdShipAttr, values);
    }

    /**
     * Encode
     */
    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(type);
        PacketHelper.writeIntArray(buf, values);
    }

    public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleReact(this)));
        ctx.setPacketHandled(true);
    }

    // ========== Getters ==========

    public byte getType() {
        return type;
    }

    public int[] getValues() {
        return values;
    }
}
