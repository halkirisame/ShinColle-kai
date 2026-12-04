package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.Reference;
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

/**
 * ModelMountAfH - PinkaLulan 2015/5/19
 * Ported from Tabula 4.1.1 to 1.20.1 ModelPart system.
 */
public class ModelMountAfH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_afh"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Jaw;
    private final ModelPart EquipCannon01;
    private final ModelPart EquipCannon02;
    private final ModelPart EquipCannon01_1;
    private final ModelPart EquipCannon02_1;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowJaw;

    public ModelMountAfH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.7F;
        this.offsetX = 0F;
        this.offsetY = 1.10F;
        this.offsetZ = -0.47F;
        this.BodyMain = root.getChild("BodyMain");
        ModelPart neck = this.BodyMain.getChild("Neck");
        this.Jaw = neck.getChild("Jaw");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        ModelPart glowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowJaw = glowNeck.getChild("GlowJaw");
        ModelPart glowEquipL01 = this.GlowBodyMain.getChild("GlowEquipBaseL").getChild("GlowEquipL01");
        ModelPart equipCannonPlate = glowEquipL01.getChild("EquipCannonPlate");
        this.EquipCannon01 = equipCannonPlate.getChild("EquipCannon01");
        this.EquipCannon02 = equipCannonPlate.getChild("EquipCannon02");
        ModelPart glowEquipR01 = this.GlowBodyMain.getChild("GlowEquipBaseR").getChild("GlowEquipR01");
        ModelPart equipCannonPlate1 = glowEquipR01.getChild("EquipCannonPlate_1");
        this.EquipCannon01_1 = equipCannonPlate1.getChild("EquipCannon01_1");
        this.EquipCannon02_1 = equipCannonPlate1.getChild("EquipCannon02_1");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();

        // ===== Main body tree =====
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                -9.0F, -7.0F, 10.0F, 18, 12, 9, 0.0F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon01a", 0, 0, 0.0F, 0.0F, 0.0F, 5, 5, 17, 3.3F, 6.0F, -2.0F, 0.0873F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon02a", 0, 0, 0.0F, 0.0F, 0.0F, 5, 5, 17, -2.5F, 6.0F, -2.0F, 0.0873F, 0.0F, 0.0F);
        addBox(bodyMain, "ChestCannon03a", 0, 0, 0.0F, 0.0F, 0.0F, 5, 5, 17, -8.3F, 6.0F, -2.0F, 0.0873F, 0.0F, 0.0F);
        PartDefinition equipBaseL = addBox(bodyMain, "EquipBaseL", 0, 10,
                -6.0F, 0.0F, -10.0F, 11, 6, 21, 14.5F, 2.0F, 5.0F, 0.0F, -0.0873F, 0.0F);
        PartDefinition equipL01 = addBox(equipBaseL, "EquipL01", 0, 0,
                -6.0F, 0.0F, -7.0F, 10, 9, 20, 0.0F, -8.0F, 1.0F, -0.1396F, 0.0F, 0.0F);
        addBox(equipL01, "EquipL02", 0, 0, -6.5F, 0.0F, -9.0F, 11, 4, 23, 0.0F, -3.0F, 0.0F, 0.0524F, 0.0F, 0.0F);
        PartDefinition equipBaseR = addBox(bodyMain, "EquipBaseR", 0, 10,
                -6.0F, 0.0F, -10.0F, 11, 6, 21, -13.5F, 2.0F, 5.0F, 0.0F, 0.0873F, 0.0F);
        PartDefinition equipR01 = addBox(equipBaseR, "EquipR01", 0, 0,
                -5.0F, 0.0F, -7.0F, 10, 9, 20, 0.0F, -8.0F, 1.0F, -0.1396F, 0.0F, 0.0F);
        addBox(equipR01, "EquipR02", 0, 0, -5.5F, 0.0F, -9.0F, 11, 4, 23, 0.0F, -3.0F, 0.0F, 0.0524F, 0.0F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 70, 58,
                -7.5F, -15.0F, -3.0F, 15, 15, 14, -29.0F, 5.0F, 6.0F, 0.0F, 0.2618F, 0.0F);
        addBox(neck, "Head", 0, 94, -9.5F, -7.0F, -22.0F, 19, 10, 24, 0.0F, -15.0F, 7.0F, -0.2094F, 0.0F, 0.0F);
        addMirroredBox(neck, "Jaw", 0, 68, -9.5F, 0.0F, -15.0F, 19, 7, 19, 0.0F, -3.0F, 0.5F, 0.5463F, 0.0F, 0.0F);
        PartDefinition cannonBase = addBox(neck, "CannonBase", 0, 0,
                -4.0F, -14.0F, 0.0F, 10, 14, 4, -1.0F, -16.0F, 7.0F, -0.5236F, 0.0F, 0.0F);
        addBox(cannonBase, "Cannon01", 0, 0, 0.0F, 0.0F, -10.0F, 3, 3, 10, 2.0F, -9.0F, 0.0F);
        addBox(cannonBase, "Cannon02", 0, 0, 0.0F, 0.0F, -10.0F, 3, 3, 10, -3.0F, -9.0F, 0.0F);
        addBox(cannonBase, "Cannon03", 0, 0, 0.0F, 0.0F, -9.0F, 2, 2, 9, -3.5F, -11.3F, 0.0F);
        addBox(cannonBase, "Cannon04", 0, 0, 0.0F, 0.0F, -13.0F, 4, 4, 13, 1.0F, -13.5F, 0.0F, 0.0F, 0.0F, 0.7854F);
        addBox(cannonBase, "Cannon05", 0, 0, 0.0F, 0.0F, -10.0F, 2, 2, 10, 0.0F, -14.6F, 0.5F, -0.0524F, 0.0F, 0.0F);
        addBox(neck, "HeadBack01", 0, 0, 0.0F, 0.0F, 0.0F, 8, 8, 11, -4.0F, -18.0F, 8.0F, -0.1396F, 0.0F, 0.0F);
        addBox(neck, "HeadBack03", 0, 0, 0.0F, 0.0F, 0.0F, 8, 18, 8, -4.0F, -16.1F, 14.5F, 0.0911F, 0.0F, 0.0F);
        addBox(neck, "NeckBack", 0, 0, 0.0F, 0.0F, 0.0F, 5, 5, 5, -2.0F, -6.0F, 11.0F);

        // ===== Glow tree =====
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", -29.0F, 5.0F, 6.0F, 0.0F, 0.2618F, 0.0F);

        // NeckFront (glow geometry in Neck)
        addBox(glowNeck, "NeckFront", 0, 52, -6.5F, 0.0F, 0.0F, 13, 14, 2, 0.0F, -14.0F, -5.0F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -15.0F, 7.0F, -0.2094F, 0.0F, 0.0F);
        addBox(glowHead, "HeadTooth", 62, 98, -9.0F, 0.0F, -6.5F, 18, 4, 15, 0.0F, 2.0F, -15.0F, 0.0524F, 0.0F, 0.0F);
        addMirroredBox(glowHead, "HeadTooth2", 65, 99,
                -8.0F, 0.0F, -14.0F, 16, 3, 14, 0.0F, 3.6F, -6.5F, 0.1745F, 0.0F, 0.0F);
        PartDefinition glowJaw = addEmpty(glowNeck, "GlowJaw", 0.0F, -3.0F, 0.5F);
        addBox(glowJaw, "JawTooth", 63, 99,
                -9.0F, 0.0F, -14.0F, 18, 3, 14, 0.0F, -1.6F, -0.3F, -0.0873F, -0.0223F, 0.0F);
        addMirroredBox(glowJaw, "JawTooth2", 66, 100,
                -8.0F, 0.0F, -13.0F, 16, 3, 13, 0.0F, -2.6F, 0.0F, -0.1396F, 0.0F, 0.0F);

        // GlowCannonBase -> GlowCannon04 -> Cannon06
        PartDefinition glowCannonBase = addEmpty(glowNeck, "GlowCannonBase", -1.0F, -16.0F, 7.0F, -0.5236F, 0.0F, 0.0F);
        PartDefinition glowCannon04 = addEmpty(glowCannonBase, "GlowCannon04", 1.0F, -13.5F, 0.0F, 0.0F, 0.0F, 0.7854F);
        addBox(glowCannon04, "Cannon06", 74, 0, 0.0F, 0.0F, -15.0F, 2, 2, 15, 1.0F, 1.0F, -13.0F);

        // GlowEquipBaseL -> GlowEquipL01 -> EquipCannonPlate -> EquipCannon01/02
        PartDefinition glowEquipBaseL = addEmpty(glowBodyMain, "GlowEquipBaseL",
                14.5F, 2.0F, 5.0F, 0.0F, -0.0873F, 0.0F);
        PartDefinition glowEquipL01 = addEmpty(glowEquipBaseL, "GlowEquipL01", 0.0F, -8.0F, 1.0F, -0.1396F, 0.0F, 0.0F);
        addEmpty(glowEquipL01, "GlowEquipL02", 0.0F, -3.0F, 0.0F, 0.0524F, 0.0F, 0.0F);
        PartDefinition equipCannonPlate = addBox(glowEquipL01, "EquipCannonPlate", 0, 0,
                0.0F, 0.0F, 0.0F, 4, 6, 1, -2.0F, 2.0F, -8.0F);
        addBox(equipCannonPlate, "EquipCannon01", 73, 0,
                0.0F, 0.0F, -7.0F, 1, 1, 7, 1.5F, 1.0F, 0.5F, -0.3187F, -0.0873F, 0.0F);
        addBox(equipCannonPlate, "EquipCannon02", 73, 0,
                0.0F, 0.0F, -7.0F, 1, 1, 7, 1.5F, 4.0F, 0.5F, 0.0F, -0.0873F, 0.0F);

        // GlowEquipBaseR -> GlowEquipR01 -> EquipCannonPlate_1 -> EquipCannon01_1/02_1
        PartDefinition glowEquipBaseR = addEmpty(glowBodyMain, "GlowEquipBaseR",
                -13.5F, 2.0F, 5.0F, 0.0F, 0.0873F, 0.0F);
        PartDefinition glowEquipR01 = addEmpty(glowEquipBaseR, "GlowEquipR01", 0.0F, -8.0F, 1.0F, -0.1396F, 0.0F, 0.0F);
        PartDefinition equipCannonPlate1 = addBox(glowEquipR01, "EquipCannonPlate_1", 0, 0,
                0.0F, 0.0F, 0.0F, 4, 6, 1, -2.0F, 2.0F, -8.0F);
        addBox(equipCannonPlate1, "EquipCannon01_1", 73, 0,
                0.0F, 0.0F, -7.0F, 1, 1, 7, 1.5F, 1.0F, 0.5F, -0.1820F, 0.1367F, 0.0F);
        addBox(equipCannonPlate1, "EquipCannon02_1", 73, 0,
                0.0F, 0.0F, -7.0F, 1, 1, 7, 1.5F, 4.0F, 0.5F, 0.1820F, 0.0911F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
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

        // Jaw animation
        this.Jaw.xRot = angleX * 0.1F + 0.4F;

        // Cannon oscillation
        this.EquipCannon01.xRot = angleX * 0.08F - 0.32F;
        this.EquipCannon02.xRot = -angleX * 0.14F;
        this.EquipCannon01_1.xRot = -angleX * 0.12F - 0.18F;
        this.EquipCannon02_1.xRot = angleX * 0.08F + 0.18F;

        this.GlowJaw.xRot = this.Jaw.xRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.renderScaledModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    // No face system
    @Override
    public void setFace(int emo) {
    }

    @Override
    public void setMouth(int emo) {
    }

    @Override
    public void setFlush(boolean show) {
    }

    @Override
    public void setFaceNormal(IShipEmotion ent) {
    }

    @Override
    public void setFaceBlink0(IShipEmotion ent) {
    }

    @Override
    public void setFaceBlink1(IShipEmotion ent) {
    }

    @Override
    public void setFaceCry(IShipEmotion ent) {
    }

    @Override
    public void setFaceAttack(IShipEmotion ent) {
    }

    @Override
    public void setFaceDamaged(IShipEmotion ent) {
    }

    @Override
    public void setFaceScorn(IShipEmotion ent) {
    }

    @Override
    public void setFaceHungry(IShipEmotion ent) {
    }

    @Override
    public void setFaceAngry(IShipEmotion ent) {
    }

    @Override
    public void setFaceBored(IShipEmotion ent) {
    }

    @Override
    public void setFaceShy(IShipEmotion ent) {
    }

    @Override
    public void setFaceHappy(IShipEmotion ent) {
    }

    @Override
    public void showEquip(IShipEmotion ent) {
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowJaw.xRot = this.Jaw.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
