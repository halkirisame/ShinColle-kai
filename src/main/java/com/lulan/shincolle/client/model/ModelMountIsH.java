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

public class ModelMountIsH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_ish"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Body05;
    private final ModelPart LegFL01;
    private final ModelPart LegFR01;
    private final ModelPart Head;
    private final ModelPart Jaw;
    private final ModelPart TopCannonBase;
    private final ModelPart LegBR01;
    private final ModelPart LegBL01;
    private final ModelPart LegBR02;
    private final ModelPart LegBR03;
    private final ModelPart LegFR02;
    private final ModelPart LegFR03;
    private final ModelPart LegFL02;
    private final ModelPart LegFL03;
    private final ModelPart LegBL02;
    private final ModelPart LegBL03;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowNeck;
    private final ModelPart GlowHead;
    private final ModelPart GlowJaw;
    private final ModelPart GlowTopCannonBase;

    public ModelMountIsH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.7F;
        this.offsetX = 0F;
        this.offsetY = 0.7F;
        this.offsetZ = 0F;
        this.BodyMain = root.getChild("BodyMain");
        this.LegFL01 = this.BodyMain.getChild("LegFL01");
        this.LegFR01 = this.BodyMain.getChild("LegFR01");
        this.Body05 = this.BodyMain.getChild("Body05");
        this.Neck = this.BodyMain.getChild("Neck");
        this.LegFL02 = this.LegFL01.getChild("LegFL02");
        this.LegBL02 = this.LegFR01.getChild("LegBL02");
        this.LegBR01 = this.Body05.getChild("LegBR01");
        this.LegBL01 = this.Body05.getChild("LegBL01");
        this.Jaw = this.Neck.getChild("Jaw");
        this.Head = this.Neck.getChild("Head");
        this.LegFL03 = this.LegFL02.getChild("LegFL03");
        this.LegBL03 = this.LegBL02.getChild("LegBL03");
        this.LegBR02 = this.LegBR01.getChild("LegBR02");
        this.LegFR02 = this.LegBL01.getChild("LegFR02");
        this.TopCannonBase = this.Head.getChild("TopCannonBase");
        this.LegBR03 = this.LegBR02.getChild("LegBR03");
        this.LegFR03 = this.LegFR02.getChild("LegFR03");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowNeck = this.GlowBodyMain.getChild("GlowNeck");
        this.GlowHead = this.GlowNeck.getChild("GlowHead");
        this.GlowJaw = this.GlowNeck.getChild("GlowJaw");
        this.GlowTopCannonBase = this.GlowHead.getChild("GlowTopCannonBase");

        // Glow children: cannons on body

        // Glow children: neck/head parts

        // Glow children: top cannon tree

        // Glow children: jaw parts
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, -8.0F, 5.0F);
        addBox(bodyMain, "Body04", 7, 0,
                -7.5F, -6.0F, 0.0F, 15.0F, 15.0F, 12.0F, 0.0F, 3.0F, -3.0F, -0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition body01 = addBox(bodyMain, "Body01", 12, 0,
                -8.5F, -12.0F, -6.0F, 17.0F, 12.0F, 12.0F, 0.0F, -1.0F, -0.5F, -0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition body02 = addBox(body01, "Body02", 6, 3,
                -8.0F, -12.0F, -6.0F, 16.0F, 12.0F, 12.0F, 0.0F, 2.0F, 7.0F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(body02, "Body03", 18, 0,
                -7.5F, -12.0F, -6.0F, 15.0F, 12.0F, 8.0F, 0.0F, 0.5F, 10.0F, 0.3490658503988659F, 0.0F, 0.0F);
        PartDefinition legFL01 = addBox(bodyMain, "LegFL01", 34, 7,
                0.0F, -4.5F, -9.0F, 3.0F, 9.0F, 12.0F,
                9.0F, 13.0F, -19.0F, 0.8726646259971648F, -0.13962634015954636F, 0.05235987755982988F);
        PartDefinition legFL02 = addBox(legFL01, "LegFL02", 3, 5,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F, 1.6F, -2.0F, -8.5F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(legFL02, "LegFL03", 9, 0,
                -0.5F, -6.0F, 0.0F, 1.0F, 11.0F, 3.0F, 0.0F, 10.2F, 1.0F, -1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition legFR01 = addMirroredBox(bodyMain, "LegFR01", 0, 11,
                -3.0F, -4.5F, -9.0F, 3.0F, 9.0F, 12.0F,
                -9.0F, 13.0F, -19.0F, 0.8726646259971648F, 0.13962634015954636F, -0.05235987755982988F);
        PartDefinition legBL02 = addMirroredBox(legFR01, "LegBL02", 0, 0,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F, -1.6F, -2.0F, -8.5F, -0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(legBL02, "LegBL03", 8, 0,
                -0.5F, -6.0F, 0.0F, 1.0F, 11.0F, 3.0F, 0.0F, 10.2F, 1.0F, -1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition body05 = addBox(bodyMain, "Body05", 0, 0,
                -6.5F, -6.0F, 0.0F, 13.0F, 12.0F, 12.0F, 0.0F, 9.4F, 4.5F, 0.08726646259971647F, 0.0F, 0.0F);
        PartDefinition legBR01 = addBox(body05, "LegBR01", 0, 0,
                0.0F, -4.5F, -9.0F, 3.0F, 9.0F, 12.0F,
                -6.0F, 4.0F, 5.0F, 1.0471975511965976F, 3.001966313430247F, -0.05235987755982988F);
        PartDefinition legBR02 = addBox(legBR01, "LegBR02", 0, 17,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F, 1.6F, -2.0F, -8.5F, -0.2617993877991494F, 0.0F, 0.0F);
        addBox(legBR02, "LegBR03", 0, 0,
                -0.5F, -6.0F, 0.0F, 1.0F, 11.0F, 3.0F, 0.0F, 10.2F, 1.0F, -1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition legBL01 = addMirroredBox(body05, "LegBL01", 5, 0,
                -3.0F, -4.5F, -9.0F, 3.0F, 9.0F, 12.0F,
                6.0F, 4.0F, 5.0F, 1.0471975511965976F, -3.001966313430247F, 0.05235987755982988F);
        PartDefinition legFR02 = addMirroredBox(legBL01, "LegFR02", 0, 0,
                -1.0F, 0.0F, 0.0F, 2.0F, 11.0F, 5.0F, -1.6F, -2.0F, -8.5F, -0.2617993877991494F, 0.0F, 0.0F);
        addMirroredBox(legFR02, "LegFR03", 19, 0,
                -0.5F, -6.0F, 0.0F, 1.0F, 11.0F, 3.0F, 0.0F, 10.2F, 1.0F, -1.0471975511965976F, 0.0F, 0.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 0, 0,
                -7.5F, -7.5F, -14.0F, 15.0F, 15.0F, 14.0F, 0.0F, 0.0F, 0.0F, 0.18203784098300857F, 0.0F, 0.0F);
        addBox(neck, "Jaw", 7, 0,
                -9.5F, 0.0F, -15.0F, 19.0F, 7.0F, 19.0F, 0.0F, 4.0F, -11.0F, 0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition head = addBox(neck, "Head", 0, 3,
                -9.5F, -7.0F, -22.0F, 19.0F, 10.0F, 24.0F, 0.0F, -9.0F, -4.0F, -0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition topCannonBase = addBox(head, "TopCannonBase", 3, 0,
                -7.5F, -8.0F, -8.0F, 15.0F, 8.0F, 8.0F, 0.0F, -6.0F, -5.0F, -0.08726646259971647F, 0.0F, 0.0F);
        addBox(topCannonBase, "TopCannonBase02", 0, 0,
                -5.0F, -6.0F, 0.0F, 10.0F, 6.0F, 6.0F, 0.0F, -0.5F, -0.7F, -0.08726646259971647F, 0.0F, 0.0F);

        // ---- Glow tree (rendered with full bright 0xF000F0 light) ----
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, -8.0F, 5.0F);

        // Cannon01a -> Cannon02a -> Cannon03a (children of GlowBodyMain)
        PartDefinition cannon01a = addBox(glowBodyMain, "Cannon01a", 0, 0,
                0.0F, -2.5F, -2.5F, 7.0F, 5.0F, 5.0F, 7.0F, 2.0F, -10.0F);
        PartDefinition cannon02a = addBox(cannon01a, "Cannon02a", 65, 0,
                0.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F,
                3.0F, -0.5F, 2.0F, 0.20943951023931953F, -0.17453292519943295F, 0.0F);
        addBox(cannon02a, "Cannon03a", 98, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, 4.0F, 0.0F, -7.0F, -1.7453292519943295F, 0.0F, 0.0F);

        // Cannon01b -> Cannon02b -> Cannon03b (children of GlowBodyMain)
        PartDefinition cannon01b = addBox(glowBodyMain, "Cannon01b", 0, 0,
                -7.0F, -2.5F, -2.5F, 7.0F, 5.0F, 5.0F, -7.0F, 2.0F, -10.0F);
        PartDefinition cannon02b = addMirroredBox(cannon01b, "Cannon02b", 65, 0,
                -8.0F, -4.0F, -8.0F, 8.0F, 8.0F, 8.0F,
                -3.0F, -0.5F, 2.0F, 0.20943951023931953F, 0.17453292519943295F, 0.0F);
        addBox(cannon02b, "Cannon03b", 98, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 9.0F, 2.0F, -4.0F, 0.0F, -7.0F, -1.7453292519943295F, 0.0F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck",
                0.0F, 0.0F, 0.0F, 0.18203784098300857F, 0.0F, 0.0F);

        // NeckFront (child of GlowNeck)
        addBox(glowNeck, "NeckFront", 46, 39, -6.5F, 0.0F, 0.0F, 13.0F, 14.0F, 2.0F, 0.0F, -8.5F, -16.0F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -9.0F, -4.0F, -0.20943951023931953F, 0.0F, 0.0F);

        // HeadTooth (child of GlowHead)
        addBox(glowHead, "HeadTooth", 62, 45,
                -9.0F, 0.0F, -6.5F, 18.0F, 4.0F, 15.0F, 0.0F, 2.5F, -15.0F, 0.05235987755982988F, 0.0F, 0.0F);

        // HeadCannon (child of GlowHead)
        addBox(glowHead, "HeadCannon", 107, 0,
                -1.5F, 0.0F, -1.5F, 3.0F, 16.0F, 3.0F, 0.0F, -2.9F, -21.0F, -1.6580627893946132F, 0.0F, 0.0F);
        PartDefinition glowTopCannonBase = addEmpty(glowHead, "GlowTopCannonBase",
                0.0F, -6.0F, -5.0F, -0.08726646259971647F, 0.0F, 0.0F);

        // TopCannon01a -> TopCannon02a, TopCannon03a -> TopCannon04a
        PartDefinition topCannon01a = addBox(glowTopCannonBase, "TopCannon01a", 0, 0,
                -1.5F, -1.5F, -6.0F, 3.0F, 4.0F, 6.0F, 3.2F, -4.0F, -6.7F, -0.3490658503988659F, 0.0F, 0.0F);
        addBox(topCannon01a, "TopCannon02a", 0, 0, -0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 7.0F, 0.0F, 0.8F, -7.0F);
        PartDefinition topCannon03a = addBox(topCannon01a, "TopCannon03a", 120, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F, 0.0F, 0.0F, -5.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03a, "TopCannon04a", 0, 0, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.0F, 4.0F, 0.0F);

        // TopCannon01b -> TopCannon02b, TopCannon03b -> TopCannon04b
        PartDefinition topCannon01b = addBox(glowTopCannonBase, "TopCannon01b", 0, 0,
                -1.5F, -1.5F, -6.0F, 3.0F, 4.0F, 6.0F, -3.2F, -4.0F, -6.7F, -0.3490658503988659F, 0.0F, 0.0F);
        addBox(topCannon01b, "TopCannon02b", 0, 0, -0.5F, 0.0F, 0.0F, 1.0F, 3.0F, 7.0F, 0.0F, 0.8F, -7.0F);
        PartDefinition topCannon03b = addBox(topCannon01b, "TopCannon03b", 120, 0,
                -1.0F, 0.0F, -1.0F, 2.0F, 18.0F, 2.0F, 0.0F, 0.0F, -5.9F, -1.5707963267948966F, 0.0F, 0.0F);
        addBox(topCannon03b, "TopCannon04b", 0, 0, -1.5F, 0.0F, -1.5F, 3.0F, 4.0F, 3.0F, 0.0F, 4.0F, 0.0F);
        PartDefinition glowJaw = addEmpty(glowNeck, "GlowJaw", 0.0F, 4.0F, -11.0F, 0.2617993877991494F, 0.0F, 0.0F);

        // JawTooth (child of GlowJaw)
        addBox(glowJaw, "JawTooth", 63, 46,
                -9.0F, 0.0F, -14.0F, 18.0F, 3.0F, 14.0F,
                0.0F, -1.7F, -0.3F, -0.08726646259971647F, -0.02234021442552742F, 0.0F);

        // Tongue01 -> Tongue02 -> Tongue03 (children of GlowJaw)
        PartDefinition tongue01 = addMirroredBox(glowJaw, "Tongue01", 0, 50,
                -7.0F, 0.0F, -10.0F, 14.0F, 4.0F, 10.0F,
                0.0F, -3.0F, 0.0F, -0.3839724354387525F, 0.3490658503988659F, -0.05235987755982988F);
        PartDefinition tongue02 = addBox(tongue01, "Tongue02", 8, 52,
                -6.0F, -0.7F, -7.0F, 12.0F, 3.0F, 7.0F, 0.0F, 1.0F, -10.0F, 0.5235987755982988F, 0.0F, 0.0F);
        addBox(tongue02, "Tongue03", 0, 51,
                -5.0F, -0.3F, -6.0F, 10.0F, 2.0F, 6.0F, 0.0F, -0.2F, -6.7F, 0.6981317007977318F, 0.0F, 0.0F);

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
        this.GlowTopCannonBase.yRot = this.TopCannonBase.yRot;
    }

    @Override
    public void applyDeadPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }

    @Override
    public void applyNormalPose(float f, float f1, float f2, float f3, float f4, IShipEmotion ent) {
    }
}
