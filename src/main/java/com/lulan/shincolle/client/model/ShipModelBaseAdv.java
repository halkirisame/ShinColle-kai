package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.ID;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.NoSuchElementException;
import java.util.function.Function;

/**
 * Base model class for ShinColle ship entities (1.20.1 port).
 * <p>
 * Replaces the old ShipModelBaseAdv which extended ModelBase.
 * All ship models extend this class and implement their own
 * createBodyLayer() static method for part definitions.
 */
public abstract class ShipModelBaseAdv<T extends Entity> extends EntityModel<T> implements IModelEmotionAdv {

    protected float scale = 1F;
    protected float offsetX = 0F;
    protected float offsetY = 0F;
    protected float offsetZ = 0F;
    // Held item support fields
    protected ModelPart[] armMain;
    protected ModelPart[] armOff;
    protected float[] offsetItem = new float[]{0F, 0F, 0F};
    protected float[] rotateItem = new float[]{0F, 0F, 0F};
    protected float[] offsetBlock = new float[]{0F, 0F, 0F};
    protected float[] rotateBlock = new float[]{0F, 0F, 0F};
    // Face parts (for emotion system)
    protected ModelPart Face0;
    protected ModelPart Face1;
    protected ModelPart Face2;
    protected ModelPart Face3;
    protected ModelPart Face4;
    protected ModelPart Mouth0;
    protected ModelPart Mouth1;
    protected ModelPart Mouth2;
    protected ModelPart Flush0;
    protected ModelPart Flush1;
    private boolean offsetBaseInitialized = false;
    private float baseOffsetX = 0F;
    private float baseOffsetY = 0F;
    private float baseOffsetZ = 0F;
    private float legacyPoseX;
    private float legacyPoseY;
    private float legacyPoseZ;
    private ModelPart[] legacyOffsetParts = new ModelPart[8];
    private int legacyOffsetPartCount;
    private final Matrix4f renderScratchPose = new Matrix4f();
    private final Matrix3f renderScratchNormal = new Matrix3f();
    private ModelPart compiledPart0;
    private CompiledPartTree compiledTree0;
    private ModelPart compiledPart1;
    private CompiledPartTree compiledTree1;
    private ModelPart compiledPart2;
    private CompiledPartTree compiledTree2;
    private IdentityHashMap<ModelPart, CompiledPartTree> compiledTreeOverflow;
    private IdentityHashMap<ModelPart, Boolean> referencedPartsCache;

    public ShipModelBaseAdv() {
        super();
    }

    /** For models whose faces must be culled (the default render type draws both sides). */
    protected ShipModelBaseAdv(Function<ResourceLocation, RenderType> renderType) {
        super(renderType);
    }

