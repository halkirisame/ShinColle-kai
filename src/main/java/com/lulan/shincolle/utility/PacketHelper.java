package com.lulan.shincolle.utility;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Serialization utility class with static helpers for FriendlyByteBuf.
 * Provides read/write methods for arrays, maps, lists, and nullable strings
 * used by ShinColle network packets.
 */
public class PacketHelper {

    /** Largest element count accepted for a length-prefixed array or int list. */
    public static final int MAX_ARRAY_LENGTH = 4096;
    /** Largest entry count accepted for a length-prefixed int map. */
    public static final int MAX_MAP_SIZE = 1024;
    /** Largest element count accepted for a length-prefixed string list. */
    public static final int MAX_STRING_LIST_SIZE = 512;
    /** Largest character count accepted for one string in a string list. */
    public static final int MAX_STRING_LENGTH = 32767;

    /**
     * Read a collection length and reject a negative, oversized, or truncated
     * declaration before it reaches any allocation.
     *
     * @param minBytesPerElement bytes one element cannot be smaller than on the
     *                           wire, or 0 when the element size cannot be bounded
     * @throws DecoderException if the declaration cannot fit the remaining bytes
     */
    private static int readCheckedLength(FriendlyByteBuf buf, int maxLength, int minBytesPerElement) {
        int len = buf.readVarInt();
        if (len < 0 || len > maxLength) {
            throw new DecoderException("Invalid packet collection length: " + len + " (max " + maxLength + ")");
        }
        if (minBytesPerElement > 0 && (long) len * minBytesPerElement > buf.readableBytes()) {
            throw new DecoderException("Truncated packet collection: len=" + len
                    + ", readableBytes=" + buf.readableBytes());
        }
        return len;
    }

    // ========== Array Serialization ==========

