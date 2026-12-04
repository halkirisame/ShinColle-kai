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

public class ModelBattleshipYamato extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "bb_yamato"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Butt;
    private final ModelPart ArmLeft01;
    private final ModelPart ArmRight01;
    private final ModelPart Cloth01;
    private final ModelPart EquipBaseBelt;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart EquipHeadBase;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairL03;
    private final ModelPart HairR02;
    private final ModelPart HairR03;
    private final ModelPart HairBase;
    private final ModelPart Hair00;
    private final ModelPart Hair01;
    private final ModelPart Hair02;
    private final ModelPart Hair03;
    private final ModelPart Hair04;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart AnchorL;
    private final ModelPart AnchorR;
    private final ModelPart LegRight02;
    private final ModelPart EquipLegR01;
    private final ModelPart LegLeft02;
    private final ModelPart EquipLegL01;
    private final ModelPart ArmLeft02;
    private final ModelPart ArmRight02;
    private final ModelPart EquipU01;
    private final ModelPart Cloth02a;
    private final ModelPart EquipRotateBase;
    private final ModelPart EquipBaseM01b;
    private final ModelPart EquipL01;
    private final ModelPart EquipR01;
    private final ModelPart EquipL02;
    private final ModelPart EquipL03;
    private final ModelPart EquipL04;
    private final ModelPart EquipLCBase01;
    private final ModelPart EquipLC2Base01;
    private final ModelPart EquipLC3Base01;
    private final ModelPart EquipLC2Base02;
    private final ModelPart EquipLC201a;
    private final ModelPart EquipLC202a;
    private final ModelPart EquipLC203a;
    private final ModelPart EquipLC3Base02;
    private final ModelPart EquipLCBase02;
    private final ModelPart EquipLC01a;
    private final ModelPart EquipLC02a;
    private final ModelPart EquipLC03a;
    private final ModelPart EquipR02;
    private final ModelPart EquipMCBase01a;
    private final ModelPart EquipR03;
    private final ModelPart EquipRCBase01;
    private final ModelPart EquipR04;
    private final ModelPart EquipRCBase02;
    private final ModelPart EquipRC01a;
    private final ModelPart EquipRC02a;
    private final ModelPart EquipRC03a;
    private final ModelPart EquipRC2Base01;
    private final ModelPart EquipRC3Base01;
    private final ModelPart EquipRC2Base02;
    private final ModelPart EquipRC201a;
    private final ModelPart EquipRC202a;
    private final ModelPart EquipRC203a;
    private final ModelPart EquipRC3Base02;
    private final ModelPart EquipLCBase01_1;
    private final ModelPart EquipLCBase02_1;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;

    public ModelBattleshipYamato(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.Cloth01 = this.BodyMain.getChild("Cloth01");
        this.EquipBaseBelt = this.BodyMain.getChild("EquipBaseBelt");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.Cloth02a = this.Cloth01.getChild("Cloth02a");
        this.EquipRotateBase = this.EquipBaseBelt.getChild("EquipRotateBase");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.Head = this.Neck.getChild("Head");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.AnchorL = this.Butt.getChild("AnchorL");
        this.AnchorR = this.Butt.getChild("AnchorR");
        this.EquipBaseM01b = this.EquipRotateBase.getChild("EquipBaseM01b");
        this.EquipU01 = this.ArmRight02.getChild("EquipU01");
        this.EquipHeadBase = this.Head.getChild("EquipHeadBase");
        this.Hair = this.Head.getChild("Hair");
        this.HairMain = this.Head.getChild("HairMain");
        this.EquipLegL01 = this.LegLeft01.getChild("EquipLegL01");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.EquipLegR01 = this.LegRight01.getChild("EquipLegR01");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.EquipR01 = this.EquipBaseM01b.getChild("EquipR01");
        this.EquipL01 = this.EquipBaseM01b.getChild("EquipL01");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairBase = this.HairMain.getChild("HairBase");
        this.EquipR02 = this.EquipR01.getChild("EquipR02");
        this.EquipMCBase01a = this.EquipR01.getChild("EquipMCBase01a");
        this.EquipL02 = this.EquipL01.getChild("EquipL02");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.Hair00 = this.HairBase.getChild("Hair00");
        this.EquipR03 = this.EquipR02.getChild("EquipR03");
        this.EquipLCBase01_1 = this.EquipMCBase01a.getChild("EquipLCBase01_1");
        this.EquipL03 = this.EquipL02.getChild("EquipL03");
        this.HairR03 = this.HairR02.getChild("HairR03");
        this.HairL03 = this.HairL02.getChild("HairL03");
        this.Hair01 = this.Hair00.getChild("Hair01");
        this.EquipRCBase01 = this.EquipR03.getChild("EquipRCBase01");
        this.EquipR04 = this.EquipR03.getChild("EquipR04");
        this.EquipLCBase02_1 = this.EquipLCBase01_1.getChild("EquipLCBase02_1");
        this.EquipLCBase01 = this.EquipL03.getChild("EquipLCBase01");
        this.EquipL04 = this.EquipL03.getChild("EquipL04");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.EquipRCBase02 = this.EquipRCBase01.getChild("EquipRCBase02");
        this.EquipRC3Base01 = this.EquipR04.getChild("EquipRC3Base01");
        this.EquipRC2Base01 = this.EquipR04.getChild("EquipRC2Base01");
        this.EquipLCBase02 = this.EquipLCBase01.getChild("EquipLCBase02");
        this.EquipLC2Base01 = this.EquipL04.getChild("EquipLC2Base01");
        this.EquipLC3Base01 = this.EquipL04.getChild("EquipLC3Base01");
        this.Hair03 = this.Hair02.getChild("Hair03");
        this.EquipRC02a = this.EquipRCBase02.getChild("EquipRC02a");
        this.EquipRC03a = this.EquipRCBase02.getChild("EquipRC03a");
        this.EquipRC01a = this.EquipRCBase02.getChild("EquipRC01a");
        this.EquipRC3Base02 = this.EquipRC3Base01.getChild("EquipRC3Base02");
        this.EquipRC2Base02 = this.EquipRC2Base01.getChild("EquipRC2Base02");
        this.EquipLC02a = this.EquipLCBase02.getChild("EquipLC02a");
        this.EquipLC03a = this.EquipLCBase02.getChild("EquipLC03a");
        this.EquipLC01a = this.EquipLCBase02.getChild("EquipLC01a");
        this.EquipLC2Base02 = this.EquipLC2Base01.getChild("EquipLC2Base02");
        this.EquipLC3Base02 = this.EquipLC3Base01.getChild("EquipLC3Base02");
        this.Hair04 = this.Hair03.getChild("Hair04");
        this.EquipRC203a = this.EquipRC2Base02.getChild("EquipRC203a");
        this.EquipRC202a = this.EquipRC2Base02.getChild("EquipRC202a");
        this.EquipRC201a = this.EquipRC2Base02.getChild("EquipRC201a");
        this.EquipLC203a = this.EquipLC2Base02.getChild("EquipLC203a");
        this.EquipLC201a = this.EquipLC2Base02.getChild("EquipLC201a");
        this.EquipLC202a = this.EquipLC2Base02.getChild("EquipLC202a");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.07F, 1.04F, -0.03F};
        this.offsetBlock = new float[] {0.07F, 1.04F, -0.03F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        addMirroredBox(bodyMain, "BoobL", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                3.7F, -8.5F, -3.5F, -0.6981317007977318F, 0.13962634015954636F, 0.08726646259971647F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 0, 29,
                -2.0F, -1.0F, -2.5F, 5.0F, 14.0F, 5.0F,
                7.8F, -9.7F, -0.7F, 0.20943951023931953F, 0.0F, -0.2617993877991494F);
        addMirroredBox(armLeft01, "ArmLeft02", 20, 29, -5.0F, 0.0F, -5.0F, 5.0F, 14.0F, 5.0F, 3.0F, 13.0F, 2.5F);
        addMirroredBox(armLeft01, "ArmLeft01a", 25, 69, -3.0F, 0.0F, -3.0F, 6.0F, 4.0F, 6.0F, 0.5F, 5.5F, 0.0F);
        addBox(bodyMain, "BoobR", 33, 101,
                -3.5F, 0.0F, 0.0F, 7.0F, 5.0F, 5.0F,
                -3.7F, -8.5F, -3.5F, -0.6981317007977318F, -0.13962634015954636F, -0.08726646259971647F);
        PartDefinition cloth01 = addBox(bodyMain, "Cloth01", 0, 0,
                -6.0F, 0.0F, -4.0F, 12.0F, 4.0F, 8.0F, 0.0F, -11.3F, -0.3F);
        PartDefinition cloth02a = addBox(cloth01, "Cloth02a", 21, 62,
                -3.5F, 0.0F, 0.0F, 7.0F, 4.0F, 0.0F, 0.0F, 3.2F, -4.0F, -0.6981317007977318F, 0.0F, 0.0F);
        addBox(cloth02a, "Cloth02b", 24, 66,
                -1.0F, 0.0F, 0.0F, 2.0F, 3.0F, 0.0F, 0.0F, 4.0F, 0.0F, 0.9424777960769379F, 0.0F, 0.0F);
        PartDefinition equipBaseBelt = addBox(bodyMain, "EquipBaseBelt", 66, 0,
                -8.0F, 0.7F, -2.0F, 16.0F, 4.0F, 14.0F, 0.0F, 2.0F, -2.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition equipRotateBase = addBox(equipBaseBelt, "EquipRotateBase", 128, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 10.0F);
        addBox(equipRotateBase, "EquipBaseM01a", 128, 0,
                2.5F, 0.0F, -1.0F, 5.0F, 4.0F, 9.0F, 0.0F, 0.0F, -1.0F, 0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition equipBaseM01b = addBox(equipRotateBase, "EquipBaseM01b", 128, 0,
                -7.5F, 0.0F, -1.0F, 5.0F, 4.0F, 9.0F, 0.0F, 0.0F, -1.0F, 0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition equipR01 = addBox(equipBaseM01b, "EquipR01", 128, 0,
                -16.0F, 0.0F, 0.0F, 16.0F, 8.0F, 5.0F, 0.0F, 5.5F, 3.0F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(equipR01, "EquipMCBase01b", 128, 0,
                -4.0F, 0.0F, 0.0F, 4.0F, 10.0F, 5.0F, -8.0F, 8.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition equipR02 = addBox(equipR01, "EquipR02", 128, 0,
                -13.0F, 0.0F, 0.0F, 13.0F, 10.0F, 5.0F, -13.5F, -0.5F, 0.6F, 0.0F, -0.5235987755982988F, 0.0F);
        PartDefinition equipR03 = addBox(equipR02, "EquipR03", 128, 29,
                -6.0F, 0.0F, -14.0F, 6.0F, 22.0F, 17.0F, -10.5F, -2.5F, -1.0F, 0.0F, 0.6981317007977318F, 0.0F);
        PartDefinition equipRCBase01 = addBox(equipR03, "EquipRCBase01", 196, 16,
                -8.5F, -5.0F, -7.0F, 16.0F, 9.0F, 14.0F, -3.0F, 3.0F, -5.5F);
        PartDefinition equipRCBase02 = addBox(equipRCBase01, "EquipRCBase02", 128, 0,
                -8.5F, -8.0F, -7.0F, 17.0F, 8.0F, 21.0F, -0.5F, -4.5F, -2.0F, -0.05235987755982988F, 0.0F, 0.0F);
        addMirroredBox(equipRCBase02, "EquipRCRadar02", 58, 0, 0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, -13.3F, -7.0F, 5.0F);
        addBox(equipRCBase02, "EquipRCRadar01", 58, 0, 0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, 8.3F, -7.0F, 5.0F);
        PartDefinition equipRC02a = addBox(equipRCBase02, "EquipRC02a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 0.0F, -4.5F, -6.0F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(equipRC02a, "EquipRC02b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipRC03a = addBox(equipRCBase02, "EquipRC03a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 5.0F, -4.5F, -6.0F, -0.3490658503988659F, 0.0F, 0.0F);
        addBox(equipRC03a, "EquipRC03b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipRC01a = addBox(equipRCBase02, "EquipRC01a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, -5.0F, -4.5F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipRC01a, "EquipRC01b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipR04 = addBox(equipR03, "EquipR04", 128, 70,
                -6.0F, 0.0F, -13.0F, 6.0F, 11.0F, 13.0F, 0.0F, 11.0F, -12.7F, 0.0F, -0.20943951023931953F, 0.0F);
        PartDefinition equipRC3Base01 = addBox(equipR04, "EquipRC3Base01", 211, 23,
                -4.0F, 0.0F, 0.0F, 8.0F, 2.0F, 7.0F, -7.0F, 5.0F, -12.0F, 0.0F, 0.0F, -1.5707963267948966F);
        PartDefinition equipRC3Base02 = addBox(equipRC3Base01, "EquipRC3Base02", 128, 0,
                -4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 10.0F,
                0.0F, 0.5F, 4.0F, -0.05235987755982988F, -0.18203784098300857F, 0.0F);
        PartDefinition equipRC302a = addBox(equipRC3Base02, "EquipRC302a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipRC302a, "EquipRC302b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        addMirroredBox(equipRC3Base02, "EquipRC3Radar02", 128, 38,
                0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, -6.4F, -4.0F, -1.0F);
        PartDefinition equipRC303a = addBox(equipRC3Base02, "EquipRC303a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 2.6F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipRC303a, "EquipRC303b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        addBox(equipRC3Base02, "EquipRC3Radar01", 128, 38, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, 4.4F, -4.0F, -1.0F);
        PartDefinition equipRC301a = addBox(equipRC3Base02, "EquipRC301a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, -2.6F, -3.0F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipRC301a, "EquipRC301b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipRC2Base01 = addBox(equipR04, "EquipRC2Base01", 211, 23,
                -4.0F, 0.0F, 0.0F, 8.0F, 6.0F, 7.0F, -2.5F, -4.0F, -10.5F);
        PartDefinition equipRC2Base02 = addBox(equipRC2Base01, "EquipRC2Base02", 128, 0,
                -4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 10.0F, 0.0F, 0.5F, 4.0F, -0.05235987755982988F, 0.0F, 0.0F);
        addMirroredBox(equipRC2Base02, "EquipRC2Radar02", 128, 38,
                0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, -6.4F, -4.0F, -1.0F);
        addBox(equipRC2Base02, "EquipRC2Radar01", 128, 38, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, 4.4F, -4.0F, -1.0F);
        PartDefinition equipRC203a = addBox(equipRC2Base02, "EquipRC203a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 2.6F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipRC203a, "EquipRC203b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipRC202a = addBox(equipRC2Base02, "EquipRC202a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipRC202a, "EquipRC202b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipRC201a = addBox(equipRC2Base02, "EquipRC201a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, -2.6F, -3.0F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipRC201a, "EquipRC201b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        addBox(equipR04, "EquipR05", 174, 36,
                0.0F, 0.0F, -10.0F, 5.0F, 13.0F, 10.0F, -6.0F, -2.5F, -13.0F, 0.0F, -0.7853981633974483F, 0.0F);
        PartDefinition equipMCBase01a = addBox(equipR01, "EquipMCBase01a", 128, 0,
                0.0F, 0.0F, 0.0F, 4.0F, 10.0F, 5.0F, 8.0F, 8.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition equipLCBase01_1 = addBox(equipMCBase01a, "EquipLCBase01_1", 196, 16,
                -8.0F, -5.0F, -7.0F, 16.0F, 8.0F, 14.0F, -8.0F, 7.0F, 3.0F, -2.5953045977155678F, 0.0F, 0.0F);
        PartDefinition equipLCBase02_1 = addBox(equipLCBase01_1, "EquipLCBase02_1", 128, 0,
                -8.5F, -8.0F, -10.0F, 17.0F, 8.0F, 21.0F,
                0.5F, -4.5F, 0.0F, -0.05235987755982988F, 3.141592653589793F, 0.0F);
        addMirroredBox(equipLCBase02_1, "EquipMCRadar02", 58, 0,
                0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, -13.3F, -7.0F, 2.0F);
        PartDefinition equipLC02a_1 = addBox(equipLCBase02_1, "EquipLC02a_1", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 0.0F, -4.5F, -9.0F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipLC02a_1, "EquipLC02b_1", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipLC01a_1 = addBox(equipLCBase02_1, "EquipLC01a_1", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, -5.0F, -4.5F, -9.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipLC01a_1, "EquipLC01b_1", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipLC03a_1 = addBox(equipLCBase02_1, "EquipLC03a_1", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 5.0F, -4.5F, -9.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC03a_1, "EquipLC03b_1", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        addBox(equipLCBase02_1, "EquipMCRadar01", 58, 0, 0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, 8.3F, -7.0F, 2.0F);
        PartDefinition equipL01 = addBox(equipBaseM01b, "EquipL01", 128, 0,
                0.0F, 0.0F, 0.0F, 16.0F, 8.0F, 5.0F, 0.0F, 5.5F, 3.0F, -0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition equipL02 = addBox(equipL01, "EquipL02", 128, 0,
                0.0F, 0.0F, 0.0F, 13.0F, 10.0F, 5.0F, 13.5F, -0.5F, 0.6F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition equipL03 = addBox(equipL02, "EquipL03", 128, 29,
                0.0F, 0.0F, -14.0F, 6.0F, 22.0F, 17.0F, 10.5F, -2.5F, -1.0F, 0.0F, -0.6981317007977318F, 0.0F);
        PartDefinition equipLCBase01 = addBox(equipL03, "EquipLCBase01", 196, 16,
                -7.5F, -5.0F, -7.0F, 16.0F, 9.0F, 14.0F, 3.0F, 3.0F, -5.5F);
        PartDefinition equipLCBase02 = addBox(equipLCBase01, "EquipLCBase02", 128, 0,
                -8.5F, -8.0F, -7.0F, 17.0F, 8.0F, 21.0F, 0.5F, -4.5F, -2.0F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition equipLC02a = addBox(equipLCBase02, "EquipLC02a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 0.0F, -4.5F, -6.0F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipLC02a, "EquipLC02b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        addMirroredBox(equipLCBase02, "EquipLCRadar02", 58, 0, 0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, -13.3F, -7.0F, 5.0F);
        addBox(equipLCBase02, "EquipLCRadar01", 58, 0, 0.0F, 0.0F, 0.0F, 5.0F, 4.0F, 6.0F, 8.3F, -7.0F, 5.0F);
        PartDefinition equipLC03a = addBox(equipLCBase02, "EquipLC03a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, 5.0F, -4.5F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC03a, "EquipLC03b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipLC01a = addBox(equipLCBase02, "EquipLC01a", 128, 118,
                -2.0F, -2.0F, -5.0F, 4.0F, 4.0F, 6.0F, -5.0F, -4.5F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipLC01a, "EquipLC01b", 204, 39, -1.5F, -1.5F, -17.0F, 3.0F, 3.0F, 17.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition equipL04 = addBox(equipL03, "EquipL04", 128, 70,
                0.0F, 0.0F, -13.0F, 6.0F, 11.0F, 13.0F, 0.0F, 11.0F, -12.7F, 0.0F, 0.20943951023931953F, 0.0F);
        PartDefinition equipLC2Base01 = addBox(equipL04, "EquipLC2Base01", 211, 23,
                -4.0F, 0.0F, 0.0F, 8.0F, 6.0F, 7.0F, 2.5F, -4.0F, -10.5F);
        PartDefinition equipLC2Base02 = addBox(equipLC2Base01, "EquipLC2Base02", 128, 0,
                -4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 10.0F,
                0.0F, 0.5F, 4.0F, -0.05235987755982988F, -0.27314402793711257F, 0.0F);
        PartDefinition equipLC203a = addBox(equipLC2Base02, "EquipLC203a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 2.6F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC203a, "EquipLC203b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        addMirroredBox(equipLC2Base02, "EquipLC2Radar02", 128, 38,
                0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, -6.4F, -4.0F, -1.0F);
        addBox(equipLC2Base02, "EquipLC2Radar01", 128, 38, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, 4.4F, -4.0F, -1.0F);
        PartDefinition equipLC201a = addBox(equipLC2Base02, "EquipLC201a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, -2.6F, -3.0F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipLC201a, "EquipLC201b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipLC202a = addBox(equipLC2Base02, "EquipLC202a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC202a, "EquipLC202b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipLC3Base01 = addBox(equipL04, "EquipLC3Base01", 211, 23,
                -4.0F, 0.0F, 0.0F, 8.0F, 2.0F, 7.0F, 7.0F, 5.0F, -12.0F, 0.0F, 0.0F, 1.5707963267948966F);
        PartDefinition equipLC3Base02 = addBox(equipLC3Base01, "EquipLC3Base02", 128, 0,
                -4.5F, -5.0F, -5.5F, 9.0F, 5.0F, 10.0F,
                0.0F, 0.5F, 4.0F, 0.05235987755982988F, 0.136659280431156F, 0.0F);
        addMirroredBox(equipLC3Base02, "EquipLC3Radar02", 128, 38,
                0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, -6.4F, -4.0F, -1.0F);
        addBox(equipLC3Base02, "EquipLC3Radar01", 128, 38, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.0F, 4.4F, -4.0F, -1.0F);
        PartDefinition equipLC303a = addBox(equipLC3Base02, "EquipLC303a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 2.6F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC303a, "EquipLC303b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipLC302a = addBox(equipLC3Base02, "EquipLC302a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, 0.0F, -3.0F, -6.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(equipLC302a, "EquipLC302b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        PartDefinition equipLC301a = addBox(equipLC3Base02, "EquipLC301a", 128, 122,
                -1.0F, -1.0F, -2.0F, 2.0F, 2.0F, 3.0F, -2.6F, -3.0F, -6.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(equipLC301a, "EquipLC301b", 163, 30, -0.5F, -0.5F, -9.0F, 1.0F, 1.0F, 9.0F, 0.0F, 0.0F, -2.0F);
        addBox(equipL04, "EquipL05", 174, 36,
                -5.0F, 0.0F, -10.0F, 5.0F, 13.0F, 10.0F, 6.0F, -2.5F, -13.0F, 0.0F, 0.7853981633974483F, 0.0F);
        PartDefinition equipBaseM02 = addBox(equipBaseM01b, "EquipBaseM02", 128, 0,
                -9.0F, 0.0F, 0.0F, 18.0F, 10.0F, 4.0F, 0.0F, -1.3F, 7.7F, -0.5918411493512771F, 0.0F, 0.0F);
        addBox(equipBaseM02, "EquipBaseM03", 128, 95,
                -3.5F, -15.0F, 0.0F, 7.0F, 15.0F, 7.0F, 0.0F, 6.0F, -2.5F, -0.6981317007977318F, 0.0F, 0.0F);
        addBox(equipBaseBelt, "EquipBaseBelt2", 210, 0, -7.0F, 0.0F, -4.0F, 14.0F, 6.0F, 8.0F, 0.0F, -8.7F, 2.5F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 0, 29,
                -3.0F, -1.0F, -2.5F, 5.0F, 14.0F, 5.0F,
                -7.8F, -9.7F, -0.7F, 0.2617993877991494F, 0.0F, 0.20943951023931953F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 20, 29,
                0.0F, 0.0F, -5.0F, 5.0F, 14.0F, 5.0F, -3.0F, 13.0F, 2.5F, -1.48352986419518F, 0.0F, 0.0F);
        PartDefinition equipU01 = addBox(armRight02, "EquipU01", 128, 0,
                0.0F, -4.0F, 0.0F, 1.0F, 7.0F, 1.0F, 1.5F, 13.0F, -5.0F, -1.7453F, 2.4086F, -1.9199F);
        addBox(equipU01, "EquipU01a", 128, 0, 0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -12.0F, 0.0F);
        PartDefinition equipU02 = addBox(equipU01, "EquipU02", 222, 32,
                -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 0.5F, -15.0F, 0.5F);
        addBox(equipU02, "EquipU09a", 128, 0,
                0.0F, 0.0F, 0.0F, 10.0F, 1.0F, 1.0F, -5.0F, -23.0F, 6.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition equipU06 = addBox(equipU02, "EquipU06", 166, 60,
                -8.0F, 0.0F, -8.0F, 16.0F, 1.0F, 16.0F,
                0.0F, -31.1F, 5.5F, -0.13788101090755206F, 0.7853981633974483F, -0.09599310885968812F);
        PartDefinition equipU07 = addBox(equipU06, "EquipU07", 214, 66,
                0.0F, -1.0F, 0.0F, 9.0F, 1.0F, 9.0F, -4.5F, 0.0F, -4.5F);
        addBox(equipU07, "EquipU08", 214, 61, 0.0F, -2.0F, 0.0F, 4.0F, 1.0F, 4.0F, 2.5F, 0.0F, 2.5F);
        addBox(equipU02, "EquipU09b", 128, 0,
                -0.4F, 0.0F, 0.0F, 1.0F, 1.0F, 11.0F,
                0.0F, -24.0F, -3.0F, 0.0F, 0.5061454830783556F, 0.2617993877991494F);
        PartDefinition equipU04a = addBox(equipU02, "EquipU04a", 128, 0,
                -0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F,
                0.2F, 0.1F, 0.3F, -0.2617993877991494F, 0.0F, 0.20943951023931953F);
        PartDefinition equipU04b = addBox(equipU04a, "EquipU04b", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, -0.5F, -16.0F, -0.5F);
        PartDefinition equipU04c = addBox(equipU04b, "EquipU04c", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        addBox(equipU04c, "EquipU04d", 128, 0, 0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        PartDefinition equipU03a = addBox(equipU02, "EquipU03a", 128, 0,
                -0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F, 0.0F, 0.1F, -0.3F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition equipU03b = addBox(equipU03a, "EquipU03b", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, -0.5F, -16.0F, -0.5F);
        PartDefinition equipU03c = addBox(equipU03b, "EquipU03c", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        addBox(equipU03c, "EquipU03d", 128, 0, 0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        PartDefinition equipU05a = addBox(equipU02, "EquipU05a", 128, 0,
                -0.5F, -8.0F, -0.5F, 1.0F, 8.0F, 1.0F,
                -0.2F, 0.1F, 0.3F, -0.2617993877991494F, 0.0F, -0.20943951023931953F);
        PartDefinition equipU05b = addBox(equipU05a, "EquipU05b", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, -0.5F, -16.0F, -0.5F);
        PartDefinition equipU05c = addBox(equipU05b, "EquipU05c", 128, 0,
                0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        addBox(equipU05c, "EquipU05d", 128, 0, 0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, -8.0F, 0.0F);
        addBox(equipU02, "EquipU09c", 128, 0,
                -0.6F, 0.0F, 0.0F, 1.0F, 1.0F, 11.0F,
                0.0F, -24.0F, -3.0F, 0.0F, -0.5061454830783556F, -0.2617993877991494F);
        addBox(equipU01, "EquipU01b", 128, 0, 0.0F, 0.0F, 0.0F, 1.0F, 8.0F, 1.0F, 0.0F, 3.0F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 0, 16,
                -4.5F, -2.0F, -5.0F, 9.0F, 3.0F, 9.0F, 0.0F, -10.7F, -0.2F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition equipHeadBase = addBox(head, "EquipHeadBase", 128, 0,
                -8.0F, 0.0F, 0.0F, 16.0F, 4.0F, 9.0F, 0.0F, -9.5F, 0.0F);
        PartDefinition headEquip02a = addBox(equipHeadBase, "HeadEquip02a", 128, 0,
                -2.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, -8.0F, 0.2F, 5.0F);
        addBox(headEquip02a, "HeadEquip02d", 91, 64, 0.0F, 0.0F, 0.0F, 0.0F, 4.0F, 2.0F, -3.5F, 0.2F, -1.0F);
        PartDefinition headEquip02b = addBox(headEquip02a, "HeadEquip02b", 128, 0,
                -4.0F, -1.0F, -1.0F, 4.0F, 1.0F, 2.0F, -2.0F, 1.5F, 0.5F);
        addBox(headEquip02b, "HeadEquip02b2", 128, 0, -1.5F, -1.5F, 0.0F, 3.0F, 2.0F, 3.0F, -4.0F, 0.0F, -2.0F);
        addMirroredBox(headEquip02a, "HeadEquip02c", 43, 82, 0.0F, 0.0F, 0.0F, 7.0F, 4.0F, 0.0F, -7.0F, -3.5F, 0.5F);
        PartDefinition headEquip01a = addBox(equipHeadBase, "HeadEquip01a", 128, 0,
                0.0F, 0.0F, -2.0F, 2.0F, 3.0F, 4.0F, 8.0F, 0.2F, 5.0F);
        addBox(headEquip01a, "HeadEquip01d", 91, 64, 0.0F, 0.0F, 0.0F, 0.0F, 4.0F, 2.0F, 3.5F, 0.2F, -1.0F);
        addBox(headEquip01a, "HeadEquip01c", 43, 82, 0.0F, 0.0F, 0.0F, 7.0F, 4.0F, 0.0F, 0.0F, -3.5F, 0.5F);
        PartDefinition headEquip01b = addMirroredBox(headEquip01a, "HeadEquip01b", 128, 0,
                0.0F, -1.0F, -1.0F, 4.0F, 1.0F, 2.0F, 2.0F, 1.5F, 0.5F);
        addBox(headEquip01b, "HeadEquip01b2", 128, 0, -1.5F, -1.5F, 0.0F, 3.0F, 2.0F, 3.0F, 4.0F, 0.0F, -2.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 81, -8.0F, -8.0F, -7.4F, 16.0F, 12.0F, 8.0F, 0.0F, -7.2F, 0.0F);
        PartDefinition hairR01 = addMirroredBox(hair, "HairR01", 40, 89,
                -1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 3.0F,
                -7.0F, 1.0F, -3.0F, -0.40142572795869574F, 0.17453292519943295F, -0.08726646259971647F);
        PartDefinition hairR02 = addMirroredBox(hairR01, "HairR02", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F, 0.2F, 8.0F, 0.3F, 0.296705972839036F, 0.0F, 0.3141592653589793F);
        addMirroredBox(hairR02, "HairR03", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F,
                0.1F, 9.0F, 0.1F, 0.13962634015954636F, 0.0F, -0.22689280275926282F);
        addBox(hair, "HairU01", 56, 23, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -8.8F, -5.7F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 40, 89,
                -1.0F, 0.0F, 0.0F, 2.0F, 9.0F, 3.0F,
                7.0F, 1.0F, -3.0F, -0.3665191429188092F, -0.17453292519943295F, 0.08726646259971647F);
        PartDefinition hairL02 = addBox(hairL01, "HairL02", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F,
                -0.2F, 8.0F, 0.3F, 0.22689280275926282F, 0.0F, -0.3141592653589793F);
        addBox(hairL02, "HairL03", 86, 101,
                -1.0F, 0.0F, 0.0F, 2.0F, 10.0F, 2.0F,
                -0.1F, 9.0F, 0.1F, 0.17453292519943295F, 0.0F, 0.22689280275926282F);
        addBox(hair, "Ahoke", 104, 29,
                0.0F, -4.0F, -11.5F, 0.0F, 12.0F, 12.0F,
                0.0F, -9.0F, -5.5F, 0.17453292519943295F, 0.6981317007977318F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 159, 107,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hairBase = addBox(hairMain, "HairBase", 102, 35,
                -5.0F, 0.0F, -0.7F, 10.0F, 3.0F, 3.0F, 0.0F, -0.5F, 5.5F, 0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition hair00 = addBox(hairBase, "Hair00", 170, 81,
                -3.5F, 0.0F, -4.0F, 7.0F, 7.0F, 6.0F, 0.0F, 0.2F, 2.5F);
        PartDefinition hair01 = addBox(hair00, "Hair01", 166, 78,
                -4.0F, -1.0F, -0.2F, 8.0F, 20.0F, 9.0F,
                0.0F, 0.7F, 1.3F, -0.7285004297824331F, 0.0F, -0.36425021489121656F);
        PartDefinition hair02 = addMirroredBox(hair01, "Hair02", 169, 80,
                -3.5F, 0.0F, -3.5F, 7.0F, 18.0F, 7.0F,
                0.0F, 16.5F, 5.0F, -0.3490658503988659F, 0.0F, -0.27314402793711257F);
        PartDefinition hair03 = addBox(hair02, "Hair03", 170, 81,
                -3.5F, 0.0F, -4.0F, 7.0F, 16.0F, 6.0F,
                0.0F, 15.0F, 1.0F, 0.2617993877991494F, 0.0F, 0.36425021489121656F);
        addBox(hair03, "Hair04", 209, 108,
                -3.0F, 0.0F, -3.2F, 6.0F, 15.0F, 5.0F,
                0.0F, 13.0F, 0.0F, -0.3490658503988659F, 0.0F, 0.27314402793711257F);
        PartDefinition butt = addBox(bodyMain, "Butt", 52, 65,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3141592653589793F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 63,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.2792526803190927F, 0.0F, 0.13962634015954636F);
        PartDefinition equipLegL01 = addMirroredBox(legLeft01, "EquipLegL01", 154, 12,
                -3.5F, 0.0F, -3.5F, 7.0F, 2.0F, 7.0F, 0.0F, 9.0F, 0.0F);
        addBox(equipLegL01, "EquipLegL02c", 0, 84,
                0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, 3.2F, -0.7F, -2.5F, 0.0F, 0.0F, -0.05235987755982988F);
        addBox(equipLegL01, "EquipLegL02a", 0, 84,
                0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, 3.4F, -0.9F, -0.9F, 0.0F, 0.0F, -0.05235987755982988F);
        addBox(equipLegL01, "EquipLegL02b", 0, 84,
                0.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, 3.2F, -0.7F, 0.7F, 0.0F, 0.0F, -0.05235987755982988F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 83,
                -3.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addMirroredBox(legLeft02, "ShoesL01", 18, 80, -3.5F, 0.0F, -0.5F, 7.0F, 2.0F, 7.0F, 0.0F, 7.0F, 0.0F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 0, 48,
                -8.5F, 0.0F, -6.0F, 17.0F, 4.0F, 9.0F, 0.0F, 2.3F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 42, 51,
                -9.0F, 0.0F, -6.0F, 18.0F, 4.0F, 10.0F, 0.0F, 2.9F, -0.4F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 226, 83,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.13962634015954636F, 0.0F, -0.13962634015954636F);
        PartDefinition equipLegR01 = addBox(legRight01, "EquipLegR01", 133, 8,
                -3.5F, 0.0F, -3.5F, 7.0F, 2.0F, 7.0F, 0.0F, 9.0F, 0.0F);
        addBox(equipLegR01, "EquipLegR02a", 0, 84,
                -1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, -3.2F, -0.7F, -2.5F, 0.0F, 0.0F, 0.05235987755982988F);
        addBox(equipLegR01, "EquipLegR02c", 0, 84,
                -1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, -3.2F, -0.7F, 0.7F, 0.0F, 0.0F, 0.05235987755982988F);
        addBox(equipLegR01, "EquipLegR02b", 0, 84,
                -1.0F, 0.0F, 0.0F, 1.0F, 4.0F, 1.0F, -3.4F, -0.8F, -0.9F, 0.0F, 0.0F, 0.05235987755982988F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 201, 83,
                -3.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 0.0F, 14.0F, -3.0F);
        addBox(legRight02, "ShoesR01", 18, 80, -3.5F, 0.0F, -0.5F, 7.0F, 2.0F, 7.0F, 0.0F, 7.0F, 0.0F);
        addMirroredBox(butt, "AnchorL", 24, 90,
                0.0F, 0.0F, -3.0F, 1.0F, 7.0F, 6.0F, 7.7F, 2.0F, -2.0F, 0.0F, 0.0F, -0.3490658503988659F);
        addBox(butt, "AnchorR", 24, 90,
                -1.0F, 0.0F, -3.0F, 1.0F, 7.0F, 6.0F, -7.7F, 2.0F, -2.0F, 0.0F, 0.0F, 0.3490658503988659F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.7F, -0.2F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.0F, 0.0F);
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
                this.scale = 2F;
                this.offsetY = -0.73F;
                break;
            case 2:
                this.scale = 1.5F;
                this.offsetY = -0.48F;
                break;
            case 1:
                this.scale = 1F;
                this.offsetY = 0.02F;
                break;
            default:
                this.scale = 0.5F;
                this.offsetY = 1.53F;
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
        this.EquipBaseBelt.visible = !flag;

        flag = !EmotionHelper.checkModelState(1, state);
        this.EquipHeadBase.visible = !flag;

        flag = !EmotionHelper.checkModelState(2, state);
        this.EquipU01.visible = !flag;

        flag = !EmotionHelper.checkModelState(3, state);
        this.EquipLegR01.visible = !flag;
        this.EquipLegL01.visible = !flag;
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

        this.translateLegacyPose(0F, 0.58F + 0.22F * ent.getScaleLevel(), 0F);

        this.setFaceHungry(ent);

        // 頭部
        this.Head.xRot = -0.2618F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        // 胸部
        this.BoobL.xRot = -1.0F;
        this.BoobR.xRot = -1.0F;
        this.Cloth02a.xRot = -1.0F;
        // Body
        this.Ahoke.yRot = -1.0F;
        this.BodyMain.xRot = 1.2217F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 1.2217F;
        this.Butt.xRot = -0.05F;
        // hair
        this.Hair01.xRot = -0.72F;
        this.Hair01.zRot = -0.36F;
        this.Hair02.xRot = -0.35F;
        this.Hair02.zRot = -0.15F;
        this.Hair03.xRot = 0.26F;
        this.Hair03.zRot = 0.36F;
        this.Hair04.xRot = -0.35F;
        this.Hair04.zRot = 0.1F;
        this.HairL01.zRot = 0.0873F;
        this.HairL02.zRot = -0.3142F;
        this.HairL03.zRot = 0.18F;
        this.HairR01.zRot = -0.0873F;
        this.HairR02.zRot = -1.2217F;
        this.HairR03.zRot = -0.15F;
        this.HairL01.xRot = -0.28F;
        this.HairL02.xRot = 0.15F;
        this.HairL03.xRot = 0.05F;
        this.HairR01.xRot = -0.35F;
        this.HairR02.xRot = 0.18F;
        this.HairR03.xRot = 0.02F;
        // arm
        this.ArmLeft01.xRot = -0.35F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = -3F;
        this.ArmLeft02.xRot = 0F;
        this.ArmRight01.xRot = -0.35F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -0.35F;
        this.ArmRight02.xRot = 0F;
        this.ArmRight02.zRot = -0.8727F;
        // leg
        this.LegLeft01.xRot = -0.14F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.09F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.xRot = -1.2217F;
        this.LegRight01.yRot = -0.5236F;
        this.LegRight01.zRot = 0F;
        this.LegRight02.xRot = 1.0472F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        this.AnchorL.xRot = -0.2F;
        this.AnchorR.xRot = -0.2F;
        this.AnchorR.zRot = 0.35F;
        // equip
        this.EquipU01.visible = false;
        this.EquipBaseBelt.visible = false;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleX1 = Mth.cos(f2 * 0.08F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.08F + 0.6F + f * 0.5F);
        float angleX3 = Mth.cos(f2 * 0.08F + 0.9F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;
        boolean showCannon = EmotionHelper.checkModelState(0, ent.getStateEmotion(ID.S.State));
        boolean showUmbrella = EmotionHelper.checkModelState(2, ent.getStateEmotion(ID.S.State));

        // 水上漂浮
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);

        }

        // leg move
        addk1 = angleAdd1 * 0.5F - 0.2793F; // LegLeft01
        addk2 = angleAdd2 * 0.5F - 0.1396F; // LegRight01

        // 移動頭部使其看人
        this.Head.xRot = f4 * 0.014F - 0.1047F; // 上下角度
        this.Head.yRot = f3 * 0.01F; // 左右角度

        // 正常站立動作
        // 胸部
        this.BoobL.xRot = angleX * 0.06F - 0.75F;
        this.BoobR.xRot = angleX * 0.06F - 0.75F;
        this.Cloth02a.xRot = angleX * 0.06F - 0.7F;
        // Body
        this.Ahoke.yRot = angleX * 0.25F + 0.45F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.3142F;
        // hair
        this.Hair01.xRot = angleX * 0.03F - 0.7F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F - 0.11F;
        this.Hair02.zRot = 0F;
        this.Hair03.xRot = -angleX2 * 0.07F - 0.05F;
        this.Hair03.zRot = 0F;
        this.Hair04.xRot = -angleX3 * 0.10F - 0.02F;
        this.Hair04.zRot = 0F;
        this.HairL01.zRot = 0.0873F;
        this.HairL02.zRot = -0.3142F;
        this.HairL03.zRot = 0.18F;
        this.HairR01.zRot = -0.0873F;
        this.HairR02.zRot = 0.25F;
        this.HairR03.zRot = -0.15F;
        this.HairL01.xRot = -0.28F;
        this.HairL02.xRot = 0.15F;
        this.HairL03.xRot = 0.05F;
        this.HairR01.xRot = -0.35F;
        this.HairR02.xRot = 0.18F;
        this.HairR03.xRot = 0.02F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.18F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.26F;
        this.ArmLeft02.xRot = 0F;
        // equipU
        this.EquipU01.yRot = 2.4F;

        if (showUmbrella) {
            this.ArmRight01.xRot = -f1 * 0.4F + 0.1745F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = 0.1571F;
            this.ArmRight02.xRot = -1.4835F;

        } else {
            this.ArmRight01.xRot = angleAdd1 * 0.25F + 0.18F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -angleX * 0.03F + 0.26F;
            this.ArmRight02.xRot = 0F;
        }
        this.ArmRight02.zRot = 0F;

        // leg
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = 0.1396F;
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.1396F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        this.AnchorL.xRot = f1 * 0.5F - 0.2F;
        this.AnchorR.xRot = f1 * 0.5F - 0.2F;
        this.AnchorR.zRot = 0.35F;
        // cannon
        if (showCannon) {
            this.EquipRotateBase.xRot = 0F;
            this.EquipLCBase02_1.yRot = 3.1415F;

            if (this.Head.xRot <= 0F) {
                this.EquipLC01a.xRot = this.Head.xRot * 0.7F;
                this.EquipLC02a.xRot = this.Head.xRot;
                this.EquipLC03a.xRot = this.Head.xRot * 0.8F;
                this.EquipLC201a.xRot = this.Head.xRot * 1.2F;
                this.EquipLC202a.xRot = this.Head.xRot;
                this.EquipLC203a.xRot = this.Head.xRot * 0.9F;

                this.EquipRC01a.xRot = this.Head.xRot * 0.9F;
                this.EquipRC02a.xRot = this.Head.xRot;
                this.EquipRC03a.xRot = this.Head.xRot * 0.75F;
                this.EquipRC201a.xRot = this.Head.xRot * 0.85F;
                this.EquipRC202a.xRot = this.Head.xRot * 1.1F;
                this.EquipRC203a.xRot = this.Head.xRot;
            }

            this.EquipLCBase02.yRot = this.Head.yRot * 1.3F;
            this.EquipLC2Base02.yRot = this.Head.yRot * 1.45F;
            this.EquipLC3Base02.yRot = -this.Head.xRot;

            this.EquipRCBase02.yRot = this.Head.yRot * 1.3F;
            this.EquipRC2Base02.yRot = this.Head.yRot * 1.45F;
            this.EquipRC3Base02.yRot = this.Head.xRot;

            // hair in equip mode
            this.Hair01.xRot = -0.7F;
            this.Hair01.zRot = -0.35F;
            this.Hair02.xRot = -0.35F;
            this.Hair02.zRot = -0.3142F;
            this.Hair03.xRot = 0.2618F;
            this.Hair03.zRot = 0.4363F;
            this.Hair04.xRot = -0.3491F;
            this.Hair04.zRot = 0.2618F;
        }

        if (ent.getIsSprinting() || f1 > 0.1F) { // 奔跑動作
            // hair
            this.Hair01.xRot += f1 * 0.25F;
            // arm
            this.ArmLeft01.zRot += f1 * -0.25F;
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) { // 潛行, 蹲下動作
            // Body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.07F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            this.Butt.xRot = -0.8378F;
            // arm
            this.ArmLeft01.xRot = -0.7F;
            this.ArmLeft01.zRot = 0.2618F;
            if (showUmbrella) {
                this.ArmRight01.xRot -= 1.0472F;
            } else {
                this.ArmRight01.xRot = -0.7F;
                this.ArmRight01.yRot = 0F;
                this.ArmRight01.zRot = -0.2618F;
                this.ArmRight02.xRot = 0F;
            }
            // hair
            this.Hair01.xRot = -1.2109F;
            this.Hair01.zRot = -0.4363F;
            this.Hair02.xRot = -0.5236F;
            this.Hair02.zRot = -0.3491F;
            this.Hair03.xRot = 0F;
            this.Hair03.zRot = 0.4363F;
            this.Hair04.xRot = -0.3491F;
            this.Hair04.zRot = 0.2618F;
            // cannon
            if (showCannon) {
                this.EquipRotateBase.xRot -= 1.0472F;
            }
        } // end if sneaking

        if (ent.getIsSitting() || ent.getIsRiding()) {
            // 騎乘動作
            if (showCannon) {
                // Body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.4F, 0F);

                this.Head.xRot -= 0.2F;
                this.BodyMain.xRot = -0.1396F;
                this.Butt.xRot = 0.1396F;
                // arm
                this.ArmLeft01.xRot = -0.2094F;
                this.ArmLeft01.zRot = 0.2618F;
                if (showUmbrella) {
                    this.ArmRight01.xRot = 0.1745F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = 0.1571F;
                    this.ArmRight02.xRot = -1.4835F;
                } else {
                    this.ArmRight01.xRot = -0.2094F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = -0.2618F;
                    this.ArmRight02.xRot = 0F;
                }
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
                this.EquipLCBase02_1.yRot = 0F;
            } else if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // Body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.5F, 0F);

                this.Head.xRot -= 0.21F;
                this.Head.yRot -= 0.4363F;
                this.BodyMain.xRot = 0.2618F;
                this.BodyMain.yRot = 0.35F;
                this.BodyMain.zRot = 0.4363F;
                // hair
                this.Hair01.xRot = -0.95F;
                this.Hair01.zRot = -0.2618F;
                this.Hair02.xRot = -0.3491F;
                this.Hair02.zRot = -0.3491F;
                this.Hair03.xRot = -0.3491F;
                this.Hair03.zRot = -0.3491F;
                this.Hair04.xRot = -0.4363F;
                this.Hair04.zRot = -0.4363F;
                // arm
                this.ArmLeft01.xRot = -0.35F;
                this.ArmLeft01.yRot = -0.5236F;
                this.ArmLeft01.zRot = -0.2618F;
                this.ArmLeft02.xRot = -0.5236F;
                if (showUmbrella) {
                    this.ArmRight01.xRot = 0F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = -0.0524F;
                    this.ArmRight02.xRot = -1.0472F;
                } else {
                    this.ArmRight01.xRot = 0.0873F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = 0.0873F;
                    this.ArmRight02.xRot = -0.5236F;
                }
                // leg
                addk1 = -0.0873F;
                addk2 = -0.4363F;
                this.LegLeft01.yRot = 0F;
                this.LegLeft01.zRot = 1.0472F;
                this.LegLeft02.xRot = 0.4363F;
                this.LegRight01.yRot = 0F;
                this.LegRight01.zRot = 0.9250F;
                this.LegRight02.xRot = 0.5236F;
                // equipU
                this.EquipU01.yRot = 2.15F;
                this.EquipU01.zRot = -1.85F;
                this.AnchorR.zRot = 0.7F;
            } else {
                // Body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.54F, 0F);

                this.Head.xRot += 0.1047F;
                this.BodyMain.xRot = -0.1396F;
                this.Butt.xRot = 0.1396F;
                // hair
                this.Hair01.xRot = -0.6108F;
                this.Hair01.zRot = -0.2618F;
                this.Hair02.xRot = -0.4363F;
                this.Hair02.zRot = 0.4363F;
                this.Hair03.xRot = -0.3491F;
                this.Hair03.zRot = 0.4363F;
                this.Hair04.xRot = -0.5236F;
                this.Hair04.zRot = 0.5236F;
                // arm
                this.ArmLeft01.xRot = -0.2094F;
                this.ArmLeft01.zRot = 0.2618F;
                if (showUmbrella) {
                    this.ArmRight01.xRot = 0.1745F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = 0.1571F;
                    this.ArmRight02.xRot = -1.4835F;
                } else {
                    this.ArmRight01.xRot = -0.2094F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = -0.2618F;
                    this.ArmRight02.xRot = 0F;
                }
                // leg
                addk1 = -1.4835F;
                addk2 = -1.4835F;
                this.LegLeft01.yRot = 0.0524F;
                this.LegLeft01.zRot = -1.4835F;
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.38F);
                this.LegLeft02.xRot = 2.1F;
                this.LegLeft02.zRot = 0.0175F;
                this.LegRight01.yRot = -0.0524F;
                this.LegRight01.zRot = 1.4835F;
                this.setLegacyPartOffsetZ(this.LegRight02, 0.38F);
                this.LegRight02.xRot = 1.9199F;
                this.LegRight02.zRot = -0.0175F;
            }
        } // end if sitting

        // 攻擊動作
        if (ent.getAttackTick() > 0) {
            this.ArmLeft01.xRot = -1.5708F;
            this.ArmLeft01.yRot = -0.2F + this.Head.yRot;
            this.ArmLeft01.zRot = 0F;
        }

        // swing arm
        float f6 = ent.getSwingTime(f2 - (int) f2);
        if (f6 != 0F) {
            float f7 = Mth.sin(f6 * f6 * (float) Math.PI);
            float f8 = Mth.sin(Mth.sqrt(f6) * (float) Math.PI);
            this.ArmRight01.xRot = -0.2F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.1F;
            this.ArmRight01.xRot += -f8 * 80.0F * ((float) Math.PI / 180F);
            this.ArmRight01.yRot += -f7 * 20.0F * ((float) Math.PI / 180F) + 0.2F;
            this.ArmRight01.zRot += -f8 * 20.0F * ((float) Math.PI / 180F);
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.yRot = 0F;
            this.ArmRight02.zRot = 0F;
        }

        // 鬢毛調整
        float headZ = this.Head.zRot * -0.5F;
        float headX = this.Head.xRot * -0.5F - 0.05F;
        this.Hair01.xRot += headX;
        this.Hair02.xRot += headX * 0.5F;
        this.Hair03.xRot += headX * 0.2F;
        this.Hair04.xRot += headX * 0.2F;
        this.Hair01.zRot += angleAdd1 * 0.04F + headZ;
        this.Hair02.zRot += angleAdd2 * 0.06F + headZ * 0.8F;
        this.Hair03.zRot += angleAdd2 * 0.08F + headZ * 0.4F;
        this.Hair04.zRot += angleAdd2 * 0.10F + headZ * 0.4F;
        this.HairL01.zRot += headZ;
        this.HairL02.zRot += headZ * 0.8F;
        this.HairL03.zRot += headZ * 0.4F;
        this.HairR01.zRot += headZ;
        this.HairR02.zRot += headZ * 0.8F;
        this.HairR03.zRot += headZ * 0.4F;
        this.HairL01.xRot += angleX * 0.04F + headX;
        this.HairL02.xRot += angleX1 * 0.05F + headX * 0.8F;
        this.HairL03.xRot += angleX2 * 0.07F + headX * 0.4F;
        this.HairR01.xRot += angleX * 0.04F + headX;
        this.HairR02.xRot += angleX1 * 0.05F + headX * 0.8F;
        this.HairR03.xRot += angleX2 * 0.07F + headX * 0.4F;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
