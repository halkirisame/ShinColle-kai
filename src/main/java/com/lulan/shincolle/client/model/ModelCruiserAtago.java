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

public class ModelCruiserAtago extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "ca_atago"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Butt;
    private final ModelPart ArmRight01;
    private final ModelPart ArmLeft01;
    private final ModelPart BoobR;
    private final ModelPart BoobL;
    private final ModelPart Cloth01;
    private final ModelPart EquipBase;
    private final ModelPart EquipBag00;
    private final ModelPart Head;
    private final ModelPart Hair;
    private final ModelPart HairMain;
    private final ModelPart Hat01;
    private final ModelPart Ahoke;
    private final ModelPart Hair01;
    private final ModelPart Hair01a1;
    private final ModelPart Hair02;
    private final ModelPart Hair01b1;
    private final ModelPart Hair01c1;
    private final ModelPart Hair01d1;
    private final ModelPart Hair01b1_1;
    private final ModelPart Hair01c1_1;
    private final ModelPart Hair01a2;
    private final ModelPart Hair01a3;
    private final ModelPart Hair01b2;
    private final ModelPart Hair01b3;
    private final ModelPart Hair01c2;
    private final ModelPart Hair01c3;
    private final ModelPart Hair01d2;
    private final ModelPart Hair01d3;
    private final ModelPart Hair01b2_1;
    private final ModelPart Hair01b3_1;
    private final ModelPart Hair01c2_1;
    private final ModelPart Hair01c3_1;
    private final ModelPart Hat02;
    private final ModelPart Hat03;
    private final ModelPart LegLeft01;
    private final ModelPart Skirt01;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft02;
    private final ModelPart ShoeL03;
    private final ModelPart ShoeL01;
    private final ModelPart Skirt02;
    private final ModelPart Skirt03;
    private final ModelPart LegRight02;
    private final ModelPart ShoeL03_1;
    private final ModelPart ShoeR01;
    private final ModelPart ArmRight02;
    private final ModelPart ArmLeft02;
    private final ModelPart Equip00;
    private final ModelPart EquipCannonBase;
    private final ModelPart EquipC01a;
    private final ModelPart EquipC01b;
    private final ModelPart EquipC01a_1;
    private final ModelPart EquipC01a_2;
    private final ModelPart EquipC01b_1;
    private final ModelPart EquipC01c_1;
    private final ModelPart EquipC01e_1;
    private final ModelPart EquipC01b_2;
    private final ModelPart EquipC01c_2;
    private final ModelPart EquipC01e_2;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart SkirtIn;

    public ModelCruiserAtago(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.EquipBag00 = this.BodyMain.getChild("EquipBag00");
        this.BoobL = this.BodyMain.getChild("BoobL");
        this.Butt = this.BodyMain.getChild("Butt");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.BoobR = this.BodyMain.getChild("BoobR");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Cloth01 = this.BodyMain.getChild("Cloth01");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.SkirtIn = this.Butt.getChild("SkirtIn");
        this.Equip00 = this.EquipBase.getChild("Equip00");
        this.EquipCannonBase = this.EquipBase.getChild("EquipCannonBase");
        this.Head = this.Neck.getChild("Head");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.ShoeL03 = this.LegLeft01.getChild("ShoeL03");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.ShoeL03_1 = this.LegRight01.getChild("ShoeL03_1");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.EquipC01a = this.Equip00.getChild("EquipC01a");
        this.EquipC01a_2 = this.EquipCannonBase.getChild("EquipC01a_2");
        this.EquipC01a_1 = this.EquipCannonBase.getChild("EquipC01a_1");
        this.HairMain = this.Head.getChild("HairMain");
        this.Hat01 = this.Head.getChild("Hat01");
        this.Hair = this.Head.getChild("Hair");
        this.ShoeL01 = this.LegLeft02.getChild("ShoeL01");
        this.Skirt03 = this.Skirt02.getChild("Skirt03");
        this.ShoeR01 = this.LegRight02.getChild("ShoeR01");
        this.EquipC01b = this.EquipC01a.getChild("EquipC01b");
        this.EquipC01b_2 = this.EquipC01a_2.getChild("EquipC01b_2");
        this.EquipC01b_1 = this.EquipC01a_1.getChild("EquipC01b_1");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Hat02 = this.Hat01.getChild("Hat02");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.EquipC01c_2 = this.EquipC01b_2.getChild("EquipC01c_2");
        this.EquipC01e_2 = this.EquipC01b_2.getChild("EquipC01e_2");
        this.EquipC01c_1 = this.EquipC01b_1.getChild("EquipC01c_1");
        this.EquipC01e_1 = this.EquipC01b_1.getChild("EquipC01e_1");
        this.Hair01b1 = this.Hair01.getChild("Hair01b1");
        this.Hair01c1_1 = this.Hair01.getChild("Hair01c1_1");
        this.Hair01c1 = this.Hair01.getChild("Hair01c1");
        this.Hair01b1_1 = this.Hair01.getChild("Hair01b1_1");
        this.Hair02 = this.Hair01.getChild("Hair02");
        this.Hair01d1 = this.Hair01.getChild("Hair01d1");
        this.Hair01a1 = this.Hair01.getChild("Hair01a1");
        this.Hat03 = this.Hat02.getChild("Hat03");
        this.Hair01b2 = this.Hair01b1.getChild("Hair01b2");
        this.Hair01c2_1 = this.Hair01c1_1.getChild("Hair01c2_1");
        this.Hair01c2 = this.Hair01c1.getChild("Hair01c2");
        this.Hair01b2_1 = this.Hair01b1_1.getChild("Hair01b2_1");
        this.Hair01d2 = this.Hair01d1.getChild("Hair01d2");
        this.Hair01a2 = this.Hair01a1.getChild("Hair01a2");
        this.Hair01b3 = this.Hair01b2.getChild("Hair01b3");
        this.Hair01c3_1 = this.Hair01c2_1.getChild("Hair01c3_1");
        this.Hair01c3 = this.Hair01c2.getChild("Hair01c3");
        this.Hair01b3_1 = this.Hair01b2_1.getChild("Hair01b3_1");
        this.Hair01d3 = this.Hair01d2.getChild("Hair01d3");
        this.Hair01a3 = this.Hair01a2.getChild("Hair01a3");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.offsetItem = new float[] {0.06F, 1.01F, -0.06F};
        this.offsetBlock = new float[] {0.06F, 1.01F, -0.06F};
        this.armMain = new ModelPart[] {this.BodyMain, this.ArmRight01, this.ArmRight02};
        this.armOff = new ModelPart[] {this.BodyMain, this.ArmLeft01, this.ArmLeft02};
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 104,
                -6.5F, -11.0F, -4.0F, 13.0F, 17.0F, 7.0F, 0.0F, -15.0F, 0.0F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition armRight01 = addMirroredBox(bodyMain, "ArmRight01", 24, 84,
                -3.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                -7.8F, -9.3F, -0.7F, -0.08726646259971647F, 0.0F, 0.2617993877991494F);
        PartDefinition armRight02 = addMirroredBox(armRight01, "ArmRight02", 24, 63,
                0.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, -3.0F, 11.0F, 2.5F);
        addMirroredBox(armRight02, "ArmRight02a", 104, 33,
                -3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F, 2.5F, 7.8F, -2.4F, 0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition equipBag00 = addBox(bodyMain, "EquipBag00", 32, 27,
                -3.0F, 0.0F, 0.0F, 6.0F, 14.0F, 1.0F,
                6.9F, -10.9F, -0.7F, 0.2617993877991494F, 1.3962634015954636F, 0.08726646259971647F);
        PartDefinition equipBag01 = addBox(equipBag00, "EquipBag01", 0, 0,
                -1.0F, 0.0F, -1.5F, 8.0F, 4.0F, 3.0F, -2.5F, 13.5F, 0.5F, 0.0F, 0.0F, 0.08726646259971647F);
        addBox(equipBag01, "EquipBag02", 0, 0, 0.0F, 0.0F, 0.0F, 1.0F, 2.0F, 1.0F, 5.0F, -1.9F, -0.5F);
        addBox(equipBag01, "EquipBag03", 6, 22, -1.0F, 0.0F, -1.0F, 2.0F, 3.0F, 2.0F, 3.0F, -2.9F, 0.0F);
        addMirroredBox(bodyMain, "BoobL", 0, 35,
                -3.5F, 0.0F, 0.0F, 7.0F, 6.0F, 6.0F,
                3.5F, -8.5F, -3.8F, -0.8726646259971648F, -0.05235987755982988F, 0.08726646259971647F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 47,
                -7.5F, 0.0F, -5.7F, 15.0F, 8.0F, 8.0F, 0.0F, 4.0F, 1.3F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addBox(butt, "LegLeft01", 0, 84,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                4.8F, 5.5F, -2.6F, -0.2792526803190927F, 0.0F, 0.08726646259971647F);
        PartDefinition shoeL03 = addBox(legLeft01, "ShoeL03", 20, 33,
                0.0F, 0.0F, -2.2F, 1.0F, 3.0F, 5.0F, 2.9F, 8.0F, 0.0F);
        addBox(shoeL03, "ShoeL04", 0, 0, 0.0F, 0.0F, 0.0F, 1.0F, 3.0F, 3.0F, 0.0F, 3.0F, -0.7F);
        PartDefinition legLeft02 = addBox(legLeft01, "LegLeft02", 0, 63,
                -6.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, 3.0F, 14.0F, -3.0F);
        PartDefinition shoeL01 = addBox(legLeft02, "ShoeL01", 19, 63,
                0.0F, 0.0F, 0.0F, 4.0F, 3.0F, 1.0F,
                -2.0F, 12.5F, 3.6F, -0.6981317007977318F, -0.13962634015954636F, -0.6981317007977318F);
        addBox(shoeL01, "ShoeL02", 24, 80,
                0.0F, -3.0F, 0.0F, 10.0F, 3.0F, 1.0F, 4.0F, 3.0F, 0.1F, 0.0F, 0.0F, -0.6981317007977318F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 128, 0,
                -8.5F, 0.0F, -8.0F, 17.0F, 6.0F, 10.0F, 0.0F, 3.0F, 1.5F, -0.06981317007977318F, 0.0F, 0.0F);
        PartDefinition skirt02 = addBox(skirt01, "Skirt02", 128, 16,
                -9.0F, 0.0F, -6.0F, 18.0F, 9.0F, 12.0F, 0.0F, 4.5F, -2.7F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(skirt02, "Skirt03", 128, 37,
                -10.0F, 0.0F, -6.5F, 20.0F, 11.0F, 13.0F, 0.0F, 7.5F, 0.0F, 0.091106186954104F, 0.0F, 0.0F);
        PartDefinition legRight01 = addMirroredBox(butt, "LegRight01", 0, 84,
                -3.0F, 0.0F, -3.0F, 6.0F, 14.0F, 6.0F,
                -4.8F, 5.5F, -2.6F, -0.08726646259971647F, 0.0F, -0.08726646259971647F);
        PartDefinition shoeL03_1 = addBox(legRight01, "ShoeL03_1", 20, 33,
                0.0F, 0.0F, -2.2F, 1.0F, 3.0F, 5.0F, -3.9F, 8.0F, 0.0F);
        addBox(shoeL03_1, "ShoeL04_1", 0, 0, 0.0F, 0.0F, 0.0F, 1.0F, 3.0F, 3.0F, 0.0F, 3.0F, -0.7F);
        PartDefinition legRight02 = addMirroredBox(legRight01, "LegRight02", 0, 63,
                0.0F, 0.0F, 0.0F, 6.0F, 15.0F, 6.0F, -3.0F, 14.0F, -3.0F);
        PartDefinition shoeR01 = addMirroredBox(legRight02, "ShoeR01", 19, 63,
                -4.0F, 0.0F, 0.0F, 4.0F, 3.0F, 1.0F,
                2.0F, 12.5F, 3.6F, -0.6981317007977318F, 0.13962634015954636F, 0.6981317007977318F);
        addMirroredBox(shoeR01, "ShoeR02", 24, 80,
                -10.0F, -3.0F, 0.0F, 10.0F, 3.0F, 1.0F, -4.0F, 3.0F, 0.1F, 0.0F, 0.0F, 0.6981317007977318F);
        addBox(butt, "SkirtIn", 74, 0, -8.0F, 0.0F, -5.0F, 16.0F, 5.0F, 10.0F, 0.0F, 7.8F, -1.9F, -0.2618F, 0.0F, 0.0F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equip00 = addBox(equipBase, "Equip00", 0, 0,
                -11.5F, -1.0F, -1.5F, 12.0F, 3.0F, 3.0F, 0.0F, 3.0F, 3.0F, 0.0F, 1.5707963267948966F, 0.0F);
        PartDefinition equipOut01 = addBox(equip00, "EquipOut01", 30, 0,
                0.0F, 0.0F, -0.5F, 12.0F, 8.0F, 1.0F,
                -11.2F, -1.0F, -0.2F, 0.2617993877991494F, -1.48352986419518F, 0.0F);
        PartDefinition equipOut02 = addMirroredBox(equipOut01, "EquipOut02", 33, 0,
                0.0F, 0.0F, -1.0F, 9.0F, 8.0F, 1.0F, 12.0F, 0.0F, 0.5F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition equipOut03 = addBox(equipOut02, "EquipOut03", 36, 0,
                0.0F, 0.0F, -1.0F, 6.0F, 8.0F, 1.0F, 9.0F, 0.0F, 0.0F, 0.0F, 0.6981317007977318F, 0.0F);
        PartDefinition equipOut04 = addMirroredBox(equipOut03, "EquipOut04", 36, 0,
                0.0F, 0.0F, -1.0F, 6.0F, 8.0F, 1.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.6981317007977318F, 0.0F);
        addBox(equipOut04, "EquipOut05", 0, 28,
                0.0F, 0.0F, -1.0F, 1.0F, 6.0F, 2.0F, 3.5F, 2.5F, -0.5F, 0.0F, 0.0F, 0.3490658503988659F);
        PartDefinition equipRIn01 = addBox(equip00, "EquipRIn01", 0, 0,
                0.0F, 0.0F, -1.0F, 7.0F, 2.0F, 1.0F,
                -2.0F, -1.0F, -1.0F, -0.08726646259971647F, 1.2217304763960306F, 0.0F);
        PartDefinition equipRIn02 = addBox(equipRIn01, "EquipRIn02", 0, 0,
                0.0F, 0.0F, 0.0F, 8.0F, 2.0F, 1.0F, 7.0F, 0.0F, -1.0F, 0.0F, -1.1344640137963142F, 0.0F);
        addBox(equipRIn02, "EquipRIn07", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 1.0F, 3.0F, 8.5F, -0.7F, 0.5F, 0.0F, -0.5235987755982988F, 0.0F);
        addBox(equipRIn02, "EquipRIn09", 6, 22, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 2.9F, -3.2F, 0.5F);
        PartDefinition equipRIn03 = addBox(equipRIn02, "EquipRIn03", 0, 0,
                0.0F, 0.0F, 0.0F, 4.0F, 2.0F, 1.0F, 8.0F, 0.0F, 0.0F, 0.0F, -0.8726646259971648F, 0.0F);
        PartDefinition equipRIn06a = addBox(equipRIn03, "EquipRIn06a", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 4.3F, -0.5F, 1.5F, 0.0F, -0.6981317007977318F, 0.0F);
        addBox(equipRIn06a, "EquipRIn06b", 6, 22, -1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, -0.3F, 0.0F, 0.0F);
        PartDefinition equipRIn04 = addBox(equipRIn03, "EquipRIn04", 0, 22,
                0.0F, 0.0F, -1.0F, 2.0F, 5.0F, 1.0F, 1.5F, 1.9F, 1.3F, 0.0F, -0.2617993877991494F, 0.0F);
        addBox(equipRIn04, "EquipRIn05", 0, 0,
                -2.0F, 0.0F, -1.0F, 7.0F, 3.0F, 1.0F,
                0.5F, 4.7F, -0.4F, 0.0F, -0.2617993877991494F, 0.08726646259971647F);
        addBox(equipRIn02, "EquipRIn08", 0, 0, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 5.2F, -1.9F, 1.3F);
        PartDefinition equipC01a = addBox(equip00, "EquipC01a", 0, 0,
                -2.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, -13.0F, 0.5F, 0.0F);
        PartDefinition equipC01b = addBox(equipC01a, "EquipC01b", 0, 0,
                0.0F, -9.0F, -4.5F, 4.0F, 13.0F, 9.0F, -5.9F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F);
        PartDefinition equipC01c = addBox(equipC01b, "EquipC01c", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, 2.0F, -8.0F, -2.2F);
        addBox(equipC01c, "EquipC01d", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        PartDefinition equipC01e = addBox(equipC01b, "EquipC01e", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, 2.0F, -8.0F, 2.2F);
        addBox(equipC01e, "EquipC01f", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        PartDefinition equipOut01_1 = addBox(equip00, "EquipOut01_1", 30, 0,
                0.0F, 0.0F, -0.5F, 12.0F, 8.0F, 1.0F,
                -11.2F, -1.0F, 0.2F, -0.2617993877991494F, 1.48352986419518F, 0.0F);
        PartDefinition equipOut02_1 = addMirroredBox(equipOut01_1, "EquipOut02_1", 33, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 8.0F, 1.0F, 12.0F, 0.0F, -0.5F, 0.0F, -0.5235987755982988F, 0.0F);
        PartDefinition equipOut03_1 = addBox(equipOut02_1, "EquipOut03_1", 36, 0,
                0.0F, 0.0F, 0.0F, 6.0F, 8.0F, 1.0F, 9.0F, 0.0F, 0.0F, 0.0F, -0.6981317007977318F, 0.0F);
        PartDefinition equipOut04_1 = addMirroredBox(equipOut03_1, "EquipOut04_1", 36, 0,
                0.0F, 0.0F, 0.0F, 6.0F, 8.0F, 1.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.6981317007977318F, 0.0F);
        addBox(equipOut04_1, "EquipOut05_1", 0, 28,
                0.0F, 0.0F, -1.0F, 1.0F, 6.0F, 2.0F, 3.5F, 2.5F, 0.5F, 0.0F, 0.0F, 0.3490658503988659F);
        PartDefinition equipLIn01 = addBox(equip00, "EquipLIn01", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 1.0F,
                -2.0F, -1.0F, 1.0F, 0.08726646259971647F, -1.2217304763960306F, 0.0F);
        PartDefinition equipLIn02 = addBox(equipLIn01, "EquipLIn02", 0, 0,
                0.0F, 0.0F, -1.0F, 8.0F, 2.0F, 1.0F, 7.0F, 0.0F, 1.0F, 0.0F, 1.1344640137963142F, 0.0F);
        addBox(equipLIn02, "EquipLIn09", 6, 22, -1.0F, 0.0F, -1.0F, 2.0F, 4.0F, 2.0F, 2.9F, -3.2F, -0.5F);
        addBox(equipLIn02, "EquipLIn08", 0, 0, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 5.2F, -1.9F, -1.3F);
        PartDefinition equipLIn03 = addBox(equipLIn02, "EquipLIn03", 0, 0,
                0.0F, 0.0F, -1.0F, 4.0F, 2.0F, 1.0F, 8.0F, 0.0F, 0.0F, 0.0F, 0.8726646259971648F, 0.0F);
        PartDefinition equipLIn04 = addBox(equipLIn03, "EquipLIn04", 0, 22,
                0.0F, 0.0F, 0.0F, 2.0F, 5.0F, 1.0F, 1.5F, 1.9F, -1.3F, 0.0F, 0.2617993877991494F, 0.0F);
        addBox(equipLIn04, "EquipLIn05", 0, 0,
                -2.0F, 0.0F, 0.0F, 7.0F, 3.0F, 1.0F, 0.5F, 4.7F, 0.4F, 0.0F, 0.2617993877991494F, 0.08726646259971647F);
        PartDefinition equipLIn06a = addBox(equipLIn03, "EquipLIn06a", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 4.3F, -0.5F, -1.5F, 0.0F, 0.6981317007977318F, 0.0F);
        addBox(equipLIn06a, "EquipLIn06b", 6, 22, -1.0F, -3.0F, -1.0F, 2.0F, 3.0F, 2.0F, -0.3F, 0.0F, 0.0F);
        addBox(equipLIn02, "EquipLIn07", 0, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 1.0F, 3.0F, 8.5F, -0.7F, -0.5F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition equipCannonBase = addBox(equipBase, "EquipCannonBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 4.0F, 5.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition equipC01a_2 = addBox(equipCannonBase, "EquipC01a_2", 0, 0,
                -2.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, -20.0F, 5.0F, 0.0F);
        PartDefinition equipC01b_2 = addBox(equipC01a_2, "EquipC01b_2", 0, 0,
                -4.0F, -9.0F, -4.5F, 4.0F, 13.0F, 9.0F, -1.9F, 0.0F, 0.0F, 0.0F, 0.0F, -0.08726646259971647F);
        PartDefinition equipC01c_2 = addBox(equipC01b_2, "EquipC01c_2", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, -2.0F, -8.0F, -2.2F);
        addBox(equipC01c_2, "EquipC01d_2", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        PartDefinition equipC01e_2 = addBox(equipC01b_2, "EquipC01e_2", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, -2.0F, -8.0F, 2.2F);
        addBox(equipC01e_2, "EquipC01f_2", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        PartDefinition equipC01a_1 = addBox(equipCannonBase, "EquipC01a_1", 0, 0,
                -2.0F, -1.5F, -1.5F, 4.0F, 3.0F, 3.0F, 20.0F, 5.0F, 0.0F);
        PartDefinition equipC01b_1 = addBox(equipC01a_1, "EquipC01b_1", 0, 0,
                0.0F, -9.0F, -4.5F, 4.0F, 13.0F, 9.0F, 1.9F, 0.0F, 0.0F, 0.0F, 0.0F, 0.08726646259971647F);
        PartDefinition equipC01c_1 = addBox(equipC01b_1, "EquipC01c_1", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, 2.0F, -8.0F, -2.2F);
        addBox(equipC01c_1, "EquipC01d_1", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        PartDefinition equipC01e_1 = addBox(equipC01b_1, "EquipC01e_1", 30, 9,
                -1.5F, -5.0F, -1.5F, 3.0F, 5.0F, 3.0F, 2.0F, -8.0F, 2.2F);
        addBox(equipC01e_1, "EquipC01f_1", 14, 22, -1.0F, 0.0F, -1.0F, 2.0F, 10.0F, 2.0F, 0.0F, -14.9F, 0.0F);
        addBox(bodyMain, "BoobR", 0, 35,
                -3.5F, 0.0F, 0.0F, 7.0F, 6.0F, 6.0F,
                -3.5F, -8.5F, -3.8F, -0.8726646259971648F, 0.05235987755982988F, -0.08726646259971647F);
        PartDefinition neck = addBox(bodyMain, "Neck", 98, 23,
                -3.5F, -2.0F, -4.9F, 7.0F, 2.0F, 8.0F, 0.0F, -10.3F, 0.5F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -1.0F, -0.7F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -3.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 50, 40,
                -8.0F, 0.0F, -8.0F, 16.0F, 8.0F, 8.0F, 0.0F, 8.5F, 10.0F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition hair01b1 = addMirroredBox(hair01, "Hair01b1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                6.5F, 1.0F, -4.5F, 0.2617993877991494F, -0.8726646259971648F, -0.6981317007977318F);
        PartDefinition hair01b2 = addMirroredBox(hair01b1, "Hair01b2", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.2617993877991494F);
        addBox(hair01b2, "Hair01b3", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 1.3089969389957472F);
        PartDefinition hair01c1_1 = addBox(hair01, "Hair01c1_1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                -6.5F, 1.5F, -4.0F, 0.6981317007977318F, 0.7853981633974483F, 0.9599310885968813F);
        PartDefinition hair01c2_1 = addBox(hair01c1_1, "Hair01c2_1", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.2617993877991494F);
        addMirroredBox(hair01c2_1, "Hair01c3_1", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.0471975511965976F);
        PartDefinition hair01c1 = addMirroredBox(hair01, "Hair01c1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                6.5F, 1.0F, -4.0F, 0.6981317007977318F, -0.7853981633974483F, -0.9599310885968813F);
        PartDefinition hair01c2 = addMirroredBox(hair01c1, "Hair01c2", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.2617993877991494F);
        addBox(hair01c2, "Hair01c3", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 1.0471975511965976F);
        PartDefinition hair01b1_1 = addBox(hair01, "Hair01b1_1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                -6.5F, 1.0F, -4.5F, 0.2617993877991494F, 0.8726646259971648F, 0.6981317007977318F);
        PartDefinition hair01b2_1 = addBox(hair01b1_1, "Hair01b2_1", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.2617993877991494F);
        addMirroredBox(hair01b2_1, "Hair01b3_1", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.3089969389957472F);
        addBox(hair01, "Hair02", 46, 22,
                -8.5F, 0.0F, -8.9F, 17.0F, 9.0F, 9.0F, 0.0F, 5.5F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair01d1 = addBox(hair01, "Hair01d1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                -6.6F, 0.0F, -5.5F, -0.08726646259971647F, 1.0471975511965976F, 0.5235987755982988F);
        PartDefinition hair01d2 = addBox(hair01d1, "Hair01d2", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 0.3490658503988659F);
        addMirroredBox(hair01d2, "Hair01d3", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -1.0471975511965976F);
        PartDefinition hair01a1 = addMirroredBox(hair01, "Hair01a1", 128, 73,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F,
                6.6F, 0.0F, -5.5F, -0.08726646259971647F, -1.0471975511965976F, -0.5235987755982988F);
        PartDefinition hair01a2 = addMirroredBox(hair01a1, "Hair01a2", 128, 79,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, -0.3490658503988659F);
        addBox(hair01a2, "Hair01a3", 128, 85,
                0.0F, 0.0F, -2.0F, 0.0F, 6.0F, 4.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F, 1.0471975511965976F);
        PartDefinition hat01 = addBox(head, "Hat01", 24, 18,
                -3.5F, 0.0F, -3.5F, 7.0F, 2.0F, 7.0F, 3.8F, -14.7F, 3.8F, -0.2618F, 0.0F, 0.1745F);
        PartDefinition hat02 = addBox(hat01, "Hat02", 49, 11, -4.0F, 0.0F, -4.0F, 8.0F, 3.0F, 8.0F, 0.0F, -3.0F, 0.0F);
        addBox(hat02, "Hat03", 42, 7,
                0.0F, 0.0F, -1.0F, 0.0F, 5.0F, 2.0F,
                4.6F, 1.6F, 2.0F, 0.2617993877991494F, 0.13962634015954636F, -0.5235987755982988F);
        PartDefinition hair = addBox(head, "Hair", 50, 77, -8.0F, -8.0F, -7.4F, 16.0F, 16.0F, 8.0F, 0.0F, -7.5F, 0.1F);
        addBox(hair, "Ahoke", 106, 31,
                0.0F, -6.0F, -10.5F, 0.0F, 11.0F, 11.0F,
                -0.5F, -7.0F, -6.0F, 0.20943951023931953F, 0.6981317007977318F, 0.0F);
        addBox(hair, "HairU01", 52, 56, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.0F, -7.0F);
        PartDefinition cloth01 = addBox(bodyMain, "Cloth01", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -10.0F, 0.0F);
        addBox(cloth01, "Cloth01a", 0, 65,
                -2.0F, 0.0F, 0.0F, 2.0F, 3.0F, 1.0F,
                0.0F, -0.5F, -5.0F, -0.8726646259971648F, 0.5235987755982988F, 0.17453292519943295F);
        addBox(cloth01, "Cloth01b", 0, 65,
                0.0F, 0.0F, 0.0F, 2.0F, 3.0F, 1.0F,
                0.0F, -0.5F, -5.0F, -0.8726646259971648F, -0.5235987755982988F, -0.17453292519943295F);
        addBox(cloth01, "Cloth01d", 0, 84,
                0.0F, 0.0F, 0.0F, 2.0F, 4.0F, 0.0F, 0.0F, 0.4F, -5.0F, -0.593411945678072F, -0.2617993877991494F, 0.0F);
        addBox(cloth01, "Cloth01c", 0, 84,
                -2.0F, 0.0F, 0.0F, 2.0F, 4.0F, 0.0F,
                0.0F, 0.4F, -5.0F, -0.6108652381980153F, 0.2617993877991494F, 0.0F);
        PartDefinition armLeft01 = addBox(bodyMain, "ArmLeft01", 24, 84,
                -2.0F, -1.0F, -2.5F, 5.0F, 12.0F, 5.0F,
                7.8F, -9.3F, -0.7F, 0.3490658503988659F, 0.0F, -0.2617993877991494F);
        PartDefinition armLeft02 = addBox(armLeft01, "ArmLeft02", 24, 63,
                -5.0F, 0.0F, -5.0F, 5.0F, 12.0F, 5.0F, 3.0F, 11.0F, 2.5F);
        addBox(armLeft02, "ArmLeft02a", 104, 33,
                -3.0F, 0.0F, -3.0F, 6.0F, 3.0F, 6.0F, -2.5F, 7.8F, -2.4F, 0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -15.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, -10.3F, 0.5F);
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
                this.scale = 1.72F;
                this.offsetY = -0.58F;
                break;
            case 2:
                this.scale = 1.29F;
                this.offsetY = -0.27F;
                break;
            case 1:
                this.scale = 0.86F;
                this.offsetY = 0.35F;
                break;
            default:
                this.scale = 0.43F;
                this.offsetY = 2F;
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

        flag = !EmotionHelper.checkModelState(1, state); // bag
        this.EquipBag00.visible = !flag;

        flag = !EmotionHelper.checkModelState(2, state); // hat
        this.Hat01.visible = !flag;

        flag = !EmotionHelper.checkModelState(3, state); // shoes
        this.ShoeL01.visible = !flag;
        this.ShoeR01.visible = !flag;
        this.ShoeL03.visible = !flag;
        this.ShoeL03_1.visible = !flag;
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
        // [PORT] 1.10.2 -> 1.20.1: preserve legacy dead-pose grounding offset.
        this.translateLegacyPose(0F, 0.58F + 0.26F * ent.getScaleLevel(), 0F);


        this.setFaceHungry(ent);

        // body
        this.Head.xRot = 0.55F;
        this.Head.yRot = -0.2F;
        this.BodyMain.xRot = -0.7F;
        this.BodyMain.yRot = -0.2618F;
        this.BodyMain.zRot = -0.5236F;
        this.Butt.xRot = -0.2618F;
        this.Cloth01.xRot = 0.3F;
        // skirt
        this.Skirt01.xRot = -0.2443F;
        this.Skirt02.xRot = -0.0873F;
        this.Skirt03.xRot = -0.0873F;
        this.SkirtIn.xRot = -0.2618F;
        // arm
        this.ArmLeft01.xRot = -0.2618F;
        this.ArmLeft01.yRot = 0.7F;
        this.ArmLeft01.zRot = -0.5236F;
        this.ArmLeft02.xRot = -2.1F;
        this.ArmLeft02.yRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetZ(this.ArmLeft02, -0.31F);
        this.ArmRight01.xRot = 0.7F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = 0.5236F;
        this.ArmRight02.xRot = -1.45F;
        this.ArmRight02.yRot = 0F;
        this.ArmRight02.zRot = 0F;
        // leg
        this.LegLeft01.xRot = -0.79F;
        this.LegLeft01.yRot = 0F;
        this.LegLeft01.zRot = -0.14F;
        this.LegLeft02.xRot = 1.4F;
        this.LegRight01.xRot = -0.7F;
        this.LegRight01.yRot = -0.4363F;
        this.LegRight01.zRot = 0F;
        this.LegRight02.xRot = 0.7F;
        // hair
        this.Hair01.xRot = 0.35F;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = 0.2F;
        this.Hair02.zRot = 0F;
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

        float angleX = Mth.cos(f2 * 0.08F + f * 0.25F);
        float angleX1 = Mth.cos(f2 * 0.1F + 0.3F + f * 0.5F);
        float angleX2 = Mth.cos(f2 * 0.1F + 0.6F + f * 0.5F);
        float angleAdd1 = Mth.cos(f * 0.7F) * f1;
        float angleAdd2 = Mth.cos(f * 0.7F + 3.1415927F) * f1;
        float addk1;
        float addk2;
        float headX = 0F;
        float headZ = 0F;
        float t2 = ent.getTickExisted() & 511;
        boolean spcStand = false;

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
        this.Ahoke.yRot = angleX * 0.15F + 0.65F;
        // boob
        this.BoobL.xRot = angleX * 0.06F - 0.8F;
        this.BoobR.xRot = angleX * 0.06F - 0.8F;
        // body
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.35F;
        this.Skirt01.xRot = -0.07F;
        this.Skirt02.xRot = angleX1 * 0.015F - 0.087F;
        this.Skirt03.xRot = -angleX2 * 0.04F + 0.091F;
        this.SkirtIn.xRot = -0.2618F;
        // hair
        this.Hair01.xRot = angleX * 0.03F + 0.21F + headX;
        this.Hair01.zRot = 0F;
        this.Hair02.xRot = -angleX1 * 0.04F + 0.26F + headX;
        this.Hair02.zRot = 0F;
        this.Hair01a3.zRot = angleX * 0.2F + 1.05F;
        this.Hair01b3.zRot = angleX * 0.15F + 1.31F;
        this.Hair01c3.zRot = angleX * 0.1F + 1.05F;
        this.Hair01d3.zRot = angleX * 0.2F - 1.05F;
        this.Hair01b3_1.zRot = angleX * 0.15F - 1.31F;
        this.Hair01c3_1.zRot = angleX * 0.1F - 1.05F;
        // cloth
        this.Hat03.xRot = angleX * 0.05F + 0.26F;
        this.Cloth01.xRot = 0F;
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
        this.LegLeft02.xRot = 0F;
        this.LegLeft02.yRot = 0F;
        this.LegLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegLeft02, 0F);
        this.setLegacyPartOffsetY(this.LegLeft02, 0F);
        this.setLegacyPartOffsetZ(this.LegLeft02, 0F);
        this.LegRight01.yRot = 0F;
        this.LegRight01.zRot = -0.0873F;
        this.LegRight02.xRot = 0F;
        this.LegRight02.yRot = 0F;
        this.LegRight02.zRot = 0F;
        this.setLegacyPartOffsetX(this.LegRight02, 0F);
        this.setLegacyPartOffsetY(this.LegRight02, 0F);
        this.setLegacyPartOffsetZ(this.LegRight02, 0F);
        // equip
        this.EquipCannonBase.yRot = this.Head.yRot * 0.35F;
        this.EquipC01b.xRot = this.Head.yRot;
        this.EquipC01b_1.xRot = this.Head.xRot + 1.2F;
        this.EquipC01b_2.xRot = this.Head.xRot + 1.2F;
        this.EquipC01c_1.zRot = -this.Head.yRot * 0.5F;
        this.EquipC01e_1.zRot = -this.Head.yRot * 0.5F;
        this.EquipC01c_2.zRot = -this.Head.yRot * 0.5F;
        this.EquipC01e_2.zRot = -this.Head.yRot * 0.5F;

        // special stand pos
        if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
            spcStand = true;

            this.Head.yRot *= 0.25F;
            this.ArmLeft01.xRot = -0.3490658503988659F;
            this.ArmLeft01.yRot = 0.0F;
            this.ArmLeft01.zRot = 0.4553564018453205F;
            this.ArmLeft02.xRot = 0.0F;
            this.ArmLeft02.yRot = 0.0F;
            this.ArmLeft02.zRot = 1.0471975511965976F;
            this.ArmRight01.xRot = -0.5462880558742251F;
            this.ArmRight01.yRot = -0.2617993877991494F;
            this.ArmRight01.zRot = -0.13962634015954636F;
            this.ArmRight02.xRot = -2.530727415391778F;
            this.ArmRight02.zRot = 0.0F;
            this.setLegacyPartOffsetZ(this.ArmRight02, -0.32F);

            if (ent.getStateEmotion(ID.S.Emotion4) == ID.Emotion.BORED) {
                this.setFace(8);
            }
        } else if (ent.getStateEmotion(ID.S.Emotion4) == ID.Emotion.BORED) {
            spcStand = true;
            this.setFaceHappy(ent);

            // arm
            this.ArmLeft01.xRot = -3.14F;
            this.ArmLeft01.yRot = 0.0F;
            this.ArmLeft01.zRot = 0.52F;
            this.ArmLeft02.xRot = 0F;
            this.ArmLeft02.yRot = 0F;
            this.ArmLeft02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
            this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
            this.ArmRight01.xRot = -3.14F;
            this.ArmRight01.yRot = 0.0F;
            this.ArmRight01.zRot = -0.52F;
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.yRot = 0F;
            this.ArmRight02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0F);
            this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
        }

        if (ent.getIsSprinting() || f1 > 0.9F) {
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                // arm
                this.ArmLeft01.xRot = -0.35F;
                this.ArmLeft01.yRot = -1.7F - angleAdd2 * 0.5F;
                this.ArmLeft01.zRot = 0F;
                this.ArmLeft02.xRot = -2.4F;
                this.ArmLeft02.yRot = 0F;
                this.ArmLeft02.zRot = 0F;
                this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
                this.setLegacyPartOffsetZ(this.ArmLeft02, -0.315F);
                this.ArmRight01.xRot = -0.35F;
                this.ArmRight01.yRot = 1.7F + angleAdd1 * 0.5F;
                this.ArmRight01.zRot = 0F;
                this.ArmRight02.xRot = -2.4F;
                this.ArmRight02.zRot = 0F;
                this.ArmRight02.zRot = 0F;
                this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                this.setLegacyPartOffsetY(this.ArmRight02, 0F);
                this.setLegacyPartOffsetZ(this.ArmRight02, -0.315F);
            }
        }

        // head tilt angle
        this.Head.zRot = EmotionHelper.getHeadTiltAngle(ent, f2);

        if (ent.getIsSneaking()) {
            // 潛行, 蹲下動作

            // body
            // [PORT] Restored from 1.10.2 GlStateManager.translate
            this.translateLegacyPose(0F, 0.03F + this.scale * 0.06F, 0F);

            this.Head.xRot -= 1.0472F;
            this.BodyMain.xRot = 1.0472F;
            this.Butt.xRot = -0.4F;
            // skirt
            this.Skirt01.xRot = -0.24F;
            this.Skirt02.xRot = -0.18F;
            this.Skirt03.xRot = 0.1F;
            // arm
            this.ArmLeft01.xRot = -0.6F;
            this.ArmLeft01.yRot = 0F;
            this.ArmLeft01.zRot = 0.2618F;
            this.ArmLeft02.xRot = 0F;
            this.ArmLeft02.yRot = 0F;
            this.ArmLeft02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
            this.setLegacyPartOffsetY(this.ArmLeft02, 0F);
            this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
            this.ArmRight01.xRot = -0.6F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.2618F;
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.zRot = 0F;
            this.ArmRight02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0F);
            this.setLegacyPartOffsetY(this.ArmRight02, 0F);
            this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
            // leg
            addk1 -= 0.4F;
            addk2 -= 0.4F;
        } // end if sneaking

        // 坐下動作
        if (ent.getIsSitting() || ent.getIsRiding()) {
            // if caressing
            if (ent.getStateEmotion(ID.S.Emotion3) == ID.Emotion3.CARESS) {
                // body
                // [PORT] Restored from 1.10.2 GlStateManager.translate
                this.translateLegacyPose(0F, 0.34F, 0F);

                this.Head.xRot -= 0.91F;
                this.BodyMain.xRot = 0.7F;
                this.BodyMain.yRot = 0F;
                this.BodyMain.zRot = 0F;
                // skirt
                this.Skirt01.xRot = -0.24F;
                this.Skirt02.xRot = -0.09F;
                this.Skirt03.xRot = 0.21F;
                this.SkirtIn.xRot = -0.26F;
                // arm
                this.ArmLeft01.xRot = -0.45F;
                this.ArmLeft01.yRot = 0.0F;
                this.ArmLeft01.zRot = 0.21F;
                this.ArmRight01.xRot = -0.45F;
                this.ArmRight01.yRot = 0.0F;
                this.ArmRight01.zRot = -0.21F;
                // leg
                addk1 = -1.59F;
                addk2 = -1.59F;
                this.LegLeft01.yRot = 0.0F;
                this.LegLeft01.zRot = 0.09F;
                this.LegLeft02.xRot = 2.1F;
                this.LegLeft02.yRot = 0.0F;
                this.LegLeft02.zRot = 0.0F;
                this.setLegacyPartOffsetZ(this.LegLeft02, 0.37F);
                this.LegRight01.yRot = 0.0F;
                this.LegRight01.zRot = -0.09F;
                this.LegRight02.xRot = 2.1F;
                this.LegRight02.yRot = 0F;
                this.LegRight02.zRot = 0F;
                this.setLegacyPartOffsetZ(this.LegRight02, 0.37F);
            } else {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    this.translateLegacyPose(0F, 0.58F, 0F);
                    this.setFlush(true);
                    // body
                    this.Head.xRot = 0.55F;
                    this.Head.yRot = -0.2F;
                    this.BodyMain.xRot = -0.7F;
                    this.BodyMain.yRot = -0.2618F;
                    this.BodyMain.zRot = -0.5236F;
                    this.Butt.xRot = -0.2618F;
                    this.Cloth01.xRot = 0.3F;
                    // skirt
                    this.Skirt01.xRot = -0.2443F;
                    this.Skirt02.xRot = -0.0873F;
                    this.Skirt03.xRot = -0.0873F;
                    this.SkirtIn.xRot = -0.2618F;
                    // arm
                    this.ArmLeft01.xRot = -0.2618F;
                    this.ArmLeft01.yRot = 0.7F;
                    this.ArmLeft01.zRot = -0.5236F;
                    this.ArmLeft02.xRot = -2.1F;
                    this.ArmLeft02.yRot = 0F;
                    this.ArmLeft02.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.ArmLeft02, -0.31F);
                    this.ArmRight01.xRot = 0.7F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = 0.5236F;
                    this.ArmRight02.xRot = -1.45F;
                    this.ArmRight02.yRot = 0F;
                    this.ArmRight02.zRot = 0F;
                    // leg
                    addk1 = -0.79F;
                    addk2 = -0.7F;
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = -0.14F;
                    this.LegLeft02.xRot = 1.4F;
                    this.LegRight01.yRot = -0.4363F;
                    this.LegRight01.zRot = 0F;
                    this.LegRight02.xRot = 0.7F;
                    // hair
                    this.Hair01.xRot = 0.35F;
                    this.Hair01.zRot = 0F;
                    this.Hair02.xRot = 0.2F;
                    this.Hair02.zRot = 0F;
                } else {

                    // Body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.35F, 0F);

                    this.Head.xRot -= 0.1F;
                    this.BodyMain.xRot = 0F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, 0F);
                    // skirt
                    this.Skirt01.xRot = -0.15F;
                    this.Skirt02.xRot = 0.25F;
                    this.SkirtIn.xRot = -0.76F;
                    // arm
                    if (!spcStand) {
                        this.ArmLeft01.xRot = -0.4F;
                        this.ArmLeft01.zRot = 0.2618F;
                        this.ArmRight01.xRot = -0.4F;
                        this.ArmRight01.zRot = -0.2618F;
                    }
                    // leg
                    addk1 = -0.65F;
                    addk2 = -0.65F;
                    this.LegLeft01.yRot = 0.1F;
                    this.LegLeft01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                    this.LegLeft02.xRot = 2.45F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.LegRight01.yRot = -0.1F;
                    this.LegRight01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    this.LegRight02.xRot = 2.45F;
                    this.LegRight02.zRot = -0.0175F;
                }
            }
        } // end if sitting

        // 攻擊動作: 設為30~50會有揮刀動作, 設為100則沒有揮刀動作
        if (ent.getAttackTick() > 30) {
            // arm
            this.ArmLeft01.xRot = -3.14F;
            this.ArmLeft01.yRot = 0.0F;
            this.ArmLeft01.zRot = 0.52F;
            this.ArmLeft02.xRot = 0F;
            this.ArmLeft02.yRot = 0F;
            this.ArmLeft02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
            this.setLegacyPartOffsetZ(this.ArmLeft02, 0F);
            this.ArmRight01.xRot = -3.14F;
            this.ArmRight01.yRot = 0.0F;
            this.ArmRight01.zRot = -0.52F;
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.yRot = 0F;
            this.ArmRight02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0F);
            this.setLegacyPartOffsetZ(this.ArmRight02, 0F);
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

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
