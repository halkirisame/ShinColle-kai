package com.lulan.shincolle.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class EmotionParticlePayloadTest {

    @Test
    void decodesShipHeightPackedBySender() {
        // The ship sender packs float 1.8F * 0.45F, which truncates to 80 hundredths.
        float senderHeight = 1.8F * 0.45F;
        EmotionParticlePayload payload = EmotionParticlePayload.decode(pack(senderHeight, 0, 1));

        assertEquals(0.8F, payload.height());
        assertEquals(0, payload.entityType());
        assertEquals(1, payload.emotionType());
    }

    @Test
    void decodesHeightWhoseHundredthsNeedTheHighByte() {
        EmotionParticlePayload payload = EmotionParticlePayload.decode(pack(3.75F, 0, 30));

        assertEquals(3.75F, payload.height());
        assertEquals(0, payload.entityType());
        assertEquals(30, payload.emotionType());
    }

    @Test
    void decodesEntityTypeFromTheThirdByte() {
        EmotionParticlePayload payload = EmotionParticlePayload.decode(pack(1.5F, 1, 15));

        assertEquals(1.5F, payload.height());
        assertEquals(1, payload.entityType());
        assertEquals(15, payload.emotionType());
    }

    /** Mirrors the packing shared by the ship, hostile ship, core and command senders. */
    private static byte[] pack(float height, int entityType, int emotionType) {
        int encodedHeight = (int) (height * 100);
        return new byte[]{(byte) (encodedHeight >> 8), (byte) (encodedHeight & 0xFF),
                (byte) entityType, (byte) emotionType};
    }
}
