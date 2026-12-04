package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.EmotionHelper;
import com.lulan.shincolle.utility.EntityHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class ModelMountMiH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_mih"), "main");

    private final ModelPart BodyMain;
    private final ModelPart LowerMain;
    private final ModelPart LegArmorBase;
    private final ModelPart TopCannonBase;
    private final ModelPart TopCannonBase_1;
    private final ModelPart LegArmorA1;
    private final ModelPart LegArmorA2;
    private final ModelPart LegArmorA3;
    private final ModelPart LegArmorA4;
    private final ModelPart LegArmorB1;
    private final ModelPart LegArmorB2;
    private final ModelPart LegArmorB3;
    private final ModelPart LegArmorB4;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowLowerMain;
    private final ModelPart GlowTopCannonBase;
    private final ModelPart GlowTopCannonBase_1;

    public ModelMountMiH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.97F;
        this.offsetX = 0F;
        this.offsetY = 0.08F;
        this.offsetZ = 0F;
        this.BodyMain = root.getChild("BodyMain");
        this.LowerMain = this.BodyMain.getChild("LowerMain");
        this.LegArmorBase = this.BodyMain.getChild("LegArmorBase");
        this.TopCannonBase = this.LowerMain.getChild("TopCannonBase");
        this.TopCannonBase_1 = this.LowerMain.getChild("TopCannonBase_1");
        this.LegArmorA4 = this.LegArmorBase.getChild("LegArmorA4");
        this.LegArmorA1 = this.LegArmorBase.getChild("LegArmorA1");
        this.LegArmorA2 = this.LegArmorBase.getChild("LegArmorA2");
        this.LegArmorA3 = this.LegArmorBase.getChild("LegArmorA3");
        this.LegArmorB4 = this.LegArmorA4.getChild("LegArmorB4");
        this.LegArmorB1 = this.LegArmorA1.getChild("LegArmorB1");
        this.LegArmorB2 = this.LegArmorA2.getChild("LegArmorB2");
        this.LegArmorB3 = this.LegArmorA3.getChild("LegArmorB3");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowLowerMain = this.GlowBodyMain.getChild("GlowLowerMain");
        this.GlowTopCannonBase = this.GlowLowerMain.getChild("GlowTopCannonBase");
        this.GlowTopCannonBase_1 = this.GlowLowerMain.getChild("GlowTopCannonBase_1");

        // Tongue parts

        // TopCannon parts (GlowTopCannonBase children)

        // TopCannon parts (GlowTopCannonBase_1 children)
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -10.0F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition upperMain = addBox(bodyMain, "UpperMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 9.5F, 14.0F, -0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition back = addMirroredBox(upperMain, "Back", 19, 15,
                -10.0F, -14.0F, 9.5F, 10.0F, 6.0F, 3.0F, 0.0F, 9.0F, -10.0F);
        PartDefinition back_1 = addBox(back, "Back_1", 19, 15, 0.0F, -5.0F, 0.0F, 10.0F, 6.0F, 3.0F, 0.0F, -9.0F, 9.5F);
        addBox(back_1, "EquipHead01b", 16, 17,
                -6.5F, 0.0F, 0.0F, 13.0F, 6.0F, 3.0F, 13.6F, -5.0F, -3.5F, 0.0F, 0.6108652381980153F, 0.0F);
        addBox(back_1, "EquipHead01d", 16, 15,
                -6.5F, 0.0F, 0.0F, 13.0F, 6.0F, 3.0F, -13.6F, -5.0F, -3.5F, 0.0F, -0.6108652381980153F, 0.0F);
        PartDefinition head = addMirroredBox(back, "Head", 20, 17,
                -9.0F, -8.0F, -5.0F, 9.0F, 6.0F, 3.0F, 0.0F, -12.0F, 14.0F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition equipHead01 = addBox(head, "EquipHead01", 20, 16,
                0.0F, -8.0F, -5.0F, 9.0F, 6.0F, 3.0F, 0.0F, 0.0F, 0.0F);
        addBox(equipHead01, "EquipHead01a_1", 17, 0,
                -6.0F, 0.0F, 0.0F, 12.0F, 7.0F, 3.0F,
                14.0F, -8.1F, -6.1F, -0.20943951023931953F, -2.530727415391778F, 0.05235987755982988F);
        PartDefinition equipHeadBack1 = addMirroredBox(head, "EquipHeadBack1", 13, 1,
                -9.0F, -9.5F, -9.2F, 9.0F, 2.0F, 10.0F, 0.0F, -2.0F, -10.1F, -0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition equipHeadBack2 = addMirroredBox(equipHeadBack1, "EquipHeadBack2", 9, 0,
                -10.0F, -12.0F, -11.0F, 10.0F, 2.0F, 13.0F, 0.0F, 0.5F, -2.2F, 0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition equipHead03_1 = addBox(equipHeadBack2, "EquipHead03_1", 31, 50,
                -6.0F, 1.0F, -4.0F, 10.0F, 11.0F, 3.0F,
                13.3F, -8.2F, -1.4F, -0.17453292519943295F, -1.5707963267948966F, -0.17453292519943295F);
        addMirroredBox(equipHead03_1, "EquipHead03a_1", 28, 43,
                -6.0F, 0.0F, 0.0F, 10.0F, 5.0F, 2.0F, -0.1F, 10.5F, -3.7F, 0.24434609527920614F, 0.0F, 0.0F);
        addBox(equipHeadBack2, "EquipHeadBack3g", 12, 0,
                -8.0F, 0.0F, 0.0F, 8.0F, 2.0F, 12.0F, -10.0F, -12.5F, -10.0F, 0.0F, 0.0F, -0.5759586531581287F);
        addBox(equipHeadBack2, "EquipHeadBack3b", 11, 0,
                0.0F, -4.0F, -5.5F, 10.0F, 2.0F, 10.0F, 0.0F, -7.0F, -13.0F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition equipHead03 = addMirroredBox(equipHeadBack2, "EquipHead03", 0, 50,
                -6.0F, 1.0F, -4.0F, 12.0F, 10.0F, 3.0F,
                11.2F, -7.9F, -10.6F, -0.3839724354387525F, -1.2217304763960306F, 0.0F);
        addBox(equipHead03, "EquipHead03a", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.1F, 10.5F, -3.7F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(equipHeadBack2, "EquipHeadBack3h", 15, 0,
                -9.0F, 0.0F, 0.0F, 9.0F, 2.0F, 8.0F,
                -10.0F, -12.0F, 3.5F, -1.0122909661567112F, -0.24434609527920614F, -0.5235987755982988F);
        addBox(equipHeadBack2, "EquipHeadBack2b", 9, 0, 0.0F, -12.0F, -11.0F, 10.0F, 2.0F, 13.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition equipHeadBack3 = addMirroredBox(equipHeadBack2, "EquipHeadBack3", 12, 0,
                -10.0F, -4.0F, -5.5F, 10.0F, 2.0F, 10.0F, 0.0F, -7.0F, -13.0F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition equipHead02 = addBox(equipHeadBack3, "EquipHead02", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 10.0F, 3.0F,
                8.0F, -1.0F, -2.0F, -0.8726646259971648F, -0.4363323129985824F, 0.22689280275926282F);
        addBox(equipHead02, "EquipHead02a", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 9.5F, -3.6F, 0.296705972839036F, 0.0F, 0.0F);
        PartDefinition equipHead01_1 = addBox(equipHeadBack3, "EquipHead01_1", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 10.0F, 3.0F,
                -8.0F, -1.0F, -2.0F, -0.8726646259971648F, 0.4363323129985824F, -0.22689280275926282F);
        addBox(equipHead01_1, "EquipHead01a", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 9.5F, -3.6F, 0.296705972839036F, 0.0F, 0.0F);
        PartDefinition equipHead00 = addMirroredBox(equipHeadBack3, "EquipHead00", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 10.0F, 3.0F, 0.0F, -2.0F, -4.0F, -0.8028514559173915F, 0.0F, 0.0F);
        addBox(equipHead00, "EquipHead00a", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 9.5F, -3.6F, 0.3141592653589793F, 0.0F, 0.0F);
        addMirroredBox(equipHeadBack2, "EquipHeadBack3e", 15, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 2.0F, 8.0F,
                10.0F, -12.0F, 3.5F, -1.0122909661567112F, 0.24434609527920614F, 0.5235987755982988F);
        addBox(equipHeadBack2, "EquipHeadBack3f", 18, 3,
                -3.0F, -2.0F, -4.0F, 6.0F, 2.0F, 8.0F,
                -11.2F, -8.0F, -12.4F, 0.3490658503988659F, 0.0F, -0.5235987755982988F);
        PartDefinition equipHead03_3 = addMirroredBox(equipHeadBack2, "EquipHead03_3", 31, 50,
                -4.0F, 1.0F, -4.0F, 10.0F, 11.0F, 3.0F,
                -13.3F, -8.2F, -1.4F, -0.17453292519943295F, 1.5707963267948966F, 0.17453292519943295F);
        addBox(equipHead03_3, "EquipHead03a_3", 28, 43,
                -4.0F, 0.0F, 0.0F, 10.0F, 5.0F, 2.0F, 0.1F, 10.5F, -3.7F, 0.24434609527920614F, 0.0F, 0.0F);
        addMirroredBox(equipHeadBack2, "EquipHeadBack3c", 18, 0,
                -3.0F, -2.0F, -4.0F, 6.0F, 2.0F, 8.0F,
                11.2F, -8.0F, -12.4F, 0.3490658503988659F, 0.0F, 0.5235987755982988F);
        addMirroredBox(equipHeadBack2, "EquipHeadBack3d", 12, 0,
                0.0F, 0.0F, 0.0F, 8.0F, 2.0F, 12.0F, 10.0F, -12.5F, -10.0F, 0.0F, 0.0F, 0.5759586531581287F);
        PartDefinition equipHead03_2 = addBox(equipHeadBack2, "EquipHead03_2", 0, 50,
                -6.0F, 1.0F, -4.0F, 12.0F, 10.0F, 3.0F,
                -11.2F, -7.9F, -10.6F, -0.3839724354387525F, 1.2217304763960306F, 0.0F);
        addBox(equipHead03_2, "EquipHead03a_2", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.1F, 10.5F, -3.7F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(head, "EquipHeadBack1b", 13, 0,
                -8.0F, -9.5F, -9.4F, 9.0F, 2.0F, 10.0F, 7.8F, -2.0F, -10.1F, -0.8726646259971648F, 0.0F, 0.0F);
        addMirroredBox(head, "EquipHead01c", 17, 0,
                -6.0F, 0.0F, 0.0F, 12.0F, 7.0F, 3.0F,
                -14.0F, -8.1F, -6.1F, -0.20943951023931953F, 2.530727415391778F, 0.05235987755982988F);
        PartDefinition lowerMain = addBox(bodyMain, "LowerMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 14.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition back_2 = addMirroredBox(lowerMain, "Back_2", 16, 15,
                -10.0F, -17.0F, 9.5F, 10.0F, 7.0F, 4.0F, 0.0F, -11.0F, -11.0F, 0.0F, 0.0F, 3.141592653589793F);
        PartDefinition head_1 = addBox(back_2, "Head_1", 19, 16,
                -9.0F, -8.0F, -5.0F, 9.0F, 4.0F, 4.0F, 0.0F, -12.0F, 14.0F, 0.08726646259971647F, 0.0F, 0.0F);
        addBox(head_1, "EquipHead01c_1", 17, 17,
                -6.0F, 0.0F, 0.0F, 12.0F, 4.0F, 3.0F,
                -11.8F, -8.1F, -8.9F, 0.20943951023931953F, -0.6108652381980153F, 0.05235987755982988F);
        PartDefinition equipHeadBack1_1 = addMirroredBox(head_1, "EquipHeadBack1_1", 13, 3,
                -9.0F, -10.5F, -9.2F, 9.0F, 2.0F, 10.0F, 0.0F, -2.0F, -10.1F, -0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition equipHeadBack2_1 = addMirroredBox(equipHeadBack1_1, "EquipHeadBack2_1", 9, 0,
                -10.0F, -12.0F, -11.0F, 10.0F, 2.0F, 13.0F, 0.0F, 0.5F, -2.2F, 0.7853981633974483F, 0.0F, 0.0F);
        PartDefinition equipHeadBack3_1 = addMirroredBox(equipHeadBack2_1, "EquipHeadBack3_1", 11, 0,
                -10.0F, -4.0F, -5.5F, 10.0F, 2.0F, 10.0F, 0.0F, -7.0F, -13.0F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition equipHead02_1 = addBox(equipHeadBack3_1, "EquipHead02_1", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 6.0F, 3.0F,
                8.0F, -1.0F, -2.0F, -0.8726646259971648F, -0.4363323129985824F, 0.22689280275926282F);
        addBox(equipHead02_1, "EquipHead02a_1", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 5.5F, -3.6F, 0.296705972839036F, 0.0F, 0.0F);
        PartDefinition equipHead00_1 = addMirroredBox(equipHeadBack3_1, "EquipHead00_1", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 6.0F, 3.0F, 0.0F, -2.0F, -4.0F, -0.8028514559173915F, 0.0F, 0.0F);
        addBox(equipHead00_1, "EquipHead00a_1", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 5.5F, -3.6F, 0.19198621771937624F, 0.0F, 0.0F);
        PartDefinition equipHead01_3 = addMirroredBox(equipHeadBack3_1, "EquipHead01_3", 0, 50,
                -6.0F, 0.0F, -4.0F, 12.0F, 6.0F, 3.0F,
                -8.0F, -1.0F, -2.0F, -0.8726646259971648F, 0.4363323129985824F, -0.22689280275926282F);
        addBox(equipHead01_3, "EquipHead01a_2", 0, 43,
                -6.0F, 0.0F, 0.0F, 12.0F, 5.0F, 2.0F, 0.0F, 5.5F, -3.6F, 0.296705972839036F, 0.0F, 0.0F);
        addBox(equipHeadBack2_1, "EquipHeadBack3g_1", 12, 0,
                -8.0F, 0.0F, 0.0F, 8.0F, 2.0F, 12.0F, -10.0F, -12.5F, -10.0F, 0.0F, 0.0F, -0.5759586531581287F);
        addMirroredBox(equipHeadBack2_1, "EquipHeadBack3e_1", 15, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 2.0F, 8.0F,
                10.0F, -12.0F, 3.5F, -1.0122909661567112F, 0.24434609527920614F, 0.5235987755982988F);
        PartDefinition equipHead03_6 = addBox(equipHeadBack2_1, "EquipHead03_6", 0, 50,
                -6.0F, 1.0F, -4.0F, 12.0F, 6.0F, 3.0F,
                -11.2F, -7.9F, -10.6F, -0.3839724354387525F, 1.2217304763960306F, 0.0F);
        addBox(equipHead03_6, "EquipHead03a_6", 0, 43,
                -6.0F, 0.0F, 0.0F, 11.0F, 5.0F, 2.0F,
                0.0F, 6.2F, -3.7F, 0.20943951023931953F, 0.0F, 0.017453292519943295F);
        PartDefinition equipHead03_7 = addMirroredBox(equipHeadBack2_1, "EquipHead03_7", 31, 50,
                -4.0F, 1.0F, -4.0F, 10.0F, 7.0F, 3.0F,
                -13.3F, -8.2F, -1.4F, -0.17453292519943295F, 1.5707963267948966F, 0.17453292519943295F);
        addBox(equipHead03_7, "EquipHead03a_7", 28, 43,
                -4.0F, 0.0F, 0.0F, 10.0F, 5.0F, 2.0F, 0.1F, 6.5F, -3.7F, 0.24434609527920614F, 0.0F, 0.0F);
        PartDefinition equipHead03_5 = addBox(equipHeadBack2_1, "EquipHead03_5", 31, 50,
                -6.0F, 1.0F, -4.0F, 10.0F, 7.0F, 3.0F,
                13.3F, -8.2F, -1.4F, -0.17453292519943295F, -1.5707963267948966F, -0.17453292519943295F);
        addMirroredBox(equipHead03_5, "EquipHead03a_5", 28, 43,
                -6.0F, 0.0F, 0.0F, 10.0F, 5.0F, 2.0F, -0.1F, 6.5F, -3.7F, 0.24434609527920614F, 0.0F, 0.0F);
        addMirroredBox(equipHeadBack2_1, "EquipHeadBack3d_1", 12, 0,
                0.0F, 0.0F, 0.0F, 8.0F, 2.0F, 12.0F, 10.0F, -12.5F, -10.0F, 0.0F, 0.0F, 0.5759586531581287F);
        PartDefinition equipHead03_4 = addMirroredBox(equipHeadBack2_1, "EquipHead03_4", 0, 50,
                -6.0F, 1.0F, -4.0F, 12.0F, 6.0F, 3.0F,
                11.2F, -7.9F, -10.6F, -0.3839724354387525F, -1.2217304763960306F, 0.0F);
        addBox(equipHead03_4, "EquipHead03a_4", 0, 43,
                -6.0F, 0.0F, 0.0F, 11.0F, 5.0F, 2.0F,
                1.0F, 6.3F, -3.7F, 0.20943951023931953F, 0.0F, -0.017453292519943295F);
        addBox(equipHeadBack2_1, "EquipHeadBack2b_1", 9, 0, 0.0F, -12.0F, -11.0F, 10.0F, 2.0F, 13.0F, 0.0F, 0.0F, 0.0F);
        addMirroredBox(equipHeadBack2_1, "EquipHeadBack3c_1", 18, 2,
                -3.0F, -2.0F, -4.0F, 6.0F, 2.0F, 8.0F,
                11.2F, -8.0F, -12.4F, 0.3490658503988659F, 0.0F, 0.5235987755982988F);
        addBox(equipHeadBack2_1, "EquipHeadBack3f_1", 18, 2,
                -3.0F, -2.0F, -4.0F, 6.0F, 2.0F, 8.0F,
                -11.2F, -8.0F, -12.4F, 0.3490658503988659F, 0.0F, -0.5235987755982988F);
        addBox(equipHeadBack2_1, "EquipHeadBack3h_1", 15, 0,
                -9.0F, 0.0F, 0.0F, 9.0F, 2.0F, 8.0F,
                -10.0F, -12.0F, 3.5F, -1.0122909661567112F, -0.24434609527920614F, -0.5235987755982988F);
        addBox(equipHeadBack2_1, "EquipHeadBack3b_1", 11, 0,
                0.0F, -4.0F, -5.5F, 10.0F, 2.0F, 10.0F, 0.0F, -7.0F, -13.0F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition equipHead01_2 = addBox(head_1, "EquipHead01_2", 19, 18,
                0.0F, -8.0F, -5.0F, 9.0F, 4.0F, 4.0F, 0.0F, 0.0F, 0.0F);
        addMirroredBox(equipHead01_2, "EquipHead01a_3", 17, 17,
                -6.0F, 0.0F, 0.0F, 12.0F, 4.0F, 3.0F,
                11.7F, -8.1F, -8.9F, 0.20943951023931953F, 0.6108652381980153F, -0.05235987755982988F);
        addBox(head_1, "EquipHeadBack1b_1", 13, 3,
                -8.0F, -10.5F, -9.4F, 9.0F, 2.0F, 10.0F, 7.8F, -2.0F, -10.1F, -0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition back_3 = addBox(back_2, "Back_3", 16, 15,
                0.0F, -5.0F, 0.0F, 10.0F, 7.0F, 4.0F, 0.0F, -12.0F, 9.5F);
        addMirroredBox(back_3, "EquipHead01b_1", 16, 15,
                -6.5F, 0.0F, 0.0F, 13.0F, 6.0F, 3.0F, 12.7F, -5.0F, -3.3F, 0.0F, 0.6108652381980153F, 0.0F);
        addBox(back_3, "EquipHead01d_1", 16, 15,
                -6.5F, 0.0F, 0.0F, 13.0F, 6.0F, 3.0F, -12.7F, -5.0F, -3.3F, 0.0F, -0.6981317007977318F, 0.0F);
        PartDefinition topCannonBase = addBox(lowerMain, "TopCannonBase", 32, 26,
                -5.0F, -6.0F, -3.0F, 10.0F, 5.0F, 6.0F,
                13.0F, 1.0F, -15.0F, -0.13962634015954636F, -0.17453292519943295F, 0.08726646259971647F);
        addBox(topCannonBase, "TopCannonUnder", 44, 27, -2.0F, 0.0F, -4.0F, 4.0F, 3.0F, 5.0F, 0.0F, -1.0F, 2.0F);
        PartDefinition topCannonBase_1 = addBox(lowerMain, "TopCannonBase_1", 32, 26,
                -5.0F, -6.0F, -3.0F, 10.0F, 5.0F, 6.0F,
                -13.0F, 1.0F, -15.0F, -0.13962634015954636F, 0.2617993877991494F, -0.08726646259971647F);
        addBox(topCannonBase_1, "TopCannonUnder_1", 38, 28, -2.0F, 0.0F, -4.0F, 4.0F, 3.0F, 5.0F, 0.0F, -1.0F, 2.0F);
        PartDefinition legArmorBase = addBox(bodyMain, "LegArmorBase", 32, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 20.0F, 6.0F);
        PartDefinition legArmorA4 = addBox(legArmorBase, "LegArmorA4", 0, 4,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 8.0F, 11.0F, 1.3962634015954636F, -0.6829473363053812F, -0.3141592653589793F);
        addMirroredBox(legArmorA4, "LegArmorB4", 21, 2,
                -4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 2.0F,
                -8.0F, 3.0F, 0.0F, 0.5235987755982988F, 0.7853981633974483F, -0.2792526803190927F);
        PartDefinition legArmorA1 = addBox(legArmorBase, "LegArmorA1", 0, 4,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 6.0F, -6.0F, -1.2217304763960306F, 0.3490658503988659F, 0.3141592653589793F);
        addBox(legArmorA1, "LegArmorB1", 21, 15,
                -4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 2.0F,
                20.0F, -4.5F, 0.0F, -0.13962634015954636F, 0.6108652381980153F, -0.13962634015954636F);
        PartDefinition legArmorA2 = addBox(legArmorBase, "LegArmorA2", 0, 4,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 6.0F, -10.0F, -1.2217304763960306F, 0.0F, -0.3141592653589793F);
        addMirroredBox(legArmorA2, "LegArmorB2", 21, 15,
                -4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 2.0F,
                -18.0F, -4.5F, 0.0F, -0.13962634015954636F, -0.6981317007977318F, 0.13962634015954636F);
        PartDefinition legArmorA3 = addBox(legArmorBase, "LegArmorA3", 0, 4,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 3.0F, 6.0F, 10.0F, -1.2217304763960306F, 0.0F, 0.3141592653589793F);
        addBox(legArmorA3, "LegArmorB3", 21, 15,
                -4.5F, -4.5F, -1.0F, 9.0F, 9.0F, 2.0F,
                12.0F, 0.0F, 0.0F, -0.05235987755982988F, 0.5235987755982988F, -0.2792526803190927F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain",
                0.0F, -10.0F, 0.0F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition glowLowerMain = addEmpty(glowBodyMain, "GlowLowerMain",
                0.0F, 8.0F, 14.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition glowTopCannonBase = addEmpty(glowLowerMain, "GlowTopCannonBase",
                13.0F, 1.0F, -15.0F, -0.13962634015954636F, -0.17453292519943295F, 0.08726646259971647F);
        PartDefinition glowTopCannonBase_1 = addEmpty(glowLowerMain, "GlowTopCannonBase_1",
                -13.0F, 1.0F, -15.0F, -0.13962634015954636F, 0.2617993877991494F, -0.08726646259971647F);

        // Tongue parts (children of GlowLowerMain -> TongueBase1)
        PartDefinition tongueBase1 = addBox(glowLowerMain, "TongueBase1", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F,
                0.0F, 3.5F, -17.0F, -0.6108652381980153F, 0.2617993877991494F, -0.05235987755982988F);
        addBox(tongueBase1, "Tongue01", 0, 29,
                0.0F, -2.0F, -10.0F, 10.0F, 4.0F, 10.0F, -0.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.10471975511965977F);
        addBox(tongueBase1, "Tongue01a", 0, 29,
                -10.0F, -2.0F, -10.0F, 10.0F, 4.0F, 10.0F, 0.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.10471975511965977F);
        PartDefinition tongueBase2 = addBox(tongueBase1, "TongueBase2", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5F, -9.0F, 0.6108652381980153F, 0.0F, 0.0F);
        PartDefinition tongueBase3 = addBox(tongueBase2, "TongueBase3", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2F, -6.5F, 0.6108652381980153F, 0.0F, 0.0F);
        addBox(tongueBase2, "Tongue02a", 0, 31,
                -9.0F, -2.0F, -8.0F, 9.0F, 4.0F, 8.0F, 0.3F, 0.0F, 0.0F, 0.0F, 0.0F, -0.10471975511965977F);
        addBox(tongueBase2, "Tongue02", 4, 30,
                0.0F, -2.0F, -8.0F, 9.0F, 4.0F, 8.0F, -0.3F, 0.0F, 0.0F, 0.0F, 0.0F, 0.10471975511965977F);
        addBox(tongueBase3, "Tongue03", 8, 29,
                0.0F, -2.0F, -8.0F, 8.0F, 3.0F, 8.0F,
                -0.3F, 0.2F, 0.0F, 0.0F, 0.05235987755982988F, 0.13962634015954636F);
        addBox(tongueBase3, "Tongue03a", 6, 29,
                -8.0F, -2.0F, -8.0F, 8.0F, 3.0F, 8.0F,
                0.3F, 0.0F, 0.0F, 0.0F, -0.05235987755982988F, -0.13962634015954636F);

        // TopCannon parts (children of GlowTopCannonBase)
        PartDefinition topCannon01b = addBox(glowTopCannonBase, "TopCannon01b", 37, 30,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, -3.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b, "TopCannon02b", 42, 27, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b = addBox(topCannon01b, "TopCannon03b", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b, "TopCannon04b", 56, 28, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);
        PartDefinition topCannon01b_1 = addBox(glowTopCannonBase, "TopCannon01b_1", 46, 30,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, 0.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b_1, "TopCannon02b_1", 35, 26, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b_1 = addBox(topCannon01b_1, "TopCannon03b_1", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b_1, "TopCannon04b_1", 47, 26, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);
        PartDefinition topCannon01b_2 = addBox(glowTopCannonBase, "TopCannon01b_2", 43, 26,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, 3.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b_2, "TopCannon02b_2", 45, 26, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b_2 = addBox(topCannon01b_2, "TopCannon03b_2", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b_2, "TopCannon04b_2", 56, 26, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);

        // TopCannon parts (children of GlowTopCannonBase_1)
        PartDefinition topCannon01b_3 = addBox(glowTopCannonBase_1, "TopCannon01b_3", 35, 28,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, -3.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b_3, "TopCannon02b_3", 37, 27, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b_3 = addBox(topCannon01b_3, "TopCannon03b_3", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b_3, "TopCannon04b_3", 33, 28, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);
        PartDefinition topCannon01b_4 = addBox(glowTopCannonBase_1, "TopCannon01b_4", 52, 28,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, 0.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b_4, "TopCannon02b_4", 37, 27, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b_4 = addBox(topCannon01b_4, "TopCannon03b_4", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b_4, "TopCannon04b_4", 33, 26, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);
        PartDefinition topCannon01b_5 = addBox(glowTopCannonBase_1, "TopCannon01b_5", 46, 27,
                -1.0F, -1.2F, -4.0F, 2.0F, 3.0F, 4.0F, 3.0F, -3.5F, -2.0F, -0.31869712141416456F, 0.0F, 0.0F);
        addBox(topCannon01b_5, "TopCannon02b_5", 42, 27, -0.5F, 0.0F, 0.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.2F, -7.0F);
        PartDefinition topCannon03b_5 = addBox(topCannon01b_5, "TopCannon03b_5", 60, 52,
                -0.5F, 0.0F, -0.5F, 1.0F, 10.0F, 1.0F, 0.0F, -0.3F, -3.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b_5, "TopCannon04b_5", 40, 27, -1.0F, 0.0F, -1.0F, 2.0F, 2.0F, 2.0F, 0.0F, 2.0F, 0.0F);

        return LayerDefinition.create(meshdefinition, 64, 64);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        float angleX = Mth.cos(ageInTicks * 0.08F);

        this.offsetY = this.getBaseOffsetY();
        if (EntityHelper.checkEntityIsInLiquid(entity)) {
            // [PORT] 1.10.2 -> 1.20.1: restore mount water bobbing translation.
            // Visual check required: water bobbing amplitude should match 1.10.2
            // mount behavior.
            // Unverified visually: compare idle-on-water Y oscillation in client
            // runtime.
            this.offsetY += angleX * 0.015F + 0.025F;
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
        this.renderScaledModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    @Override
    public void showEquip(IShipEmotion ent) {
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
        this.GlowTopCannonBase.yRot = this.TopCannonBase.yRot;
        this.GlowTopCannonBase_1.yRot = this.TopCannonBase_1.yRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
