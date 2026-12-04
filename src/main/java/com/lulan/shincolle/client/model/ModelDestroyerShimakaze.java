package com.lulan.shincolle.client.model;

import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.ModelFloatLog;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.EmotionHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * ModelDestroyerShimakaze - PinkaLulan 2015/3/27
 * Ported from Tabula 4.1.1 to 1.20.1 ModelPart system.
 */
public class ModelDestroyerShimakaze extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "destroyer_shimakaze"), "main");

    // Main body parts
    private final ModelPart BodyMain;
    private final ModelPart NeckCloth;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairL02;
    private final ModelPart HairR01;
    private final ModelPart HairR02;
    private final ModelPart HairMidL01;
    private final ModelPart HairMidL02;
    private final ModelPart HairMidR01;
    private final ModelPart HairMidR02;
    private final ModelPart HairAnchor;
    private final ModelPart EarBase;
    private final ModelPart EarL01;
    private final ModelPart EarL02;
    private final ModelPart EarR01;
    private final ModelPart EarR02;
    private final ModelPart ArmLeft;
    private final ModelPart ArmRight;
    private final ModelPart Butt;
    private final ModelPart LegLeft;
    private final ModelPart LegRight;
    private final ModelPart EquipBase;

    // Glow scaffolding
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeckCloth;
    private final ModelPart GlowHead;

    public ModelDestroyerShimakaze(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.NeckCloth = this.BodyMain.getChild("NeckCloth");
        this.Head = this.NeckCloth.getChild("Head");
        this.Hair = this.Head.getChild("Hair");
        this.HairMain = this.Head.getChild("HairMain");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairAnchor = this.HairL02.getChild("HairAnchor");
        this.HairMidL01 = this.HairMain.getChild("HairMidL01");
        this.HairMidR01 = this.HairMain.getChild("HairMidR01");
        this.HairMidL02 = this.HairMidL01.getChild("HairMidL02");
        this.HairMidR02 = this.HairMidR01.getChild("HairMidR02");
        this.EarBase = this.HairMain.getChild("EarBase");
        this.EarL01 = this.EarBase.getChild("EarL01");
        this.EarR01 = this.EarBase.getChild("EarR01");
        this.EarL02 = this.EarL01.getChild("EarL02");
        this.EarR02 = this.EarR01.getChild("EarR02");
        this.ArmLeft = this.BodyMain.getChild("ArmLeft");
        this.ArmRight = this.BodyMain.getChild("ArmRight");
        this.Butt = this.BodyMain.getChild("Butt");
        this.LegLeft = this.Butt.getChild("LegLeft");
        this.LegRight = this.Butt.getChild("LegRight");
        this.EquipBase = this.BodyMain.getChild("EquipBase");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeckCloth = this.GlowBodyMain.getChild("GlowNeckCloth");
        this.GlowHead = this.GlowNeckCloth.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {-0.16F, 1.24F, -0.03F};
        this.offsetBlock = new float[] {-0.16F, 1.24F, -0.03F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 37,
                -7.0F, -11.0F, -4.0F, 14, 17, 7, 0.0F, -12.0F, 0.0F);

        // NeckCloth (child of BodyMain)
        PartDefinition neckCloth = addBox(bodyMain, "NeckCloth", 0, 0,
                -7.5F, -1.5F, -4.5F, 15, 12, 8, 0.0F, -10.0F, 0.0F);

        // Head (child of NeckCloth)
        PartDefinition head = addBox(neckCloth, "Head", 24, 101, -7.0F, -14.5F, -6.5F, 14, 14, 13, 0.0F, -1.5F, 0.0F);

        // HairMain (child of Head)
        PartDefinition hairMain = addBox(head, "HairMain", 23, 61, -7.5F, 0.0F, 0.0F, 15, 9, 10, 0.0F, -15.0F, -3.0F);

        // Hair (child of Head)
        PartDefinition hair = addBox(head, "Hair", 24, 80, -8.0F, -7.5F, -8.0F, 16, 12, 8, 0.0F, -7.5F, 0.0F);

        // Ahoke (child of Hair)
        addBox(hair, "Ahoke", 65, 88, 0.0F, 0.0F, -12.0F, 0, 13, 12, 0.0F, -14.0F, -4.0F, 0.0F, 0.5236F, 0.0F);

        // HairL01 (child of Hair)
        PartDefinition hairL01 = addBox(hair, "HairL01", 102, 0,
                -1.0F, 0.0F, 0.0F, 2, 9, 4, 5.5F, 0.0F, -3.0F, -0.2618F, -0.1745F, -0.2618F);

        // HairL02 (child of HairL01)
        PartDefinition hairL02 = addBox(hairL01, "HairL02", 103, 1,
                -1.0F, 0.0F, 0.0F, 2, 9, 3, -0.2F, 8.5F, 0.5F, 0.2618F, 0.0F, 0.1745F);

        // HairAnchor (child of HairL02)
        addBox(hairL02, "HairAnchor", 112, 7, -1.5F, 0.0F, 0.0F, 2, 5, 6, 0.2F, 8.0F, -1.0F, 0.0873F, 0.0F, 0.1367F);

        // HairR01 (child of Hair)
        PartDefinition hairR01 = addBox(hair, "HairR01", 102, 0,
                -1.0F, 0.0F, 0.0F, 2, 9, 4, -5.5F, 0.0F, -3.0F, -0.2618F, 0.1745F, 0.2618F);

        // HairR02 (child of HairR01)
        addBox(hairR01, "HairR02", 103, 1, -1.0F, 0.0F, 0.0F, 2, 9, 3, 0.2F, 8.5F, 0.5F, 0.1745F, 0.0F, -0.1745F);

        // HairMidL01 (child of HairMain)
        PartDefinition hairMidL01 = addBox(hairMain, "HairMidL01", 42, 40,
                -4.5F, 0.0F, 0.0F, 9, 13, 8, 2.5F, 9.0F, 2.5F, 0.1396F, 0.0873F, -0.2618F);

        // HairMidL02 (child of HairMidL01)
        addBox(hairMidL01, "HairMidL02", 46, 21,
                -4.5F, 0.0F, 0.0F, 9, 14, 5, 0.0F, 12.0F, 3.0F, 0.1396F, 0.0F, -0.1396F);

        // HairMidR01 (child of HairMain)
        PartDefinition hairMidR01 = addMirroredBox(hairMain, "HairMidR01", 42, 40,
                -4.5F, 0.0F, 0.0F, 9, 13, 8, -2.5F, 9.0F, 2.5F, 0.1396F, -0.0873F, 0.2618F);

        // HairMidR02 (child of HairMidR01)
        addMirroredBox(hairMidR01, "HairMidR02", 46, 21,
                -4.5F, 0.0F, 0.0F, 9, 14, 5, 0.0F, 12.0F, 3.0F, 0.1396F, 0.0F, 0.1396F);

        // EarBase (child of HairMain)
        PartDefinition earBase = addBox(hairMain, "EarBase", 80, 113, 0.0F, 0.0F, 0.0F, 4, 3, 4, -2.0F, -2.0F, 2.0F);

        // EarL01, EarL02 (child of EarBase)
        PartDefinition earL01 = addBox(earBase, "EarL01", 83, 113, -1.5F, -10.0F, -1.0F, 3, 10, 2, 4.0F, 2.5F, 2.0F);
        addBox(earL01, "EarL02", 82, 113, -2.0F, -13.0F, -1.0F, 4, 13, 2, 0.0F, -9.0F, 0.0F);

        // EarR01, EarR02 (child of EarBase)
        PartDefinition earR01 = addBox(earBase, "EarR01", 83, 113, -1.5F, -10.0F, -1.0F, 3, 10, 2, 0.0F, 2.5F, 2.0F);
        addBox(earR01, "EarR02", 82, 113, -2.0F, -13.0F, -1.0F, 4, 13, 2, 0.0F, -9.0F, 0.0F);

        // NeckTie (child of NeckCloth)
        addBox(neckCloth, "NeckTie", 39, 0, -3.5F, 0.0F, 0.0F, 7, 7, 0, 0.0F, 2.5F, -4.7F, -0.1396F, 0.0F, 0.0F);

        // ArmLeft (child of BodyMain)
        addMirroredBox(bodyMain, "ArmLeft", 0, 61,
                -2.5F, 0.0F, -2.5F, 5, 22, 5, 7.0F, -10.5F, 0.0F, 0.0F, 0.0F, -0.3491F);

        // ArmRight (child of BodyMain)
        addBox(bodyMain, "ArmRight", 0, 61, -2.5F, 0.0F, -2.5F, 5, 22, 5, -7.0F, -10.5F, 0.0F, 0.0F, 0.0F, 0.4363F);

        // Butt (child of BodyMain)
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 22,
                -8.0F, 4.0F, -5.4F, 16, 8, 7, 0.0F, 0.0F, 0.0F, 0.2618F, 0.0F, 0.0F);

        // Skirt (child of Butt)
        addBox(butt, "Skirt", 50, 0, -8.5F, 0.0F, -6.0F, 17, 6, 9, 0.0F, 5.5F, 0.0F, -0.1745F, 0.0F, 0.0F);

        // LegLeft (child of Butt)
        PartDefinition legLeft = addMirroredBox(butt, "LegLeft", 0, 96,
                -3.0F, 0.0F, -3.0F, 6, 19, 6, 4.5F, 9.5F, -3.0F, -0.2618F, 0.0F, 0.0524F);

        // ShoesL (child of LegLeft)
        addBox(legLeft, "ShoesL", 88, 15, -3.5F, 0.0F, -3.5F, 7, 7, 7, 0.0F, 19.0F, -0.2F);

        // LegRight (child of Butt)
        PartDefinition legRight = addBox(butt, "LegRight", 0, 96,
                -3.0F, 0.0F, -3.0F, 6, 19, 6, -4.5F, 9.5F, -3.0F, -0.2618F, 0.0F, -0.0524F);

        // ShoesR (child of LegRight)
        addBox(legRight, "ShoesR", 88, 15, -3.5F, 0.0F, -3.5F, 7, 7, 7, 0.0F, 19.0F, -0.2F);

        // EquipBase (child of BodyMain)
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 76, 33,
                -7.0F, 0.0F, -3.7F, 14, 8, 12, 2.0F, -5.0F, 7.0F, 0.1396F, 0.0F, 0.5236F);

        // EquipHead (child of EquipBase)
        addBox(equipBase, "EquipHead", 77, 29, -9.0F, 0.0F, 0.0F, 18, 17, 7, 0.0F, -3.0F, -0.3F);

        // EquipT01-T05 (children of EquipBase)
        addBox(equipBase, "EquipT01", 85, 65, 0.0F, 0.0F, 0.0F, 3, 31, 3, 5.1F, -8.0F, 1.0F);
        addBox(equipBase, "EquipT02", 85, 65, 0.0F, 0.0F, 0.0F, 3, 31, 3, 1.8F, -8.0F, 1.0F);
        addBox(equipBase, "EquipT03", 85, 65, 0.0F, 0.0F, 0.0F, 3, 31, 3, -1.5F, -8.0F, 1.0F);
        addBox(equipBase, "EquipT04", 85, 65, 0.0F, 0.0F, 0.0F, 3, 31, 3, -4.8F, -8.0F, 1.0F);
        addBox(equipBase, "EquipT05", 85, 65, 0.0F, 0.0F, 0.0F, 3, 31, 3, -8.1F, -8.0F, 1.0F);

        // Glow scaffolding
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -12.0F, 0.0F);
        PartDefinition glowNeckCloth = addEmpty(glowBodyMain, "GlowNeckCloth", 0.0F, -10.0F, 0.0F);
        PartDefinition glowHead = addEmpty(glowNeckCloth, "GlowHead", 0.0F, -1.5F, 0.0F);

        addDefaultFaceParts(glowHead);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    /**
     * Pose-application diagnostic. Counts how many times a pose method ran between two renders and
     * reports the offset that render actually used. The float measured for sitting is almost
     * exactly twice the constant the sit branch adds, so the first thing to settle is whether
     * the addition happens once or twice per rendered frame. Only emitted while debugMode is on.
     */
    private int diagPoseCalls;
    private IShipEmotion diagEntity;
    private int diagFrames;

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;

        // set scale per scaleLevel
        switch (ent.getScaleLevel()) {
            case 3:
                this.scale = 1.64F;
                this.offsetY = -0.58F;
                break;
            case 2:
                this.scale = 1.23F;
                this.offsetY = -0.27F;
                break;
            case 1:
                this.scale = 0.82F;
                this.offsetY = 0.35F;
                break;
            default:
                this.scale = 0.41F;
                this.offsetY = 2.17F;
                break;
        }

        // Set equip visibility
        this.showEquip(ent);

        // Apply flush
        this.setFlush(ent.getStateMinor(ID.M.Morale) > ID.Morale.L_Happy);

        // Roll emotion
        EmotionHelper.rollEmotionAdv(this, ent);

        if (ent.getStateFlag(ID.F.NoFuel)) {
            this.diagPoseCalls++;
            this.applyDeadPose(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, ent);
        } else {
            this.diagPoseCalls++;
            this.applyNormalPose(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, ent);
        }
        this.diagEntity = ent;

        this.syncRotationGlowPart();
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.reportOffsetDiagnostic();
        this.renderShipModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    /**
     * Reports the offset this render will use, and how many pose methods ran since the
     * previous render. A count above one means the per-pose additions stack across a single
     * frame, which would explain the measured float being twice the constant that was added.
     */
    private void reportOffsetDiagnostic() {
        IShipEmotion ent = this.diagEntity;
        int calls = this.diagPoseCalls;
        this.diagPoseCalls = 0;
        if (ent == null || !LogHelper.diagEnabled()) {
            return;
        }
        if ((this.diagFrames++ & 63) != 0) {
            return;
        }
        ModelFloatLog.log("offset model=shimakaze poseCalls=" + calls
                + " scaleLevel=" + ent.getScaleLevel() + " scale=" + this.scale
                + " offsetY=" + this.offsetY + " worldOffsetY=" + (this.offsetY * this.scale)
                + " sitting=" + ent.getIsSitting() + " riding=" + ent.getIsRiding()
                + " noFuel=" + ent.getStateFlag(ID.F.NoFuel)
                + " emotion=" + ent.getStateEmotion(ID.S.Emotion)
                + " depth=" + ent.getShipDepth(0));
    }

    @Override
    public void showEquip(IShipEmotion ent) {
        int state = ent.getStateEmotion(ID.S.State);
        this.EquipBase.visible = EmotionHelper.checkModelState(1, state);
        this.HairAnchor.visible = EmotionHelper.checkModelState(2, state);

        boolean fh1 = EmotionHelper.checkModelState(3, state);
        boolean fh2 = EmotionHelper.checkModelState(4, state);
        boolean fh3 = EmotionHelper.checkModelState(5, state);
        this.EarBase.visible = (fh1 || fh2 || fh3);
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowNeckCloth.xRot = this.NeckCloth.xRot;
        this.GlowNeckCloth.yRot = this.NeckCloth.yRot;
        this.GlowNeckCloth.zRot = this.NeckCloth.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
        this.translateLegacyPose(0F, 0.55F + 0.26F * ent.getScaleLevel(), 0F);

        this.setFaceHungry(ent);

        this.EarL01.xRot = 1F;
        this.EarL01.yRot = -0.4F;
        this.EarL01.zRot = 0F;
        this.EarR01.xRot = 1F;
        this.EarR01.yRot = 1.0472F;
        this.EarR01.zRot = 0F;
        this.EarL02.xRot = -0.8F;
        this.EarL02.yRot = 0F;
        this.EarL02.zRot = 0F;
        this.EarR02.xRot = -0.2F;
        this.EarR02.yRot = -0.2F;
        this.EarR02.zRot = 0F;

        this.EquipBase.zRot = 0.52F;

        this.Head.xRot = 0F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        this.Ahoke.yRot = 0.5236F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.xRot = 1.4835F;
        this.HairMidL01.xRot = -0.05F;
        this.HairMidR01.xRot = -0.05F;
        this.HairMidL02.xRot = -0.1F;
        this.HairMidR02.xRot = -0.1F;

        this.ArmLeft.xRot = -0.12F;
        this.ArmLeft.zRot = -0.2F;
        this.ArmRight.xRot = -0.12F;
        this.ArmRight.zRot = 0.2F;

        this.LegLeft.xRot = -0.2618F;
        this.LegRight.xRot = -0.2618F;
        this.LegLeft.yRot = 0F;
        this.LegRight.yRot = 0F;
        this.LegLeft.zRot = 0.03F;
        this.LegRight.zRot = -0.03F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
        float angleX = Mth.cos(f2 * 0.08F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.3F + f * 0.5F);
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // Leg default
        addk1 = Mth.cos(f * 0.7F) * f1 - 0.21F;
        addk2 = Mth.cos(f * 0.7F + 3.1415927F) * f1 - 0.11F;

        // Head look
        this.Head.xRot = f4 * 0.014F + 0.1F;
        this.Head.yRot = f3 * 0.01F;

        // Ear state
        int state = ent.getStateEmotion(ID.S.State);
        boolean fh1 = EmotionHelper.checkModelState(3, state);
        boolean fh2 = EmotionHelper.checkModelState(4, state);
        boolean fh3 = EmotionHelper.checkModelState(5, state);

        if (fh1 && fh2 && fh3) {
            this.EarL01.xRot = angleX * 0.075F + 0.6F;
            this.EarL01.yRot = -0.5F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleX * 0.075F + 1.1F;
            this.EarR01.yRot = 0.5F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = angleX1 * 0.1F + 0.7F;
            this.EarL02.yRot = 0.1F;
            this.EarL02.zRot = 0F;
            this.EarR02.xRot = angleX1 * 0.1F + 1.0F;
            this.EarR02.yRot = -0.1F;
            this.EarR02.zRot = 0F;
        } else if (fh2 && fh3) {
            this.EarL01.xRot = angleX * 0.075F + 1.1F;
            this.EarL01.yRot = -0.5F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleX * 0.075F + 1.1F;
            this.EarR01.yRot = 0.5F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = angleX1 * 0.1F + 1.0F;
            this.EarL02.yRot = 0.1F;
            this.EarL02.zRot = 0F;
            this.EarR02.xRot = angleX1 * 0.1F + 1.0F;
            this.EarR02.yRot = -0.1F;
            this.EarR02.zRot = 0F;
        } else if (fh1 && fh3) {
            this.EarL01.xRot = angleX * 0.075F - 1.1F;
            this.EarL01.yRot = 0.5F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleX1 * 0.075F - 1.1F;
            this.EarR01.yRot = -0.5F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = angleX * 0.075F - 0.8F;
            this.EarL02.yRot = 0F;
            this.EarL02.zRot = -0.5F;
            this.EarR02.xRot = angleX1 * 0.075F - 0.8F;
            this.EarR02.yRot = 0F;
            this.EarR02.zRot = 0.5F;
        } else if (fh1 && fh2) {
            this.EarL01.xRot = angleX * 0.075F + 0.6F;
            this.EarL01.yRot = -0.5F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleX * 0.075F + 0.6F;
            this.EarR01.yRot = 0.5F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = angleX1 * 0.1F + 0.7F;
            this.EarL02.yRot = 0.1F;
            this.EarL02.zRot = 0F;
            this.EarR02.xRot = angleX1 * 0.1F + 0.7F;
            this.EarR02.yRot = -0.1F;
            this.EarR02.zRot = 0F;
        } else if (fh3) {
            this.EarL01.xRot = angleX * 0.075F + 0.3F;
            this.EarL01.yRot = -0.8F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleX * 0.075F + 0.9F;
            this.EarR01.yRot = 0.6F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = angleX1 * 0.1F + 0.6F;
            this.EarL02.yRot = 0.1F;
            this.EarL02.zRot = 0F;
            this.EarR02.xRot = angleX1 * 0.1F + 1F;
            this.EarR02.yRot = -0.1F;
            this.EarR02.zRot = 0F;
        } else if (fh2) {
            this.EarL01.xRot = angleX * 0.075F + 0.2F;
            this.EarL01.yRot = -0.4F;
            this.EarL01.zRot = 0.4F;
            this.EarR01.xRot = angleX * 0.075F + 0.2F;
            this.EarR01.yRot = 0.4F;
            this.EarR01.zRot = -0.4F;
            this.EarL02.xRot = angleX1 * 0.1F + 0.2F;
            this.EarL02.yRot = 0F;
            this.EarL02.zRot = -0.3F;
            this.EarR02.xRot = angleX1 * 0.1F + 0.2F;
            this.EarR02.yRot = 0F;
            this.EarR02.zRot = 0.3F;
        } else if (fh1) {
            this.EarL01.xRot = angleX * 0.075F - 0.1F;
            this.EarL01.yRot = 0.2F;
            this.EarL01.zRot = 0.4F;
            this.EarR01.xRot = angleX * 0.075F;
            this.EarR01.yRot = 0.2F;
            this.EarR01.zRot = -0.55F;
            this.EarL02.xRot = angleX1 * 0.1F + 0.4F;
            this.EarL02.yRot = 0F;
            this.EarL02.zRot = -0.1F;
            this.EarR02.xRot = angleX1 * 0.1F + 0.9F;
            this.EarR02.yRot = 0.5F;
            this.EarR02.zRot = 0F;
        }

        // Hair
        this.HairMidL01.xRot = angleX * 0.07F + 0.14F;
        this.HairMidL02.xRot = -angleX1 * 0.2F + 0.14F;
        this.HairMidR01.xRot = this.HairMidL01.xRot;
        this.HairMidR02.xRot = this.HairMidL02.xRot;
        this.HairMidL01.zRot = -0.2618F;
        this.HairMidL02.zRot = -0.14F;
        this.HairMidR01.zRot = 0.2618F;
        this.HairMidR02.zRot = 0.14F;
        this.HairL01.xRot = angleX * 0.06F - 0.2618F;
        this.HairL02.xRot = -angleX1 * 0.1F + 0.2618F;
        this.HairR01.xRot = angleX * 0.06F - 0.2618F;
        this.HairR02.xRot = -angleX1 * 0.1F + 0.2618F;
        this.HairL01.zRot = -0.2618F;
        this.HairL02.zRot = 0.1745F;
        this.HairR01.zRot = 0.2618F;
        this.HairR02.zRot = -0.1745F;

        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.5236F;
        this.BodyMain.xRot = -0.1F;
        this.BodyMain.yRot = 0F;

        // Arm
        this.ArmLeft.xRot = 0.15F;
        this.ArmLeft.zRot = angleX * 0.1F - 0.5236F;
        this.ArmRight.xRot = 0F;
        this.ArmRight.yRot = 0F;
        this.ArmRight.zRot = -angleX * 0.1F + 0.5236F;

        // Leg
        this.LegLeft.yRot = 0F;
        this.LegLeft.zRot = 0.05F;
        this.LegRight.yRot = 0F;
        this.LegRight.zRot = -0.05F;

        // Equip
        this.EquipBase.zRot = 0.52F;

        if (ent.getIsSprinting() || f1 > 0.6F) {
            setFace(3);
            this.Head.xRot -= 0.2618F;
            this.BodyMain.xRot = 0.2618F;
            this.HairMidL01.xRot += 0.5F;
            this.HairMidR01.xRot += 0.5F;
            this.HairMidL02.xRot += 0.5F;
            this.HairMidR02.xRot += 0.5F;
            this.ArmLeft.xRot = 0.7F;
            this.ArmLeft.zRot = -1.0472F;
            this.ArmRight.xRot = 0.7F;
            this.ArmRight.zRot = 1.0472F;
            float angleRun = Mth.cos(f * 1.5F) * f1;
            addk1 = Mth.cos(f * 2F) * f1 * 1.5F - 0.5F;
            addk2 = Mth.cos(f * 2F + 3.1415927F) * f1 * 1.5F - 0.5F;
            this.EarL01.xRot = -angleRun * 0.08F - 0.8727F;
            this.EarL01.yRot = 0.5F;
            this.EarL01.zRot = 0F;
            this.EarR01.xRot = angleRun * 0.08F - 0.8727F;
            this.EarR01.yRot = -0.5F;
            this.EarR01.zRot = 0F;
            this.EarL02.xRot = -angleRun * 0.1F - 0.5F;
            this.EarL02.yRot = 0F;
            this.EarL02.zRot = -0.5F;
            this.EarR02.xRot = angleRun * 0.1F - 0.5F;
            this.EarR02.yRot = 0F;
            this.EarR02.zRot = 0.5F;
        }

        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) {
            this.Head.xRot -= 0.7854F;
            this.BodyMain.xRot = 0.7854F;
            this.ArmLeft.zRot = -0.5F;
            this.ArmRight.zRot = 0.5F;
            addk1 -= 0.8F;
            addk2 -= 0.8F;
        }

        if (ent.getIsSitting() || ent.getIsRiding()) {
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // Original pose translation, applied outside and inside model scale.
                this.translateLegacyPose(0F, 0.575F, 0F);

                this.Head.xRot = -1.48F;
                this.Head.yRot = 0F;
                this.Head.zRot = 0F;
                this.BodyMain.xRot = 1.4835F;
                this.ArmLeft.xRot = -3.0543F;
                this.ArmLeft.zRot = -0.7F;
                this.ArmRight.xRot = -2.8F;
                this.ArmRight.zRot = 0.35F;
                addk1 = 0F;
                addk2 = -0.2618F;
                this.LegLeft.zRot = 0.1745F;
                this.LegRight.zRot = -0.35F;
            } else {
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.45F, 0F);

                this.Head.xRot -= 0.7F;
                this.BodyMain.xRot = 0.5236F;
                this.HairL01.xRot -= 0.2F;
                this.HairL02.xRot -= 0.2F;
                this.HairR01.xRot -= 0.2F;
                this.HairR02.xRot -= 0.2F;
                this.ArmLeft.xRot = -0.5236F;
                this.ArmLeft.zRot = 0.3146F;
                this.ArmRight.xRot = -0.5236F;
                this.ArmRight.zRot = -0.3146F;
                addk1 = -2.2689F;
                addk2 = -2.2689F;
                this.LegLeft.yRot = -0.3491F;
                this.LegRight.yRot = 0.3491F;
            }
        }

        if (ent.getAttackTick() > 20) {
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.14F + ent.getScaleLevel() * 0.07F, 0F);

            this.Head.xRot = -0.8727F;
            this.Head.yRot = 1.0472F;
            this.Head.zRot = -0.7F;
            this.BodyMain.xRot = 1.3F;
            this.BodyMain.yRot = -1.57F;
            this.ArmLeft.xRot = 0F;
            this.ArmLeft.zRot = -0.5F;
            this.ArmRight.xRot = 0F;
            this.ArmRight.zRot = 1.57F;
            addk1 = -1.75F;
            addk2 = -1.92F;
            this.EquipBase.zRot = 1.57F;
        }

        // Hair adjustment based on head rotation
        float headX = this.Head.xRot * -0.5F;
        float headZ = this.Head.zRot * -0.5F;
        this.HairMidL01.xRot += headX;
        this.HairMidL01.zRot += headZ;
        this.HairMidL02.xRot += headX * 0.5F;
        this.HairMidL02.zRot += headZ * 0.5F;
        this.HairMidR01.xRot += headX;
        this.HairMidR01.zRot += headZ;
        this.HairMidR02.xRot += headX * 0.5F;
        this.HairMidR02.zRot += headZ * 0.5F;
        this.HairL01.zRot += headZ;
        this.HairL02.zRot += headZ;
        this.HairR01.zRot += headZ;
        this.HairR02.zRot += headZ;
        this.HairL01.xRot += headX;
        this.HairL02.xRot += headX;
        this.HairR01.xRot += headX;
        this.HairR02.xRot += headX;

        // Leg motion
        this.LegLeft.xRot = addk1;
        this.LegRight.xRot = addk2;
    }
}
