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

public class ModelMountBaH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_bah"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Butt;
    private final ModelPart LegRight01;
    private final ModelPart LegLeft01;
    private final ModelPart LegRight02;
    private final ModelPart GlowBodyMain;

    public ModelMountBaH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.8F;
        this.offsetX = 0F;
        this.offsetY = 0F;
        this.offsetZ = 0F;
        this.BodyMain = root.getChild("BodyMain");
        this.Butt = this.BodyMain.getChild("Butt");
        this.LegRight01 = this.Butt.getChild("LegRight01");
        this.LegLeft01 = this.Butt.getChild("LegLeft01");
        this.LegRight02 = this.LegRight01.getChild("LegRight02");

        this.GlowBodyMain = root.getChild("GlowBodyMain");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 51,
                -15.0F, -11.0F, -5.0F, 30.0F, 20.0F, 18.0F, 0.0F, -10.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon06", 0, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 10.0F, 3.0F, -4.0F, -1.0F, -7.0F, 0.091106186954104F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon01a", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 8.0F, 3.0F, 6.0F, -8.0F, -7.0F, -0.136659280431156F, -0.091106186954104F, 0.0F);
        PartDefinition butt = addBox(bodyMain, "Butt", 0, 96,
                -11.0F, 0.0F, -2.5F, 22.0F, 18.0F, 14.0F, 0.0F, 2.0F, 0.0F, -0.5009094953223726F, 0.0F, 0.0F);
        PartDefinition legRight01 = addBox(butt, "LegRight01", 0, 101,
                -4.5F, 0.0F, -4.5F, 9.0F, 18.0F, 9.0F,
                -5.0F, 16.0F, 7.0F, -1.6755160819145563F, 0.20943951023931953F, 0.0F);
        addBox(legRight01, "LegRight02", 0, 102,
                -4.0F, 0.0F, -2.0F, 8.0F, 18.0F, 8.0F, 0.0F, 18.0F, -2.0F, 1.7453292519943295F, 0.0F, 0.0F);
        PartDefinition legLeft01 = addMirroredBox(butt, "LegLeft01", 0, 101,
                -4.5F, 0.0F, -4.5F, 9.0F, 18.0F, 9.0F,
                5.0F, 16.0F, 7.0F, -1.6755160819145563F, -0.20943951023931953F, 0.0F);
        addMirroredBox(legLeft01, "LefLeft02", 0, 102,
                -4.0F, 0.0F, -2.0F, 8.0F, 18.0F, 8.0F, 0.0F, 18.0F, -2.0F, 1.7453292519943295F, 0.0F, 0.0F);
        PartDefinition armLeft01 = addMirroredBox(bodyMain, "ArmLeft01", 0, 92,
                -1.0F, -7.0F, -7.0F, 14.0F, 22.0F, 14.0F,
                15.0F, 1.0F, 2.0F, -0.8726646259971648F, -0.20943951023931953F, 0.0F);
        addMirroredBox(armLeft01, "ArmLeft02", 0, 89,
                -6.5F, 0.0F, -13.0F, 13.0F, 26.0F, 13.0F, 6.0F, 15.0F, 7.0F, -0.6981317007977318F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon04a", 0, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 7.0F, 3.0F,
                -10.0F, -1.0F, -7.0F, 0.18203784098300857F, 0.091106186954104F, 0.0F);
        PartDefinition equipBaseL = addBox(bodyMain, "EquipBaseL", 0, 0,
                -9.0F, -6.0F, -8.5F, 18.0F, 5.0F, 18.0F,
                20.0F, -3.0F, 2.0F, -0.7740535232594852F, 0.0F, 0.17453292519943295F);
        PartDefinition equipL01 = addBox(equipBaseL, "EquipL01", 0, 0,
                -7.0F, 0.0F, -7.0F, 14.0F, 4.0F, 14.0F, 0.0F, -10.0F, 1.0F);
        addBox(equipL01, "EquipL02", 0, 0,
                -9.0F, -9.0F, -9.0F, 18.0F, 9.0F, 20.0F,
                0.0F, 1.8F, 0.0F, -0.2617993877991494F, -0.13962634015954636F, 0.0F);
        PartDefinition equipL03 = addBox(equipBaseL, "EquipL03", 0, 0,
                0.0F, 0.0F, 0.0F, 5.0F, 13.0F, 10.0F, 6.0F, -6.0F, -2.0F, 0.0F, 0.0F, -0.3141592653589793F);
        addBox(equipL03, "ChestCannonL01a", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 8.0F, 3.0F, 5.5F, 2.0F, 1.0F, -0.136659280431156F, -1.4114477660878142F, 0.0F);
        PartDefinition equipBaseR = addBox(bodyMain, "EquipBaseR", 0, 0,
                -9.0F, -6.0F, -8.5F, 18.0F, 5.0F, 18.0F,
                -20.0F, -3.0F, 2.0F, -0.7740535232594852F, 0.0F, -0.17453292519943295F);
        PartDefinition equipR01 = addBox(equipBaseR, "EquipR01", 0, 0,
                -7.0F, 0.0F, -7.0F, 14.0F, 4.0F, 14.0F, 0.0F, -10.0F, 1.0F);
        addBox(equipR01, "EquipR02", 0, 0,
                -9.0F, -9.0F, -9.0F, 18.0F, 9.0F, 20.0F,
                0.0F, 1.8F, 0.0F, -0.3141592653589793F, 0.13962634015954636F, 0.0F);
        PartDefinition equipR03 = addBox(equipBaseR, "EquipR03", 0, 0,
                0.0F, 0.0F, 0.0F, 5.0F, 13.0F, 10.0F,
                -7.0F, -6.0F, 7.0F, 0.0F, -3.141592653589793F, 0.3141592653589793F);
        addBox(equipR03, "ChestCannonR01a", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 8.0F, 3.0F, 5.5F, 2.0F, 1.0F, -0.136659280431156F, -1.4114477660878142F, 0.0F);
        addBox(bodyMain, "ChestCannon03a", 0, 0,
                0.0F, 0.0F, 0.0F, 12.0F, 9.0F, 4.0F,
                -5.0F, -6.4F, -7.0F, -0.18203784098300857F, -0.02024581932313422F, 0.0F);
        addBox(bodyMain, "ChestCannon02a", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 8.0F, 3.0F, 4.6F, -2.4F, -7.0F, 0.091106186954104F, -0.091106186954104F, 0.0F);
        PartDefinition armRight01 = addBox(bodyMain, "ArmRight01", 0, 92,
                -13.0F, -7.0F, -7.0F, 14.0F, 22.0F, 14.0F,
                -15.0F, 0.0F, 2.0F, -0.8726646259971648F, 0.20943951023931953F, 0.0F);
        addBox(armRight01, "ArmRight02", 0, 89,
                -6.5F, 0.0F, -13.0F, 13.0F, 26.0F, 13.0F, -6.0F, 15.0F, 7.0F, -0.6981317007977318F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon05a", 0, 0,
                0.0F, 0.0F, 0.0F, 9.0F, 7.0F, 3.0F,
                -13.0F, -8.0F, -6.0F, -0.091106186954104F, 0.136659280431156F, 0.022126174344515567F);
        PartDefinition neck = addBox(bodyMain, "Neck", 0, 0,
                -9.0F, -18.0F, -6.0F, 18.0F, 18.0F, 10.0F, 0.0F, -8.0F, 6.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 0, 20,
                -9.5F, -9.0F, -16.0F, 19.0F, 12.0F, 19.0F, 0.0F, -12.0F, -2.6F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(head, "HeadTooth", 68, 91,
                -7.5F, 0.0F, -7.5F, 15.0F, 4.0F, 15.0F, 0.0F, 1.0F, -7.0F, 0.17453292519943295F, 0.0F, 0.0F);
        addBox(head, "HeadBack01", 45, 6,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 12.0F,
                6.0F, -2.0F, 4.0F, 0.6829473363053812F, 0.4363323129985824F, 0.0F);
        addBox(head, "HeadBack02", 45, 6,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 12.0F,
                0.0F, -3.0F, 5.0F, 0.7740535232594852F, 0.08726646259971647F, 0.0F);
        addBox(head, "HeadBack03", 45, 6,
                -3.5F, -3.5F, 0.0F, 7.0F, 7.0F, 12.0F,
                -6.0F, -3.0F, 5.0F, 0.5918411493512771F, -0.5009094953223726F, 0.0F);
        PartDefinition jaw = addBox(head, "Jaw", 77, 25,
                -8.5F, 0.0F, -14.5F, 17.0F, 9.0F, 17.0F, 0.0F, 2.5F, 0.0F, 0.8726646259971648F, 0.0F, 0.0F);
        addBox(jaw, "Tongue", 82, 54, -5.0F, 0.0F, -13.0F, 10.0F, 2.0F, 13.0F, 0.0F, -3.1F, 1.0F);
        addBox(jaw, "JawTooth", 68, 91,
                -7.5F, 0.0F, -13.0F, 15.0F, 3.0F, 15.0F, 0.0F, -1.5F, -0.5F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain",
                0.0F, -10.0F, 0.0F, 1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck",
                0.0F, -8.0F, 6.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition glowEquipBaseL = addEmpty(glowBodyMain, "GlowEquipBaseL",
                20.0F, -3.0F, 2.0F, -0.7740535232594852F, 0.0F, 0.17453292519943295F);
        PartDefinition glowEquipL01 = addEmpty(glowEquipBaseL, "GlowEquipL01", 0.0F, -10.0F, 1.0F);
        PartDefinition glowEquipL02 = addEmpty(glowEquipL01, "GlowEquipL02",
                0.0F, 1.8F, 0.0F, -0.2617993877991494F, -0.13962634015954636F, 0.0F);
        addBox(glowEquipL02, "EquipCannon01", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F,
                4.0F, -7.5F, -8.0F, -0.136659280431156F, -0.08726646259971647F, 0.0F);
        addBox(glowEquipL02, "EquipCannon02", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F, -1.5F, -7.5F, -8.0F, -0.4553564018453205F, 0.0F, 0.0F);
        addBox(glowEquipL02, "EquipCannon03", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F,
                -7.0F, -7.5F, -8.0F, -0.27314402793711257F, 0.08726646259971647F, 0.0F);
        PartDefinition glowEquipL03 = addEmpty(glowEquipBaseL, "GlowEquipL03",
                6.0F, -6.0F, -2.0F, 0.0F, 0.0F, -0.3141592653589793F);
        PartDefinition glowChestCannonL01a = addEmpty(glowEquipL03, "GlowChestCannonL01a",
                5.5F, 2.0F, 1.0F, -0.136659280431156F, -1.4114477660878142F, 0.0F);
        addBox(glowChestCannonL01a, "ChestCannonL01b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F, 2.5F, 2.5F, 1.0F, 0.136659280431156F, 0.091106186954104F, 0.0F);
        PartDefinition glowEquipBaseR = addEmpty(glowBodyMain, "GlowEquipBaseR",
                -20.0F, -3.0F, 2.0F, -0.7740535232594852F, 0.0F, -0.17453292519943295F);
        PartDefinition glowEquipR01 = addEmpty(glowEquipBaseR, "GlowEquipR01", 0.0F, -10.0F, 1.0F);
        PartDefinition glowEquipR02 = addEmpty(glowEquipR01, "GlowEquipR02",
                0.0F, 1.8F, 0.0F, -0.3141592653589793F, 0.13962634015954636F, 0.0F);
        addBox(glowEquipR02, "EquipCannon01_1", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F, 4.0F, -7.5F, -8.0F, 0.0F, -0.08726646259971647F, 0.0F);
        addBox(glowEquipR02, "EquipCannon02_1", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F, -1.5F, -7.5F, -8.0F, -0.18203784098300857F, 0.0F, 0.0F);
        addBox(glowEquipR02, "EquipCannon03_1", 90, 0,
                0.0F, 0.0F, -16.0F, 3.0F, 3.0F, 16.0F,
                -7.0F, -7.5F, -8.0F, -0.27314402793711257F, 0.08726646259971647F, 0.0F);
        PartDefinition glowEquipR03 = addEmpty(glowEquipBaseR, "GlowEquipR03",
                -7.0F, -6.0F, 7.0F, 0.0F, -3.141592653589793F, 0.3141592653589793F);
        PartDefinition glowChestCannonR01a = addEmpty(glowEquipR03, "GlowChestCannonR01a",
                5.5F, 2.0F, 1.0F, -0.136659280431156F, -1.4114477660878142F, 0.0F);
        addBox(glowChestCannonR01a, "ChestCannonR01b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F,
                2.5F, 2.5F, 1.0F, 0.18203784098300857F, -0.18203784098300857F, 0.0F);
        PartDefinition glowChestCannon01a = addEmpty(glowBodyMain, "GlowChestCannon01a",
                6.0F, -8.0F, -7.0F, -0.136659280431156F, -0.091106186954104F, 0.0F);
        addBox(glowChestCannon01a, "ChestCannon01b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F,
                2.5F, 3.5F, 1.0F, -0.4553564018453205F, -0.5462880558742251F, 0.0F);
        PartDefinition glowChestCannon02a = addEmpty(glowBodyMain, "GlowChestCannon02a",
                4.6F, -2.4F, -7.0F, 0.091106186954104F, -0.091106186954104F, 0.0F);
        addBox(glowChestCannon02a, "ChestCannon02b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F, 2.5F, 2.5F, 1.0F, 0.045553093477052F, -0.27314402793711257F, 0.0F);
        PartDefinition glowChestCannon03a = addEmpty(glowBodyMain, "GlowChestCannon03a",
                -5.0F, -6.4F, -7.0F, -0.18203784098300857F, -0.02024581932313422F, 0.0F);
        addBox(glowChestCannon03a, "ChestCannon03b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F, 4.5F, 2.5F, 1.5F, -0.6373942428283291F, 0.0F, 0.0F);
        PartDefinition glowChestCannon04a = addEmpty(glowBodyMain, "GlowChestCannon04a",
                -10.0F, -1.0F, -7.0F, 0.18203784098300857F, 0.091106186954104F, 0.0F);
        addBox(glowChestCannon04a, "ChestCannon04b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F,
                2.5F, 2.5F, 1.0F, -0.27314402793711257F, 0.22759093446006054F, 0.0F);
        PartDefinition glowChestCannon05a = addEmpty(glowBodyMain, "GlowChestCannon05a",
                -13.0F, -8.0F, -6.0F, -0.091106186954104F, 0.136659280431156F, 0.022126174344515567F);
        addBox(glowChestCannon05a, "ChestCannon05b", 84, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 2.0F, 9.0F, 2.5F, 2.5F, 1.0F, -0.7285004297824331F, 0.3389429407372988F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        float angleX = Mth.cos(ageInTicks * 0.08F);

        this.offsetY = this.getBaseOffsetY();
        if (EntityHelper.checkEntityIsInLiquid(entity)) {
            // [PORT] 1.10.2 -> 1.20.1: restore mount water bobbing translation.
            // Visual check required: water bobbing amplitude should match 1.10.2
            // mount behavior.
            // Unverified visually: compare idle-on-water Y oscillation in client
            // runtime.
            this.offsetY += angleX * 0.025F + 0.025F;
        }

        // Pose translation: upstream setRotationAngles ran in both the renderer and render() scopes.
        this.translateLegacyPose(0F, 0.2F, 0F);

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
    }

    @Override
    public void syncRotationGlowPart() {
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
