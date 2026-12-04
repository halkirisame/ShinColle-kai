package com.lulan.shincolle.client.model;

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

public class ModelHeavyCruiserRi extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ca_ri"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Butt;
    private final ModelPart ArmLeft;
    private final ModelPart ArmRight;
    private final ModelPart Neck;
    private final ModelPart EquipBase;
    private final ModelPart LegRight;
    private final ModelPart LegLeft;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart EquipLeftBase;
    private final ModelPart EquipRightBase;
    private final ModelPart Head;
    private final ModelPart Cloak;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart GlowArmLeft;
    private final ModelPart GlowEquipLeftBase;
    private final ModelPart GlowArmRight;
    private final ModelPart GlowEquipRightBase;
    private final ModelPart HeadTail0;
    private final ModelPart HeadTail1;

    public ModelHeavyCruiserRi(ModelPart root) {
        super();
        this.scale = 0.41F;
        this.offsetY = 2.15F;
        this.BodyMain = root.getChild("BodyMain");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmRight = this.BodyMain.getChild("ArmRight");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Butt = this.BodyMain.getChild("Butt");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.ArmLeft = this.BodyMain.getChild("ArmLeft");
        this.EquipRightBase = this.ArmRight.getChild("EquipRightBase");
        this.Head = this.Neck.getChild("Head");
        this.Cloak = this.Neck.getChild("Cloak");
        this.LegRight = this.Butt.getChild("LegRight");
        this.LegLeft = this.Butt.getChild("LegLeft");
        this.EquipLeftBase = this.ArmLeft.getChild("EquipLeftBase");
        this.HeadTail0 = this.Head.getChild("HeadTail0");
        this.HeadTail1 = this.HeadTail0.getChild("HeadTail1");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowArmLeft = this.GlowBodyMain.getChild("GlowArmLeft");
        this.GlowArmRight = this.GlowBodyMain.getChild("GlowArmRight");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.GlowEquipLeftBase = this.GlowArmLeft.getChild("GlowEquipLeftBase");
        this.GlowEquipRightBase = this.GlowArmRight.getChild("GlowEquipRightBase");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {-0.14F, 1.29F, 0F};
        this.offsetBlock = new float[] {-0.14F, 1.29F, 0F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                -6.5F, -10.0F, -4.0F, 13.0F, 16.0F, 8.0F, 0.0F, -14.0F, 0.0F);
        addMirroredBox(bodyMain, "BoobL", 1, 26,
                -3.5F, 0.0F, -1.0F, 7.0F, 5.0F, 5.0F, 3.3F, -8.5F, -2.5F, -0.7853981633974483F, 0.087F, 0.087F);
        PartDefinition armRight = addBox(bodyMain, "ArmRight", 0, 53,
                -5.0F, 0.0F, -2.5F, 5.0F, 25.0F, 5.0F, -6.0F, -9.5F, 0.0F, 0.2F, 0.0F, 0.2617993877991494F);
        PartDefinition equipRightBase = addBox(armRight, "EquipRightBase", 78, 6,
                -7.5F, 0.0F, -4.5F, 13.0F, 14.0F, 9.0F, -6.0F, 16.0F, 0.0F, 0.0F, 0.0F, -0.08726646259971647F);
        addBox(equipRightBase, "EquipRightBase1", 85, 4,
                0.0F, -20.0F, 0.0F, 4.0F, 21.0F, 11.0F, -5.0F, 0.0F, -5.5F, 0.0F, 0.0F, -0.08726646259971647F);
        addBox(equipRightBase, "EquipRightBase4", 81, 0,
                0.0F, 0.0F, 0.0F, 4.0F, 25.0F, 15.0F, -5.0F, 0.0F, -7.5F, 0.0F, 0.0F, -0.08726646259971647F);
        addBox(equipRightBase, "EquipRightBase3", 90, 8,
                0.0F, 0.0F, -3.5F, 3.0F, 8.0F, 7.0F, 1.0F, 14.0F, 0.0F, 0.0F, 0.0F, -0.2617993877991494F);
        addBox(equipRightBase, "EquipRightBase2", 85, 5,
                -5.0F, 0.0F, -5.0F, 5.0F, 10.0F, 10.0F, -4.2F, 13.0F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F);
        PartDefinition equipRightTube1 = addBox(equipRightBase, "EquipRightTube1", 82, 56,
                -1.5F, -16.0F, -1.5F, 3.0F, 16.0F, 3.0F, 1.0F, 8.0F, 3.0F, -1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition equipRightTube2 = addBox(equipRightTube1, "EquipRightTube2", 82, 56,
                -1.5F, -13.0F, -1.5F, 3.0F, 14.0F, 3.0F,
                0.0F, -15.0F, 0.0F, 0.7853981633974483F, -0.17453292519943295F, 0.0F);
        addBox(equipRightTube2, "EquipRightTube3", 82, 56,
                -3.5F, -23.5F, -1.4F, 3.0F, 25.0F, 3.0F,
                2.0F, -12.0F, 0.0F, 1.3962634015954636F, -0.3490658503988659F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 78, 5,
                -5.5F, 0.0F, -5.6F, 11.0F, 3.0F, 10.0F, 0.0F, -13.0F, 1.0F, 0.1F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 43, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, 0.5F, 0.0F);
        addBox(head, "Hair", 34, 68, -8.0F, -8.0F, -7.2F, 16.0F, 16.0F, 16.0F, 0.0F, -7.0F, 0.0F);
        PartDefinition headTail0 = addBox(head, "HeadTail0", 20, 54,
                -4.5F, 0.0F, -3.0F, 9.0F, 14.0F, 6.0F, 0.0F, -15.0F, 8.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition headTail1 = addBox(headTail0, "HeadTail1", 24, 54,
                -3.5F, 0.0F, -3.0F, 7.0F, 16.0F, 6.0F, 0.0F, 12.0F, 0.0F, 0.09F, 0.0F, 0.0F);
        addBox(headTail1, "HeadTail2", 21, 55,
                -4.0F, 0.0F, -2.5F, 8.0F, 18.0F, 5.0F, 0.0F, 14.0F, 0.0F, -0.1745F, 0.0F, 0.0F);
        addBox(neck, "Cloak", 0, 112,
                -8.0F, 0.0F, 0.0F, 16.0F, 16.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.3089969389957472F, 0.0F, 0.0F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 36,
                -8.0F, 0.0F, -4.1F, 16.0F, 8.0F, 9.0F, 0.0F, 5.0F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition legRight = addBox(butt, "LegRight", 1, 85,
                -3.0F, 0.0F, -3.0F, 6.0F, 17.0F, 6.0F, -4.7F, 7.5F, -1.0F, -0.2F, 0.0F, -0.087F);
        addBox(legRight, "ShoesRight", 52, 52, -3.5F, 17.0F, -3.5F, 7.0F, 9.0F, 7.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition legLeft = addBox(butt, "LegLeft", 1, 85,
                -3.0F, 0.0F, -3.0F, 6.0F, 17.0F, 6.0F, 4.7F, 7.5F, -1.0F, -0.087F, 0.0F, 0.087F);
        addMirroredBox(legLeft, "ShoesLeft", 52, 52, -3.5F, 17.0F, -3.5F, 7.0F, 9.0F, 7.0F, 0.0F, 0.0F, 0.0F);
        addBox(bodyMain, "EquipBase", 82, 12, -5.0F, 0.0F, 0.0F, 10.0F, 7.0F, 4.0F, 0.0F, -11.0F, 4.0F);
        addBox(bodyMain, "BoobR", 1, 26,
                -3.5F, 0.0F, -1.0F, 7.0F, 5.0F, 5.0F, -3.3F, -8.5F, -2.5F, -0.7853981633974483F, -0.087F, -0.087F);
        PartDefinition armLeft = addMirroredBox(bodyMain, "ArmLeft", 0, 53,
                0.0F, 0.0F, -2.5F, 5.0F, 25.0F, 5.0F, 6.0F, -9.5F, 0.0F, -0.087F, 0.0F, -0.2617993877991494F);
        PartDefinition equipLeftBase = addBox(armLeft, "EquipLeftBase", 76, 1,
                -6.0F, 0.0F, -7.0F, 10.0F, 14.0F, 14.0F, 7.0F, 16.0F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F);
        addBox(equipLeftBase, "EquipLeftBase2", 82, 5,
                -3.0F, -7.0F, -5.0F, 8.0F, 7.0F, 10.0F, -2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.025481807079117208F);
        addBox(equipLeftBase, "EquipLeftBase4", 83, 9,
                -6.5F, 0.0F, 0.0F, 11.0F, 16.0F, 6.0F, 0.0F, 6.5F, 2.5F, 0.08726646259971647F, 0.0F, 0.0F);
        addBox(equipLeftBase, "EquipLeftBase3", 77, 5,
                -7.5F, 5.0F, -10.0F, 13.0F, 19.0F, 10.0F, 0.0F, 0.0F, 0.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition equipLeftTube1 = addBox(equipLeftBase, "EquipLeftTube1", 82, 56,
                -1.5F, -16.0F, -1.5F, 3.0F, 16.0F, 3.0F,
                -2.0F, 8.0F, 3.0F, -0.6981317007977318F, 0.5235987755982988F, 0.0F);
        PartDefinition equipLeftTube2 = addBox(equipLeftTube1, "EquipLeftTube2", 82, 56,
                -1.5F, -12.0F, -1.5F, 3.0F, 12.0F, 3.0F, 0.0F, -15.0F, 0.0F, 0.8726646259971648F, 0.0F, 0.0F);
        addBox(equipLeftTube2, "EquipLeftTube3", 82, 56,
                -1.5F, -20.0F, -1.5F, 3.0F, 20.0F, 3.0F,
                0.0F, -11.0F, 0.0F, 1.4486232791552935F, 0.7853981633974483F, 0.2617993877991494F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -14.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -13.0F, 1.0F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, 0.5F, 0.0F);
        addDefaultFaceParts(glowHead);
        PartDefinition glowArmLeft = addEmpty(glowBodyMain, "GlowArmLeft", 7.0F, -10.0F, 0.0F);
        PartDefinition glowEquipLeftBase = addEmpty(glowArmLeft, "GlowEquipLeftBase", 7.0F, 16.0F, 0.0F);
        PartDefinition glowEquipLeftBase3 = addEmpty(glowEquipLeftBase, "GlowEquipLeftBase3", 0.0F, 0.0F, 0.0F);
        addBox(glowEquipLeftBase3, "EquipLeftTooth", 44, 0,
                -5.5F, 0.0F, 0.0F, 9.0F, 7.0F, 6.0F, 0.0F, 14.0F, -1.2F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition glowArmRight = addEmpty(glowBodyMain, "GlowArmRight", -7.0F, -10.0F, 0.0F);
        PartDefinition glowEquipRightBase = addEmpty(glowArmRight, "GlowEquipRightBase", -6.0F, 16.0F, 0.0F);
        PartDefinition glowEquipRightBase2 = addEmpty(glowEquipRightBase, "GlowEquipRightBase2", -4.2F, 13.0F, 0.0F);
        addBox(glowEquipRightBase2, "EquipRightTooth1", 44, 13, 0.0F, 0.0F, -4.0F, 2.0F, 5.0F, 8.0F, 0.0F, 4.0F, 0.0F);
        PartDefinition glowEquipRightBase3 = addEmpty(glowEquipRightBase, "GlowEquipRightBase3", 1.0F, 14.0F, 0.0F);
        addBox(glowEquipRightBase3, "EquipRightTooth2", 59, 24, 0.0F, 0.0F, -2.5F, 2.0F, 5.0F, 5.0F, -1.6F, 2.3F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        this.showEquip(ent);
        this.setFlush(ent.getStateMinor(ID.M.Morale) > ID.Morale.L_Happy);
        EmotionHelper.rollEmotionAdv(this, ent);
        if (ent.getStateFlag(ID.F.NoFuel)) {
            this.applyDeadPose(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, ent);
        } else {
            this.applyNormalPose(limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, ent);
        }
        this.syncRotationGlowPart();
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.renderShipModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);
        boolean fc1 = EmotionHelper.checkModelState(0, state); // left cannon
        boolean fc2 = EmotionHelper.checkModelState(1, state); // right cannon

        if (fc1) {
            this.EquipBase.visible = true;
            this.EquipLeftBase.visible = true;
            this.GlowEquipLeftBase.visible = true;
        }

        if (fc2) {
            this.EquipBase.visible = true;
            this.EquipRightBase.visible = true;
            this.GlowEquipRightBase.visible = true;
        }

        if (!fc1 && !fc2) {
            this.EquipBase.visible = false;
            this.EquipLeftBase.visible = false;
            this.EquipRightBase.visible = false;
            this.GlowEquipLeftBase.visible = false;
            this.GlowEquipRightBase.visible = false;
        }

        boolean flag = !EmotionHelper.checkModelState(2, state); // cloak
        this.Cloak.visible = !flag;

        flag = !EmotionHelper.checkModelState(3, state); // hair
        this.HeadTail0.visible = !flag;
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowArmLeft.xRot = this.ArmLeft.xRot;
        this.GlowArmLeft.yRot = this.ArmLeft.yRot;
        this.GlowArmLeft.zRot = this.ArmLeft.zRot;
        this.GlowArmRight.xRot = this.ArmRight.xRot;
        this.GlowArmRight.yRot = this.ArmRight.yRot;
        this.GlowArmRight.zRot = this.ArmRight.zRot;
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowNeck.xRot = this.Neck.xRot;
        this.GlowNeck.yRot = this.Neck.yRot;
        this.GlowNeck.zRot = this.Neck.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.46F, 0F);

        this.setFaceHungry(ent);

        // 移動頭部 使其看人, 不看人時持續擺動頭部
        this.Head.xRot = 0.2F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // 正常站立動作
        this.Cloak.xRot = -0.2F;
        this.BoobL.xRot = -0.73F;
        this.BoobR.xRot = -0.73F;
        // body
        this.BodyMain.xRot = 0.3F;
        // hair
        this.HeadTail0.xRot = -0.05F;
        this.HeadTail1.xRot = -0.05F;
        // arm
        this.ArmLeft.xRot = -0.6F;
        this.ArmRight.xRot = -0.6F;
        this.ArmLeft.zRot = 0.5F;
        this.ArmRight.zRot = -0.5F;
        // leg
        this.LegLeft.xRot = -2F;
        this.LegLeft.yRot = 0.15F;
        this.LegLeft.zRot = 1.2F;
        this.LegRight.xRot = -2F;
        this.LegRight.yRot = -0.15F;
        this.LegRight.zRot = -1.2F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleZ = Mth.cos(f2 * 0.08F);
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            // [PORT] 1.10.2 -> 1.20.1: restore legacy water bobbing translation.
            this.translateLegacyPose(0F, angleZ * 0.05F + 0.025F, 0F);

        }

        // leg move parm
        addk1 = Mth.cos(f * 0.6662F) * 1.4F * f1 - 0.087F;
        addk2 = Mth.cos(f * 0.6662F + 3.1415927F) * 1.4F * f1 - 0.2F;

        // 移動頭部 使其看人, 不看人時持續擺動頭部
        this.Head.yRot = f3 * 0.01F; // 左右角度
        this.Head.xRot = f4 * 0.008F; // 上下角度

        // 正常站立動作
        this.Cloak.xRot = angleZ * 0.2F + 1F;
        this.BoobL.xRot = -angleZ * 0.06F - 0.73F;
        this.BoobR.xRot = -angleZ * 0.06F - 0.73F;
        // body
        this.BodyMain.xRot = -0.15F;
        // arm
        this.ArmLeft.zRot = angleZ * -0.06F - 0.25F;
        this.ArmLeft.xRot = 0.2F;
        this.ArmRight.xRot = 0.2F;
        this.ArmRight.yRot = 0F;
        this.ArmRight.zRot = angleZ * 0.06F + 0.25F;
        // leg
        this.LegLeft.zRot = 0.087F;
        this.LegRight.zRot = -0.087F;
        this.LegLeft.yRot = 0F;
        this.LegRight.yRot = 0F;
        // hair
        this.HeadTail0.xRot = angleZ * 0.05F + 0.26F;
        this.HeadTail1.xRot = angleZ * 0.1F + 0.09F;

        if (ent.getIsSprinting() || f1 > 0.9F) { // 奔跑動作
            this.ArmLeft.xRot = 1F;
            this.ArmRight.xRot = 1F;
            this.BodyMain.xRot = 0.5F;
            this.HeadTail0.xRot = angleZ * 0.05F + 0.8F;
            addk1 -= 0.4F;
            addk2 -= 0.4F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) {
            // 潛行動作
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.05F, 0F);

            this.ArmLeft.xRot = 0.7F;
            this.ArmRight.xRot = 0.7F;
            this.BodyMain.xRot = 0.5F;
            addk1 -= 0.6F;
            addk2 -= 0.6F;
        }

        if (ent.getIsSitting() || ent.getIsRiding()) { // 騎乘動作
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.44F, 0F);

                this.ArmLeft.xRot = 0.6F;
                this.ArmRight.xRot = 0.6F;
                this.ArmLeft.zRot = -0.6F;
                this.ArmRight.zRot = 0.6F;
                this.BodyMain.xRot = -0.6F;
                this.Head.xRot -= 0.2F;
                addk1 = -1.58F;
                addk2 = -1.58F;
                this.LegLeft.zRot = 1.2F;
                this.LegRight.zRot = -1.2F;
                this.LegLeft.yRot = -0.75F;
                this.LegRight.yRot = 0.75F;
                this.HeadTail0.xRot += 0.7F;
            } else {
                this.translateLegacyPose(0F, 0.45F, 0F);
                this.ArmLeft.xRot = -0.6F;
                this.ArmLeft.zRot = 0.3F;
                this.ArmRight.xRot = -0.6F;
                this.ArmRight.zRot = -0.3F;
                this.BodyMain.xRot = 0.3F;
                this.Head.xRot -= 0.35F;
                addk1 = -2F;
                addk2 = -2F;
                this.LegLeft.yRot = 0.15F;
                this.LegRight.yRot = -0.15F;
                this.LegLeft.zRot = 1.2F;
                this.LegRight.zRot = -1.2F;
            }
        }

        // leg motion
        this.LegLeft.xRot = addk1;
        this.LegRight.xRot = addk2;

        // 攻擊時順便將左手指向對方
        if (ent.getAttackTick() > 15) {
            this.ArmLeft.xRot = f4 / 57.29578F - 1.5F;
            this.ArmRight.zRot = 0.7F;
            this.ArmRight.xRot = 0.4F;
        }

        // swing arm
        float f6 = ent.getSwingTime(f2 - (int) f2);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight.xRot = -0.5F;
            this.ArmRight.yRot = 0F;
            this.ArmRight.zRot = 0.2F;
            this.ArmRight.xRot += -f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight.yRot += -f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
            this.ArmRight.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
        }
    }
}
