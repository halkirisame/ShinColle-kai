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

public class ModelHeavyCruiserNe extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ca_ne"), "main");

    private final ModelPart BodyMain;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart LegLeft01;
    private final ModelPart LegRight01;
    private final ModelPart Head;
    private final ModelPart TailBase;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmRight02;
    private final ModelPart LegLeft02;
    private final ModelPart LegRight02;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ear01;
    private final ModelPart Ear02;
    private final ModelPart Ahoke;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart TailL01;
    private final ModelPart TailR01;
    private final ModelPart TailL02;
    private final ModelPart TailL03;
    private final ModelPart TailL04;
    private final ModelPart TailL05;
    private final ModelPart TailL06;
    private final ModelPart TailR02;
    private final ModelPart TailR03;
    private final ModelPart TailR04;
    private final ModelPart TailR05;
    private final ModelPart TailR06;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowHead;

    public ModelHeavyCruiserNe(ModelPart root) {
        super();
        this.scale = 0.4F;
        this.offsetY = 2.63F;
        this.BodyMain = root.getChild("BodyMain");
        this.LegLeft01 = this.BodyMain.getChild("LegLeft01");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.TailBase = this.BodyMain.getChild("TailBase");
        this.LegRight01 = this.BodyMain.getChild("LegRight01");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.Head = this.BodyMain.getChild("Head");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.TailL01 = this.TailBase.getChild("TailL01");
        this.TailR01 = this.TailBase.getChild("TailR01");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.Hair = this.Head.getChild("Hair");
        this.Ear02 = this.Head.getChild("Ear02");
        this.Ear01 = this.Head.getChild("Ear01");
        this.HairMain = this.Head.getChild("HairMain");
        this.TailL02 = this.TailL01.getChild("TailL02");
        this.TailR02 = this.TailR01.getChild("TailR02");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.Hair02 = this.HairMain.getChild("Hair02");
        this.TailL03 = this.TailL02.getChild("TailL03");
        this.TailR03 = this.TailR02.getChild("TailR03");
        this.Hair03 = this.Hair02.getChild("Hair03");
        this.TailL04 = this.TailL03.getChild("TailL04");
        this.TailR04 = this.TailR03.getChild("TailR04");
        this.TailL05 = this.TailL04.getChild("TailL05");
        this.TailR05 = this.TailR04.getChild("TailR05");
        this.TailL06 = this.TailL05.getChild("TailL06");
        this.TailR06 = this.TailR05.getChild("TailR06");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowHead = this.GlowBodyMain.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.07F, 0.99F, -0.09F};
        this.offsetBlock = new float[] {0.07F, 0.99F, -0.09F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 93,
                -5.5F, -4.5F, -12.0F, 11.0F, 10.0F, 24.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addBox(bodyMain, "LegLeft01", 48, 92,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                4.0F, 3.0F, 8.3F, 0.13962634015954636F, 0.0F, 0.17453292519943295F);
        addBox(legLeft01, "LegLeft02", 48, 105, -2.5F, 0.0F, 0.0F, 5.0F, 7.0F, 5.0F, 0.0F, 8.0F, -2.5F);
        addBox(bodyMain, "Neck", 0, 78,
                -5.0F, -2.0F, -4.5F, 10.0F, 5.0F, 9.0F, 0.0F, -4.0F, -9.4F, 0.41887902047863906F, 0.0F, 0.0F);
        PartDefinition armLeft01 = addBox(bodyMain, "ArmLeft01", 0, 92,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                4.0F, 3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.20943951023931953F);
        addBox(armLeft01, "ArmLeft02", 0, 105, -5.0F, 0.0F, -5.0F, 5.0F, 7.0F, 5.0F, 2.5F, 8.0F, 2.5F);
        PartDefinition tailBase = addBox(bodyMain, "TailBase", 98, 0,
                -4.0F, -4.0F, 0.0F, 8.0F, 8.0F, 7.0F, 0.0F, -0.5F, 9.0F, 0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition tailL01 = addBox(tailBase, "TailL01", 98, 0,
                -3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 7.0F,
                1.5F, 0.0F, 6.0F, 0.2617993877991494F, 0.41887902047863906F, 0.0F);
        PartDefinition tailL02 = addBox(tailL01, "TailL02", 95, 3,
                -3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 7.0F, 0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.3141592653589793F, 0.0F);
        PartDefinition tailL03 = addBox(tailL02, "TailL03", 95, 1,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.24434609527920614F, 0.0F);
        PartDefinition tailL04 = addBox(tailL03, "TailL04", 97, 3,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.20943951023931953F, 0.0F);
        PartDefinition tailL05 = addBox(tailL04, "TailL05", 95, 2,
                -4.0F, -3.5F, 0.0F, 8.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.13962634015954636F, 0.0F);
        PartDefinition tailL06 = addBox(tailL05, "TailL06", 89, 0,
                -4.5F, -3.5F, 0.0F, 9.0F, 7.0F, 10.0F,
                0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.06981317007977318F, 0.0F);
        PartDefinition tailLHead01 = addBox(tailL06, "TailLHead01", 76, 18,
                -5.5F, -2.0F, 0.0F, 11.0F, 6.0F, 15.0F, 0.0F, 0.0F, -2.5F, -0.12217304763960307F, 0.0F, 0.0F);
        addBox(tailLHead01, "TailLC01", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, 0.0F, 2.2F, 13.5F, -0.18203784098300857F, 0.0F, 0.0F);
        addBox(tailLHead01, "TailLC02", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F,
                -3.0F, 2.0F, 13.5F, -0.091106186954104F, -0.08726646259971647F, 0.0F);
        addBox(tailLHead01, "TailLC03", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F,
                3.0F, 2.0F, 13.5F, -0.136659280431156F, 0.08726646259971647F, 0.0F);
        addBox(tailL06, "TailLHead02", 22, 27,
                -5.0F, -4.0F, 0.0F, 10.0F, 3.0F, 9.0F, 0.0F, 0.0F, 1.5F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition tailR01 = addMirroredBox(tailBase, "TailR01", 101, 0,
                -3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 7.0F,
                -1.5F, 0.0F, 6.0F, 0.2617993877991494F, -0.06981317007977318F, 0.0F);
        PartDefinition tailR02 = addMirroredBox(tailR01, "TailR02", 102, 3,
                -3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 7.0F, 0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition tailR03 = addMirroredBox(tailR02, "TailR03", 97, 2,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.3141592653589793F, 0.06981317007977318F, 0.0F);
        PartDefinition tailR04 = addMirroredBox(tailR03, "TailR04", 100, 2,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.41887902047863906F, 0.13962634015954636F, 0.0F);
        PartDefinition tailR05 = addMirroredBox(tailR04, "TailR05", 97, 0,
                -4.0F, -3.5F, 0.0F, 8.0F, 7.0F, 7.0F,
                0.0F, 0.0F, 5.5F, 0.5235987755982988F, 0.13962634015954636F, 0.0F);
        PartDefinition tailR06 = addMirroredBox(tailR05, "TailR06", 89, 1,
                -4.5F, -3.5F, 0.0F, 9.0F, 7.0F, 10.0F,
                0.0F, 0.0F, 5.5F, 0.2617993877991494F, 0.13962634015954636F, 0.0F);
        PartDefinition tailRHead01 = addMirroredBox(tailR06, "TailRHead01", 76, 18,
                -5.5F, -2.0F, 0.0F, 11.0F, 6.0F, 15.0F, 0.0F, 0.0F, -2.5F, -0.12217304763960307F, 0.0F, 0.0F);
        addBox(tailRHead01, "TailRC02", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F,
                -3.0F, 2.0F, 13.5F, -0.091106186954104F, -0.08726646259971647F, 0.0F);
        addBox(tailRHead01, "TailRC01", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, 0.0F, 2.2F, 13.5F, -0.18203784098300857F, 0.0F, 0.0F);
        addBox(tailRHead01, "TailRC03", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F,
                3.0F, 2.0F, 13.5F, -0.136659280431156F, 0.08726646259971647F, 0.0F);
        addMirroredBox(tailR06, "TailRHead02", 22, 27,
                -5.0F, -4.0F, 0.0F, 10.0F, 3.0F, 9.0F, 0.0F, 0.0F, 1.5F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(bodyMain, "LegRight01", 48, 92,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                -4.0F, 3.0F, 8.3F, -0.13962634015954636F, 0.0F, -0.17453292519943295F);
        addMirroredBox(legRight01, "LegRight02", 48, 105, -2.5F, 0.0F, 0.0F, 5.0F, 7.0F, 5.0F, 0.0F, 8.0F, -2.5F);
        PartDefinition armRight01 = addMirroredBox(bodyMain, "ArmRight01", 0, 92,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                -4.0F, 3.0F, -6.0F, 0.13962634015954636F, 0.0F, -0.20943951023931953F);
        addMirroredBox(armRight01, "ArmRight02", 0, 105, 0.0F, 0.0F, -5.0F, 5.0F, 7.0F, 5.0F, -2.5F, 8.0F, 2.5F);
        PartDefinition head = addBox(bodyMain, "Head", 44, 65,
                -7.0F, -11.0F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -6.0F, -13.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 40, -8.0F, -8.0F, -7.2F, 16.0F, 17.0F, 8.0F, 0.0F, -4.0F, 0.0F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -4.0F, -11.5F, 0.0F, 12.0F, 12.0F, 0.0F, -8.5F, -5.0F, 0.0F, 0.5235987755982988F, 0.0F);
        addMirroredBox(head, "Ear02", 0, 26,
                -2.0F, 0.0F, -7.0F, 4.0F, 7.0F, 7.0F, -4.2F, -11.0F, 6.8F, -0.8378F, 0.1222F, -0.1745F);
        addBox(head, "Ear01", 0, 26,
                -2.0F, 0.0F, -7.0F, 4.0F, 7.0F, 7.0F, 4.2F, -11.0F, 6.8F, -0.8378F, -0.1222F, 0.1745F);
        PartDefinition hairMain = addBox(head, "HairMain", 0, 56,
                -7.5F, 0.0F, 0.0F, 15.0F, 12.0F, 10.0F, 0.0F, -11.5F, -3.0F);
        PartDefinition hair02 = addBox(hairMain, "Hair02", 78, 92,
                -2.0F, 0.0F, -3.5F, 3.0F, 10.0F, 7.0F,
                -6.3F, 4.7F, 2.0F, 0.20943951023931953F, 0.0F, 0.17453292519943295F);
        addBox(hair02, "Hair03", 80, 109,
                -2.0F, 0.0F, -3.0F, 3.0F, 12.0F, 6.0F,
                0.2F, 7.5F, -0.3F, -0.2617993877991494F, 0.0F, -0.2617993877991494F);
        addBox(hairMain, "Hair01", 0, 40,
                -7.5F, 0.0F, 0.0F, 15.0F, 7.0F, 9.0F, 0.0F, 9.0F, 1.6F, 0.3490658503988659F, 0.0F, 0.0F);
        addBox(bodyMain, "Cloth01", 42, 39,
                -4.0F, 0.0F, 0.0F, 8.0F, 9.0F, 0.0F, 0.0F, -1.0F, -13.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 0.0F);
        PartDefinition glowHead = addEmpty(glowBodyMain, "GlowHead", 0.0F, -6.0F, -13.0F);
        addFaceParts(glowHead, -8.5F, -0.7F, 0.7F, -6.8F);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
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

    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.2F, 0F);

        this.setFaceHungry(ent);

        // 頭部
        this.Head.xRot = 0.7853F;
        this.Head.yRot = 0F;
        // Body
        this.Ahoke.yRot = 0.45F;
        this.BodyMain.xRot = 0F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = -1.4835F;
        this.setLegacyPartOffsetY(this.Head, 0F);
        this.setLegacyPartOffsetY(this.GlowHead, 0F);
        // hair
        this.Hair02.xRot = 0.21F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -0.2618F;
        this.Hair03.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = 0.1745F;
        this.ArmLeft01.zRot = 0.4537F;
        this.setLegacyPartOffsetZ(this.ArmLeft01, 0F);
        this.ArmLeft02.zRot = 0F;
        this.ArmRight01.xRot = -0.1745F;
        this.ArmRight01.zRot = -0.05F;
        this.setLegacyPartOffsetZ(this.ArmRight01, 0F);
        this.ArmRight02.zRot = 0F;
        // leg
        this.LegLeft01.xRot = -0.1745F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.4537F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.LegRight01.xRot = 0.1745F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.05F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.zRot = 0F;
        // tail
        this.TailBase.xRot = 0.8F;
        this.TailL01.xRot = 0.2618F;
        this.TailL01.yRot = -0.2F;
        this.TailL01.zRot = this.TailL01.yRot * 0.25F;
        this.TailL02.xRot = 0.2618F;
        this.TailL02.yRot = -0.3F;
        this.TailL02.zRot = this.TailL02.yRot * 0.25F;
        this.TailL03.xRot = 0.2618F;
        this.TailL03.yRot = -0.2F;
        this.TailL03.zRot = this.TailL03.yRot * 0.25F;
        this.TailL04.xRot = 0.35F;
        this.TailL04.yRot = 0.2F;
        this.TailL04.zRot = this.TailL04.yRot * 0.25F;
        this.TailL05.xRot = 0.4F;
        this.TailL05.yRot = 0.2F;
        this.TailL05.zRot = this.TailL05.yRot * 0.25F;
        this.TailL06.xRot = 0.45F;
        this.TailL06.yRot = 0.1F;
        this.TailL06.zRot = this.TailL06.yRot * 0.25F;
        this.TailR01.xRot = 0.6F;
        this.TailR01.yRot = 0.2617F;
        this.TailR01.zRot = this.TailR01.yRot * 0.25F;
        this.TailR02.xRot = 0.6F;
        this.TailR02.yRot = -0.2F;
        this.TailR02.zRot = this.TailR02.yRot * 0.25F;
        this.TailR03.xRot = 0.5F;
        this.TailR03.yRot = -0.1F;
        this.TailR03.zRot = this.TailR03.yRot * 0.25F;
        this.TailR04.xRot = 0.3F;
        this.TailR04.yRot = -0.1F;
        this.TailR04.zRot = this.TailR04.yRot * 0.25F;
        this.TailR05.xRot = 0.1F;
        this.TailR05.yRot = 0.1F;
        this.TailR05.zRot = this.TailR05.yRot * 0.25F;
        this.TailR06.xRot = -0.1F;
        this.TailR06.yRot = 0.1F;
        this.TailR06.zRot = this.TailR06.yRot * 0.25F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.08F + 0.6F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.5F - 0.14F; // LegLeft01
        addk2 = angleAdd2 * 0.5F + 0.14F; // LegRight01
        this.ArmRight01.xRot = addk1;
        this.ArmLeft01.xRot = addk2;

        // head
        this.Head.xRot = f4 * 0.014F; // 上下角度
        this.Head.yRot = f3 * 0.01F; // 左右角度 角度轉成rad 即除以57.29578
        // body
        this.Ahoke.yRot = angleX * 0.25F + 0.45F;
        this.BodyMain.xRot = 0F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.setLegacyPartOffsetY(this.Head, 0F);
        this.setLegacyPartOffsetY(this.GlowHead, 0F);
        // hair
        this.Hair02.xRot = angleX1 * 0.04F + 0.21F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = angleX2 * 0.07F - 0.2618F;
        this.Hair03.zRot = 0F;
        // arm
        this.ArmLeft01.zRot = 0.21F;
        this.setLegacyPartOffsetZ(this.ArmLeft01, 0F);
        this.ArmLeft02.zRot = 0F;
        this.ArmRight01.zRot = -0.21F;
        this.setLegacyPartOffsetZ(this.ArmRight01, 0F);
        this.ArmRight02.zRot = 0F;
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1745F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1745F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.zRot = 0F;
        // tail
        this.TailBase.xRot = 0.8F;
        this.TailL01.xRot = 0.2618F;
        this.TailL01.yRot = Mth.cos(-f2 * 0.1F + 0.7F) * 0.2F + 0.5F;
        this.TailL01.zRot = this.TailL01.yRot * 0.25F;
        this.TailL02.xRot = 0.2618F;
        this.TailL02.yRot = Mth.cos(-f2 * 0.1F + 1.4F) * 0.25F;
        this.TailL02.zRot = this.TailL02.yRot * 0.25F;
        this.TailL03.xRot = 0.2618F;
        this.TailL03.yRot = Mth.cos(-f2 * 0.1F + 2.1F) * 0.3F;
        this.TailL03.zRot = this.TailL03.yRot * 0.25F;
        this.TailL04.xRot = 0.35F;
        this.TailL04.yRot = Mth.cos(-f2 * 0.1F + 2.8F) * 0.35F;
        this.TailL04.zRot = this.TailL04.yRot * 0.25F;
        this.TailL05.xRot = 0.4F;
        this.TailL05.yRot = Mth.cos(-f2 * 0.1F + 3.5F) * 0.4F;
        this.TailL05.zRot = this.TailL05.yRot * 0.25F;
        this.TailL06.xRot = 0.45F;
        this.TailL06.yRot = Mth.cos(-f2 * 0.1F + 4.2F) * 0.35F;
        this.TailL06.zRot = this.TailL06.yRot * 0.25F;
        this.TailR01.xRot = 0.2618F;
        this.TailR01.yRot = Mth.cos(-f2 * 0.1F + 0.7F) * 0.2F - 0.5F;
        this.TailR01.zRot = this.TailR01.yRot * 0.25F;
        this.TailR02.xRot = 0.2618F;
        this.TailR02.yRot = Mth.cos(-f2 * 0.1F + 1.4F) * 0.25F;
        this.TailR02.zRot = this.TailR02.yRot * 0.25F;
        this.TailR03.xRot = 0.2618F;
        this.TailR03.yRot = Mth.cos(-f2 * 0.1F + 2.1F) * 0.3F;
        this.TailR03.zRot = this.TailR03.yRot * 0.25F;
        this.TailR04.xRot = 0.35F;
        this.TailR04.yRot = Mth.cos(-f2 * 0.1F + 2.8F) * 0.35F;
        this.TailR04.zRot = this.TailR04.yRot * 0.25F;
        this.TailR05.xRot = 0.4F;
        this.TailR05.yRot = Mth.cos(-f2 * 0.1F + 3.5F) * 0.4F;
        this.TailR05.zRot = this.TailR05.yRot * 0.25F;
        this.TailR06.xRot = 0.45F;
        this.TailR06.yRot = Mth.cos(-f2 * 0.1F + 4.2F) * 0.45F;
        this.TailR06.zRot = this.TailR06.yRot * 0.25F;

        // ear
        float modf2 = f2 % 128F;
        if (modf2 < 6F) {
            // total 10 ticks, loop twice in 20 ticks
            if (modf2 >= 3F)
                modf2 -= 3F;
            float anglef2 = Mth.sin(modf2 * 1.0472F) * 0.25F;
            this.Ear01.zRot = anglef2 + 0.1745F;
            this.Ear02.zRot = -anglef2 - 0.1745F;
        } else {
            this.Ear01.zRot = 0.1745F;
            this.Ear02.zRot = -0.1745F;
        }

        if (ent.getIsSprinting() || f1 > 0.8F) { // 奔跑動作
            // leg
            addk1 *= 2F;
            addk2 *= 2F;
            this.ArmRight01.xRot = addk1;
            this.ArmLeft01.xRot = addk2;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        ent.getIsSneaking(); // 潛行, 蹲下動作
        // head
        this.setLegacyPartOffsetY(this.Head, 0.2F);
        this.setLegacyPartOffsetY(this.GlowHead, 0.2F);
        // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) {
            // 騎乘動作
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // head
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.22F, 0F);

                this.Head.xRot = 1.5359F;
                this.setLegacyPartOffsetY(this.Head, 0.25F);
                this.GlowHead.xRot = 1.5359F;
                this.setLegacyPartOffsetY(this.GlowHead, 0.25F);
                // arm
                addk1 = 1.5359F;
                addk2 = 1.5359F;
                this.ArmLeft01.xRot = -1.5359F;
                this.ArmLeft01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.ArmLeft01, -0.18F);
                this.ArmRight01.xRot = -1.5359F;
                this.ArmRight01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.ArmRight01, -0.18F);
                // tail
                this.TailBase.xRot = 0.0873F;
                this.TailL01.xRot = 0.02618F;
                this.TailL01.yRot *= 0.5F;
                this.TailL02.xRot = -0.02618F;
                this.TailL02.yRot *= 0.5F;
                this.TailL03.xRot = -0.02618F;
                this.TailL03.yRot *= 0.5F;
                this.TailL04.xRot = -0.035F;
                this.TailL04.yRot *= 0.5F;
                this.TailL05.xRot = -0.04F;
                this.TailL05.yRot *= 0.5F;
                this.TailL06.xRot = -0.045F;
                this.TailL06.yRot *= 0.5F;
                this.TailR01.xRot = -0.02618F;
                this.TailR01.yRot *= 0.5F;
                this.TailR02.xRot = -0.02618F;
                this.TailR02.yRot *= 0.5F;
                this.TailR03.xRot = -0.02618F;
                this.TailR03.yRot *= 0.5F;
                this.TailR04.xRot = -0.035F;
                this.TailR04.yRot *= 0.5F;
                this.TailR05.xRot = -0.04F;
                this.TailR05.yRot *= 0.5F;
                this.TailR06.xRot = -0.045F;
                this.TailR06.yRot *= 0.5F;
            } else {
                // head
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.22F, 0F);

                this.Head.xRot -= 0.5F;
                this.GlowHead.xRot -= 0.5F;
                this.setLegacyPartOffsetY(this.Head, 0.25F);
                this.setLegacyPartOffsetY(this.GlowHead, 0.25F);
                // arm
                addk1 = 1.5359F;
                addk2 = 1.5359F;
                this.ArmLeft01.xRot = -1.5359F;
                this.ArmLeft01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.ArmLeft01, -0.18F);
                this.ArmLeft02.zRot = 1.1868F;
                this.ArmRight01.xRot = -1.5359F;
                this.ArmRight01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.ArmRight01, -0.18F);
                this.ArmRight02.zRot = -1.1868F;
            }
        } // end if sitting

        // 攻擊動作
        if (ent.getAttackTick() > 20) {
            // tail
            this.TailL01.xRot = 0.2618F;
            this.TailL01.yRot = 0.2618F;
            this.TailL01.zRot = 0F;
            this.TailL02.xRot = 0.35F;
            this.TailL02.yRot = 0.1748F;
            this.TailL02.zRot = 0F;
            this.TailL03.xRot = 0.4363F;
            this.TailL03.yRot = 0.14F;
            this.TailL03.zRot = 0F;
            this.TailL04.xRot = 0.5236F;
            this.TailL04.yRot = 0.14F;
            this.TailL04.zRot = 0F;
            this.TailL05.xRot = 0.6109F;
            this.TailL05.yRot = 0.1745F;
            this.TailL05.zRot = 0F;
            this.TailL06.xRot = 0.35F;
            this.TailL06.yRot = 0F;
            this.TailL06.zRot = 0F;
            this.TailR01.xRot = 0.2618F;
            this.TailR01.yRot = -0.2618F;
            this.TailR01.zRot = 0F;
            this.TailR02.xRot = 0.35F;
            this.TailR02.yRot = -0.1748F;
            this.TailR02.zRot = 0F;
            this.TailR03.xRot = 0.35F;
            this.TailR03.yRot = -0.14F;
            this.TailR03.zRot = 0F;
            this.TailR04.xRot = 0.4363F;
            this.TailR04.yRot = -0.14F;
            this.TailR04.zRot = 0F;
            this.TailR05.xRot = 0.4363F;
            this.TailR05.yRot = -0.14F;
            this.TailR05.zRot = 0F;
            this.TailR06.xRot = 0.35F;
            this.TailR06.yRot = 0F;
            this.TailR06.zRot = 0F;
        }

        // swing arm
        float f6 = ent.getSwingTime(f2 - (int) f2);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight01.xRot = -0.6F - f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight01.yRot = 0F - f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
            this.ArmRight01.zRot = 0.2F - -f8 * 20.0F * ((float) Math.PI / 180F);
        }

        // 鬢毛調整
        float headZ = this.Head.zRot * -0.5F;
        float headX = this.Head.xRot * -0.5F - 0.05F;
        this.Hair02.xRot += headX * 0.5F;
        this.Hair03.xRot += headX * 0.2F;
        this.Hair02.zRot += headZ * 0.8F;
        this.Hair03.zRot += headZ * 0.4F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
