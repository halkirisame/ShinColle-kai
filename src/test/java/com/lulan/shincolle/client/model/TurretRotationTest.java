package com.lulan.shincolle.client.model;

import net.minecraft.client.model.geom.ModelPart;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TurretRotationTest {
    private static final String[] ROTATED_TURRET_MODELS = {
            "ModelBBHaruna", "ModelBBHiei", "ModelBBKirishima", "ModelBBKongou", "ModelBattleshipNagato",
            "ModelBattleshipRu", "ModelBattleshipYamato", "ModelCarrierWo", "ModelCruiserAtago",
            "ModelCruiserTakao", "ModelDestroyerHime", "ModelSubmKa", "ModelSubmSo"
    };
    private static final Pattern HEAD_OVERRIDE =
            Pattern.compile("this\\.Equip\\w+\\.(?:xRot|yRot|zRot)\\s*=\\s*this\\.Head\\.");

    @Test
    void kongouTurretsKeepTheRotationsSetByThePose() throws ReflectiveOperationException {
        ModelBBKongou model = new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot());
        ModelPart head = part(model, "Head");
        ModelPart cannon = part(model, "EquipCL1a1");
        ModelPart base = part(model, "EquipCL1Base01");
        head.xRot = 0.9F;
        head.yRot = 0.4F;
        cannon.xRot = 0.25F;
        base.yRot = 0.1F;

        model.syncRotationGlowPart();

        assertEquals(0.25F, cannon.xRot);
        assertEquals(0.1F, base.yRot);
        assertEquals(0.9F, part(model, "GlowHead").xRot);
        assertEquals(0.4F, part(model, "GlowHead").yRot);
    }

    @Test
    void yamatoTurretsKeepTheRotationsSetByThePose() throws ReflectiveOperationException {
        ModelBattleshipYamato model = new ModelBattleshipYamato(ModelBattleshipYamato.createBodyLayer().bakeRoot());
        ModelPart head = part(model, "Head");
        ModelPart cannon = part(model, "EquipLC01a");
        ModelPart base = part(model, "EquipLCBase02");
        head.xRot = 0.75F;
        cannon.xRot = 0.3F;
        base.yRot = 0.2F;

        model.syncRotationGlowPart();

        assertEquals(0.3F, cannon.xRot);
        assertEquals(0.2F, base.yRot);
        assertEquals(0.75F, part(model, "GlowHead").xRot);
    }

    @Test
    void destroyerHimeKeepsHeadTurretsAndLegSynchronisationSeparate() throws ReflectiveOperationException {
        ModelDestroyerHime model = new ModelDestroyerHime(ModelDestroyerHime.createBodyLayer().bakeRoot());
        ModelPart head = part(model, "Head");
        ModelPart headCannon = part(model, "EquipHeadC02");
        ModelPart torpedo = part(model, "EquipLT01");
        ModelPart leg = part(model, "LegLeft01");
        ModelPart equipLeg = part(model, "EquipLegL");
        head.xRot = 0.8F;
        headCannon.xRot = 0.2F;
        torpedo.xRot = 0.3F;
        leg.xRot = 0.45F;
        equipLeg.xRot = 0F;

        model.syncRotationGlowPart();

        assertEquals(0.2F, headCannon.xRot);
        assertEquals(0.3F, torpedo.xRot);
        assertEquals(0.45F, equipLeg.xRot);
        assertEquals(0.8F, part(model, "GlowHead").xRot);
    }

    @Test
    void noRotatedTurretModelOverwritesEquipmentFromTheHead() throws IOException {
        for (String model : ROTATED_TURRET_MODELS) {
            assertFalse(HEAD_OVERRIDE.matcher(syncRotationGlowPart(model)).find(),
                    model + " must not copy Head rotation onto equipment in syncRotationGlowPart");
        }
    }

    @Test
    void preservedLegAndBodySynchronisationRemains() throws IOException {
        String hime = syncRotationGlowPart("ModelDestroyerHime");
        assertTrue(hime.contains("this.EquipLegL.xRot = this.LegLeft01.xRot;"));
        assertTrue(hime.contains("this.EquipLegR.zRot = this.LegRight01.zRot;"));
        for (String model : new String[]{"ModelSubmKa", "ModelSubmSo"}) {
            String source = syncRotationGlowPart(model);
            assertTrue(source.contains("this.BoobL2.xRot = this.BoobL.xRot;"), model);
            assertTrue(source.contains("this.BoobR2.xRot = this.BoobR.xRot;"), model);
            assertTrue(source.contains("this.Butt1.xRot = this.Butt.xRot;"), model);
            assertTrue(source.contains("this.Butt2.xRot = this.Butt.xRot;"), model);
        }
    }

    private static ModelPart part(Object model, String name) throws ReflectiveOperationException {
        Field field = model.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (ModelPart) field.get(model);
    }

    private static String syncRotationGlowPart(String model) throws IOException {
        String source = Files.readString(Path.of("src/main/java/com/lulan/shincolle/client/model", model + ".java"),
                StandardCharsets.UTF_8);
        int start = source.indexOf("public void syncRotationGlowPart()");
        assertTrue(start >= 0, model);
        int open = source.indexOf('{', start);
        int depth = 0;
        for (int index = open; index < source.length(); index++) {
            char character = source.charAt(index);
            if (character == '{') depth++;
            if (character == '}' && --depth == 0) {
                return source.substring(open, index + 1);
            }
        }
        throw new AssertionError("unterminated syncRotationGlowPart in " + model);
    }
}
