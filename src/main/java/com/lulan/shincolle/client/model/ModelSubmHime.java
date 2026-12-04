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

public class ModelSubmHime extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ss_hime"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Butt;
    private final ModelPart ArmRight01;
    private final ModelPart ArmLeft01;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Head;
    private final ModelPart Collar01;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Ahoke01;
    private final ModelPart Ahoke01a;
    private final ModelPart HairR01;
    private final ModelPart HairL01;
    private final ModelPart HairR02;
    private final ModelPart HairL02;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart Ahoke02;
    private final ModelPart Ahoke03;
    private final ModelPart Ahoke04;
    private final ModelPart Ahoke05;
    private final ModelPart Ahoke06;
    private final ModelPart Ahoke02a;
    private final ModelPart Ahoke03a;
    private final ModelPart Ahoke04a;
    private final ModelPart Ahoke05a;
    private final ModelPart Ahoke06a;
    private final ModelPart Collar02;
    private final ModelPart Collar03;
    private final ModelPart Collar04;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft02;
    private final ModelPart Skirt02;
    private final ModelPart LegRight02;
    private final ModelPart ArmRight02;
    private final ModelPart ArmLeft02;
    private final ModelPart EquipTube00;
    private final ModelPart EquipTube00_1;
    private final ModelPart EquipTube01;
    private final ModelPart EquipTube02;
    private final ModelPart EquipTube03;
    private final ModelPart EquipTube04;
    private final ModelPart EquipTube05;
    private final ModelPart EquipTube05a;
    private final ModelPart EquipTBase;
    private final ModelPart EquipTube01_1;
    private final ModelPart EquipTube02_1;
    private final ModelPart EquipTube03_1;
    private final ModelPart EquipTube04_1;
    private final ModelPart EquipTube05_1;
    private final ModelPart EquipTube05a_1;
    private final ModelPart EquipTBase_1;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart GlowEquipBase;

    public ModelSubmHime(ModelPart root) {
        super();
        this.scale = 0.48F;
        this.offsetY = 1.62F;
        this.BodyMain = root.getChild("BodyMain");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Collar01 = this.Neck.getChild("Collar01");
        this.Head = this.Neck.getChild("Head");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Collar02 = this.Collar01.getChild("Collar02");
        this.Ahoke01a = this.Head.getChild("Ahoke01a");
        this.HairMain = this.Head.getChild("HairMain");
        this.Hair = this.Head.getChild("Hair");
        this.Ahoke01 = this.Head.getChild("Ahoke01");
        this.Collar03 = this.Collar02.getChild("Collar03");
        this.Ahoke02a = this.Ahoke01a.getChild("Ahoke02a");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.Ahoke02 = this.Ahoke01.getChild("Ahoke02");
        this.Collar04 = this.Collar03.getChild("Collar04");
        this.Ahoke03a = this.Ahoke02a.getChild("Ahoke03a");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.Ahoke03 = this.Ahoke02.getChild("Ahoke03");
        this.Ahoke04a = this.Ahoke03a.getChild("Ahoke04a");
        this.Hair03 = this.Hair02.getChild("Hair03");
        this.Ahoke04 = this.Ahoke03.getChild("Ahoke04");
        this.Ahoke05a = this.Ahoke04a.getChild("Ahoke05a");
        this.Ahoke05 = this.Ahoke04.getChild("Ahoke05");
        this.Ahoke06a = this.Ahoke05a.getChild("Ahoke06a");
        this.Ahoke06 = this.Ahoke05.getChild("Ahoke06");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowEquipBase = this.GlowBodyMain.getChild("GlowEquipBase");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);


        // Right tube chain
        this.EquipTube00 = this.GlowEquipBase.getChild("EquipTube00");
        this.EquipTube01 = this.EquipTube00.getChild("EquipTube01");
        this.EquipTube02 = this.EquipTube01.getChild("EquipTube02");
        this.EquipTube03 = this.EquipTube02.getChild("EquipTube03");
        this.EquipTube04 = this.EquipTube03.getChild("EquipTube04");
        this.EquipTube05 = this.EquipTube04.getChild("EquipTube05");
        this.EquipTube05a = this.EquipTube05.getChild("EquipTube05a");
        this.EquipTBase = this.EquipTube05a.getChild("EquipTBase");

        // Left tube chain (mirror)
        this.EquipTube00_1 = this.GlowEquipBase.getChild("EquipTube00_1");
        this.EquipTube01_1 = this.EquipTube00_1.getChild("EquipTube01_1");
        this.EquipTube02_1 = this.EquipTube01_1.getChild("EquipTube02_1");
        this.EquipTube03_1 = this.EquipTube02_1.getChild("EquipTube03_1");
        this.EquipTube04_1 = this.EquipTube03_1.getChild("EquipTube04_1");
        this.EquipTube05_1 = this.EquipTube04_1.getChild("EquipTube05_1");
        this.EquipTube05a_1 = this.EquipTube05_1.getChild("EquipTube05a_1");
        this.EquipTBase_1 = this.EquipTube05a_1.getChild("EquipTBase_1");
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
        addBox(bodyMain, "BoobR", 0, 36,
                -3.0F, 0.0F, 0.0F, 6.0F, 5.0F, 5.0F,
                -3.2F, -8.5F, -3.8F, -0.8726646259971648F, 0.08726646259971647F, 0.06981317007977318F);
        PartDefinition armRight01 = addMirroredBox(bodyMain, "ArmRight01", 24, 71,
                -3.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F, -7.8F, -9.3F, -0.7F, 0.0F, 0.0F, 0.2617993877991494F);
        addMirroredBox(armRight01, "ArmRight02", 24, 54, 0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 11.0F, 2.5F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 88,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 128, 0,
                -8.5F, 0.0F, -8.5F, 17.0F, 5.0F, 11.0F, 0.0F, 3.0F, 1.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 128, 17,
                -10.5F, 0.0F, -6.5F, 21.0F, 5.0F, 13.0F, 0.0F, 3.5F, -2.7F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(butt, "LegRight01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.19198621771937624F, 0.0F, -0.08726646259971647F);
        addMirroredBox(legRight01, "LegRight02", 0, 47, 0.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, -3.0F, 14.0F, -3.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 68,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.296705972839036F, 0.0F, 0.08726646259971647F);
        addBox(legLeft01, "LegLeft02", 0, 47, -6.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 3.0F, 14.0F, -3.0F);
        PartDefinition armLeft01 = addBox(bodyMain, "ArmLeft01", 24, 71,
                -2.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.20943951023931953F, 0.0F, -0.2617993877991494F);
        addBox(armLeft01, "ArmLeft02", 24, 54, -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 11.0F, 2.5F);
        PartDefinition neck = addBox(bodyMain, "Neck", 24, 63,
                -2.5F, -3.0F, -2.9F, 5.0F, 3.0F, 5.0F, 0.0F, -9.6F, 0.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition collar01 = addBox(neck, "Collar01", 0, 0,
                -6.0F, -2.0F, -4.0F, 12.0F, 3.0F, 8.0F, 0.0F, -1.1F, -1.2F, 0.03490658503988659F, 0.0F, 0.0F);
        PartDefinition collar02 = addBox(collar01, "Collar02", 0, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 0.0F, -0.6F, -3.2F, -0.6981317007977318F, 0.0F, 0.0F);
        PartDefinition collar03 = addBox(collar02, "Collar03", 0, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.0F, 3.5F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition collar04 = addBox(collar03, "Collar04", 0, 0,
                -0.5F, 0.0F, -1.0F, 1.0F, 5.0F, 2.0F, 0.0F, 2.5F, 0.0F, 0.4553564018453205F, 0.0F, 0.0F);
        PartDefinition collar05 = addBox(collar04, "Collar05", 0, 0,
                -2.5F, 0.0F, -1.0F, 5.0F, 2.0F, 2.0F, 0.0F, 4.0F, -0.2F);
        addBox(collar05, "Collar05a", 0, 0,
                0.0F, -2.0F, -0.5F, 3.0F, 2.0F, 1.0F,
                2.5F, 2.0F, 0.0F, 0.0F, -0.08726646259971647F, -0.3490658503988659F);
        addBox(collar05, "Collar05b", 0, 0,
                -3.0F, -2.0F, -0.5F, 3.0F, 2.0F, 1.0F,
                -2.5F, 2.0F, 0.0F, 0.0F, 0.08726646259971647F, 0.3490658503988659F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.0F, -0.7F);
        PartDefinition ahoke01a = addBox(head, "Ahoke01a", 50, 79,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F,
                0.0F, -15.0F, -1.5F, -2.2689280275926285F, -2.6179938779914944F, 0.0F);
        PartDefinition ahoke02a = addBox(ahoke01a, "Ahoke02a", 50, 79,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F,
                0.0F, 5.9F, 0.0F, 0.7853981633974483F, -0.05235987755982988F, 0.0F);
        PartDefinition ahoke03a = addBox(ahoke02a, "Ahoke03a", 50, 79,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F, 0.0F, 5.9F, 0.0F, 1.0471975511965976F, 0.05235987755982988F, 0.0F);
        PartDefinition ahoke04a = addBox(ahoke03a, "Ahoke04a", 50, 77,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F, 0.0F, 5.9F, 0.0F, 0.4886921905584123F, 0.05235987755982988F, 0.0F);
        PartDefinition ahoke05a = addBox(ahoke04a, "Ahoke05a", 50, 77,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F,
                0.0F, 7.9F, 0.0F, -0.2617993877991494F, 0.08726646259971647F, 0.0F);
        addMirroredBox(ahoke05a, "Ahoke06a", 42, 89,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F,
                0.0F, 7.9F, 0.0F, -0.5235987755982988F, 0.08726646259971647F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 80, 0,
                -7.5F, 0.0F, 0.0F, 15.0F, 17.0F, 9.0F, 0.0F, 9.0F, 1.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair02 = addBox(hair01, "Hair02", 72, 29,
                -8.0F, 0.0F, -5.0F, 16.0F, 16.0F, 8.0F, 0.0F, 13.5F, 5.5F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(hair02, "Hair03", 26, 32,
                -8.0F, 0.0F, -4.5F, 16.0F, 15.0F, 7.0F, 0.0F, 12.5F, -0.1F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.4F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.1F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 0, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                -7.0F, 3.0F, -5.5F, -0.19198621771937624F, 0.17453292519943295F, 0.08726646259971647F);
        addMirroredBox(hairR01, "HairR02", 0, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.2F, 10.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.05235987755982988F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 0, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F,
                7.0F, 3.0F, -5.5F, -0.19198621771937624F, -0.17453292519943295F, -0.08726646259971647F);
        addBox(hairL01, "HairL02", 0, 18,
                -1.0F, 0.0F, 0.0F, 2.0F, 12.0F, 5.0F,
                0.0F, 10.0F, 0.0F, 0.17453292519943295F, 0.0F, 0.08726646259971647F);
        addBox(hair, "HairU01", 52, 56, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.0F, -7.0F);
        PartDefinition ahoke01 = addBox(head, "Ahoke01", 50, 77,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F,
                -1.0F, -15.0F, 0.0F, -2.007128639793479F, 0.5235987755982988F, 0.0F);
        PartDefinition ahoke02 = addBox(ahoke01, "Ahoke02", 50, 77,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F,
                0.0F, 7.9F, 0.0F, 1.0471975511965976F, -0.05235987755982988F, 0.0F);
        PartDefinition ahoke03 = addBox(ahoke02, "Ahoke03", 50, 79,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F, 0.0F, 7.9F, 0.0F, 0.7853981633974483F, 0.05235987755982988F, 0.0F);
        PartDefinition ahoke04 = addBox(ahoke03, "Ahoke04", 50, 77,
                -2.0F, 0.0F, 0.0F, 4.0F, 8.0F, 0.0F, 0.0F, 5.9F, 0.0F, 0.4363323129985824F, 0.05235987755982988F, 0.0F);
        PartDefinition ahoke05 = addBox(ahoke04, "Ahoke05", 50, 79,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F,
                0.0F, 7.9F, 0.0F, -0.17453292519943295F, 0.08726646259971647F, 0.0F);
        addBox(ahoke05, "Ahoke06", 42, 90,
                -2.0F, 0.0F, 0.0F, 4.0F, 6.0F, 0.0F,
                0.0F, 5.9F, 0.0F, -0.4363323129985824F, 0.08726646259971647F, 0.0F);
        addMirroredBox(bodyMain, "BoobL", 0, 36,
                -3.0F, 0.0F, 0.0F, 6.0F, 5.0F, 5.0F,
                3.2F, -8.5F, -3.7F, -0.8726646259971648F, -0.08726646259971647F, -0.06981317007977318F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -9.6F, 0.5F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.0F, -0.7F);
        addDefaultFaceParts(glowHead);
        addBox(glowBodyMain, "EquipBack", 17, 31,
                -2.0F, 0.0F, -2.0F, 4.0F, 4.0F, 4.0F, 0.0F, -0.7F, 4.4F, -0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition glowEquipBase = addEmpty(glowBodyMain, "GlowEquipBase", 0.0F, 8.0F, 3.0F);

        // Right tube chain: GlowEquipBase -> EquipTube00 -> ...
        PartDefinition equipTube00 = addBox(glowEquipBase, "EquipTube00", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, 0.5F, 3.0F, 1.4F, 0.2617993877991494F, 0.61F, 0.0F);
        PartDefinition equipTube01 = addEmpty(equipTube00, "EquipTube01",
                0.0F, 4.5F, 0.0F, 0.3490658503988659F, 0.0F, 0.0F);
        addBox(equipTube01, "EquipTube01a", 44, 67, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube02 = addEmpty(equipTube01, "EquipTube02",
                0.0F, 7.0F, -1.0F, 0.5235987755982988F, 0.0F, 0.0F);
        addBox(equipTube02, "EquipTube02a", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube03 = addEmpty(equipTube02, "EquipTube03",
                0.0F, 7.0F, 0.0F, 0.6108652381980153F, 0.0F, 0.0F);
        addBox(equipTube03, "EquipTube03a", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube04 = addEmpty(equipTube03, "EquipTube04",
                0.0F, 7.0F, 0.0F, 0.6981317007977318F, 0.0F, 0.0F);
        addBox(equipTube04, "EquipTube04a", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube05 = addEmpty(equipTube04, "EquipTube05",
                0.0F, 7.0F, 0.0F, 0.6108652381980153F, 0.0F, 0.0F);
        PartDefinition equipTube05a = addBox(equipTube05, "EquipTube05a", 44, 67,
                -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTBase = addEmpty(equipTube05a, "EquipTBase", 0.0F, 26.0F, 1.0F, 0.0F, 0.61F, 0.0F);
        addBox(equipTBase, "EquipT01", 0, 0, -2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, -19.0F, 0.0F);
        PartDefinition equipT02 = addBox(equipTBase, "EquipT02", 0, 0,
                -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, -16.0F, 0.0F);
        addBox(equipT02, "EquipT02a", 0, 0, 0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 2.9F, 0.5F, 0.0F);
        addBox(equipT02, "EquipT02b", 0, 0, -3.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, -2.9F, 0.5F, 0.0F);
        addBox(equipT02, "EquipT02c", 0, 0,
                0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 0.0F, 0.5F, 5.9F, 0.0F, 1.5707963267948966F, 0.0F);
        addBox(equipT02, "EquipT02d", 0, 0,
                0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 0.0F, 0.5F, -5.9F, 0.0F, -1.5707963267948966F, 0.0F);
        addBox(equipTBase, "EquipT03", 0, 0, -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, -6.0F, 0.0F);
        PartDefinition equipT04 = addBox(equipTBase, "EquipT04", 0, 0,
                -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, 4.0F, 0.0F);
        addBox(equipT04, "EquipTJaw01", 59, 25,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 3.0F, 0.0F, 6.3F, 0.5F, 0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(equipT04, "EquipTJaw02", 59, 25,
                -3.5F, 0.0F, -2.5F, 7.0F, 4.0F, 3.0F, 0.0F, 4.6F, 1.0F, 1.48352986419518F, 0.0F, 3.141592653589793F);
        addBox(equipT04, "EquipTEyeA", 0, 14,
                0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 3.2F, 10.9F, 3.0F, -2.0943951023931953F, 0.0F, 0.0F);
        addBox(equipT04, "EquipTEyeB", 0, 14,
                0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, -3.2F, 10.9F, 3.0F, -2.0943951023931953F, 0.0F, 0.0F);
        addBox(equipTBase, "EquipT05", 0, 0, -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, 14.0F, 0.0F);
        addBox(equipTBase, "EquipT06", 0, 0, -2.5F, 0.0F, -2.5F, 5.0F, 1.0F, 5.0F, 0.0F, 24.0F, 0.0F);
        addBox(equipTBase, "EquipT07", 0, 0, -2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, 24.7F, 0.0F);

        // Left tube chain (mirror): GlowEquipBase -> EquipTube00_1 -> ...
        PartDefinition equipTube00_1 = addBox(glowEquipBase, "EquipTube00_1", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 5.0F, 3.0F, -0.5F, 3.0F, 1.4F, 0.2617993877991494F, -0.61F, 0.0F);
        PartDefinition equipTube01_1 = addEmpty(equipTube00_1, "EquipTube01_1",
                0.0F, 4.5F, 0.0F, 0.3490658503988659F, 0.0F, 0.0F);
        addBox(equipTube01_1, "EquipTube01a_1", 44, 67, -1.0F, 0.0F, -1.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube02_1 = addEmpty(equipTube01_1, "EquipTube02_1",
                0.0F, 7.0F, -1.0F, 0.5235987755982988F, 0.0F, 0.0F);
        addBox(equipTube02_1, "EquipTube02a_1", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube03_1 = addEmpty(equipTube02_1, "EquipTube03_1",
                0.0F, 7.0F, 0.0F, 0.6108652381980153F, 0.0F, 0.0F);
        addBox(equipTube03_1, "EquipTube03a_1", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube04_1 = addEmpty(equipTube03_1, "EquipTube04_1",
                0.0F, 7.0F, 0.0F, 0.6981317007977318F, 0.0F, 0.0F);
        addBox(equipTube04_1, "EquipTube04a_1", 44, 67, -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTube05_1 = addEmpty(equipTube04_1, "EquipTube05_1",
                0.0F, 7.0F, 0.0F, 0.6108652381980153F, 0.0F, 0.0F);
        PartDefinition equipTube05a_1 = addBox(equipTube05_1, "EquipTube05a_1", 44, 67,
                -1.0F, 0.0F, 0.0F, 2.0F, 7.0F, 2.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipTBase_1 = addEmpty(equipTube05a_1, "EquipTBase_1", 0.0F, 26.0F, 1.0F, 0.0F, -0.61F, 0.0F);
        addBox(equipTBase_1, "EquipT01_1", 0, 0, -2.0F, 0.0F, -2.0F, 4.0F, 3.0F, 4.0F, 0.0F, -19.0F, 0.0F);
        PartDefinition equipT02_1 = addBox(equipTBase_1, "EquipT02_1", 0, 0,
                -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, -16.0F, 0.0F);
        addBox(equipT02_1, "EquipT02a_1", 0, 0, 0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 2.9F, 0.5F, 0.0F);
        addBox(equipT02_1, "EquipT02b_1", 0, 0, -3.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, -2.9F, 0.5F, 0.0F);
        addBox(equipT02_1, "EquipT02c_1", 0, 0,
                0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 0.0F, 0.5F, 5.9F, 0.0F, 1.5707963267948966F, 0.0F);
        addBox(equipT02_1, "EquipT02d_1", 0, 0,
                0.0F, 0.0F, -0.5F, 3.0F, 7.0F, 1.0F, 0.0F, 0.5F, -5.9F, 0.0F, -1.5707963267948966F, 0.0F);
        addBox(equipTBase_1, "EquipT03_1", 0, 0, -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, -6.0F, 0.0F);
        PartDefinition equipT04_1 = addBox(equipTBase_1, "EquipT04_1", 0, 0,
                -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, 4.0F, 0.0F);
        addBox(equipT04_1, "EquipTJaw01_1", 59, 25,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 3.0F, 0.0F, 6.3F, 0.5F, 0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(equipT04_1, "EquipTJaw02_1", 59, 25,
                -3.5F, 0.0F, -2.5F, 7.0F, 4.0F, 3.0F, 0.0F, 4.6F, 1.0F, 1.48352986419518F, 0.0F, 3.141592653589793F);
        addBox(equipT04_1, "EquipTEyeA_1", 0, 14,
                0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 3.2F, 10.9F, 3.0F, -2.0943951023931953F, 0.0F, 0.0F);
        addBox(equipT04_1, "EquipTEyeB_1", 0, 14,
                0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, -3.2F, 10.9F, 3.0F, -2.0943951023931953F, 0.0F, 0.0F);
        addBox(equipTBase_1, "EquipT05_1", 0, 0, -3.0F, 0.0F, -3.0F, 6.0F, 10.0F, 6.0F, 0.0F, 14.0F, 0.0F);
        addBox(equipTBase_1, "EquipT06_1", 0, 0, -2.5F, 0.0F, -2.5F, 5.0F, 1.0F, 5.0F, 0.0F, 24.0F, 0.0F);
        addBox(equipTBase_1, "EquipT07_1", 0, 0, -2.0F, 0.0F, -2.0F, 4.0F, 1.0F, 4.0F, 0.0F, 24.7F, 0.0F);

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
        this.renderShipModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        int state = ent.getStateEmotion(ID.S.State);

        boolean flag = !EmotionHelper.checkModelState(1, state);
        this.Collar01.visible = !flag;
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

        this.translateLegacyPose(0F, 0.62F, 0F);

        this.setFaceHungry(ent);

        // 頭部
        this.Head.xRot = -0.15F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // 胸部
        this.BoobL.xRot = -0.76F;
        this.BoobR.xRot = -0.76F;
        // Body
        this.BodyMain.xRot = 1.6F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 1.2F;
        this.setLegacyPartOffsetY(this.Butt, -0.2F);
        this.setLegacyPartOffsetZ(this.Butt, -0.14F);
        this.Skirt01.xRot = -0.94F;
        this.setLegacyPartOffsetY(this.Skirt01, 0.09F);
        this.setLegacyPartOffsetZ(this.Skirt01, -0.03F);
        this.Skirt02.xRot = -0.3F;
        // hair
        this.Hair01.xRot = 0.35F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -0.2F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -0.35F;
        this.Hair03.zRot = 0F;
        this.HairL01.xRot = -0.14F;
        this.HairL02.xRot = 0.17F;
        this.HairR01.xRot = -0.14F;
        this.HairR02.xRot = 0.17F;
        // arm
        this.ArmLeft01.xRot = -2.9F;
        this.ArmLeft01.yRot = -0.6981F;
        this.ArmLeft01.zRot = 0.08F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.yRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.ArmRight01.xRot = -2.9F;
        this.ArmRight01.yRot = 0.6981F;
        this.ArmRight01.zRot = -0.08F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        // leg
        this.LegLeft01.xRot = -1.9F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.05F;
        this.LegLeft02.xRot = 0.64F;
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.xRot = -1.9F;
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.05F;
        this.LegRight02.xRot = 0.64F;
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // tails
        this.GlowEquipBase.visible = false;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.4F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.08F + 0.8F + f * 0.5F);
        float angleX3 = Mth.cos(f2 * 0.08F + 1.2F + f * 0.5F);
        float angleX4 = Mth.cos(f2 * 0.08F + 1.6F + f * 0.5F);
        float angleX5 = Mth.cos(f2 * 0.08F + 2.0F + f * 0.5F);
        float angleX6 = Mth.cos(f2 * 0.08F + 2.4F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1 * 0.5F;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1 * 0.5F;
        float addk1;
        float addk2;
        float headX;
        float headZ;
        float addHL1 = 0F;
        float addHR1 = 0F;
        float addHL2 = 0F;
        float addHR2 = 0F;
        int state = ent.getStateEmotion(ID.S.State);
        boolean collar = EmotionHelper.checkModelState(1, state);
        boolean tails = EmotionHelper.checkModelState(2, state);

        // 水上漂浮
        // 目視検証必須: 水面時の上下揺れが1.10.2相当の小振幅(0.025)で再現されること。
        // 目視未確認: 実機で水面待機時の高さ差と揺れ周期を比較すること。
        if (ent.getShipDepth(0) > 0D || ent.getShipDepth(1) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.025F + 0.025F, 0F);

        }

        // leg move parm
        // [PORT] Restored from 1.10.2 GlStateManager.translate

        addk1 = angleAdd1 * 0.6F - 0.3F;
        addk2 = angleAdd2 * 0.6F - 0.2F;

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F; // 上下角度
        this.Head.yRot = f3 * 0.006F; // 左右角度
        this.Head.zRot = 0F;
        headX = this.Head.xRot * -0.5F;
        // 正常站立動作
        // Body
        this.Ahoke01.xRot = angleX1 * 0.07F - 2.01F;
        this.Ahoke01.yRot = 0.52F;
        this.Ahoke01.zRot = 0F;
        this.Ahoke02.xRot = -angleX2 * 0.09F + 1.04F;
        this.Ahoke03.xRot = angleX3 * 0.15F + 0.78F;
        this.Ahoke04.xRot = -angleX4 * 0.10F + 0.44F;
        this.Ahoke05.xRot = -angleX5 * 0.15F - 0.17F;
        this.Ahoke06.xRot = angleX6 * 0.18F - 0.31F;
        this.Ahoke01a.xRot = angleX1 * 0.07F - 2.27F;
        this.Ahoke01a.yRot = -2.62F;
        this.Ahoke01a.zRot = 0F;
        this.Ahoke02a.xRot = -angleX2 * 0.09F + 0.79F;
        this.Ahoke03a.xRot = angleX3 * 0.15F + 1.05F;
        this.Ahoke04a.xRot = -angleX4 * 0.10F + 0.41F;
        this.Ahoke05a.xRot = -angleX5 * 0.15F - 0.3F;
        this.Ahoke06a.xRot = angleX6 * 0.18F - 0.25F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.35F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.setLegacyPartOffsetZ(this.Butt, 0F);
        this.BoobL.xRot = angleX * 0.06F - 0.76F;
        this.BoobL.yRot = -0.087F;
        this.BoobL.zRot = -0.07F;
        this.BoobR.xRot = angleX * 0.06F - 0.76F;
        this.BoobR.yRot = 0.087F;
        this.BoobR.zRot = 0.07F;


        this.setLegacyPartOffsetX(this.BoobL, 0F);
        this.setLegacyPartOffsetX(this.BoobR, 0F);

        this.setLegacyPartOffsetX(this.BoobL, -0.05F);
        this.setLegacyPartOffsetX(this.BoobR, 0.05F);


        this.Collar01.xRot = 0.035F;
        this.Collar03.xRot = angleX * 0.08F + 0.26F;
        this.Collar04.xRot = -angleX * 0.08F + 0.45F;
        // cloth
        this.Skirt01.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.087F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        this.setLegacyPartOffsetZ(this.Skirt02, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.26F + headX;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.087F + headX;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -angleX2 * 0.07F - 0.052F;
        this.Hair03.zRot = 0F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.8F - 0.05F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.025F - 0.3F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.yRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = angleAdd1 * 0.8F + 0.26F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.025F + 0.3F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.087F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.087F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // tails
        if (tails) {
            this.EquipTBase.visible = false;
            this.EquipTBase_1.visible = false;
            this.GlowEquipBase.xRot = 0.3F;
            this.EquipTube00.xRot = 0.2618F;
            this.EquipTube00.yRot = Mth.cos(-f2 * 0.1F + 0.7F) * 0.1F + 0.61F;
            this.EquipTube00.zRot = this.EquipTube00.yRot * 0.125F;
            this.EquipTube01.xRot = 0.35F;
            this.EquipTube01.yRot = Mth.cos(-f2 * 0.1F + 1.4F) * 0.125F;
            this.EquipTube01.zRot = this.EquipTube01.yRot * 0.125F;
            this.EquipTube02.xRot = 0.5235F;
            this.EquipTube02.yRot = Mth.cos(-f2 * 0.1F + 2.1F) * 0.15F;
            this.EquipTube02.zRot = this.EquipTube02.yRot * 0.125F;
            this.EquipTube03.xRot = 0.61F;
            this.EquipTube03.yRot = Mth.cos(-f2 * 0.1F + 2.8F) * 0.175F;
            this.EquipTube03.zRot = this.EquipTube03.yRot * 0.125F;
            this.EquipTube04.xRot = 0.6981F;
            this.EquipTube04.yRot = Mth.cos(-f2 * 0.1F + 3.5F) * 0.2F;
            this.EquipTube04.zRot = this.EquipTube04.yRot * 0.125F;
            this.EquipTube05.xRot = 0.61F;
            this.EquipTube05.yRot = Mth.cos(-f2 * 0.1F + 4.2F) * 0.175F;
            this.EquipTube05.zRot = this.EquipTube05.yRot * 0.125F;
            this.EquipTube00_1.xRot = this.EquipTube00.xRot;
            this.EquipTube00_1.yRot = -this.EquipTube00.yRot;
            this.EquipTube00_1.zRot = this.EquipTube00.zRot;
            this.EquipTube01_1.xRot = this.EquipTube01.xRot;
            this.EquipTube01_1.yRot = this.EquipTube01.yRot;
            this.EquipTube01_1.zRot = this.EquipTube01.zRot;
            this.EquipTube02_1.xRot = this.EquipTube02.xRot;
            this.EquipTube02_1.yRot = this.EquipTube02.yRot;
            this.EquipTube02_1.zRot = this.EquipTube02.zRot;
            this.EquipTube03_1.xRot = this.EquipTube03.xRot;
            this.EquipTube03_1.yRot = this.EquipTube03.yRot;
            this.EquipTube03_1.zRot = this.EquipTube03.zRot;
            this.EquipTube04_1.xRot = this.EquipTube04.xRot;
            this.EquipTube04_1.yRot = this.EquipTube04.yRot;
            this.EquipTube04_1.zRot = this.EquipTube04.zRot;
            this.EquipTube05_1.xRot = this.EquipTube05.xRot;
            this.EquipTube05_1.yRot = this.EquipTube05.yRot;
            this.EquipTube05_1.zRot = this.EquipTube05.zRot;
        }

        // 奔跑動作
        if (ent.getIsSprinting() || f1 > 0.9F) {
            if (ent.getIsRiding()) {
                // [PORT] 1.10.2 -> 1.20.1: riding sprint crouch offset.


                if (f1 > 0.5F) {
                    this.Head.xRot += 0.4F;
                    this.Hair01.xRot += 0.1F;
                    this.Hair02.xRot -= 0.2F;
                    this.Hair03.xRot -= 0.2F;
                }
            } else {
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.06F, 0F);

                this.Head.xRot -= 1.1F;
                this.Hair01.xRot += 0.6F;
                this.Hair02.xRot += 0.5F;
                this.Hair03.xRot += 0.2F;
                this.Ahoke01.xRot += 0.38F;
                this.Ahoke01.yRot = 0.7F;
                this.Ahoke01.zRot = 0.4F;
                this.Ahoke01a.yRot = -2.5F;
                this.Ahoke01a.zRot = -0.2F;
            }

            // body
            this.BodyMain.xRot = 1.2566F;
            // 胸部
            this.BoobL.xRot = angleAdd2 * 0.1F - 0.83F;
            this.BoobL.zRot = -0.07F;
            this.BoobR.xRot = angleAdd2 * 0.1F - 0.83F;
            this.BoobR.zRot = 0.07F;
            this.Collar03.xRot += angleAdd2 * 0.1F;
            this.Collar04.xRot += angleAdd2 * 0.1F;
            // arm
            this.ArmLeft01.xRot = -2.7F;
            this.ArmLeft01.zRot = -0.22F;
            this.ArmRight01.xRot = -2.7F;
            this.ArmRight01.zRot = 0.22F;
            // leg
            this.LegLeft01.zRot = 0.05F;
            this.LegRight01.zRot = -0.05F;
            // tails
            if (tails) {
                this.EquipTBase.visible = false;
                this.EquipTBase_1.visible = false;
                this.GlowEquipBase.xRot = 0.3F;
                this.EquipTube00.xRot = Mth.cos(-f2 * 0.4F + 0.7F) * 0.1F + 0.4F;
                this.EquipTube00.yRot = Mth.cos(-f2 * 0.4F + 0.7F) * 0.1F + 0.9F;
                this.EquipTube00.zRot = this.EquipTube00.yRot * 0.125F;
                this.EquipTube01.xRot = Mth.cos(-f2 * 0.4F + 1.4F) * 0.125F;
                this.EquipTube01.yRot = Mth.cos(-f2 * 0.4F + 1.4F) * 0.125F;
                this.EquipTube01.zRot = this.EquipTube01.yRot * 0.125F;
                this.EquipTube02.xRot = Mth.cos(-f2 * 0.4F + 2.1F) * 0.15F;
                this.EquipTube02.yRot = Mth.cos(-f2 * 0.4F + 2.1F) * 0.15F;
                this.EquipTube02.zRot = this.EquipTube02.yRot * 0.125F;
                this.EquipTube03.xRot = Mth.cos(-f2 * 0.4F + 2.8F) * 0.175F;
                this.EquipTube03.yRot = Mth.cos(-f2 * 0.4F + 2.8F) * 0.175F;
                this.EquipTube03.zRot = this.EquipTube03.yRot * 0.125F;
                this.EquipTube04.xRot = Mth.cos(-f2 * 0.4F + 3.5F) * 0.2F;
                this.EquipTube04.yRot = Mth.cos(-f2 * 0.4F + 3.5F) * 0.2F;
                this.EquipTube04.zRot = this.EquipTube04.yRot * 0.125F;
                this.EquipTube05.xRot = Mth.cos(-f2 * 0.4F + 4.2F) * 0.175F;
                this.EquipTube05.yRot = Mth.cos(-f2 * 0.4F + 4.2F) * 0.175F;
                this.EquipTube05.zRot = this.EquipTube05.yRot * 0.125F;
                this.EquipTube00_1.xRot = this.EquipTube00.xRot;
                this.EquipTube00_1.yRot = -this.EquipTube00.yRot;
                this.EquipTube00_1.zRot = -this.EquipTube00.zRot;
                this.EquipTube01_1.xRot = this.EquipTube01.xRot;
                this.EquipTube01_1.yRot = this.EquipTube01.yRot;
                this.EquipTube01_1.zRot = this.EquipTube01.zRot;
                this.EquipTube02_1.xRot = this.EquipTube02.xRot;
                this.EquipTube02_1.yRot = this.EquipTube02.yRot;
                this.EquipTube02_1.zRot = this.EquipTube02.zRot;
                this.EquipTube03_1.xRot = this.EquipTube03.xRot;
                this.EquipTube03_1.yRot = this.EquipTube03.yRot;
                this.EquipTube03_1.zRot = this.EquipTube03.zRot;
                this.EquipTube04_1.xRot = this.EquipTube04.xRot;
                this.EquipTube04_1.yRot = this.EquipTube04.yRot;
                this.EquipTube04_1.zRot = this.EquipTube04.zRot;
                this.EquipTube05_1.xRot = this.EquipTube05.xRot;
                this.EquipTube05_1.yRot = this.EquipTube05.yRot;
                this.EquipTube05_1.zRot = this.EquipTube05.zRot;
            }
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        // 潛行跟蹲下動作
        if (ent.getIsSneaking()) {
            // [PORT] 1.10.2 -> 1.20.1: GlStateManager.translate(0, 0.09, 0)
            this.translateLegacyPose(0F, 0.09F, 0F);


            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate

            this.Head.xRot -= 0.6283F;
            this.BodyMain.xRot = 0.8727F;
            this.Skirt01.xRot = -0.34F;
            this.setLegacyPartOffsetY(this.Skirt01, -0.2F);
            this.setLegacyPartOffsetZ(this.Skirt01, 0.03F);
            this.Skirt02.xRot = -0.27F;
            this.Collar01.xRot -= 0.35F;
            this.Collar03.xRot -= 0.3F;
            this.Collar04.xRot -= 0.35F;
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
            // tails
            this.GlowEquipBase.xRot = -0.2F;
        } // end if sneaking

        // 坐下動作
        if (ent.getIsSitting() && !ent.getIsRiding()) {
            if (ent.getTickExisted() % 512 > 256) {
                // [PORT] 1.10.2 -> 1.20.1: idle sit bobbing offset.


                // [PORT] Restored from 1.10.2 GlStateManager.translate

                this.setFaceDamaged(ent);
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, -angleX * 0.05F + 0.1F, 0F);

                this.Head.xRot *= 0.5F;
                this.Head.yRot *= 0.75F;
                this.Head.xRot += 0.5F;
                this.BodyMain.xRot = 1.6F;
                this.Skirt01.xRot = -0.33F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                this.Skirt02.xRot = -0.12F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.16F);
                this.Ahoke01.xRot += 0.38F;
                this.Ahoke01.yRot = 0.8F;
                this.Ahoke01.zRot = 0.4F;
                this.Hair01.xRot -= 0.2F;
                this.Hair02.xRot -= 0.25F;
                this.Hair03.xRot -= 0.3F;
                // arm
                this.ArmLeft01.xRot = -1.5F;
                this.ArmLeft01.zRot = -2.3F;
                this.ArmRight01.xRot = -1.5F;
                this.ArmRight01.zRot = 2.3F;
                // leg
                addk1 = -1.8F;
                addk2 = -1.8F;
                this.LegLeft01.yRot = -0.1F - angleX * 0.02F;
                this.LegRight01.yRot = 0.1F + angleX * 0.02F;
            } else {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // [PORT] 1.10.2 -> 1.20.1: bored sit translate.
                    this.translateLegacyPose(0F, 0.52F, 0F);


                    this.setFaceDamaged(ent);

                    // body
                    this.Head.xRot = 0.4F;
                    this.Skirt01.xRot = -0.64F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.17F);
                    this.setLegacyPartOffsetZ(this.Skirt01, 0F);
                    this.Skirt02.xRot = 0.29F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.04F);
                    this.setLegacyPartOffsetZ(this.Skirt02, 0.02F);
                    this.Hair01.xRot -= 0.2F;
                    this.Hair02.xRot -= 0.15F;
                    this.Hair03.xRot -= 0.1F;
                    this.Ahoke01.xRot -= 0.1F;
                    // arm
                    this.ArmLeft01.xRot = 0.4F;
                    this.ArmLeft01.yRot = -2.96705972839036F;
                    this.ArmLeft01.zRot = -2.62F;
                    this.ArmLeft02.xRot = 0.0F;
                    this.ArmLeft02.yRot = 0.0F;
                    this.ArmLeft02.zRot = 1F;
                    this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                    this.ArmRight01.xRot = 0.5235987755982988F;
                    this.ArmRight01.yRot = 2.96705972839036F;
                    this.ArmRight01.zRot = 2.62F;
                    this.ArmRight02.xRot = 0.0F;
                    this.ArmRight02.yRot = 0.0F;
                    this.ArmRight02.zRot = -1F;
                    this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                    // leg
                    addk1 = -2.41309222380736F;
                    addk2 = -2.2689280275926285F;
                    this.LegLeft01.yRot = 0.0F;
                    this.LegLeft01.zRot = -0.27314402793711257F;
                    this.LegLeft02.xRot = 1.4570008595648662F;
                    this.LegLeft02.yRot = 0.0F;
                    this.LegLeft02.zRot = 0.0F;
                    this.LegRight01.yRot = 0.0F;
                    this.LegRight01.zRot = 0.22759093446006054F;
                    this.LegRight02.xRot = 1.0471975511965976F;
                    this.LegRight02.yRot = 0.0F;
                    this.LegRight02.zRot = 0.0F;
                } else {
                    // [PORT] 1.10.2 -> 1.20.1: normal sit translate.
                    this.translateLegacyPose(0F, 0.495F, 0F);


                    // body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate

                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.35F;
                    this.Hair01.xRot += 0.3F;
                    this.Hair02.xRot += 0.3F;
                    this.Hair03.xRot += 0.3F;
                    this.Skirt01.xRot = -0.32F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.21F;
                    this.Collar01.xRot += 0.1F;
                    this.Collar03.xRot += 0.1F;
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
                }
            }
        } // end sitting

        // 騎乘專屬坐騎動作
        if (ent.getIsRiding()) {
            if (((net.minecraft.world.entity.Entity) ent).getVehicle() instanceof BasicEntityMount) {
                if (ent.getIsSitting()) {
                    // [PORT] 1.10.2 -> 1.20.1: ship mount sitting translate.
                    this.translateLegacyPose(0F, 0.4F, 0F);


                    // body
                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.35F;
                    this.Hair01.xRot += 0.3F;
                    this.Hair02.xRot += 0.3F;
                    this.Hair03.xRot += 0.3F;
                    this.Skirt01.xRot = -0.32F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.21F;
                    this.Collar01.xRot += 0.1F;
                    this.Collar03.xRot += 0.1F;
                    // arm
                    this.ArmLeft01.xRot = -0.8F;
                    this.ArmLeft01.yRot = 0.0F;
                    this.ArmLeft01.zRot = -0.2F;
                    this.ArmLeft02.xRot = 0F;
                    this.ArmLeft02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                    this.ArmRight01.xRot = -0.8F;
                    this.ArmRight01.yRot = 0.0F;
                    this.ArmRight01.zRot = 0.2F;
                    this.ArmRight02.xRot = 0F;
                    this.ArmRight02.zRot = 0F;
                    this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                    this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                    // leg
                    addk1 = -1.4486232791552935F;
                    addk2 = -1.4486232791552935F;
                    this.LegLeft01.yRot = -0.5235987755982988F;
                    this.LegLeft01.zRot = -0.2F;
                    this.LegLeft02.xRot = 0.8F;
                    this.LegRight01.yRot = 0.5235987755982988F;
                    this.LegRight01.zRot = 0.2F;
                    this.LegRight02.xRot = 0.8F;
                } // end if sitting
                else {
                    // [PORT] 1.10.2 -> 1.20.1: ship mount moving translate.
                    this.translateLegacyPose(0F, 0.22F, 0F);


                    // body
                    this.Head.xRot *= 0.5F;
                    this.Head.yRot *= 0.75F;
                    this.Head.xRot -= 1.0F;
                    this.BodyMain.xRot = 1.0F;
                    this.Skirt01.xRot = -0.33F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                    this.Skirt02.xRot = -0.12F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.16F);
                    this.Collar01.xRot -= 0.5F;
                    this.Collar03.xRot -= 0.5F;
                    this.Collar04.xRot -= 0.5F;
                    // hair
                    this.Ahoke01.xRot += 0.38F;
                    this.Ahoke01.yRot = 0.8F;
                    this.Ahoke01.zRot = 0.4F;
                    this.Hair01.xRot += 0.5F;
                    this.Hair02.xRot += 0.65F;
                    this.Hair03.xRot += 0.5F;
                    addHL1 = -0.6F;
                    addHR1 = -0.6F;
                    addHL2 = -0.5F;
                    addHR2 = -0.5F;
                    // arm
                    this.ArmLeft01.xRot = -1.4F;
                    this.ArmLeft01.yRot = -0.0F;
                    this.ArmRight01.xRot = -1.4F;
                    this.ArmRight01.yRot = 0.0F;
                    // leg
                    addk1 = -1.7F;
                    addk2 = -1.7F;
                    this.LegLeft01.yRot = -0.2F;
                    this.LegRight01.yRot = 0.2F;
                }
            } // end ship mount
            // normal mount ex: cart
            else {
                if (ent.getIsSitting()) {
                    if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                        // [PORT] 1.10.2 -> 1.20.1: normal mount bored sit bobbing offset.

                        this.setFaceDamaged(ent);
                        // body
                        this.translateLegacyPose(0F, -angleX * 0.05F + 0.1F, 0F);
                        this.Head.xRot *= 0.5F;
                        this.Head.yRot *= 0.75F;
                        this.Head.xRot += 0.5F;
                        this.BodyMain.xRot = 1.6F;
                        this.Skirt01.xRot = -0.33F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                        this.Skirt02.xRot = -0.12F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.16F);
                        this.Ahoke01.xRot += 0.38F;
                        this.Ahoke01.yRot = 0.8F;
                        this.Ahoke01.zRot = 0.4F;
                        this.Hair01.xRot -= 0.2F;
                        this.Hair02.xRot -= 0.25F;
                        this.Hair03.xRot -= 0.3F;
                        // arm
                        this.ArmLeft01.xRot = -1.5F;
                        this.ArmLeft01.zRot = -2.3F;
                        this.ArmRight01.xRot = -1.5F;
                        this.ArmRight01.zRot = 2.3F;
                        // leg
                        addk1 = -1.8F;
                        addk2 = -1.8F;
                        this.LegLeft01.yRot = -0.1F - angleX * 0.02F;
                        this.LegRight01.yRot = 0.1F + angleX * 0.02F;
                    } else {
                        // [PORT] 1.10.2 -> 1.20.1: normal mount sit translate.
                        this.translateLegacyPose(0F, 0.52F, 0F);


                        this.setFaceDamaged(ent);

                        // body
                        this.Head.xRot = 0.4F;
                        this.Skirt01.xRot = -0.64F;
                        this.setLegacyPartOffsetY(this.Skirt01, -0.17F);
                        this.setLegacyPartOffsetZ(this.Skirt01, 0F);
                        this.Skirt02.xRot = 0.29F;
                        this.setLegacyPartOffsetY(this.Skirt02, -0.04F);
                        this.setLegacyPartOffsetZ(this.Skirt02, 0.02F);
                        this.Hair01.xRot -= 0.2F;
                        this.Hair02.xRot -= 0.15F;
                        this.Hair03.xRot -= 0.1F;
                        this.Ahoke01.xRot -= 0.1F;
                        // arm
                        this.ArmLeft01.xRot = 0.4F;
                        this.ArmLeft01.yRot = -2.96705972839036F;
                        this.ArmLeft01.zRot = -2.62F;
                        this.ArmLeft02.xRot = 0.0F;
                        this.ArmLeft02.yRot = 0.0F;
                        this.ArmLeft02.zRot = 1F;
                        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                        this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
                        this.ArmRight01.xRot = 0.5235987755982988F;
                        this.ArmRight01.yRot = 2.96705972839036F;
                        this.ArmRight01.zRot = 2.62F;
                        this.ArmRight02.xRot = 0.0F;
                        this.ArmRight02.yRot = 0.0F;
                        this.ArmRight02.zRot = -1F;
                        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                        this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
                        // leg
                        addk1 = -2.41309222380736F;
                        addk2 = -2.2689280275926285F;
                        this.LegLeft01.yRot = 0.0F;
                        this.LegLeft01.zRot = -0.27314402793711257F;
                        this.LegLeft02.xRot = 1.4570008595648662F;
                        this.LegLeft02.yRot = 0.0F;
                        this.LegLeft02.zRot = 0.0F;
                        this.LegRight01.yRot = 0.0F;
                        this.LegRight01.zRot = 0.22759093446006054F;
                        this.LegRight02.xRot = 1.0471975511965976F;
                        this.LegRight02.yRot = 0.0F;
                        this.LegRight02.zRot = 0.0F;
                    }
                } else {
                    // [PORT] 1.10.2 -> 1.20.1: normal mount moving translate.
                    this.translateLegacyPose(0F, 0.495F, 0F);


                    // body
                    this.Head.xRot -= 0.7F;
                    this.BodyMain.xRot = 0.35F;
                    this.Hair01.xRot += 0.3F;
                    this.Hair02.xRot += 0.3F;
                    this.Hair03.xRot += 0.3F;
                    this.Skirt01.xRot = -0.32F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.21F;
                    this.Collar01.xRot += 0.1F;
                    this.Collar03.xRot += 0.1F;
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
                }
            }
        } // end ridding

        // 攻擊動作
        if (ent.getAttackTick() > 0) {
            if (ent.getAttackTick() > 14) {
                if (ent.getIsRiding()) {
                    // [PORT] 1.10.2 -> 1.20.1: riding attack startup translate.
                    this.translateLegacyPose(0F, 0.02F, 0F);


                    // body
                    this.Head.xRot *= 0.5F;
                    this.Head.yRot *= 0.75F;
                    this.Head.xRot -= 0.5F;
                    this.BodyMain.xRot = 1.1F;
                    this.Collar01.xRot -= 0.2F;
                    // hair
                    this.Ahoke01.xRot += 0.38F;
                    this.Ahoke01.yRot = 0.8F;
                    this.Ahoke01.zRot = 0.4F;
                    this.Hair01.xRot += 0.2F;
                    this.Hair02.xRot -= 0.1F;
                    this.Hair03.xRot -= 0.1F;
                    addHL1 = -0.6F;
                    addHR1 = -0.6F;
                    addHL2 = -0.5F;
                    addHR2 = -0.5F;
                    // leg
                    addk1 = -1.8F;
                    addk2 = -1.8F;
                    this.LegLeft01.yRot = -0.1F;
                    this.LegRight01.yRot = 0.1F;
                    // equip
                    this.GlowEquipBase.xRot = 0.5F;
                } else {
                    // [PORT] 1.10.2 -> 1.20.1: ground attack startup translate.
                    this.translateLegacyPose(0F, 0.22F, 0F);


                    // body
                    this.Head.xRot *= 0.5F;
                    this.Head.yRot *= 0.75F;
                    this.Head.xRot -= 1.6F;
                    this.BodyMain.xRot = 1.6F;
                    this.Collar01.xRot -= 0.5F;
                    this.Collar03.xRot -= 0.5F;
                    this.Collar04.xRot -= 0.5F;
                    // hair
                    this.Ahoke01.xRot += 0.38F;
                    this.Ahoke01.yRot = 0.8F;
                    this.Ahoke01.zRot = 0.4F;
                    this.Hair01.xRot += 1.0F;
                    this.Hair02.xRot += 0.6F;
                    this.Hair03.xRot += 0.7F;
                    addHL1 = -0.6F;
                    addHR1 = -0.6F;
                    addHL2 = -0.5F;
                    addHR2 = -0.5F;
                    // leg
                    addk1 = -2.2F;
                    addk2 = -2.2F;
                    this.LegLeft01.yRot = -0.1F;
                    this.LegRight01.yRot = 0.1F;
                    // equip
                    this.GlowEquipBase.xRot = 0F;
                }

                // body
                this.Skirt01.xRot = -0.33F;
                this.setLegacyPartOffsetY(this.Skirt01, -0.23F);
                this.Skirt02.xRot = -0.12F;
                this.setLegacyPartOffsetY(this.Skirt02, -0.16F);
                // arm
                this.ArmLeft01.xRot = -1.6F;
                this.ArmLeft01.yRot = -0.2F;
                this.ArmRight01.xRot = -1.2F;
                this.ArmRight01.yRot = 1.2F;
            }
        }

        // 跑道顯示
        // Torpedo visual parts are positioned statically in the constructor; no runtime
        // animation needed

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
        this.HairL01.xRot = angleX * 0.02F + headX - 0.19F + addHL1;
        this.HairL02.xRot = -angleX1 * 0.04F + headX + 0.17F + addHL2;
        this.HairR01.xRot = angleX * 0.02F + headX - 0.19F + addHR1;
        this.HairR02.xRot = -angleX1 * 0.04F + headX + 0.17F + addHR2;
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
