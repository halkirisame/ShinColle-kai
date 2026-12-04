package com.lulan.shincolle.utility;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Wire-bound checks for the shared collection decoders.
 * <p>
 * A hostile client can declare any collection length it likes. Before the checks
 * below, every decoder handed that number straight to an allocation, so one packet
 * could exhaust the server's heap or fail with a bare
 * {@link NegativeArraySizeException}.
 */
class PacketHelperDecodeBoundsTest {

    private static FriendlyByteBuf buffer() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    @Test
    void intArrayRejectsANegativeLength() {
        FriendlyByteBuf buf = buffer();
        try {
            buf.writeVarInt(-1);
            assertThrows(DecoderException.class, () -> PacketHelper.readIntArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void intArrayRejectsAnOversizedLength() {
        FriendlyByteBuf buf = buffer();
        try {
            buf.writeVarInt(PacketHelper.MAX_ARRAY_LENGTH + 1);
            assertThrows(DecoderException.class, () -> PacketHelper.readIntArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void intArrayRejectsATruncatedPayload() {
        FriendlyByteBuf buf = buffer();
        try {
            buf.writeVarInt(2);
            buf.writeInt(7);
            assertThrows(DecoderException.class, () -> PacketHelper.readIntArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void intArrayHonoursAnExplicitAllocationLimit() {
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeIntArray(buf, new int[]{1, 2, 3});
            assertThrows(DecoderException.class, () -> PacketHelper.readIntArray(buf, 2));
        } finally {
            buf.release();
        }
    }

    @Test
    void intArrayRoundTripsWithinTheLimit() {
        int[] values = new int[32];
        for (int i = 0; i < values.length; i++) {
            values[i] = i * 37 - 5;
        }
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeIntArray(buf, values);
            assertArrayEquals(values, PacketHelper.readIntArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void floatArrayRejectsBadLengthsAndTruncation() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-4);
                PacketHelper.readFloatArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_ARRAY_LENGTH + 1);
                PacketHelper.readFloatArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(1);
                buf.writeByte(0);
                PacketHelper.readFloatArray(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void floatArrayRoundTrips() {
        float[] values = {0F, -1.25F, 1.0E9F};
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeFloatArray(buf, values);
            assertArrayEquals(values, PacketHelper.readFloatArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void booleanArrayRejectsBadLengthsAndTruncation() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-1);
                PacketHelper.readBooleanArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_ARRAY_LENGTH + 1);
                PacketHelper.readBooleanArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(2);
                buf.writeBoolean(true);
                PacketHelper.readBooleanArray(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void booleanArrayRoundTrips() {
        boolean[] values = {true, false, true};
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeBooleanArray(buf, values);
            assertArrayEquals(values, PacketHelper.readBooleanArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void byteArrayRejectsBadOuterAndInnerLengths() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-1);
                PacketHelper.readByteArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_ARRAY_LENGTH + 1);
                PacketHelper.readByteArray(buf);
            } finally {
                buf.release();
            }
        });
        // The writer prefixes the payload with FriendlyByteBuf's own length, so a
        // negative or oversized inner declaration must be rejected as well.
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(4);
                buf.writeVarInt(-9);
                PacketHelper.readByteArray(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(4);
                buf.writeVarInt(5);
                buf.writeZero(5);
                PacketHelper.readByteArray(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void byteArrayRoundTrips() {
        byte[] values = {1, -2, 3};
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeByteArray(buf, values);
            assertArrayEquals(values, PacketHelper.readByteArray(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void intMapRejectsBadLengthsAndTruncation() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-1);
                PacketHelper.readIntMap(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_MAP_SIZE + 1);
                PacketHelper.readIntMap(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(2);
                buf.writeInt(1);
                buf.writeInt(2);
                PacketHelper.readIntMap(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void intMapRoundTrips() {
        Map<Integer, Integer> values = Map.of(1, -1, 2, 40);
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeIntMap(buf, values);
            assertEquals(values, PacketHelper.readIntMap(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void intListRejectsBadLengthsAndTruncation() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-1);
                PacketHelper.readIntList(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_ARRAY_LENGTH + 1);
                PacketHelper.readIntList(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(2);
                buf.writeInt(9);
                PacketHelper.readIntList(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void intListRoundTrips() {
        List<Integer> values = List.of(0, 12, -30);
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeIntList(buf, values);
            assertEquals(values, PacketHelper.readIntList(buf));
        } finally {
            buf.release();
        }
    }

    @Test
    void stringListRejectsBadLengthsAndTruncation() {
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(-1);
                PacketHelper.readStringList(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_STRING_LIST_SIZE + 1);
                PacketHelper.readStringList(buf);
            } finally {
                buf.release();
            }
        });
        assertThrows(DecoderException.class, () -> {
            FriendlyByteBuf buf = buffer();
            try {
                buf.writeVarInt(PacketHelper.MAX_STRING_LIST_SIZE);
                buf.writeByte(0);
                PacketHelper.readStringList(buf);
            } finally {
                buf.release();
            }
        });
    }

    @Test
    void stringListRoundTrips() {
        List<String> values = List.of("", "Yamato", "長門");
        FriendlyByteBuf buf = buffer();
        try {
            PacketHelper.writeStringList(buf, values);
            assertEquals(values, PacketHelper.readStringList(buf));
        } finally {
            buf.release();
        }
    }
}
