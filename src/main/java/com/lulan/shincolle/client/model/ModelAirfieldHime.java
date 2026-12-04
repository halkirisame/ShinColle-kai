package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.BasicEntityMount;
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

public class ModelAirfieldHime extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "airfield_hime"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart Butt;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairR02;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart ArmLeft02;
    private final ModelPart EquipHand01;
    private final ModelPart ArmRight02;
    private final ModelPart EquipHand02;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart LegRight02;
    private final ModelPart LegLeft02;
    private final ModelPart EquipRdL01;
    private final ModelPart EquipRdR01;
    private final ModelPart GlowEquipBase;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;

    public ModelAirfieldHime(ModelPart root) {
        super();
        this.scale = 0.47F;
        this.offsetY = 1.75F;
        this.BodyMain = root.getChild("BodyMain");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.EquipHand01 = this.ArmRight01.getChild("EquipHand01");
        this.Head = this.Neck.getChild("Head");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.EquipHand02 = this.ArmRight02.getChild("EquipHand02");
        this.HairMain = this.Head.getChild("HairMain");
        this.Hair = this.Head.getChild("Hair");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.Hair03 = this.Hair02.getChild("Hair03");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowEquipBase = this.GlowBodyMain.getChild("GlowEquipBase");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.EquipRdL01 = this.GlowEquipBase.getChild("EquipRdL01");
        this.EquipRdR01 = this.GlowEquipBase.getChild("EquipRdR01");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.08F, 1.02F, -0.07F};
        this.offsetBlock = new float[] {0.08F, 1.02F, -0.07F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(bodyMain, "BoobR", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                -3.7F, -8.6F, -3.5F, -0.6981317007977318F, -0.13962634015954636F, -0.08726646259971647F);
        addMirroredBox(bodyMain, "BoobL", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                3.7F, -8.6F, -3.5F, -0.6981317007977318F, 0.13962634015954636F, 0.08726646259971647F);
        PartDefinition butt = addBox(bodyMain, "Butt", 39, 0,
                -7.5F, 4.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.3141592653589793F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 84,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F, 4.7F, 9.5F, -2.6F, 0.0F, 0.0F, 0.14F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 84,
                -3.0F, 0.0F, 0.0F, 6.0F, 7.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addMirroredBox(legLeft02, "ShoesL", 87, 0, -3.5F, 0.0F, -3.5F, 7.0F, 8.0F, 7.0F, 0.0F, 7.0F, 3.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 84,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F, -4.7F, 9.5F, -2.6F, -0.10471975511965977F, 0.0F, -0.14F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 0, 84,
                -3.0F, 0.0F, 0.0F, 6.0F, 7.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addBox(legRight02, "ShoesR", 87, 0, -3.5F, 0.0F, -3.5F, 7.0F, 8.0F, 7.0F, 0.0F, 7.0F, 3.0F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 2, 85,
                -3.0F, -1.0F, -2.5F, 5.0F, 13.0F, 5.0F,
                -7.8F, -9.3F, -0.7F, 0.20943951023931953F, 0.0F, 0.20943951023931953F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 24, 83,
                0.0F, 0.0F, -5.0F, 5.0F, 13.0F, 5.0F, -3.0F, 12.0F, 2.5F);
        addBox(armRight02, "EquipHand02", 0, 17, -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F, 2.5F, -0.5F, -2.5F);
        addBox(armRight01, "EquipHand01", 0, 17, -3.0F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F, -0.5F, 7.5F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 88, 26,
                -5.5F, -2.0F, -5.0F, 11.0F, 3.0F, 9.0F, 0.0F, -10.3F, -0.5F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.5F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 48, 55,
                -7.5F, 0.0F, 0.0F, 15.0F, 12.0F, 10.0F, 0.0F, -15.0F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 46, 29,
                -7.5F, 0.0F, 0.0F, 15.0F, 17.0F, 9.0F, 0.0F, 9.0F, 1.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair02 = addBox(hair01, "Hair02", 0, 59,
                -8.0F, 0.0F, -5.0F, 16.0F, 16.0F, 8.0F, 0.0F, 13.5F, 5.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(hair02, "Hair03", 0, 37,
                -8.0F, 0.0F, -4.5F, 16.0F, 15.0F, 7.0F, 0.0F, 12.5F, -0.1F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition hair = addBox(head, "Hair", 45, 77, -8.0F, -8.0F, -7.2F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.0F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -4.0F, -11.5F, 0.0F, 12.0F, 12.0F, 0.0F, -10.5F, -5.0F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 25, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                -6.5F, 3.0F, -3.0F, -0.2617993877991494F, 0.17453292519943295F, 0.13962634015954636F);
        addMirroredBox(hairR01, "HairR02", 25, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.2F, 10.0F, 0.0F, 0.2617993877991494F, 0.0F, -0.05235987755982988F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 25, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                6.5F, 3.0F, -3.0F, -0.2617993877991494F, -0.17453292519943295F, -0.13962634015954636F);
        addBox(hairL01, "HairL02", 25, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.0F, 10.0F, 0.0F, 0.2617993877991494F, 0.0F, 0.08726646259971647F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 2, 85,
                -2.0F, -1.0F, -2.5F, 5.0F, 13.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.20943951023931953F, 0.0F, -0.20943951023931953F);
        addMirroredBox(armLeft01, "ArmLeft02", 24, 83, -5.0F, 0.0F, -5.0F, 5.0F, 13.0F, 5.0F, 3.0F, 12.0F, 2.5F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.3F, -0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.5F, 0.0F);
        addDefaultFaceParts(glowHead);
        PartDefinition glowEquipBase = addEmpty(glowBodyMain, "GlowEquipBase", 0.0F, 0.0F, 0.0F);

        // Horn glow parts - left horn chain
        PartDefinition glowHeadHL = addMirroredBox(glowHead, "HeadHL", 39, 28,
                0.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                6.4F, -10.6F, 0.8F, -0.7853981633974483F, -0.17453292519943295F, -0.3141592653589793F);
        PartDefinition glowHeadHL2 = addBox(glowHeadHL, "HeadHL2", 47, 56,
                0.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, 3.0F, 0.0F, 0.0F);
        addBox(glowHeadHL2, "HeadHL3", 43, 30, 0.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, 1.0F, 0.0F, 0.0F);

        // Horn glow parts - right horn chain
        PartDefinition glowHeadHR = addMirroredBox(glowHead, "HeadHR", 39, 28,
                -3.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                -6.4F, -10.6F, 0.8F, -0.7853981633974483F, 0.17453292519943295F, 0.3141592653589793F);
        PartDefinition glowHeadHR2 = addBox(glowHeadHR, "HeadHR2", 47, 56,
                -1.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, -3.0F, 0.0F, 0.0F);
        addBox(glowHeadHR2, "HeadHR3", 43, 30, -1.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, -1.0F, 0.0F, 0.0F);

        // Runway glow parts - left runway chain
        PartDefinition equipRdL01 = addBox(glowEquipBase, "EquipRdL01", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F,
                5.0F, 0.0F, 6.0F, 1.4F, -0.3490658503988659F, -0.3490658503988659F);
        PartDefinition equipRdL02 = addBox(equipRdL01, "EquipRdL02", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition equipRdL03 = addBox(equipRdL02, "EquipRdL03", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.4363F, 0.0F, 0.0F);
        PartDefinition equipRdL04 = addBox(equipRdL03, "EquipRdL04", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.3491F, 0.0F, 0.0F);
        PartDefinition equipRdL05 = addBox(equipRdL04, "EquipRdL05", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.2618F, 0.0F, 0.0F);
        addBox(equipRdL05, "EquipRdL06", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.1745F, 0.0F, 0.0F);

        // Runway glow parts - right runway chain
        PartDefinition equipRdR01 = addBox(glowEquipBase, "EquipRdR01", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F,
                -5.0F, 0.0F, 6.0F, 1.4F, 0.3490658503988659F, 0.3490658503988659F);
        PartDefinition equipRdR02 = addBox(equipRdR01, "EquipRdR02", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition equipRdR03 = addBox(equipRdR02, "EquipRdR03", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.4363F, 0.0F, 0.0F);
        PartDefinition equipRdR04 = addBox(equipRdR03, "EquipRdR04", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.3491F, 0.0F, 0.0F);
        PartDefinition equipRdR05 = addBox(equipRdR04, "EquipRdR05", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.2618F, 0.0F, 0.0F);
        addBox(equipRdR05, "EquipRdR06", 0, 0,
                -3.5F, 0.0F, -12.0F, 7.0F, 1.0F, 12.0F, 0.0F, 0.0F, -11.0F, -0.1745F, 0.0F, 0.0F);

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

        boolean flag = !EmotionHelper.checkModelState(1, state);
        this.EquipHand01.visible = !flag;
        this.EquipHand02.visible = !flag;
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

        float addk1;
        float addk2;
        float headX;
        float headZ;
        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.55F, 0F);

        this.setFaceHungry(ent);

        // 移動頭部使其看人
        this.Head.xRot = 0F; // 左右角度
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        headX = this.Head.xRot * -0.5F;
        // 正常站立動作
        // 胸部
        this.BoobL.xRot = -0.7F;
        this.BoobR.xRot = -0.7F;
        // Body
        this.Ahoke.yRot = 0.5236F;
        this.BodyMain.zRot = 0F;
        // hair
        this.Hair01.xRot = 0.26F + headX;
        this.Hair02.xRot = -0.08F + headX;
        this.Hair03.xRot = -0.14F;
        // arm
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft02.xRot = 0F;
        this.ArmRight02.xRot = 0F;
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegRight01.yRot = 0F;
        // equip
        if (this.EquipRdL01 != null)
            this.EquipRdL01.visible = false;
        if (this.EquipRdR01 != null)
            this.EquipRdR01.visible = false;

        // Body
        this.Head.xRot += 0.14F;
        this.BodyMain.xRot = 0.4F;
        this.Butt.xRot = -0.4F;
        this.setLegacyPartOffsetZ(this.Butt, 0.19F);
        this.BoobL.xRot -= 0.2F;
        this.BoobR.xRot -= 0.2F;
        // arm
        this.ArmLeft01.xRot = -1.3F;
        this.ArmLeft01.zRot = -0.1F;
        this.ArmLeft02.zRot = 1.15F;
        this.ArmRight01.xRot = -1.3F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = 0.1F;
        this.ArmRight02.zRot = -1.4F;
        // leg
        addk1 = -2.1232F;
        addk2 = -2.0708F;
        this.LegLeft01.zRot = -0.2F;
        this.LegLeft02.xRot = 1.34F;
        this.LegRight01.zRot = 0.2F;
        this.LegRight02.xRot = 1.13F;
        // hair
        this.Hair01.xRot -= 0.2F;
        this.Hair02.xRot -= 0.2F;
        this.Hair03.xRot -= 0.1F;

        // 移動頭髮避免穿過身體
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.zRot = headZ;
        this.Hair02.zRot = headZ;
        this.HairL01.zRot = headZ - 0.0F;
        this.HairL02.zRot = headZ + 0.087F;
        this.HairR01.zRot = headZ + 0.0F;
        this.HairR02.zRot = headZ - 0.052F;

        headX = this.Head.xRot * -0.5F;
        this.HairL01.xRot = headX - 0.5F;
        this.HairL02.xRot = headX - 0.1F;
        this.HairR01.xRot = headX - 0.5F;
        this.HairR02.xRot = headX - 0.1F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.08F + 0.6F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1 * 0.7F;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1 * 0.7F;
        float addk1;
        float addk2;
        float headX;
        float headZ;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move parm
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1;
        addk2 = angleAdd2 - 0.2F;

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F; // 上下角度
        this.Head.yRot = f3 * 0.01F; // 左右角度
        this.Head.zRot = 0F;
        headX = this.Head.xRot * -0.5F;
        // 正常站立動作
        // 胸部
        this.BoobL.xRot = angleX * 0.06F - 0.7F;
        this.BoobR.xRot = angleX * 0.06F - 0.7F;
        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.5236F;
        this.BodyMain.xRot = -0.1745F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.3142F;
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.26F + headX;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.08F + headX;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -angleX2 * 0.07F - 0.14F;
        this.Hair03.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.8F + 0.2F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.08F - 0.2F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.ArmRight01.xRot = angleAdd1 * 0.8F + 0.2F;
        this.ArmRight01.zRot = -angleX * 0.08F + 0.2F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = 0F;
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.14F;
        this.LegLeft02.xRot = 0F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.14F;
        this.LegRight02.xRot = 0F;
        // equip
        if (this.EquipRdL01 != null)
            this.EquipRdL01.visible = false;
        if (this.EquipRdR01 != null)
            this.EquipRdR01.visible = false;

        ent.getIsSprinting(); // 奔跑動作
        // 沒有特殊跑步動作


        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        // 移動頭髮避免穿過身體
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.zRot = headZ;
        this.Hair02.zRot = headZ;
        this.HairL01.zRot = headZ - 0.14F;
        this.HairL02.zRot = headZ + 0.087F;
        this.HairR01.zRot = headZ + 0.14F;
        this.HairR02.zRot = headZ - 0.052F;

        if (ent.getIsSneaking()) { // 潛行, 蹲下動作
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.07F, 0F);

            this.Head.xRot -= 0.6283F;
            this.BodyMain.xRot = 0.8727F;
            // arm
            this.ArmLeft01.xRot = -0.35F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -0.35F;
            this.ArmRight01.zRot = -0.2618F;
            // leg
            addk1 -= 1.1F;
            addk2 -= 1.1F;
            // hair
            this.Hair01.xRot += 0.37F;
            this.Hair02.xRot += 0.23F;
            this.Hair03.xRot -= 0.1F;
        } // end if sneaking

        if (ent.getIsSitting() && !ent.getIsRiding()) { // 騎乘動作
            // [PORT] Restored from 1.10.2 GlStateManager.translate


            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // Body
                this.translateLegacyPose(0F, 0.27F, 0F);
                this.Head.xRot += 0.14F;
                this.BodyMain.xRot = -0.4363F;
                this.BoobL.xRot -= 0.25F;
                this.BoobR.xRot -= 0.25F;
                // arm
                this.ArmLeft01.xRot = -0.3142F;
                this.ArmLeft01.zRot = 0.3490F;
                this.ArmLeft02.zRot = 1.15F;
                this.ArmRight01.xRot = -0.4363F;
                this.ArmRight01.zRot = -0.2793F;
                this.ArmRight02.zRot = -1.4F;
                // leg
                addk1 = -1.3090F;
                addk2 = -1.7F;
                this.LegLeft01.yRot = 0.3142F;
                this.LegLeft02.xRot = 1.0472F;
                this.LegRight01.yRot = -0.35F;
                this.LegRight01.zRot = -0.2618F;
                this.LegRight02.xRot = 0.9F;
                // hair
                this.Hair01.xRot += 0.12F;
                this.Hair02.xRot += 0.15F;
                this.Hair03.xRot += 0.25F;
            } else {
                // Body
                this.translateLegacyPose(0F, 0.37F, 0F);
                this.Head.xRot += 0.14F;
                this.BodyMain.xRot = -0.5236F;
                this.BoobL.xRot -= 0.2F;
                this.BoobR.xRot -= 0.2F;
                // arm
                this.ArmLeft01.xRot = -0.4363F;
                this.ArmLeft01.zRot = 0.3142F;
                this.ArmRight01.xRot = -0.4363F;
                this.ArmRight01.zRot = -0.3142F;
                // leg
                addk1 = -1.6232F;
                addk2 = -1.5708F;
                this.LegLeft01.zRot = -0.3142F;
                this.LegLeft02.xRot = 1.34F;
                this.LegRight01.zRot = 0.35F;
                this.LegRight02.xRot = 1.13F;
                // hair
                this.Hair01.xRot += 0.09F;
                this.Hair02.xRot += 0.43F;
                this.Hair03.xRot += 0.49F;
            }
        } // end sitting

        if (ent.getIsRiding()) {
            if (((net.minecraft.world.entity.Entity) ent).getVehicle() instanceof BasicEntityMount) {
                if (ent.getIsSitting()) {

                    this.translateLegacyPose(0F, 0.22F, 0.2F);
                    if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                        // Body
                        this.Head.xRot -= 0.3F;
                        this.BodyMain.xRot = -0.4363F;
                        this.BoobL.xRot -= 0.25F;
                        this.BoobR.xRot -= 0.25F;
                        // arm
                        this.ArmLeft01.xRot = -0.3142F;
                        this.ArmLeft01.zRot = 0.3490F;
                        this.ArmLeft02.zRot = 1.15F;
                        this.ArmRight01.xRot = -0.4363F;
                        this.ArmRight01.zRot = -0.2793F;
                        this.ArmRight02.zRot = -1.4F;
                        // leg
                        addk1 = -1.3090F;
                        addk2 = -1.7F;
                        this.LegLeft01.yRot = 0.3142F;
                        this.LegLeft02.xRot = 1.0472F;
                        this.LegRight01.yRot = -0.35F;
                        this.LegRight01.zRot = -0.2618F;
                        this.LegRight02.xRot = 0.9F;
                        // hair
                        this.Hair01.xRot += 0.12F;
                        this.Hair02.xRot += 0.15F;
                        this.Hair03.xRot += 0.25F;
                    } else {
                        // Body
                        this.BodyMain.xRot = -0.5236F;
                        this.BoobL.xRot -= 0.2F;
                        this.BoobR.xRot -= 0.2F;
                        // arm
                        this.ArmLeft01.xRot = -0.4363F;
                        this.ArmLeft01.zRot = 0.3142F;
                        this.ArmRight01.xRot = -0.4363F;
                        this.ArmRight01.zRot = -0.3142F;
                        // leg
                        addk1 = -1.6232F;
                        addk2 = -1.5708F;
                        this.LegLeft01.zRot = -0.3142F;
                        this.LegLeft02.xRot = 1.34F;
                        this.LegRight01.zRot = 0.35F;
                        this.LegRight02.xRot = 1.13F;
                        // hair
                        this.Hair01.xRot += 0.09F;
                        this.Hair02.xRot += 0.43F;
                        this.Hair03.xRot += 0.49F;
                    }
                } // end if sitting
                else {
                    // body
                    this.Head.xRot -= 0.1F;
                    // arm
                    this.ArmLeft01.xRot = 0.5F;
                    this.ArmLeft01.zRot = -1.2F;
                    this.ArmRight01.xRot = 0.5F;
                    this.ArmRight01.zRot = 1.2F;
                    // leg
                    addk1 = -0.2618F;
                    addk2 = -0.35F;
                    this.LegRight02.xRot = 0.8727F;
                    // hair
                    this.Hair01.xRot += 0.45F;
                    this.Hair02.xRot += 0.43F;
                    this.Hair03.xRot += 0.49F;
                }
            } // end ship mount
            else { // normal mount ex: cart
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // Body
                    this.translateLegacyPose(0F, 0.27F, 0F);
                    this.Head.xRot += 0.14F;
                    this.BodyMain.xRot = -0.4363F;
                    this.BoobL.xRot -= 0.25F;
                    this.BoobR.xRot -= 0.25F;
                    // arm
                    this.ArmLeft01.xRot = -0.3142F;
                    this.ArmLeft01.zRot = 0.3490F;
                    this.ArmLeft02.zRot = 1.15F;
                    this.ArmRight01.xRot = -0.4363F;
                    this.ArmRight01.zRot = -0.2793F;
                    this.ArmRight02.zRot = -1.4F;
                    // leg
                    addk1 = -1.3090F;
                    addk2 = -1.7F;
                    this.LegLeft01.yRot = 0.3142F;
                    this.LegLeft02.xRot = 1.0472F;
                    this.LegRight01.yRot = -0.35F;
                    this.LegRight01.zRot = -0.2618F;
                    this.LegRight02.xRot = 0.9F;
                    // hair
                    this.Hair01.xRot += 0.12F;
                    this.Hair02.xRot += 0.15F;
                    this.Hair03.xRot += 0.25F;
                } else {
                    // Body
                    this.translateLegacyPose(0F, 0.37F, 0F);
                    this.Head.xRot += 0.14F;
                    this.BodyMain.xRot = -0.5236F;
                    this.BoobL.xRot -= 0.2F;
                    this.BoobR.xRot -= 0.2F;
                    // arm
                    this.ArmLeft01.xRot = -0.4363F;
                    this.ArmLeft01.zRot = 0.3142F;
                    this.ArmRight01.xRot = -0.4363F;
                    this.ArmRight01.zRot = -0.3142F;
                    // leg
                    addk1 = -1.6232F;
                    addk2 = -1.5708F;
                    this.LegLeft01.zRot = -0.3142F;
                    this.LegLeft02.xRot = 1.34F;
                    this.LegRight01.zRot = 0.35F;
                    this.LegRight02.xRot = 1.13F;
                    // hair
                    this.Hair01.xRot += 0.09F;
                    this.Hair02.xRot += 0.43F;
                    this.Hair03.xRot += 0.49F;
                }
            }
        } // end ridding

        // 攻擊動作
        if (ent.getAttackTick() > 0) {
            if (ent.getAttackTick() > 25) {
                // jojo攻擊動作
                if (EmotionHelper.checkModelState(2, ent.getStateEmotion(ID.S.State))) {
                    // Body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.15F, 0F);

                    this.Head.yRot *= 0.8F;
                    this.Head.xRot = 0.4538F;
                    this.BodyMain.xRot = -1.0472F;
                    this.BodyMain.zRot = -0.2094F;
                    // arm
                    this.ArmLeft01.xRot = -0.35F;
                    this.ArmLeft01.zRot = -0.35F;
                    this.ArmLeft02.xRot = -0.5F;
                    this.ArmRight01.xRot = 1.2F;
                    this.ArmRight01.zRot = 0.5236F;
                    this.ArmRight02.xRot = -0.35F;
                    // leg
                    addk1 = 0.5236F;
                    addk2 = 0.1745F;
                    this.LegLeft01.zRot = 0.2618F;
                    this.LegLeft02.xRot = 0.5236F;
                    this.LegRight01.zRot = 0.1745F;
                    this.LegRight02.xRot = 0.5236F;
                    // hair
                    this.Hair01.xRot += 0.09F;
                    this.Hair02.xRot += 0.43F;
                    this.Hair03.xRot += 0.49F;
                } else if (EmotionHelper.checkModelState(3, ent.getStateEmotion(ID.S.State))) {
                    // Body
                    this.Head.yRot *= 0.8F;
                    this.Head.xRot = 0.2094F;
                    this.Head.zRot = -0.2618F;
                    this.BodyMain.xRot = -0.35F;
                    this.BodyMain.zRot = 0.1745F;
                    // arm
                    this.ArmLeft01.xRot = -1.2217F;
                    this.ArmLeft01.yRot = 0.5236F;
                    this.ArmLeft01.zRot = -0.35F;
                    this.ArmLeft02.xRot = -1.3963F;
                    this.ArmRight01.xRot = 0.7854F;
                    this.ArmRight01.zRot = 0.5236F;
                    this.ArmRight02.xRot = -0.5236F;
                    // leg
                    addk1 = -0.2618F;
                    addk2 = 0.3142F;
                    this.LegLeft01.zRot = -0.4363F;
                    this.LegLeft02.xRot = 0.2618F;
                    this.LegRight01.zRot = 0.0873F;
                    // hair
                    this.Hair01.xRot += 0.09F;
                    this.Hair02.xRot += 0.43F;
                    this.Hair03.xRot += 0.49F;
                } else {
                    // arm
                    this.ArmLeft01.xRot = -1.3F;
                    this.ArmLeft01.yRot = -0.7F;
                    this.ArmLeft01.zRot = 0F;
                }
            }
            // 跑道顯示
            // Road visual parts are positioned statically in the constructor; no runtime
            // animation needed
        }

        // 鬢毛調整
        headX = this.Head.xRot * -0.5F;
        this.HairL01.xRot = angleX * 0.03F + headX - 0.26F;
        this.HairL02.xRot = -angleX1 * 0.04F + headX + 0.26F;
        this.HairR01.xRot = angleX * 0.03F + headX - 0.26F;
        this.HairR02.xRot = -angleX1 * 0.04F + headX + 0.26F;

        // swing arm
        float f6 = ent.getSwingTime(f2 % 1F);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight01.xRot = -0.3F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.1F;
            this.ArmRight01.xRot += -f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight01.yRot += -f7 * 20.0F * ((float) Math.PI / 180F);
            this.ArmRight01.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.zRot = 0F;
        }

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
