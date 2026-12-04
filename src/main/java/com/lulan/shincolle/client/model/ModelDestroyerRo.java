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

public class ModelDestroyerRo extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "destroyer_ro"), "main");

    private final ModelPart Back;
    private final ModelPart NeckBack;
    private final ModelPart TailBack;
    private final ModelPart LegLeftFront;
    private final ModelPart LegRightFront;
    private final ModelPart Head;
    private final ModelPart NeckBody;
    private final ModelPart HeadD01;
    private final ModelPart FaceL00;
    private final ModelPart FaceL01;
    private final ModelPart FaceL02;
    private final ModelPart FaceR00;
    private final ModelPart FaceR01;
    private final ModelPart FaceR02;
    private final ModelPart k00;
    private final ModelPart tube01;
    private final ModelPart TailEnd;
    private final ModelPart LegLeftEnd;
    private final ModelPart LegRightEnd;
    private final ModelPart GlowBack;
    private final ModelPart GlowNeckBack;
    private final ModelPart GlowHead;

    public ModelDestroyerRo(ModelPart root) {
        super();
        this.Back = root.getChild("Back");
        this.TailBack = this.Back.getChild("TailBack");
        this.LegRightFront = this.Back.getChild("LegRightFront");
        this.LegLeftFront = this.Back.getChild("LegLeftFront");
        this.NeckBack = this.Back.getChild("NeckBack");
        this.TailEnd = this.TailBack.getChild("TailEnd");
        this.LegRightEnd = this.LegRightFront.getChild("LegRightEnd");
        this.LegLeftEnd = this.LegLeftFront.getChild("LegLeftEnd");
        this.Head = this.NeckBack.getChild("Head");
        this.NeckBody = this.NeckBack.getChild("NeckBody");
        this.HeadD01 = this.Head.getChild("HeadD01");
        this.tube01 = this.NeckBody.getChild("tube01");

        this.GlowBack = root.getChild("GlowBack");
        this.GlowNeckBack = this.GlowBack.getChild("GlowNeckBack");
        this.GlowHead = this.GlowNeckBack.getChild("GlowHead");
        this.loadFaceParts(this.GlowHead);
        this.FaceL00 = this.GlowHead.getChild("FaceL00");
        this.FaceL01 = this.GlowHead.getChild("FaceL01");
        this.FaceL02 = this.GlowHead.getChild("FaceL02");
        this.FaceR00 = this.GlowHead.getChild("FaceR00");
        this.FaceR01 = this.GlowHead.getChild("FaceR01");
        this.FaceR02 = this.GlowHead.getChild("FaceR02");

        this.k00 = this.GlowHead.getChild("k00");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition back = addBox(partdefinition, "Back", 2, 32,
                -12.0F, -12.0F, -14.0F, 24.0F, 22.0F, 28.0F, 0.0F, -16.0F, 0.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition tailBack = addBox(back, "TailBack", 12, 38,
                -10.0F, -8.0F, 0.0F, 20.0F, 14.0F, 22.0F, 0.0F, -2.0F, 11.0F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(tailBack, "TailBack02", 30, 40,
                -2.0F, 0.0F, 0.0F, 4.0F, 10.0F, 20.0F,
                -8.0F, 0.0F, 15.0F, -1.0471975511965976F, 0.0F, -0.40142572795869574F);
        addBox(tailBack, "TailBack01", 30, 40,
                -2.0F, 0.0F, 0.0F, 4.0F, 10.0F, 20.0F,
                8.0F, 0.0F, 15.0F, -1.0471975511965976F, 0.0F, 0.40142572795869574F);
        addBox(tailBack, "TailEnd", 14, 36,
                -8.0F, -6.5F, 0.0F, 16.0F, 10.0F, 24.0F, 0.0F, 0.0F, 19.0F, -0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legRightFront = addBox(back, "LegRightFront", 20, 104,
                -4.0F, -4.0F, -4.0F, 8.0F, 16.0F, 8.0F, -7.8F, 12.0F, -3.0F, 0.7853981633974483F, 0.0F, 0.0F);
        addBox(legRightFront, "LegRightEnd", 24, 106,
                -3.0F, -3.0F, -3.0F, 6.0F, 14.0F, 6.0F, 0.0F, 12.0F, 0.0F, 0.5235987755982988F, 0.0F, 0.0F);
        addBox(back, "Body", 4, 96,
                -8.0F, 0.0F, 0.0F, 16.0F, 7.0F, 16.0F, 0.0F, 8.0F, -10.0F, 0.5235987755982988F, 0.0F, 0.0F);
        PartDefinition legLeftFront = addBox(back, "LegLeftFront", 20, 104,
                -4.0F, -4.0F, -4.0F, 8.0F, 16.0F, 8.0F, 7.8F, 12.0F, -3.0F, 0.7853981633974483F, 0.0F, 0.0F);
        addBox(legLeftFront, "LegLeftEnd", 24, 106,
                -3.0F, -3.0F, -3.0F, 6.0F, 14.0F, 6.0F, 0.0F, 12.0F, 0.0F, 0.5235987755982988F, 0.0F, 0.0F);
        PartDefinition neckBack = addBox(back, "NeckBack", 8, 40,
                -13.0F, -11.0F, -20.0F, 26.0F, 26.0F, 22.0F, 0.0F, -3.0F, -12.0F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition head = addBox(neckBack, "Head", 6, 42,
                -15.0F, -12.0F, -16.0F, 30.0F, 27.0F, 18.0F, 0.0F, 0.0F, -17.5F, 0.2617993877991494F, 0.0F, 0.0F);
        addBox(head, "HeadD04", 2, 94,
                -8.0F, 0.0F, 0.0F, 16.0F, 12.0F, 18.0F, 0.0F, 7.0F, -15.0F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition headU01 = addBox(head, "HeadU01", 6, 40,
                -14.0F, -21.0F, -9.0F, 28.0F, 16.0F, 20.0F, 0.0F, 7.0F, -19.0F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(headU01, "HeadU02", 6, 40,
                -14.0F, 0.0F, 0.0F, 28.0F, 15.0F, 20.0F, 0.0F, -20.0F, -23.0F, 0.08726646259971647F, 0.0F, 0.0F);
        addBox(headU01, "UpperTooth", 0, 0,
                -12.0F, 0.0F, 0.0F, 24.0F, 10.0F, 20.0F, 0.0F, -6.0F, -15.0F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition headD01 = addBox(head, "HeadD01", 0, 34,
                -13.0F, 1.5F, -25.0F, 26.0F, 10.0F, 28.0F, 0.0F, 1.0F, -10.3F, 0.6981317007977318F, 0.0F, 0.0F);
        addMirroredBox(headD01, "LowerTooth", 0, 0,
                -12.0F, 0.0F, 0.0F, 24.0F, 10.0F, 20.0F, 0.0F, 9.5F, -5.5F, -3.490658503988659F, 0.0F, 0.0F);
        addBox(neckBack, "HeadD03", 2, 94,
                -8.5F, 0.0F, 0.0F, 17.0F, 12.0F, 11.0F, 0.0F, 10.3F, -23.0F, -0.05235987755982988F, 0.0F, 0.0F);
        PartDefinition neckBody = addBox(neckBack, "NeckBody", 0, 94,
                -9.0F, 0.0F, -9.0F, 18.0F, 14.0F, 18.0F, 0.0F, 7.0F, -9.0F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition tube01 = addBox(neckBody, "tube01", 31, 40,
                -1.5F, 0.0F, 0.0F, 3.0F, 3.0F, 20.0F, 0.0F, 12.0F, 3.0F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(tube01, "tube03", 24, 32,
                -1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 28.0F,
                -1.0F, 1.5F, 18.0F, 1.0471975511965976F, -0.13962634015954636F, 0.0F);
        addBox(tube01, "tube02", 24, 32,
                -1.0F, 0.0F, 0.0F, 2.0F, 2.0F, 28.0F,
                1.0F, 1.5F, 18.0F, 1.0471975511965976F, 0.13962634015954636F, 0.0F);
        addBox(back, "BodyTurbine", 86, 89,
                -4.5F, 0.0F, 0.0F, 9.0F, 9.0F, 12.0F, 0.0F, 7.0F, -2.0F, -0.5235987755982988F, 0.0F, 0.0F);
        PartDefinition glowBack = addEmpty(partdefinition, "GlowBack", 0.0F, -16.0F, 0.0F);
        PartDefinition glowNeckBack = addEmpty(glowBack, "GlowNeckBack", 0.0F, -3.0F, -12.0F);
        PartDefinition glowHead = addEmpty(glowNeckBack, "GlowHead", 0.0F, 0.0F, -17.5F);
        // [PORT] 1.10.2 -> 1.20.1: DestroyerRo uses side-projected dual-eye atlas.
        // 目視検証必須: 左右側面フェイス(通常/困り/泣き)が旧版と同じ位置・UVで表示されること。
        addBox(glowHead, "FaceL00", 96, 96, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 15.1F, -8.0F, -16.0F);
        addBox(glowHead, "FaceL01", 96, 0, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 15.1F, -8.0F, -16.0F);
        addBox(glowHead, "FaceL02", 96, 16, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, 15.1F, -8.0F, -16.0F);
        addBox(glowHead, "FaceR00", 96, 96, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, -15.1F, -8.0F, -16.0F);
        addBox(glowHead, "FaceR01", 96, 0, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, -15.1F, -8.0F, -16.0F);
        addBox(glowHead, "FaceR02", 96, 16, 0.0F, 0.0F, 0.0F, 0.0F, 16.0F, 16.0F, -15.1F, -8.0F, -16.0F);
        PartDefinition k00 = addBox(glowHead, "k00", 54, 94,
                0.0F, 0.0F, 0.0F, 5.0F, 8.0F, 8.0F, 12.0F, -10.0F, 0.0F, 0.0F, 0.17453292519943295F, 0.0F);
        addBox(k00, "k01", 72, 102,
                1.0F, -18.5F, 1.0F, 3.0F, 18.0F, 8.0F, 0.0F, 0.0F, 0.0F, -0.5235987755982988F, 0.0F, 0.0F);
        addBox(k00, "k02", 72, 102,
                0.8F, -25.0F, -0.7F, 3.0F, 18.0F, 8.0F, 0.0F, 0.0F, 0.0F, -1.3962634015954636F, 0.0F, 0.0F);
        addBox(k00, "k03", 72, 102,
                0.6F, -24.5F, -2.5F, 3.0F, 18.0F, 8.0F, 0.0F, 0.0F, 0.0F, -2.0943951023931953F, 0.0F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 128);
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        IShipEmotion ent = (IShipEmotion) entity;
        // [PORT] 1.10.2 -> 1.20.1: legacy model used fixed render transform.
        this.scale = 0.45F;
        this.offsetY = 2.1F;
        this.showEquip(ent);
        this.setFlush(ent.getStateMinor(ID.M.Morale) > ID.Morale.L_Happy);
        // [PORT] 1.10.2 -> 1.20.1: preserve legacy per-model emotion roll behavior.
        this.rollEmotionLegacy(ent);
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
                red, green, blue, alpha, this.Back, this.GlowBack);
    }

    @Override
    public void showEquip(IShipEmotion ent) {

        this.k00.visible = EmotionHelper.checkModelState(0, ent.getStateEmotion(ID.S.State));

    }

    @Override
    public void syncRotationGlowPart() {
        this.GlowBack.xRot = this.Back.xRot;
        this.GlowBack.yRot = this.Back.yRot;
        this.GlowBack.zRot = this.Back.zRot;
        this.GlowNeckBack.xRot = this.NeckBack.xRot;
        this.GlowNeckBack.yRot = this.NeckBack.yRot;
        this.GlowNeckBack.zRot = this.NeckBack.zRot;
        this.GlowHead.xRot = this.Head.xRot;
        this.GlowHead.yRot = this.Head.yRot;
        this.GlowHead.zRot = this.Head.zRot;
    }

    private void rollEmotionLegacy(IShipEmotion ent) {
        switch (ent.getStateEmotion(ID.S.Emotion)) {
            case ID.Emotion.BLINK:
                EmotionHelper.applyEmotionBlink(this, ent);
                break;
            case ID.Emotion.T_T:
            case ID.Emotion.O_O:
            case ID.Emotion.HUNGRY:
                if (ent.getFaceTick() <= 0) {
                    this.setFace(2);
                }
                break;
            case ID.Emotion.BORED:
                if (ent.getFaceTick() <= 0) {
                    this.setFace(1);
                }
                break;
            default:
                if (ent.getFaceTick() <= 0) {
                    this.setFace(0);
                } else {
                    EmotionHelper.applyEmotionBlink(this, ent);
                }

                if (ent.getTickExisted() % 120 == 0) {
                    int emotionRand = ent.getRand().nextInt(10);
                    if (emotionRand > 7) {
                        EmotionHelper.applyEmotionBlink(this, ent);
                    }
                }
                break;
        }
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, Mth.cos(f2 * 0.125F) * 0.05F + 0.025F, 0F);
        }
        // [PORT] 1.10.2 -> 1.20.1: motionStopPos applied +0.45Y in NoFuel state.
        this.translateLegacyPose(0F, 0.45F, 0F);

        this.setFace(1);

        this.HeadD01.xRot = 0.7F;
        this.NeckBack.xRot = 0F;
        this.NeckBack.yRot = 0.1F;
        this.Head.xRot = 0.1F;
        this.Head.yRot = 0.1F;

        this.Back.xRot = 0F;
        this.Back.yRot = 3.1415F;
        this.Back.zRot = 3.1415F;

        this.LegRightFront.xRot = 1.57F;
        this.LegRightFront.yRot = -0.52F;
        this.LegLeftFront.xRot = 1.57F;
        this.LegLeftFront.yRot = 0.52F;
        this.LegRightEnd.xRot = 1F;
        this.LegLeftEnd.xRot = 1F;

        this.TailBack.xRot = 0.1F;
        this.TailBack.yRot = -0.15F;
        this.TailEnd.xRot = 0.1F;
        this.TailEnd.yRot = -0.15F;
        this.tube01.xRot = -0.8F;
        this.tube01.yRot = -0.12F;

    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
        float angleX = Mth.cos(f2 * 0.125F);

        // [PORT] 1.10.2 -> 1.20.1: restore legacy water bobbing translation.
        if (ent.getShipDepth(0) > 0D) {
            this.translateLegacyPose(0F, angleX * 0.05F + 0.025F, 0F);
        }

        this.Back.xRot = -0.2618F;
        this.Back.yRot = 0F;
        this.Back.zRot = 0F;
        this.NeckBack.xRot = 0.0873F;
        this.Head.xRot = 0.3F;
        this.LegRightFront.yRot = 0F;
        this.LegLeftFront.yRot = 0F;

        if (f4 != 0F) {
            this.NeckBack.xRot = f4 * 0.005F;
            this.NeckBack.yRot = f3 * 0.005F;
            this.Head.xRot = f4 * 0.005F;
            this.Head.yRot = f3 * 0.005F;
            this.TailBack.xRot = 0.1F;
            this.TailBack.yRot = f3 * -0.005F;
            this.TailEnd.xRot = 0.1F;
            this.TailEnd.yRot = f3 * -0.005F;
            this.tube01.xRot = f4 * -0.005F - 0.8727F;
            this.tube01.yRot = f3 * -0.005F;
        } else {
            this.Head.xRot = angleX * 0.08F + 0.3F;
            this.HeadD01.xRot = angleX * 0.05F + 0.7F;
            this.NeckBack.xRot = 0.0873F;
            this.NeckBack.yRot = 0F;
            this.Head.yRot = 0F;
            this.TailBack.yRot = 0F;
            this.TailEnd.yRot = 0F;
            this.tube01.xRot = -0.8727F;
            this.tube01.yRot = 0F;
        }

        if (ent.getIsSitting()) {
            this.translateLegacyPose(0F, 0.45F, 0F);
            if (ent.getStateEmotion(ID.S.Emotion) == ID.Emotion.BORED) {
                this.setFace(2);
                this.Back.xRot = 0F;
                this.Back.yRot = 3.1415F;
                this.Back.zRot = 3.1415F;
                this.Head.xRot = angleX * 0.08F + 0.35F;
                this.LegRightFront.xRot = angleX * 0.3F + 0.5F;
                this.LegLeftFront.xRot = -angleX * 0.3F + 0.5F;
                this.LegRightEnd.xRot = angleX * 0.3F + 0.5F;
                this.LegLeftEnd.xRot = -angleX * 0.3F + 0.5F;
                this.TailBack.xRot = -0.3F;
                this.TailBack.yRot = angleX * 0.3F;
                this.TailEnd.xRot = -0.3F;
                this.TailEnd.yRot = angleX * 0.5F;
                this.tube01.xRot = -0.8F;
            } else {
                this.Back.xRot = -0.7F;
                this.Head.xRot = angleX * 0.08F + 0.35F;
                this.LegRightFront.xRot = -0.6981F;
                this.LegLeftFront.xRot = -0.6981F;
                this.LegRightEnd.xRot = 0.1745F;
                this.LegLeftEnd.xRot = 0.1745F;
                this.TailBack.xRot = 0.5F;
                this.TailBack.yRot = angleX * 0.3F;
                this.TailEnd.xRot = 0.6F;
                this.TailEnd.yRot = angleX * 0.5F;
                this.tube01.xRot = -0.6F;
            }
        } else {
            if (ent.getIsSprinting() || f1 > 0.9F) {
                this.LegRightFront.xRot = Mth.cos(f * 0.6662F) * 0.4F * f1 + 1F;
                this.LegLeftFront.xRot = Mth.cos(f * 0.6662F + Mth.PI) * 0.4F * f1 + 1F;
                this.LegRightEnd.xRot = Mth.sin(f * 0.6662F) * f1 + 0.5F;
                this.LegLeftEnd.xRot = Mth.sin(f * 0.6662F + Mth.PI) * f1 + 0.5F;
            } else {
                this.LegRightFront.xRot = angleX * 0.3F + 0.8F;
                this.LegLeftFront.xRot = -angleX * 0.3F + 0.8F;
                this.LegRightEnd.xRot = angleX * 0.3F + 0.5F;
                this.LegLeftEnd.xRot = -angleX * 0.3F + 0.5F;
            }

            this.TailBack.xRot = angleX * 0.1F - 0.1F;
            this.TailEnd.xRot = angleX * 0.25F - 0.1F;
        }

    }

    @Override
    public void setFace(int emo) {
        this.FaceL00.visible = (emo == 0);
        this.FaceR00.visible = (emo == 0);
        this.FaceL01.visible = (emo == 1);
        this.FaceR01.visible = (emo == 1);
        this.FaceL02.visible = (emo == 2);
        this.FaceR02.visible = (emo == 2);
    }
}
