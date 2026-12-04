package com.lulan.shincolle.client.model;

import com.lulan.shincolle.client.visual.ShipVisualGeoModel;
import com.lulan.shincolle.client.visual.ShipVisualTestResources;
import com.lulan.shincolle.client.visual.ShipVisuals;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.IShipFloating;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.reference.ID;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;
import software.bernie.geckolib.cache.object.BakedGeoModel;

import java.lang.management.ManagementFactory;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Deterministic CPU/allocation microbenchmark and bit-exact geometry verification suite
 * for ship model rendering ({@link ShipModelBaseAdv} and GeckoLib visual pose math).
 */
class ModelRenderBenchmarkTest {
    private static final boolean FULL = Boolean.parseBoolean(System.getProperty("ai.bench", "false"));
    private static final String GOLDEN_OUT = System.getProperty("model.golden.out", "");

    @Test
    void benchmarkModelRenderingHotpaths() throws Exception {
        List<BenchResult> results = new ArrayList<>();

        results.add(benchModelRender("ModelBBKongou.renderToBuffer",
                new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot())));
        results.add(benchModelRender("ModelBattleshipYamato.renderToBuffer",
                new ModelBattleshipYamato(ModelBattleshipYamato.createBodyLayer().bakeRoot())));
        results.add(benchModelRender("ModelCarrierAkagi.renderToBuffer",
                new ModelCarrierAkagi(ModelCarrierAkagi.createBodyLayer().bakeRoot())));
        results.add(benchModelRender("ModelDestroyerHibiki.renderToBuffer",
                new ModelDestroyerHibiki(ModelDestroyerHibiki.createBodyLayer().bakeRoot())));
        results.add(benchModelFullFrame("ModelBBKongou(full frame)",
                new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot())));
        results.add(benchGeckoMinimumSupportY());
        results.add(benchRealBufferBuilder("Vanilla Kongou -> BufferBuilder", false));
        results.add(benchRealBufferBuilder("Compiled Kongou -> BufferBuilder", true));

        if (FULL) {
            StringBuilder out = new StringBuilder();
            out.append("\n=== MODEL RENDER BENCHMARK RESULTS ===\n");
            out.append(String.format(Locale.ROOT,
                    "%-40s | %10s | %12s | %10s%n",
                    "Benchmark", "ns/op", "ops/sec", "bytes/op"));
            out.append("-".repeat(82)).append('\n');
            for (BenchResult r : results) {
                out.append(String.format(Locale.ROOT,
                        "%-40s | %10.1f | %12.0f | %10.1f%n",
                        r.name, r.nsPerOp, r.opsPerSec(), r.bytesPerOp));
            }
            out.append("=== END MODEL RENDER BENCHMARK RESULTS ===\n");
            System.out.print(out);
        }

        for (BenchResult r : results) {
            assertTrue(r.nsPerOp >= 0D, "Elapsed time must be non-negative for " + r.name);
            assertTrue(r.sink != 0, "Benchmark produced empty/zero output for " + r.name);
        }
    }

    @Test
    void verifyAllShipModelGeometryFingerprints() throws Exception {
        Path modelDir = Path.of("src/main/java/com/lulan/shincolle/client/model");
        List<Path> files;
        try (var stream = Files.list(modelDir)) {
            files = stream.filter(p -> p.getFileName().toString().startsWith("Model")
                            && p.getFileName().toString().endsWith(".java"))
                    .sorted()
                    .toList();
        }
        assertTrue(files.size() >= 60, "Expected >= 60 Model*.java files, found " + files.size());

        Map<String, String> hashes = new TreeMap<>();
        int checked = 0;
        for (Path file : files) {
            String simpleName = file.getFileName().toString().replace(".java", "");
            Class<?> cls = Class.forName("com.lulan.shincolle.client.model." + simpleName);
            Method createBodyLayer;
            try {
                createBodyLayer = cls.getMethod("createBodyLayer");
            } catch (NoSuchMethodException ignored) {
                continue;
            }
            LayerDefinition def = (LayerDefinition) createBodyLayer.invoke(null);
            ModelPart root = def.bakeRoot();
            String hash = fingerprintTree(root);
            hashes.put(simpleName, hash);
            checked++;
        }
        assertTrue(checked >= 60, "Expected >= 60 models with createBodyLayer, got " + checked);

        if (!GOLDEN_OUT.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            hashes.forEach((k, v) -> sb.append(k).append('=').append(v).append('\n'));
            Files.writeString(Path.of(GOLDEN_OUT), sb.toString());
        }
        String goldenCheck = System.getProperty("model.golden.check", "");
        if (!goldenCheck.isEmpty()) {
            List<String> lines = Files.readAllLines(Path.of(goldenCheck));
            assertEquals(lines.size(), hashes.size(), "Model count changed");
            for (String line : lines) {
                int eq = line.indexOf('=');
                String name = line.substring(0, eq);
                String expected = line.substring(eq + 1);
                assertEquals(expected, hashes.get(name), "Geometry fingerprint mismatch for " + name);
            }
        }
    }

    private BenchResult benchModelRender(String name, ShipModelBaseAdv<?> model) {
        IShipEmotion ent = fakeShip(0, false, false);
        model.prepareMobModel(null, 0.4F, 0.5F, 0.25F);
        model.showEquip(ent);
        model.applyNormalPose(0.4F, 0.5F, 42.25F, 12F, -5F, ent);
        model.syncRotationGlowPart();

        CountingVertexConsumer sink = new CountingVertexConsumer();
        PoseStack poseStack = new PoseStack();
        int warmup = FULL ? 800 : 15;
        int iters = FULL ? 4_000 : 30;
        return measure(name, warmup, iters, () -> {
            sink.reset();
            model.renderToBuffer(poseStack, sink, 0xF000F0, 0, 1F, 1F, 1F, 1F);
            return sink.count + Float.floatToRawIntBits(sink.checksum);
        }, 1);
    }

    private BenchResult benchModelFullFrame(String name, ShipModelBaseAdv<?> model) {
        IShipEmotion ent = fakeShip(0, false, false);
        CountingVertexConsumer sink = new CountingVertexConsumer();
        PoseStack poseStack = new PoseStack();
        int warmup = FULL ? 800 : 15;
        int iters = FULL ? 4_000 : 30;
        final float[] tick = {10F};
        return measure(name, warmup, iters, () -> {
            float f2 = (tick[0] += 0.25F);
            sink.reset();
            model.prepareMobModel(null, 0.4F, 0.5F, 0.25F);
            model.showEquip(ent);
            model.applyNormalPose(0.4F, 0.5F, f2, 12F, -5F, ent);
            model.syncRotationGlowPart();
            model.renderToBuffer(poseStack, sink, 0xF000F0, 0, 1F, 1F, 1F, 1F);
            return sink.count + Float.floatToRawIntBits(sink.checksum);
        }, 1);
    }

    private BenchResult benchGeckoMinimumSupportY() throws Exception {
        ShipVisuals.Loaded visual = loadKashimaVisual();
        ShipVisualGeoModel geoModel = new ShipVisualGeoModel(visual);
        BakedGeoModel baked = geoModel.getBakedModel(visual.definition().model());
        int warmup = FULL ? 5_000 : 30;
        int iters = FULL ? 30_000 : 60;
        return measure("ShipVisualGeoModel.postureOffset", warmup, iters, () -> {
            float y = geoModel.postureOffset(true);
            return Float.floatToRawIntBits(y) + baked.topLevelBones().size();
        }, 1);
    }

    private BenchResult benchRealBufferBuilder(String name, boolean compiled) throws Exception {
        ModelBBKongou model = new ModelBBKongou(ModelBBKongou.createBodyLayer().bakeRoot());
        IShipEmotion ent = fakeShip(0, false, false);
        model.prepareMobModel(null, 0.4F, 0.5F, 0.25F);
        model.showEquip(ent);
        model.applyNormalPose(0.4F, 0.5F, 42.25F, 12F, -5F, ent);
        model.syncRotationGlowPart();

        var bodyField = ModelBBKongou.class.getDeclaredField("BodyMain");
        var glowField = ModelBBKongou.class.getDeclaredField("GlowBodyMain");
        bodyField.setAccessible(true);
        glowField.setAccessible(true);
        ModelPart body = (ModelPart) bodyField.get(model);
        ModelPart glow = (ModelPart) glowField.get(model);

        BufferBuilder bb = new BufferBuilder(256 * 1024);
        PoseStack poseStack = new PoseStack();
        int warmup = FULL ? 600 : 10;
        int iters = FULL ? 3_000 : 20;
        return measure(name, warmup, iters, () -> {
            bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.NEW_ENTITY);
            if (compiled) {
                model.renderToBuffer(poseStack, bb, 0xF000F0, 0, 1F, 1F, 1F, 1F);
            } else {
                poseStack.pushPose();
                model.applyLegacyPoseTranslation(poseStack);
                poseStack.scale(model.scale, model.scale, model.scale);
                poseStack.translate(model.offsetX, model.offsetY, model.offsetZ);
                model.applyLegacyPoseTranslation(poseStack);
                body.render(poseStack, bb, 0xF000F0, 0, 1F, 1F, 1F, 1F);
                glow.render(poseStack, bb, 0xF000F0, 0, 1F, 1F, 1F, 1F);
                poseStack.popPose();
            }
            BufferBuilder.RenderedBuffer rendered = bb.end();
            int vc = rendered.drawState().vertexCount();
            rendered.release();
            return vc;
        }, 1);
    }

    private static ShipVisuals.Loaded loadKashimaVisual() throws Exception {
        ShipVisualTestResources.reload(ShipVisualTestResources.resources(ShipVisualTestResources.files()));
        return ShipVisuals.resolve(ShipVisualTestResources.id("kashima"));
    }

    private static String fingerprintTree(ModelPart root) throws Exception {
        MessageDigest sha = MessageDigest.getInstance("SHA-256");
        ByteBuffer buf = ByteBuffer.allocate(64);
        PoseStack identity = new PoseStack();
        PoseStack.Pose identityPose = identity.last();
        VertexConsumer hasher = new DigestVertexConsumer(sha, buf);
        root.visit(new PoseStack(), (pose, path, cubeIndex, cube) -> {
            sha.update(path.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            buf.clear();
            buf.putInt(cubeIndex);
            buf.putFloat(cube.minX).putFloat(cube.minY).putFloat(cube.minZ);
            buf.putFloat(cube.maxX).putFloat(cube.maxY).putFloat(cube.maxZ);
            sha.update(buf.array(), 0, buf.position());
            cube.compile(identityPose, hasher, 0, 0, 1F, 1F, 1F, 1F);
        });
        // Also hash initial poses of all parts in deterministic order
        root.getAllParts().forEach(part -> {
            PartPose p = part.getInitialPose();
            buf.clear();
            buf.putFloat(p.x).putFloat(p.y).putFloat(p.z);
            buf.putFloat(p.xRot).putFloat(p.yRot).putFloat(p.zRot);
            sha.update(buf.array(), 0, buf.position());
        });
        return HexFormat.of().formatHex(sha.digest());
    }

    private static IShipEmotion fakeShip(int scaleLevel, boolean sitting, boolean riding) {
        RandomSource random = RandomSource.create(1L);
        return (IShipEmotion) Proxy.newProxyInstance(
                ModelRenderBenchmarkTest.class.getClassLoader(),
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
                    case "getTickExisted" -> 100;
                    case "getAttackTick", "getRidingState", "getRiderType" -> 0;
                    case "getSwingTime" -> 0F;
                    case "getShipDepth" -> 0D;
                    case "getRand" -> random;
                    default -> defaultReturn(method.getReturnType());
                });
    }

    private static Object defaultReturn(Class<?> type) {
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0F;
        if (type == double.class) return 0D;
        return null;
    }

    private static BenchResult measure(String name, int warmup, int iterations, IntSupplier body, int opsPerIter) {
        int sink = 0;
        for (int i = 0; i < warmup; i++) {
            sink += body.getAsInt();
        }
        long allocBefore = currentThreadAllocatedBytes();
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            sink += body.getAsInt();
        }
        long elapsed = System.nanoTime() - start;
        long allocAfter = currentThreadAllocatedBytes();
        long totalOps = (long) iterations * opsPerIter;
        double nsPerOp = (double) elapsed / totalOps;
        double bytesPerOp = (allocBefore >= 0L && allocAfter >= allocBefore)
                ? (double) (allocAfter - allocBefore) / totalOps : -1D;
        return new BenchResult(name, nsPerOp, bytesPerOp, sink);
    }

    private static long currentThreadAllocatedBytes() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean sunBean && sunBean.isThreadAllocatedMemorySupported()) {
            return sunBean.getCurrentThreadAllocatedBytes();
        }
        return -1L;
    }

    private record BenchResult(String name, double nsPerOp, double bytesPerOp, int sink) {
        double opsPerSec() {
            return nsPerOp > 0D ? 1_000_000_000D / nsPerOp : 0D;
        }
    }

    private static final class CountingVertexConsumer implements VertexConsumer {
        int count;
        float checksum;

        void reset() {
            this.count = 0;
            this.checksum = 0F;
        }

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float texU, float texV, int overlayUV, int lightmapUV,
                           float normalX, float normalY, float normalZ) {
            this.count++;
            this.checksum += x + y + z + texU + texV + normalX + normalY + normalZ;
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

    private static final class DigestVertexConsumer implements VertexConsumer {
        private final MessageDigest sha;
        private final ByteBuffer buf;

        private DigestVertexConsumer(MessageDigest sha, ByteBuffer buf) {
            this.sha = sha;
            this.buf = buf;
        }

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float texU, float texV, int overlayUV, int lightmapUV,
                           float normalX, float normalY, float normalZ) {
            this.buf.clear();
            this.buf.putFloat(x).putFloat(y).putFloat(z)
                    .putFloat(texU).putFloat(texV)
                    .putFloat(normalX).putFloat(normalY).putFloat(normalZ);
            this.sha.update(this.buf.array(), 0, this.buf.position());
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
