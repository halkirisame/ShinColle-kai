package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.IShipRiderType;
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

public class ModelDestroyerHibiki extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "destroyer_hibiki"), "main");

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
    private final ModelPart HairMain;
    private final ModelPart Ahoke;
    private final ModelPart HairL01;
    private final ModelPart HairR01;
    private final ModelPart HairL02;
    private final ModelPart HairR02;
    private final ModelPart Hair01;
    private final ModelPart HatBase;
    private final ModelPart Hair02f1;
    private final ModelPart Hair02a1;
    private final ModelPart Hair02b1;
    private final ModelPart Hair02c1;
    private final ModelPart Hair02d1;
    private final ModelPart Hair02e1;
    private final ModelPart Hair02a2;
    private final ModelPart Hair02b2;
    private final ModelPart Hair02c2;
    private final ModelPart Hair02d2;
    private final ModelPart Hair02e2;
    private final ModelPart HatBase2;
    private final ModelPart ArmLeft02;
    private final ModelPart EquipTL03;
    private final ModelPart ArmRight02;
    private final ModelPart EquipMain01;
    private final ModelPart EquipC01;
    private final ModelPart EquipMain03;
    private final ModelPart EquipHead01;
    private final ModelPart EquipC02;
    private final ModelPart EquipC04a;
    private final ModelPart EquipC05a;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowHead;

    public ModelDestroyerHibiki(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.Butt = this.BodyMain.getChild("Butt");
        this.ArmLeft01 = this.BodyMain.getChild("ArmLeft01");
        this.EquipBase = this.BodyMain.getChild("EquipBase");
        this.Head = this.BodyMain.getChild("Head");
        this.ArmRight01 = this.BodyMain.getChild("ArmRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.Skirt01 = this.Butt.getChild("Skirt01");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.ArmLeft02 = this.ArmLeft01.getChild("ArmLeft02");
        this.EquipMain01 = this.EquipBase.getChild("EquipMain01");
        this.EquipC01 = this.EquipBase.getChild("EquipC01");
        this.HairMain = this.Head.getChild("HairMain");
        this.Hair = this.Head.getChild("Hair");
        this.ArmRight02 = this.ArmRight01.getChild("ArmRight02");
        this.LegLeft02 = this.LegLeft01.getChild("LegLeft02");
        this.Skirt02 = this.Skirt01.getChild("Skirt02");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");
        this.EquipTL03 = this.ArmLeft02.getChild("EquipTL03");
        this.EquipMain03 = this.EquipMain01.getChild("EquipMain03");
        this.EquipC02 = this.EquipC01.getChild("EquipC02");
        this.HatBase = this.HairMain.getChild("HatBase");
        this.Hair01 = this.HairMain.getChild("Hair01");
        this.Hair02f1 = this.HairMain.getChild("Hair02f1");
        this.HairR01 = this.Hair.getChild("HairR01");
        this.Ahoke = this.Hair.getChild("Ahoke");
        this.HairL01 = this.Hair.getChild("HairL01");
        this.LegLeft03 = this.LegLeft02.getChild("LegLeft03");
        this.LegRight03 = this.LegRight02.getChild("LegRight03");
        this.EquipHead01 = this.EquipMain03.getChild("EquipHead01");
        this.EquipC05a = this.EquipC02.getChild("EquipC05a");
        this.EquipC04a = this.EquipC02.getChild("EquipC04a");
        this.Hair02b1 = this.Hair01.getChild("Hair02b1");
        this.Hair02a1 = this.Hair01.getChild("Hair02a1");
        this.Hair02e1 = this.Hair01.getChild("Hair02e1");
        this.Hair02d1 = this.Hair01.getChild("Hair02d1");
        this.Hair02c1 = this.Hair01.getChild("Hair02c1");
        this.HairR02 = this.HairR01.getChild("HairR02");
        this.HairL02 = this.HairL01.getChild("HairL02");
        this.Hair02b2 = this.Hair02b1.getChild("Hair02b2");
        this.Hair02a2 = this.Hair02a1.getChild("Hair02a2");
        this.Hair02e2 = this.Hair02e1.getChild("Hair02e2");
        this.Hair02d2 = this.Hair02d1.getChild("Hair02d2");
        this.Hair02c2 = this.Hair02c1.getChild("Hair02c2");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowHead = this.GlowBodyMain.getChild("GlowHead");
        this.HatBase2 = this.GlowHead.getChild("HatBase2");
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
        PartDefinition cloth01 = addBox(bodyMain, "Cloth01", 84, 31,
                -7.0F, 0.0F, -4.4F, 14.0F, 7.0F, 8.0F, 0.0F, -11.6F, 0.0F);
        addBox(cloth01, "Cloth02", 24, 73, -3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 0.0F, 0.0F, 4.8F, -4.3F);
        PartDefinition butt = addBox(bodyMain, "Butt", 54, 66,
                -7.0F, 0.0F, 0.0F, 14.0F, 7.0F, 8.0F, 0.0F, 3.0F, -4.0F, 0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 59,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                4.4F, 5.5F, 3.2F, -0.13962634015954636F, 0.0F, 0.10471975511965977F);
        PartDefinition legLeft02 = addMirroredBox(legLeft01, "LegLeft02", 0, 72,
                0.0F, 0.0F, 0.0F, 6.0F, 10.0F, 6.0F, -3.0F, 12.0F, -3.0F);
        addBox(legLeft02, "LegLeft03", 30, 76, -3.5F, 0.0F, -3.5F, 7.0F, 5.0F, 7.0F, 3.0F, 8.0F, 2.9F);
        PartDefinition skirt01 = addBox(butt, "Skirt01", 80, 16,
                -7.5F, 0.0F, 0.0F, 15.0F, 6.0F, 9.0F, 0.0F, 1.7F, -0.4F, -0.05235987755982988F, 0.0F, 0.0F);
        addBox(skirt01, "Skirt02", 76, 0,
                -8.0F, 0.0F, 0.0F, 16.0F, 6.0F, 10.0F, 0.0F, 3.5F, -0.4F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 59,
                -3.0F, 0.0F, -3.0F, 6.0F, 12.0F, 6.0F,
                -4.4F, 5.5F, 3.2F, -0.05235987755982988F, 0.0F, -0.10471975511965977F);
        PartDefinition legRight02 = addBox(legRight01, "LegRight02", 0, 72,
                -6.0F, 0.0F, 0.0F, 6.0F, 10.0F, 6.0F, 3.0F, 12.0F, -3.0F);
        addMirroredBox(legRight02, "LegRight03", 30, 76, -3.5F, 0.0F, -3.5F, 7.0F, 5.0F, 7.0F, -3.0F, 8.0F, 2.9F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 0, 88,
                -2.5F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F,
                7.3F, -9.4F, -0.7F, 0.17453292519943295F, 0.0F, -0.3141592653589793F);
        PartDefinition armLeft02 = addMirroredBox(armLeft01, "ArmLeft02", 24, 88,
                -6.0F, 0.0F, -6.0F, 6.0F, 8.0F, 6.0F, 3.5F, 10.0F, 3.0F);
        addMirroredBox(armLeft02, "ArmLeft03", 36, 102, -2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, -3.0F, 6.0F, -3.0F);
        addBox(armLeft02, "EquipTL03", 36, 45,
                0.0F, -12.0F, -3.5F, 1.0F, 24.0F, 7.0F,
                0.5F, 4.0F, -3.0F, -0.13962634015954636F, -0.10471975511965977F, -0.05235987755982988F);
        PartDefinition equipBase = addBox(bodyMain, "EquipBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -1.0F, 0.0F);
        PartDefinition equipMain01 = addBox(equipBase, "EquipMain01", 0, 0,
                -5.5F, -1.0F, 0.0F, 11.0F, 9.0F, 12.0F, 0.0F, -4.0F, 5.0F);
        addBox(equipMain01, "EquipMain04", 0, 26,
                -3.0F, 0.0F, -3.0F, 6.0F, 16.0F, 6.0F, 0.0F, -16.5F, 9.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition equipMain03 = addBox(equipMain01, "EquipMain03", 63, 13,
                -1.0F, 0.0F, -1.5F, 2.0F, 6.0F, 3.0F, 0.0F, 9.5F, 9.0F, 0.5009094953223726F, 0.0F, 0.0F);
        PartDefinition equipHead01 = addBox(equipMain03, "EquipHead01", 0, 0,
                0.0F, -1.5F, -12.0F, 2.0F, 3.0F, 18.0F,
                0.0F, 6.5F, -0.5F, 3.141592653589793F, -1.8325957145940461F, -1.5707963267948966F);
        PartDefinition equipHead02 = addBox(equipHead01, "EquipHead02", 0, 0,
                -1.5F, -7.0F, 0.0F, 3.0F, 14.0F, 3.0F, 1.0F, 0.0F, -15.0F);
        addBox(equipHead02, "EquipHead04", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, -4.8F, 2.5F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipHead02, "EquipHead05", 0, 0, -1.0F, -5.0F, 0.0F, 2.0F, 10.0F, 2.0F, 0.0F, 0.0F, -2.0F);
        addBox(equipHead02, "EquipHead03", 0, 0,
                -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 6.0F, 0.0F, 4.8F, 2.5F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition equipTR02 = addBox(equipMain01, "EquipTR02", 0, 0,
                -3.0F, -4.0F, -9.0F, 3.0F, 9.0F, 12.0F,
                -5.5F, 6.0F, 4.5F, 0.13962634015954636F, 0.06981317007977318F, 0.0F);
        addBox(equipTR02, "EquipTR02f", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, 2.3F, 2.5F);
        addBox(equipTR02, "EquipTR02a", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, -1.3F, 0.0F, -19.8F);
        addBox(equipTR02, "EquipTR02e", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, 0.0F, 2.2F);
        addBox(equipTR02, "EquipTR02d", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, -1.3F, -2.3F, 3.0F);
        addBox(equipTR02, "EquipTR02b", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, -1.3F, -2.3F, -18.8F);
        addBox(equipTR02, "EquipTR02c", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, -1.3F, 2.3F, -19.5F);
        addBox(equipMain01, "EquipMain02", 52, 8,
                -4.0F, 0.0F, 0.0F, 8.0F, 7.0F, 8.0F, 0.0F, 6.9F, 1.2F, 0.6283185307179586F, 0.0F, 0.0F);
        PartDefinition equipTL02 = addBox(equipMain01, "EquipTL02", 0, 0,
                0.0F, -4.0F, -9.0F, 3.0F, 9.0F, 12.0F,
                5.5F, 6.0F, 4.5F, 0.13962634015954636F, -0.06981317007977318F, 0.0F);
        addBox(equipTL02, "EquipTL02d", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, -2.3F, 3.0F);
        addBox(equipTL02, "EquipTL02b", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 10.0F, 1.3F, -2.3F, -18.8F);
        addBox(equipTL02, "EquipTL02e", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, 0.0F, 2.2F);
        addBox(equipTL02, "EquipTL02a", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, 1.3F, 0.0F, -19.8F);
        addBox(equipTL02, "EquipTL02c", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 11.0F, 1.3F, 2.3F, -19.5F);
        addBox(equipTL02, "EquipTL02f", 0, 0, -1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 2.0F, 1.3F, 2.3F, 2.5F);
        PartDefinition equipC01 = addBox(equipBase, "EquipC01", 0, 0,
                -2.0F, 0.0F, -2.0F, 4.0F, 8.0F, 4.0F, -7.0F, -11.0F, 9.0F);
        PartDefinition equipC02 = addBox(equipC01, "EquipC02", 0, 0,
                -3.5F, -3.0F, -3.5F, 7.0F, 3.0F, 7.0F,
                -2.0F, 0.5F, 0.0F, -0.17453292519943295F, 0.6283185307179586F, 0.0F);
        addBox(equipC02, "EquipC03", 0, 0, -3.0F, 0.0F, 0.0F, 6.0F, 2.0F, 5.0F, 0.0F, -5.0F, -2.0F);
        PartDefinition equipC05a = addBox(equipC02, "EquipC05a", 0, 0,
                -1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F, 1.5F, -3.0F, 0.0F);
        addBox(equipC05a, "EquipC05b", 0, 0, -0.5F, -0.5F, -10.0F, 1.0F, 1.0F, 10.0F, 0.0F, 0.0F, -6.0F);
        PartDefinition equipC04a = addBox(equipC02, "EquipC04a", 0, 0,
                -1.0F, -1.0F, -6.0F, 2.0F, 2.0F, 6.0F, -1.5F, -3.0F, 0.0F);
        addBox(equipC04a, "EquipC04b", 0, 0, -0.5F, -0.5F, -10.0F, 1.0F, 1.0F, 10.0F, 0.0F, 0.0F, -6.0F);
        PartDefinition head = addBox(bodyMain, "Head", 44, 101,
                -7.0F, -14.5F, -6.5F, 14.0F, 14.0F, 13.0F, 0.0F, -11.8F, -1.0F, 0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition hairMain = addBox(head, "HairMain", 46, 104,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 10.0F, 0.0F, -14.8F, -2.8F);
        PartDefinition hatBase = addBox(hairMain, "HatBase", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                -1.0F, -2.4F, 1.5F, -0.10471975511965977F, 0.7853981633974483F, 0.0F);
        addBox(hatBase, "Hat03c", 23, 43,
                0.0F, -4.0F, 0.0F, 5.0F, 3.0F, 5.0F, -0.5F, 2.0F, 0.0F, -0.03490658503988659F, 0.0F, 0.0F);
        addBox(hatBase, "Hat01a", 46, 0, 0.0F, 0.0F, -6.0F, 6.0F, 2.0F, 6.0F, -0.7F, 0.0F, 0.0F);
        addBox(hatBase, "Hat01b", 46, 0, 0.0F, 0.0F, 0.0F, 6.0F, 2.0F, 6.0F, -0.7F, 0.0F, 0.0F);
        addBox(hatBase, "Hat01c", 46, 0, -6.0F, 0.0F, 0.0F, 6.0F, 2.0F, 6.0F, 0.7F, 0.0F, 0.0F);
        addBox(hatBase, "Hat03d", 23, 43,
                -5.0F, -4.0F, 0.0F, 5.0F, 3.0F, 5.0F, 0.5F, 2.0F, 0.0F, -0.03490658503988659F, 0.0F, 0.0F);
        addBox(hatBase, "Hat02b", 0, 24,
                0.0F, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 4.8F, -1.7F, -2.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(hatBase, "Hat01d", 46, 0, -6.0F, 0.0F, -6.0F, 6.0F, 2.0F, 6.0F, 0.7F, 0.0F, 0.0F);
        addMirroredBox(hatBase, "Hat03a", 23, 43,
                0.0F, -4.0F, -5.0F, 5.0F, 3.0F, 5.0F, -0.3F, 2.0F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(hatBase, "Hat03b", 23, 43,
                -5.0F, -4.0F, -5.0F, 5.0F, 3.0F, 5.0F, 0.3F, 2.0F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(hatBase, "Hat02a", 55, 0,
                -4.5F, 0.0F, -6.0F, 9.0F, 0.0F, 6.0F, 0.0F, 2.0F, -6.0F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition hair01 = addBox(hairMain, "Hair01", 38, 23,
                -7.5F, 0.0F, -10.0F, 15.0F, 12.0F, 8.0F, 0.0F, 9.0F, 12.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair02b1 = addBox(hair01, "Hair02b1", 24, 26,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F,
                -4.0F, 7.0F, -2.4F, 0.2617993877991494F, -0.17453292519943295F, 0.2617993877991494F);
        addBox(hair02b1, "Hair02b2", 24, 66,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F, 0.0F, 7.0F, 0.0F, -0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition hair02a1 = addBox(hair01, "Hair02a1", 24, 26,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F, 0.0F, 10.0F, -2.2F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(hair02a1, "Hair02a2", 24, 32,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F, 0.0F, 7.0F, 0.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition hair02e1 = addBox(hair01, "Hair02e1", 24, 22,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F,
                7.4F, -4.0F, -5.5F, 0.05235987755982988F, 0.0F, -0.6108652381980153F);
        addMirroredBox(hair02e1, "Hair02e2", 24, 62,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 0.0F, 7.0F, 0.0F, 0.0F, 0.0F, 0.8726646259971648F);
        PartDefinition hair02d1 = addBox(hair01, "Hair02d1", 28, 22,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F,
                -7.4F, 0.0F, -5.5F, 0.2617993877991494F, 0.0F, 0.3490658503988659F);
        addMirroredBox(hair02d1, "Hair02d2", 28, 62,
                0.0F, 0.0F, -2.0F, 0.0F, 7.0F, 4.0F, 0.0F, 7.0F, 0.0F, 0.0F, 0.0F, -0.5235987755982988F);
        PartDefinition hair02c1 = addBox(hair01, "Hair02c1", 24, 26,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F,
                4.2F, 6.0F, -2.4F, 0.17453292519943295F, 0.17453292519943295F, -0.40142572795869574F);
        addBox(hair02c1, "Hair02c2", 24, 66,
                -2.0F, 0.0F, 0.0F, 4.0F, 7.0F, 0.0F, 0.0F, 7.0F, 0.0F, -0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition hair02f1 = addBox(hairMain, "Hair02f1", 25, 26,
                -1.5F, 0.0F, 0.0F, 3.0F, 5.0F, 0.0F,
                5.0F, 1.0F, 9.5F, 0.7853981633974483F, 0.3490658503988659F, -0.13962634015954636F);
        addMirroredBox(hair02f1, "Hair02f2", 26, 68,
                -1.5F, 0.0F, 0.0F, 3.0F, 4.0F, 0.0F, 0.0F, 5.0F, 0.0F, 0.6283185307179586F, 0.0F, 0.0F);
        PartDefinition hair = addBox(head, "Hair", 50, 81, -8.0F, -8.0F, -7.4F, 16.0F, 12.0F, 8.0F, 0.0F, -7.5F, 0.3F);
        addBox(hair, "HairU01", 52, 45, -8.5F, 0.0F, 0.0F, 17.0F, 15.0F, 6.0F, 0.0F, -6.2F, -7.1F);
        PartDefinition hairR01 = addBox(hair, "HairR01", 89, 102,
                -0.5F, 0.0F, 0.0F, 1.0F, 9.0F, 3.0F,
                -8.0F, 2.6F, -4.7F, -0.2617993877991494F, 0.08726646259971647F, -0.08726646259971647F);
        addBox(hairR01, "HairR02", 88, 104,
                -0.5F, 0.0F, 0.0F, 1.0F, 7.0F, 3.0F,
                0.1F, 8.5F, 0.0F, 0.20943951023931953F, 0.0F, -0.08726646259971647F);
        addBox(hair, "Ahoke", 0, 37,
                0.0F, 0.0F, -11.0F, 0.0F, 11.0F, 11.0F,
                -4.5F, -7.4F, -7.0F, -0.5235987755982988F, 1.2217304763960306F, 0.0F);
        PartDefinition hairL01 = addBox(hair, "HairL01", 89, 102,
                -0.5F, 0.0F, 0.0F, 1.0F, 9.0F, 3.0F,
                8.0F, 2.5F, -4.4F, -0.2617993877991494F, -0.08726646259971647F, 0.08726646259971647F);
        addBox(hairL01, "HairL02", 88, 104,
                -0.5F, 0.0F, 0.0F, 1.0F, 7.0F, 3.0F,
                -0.1F, 8.5F, 0.0F, 0.3141592653589793F, 0.0F, 0.08726646259971647F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 0, 88,
                -3.5F, -1.0F, -3.0F, 6.0F, 11.0F, 6.0F,
                -7.3F, -9.4F, -0.7F, 0.17453292519943295F, 0.0F, 0.3141592653589793F);
        PartDefinition armRight02 = addBox(armRight01, "ArmRight02", 24, 88,
                0.0F, 0.0F, -6.0F, 6.0F, 8.0F, 6.0F, -3.5F, 10.0F, 3.0F);
        addBox(armRight02, "ArmRight03", 36, 102, -2.5F, 0.0F, -2.5F, 5.0F, 5.0F, 5.0F, 3.0F, 6.0F, -3.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -9.0F, 0.0F);
        PartDefinition glowHead = addEmpty(glowBodyMain, "GlowHead", 0.0F, -11.8F, -1.0F);
        PartDefinition hatBase2 = addBox(glowHead, "HatBase2", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -8.0F, 0.0F, -0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(hatBase2, "Hat201_01", 98, 46, 0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, 0.0F, -9.0F);
        addBox(hatBase2, "Hat201_02", 98, 46, -9.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, 0.0F, -9.0F);
        addMirroredBox(hatBase2, "Hat201_03", 98, 46, 0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, 0.0F, 8.0F);
        addBox(hatBase2, "Hat201_04", 98, 46, -9.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, 0.0F, 8.0F);
        addMirroredBox(hatBase2, "Hat201_05", 98, 46,
                0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 8.0F, 0.0F, 0.0F, 0.0F, 1.5707963267948966F, 0.0F);
        addBox(hatBase2, "Hat201_06", 98, 46,
                0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, 8.0F, 0.0F, 9.0F, 0.0F, 1.5707963267948966F, 0.0F);
        addMirroredBox(hatBase2, "Hat201_07", 98, 46,
                0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, -9.0F, 0.0F, 0.0F, 0.0F, 1.5707963267948966F, 0.0F);
        addBox(hatBase2, "Hat201_08", 98, 46,
                0.0F, -9.0F, 0.0F, 9.0F, 9.0F, 1.0F, -9.0F, 0.0F, 9.0F, 0.0F, 1.5707963267948966F, 0.0F);
        addMirroredBox(hatBase2, "Hat201_09", 98, 46,
                0.0F, 0.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, -9.0F, 0.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(hatBase2, "Hat201_10", 98, 46,
                0.0F, 0.0F, 0.0F, 9.0F, 9.0F, 1.0F, -9.0F, -9.0F, 0.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addMirroredBox(hatBase2, "Hat201_11", 98, 46,
                0.0F, 0.0F, 0.0F, 9.0F, 9.0F, 1.0F, 0.0F, -9.0F, 9.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(hatBase2, "Hat201_12", 98, 46,
                0.0F, 0.0F, 0.0F, 9.0F, 9.0F, 1.0F, -9.0F, -9.0F, 9.0F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(hatBase2, "Hat202a", 46, 8,
                -3.0F, 0.0F, -0.5F, 6.0F, 4.0F, 1.0F, 9.5F, -2.5F, 0.0F, 0.0F, 1.57F, -0.08726646259971647F);
        addBox(hatBase2, "Hat202b", 46, 8,
                -3.0F, 0.0F, -0.5F, 6.0F, 4.0F, 1.0F, -9.5F, -2.5F, 0.0F, 0.0F, 1.57F, 0.08726646259971647F);

        addFaceParts(glowHead, -12.2F, -4.2F, -3.0F, -6.8F,
                new int[] {22, 52, 100, 58, 114, 56}, new int[] {114, 61});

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

        flag = !EmotionHelper.checkModelState(1, state); // armor
        this.EquipTL03.visible = !flag;

        boolean fh1 = EmotionHelper.checkModelState(2, state); // hat state 1
        boolean fh2 = EmotionHelper.checkModelState(3, state); // hat state 2
        boolean fh3 = EmotionHelper.checkModelState(4, state); // hat state 3

        // hat state 1
        if (fh1) {
            this.HatBase.visible = true;
            this.Hair02f1.visible = true;
            this.Hair01.visible = true;
            this.HatBase2.visible = false;
        }
        // hat state 2
        else if (fh2 && fh3) {
            this.HatBase.visible = false;
            this.Hair01.visible = false;
            this.Hair02f1.visible = false;
            this.HatBase2.visible = true;
            this.HatBase2.xRot = -1.35F;
            this.setLegacyPartOffsetY(this.HatBase2, 0F);
            this.setLegacyPartOffsetZ(this.HatBase2, 0.1F);
        }
        // hat state 3
        else if (fh2) {
            this.HatBase.visible = false;
            this.Hair02f1.visible = false;
            this.Hair01.visible = true;
            this.HatBase2.visible = true;
            this.HatBase2.xRot = -0.2618F;
            this.setLegacyPartOffsetY(this.HatBase2, 0F);
            this.setLegacyPartOffsetZ(this.HatBase2, 0F);
        }
        // hat state 4
        else if (fh3) {
            this.HatBase.visible = false;
            this.Hair02f1.visible = false;
            this.Hair01.visible = true;
            this.HatBase2.visible = true;
            this.HatBase2.xRot = -0.7F;
            this.setLegacyPartOffsetY(this.HatBase2, -0.06F);
            this.setLegacyPartOffsetZ(this.HatBase2, 0.06F);
        }
        // no hat
        else {
            this.HatBase.visible = false;
            this.Hair02f1.visible = true;
            this.Hair01.visible = true;
            this.HatBase2.visible = false;
        }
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
        this.translateLegacyPose(0F, 0.51F + 0.25F * ent.getScaleLevel(), 0F);


        this.setFaceHungry(ent);

        // body
        this.Head.xRot = 0F;
        this.Head.yRot = 0F;
        this.Head.zRot = 0F;
        this.Ahoke.yRot = 0.5236F;
        this.BodyMain.xRot = 1.4F;
        this.Butt.xRot = 0.21F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.Skirt01.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        this.Hair01.xRot = -0.07F;
        this.setLegacyPartOffsetY(this.Hair01, -0.2F);
        // arm
        this.ArmLeft01.xRot = -2.8F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = 0.7F;
        this.ArmRight01.xRot = -2.8F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -0.7F;
        this.ArmLeft02.zRot = 1.0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.ArmRight02.zRot = -1.0F;
        this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        // leg
        this.LegLeft01.xRot = 0.1F;
        this.LegLeft01.yRot = 3.1415F;
        this.LegLeft01.zRot = -0.1F;
        this.LegRight01.xRot = 0.1F;
        this.LegRight01.yRot = 3.1415F;
        this.LegRight01.zRot = 0.1F;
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
        addk1 = angleAdd1 * 0.5F - 0.14F; // LegLeft01
        addk2 = angleAdd2 * 0.5F - 0.0523F; // LegRight01

        // head
        this.Head.xRot = f4 * 0.014F + 0.11F;
        this.Head.yRot = f3 * 0.01F;
        // body
        this.Ahoke.yRot = angleX * 0.2F + 1.2F;
        this.BodyMain.xRot = -0.1047F;
        this.BodyMain.yRot = 0F;
        this.BodyMain.zRot = 0F;
        this.Butt.xRot = 0.21F;
        this.setLegacyPartOffsetY(this.Butt, 0F);
        this.Skirt01.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt01, 0F);
        this.Skirt02.xRot = -0.052F;
        this.setLegacyPartOffsetY(this.Skirt02, 0F);
        // hair
        this.Hair01.xRot = angleX * 0.04F + 0.26F;
        this.Hair01.zRot = 0F;
        this.setLegacyPartOffsetY(this.Hair01, 0F);
        this.Hair02a1.xRot = -angleX1 * 0.1F + 0.26F;
        this.Hair02a1.zRot = 0F;
        this.Hair02b1.xRot = -angleX1 * 0.1F + 0.26F;
        this.Hair02b1.zRot = 0.26F;
        this.Hair02c1.xRot = -angleX1 * 0.1F + 0.17F;
        this.Hair02c1.zRot = -0.4F;
        this.Hair02d1.xRot = 0.2618F;
        this.Hair02d1.zRot = -angleX1 * 0.05F + 0.35F;
        this.Hair02e1.xRot = 0.05F;
        this.Hair02e1.zRot = angleX1 * 0.05F - 0.6F;
        this.Hair02a2.xRot = -angleX2 * 0.13F - 0.26F;
        this.Hair02b2.xRot = -angleX2 * 0.13F - 0.44F;
        this.Hair02c2.xRot = -angleX2 * 0.13F - 0.35F;
        this.Hair02d2.zRot = -angleX2 * 0.07F - 0.52F;
        this.Hair02e2.zRot = angleX2 * 0.07F + 0.87F;
        this.HairL01.xRot = angleX * 0.04F - 0.2618F;
        this.HairL01.zRot = 0.087F;
        this.HairL02.xRot = -angleX1 * 0.1F + 0.3142F;
        this.HairL02.zRot = 0.0873F;
        this.HairR01.xRot = angleX * 0.04F - 0.2618F;
        this.HairR01.zRot = -0.0873F;
        this.HairR02.xRot = -angleX1 * 0.1F + 0.21F;
        this.HairR02.zRot = -0.0873F;
        // arm
        this.ArmLeft01.xRot = angleAdd2 * 0.25F + 0.1745F;
        this.ArmLeft01.yRot = 0F;
        this.ArmLeft01.zRot = angleX * 0.03F - 0.3F;
        this.ArmLeft02.xRot = 0F;
        this.ArmLeft02.zRot = 0F;
        this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
        this.ArmRight01.xRot = angleAdd1 * 0.25F - 0.0523F;
        this.ArmRight01.yRot = 0F;
        this.ArmRight01.zRot = -angleX * 0.03F + 0.3F;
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
        this.EquipHead01.zRot = angleX * 0.2F - 1.5708F;
        this.EquipC02.yRot = 0.5F + this.Head.yRot * 0.5F;
        this.EquipC04a.xRot = -0.2F + this.Head.xRot;
        if (this.EquipC04a.xRot > 0F)
            this.EquipC04a.xRot = 0F;
        this.EquipC05a.xRot = this.EquipC04a.xRot;

        if (!EmotionHelper.checkModelState(0, ent.getStateEmotion(ID.S.State))) {
            this.ArmLeft01.zRot += 0.1F;
            this.ArmRight01.zRot -= 0.1F;
        }

        if (ent.getIsSprinting() || f1 > 0.95F) { // 奔跑動作
            // body
            this.Head.xRot -= 0.25F;
            this.BodyMain.xRot = 0.1F;
            this.Skirt01.xRot = -0.1F;
            this.Skirt02.xRot = -0.1885F;
            // arm
            this.ArmLeft01.xRot = 0.35F;
            this.ArmLeft01.zRot = -0.5F;
            this.ArmRight01.xRot = 0.35F;
            this.ArmRight01.zRot = 0.5F;
            // leg
            addk1 -= 0.2F;
            addk2 -= 0.2F;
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

        if (((IShipRiderType) ent).getRiderType() > 0) {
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
            this.ArmRight01.xRot = -0.3F;
            this.ArmRight01.yRot = 0.2F;
            this.ArmRight01.zRot = 0F;
            this.ArmRight02.xRot = -1.2F;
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

            if (ent.getIsSitting()) {
                // NOTE 1.20.1: GL11 replaced by PoseStack in new renderer API:
                // GL11.glTranslatef(0F, 0.21F, 0F);
                // arm
                this.translateLegacyPose(0F, 0.21F, 0F);
                this.ArmLeft01.xRot = -0.6F;
                this.ArmLeft01.yRot = 0F;
                this.ArmLeft01.zRot = 0.2F;
                this.ArmLeft02.xRot = 0F;
                this.ArmRight01.xRot = -0.6F;
                this.ArmRight01.yRot = 0F;
                this.ArmRight01.zRot = -0.2F;
                this.ArmRight02.xRot = 0F;
            }

            if (((IShipRiderType) ent).getRiderType() > 1) {
                // body
                this.Head.yRot *= 0.5F;
                this.Head.zRot = 0F;
                // arm
                this.ArmLeft01.xRot = -0.8F;
                this.ArmLeft01.yRot = -1.5F;
                this.ArmLeft01.zRot = 0F;
                this.ArmLeft02.xRot = 0F;
                this.ArmLeft02.zRot = 1.45F;
                this.ArmRight01.xRot = -0.8F;
                this.ArmRight01.yRot = 1.5F;
                this.ArmRight01.zRot = 0F;
                this.ArmRight02.xRot = 0F;
                this.ArmRight02.zRot = -1.45F;
                // equip
                this.EquipBase.visible = false;

                if (ent.getIsSitting()) {
                    // Body
                    // [PORT] Restored from 1.10.2 GlStateManager.translate

                    this.Head.xRot -= 0.1F;
                    this.BodyMain.xRot = 0F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, -0.1F);
                    this.Skirt01.xRot = -0.07F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.16F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.08F);
                    // leg
                    addk1 = -0.65F;
                    addk2 = -0.65F;
                    this.LegLeft01.yRot = 0.2F;
                    this.LegLeft01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                    this.LegLeft02.xRot = 2.45F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.LegRight01.yRot = -0.2F;
                    this.LegRight01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    this.LegRight02.xRot = 2.45F;
                    this.LegRight02.zRot = -0.0175F;
                }
            }
        } else {
            // 騎乘動作
            if (ent.getIsSitting() || ent.getIsRiding()) {
                if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                    // [PORT] Restored from 1.10.2 GlStateManager.translate
                    this.translateLegacyPose(0F, 0.52F, 0F);

                    setFaceBlink1(ent);
                    // body
                    this.Head.xRot = -0.9F;
                    this.Head.yRot = -1.1F;
                    this.Head.zRot = 0F;
                    this.BodyMain.xRot = 1.4F;
                    // hair
                    this.Hair01.xRot -= 0.1F;
                    this.setLegacyPartOffsetY(this.Hair01, -0.2F);
                    // leg
                    addk1 = -0.1F;
                    addk2 = 0F;
                    this.LegLeft01.yRot = 0F;
                    this.LegLeft01.zRot = 0.2F;
                    this.LegRight01.yRot = 0F;
                    this.LegRight01.zRot = -0.2F;
                    this.LegRight02.xRot = 0.3F;
                    // arm
                    this.ArmLeft01.xRot = -2.8F;
                    this.ArmLeft01.yRot = 0F;
                    this.ArmLeft01.zRot = -0.2F;
                    this.ArmRight01.xRot = -2.8F;
                    this.ArmRight01.yRot = 0F;
                    this.ArmRight01.zRot = -0.7F;
                    this.ArmLeft02.zRot = 0.5F;
                    this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
                    this.ArmRight02.zRot = -1.0F;
                    this.setLegacyPartOffsetX(this.ArmRight02, 0F);
                } else {
                    // Body
                    this.translateLegacyPose(0F, 0.3F, 0F);
                    this.Head.xRot -= 0.1F;
                    this.BodyMain.xRot = 0F;
                    this.Butt.xRot = -0.2F;
                    this.setLegacyPartOffsetY(this.Butt, -0.1F);
                    this.Skirt01.xRot = -0.07F;
                    this.setLegacyPartOffsetY(this.Skirt01, -0.05F);
                    this.Skirt02.xRot = -0.16F;
                    this.setLegacyPartOffsetY(this.Skirt02, -0.08F);
                    // arm
                    this.ArmLeft01.xRot = -0.4F;
                    this.ArmLeft01.zRot = 0.15F;
                    this.ArmRight01.xRot = -0.4F;
                    this.ArmRight01.zRot = -0.15F;
                    // leg
                    addk1 = -0.65F;
                    addk2 = -0.65F;
                    this.LegLeft01.yRot = 0.2F;
                    this.LegLeft01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegLeft02, 0.375F);
                    this.LegLeft02.xRot = 2.45F;
                    this.LegLeft02.zRot = 0.0175F;
                    this.LegRight01.yRot = -0.2F;
                    this.LegRight01.zRot = 0F;
                    this.setLegacyPartOffsetZ(this.LegRight02, 0.375F);
                    this.LegRight02.xRot = 2.45F;
                    this.LegRight02.zRot = -0.0175F;
                }
            } // end if sitting
        }

        // 攻擊動作
        if (ent.getAttackTick() > 30) {
            setFaceAttack(ent);
            // arm
            this.ArmLeft01.xRot = -1.55F;
            this.ArmLeft01.yRot = 0.3F;
            this.ArmLeft01.zRot = 0F;
            this.ArmLeft02.xRot = 0F;
            this.ArmLeft02.zRot = 0.7F;
            this.ArmRight01.xRot = -1.7F;
            this.ArmRight01.yRot = -0.1F;
            this.ArmRight01.zRot = 1.5F;
            this.ArmRight02.xRot = 0F;
            this.ArmRight02.zRot = 0F;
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

        // caress
        if (ent.getStateEmotion(ID.S.Emotion3) == ID.Emotion3.CARESS) {
            setFaceShy(ent);
            // body
            this.Head.xRot += 0.6F;
            // arm
            this.ArmLeft01.xRot = -0.44F;
            this.ArmLeft01.yRot = 0F;
            this.ArmLeft01.zRot = 0.4F;
            this.ArmLeft02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmLeft02, 0F);
            this.ArmRight01.xRot = -0.4F;
            this.ArmRight01.yRot = 0F;
            this.ArmRight01.zRot = -0.4F;
            this.ArmRight02.zRot = 0F;
            this.setLegacyPartOffsetX(this.ArmRight02, 0F);
        }

        // 鬢毛調整
        headX = this.Head.xRot * -0.5F;
        headZ = this.Head.zRot * -0.5F;
        this.Hair01.xRot += headX;
        this.Hair01.zRot += headZ;
        this.Hair02a1.xRot += headX;
        this.Hair02a1.zRot += headZ;
        this.Hair02b1.xRot += headX;
        this.Hair02b1.zRot += headZ;
        this.Hair02c1.xRot += headX;
        this.Hair02c1.zRot += headZ;
        this.Hair02d1.xRot += headX;
        this.Hair02d1.zRot += headZ;
        this.Hair02e1.xRot += headX;
        this.Hair02e1.zRot += headZ;
        this.HairL01.zRot += headZ;
        this.HairL02.zRot += headZ;
        this.HairR01.zRot += headZ;
        this.HairR02.zRot += headZ * 2F;
        this.HairL01.xRot += headX;
        this.HairL02.xRot += headX;
        this.HairR01.xRot += headX;
        this.HairR02.xRot += headX;

        // leg motion
        this.LegLeft01.xRot = addk1;
        this.LegRight01.xRot = addk2;
    }
}
