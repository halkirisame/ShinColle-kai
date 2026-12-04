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

public class ModelMountCaH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_cah"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Jaw01;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBodyMain2;
    private final ModelPart GlowNeck;
    private final ModelPart GlowJaw01;

    public ModelMountCaH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 1.1F;
        this.offsetX = 0F;
        this.offsetY = 0.12F;
        this.offsetZ = -0.1F;
        this.BodyMain = root.getChild("BodyMain");
        this.Neck = this.BodyMain.getChild("Neck");
        this.Jaw01 = this.Neck.getChild("Jaw01");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowBodyMain2 = root.getChild("GlowBodyMain2");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowJaw01 = this.GlowNeck.getChild("GlowJaw01");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                -6.5F, 0.0F, 0.0F, 13.0F, 12.0F, 8.0F, 0.0F, 0.0F, 8.0F);
        addBox(bodyMain, "Back02", 0, 0, -5.0F, 0.0F, 0.0F, 10.0F, 14.0F, 4.0F, 0.0F, -7.0F, 6.0F);
        PartDefinition cannon01a_7 = addBox(bodyMain, "Cannon01a_7", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                -12.5F, 7.5F, 5.0F, -0.17453292519943295F, 0.5235987755982988F, 0.0F);
        PartDefinition cannon01b_7 = addBox(cannon01a_7, "Cannon01b_7", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_7, "Cannon01c_7", 16, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        addBox(bodyMain, "Seat01", 0, 0,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 2.0F, 0.0F, -10.5F, 0.3F, -0.10471975511965977F, 0.0F, 0.0F);
        PartDefinition cannon01a = addBox(bodyMain, "Cannon01a", 19, 0,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                8.0F, 12.0F, 4.0F, 0.20943951023931953F, -0.2617993877991494F, 0.0F);
        PartDefinition cannon01b = addBox(cannon01a, "Cannon01b", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b, "Cannon01c", 4, 8, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        PartDefinition tube02a = addBox(bodyMain, "Tube02a", 0, 0,
                -1.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F,
                -3.0F, 2.0F, 9.0F, -0.7853981633974483F, -0.13962634015954636F, -0.2617993877991494F);
        addBox(tube02a, "Tube02b", 0, 0,
                -1.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 0.0F, 1.3962634015954636F, 0.0F, 0.0F);
        PartDefinition cannon01a_6 = addBox(bodyMain, "Cannon01a_6", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                -9.0F, 8.0F, 4.0F, -0.13962634015954636F, 0.2617993877991494F, 0.0F);
        PartDefinition cannon01b_6 = addBox(cannon01a_6, "Cannon01b_6", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_6, "Cannon01c_6", 28, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        addBox(bodyMain, "CannonR01", 9, 0,
                -3.5F, -5.0F, -8.0F, 7.0F, 5.0F, 8.0F,
                -4.0F, -6.0F, 9.0F, -0.6981317007977318F, 0.10471975511965977F, 0.0F);
        PartDefinition cannon01a_1 = addBox(bodyMain, "Cannon01a_1", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                12.0F, 11.0F, 5.0F, 0.13962634015954636F, -0.41887902047863906F, 0.0F);
        PartDefinition cannon01b_1 = addBox(cannon01a_1, "Cannon01b_1", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_1, "Cannon01c_1", 20, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        PartDefinition cannon01a_5 = addBox(bodyMain, "Cannon01a_5", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                -12.0F, 11.0F, 5.0F, 0.20943951023931953F, 0.3141592653589793F, 0.0F);
        PartDefinition cannon01b_5 = addBox(cannon01a_5, "Cannon01b_5", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_5, "Cannon01c_5", 12, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        addBox(bodyMain, "CannonL01", 9, 0,
                -3.5F, -5.0F, -8.0F, 7.0F, 5.0F, 8.0F,
                4.0F, -6.0F, 9.0F, -0.6981317007977318F, -0.10471975511965977F, 0.0F);
        PartDefinition cannon01a_4 = addBox(bodyMain, "Cannon01a_4", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                -8.0F, 12.0F, 4.0F, 0.20943951023931953F, 0.20943951023931953F, 0.0F);
        PartDefinition cannon01b_4 = addBox(cannon01a_4, "Cannon01b_4", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_4, "Cannon01c_4", 32, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        PartDefinition tube01a_1 = addBox(bodyMain, "Tube01a_1", 0, 0,
                0.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                11.0F, 8.0F, 7.0F, -0.6981317007977318F, 0.0F, -0.3490658503988659F);
        addBox(tube01a_1, "Tube01b_1", 0, 0,
                0.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 1.0F, 1.3962634015954636F, 0.0F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 54, 0, -6.0F, 0.0F, 0.0F, 12.0F, 12.0F, 5.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition head01 = addBox(neck, "Head01", 0, 0,
                -7.0F, -6.0F, -15.0F, 14.0F, 6.0F, 13.0F, 0.0F, 5.8F, 5.0F);
        addBox(head01, "Head02", 0, 0,
                -5.0F, 0.0F, -5.0F, 10.0F, 6.0F, 10.0F, 0.0F, -5.9F, -15.0F, 0.0F, 0.7853981633974483F, 0.0F);
        PartDefinition jaw01 = addMirroredBox(neck, "Jaw01", 0, 0,
                -7.0F, 0.0F, -15.0F, 14.0F, 6.0F, 13.0F, 0.0F, 7.0F, 6.0F, 0.3141592653589793F, 0.0F, 0.0F);
        addBox(jaw01, "Jaw02", 0, 0,
                -5.0F, 0.0F, -5.0F, 10.0F, 6.0F, 10.0F, 0.0F, -0.1F, -15.0F, 0.0F, 0.7853981633974483F, 0.0F);
        PartDefinition cannon01a_3 = addBox(bodyMain, "Cannon01a_3", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                12.5F, 7.5F, 5.0F, -0.05235987755982988F, -0.5235987755982988F, 0.0F);
        PartDefinition cannon01b_3 = addBox(cannon01a_3, "Cannon01b_3", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_3, "Cannon01c_3", 24, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        addBox(bodyMain, "Back01", 0, 0, -6.0F, 0.0F, 0.0F, 12.0F, 9.0F, 5.0F, 0.0F, -9.0F, 1.0F);
        addBox(bodyMain, "Back04", 0, 0, -8.0F, 0.0F, 0.0F, 16.0F, 2.0F, 3.0F, 0.0F, 7.0F, 6.0F);
        PartDefinition cannon01a_2 = addBox(bodyMain, "Cannon01a_2", 20, 8,
                -2.0F, -2.0F, -3.0F, 4.0F, 4.0F, 6.0F,
                9.0F, 8.0F, 4.0F, -0.13962634015954636F, -0.3141592653589793F, 0.0F);
        PartDefinition cannon01b_2 = addBox(cannon01a_2, "Cannon01b_2", 0, 0,
                -1.0F, -1.0F, -4.0F, 2.0F, 2.0F, 3.0F, 0.0F, 0.0F, -1.8F);
        addBox(cannon01b_2, "Cannon01c_2", 8, 12, -0.5F, -0.5F, -7.0F, 1.0F, 1.0F, 7.0F, 0.0F, 0.0F, -4.0F);
        PartDefinition tube01a_2 = addBox(bodyMain, "Tube01a_2", 0, 0,
                0.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                -12.0F, 8.0F, 6.7F, -0.6981317007977318F, 0.0F, 0.3490658503988659F);
        addBox(tube01a_2, "Tube01b_2", 0, 0,
                0.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 1.0F, 1.3962634015954636F, 0.0F, 0.0F);
        addBox(bodyMain, "Back03", 0, 0, -9.0F, 0.0F, 0.0F, 18.0F, 14.0F, 7.0F, 0.0F, -5.0F, 0.0F);
        PartDefinition tube01a = addBox(bodyMain, "Tube01a", 0, 0,
                0.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                2.0F, 1.0F, 9.0F, -0.7853981633974483F, 0.8726646259971648F, 0.2617993877991494F);
        addBox(tube01a, "Tube01b", 0, 0,
                0.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 1.0F, 1.3962634015954636F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 8.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, 0.0F, -5.0F);
        PartDefinition glowJaw01 = addEmpty(glowNeck, "GlowJaw01", 0.0F, 7.0F, 6.0F);
        PartDefinition jawTooth01 = addBox(glowJaw01, "JawTooth01", 24, 24,
                -6.5F, 0.0F, -14.0F, 13.0F, 4.0F, 12.0F, 0.0F, -0.8F, -0.8F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(jawTooth01, "JawTooth02", 0, 23,
                -4.5F, 0.0F, -4.5F, 9.0F, 4.0F, 9.0F,
                0.0F, 0.0F, -13.9F, -0.07504915783575616F, 0.7853981633974483F, -0.05235987755982988F);
        PartDefinition glowHead01 = addEmpty(glowNeck, "GlowHead01", 0.0F, 5.8F, 5.0F);
        PartDefinition headTooth01 = addBox(glowHead01, "HeadTooth01", 24, 24,
                -6.5F, 0.0F, -6.5F, 13.0F, 4.0F, 12.0F,
                0.0F, 1.9F, -7.5F, -0.13962634015954636F, 0.0F, 3.141592653589793F);
        addBox(headTooth01, "HeadTooth02", 0, 23,
                -4.5F, 0.0F, -4.5F, 9.0F, 4.0F, 9.0F,
                0.0F, 0.0F, -6.4F, -0.07504915783575616F, 0.7853981633974483F, -0.05235987755982988F);
        PartDefinition glowCannonL01 = addEmpty(glowBodyMain, "GlowCannonL01", 4.0F, -6.0F, 9.0F);
        addBox(glowCannonL01, "CannonL02", 0, 9,
                -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, -3.2F, -7.5F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition glowCannonR01 = addEmpty(glowBodyMain, "GlowCannonR01", -4.0F, -6.0F, 9.0F);
        addBox(glowCannonR01, "CannonR02", 0, 9,
                -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, -3.2F, -7.5F, -0.13962634015954636F, 0.0F, 0.0F);
        PartDefinition glowBodyMain2 = addEmpty(partdefinition, "GlowBodyMain2", 0.0F, 0.0F, 8.0F);
        addBox(glowBodyMain2, "WingL02", 0, 41,
                0.0F, -3.0F, -14.0F, 4.0F, 6.0F, 17.0F, 6.0F, -2.0F, 6.0F, 0.0F, -0.10471975511965977F, 0.0F);
        addMirroredBox(glowBodyMain2, "WingR02", 0, 41,
                -4.0F, -3.0F, -14.0F, 4.0F, 6.0F, 17.0F, -6.0F, -2.0F, 6.0F, 0.0F, 0.10471975511965977F, 0.0F);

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
                red, green, blue, alpha, this.BodyMain, this.GlowBodyMain, this.GlowBodyMain2);
    }

    @Override
    public void showEquip(IShipEmotion ent) {
    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowJaw01.xRot = this.Jaw01.xRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
