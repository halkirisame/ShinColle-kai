package com.lulan.shincolle.gametest;

import com.lulan.shincolle.reference.Reference;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;

import java.util.ArrayList;
import java.util.List;

/**
 * Counts the mod's own payloads sent to one player while a test runs.
 * <p>
 * Replaces the player's connection with a recording one, then counts only packets
 * on the mod's channel, so a test can tell "answered the requester once" from
 * "broadcast to every tracking player" without a client.
 */
final class GameTestPacketCapture implements AutoCloseable {

    private static final ResourceLocation CHANNEL = new ResourceLocation(Reference.MOD_ID, "main");

    private final ServerPlayer player;
    private final ServerGamePacketListenerImpl previous;
    private final RecordingConnection connection;

    private GameTestPacketCapture(ServerPlayer player) {
        this.player = player;
        this.previous = player.connection;
        this.connection = new RecordingConnection();
        player.connection = new ServerGamePacketListenerImpl(player.getServer(), connection, player);
    }

    static GameTestPacketCapture open(ServerPlayer player) {
        return new GameTestPacketCapture(player);
    }

    int modPacketCount() {
        return (int) connection.sent.stream()
                .filter(packet -> packet instanceof ClientboundCustomPayloadPacket payload
                        && CHANNEL.equals(payload.getIdentifier()))
                .count();
    }

    @Override
    public void close() {
        player.connection = previous;
    }

    private static final class RecordingConnection extends Connection {
        private final List<Packet<?>> sent = new ArrayList<>();

        private RecordingConnection() {
            super(PacketFlow.CLIENTBOUND);
        }

        @Override
        public void send(Packet<?> packet) {
            sent.add(packet);
        }

        @Override
        public void send(Packet<?> packet, PacketSendListener listener) {
            sent.add(packet);
        }
    }
}
