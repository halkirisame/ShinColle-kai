package com.lulan.shincolle.network;

/**
 * Decoded four-byte emotion particle payload:
 * {@code {height high, height low, entity type, emotion type}}.
 * <p>
 * The height is the sender's {@code (int) (height * 100)} packed as an unsigned 16-bit value,
 * so the decoded height is in hundredths of a block. The wire format is shared with the original
 * mod and must stay unchanged; only the interpretation moved out of the client receive loop so it
 * can be tested without Minecraft.
 */
public record EmotionParticlePayload(float height, int entityType, int emotionType) {

    /**
     * Decodes a four-byte payload. The caller guarantees at least four bytes; the particle route
     * boundary checks the length once, before dispatch.
     */
    public static EmotionParticlePayload decode(byte[] payload) {
        int encodedHeight = ((payload[0] & 0xFF) << 8) | (payload[1] & 0xFF);
        return new EmotionParticlePayload(encodedHeight / 100F, payload[2] & 0xFF, payload[3] & 0xFF);
    }
}