    /**
     * Helper: add a single textured box child part with offset only.
     */
    protected static PartDefinition addBox(PartDefinition parent, String name, int u, int v,
                                           float ox, float oy, float oz,
                                           float sx, float sy, float sz,
                                           float px, float py, float pz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(ox, oy, oz, sx, sy, sz),
                PartPose.offset(px, py, pz));
    }

    /**
     * Helper: add a single textured box child part with offset and rotation.
     */
    protected static PartDefinition addBox(PartDefinition parent, String name, int u, int v,
                                           float ox, float oy, float oz,
                                           float sx, float sy, float sz,
                                           float px, float py, float pz,
                                           float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().texOffs(u, v).addBox(ox, oy, oz, sx, sy, sz),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    /**
     * Helper: add a mirrored textured box child part with offset only.
     */
    protected static PartDefinition addMirroredBox(PartDefinition parent, String name, int u, int v,
                                                   float ox, float oy, float oz,
                                                   float sx, float sy, float sz,
                                                   float px, float py, float pz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().mirror().texOffs(u, v).addBox(ox, oy, oz, sx, sy, sz),
                PartPose.offset(px, py, pz));
    }

    /**
     * Helper: add a mirrored textured box child part with offset and rotation.
     */
    protected static PartDefinition addMirroredBox(PartDefinition parent, String name, int u, int v,
                                                   float ox, float oy, float oz,
                                                   float sx, float sy, float sz,
                                                   float px, float py, float pz,
                                                   float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name,
                CubeListBuilder.create().mirror().texOffs(u, v).addBox(ox, oy, oz, sx, sy, sz),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    /**
     * Helper: add an empty pivot child part with offset only.
     */
    protected static PartDefinition addEmpty(PartDefinition parent, String name,
                                             float px, float py, float pz) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.offset(px, py, pz));
    }

    /**
     * Helper: add an empty pivot child part with offset and rotation.
     */
    protected static PartDefinition addEmpty(PartDefinition parent, String name,
                                             float px, float py, float pz,
                                             float rx, float ry, float rz) {
        return parent.addOrReplaceChild(name, CubeListBuilder.create(),
                PartPose.offsetAndRotation(px, py, pz, rx, ry, rz));
    }

    /**
     * Helper: add default face parts to a PartDefinition (the glow head).
     * Call from createBodyLayer() in subclass to add Face0-4, Mouth0-2, Flush0-1.
     */
    protected static void addDefaultFaceParts(PartDefinition glowHead) {
        addFaceParts(glowHead, -12.2F, -4.2F, -3.0F, -6.9F);
    }

    protected static void addFaceParts(PartDefinition glowHead, float faceY, float mouthY,
                                       float flushY, float flushZ) {
        addFaceParts(glowHead, faceY, mouthY, flushY, flushZ, DEFAULT_MOUTH_UV, DEFAULT_FLUSH_UV);
    }

    /** Texture offsets of Mouth0-2 as {u0, v0, u1, v1, u2, v2}. */
    protected static final int[] DEFAULT_MOUTH_UV = {100, 53, 100, 58, 114, 53};
    /** Texture offset shared by Flush0-1 as {u, v}. */
    protected static final int[] DEFAULT_FLUSH_UV = {114, 58};

    protected static void addFaceParts(PartDefinition glowHead, float faceY, float mouthY,
                                       float flushY, float flushZ, int[] mouthUv, int[] flushUv) {
        glowHead.addOrReplaceChild("Face0",
                CubeListBuilder.create().texOffs(98, 63)
                        .addBox(-7.0F, 0.0F, -0.5F, 14, 12, 1),
                PartPose.offset(0.0F, faceY, -6.1F));
        glowHead.addOrReplaceChild("Face1",
                CubeListBuilder.create().texOffs(98, 76)
                        .addBox(-7.0F, 0.0F, -0.5F, 14, 12, 1),
                PartPose.offset(0.0F, faceY, -6.1F));
        glowHead.addOrReplaceChild("Face2",
                CubeListBuilder.create().texOffs(98, 89)
                        .addBox(-7.0F, 0.0F, -0.5F, 14, 12, 1),
                PartPose.offset(0.0F, faceY, -6.1F));
        glowHead.addOrReplaceChild("Face3",
                CubeListBuilder.create().texOffs(98, 102)
                        .addBox(-7.0F, 0.0F, -0.5F, 14, 12, 1),
                PartPose.offset(0.0F, faceY, -6.1F));
        glowHead.addOrReplaceChild("Face4",
                CubeListBuilder.create().texOffs(98, 115)
                        .addBox(-7.0F, 0.0F, -0.5F, 14, 12, 1),
                PartPose.offset(0.0F, faceY, -6.1F));
        glowHead.addOrReplaceChild("Mouth0",
                CubeListBuilder.create().texOffs(mouthUv[0], mouthUv[1])
                        .addBox(-3.0F, 0.0F, -0.5F, 6, 4, 1),
                PartPose.offset(0.0F, mouthY, -6.2F));
        glowHead.addOrReplaceChild("Mouth1",
                CubeListBuilder.create().texOffs(mouthUv[2], mouthUv[3])
                        .addBox(-3.0F, 0.0F, -0.5F, 6, 4, 1),
                PartPose.offset(0.0F, mouthY, -6.2F));
        glowHead.addOrReplaceChild("Mouth2",
                CubeListBuilder.create().texOffs(mouthUv[4], mouthUv[5])
                        .addBox(-3.0F, 0.0F, -0.5F, 6, 4, 1),
                PartPose.offset(0.0F, mouthY, -6.2F));
        glowHead.addOrReplaceChild("Flush0",
                CubeListBuilder.create().texOffs(flushUv[0], flushUv[1])
                        .addBox(-1.0F, 0.0F, -0.5F, 2, 1, 0),
                PartPose.offset(-6F, flushY, flushZ));
        glowHead.addOrReplaceChild("Flush1",
                CubeListBuilder.create().texOffs(flushUv[0], flushUv[1])
                        .addBox(-1.0F, 0.0F, -0.5F, 2, 1, 0),
                PartPose.offset(6F, flushY, flushZ));
    }

    private static ModelPart getOptionalChild(ModelPart parent, String childName) {
        try {
            return parent.getChild(childName);
        } catch (NoSuchElementException ignored) {
            return null;
        }
    }

    /**
     * Helper: load face parts from a ModelPart (the glow head).
     * Call from constructor after getting the glow head part.
     */
    protected void loadFaceParts(ModelPart glowHead) {
        // [PORT] 1.10.2 -> 1.20.1: some migrated models omit parts; missing face parts
        // should disable expressions instead of crashing renderer bootstrap.
        this.Face0 = getOptionalChild(glowHead, "Face0");
        this.Face1 = getOptionalChild(glowHead, "Face1");
        this.Face2 = getOptionalChild(glowHead, "Face2");
        this.Face3 = getOptionalChild(glowHead, "Face3");
        this.Face4 = getOptionalChild(glowHead, "Face4");
        this.Mouth0 = getOptionalChild(glowHead, "Mouth0");
        this.Mouth1 = getOptionalChild(glowHead, "Mouth1");
        this.Mouth2 = getOptionalChild(glowHead, "Mouth2");
        this.Flush0 = getOptionalChild(glowHead, "Flush0");
        this.Flush1 = getOptionalChild(glowHead, "Flush1");
    }

    public float getScale() {
        return this.scale;
    }

    public float getOffsetY() {
        return this.offsetY;
    }

    /** Constructor-set base offsetY, kept apart from the per-frame bobbing added in setupAnim. */
    protected final float getBaseOffsetY() {
        captureBaseOffsetsIfNeeded();
        return this.baseOffsetY;
    }

    /**
     * Record upstream pose translation independently of the model's base placement.
     * In 1.10.2 RenderLivingBase and model.render both called setRotationAngles.
     * Models explicitly apply this translation in each original matrix scope;
     * animation and emotion side effects themselves still execute only once.
     */
    protected final void translateLegacyPose(float x, float y, float z) {
        this.legacyPoseX += x;
        this.legacyPoseY += y;
        this.legacyPoseZ += z;
    }

    /** Apply the recorded translation; zero for models that do not opt into it. */
    public final void applyLegacyPoseTranslation(PoseStack poseStack) {
        if (this.legacyPoseX != 0F || this.legacyPoseY != 0F || this.legacyPoseZ != 0F) {
            poseStack.translate(this.legacyPoseX, this.legacyPoseY, this.legacyPoseZ);
        }
    }

    /**
     * Render a single {@link ModelPart} subtree via its cached {@link CompiledPartTree}
     * without per-frame pose/vector allocations.
     */
    protected final void renderCompiled(ModelPart part, PoseStack poseStack, VertexConsumer buffer,
                                        int packedLight, int packedOverlay,
                                        float red, float green, float blue, float alpha) {
        if (part == null) {
            return;
        }
        getOrCompileTree(part).render(poseStack.last(), buffer,
                packedLight, packedOverlay, red, green, blue, alpha);
    }

    /**
     * Standard ship render path: legacy pose translation + scale + offset + legacy pose translation,
     * followed by compiled main body and full-bright glow body rendering with zero heap allocations.
     */
    protected final void renderShipModel(PoseStack poseStack, VertexConsumer buffer,
                                         int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha,
                                         ModelPart body, ModelPart glow) {
        renderShipModel(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha,
                body, glow, null);
    }

    /**
     * Standard ship render path with a secondary full-bright glow root.
     */
    protected final void renderShipModel(PoseStack poseStack, VertexConsumer buffer,
                                         int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha,
                                         ModelPart body, ModelPart glow, ModelPart glow2) {
        PoseStack.Pose entry = poseStack.last();
        Matrix4f pose = this.renderScratchPose.set(entry.pose());
        Matrix3f normal = this.renderScratchNormal.set(entry.normal());
        boolean hasLegacy = this.legacyPoseX != 0F || this.legacyPoseY != 0F || this.legacyPoseZ != 0F;
        if (hasLegacy) {
            pose.translate(this.legacyPoseX, this.legacyPoseY, this.legacyPoseZ);
        }
        float s = this.scale;
        if (s != 1F) {
            pose.scale(s, s, s);
            if (s < 0F) {
                normal.scale(-1F);
            }
        }
        if (this.offsetX != 0F || this.offsetY != 0F || this.offsetZ != 0F) {
            pose.translate(this.offsetX, this.offsetY, this.offsetZ);
        }
        if (hasLegacy) {
            pose.translate(this.legacyPoseX, this.legacyPoseY, this.legacyPoseZ);
        }
        if (body != null) {
            getOrCompileTree(body).render(pose, normal, buffer,
                    packedLight, packedOverlay, red, green, blue, alpha);
        }
        if (glow != null) {
            getOrCompileTree(glow).render(pose, normal, buffer,
                    0xF000F0, packedOverlay, red, green, blue, alpha);
        }
        if (glow2 != null) {
            getOrCompileTree(glow2).render(pose, normal, buffer,
                    0xF000F0, packedOverlay, red, green, blue, alpha);
        }
    }

    /**
     * Scaled render path without legacy pose translation (mounts, summons, airplanes).
     */
    protected final void renderScaledModel(PoseStack poseStack, VertexConsumer buffer,
                                           int packedLight, int packedOverlay,
                                           float red, float green, float blue, float alpha,
                                           ModelPart body, ModelPart glow) {
        renderScaledModel(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha,
                body, glow, null);
    }

    /**
     * Scaled render path without legacy pose translation, with a secondary glow root.
     */
    protected final void renderScaledModel(PoseStack poseStack, VertexConsumer buffer,
                                           int packedLight, int packedOverlay,
                                           float red, float green, float blue, float alpha,
                                           ModelPart body, ModelPart glow, ModelPart glow2) {
        PoseStack.Pose entry = poseStack.last();
        Matrix4f pose = this.renderScratchPose.set(entry.pose());
        Matrix3f normal = this.renderScratchNormal.set(entry.normal());
        float s = this.scale;
        if (s != 1F) {
            pose.scale(s, s, s);
            if (s < 0F) {
                normal.scale(-1F);
            }
        }
        if (this.offsetX != 0F || this.offsetY != 0F || this.offsetZ != 0F) {
            pose.translate(this.offsetX, this.offsetY, this.offsetZ);
        }
        if (body != null) {
            getOrCompileTree(body).render(pose, normal, buffer,
                    packedLight, packedOverlay, red, green, blue, alpha);
        }
        if (glow != null) {
            getOrCompileTree(glow).render(pose, normal, buffer,
                    0xF000F0, packedOverlay, red, green, blue, alpha);
        }
        if (glow2 != null) {
            getOrCompileTree(glow2).render(pose, normal, buffer,
                    0xF000F0, packedOverlay, red, green, blue, alpha);
        }
    }

    private CompiledPartTree getOrCompileTree(ModelPart part) {
        if (part == this.compiledPart0) {
            return this.compiledTree0;
        }
        if (part == this.compiledPart1) {
            return this.compiledTree1;
        }
        if (part == this.compiledPart2) {
            return this.compiledTree2;
        }
        IdentityHashMap<ModelPart, Boolean> dynamicParts = getReferencedParts();
        if (this.compiledPart0 == null) {
            CompiledPartTree tree = CompiledPartTree.compile(part, dynamicParts);
            this.compiledPart0 = part;
            this.compiledTree0 = tree;
            return tree;
        }
        if (this.compiledPart1 == null) {
            CompiledPartTree tree = CompiledPartTree.compile(part, dynamicParts);
            this.compiledPart1 = part;
            this.compiledTree1 = tree;
            return tree;
        }
        if (this.compiledPart2 == null) {
            CompiledPartTree tree = CompiledPartTree.compile(part, dynamicParts);
            this.compiledPart2 = part;
            this.compiledTree2 = tree;
            return tree;
        }
        if (this.compiledTreeOverflow == null) {
            this.compiledTreeOverflow = new IdentityHashMap<>(4);
        }
        CompiledPartTree existing = this.compiledTreeOverflow.get(part);
        if (existing == null) {
            existing = CompiledPartTree.compile(part, dynamicParts);
            this.compiledTreeOverflow.put(part, existing);
        }
        return existing;
    }

    /**
     * Collect all {@link ModelPart} instances directly held by fields of this model instance so
     * {@link CompiledPartTree} can fold provably unreferenced static subtrees into their nearest
     * dynamic ancestor without risking missed runtime animations or visibility toggles.
     */
    private IdentityHashMap<ModelPart, Boolean> getReferencedParts() {
        IdentityHashMap<ModelPart, Boolean> cached = this.referencedPartsCache;
        if (cached != null) {
            return cached;
        }
        IdentityHashMap<ModelPart, Boolean> refs = new IdentityHashMap<>(48);
        for (Class<?> cls = this.getClass(); cls != null && cls != Object.class; cls = cls.getSuperclass()) {
            for (Field field : cls.getDeclaredFields()) {
                Class<?> type = field.getType();
                if (type != ModelPart.class && type != ModelPart[].class) {
                    continue;
                }
                if (cls == ShipModelBaseAdv.class && field.getName().startsWith("compiledPart")) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(this);
                    if (value instanceof ModelPart mp) {
                        refs.put(mp, Boolean.TRUE);
                    } else if (value instanceof ModelPart[] arr) {
                        for (ModelPart mp : arr) {
                            if (mp != null) {
                                refs.put(mp, Boolean.TRUE);
                            }
                        }
                    }
                } catch (RuntimeException | IllegalAccessException ignored) {
                    // Fail safe: disable static folding if reflection is restricted.
                    return null;
                }
            }
        }
        this.referencedPartsCache = refs;
        return refs;
    }

    private void trackLegacyOffsetPart(ModelPart part) {
        ModelPart[] arr = this.legacyOffsetParts;
        int n = this.legacyOffsetPartCount;
        for (int i = 0; i < n; i++) {
            if (arr[i] == part) {
                return;
            }
        }
        if (n == arr.length) {
            arr = Arrays.copyOf(arr, n * 2);
            this.legacyOffsetParts = arr;
        }
        arr[n] = part;
        this.legacyOffsetPartCount = n + 1;
    }

    // Old ModelRenderer offsets were parent-space block units, before pivot/rotation.
    // ModelPart's baked pivot is in pixels. Upstream ship poses do not animate pivots.
    protected final void setLegacyPartOffsetX(ModelPart part, float value) {
        trackLegacyOffsetPart(part);
        part.x = part.getInitialPose().x + value * 16F;
    }

    protected final void setLegacyPartOffsetY(ModelPart part, float value) {
        trackLegacyOffsetPart(part);
        part.y = part.getInitialPose().y + value * 16F;
    }

    protected final void setLegacyPartOffsetZ(ModelPart part, float value) {
        trackLegacyOffsetPart(part);
        part.z = part.getInitialPose().z + value * 16F;
    }

    protected final float getLegacyPartOffsetX(ModelPart part) {
        return (part.x - part.getInitialPose().x) / 16F;
    }

    protected final float getLegacyPartOffsetY(ModelPart part) {
        return (part.y - part.getInitialPose().y) / 16F;
    }

    protected final float getLegacyPartOffsetZ(ModelPart part) {
        return (part.z - part.getInitialPose().z) / 16F;
    }

    @Override
    public void prepareMobModel(T entity, float limbSwing, float limbSwingAmount, float partialTick) {
        super.prepareMobModel(entity, limbSwing, limbSwingAmount, partialTick);
        captureBaseOffsetsIfNeeded();
        // Keep constructor base placement and per-frame pose movement independent.
        // Shared model instances must not carry offsets into the next entity/frame.
        resetOffsetsToBase();
        this.legacyPoseX = this.legacyPoseY = this.legacyPoseZ = 0F;
        ModelPart[] parts = this.legacyOffsetParts;
        for (int i = 0, n = this.legacyOffsetPartCount; i < n; i++) {
            ModelPart part = parts[i];
            PartPose initial = part.getInitialPose();
            part.x = initial.x;
            part.y = initial.y;
            part.z = initial.z;
        }
    }

    private void captureBaseOffsetsIfNeeded() {
        if (this.offsetBaseInitialized) {
            return;
        }

        this.baseOffsetX = this.offsetX;
        this.baseOffsetY = this.offsetY;
        this.baseOffsetZ = this.offsetZ;
        this.offsetBaseInitialized = true;
    }

    private void resetOffsetsToBase() {
        this.offsetX = this.baseOffsetX;
        this.offsetY = this.baseOffsetY;
        this.offsetZ = this.baseOffsetZ;
    }

    /**
     * Get the arm ModelPart chain from body to hand for the specified side.
     * Subclasses should set armMain/armOff in their constructors.
     */
    public ModelPart[] getArmForSide(HumanoidArm side) {
        return side == HumanoidArm.RIGHT ? this.armMain : this.armOff;
    }

    /** Apply the model-sized arm pivots before drawing an item in that hand. */
    public final boolean applyHeldItemArmTransform(PoseStack poseStack, HumanoidArm side) {
        ModelPart[] chain = getArmForSide(side);
        if (chain == null) {
            return false;
        }
        poseStack.scale(this.scale, this.scale, this.scale);
        for (ModelPart part : chain) {
            part.translateAndRotate(poseStack);
        }
        return true;
    }

    /**
     * Get the held item rendering offset for this model.
     * Override in subclasses for custom positioning.
     *
     * @param ent  the ship entity
     * @param side which arm
     * @param type 0 = item, 1 = block
     */
    public float[] getHeldItemOffset(IShipEmotion ent, HumanoidArm side, int type) {
        return type == 0 ? this.offsetItem : this.offsetBlock;
    }

    /**
     * Get the held item rendering rotation for this model.
     * Override in subclasses for custom rotation.
     *
     * @param ent  the ship entity
     * @param side which arm
     * @param type 0 = item, 1 = block
     */
    public float[] getHeldItemRotate(IShipEmotion ent, HumanoidArm side, int type) {
        return type == 0 ? this.rotateItem : this.rotateBlock;
    }

    // ========== Emotion Methods (ported from ShipModelBaseAdv) ==========

    @Override
    public void setFace(int emo) {
        if (this.Face0 != null)
            this.Face0.visible = (emo == 0 || emo == 5);
        if (this.Face1 != null)
            this.Face1.visible = (emo == 1 || emo == 6);
        if (this.Face2 != null)
            this.Face2.visible = (emo == 2 || emo == 7);
        if (this.Face3 != null)
            this.Face3.visible = (emo == 3 || emo == 8);
        if (this.Face4 != null)
            this.Face4.visible = (emo == 4 || emo == 9);

        // Reset Y rotation, then flip if emo >= 5
        if (emo >= 0 && emo <= 4) {
            if (emo == 0 && this.Face0 != null)
                this.Face0.yRot = 0F;
            if (emo == 1 && this.Face1 != null)
                this.Face1.yRot = 0F;
            if (emo == 2 && this.Face2 != null)
                this.Face2.yRot = 0F;
            if (emo == 3 && this.Face3 != null)
                this.Face3.yRot = 0F;
            if (emo == 4 && this.Face4 != null)
                this.Face4.yRot = 0F;
        } else {
            int base = emo - 5;
            if (base == 0 && this.Face0 != null)
                this.Face0.yRot = 3.14159F;
            if (base == 1 && this.Face1 != null)
                this.Face1.yRot = 3.14159F;
            if (base == 2 && this.Face2 != null)
                this.Face2.yRot = 3.14159F;
            if (base == 3 && this.Face3 != null)
                this.Face3.yRot = 3.14159F;
            if (base == 4 && this.Face4 != null)
                this.Face4.yRot = 3.14159F;
        }
    }

    @Override
    public void setMouth(int emo) {
        if (this.Mouth0 != null)
            this.Mouth0.visible = (emo == 0 || emo == 3);
        if (this.Mouth1 != null)
            this.Mouth1.visible = (emo == 1 || emo == 4);
        if (this.Mouth2 != null)
            this.Mouth2.visible = (emo == 2 || emo == 5);

        if (emo <= 2) {
            if (emo == 0 && this.Mouth0 != null)
                this.Mouth0.yRot = 0F;
            if (emo == 1 && this.Mouth1 != null)
                this.Mouth1.yRot = 0F;
            if (emo == 2 && this.Mouth2 != null)
                this.Mouth2.yRot = 0F;
        } else {
            if (emo == 3 && this.Mouth0 != null)
                this.Mouth0.yRot = 3.14159F;
            if (emo == 4 && this.Mouth1 != null)
                this.Mouth1.yRot = 3.14159F;
            if (emo == 5 && this.Mouth2 != null)
                this.Mouth2.yRot = 3.14159F;
        }
    }

    @Override
    public void setFlush(boolean show) {
        if (this.Flush0 != null)
            this.Flush0.visible = show;
        if (this.Flush1 != null)
            this.Flush1.visible = show;
    }

    @Override
    public void setFaceNormal(IShipEmotion ent) {
        this.setFace(0);
        if (ent.getStateEmotion(ID.S.Emotion4) == ID.Emotion.BORED && (ent.getTickExisted() & 255) > 160) {
            this.setMouth(3);
        } else {
            this.setMouth(0);
        }
    }

    @Override
    public void setFaceBlink0(IShipEmotion ent) {
        this.setFace(0);
    }

    @Override
    public void setFaceBlink1(IShipEmotion ent) {
        this.setFace(1);
    }

    @Override
    public void setFaceCry(IShipEmotion ent) {
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 255;
        if (t < 128) {
            this.setFace(6);
            this.setMouth(t < 64 ? 5 : 2);
        } else {
            this.setFace(7);
            this.setMouth(2);
        }
    }

    @Override
    public void setFaceAttack(IShipEmotion ent) {
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 511;
        if (t < 128) {
            this.setFace(1);
            this.setMouth(t < 64 ? 0 : 2);
        } else if (t < 256) {
            this.setFace(2);
            this.setMouth(t < 180 ? 0 : 1);
        } else if (t < 384) {
            this.setFace(3);
            this.setMouth(t < 320 ? 0 : 4);
        } else {
            this.setFace(8);
            this.setMouth(t < 450 ? 0 : 1);
        }
    }

    @Override
    public void setFaceDamaged(IShipEmotion ent) {
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 511;
        if (t < 200) {
            this.setFace(6);
            this.setMouth(t < 60 ? 5 : 2);
        } else if (t < 400) {
            this.setFace(3);
            this.setMouth(t < 250 ? 0 : 4);
        } else {
            this.setFace(9);
            this.setMouth(t < 450 ? 0 : 1);
        }
    }

    @Override
    public void setFaceScorn(IShipEmotion ent) {
        this.setFace(2);
        this.setMouth(1);
    }

    @Override
    public void setFaceHungry(IShipEmotion ent) {
        this.setFace(4);
        this.setMouth(2);
    }

    @Override
    public void setFaceAngry(IShipEmotion ent) {
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 255;
        if (t < 128) {
            this.setFace(1);
            this.setMouth(t < 64 ? 0 : 1);
        } else {
            this.setFace(2);
            this.setMouth(t < 170 ? 1 : 2);
        }
    }

    @Override
    public void setFaceBored(IShipEmotion ent) {
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 511;
        if (t < 170) {
            this.setFace(5);
            this.setMouth(t < 80 ? 0 : 4);
        } else if (t < 340) {
            this.setFace(8);
            this.setMouth(0);
        } else {
            this.setFace(0);
            this.setMouth(0);
        }
    }

    @Override
    public void setFaceShy(IShipEmotion ent) {
        this.setFlush(true);
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 255;
        if (t < 140) {
            this.setFace(0);
            this.setMouth(t < 80 ? 3 : 2);
        } else {
            this.setFace(8);
            this.setMouth(0);
        }
    }

    @Override
    public void setFaceHappy(IShipEmotion ent) {
        this.setFlush(true);
        int t = (ent.getTickExisted() + (ent.getStateMinor(ID.M.ShipUID) << 7)) & 255;
        if (t < 140) {
            this.setFace(3);
            this.setMouth(t < 80 ? 0 : 4);
        } else {
            this.setFace(8);
            this.setMouth(4);
        }
    }

    @Override
    public int getFieldCount() {
        return 0;
    }

    @Override
    public void setField(int id, float value) {
    }

    @Override
    public float getField(int id) {
        return 0;
    }

    /**
     * Override in subclasses that render misc models (e.g. block entity desk).
     */
    public boolean shouldRenderMiscModel(int miscID) {
        return false;
    }
}
