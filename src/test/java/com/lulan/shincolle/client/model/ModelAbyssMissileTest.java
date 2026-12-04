package com.lulan.shincolle.client.model;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ModelAbyssMissileTest {
    private static final float EPSILON = 1E-6F;

    @Test
    void smallNegativeYawIsStillConvertedFromDegrees() {
        ModelPart root = ModelAbyssMissile.createBodyLayer().bakeRoot();
        ModelAbyssMissile model = new ModelAbyssMissile(root);

        // -1.91 degrees is a shallow horizontal launch; a magnitude heuristic would have
        // mistaken it for -1.91 radians and pitched the missile more than 100 degrees.
        model.setupAnim(null, 0F, 0F, 0F, -1.91F, 0.5F);

        ModelPart body = root.getChild("Body");
        assertEquals(-1.91F * Mth.DEG_TO_RAD, body.yRot, EPSILON);
        assertEquals(0.5F * Mth.DEG_TO_RAD, body.xRot, EPSILON);
    }

    @Test
    void fullTurnAndSteepPitchConvertFromDegrees() {
        ModelPart root = ModelAbyssMissile.createBodyLayer().bakeRoot();
        ModelAbyssMissile model = new ModelAbyssMissile(root);

        model.setupAnim(null, 0F, 0F, 0F, 180F, 90F);

        ModelPart body = root.getChild("Body");
        assertEquals((float) Math.PI, body.yRot, EPSILON);
        assertEquals((float) (Math.PI / 2D), body.xRot, EPSILON);
    }
}
