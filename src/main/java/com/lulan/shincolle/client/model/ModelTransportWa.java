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

public class ModelTransportWa extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ap_wa"), "main");

    private final ModelPart BodyMain;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Butt;
    private final ModelPart Head;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart Cloth03;
    private final ModelPart EquipBase;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart LegRight02;
    private final ModelPart LegLeft02;
    private final ModelPart Hair;
    private final ModelPart EquipHeadBase;
    private final ModelPart Ahoke;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmRight02;
    private final ModelPart Cloth04;
    private final ModelPart EquipTubeR01;
    private final ModelPart EquipTubeL01;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBodyMain2;
    private final ModelPart GlowHead;
    private final ModelPart GlowEquipBase;
    private final ModelPart GlowEquipTubeL01;
    private final ModelPart GlowEquipTubeR01;

    public ModelTransportWa(ModelPart root) {
        super();
        this.scale = 0.4F;
        this.offsetY = 2.35F;
        this.BodyMain = root.getChild("BodyMain");
        this.Head = this.BodyMain.getChild("Head");
        this.Butt = this.BodyMain.getChild("Butt");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Cloth03 = this.BodyMain.getChild("Cloth03");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.EquipHeadBase = this.Head.getChild("EquipHeadBase");
        this.Hair = this.Head.getChild("Hair");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.EquipTubeR01 = this.EquipBase.getChild("EquipTubeR01");
        this.EquipTubeL01 = this.EquipBase.getChild("EquipTubeL01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Cloth04 = this.Cloth03.getChild("Cloth04");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowBodyMain2 = root.getChild("GlowBodyMain2");
        this.GlowHead = this.GlowBodyMain.getChild("GlowHead");
        this.GlowEquipBase = this.GlowBodyMain2.getChild("GlowEquipBase");
        this.GlowEquipTubeL01 = this.GlowEquipBase.getChild("GlowEquipTubeL01");
        this.GlowEquipTubeR01 = this.GlowEquipBase.getChild("GlowEquipTubeR01");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.06F, 1.05F, -0.06F};
        this.offsetBlock = new float[] {0.06F, 1.05F, -0.06F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 105,
                -6.5F, -11.0F, -4.0F, 13.0F, 16.0F, 7.0F, 0.0F, -11.0F, -3.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition head = addBox(bodyMain, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -11.8F, -1.0F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition equipHeadBase = addBox(head, "EquipHeadBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -13.8F, 0.0F);
        addBox(equipHeadBase, "EquipHead03", 0, 0,
                -8.0F, 0.0F, -9.0F, 16.0F, 10.0F, 16.0F, 0.0F, -4.3F, -7.0F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipHeadBase, "EquipHead04", 0, 0,
                0.0F, 0.0F, 0.0F, 16.0F, 9.0F, 16.0F,
                0.0F, -5.2F, -2.8F, -0.5009094953223726F, -0.7213445798492564F, 0.34487706019407954F);
        addBox(equipHeadBase, "EquipHead05", 0, 63,
                -7.0F, 0.0F, 0.0F, 14.0F, 5.0F, 6.0F, 0.0F, 7.3F, -12.0F, 0.3141592653589793F, 0.0F, 0.0F);
        addBox(equipHeadBase, "EquipHead06", 0, 0, 0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F);
        addBox(equipHeadBase, "EquipHead02", 0, 0,
                -15.0F, 0.0F, 0.0F, 15.0F, 9.0F, 16.0F,
                -4.0F, -3.0F, -12.0F, 0.0F, 0.3490658503988659F, -0.20943951023931953F);
        addBox(equipHeadBase, "EquipHead01", 0, 0,
                0.0F, 0.0F, 0.0F, 15.0F, 9.0F, 16.0F,
                4.0F, -3.0F, -12.0F, 0.0F, -0.3490658503988659F, 0.20943951023931953F);
        PartDefinition hairMain = addBox(head, "HairMain", 47, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        addBox(hairMain, "Hair01", 0, 32,
                -7.5F, 0.0F, 0.0F, 15.0F, 9.0F, 9.0F, 0.0F, 7.2F, 1.1F, 0.08726646259971647F, 0.0F, 0.0F);
        addBox(hairMain, "ClothHead", 48, 0,
                -8.0F, 0.0F, 0.0F, 16.0F, 10.0F, 6.0F, 0.0F, -1.1F, 1.5F, -0.06981317007977318F, 0.0F, 0.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 81, -8.0F, -8.0F, -7.4F, 16.0F, 12.0F, 8.0F, 0.0F, -7.5F, 0.4F);
        addBox(hair, "HairU01", 50, 45, -8.5F, 0.0F, 0.0F, 17.0F, 14.0F, 7.0F, 0.0F, -6.0F, -6.5F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -12.0F, -6.5F, 0.0F, 12.0F, 12.0F, 0.0F, -7.0F, -4.5F, 1.2F, 0.6981317007977318F, 0.0F);
        addMirroredBox(bodyMain, "Cloth01b", 96, 19,
                -4.0F, 0.0F, -4.0F, 8.0F, 14.0F, 8.0F,
                -5.6F, -11.6F, -0.6F, 0.03490658503988659F, 0.0F, -0.08726646259971647F);
        PartDefinition butt = addBox(bodyMain, "Butt", 52, 66,
                -7.5F, 0.0F, -5.7F, 15.0F, 7.0F, 8.0F, 0.0F, 3.0F, 1.3F, 0.3141592653589793F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 83,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                4.4F, 5.5F, -2.6F, -0.24434609527920614F, 0.0F, 0.10471975511965977F);
        addMirroredBox(legLeft01, "LegLeft02", 0, 83, 0.0F, 0.0F, 0.0F, 6.0F, 13.0F, 6.0F, -3.0F, 12.0F, -3.0F);
        addBox(legLeft01, "ClothLeg", 30, 78, -3.5F, 0.0F, -3.5F, 7.0F, 4.0F, 7.0F, 0.0F, 4.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 83,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                -4.4F, 5.5F, -2.6F, -0.13962634015954636F, 0.0F, -0.10471975511965977F);
        addBox(legRight01, "LegRight02", 0, 83, -6.0F, 0.0F, 0.0F, 6.0F, 13.0F, 6.0F, 3.0F, 12.0F, -3.0F);
        addBox(bodyMain, "Cloth01a", 96, 19,
                -4.0F, 0.0F, -4.0F, 8.0F, 14.0F, 8.0F,
                5.6F, -11.6F, -0.6F, 0.03490658503988659F, 0.0F, 0.08726646259971647F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -4.5F, 7.5F, 0.05235987755982988F, 0.0F, 0.0F);
        addMirroredBox(equipBase, "EquipBack01t", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 6.0F, 0.0F, -10.0F, 32.0F);
        addBox(equipBase, "EquipBack01m", 21, 6, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, 16.0F, -10.0F, 16.0F);
        addBox(equipBase, "EquipBack01v", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 6.0F, -10.0F, 0.0F, 32.0F);
        addBox(equipBase, "EquipBack01j", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, -16.0F, -16.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01q", 0, 0, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, -22.0F, 0.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01x", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, 0.0F, -22.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01zb", 0, 14, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, -10.0F, 16.0F, 6.0F);
        addBox(equipBase, "EquipBack01n", 0, 0, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, 16.0F, 0.0F, 16.0F);
        addBox(equipBase, "EquipBack01a", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 0.0F, -16.0F, 0.0F);
        addBox(equipBase, "EquipBack01p", 7, 6, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, -22.0F, -10.0F, 6.0F);
        addMirroredBox(equipBase, "EquipBack01i", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, -16.0F, 0.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01d", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, -16.0F, 0.0F, 0.0F);
        addMirroredBox(equipBase, "EquipBack01w", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, 0.0F, -22.0F, 6.0F);
        addBox(equipBase, "EquipBack01o", 26, 12, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, -22.0F, 0.0F, 6.0F);
        PartDefinition equipTubeR01 = addBox(equipBase, "EquipTubeR01", 0, 0,
                -4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F,
                -18.0F, 3.0F, 28.0F, -0.3490658503988659F, 0.13962634015954636F, 0.13962634015954636F);
        addBox(equipTubeR01, "EquipTubeR02", 10, 0,
                -4.5F, 0.0F, -8.5F, 9.0F, 16.0F, 9.0F, 0.0F, 16.0F, 4.0F, -0.9560913642424937F, 0.0F, 0.0F);
        addBox(equipBase, "EquipBack01g", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 0.0F, 0.0F, 16.0F);
        PartDefinition equipTubeL01 = addBox(equipBase, "EquipTubeL01", 0, 0,
                -4.0F, 0.0F, -4.0F, 8.0F, 16.0F, 8.0F,
                18.0F, 3.0F, 28.0F, -0.3490658503988659F, -0.13962634015954636F, -0.13962634015954636F);
        addBox(equipTubeL01, "EquipTubeL02", 12, 0,
                -4.5F, 0.0F, -8.5F, 9.0F, 16.0F, 9.0F, 0.0F, 16.0F, 4.0F, -0.9560913642424937F, 0.0F, 0.0F);
        addMirroredBox(equipBase, "EquipBack01zc", 7, 13, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, -10.0F, 16.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01b", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, -16.0F, -16.0F, 0.0F);
        addMirroredBox(equipBase, "EquipBack01e", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 16.0F, 4.0F, -10.0F, -6.0F, -4.0F);
        addMirroredBox(equipBase, "EquipBack01h", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 0.0F, -16.0F, 16.0F);
        addMirroredBox(equipBase, "EquipBack01s", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 6.0F, 0.0F, 0.0F, 32.0F);
        addMirroredBox(equipBase, "EquipBack01r", 0, 0, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, -22.0F, -10.0F, 16.0F);
        addBox(equipBase, "EquipBack01f", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 16.0F, 4.0F, 0.0F, -6.0F, -4.0F);
        addMirroredBox(equipBase, "EquipBack01k", 0, 0, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, 16.0F, 0.0F, 6.0F);
        addMirroredBox(equipBase, "EquipBack01l", 0, 11, 0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 10.0F, 16.0F, -10.0F, 6.0F);
        addBox(equipBase, "EquipBack01za", 0, 16, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, 0.0F, 16.0F, 6.0F);
        addBox(equipBase, "EquipBack01z", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, -10.0F, -22.0F, 6.0F);
        addBox(equipBase, "EquipBack01zd", 0, 6, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, 0.0F, 16.0F, 16.0F);
        addBox(equipBase, "EquipBack01u", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 6.0F, -10.0F, -10.0F, 32.0F);
        addBox(equipBase, "EquipBack01y", 0, 0, 0.0F, 0.0F, 0.0F, 10.0F, 6.0F, 10.0F, -10.0F, -22.0F, 16.0F);
        addBox(equipBase, "EquipBack01c", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 16.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 2, 84,
                -2.0F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F, 7.8F, -9.7F, -0.7F, 0.0F, 0.0F, -0.20943951023931953F);
        addMirroredBox(armLeft01, "ArmLeft02", 2, 84, -5.0F, 0.0F, -5.0F, 5.0F, 11.0F, 5.0F, 3.0F, 10.0F, 2.5F);
        PartDefinition cloth03 = addBox(bodyMain, "Cloth03", 58, 32,
                -7.0F, 0.0F, -4.7F, 14.0F, 4.0F, 9.0F,
                0.2F, 1.3F, -0.5F, 0.17453292519943295F, 0.0F, 0.08726646259971647F);
        addBox(cloth03, "Cloth00b", 19, 79,
                -7.0F, -2.0F, 0.0F, 7.0F, 4.0F, 2.0F,
                0.0F, 0.5F, 3.3F, -0.20943951023931953F, 0.2617993877991494F, 0.17453292519943295F);
        addBox(cloth03, "Cloth04", 70, 21,
                -6.5F, 0.0F, 0.0F, 13.0F, 11.0F, 0.0F,
                0.0F, 2.5F, -4.7F, -0.20943951023931953F, 0.0F, -0.08726646259971647F);
        addBox(cloth03, "Cloth00d", 88, 101,
                -2.5F, 0.0F, 0.0F, 5.0F, 12.0F, 0.0F,
                -0.8F, 1.0F, 4.5F, 0.3490658503988659F, -0.13962634015954636F, 0.3141592653589793F);
        addMirroredBox(cloth03, "Cloth00a", 19, 79,
                0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 2.0F,
                0.5F, 0.5F, 3.5F, -0.091106186954104F, -0.2617993877991494F, -0.17453292519943295F);
        addMirroredBox(cloth03, "Cloth00c", 88, 101,
                -2.5F, 0.0F, 0.0F, 5.0F, 12.0F, 0.0F,
                1.3F, 1.0F, 4.5F, 0.3141592653589793F, 0.13962634015954636F, -0.3490658503988659F);
        PartDefinition boobL = addMirroredBox(bodyMain, "BoobL", 33, 101,
                -3.0F, 0.0F, 0.0F, 6.0F, 5.0F, 5.0F, 4.1F, -8.5F, -3.7F, -0.6981317007977318F, 0.0785F, 0.0785F);
        addBox(boobL, "Cloth2a", 26, 89,
                0.0F, 0.0F, 0.0F, 5.0F, 6.0F, 6.0F, -1.2F, -0.5F, -0.7F, 0.0F, -0.0785F, -0.0785F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 2, 84,
                -3.0F, -1.0F, -2.5F, 5.0F, 11.0F, 5.0F,
                -7.8F, -9.7F, -0.7F, 0.20943951023931953F, 0.0F, 0.20943951023931953F);
        addBox(armRight01, "ArmRight02", 2, 84, 0.0F, 0.0F, -5.0F, 5.0F, 11.0F, 5.0F, -3.0F, 10.0F, 2.5F);
        PartDefinition boobR = addBox(bodyMain, "BoobR", 33, 101,
                -3.0F, 0.0F, 0.0F, 6.0F, 5.0F, 5.0F, -4.1F, -8.5F, -3.7F, -0.6981317007977318F, -0.0785F, -0.0785F);
        addMirroredBox(boobR, "Cloth2b", 26, 89,
                -5.0F, 0.0F, 0.0F, 5.0F, 6.0F, 6.0F, 1.2F, -0.5F, -0.7F, 0.0F, 0.0785F, 0.0785F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -11.0F, -3.0F);
        PartDefinition glowHead = addEmpty(glowBodyMain, "GlowHead", 0.0F, -11.8F, -1.0F);
        addDefaultFaceParts(glowHead);
        PartDefinition glowBodyMain2 = addEmpty(partdefinition, "GlowBodyMain2", 0.0F, -11.0F, -3.0F);
        PartDefinition glowEquipBase = addEmpty(glowBodyMain2, "GlowEquipBase", 0.0F, -4.5F, 7.5F);
        PartDefinition glowEquipTubeL01 = addEmpty(glowEquipBase, "GlowEquipTubeL01", 18.0F, 3.0F, 28.0F);
        PartDefinition glowEquipTubeL02 = addEmpty(glowEquipTubeL01, "GlowEquipTubeL02", 0.0F, 16.0F, 4.0F);
        addBox(glowEquipTubeL02, "EquipTubeL03", 92, 0, -4.5F, 0.0F, -4.5F, 9.0F, 3.0F, 9.0F, 0.0F, 16.1F, -4.0F);
        PartDefinition glowEquipTubeR01 = addEmpty(glowEquipBase, "GlowEquipTubeR01", -18.0F, 3.0F, 28.0F);
        PartDefinition glowEquipTubeR02 = addEmpty(glowEquipTubeR01, "GlowEquipTubeR02", 0.0F, 16.0F, 4.0F);
        addBox(glowEquipTubeR02, "EquipTubeR03", 92, 0, -4.5F, 0.0F, -4.5F, 9.0F, 3.0F, 9.0F, 0.0F, 16.1F, -4.0F);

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

        boolean flag = !EmotionHelper.checkModelState(0, state); // equip
        this.EquipBase.visible = !flag;
        this.GlowEquipBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(1, state); // leg

        if (flag) {
            this.EquipBase.visible = true;
            this.GlowEquipBase.visible = true;
            this.LegLeft01.visible = false;
            this.LegRight01.visible = false;
        } else {
            this.LegLeft01.visible = true;
            this.LegRight01.visible = true;
        }

        flag = !EmotionHelper.checkModelState(2, state); // hat
        this.EquipHeadBase.visible = !flag;
        this.Ahoke.visible = flag; // Ahoke: visible when hat state OFF (original: isHidden = !flag)
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowBodyMain2.xRot = this.BodyMain.xRot;
        this.GlowBodyMain2.yRot = this.BodyMain.yRot;
        this.GlowBodyMain2.zRot = this.BodyMain.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
        this.GlowEquipBase.xRot = this.EquipBase.xRot;
        this.GlowEquipBase.yRot = this.EquipBase.yRot;
        this.GlowEquipBase.zRot = this.EquipBase.zRot;
        this.setLegacyPartOffsetY(this.GlowEquipBase, getLegacyPartOffsetY(this.EquipBase));
        this.setLegacyPartOffsetZ(this.GlowEquipBase, getLegacyPartOffsetZ(this.EquipBase));
        this.GlowEquipTubeL01.xRot = this.EquipTubeL01.xRot;
        this.GlowEquipTubeL01.yRot = this.EquipTubeL01.yRot;
        this.GlowEquipTubeL01.zRot = this.EquipTubeL01.zRot;
        this.GlowEquipTubeR01.xRot = this.EquipTubeR01.xRot;
        this.GlowEquipTubeR01.yRot = this.EquipTubeR01.yRot;
        this.GlowEquipTubeR01.zRot = this.EquipTubeR01.zRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.12F, 0F);

        this.setFaceHungry(ent);

        // 頭部
        this.Head.xRot = 0.3F;
        this.Head.yRot = 0F;
        // 胸部
        this.BoobL.xRot = -0.75F;
        this.BoobR.xRot = -0.75F;
        // Body
        this.Ahoke.yRot = 0.7F;
        this.BodyMain.xRot = 2.8F;
        this.Cloth03.xRot = 0.17F;
        this.Cloth04.xRot = -0.8F;
        this.Butt.xRot = -1.1F;
        this.setLegacyPartOffsetZ(this.Butt, 0.1F);
        // arm
        this.ArmLeft01.xRot = -0.35F;
        this.ArmLeft01.zRot = -2.6F;
        this.ArmRight01.xRot = -0.35F;
        this.ArmRight01.zRot = 2.6F;
        // leg
        this.LegLeft01.xRot = -0.24F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1047F;
        this.LegRight01.xRot = -0.14F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1047F;
        // equip
        this.EquipBase.visible = true;
        this.setLegacyPartOffsetY(this.EquipBase, 0.45F);
        this.setLegacyPartOffsetZ(this.EquipBase, -0.85F);
        this.EquipBase.xRot = -3.1F;
        this.EquipTubeL01.xRot = -0.3F;
        this.EquipTubeR01.xRot = -0.3F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.5F - 0.24F; // LegLeft01
        addk2 = angleAdd2 * 0.5F - 0.14F; // LegRight01

        // 頭部
        this.Head.xRot = f4 * 0.014F + 0.1047F;
        this.Head.yRot = f3 * 0.01F;
        // 胸部
        this.BoobL.xRot = angleX * 0.05F - 0.75F;
        this.BoobR.xRot = angleX * 0.05F - 0.75F;
        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.7F;
        this.BodyMain.xRot = -0.1047F;
        this.Butt.xRot = 0.3142F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        this.Cloth03.xRot = 0.1745F;
        this.Cloth04.xRot = angleX * 0.05F - 0.15F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.21F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.21F;
        this.ArmRight01.xRot = angleAdd1 * 0.25F + 0.05F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.21F;
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1047F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1047F;
        // equip
        this.EquipBase.xRot = 0.05236F;
        this.setLegacyPartOffsetY(this.EquipBase, 0F);
        this.setLegacyPartOffsetZ(this.EquipBase, 0F);
        this.EquipTubeL01.xRot = angleX * 0.08F - 0.35F;
        this.EquipTubeR01.xRot = -angleX * 0.08F - 0.35F;

        boolean hideLeg = !EmotionHelper.checkModelState(1, ent.getStateEmotion(ID.S.State));

        // fly mode
        if (hideLeg) {
            // body
            this.Cloth04.xRot += 0.23F;
            this.Butt.xRot = 0.7F;
            this.setLegacyPartOffsetY(this.Butt, -0.1F);
            this.setLegacyPartOffsetZ(this.Butt, -0.05F);
            // arm
            this.ArmLeft01.xRot += 0.2F;
            this.ArmLeft01.zRot -= 0.3F;
            this.ArmRight01.xRot += 0.2F;
            this.ArmRight01.zRot += 0.3F;
            // equip
            this.EquipBase.xRot = -0.4F;
            this.EquipTubeL01.xRot += 0.35F;
            this.EquipTubeR01.xRot += 0.35F;
        }

        if (ent.getIsSprinting() || f1 > 0.9F) { // 奔跑動作
            // head
            this.Head.xRot -= 0.2F;
            // body
            this.BodyMain.xRot = 0.35F;
            this.Cloth04.xRot -= 0.4F;
            // arm
            this.ArmLeft01.zRot -= 0.2F + f1 * 0.25F;
            this.ArmRight01.zRot += 0.2F + f1 * 0.25F;
            // leg
            addk1 -= 0.45F;
            addk2 -= 0.45F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) {
            // 潛行, 蹲下動作
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.05F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            if (hideLeg) {
                this.Butt.xRot = 0.8F;
            } else {
                this.Butt.xRot = -0.8378F;
            }
            this.Cloth03.xRot -= 0.7F;
            this.Cloth04.xRot -= 0.45F;
            // arm
            this.ArmLeft01.xRot = -0.7F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -0.7F;
            this.ArmRight01.zRot = -0.2618F;
        } // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) { // 騎乘動作
            float ax = Mth.cos(f2 * 0.5F) * 0.5F;

            // fly mode
            if (hideLeg) {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.54F, 0F);

                    setFace(3);

                    // body
                    this.Head.xRot = -0.9F;
                    this.Head.yRot = 0F;
                    this.Head.zRot = 0F;
                    this.Ahoke.yRot = 0.5236F;
                    this.BodyMain.xRot = 1.4835F;
                    // arm
                    this.ArmLeft01.xRot = ax + 0.25F;
                    this.ArmLeft01.zRot = -2.3F;
                    this.ArmRight01.xRot = -ax + 0.25F;
                    this.ArmRight01.zRot = 2.3F;
                    // leg
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = 0.03F;
                    this.LegRight01.yRot = 0F;
                    this.LegRight01.zRot = -0.03F;
                } else {
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, -0.17F, 0F);

                    setFace(1);

                    // body
                    this.Head.xRot = -0.7F;
                    this.Head.yRot = 0F;
                    this.Head.zRot = 0F;
                    this.Ahoke.yRot = 0.5236F;
                    this.BodyMain.xRot = -1.7453F;
                    this.Cloth04.xRot = 0.4F;
                    // arm
                    this.ArmLeft01.xRot = 0.85F;
                    this.ArmLeft01.zRot = -2.3F;
                    this.ArmRight01.xRot = 0.85F;
                    this.ArmRight01.zRot = 2.3F;
                    // leg
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = 0.03F;
                    this.LegRight01.yRot = 0F;
                    this.LegRight01.zRot = -0.03F;
                    // equip
                    this.EquipTubeL01.xRot = 1.3F;
                    this.EquipTubeR01.xRot = 1.3F;
                }
            } else {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    this.translateLegacyPose(0F, 0.53F, 0F);
                    setFace(3);

                    // body
                    this.Head.xRot = -0.7F;
                    this.Head.yRot = 0F;
                    this.Head.zRot = 0F;
                    this.Ahoke.yRot = 0.5236F;
                    this.BodyMain.xRot = 1.4835F;
                    // arm
                    this.ArmLeft01.xRot = ax + 0.25F;
                    this.ArmLeft01.zRot = -2.3F;
                    this.ArmRight01.xRot = -ax + 0.25F;
                    this.ArmRight01.zRot = 2.3F;
                    // leg
                    addk1 = -ax + 0.2F;
                    addk2 = ax + 0.2F;
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = 0.03F;
                    this.LegRight01.yRot = 0F;
                    this.LegRight01.zRot = -0.03F;
                } else {
                    // body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.42F, 0F);

                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.5236F;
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
                    this.EquipBase.xRot = -0.4F;
                    this.EquipTubeL01.xRot = 0.9F;
                    this.EquipTubeR01.xRot = 0.9F;
                }
            }
        } // end if sitting

        // 攻擊動作
        if (ent.getAttackTick() > 40) {
            // Body
            this.translateLegacyPose(0F, 0.08F, 0F);
            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.7F;
            this.Butt.xRot = -0.8378F;
            this.Cloth03.xRot -= 0.7F;
            this.Cloth04.xRot -= 1.1F;
            // arm
            this.ArmLeft01.xRot = -0.9F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmRight01.xRot = -1.9F;
            this.ArmRight01.zRot = -0.2618F;
            // equip
            this.EquipBase.xRot = -1.4F;
            // leg
            addk1 -= 0.7F;
            addk2 -= 0.7F;
        }

        // swing arm
        float f6 = ent.getSwingTime(f2 % 1F);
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
}
