package com.lulan.shincolle.client.visual;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.util.Set;

import static com.lulan.shincolle.client.visual.ShipVisualTestResources.files;
import static com.lulan.shincolle.client.visual.ShipVisualTestResources.id;
import static com.lulan.shincolle.client.visual.ShipVisualTestResources.reload;
import static com.lulan.shincolle.client.visual.ShipVisualTestResources.resources;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShipVisualsSafetyTest {

    @Test
    void invalidIndividualTextureIdFallsBackWithoutThrowing() throws IOException {
        reload(resources(files()));
        var placeholder = ShipVisuals.snapshot().placeholder();

        var invalid = ShipVisuals.resolve(id("kashima"), "not a valid id!!");
        assertSame(placeholder, invalid.visual());

        var valid = ShipVisuals.resolve(id("kashima"), "shincolle_kai:textures/entity/kashima.png");
        assertNotSame(placeholder, valid.visual());
        assertEquals(new ResourceLocation("shincolle_kai", "textures/entity/kashima.png"), valid.texture());

        var missing = ShipVisuals.resolve(id("kashima"), "shincolle_kai:textures/entity/absent.png");
        assertSame(placeholder, missing.visual());
    }

    @Test
    @SuppressWarnings("unchecked")
    void warningKeysStopAtTheFixedLimit() throws Exception {
        Field field = ShipVisuals.class.getDeclaredField("WARNED");
        field.setAccessible(true);
        Set<String> warned = (Set<String>) field.get(null);
        Set<String> before = Set.copyOf(warned);
        try {
            for (int index = 0; index < 400; index++) {
                ShipVisuals.warnOnce("test:limit:" + index, "warning " + index);
            }
            assertEquals(256, warned.size());
        } finally {
            warned.clear();
            warned.addAll(before);
        }
        assertTrue(warned.size() <= 256);
    }
}
