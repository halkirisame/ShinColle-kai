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
import net.minecraft.world.entity.HumanoidArm;

public class ModelNorthernHime extends ShipModelBaseAdv<Entity> {
    private final float[] offsetItem2 = new float[] {0.05F, 1F, -0.14F};
    private final float[] offsetBlock2 = new float[] {0.1F, 1.13F, 0.1F};
    private final float[] rotateItem2 = new float[] {-30F, 30F, -60F};


    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "northern_hime"), "main");

    private final ModelPart BodyMain;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart Butt;
    private final ModelPart EquipBase;
    private final ModelPart Cloth01;
    private final ModelPart Neck;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmLeft03;
    private final ModelPart ArmLeft04;
    private final ModelPart ArmLeft05;
    private final ModelPart EquipUmbre01a;
    private final ModelPart EquipUmbre01b;
    private final ModelPart EquipUmbre01c;
    private final ModelPart EquipUmbre03a;
    private final ModelPart EquipUmbre03b;
    private final ModelPart ArmRight02;
    private final ModelPart ArmRight03;
    private final ModelPart ArmRight04;
    private final ModelPart ArmRight05;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart LegRight02;
    private final ModelPart ShoesR;
    private final ModelPart LegLeft02;
    private final ModelPart ShoesL2;
    private final ModelPart ShoesL;
    private final ModelPart EquipRT01;
    private final ModelPart EquipRT02;
    private final ModelPart HeadBase;
    private final ModelPart TailJaw1;
    private final ModelPart TailHeadC2;
    private final ModelPart TailHeadC3;
    private final ModelPart EquipLHead;
    private final ModelPart EquipLHead01;
    private final ModelPart EquipLHead02;
    private final ModelPart Cloth02;
    private final ModelPart Cloth03;
    private final ModelPart SantaCloth01;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart SantaHat01;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairR02;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart GlowEquipBase;
    private final ModelPart GlowEquipRT01;
    private final ModelPart GlowEquipRT02;
    private final ModelPart GlowHeadBase;
    private final ModelPart GlowTailHead1;
    private final ModelPart GlowTailJaw1;
    private final ModelPart GlowTailHead2;
    private final ModelPart GlowEquipLT01;
    private final ModelPart GlowEquipLT02;
    private final ModelPart GlowEquipLT03;
    private final ModelPart GlowEquipLT04;
    private final ModelPart GlowEquipLT05;
    private final ModelPart GlowEquipLT06;

    public ModelNorthernHime(ModelPart root) {
        super();
        this.scale = 0.34F;
        this.offsetY = 3.08F;
        this.BodyMain = root.getChild("BodyMain");
        this.Cloth01 = this.BodyMain.getChild("Cloth01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Butt = this.BodyMain.getChild("Butt");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Cloth02 = this.Cloth01.getChild("Cloth02");
        this.Head = this.Neck.getChild("Head");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.EquipRT01 = this.EquipBase.getChild("EquipRT01");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Cloth03 = this.Cloth02.getChild("Cloth03");
        this.HairMain = this.Head.getChild("HairMain");
        this.Hair = this.Head.getChild("Hair");
        this.SantaHat01 = this.Head.getChild("SantaHat01");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.ShoesL2 = this.LegLeft01.getChild("ShoesL2");
        this.EquipRT02 = this.EquipRT01.getChild("EquipRT02");
        this.ArmRight03 = this.ArmRight02.getChild("ArmRight03");
        this.ArmLeft03 = this.ArmLeft02.getChild("ArmLeft03");
        this.SantaCloth01 = this.Cloth03.getChild("SantaCloth01");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.ShoesR = this.LegRight02.getChild("ShoesR");
        this.ShoesL = this.LegLeft02.getChild("ShoesL");
        this.HeadBase = this.EquipRT02.getChild("HeadBase");
        this.ArmRight04 = this.ArmRight03.getChild("ArmRight04");
        this.ArmLeft04 = this.ArmLeft03.getChild("ArmLeft04");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.TailJaw1 = this.HeadBase.getChild("TailJaw1");
        this.ArmRight05 = this.ArmRight04.getChild("ArmRight05");
        this.ArmLeft05 = this.ArmLeft04.getChild("ArmLeft05");
        this.EquipUmbre01a = this.ArmLeft05.getChild("EquipUmbre01a");
        this.EquipUmbre01b = this.EquipUmbre01a.getChild("EquipUmbre01b");
        this.EquipUmbre01c = this.EquipUmbre01b.getChild("EquipUmbre01c");
        this.EquipUmbre03a = this.EquipUmbre01c.getChild("EquipUmbre03a");
        this.EquipUmbre03b = this.EquipUmbre03a.getChild("EquipUmbre03b");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowEquipBase = this.GlowBodyMain.getChild("GlowEquipBase");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.GlowEquipRT01 = this.GlowEquipBase.getChild("GlowEquipRT01");
        this.GlowEquipLT01 = this.GlowEquipBase.getChild("GlowEquipLT01");
        this.GlowEquipRT02 = this.GlowEquipRT01.getChild("GlowEquipRT02");
        this.GlowEquipLT02 = this.GlowEquipLT01.getChild("GlowEquipLT02");
        this.GlowHeadBase = this.GlowEquipRT02.getChild("GlowHeadBase");
        this.GlowEquipLT03 = this.GlowEquipLT02.getChild("GlowEquipLT03");
        this.GlowTailHead1 = this.GlowHeadBase.getChild("GlowTailHead1");
        this.GlowTailJaw1 = this.GlowHeadBase.getChild("GlowTailJaw1");
        this.GlowEquipLT04 = this.GlowEquipLT03.getChild("GlowEquipLT04");
        this.GlowTailHead2 = this.GlowTailHead1.getChild("GlowTailHead2");
        this.GlowEquipLT05 = this.GlowEquipLT04.getChild("GlowEquipLT05");
        this.GlowEquipLT06 = this.GlowEquipLT05.getChild("GlowEquipLT06");
        this.TailHeadC2 = this.GlowTailHead2.getChild("TailHeadC2");
        this.TailHeadC3 = this.GlowTailHead2.getChild("TailHeadC3");
        this.EquipLHead = this.GlowEquipLT06.getChild("EquipLHead");
        this.EquipLHead01 = this.EquipLHead.getChild("EquipLHead01");
        this.EquipLHead02 = this.EquipLHead01.getChild("EquipLHead02");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.07F, 1.02F, -0.05F};
        this.offsetBlock = new float[] {0.1F, 1.03F, 0F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02, this.ArmRight03, this.ArmRight04, this.ArmRight05};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02, this.ArmLeft03, this.ArmLeft04, this.ArmLeft05};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 114,
                -6.5F, -11.0F, -4.0F, 13.0F, 7.0F, 7.0F, 0.0F, 2.0F, 0.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition cloth01 = addBox(bodyMain, "Cloth01", 128, 75,
                -7.0F, 0.0F, 0.0F, 14.0F, 4.0F, 8.0F, 0.0F, -5.0F, -4.4F);
        PartDefinition cloth02 = addBox(cloth01, "Cloth02", 128, 87,
                -7.5F, 0.0F, 0.0F, 15.0F, 4.0F, 9.0F, 0.0F, 3.0F, -0.3F, 0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition cloth03 = addBox(cloth02, "Cloth03", 128, 100,
                -8.0F, 0.0F, 0.0F, 16.0F, 4.0F, 10.0F, 0.0F, 3.0F, -0.2F, 0.13962634015954636F, 0.0F, 0.0F);
        addBox(cloth03, "SantaCloth01", 128, 114, -8.5F, 0.0F, 0.0F, 17.0F, 2.0F, 11.0F, 0.0F, 3.0F, -0.3F);
        PartDefinition neck = addBox(bodyMain, "Neck", 129, 58,
                -7.0F, -2.0F, -6.0F, 14.0F, 3.0F, 12.0F, 0.0F, -11.3F, -0.5F, 0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.5F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 48, 55,
                -7.5F, 0.0F, 0.0F, 15.0F, 12.0F, 10.0F, 0.0F, -15.0F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 1, 70,
                -7.5F, 0.0F, 0.0F, 15.0F, 12.0F, 8.0F, 0.0F, 9.0F, 2.0F, 0.3490658503988659F, 0.0F, 0.0F);
        addBox(hair01, "Hair02", 0, 70,
                -8.0F, 0.0F, -8.0F, 16.0F, 12.0F, 8.0F, 0.0F, 9.5F, 7.5F, 0.136659280431156F, 0.0F, 0.0F);
        PartDefinition hairS01a = addBox(hair01, "HairS01a", 38, 19,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 7.5F, -1.0F, 3.5F, 0.087F, 0.0F, -0.2618F);
        addBox(hairS01a, "HairS01b", 46, 26,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.2618F);
        PartDefinition hairS02a = addBox(hair01, "HairS02a", 38, 19,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, -7.5F, 3.0F, 2.5F, 0.087F, 0.0F, 0.35F);
        addBox(hairS02a, "HairS02b", 38, 25, 0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.35F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.2F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.0F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 86, 102,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                -6.5F, 3.0F, -4.5F, -0.2617993877991494F, 0.17453292519943295F, 0.13962634015954636F);
        addMirroredBox(hairR01, "HairR02", 86, 102,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                0.2F, 7.5F, 0.0F, 0.2617993877991494F, 0.0F, -0.05235987755982988F);
        addBox(hair, "Ahoke", 104, 29, 0.0F, -12.0F, -6.0F, 0.0F, 12.0F, 12.0F, 0.0F, -5.0F, -5.0F, 0.35F, 2.1F, 0.0F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 86, 102,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                6.5F, 3.0F, -4.5F, -0.2617993877991494F, -0.17453292519943295F, -0.13962634015954636F);
        addBox(hairL01, "HairL02", 86, 102,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 4.0F,
                -0.2F, 7.5F, 0.0F, 0.2617993877991494F, 0.0F, 0.08726646259971647F);
        PartDefinition santaHat01 = addBox(head, "SantaHat01", 0, 0,
                -6.5F, 0.0F, -6.5F, 13.0F, 3.0F, 13.0F,
                4.0F, -16.5F, 3.0F, -0.4363323129985824F, 0.8726646259971648F, -0.13962634015954636F);
        PartDefinition santaHat02 = addBox(santaHat01, "SantaHat02", 58, 24,
                -4.5F, -8.0F, -4.5F, 9.0F, 7.0F, 8.0F,
                0.0F, 3.0F, -0.5F, -0.5235987755982988F, 0.17453292519943295F, 0.0F);
        PartDefinition santaHat03 = addBox(santaHat02, "SantaHat03", 65, 27,
                -2.5F, -6.0F, -2.5F, 6.0F, 6.0F, 6.0F,
                0.0F, -5.0F, -1.0F, -0.27314402793711257F, 0.0F, -0.5009094953223726F);
        PartDefinition santaHat04 = addBox(santaHat03, "SantaHat04", 67, 28,
                -2.0F, -6.0F, -2.0F, 4.0F, 6.0F, 4.0F,
                0.5F, -4.5F, 0.0F, -1.1383037381507017F, -0.27314402793711257F, 0.0F);
        addBox(santaHat04, "SantaHat05", 0, 0,
                -3.0F, -6.0F, -3.0F, 6.0F, 6.0F, 6.0F,
                2.0F, -5.8F, 2.0F, 0.6108652381980153F, 0.6981317007977318F, -0.5235987755982988F);
        PartDefinition butt = addBox(bodyMain, "Butt", 92, 28,
                -5.5F, 0.0F, 0.0F, 11.0F, 6.0F, 7.0F, 0.0F, -2.0F, -4.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 99,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                -3.2F, 5.5F, 2.4F, -0.17453292519943295F, 0.0F, 0.05235987755982988F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 0, 99,
                -2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 5.0F, 0.0F, 8.0F, -2.5F);
        addBox(legRight02, "ShoesR", 80, 45, -3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, 0.0F, 4.0F, 2.5F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 99,
                -2.5F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                3.2F, 5.5F, 2.4F, -0.17453292519943295F, 0.0F, -0.05235987755982988F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 99,
                -2.5F, 0.0F, 0.0F, 5.0F, 9.0F, 5.0F, 0.0F, 8.0F, -2.5F);
        addMirroredBox(legLeft02, "ShoesL", 80, 45, -3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, 0.0F, 4.0F, 2.5F);
        addBox(legLeft01, "ShoesL2", 80, 45, -3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, 0.0F, 4.0F, 0.0F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -5.0F, 0.0F);
        PartDefinition equipLT01 = addBox(equipBase, "EquipLT01", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                2.0F, 4.0F, 2.5F, 0.0F, -1.0471975511965976F, -0.2617993877991494F);
        PartDefinition equipLT02 = addBox(equipLT01, "EquipLT02", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.2617993877991494F);
        PartDefinition equipLT03 = addBox(equipLT02, "EquipLT03", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.2617993877991494F);
        PartDefinition equipLT04 = addBox(equipLT03, "EquipLT04", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.2617993877991494F);
        PartDefinition equipLT05 = addBox(equipLT04, "EquipLT05", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.2617993877991494F);
        addBox(equipLT05, "EquipLT06", 0, 45,
                0.0F, -2.5F, -2.5F, 6.0F, 5.0F, 5.0F,
                6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F, -0.2617993877991494F);
        PartDefinition equipRT01 = addBox(equipBase, "EquipRT01", 0, 0,
                -16.0F, -2.0F, -2.0F, 16.0F, 4.0F, 4.0F,
                0.0F, 4.0F, 4.0F, 0.0F, 0.7853981633974483F, 0.3490658503988659F);
        PartDefinition equipRT02 = addBox(equipRT01, "EquipRT02", 0, 0,
                -16.0F, -2.0F, -4.0F, 16.0F, 4.0F, 4.0F, -16.0F, 0.0F, 2.0F, 0.0F, -1.0471975511965976F, 0.0F);
        PartDefinition headBase = addBox(equipRT02, "HeadBase", 0, 0,
                -6.0F, -8.0F, 2.0F, 12.0F, 15.0F, 8.0F,
                -14.0F, -3.0F, 0.0F, -0.4363323129985824F, -2.792526803190927F, -0.13962634015954636F);
        PartDefinition tailHead1 = addBox(headBase, "TailHead1", 0, 0,
                -7.0F, -0.2F, -5.6F, 14.0F, 8.0F, 10.0F, 0.0F, -9.5F, 4.0F, 0.17453292519943295F, 0.0F, 0.0F);
        addBox(tailHead1, "TailHead2", 0, 0, -7.0F, 0.0F, 0.0F, 14.0F, 8.0F, 11.0F, 0.0F, -1.0F, 4.5F);
        addMirroredBox(headBase, "TailHeadCR1", 0, 0,
                -1.0F, 0.0F, -3.0F, 2.0F, 11.0F, 6.0F, -6.0F, -5.0F, 12.0F, 0.0F, -0.05235987755982988F, 0.0F);
        addBox(headBase, "TailJaw1", 0, 0,
                -6.5F, 0.0F, 0.0F, 13.0F, 5.0F, 14.0F, 0.0F, 3.0F, 5.0F, -0.27314402793711257F, 0.0F, 0.0F);
        addBox(headBase, "TailHeadCL1", 0, 0,
                -1.0F, 0.0F, -3.0F, 2.0F, 11.0F, 6.0F, 6.0F, -5.0F, 12.0F, 0.0F, 0.05235987755982988F, 0.0F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 2, 100,
                -3.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F,
                -6.0F, -9.8F, -0.7F, 0.2617993877991494F, 0.0F, 0.5235987755982988F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 2, 100,
                -2.0F, 0.0F, -4.0F, 4.0F, 4.0F, 4.0F, -1.0F, 4.0F, 2.0F);
        PartDefinition armRight03 = addBox(armRight02, "ArmRight03", 0, 90,
                -3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F, 0.0F, 1.0F, -2.0F);
        PartDefinition armRight04 = addBox(armRight03, "ArmRight04", 72, 43,
                -4.0F, 0.0F, -4.0F, 8.0F, 2.0F, 8.0F, 0.0F, 3.0F, 0.0F);
        PartDefinition armRight05 = addBox(armRight04, "ArmRight05", 20, 100,
                -3.0F, 0.0F, -3.5F, 6.0F, 7.0F, 7.0F, 0.0F, 2.0F, 0.0F);
        addEmpty(armRight05, "ArmRightItem", 0.0F, 0.0F, 0.0F);
        addBox(armRight05, "ArmRight06", 20, 100,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F,
                2.0F, 1.0F, -1.5F, -0.08726646259971647F, -0.08726646259971647F, -0.17453292519943295F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 2, 100,
                -1.0F, -1.0F, -2.0F, 4.0F, 5.0F, 4.0F,
                6.0F, -9.8F, -0.7F, -0.27314402793711257F, 0.0F, -0.5235987755982988F);
        PartDefinition armLeft02 = addMirroredBox(armLeft01, "ArmLeft02", 2, 100,
                -2.0F, 0.0F, -4.0F, 4.0F, 4.0F, 4.0F, 1.0F, 4.0F, 2.0F);
        PartDefinition armLeft03 = addBox(armLeft02, "ArmLeft03", 0, 90,
                -3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F, 0.0F, 1.0F, -2.0F);
        PartDefinition armLeft04 = addBox(armLeft03, "ArmLeft04", 72, 43,
                -4.0F, 0.0F, -4.0F, 8.0F, 2.0F, 8.0F, 0.0F, 3.0F, 0.0F);
        PartDefinition armLeft05 = addBox(armLeft04, "ArmLeft05", 20, 100,
                -3.0F, 0.0F, -3.5F, 6.0F, 7.0F, 7.0F, 0.0F, 2.0F, 0.0F);
        addBox(armLeft05, "ArmLeft06", 20, 100,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F,
                -2.0F, 1.0F, -1.5F, -0.08726646259971647F, 0.08726646259971647F, 0.17453292519943295F);
        PartDefinition equipUmbre01a = addBox(armLeft05, "EquipUmbre01a", 0, 0,
                -1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 12.0F, -1.0F, 4.0F, -1.0F);
        PartDefinition equipUmbre01b = addBox(equipUmbre01a, "EquipUmbre01b", 0, 0,
                -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, 0.0F, -6.0F);
        PartDefinition equipUmbre01c = addBox(equipUmbre01b, "EquipUmbre01c", 0, 0,
                -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, 0.0F, -12.0F);
        PartDefinition equipUmbre03a = addBox(equipUmbre01c, "EquipUmbre03a", 0, 0,
                0.0F, -7.0F, 0.0F, 13.0F, 17.0F, 3.0F,
                0.0F, 0.0F, -14.4F, 0.0F, -0.2617993877991494F, 0.36425021489121656F);
        addBox(equipUmbre03a, "EquipUmbre03b", 54, 0,
                -2.0F, -6.0F, 0.0F, 5.0F, 12.0F, 11.0F,
                1.5F, 2.0F, 2.9F, -0.091106186954104F, 0.6829473363053812F, 0.136659280431156F);
        PartDefinition equipUmbre02a = addBox(equipUmbre01c, "EquipUmbre02a", 0, 0,
                -16.0F, -9.0F, -2.0F, 20.0F, 18.0F, 3.0F,
                -3.0F, 0.0F, -12.0F, 0.0F, 0.17453292519943295F, 0.5235987755982988F);
        addBox(equipUmbre02a, "EquipUmbre02b", 54, 0,
                -11.0F, -8.0F, 0.0F, 13.0F, 16.0F, 5.0F,
                1.0F, 0.0F, 0.0F, -0.05235987755982988F, -0.08726646259971647F, 0.0F);
        addBox(equipUmbre01a, "EquipUmbre02", 38, 57, -2.5F, -1.0F, 0.0F, 5.0F, 2.0F, 5.0F, 0.0F, 0.0F, 6.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 2.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -11.3F, -0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.5F, 0.0F);
        addDefaultFaceParts(glowHead);
        PartDefinition glowEquipBase = addEmpty(glowBodyMain, "GlowEquipBase", 0.0F, -5.0F, 0.0F);
        PartDefinition glowEquipRT01 = addEmpty(glowEquipBase, "GlowEquipRT01", 0.0F, 4.0F, 4.0F);
        PartDefinition glowEquipRT02 = addEmpty(glowEquipRT01, "GlowEquipRT02", -16.0F, 0.0F, 2.0F);
        PartDefinition glowHeadBase = addEmpty(glowEquipRT02, "GlowHeadBase", -14.0F, -3.0F, 0.0F);
        PartDefinition glowTailHead1 = addEmpty(glowHeadBase, "GlowTailHead1", 0.0F, -9.5F, 4.0F);
        PartDefinition glowTailHead2 = addEmpty(glowTailHead1, "GlowTailHead2", 0.0F, -1.0F, 4.5F);
        PartDefinition glowTailJaw1 = addEmpty(glowHeadBase, "GlowTailJaw1", 0.0F, 3.0F, 5.0F);
        PartDefinition glowEquipLT01 = addEmpty(glowEquipBase, "GlowEquipLT01", 2.0F, 4.0F, 2.5F);
        PartDefinition glowEquipLT02 = addEmpty(glowEquipLT01, "GlowEquipLT02", 6.0F, 0.0F, 0.0F);
        PartDefinition glowEquipLT03 = addEmpty(glowEquipLT02, "GlowEquipLT03", 6.0F, 0.0F, 0.0F);
        PartDefinition glowEquipLT04 = addEmpty(glowEquipLT03, "GlowEquipLT04", 6.0F, 0.0F, 0.0F);
        PartDefinition glowEquipLT05 = addEmpty(glowEquipLT04, "GlowEquipLT05", 6.0F, 0.0F, 0.0F);
        PartDefinition glowEquipLT06 = addEmpty(glowEquipLT05, "GlowEquipLT06", 6.0F, 0.0F, 0.0F);

        // Horn glow parts - left horn chain
        PartDefinition glowHeadHL = addMirroredBox(glowHead, "HeadHL", 30, 90,
                0.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                5.9F, -10.9F, 1.0F, -0.7853981633974483F, -0.17453292519943295F, -0.3141592653589793F);
        PartDefinition glowHeadHL2 = addBox(glowHeadHL, "HeadHL2", 30, 90,
                0.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, 3.0F, 0.0F, 0.0F);
        addBox(glowHeadHL2, "HeadHL3", 30, 90, 0.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, 1.0F, 0.0F, 0.0F);

        // Horn glow parts - right horn chain
        PartDefinition glowHeadHR = addMirroredBox(glowHead, "HeadHR", 30, 90,
                -3.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                -5.9F, -10.8F, 1.0F, -0.7853981633974483F, 0.17453292519943295F, 0.3141592653589793F);
        PartDefinition glowHeadHR2 = addBox(glowHeadHR, "HeadHR2", 30, 90,
                -1.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, -3.0F, 0.0F, 0.0F);
        addBox(glowHeadHR2, "HeadHR3", 30, 90, -1.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, -1.0F, 0.0F, 0.0F);

        // Tail head top part
        addBox(glowTailHead1, "TailHeadT01", 0, 55,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 10.0F, 0.0F, 4.5F, 4.5F, -0.17453292519943295F, 0.0F, 0.0F);

        // Tail jaw top part
        addBox(glowTailJaw1, "TailJawT01", 0, 56,
                -5.5F, 0.0F, 0.0F, 11.0F, 5.0F, 9.0F, 0.0F, -3.0F, 4.0F, 0.17453292519943295F, 0.0F, 0.0F);

        // Tail head cheek parts
        addBox(glowTailHead2, "TailHeadC2", 0, 13,
                -1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F,
                3.2F, 3.2F, 10.5F, 0.08726646259971647F, 0.08726646259971647F, 0.017627825445142728F);
        addBox(glowTailHead2, "TailHeadC3", 0, 13,
                -1.5F, -1.5F, 0.0F, 3.0F, 3.0F, 10.0F,
                -3.2F, 3.2F, 10.5F, 0.08726646259971647F, -0.08726646259971647F, 0.0F);

        // Equipment road parts
        PartDefinition equipRoad01 = addBox(glowHeadBase, "EquipRoad01", 46, 41,
                0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 12.0F,
                6.0F, -11.5F, -3.0F, -0.20943951023931953F, 0.08726646259971647F, 0.0F);
        PartDefinition equipRoad02 = addBox(equipRoad01, "EquipRoad02", 46, 41,
                0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 12.0F, 0.0F, 0.0F, 12.0F);
        addBox(equipRoad02, "EquipRoad03", 46, 41, 0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 12.0F, 0.0F, 0.0F, 12.0F);

        // Equipment left head parts
        PartDefinition equipLHead = addBox(glowEquipLT06, "EquipLHead", 0, 29,
                0.0F, -3.5F, -5.0F, 10.0F, 7.0F, 9.0F,
                5.0F, 0.0F, -1.0F, 0.0F, -0.6981317007977318F, -0.17453292519943295F);
        PartDefinition equipLHead01 = addBox(equipLHead, "EquipLHead01", 0, 0,
                -12.0F, -1.0F, 0.0F, 12.0F, 2.0F, 0.0F,
                4.0F, 0.0F, -4.0F, 0.0F, -0.5235987755982988F, -0.3490658503988659F);
        PartDefinition equipLHead02 = addBox(equipLHead01, "EquipLHead02", 0, 0,
                -12.0F, -1.0F, 0.0F, 12.0F, 2.0F, 0.0F,
                -11.5F, 0.0F, 0.0F, 0.0F, 0.5235987755982988F, -0.2617993877991494F);
        addBox(equipLHead02, "EquipLHead03", 24, 48,
                -5.0F, -1.5F, -1.0F, 6.0F, 3.0F, 2.0F, -11.5F, 0.0F, 0.0F, 0.0F, 0.31869712141416456F, 0.0F);

        return LayerDefinition.create(meshdefinition, 256, 128);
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
        poseStack.pushPose();
        this.applyLegacyPoseTranslation(poseStack);
        poseStack.scale(0.36F, scale, 0.36F);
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
        this.GlowEquipBase.visible = !flag;
        this.EquipBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(1, state); // hat
        this.SantaCloth01.visible = !flag;
        this.SantaHat01.visible = !flag;

        flag = !EmotionHelper.checkModelState(2, state); // umbrella
        this.EquipUmbre01a.visible = !flag;

        flag = !EmotionHelper.checkModelState(3, state); // leg equip
        this.ShoesL.visible = !flag;
        this.ShoesL2.visible = !flag;
        this.ShoesR.visible = !flag;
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
        this.GlowEquipBase.xRot = this.EquipBase.xRot;
        this.GlowTailJaw1.xRot = this.TailJaw1.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.24F, 0F);

        this.setFaceHungry(ent);

        // 移動頭部使其看人
        this.Head.xRot = 0.5F; // 上下角度
        this.Head.yRot = 0F; // 左右角度 角度轉成rad 即除以57.29578
        // body
        this.BodyMain.xRot = -0.087F;
        // hair
        this.Hair01.xRot = 0.2F;
        this.Hair02.xRot = -0.3F;
        this.HairL01.xRot = -0.26F;
        this.HairL02.xRot = 0.26F;
        this.HairR01.xRot = -0.26F;
        this.HairR02.xRot = 0.26F;
        // arm
        this.ArmLeft01.xRot = 0.2618F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -0.57F;
        this.ArmLeft02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmLeft04.yRot = 0F;
        this.ArmRight01.xRot = 0.2618F;
        this.ArmRight01.zRot = 0.57F;
        this.ArmRight02.xRot = 0F;
        // leg
        this.LegLeft01.xRot = -1.66F;
        this.LegLeft01.yRot = -0.2618F;
        this.LegLeft01.zRot = -0.05F;
        this.LegLeft02.xRot = 0F;
        this.LegRight01.xRot = -1.66F;
        this.LegRight01.yRot = 0.2618F;
        this.LegRight01.zRot = 0.05F;
        this.LegRight02.xRot = 0F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;
        float headX;
        float headZ;
        int state = ent.getStateEmotion(ID.S.State);
        boolean showCannon = EmotionHelper.checkModelState(0, state);
        boolean showUmbrella = EmotionHelper.checkModelState(2, state);

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move parm
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1 - 0.1745F;
        addk2 = angleAdd2 - 0.1745F;

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F; // 上下角度
        this.Head.yRot = f3 * 0.01F; // 左右角度
        headX = this.Head.xRot * -0.5F;
        // 正常站立動作
        // body
        this.Ahoke.xRot = angleX * 0.25F + 0.35F;
        this.BodyMain.xRot = -0.087F;
        // hair
        this.Hair01.xRot = angleX * 0.02F + 0.35F + headX;
        this.Hair02.xRot = angleX * 0.04F + 0.14F + headX;
        this.HairL01.xRot = angleX * 0.02F + headX - 0.26F;
        this.HairL02.xRot = angleX * 0.02F + headX + 0.26F;
        this.HairR01.xRot = angleX * 0.02F + headX - 0.26F;
        this.HairR02.xRot = angleX * 0.02F + headX + 0.26F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 + 0.2618F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -angleX * 0.1F - 0.5235F;
        this.ArmLeft02.xRot = 0F;
        this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmLeft04.yRot = 0F;
        this.ArmRight01.xRot = angleAdd1 + 0.2618F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = angleX * 0.1F + 0.5235F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight04.yRot = 0F;
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = -0.05F;
        this.LegLeft02.xRot = 0F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = 0.05F;
        this.LegRight02.xRot = 0F;
        // equip
        if (showCannon) {
            this.EquipBase.xRot = 0F;
            this.TailJaw1.xRot = angleX * 0.08F - 0.15F;
            if (this.TailHeadC2 != null)
                this.TailHeadC2.xRot = angleX * 0.12F;
            if (this.TailHeadC3 != null)
                this.TailHeadC3.xRot = -angleX * 0.08F + 0.1F;
            if (this.EquipLHead01 != null)
                this.EquipLHead01.yRot = angleX * 0.1F - 0.5F;
            if (this.EquipLHead01 != null)
                this.EquipLHead01.zRot = -angleX * 0.1F - 0.1F;
            if (this.EquipLHead02 != null)
                this.EquipLHead02.yRot = angleX * 0.3F + 0.1F;
            if (this.EquipLHead02 != null)
                this.EquipLHead02.zRot = -angleX * 0.3F;
        }
        // umbrella
        if (showUmbrella) {
            this.ArmLeft01.xRot = 0F;
            this.ArmLeft01.yRot = -0.26F;
            this.ArmLeft01.zRot = -0.52F;
            this.setLegacyPartOffsetY(this.ArmLeft02, 0.25F);
            this.ArmLeft02.xRot = -1.57F;
            this.ArmLeft04.yRot = -0.52F;
            this.EquipUmbre03b.yRot = angleX * 0.3F + 0.7F;
        }

        if (ent.getIsSprinting() || f1 > 0.9F) { // 奔跑動作
            setFace(3);
            // arm
            this.ArmLeft01.zRot = -1F;
            this.ArmRight01.xRot = -2.9F;
            this.ArmRight01.zRot = -0.7F;

            if (showUmbrella) {
                this.ArmLeft04.yRot = -1F;
            }
        }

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
            // body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.02F, 0F);

            this.Head.xRot -= 0.8727F;
            this.BodyMain.xRot = 1.0472F;
            // hair
            this.Hair01.xRot += 0.2236F;
            // leg
            addk1 -= 1.2F;
            addk2 -= 1.2F;
            // equip
            this.EquipBase.xRot -= 0.8727F;

            if (showUmbrella) {
                this.ArmLeft01.yRot = -1.05F;
                this.ArmLeft02.xRot = -2.01F;
                this.ArmLeft04.yRot = -1.05F;
            }
        } // end if sneaking

        if (ent.getIsSitting() && !ent.getIsRiding()) { // 坐下動作

            // body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.24F, 0F);

            this.Head.yRot *= 0.25F;

            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // body
                this.Head.xRot -= 0.15F;
                this.BodyMain.xRot = -0.3142F;
                // arm
                this.ArmLeft01.xRot = -2F;
                this.ArmLeft01.yRot = -0.35F;
                this.ArmLeft01.zRot = 0.35F;
                this.ArmRight01.xRot = -2.9F;
                this.ArmRight01.yRot = 0.35F;
                this.ArmRight01.zRot = -0.35F;
                // leg
                addk1 = -1.4F;
                addk2 = -1.4F;
                this.LegLeft01.yRot = -0.2618F;
                this.LegRight01.yRot = 0.2618F;

                this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
                this.ArmLeft02.xRot = 0F;
                this.ArmLeft04.yRot = 0F;
            } else {
                // arm
                this.ArmLeft01.zRot -= 0.05F;
                this.ArmRight01.zRot += 0.05F;
                // leg
                addk1 = -1.66F;
                addk2 = -1.66F;
                this.LegLeft01.yRot = -0.2618F;
                this.LegRight01.yRot = 0.2618F;
                this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
            }
        } // end if sitting

        if (ent.getIsRiding()) { // 騎乘動作

            this.translateLegacyPose(0F, 0.24F, 0.27F);
            if (ent.getIsSitting()) {
                // arm
                // [PORT] Restored from 1.10.2 GlStateManager.translate


                this.ArmLeft01.xRot = -0.8F;
                this.ArmLeft01.zRot = -0.35F;
                this.ArmRight01.xRot = -0.8F;
                this.ArmRight01.zRot = 0.35F;
                // leg
                addk1 = -1.66F;
                addk2 = -1.66F;
                this.LegLeft01.yRot = -0.5F;
                this.LegRight01.yRot = 0.5F;

                if (showUmbrella) {
                    this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
                    this.ArmLeft02.xRot = -0.8F;
                    this.ArmLeft04.yRot = -0.4F;
                }
            } else {
                setFace(3);
                // head
                this.Head.xRot -= 0.25F;
                // arm
                this.ArmLeft01.xRot = -1.2F;
                this.ArmLeft01.yRot = -0.2F;
                this.ArmLeft01.zRot = -0.2F;
                this.ArmRight01.xRot = -2.53F;
                this.ArmRight01.zRot = -0.7F;
                // leg
                addk1 = -1.66F;
                addk2 = -1.66F;
                this.LegLeft01.yRot = -0.5F;
                this.LegRight01.yRot = 0.5F;

                if (showUmbrella) {
                    this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
                    this.ArmLeft02.xRot = -0.2F;
                    this.ArmLeft04.yRot = -0.4F;
                }
            }
        } // end if riding

        // 攻擊動作
        if (ent.getAttackTick() > 49) {
            this.ArmRight01.xRot = -3.5F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.35F;
            this.ArmRight04.yRot = -1.57F;
        } else if (ent.getAttackTick() > 46) {
            this.ArmRight01.xRot = (46F - ent.getAttackTick() + (f2 - (int) f2)) * 0.75F - 0.5F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.35F;
            this.ArmRight04.yRot = -1.57F;
        } else if (ent.getAttackTick() > 35) {
            this.ArmRight01.xRot = -0.5F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = 0.5F;
            this.ArmRight04.yRot = -1.57F;
        }

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }

    @Override
    public float[] getHeldItemOffset(IShipEmotion ent, HumanoidArm side, int type) {
        if (side == HumanoidArm.RIGHT && (ent.getIsSprinting() || ent.getIsRiding())) {
            if (ent.getIsSprinting()) {
                this.offsetItem2[1] = 0.9F;
                this.offsetItem2[2] = -0.3F;
            } else if (ent.getIsRiding()) {
                this.offsetItem2[1] = 1.1F;
                this.offsetItem2[2] = -0.2F;
            }
            return type == 0 ? this.offsetItem2 : this.offsetBlock2;
        }
        return type == 0 ? this.offsetItem : this.offsetBlock;
    }

    @Override
    public float[] getHeldItemRotate(IShipEmotion ent, HumanoidArm side, int type) {
        if (side == HumanoidArm.RIGHT && (ent.getIsSprinting() || ent.getIsRiding())) {
            return type == 0 ? this.rotateItem2 : this.rotateBlock;
        }
        return type == 0 ? this.rotateItem : this.rotateBlock;
    }
}
