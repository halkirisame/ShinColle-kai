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

public class ModelMidwayHime extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "midway_hime"), "main");

    public boolean renderTako;
    public float takoyakiHeight;

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Butt;
    private final ModelPart ArmRight01;
    private final ModelPart ArmLeft01;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart EquipSR01;
    private final ModelPart EquipSR01b;
    private final ModelPart EquipSR01c;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart HairR01;
    private final ModelPart HairL01;
    private final ModelPart HairR02;
    private final ModelPart HairL02;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft02;
    private final ModelPart Skirt02;
    private final ModelPart Skirt03;
    private final ModelPart LegRight02;
    private final ModelPart ArmRight02;
    private final ModelPart ArmLeft02;
    private final ModelPart Collar01;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBodyMain2;
    private final ModelPart GlowBodyMain2a;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;

    public ModelMidwayHime(ModelPart root) {
        super();
        this.scale = 0.48F;
        this.offsetY = 1.62F;
        this.BodyMain = root.getChild("BodyMain");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Head = this.Neck.getChild("Head");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.Hair = this.Head.getChild("Hair");
        this.HairMain = this.Head.getChild("HairMain");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Skirt03 = this.Skirt02.getChild("Skirt03");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.Hair03 = this.Hair02.getChild("Hair03");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowBodyMain2 = root.getChild("GlowBodyMain2");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowBodyMain2a = this.GlowBodyMain2.getChild("GlowBodyMain2a");
        this.EquipSR01 = this.GlowBodyMain2a.getChild("EquipSR01");
        this.EquipSR01b = this.GlowBodyMain2a.getChild("EquipSR01b");
        this.EquipSR01c = this.GlowBodyMain2a.getChild("EquipSR01c");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);

        // Horn parts

        // Collar parts
        this.Collar01 = this.GlowNeck.getChild("Collar01");

        // Equipment chain parts
        this.offsetItem = new float[] {0.08F, 1.02F, -0.07F};
        this.offsetBlock = new float[] {0.08F, 1.02F, -0.07F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition armRight01 = addMirroredBox(bodyMain, "ArmRight01", 24, 71,
                -3.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                -7.8F, -9.3F, -0.7F, -0.08726646259971647F, 0.0F, 0.2617993877991494F);
        PartDefinition armRight02 = addMirroredBox(armRight01, "ArmRight02", 24, 54,
                0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 11.0F, 2.5F);
        PartDefinition armRight02a = addMirroredBox(armRight02, "ArmRight02a", 75, 47,
                -3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, 2.5F, 3.0F, -2.5F, 0.05235987755982988F, 0.0F, 0.0F);
        addMirroredBox(armRight02a, "ArmRight02b", 78, 37, -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 1.9F, 0.2F);
        addMirroredBox(bodyMain, "BoobL", 0, 35,
                -3.5F, 0.0F, 0.0F, 7.0F, 6.0F, 6.0F,
                3.4F, -8.5F, -3.7F, -0.8726646259971648F, -0.08726646259971647F, -0.06981317007977318F);
        PartDefinition armLeft01 = addBox(bodyMain, "ArmLeft01", 24, 71,
                -2.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.3490658503988659F, 0.0F, -0.2617993877991494F);
        PartDefinition armLeft02 = addBox(armLeft01, "ArmLeft02", 24, 54,
                -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 11.0F, 2.5F);
        PartDefinition armLeft02a = addBox(armLeft02, "ArmLeft02a", 75, 47,
                -3.0F, 0.0F, -3.0F, 6.0F, 2.0F, 6.0F, -2.5F, 3.0F, -2.5F, 0.05235987755982988F, 0.0F, 0.0F);
        addBox(armLeft02a, "ArmLeft02b", 78, 37, -3.5F, 0.0F, -3.5F, 7.0F, 3.0F, 7.0F, 0.0F, 1.9F, 0.2F);
        addBox(bodyMain, "BoobR", 0, 35,
                -3.5F, 0.0F, 0.0F, 7.0F, 6.0F, 6.0F,
                -3.5F, -8.5F, -3.8F, -0.8726646259971648F, 0.08726646259971647F, 0.06981317007977318F);
        PartDefinition neck = addBox(bodyMain, "Neck", 24, 80,
                -2.5F, -3.0F, -2.9F, 5.0F, 3.0F, 5.0F, 0.0F, -10.3F, 0.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -0.8F, -0.7F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.4F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.1F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 0, 10,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                7.0F, 3.0F, -5.5F, -0.19198621771937624F, -0.17453292519943295F, -0.08726646259971647F);
        addBox(hairL01, "HairL02", 0, 10,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.0F, 10.0F, 0.0F, 0.17453292519943295F, 0.0F, 0.08726646259971647F);
        addBox(hair, "Ahoke", 106, 31,
                0.0F, -6.0F, -10.5F, 0.0F, 11.0F, 11.0F,
                -0.5F, -7.0F, -6.0F, 0.20943951023931953F, 0.6981317007977318F, 0.0F);
        addBox(hair, "HairU01", 52, 56, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.0F, -7.0F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 0, 10,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                -7.0F, 3.0F, -5.5F, -0.19198621771937624F, 0.17453292519943295F, 0.08726646259971647F);
        addMirroredBox(hairR01, "HairR02", 0, 10,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.2F, 10.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.05235987755982988F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 14, 0,
                -7.5F, 0.0F, 0.0F, 15.0F, 17.0F, 9.0F, 0.0F, 9.0F, 1.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair02 = addBox(hair01, "Hair02", 62, 0,
                -8.0F, 0.0F, -5.0F, 16.0F, 16.0F, 8.0F, 0.0F, 13.5F, 5.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(hair02, "Hair03", 26, 28,
                -8.0F, 0.0F, -4.5F, 16.0F, 15.0F, 7.0F, 0.0F, 12.5F, -0.1F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 88,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(butt, "LegRight01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.08726646259971647F, 0.0F, -0.08726646259971647F);
        addMirroredBox(legRight01, "LegRight02", 0, 47, 0.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, -3.0F, 14.0F, -3.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 128, 0,
                -8.5F, 0.0F, -8.5F, 17.0F, 6.0F, 11.0F, 0.0F, 3.0F, 1.5F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition skirt02 = addBox(skirt01, "Skirt02", 128, 17,
                -10.5F, 0.0F, -6.5F, 21.0F, 6.0F, 13.0F, 0.0F, 4.5F, -2.7F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(skirt02, "Skirt03", 128, 37,
                -13.0F, 0.0F, -7.5F, 26.0F, 6.0F, 15.0F, 0.0F, 4.5F, 0.3F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.2792526803190927F, 0.0F, 0.08726646259971647F);
        addBox(legLeft01, "LegLeft02", 0, 47, -6.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 3.0F, 14.0F, -3.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.3F, 0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -0.8F, -0.7F);
        addDefaultFaceParts(glowHead);

        // Horn glow parts - left horn chain
        PartDefinition glowHeadHL = addMirroredBox(glowHead, "HeadHL", 40, 104,
                0.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                6.4F, -10.6F, 0.8F, -0.7853981633974483F, -0.17453292519943295F, -0.3839724354387525F);
        PartDefinition glowHeadHL2 = addBox(glowHeadHL, "HeadHL2", 0, 0,
                0.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, 3.0F, 0.0F, 0.0F);
        addBox(glowHeadHL2, "HeadHL3", 44, 70, 0.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, 1.0F, 0.0F, 0.0F);

        // Horn glow parts - right horn chain
        PartDefinition glowHeadHR = addBox(glowHead, "HeadHR", 40, 104,
                -3.0F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F,
                -6.4F, -10.6F, 0.8F, -0.7853981633974483F, 0.17453292519943295F, 0.3839724354387525F);
        PartDefinition glowHeadHR2 = addBox(glowHeadHR, "HeadHR2", 0, 0,
                -1.0F, -2.0F, -2.0F, 1.0F, 4.0F, 4.0F, -3.0F, 0.0F, 0.0F);
        addBox(glowHeadHR2, "HeadHR3", 44, 70, -1.0F, -1.5F, -1.5F, 1.0F, 3.0F, 3.0F, -1.0F, 0.0F, 0.0F);

        // Collar glow parts on GlowNeck
        PartDefinition collar01 = addBox(glowNeck, "Collar01", 66, 25,
                -6.0F, -2.0F, -4.0F, 12.0F, 2.0F, 8.0F, 0.0F, 1.9F, -1.2F, 0.035F, 0.0F, 0.0F);
        PartDefinition collar02 = addBox(collar01, "Collar02", 128, 60,
                -7.0F, -1.5F, -5.7F, 14.0F, 3.0F, 11.0F, 0.0F, -2.5F, -1.0F);

        // Collar03a parts on Collar02
        PartDefinition collar03a1 = addMirroredBox(collar02, "Collar03a1", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                1.3F, 0.6F, -3.5F, -1.8325957145940461F, -0.12217304763960307F, 0.03490658503988659F);
        PartDefinition collar03a2 = addBox(collar02, "Collar03a2", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                -1.3F, 0.6F, -3.5F, -1.8325957145940461F, 0.12217304763960307F, -0.03490658503988659F);
        PartDefinition collar03a3 = addBox(collar02, "Collar03a3", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                4.3F, 0.5F, -3.5F, -2.007128639793479F, -0.20943951023931953F, 0.06981317007977318F);
        PartDefinition collar03a3_1 = addMirroredBox(collar02, "Collar03a3_1", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                -4.3F, 0.5F, -3.5F, -2.007128639793479F, 0.20943951023931953F, -0.06981317007977318F);
        PartDefinition collar03a4 = addBox(collar02, "Collar03a4", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                5.0F, 0.2F, -2.1F, -1.6580627893946132F, -0.8028514559173915F, -0.08726646259971647F);
        PartDefinition collar03a5 = addMirroredBox(collar02, "Collar03a5", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                4.6F, 0.1F, -1.3F, -1.7453292519943295F, -1.4311699866353502F, 0.0F);
        PartDefinition collar03a6 = addBox(collar02, "Collar03a6", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                4.6F, 0.1F, 1.7F, -1.7453292519943295F, -1.605702911834783F, 0.0F);
        PartDefinition collar03a7 = addBox(collar02, "Collar03a7", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                5.4F, 0.1F, 2.7F, -1.7453292519943295F, -2.2689280275926285F, 0.0F);
        PartDefinition collar03a8 = addMirroredBox(collar02, "Collar03a8", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                3.5F, 0.2F, 3.4F, -1.7453292519943295F, -2.6179938779914944F, 0.05235987755982988F);
        PartDefinition collar03a9 = addBox(collar02, "Collar03a9", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                1.4F, 0.4F, 2.6F, -1.7453292519943295F, -3.036872898470133F, 0.05235987755982988F);
        PartDefinition collar03a10 = addMirroredBox(collar02, "Collar03a10", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                -1.4F, 0.4F, 2.6F, -1.7453292519943295F, 3.036872898470133F, -0.05235987755982988F);
        PartDefinition collar03a11 = addBox(collar02, "Collar03a11", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                -3.5F, 0.2F, 3.4F, -1.7453292519943295F, 2.6179938779914944F, -0.05235987755982988F);
        PartDefinition collar03a12 = addMirroredBox(collar02, "Collar03a12", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                -5.4F, 0.1F, 2.7F, -1.7453292519943295F, 2.2689280275926285F, 0.0F);
        PartDefinition collar03a13 = addMirroredBox(collar02, "Collar03a13", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F,
                -4.6F, 0.1F, 1.7F, -1.7453292519943295F, 1.605702911834783F, 0.0F);
        PartDefinition collar03a14 = addBox(collar02, "Collar03a14", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                -4.6F, 0.1F, -1.3F, -1.7453292519943295F, 1.4311699866353502F, 0.0F);
        PartDefinition collar03a15 = addMirroredBox(collar02, "Collar03a15", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F,
                -5.0F, 0.2F, -2.1F, -1.6580627893946132F, 0.8028514559173915F, 0.08726646259971647F);

        // Collar03b parts on their respective Collar03a parents
        addMirroredBox(collar03a1, "Collar03b1", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(collar03a2, "Collar03b2", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(collar03a3, "Collar03b3", 0, 0,
                -1.0F, 0.0F, -2.0F, 2.0F, 4.0F, 2.0F, 0.0F, 5.0F, 1.5F, -0.9599310885968813F, 0.0F, 0.0F);
        addMirroredBox(collar03a3_1, "Collar03b3_1", 0, 0,
                -1.0F, 0.0F, -2.0F, 2.0F, 4.0F, 2.0F, 0.0F, 5.0F, 1.5F, -0.9599310885968813F, 0.0F, 0.0F);
        addBox(collar03a4, "Collar03b4", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        addMirroredBox(collar03a5, "Collar03b5", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        addBox(collar03a6, "Collar03b6", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 6.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.9948376736367678F, 0.0F, 0.0F);
        addBox(collar03a7, "Collar03b7", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        addMirroredBox(collar03a8, "Collar03b8", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.767944870877505F, 0.0F, 0.0F);
        addBox(collar03a9, "Collar03b9", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.6981317007977318F, 0.0F, 0.0F);
        addMirroredBox(collar03a10, "Collar03b10", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.6981317007977318F, 0.0F, 0.0F);
        addBox(collar03a11, "Collar03b11", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.767944870877505F, 0.0F, 0.0F);
        addMirroredBox(collar03a12, "Collar03b12", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 4.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        addMirroredBox(collar03a13, "Collar03b13", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 6.0F, 3.0F, 0.0F, 5.0F, 1.5F, -0.9948376736367678F, 0.0F, 0.0F);
        addBox(collar03a14, "Collar03b14", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        addMirroredBox(collar03a15, "Collar03b15", 0, 0,
                -1.5F, 0.0F, -3.0F, 3.0F, 3.0F, 3.0F, 0.0F, 4.0F, 1.5F, -0.8377580409572781F, 0.0F, 0.0F);
        PartDefinition glowBodyMain2 = addEmpty(partdefinition, "GlowBodyMain2", 0.0F, -15.0F, 0.0F);
        PartDefinition glowBodyMain2a = addEmpty(glowBodyMain2, "GlowBodyMain2a", 10.0F, -14.0F, -39.0F);
        PartDefinition equipSR01 = addBox(glowBodyMain2a, "EquipSR01", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 40.0F, -11.0F, 13.0F, 0.0F, 0.5236F, 1.5708F);
        PartDefinition equipSR02 = addBox(equipSR01, "EquipSR02", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR03 = addBox(equipSR02, "EquipSR03", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR04 = addBox(equipSR03, "EquipSR04", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        addBox(equipSR04, "EquipSR05", 108, 25, -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR01b = addBox(glowBodyMain2a, "EquipSR01b", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, -33.0F, -9.0F, 13.7F, -0.5918F, -0.3665F, -0.5918F);
        PartDefinition equipSR02b = addBox(equipSR01b, "EquipSR02b", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR03b = addBox(equipSR02b, "EquipSR03b", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        addBox(equipSR03b, "EquipSR04b", 108, 25, -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR01c = addBox(glowBodyMain2a, "EquipSR01c", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, -12.0F, 30.0F, -19.0F, 0.5585F, -0.3491F, -2.5307F);
        PartDefinition equipSR02c = addBox(equipSR01c, "EquipSR02c", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR03c = addBox(equipSR02c, "EquipSR03c", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        PartDefinition equipSR04c = addBox(equipSR03c, "EquipSR04c", 108, 25,
                -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);
        addBox(equipSR04c, "EquipSR05c", 108, 25, -4.5F, 0.0F, -0.5F, 9.0F, 16.0F, 1.0F, 0.0F, 16.0F, 0.0F);

        return LayerDefinition.create(meshdefinition, 256, 128);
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
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain, this.GlowBodyMain2);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);

        this.EquipSR01.visible = false;
        this.EquipSR01b.visible = false;
        this.EquipSR01c.visible = false;

        boolean flag = !EmotionHelper.checkModelState(1, state);
        if (this.Collar01 != null)
            this.Collar01.visible = !flag;

        this.renderTako = false;
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.zRot = this.BodyMain.zRot;
        this.GlowBodyMain2.xRot = this.BodyMain.xRot;
        this.GlowBodyMain2.yRot = this.BodyMain.yRot;
        this.GlowBodyMain2.zRot = this.BodyMain.zRot;
        this.GlowNeck.xRot = this.Neck.xRot;
        this.GlowNeck.yRot = this.Neck.yRot;
        this.GlowNeck.zRot = this.Neck.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;

        this.GlowBodyMain2a.xRot = this.ArmLeft01.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        // [PORT] Restored from 1.10.2 GlStateManager.translate
        this.translateLegacyPose(0F, 0.59F, 0F);

        this.setFaceHungry(ent);

        // 頭部
        this.Head.xRot = -0.2618F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // Body
        this.Ahoke.yRot = -1.0F;
        this.BodyMain.xRot = 1.2217F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 1.2217F;
        this.Butt.xRot = -0.05F;
        this.Skirt01.xRot = -0.34F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.27F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        this.Skirt03.xRot = -0.22F;
        this.setLegacyPartOffsetY(this.Skirt03, 0F);
        if (this.Collar01 != null)
            this.Collar01.xRot = 0.035F;
        // hair
        this.Hair01.xRot = 0.2F;
        this.Hair01.zRot = -0.2F;
        this.Hair02.xRot = 0.2F;
        this.Hair02.zRot = -0.15F;
        this.HairL01.zRot = 0.0873F;
        this.HairL02.zRot = -0.3142F;
        this.HairR01.zRot = -0.0873F;
        this.HairR02.zRot = -1.2217F;
        this.HairL01.xRot = -0.28F;
        this.HairL02.xRot = 0.15F;
        this.HairR01.xRot = -0.35F;
        this.HairR02.xRot = 0.18F;
        // 胸部
        this.BoobL.xRot = -1.0F;
        this.BoobL.zRot = -0.12F;
        this.BoobR.xRot = -0.7F;
        this.BoobR.zRot = -0.12F;
        // arm
        this.ArmLeft01.xRot = -0.35F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -3F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = -0.5F;
        this.ArmRight01.yRot = 0.3F;
        this.ArmRight01.zRot = -0.5F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = -0.8727F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        this.setLegacyPartOffsetY(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.xRot = -0.14F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.09F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.xRot = -1.2217F;
        this.LegRight01.yRot = -0.5236F;
        this.LegRight01.zRot = 0F;
        this.LegRight02.xRot = 1.0472F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.08F + 0.6F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1 * 0.5F;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1 * 0.5F;
        float addk1;
        float addk2;
        float headX;
        float headZ;

        // 水上漂浮
        // 目視検証必須: 水面時の上下揺れが1.10.2相当の小振幅(0.025)で再現されること。
        // 目視未確認: 実機で水面待機時の高さ差と揺れ周期を比較すること。
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.025F + 0.025F, 0F);

        }

        // leg move parm
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1 * 0.6F - 0.27F;
        addk2 = angleAdd2 * 0.6F - 0.19F;

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F; // 上下角度
        this.Head.yRot = f3 * 0.006F; // 左右角度
        this.Head.zRot = 0F;
        headX = this.Head.xRot * -0.5F;
        // 正常站立動作
        // Body
        this.Ahoke.yRot = angleX * 0.15F + 0.6F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.35F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        this.BoobL.xRot = angleX * 0.08F - 0.76F;
        this.BoobL.zRot = 0.08F;
        this.BoobR.xRot = angleX * 0.08F - 0.76F;
        this.BoobR.zRot = -0.08F;
        if (this.Collar01 != null)
            this.Collar01.xRot = 0.035F;
        if (this.Collar01 != null)
            this.Collar01.xRot += this.Head.xRot * 0.8F;
        // cloth
        this.Skirt01.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
        this.Skirt02.xRot = angleX1 * 0.015F - 0.087F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        this.Skirt03.xRot = -angleX2 * 0.04F - 0.052F;
        this.setLegacyPartOffsetY(this.Skirt03, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.26F + headX;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.087F + headX;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -angleX2 * 0.07F - 0.052F;
        this.Hair03.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = -0.26F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = 0.28F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.yRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = -0.26F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -0.28F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.087F;
        this.setLegacyPartOffsetY(this.LegLeft01, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft01, 0F);
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.087F;
        this.setLegacyPartOffsetY(this.LegRight01, 0F);
        this.setLegacyPartOffsetZ(this.LegRight01, 0F);
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);

        // 奔跑動作
        if (ent.getIsSprinting() || f1 > 0.9F) {
            // hair angleX * 0.03F + 0.21F + headX
            this.Hair01.xRot = angleAdd1 * 0.1F + f1 * 0.4F + headX;
            this.Hair02.xRot += 0F;
            this.Hair03.xRot += 0.1F;
            // 胸部
            this.BoobL.xRot = angleAdd2 * 0.1F - 0.83F;
            this.BoobL.zRot = -0.07F;
            this.BoobR.xRot = angleAdd1 * 0.1F - 0.83F;
            this.BoobR.zRot = 0.07F;
            // arm
            this.ArmLeft01.xRot = angleAdd2 * 0.8F + 0.1745F;
            this.ArmLeft01.yRot = 0F;
            this.ArmLeft01.zRot = -0.35F;
            this.ArmRight01.xRot = angleAdd1 * 0.8F + 0.1745F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = 0.35F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        // 潛行跟蹲下動作
        if (ent.getIsSneaking()) {
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.09F, 0F);

            this.Head.xRot -= 0.6283F;
            this.BodyMain.xRot = 0.8727F;
            this.Skirt01.xRot = -0.34F;
            this.setLegacyPartOffsetY(this.Skirt01, -0.2F);
            this.setLegacyPartOffsetZ(this.Skirt01, 0.03F);
            this.Skirt02.xRot = -0.27F;
            this.Skirt03.xRot = -0.22F;
            if (this.Collar01 != null)
                this.Collar01.xRot -= 0.35F;
            // 胸部
            this.BoobL.xRot -= 0.2F;
            this.BoobL.zRot = -0.04F;
            this.BoobR.xRot -= 0.2F;
            this.BoobR.zRot = 0.04F;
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
            this.Hair03.xRot -= 0.1F;
        } // end if sneaking

        // 坐下動作
        if (ent.getIsSitting() && !ent.getIsRiding()) {
            if (ent.getTickExisted() % 512 > 256) {
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.51F, 0F);

                this.Head.xRot -= 0.7F;
                this.BodyMain.xRot = 0.35F;
                this.Skirt01.xRot = -0.23F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                this.Skirt02.xRot = -0.2F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.17F);
                this.Skirt03.xRot = -0.2F;
                this.setLegacyPartOffsetY(this.Skirt03, -0.15F);
                if (this.Collar01 != null)
                    this.Collar01.xRot -= 0.35F;
                // arm
                this.ArmLeft01.xRot = -0.5235987755982988F;
                this.ArmLeft01.yRot = 0.0F;
                this.ArmLeft01.zRot = 0.3490658503988659F;
                this.ArmLeft02.xRot = 0F;
                this.ArmLeft02.zRot = 0F;
                this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                this.ArmRight01.xRot = -0.5235987755982988F;
                this.ArmRight01.yRot = 0.0F;
                this.ArmRight01.zRot = -0.3490658503988659F;
                this.ArmRight02.xRot = 0F;
                this.ArmRight02.zRot = 0F;
                this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                // leg
                addk1 = -1.4486232791552935F;
                addk2 = -1.4486232791552935F;
                this.LegLeft01.yRot = -0.5235987755982988F;
                this.LegLeft01.zRot = -1.3962634015954636F;
                this.LegLeft02.xRot = 2.1816615649929116F;
                this.LegLeft02.yRot = 0.0F;
                this.LegLeft02.zRot = 0.0F;
                this.setLegacyPartOffsetX(this.LegLeft02, 0F);
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.37F);
                this.LegRight01.yRot = 0.5235987755982988F;
                this.LegRight01.zRot = 1.3962634015954636F;
                this.LegRight02.xRot = 2.1816615649929116F;
                this.LegRight02.yRot = 0.0F;
                this.LegRight02.zRot = 0.0F;
                this.setLegacyPartOffsetX(this.LegRight02, 0F);
                this.setLegacyPartOffsetZ(this.LegRight02, 0.37F);
                // hair
                this.Hair01.xRot += 0.2F;
                this.Hair02.xRot += 0.5F;
                this.Hair03.xRot += 0.4F;
            } else {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // Body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.43F, 0F);

                    this.Head.xRot -= 0.1F;
                    this.BodyMain.xRot = 0F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, 0F);
                    this.BoobL.xRot -= 0.1F;
                    this.BoobL.zRot = 0.16F;
                    this.BoobR.xRot -= 0.1F;
                    this.BoobR.zRot = -0.16F;
                    // skirt
                    this.Skirt01.xRot = -0.05F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                    this.Skirt02.xRot = -0.15F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                    this.Skirt03.xRot = -0.1F;
                    this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                    // arm
                    this.ArmLeft01.xRot = -0.6F;
                    this.ArmLeft01.zRot = 0.1F;
                    this.ArmLeft02.zRot = 0.39F;
                    this.ArmRight01.xRot = -0.6F;
                    this.ArmRight01.zRot = -0.1F;
                    this.ArmRight02.zRot = -0.39F;
                    // leg
                    addk1 = -0.9F;
                    addk2 = -0.9F;
                    this.LegLeft01.yRot = 0.19F;
                    this.LegLeft01.zRot = 0F;
                    this.LegLeft02.xRot = 2.67F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                    this.LegRight01.yRot = -0.19F;
                    this.LegRight01.zRot = 0F;
                    this.LegRight02.xRot = 2.67F;
                    this.LegRight02.zRot = -0.0175F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    // tako
                    this.renderTako = true;
                    this.takoyakiHeight = 0.34F;
                } else {
                    // Body
                    this.translateLegacyPose(0F, 0.43F, 0F);
                    this.Head.xRot -= 0.1F;
                    this.BodyMain.xRot = 0F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, 0F);
                    this.BoobL.xRot -= 0.1F;
                    this.BoobL.zRot = 0.16F;
                    this.BoobR.xRot -= 0.1F;
                    this.BoobR.zRot = -0.16F;
                    // skirt
                    this.Skirt01.xRot = -0.05F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                    this.Skirt02.xRot = -0.15F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                    this.Skirt03.xRot = -0.1F;
                    this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                    // arm
                    this.ArmLeft01.xRot = -0.46F;
                    this.ArmLeft01.zRot = 0.35F;
                    this.ArmRight01.xRot = -0.46F;
                    this.ArmRight01.zRot = -0.35F;
                    // leg
                    addk1 = -0.9F;
                    addk2 = -0.9F;
                    this.LegLeft01.yRot = 0.19F;
                    this.LegLeft01.zRot = 0F;
                    this.LegLeft02.xRot = 2.67F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                    this.LegRight01.yRot = -0.19F;
                    this.LegRight01.zRot = 0F;
                    this.LegRight02.xRot = 2.67F;
                    this.LegRight02.zRot = -0.0175F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                }
            }
        } // end sitting

        // 騎乘專屬坐騎動作
        if (ent.getIsRiding()) {
            if (((net.minecraft.world.entity.Entity) ent).getVehicle() instanceof BasicEntityMount) {
                if (ent.getIsSitting()) {
                    if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {

                        // Body
                        this.translateLegacyPose(0F, 1.43F, 0F);
                        this.Head.xRot -= 0.1F;
                        this.BodyMain.xRot = 0F;
                        this.Butt.xRot = -0.2F;
                        this.setLegacyPartOffsetY(this.Butt, 0F);
                        this.BoobL.xRot -= 0.1F;
                        this.BoobL.zRot = 0.16F;
                        this.BoobR.xRot -= 0.1F;
                        this.BoobR.zRot = -0.16F;
                        // skirt
                        this.Skirt01.xRot = -0.05F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                        this.Skirt02.xRot = -0.15F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                        this.Skirt03.xRot = -0.1F;
                        this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                        // arm
                        this.ArmLeft01.xRot = -0.6F;
                        this.ArmLeft01.zRot = 0.1F;
                        this.ArmLeft02.zRot = 0.39F;
                        this.ArmRight01.xRot = -0.6F;
                        this.ArmRight01.zRot = -0.1F;
                        this.ArmRight02.zRot = -0.39F;
                        // leg
                        addk1 = -0.9F;
                        addk2 = -0.9F;
                        this.LegLeft01.yRot = 0.19F;
                        this.LegLeft01.zRot = 0F;
                        this.LegLeft02.xRot = 2.67F;
                        this.LegLeft02.zRot = 0.0175F;
                        this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                        this.LegRight01.yRot = -0.19F;
                        this.LegRight01.zRot = 0F;
                        this.LegRight02.xRot = 2.67F;
                        this.LegRight02.zRot = -0.0175F;
                        this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                        // tako
                        this.renderTako = true;
                        this.takoyakiHeight = -1.12F;
                    } else {

                        // Body
                        this.translateLegacyPose(0F, 1.43F, 0F);
                        this.Head.xRot -= 0.1F;
                        this.BodyMain.xRot = 0F;
                        this.Butt.xRot = -0.2F;
                        this.setLegacyPartOffsetY(this.Butt, 0F);
                        this.BoobL.xRot -= 0.1F;
                        this.BoobL.zRot = 0.16F;
                        this.BoobR.xRot -= 0.1F;
                        this.BoobR.zRot = -0.16F;
                        // skirt
                        this.Skirt01.xRot = -0.05F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                        this.Skirt02.xRot = -0.15F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                        this.Skirt03.xRot = -0.1F;
                        this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                        // arm
                        this.ArmLeft01.xRot = -0.46F;
                        this.ArmLeft01.zRot = 0.35F;
                        this.ArmRight01.xRot = -0.46F;
                        this.ArmRight01.zRot = -0.35F;
                        // leg
                        addk1 = -0.9F;
                        addk2 = -0.9F;
                        this.LegLeft01.yRot = 0.19F;
                        this.LegLeft01.zRot = 0F;
                        this.LegLeft02.xRot = 2.67F;
                        this.LegLeft02.zRot = 0.0175F;
                        this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                        this.LegRight01.yRot = -0.19F;
                        this.LegRight01.zRot = 0F;
                        this.LegRight02.xRot = 2.67F;
                        this.LegRight02.zRot = -0.0175F;
                        this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    }
                } // end if sitting
                else {

                    // body
                    this.translateLegacyPose(0F, 0.08F, 0F);
                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.35F;
                    this.Skirt01.xRot = -0.23F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                    this.Skirt02.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.17F);
                    this.Skirt03.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Skirt03, -0.15F);
                    if (this.Collar01 != null)
                        this.Collar01.xRot -= 0.35F;
                    // arm
                    this.ArmLeft01.xRot = -0.5235987755982988F;
                    this.ArmLeft01.yRot = 0.0F;
                    this.ArmLeft01.zRot = 0.3490658503988659F;
                    this.ArmLeft02.xRot = 0F;
                    this.ArmLeft02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                    this.ArmRight01.xRot = -0.5235987755982988F;
                    this.ArmRight01.yRot = 0.0F;
                    this.ArmRight01.zRot = -0.3490658503988659F;
                    this.ArmRight02.xRot = 0F;
                    this.ArmRight02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                    // leg
                    addk1 = -1.4486232791552935F;
                    addk2 = -1.4486232791552935F;
                    this.LegLeft01.yRot = -0.5235987755982988F;
                    this.LegLeft01.zRot = -1.3962634015954636F;
                    this.LegLeft02.xRot = 2.1816615649929116F;
                    this.LegLeft02.yRot = 0.0F;
                    this.LegLeft02.zRot = 0.0F;
                    this.setLegacyPartOffsetX(this.LegLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.37F);
                    this.LegRight01.yRot = 0.5235987755982988F;
                    this.LegRight01.zRot = 1.3962634015954636F;
                    this.LegRight02.xRot = 2.1816615649929116F;
                    this.LegRight02.yRot = 0.0F;
                    this.LegRight02.zRot = 0.0F;
                    this.setLegacyPartOffsetX(this.LegRight02, 0F);
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.37F);
                    // hair
                    if (ent.getIsSprinting() || f1 > 0.9F) {
                        this.Hair01.xRot += 0.5F;
                        this.Hair02.xRot += 0.4F;
                        this.Hair03.xRot += 0.2F;
                    } else {
                        this.Hair01.xRot += 0.2F;
                        this.Hair02.xRot += 0.4F;
                        this.Hair03.xRot += 0.2F;
                    }
                }
            } // end ship mount
            // normal mount ex: cart
            else {
                if (ent.getIsSitting()) {
                    if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {

                        // Body
                        this.translateLegacyPose(0F, 0.43F, 0F);
                        this.Head.xRot -= 0.1F;
                        this.BodyMain.xRot = 0F;
                        this.Butt.xRot = -0.2F;
                        this.setLegacyPartOffsetY(this.Butt, 0F);
                        this.BoobL.xRot -= 0.1F;
                        this.BoobL.zRot = 0.16F;
                        this.BoobR.xRot -= 0.1F;
                        this.BoobR.zRot = -0.16F;
                        // skirt
                        this.Skirt01.xRot = -0.05F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                        this.Skirt02.xRot = -0.15F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                        this.Skirt03.xRot = -0.1F;
                        this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                        // arm
                        this.ArmLeft01.xRot = -0.6F;
                        this.ArmLeft01.zRot = 0.1F;
                        this.ArmLeft02.zRot = 0.39F;
                        this.ArmRight01.xRot = -0.6F;
                        this.ArmRight01.zRot = -0.1F;
                        this.ArmRight02.zRot = -0.39F;
                        // leg
                        addk1 = -0.9F;
                        addk2 = -0.9F;
                        this.LegLeft01.yRot = 0.19F;
                        this.LegLeft01.zRot = 0F;
                        this.LegLeft02.xRot = 2.67F;
                        this.LegLeft02.zRot = 0.0175F;
                        this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                        this.LegRight01.yRot = -0.19F;
                        this.LegRight01.zRot = 0F;
                        this.LegRight02.xRot = 2.67F;
                        this.LegRight02.zRot = -0.0175F;
                        this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                        // tako
                        this.renderTako = true;
                        this.takoyakiHeight = 0.34F;
                    } else {

                        // Body
                        this.translateLegacyPose(0F, 0.43F, 0F);
                        this.Head.xRot -= 0.1F;
                        this.BodyMain.xRot = 0F;
                        this.Butt.xRot = -0.2F;
                        this.setLegacyPartOffsetY(this.Butt, 0F);
                        this.BoobL.xRot -= 0.1F;
                        this.BoobL.zRot = 0.16F;
                        this.BoobR.xRot -= 0.1F;
                        this.BoobR.zRot = -0.16F;
                        // skirt
                        this.Skirt01.xRot = -0.05F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.1F);
                        this.Skirt02.xRot = -0.15F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.1F);
                        this.Skirt03.xRot = -0.1F;
                        this.setLegacyPartOffsetY(this.Skirt03, -0.1F);
                        // arm
                        this.ArmLeft01.xRot = -0.46F;
                        this.ArmLeft01.zRot = 0.35F;
                        this.ArmRight01.xRot = -0.46F;
                        this.ArmRight01.zRot = -0.35F;
                        // leg
                        addk1 = -0.9F;
                        addk2 = -0.9F;
                        this.LegLeft01.yRot = 0.19F;
                        this.LegLeft01.zRot = 0F;
                        this.LegLeft02.xRot = 2.67F;
                        this.LegLeft02.zRot = 0.0175F;
                        this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                        this.LegRight01.yRot = -0.19F;
                        this.LegRight01.zRot = 0F;
                        this.LegRight02.xRot = 2.67F;
                        this.LegRight02.zRot = -0.0175F;
                        this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    }
                } else {

                    // body
                    this.translateLegacyPose(0F, 0.51F, 0F);
                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.35F;
                    this.Skirt01.xRot = -0.23F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                    this.Skirt02.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.17F);
                    this.Skirt03.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Skirt03, -0.15F);
                    if (this.Collar01 != null)
                        this.Collar01.xRot -= 0.35F;
                    // arm
                    this.ArmLeft01.xRot = -0.5235987755982988F;
                    this.ArmLeft01.yRot = 0.0F;
                    this.ArmLeft01.zRot = 0.3490658503988659F;
                    this.ArmLeft02.xRot = 0F;
                    this.ArmLeft02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                    this.ArmRight01.xRot = -0.5235987755982988F;
                    this.ArmRight01.yRot = 0.0F;
                    this.ArmRight01.zRot = -0.3490658503988659F;
                    this.ArmRight02.xRot = 0F;
                    this.ArmRight02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                    // leg
                    addk1 = -1.4486232791552935F;
                    addk2 = -1.4486232791552935F;
                    this.LegLeft01.yRot = -0.5235987755982988F;
                    this.LegLeft01.zRot = -1.3962634015954636F;
                    this.LegLeft02.xRot = 2.1816615649929116F;
                    this.LegLeft02.yRot = 0.0F;
                    this.LegLeft02.zRot = 0.0F;
                    this.setLegacyPartOffsetX(this.LegLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.37F);
                    this.LegRight01.yRot = 0.5235987755982988F;
                    this.LegRight01.zRot = 1.3962634015954636F;
                    this.LegRight02.xRot = 2.1816615649929116F;
                    this.LegRight02.yRot = 0.0F;
                    this.LegRight02.zRot = 0.0F;
                    this.setLegacyPartOffsetX(this.LegRight02, 0F);
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.37F);
                    // hair
                    this.Hair01.xRot += 0.2F;
                    this.Hair02.xRot += 0.5F;
                    this.Hair03.xRot += 0.4F;
                }
            }
        } // end ridding

        // 攻擊動作
        if (ent.getAttackTick() > 0) {
            if (ent.getAttackTick() > 20) {
                // arm
                this.ArmLeft01.xRot = -1.7F + this.Head.xRot * 0.75F;
                this.ArmLeft01.yRot = -0.2F;
                this.ArmLeft01.zRot = 0F;
                this.ArmLeft02.xRot = 0F;
                this.ArmLeft02.yRot = 0F;
                this.ArmLeft02.zRot = 0F;
                this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
            }

            this.GlowBodyMain2a.xRot = this.ArmLeft01.xRot * -0.3F;

            // 跑道顯示
            // Road visual parts are positioned statically in the constructor; no runtime
            // animation needed
        }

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

        // 移動頭髮避免穿過身體
        headX = this.Head.xRot * -0.5F;
        this.HairL01.xRot = angleX * 0.02F + headX - 0.19F;
        this.HairL02.xRot = -angleX1 * 0.04F + headX + 0.17F;
        this.HairR01.xRot = angleX * 0.02F + headX - 0.19F;
        this.HairR02.xRot = -angleX1 * 0.04F + headX + 0.17F;
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.zRot = headZ;
        this.Hair02.zRot = headZ;
        this.Hair03.zRot = headZ;
        this.HairL01.zRot = headZ - 0.087F;
        this.HairL02.zRot = headZ + 0.087F;
        this.HairR01.zRot = headZ + 0.087F;
        this.HairR02.zRot = headZ - 0.052F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
