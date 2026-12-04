package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerAkatsuki;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerInazuma;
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
import net.minecraft.world.entity.HumanoidArm;

public class ModelDestroyerIkazuchi extends ShipModelBaseAdv<Entity> {
    private final float[] offsetItem2 = new float[] {0.06F, 0.81F, -0.1F};


    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "destroyer_ikazuchi"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Butt;
    private final ModelPart Head;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart EquipBase;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight02;
    private final ModelPart LegRight03;
    private final ModelPart LegLeft02;
    private final ModelPart LegLeft03;
    private final ModelPart Skirt02;
    private final ModelPart Hair;
    private final ModelPart Ahoke;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmRight02;
    private final ModelPart ArmRight03;
    private final ModelPart EquipHead01;
    private final ModelPart EquipC01;
    private final ModelPart EquipC02;
    private final ModelPart EquipC04a;
    private final ModelPart EquipC05a;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowHead;

    public ModelDestroyerIkazuchi(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Butt = this.BodyMain.getChild("Butt");
        this.Head = this.BodyMain.getChild("Head");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.EquipC01 = this.EquipBase.getChild("EquipC01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.Hair = this.Head.getChild("Hair");
        this.ArmRight03 = this.ArmRight02.getChild("ArmRight03");
        this.EquipC02 = this.EquipC01.getChild("EquipC02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.EquipHead01 = this.ArmRight03.getChild("EquipHead01");
        this.EquipC05a = this.EquipC02.getChild("EquipC05a");
        this.EquipC04a = this.EquipC02.getChild("EquipC04a");
        this.LegRight03 = this.LegRight02.getChild("LegRight03");
        this.LegLeft03 = this.LegLeft02.getChild("LegLeft03");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowHead = this.GlowBodyMain.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.06F, 1.04F, -0.08F};
        this.offsetBlock = new float[] {0.06F, 1.04F, -0.08F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 105,
                -6.5F, -11.0F, -4.0F, 13.0F, 14.0F, 7.0F, 0.0F, -9.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 0, 88,
                -3.5F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F,
                -7.3F, -9.4F, -0.7F, -0.06981317007977318F, 0.0F, 0.3490658503988659F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 24, 88,
                0.0F, 0.0F, -6.0F, 6.0F, 8.0F, 6.0F, -3.5F, 10.0F, 3.0F);
        PartDefinition armRight03 = addBox(armRight02, "ArmRight03", 36, 102,
                -2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 3.0F, 6.0F, -3.0F);
        PartDefinition equipHead01 = addBox(armRight03, "EquipHead01", 0, 0,
                0.0F, 0.0F, -12.0F, 2.0F, 3.0F, 18.0F, -0.5F, 3.0F, 0.0F, 0.3142F, 0.0F, 0.0F);
        PartDefinition equipHead02 = addBox(equipHead01, "EquipHead02", 0, 0,
                -1.5F, -7.0F, 0.0F, 3.0F, 14.0F, 3.0F, 1.0F, 1.5F, -15.0F);
        addBox(equipHead02, "EquipHead05", 0, 0, -1.0F, -5.0F, 0.0F, 2.0F, 10.0F, 2.0F, 0.0F, 0.0F, -2.0F);
        addBox(equipHead02, "EquipHead03", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, 4.8F, 2.5F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipHead02, "EquipHead04", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, -4.8F, 2.5F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, 0.0F);
        PartDefinition equipC01 = addBox(equipBase, "EquipC01", 0, 0,
                -2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, -7.0F, -11.0F, 9.0F);
        PartDefinition equipC02 = addBox(equipC01, "EquipC02", 0, 0,
                -3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F,
                -2.0F, 0.5F, 0.0F, -0.17453292519943295F, 0.6283185307179586F, 0.0F);
        PartDefinition equipC05a = addBox(equipC02, "EquipC05a", 0, 0,
                -1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F, 1.5F, -3.0F, 0.0F);
        addBox(equipC05a, "EquipC05b", 0, 0, -0.5F, -0.5F, -10.0F, 1.0F, 1.0F, 10.0F, 0.0F, 0.0F, -6.0F);
        PartDefinition equipC04a = addBox(equipC02, "EquipC04a", 0, 0,
                -1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F, -1.5F, -3.0F, 0.0F);
        addBox(equipC04a, "EquipC04b", 0, 0, -0.5F, -0.5F, -10.0F, 1.0F, 1.0F, 10.0F, 0.0F, 0.0F, -6.0F);
        addBox(equipC02, "EquipC03", 0, 0, -3.0F, 0.0F, 0.0F, 6.0F, 2.0F, 5.0F, 0.0F, -5.0F, -2.0F);
        PartDefinition equipMain01 = addBox(equipBase, "EquipMain01", 0, 0,
                -5.5F, -1.0F, 0.0F, 11.0F, 9.0F, 12.0F, 0.0F, -4.0F, 5.0F);
        PartDefinition equipTL02_1 = addBox(equipMain01, "EquipTL02_1", 0, 0,
                -3.0F, -4.0F, -9.0F, 3.0F, 8.0F, 12.0F,
                -5.5F, 6.0F, 4.5F, 0.13962634015954636F, 0.06981317007977318F, 0.0F);
        addBox(equipTL02_1, "EquipTL02c_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, -1.3F, 2.3F, -18.8F);
        addBox(equipTL02_1, "EquipTL02a_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, -1.3F, 0.0F, -19.8F);
        addBox(equipTL02_1, "EquipTL02d_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, -2.3F, 3.0F);
        addBox(equipTL02_1, "EquipTL02b_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, -1.3F, -2.3F, -18.8F);
        addBox(equipTL02_1, "EquipTL02f_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, 2.3F, 3.0F);
        addBox(equipTL02_1, "EquipTL03_1", 36, 45,
                -1.0F, 0.0F, -8.0F, 1.0F, 24.0F, 7.0F,
                -3.0F, -12.0F, 3.0F, 0.0F, 0.3490658503988659F, 0.08726646259971647F);
        addBox(equipTL02_1, "EquipTL02e_1", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, 0.0F, 2.5F);
        addBox(equipMain01, "EquipMain02", 46, 9,
                -4.5F, 0.0F, 0.0F, 9.0F, 7.0F, 9.0F, 0.0F, 7.7F, 0.6F, 0.6283185307179586F, 0.0F, 0.0F);
        addBox(equipMain01, "EquipMain03", 59, 15,
                -1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, 0.0F, 9.5F, 9.0F, 0.5009094953223726F, 0.0F, 0.0F);
        addBox(equipMain01, "EquipMain04", 0, 26,
                -3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F, 0.0F, -16.5F, 9.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition equipTL02 = addBox(equipMain01, "EquipTL02", 0, 0,
                0.0F, -4.0F, -9.0F, 3.0F, 8.0F, 12.0F,
                5.5F, 6.0F, 4.5F, 0.13962634015954636F, -0.06981317007977318F, 0.0F);
        addBox(equipTL02, "EquipTL02c", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, 1.3F, 2.3F, -18.8F);
        addBox(equipTL02, "EquipTL02b", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, 1.3F, -2.3F, -18.8F);
        addBox(equipTL02, "EquipTL03", 36, 45,
                0.0F, 0.0F, -8.0F, 1.0F, 24.0F, 7.0F,
                3.0F, -12.0F, 3.0F, 0.0F, -0.3490658503988659F, -0.08726646259971647F);
        addBox(equipTL02, "EquipTL02e", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, 0.0F, 2.5F);
        addBox(equipTL02, "EquipTL02f", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, 2.3F, 3.0F);
        addBox(equipTL02, "EquipTL02d", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, -2.3F, 3.0F);
        addBox(equipTL02, "EquipTL02a", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, 1.3F, 0.0F, -19.8F);
        PartDefinition cloth01 = addBox(bodyMain, "Cloth01", 84, 31,
                -7.0F, 0.0F, -4.4F, 14.0F, 7.0F, 8.0F, 0.0F, -11.6F, 0.0F);
        addBox(cloth01, "Cloth02", 22, 48, -3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F, 0.0F, 4.8F, -4.3F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 0, 88,
                -2.5F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F,
                7.3F, -9.4F, -0.7F, 0.20943951023931953F, 0.0F, -0.3490658503988659F);
        PartDefinition armLeft02 = addMirroredBox(armLeft01, "ArmLeft02", 24, 88,
                -6.0F, 0.0F, -6.0F, 6.0F, 8.0F, 6.0F, 3.5F, 10.0F, 3.0F);
        addMirroredBox(armLeft02, "ArmLeft03", 36, 102, -2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, -3.0F, 6.0F, -3.0F);
        PartDefinition butt = addBox(bodyMain, "Butt", 54, 66,
                -7.0F, 0.0F, 0.0F, 14.0F, 7.0F, 8.0F, 0.0F, 3.0F, -4.0F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 59,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                -4.4F, 5.5F, 3.2F, -0.03490658503988659F, 0.0F, -0.10471975511965977F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 0, 72,
                -6.0F, 0.0F, 0.0F, 6.0F, 10.0F, 6.0F, 3.0F, 12.0F, -3.0F);
        addMirroredBox(legRight02, "LegRight03", 30, 76, -3.5F, 0.0F, -3.5F, 7.0F, 5.0F, 7.0F, -3.0F, 8.0F, 2.9F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 80, 16,
                -7.5F, 0.0F, 0.0F, 15.0F, 6.0F, 9.0F, 0.0F, 1.7F, -0.4F, -0.05235987755982988F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 76, 0,
                -8.0F, 0.0F, 0.0F, 16.0F, 6.0F, 10.0F, 0.0F, 3.5F, -0.4F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 59,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                4.4F, 5.5F, 3.2F, -0.13962634015954636F, 0.0F, 0.10471975511965977F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 72,
                0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 6.0F, -3.0F, 12.0F, -3.0F);
        addBox(legLeft02, "LegLeft03", 30, 76, -3.5F, 0.0F, -3.5F, 7.0F, 5.0F, 7.0F, 3.0F, 8.0F, 2.9F);
        PartDefinition head = addBox(bodyMain, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -11.8F, -1.0F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 81, -8.0F, -8.0F, -7.4F, 16.0F, 12.0F, 8.0F, 0.0F, -7.5F, 0.3F);
        addBox(hair, "HairU01", 52, 45, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.0F, -7.0F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 88, 101,
                0.0F, 0.0F, 0.0F, 1.0F, 9.0F, 4.0F,
                7.0F, -1.0F, -4.7F, 0.5759586531581287F, 0.2617993877991494F, -0.2617993877991494F);
        addBox(hairL01, "HairL02", 88, 103,
                -1.0F, 0.0F, 0.0F, 1.0F, 7.0F, 4.0F, 1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 1.0471975511965976F);
        addBox(hair, "Ahoke", 0, 37,
                0.0F, -11.0F, -7.0F, 0.0F, 11.0F, 11.0F,
                -1.0F, -6.0F, -6.0F, 1.0471975511965976F, 1.0471975511965976F, 0.0F);
        PartDefinition hairR01 = addBox(hair, "HairR01", 88, 101,
                -1.0F, 0.0F, 0.0F, 1.0F, 9.0F, 4.0F,
                -7.0F, -1.0F, -4.7F, 0.5759586531581287F, -0.2617993877991494F, 0.2617993877991494F);
        addBox(hairR01, "HairR02", 88, 103,
                0.0F, 0.0F, 0.0F, 1.0F, 7.0F, 4.0F, -1.0F, 9.0F, 0.0F, 0.0F, 0.0F, -1.0471975511965976F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        addBox(hairMain, "Hair01", 36, 26,
                -7.5F, 0.0F, 0.0F, 15.0F, 10.0F, 9.0F, 0.0F, 6.8F, 1.1F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -9.0F, 0.0F);
        PartDefinition glowHead = addEmpty(glowBodyMain, "GlowHead", 0.0F, -11.8F, -1.0F);
        addDefaultFaceParts(glowHead);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        // set scale per scaleLevel
        switch (ent.getScaleLevel()) {
            case 3:
                this.scale = 1.6F;
                this.offsetY = -0.53F;
                break;
            case 2:
                this.scale = 1.2F;
                this.offsetY = -0.23F;
                break;
            case 1:
                this.scale = 0.8F;
                this.offsetY = 0.41F;
                break;
            default:
                this.scale = 0.4F;
                this.offsetY = 2.28F;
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
        this.renderShipModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);

        boolean flag = !EmotionHelper.checkModelState(0, state); // cannon
        this.EquipBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(1, state); // anchor
        this.EquipHead01.visible = !flag;
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
        this.EquipC05a.xRot = this.EquipC04a.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
        // [PORT] 1.10.2 -> 1.20.1: preserve legacy dead-pose grounding offset.
        this.translateLegacyPose(0F, 0.51F + 0.24F * ent.getScaleLevel(), 0F);


        this.setFaceHungry(ent);

        // body
        this.Head.xRot = 0F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        this.Ahoke.yRot = 0.5236F;
        this.BodyMain.xRot = 1.55F;
        this.Butt.xRot = 0.21F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.Skirt01.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        // arm
        this.ArmLeft01.xRot = -3F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = 0.3F;
        this.ArmRight01.xRot = -3F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -0.3F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.xRot = -0.2618F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.03F;
        this.LegRight01.xRot = -0.2618F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.03F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        this.EquipHead01.yRot = -1.4F;
        this.EquipHead01.zRot = 1.4F;
        this.EquipC02.yRot = 0.6F;
        this.EquipC04a.xRot = 0F;
        this.EquipC05a.xRot = -0.2F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.5F - 0.14F; // LegLeft01
        addk2 = angleAdd2 * 0.5F - 0.03F; // LegRight01

        // head
        this.Head.xRot = f4 * 0.014F + 0.1047F;
        this.Head.yRot = f3 * 0.01F;
        // body
        this.Ahoke.yRot = angleX * 0.2F + 0.5F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.21F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.Skirt01.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.21F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.35F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = angleAdd1 * 0.25F - 0.07F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.35F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1047F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1047F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        this.EquipHead01.yRot = 0F;
        this.EquipHead01.zRot = 0F;
        this.EquipC02.yRot = 0.5F + this.Head.yRot * 0.5F;
        this.EquipC04a.xRot = -0.2F + this.Head.xRot;
        if (this.EquipC04a.xRot > 0F)
            this.EquipC04a.xRot = 0F;
        this.EquipC05a.xRot = this.EquipC04a.xRot;

        if (!EmotionHelper.checkModelState(0, ent.getStateEmotion(ID.S.State))) {
            this.ArmLeft01.zRot += 0.1F;
            this.ArmRight01.zRot -= 0.1F;
        }

        if (ent.getIsSprinting() || f1 > 0.9F) { // 奔跑動作
            setFace(3);
            // body
            this.Head.xRot -= 0.25F;
            this.BodyMain.xRot = 0.1F;
            this.Skirt01.xRot = -0.1F;
            this.Skirt02.xRot = -0.1885F;
            // arm
            this.ArmLeft01.xRot += 0.1F;
            this.ArmLeft01.zRot -= 0.3F;
            this.ArmRight01.xRot = -2.2F + angleAdd1 * 0.2F;
            this.ArmRight01.zRot = -0.4712F;
            // leg
            addk1 -= 0.2F;
            addk2 -= 0.2F;
            // equip
            this.EquipHead01.yRot = -0.3142F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) { // 潛行, 蹲下動作
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.05F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            this.Butt.xRot = -0.4F;
            this.setLegacyPartOffsetY(this.Butt, -0.19F);
            this.Skirt01.xRot = -0.12F;
            this.Skirt02.xRot = -0.4F;
            this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
            // arm
            this.ArmLeft01.xRot = -0.6F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -0.6F;
            this.ArmRight01.zRot = -0.2618F;
            // leg
            addk1 -= 0.55F;
            addk2 -= 0.55F;
        } // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) {
            // 騎乘動作
            net.minecraft.world.entity.Entity mount = ((net.minecraft.world.entity.Entity) ent)
                    .getVehicle();

            if (mount instanceof EntityDestroyerInazuma ||
                    mount instanceof EntityDestroyerAkatsuki) {
                if (((IShipEmotion) (mount)).getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // Body
                    this.BodyMain.xRot = -0.1F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, -0.1F);
                    this.Skirt01.xRot = -0.07F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.16F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.08F);
                    // arm
                    this.ArmLeft01.xRot = -0.5F;
                    this.ArmLeft01.yRot = -0.2F;
                    this.ArmLeft01.zRot = 0F;
                    this.ArmLeft02.xRot = -1.45F;
                    this.ArmRight01.xRot = -0.5F;
                    this.ArmRight01.yRot = 0.2F;
                    this.ArmRight01.zRot = 0F;
                    this.ArmRight02.xRot = -1.45F;
                    // leg
                    addk1 = -0.65F;
                    addk2 = -0.65F;
                    this.LegLeft01.yRot = 0.0F;
                    this.LegLeft01.zRot = -0.25F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.0F);
                    this.LegLeft02.xRot = 0.8F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.LegRight01.yRot = -0.0F;
                    this.LegRight01.zRot = 0.25F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.0F);
                    this.LegRight02.xRot = 0.8F;
                    this.LegRight02.zRot = -0.0175F;
                    // equip
                    this.EquipHead01.visible = false;
                } else {
                    // Body
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, -0.1F);
                    this.Skirt01.xRot = -0.07F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                    this.Skirt02.xRot = -0.16F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.15F);
                    // arm
                    this.ArmLeft01.xRot = -0.3F;
                    this.ArmLeft01.yRot = -0.2F;
                    this.ArmLeft01.zRot = 0F;
                    this.ArmLeft02.xRot = -1.2F;
                    this.ArmRight01.xRot = -1.8F;
                    this.ArmRight01.yRot = 0.2F;
                    this.ArmRight01.zRot = 0F;
                    // leg
                    addk1 = -0.95F;
                    addk2 = -0.95F;
                    this.LegLeft01.yRot = -0.5F;
                    this.LegLeft01.zRot = -0.1F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.0F);
                    this.LegLeft02.xRot = 0.8F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.LegRight01.yRot = 0.5F;
                    this.LegRight01.zRot = 0.1F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.0F);
                    this.LegRight02.xRot = 0.8F;
                    this.LegRight02.zRot = -0.0175F;
                }
            } else if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // head
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.375F, 0F);