    /**
     * Write an int array prefixed by its length.
     */
    public static void writeIntArray(FriendlyByteBuf buf, int[] arr) {
        if (arr == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(arr.length);
        for (int v : arr) {
            buf.writeInt(v);
        }
    }

    /**
     * Read an int array prefixed by its length.
     */
    public static int[] readIntArray(FriendlyByteBuf buf) {
        return readIntArray(buf, MAX_ARRAY_LENGTH);
    }

    /**
     * Read a length-prefixed int array with an allocation limit.
     *
     * @param buf       source buffer
     * @param maxLength largest accepted element count
     * @throws IllegalArgumentException if maxLength is negative
     * @throws DecoderException         if the wire declaration is invalid or truncated
     */
    public static int[] readIntArray(FriendlyByteBuf buf, int maxLength) {
        if (maxLength < 0) {
            throw new IllegalArgumentException("maxLength must be non-negative");
        }
        int len = readCheckedLength(buf, maxLength, Integer.BYTES);
        int[] arr = new int[len];
        for (int i = 0; i < len; i++) {
            arr[i] = buf.readInt();
        }
        return arr;
    }

    /**
     * Write a float array prefixed by its length.
     */
    public static void writeFloatArray(FriendlyByteBuf buf, float[] arr) {
        if (arr == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(arr.length);
        for (float v : arr) {
            buf.writeFloat(v);
        }
    }

    /**
     * Read a float array prefixed by its length.
     *
     * @throws DecoderException if the wire declaration is invalid or truncated
     */
    public static float[] readFloatArray(FriendlyByteBuf buf) {
        int len = readCheckedLength(buf, MAX_ARRAY_LENGTH, Float.BYTES);
        float[] arr = new float[len];
        for (int i = 0; i < len; i++) {
            arr[i] = buf.readFloat();
        }
        return arr;
    }

    /**
     * Write a boolean array packed as bytes, prefixed by the boolean count.
     */
    public static void writeBooleanArray(FriendlyByteBuf buf, boolean[] arr) {
        if (arr == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(arr.length);
        for (boolean v : arr) {
            buf.writeBoolean(v);
        }
    }

    /**
     * Read a boolean array prefixed by its length.
     *
     * @throws DecoderException if the wire declaration is invalid or truncated
     */
    public static boolean[] readBooleanArray(FriendlyByteBuf buf) {
        int len = readCheckedLength(buf, MAX_ARRAY_LENGTH, 1);
        boolean[] arr = new boolean[len];
        for (int i = 0; i < len; i++) {
            arr[i] = buf.readBoolean();
        }
        return arr;
    }

    /**
     * Write a byte array prefixed by its length.
     */
    public static void writeByteArray(FriendlyByteBuf buf, byte[] arr) {
        if (arr == null) {
            buf.writeVarInt(0);
            buf.writeByteArray(new byte[0]);
            return;
        }
        buf.writeVarInt(arr.length);
        buf.writeByteArray(arr);
    }

    /**
     * Read a byte array prefixed by its length.
     * <p>
     * The writer stores the element count and then hands the payload to
     * {@link FriendlyByteBuf#writeByteArray}, which prefixes the bytes with a second
     * length. Both declarations are validated here: an unchecked inner length would
     * still allocate (or throw a bare {@link NegativeArraySizeException}) on a
     * hostile packet.
     *
     * @throws DecoderException if either declaration is invalid or truncated
     */
    public static byte[] readByteArray(FriendlyByteBuf buf) {
        int len = readCheckedLength(buf, MAX_ARRAY_LENGTH, 1);
        int payloadLength = buf.readVarInt();
        if (payloadLength < 0 || payloadLength > len || payloadLength > buf.readableBytes()) {
            throw new DecoderException("Invalid byte array payload length: " + payloadLength
                    + " (declared " + len + ", readableBytes=" + buf.readableBytes() + ")");
        }
        byte[] arr = new byte[payloadLength];
        buf.readBytes(arr);
        return arr;
    }

    // ========== Map Serialization ==========

    /**
     * Write a Map of Integer to Integer, prefixed by entry count.
     */
    public static void writeIntMap(FriendlyByteBuf buf, Map<Integer, Integer> map) {
        if (map == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(map.size());
        for (Map.Entry<Integer, Integer> entry : map.entrySet()) {
            buf.writeInt(entry.getKey());
            buf.writeInt(entry.getValue());
        }
    }

    /**
     * Read a Map of Integer to Integer, prefixed by entry count.
     *
     * @throws DecoderException if the wire declaration is invalid or truncated
     */
    public static Map<Integer, Integer> readIntMap(FriendlyByteBuf buf) {
        int size = readCheckedLength(buf, MAX_MAP_SIZE, 2 * Integer.BYTES);
        Map<Integer, Integer> map = new HashMap<>(size);
        for (int i = 0; i < size; i++) {
            int key = buf.readInt();
            int value = buf.readInt();
            map.put(key, value);
        }
        return map;
    }

    // ========== List Serialization ==========

    /**
     * Write a List of Integers, prefixed by entry count.
     */
    public static void writeIntList(FriendlyByteBuf buf, List<Integer> list) {
        if (list == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(list.size());
        for (int v : list) {
            buf.writeInt(v);
        }
    }

    /**
     * Read a List of Integers, prefixed by entry count.
     *
     * @throws DecoderException if the wire declaration is invalid or truncated
     */
    public static List<Integer> readIntList(FriendlyByteBuf buf) {
        int size = readCheckedLength(buf, MAX_ARRAY_LENGTH, Integer.BYTES);
        List<Integer> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readInt());
        }
        return list;
    }

    /**
     * Write a List of Strings, prefixed by entry count.
     * Each string is written as a UTF string.
     */
    public static void writeStringList(FriendlyByteBuf buf, List<String> list) {
        if (list == null) {
            buf.writeVarInt(0);
            return;
        }
        buf.writeVarInt(list.size());
        for (String s : list) {
            buf.writeUtf(s);
        }
    }

    /**
     * Read a List of Strings, prefixed by entry count.
     * Each string is read with the same character limit the writer uses.
     *
     * @throws DecoderException if the wire declaration is invalid or truncated
     */
    public static List<String> readStringList(FriendlyByteBuf buf) {
        int size = readCheckedLength(buf, MAX_STRING_LIST_SIZE, 1);
        List<String> list = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            list.add(buf.readUtf(MAX_STRING_LENGTH));
        }
        return list;
    }

    // ========== Nullable String ==========

    /**
     * Write a nullable string. Writes a boolean flag first, then the string if
     * non-null.
     */
    public static void writeNullableString(FriendlyByteBuf buf, String s) {
        if (s == null) {
            buf.writeBoolean(false);
        } else {
            buf.writeBoolean(true);
            buf.writeUtf(s);
        }
    }

    /**
     * Read a nullable string. Reads a boolean flag first, then the string if
     * present.
     */
    public static String readNullableString(FriendlyByteBuf buf) {
        return readNullableString(buf, 32767);
    }

    /**
     * Read a nullable string with an explicit character limit.
     */
    public static String readNullableString(FriendlyByteBuf buf, int maxLength) {
        if (buf.readBoolean()) {
            return buf.readUtf(maxLength);
        }
        return null;
    }
}
