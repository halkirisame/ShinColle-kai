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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class ModelAbyssMissile extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "abyss_missile"), "main");

    private final ModelPart Body;

    public ModelAbyssMissile(ModelPart root) {
        super();
        this.Body = root.getChild("Body");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition body = addBox(partdefinition, "Body", 0, 0,
                -2.0F, -2.0F, -5.5F, 4.0F, 4.0F, 11.0F, 0.0F, 14.0F, -1.5F);
        addBox(body, "Head", 0, 0, 0.0F, 0.0F, 0.0F, 3.0F, 3.0F, 1.0F, -1.5F, -1.5F, -6.5F);
        addBox(body, "Tail", 0, 4, 0.0F, 0.0F, 0.0F, 2.0F, 2.0F, 3.0F, -1.0F, -1.0F, 5.5F);
        addBox(body, "Tail1", 0, 20, 0.0F, 0.0F, 0.0F, 1.0F, 5.0F, 4.0F, -0.5F, -2.5F, 5.5F);
        addBox(body, "Tail2", 0, 15, 0.0F, 0.0F, 0.0F, 5.0F, 1.0F, 4.0F, -2.5F, -0.5F, 5.5F);

        return LayerDefinition.create(meshdefinition, 32, 32);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw,
                          float headPitch) {
        // EntityAbyssMissile stores its yaw and pitch in degrees, as setYRot/setXRot expect.
        // Never guess the unit from the magnitude: a small yaw such as -1.91 is still degrees.
        this.Body.yRot = netHeadYaw * Mth.DEG_TO_RAD;
        this.Body.xRot = headPitch * Mth.DEG_TO_RAD;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.renderScaledModel(poseStack, buffer, packedLight, packedOverlay,
                red, green, blue, alpha, this.Body, null);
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
