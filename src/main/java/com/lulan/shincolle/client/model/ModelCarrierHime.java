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

public class ModelCarrierHime extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "cv_hime"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Butt;
    private final ModelPart ArmRight01;
    private final ModelPart ArmLeft01;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairR02;
    private final ModelPart Hair01;
    private final ModelPart Hair04;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart Hair05;
    private final ModelPart Hair06;
    private final ModelPart Hair07;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft02;
    private final ModelPart LegLeft01a;
    private final ModelPart LegLeft01b;
    private final ModelPart Skirt02;
    private final ModelPart LegRight01a;
    private final ModelPart LegRight01b;
    private final ModelPart LegRight02;
    private final ModelPart ArmRight02;
    private final ModelPart EquipSR01;
    private final ModelPart ArmLeft02;
    private final ModelPart EquipSL01;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBodyMain2;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart GlowArmLeft01;
    private final ModelPart GlowArmLeft02;
    private final ModelPart GlowArmRight01;
    private final ModelPart GlowArmRight02;

    public ModelCarrierHime(ModelPart root) {
        super();
        this.scale = 0.47F;
        this.offsetY = 1.7F;
        this.BodyMain = root.getChild("BodyMain");
        this.Butt = this.BodyMain.getChild("Butt");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Head = this.Neck.getChild("Head");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegRight01a = this.LegRight01.getChild("LegRight01a");
        this.LegRight01b = this.LegRight01.getChild("LegRight01b");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.LegLeft01a = this.LegLeft01.getChild("LegLeft01a");
        this.LegLeft01b = this.LegLeft01.getChild("LegLeft01b");
        this.Hair = this.Head.getChild("Hair");
        this.HairMain = this.Head.getChild("HairMain");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Hair04 = this.HairMain.getChild("Hair04");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.Hair05 = this.Hair04.getChild("Hair05");
        this.Hair03 = this.Hair02.getChild("Hair03");
        this.Hair06 = this.Hair05.getChild("Hair06");
        this.Hair07 = this.Hair06.getChild("Hair07");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowBodyMain2 = root.getChild("GlowBodyMain2");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowArmLeft01 = this.GlowBodyMain2.getChild("GlowArmLeft01");
        this.GlowArmRight01 = this.GlowBodyMain2.getChild("GlowArmRight01");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.GlowArmLeft02 = this.GlowArmLeft01.getChild("GlowArmLeft02");
        this.GlowArmRight02 = this.GlowArmRight01.getChild("GlowArmRight02");
        this.loadFaceParts(this.GlowHead);

        this.EquipSL01 = this.GlowArmLeft02.getChild("EquipSL01");
        this.EquipSR01 = this.GlowArmRight02.getChild("EquipSR01");
        this.offsetItem = new float[] {0.06F, 0.98F, -0.06F};
        this.offsetBlock = new float[] {0.06F, 0.98F, -0.06F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition butt = addBox(bodyMain, "Butt", 52, 61,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(butt, "LegRight01", 0, 83,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.17453292519943295F, 0.0F, -0.10471975511965977F);
        PartDefinition legRight02 = addMirroredBox(legRight01, "LegRight02", 103, 0,
                -3.0F, 0.0F, 0.0F, 6.0F, 3.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        PartDefinition shoesR01 = addMirroredBox(legRight02, "ShoesR01", 100, 0,
                -3.5F, 0.0F, -3.5F, 7.0F, 4.0F, 7.0F, 0.0F, 2.0F, 3.0F, 0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition shoesR02 = addMirroredBox(shoesR01, "ShoesR02", 90, 0,
                -4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 9.0F, 0.0F, 2.5F, -0.7F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition shoesR03 = addMirroredBox(shoesR02, "ShoesR03", 100, 3,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 2.4F, -0.7F, -0.13962634015954636F, 0.0F, 0.0F);
        addMirroredBox(shoesR03, "ShoesR04", 104, 13,
                -3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, 0.0F, 2.2F, -0.3F, -0.20943951023931953F, 0.0F, 0.0F);
        addMirroredBox(legRight01, "LegRight01a", 95, 0,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 8.6F, -0.2F, 0.20943951023931953F, 0.0F, 0.0F);
        addMirroredBox(legRight01, "LegRight01b", 96, 2,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 11.6F, -0.1F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 46, 34,
                -8.5F, 0.0F, -6.0F, 17.0F, 4.0F, 9.0F, 0.0F, 2.9F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 42, 47,
                -9.0F, 0.0F, -6.0F, 18.0F, 4.0F, 10.0F, 0.0F, 2.8F, -0.5F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 83,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.3490658503988659F, 0.0F, 0.10471975511965977F);
        PartDefinition legLeft02 = addBox(legLeft01, "LegLeft02", 92, 2,
                -3.0F, 0.0F, 0.0F, 6.0F, 3.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        PartDefinition shoesL01 = addBox(legLeft02, "ShoesL01", 97, 2,
                -3.5F, 0.0F, -3.5F, 7.0F, 4.0F, 7.0F, 0.0F, 2.0F, 3.0F, 0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition shoesL02 = addBox(shoesL01, "ShoesL02", 90, 0,
                -4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 9.0F, 0.0F, 2.5F, -0.7F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition shoesL03 = addBox(shoesL02, "ShoesL03", 95, 0,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 2.4F, -0.7F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(shoesL03, "ShoesL04", 104, 13,
                -3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, 0.0F, 2.2F, -0.3F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(legLeft01, "LegLeft01a", 92, 2,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 8.6F, -0.2F, 0.20943951023931953F, 0.0F, 0.0F);
        addBox(legLeft01, "LegLeft01b", 93, 3,
                -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 11.6F, -0.1F, 0.20943951023931953F, 0.0F, 0.0F);
        addBox(bodyMain, "Cloth01", 0, 22, -7.0F, 0.0F, -4.0F, 14.0F, 5.0F, 8.0F, 0.0F, -11.5F, -0.3F);
        addMirroredBox(bodyMain, "BoobL", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                3.5F, -8.1F, -3.7F, -0.6981317007977318F, 0.08726646259971647F, 0.08726646259971647F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 4, 85,
                -2.0F, -1.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.3490658503988659F, 0.0F, -0.2617993877991494F);
        addMirroredBox(armLeft01, "ArmLeft01b", 90, 6,
                -3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.5F, 9.0F, -0.1F, 0.20943951023931953F, 0.0F, 0.0F);
        addMirroredBox(armLeft01, "ArmLeft02", 96, 2, -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 12.0F, 2.5F);
        addMirroredBox(armLeft01, "ArmLeft01a", 90, 9,
                -3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.5F, 5.5F, -0.2F, 0.20943951023931953F, 0.0F, 0.0F);
        addBox(bodyMain, "Cloth02", 36, 93, -3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 0.0F, 0.3F, -4.5F, -6.5F);
        PartDefinition neck = addBox(bodyMain, "Neck", 100, 2,
                -3.0F, -2.0F, -3.5F, 6.0F, 2.0F, 6.0F, 0.0F, -10.3F, 0.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.0F, -0.7F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.2F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.0F);
        addBox(hair, "Ahoke", 106, 31,
                0.0F, -6.0F, -10.5F, 0.0F, 11.0F, 11.0F,
                0.0F, -7.0F, -6.0F, 0.20943951023931953F, 0.6981317007977318F, 0.0F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                -7.0F, 3.0F, -5.5F, -0.13962634015954636F, 0.17453292519943295F, 0.08726646259971647F);
        addMirroredBox(hairR01, "HairR02", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 4.0F,
                0.2F, 7.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.05235987755982988F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                7.0F, 3.0F, -5.5F, -0.13962634015954636F, -0.17453292519943295F, -0.08726646259971647F);
        addBox(hairL01, "HairL02", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 4.0F,
                0.0F, 7.0F, 0.0F, 0.17453292519943295F, 0.0F, 0.08726646259971647F);
        PartDefinition hairMain = addBox(head, "HairMain", 0, 57,
                -7.5F, 0.0F, 0.0F, 15.0F, 12.0F, 10.0F, 0.0F, -15.0F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 0, 57,
                -7.5F, 0.0F, 0.0F, 15.0F, 17.0F, 9.0F, 0.0F, 9.0F, 1.0F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition hair02 = addBox(hair01, "Hair02", 0, 58,
                -8.0F, 0.0F, -5.0F, 16.0F, 16.0F, 8.0F, 0.0F, 13.5F, 5.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(hair02, "Hair03", 0, 35,
                -8.0F, 0.0F, -4.5F, 16.0F, 15.0F, 7.0F, 0.0F, 12.5F, -0.1F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition hair04 = addBox(hairMain, "Hair04", 108, 0,
                0.0F, -2.0F, -2.0F, 2.0F, 4.0F, 4.0F,
                6.5F, 3.5F, 6.0F, 0.0F, -0.08726646259971647F, -0.08726646259971647F);
        PartDefinition hair05 = addBox(hair04, "Hair05", 108, 28,
                0.0F, -2.5F, -2.5F, 5.0F, 9.0F, 5.0F,
                1.5F, -1.0F, 0.0F, 0.10471975511965977F, -0.08726646259971647F, -0.17453292519943295F);
        PartDefinition hair06 = addBox(hair05, "Hair06", 109, 28,
                -2.0F, 0.0F, -2.5F, 4.0F, 7.0F, 5.0F,
                2.5F, 4.0F, 0.0F, 0.20943951023931953F, 0.0F, 0.13962634015954636F);
        addBox(hair06, "Hair07", 110, 29,
                -2.0F, 0.0F, -2.0F, 4.0F, 7.0F, 4.0F,
                0.0F, 6.0F, 0.0F, -0.2617993877991494F, 0.0F, 0.13962634015954636F);
        PartDefinition armRight01 = addMirroredBox(bodyMain, "ArmRight01", 0, 85,
                -3.0F, -1.0F, -2.5F, 5.0F, 8.0F, 5.0F, -7.8F, -9.3F, -0.7F, 0.0F, 0.0F, 0.2617993877991494F);
        addMirroredBox(armRight01, "ArmRight02", 93, 0, 0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 12.0F, 2.5F);
        addBox(armRight01, "ArmRight01a", 92, 3,
                -3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, -0.5F, 5.5F, -0.2F, 0.20943951023931953F, 0.0F, 0.0F);
        addBox(armRight01, "ArmRight01b", 92, 0,
                -3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, -0.5F, 9.0F, -0.1F, 0.20943951023931953F, 0.0F, 0.0F);
        addBox(bodyMain, "BoobR", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                -3.5F, -8.1F, -3.7F, -0.6981317007977318F, -0.08726646259971647F, -0.08726646259971647F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.3F, 0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.0F, -0.7F);
        addDefaultFaceParts(glowHead);
        PartDefinition glowBodyMain2 = addEmpty(partdefinition, "GlowBodyMain2", 0.0F, -15.0F, 0.0F);
        PartDefinition glowArmLeft01 = addEmpty(glowBodyMain2, "GlowArmLeft01", 7.8F, -9.3F, -0.7F);
        PartDefinition glowArmLeft02 = addEmpty(glowArmLeft01, "GlowArmLeft02", 3.0F, 12.0F, 2.5F);
        PartDefinition equipSL01 = addBox(glowArmLeft02, "EquipSL01", 0, 0,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F,
                -3.0F, 10.5F, -6.0F, -1.5707963267948966F, 0.0F, 1.5707963267948966F);
        PartDefinition equipSL02 = addBox(equipSL01, "EquipSL02", 0, 0,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        addBox(equipSL02, "EquipSL03", 0, 0, -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSL04 = addBox(equipSL01, "EquipSL04", 109, 0,
                -0.5F, -9.0F, -0.5F, 1.0F, 9.0F, 1.0F, 0F, 0F, 0F);
        addBox(equipSL04, "EquipSL05", 100, 0, -1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, -9.0F, 0.0F);
        PartDefinition glowArmRight01 = addEmpty(glowBodyMain2, "GlowArmRight01", -7.8F, -9.3F, -0.7F);
        PartDefinition glowArmRight02 = addEmpty(glowArmRight01, "GlowArmRight02", -3.0F, 12.0F, 2.5F);
        PartDefinition equipSR01 = addBox(glowArmRight02, "EquipSR01", 0, 0,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F,
                3.0F, 10.5F, -6.0F, -1.5707963267948966F, 0.0F, 1.5707963267948966F);
        PartDefinition equipSR02 = addBox(equipSR01, "EquipSR02", 0, 0,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        addBox(equipSR02, "EquipSR03", 0, 0, -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR04 = addBox(equipSR01, "EquipSR04", 107, 0,
                -0.5F, -9.0F, -0.5F, 1.0F, 9.0F, 1.0F, 0F, 0F, 0F);
        addBox(equipSR04, "EquipSR05", 100, 0, -1.0F, -2.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, -9.0F, 0.0F);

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
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain, this.GlowBodyMain2);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);
        boolean f1 = EmotionHelper.checkModelState(1, state);
        boolean f2 = EmotionHelper.checkModelState(2, state);

        if (f1 || f2) {
            this.GlowBodyMain2.visible = true;
            this.GlowArmLeft01.visible = f1;
            this.GlowArmRight01.visible = f2;
        } else {
            this.GlowBodyMain2.visible = false;
        }
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowNeck.xRot = this.Neck.xRot;
        this.GlowNeck.yRot = this.Neck.yRot;
        this.GlowNeck.zRot = this.Neck.zRot;
        this.GlowBodyMain2.xRot = this.BodyMain.xRot;
        this.GlowBodyMain2.yRot = this.BodyMain.yRot;
        this.GlowBodyMain2.zRot = this.BodyMain.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
        this.GlowArmLeft01.xRot = this.ArmLeft01.xRot;
        this.GlowArmLeft01.yRot = this.ArmLeft01.yRot;
        this.GlowArmLeft01.zRot = this.ArmLeft01.zRot;
        this.GlowArmLeft02.xRot = this.ArmLeft02.xRot;
        this.GlowArmLeft02.yRot = this.ArmLeft02.yRot;
        this.GlowArmLeft02.zRot = this.ArmLeft02.zRot;
        this.GlowArmRight01.xRot = this.ArmRight01.xRot;
        this.GlowArmRight01.yRot = this.ArmRight01.yRot;
        this.GlowArmRight01.zRot = this.ArmRight01.zRot;
        this.GlowArmRight02.xRot = this.ArmRight02.xRot;
        this.GlowArmRight02.yRot = this.ArmRight02.yRot;
        this.GlowArmRight02.zRot = this.ArmRight02.zRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.49F, 0F);

        this.setFaceHungry(ent);

        // head
        this.Head.xRot = 0.65F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // 胸部
        this.BoobL.xRot = -0.75F;
        this.BoobR.xRot = -0.75F;
        // body
        this.Ahoke.yRot = 0.7F;
        this.BodyMain.xRot = -0.2F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = -0.14F;
        this.Skirt01.xRot = -0.1745F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.2618F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        // hair
        this.Hair01.xRot = -0.1F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -0.2F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -0.14F;
        this.Hair03.zRot = 0F;
        this.Hair05.xRot = -0.4F;
        this.Hair05.zRot = 0F;
        this.Hair06.xRot = 0.14F;
        this.Hair06.zRot = 0F;
        this.Hair07.xRot = -0.2F;
        this.Hair07.zRot = 0F;
        this.HairL01.xRot = -0.14F;
        this.HairL01.zRot = 0F;
        this.HairL02.xRot = 0.17F;
        this.HairL02.zRot = 0F;
        this.HairR01.xRot = -0.14F;
        this.HairR01.zRot = 0F;
        this.HairR02.xRot = 0.17F;
        this.HairR02.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = 0.2F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -0.2618F;
        this.ArmLeft02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = 0.2F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = 0.2618F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.ArmRight02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.xRot = -0.9F;
        this.LegLeft01.zRot = -0.14F;
        this.LegLeft02.xRot = 1.2217F;
        this.LegLeft02.yRot = 1.2217F;
        this.LegLeft02.zRot = -1.0472F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0.22F);
        this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0.2F);
        this.LegRight01.xRot = -0.9F;
        this.LegRight01.zRot = 0.14F;
        this.LegRight02.xRot = 1.2217F;
        this.LegRight02.yRot = -1.2217F;
        this.LegRight02.zRot = 1.0472F;
        this.setLegacyPartOffsetX(this.LegRight02, -0.22F);
        this.setLegacyPartOffsetY(this.LegRight02, -0.03F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0.2F);
        // equip
        this.GlowBodyMain2.visible = false;
        // 鬢毛調整
        this.Hair01.zRot = 0F;
        this.Hair02.zRot = 0F;
        this.HairL01.zRot = 0.087F;
        this.HairL02.zRot = 0.087F;
        this.HairR01.zRot = 0.087F;
        this.HairR02.zRot = -0.052F;
        this.HairL01.xRot = -0.65F;
        this.HairL02.xRot = 0.17F;
        this.HairR01.xRot = -0.65F;
        this.HairR02.xRot = 0.17F;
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
        float headX;
        float headZ;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1 * 0.5F - 0.35F;
        addk2 = angleAdd2 * 0.5F - 0.1745F;

        // head
        this.Head.xRot = f4 * 0.014F;
        this.Head.yRot = f3 * 0.01F;
        // 胸部
        this.BoobL.xRot = angleX * 0.06F - 0.75F;
        this.BoobR.xRot = angleX * 0.06F - 0.75F;
        // body
        this.Ahoke.yRot = angleX * 0.2F + 0.7F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.35F;
        this.Skirt01.xRot = -0.14F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.21F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.087F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -angleX2 * 0.07F - 0.14F;
        this.Hair03.zRot = 0F;
        this.Hair05.xRot = angleX * 0.06F + 0.1F;
        this.Hair05.zRot = 0F;
        this.Hair06.xRot = -angleX1 * 0.08F + 0.14F;
        this.Hair06.zRot = 0F;
        this.Hair07.xRot = -angleX2 * 0.1F - 0.2F;
        this.Hair07.zRot = 0F;
        this.HairL01.xRot = angleX * 0.04F - 0.14F;
        this.HairL01.zRot = 0F;
        this.HairL02.xRot = -angleX1 * 0.06F + 0.17F;
        this.HairL02.zRot = 0F;
        this.HairR01.xRot = angleX * 0.04F - 0.14F;
        this.HairR01.zRot = 0F;
        this.HairR02.xRot = -angleX1 * 0.06F + 0.17F;
        this.HairR02.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.35F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.26F;
        this.ArmLeft02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = angleAdd1 * 0.25F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.26F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.ArmRight02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.zRot = 0.1F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.zRot = -0.1F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        if (this.EquipSL01 != null)
            this.EquipSL01.xRot = -1.57F;
        if (this.EquipSL01 != null)
            this.EquipSL01.yRot = 0F;
        if (this.EquipSL01 != null)
            this.EquipSL01.zRot = 1.57F;
        this.setLegacyPartOffsetX(this.EquipSL01, 0F);
        this.setLegacyPartOffsetY(this.EquipSL01, 0F);
        this.setLegacyPartOffsetZ(this.EquipSL01, 0F);
        if (this.EquipSR01 != null)
            this.EquipSR01.xRot = -1.57F;
        if (this.EquipSR01 != null)
            this.EquipSR01.yRot = 0F;
        if (this.EquipSR01 != null)
            this.EquipSR01.zRot = 1.57F;
        this.setLegacyPartOffsetX(this.EquipSR01, 0F);
        this.setLegacyPartOffsetY(this.EquipSR01, 0F);
        this.setLegacyPartOffsetZ(this.EquipSR01, 0F);

        // 奔跑動作
        if (ent.getIsSprinting() || f1 > 0.95F) {
            // body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.05F, 0F);

            this.Head.xRot -= 0.4F;
            this.BodyMain.xRot = 0.7F;
            this.Butt.xRot -= 0.7F;
            this.Skirt01.xRot = -0.15F;
            this.Skirt02.xRot = -0.32F;
            // hair
            this.Hair01.xRot += 0.3F;
            // arm
            this.ArmLeft01.xRot = 0.4F;
            this.ArmLeft01.yRot = -0.5F;
            this.ArmLeft01.zRot = -0.7F;
            this.ArmRight01.xRot = 0.4F;
            this.ArmRight01.yRot = 0.5F;
            this.ArmRight01.zRot = 0.7F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        // 潛行, 蹲下動作
        if (ent.getIsSneaking()) {
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.05F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            this.Butt.xRot = -0.4F;
            this.Skirt01.xRot = -0.12F;
            this.Skirt02.xRot = -0.16F;
            this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
            // hair
            this.Hair02.xRot -= 0.3F;
            this.Hair03.xRot -= 0.3F;
            // arm
            int state = ent.getStateEmotion(ID.S.State);
            boolean fs1 = EmotionHelper.checkModelState(1, state);
            boolean fs2 = EmotionHelper.checkModelState(2, state);

            if (fs1 || fs2) {
                this.ArmLeft01.xRot = angleAdd2 * 0.25F - 0.1F;
                this.ArmLeft01.yRot = -0.7F;
                this.ArmLeft01.zRot = -0.3F;
                this.ArmRight01.xRot = angleAdd1 * 0.25F - 0.1F;
                this.ArmRight01.yRot = 0.7F;
                this.ArmRight01.zRot = 0.3F;
            } else {
                this.ArmLeft01.xRot = -0.6F;
                this.ArmLeft01.zRot = 0.2618F;
                this.ArmRight01.xRot = -0.6F;
                this.ArmRight01.zRot = -0.2618F;
            }
            // leg
            addk1 -= 0.4F;
            addk2 -= 0.4F;
        } // end if sneaking

        // 騎乘動作
        if (((net.minecraft.world.entity.Entity) ent).getVehicle() instanceof BasicEntityMount) {
            if (ent.getIsSitting()) {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // Body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.65F, -0.27F);


                    this.Head.xRot = -1.2217F;
                    this.Head.yRot = 0F;
                    this.Head.zRot = 0F;
                    this.BodyMain.xRot = 1.2217F;
                    // hair
                    this.Hair02.xRot += 0.2F;
                    this.Hair03.xRot += 0.2F;
                    this.Hair05.xRot -= 0.6F;
                    this.Hair06.xRot -= 0.5F;
                    // arm
                    this.ArmLeft01.xRot = -2F;
                    this.ArmLeft01.yRot = -0.1F;
                    this.ArmLeft01.zRot = -0.1F;
                    this.ArmLeft02.xRot = -2.5F;
                    this.setLegacyPartOffsetY(this.ArmLeft02, 0.1F);
                    this.setLegacyPartOffsetZ(this.ArmLeft02, -0.3F);
                    this.ArmRight01.xRot = -2F;
                    this.ArmRight01.yRot = 0.1F;
                    this.ArmRight01.zRot = 0.1F;
                    this.ArmRight02.xRot = -2.5F;
                    this.setLegacyPartOffsetY(this.ArmRight02, 0.1F);
                    this.setLegacyPartOffsetZ(this.ArmRight02, -0.3F);
                    // leg
                    addk1 = 0F;
                    addk2 = 0F;
                    this.LegLeft02.xRot = angleX * 0.4F + 0.8F;
                    this.LegRight02.xRot = -angleX * 0.4F + 0.8F;
                    // equip
                    this.GlowBodyMain2.visible = false;
                } else {
                    // head
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.51F, 0F);

                    this.Head.yRot -= 0.4F;
                    this.Head.zRot += 0.2F;
                    // body
                    this.BodyMain.xRot = -0.25F;
                    this.Butt.xRot = -0.2F;
                    this.Skirt01.xRot = -0.13F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.13F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.05F);
                    // arm
                    this.ArmLeft01.xRot = 0.35F;
                    this.ArmLeft01.zRot = -0.2618F;
                    this.ArmRight01.xRot = -0.4F;
                    this.ArmRight01.zRot = 0.4F;
                    // leg
                    addk1 = -0.9F;
                    addk2 = -0.9F;
                    this.LegLeft01.zRot = -0.14F;
                    this.LegLeft02.xRot = 1.2217F;
                    this.LegLeft02.yRot = 1.2217F;
                    this.LegLeft02.zRot = -1.0472F;
                    this.setLegacyPartOffsetX(this.LegLeft02, 0.22F);
                    this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.2F);
                    this.LegRight01.zRot = 0.14F;
                    this.LegRight02.xRot = 1.2217F;
                    this.LegRight02.yRot = -1.2217F;
                    this.LegRight02.zRot = 1.0472F;
                    this.setLegacyPartOffsetX(this.LegRight02, -0.22F);
                    this.setLegacyPartOffsetY(this.LegRight02, -0.03F);
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.2F);
                    // equip
                    if (this.EquipSL01 != null)
                        this.EquipSL01.xRot -= 0.06F;
                    if (this.EquipSL01 != null)
                        this.EquipSL01.zRot -= 1.2F;
                    if (this.EquipSR01 != null)
                        this.EquipSR01.xRot -= 1.2F;
                }
            } else {
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.56F, 0F);

                this.BodyMain.xRot = -0.45F;
                this.Butt.xRot = -0.2F;
                this.Skirt01.xRot = -0.13F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                this.Skirt02.xRot = -0.13F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.05F);
                // arm
                this.ArmLeft01.xRot = 0.2F;
                this.ArmLeft01.zRot = -1.1F;
                this.ArmRight01.xRot = 0.2F;
                this.ArmRight01.zRot = 1.1F;
                // leg
                addk1 = -0.8F;
                addk2 = -1.2F;
                this.LegLeft01.zRot = -0.14F;
                this.LegLeft02.xRot = 1.2217F;
                this.LegLeft02.yRot = 1.2217F;
                this.LegLeft02.zRot = -1.0472F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0.22F);
                this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.2F);
                this.LegRight01.zRot = 0.14F;
                this.LegRight02.xRot = 0.9F;
                // equip
                if (this.EquipSL01 != null)
                    this.EquipSL01.xRot = -1.2F;
                if (this.EquipSL01 != null)
                    this.EquipSL01.yRot = 0.1F;
                if (this.EquipSL01 != null)
                    this.EquipSL01.zRot = 1F;
                this.setLegacyPartOffsetX(this.EquipSL01, 0.24F);
                this.setLegacyPartOffsetY(this.EquipSL01, -0.5F);
                this.setLegacyPartOffsetZ(this.EquipSL01, 1F);
                if (this.EquipSR01 != null)
                    this.EquipSR01.xRot = -1.2F;
                if (this.EquipSR01 != null)
                    this.EquipSR01.yRot = -0.1F;
                if (this.EquipSR01 != null)
                    this.EquipSR01.zRot = -1F;
                this.setLegacyPartOffsetX(this.EquipSR01, -0.24F);
                this.setLegacyPartOffsetY(this.EquipSR01, -0.5F);
                this.setLegacyPartOffsetZ(this.EquipSR01, 1F);
            }
        } else if (ent.getIsSitting() || ent.getIsRiding()) {
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // Body
                this.translateLegacyPose(0F, 0.65F, 0F);
                this.Head.xRot = -1.2217F;
                this.Head.yRot = 0F;
                this.Head.zRot = 0F;
                this.BodyMain.xRot = 1.2217F;
                // hair
                this.Hair02.xRot += 0.2F;
                this.Hair03.xRot += 0.2F;
                this.Hair05.xRot -= 0.6F;
                this.Hair06.xRot -= 0.5F;
                // arm
                this.ArmLeft01.xRot = -2F;
                this.ArmLeft01.yRot = -0.1F;
                this.ArmLeft01.zRot = -0.1F;
                this.ArmLeft02.xRot = -2.5F;
                this.setLegacyPartOffsetY(this.ArmLeft02, 0.1F);
                this.setLegacyPartOffsetZ(this.ArmLeft02, -0.3F);
                this.ArmRight01.xRot = -2F;
                this.ArmRight01.yRot = 0.1F;
                this.ArmRight01.zRot = 0.1F;
                this.ArmRight02.xRot = -2.5F;
                this.setLegacyPartOffsetY(this.ArmRight02, 0.1F);
                this.setLegacyPartOffsetZ(this.ArmRight02, -0.3F);
                // leg
                addk1 = 0F;
                addk2 = 0F;
                this.LegLeft02.xRot = angleX * 0.4F + 0.8F;
                this.LegRight02.xRot = -angleX * 0.4F + 0.8F;
                // equip
                this.GlowBodyMain2.visible = false;
            } else {
                // head
                this.translateLegacyPose(0F, 0.51F, 0F);
                this.Head.yRot -= 0.4F;
                this.Head.zRot += 0.2F;
                // body
                this.BodyMain.xRot = -0.25F;
                this.Butt.xRot = -0.2F;
                this.Skirt01.xRot = -0.13F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                this.Skirt02.xRot = -0.13F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.05F);
                // arm
                this.ArmLeft01.xRot = 0.35F;
                this.ArmLeft01.zRot = -0.2618F;
                this.ArmRight01.xRot = -0.4F;
                this.ArmRight01.zRot = 0.4F;
                // leg
                addk1 = -0.9F;
                addk2 = -0.9F;
                this.LegLeft01.zRot = -0.14F;
                this.LegLeft02.xRot = 1.2217F;
                this.LegLeft02.yRot = 1.2217F;
                this.LegLeft02.zRot = -1.0472F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0.22F);
                this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.2F);
                this.LegRight01.zRot = 0.14F;
                this.LegRight02.xRot = 1.2217F;
                this.LegRight02.yRot = -1.2217F;
                this.LegRight02.zRot = 1.0472F;
                this.setLegacyPartOffsetX(this.LegRight02, -0.22F);
                this.setLegacyPartOffsetY(this.LegRight02, -0.03F);
                this.setLegacyPartOffsetZ(this.LegRight02, 0.2F);
                // equip
                if (this.EquipSL01 != null)
                    this.EquipSL01.xRot -= 0.06F;
                if (this.EquipSL01 != null)
                    this.EquipSL01.zRot -= 1.2F;
                if (this.EquipSR01 != null)
                    this.EquipSR01.xRot -= 1.2F;
            }
        }

        if (!(((net.minecraft.world.entity.Entity) ent).getVehicle() instanceof BasicEntityMount)) {
            // 攻擊動作
            int atktime = ent.getAttackTick();
            if (atktime > 41) {
                setFaceAttack(ent);
                // swing arm
                float ft = (50 - ent.getAttackTick()) + (f2 - (int) f2);
                ft *= 0.125F;
                float fa = Mth.cos(ft * ft * (float) Math.PI);
                float fb = Mth.cos(Mth.sqrt(ft) * (float) Math.PI);
                this.ArmLeft01.xRot += -fb * 120.0F * ((float) Math.PI / 180F) - 1.5F;
                this.ArmLeft01.yRot += fa * 20.0F * ((float) Math.PI / 180F);
                this.ArmLeft01.zRot += fb * 20.0F * ((float) Math.PI / 180F) + 0.26F;
            }
            if (atktime > 36 && atktime < 45) {
                setFaceAttack(ent);
                // swing arm
                float ft = (45 - ent.getAttackTick()) + (f2 - (int) f2);
                ft *= 0.125F;
                float fa = Mth.cos(ft * ft * (float) Math.PI);
                float fb = Mth.cos(Mth.sqrt(ft) * (float) Math.PI);
                this.ArmRight01.xRot += -fb * 120.0F * ((float) Math.PI / 180F) - 1.5F;
                this.ArmRight01.yRot += -fa * 20.0F * ((float) Math.PI / 180F);
                this.ArmRight01.zRot += -fb * 20.0F * ((float) Math.PI / 180F) - 0.26F;
            }

            // swing arm
            float f6 = ent.getSwingTime(f2 - (int) f2);
            if (f6 != 0F) {
                float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
                float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
                this.ArmRight01.xRot += -f8 * 95.0F * ((float) Math.PI / 180F);
                this.ArmRight01.yRot += -f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
                this.ArmRight01.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
            }
        }

        // 鬢毛調整
        headX = this.Head.xRot * -0.5F;
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.xRot += headX;
        this.Hair01.zRot += headZ;
        this.Hair02.xRot += headX * 0.5F;
        this.Hair02.zRot += headZ * 0.5F;
        this.Hair03.xRot += headX * 0.5F;
        this.Hair03.zRot += headZ * 0.5F;
        this.Hair05.xRot += headX;
        this.Hair05.zRot += headZ;
        this.Hair06.xRot += headX;
        this.Hair06.zRot += headZ;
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