                this.Head.xRot -= 0.1F;
                // body
                this.BodyMain.xRot = -0.25F;
                this.Butt.xRot = -0.2F;
                this.setLegacyPartOffsetY(this.Butt, -0.1F);
                this.Skirt01.xRot = -0.07F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                this.Skirt02.xRot = -0.16F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.15F);
                // arm
                this.ArmLeft01.xRot = 2.5F;
                this.ArmLeft01.zRot = 0.1F;
                this.ArmLeft02.zRot = 1F;
                this.ArmRight01.xRot = 2.5F;
                this.ArmRight01.zRot = -0.1F;
                this.ArmRight02.zRot = -1F;
                // leg
                addk1 = -0.9F;
                addk2 = -0.9F;
                this.LegLeft01.zRot = -0.14F;
                this.LegLeft02.xRot = 1.2217F;
                this.LegLeft02.yRot = 1.2217F;
                this.LegLeft02.zRot = -1.0472F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0.32F);
                this.setLegacyPartOffsetY(this.LegLeft02, 0.05F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.35F);
                this.LegRight01.zRot = 0.14F;
                this.LegRight02.xRot = 1.2217F;
                this.LegRight02.yRot = -1.2217F;
                this.LegRight02.zRot = 1.0472F;
                this.setLegacyPartOffsetX(this.LegRight02, -0.32F);
                this.setLegacyPartOffsetY(this.LegRight02, 0.05F);
                this.setLegacyPartOffsetZ(this.LegRight02, 0.35F);
                // equip
                this.EquipHead01.visible = false;

                // arm special
                float parTick = f2 - (int) f2 + (ent.getTickExisted() % 256);

                if (parTick < 30F) {
                    float az = Mth.sin(parTick * 0.033F * 1.5708F) * 1.8F;
                    float az1 = az * 1.6F;

                    setFace(3);
                    // arm
                    this.ArmLeft01.zRot = 0.1F + az;
                    this.ArmLeft02.zRot = 1F - az1;
                    if (this.ArmLeft02.zRot < 0F)
                        this.ArmLeft02.zRot = 0F;
                    this.ArmRight01.zRot = -0.1F - az;
                    this.ArmRight02.zRot = -1F + az1;
                    if (this.ArmRight02.zRot > 0F)
                        this.ArmRight02.zRot = 0F;
                } else if (parTick < 45F) {
                    setFace(3);
                    // arm
                    this.ArmLeft01.zRot = 1.9F;
                    this.ArmLeft02.zRot = 0F;
                    this.ArmRight01.zRot = -1.9F;
                    this.ArmRight02.zRot = 0F;
                } else if (parTick < 53F) {
                    float az = Mth.cos((parTick - 45F) * 0.125F * 1.5708F);
                    float az1 = az * 1.8F;

                    // arm
                    this.ArmLeft01.zRot = 0.1F + az1;
                    this.ArmLeft02.zRot = 1F - az;
                    this.ArmRight01.zRot = -0.1F - az1;
                    this.ArmRight02.zRot = -1F + az;
                }
            } else {
                // head
                this.translateLegacyPose(0F, 0.375F, 0F);
                this.Head.xRot -= 0.1F;
                // body
                this.BodyMain.xRot = -0.25F;
                this.Butt.xRot = -0.2F;
                this.setLegacyPartOffsetY(this.Butt, -0.1F);
                this.Skirt01.xRot = -0.07F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                this.Skirt02.xRot = -0.16F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.15F);
                // arm
                this.ArmLeft01.xRot = 0.3F;
                this.ArmLeft01.zRot = -0.2618F;
                this.ArmRight01.xRot = 0.3F;
                this.ArmRight01.zRot = 0.2618F;
                // leg
                addk1 = -0.9F;
                addk2 = -0.9F;
                this.LegLeft01.zRot = -0.14F;
                this.LegLeft02.xRot = 1.2217F;
                this.LegLeft02.yRot = 1.2217F;
                this.LegLeft02.zRot = -1.0472F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0.32F);
                this.setLegacyPartOffsetY(this.LegLeft02, 0.05F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.35F);
                this.LegRight01.zRot = 0.14F;
                this.LegRight02.xRot = 1.2217F;
                this.LegRight02.yRot = -1.2217F;
                this.LegRight02.zRot = 1.0472F;
                this.setLegacyPartOffsetX(this.LegRight02, -0.32F);
                this.setLegacyPartOffsetY(this.LegRight02, 0.05F);
                this.setLegacyPartOffsetZ(this.LegRight02, 0.35F);
                // equip
                this.EquipHead01.zRot = 1.2F;
            }
        } // end if sitting

        // 攻擊動作
        if (ent.getAttackTick() > 20 && !ent.getIsRiding()) {
            setFace(3);
            // body
            this.Head.xRot -= 0.1F;
            // equip
            this.EquipHead01.yRot = -0.3142F;

            if (ent.getTickExisted() % 128 < 64) {
                // arm
                this.ArmLeft01.xRot = 0.2356F;
                this.ArmLeft01.zRot = -0.7854F;
                this.ArmLeft02.zRot = 1.5708F;
                this.setLegacyPartOffsetX(this.ArmLeft02, -0.15F);
                this.ArmRight01.xRot = -1.6F + angleAdd1 * 0.2F;
                this.ArmRight01.zRot = -0.4F;
            } else {
                // arm
                this.ArmLeft01.xRot = 0.2356F;
                this.ArmLeft01.zRot = -0.7854F;
                this.ArmLeft02.zRot = 1.5708F;
                this.setLegacyPartOffsetX(this.ArmLeft02, -0.15F);
                this.ArmRight01.xRot = 0.2356F;
                this.ArmRight01.zRot = 0.7854F;
                this.ArmRight02.zRot = -1.5708F;
                this.setLegacyPartOffsetX(this.ArmRight02, 0.15F);
                // equip
                this.EquipHead01.visible = false;
            }
        }

        // swing arm
        float f6 = ent.getSwingTime(f2 - (int) f2);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight01.xRot += -f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight01.yRot += -f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
            this.ArmRight01.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
        }

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }

    @Override
    public float[] getHeldItemOffset(IShipEmotion ent, HumanoidArm side, int type) {
        if (ent.getIsRiding()) {
            return this.offsetItem2;
        }
        return this.offsetItem;
    }
}
