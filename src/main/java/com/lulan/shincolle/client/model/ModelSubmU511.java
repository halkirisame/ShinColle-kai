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

public class ModelSubmU511 extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ss_u511"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart Butt;
    private final ModelPart EquipBase;
    private final ModelPart Head;
    private final ModelPart Pipe;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Hat01;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairR02;
    private final ModelPart Hair01;
    private final ModelPart Hat02;
    private final ModelPart Ear1;
    private final ModelPart Ear2;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmLeft03;
    private final ModelPart ArmRight02;
    private final ModelPart ArmRight03;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt;
    private final ModelPart LegRight02;
    private final ModelPart LegLeft02;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;

    public ModelSubmU511(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.Head = this.Neck.getChild("Head");
        this.Pipe = this.Neck.getChild("Pipe");
        this.Skirt = this.Butt.getChild("Skirt");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Hat01 = this.Head.getChild("Hat01");
        this.Hair = this.Head.getChild("Hair");
        this.HairMain = this.Head.getChild("HairMain");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.ArmRight03 = this.ArmRight02.getChild("ArmRight03");
        this.ArmLeft03 = this.ArmLeft02.getChild("ArmLeft03");
        this.Hat02 = this.Hat01.getChild("Hat02");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Ear2 = this.Hat02.getChild("Ear2");
        this.Ear1 = this.Hat02.getChild("Ear1");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.HairR02 = this.HairR01.getChild("HairR02");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0F, 1.1F, -0.05F};
        this.offsetBlock = new float[] {0F, 1.1F, -0.05F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02, this.ArmRight03};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02, this.ArmLeft03};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 21.0F, 7.0F, 0.0F, -13.0F, 0.0F);
        addBox(bodyMain, "Cloth01", 84, 0, -7.0F, 0.0F, -4.5F, 14.0F, 11.0F, 8.0F, 0.0F, -11.5F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 0, 0,
                -4.5F, -2.0F, -6.0F, 9.0F, 4.0F, 10.0F, 0.0F, -10.5F, 0.0F, 0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.5F, 0.0F);
        PartDefinition hat01 = addBox(head, "Hat01", 30, 24,
                -3.0F, -6.0F, 0.5F, 6.0F, 6.0F, 13.0F, 0.0F, -15.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition hat02 = addBox(hat01, "Hat02", 4, 17,
                -8.0F, 0.0F, 0.5F, 16.0F, 1.0F, 5.0F, 0.0F, 0.5F, 8.4F, 0.3141592653589793F, 0.0F, 0.0F);
        addBox(hat02, "Ear2", 4, 18,
                0.0F, 0.0F, -4.0F, 0.0F, 8.0F, 5.0F, -8.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.2617993877991494F);
        addMirroredBox(hat02, "Ear1", 4, 18,
                0.0F, 0.0F, -4.0F, 0.0F, 8.0F, 5.0F, 8.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.2617993877991494F);
        PartDefinition hair = addBox(head, "Hair", 50, 75, -8.0F, -8.0F, -6.8F, 16.0F, 17.0F, 8.0F, 0.0F, -7.5F, -0.5F);
        PartDefinition hairL01 = addMirroredBox(hair, "HairL01", 88, 100,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 3.0F,
                6.5F, 0.0F, -4.0F, -0.17453292519943295F, -0.17453292519943295F, -0.13962634015954636F);
        addBox(hairL01, "HairL02", 88, 100,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 3.0F,
                0.0F, 6.0F, 0.0F, -0.17453292519943295F, 0.0F, 0.08726646259971647F);
        PartDefinition hairR01 = addBox(hair, "HairR01", 88, 100,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 3.0F,
                -6.5F, 0.0F, -4.0F, -0.17453292519943295F, 0.17453292519943295F, 0.13962634015954636F);
        addMirroredBox(hairR01, "HairR02", 88, 100,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 3.0F,
                0.2F, 6.0F, 0.0F, -0.17453292519943295F, 0.0F, -0.05235987755982988F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -4.0F, -11.0F, 0.0F, 12.0F, 12.0F, 0.0F, -8.0F, -5.0F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 48, 47,
                -7.5F, 0.0F, 0.0F, 15.0F, 9.0F, 10.0F, 0.0F, -15.0F, -3.0F);
        addBox(hairMain, "Hair01", 49, 47,
                -7.5F, 0.0F, 0.0F, 15.0F, 18.0F, 9.0F, 0.0F, 9.0F, 1.1F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(neck, "Pipe", 0, 17,
                0.0F, -26.0F, 0.0F, 1.0F, 25.0F, 1.0F,
                7.0F, -1.0F, -3.5F, -0.08726646259971647F, 0.0F, 0.08726646259971647F);
        PartDefinition butt = addBox(bodyMain, "Butt", 80, 19,
                -8.0F, 5.0F, -5.0F, 16.0F, 9.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(butt, "Skirt", 80, 19,
                -8.0F, 0.0F, -4.5F, 16.0F, 9.0F, 8.0F,
                0.0F, 5.0F, -2.0F, 0.3490658503988659F, -3.141592653589793F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 85,
                -3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, -3.8F, 9.5F, -2.7F, -0.2618F, 0.0F, -0.03490658503988659F);
        addBox(legRight01, "LegRight02", 0, 67, -3.0F, 0.0F, 0.0F, 6.0F, 14.0F, 6.0F, 0.0F, 13.0F, -3.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 85,
                -3.0F, 0.0F, -3.0F, 6.0F, 13.0F, 6.0F, 3.8F, 9.5F, -2.7F, -0.2618F, 0.0F, 0.03490658503988659F);
        addBox(legLeft01, "LegLeft02", 0, 67, -3.0F, 0.0F, 0.0F, 6.0F, 14.0F, 6.0F, 0.0F, 13.0F, -3.0F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 24, 67,
                -4.5F, -1.0F, -3.5F, 7.0F, 8.0F, 7.0F, -7.2F, -9.0F, -0.7F, 0.0F, 0.0F, 0.10471975511965977F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 24, 95,
                -2.5F, 0.0F, -3.0F, 5.0F, 3.0F, 5.0F, -0.8F, 7.0F, 0.5F);
        addBox(armRight02, "ArmRight03", 28, 78, -2.5F, 0.0F, -4.0F, 5.0F, 11.0F, 5.0F, 0.0F, 3.0F, 1.0F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 24, 67,
                -2.5F, -1.0F, -3.5F, 7.0F, 8.0F, 7.0F, 7.2F, -9.0F, -0.7F, 0.0F, 0.0F, -0.10471975511965977F);
        PartDefinition armLeft02 = addMirroredBox(armLeft01, "ArmLeft02", 24, 95,
                -2.5F, 0.0F, -3.0F, 5.0F, 3.0F, 5.0F, 0.8F, 7.0F, 0.5F);
        addMirroredBox(armLeft02, "ArmLeft03", 28, 78, -2.5F, 0.0F, -4.0F, 5.0F, 11.0F, 5.0F, 0.0F, 3.0F, 1.0F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 60, 0,
                -3.0F, 0.0F, 1.0F, 6.0F, 16.0F, 6.0F, 0.0F, 8.0F, 3.0F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition equipMid = addBox(equipBase, "EquipMid", 0, 0,
                -13.0F, 0.0F, 0.0F, 26.0F, 12.0F, 5.0F, 0.0F, -5.0F, 2.0F, 0.13962634015954636F, 0.0F, 0.0F);
        addMirroredBox(equipMid, "EquipL", 0, 23,
                0.0F, 0.0F, -20.0F, 5.0F, 13.0F, 20.0F,
                11.5F, 0.0F, 4.0F, -0.3141592653589793F, -0.17453292519943295F, 0.0F);
        addBox(equipMid, "EquipR", 0, 23,
                -5.0F, 0.0F, -20.0F, 5.0F, 13.0F, 20.0F,
                -11.5F, 0.0F, 4.0F, -0.3141592653589793F, 0.17453292519943295F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -13.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.5F, 0.0F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.5F, 0.0F);
        addDefaultFaceParts(glowHead);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        // set scale per scaleLevel
        switch (ent.getScaleLevel()) {
            case 3:
                this.scale = 1.44F;
                this.offsetY = -0.45F;
                break;
            case 2:
                this.scale = 1.08F;
                this.offsetY = -0.06F;
                break;
            case 1:
                this.scale = 0.72F;
                this.offsetY = 0.66F;
                break;
            default:
                this.scale = 0.36F;
                this.offsetY = 2.86F;
                break;
        }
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
        poseStack.pushPose();
        this.applyLegacyPoseTranslation(poseStack);
        // [PORT] 1.10.2 -> 1.20.1: preserve legacy slight Y compression to match
        // grounding.
        poseStack.scale(scale, scale * 0.95F, scale);
        poseStack.translate(offsetX, offsetY, offsetZ);
        this.applyLegacyPoseTranslation(poseStack);
        this.renderCompiled(this.BodyMain, poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        this.renderCompiled(this.GlowBodyMain, poseStack, buffer, 0xF000F0, packedOverlay, red, green, blue, alpha);
        poseStack.popPose();
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);

        boolean flag = !EmotionHelper.checkModelState(0, state); // cannon
        this.EquipBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(1, state); // hat
        this.Hat01.visible = !flag;

        flag = !EmotionHelper.checkModelState(2, state); // tube
        this.Pipe.visible = !flag;
    }

    @Override
    public void syncRotationGlowPart() {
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

        this.translateLegacyPose(0F, 0.41F + 0.19F * ent.getScaleLevel(), 0F);

        this.setFaceHungry(ent);

        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.035F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.035F;
        this.LegLeft01.xRot = -2.8F;
        this.LegLeft02.xRot = 1.4F;
        this.LegRight01.xRot = -2.8F;
        this.LegRight02.xRot = 1.4F;
        // equip
        this.Pipe.xRot = -0.0873F;
        // body
        this.Ahoke.yRot = 0.5236F;
        this.Head.xRot = 0.2618F;
        this.Head.yRot = 0F;
        this.BodyMain.xRot = 0.35F;
        // arm
        this.ArmLeft01.xRot = -0.7F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -0.12F;
        this.ArmRight01.xRot = -0.96F;
        this.ArmRight01.yRot = -0.35F;
        this.ArmRight01.zRot = 0.12F;
        this.ArmRight03.zRot = -1.57F;
        this.setLegacyPartOffsetX(this.ArmRight03, -0.153F);
        this.setLegacyPartOffsetY(this.ArmRight03, 0.1F);
        // hair
        this.Hair01.xRot = 0.05F;
        this.Ear1.zRot = -0.2618F;
        this.Ear2.zRot = 0.2618F;
        // skirt
        this.Skirt.xRot = 2.618F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1 * 0.5F;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1 * 0.5F;
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move parm
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1 - 0.2118F;
        addk2 = angleAdd2 - 0.1118F;

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F + 0.1F;
        this.Head.yRot = f3 * 0.01F;

        // 正常站立動作
        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.5236F;
        this.BodyMain.xRot = -0.1F;
        // hair
        this.Hair01.xRot = angleX * 0.06F + 0.3F;
        this.Hair01.zRot = 0F;
        this.HairL01.xRot = -0.17F;
        this.HairL02.xRot = 0.17F;
        this.HairR01.xRot = -0.17F;
        this.HairR02.xRot = 0.17F;
        this.HairL01.zRot = -0.14F;
        this.HairL02.zRot = 0.08F;
        this.HairR01.zRot = 0.14F;
        this.HairR02.zRot = -0.05F;
        this.Ear1.zRot = angleX * 0.1F - 0.2618F;
        this.Ear2.zRot = angleX * 0.1F + 0.2618F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.5F + 0.15F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -angleX * 0.06F - 0.16F;
        this.ArmRight01.xRot = angleAdd1 * 0.5F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = angleX * 0.06F + 0.16F;
        this.ArmRight03.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight03, 0F);
        this.setLegacyPartOffsetY(this.ArmRight03, 0F);
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.035F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.035F;
        this.LegLeft02.xRot = 0F;
        this.LegRight02.xRot = 0F;
        // equip
        this.Pipe.xRot = -0.0873F;
        // skirt
        this.Skirt.xRot = 0.35F;

        ent.getIsSprinting(); // 奔跑動作
        // 無特殊奔跑動作


        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) { // 潛行, 蹲下動作
            // body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.1F, 0F);

            this.Head.xRot -= 0.8727F;
            this.BodyMain.xRot = 1.0472F;
            // hair
            this.Hair01.xRot += 0.2236F;
            // leg
            addk1 -= 1.2F;
            addk2 -= 1.2F;
            // equip
            this.Pipe.xRot = -0.7854F;
            // skirt
            this.Skirt.xRot = 0.8727F;
        } // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) { // 騎乘動作
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.41F, 0F);

                this.Head.xRot += 0.2618F;
                this.BodyMain.xRot = 0.35F;
                // hair
                this.HairL01.xRot -= 0.2F;
                this.HairR01.xRot -= 0.2F;
                this.HairL02.xRot -= 0.2F;
                this.HairR02.xRot -= 0.2F;
                // arm
                this.ArmLeft01.xRot = -angleX * 0.2F - 0.7F;
                this.ArmRight01.xRot = -0.96F;
                this.ArmRight01.yRot = -0.35F;
                this.ArmRight03.zRot = -1.57F;
                this.setLegacyPartOffsetX(this.ArmRight03, -0.153F);
                this.setLegacyPartOffsetY(this.ArmRight03, 0.1F);
                // hair
                this.Hair01.xRot -= 0.25F;
                // leg
                addk1 = -2.8F;
                addk2 = -2.8F;
                this.LegLeft02.xRot = 1.4F;
                this.LegRight02.xRot = 1.4F;
                // skirt
                this.Skirt.xRot = 2.618F;
            } else {
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.4F, 0F);

                this.Head.xRot -= 0.7F;
                this.BodyMain.xRot = 0.5236F;
                // hair
                this.HairL01.xRot -= 0.3F;
                this.HairR01.xRot -= 0.3F;
                this.HairL02.xRot -= 0.3F;
                this.HairR02.xRot -= 0.3F;
                // arm
                this.ArmLeft01.xRot = -0.5236F;
                this.ArmLeft01.zRot = 0.3146F;
                this.ArmRight01.xRot = -0.5236F;
                this.ArmRight01.zRot = -0.3146F;
                // leg
                addk1 = -2.2689F;
                addk2 = -2.2689F;
                this.LegLeft01.yRot = -0.3491F;
                this.LegRight01.yRot = 0.3491F;
                // equip
                this.Pipe.xRot = -0.7854F;
                // skirt
                this.Skirt.xRot = 0.8727F;
            }
        } // end if sitting

        // attack
        if (ent.getAttackTick() > 43) {
            // swing arm
            float ft = (50 - ent.getAttackTick()) + (f2 - (int) f2);
            ft *= 0.08F;
            float fa = Mth.cos(ft * ft * (float) Math.PI);
            float fb = Mth.cos(Mth.sqrt(ft) * (float) Math.PI);
            this.ArmLeft01.xRot += -fb * 80.0F * ((float) Math.PI / 180F) - 0.9F;
            this.ArmLeft01.yRot += fa * 20.0F * ((float) Math.PI / 180F) - 0.3F;
            this.ArmLeft01.zRot += fb * 10.0F * ((float) Math.PI / 180F);
        } // end attack

        // swing arm
        float f6 = ent.getSwingTime(f2 - (int) f2);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight01.xRot = -0.4F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.2F;
            this.ArmRight01.xRot += -f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight01.yRot += -f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
            this.ArmRight01.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
        }

        // 鬢毛調整
        float headX = this.Head.xRot * -0.5F;
        float headZ = this.Head.zRot * -0.5F;
        this.Hair01.xRot += headX;
        this.Hair01.zRot += headZ;
        this.HairL01.zRot += headZ;
        this.HairL02.zRot += headZ;
        this.HairR01.zRot += headZ;
        this.HairR02.zRot += headZ;
        this.HairL01.xRot += headX;
        this.HairL02.xRot += headX;
        this.HairR01.xRot += headX;
        this.HairR02.xRot += headX;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
