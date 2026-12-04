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

public class ModelMountSuH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_suh"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Jaw;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowJaw;

    public ModelMountSuH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.6F;
        this.offsetX = 0F;
        this.offsetY = 1F;
        this.offsetZ = 0F;
        this.BodyMain = root.getChild("BodyMain");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Jaw = this.Neck.getChild("Jaw");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowJaw = this.GlowNeck.getChild("GlowJaw");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 10.0F, 8.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 0, 0,
                -7.0F, -7.5F, -14.0F, 14.0F, 15.0F, 14.0F, 0.0F, 0.0F, 0.0F);
        addBox(neck, "Head04", 0, 3, -9.5F, 0.0F, 0.0F, 19.0F, 8.0F, 12.0F, 0.0F, -23.9F, -29.9F);
        addBox(neck, "Head06", 0, 3, -7.5F, 0.0F, 0.0F, 15.0F, 6.0F, 11.0F, 0.0F, -12.1F, -40.8F);
        addBox(neck, "Head02", 0, 3, -9.5F, 0.0F, 0.0F, 19.0F, 10.0F, 12.0F, 0.0F, -16.0F, -29.9F);
        PartDefinition head07a = addBox(neck, "Head07a", 0, 4,
                -6.0F, 0.0F, -6.0F, 12.0F, 12.0F, 12.0F, 0.0F, -23.8F, -41.7F, 0.0F, 0.7853981633974483F, 0.0F);
        addBox(head07a, "Head07b", 0, 4, -5.0F, 0.0F, -5.0F, 10.0F, 12.0F, 10.0F, -0.7F, 5.5F, 0.7F);
        PartDefinition head03 = addBox(neck, "Head03", 0, 3,
                -9.5F, 0.0F, 0.0F, 19.0F, 8.0F, 12.0F, 0.0F, -23.9F, -18.0F);
        addBox(head03, "Bridge01", 0, 44,
                -3.5F, 0.0F, 0.0F, 7.0F, 12.0F, 8.0F, 0.0F, 0.1F, 0.0F, 1.5707963267948966F, 0.0F, 0.0F);
        addBox(neck, "Head05", 0, 3, -8.5F, 0.0F, 0.0F, 17.0F, 12.0F, 12.0F, 0.0F, -24.0F, -41.8F);
        PartDefinition jaw = addBox(neck, "Jaw", 0, 0,
                -7.5F, 0.0F, -16.0F, 15.0F, 7.0F, 16.0F, 0.0F, 2.0F, -11.6F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(jaw, "Jaw02", 0, 0,
                -5.5F, 0.0F, -5.5F, 11.0F, 5.0F, 11.0F,
                0.0F, 0.8F, -14.8F, -0.33161255787892263F, 0.7853981633974483F, -0.2408554367752175F);
        PartDefinition body01 = addBox(neck, "Body01", 0, 0,
                -8.5F, -12.0F, 0.0F, 17.0F, 12.0F, 12.0F, 0.0F, -3.0F, -8.3F);
        PartDefinition body01a = addBox(body01, "Body01a", 0, 0,
                -7.0F, 0.0F, 0.0F, 14.0F, 9.0F, 11.0F, 0.0F, -20.7F, 0.0F);
        addBox(body01a, "Bridge02", 0, 0,
                -3.0F, 0.0F, 0.0F, 6.0F, 10.0F, 7.0F, 0.0F, 0.1F, 0.0F, 1.5707963267948966F, 0.0F, 0.0F);
        PartDefinition body02 = addBox(body01, "Body02", 0, 3,
                -7.0F, -15.0F, 0.0F, 14.0F, 15.0F, 12.0F, 0.0F, 5.0F, 6.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition body03 = addBox(body02, "Body03", 0, 0,
                -8.0F, -10.0F, 0.0F, 16.0F, 10.0F, 12.0F, 0.0F, -3.0F, 8.0F, -0.17453292519943295F, 0.0F, 0.0F);
        addBox(body03, "Body03b", 0, 0, -5.5F, 0.0F, 0.0F, 11.0F, 10.0F, 12.0F, 0.0F, -19.9F, -2.0F);
        addBox(body03, "Body03a", 0, 0,
                -6.0F, -6.0F, 0.0F, 12.0F, 6.0F, 11.0F, 0.0F, 4.0F, 4.5F, 0.4363323129985824F, 0.0F, 0.0F);
        PartDefinition body04 = addBox(body03, "Body04", 0, 0,
                -4.5F, -8.0F, 0.0F, 9.0F, 8.0F, 10.0F, 0.0F, -1.0F, 11.0F, 0.4363323129985824F, 0.0F, 0.0F);
        addBox(body04, "Body04a", 0, 0, -2.5F, -6.0F, 0.0F, 5.0F, 6.0F, 5.0F, 0.0F, -1.0F, 9.5F);
        addBox(body04, "Body04b", 0, 0,
                -3.5F, 0.0F, 0.0F, 7.0F, 9.0F, 12.0F, 0.0F, -15.6F, 6.0F, -0.4363323129985824F, 0.0F, 0.0F);
        addBox(body02, "Body02b", 0, 3, -4.5F, 0.0F, 0.0F, 9.0F, 7.0F, 12.0F, 0.0F, -21.8F, -2.0F);
        addBox(body02, "Body02a", 0, 0,
                -6.5F, 0.0F, 0.0F, 13.0F, 7.0F, 12.0F, 0.0F, -2.1F, 0.0F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(neck, "Head01", 0, 3, -9.5F, -7.0F, -11.0F, 19.0F, 10.0F, 12.0F, 0.0F, -9.0F, -7.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 10.0F, 8.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, 0.0F, 0.0F);
        PartDefinition glowJaw = addEmpty(glowNeck, "GlowJaw", 0.0F, 2.0F, -11.6F);
        PartDefinition glowHead01 = addEmpty(glowNeck, "GlowHead01", 0.0F, -9.0F, -7.0F);
        addMirroredBox(glowJaw, "JawTooth", 57, 46,
                -6.5F, 0.0F, -14.0F, 13.0F, 3.0F, 14.0F,
                0.0F, -1.7F, -2.0F, -0.08726646259971647F, -0.02234021442552742F, 0.0F);
        addBox(glowNeck, "NeckFront", 30, 48, -5.5F, 0.0F, 0.0F, 11.0F, 14.0F, 2.0F, 0.0F, -8.5F, -15.0F);
        addBox(glowHead01, "HeadTooth", 56, 45,
                -6.5F, 0.0F, -6.5F, 13.0F, 4.0F, 15.0F, 0.0F, 2.5F, -15.0F, 0.05235987755982988F, 0.0F, 0.0F);
        addBox(glowHead01, "Eye01a", 77, 0, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 9.6F, -9.0F, -15.0F);
        addBox(glowHead01, "Eye01b", 77, 0, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, -9.6F, -9.0F, -15.0F);
        addBox(glowHead01, "Eye02a", 77, 8, 0.0F, 0.0F, 0.1F, 0.0F, 8.0F, 8.0F, 9.6F, -9.0F, -15.0F);
        addBox(glowHead01, "Eye02b", 77, 8, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, -9.6F, -9.0F, -15.0F);
        addBox(glowHead01, "Eye03a", 77, 16, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, 9.6F, -9.0F, -15.0F);
        addBox(glowHead01, "Eye03b", 77, 16, 0.0F, 0.0F, 0.0F, 0.0F, 8.0F, 8.0F, -9.6F, -9.0F, -15.0F);

        return LayerDefinition.create(meshdefinition, 128, 64);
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
            this.offsetY += angleX * 0.025F + 0.025F;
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
        this.GlowJaw.xRot = this.Jaw.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {

    }
}
