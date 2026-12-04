package com.lulan.shincolle.client.model;

import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.reference.Reference;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/**
 * ModelAirplane97T - PinkaLulan
 * Ported from Tabula 4.1.1 to 1.20.1 ModelPart system.
 */
public class ModelAirplaneT extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "airplane_t"), "main");

    private final ModelPart BodyMain;
    private final ModelPart GlowBodyMain;

    private boolean shouldRender = true;

    public ModelAirplaneT(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");
        this.GlowBodyMain = root.getChild("GlowBodyMain");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 17,
                -2.0F, -3.0F, -6.0F, 4, 4, 11, 0.0F, 0.0F, 0.0F);

        // Wing02 (child of BodyMain)
        addBox(bodyMain, "Wing02", 0, 0, -13.0F, 0.0F, 0.0F, 13, 1, 5, -2.0F, -0.4F, -2.5F, 0.0F, 0.0F, 0.0698F);

        // Tail01 (child of BodyMain)
        PartDefinition tail01 = addBox(bodyMain, "Tail01", 30, 25, -2.0F, 0.0F, 0.0F, 4, 3, 4, 0.0F, -2.8F, 5.0F);

        // Tail02 (child of Tail01)
        PartDefinition tail02 = addBox(tail01, "Tail02", 46, 24, -1.5F, 0.0F, 0.0F, 3, 2, 6, 0.0F, 0.1F, 4.0F);

        // Tail04 (child of Tail02)
        addBox(tail02, "Tail04", 0, 13, -6.5F, 0.0F, 0.0F, 13, 1, 3, 0.0F, 0.2F, 2.0F);

        // Tail03 (child of Tail02)
        addBox(tail02, "Tail03", 0, 17, -0.5F, 0.0F, 0.0F, 1, 4, 3, 0.0F, -2.2F, 4.5F, -1.0472F, 0.0F, 0.0F);

        // Propeller (child of BodyMain)
        addBox(bodyMain, "Propeller", 0, 6, -3.0F, -3.0F, 0.0F, 6, 6, 0, 0.0F, -1.0F, -6.5F);

        // Prop02 (child of BodyMain)
        addBox(bodyMain, "Prop02", 1, 25, -0.5F, -0.5F, 0.0F, 1, 1, 2, 0.0F, -1.0F, -7.1F);

        // Wing01 (child of BodyMain, mirrored)
        addMirroredBox(bodyMain, "Wing01", 0, 0, 0.0F, 0.0F, 0.0F, 13, 1, 5, 2.0F, -0.4F, -2.5F, 0.0F, 0.0F, -0.0698F);

        // BodyU (child of BodyMain - also rendered as glow)
        addBox(bodyMain, "BodyU", 19, 17, -1.5F, 0.0F, 0.0F, 3, 2, 6, 0.0F, -4.9F, -1.8F, -0.3142F, 0.0F, 0.0F);

        // Tank (child of BodyMain)
        addBox(bodyMain, "Tank", 32, 7, -1.0F, 0.0F, 0.0F, 2, 2, 14, 0.0F, 1.5F, -5.5F, 0.0349F, 0.0F, 0.0F);

        // GlowBodyMain (scaffold for glow)
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 0.0F);

        // Duplicate BodyU geometry in glow tree for glow rendering
        addBox(glowBodyMain, "GlowBodyU", 19, 17, -1.5F, 0.0F, 0.0F, 3, 2, 6, 0.0F, -4.9F, -1.8F, -0.3142F, 0.0F, 0.0F);

        return LayerDefinition.create(meshdefinition, 64, 32);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;

        // Tick check - don't render in first 6 ticks
        this.shouldRender = entity.tickCount > 6;

        // FIX: head rotation bug while riding
        if (netHeadYaw <= -180F) {
            netHeadYaw += 360F;
        } else if (netHeadYaw >= 180F) {
            netHeadYaw -= 360F;
        }

        switch (ent.getScaleLevel()) {
            case 3:
                this.scale = 1.6F;
                this.offsetY = 0.37F;
                break;
            case 2:
                this.scale = 1.2F;
                this.offsetY = 0.68F;
                break;
            case 1:
                this.scale = 0.8F;
                this.offsetY = 1.32F;
                break;
            default:
                this.scale = 0.4F;
                this.offsetY = 3.22F;
                break;
        }

        // Simple yaw/pitch rotation
        this.BodyMain.yRot = netHeadYaw / 57F;
        this.BodyMain.xRot = headPitch / 57F;
        this.GlowBodyMain.yRot = this.BodyMain.yRot;
        this.GlowBodyMain.xRot = this.BodyMain.xRot;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        if (!shouldRender) {
            return;
        }
        this.renderScaledModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain);
    }

    // No face system - override all as no-ops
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
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
