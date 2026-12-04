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

public class ModelBBKongou extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "bb_kongou"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Butt;
    private final ModelPart Ahoke00;
    private final ModelPart ArmLeft01;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart ArmRight01;
    private final ModelPart EquipBase;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke01;
    private final ModelPart EquipHeadBase;
    private final ModelPart HairR01;
    private final ModelPart HairL01;
    private final ModelPart HairCBase;
    private final ModelPart HairCBaseB;
    private final ModelPart HairS01;
    private final ModelPart HairS02;
    private final ModelPart HairR02;
    private final ModelPart HairL02;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart Ahoke02;
    private final ModelPart Ahoke03;
    private final ModelPart Ahoke04;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight01;
    private final ModelPart SkirtB01;
    private final ModelPart LegLeft02;
    private final ModelPart Skirt02;
    private final ModelPart LegRight02;
    private final ModelPart Cloth02a1;
    private final ModelPart Cloth02b1;
    private final ModelPart Cloth02c1;
    private final ModelPart Cloth02c1_1;
    private final ModelPart Cloth02a2;
    private final ModelPart Cloth02a3;
    private final ModelPart Cloth02b2;
    private final ModelPart Cloth02b3;
    private final ModelPart Cloth02c2;
    private final ModelPart Cloth02c3;
    private final ModelPart Cloth02c4;
    private final ModelPart Cloth02c2_1;
    private final ModelPart Cloth02c3_1;
    private final ModelPart Cloth02c4_1;
    private final ModelPart ArmLeft02;
    private final ModelPart ClothA02;
    private final ModelPart ClothA03;
    private final ModelPart ClothA04;
    private final ModelPart ClothA05;
    private final ModelPart ClothB01;
    private final ModelPart ArmRight02;
    private final ModelPart ClothA02a;
    private final ModelPart ClothA03a;
    private final ModelPart ClothA04a;
    private final ModelPart ClothA05a;
    private final ModelPart EquipB01;
    private final ModelPart EquipB04;
    private final ModelPart EquipB04_1;
    private final ModelPart EquipB05;
    private final ModelPart EquipB06d;
    private final ModelPart EquipCL1Base01;
    private final ModelPart EquipCL1a1;
    private final ModelPart EquipCL1a1_1;
    private final ModelPart EquipB05_1;
    private final ModelPart EquipCL1Base01_1;
    private final ModelPart EquipCL1a1_2;
    private final ModelPart EquipCL1a1_3;
    private final ModelPart EquipB05_2;
    private final ModelPart EquipB06d_1;
    private final ModelPart EquipCL1Base01_2;
    private final ModelPart EquipCL1a1_4;
    private final ModelPart EquipCL1a1_5;
    private final ModelPart EquipB05_3;
    private final ModelPart EquipCL1Base01_3;
    private final ModelPart EquipCL1a1_6;
    private final ModelPart EquipCL1a1_7;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowHead;
    private final ModelPart GlowNeck;

    public ModelBBKongou(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.EquipB01 = this.EquipBase.getChild("EquipB01");
        this.ClothB01 = this.BoobR.getChild("ClothB01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.SkirtB01 = this.Butt.getChild("SkirtB01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Head = this.Neck.getChild("Head");
        this.ClothA02a = this.ArmRight02.getChild("ClothA02a");
        this.EquipB04_1 = this.EquipB01.getChild("EquipB04_1");
        this.EquipB04 = this.EquipB01.getChild("EquipB04");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Cloth02b1 = this.SkirtB01.getChild("Cloth02b1");
        this.Cloth02a1 = this.SkirtB01.getChild("Cloth02a1");
        this.Cloth02c1 = this.SkirtB01.getChild("Cloth02c1");
        this.Cloth02c1_1 = this.SkirtB01.getChild("Cloth02c1_1");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.ClothA02 = this.ArmLeft02.getChild("ClothA02");
        this.Hair = this.Head.getChild("Hair");
        this.EquipHeadBase = this.Head.getChild("EquipHeadBase");
        this.HairMain = this.Head.getChild("HairMain");
        this.Ahoke00 = this.Head.getChild("Ahoke00");
        this.Ahoke01 = this.Head.getChild("Ahoke01");
        this.ClothA03a = this.ClothA02a.getChild("ClothA03a");
        this.EquipB05_2 = this.EquipB04_1.getChild("EquipB05_2");
        this.EquipB06d_1 = this.EquipB04_1.getChild("EquipB06d_1");
        this.EquipB05 = this.EquipB04.getChild("EquipB05");
        this.EquipB06d = this.EquipB04.getChild("EquipB06d");
        this.Cloth02b2 = this.Cloth02b1.getChild("Cloth02b2");
        this.Cloth02a2 = this.Cloth02a1.getChild("Cloth02a2");
        this.Cloth02c2 = this.Cloth02c1.getChild("Cloth02c2");
        this.Cloth02c2_1 = this.Cloth02c1_1.getChild("Cloth02c2_1");
        this.ClothA03 = this.ClothA02.getChild("ClothA03");
        this.HairS01 = this.Hair.getChild("HairS01");
        this.HairCBase = this.Hair.getChild("HairCBase");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairCBaseB = this.Hair.getChild("HairCBaseB");
        this.HairS02 = this.Hair.getChild("HairS02");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Ahoke02 = this.Ahoke01.getChild("Ahoke02");
        this.ClothA04a = this.ClothA03a.getChild("ClothA04a");
        this.EquipCL1Base01_2 = this.EquipB05_2.getChild("EquipCL1Base01_2");
        this.EquipB05_3 = this.EquipB06d_1.getChild("EquipB05_3");
        this.EquipCL1Base01 = this.EquipB05.getChild("EquipCL1Base01");
        this.EquipB05_1 = this.EquipB06d.getChild("EquipB05_1");
        this.Cloth02b3 = this.Cloth02b2.getChild("Cloth02b3");
        this.Cloth02a3 = this.Cloth02a2.getChild("Cloth02a3");
        this.Cloth02c3 = this.Cloth02c2.getChild("Cloth02c3");
        this.Cloth02c3_1 = this.Cloth02c2_1.getChild("Cloth02c3_1");
        this.ClothA04 = this.ClothA03.getChild("ClothA04");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.Ahoke03 = this.Ahoke02.getChild("Ahoke03");
        this.ClothA05a = this.ClothA04a.getChild("ClothA05a");
        this.EquipCL1a1_4 = this.EquipCL1Base01_2.getChild("EquipCL1a1_4");
        this.EquipCL1a1_5 = this.EquipCL1Base01_2.getChild("EquipCL1a1_5");
        this.EquipCL1Base01_3 = this.EquipB05_3.getChild("EquipCL1Base01_3");
        this.EquipCL1a1_1 = this.EquipCL1Base01.getChild("EquipCL1a1_1");
        this.EquipCL1a1 = this.EquipCL1Base01.getChild("EquipCL1a1");
        this.EquipCL1Base01_1 = this.EquipB05_1.getChild("EquipCL1Base01_1");
        this.Cloth02c4 = this.Cloth02c3.getChild("Cloth02c4");
        this.Cloth02c4_1 = this.Cloth02c3_1.getChild("Cloth02c4_1");
        this.ClothA05 = this.ClothA04.getChild("ClothA05");
        this.Ahoke04 = this.Ahoke03.getChild("Ahoke04");
        this.EquipCL1a1_7 = this.EquipCL1Base01_3.getChild("EquipCL1a1_7");
        this.EquipCL1a1_6 = this.EquipCL1Base01_3.getChild("EquipCL1a1_6");
        this.EquipCL1a1_2 = this.EquipCL1Base01_1.getChild("EquipCL1a1_2");
        this.EquipCL1a1_3 = this.EquipCL1Base01_1.getChild("EquipCL1a1_3");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.1F, 0.86F, -0.12F};
        this.offsetBlock = new float[] {0.1F, 0.86F, -0.12F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition boobL = addBox(bodyMain, "BoobL", 25, 44,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 4.0F,
                3.5F, -8.2F, -3.7F, -0.8726646259971648F, 0.08726646259971647F, 0.06981317007977318F);
        addBox(boobL, "Cloth03b_1", 161, 80,
                -1.0F, 0.0F, 0.0F, 2.0F, 5.0F, 5.0F, 0.6F, -0.8F, -0.1F, 0.0F, 0.0F, -0.08726646259971647F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 24, 71,
                -3.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                -7.8F, -9.3F, -0.7F, -0.08726646259971647F, 0.0F, 0.3141592653589793F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 24, 54,
                0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 11.0F, 2.5F);
        PartDefinition clothA02a = addBox(armRight02, "ClothA02a", 128, 49,
                -3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, 2.5F, -0.1F, -2.5F);
        PartDefinition clothA03a = addBox(clothA02a, "ClothA03a", 128, 65,
                -2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 6.0F, -0.1F, -0.1F, -2.2F);
        PartDefinition clothA04a = addBox(clothA03a, "ClothA04a", 128, 81,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 6.0F, 0.0F, 0.9F, 0.8F);
        addBox(clothA04a, "ClothA05a", 128, 96, -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 6.0F, 0.0F, 1.9F, 0.8F);
        addBox(armRight01, "ClothA01_1", 128, 109, -3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, -0.5F, 5.1F, 0.0F);
        addBox(bodyMain, "Cloth03a1", 159, 55, -1.0F, 0.0F, 0.0F, 2.0F, 18.0F, 7.0F, 4.1F, -11.1F, -4.1F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 6.5F, 9.0F);
        PartDefinition equipB01 = addBox(equipBase, "EquipB01", 185, 0,
                -5.5F, 0.0F, 0.0F, 11.0F, 10.0F, 9.0F, 0.0F, -2.0F, 0.0F);
        PartDefinition equipB01b00 = addBox(equipB01, "EquipB01b00", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.1F, 9.8F);
        addBox(equipB01b00, "EquipB01b01b", 0, 0,
                -0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F,
                1.0F, -7.9F, 0.0F, -0.08726646259971647F, 0.0F, -0.12217304763960307F);
        addBox(equipB01b00, "EquipB01b02", 0, 0, -2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, -8.7F, 0.6F);
        addBox(equipB01b00, "EquipB01b01a", 0, 0,
                -0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F, 0.0F, -7.9F, 1.2F, 0.12217304763960307F, 0.0F, 0.0F);
        addBox(equipB01b00, "EquipB01b05", 0, 0, -0.6F, 0.0F, -0.5F, 1.0F, 18.0F, 1.0F, 0.0F, -33.4F, 0.3F);
        addBox(equipB01b00, "EquipB01b06", 0, 0, -5.5F, 0.0F, 0.0F, 11.0F, 1.0F, 1.0F, 0.0F, -29.0F, -0.1F);
        addBox(equipB01b00, "EquipB01b04", 0, 0, -1.5F, 0.0F, -1.5F, 3.0F, 1.0F, 3.0F, 0.0F, -15.5F, 0.5F);
        addBox(equipB01b00, "EquipB01b01c", 0, 0,
                -0.5F, 0.0F, -0.5F, 1.0F, 8.0F, 1.0F,
                -1.0F, -7.9F, 0.0F, -0.08726646259971647F, 0.0F, 0.12217304763960307F);
        addBox(equipB01b00, "EquipB01b03", 0, 0, -1.0F, 0.0F, -1.0F, 2.0F, 6.0F, 2.0F, 0.0F, -14.5F, 0.5F);
        PartDefinition equipB01a = addBox(equipB01, "EquipB01a", 0, 0,
                -3.5F, 0.0F, -3.5F, 7.0F, 4.0F, 7.0F, 0.0F, -3.9F, 4.8F);
        addBox(equipB01a, "EquipB01c", 0, 20, -2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, -4.9F, 0.5F);
        PartDefinition equipB02 = addMirroredBox(equipB01, "EquipB02", 226, 0,
                -4.5F, 0.0F, 0.0F, 9.0F, 8.0F, 5.0F, 0.0F, 0.0F, 8.9F);
        addBox(equipB02, "EquipB02a", 0, 30, -2.0F, 0.0F, -1.0F, 4.0F, 5.0F, 4.0F, 0.0F, -4.9F, 4.6F);
        addMirroredBox(equipB02, "EquipB03", 185, 20, -3.0F, 0.0F, 0.0F, 6.0F, 4.0F, 6.0F, 0.0F, 0.0F, 4.9F);
        PartDefinition equipB04_1 = addBox(equipB01, "EquipB04_1", 0, 0,
                -5.0F, 0.0F, 0.0F, 5.0F, 4.0F, 12.0F, -5.0F, -2.0F, -0.5F);
        addBox(equipB04_1, "EquipB06b_1", 0, 0, -3.0F, 0.0F, 0.0F, 3.0F, 6.0F, 11.0F, -11.4F, 4.0F, 0.5F);
        PartDefinition equipB05_2 = addBox(equipB04_1, "EquipB05_2", 0, 0,
                -4.5F, 0.0F, -4.5F, 9.0F, 8.0F, 9.0F, -9.4F, -3.8F, 6.0F);
        PartDefinition equipCL1Base01_2 = addBox(equipB05_2, "EquipCL1Base01_2", 0, 0,
                -4.5F, -4.0F, -1.5F, 9.0F, 4.0F, 8.0F, 0.0F, 0.1F, 0.0F, 0.0F, 1.5707963267948966F, 0.0F);
        PartDefinition equipCL1a1_4 = addBox(equipCL1Base01_2, "EquipCL1a1_4", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, 2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_4, "EquipCL1a2_4", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(equipCL1Base01_2, "EquipCL1Base02_2", 0, 0,
                -4.5F, -4.0F, -2.0F, 9.0F, 4.0F, 4.0F, 0.0F, 0.3F, -2.8F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition equipCL1a1_5 = addBox(equipCL1Base01_2, "EquipCL1a1_5", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, -2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_5, "EquipCL1a2_5", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(equipB04_1, "EquipB06e_1", 0, 0, 0.0F, 0.0F, 0.0F, 4.0F, 9.0F, 11.0F, -25.1F, 4.0F, 0.5F);
        PartDefinition equipB06d_1 = addBox(equipB04_1, "EquipB06d_1", 0, 0,
                -4.0F, 0.0F, 0.0F, 4.0F, 9.0F, 11.0F, -17.2F, 4.0F, 0.5F);
        PartDefinition equipB05_3 = addBox(equipB06d_1, "EquipB05_3", 0, 0,
                -4.5F, 0.0F, -4.5F, 9.0F, 2.0F, 9.0F, -4.8F, -1.9F, 5.0F);
        PartDefinition equipCL1Base01_3 = addBox(equipB05_3, "EquipCL1Base01_3", 0, 0,
                -4.5F, -4.0F, -1.5F, 9.0F, 4.0F, 8.0F, 0.0F, 0.1F, 0.0F);
        addBox(equipCL1Base01_3, "EquipCL1Base02_3", 0, 0,
                -4.5F, -4.0F, -2.0F, 9.0F, 4.0F, 4.0F, 0.0F, 0.3F, -2.8F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition equipCL1a1_7 = addBox(equipCL1Base01_3, "EquipCL1a1_7", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, -2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_7, "EquipCL1a2_7", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        PartDefinition equipCL1a1_6 = addBox(equipCL1Base01_3, "EquipCL1a1_6", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, 2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_6, "EquipCL1a2_6", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        PartDefinition equipB07a1_1 = addMirroredBox(equipB06d_1, "EquipB07a1_1", 153, 49,
                -12.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F,
                1.2F, 8.7F, 12.0F, -0.20943951023931953F, 0.08726646259971647F, -0.12217304763960307F);
        addBox(equipB07a1_1, "EquipB07a2_1", 0, 0,
                -5.0F, -2.0F, -1.0F, 5.0F, 4.0F, 1.0F, -12.0F, 0.0F, 0.5F, 0.0F, -1.0733774899765127F, 0.0F);
        PartDefinition equipB07d1_1 = addMirroredBox(equipB06d_1, "EquipB07d1_1", 153, 49,
                -12.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F, 1.0F, -1.6F, 12.4F, 0.0F, 0.08726646259971647F, 0.0F);
        addBox(equipB07d1_1, "EquipB07d3_1", 51, 0,
                -2.0F, -7.0F, -0.5F, 2.0F, 7.0F, 1.0F, 0.0F, -1.7F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F);
        addBox(equipB07d1_1, "EquipB07d2_1", 0, 0,
                -6.0F, -2.0F, -1.0F, 6.0F, 4.0F, 1.0F, -12.0F, 0.0F, 0.5F, 0.0F, -1.0471975511965976F, 0.0F);
        PartDefinition equipB07c1_1 = addMirroredBox(equipB06d_1, "EquipB07c1_1", 153, 49,
                -12.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F, 1.0F, 2.4F, 12.4F, 0.0F, 0.08726646259971647F, 0.0F);
        addBox(equipB07c1_1, "EquipB07c2_1", 0, 0,
                -7.0F, -2.0F, -1.0F, 7.0F, 4.0F, 1.0F, -12.0F, 0.0F, 0.5F, 0.0F, -1.0471975511965976F, 0.0F);
        PartDefinition equipB07b1_1 = addMirroredBox(equipB06d_1, "EquipB07b1_1", 153, 49,
                -12.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F,
                1.0F, 5.6F, 12.4F, 0.0F, 0.08726646259971647F, -0.05235987755982988F);
        addBox(equipB07b1_1, "EquipB07b2_1", 0, 0,
                -6.0F, -2.0F, -1.0F, 6.0F, 4.0F, 1.0F, -12.0F, 0.0F, 0.5F, 0.0F, -1.0471975511965976F, 0.0F);
        addBox(equipB04_1, "EquipB06a_1", 0, 0, -9.0F, 0.0F, 0.0F, 9.0F, 4.0F, 11.0F, -2.5F, 3.9F, 0.5F);
        addBox(equipB04_1, "EquipB06f_1", 0, 0, 0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 11.0F, -27.0F, 4.0F, 0.5F);
        addBox(equipB04_1, "EquipB06c_1", 0, 0, -3.0F, 0.0F, 0.0F, 3.0F, 8.0F, 11.0F, -14.3F, 4.0F, 0.5F);
        PartDefinition equipB04 = addBox(equipB01, "EquipB04", 0, 0,
                0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 12.0F, 5.0F, -2.0F, -0.5F);
        PartDefinition equipB05 = addBox(equipB04, "EquipB05", 0, 0,
                -4.5F, 0.0F, -4.5F, 9.0F, 8.0F, 9.0F, 9.4F, -3.8F, 6.0F);
        PartDefinition equipCL1Base01 = addBox(equipB05, "EquipCL1Base01", 0, 0,
                -4.5F, -4.0F, -1.5F, 9.0F, 4.0F, 8.0F, 0.0F, 0.1F, 0.0F, 0.0F, -1.5707963267948966F, 0.0F);
        addMirroredBox(equipCL1Base01, "EquipCL1Base02", 0, 0,
                -4.5F, -4.0F, -2.0F, 9.0F, 4.0F, 4.0F, 0.0F, 0.3F, -2.8F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition equipCL1a1_1 = addBox(equipCL1Base01, "EquipCL1a1_1", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, -2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_1, "EquipCL1a2_1", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        PartDefinition equipCL1a1 = addBox(equipCL1Base01, "EquipCL1a1", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, 2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1, "EquipCL1a2", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(equipB04, "EquipB06e", 0, 0, 0.0F, 0.0F, 0.0F, 4.0F, 9.0F, 11.0F, 21.1F, 4.0F, 0.5F);
        PartDefinition equipB06d = addBox(equipB04, "EquipB06d", 0, 0,
                0.0F, 0.0F, 0.0F, 4.0F, 9.0F, 11.0F, 17.2F, 4.0F, 0.5F);
        PartDefinition equipB05_1 = addBox(equipB06d, "EquipB05_1", 0, 0,
                -4.5F, 0.0F, -4.5F, 9.0F, 2.0F, 9.0F, 4.8F, -1.9F, 5.0F);
        PartDefinition equipCL1Base01_1 = addBox(equipB05_1, "EquipCL1Base01_1", 0, 0,
                -4.5F, -4.0F, -1.5F, 9.0F, 4.0F, 8.0F, 0.0F, 0.1F, 0.0F);
        PartDefinition equipCL1a1_2 = addBox(equipCL1Base01_1, "EquipCL1a1_2", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, 2.0F, -2.3F, -2.5F, -0.20943951023931953F, 0.0F, 0.0F);
        addBox(equipCL1a1_2, "EquipCL1a2_2", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(equipCL1Base01_1, "EquipCL1Base02_1", 0, 0,
                -4.5F, -4.0F, -2.0F, 9.0F, 4.0F, 4.0F, 0.0F, 0.3F, -2.8F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition equipCL1a1_3 = addBox(equipCL1Base01_1, "EquipCL1a1_3", 19, 29,
                -1.5F, -1.5F, -5.0F, 3.0F, 3.0F, 5.0F, -2.0F, -2.3F, -2.5F, -0.16984426090695579F, 0.0F, 0.0F);
        addBox(equipCL1a1_3, "EquipCL1a2_3", 151, 67,
                -1.0F, 0.0F, -1.0F, 2.0F, 11.0F, 2.0F, 0.0F, 0.0F, -5.0F, -1.5707963267948966F, 0.0F, 0.0F);
        PartDefinition equipB07c1 = addBox(equipB06d, "EquipB07c1", 153, 49,
                0.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F, -1.0F, 2.4F, 12.4F, 0.0F, -0.08726646259971647F, 0.0F);
        addBox(equipB07c1, "EquipB07c2", 0, 0,
                0.0F, -2.0F, -1.0F, 7.0F, 4.0F, 1.0F, 12.0F, 0.0F, 0.5F, 0.0F, 1.0471975511965976F, 0.0F);
        PartDefinition equipB07d1 = addBox(equipB06d, "EquipB07d1", 153, 49,
                0.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F, -1.0F, -1.6F, 12.4F, 0.0F, -0.08726646259971647F, 0.0F);
        addBox(equipB07d1, "EquipB07d3", 51, 0,
                0.0F, -7.0F, -0.5F, 2.0F, 7.0F, 1.0F, 0.0F, -1.7F, 0.0F, 0.0F, 0.0F, -0.08726646259971647F);
        addBox(equipB07d1, "EquipB07d2", 0, 0,
                0.0F, -2.0F, -1.0F, 6.0F, 4.0F, 1.0F, 12.0F, 0.0F, 0.5F, 0.0F, 1.0471975511965976F, 0.0F);
        PartDefinition equipB07b1 = addBox(equipB06d, "EquipB07b1", 153, 49,
                0.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F,
                -1.0F, 5.6F, 12.4F, 0.0F, -0.08726646259971647F, 0.05235987755982988F);
        addBox(equipB07b1, "EquipB07b2", 0, 0,
                0.0F, -2.0F, -1.0F, 6.0F, 4.0F, 1.0F, 12.0F, 0.0F, 0.5F, 0.0F, 1.0471975511965976F, 0.0F);
        PartDefinition equipB07a1 = addBox(equipB06d, "EquipB07a1", 153, 49,
                0.0F, -2.0F, -0.5F, 12.0F, 4.0F, 1.0F,
                -1.2F, 8.7F, 12.0F, -0.20943951023931953F, -0.08726646259971647F, 0.12217304763960307F);
        addBox(equipB07a1, "EquipB07a2", 0, 0,
                0.0F, -2.0F, -1.0F, 5.0F, 4.0F, 1.0F, 12.0F, 0.0F, 0.5F, 0.0F, 1.0733774899765127F, 0.0F);
        addBox(equipB04, "EquipB06a", 0, 0, 0.0F, 0.0F, 0.0F, 9.0F, 4.0F, 11.0F, 2.5F, 3.9F, 0.5F);
        addBox(equipB04, "EquipB06b", 0, 0, 0.0F, 0.0F, 0.0F, 3.0F, 6.0F, 11.0F, 11.4F, 4.0F, 0.5F);
        addBox(equipB04, "EquipB06c", 0, 0, 0.0F, 0.0F, 0.0F, 3.0F, 8.0F, 11.0F, 14.3F, 4.0F, 0.5F);
        addBox(equipB04, "EquipB06f", 0, 0, 0.0F, 0.0F, 0.0F, 2.0F, 8.0F, 11.0F, 25.0F, 4.0F, 0.5F);
        PartDefinition equipB00a = addBox(equipBase, "EquipB00a", 0, 0,
                0.0F, 0.0F, 0.0F, 6.0F, 4.0F, 2.0F, 2.2F, -5.5F, -1.0F, 0.0F, 0.2617993877991494F, 0.0F);
        PartDefinition equipB00b = addBox(equipB00a, "EquipB00b", 0, 0,
                0.0F, 0.0F, -2.0F, 8.0F, 4.0F, 2.0F, 6.0F, -0.1F, 2.0F, 0.0F, 1.3089969389957472F, 0.0F);
        PartDefinition equipB00c = addBox(equipB00b, "EquipB00c", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 5.7F, 2.0F, -0.3F, 0.0F, 0.0F, 0.6108652381980153F);
        addBox(equipB00c, "EquipB00d", 0, 0, -0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F, 0.0F, 0.0F, 1.1F);
        PartDefinition equipB00a_1 = addBox(equipBase, "EquipB00a_1", 0, 0,
                -6.0F, 0.0F, 0.0F, 6.0F, 4.0F, 2.0F, -2.2F, -5.5F, -1.0F, 0.0F, -0.2617993877991494F, 0.0F);
        PartDefinition equipB00b_1 = addBox(equipB00a_1, "EquipB00b_1", 0, 0,
                -8.0F, 0.0F, -2.0F, 8.0F, 4.0F, 2.0F, -6.0F, -0.1F, 2.0F, 0.0F, -1.3089969389957472F, 0.0F);
        PartDefinition equipB00c_1 = addBox(equipB00b_1, "EquipB00c_1", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -5.7F, 2.0F, -0.3F, 0.0F, 0.0F, -0.6108652381980153F);
        addBox(equipB00c_1, "EquipB00d_1", 0, 0, -0.5F, -4.0F, -0.5F, 1.0F, 8.0F, 1.0F, 0.0F, 0.0F, 1.1F);
        addMirroredBox(bodyMain, "Cloth03a2", 159, 55, -1.0F, 0.0F, 0.0F, 2.0F, 18.0F, 7.0F, -4.1F, -11.1F, -4.1F);
        PartDefinition boobR = addBox(bodyMain, "BoobR", 0, 39,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 4.0F,
                -3.5F, -8.2F, -3.8F, -0.8726646259971648F, -0.08726646259971647F, -0.06981317007977318F);
        addBox(boobR, "ClothB01", 25, 37,
                -4.5F, 0.0F, 0.0F, 9.0F, 7.0F, 0.0F,
                2.9F, 4.6F, 1.6F, 0.9599310885968813F, -0.006806784082777885F, 0.09477137838329208F);
        addMirroredBox(boobR, "Cloth03b", 161, 80,
                -1.0F, 0.0F, 0.0F, 2.0F, 5.0F, 5.0F, -0.6F, -0.8F, -0.1F, 0.0F, 0.0F, 0.08726646259971647F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 88,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(butt, "LegRight01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.19198621771937624F, 0.0F, -0.08726646259971647F);
        addMirroredBox(legRight01, "LegRight02", 0, 47, 0.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, -3.0F, 14.0F, -3.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.296705972839036F, 0.0F, 0.08726646259971647F);
        addBox(legLeft01, "LegLeft02", 0, 47, -6.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 3.0F, 14.0F, -3.0F);
        PartDefinition skirtB01 = addBox(butt, "SkirtB01", 128, 36,
                -8.0F, 0.0F, -4.5F, 16.0F, 2.0F, 9.0F, 0.0F, 0.5F, -1.9F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition cloth02b1 = addBox(skirtB01, "Cloth02b1", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F,
                -4.0F, 1.8F, -4.9F, -0.5585053606381855F, 0.0F, 0.06981317007977318F);
        PartDefinition cloth02b2 = addBox(cloth02b1, "Cloth02b2", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F,
                0.0F, 4.9F, 0.0F, 0.17453292519943295F, 0.0F, -0.05235987755982988F);
        addBox(cloth02b2, "Cloth02b3", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F, 0.0F, 5.9F, 0.0F, 0.0F, 0.0F, -0.05235987755982988F);
        PartDefinition cloth01a = addBox(skirtB01, "Cloth01a", 81, 0,
                -1.0F, -2.5F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, 2.3F, -5.0F, -0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(cloth01a, "Cloth01c2", 73, 5,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F,
                2.0F, -0.4F, -0.7F, -0.2617993877991494F, -0.13962634015954636F, -0.17453292519943295F);
        addBox(cloth01a, "Cloth01b2", 65, 0,
                0.0F, -3.0F, -1.0F, 6.0F, 3.0F, 2.0F,
                0.0F, 0.5F, 0.3F, 0.08726646259971647F, 0.17453292519943295F, 0.3490658503988659F);
        addBox(cloth01a, "Cloth01c", 73, 5,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F,
                -2.0F, -0.4F, -0.7F, -0.2617993877991494F, 0.13962634015954636F, 0.17453292519943295F);
        addBox(cloth01a, "Cloth01b", 65, 0,
                -6.0F, -3.0F, -1.0F, 6.0F, 3.0F, 2.0F,
                0.0F, 0.5F, 0.3F, 0.08726646259971647F, -0.17453292519943295F, -0.3490658503988659F);
        PartDefinition cloth02a1 = addBox(skirtB01, "Cloth02a1", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F,
                4.0F, 1.8F, -4.9F, -0.5585053606381855F, 0.0F, -0.06981317007977318F);
        PartDefinition cloth02a2 = addBox(cloth02a1, "Cloth02a2", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F,
                0.0F, 4.9F, 0.0F, 0.17453292519943295F, 0.0F, 0.05235987755982988F);
        addBox(cloth02a2, "Cloth02a3", 59, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F, 0.0F, 5.9F, 0.0F, 0.0F, 0.0F, 0.05235987755982988F);
        PartDefinition cloth02c1 = addBox(skirtB01, "Cloth02c1", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 0.0F,
                2.6F, 1.9F, 4.4F, 0.6283185307179586F, 0.0F, -0.08726646259971647F);
        PartDefinition cloth02c2 = addBox(cloth02c1, "Cloth02c2", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 7.0F, 0.0F, 0.0F, 4.0F, 0.0F, -0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition cloth02c3 = addBox(cloth02c2, "Cloth02c3", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 0.0F,
                0.0F, 6.9F, 0.0F, -0.13962634015954636F, 0.0F, 0.03490658503988659F);
        addBox(cloth02c3, "Cloth02c4", 58, 7, -3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 0.0F, 0.0F, 7.9F, 0.0F);
        PartDefinition cloth02c1_1 = addBox(skirtB01, "Cloth02c1_1", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 0.0F,
                -2.6F, 1.9F, 4.4F, 0.6283185307179586F, 0.0F, 0.08726646259971647F);
        PartDefinition cloth02c2_1 = addBox(cloth02c1_1, "Cloth02c2_1", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 7.0F, 0.0F, 0.0F, 4.0F, 0.0F, -0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition cloth02c3_1 = addBox(cloth02c2_1, "Cloth02c3_1", 58, 7,
                -3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 0.0F,
                0.0F, 6.9F, 0.0F, -0.13962634015954636F, 0.0F, -0.03490658503988659F);
        addBox(cloth02c3_1, "Cloth02c4_1", 58, 7, -3.5F, 0.0F, 0.0F, 7.0F, 8.0F, 0.0F, 0.0F, 7.9F, 0.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 128, 0,
                -8.5F, 0.0F, -8.5F, 17.0F, 5.0F, 11.0F, 0.0F, 3.5F, 1.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 128, 17,
                -9.5F, 0.0F, -6.5F, 19.0F, 5.0F, 13.0F, 0.0F, 3.5F, -2.7F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition armLeft01 = addBox(bodyMain, "ArmLeft01", 24, 71,
                -2.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.17453292519943295F, 0.0F, -0.3141592653589793F);
        PartDefinition armLeft02 = addBox(armLeft01, "ArmLeft02", 24, 54,
                -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 11.0F, 2.5F);
        PartDefinition clothA02 = addBox(armLeft02, "ClothA02", 128, 49,
                -3.0F, 0.0F, -3.0F, 6.0F, 9.0F, 6.0F, -2.5F, -0.1F, -2.5F);
        PartDefinition clothA03 = addBox(clothA02, "ClothA03", 128, 65,
                -2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 6.0F, 0.1F, -0.1F, -2.2F);
        PartDefinition clothA04 = addBox(clothA03, "ClothA04", 128, 81,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 6.0F, 0.0F, 0.9F, 0.8F);
        addBox(clothA04, "ClothA05", 128, 96, -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 6.0F, 0.0F, 1.9F, 0.8F);
        addBox(armLeft01, "ClothA01", 128, 109, -3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, 0.5F, 5.1F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 24, 63,
                -2.5F, -3.0F, -2.9F, 5.0F, 3.0F, 5.0F, 0.0F, -9.6F, 0.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.0F, -0.7F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.4F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.1F);
        addBox(hair, "HairU01", 52, 56, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.0F, -7.0F);
        addBox(hair, "HairS01", 110, 22,
                -1.5F, -3.0F, -3.0F, 3.0F, 6.0F, 6.0F, -8.8F, 3.1F, 3.3F, 0.0F, 0.05235987755982988F, 0.0F);
        PartDefinition hairCBase = addBox(hair, "HairCBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 6.0F, 1.0F, -1.6F, 0.0F, 0.0F, -0.3141592653589793F);
        PartDefinition hairC01 = addBox(hairCBase, "HairC01", 40, 0,
                0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 0.0F,
                0.0F, -6.0F, -7.0F, 1.3962634015954636F, -0.13962634015954636F, 0.0F);
        PartDefinition hairC02 = addBox(hairC01, "HairC02", 40, 0,
                0.0F, 0.0F, 0.0F, 2.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3439035240356336F, 0.0F, 0.0F);
        PartDefinition hairC03 = addBox(hairC02, "HairC03", 40, 0,
                0.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, 0.0F, 10.0F, 0.0F, 0.5009094953223726F, 0.0F, -0.8726646259971648F);
        PartDefinition hairC04 = addBox(hairC03, "HairC04", 40, 0,
                0.0F, 0.0F, 0.0F, 2.0F, 11.0F, 0.0F, 0.0F, 7.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        addBox(hairC04, "HairC05", 40, 0,
                0.0F, 0.0F, 0.0F, 2.0F, 5.0F, 0.0F, 0.0F, 11.0F, 0.0F, 1.7453292519943295F, 0.0F, 0.0F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 90, 103,
                -0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 3.0F,
                6.5F, 1.5F, -4.5F, -0.19198621771937624F, -0.17453292519943295F, -0.08726646259971647F);
        addBox(hairL01, "HairL02", 90, 103,
                -0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 3.0F,
                0.0F, 8.0F, 0.0F, 0.17453292519943295F, 0.0F, 0.08726646259971647F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 90, 103,
                -0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 3.0F,
                -6.5F, 1.5F, -4.5F, -0.19198621771937624F, 0.17453292519943295F, 0.08726646259971647F);
        addMirroredBox(hairR01, "HairR02", 90, 103,
                -0.5F, 0.0F, 0.0F, 1.0F, 8.0F, 3.0F,
                0.2F, 8.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.05235987755982988F);
        PartDefinition hairCBaseB = addBox(hair, "HairCBaseB", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -6.0F, 1.0F, -1.6F, 0.0F, 0.0F, 0.3141592653589793F);
        PartDefinition hairC01b = addBox(hairCBaseB, "HairC01b", 40, 0,
                -2.0F, 0.0F, 0.0F, 2.0F, 4.0F, 0.0F,
                0.0F, -6.0F, -7.0F, 1.3962634015954636F, 0.13962634015954636F, 0.0F);
        PartDefinition hairC02b = addBox(hairC01b, "HairC02b", 40, 0,
                -2.0F, 0.0F, 0.0F, 2.0F, 10.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.3439035240356336F, 0.0F, 0.0F);
        PartDefinition hairC03b = addBox(hairC02b, "HairC03b", 40, 0,
                -2.0F, 0.0F, 0.0F, 2.0F, 7.0F, 0.0F, 0.0F, 10.0F, 0.0F, 0.5009094953223726F, 0.0F, 0.8726646259971648F);
        PartDefinition hairC04b = addBox(hairC03b, "HairC04b", 40, 0,
                -2.0F, 0.0F, 0.0F, 2.0F, 11.0F, 0.0F, 0.0F, 7.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        addBox(hairC04b, "HairC05b", 40, 0,
                -2.0F, 0.0F, 0.0F, 2.0F, 5.0F, 0.0F, 0.0F, 11.0F, 0.0F, 1.7453292519943295F, 0.0F, 0.0F);
        addBox(hair, "HairS02", 110, 22,
                -1.5F, -3.0F, -3.0F, 3.0F, 6.0F, 6.0F, 8.8F, 3.1F, 3.3F, 0.0F, -0.05235987755982988F, 0.0F);
        PartDefinition equipHeadBase = addBox(head, "EquipHeadBase", 33, 16,
                -8.0F, 0.0F, 0.0F, 16.0F, 2.0F, 15.0F, 0.0F, -11.8F, -7.6F);
        PartDefinition equipHead01a = addBox(equipHeadBase, "EquipHead01a", 36, 108,
                -8.0F, 0.0F, 0.0F, 8.0F, 1.0F, 2.0F, -7.5F, 0.2F, 7.0F, 0.0F, 0.0F, 0.08726646259971647F);
        addBox(equipHead01a, "EquipHead03a", 40, 105, -7.0F, 0.0F, 0.0F, 7.0F, 2.0F, 1.0F, 0.2F, 0.9F, 0.5F);
        addBox(equipHead01a, "EquipHead02a", 44, 82, -7.0F, 0.0F, 1.0F, 7.0F, 2.0F, 0.0F, -0.4F, -1.9F, 0.0F);
        PartDefinition equipHead01 = addBox(equipHeadBase, "EquipHead01", 36, 108,
                0.0F, 0.0F, 0.0F, 8.0F, 1.0F, 2.0F, 7.5F, 0.2F, 7.0F, 0.0F, 0.0F, -0.08726646259971647F);
        addBox(equipHead01, "EquipHead03", 40, 105, 0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 1.0F, 0.2F, 0.9F, 0.5F);
        addBox(equipHead01, "EquipHead02", 44, 82, 0.0F, 0.0F, 1.0F, 7.0F, 2.0F, 0.0F, 0.4F, -1.9F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 80, 0,
                -7.5F, 0.0F, 0.0F, 15.0F, 13.0F, 9.0F, 0.0F, 9.0F, 1.0F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(hair01, "Hair02", 52, 35,
                -8.0F, 0.0F, -5.0F, 16.0F, 13.0F, 8.0F, 0.0F, 10.5F, 5.7F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(head, "Ahoke00", 100, 28,
                0.0F, -9.0F, 0.0F, 0.0F, 12.0F, 12.0F, -0.6F, -13.0F, -4.0F, 0.6632F, 0.5236F, 0.0F);
        PartDefinition ahoke01 = addBox(head, "Ahoke01", 44, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F,
                0.0F, -15.0F, -5.0F, 2.705260340591211F, -2.8797932657906435F, 0.0F);
        PartDefinition ahoke02 = addBox(ahoke01, "Ahoke02", 44, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 7.0F, 0.0F, 0.0F, 5.0F, 0.0F, 1.2217304763960306F, 0.0F, 0.0F);
        PartDefinition ahoke03 = addBox(ahoke02, "Ahoke03", 44, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 6.0F, 0.0F, 0.0F, 7.0F, 0.0F, 1.48352986419518F, 0.0F, 0.0F);
        addBox(ahoke03, "Ahoke04", 44, 0,
                -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, 0.0F, 6.0F, 0.0F, 0.9599310885968813F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -9.6F, 0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.0F, -0.7F);
        addDefaultFaceParts(glowHead);

        return LayerDefinition.create(meshdefinition, 256, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        // set scale per scaleLevel
        switch (ent.getScaleLevel()) {
            case 3:
                this.scale = 1.8F;
                this.offsetY = -0.69F;
                break;
            case 2:
                this.scale = 1.35F;
                this.offsetY = -0.41F;
                break;
            case 1:
                this.scale = 0.9F;
                this.offsetY = 0.14F;
                break;
            default:
                this.scale = 0.45F;
                this.offsetY = 1.79F;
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

        flag = !EmotionHelper.checkModelState(1, state); // head equip
        this.EquipHeadBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(2, state); // hair
        this.HairS01.visible = !flag;
        this.HairS02.visible = !flag;
        this.HairCBase.visible = !flag;
        this.HairCBaseB.visible = !flag;

        flag = EmotionHelper.checkModelState(3, state); // ahoke
        this.Ahoke00.visible = flag; // Ahoke00 visible when state ON (original: isHidden = !flag)
        this.Ahoke01.visible = !flag;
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

        switch (ent.getScaleLevel()) {
            case 3:
                // [PORT] 1.10.2 -> 1.20.1: preserve legacy dead-pose grounding offset.
                this.translateLegacyPose(0F, 1.42F, 0F);

                break;
            case 2:
                this.translateLegacyPose(0F, 1.29F, 0F);

                break;
            case 1:
                this.translateLegacyPose(0F, 1.05F, 0F);

                break;
            default:
                this.translateLegacyPose(0F, 0.7F, 0F);

                break;
        }

        this.setFaceHungry(ent);

        // body
        this.Head.xRot = 0F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        this.BodyMain.xRot = 1.4F;
        this.Butt.xRot = 0.21F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        // boob
        this.BoobL.xRot = -0.8F;
        this.BoobR.xRot = -0.8F;
        this.ClothB01.xRot = 0.96F;
        // cloth
        this.Skirt01.xRot = -0.087F;
        this.Skirt02.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
        this.SkirtB01.xRot = 0.087F;
        this.ClothA03.yRot = 0F;
        this.ClothA03a.yRot = 0F;
        this.Cloth02a1.xRot = -0.5585F;
        this.Cloth02b1.xRot = -0.5585F;
        this.Cloth02c1.xRot = 0.6283F;
        this.Cloth02c1_1.xRot = 0.6283F;
        this.Cloth02c2.xRot = -0.7854F;
        this.Cloth02c2_1.xRot = -0.7854F;
        this.Cloth02c3.xRot = -0.1396F;
        this.Cloth02c3_1.xRot = -0.1396F;
        this.Cloth02c4.xRot = 0F;
        this.Cloth02c4_1.xRot = 0F;
        this.Cloth02a2.xRot = 0.1745F;
        this.Cloth02b2.xRot = 0.1745F;
        this.Cloth02a3.xRot = 0F;
        this.Cloth02b3.xRot = 0F;
        this.setLegacyPartOffsetY(this.ClothA03, 0F);
        this.setLegacyPartOffsetY(this.ClothA04, 0F);
        this.setLegacyPartOffsetY(this.ClothA05, 0F);
        this.setLegacyPartOffsetZ(this.ClothA03, 0F);
        this.setLegacyPartOffsetZ(this.ClothA04, 0F);
        this.setLegacyPartOffsetZ(this.ClothA05, 0F);
        this.setLegacyPartOffsetY(this.ClothA03a, 0F);
        this.setLegacyPartOffsetY(this.ClothA04a, 0F);
        this.setLegacyPartOffsetY(this.ClothA05a, 0F);
        this.setLegacyPartOffsetZ(this.ClothA03a, 0F);
        this.setLegacyPartOffsetZ(this.ClothA04a, 0F);
        this.setLegacyPartOffsetZ(this.ClothA05a, 0F);
        // hair
        this.Ahoke00.xRot = 0.6632F;
        this.Ahoke00.yRot = 0.523F;
        this.Ahoke00.zRot = 0F;
        this.Ahoke01.xRot = 2.7F;
        this.Ahoke02.xRot = 1.22F;
        this.Ahoke03.xRot = 1.48F;
        this.Ahoke04.xRot = 0.96F;
        this.Hair01.xRot = 0.1F;
        this.Hair01.yRot = 0F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -0.3F;
        this.Hair02.yRot = 0F;
        this.Hair02.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = -2.8F;
        this.ArmLeft01.yRot = 0.1F;
        this.ArmLeft01.zRot = 0.84F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 1.0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = 0F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = 0.2F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.xRot = -0.12F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = -0.05F;
        this.setLegacyPartOffsetY(this.LegLeft01, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft01, 0F);
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.xRot = -0.12F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = 0.26F;
        this.setLegacyPartOffsetY(this.LegRight01, 0F);
        this.setLegacyPartOffsetZ(this.LegRight01, 0F);
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = -0.4F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        this.EquipBase.visible = false;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleX1 = Mth.cos(f2 * 0.1F + 0.35F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.1F + 0.70F + f * 0.5F);
        float angleX3 = Mth.cos(f2 * 0.1F + 1.05F + f * 0.5F);
        float angleX4 = Mth.cos(f2 * 0.1F + 1.40F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;
        float headX = 0F;
        float headZ;
        float addHL1 = 0F;
        float addHR1 = 0F;
        float addHL2 = 0F;
        float addHR2 = 0F;
        float t2 = ent.getTickExisted() & 511;
        boolean spcStand = ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.3F - 0.28F; // LegLeft01
        addk2 = angleAdd2 * 0.3F - 0.21F; // LegRight01

        // head
        this.Head.xRot = f4 * 0.014F;
        this.Head.yRot = f3 * 0.01F;
        this.Ahoke00.xRot = angleX2 * 0.05F + 0.66F;
        this.Ahoke00.yRot = -angleX * 0.15F + 0.53F;
        this.Ahoke01.xRot = -angleX1 * 0.09F + 2.7F;
        this.Ahoke02.xRot = angleX2 * 0.15F + 1.22F;
        this.Ahoke03.xRot = -angleX3 * 0.10F + 1.48F;
        this.Ahoke04.xRot = -angleX4 * 0.10F + 0.96F;
        // boob
        this.BoobL.xRot = angleX * 0.06F - 0.8F;
        this.BoobR.xRot = angleX * 0.06F - 0.8F;
        this.ClothB01.xRot = 0.96F - angleX * 0.08F;
        // body
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.35F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        this.Skirt01.xRot = -0.087F;
        this.Skirt02.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.26F + headX;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.17F + headX;
        this.Hair02.zRot = 0F;
        // cloth
        this.ClothA03.yRot = 0F;
        this.ClothA03a.yRot = 0F;
        this.SkirtB01.xRot = 0.087F;
        this.Cloth02a1.xRot = -0.5585F;
        this.Cloth02b1.xRot = -0.5585F;
        this.Cloth02c1.xRot = 0.6283F;
        this.Cloth02c1_1.xRot = 0.6283F;
        this.Cloth02c2.xRot = -0.7854F;
        this.Cloth02c2_1.xRot = -0.7854F;
        this.Cloth02c3.xRot = -0.1396F + angleX1 * 0.06F;
        this.Cloth02c3_1.xRot = -0.1396F + angleX1 * 0.06F;
        this.Cloth02c4.xRot = -angleX2 * 0.06F;
        this.Cloth02c4_1.xRot = -angleX2 * 0.06F;
        this.Cloth02a2.xRot = 0.12F + angleX1 * 0.06F;
        this.Cloth02b2.xRot = 0.12F + angleX1 * 0.06F;
        this.Cloth02a3.xRot = -angleX2 * 0.06F;
        this.Cloth02b3.xRot = -angleX2 * 0.06F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.3F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.25F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = angleAdd1 * 0.25F - 0.087F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.25F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.0873F;
        this.setLegacyPartOffsetY(this.LegLeft01, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft01, 0F);
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.0873F;
        this.setLegacyPartOffsetY(this.LegRight01, 0F);
        this.setLegacyPartOffsetZ(this.LegRight01, 0F);
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        this.EquipCL1a1.xRot = this.Head.xRot * 0.8F - 0.21F;
        this.EquipCL1a1_1.xRot = this.Head.xRot * 0.7F - 0.23F;
        this.EquipCL1a1_2.xRot = this.Head.xRot * 0.85F - 0.20F;
        this.EquipCL1a1_3.xRot = this.Head.xRot * 0.75F - 0.25F;
        this.EquipCL1a1_4.xRot = this.Head.xRot * 0.8F - 0.20F;
        this.EquipCL1a1_5.xRot = this.Head.xRot * 0.85F - 0.19F;
        this.EquipCL1a1_6.xRot = this.Head.xRot * 0.75F - 0.21F;
        this.EquipCL1a1_7.xRot = this.Head.xRot * 0.88F - 0.19F;
        this.EquipCL1Base01.yRot = this.Head.yRot * 0.5F - 0.9F;
        this.EquipCL1Base01_1.yRot = this.Head.yRot * 0.75F;
        this.EquipCL1Base01_2.yRot = this.Head.yRot * 0.5F + 0.9F;
        this.EquipCL1Base01_3.yRot = this.Head.yRot * 0.75F;

        // run
        if (ent.getIsSprinting() || f1 > 0.9F) {
            spcStand = false;

            if (ent.getTickExisted() % 256 > 128) {
                this.setFace(3);
                this.setMouth(5);
            }
            // body
            this.BodyMain.xRot = 0.2F;
            this.Skirt01.xRot = -0.4F;
            this.Skirt02.xRot = -0.1F;
            this.SkirtB01.xRot = -0.13F;
            this.Cloth02c1.xRot = 1.17F;
            this.Cloth02c1_1.xRot = 1.17F;
            this.Cloth02c2.xRot = -0.63F;
            this.Cloth02c2_1.xRot = -0.63F;
            this.Hair01.xRot += 0.2F;
            this.Hair02.xRot += 0.2F;
            // arm
            this.ArmLeft01.xRot = angleAdd2 * 1.2F + 0.5F;
            this.ArmRight01.xRot = angleAdd1 * 1.2F + 0.5F;
            this.ArmLeft01.yRot = 0F;
            this.ArmLeft02.xRot = -1F;
            this.ArmLeft02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
            this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
            this.ArmRight01.yRot = 0F;
            this.ArmRight02.xRot = -1F;
            this.ArmRight02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0F);
            this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
            // leg
            addk1 = angleAdd1 * 0.7F - 0.48F;
            addk2 = angleAdd2 * 0.7F - 0.41F;
            this.LegLeft01.yRot = 0F;
            this.LegLeft01.zRot = 0.0873F;
            this.LegRight01.yRot = 0F;
            this.LegRight01.zRot = -0.0873F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        // sneak
        if (ent.getIsSneaking()) {
            spcStand = false;

            switch (ent.getScaleLevel()) {
                case 3:
                    this.translateLegacyPose(0F, 0.28F, 0F);
                    break;
                case 2:
                    this.translateLegacyPose(0F, 0.24F, 0F);
                    break;
                case 1:
                    this.translateLegacyPose(0F, 0.2F, 0F);
                    break;
                default:
                    this.translateLegacyPose(0F, 0.14F, 0F);
                    break;
            }

            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate

            this.Head.xRot -= 0.6283F;
            this.BodyMain.xRot = 0.8727F;
            this.Skirt01.xRot = -0.34F;
            this.setLegacyPartOffsetY(this.Skirt01, -0.2F);
            this.setLegacyPartOffsetZ(this.Skirt01, 0.03F);
            this.Skirt02.xRot = -0.27F;
            this.Cloth02a1.xRot = -1.23F;
            this.Cloth02b1.xRot = -1.23F;
            this.Cloth02c2.xRot -= 0.35F;
            this.Cloth02c2_1.xRot -= 0.35F;
            // arm
            this.ArmLeft01.xRot = -0.35F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -0.35F;
            this.ArmRight01.zRot = -0.2618F;
            // leg
            addk1 -= 0.94F;
            addk2 -= 0.94F;
            this.LegLeft01.zRot = 0.2F;
            this.LegRight01.zRot = -0.2F;
            // hair
            this.Hair01.xRot = this.Hair01.xRot * 0.5F + 0.4F;
            this.Hair02.xRot = this.Hair02.xRot * 0.75F + 0.25F;
        } // end if sneaking

        // sit
        if (ent.getIsSitting() || ent.getIsRiding()) {
            spcStand = false;

            if (ent.getTickExisted() % 512 > 256) {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    switch (ent.getScaleLevel()) {
                        case 3:
                            this.translateLegacyPose(0F, 1.39F, 0F);
                            break;
                        case 2:
                            this.translateLegacyPose(0F, 1.22F, 0F);
                            break;
                        case 1:
                            this.translateLegacyPose(0F, 1F, 0F);
                            break;
                        default:
                            this.translateLegacyPose(0F, 0.69F, 0F);
                            break;
                    }

                    // 頭部
                    // [PORT] Restored from 1.10.2 GlStateManager.translate

                    this.Head.xRot = -0.35F;
                    this.Head.yRot = 0F;
                    // body
                    this.BodyMain.xRot = -1.6F;
                    // arm
                    this.ArmLeft01.xRot = 3.0F;
                    this.ArmLeft01.yRot = 0F;
                    this.ArmLeft01.zRot = 0.7F;
                    this.ArmRight01.xRot = 3.0F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = -0.7F;
                    this.ArmLeft02.xRot = 0F;
                    this.ArmRight02.xRot = 0F;
                    // leg
                    this.LegLeft01.xRot = -0.2F;
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = -0.1F;
                    this.LegLeft02.xRot = 0F;
                    this.LegRight01.xRot = -0.2F;
                    this.LegRight01.yRot = 0F;
                    this.LegRight01.zRot = 0.1F;
                    this.LegRight02.xRot = 0F;
                    // equip
                    this.EquipBase.visible = false;
                } else {
                    switch (ent.getScaleLevel()) {
                        case 3:
                            this.translateLegacyPose(0F, 1.09F, 0F);
                            break;
                        case 2:
                            this.translateLegacyPose(0F, 1F, 0F);
                            break;
                        case 1:
                            this.translateLegacyPose(0F, 0.82F, 0F);
                            break;
                        default:
                            this.translateLegacyPose(0F, 0.55F, 0F);
                            break;
                    }

                    // [PORT] Restored from 1.10.2 GlStateManager.translate

                    this.setFaceScorn(ent);

                    // Body
                    this.Head.xRot += 0.1F;
                    this.BodyMain.xRot = -0.1F;
                    this.Butt.xRot = -0.4F;
                    this.setLegacyPartOffsetZ(this.Butt, 0.19F);
                    this.Skirt01.xRot = -0.35F;
                    this.Skirt02.xRot = -0.19F;
                    this.Cloth02a1.xRot = 0.2F;
                    this.Cloth02b1.xRot = 0.2F;
                    this.Cloth02c1.xRot = 1.5F;
                    this.Cloth02c2.xRot = 0.35F;
                    this.Cloth02c3.xRot = 0.05F;
                    this.Cloth02c4.xRot = 0.0F;
                    this.Cloth02c1_1.xRot = 1.5F;
                    this.Cloth02c2_1.xRot = 0.35F;
                    this.Cloth02c3_1.xRot = 0.05F;
                    this.Cloth02c4_1.xRot = 0.0F;
                    this.ClothA03.yRot = 0.2F;
                    this.ClothA03a.yRot = -0.2F;
                    // hair
                    this.Hair01.xRot = 0.21F + headX;
                    this.Hair02.xRot = -0.28F + headX;
                    // arm
                    this.ArmLeft01.xRot = -1.18F;
                    this.ArmLeft01.yRot = 0.27F;
                    this.ArmLeft01.zRot = -0.1F;
                    this.ArmLeft02.zRot = 0.92F;
                    this.ArmRight01.xRot = -1.18F;
                    this.ArmRight01.yRot = -0.27F;
                    this.ArmRight01.zRot = 0.1F;
                    this.ArmRight02.zRot = -1.32F;
                    // leg
                    addk1 = -2.57F;
                    addk2 = -2.57F;
                    this.setLegacyPartOffsetY(this.LegLeft01, 0.25F);
                    this.setLegacyPartOffsetZ(this.LegLeft01, -0.2F);
                    this.LegLeft01.yRot = 0.11F;
                    this.LegLeft01.zRot = -0.12F;
                    this.LegLeft02.xRot = 2.75F;
                    this.LegLeft02.zRot = 0.02F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.37F);
                    this.setLegacyPartOffsetY(this.LegRight01, 0.25F);
                    this.setLegacyPartOffsetZ(this.LegRight01, -0.2F);
                    this.LegRight01.yRot = -0.11F;
                    this.LegRight01.zRot = 0.12F;
                    this.LegRight02.xRot = 2.75F;
                    this.LegRight02.zRot = -0.02F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.37F);
                }
            } else {
                switch (ent.getScaleLevel()) {
                    case 3:
                        this.translateLegacyPose(0F, 0.63F, 0F);
                        break;
                    case 2:
                        this.translateLegacyPose(0F, 0.56F, 0F);
                        break;
                    case 1:
                        this.translateLegacyPose(0F, 0.46F, 0F);
                        break;
                    default:
                        this.translateLegacyPose(0F, 0.31F, 0F);
                        break;
                }

                // Body
                // [PORT] Restored from 1.10.2 GlStateManager.translate

                this.Head.xRot += 0.14F;
                this.BodyMain.xRot = -0.4363F;
                // cloth
                this.Skirt01.xRot = -0.35F;
                this.Skirt02.xRot = -0.19F;
                this.SkirtB01.xRot = -0.12F;
                this.Cloth02a2.xRot += 0.32F;
                this.Cloth02a3.xRot += 0.4F;
                this.Cloth02b2.xRot += 0.32F;
                this.Cloth02b3.xRot += 0.4F;
                this.Cloth02c1.xRot += 0.45F;
                this.Cloth02c2.xRot += 0.1F;
                this.Cloth02c1_1.xRot += 0.45F;
                this.Cloth02c2_1.xRot += 0.1F;
                this.ClothA03.yRot = 1.49F;
                this.ClothA03a.yRot = -1.33F;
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
            }
        } // end if sitting

        // attack
        if (ent.getAttackTick() > 20) {
            spcStand = false;

            this.setFace(3);
            this.setMouth(5);

            // Body
            this.BodyMain.xRot = -0.17F;
            // arm
            this.ArmLeft01.xRot = -1.57F;
            this.ArmLeft01.yRot = -0.26F;
            this.ArmLeft01.zRot = 0F;
            this.ArmRight01.xRot = 0F;
            this.ArmRight01.zRot = 0.87F;
            this.ArmRight02.zRot = -1.57F;
            // leg
            addk1 += 0.14F;
            addk2 += 0.07F;
            this.LegLeft01.yRot = 0F;
            this.LegLeft01.zRot = -0.17F;
            this.LegRight01.yRot = 0F;
            this.LegRight01.zRot = 0.17F;
        }

        // special stand pose
        if (spcStand) {
            // Body
            this.BodyMain.xRot = -0.17F;
            // arm
            this.ArmLeft01.xRot = -1.57F;
            this.ArmLeft01.yRot = -0.26F;
            this.ArmLeft01.zRot = 0F;
            this.ArmRight01.xRot = 0F;
            this.ArmRight01.zRot = 0.87F;
            this.ArmRight02.zRot = -1.57F;
            // leg
            addk1 += 0.14F;
            addk2 += 0.07F;
            this.LegLeft01.yRot = 0F;
            this.LegLeft01.zRot = -0.17F;
            this.LegRight01.yRot = 0F;
            this.LegRight01.zRot = 0.17F;

            if (ent.getStateEmotion(ID.S.Emotion4) == ID.Emotion.BORED) {
                this.setFace(3);
                this.setMouth(5);
            }
        }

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

        // sleeves
        float HandL = this.BodyMain.xRot + this.ArmLeft01.xRot + this.ArmLeft02.xRot;
        float HandR = this.BodyMain.xRot + this.ArmRight01.xRot + this.ArmRight02.xRot;
        float HandLc = Mth.cos(HandL);
        float HandLs = Mth.sin(HandL);
        float HandRc = Mth.cos(HandR);
        float HandRs = Mth.sin(HandR);
        this.setLegacyPartOffsetY(this.ClothA03, HandLc * 0.1F);
        this.setLegacyPartOffsetY(this.ClothA04, HandLc * 0.2F);
        this.setLegacyPartOffsetY(this.ClothA05, HandLc * 0.25F);
        this.setLegacyPartOffsetZ(this.ClothA03, HandLs * -0.32F);
        this.setLegacyPartOffsetZ(this.ClothA04, HandLs * -0.32F);
        this.setLegacyPartOffsetZ(this.ClothA05, HandLs * -0.32F);
        this.setLegacyPartOffsetY(this.ClothA03a, HandRc * 0.1F);
        this.setLegacyPartOffsetY(this.ClothA04a, HandRc * 0.2F);
        this.setLegacyPartOffsetY(this.ClothA05a, HandRc * 0.25F);
        this.setLegacyPartOffsetZ(this.ClothA03a, HandRs * -0.32F);
        this.setLegacyPartOffsetZ(this.ClothA04a, HandRs * -0.32F);
        this.setLegacyPartOffsetZ(this.ClothA05a, HandRs * -0.32F);

        // 移動頭髮避免穿過身體
        headX = this.Head.xRot * -0.5F;
        this.HairL01.xRot = angleX * 0.02F + headX - 0.19F + addHL1;
        this.HairL02.xRot = -angleX1 * 0.04F + headX + 0.17F + addHL2;
        this.HairR01.xRot = angleX * 0.02F + headX - 0.19F + addHR1;
        this.HairR02.xRot = -angleX1 * 0.04F + headX + 0.17F + addHR2;
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.zRot = headZ;
        this.Hair02.zRot = headZ;
        this.HairL01.zRot = headZ - 0.087F;
        this.HairL02.zRot = headZ + 0.087F;
        this.HairR01.zRot = headZ + 0.087F;
        this.HairR02.zRot = headZ - 0.052F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
