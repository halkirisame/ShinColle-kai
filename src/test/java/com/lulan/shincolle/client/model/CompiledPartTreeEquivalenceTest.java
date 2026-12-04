package com.lulan.shincolle.client.model;

import com.lulan.shincolle.client.visual.ShipVisualGeoModel;
import com.lulan.shincolle.client.visual.ShipVisualTestResources;
import com.lulan.shincolle.client.visual.ShipVisuals;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.IShipFloating;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.reference.ID;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.util.RenderUtils;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Verifies vertex-for-vertex equivalence between {@link CompiledPartTree} and vanilla
 * {@link ModelPart#render}, and verifies {@link ShipVisualGeoModel#postureOffset} against
 * a direct GeckoLib {@link RenderUtils} reference traversal.
 */
class CompiledPartTreeEquivalenceTest {
    private static final float EPS = 1.0E-5F;

    @Test
    void compiledTreeMatchesVanillaAcrossComplexTransformsAndVisibility() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition rootDef = mesh.getRoot();
        PartDefinition body = rootDef.addOrReplaceChild("body",
                CubeListBuilder.create().texOffs(0, 0).addBox(-4F, -6F, -2F, 8F, 12F, 4F),
                PartPose.offsetAndRotation(1.5F, -3.25F, 0.75F, 0.35F, -0.52F, 0.21F));
        // Pure X rotation child
        PartDefinition armX = body.addOrReplaceChild("armX",
                CubeListBuilder.create().mirror().texOffs(16, 0).addBox(-2F, 0F, -2F, 4F, 10F, 4F),
                PartPose.offsetAndRotation(-5F, -4F, 0F, 0.73F, 0F, 0F));
        // Empty intermediate container
        PartDefinition pivot = armX.addOrReplaceChild("pivot",
                CubeListBuilder.create(),
                PartPose.offsetAndRotation(0F, 8F, 1F, 0F, -0.84F, 0F));
        // Pure Z rotation grandchild
        pivot.addOrReplaceChild("handZ",
                CubeListBuilder.create().texOffs(32, 0).addBox(-1F, 0F, -1F, 2F, 4F, 2F),
                PartPose.offsetAndRotation(0.5F, 1F, -0.5F, 0F, 0F, 1.12F));
        // Non-uniform & negative scaled branch
        PartDefinition scaled = body.addOrReplaceChild("scaled",
                CubeListBuilder.create().texOffs(0, 16).addBox(-3F, -3F, -3F, 6F, 6F, 6F),
                PartPose.offsetAndRotation(4F, 2F, -1F, -0.4F, 0.9F, -0.6F));
        // Hidden subtree
        PartDefinition hidden = body.addOrReplaceChild("hidden",
                CubeListBuilder.create().texOffs(24, 16).addBox(0F, 0F, 0F, 5F, 5F, 5F),
                PartPose.offset(2F, 2F, 2F));
        hidden.addOrReplaceChild("hiddenChild",
                CubeListBuilder.create().texOffs(0, 32).addBox(0F, 0F, 0F, 3F, 3F, 3F),
                PartPose.offset(1F, 1F, 1F));
        // skipDraw parent with visible child
        PartDefinition skipParent = body.addOrReplaceChild("skipParent",
                CubeListBuilder.create().texOffs(12, 32).addBox(-2F, -2F, -2F, 4F, 4F, 4F),
                PartPose.offsetAndRotation(0F, 5F, 0F, 0.2F, 0.3F, 0.4F));
        skipParent.addOrReplaceChild("skipChild",
                CubeListBuilder.create().texOffs(28, 32).addBox(-1F, -1F, -1F, 2F, 2F, 2F),
                PartPose.offset(0F, 3F, 0F));

        ModelPart root = LayerDefinition.create(mesh, 64, 64).bakeRoot();
        ModelPart bodyPart = root.getChild("body");
        CompiledPartTree compiled = CompiledPartTree.compile(bodyPart);

        // Mutate dynamic state AFTER compile to verify runtime state is always respected.
        bodyPart.getChild("hidden").visible = false;
        bodyPart.getChild("skipParent").skipDraw = true;
        ModelPart scaledPart = bodyPart.getChild("scaled");
        scaledPart.xScale = 1.35F;
        scaledPart.yScale = 0.75F;
        scaledPart.zScale = 1.85F;

        PoseStack baseStack = new PoseStack();
        baseStack.translate(0.37F, -1.12F, 0.85F);
        baseStack.mulPose(Axis.YP.rotation(0.65F));
        baseStack.scale(0.92F, 0.92F, 0.92F);

        assertSameVertices(bodyPart, compiled, baseStack, 0x00F000A0, 655360, 0.9F, 0.8F, 0.7F, 0.85F, EPS);

        // Also test uniform positive scale and re-enabling hidden subtree on the same compiled tree.
        bodyPart.getChild("hidden").visible = true;
        scaledPart.xScale = 0.8F;
        scaledPart.yScale = 0.8F;
        scaledPart.zScale = 0.8F;
        assertSameVertices(bodyPart, compiled, baseStack, 0x00F000F0, 123, 1.0F, 1.0F, 1.0F, 1.0F, EPS);

        // Regression: static-subtree folding must NOT let parent.skipDraw hide folded leading static children.
        ModelPart foldedRoot = LayerDefinition.create(mesh, 64, 64).bakeRoot().getChild("body");
        ModelPart foldedSkipParent = foldedRoot.getChild("skipParent");
        java.util.IdentityHashMap<ModelPart, Boolean> dynamicParts = new java.util.IdentityHashMap<>();
        dynamicParts.put(foldedRoot, Boolean.TRUE);
        dynamicParts.put(foldedSkipParent, Boolean.TRUE);
        // skipChild is intentionally absent from dynamicParts so it is folded as a leading static child.
        CompiledPartTree folded = CompiledPartTree.compile(foldedRoot, dynamicParts);
        assertSameVertices(foldedRoot, folded, baseStack, 0x00F000F0, 0, 1.0F, 1.0F, 1.0F, 1.0F, EPS);
        foldedSkipParent.skipDraw = true;
        assertSameVertices(foldedRoot, folded, baseStack, 0x00F000F0, 0, 1.0F, 1.0F, 1.0F, 1.0F, EPS);
        foldedSkipParent.visible = false;
        assertSameVertices(foldedRoot, folded, baseStack, 0x00F000F0, 0, 1.0F, 1.0F, 1.0F, 1.0F, EPS);
        foldedSkipParent.visible = true;
        foldedSkipParent.skipDraw = false;
        assertSameVertices(foldedRoot, folded, baseStack, 0x00F000F0, 0, 1.0F, 1.0F, 1.0F, 1.0F, EPS);
    }

    @Test
    void compiledTreeMatchesVanillaOnRealPosedShipModels() throws Exception {
        IShipEmotion standing = fakeShip(0, false, false);
        IShipEmotion sitting = fakeShip(1, true, false);
        for (ModelPartPair pair : List.of(
                createPair(new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot()), standing),
                createPair(new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot()), sitting),
                createPair(new ModelBattleshipYamato(ModelBattleshipYamato.createBodyLayer().bakeRoot()), standing),
                createPair(new ModelCarrierAkagi(ModelCarrierAkagi.createBodyLayer().bakeRoot()), standing),
                createPair(new ModelDestroyerHibiki(ModelDestroyerHibiki.createBodyLayer().bakeRoot()), sitting))) {
            PoseStack stack = new PoseStack();
            stack.scale(pair.model.scale, pair.model.scale, pair.model.scale);
            stack.translate(pair.model.offsetX, pair.model.offsetY, pair.model.offsetZ);
            assertSameVertices(pair.body, CompiledPartTree.compile(pair.body),
                    stack, 0x00F000D0, 655360, 1F, 1F, 1F, 1F, EPS);
            assertSameVertices(pair.glow, CompiledPartTree.compile(pair.glow),
                    stack, 0x00F000F0, 655360, 1F, 1F, 1F, 1F, EPS);

            // Also verify full ShipModelBaseAdv.renderToBuffer (with static-subtree folding enabled)
            RecordingVertexConsumer vanillaFull = new RecordingVertexConsumer();
            PoseStack vStack = new PoseStack();
            vStack.pushPose();
            pair.model.applyLegacyPoseTranslation(vStack);
            vStack.scale(pair.model.scale, pair.model.scale, pair.model.scale);
            vStack.translate(pair.model.offsetX, pair.model.offsetY, pair.model.offsetZ);
            pair.model.applyLegacyPoseTranslation(vStack);
            pair.body.render(vStack, vanillaFull, 0x00F000D0, 655360, 1F, 1F, 1F, 1F);
            pair.glow.render(vStack, vanillaFull, 0x00F000F0, 655360, 1F, 1F, 1F, 1F);
            vStack.popPose();

            RecordingVertexConsumer fastFull = new RecordingVertexConsumer();
            pair.model.renderToBuffer(new PoseStack(), fastFull, 0x00F000D0, 655360, 1F, 1F, 1F, 1F);
            assertVertexListsEqual(vanillaFull.vertices, fastFull.vertices, EPS);
        }
    }

    @Test
    void geckoSupportSamplerMatchesReferenceRenderUtilsTraversal() throws Exception {
        ShipVisualTestResources.reload(ShipVisualTestResources.resources(ShipVisualTestResources.files()));
        ShipVisuals.Loaded visual = ShipVisuals.resolve(ShipVisualTestResources.id("kashima"));
        ShipVisualGeoModel geoModel = new ShipVisualGeoModel(visual);
        BakedGeoModel baked = geoModel.getBakedModel(visual.definition().model());

        // Check default pose + several perturbed poses (including multi-axis rotations, offsets, scales)
        float[][] poses = {
                {0F, 0F, 0F, 0F, 0F, 0F, 1F, 1F, 1F},
                {0.85F, -0.25F, 0.35F, 1.2F, -2.5F, 0.7F, 1F, 1F, 1F},
                {-1.15F, 0.45F, -0.2F, -0.5F, 3.0F, -1.5F, 0.9F, 1.1F, 0.95F},
                {1.4F, 0F, 0F, 0F, 0F, 0F, 1F, 1F, 1F},
                {0F, 0.9F, 0F, 0F, 0F, 0F, 1F, 1F, 1F},
                {0F, 0F, -0.7F, 0F, 0F, 0F, 1F, 1F, 1F}
        };
        GeoBone body = baked.getBone("BodyMain").orElseThrow();
        GeoBone legL = baked.getBone(visual.rig().get("leg_left")).orElseThrow();
        GeoBone legR = baked.getBone(visual.rig().get("leg_right")).orElseThrow();

        for (float[] p : poses) {
            body.setRotX(p[0] * 0.5F);
            body.setRotY(p[1]);
            body.setRotZ(p[2]);
            legL.setRotX(p[0]);
            legL.setRotY(p[1] * 0.5F);
            legL.setRotZ(p[2]);
            legL.setPosX(p[3]);
            legL.setPosY(p[4]);
            legL.setPosZ(p[5]);
            legL.setScaleX(p[6]);
            legL.setScaleY(p[7]);
            legL.setScaleZ(p[8]);
            legR.setRotX(-p[0] * 0.7F);
            legR.setRotY(p[1] * 0.3F);
            legR.setRotZ(-p[2] * 0.4F);

            float scale = visual.definition().scale();
            float expectedMinY = referenceMinimumSupportY(baked, visual.rig());
            float expectedOffset = com.lulan.shincolle.visualdata.ShipVisualPresentation
                    .postureLift(true, expectedMinY, scale) / scale;
            float actualOffset = geoModel.postureOffset(true);
            assertEquals(expectedOffset, actualOffset, EPS,
                    "postureOffset diverged from RenderUtils reference");
        }

        // Regression: tiny valid definition scales (e.g. 1e-39F) must remain finite and match exact division.
        var origDef = visual.definition();
        var tinyDef = new com.lulan.shincolle.visualdata.ShipVisualDefinition(
                origDef.model(), origDef.texture(), origDef.animation(),
                1.0E-39F, origDef.shadowRadius(), origDef.rig(), origDef.animations(),
                origDef.expressions(), origDef.glowBones(), origDef.heldItem(),
                origDef.lod(), origDef.headFollow(), origDef.appearanceBones());
        var tinyVisual = new ShipVisuals.Loaded(
                tinyDef, visual.geometry(), visual.animations(), visual.rig(),
                visual.clips(), visual.expressions(), visual.glowBones(), visual.lodBones());
        ShipVisualGeoModel tinyModel = new ShipVisualGeoModel(tinyVisual);
        BakedGeoModel tinyBaked = tinyModel.getBakedModel(tinyDef.model());
        float tinyDefault = tinyModel.postureOffset(true);
        assertTrue(Float.isFinite(tinyDefault) && tinyDefault >= 0.0F,
                "Default pose with scale=1e-39F must stay finite (not Infinity/NaN), got " + tinyDefault);
        tinyBaked.getBone(visual.rig().get("leg_left")).orElseThrow().setPosY(32.0F);
        tinyBaked.getBone(visual.rig().get("leg_right")).orElseThrow().setPosY(32.0F);
        assertEquals(0.0F, tinyModel.postureOffset(true), EPS,
                "Zero lift with scale=1e-39F must stay 0.0F (not NaN)");
        tinyBaked.getBone(visual.rig().get("leg_left")).orElseThrow().setPosY(-16.0F);
        float tinyLifted = tinyModel.postureOffset(true);
        assertTrue(Float.isFinite(tinyLifted) && tinyLifted > 0.0F,
                "Non-zero lift with scale=1e-39F must stay finite positive, got " + tinyLifted);
    }

    private static float referenceMinimumSupportY(BakedGeoModel model, Map<String, String> rig) {
        float minimum = Float.POSITIVE_INFINITY;
        PoseStack poses = new PoseStack();
        Vector3f point = new Vector3f();
        for (String role : new String[] {"leg_left", "leg_right"}) {
            String name = rig.get(role);
            GeoBone leg = name == null ? null : model.getBone(name).orElse(null);
            if (leg == null) {
                continue;
            }
            poses.pushPose();
            referenceAncestors(poses, leg.getParent());
            minimum = Math.min(minimum, referenceMinimumY(poses, leg, point));
            poses.popPose();
        }
        return minimum;
    }

    private static void referenceAncestors(PoseStack poses, GeoBone bone) {
        if (bone == null) {
            return;
        }
        referenceAncestors(poses, bone.getParent());
        RenderUtils.prepMatrixForBone(poses, bone);
    }

    private static float referenceMinimumY(PoseStack poses, GeoBone bone, Vector3f point) {
        poses.pushPose();
        RenderUtils.prepMatrixForBone(poses, bone);
        float minimum = Float.POSITIVE_INFINITY;
        for (var cube : bone.getCubes()) {
            poses.pushPose();
            RenderUtils.translateToPivotPoint(poses, cube);
            RenderUtils.rotateMatrixAroundCube(poses, cube);
            RenderUtils.translateAwayFromPivotPoint(poses, cube);
            for (var quad : cube.quads()) {
                if (quad == null) {
                    continue;
                }
                for (var vertex : quad.vertices()) {
                    poses.last().pose().transformPosition(vertex.position(), point);
                    minimum = Math.min(minimum, point.y);
                }
            }
            poses.popPose();
        }
        for (GeoBone child : bone.getChildBones()) {
            minimum = Math.min(minimum, referenceMinimumY(poses, child, point));
        }
        poses.popPose();
        return minimum;
    }

    private static ModelPartPair createPair(ShipModelBaseAdv<?> model, IShipEmotion ent) throws Exception {
        model.prepareMobModel(null, 0.45F, 0.65F, 0.3F);
        model.showEquip(ent);
        model.applyNormalPose(0.45F, 0.65F, 77.3F, 18F, -9F, ent);
        model.syncRotationGlowPart();
        var bodyField = model.getClass().getDeclaredField("BodyMain");
        var glowField = model.getClass().getDeclaredField("GlowBodyMain");
        bodyField.setAccessible(true);
        glowField.setAccessible(true);
        return new ModelPartPair(model, (ModelPart) bodyField.get(model), (ModelPart) glowField.get(model));
    }

    private static void assertSameVertices(ModelPart root, CompiledPartTree compiled, PoseStack baseStack,
                                           int light, int overlay, float r, float g, float b, float a, float eps) {
        RecordingVertexConsumer vanilla = new RecordingVertexConsumer();
        RecordingVertexConsumer fast = new RecordingVertexConsumer();

        root.render(baseStack, vanilla, light, overlay, r, g, b, a);
        compiled.render(baseStack.last(), fast, light, overlay, r, g, b, a);
        assertVertexListsEqual(vanilla.vertices, fast.vertices, eps);
    }

    private static void assertVertexListsEqual(List<Vertex> expected, List<Vertex> actual, float eps) {
        assertTrue(expected.size() > 0, "Expected non-empty vertex output");
        assertEquals(expected.size(), actual.size(), "Vertex count mismatch");
        for (int i = 0; i < expected.size(); i++) {
            Vertex v = expected.get(i);
            Vertex f = actual.get(i);
            assertEquals(v.x, f.x, eps, "x mismatch at vertex " + i);
            assertEquals(v.y, f.y, eps, "y mismatch at vertex " + i);
            assertEquals(v.z, f.z, eps, "z mismatch at vertex " + i);
            assertEquals(v.u, f.u, EPS, "u mismatch at vertex " + i);
            assertEquals(v.v, f.v, EPS, "v mismatch at vertex " + i);
            assertEquals(v.nx, f.nx, eps, "nx mismatch at vertex " + i);
            assertEquals(v.ny, f.ny, eps, "ny mismatch at vertex " + i);
            assertEquals(v.nz, f.nz, eps, "nz mismatch at vertex " + i);
            assertEquals(v.r, f.r, EPS, "r mismatch at vertex " + i);
            assertEquals(v.g, f.g, EPS, "g mismatch at vertex " + i);
            assertEquals(v.b, f.b, EPS, "b mismatch at vertex " + i);
            assertEquals(v.a, f.a, EPS, "a mismatch at vertex " + i);
            assertEquals(v.overlay, f.overlay, "overlay mismatch at vertex " + i);
            assertEquals(v.light, f.light, "light mismatch at vertex " + i);
        }
    }

    private static IShipEmotion fakeShip(int scaleLevel, boolean sitting, boolean riding) {
        RandomSource random = RandomSource.create(7L);
        return (IShipEmotion) Proxy.newProxyInstance(
                CompiledPartTreeEquivalenceTest.class.getClassLoader(),
                new Class<?>[] {IShipEmotion.class, IShipFloating.class, IShipRiderType.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getScaleLevel" -> scaleLevel;
                    case "getIsSitting" -> sitting;
                    case "getIsRiding" -> riding;
                    case "getIsSprinting", "getIsSneaking", "getIsLeashed" -> false;
                    case "getStateEmotion" -> {
                        int id = (Integer) args[0];
                        yield id == ID.S.State ? 0xFFFF : 0;
                    }
                    case "getStateFlag" -> false;
                    case "getStateMinor" -> 0;
                    case "getTickExisted" -> 120;
                    case "getAttackTick", "getRidingState", "getRiderType" -> 0;
                    case "getSwingTime" -> 0F;
                    case "getShipDepth" -> 0D;
                    case "getRand" -> random;
                    default -> {
                        Class<?> t = method.getReturnType();
                        if (t == boolean.class) yield false;
                        if (t == int.class) yield 0;
                        if (t == long.class) yield 0L;
                        if (t == float.class) yield 0F;
                        if (t == double.class) yield 0D;
                        yield null;
                    }
                });
    }

    private record ModelPartPair(ShipModelBaseAdv<?> model, ModelPart body, ModelPart glow) { }

    private record Vertex(float x, float y, float z, float r, float g, float b, float a,
                          float u, float v, int overlay, int light, float nx, float ny, float nz) { }

    private static final class RecordingVertexConsumer implements VertexConsumer {
        final List<Vertex> vertices = new ArrayList<>();

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float texU, float texV, int overlayUV, int lightmapUV,
                           float normalX, float normalY, float normalZ) {
            this.vertices.add(new Vertex(x, y, z, red, green, blue, alpha,
                    texU, texV, overlayUV, lightmapUV, normalX, normalY, normalZ));
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            return this;
        }

        @Override
        public VertexConsumer color(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            return this;
        }

        @Override
        public void endVertex() {
        }

        @Override
        public void defaultColor(int r, int g, int b, int a) {
        }

        @Override
        public void unsetDefaultColor() {
        }
    }
}
