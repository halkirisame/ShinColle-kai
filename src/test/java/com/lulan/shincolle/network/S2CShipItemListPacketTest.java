package com.lulan.shincolle.network;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class S2CShipItemListPacketTest {

    private static final int MAX_SECTION_ITEMS = 64;

    @BeforeAll
    static void bootstrapMinecraft() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (bootstrapped.getBoolean(null)) return;
        bootstrapped.setBoolean(null, true);
        BuiltInRegistries.bootStrap();
    }

    @Test
    void threeSectionsRoundTripWithTheirStacks() {
        S2CShipItemListPacket packet = new S2CShipItemListPacket(42,
                List.of(new ItemStack(Items.IRON_INGOT, 3)),
                List.of(new ItemStack(Items.GOLD_INGOT, 1)),
                List.of(new ItemStack(Items.COAL, 7)));

        S2CShipItemListPacket decoded = roundTrip(packet);

        assertEquals(42, decoded.entityId());
        assertStack(decoded.equipStacks(), Items.IRON_INGOT, 3);
        assertStack(decoded.curiosStacks(), Items.GOLD_INGOT, 1);
        assertStack(decoded.cargoStacks(), Items.COAL, 7);
    }

    @Test
    void encoderClampsOversizedSectionsToTheWireLimit() {
        List<ItemStack> oversized = new ArrayList<>();
        for (int i = 0; i < MAX_SECTION_ITEMS + 3; i++) {
            oversized.add(new ItemStack(Items.STONE, 1));
        }

        S2CShipItemListPacket decoded = roundTrip(new S2CShipItemListPacket(7, oversized,
                List.of(), List.of()));

        assertEquals(MAX_SECTION_ITEMS, decoded.equipStacks().size());
    }

    @Test
    void negativeSectionCountIsRejectedBeforeAnyItemIsRead() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeVarInt(1);
            buf.writeVarInt(-1);
            buf.writeBytes(new byte[16]);
            assertThrows(DecoderException.class, () -> new S2CShipItemListPacket(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void sectionCountAboveTheWireLimitIsRejected() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeVarInt(1);
            buf.writeVarInt(MAX_SECTION_ITEMS + 1);
            buf.writeBytes(new byte[16]);
            assertThrows(DecoderException.class, () -> new S2CShipItemListPacket(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void sectionAtTheWireLimitIsAccepted() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            buf.writeVarInt(1);
            for (int section = 0; section < 3; section++) {
                buf.writeVarInt(MAX_SECTION_ITEMS);
                for (int i = 0; i < MAX_SECTION_ITEMS; i++) {
                    buf.writeItem(ItemStack.EMPTY);
                }
            }
            S2CShipItemListPacket decoded = new S2CShipItemListPacket(buf);
            assertEquals(1, decoded.entityId());
            assertEquals(MAX_SECTION_ITEMS, decoded.equipStacks().size());
            assertEquals(MAX_SECTION_ITEMS, decoded.curiosStacks().size());
            assertEquals(MAX_SECTION_ITEMS, decoded.cargoStacks().size());
            assertEquals(0, buf.readableBytes());
        } finally {
            buf.release();
        }
    }

    private static S2CShipItemListPacket roundTrip(S2CShipItemListPacket packet) {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        try {
            packet.encode(buf);
            return new S2CShipItemListPacket(buf);
        } finally {
            buf.release();
        }
    }

    private static void assertStack(List<ItemStack> stacks, net.minecraft.world.item.Item item, int count) {
        assertEquals(1, stacks.size());
        assertTrue(stacks.get(0).is(item));
        assertEquals(count, stacks.get(0).getCount());
    }
}
