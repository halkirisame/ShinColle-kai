package com.lulan.shincolle.client;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RingFogDistancesTest {

    @Test
    void disabledFactorKeepsFiniteOrderedPlanes() {
        for (float factor : new float[]{-10F, -0.5F, 0F}) {
            float[] planes = RingFogHandler.fogDistances(0.05F, 192F, factor);
            assertTrue(Float.isFinite(planes[0]), "near must be finite for factor " + factor);
            assertTrue(Float.isFinite(planes[1]), "far must be finite for factor " + factor);
            assertTrue(planes[1] > planes[0], "far must stay beyond near for factor " + factor);
            assertEquals(1.0E6F, planes[0]);
            assertEquals(2.0E6F, planes[1]);
        }
    }

    @Test
    void positiveFactorScalesPlanesAndKeepsFarBeyondNear() {
        for (float factor : new float[]{2F, 1F, 0.5F, 0.001F, 1.0E-6F}) {
            float[] planes = RingFogHandler.fogDistances(0.05F, 192F, factor);
            assertTrue(Float.isFinite(planes[0]), "near must be finite for factor " + factor);
            assertTrue(Float.isFinite(planes[1]), "far must be finite for factor " + factor);
            assertTrue(planes[1] > planes[0], "far must stay beyond near for factor " + factor);
        }
        float[] half = RingFogHandler.fogDistances(0.05F, 192F, 0.5F);
        assertEquals(0.1F, half[0], 0.0001F);
        assertEquals(384F, half[1], 0.0001F);
    }

    @Test
    void alreadyInvertedPlanesAreRepaired() {
        float[] planes = RingFogHandler.fogDistances(256F, 128F, 1F);
        assertEquals(256F, planes[0]);
        assertTrue(planes[1] > planes[0]);
        assertEquals(257F, planes[1]);
    }
}
