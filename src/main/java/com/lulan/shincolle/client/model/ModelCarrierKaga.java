package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.IShipFloating;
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

public class ModelCarrierKaga extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "cv_kaga"), "main");

    private final ModelPart BodyMain;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Butt;
    private final ModelPart Head;
    private final ModelPart EquipB01;
    private final ModelPart EquipC01;
    private final ModelPart EquipABase;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmRight02;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight02;
    private final ModelPart EquipSR01;
    private final ModelPart LegLeft02;
    private final ModelPart EquipSL01;
    private final ModelPart Skirt02;
    private final ModelPart EquipS01;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart Hair00;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart EquipD01;
    private final ModelPart EquipE01;
    private final ModelPart EquipE02;
    private final ModelPart EquipE04;
    private final ModelPart EquipE05;
    private final ModelPart EquipD02;
    private final ModelPart ClothHR01;
    private final ModelPart ClothHR02;
    private final ModelPart ClothHR03;
    private final ModelPart EquipGlove;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowHead;
    private final ModelPart Ear01;
    private final ModelPart Ear02;
    private final ModelPart Tail01;
    private final ModelPart Tail02;
    private final ModelPart Tail03;

    public ModelCarrierKaga(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.EquipABase = this.BodyMain.getChild("EquipABase");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.EquipB01 = this.BodyMain.getChild("EquipB01");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.Head = this.BodyMain.getChild("Head");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.EquipC01 = this.BodyMain.getChild("EquipC01");
        this.Butt = this.BodyMain.getChild("Butt");
        this.EquipD01 = this.ArmLeft01.getChild("EquipD01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.HairMain = this.Head.getChild("HairMain");
        this.Ear01 = this.Head.getChild("Ear01");
        this.Ear02 = this.Head.getChild("Ear02");
        this.Hair = this.Head.getChild("Hair");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.ClothHR01 = this.ArmRight01.getChild("ClothHR01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.Tail01 = this.Butt.getChild("Tail01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.EquipD02 = this.EquipD01.getChild("EquipD02");
        this.EquipE01 = this.ArmLeft02.getChild("EquipE01");
        this.Hair00 = this.HairMain.getChild("Hair00");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.EquipGlove = this.ArmRight02.getChild("EquipGlove");
        this.ClothHR02 = this.ClothHR01.getChild("ClothHR02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Tail02 = this.Tail01.getChild("Tail02");
        this.EquipS01 = this.Skirt01.getChild("EquipS01");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.EquipE04 = this.EquipE01.getChild("EquipE04");
        this.EquipE02 = this.EquipE01.getChild("EquipE02");
        this.Hair01 = this.Hair00.getChild("Hair01");
        this.ClothHR03 = this.ClothHR02.getChild("ClothHR03");
        this.EquipSR01 = this.LegRight02.getChild("EquipSR01");
        this.EquipSL01 = this.LegLeft02.getChild("EquipSL01");
        this.Tail03 = this.Tail02.getChild("Tail03");
        this.EquipE05 = this.EquipE04.getChild("EquipE05");
        this.Hair02 = this.Hair01.getChild("Hair02");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowHead = this.GlowBodyMain.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.06F, 1F, -0.06F};
        this.offsetBlock = new float[] {0.06F, 1F, -0.06F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition equipABase = addBox(bodyMain, "EquipABase", 44, 35,
                -0.5F, -1.0F, -0.3F, 3.0F, 2.0F, 1.0F, -1.0F, -8.0F, 3.6F);
        PartDefinition equipABelt01 = addBox(equipABase, "EquipABelt01", 0, 27,
                -13.0F, 0.0F, -0.5F, 13.0F, 0.0F, 1.0F,
                0.0F, 0.0F, 0.0F, 0.3490658503988659F, 0.13962634015954636F, -0.5235987755982988F);
        PartDefinition equipABody01 = addBox(equipABelt01, "EquipABody01", 86, 55,
                -5.0F, -5.5F, -1.0F, 4.0F, 8.0F, 2.0F, -12.5F, -1.5F, 0.0F, 0.0F, 0.0F, -0.7853981633974483F);
        addBox(equipABody01, "EquipABody03", 128, 34, -3.5F, -0.5F, -0.5F, 7.0F, 1.0F, 1.0F, -3.5F, -6.5F, 0.0F);
        addBox(equipABody01, "EquipABody02", 128, 37, -0.5F, 0.0F, -0.5F, 1.0F, 6.0F, 1.0F, -3.5F, -11.4F, 0.0F);
        PartDefinition equipABody04 = addBox(equipABody01, "EquipABody04", 128, 28,
                -3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F, -8.0F, 0.0F, 0.0F);
        PartDefinition equipABody05 = addBox(equipABody04, "EquipABody05", 128, 13,
                -2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, 0.0F, 3.0F, 0.0F);
        PartDefinition equipABody05b = addBox(equipABody05, "EquipABody05b", 128, 13,
                -2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, 0.0F, 10.0F, 0.0F);
        PartDefinition equipABody05c = addBox(equipABody05b, "EquipABody05c", 128, 13,
                -2.5F, 0.0F, -2.5F, 5.0F, 10.0F, 5.0F, 0.0F, 10.0F, 0.0F);
        addBox(equipABody05c, "EquipABelt02", 0, 27,
                0.0F, 0.0F, -0.5F, 18.0F, 0.0F, 1.0F, 3.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.7740535232594852F);
        PartDefinition equipAArr03a = addBox(equipABody04, "EquipAArr03a", 4, 47,
                0.0F, -4.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                -1.6F, 0.0F, 0.4F, -0.03490658503988659F, -0.2617993877991494F, 0.0F);
        addBox(equipAArr03a, "EquipAArr03b", 0, 48, -0.5F, -2.7F, 0.5F, 2.0F, 4.0F, 0.0F, 0.0F, -2.0F, 0.0F);
        PartDefinition equipAArr01a = addBox(equipABody04, "EquipAArr01a", 4, 47,
                0.0F, -4.0F, 0.0F, 1.0F, 7.0F, 1.0F, -0.5F, 0.7F, 0.0F, 0.0F, 0.0F, 0.05235987755982988F);
        addBox(equipAArr01a, "EquipAArr01b", 0, 48, -0.5F, -2.7F, 0.5F, 2.0F, 4.0F, 0.0F, 0.0F, -2.0F, 0.0F);
        PartDefinition equipAArr02a = addBox(equipABody04, "EquipAArr02a", 4, 47,
                0.0F, -4.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                -1.5F, 0.3F, -1.1F, 0.05235987755982988F, -0.31869712141416456F, -0.05235987755982988F);
        addBox(equipAArr02a, "EquipAArr02b", 0, 48, -0.5F, -2.7F, 0.5F, 2.0F, 4.0F, 0.0F, 0.0F, -2.0F, 0.0F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 0, 8,
                -2.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                7.8F, -8.7F, -0.7F, 0.20943951023931953F, 0.0F, -0.20943951023931953F);
        PartDefinition equipD01 = addBox(armLeft01, "EquipD01", 150, 13,
                -3.0F, 0.0F, -3.5F, 8.0F, 1.0F, 7.0F, 0.3F, 2.0F, 0.0F);
        PartDefinition equipD02 = addBox(equipD01, "EquipD02", 58, 55,
                -5.5F, 0.0F, 0.0F, 11.0F, 9.0F, 1.0F,
                5.6F, 3.0F, 0.0F, -0.05235987755982988F, 1.6755160819145563F, 3.141592653589793F);
        PartDefinition equipD03 = addBox(equipD02, "EquipD03", 153, 21,
                -5.5F, -26.0F, 0.0F, 11.0F, 26.0F, 1.0F, 0.0F, 0.0F, 0.0F);
        addBox(equipD03, "EquipD04", 128, 90, -4.5F, 0.0F, 0.0F, 9.0F, 11.0F, 1.0F, 0.0F, -37.0F, 0.0F);
        PartDefinition clothHL01 = addBox(armLeft01, "ClothHL01", 43, 1,
                -2.5F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F, 0.0F, -1.5F, 0.0F);
        PartDefinition clothHL02 = addBox(clothHL01, "ClothHL02", 42, 1,
                -3.0F, 0.0F, -3.0F, 7.0F, 5.0F, 6.0F, 0.0F, 4.5F, 0.0F);
        addBox(clothHL02, "ClothHL03", 40, 0, -2.5F, 0.0F, -3.5F, 8.0F, 5.0F, 7.0F, -1.0F, 4.0F, 0.0F);
        PartDefinition armLeft02 = addMirroredBox(armLeft01, "ArmLeft02", 0, 8,
                -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 11.0F, 2.5F);
        PartDefinition equipE01 = addBox(armLeft02, "EquipE01", 128, 37,
                -0.5F, -0.5F, -20.0F, 1.0F, 1.0F, 20.0F, -2.8F, 10.5F, -3.0F, 0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition equipE04 = addBox(equipE01, "EquipE04", 133, 58,
                -0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 15.0F, 0.0F, 0.0F, -0.2F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition equipE05 = addBox(equipE04, "EquipE05", 131, 77,
                -0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 12.0F, 0.0F, 0.0F, 14.7F, 0.45378560551852565F, 0.0F, 0.0F);
        addBox(equipE05, "EquipE06", 135, 81,
                -0.5F, -0.5F, 0.0F, 1.0F, 1.0F, 8.0F, 0.0F, 0.0F, 11.7F, -0.2792526803190927F, 0.0F, 0.0F);
        PartDefinition equipE02 = addBox(equipE01, "EquipE02", 128, 74,
                -0.5F, -0.5F, -15.0F, 1.0F, 1.0F, 15.0F, 0.0F, 0.0F, -19.7F, -0.4886921905584123F, 0.0F, 0.0F);
        addBox(equipE02, "EquipE03", 134, 80,
                -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -14.7F, 0.3141592653589793F, 0.0F, 0.0F);
        addBox(bodyMain, "Cloth01", 98, 31,
                -4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 7.0F, 0.0F, -12.1F, -0.6F, 0.17453292519943295F, 0.0F, 0.0F);
        addBox(bodyMain, "ClothBody02", 0, 113,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 5.0F,
                -6.0F, -3.8F, -2.3F, 0.2617993877991494F, 0.0F, 0.2617993877991494F);
        addBox(bodyMain, "EquipB01", 62, 22,
                -7.0F, -6.0F, -6.0F, 14.0F, 6.0F, 6.0F, 0.0F, -4.2F, 0.7F, 0.6981317007977318F, 0.0F, 0.0F);
        addMirroredBox(bodyMain, "BoobL", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                2.8F, -8.5F, -3.5F, -0.6981317007977318F, -0.10471975511965977F, -0.08726646259971647F);
        addBox(bodyMain, "Cloth06", 104, 21,
                0.0F, 0.0F, 0.0F, 12.0F, 7.0F, 0.0F, -6.0F, -11.6F, 3.2F, 0.06981317007977318F, 0.0F, 0.0F);
        addBox(bodyMain, "BoobR", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                -2.8F, -8.5F, -3.5F, -0.6981317007977318F, 0.10471975511965977F, 0.08726646259971647F);
        PartDefinition head = addBox(bodyMain, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -11.8F, -1.0F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 48, 34,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hair00 = addBox(hairMain, "Hair00", 64, 40,
                0.0F, -2.0F, -2.0F, 4.0F, 4.0F, 4.0F,
                5.0F, 4.0F, 5.5F, 0.05235987755982988F, -0.17453292519943295F, -0.08726646259971647F);
        PartDefinition hair01 = addBox(hair00, "Hair01", 60, 38,
                0.0F, -3.0F, -3.0F, 6.0F, 9.0F, 6.0F, 3.0F, -1.0F, 0.0F);
        addMirroredBox(hair01, "Hair02", 63, 39,
                0.0F, 0.0F, -2.5F, 5.0F, 8.0F, 5.0F,
                0.6F, 4.2F, 0.0F, -0.05235987755982988F, 0.0F, 0.10471975511965977F);
        addMirroredBox(head, "Ear01", 20, 0,
                -1.5F, 0.0F, -6.0F, 3.0F, 6.0F, 6.0F,
                -3.8F, -14.5F, 5.7F, -0.7853981633974483F, 0.2617993877991494F, -0.13962634015954636F);
        addBox(head, "Ear02", 20, 0,
                -1.5F, 0.0F, -6.0F, 3.0F, 6.0F, 6.0F,
                3.8F, -14.5F, 5.7F, -0.7853981633974483F, -0.2617993877991494F, 0.13962634015954636F);
        PartDefinition hair = addBox(head, "Hair", 50, 81, -8.0F, -8.0F, -7.4F, 16.0F, 12.0F, 8.0F, 0.0F, -7.5F, 0.2F);
        addBox(hair, "HairU01", 82, 0, -8.5F, 0.0F, 0.0F, 17.0F, 12.0F, 6.0F, 0.0F, -6.0F, -6.5F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -4.0F, -11.5F, 0.0F, 12.0F, 12.0F,
                -1.0F, -9.0F, -5.5F, 0.08726646259971647F, 0.6981317007977318F, 0.0F);
        addBox(bodyMain, "Cloth05", 44, 19,
                -1.0F, -3.5F, -4.6F, 1.0F, 7.0F, 8.0F,
                -5.8F, -7.9F, 0.0F, 0.08726646259971647F, 0.13962634015954636F, 0.13962634015954636F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 0, 8,
                -3.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                -7.8F, -8.7F, -0.7F, 0.05235987755982988F, 0.0F, 0.3141592653589793F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 0, 8,
                0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 11.0F, 2.5F);
        addBox(armRight02, "EquipGlove", 128, 103, -3.0F, 0.0F, -3.0F, 6.0F, 6.0F, 6.0F, 2.5F, 6.3F, -2.5F);
        PartDefinition clothHR01 = addBox(armRight01, "ClothHR01", 43, 1,
                -3.5F, 0.0F, -3.0F, 6.0F, 5.0F, 6.0F, 0.0F, -1.5F, 0.0F);
        PartDefinition clothHR02 = addBox(clothHR01, "ClothHR02", 42, 1,
                -4.0F, 0.0F, -3.0F, 7.0F, 5.0F, 6.0F, 0.0F, 4.5F, 0.0F);
        addBox(clothHR02, "ClothHR03", 40, 0, -3.5F, 0.0F, -3.5F, 8.0F, 5.0F, 7.0F, -1.0F, 4.0F, 0.0F);
        PartDefinition cloth02 = addMirroredBox(bodyMain, "Cloth02", 44, 19,
                0.0F, -3.5F, -4.6F, 1.0F, 7.0F, 8.0F,
                5.8F, -7.9F, 0.0F, 0.08726646259971647F, -0.13962634015954636F, -0.13962634015954636F);
        addBox(cloth02, "Cloth04", 0, 64,
                0.0F, 0.0F, -1.0F, 1.0F, 4.0F, 1.0F,
                -0.1F, 0.6F, -4.5F, -0.13962634015954636F, -0.3490658503988659F, -0.20943951023931953F);
        addBox(cloth02, "Cloth03", 0, 64,
                0.0F, -4.0F, -1.0F, 1.0F, 4.0F, 1.0F,
                0.0F, 0.5F, -4.6F, 0.13962634015954636F, -0.3141592653589793F, 0.13962634015954636F);
        PartDefinition equipC01 = addBox(bodyMain, "EquipC01", 128, 0,
                -9.0F, 0.0F, -4.0F, 18.0F, 1.0F, 12.0F,
                -1.2F, 6.4F, -0.8F, 0.0F, 0.08726646259971647F, -0.18203784098300857F);
        addBox(equipC01, "EquipC02", 64, 7,
                -2.5F, 0.0F, -3.0F, 3.0F, 9.0F, 6.0F,
                -8.0F, -0.5F, 1.5F, 0.17453292519943295F, 0.0F, 0.3490658503988659F);
        addBox(bodyMain, "ClothBody01", 0, 113,
                -1.0F, 0.0F, 0.0F, 2.0F, 8.0F, 5.0F,
                6.0F, -3.8F, -2.3F, 0.2617993877991494F, 0.0F, -0.2617993877991494F);
        PartDefinition butt = addBox(bodyMain, "Butt", 52, 65,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3141592653589793F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 63,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.13962634015954636F, 0.0F, -0.13962634015954636F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 0, 83,
                -3.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addBox(legRight02, "EquipSR01", 24, 90, -3.0F, 0.0F, -3.5F, 6.0F, 4.0F, 7.0F, 0.0F, 15.0F, 3.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 63,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.2792526803190927F, 0.0F, 0.13962634015954636F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 83,
                -3.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addMirroredBox(legLeft02, "EquipSL01", 24, 90, -3.0F, 0.0F, -3.5F, 6.0F, 4.0F, 7.0F, 0.0F, 15.0F, 3.0F);
        PartDefinition tail01 = addBox(butt, "Tail01", 63, 36,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F, 0.0F, 7.5F, 1.0F, -0.6981317007977318F, 0.0F, 0.0F);
        PartDefinition tail02 = addBox(tail01, "Tail02", 63, 36,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 8.0F, 0.0F, 0.0F, 7.5F, 0.6981317007977318F, 0.0F, 0.0F);
        addBox(tail02, "Tail03", 63, 36,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, 0.0F, 7.5F, 0.6981317007977318F, 0.0F, 0.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 0, 28,
                -8.5F, 0.0F, -6.3F, 17.0F, 6.0F, 10.0F, 0.0F, 2.3F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(skirt01, "Cloth09", 34, 80,
                -3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F, 0.0F, 0.2F, -6.8F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(skirt01, "EquipS01", 58, 55,
                -5.5F, 0.0F, 0.0F, 11.0F, 9.0F, 1.0F, 0.0F, 0.3F, -7.3F, -0.2792526803190927F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 0, 44,
                -9.0F, 0.0F, -6.0F, 18.0F, 8.0F, 11.0F, 0.0F, 4.0F, -0.6F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(skirt01, "Cloth07", 24, 80,
                0.0F, 0.0F, 0.0F, 3.0F, 8.0F, 1.0F,
                0.5F, 0.5F, -7.0F, -0.17453292519943295F, -0.13962634015954636F, -0.20943951023931953F);
        addBox(skirt01, "Cloth08", 24, 80,
                -3.0F, 0.0F, 0.0F, 3.0F, 8.0F, 1.0F,
                -0.5F, 0.5F, -7.0F, -0.15707963267948966F, -0.10471975511965977F, 0.17453292519943295F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowHead = addEmpty(glowBodyMain, "GlowHead", 0.0F, -11.8F, -1.0F);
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
                this.scale = 1.84F;
                this.offsetY = -0.63F;
                break;
            case 2:
                this.scale = 1.38F;
                this.offsetY = -0.37F;
                break;
            case 1:
                this.scale = 0.92F;
                this.offsetY = 0.16F;
                break;
            default:
                this.scale = 0.46F;
                this.offsetY = 1.81F;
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

        boolean flag = !EmotionHelper.checkModelState(0, state);
        this.EquipE01.visible = !flag; // bow
        this.EquipGlove.visible = !flag; // glove

        flag = !EmotionHelper.checkModelState(1, state);
        this.EquipABase.visible = !flag; // quiver

        flag = !EmotionHelper.checkModelState(2, state);
        this.EquipD01.visible = !flag; // deck

        flag = !EmotionHelper.checkModelState(3, state);
        this.EquipC01.visible = !flag; // water bag

        flag = !EmotionHelper.checkModelState(4, state);
        this.EquipB01.visible = !flag; // armor

        flag = !EmotionHelper.checkModelState(5, state);
        this.EquipS01.visible = !flag; // skirt

        flag = !EmotionHelper.checkModelState(6, state);
        this.Ear01.visible = !flag; // ear+tail
        this.Ear02.visible = !flag;
        this.Tail01.visible = !flag;

        flag = !EmotionHelper.checkModelState(7, state);
        this.EquipSL01.visible = !flag; // shoes
        this.EquipSR01.visible = !flag;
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
        // [PORT] 1.10.2 -> 1.20.1: preserve legacy dead-pose grounding offset.
        this.translateLegacyPose(0F, 0.48F + 0.2F * ent.getScaleLevel(), 0F);


        this.setFaceHungry(ent);

        if (((IShipFloating) ent).getShipDepth() > 0) {
            this.EquipSL01.visible = true;
            this.EquipSR01.visible = true;
        } else {
            this.EquipSL01.visible = false;
            this.EquipSR01.visible = false;
        }

        // 胸部
        this.BoobL.xRot = -0.8F;
        this.BoobR.xRot = -0.8F;
        // Body
        this.Ahoke.yRot = 0.45F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        // hair
        this.Hair01.xRot = 0F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = 0F;
        this.Hair02.zRot = 0F;
        // arm
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft02.xRot = 0F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);

        if (EmotionHelper.checkModelState(3, ent.getStateEmotion(ID.S.State))) {
            this.ArmRight01.zRot += 0.15F;
        }

        // leg
        this.LegLeft01.xRot = -0.9F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = -0.14F;
        this.LegRight01.xRot = -0.9F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = 0.14F;
        // equip
        this.EquipE01.xRot = 0.05F;
        this.setLegacyPartOffsetX(this.EquipE01, 0F);
        this.EquipE02.xRot = -0.4887F;
        this.EquipE05.xRot = 0.4538F;
        this.EquipD02.yRot = 1.6755F;
        this.EquipD02.zRot = 3.1416F;

        // head
        this.Head.xRot = 0.65F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // body
        this.Butt.xRot = -0.2F;
        this.Skirt01.xRot = -0.26F;
        this.Skirt02.xRot = -0.45F;
        // arm
        this.ArmLeft01.xRot = 0.4F;
        this.ArmLeft01.zRot = -0.2618F;
        this.ArmRight01.xRot = 0.4F;
        this.ArmRight01.zRot = 0.2618F;
        // leg
        this.LegLeft02.xRot = 1.2217F;
        this.LegLeft02.yRot = 1.2217F;
        this.LegLeft02.zRot = -1.0472F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0.18F);
        this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0.1635F);
        this.LegRight02.xRot = 1.2217F;
        this.LegRight02.yRot = -1.2217F;
        this.LegRight02.zRot = 1.0472F;
        this.setLegacyPartOffsetX(this.LegRight02, -0.18F);
        this.setLegacyPartOffsetY(this.LegRight02, -0.03F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0.1635F);
        // tail
        this.Tail01.xRot = 0.1F;
        this.Tail02.xRot = 0.15F;
        this.Tail03.xRot = 0.15F;
        // equip
        this.EquipE01.yRot = 1.7F;
        this.EquipE01.zRot = 0.15F;
        this.EquipD02.xRot = 0.2F;
        this.setLegacyPartOffsetY(this.EquipD02, -0.5F);
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleX1 = Mth.cos(f2 * 0.1F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.1F + 0.6F + f * 0.5F);
        float angleX3 = Mth.cos(f2 * 0.1F + 0.9F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;
        float headX;
        float headZ;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.5F - 0.2793F; // LegLeft01
        addk2 = angleAdd2 * 0.5F - 0.1396F; // LegRight01

        if (((IShipFloating) ent).getShipDepth() > 0) {
            this.EquipSL01.visible = true;
            this.EquipSR01.visible = true;
        }

        // head
        this.Head.xRot = f4 * 0.014F + 0.1047F;
        this.Head.yRot = f3 * 0.01F;

        // boob
        this.BoobL.xRot = angleX * 0.06F - 0.8F;
        this.BoobR.xRot = angleX * 0.06F - 0.8F;
        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.45F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.3142F;
        this.Skirt01.xRot = -0.14F;
        this.Skirt02.xRot = -0.0873F;
        this.setLegacyPartOffsetY(this.ClothHR02, 0F);
        this.setLegacyPartOffsetY(this.ClothHR03, 0F);
        // hair
        this.Hair01.xRot = 0F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = 0F;
        this.Hair02.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.21F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.21F;
        this.ArmLeft02.xRot = 0F;
        this.ArmRight01.xRot = angleAdd1 * 0.25F + 0.05F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.21F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);

        int state = ent.getStateEmotion(ID.S.State);
        boolean fbag = EmotionHelper.checkModelState(3, state);
        boolean ftail = EmotionHelper.checkModelState(6, state);

        if (fbag) {
            this.ArmRight01.zRot += 0.15F;
        }

        if (ftail) {
            // tail
            this.Tail01.xRot = angleX1 * 0.5F - 0.7F;
            this.Tail02.xRot = -angleX2 * 0.5F;
            this.Tail03.xRot = -angleX3 * 0.5F;
        }

        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1396F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1396F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);

        // equip
        this.EquipE01.xRot = 0.05F;
        this.EquipE01.yRot = 0F;
        this.EquipE01.zRot = 0F;
        this.setLegacyPartOffsetX(this.EquipE01, 0F);
        this.EquipE02.xRot = -0.4887F;
        this.EquipE05.xRot = 0.4538F;
        this.EquipD01.xRot = 0F;
        this.EquipD02.xRot = -0.05F;
        this.EquipD02.yRot = 1.6755F;
        this.EquipD02.zRot = 3.1416F;
        this.setLegacyPartOffsetY(this.EquipD02, 0F);

        // ear
        float modf2 = f2 % 128F;
        if (modf2 < 6F) {
            // total 3 ticks, loop twice in 6 ticks
            if (modf2 >= 3F)
                modf2 -= 3F;
            float anglef2 = Mth.sin(modf2 * 1.0472F) * 0.25F;
            this.Ear01.zRot = -anglef2 - 0.14F;
            this.Ear02.zRot = anglef2 + 0.14F;
        } else {
            this.Ear01.zRot = -0.14F;
            this.Ear02.zRot = 0.14F;
        }

        if (ent.getIsSprinting() || f1 > 0.1F) { // 奔跑動作
            // hair
            this.Hair01.xRot = angleAdd1 * 0.1F + f1 * 0.75F;
            // arm
            this.ArmLeft01.zRot += f1 * -0.2F;
            this.ArmRight01.zRot += f1 * 0.2F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) { // 潛行, 蹲下動作
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.1F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            this.Butt.xRot = -0.8378F;
            // arm
            this.ArmLeft01.xRot = -0.7F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -0.7F;
            this.ArmRight01.zRot = -0.2618F;
            // equip
            this.EquipD02.xRot = 0.15F;
            this.EquipE01.yRot = 1.3F;
            // tail
            this.Tail01.xRot += 1.3F;
        } // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) { // 騎乘動作
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                setFace(1);
                // head
                this.translateLegacyPose(0F, 0.43F, 0F);
                int nodf2 = (int) f2 % 60;
                this.Head.xRot = 0.4F;
                if (nodf2 < 30) {
                    if (nodf2 < 6) {
                        this.Head.xRot = nodf2 * 0.02F + 0.4F;
                    } else if (nodf2 < 11) {
                        this.Head.xRot = (nodf2 - 5) * 0.03F + 0.5F;
                    } else if (nodf2 < 14) {
                        this.Head.xRot = (nodf2 - 10) * -0.09F + 0.65F;
                    }
                }
                this.Head.yRot = 0F;
                this.Head.zRot = 0F;
                // body
                this.Butt.xRot = -0.2F;
                this.Skirt01.xRot = -0.26F;
                this.Skirt02.xRot = -0.45F;
                // arm
                this.ArmLeft01.xRot = 0.4F;
                this.ArmLeft01.zRot = -0.2618F;
                this.ArmRight01.xRot = 0.4F;
                this.ArmRight01.zRot = 0.2618F;
                // leg
                addk1 = -0.9F;
                addk2 = -0.9F;
                this.LegLeft01.zRot = -0.14F;
                this.LegLeft02.xRot = 1.2217F;
                this.LegLeft02.yRot = 1.2217F;
                this.LegLeft02.zRot = -1.0472F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0.18F);
                this.setLegacyPartOffsetY(this.LegLeft02, -0.03F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.1635F);
                this.LegRight01.zRot = 0.14F;
                this.LegRight02.xRot = 1.2217F;
                this.LegRight02.yRot = -1.2217F;
                this.LegRight02.zRot = 1.0472F;
                this.setLegacyPartOffsetX(this.LegRight02, -0.18F);
                this.setLegacyPartOffsetY(this.LegRight02, -0.03F);
                this.setLegacyPartOffsetZ(this.LegRight02, 0.1635F);
                // tail
                this.Tail01.xRot += 1.7F;
                this.Tail02.xRot += 0.15F;
                this.Tail03.xRot += 0.15F;
                this.Tail01.xRot *= 0.2F;
                this.Tail02.xRot *= 0.2F;
                this.Tail03.xRot *= 0.2F;
                // equip
                this.EquipE01.yRot = 1.7F;
                this.EquipE01.zRot = 0.15F;
                this.EquipD02.xRot = 0.2F;
                this.setLegacyPartOffsetY(this.EquipD02, -0.5F);
            } else {
                // Body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.36F, 0F);

                this.Head.xRot += 0.1047F;
                this.BodyMain.xRot = -0.1396F;
                this.Butt.xRot = 0.1396F;
                // arm
                this.ArmLeft01.xRot = -0.4F;
                this.ArmLeft01.zRot = 0.2618F;
                this.ArmRight01.xRot = -0.4F;
                this.ArmRight01.zRot = -0.2618F;
                // leg
                addk1 = -1.0472F;
                addk2 = -1.0472F;
                this.LegLeft01.yRot = 0.0524F;
                this.LegLeft01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.38F);
                this.LegLeft02.xRot = 2.5831F;
                this.LegLeft02.zRot = 0.0175F;
                this.LegRight01.yRot = -0.0524F;
                this.LegRight01.zRot = 0F;
                this.setLegacyPartOffsetZ(this.LegRight02, 0.38F);
                this.LegRight02.xRot = 2.5831F;
                this.LegRight02.zRot = -0.0175F;
                // tail
                this.Tail01.xRot += 1F;
                this.Tail02.xRot += 0.15F;
                this.Tail03.xRot += 0.15F;
                // equip
                this.EquipE01.yRot = 1.7F;
                this.EquipE01.zRot = -0.2F;
                this.EquipD02.xRot = 0.2F;
                this.setLegacyPartOffsetY(this.EquipD02, -0.5F);
            }
        } // end if sitting

        // 攻擊動作
        if (ent.getAttackTick() > 30) {
            // set start time
            if (ent.getAttackTick() >= 49)
                ent.setAttackTick2(0);
            int tick = ent.getAttackTick2();
            float parTick = f2 - (int) f2 + tick;

            // head
            this.Head.xRot = 0F;
            this.Head.yRot = -1.31F;
            // body
            this.BodyMain.xRot = -0.05F;
            this.BodyMain.yRot = 1.4F;
            this.setLegacyPartOffsetY(this.ClothHR02, -0.17F);
            this.setLegacyPartOffsetY(this.ClothHR03, -0.2F);
            // arm
            this.ArmLeft01.xRot = -1.5708F;
            this.ArmLeft01.yRot = -1.35F;
            this.ArmLeft01.zRot = 0F;
            this.ArmRight01.xRot = 0F;
            this.ArmRight01.yRot = 2.1817F;
            this.ArmRight01.zRot = 1.5708F;
            this.ArmRight02.zRot = -2.44F + 0.15F * parTick; // -2.44~-1.57
            if (this.ArmRight02.zRot > -1.57F)
                this.ArmRight02.zRot = -1.57F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0.31F);
            // leg
            addk1 = -0.35F;
            addk2 = -0.23F;
            this.LegLeft01.zRot = -0.14F;
            this.LegRight01.zRot = 0.14F;
            // equip
            this.EquipE01.visible = true;
            this.EquipD01.xRot = -1.3F;
            this.EquipD02.xRot = -1.5708F;
            this.EquipD02.yRot = -1.15F;
            this.EquipD02.zRot = 1.7453F;
            this.EquipE01.xRot = 0.2618F;
            this.EquipE01.zRot = -0.23F;
            this.setLegacyPartOffsetX(this.EquipE01, -0.15F);
            this.EquipE02.xRot = -0.7F + 0.1F * parTick; // -0.7~-0.49
            if (this.EquipE02.xRot > -0.49F)
                this.EquipE02.xRot = -0.49F;
            this.EquipE05.xRot = 0.7F - 0.1F * parTick; // 0.7~0.45
            if (this.EquipE05.xRot < 0.45F)
                this.EquipE05.xRot = 0.45F;
            if (tick > 5 && tick < 12) {
                this.EquipE01.xRot -= 0.36F * Mth.sin(parTick * 0.2244F);
                this.EquipE01.zRot -= 5F * Mth.sin(parTick * 0.2244F);
            }
            if (tick >= 12) {
                this.EquipE01.xRot = -0.1F;
                this.EquipE01.zRot = -3.3F;
            }

            // save tick
            ent.setAttackTick2(++tick);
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

        // 鬢毛調整
        headX = this.Head.xRot * -0.5F;
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.xRot += headX;
        this.Hair02.xRot += headX * 0.5F;
        this.Hair01.zRot += headZ;
        this.Hair02.zRot += headZ * 0.5F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
