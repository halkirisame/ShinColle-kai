package com.lulan.shincolle.network;

import com.lulan.shincolle.client.network.ClientPacketHandlers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Server-to-Client particle spawn packet.
 * <p>
 * Triggers client-side particle effects for ShinColle entities.
 * Different type values correspond to different particle effects
 * (attacks, skill effects, emotional indicators, etc.).
 * <p>
 * ParticlePacketRoute separates position effects from entity-attached
 * effects using both the effect number and the payload format.
 */
public class S2CSpawnParticlePacket {

    private final byte type;
    private final int entityId;
    private final byte[] payload;

    /**
     * Construct a new particle spawn packet.
     *
     * @param type     the particle effect type
     * @param entityId the source entity ID
     * @param payload  additional particle parameters (position offsets, colors,
     *                 etc.)
     */
    public S2CSpawnParticlePacket(byte type, int entityId, byte[] payload) {
        this.type = type;
        this.entityId = entityId;
        this.payload = payload != null ? payload : new byte[0];
    }

    public static S2CSpawnParticlePacket position(int type, int entityId, double x, double y, double z,
                                                 double vx, double vy, double vz) {
        return new S2CSpawnParticlePacket((byte) type, entityId,
                parameters(x, y, z, vx, vy, vz));
    }

    public static S2CSpawnParticlePacket entityParameters(byte type, int entityId, double a, double b, double c) {
        return new S2CSpawnParticlePacket(type, entityId, parameters(a, b, c));
    }

    public static S2CSpawnParticlePacket targetParameters(byte type, int entityId, int targetId,
                                                         double a, double b, double c) {
        if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(c)) {
            throw new IllegalArgumentException("Particle parameter must be finite");
        }
        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocate(28);
        buf.putInt(targetId).putDouble(a).putDouble(b).putDouble(c);
        return new S2CSpawnParticlePacket(type, entityId, buf.array());
    }

    /** The red "could not take the order" mark at a position. */
    public static S2CSpawnParticlePacket orderRejected(int entityId, double x, double y, double z) {
        return new S2CSpawnParticlePacket(ParticlePacketRoute.ORDER_REJECTED_TYPE, entityId, parameters(x, y, z));
    }

    private static byte[] parameters(double... values) {
        java.nio.ByteBuffer buf = java.nio.ByteBuffer.allocate(values.length * Double.BYTES);
        for (double value : values) {
            if (!Double.isFinite(value)) throw new IllegalArgumentException("Particle parameter must be finite");
            buf.putDouble(value);
        }
        return buf.array();
    }

    public ParticlePacketRoute route() {
        return ParticlePacketRoute.resolve(Byte.toUnsignedInt(type), payload.length);
    }

    /**
     * Decoder constructor - reads from network buffer.
     */
    public S2CSpawnParticlePacket(FriendlyByteBuf buf) {
        this.type = buf.readByte();
        this.entityId = buf.readInt();
        int len = buf.readVarInt();
        this.payload = buf.readByteArray(len);
    }

    /**
     * Encode this packet into a network buffer.
     */
    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(type);
        buf.writeInt(entityId);
        buf.writeVarInt(payload.length);
        buf.writeByteArray(payload);
    }

    /**
     * Handle the packet on the client main thread.
     * Hands the payload to the client particle queue, which defers entity-attached
     * effects until their entities arrive instead of spinning the task loop.
     */
    public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPacketHandlers.handleSpawnParticle(this)));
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
}
