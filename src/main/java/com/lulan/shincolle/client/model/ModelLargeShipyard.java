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
import net.minecraft.world.entity.Entity;

public class ModelLargeShipyard extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "large_shipyard"), "main");

    private final ModelPart BodyMain;

    public ModelLargeShipyard(ModelPart root) {
        super();
        this.BodyMain = root.getChild("BodyMain");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 18.0F, 0.0F);
        addBox(bodyMain, "Base00", 0, 0, -24.0F, 0.0F, -24.0F, 16.0F, 6.0F, 16.0F, 0.0F, 0.0F, 0.0F);
        addBox(bodyMain, "Body06", 0, 0, 0.0F, 0.0F, 0.0F, 20.0F, 6.0F, 10.0F, -10.0F, -6.0F, -23.0F);
        PartDefinition body07 = addBox(bodyMain, "Body07", 0, 0,
                0.0F, 0.0F, 0.0F, 12.0F, 7.0F, 14.0F, 10.0F, -7.0F, -20.0F);
        PartDefinition pillar01a_1 = addBox(body07, "Pillar01a_1", 0, 0,
                -4.0F, -10.0F, -4.0F, 9.0F, 10.0F, 9.0F,
                5.0F, 2.0F, 6.0F, -0.17453292519943295F, 0.0F, -0.17453292519943295F);
        addBox(pillar01a_1, "Pillar01b_1", 0, 0,
                -3.0F, -8.0F, -3.0F, 6.0F, 8.0F, 6.0F,
                0.0F, -9.0F, 0.5F, -0.17453292519943295F, 0.0F, -0.17453292519943295F);
        addBox(bodyMain, "Base06", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 7.0F, 16.0F, -24.0F, -1.0F, 8.0F);
        PartDefinition body03 = addBox(bodyMain, "Body03", 0, 0,
                0.0F, 0.0F, 0.0F, 15.0F, 7.0F, 13.0F, -20.6F, -7.0F, 8.0F);
        PartDefinition pillar02a = addBox(body03, "Pillar02a", 0, 0,
                -5.5F, -10.0F, -4.5F, 11.0F, 10.0F, 9.0F,
                8.0F, 2.0F, 6.0F, 0.17453292519943295F, 0.0F, 0.17453292519943295F);
        addBox(pillar02a, "Pillar02b", 0, 0,
                -5.5F, -6.0F, -4.0F, 8.0F, 8.0F, 7.0F,
                2.0F, -10.6F, 0.5F, 0.17453292519943295F, 0.0F, 0.17453292519943295F);
        addBox(bodyMain, "Body08", 0, 0, 0.0F, 0.0F, 0.0F, 8.0F, 5.0F, 18.0F, 15.0F, -5.0F, -10.0F);
        addBox(bodyMain, "Body02", 0, 0, 0.0F, -3.4F, 0.0F, 18.0F, 5.0F, 11.0F, -7.0F, -1.5F, 11.0F);
        addBox(bodyMain, "Base02", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 7.0F, 16.0F, 8.0F, -1.0F, -24.0F);
        addBox(bodyMain, "Base01", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 8.0F, 16.0F, -8.0F, -2.0F, -24.0F);
        addBox(bodyMain, "Base05", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 8.0F, 16.0F, -8.0F, -2.0F, 8.0F);
        PartDefinition body05 = addBox(bodyMain, "Body05", 0, 0,
                0.0F, 0.0F, 0.0F, 12.0F, 5.0F, 15.0F, -20.0F, -5.0F, -22.0F);
        PartDefinition pillar03a = addBox(body05, "Pillar03a", 0, 0,
                -4.5F, -8.0F, -5.0F, 9.0F, 9.0F, 10.0F,
                6.0F, 1.0F, 7.0F, -0.17453292519943295F, 0.0F, 0.17453292519943295F);
        addBox(pillar03a, "Pillar03b", 0, 0,
                -3.0F, -6.0F, -3.0F, 6.0F, 8.0F, 6.0F,
                0.0F, -8.5F, 0.0F, -0.17453292519943295F, 0.0F, 0.17453292519943295F);
        addBox(bodyMain, "Base03", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 6.0F, 16.0F, 8.0F, 0.0F, -8.0F);
        addBox(bodyMain, "Base04", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 9.0F, 16.0F, 8.0F, -3.0F, 8.0F);
        addBox(bodyMain, "Body04", 0, 0, 0.0F, 0.0F, 0.0F, 12.0F, 4.0F, 20.0F, -22.0F, -4.0F, -10.0F);
        PartDefinition body01 = addBox(bodyMain, "Body01", 0, 0,
                0.0F, 0.0F, 0.0F, 14.0F, 6.0F, 14.0F, 7.0F, -6.0F, 6.0F);
        PartDefinition pillar01a = addBox(body01, "Pillar01a", 0, 0,
                -5.0F, -10.0F, -5.0F, 10.0F, 10.0F, 10.0F,
                7.0F, 2.0F, 7.0F, 0.17453292519943295F, 0.0F, -0.17453292519943295F);
        addBox(pillar01a, "Pillar01b", 0, 0,
                -3.0F, -13.3F, -3.0F, 7.0F, 8.0F, 7.0F,
                0.0F, -3.0F, 0.0F, 0.17453292519943295F, 0.0F, -0.17453292519943295F);
        addBox(bodyMain, "Base07", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 8.0F, 16.0F, -24.0F, -2.0F, -8.0F);
        addBox(bodyMain, "Base08", 0, 0, 0.0F, 0.0F, 0.0F, 16.0F, 5.0F, 16.0F, -8.0F, 1.0F, -8.0F);

        return LayerDefinition.create(meshdefinition, 64, 32);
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
        this.renderCompiled(this.BodyMain, poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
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
