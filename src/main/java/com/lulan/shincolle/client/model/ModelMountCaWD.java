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

import java.util.NoSuchElementException;

public class ModelMountCaWD extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_cawd"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Neck;
    private final ModelPart Jaw01;
    private final ModelPart WingL01b;
    private final ModelPart WingL01c;
    private final ModelPart WingL01Fire;
    private final ModelPart WingR01b;
    private final ModelPart WingR01c;
    private final ModelPart WingR01Fire;
    private final ModelPart CannonL02;
    private final ModelPart CannonR02;
    private final ModelPart CannonM03;
    private final ModelPart CannonM05;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBodyMain2;
    private final ModelPart GlowNeck;
    private final ModelPart GlowJaw01;
    private final ModelPart GlowWingL01a;
    private final ModelPart GlowWingL01a2;
    private final ModelPart GlowWingL01b;
    private final ModelPart GlowWingR01a;
    private final ModelPart GlowWingR01a2;
    private final ModelPart GlowWingR01b;
    private final ModelPart GlowCannonL01;
    private final ModelPart GlowCannonR01;
    private final ModelPart GlowCannonM01;
    private final ModelPart GlowCannonM02;
    private final ModelPart GlowCannonM04;

    public ModelMountCaWD(ModelPart root) {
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
        this.GlowWingL01a = this.GlowBodyMain.getChild("GlowWingL01a");
        this.GlowWingR01a = this.GlowBodyMain.getChild("GlowWingR01a");
        this.GlowCannonL01 = this.GlowBodyMain.getChild("GlowCannonL01");
        this.GlowCannonR01 = this.GlowBodyMain.getChild("GlowCannonR01");
        this.GlowCannonM01 = this.GlowBodyMain.getChild("GlowCannonM01");
        this.GlowWingL01a2 = this.GlowBodyMain2.getChild("GlowWingL01a2");
        this.GlowWingR01a2 = this.GlowBodyMain2.getChild("GlowWingR01a2");

        // [PORT] 1.10.2 -> 1.20.1: missing migrated wing subparts should degrade
        // gracefully instead of crashing model construction.
        this.WingL01b = getChildOrFallback(this.GlowWingL01a2, "WingL01b");
        this.WingL01c = getChildOrFallback(this.WingL01b, "WingL01c");

        this.GlowJaw01 = this.GlowNeck.getChild("GlowJaw01");
        this.GlowWingL01b = this.GlowWingL01a.getChild("GlowWingL01b");
        this.GlowWingR01b = this.GlowWingR01a.getChild("GlowWingR01b");
        this.GlowCannonM02 = this.GlowCannonM01.getChild("GlowCannonM02");
        this.GlowCannonM04 = this.GlowCannonM01.getChild("GlowCannonM04");

        this.WingL01Fire = this.GlowWingL01b.getChild("WingL01Fire");
        this.WingR01Fire = this.GlowWingR01b.getChild("WingR01Fire");
        this.CannonL02 = this.GlowCannonL01.getChild("CannonL02");
        this.CannonR02 = this.GlowCannonR01.getChild("CannonR02");
        this.CannonM03 = this.GlowCannonM02.getChild("CannonM03");
        this.CannonM05 = this.GlowCannonM04.getChild("CannonM05");
        this.WingR01b = getChildOrFallback(this.GlowWingR01a2, "WingR01b");
        this.WingR01c = getChildOrFallback(this.WingR01b, "WingR01c");
    }

    private static ModelPart getChildOrFallback(ModelPart parent, String childName) {
        try {
            return parent.getChild(childName);
        } catch (NoSuchElementException ignored) {
            return parent;
        }
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                -6.5F, 0.0F, 0.0F, 13.0F, 12.0F, 8.0F, 0.0F, 0.0F, 8.0F);
        PartDefinition neck = addBox(bodyMain, "Neck", 54, 0, -6.0F, 0.0F, 0.0F, 12.0F, 12.0F, 5.0F, 0.0F, 0.0F, -5.0F);
        PartDefinition head01 = addBox(neck, "Head01", 0, 0,
                -7.0F, -6.0F, -15.0F, 14.0F, 6.0F, 13.0F, 0.0F, 5.8F, 5.0F);
        addBox(head01, "Head02", 0, 0,
                -5.0F, 0.0F, -5.0F, 10.0F, 6.0F, 10.0F, 0.0F, -5.9F, -15.0F, 0.0F, 0.7853981633974483F, 0.0F);
        PartDefinition jaw01 = addMirroredBox(neck, "Jaw01", 0, 0,
                -7.0F, 0.0F, -15.0F, 14.0F, 6.0F, 13.0F, 0.0F, 7.0F, 6.0F, 0.3141592653589793F, 0.0F, 0.0F);
        addBox(jaw01, "Jaw02", 0, 0,
                -5.0F, 0.0F, -5.0F, 10.0F, 6.0F, 10.0F, 0.0F, -0.1F, -15.0F, 0.0F, 0.7853981633974483F, 0.0F);
        PartDefinition tube01a = addBox(bodyMain, "Tube01a", 0, 0,
                0.0F, -7.0F, 0.0F, 1.0F, 7.0F, 1.0F,
                4.0F, 1.0F, 9.0F, -0.7853981633974483F, 0.8726646259971648F, 0.2617993877991494F);
        addBox(tube01a, "Tube01b", 0, 0,
                0.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 1.0F, 1.3962634015954636F, 0.0F, 0.0F);
        PartDefinition seat01 = addBox(bodyMain, "Seat01", 0, 0,
                -7.5F, 0.0F, 0.0F, 15.0F, 11.0F, 2.0F, 0.0F, -10.5F, 0.3F, -0.10471975511965977F, 0.0F, 0.0F);
        addBox(seat01, "Seat03", 0, 0,
                -2.0F, 0.0F, -9.0F, 2.0F, 10.0F, 9.0F,
                -6.2F, 1.0F, 0.5F, 0.10471975511965977F, 0.10471975511965977F, -0.10471975511965977F);
        addBox(seat01, "Seat02", 0, 0,
                0.0F, 0.0F, -9.0F, 2.0F, 10.0F, 9.0F,
                6.2F, 1.0F, 0.5F, 0.10471975511965977F, -0.10471975511965977F, 0.10471975511965977F);
        addBox(bodyMain, "WingR01a", 0, 0,
                -7.0F, 0.0F, 0.0F, 7.0F, 2.0F, 2.0F,
                -6.0F, 13.5F, -4.0F, 0.0F, 0.3490658503988659F, -0.5235987755982988F);
        addBox(bodyMain, "Back01", 0, 0, -6.0F, 0.0F, 0.0F, 12.0F, 9.0F, 5.0F, 0.0F, -9.0F, 1.0F);
        addBox(bodyMain, "Back03", 0, 0, -9.0F, 0.0F, 0.0F, 18.0F, 14.0F, 7.0F, 0.0F, -5.0F, 0.0F);
        PartDefinition cannonM01 = addBox(bodyMain, "CannonM01", 0, 0,
                -3.0F, -3.0F, -4.0F, 6.0F, 3.0F, 6.0F, 0.0F, -8.5F, 7.0F, -0.8726646259971648F, 0.0F, 0.0F);
        addBox(cannonM01, "CannonM02", 0, 0, -0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F, 1.3F, -1.7F, -3.5F);
        addBox(cannonM01, "CannonM04", 0, 0, -0.5F, -1.0F, -2.0F, 1.0F, 2.0F, 2.0F, -1.3F, -1.7F, -3.5F);
        addBox(bodyMain, "CannonR01", 9, 0,
                -3.5F, -5.0F, -8.0F, 7.0F, 5.0F, 8.0F,
                -8.0F, -6.0F, 9.0F, -0.5235987755982988F, 0.5235987755982988F, 0.0F);
        PartDefinition wingL01a = addBox(bodyMain, "WingL01a", 0, 0,
                0.0F, 0.0F, 0.0F, 7.0F, 2.0F, 2.0F,
                6.0F, 13.5F, -4.0F, 0.0F, -0.3490658503988659F, 0.5235987755982988F);
        PartDefinition wingL01b = addBox(wingL01a, "WingL01b", 25, 39,
                0.0F, 0.0F, 0.0F, 3.0F, 5.0F, 8.0F,
                6.5F, -1.5F, -4.0F, -0.08726646259971647F, -0.08726646259971647F, 0.0F);
        addBox(wingL01b, "WingL01c", 0, 53,
                -3.0F, 0.0F, -6.0F, 3.0F, 5.0F, 6.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.5235987755982988F, 0.0F);
        addBox(bodyMain, "Back02", 0, 0, -5.0F, 0.0F, 0.0F, 10.0F, 14.0F, 4.0F, 0.0F, -7.0F, 6.0F);
        addBox(bodyMain, "Back04", 0, 0, -8.0F, 0.0F, 0.0F, 16.0F, 2.0F, 3.0F, 0.0F, 7.0F, 6.0F);
        addBox(bodyMain, "CannonL01", 9, 0,
                -3.5F, -5.0F, -8.0F, 7.0F, 5.0F, 8.0F,
                8.0F, -6.0F, 9.0F, -0.5235987755982988F, -0.5235987755982988F, 0.0F);
        PartDefinition tube02a = addBox(bodyMain, "Tube02a", 0, 0,
                -1.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F,
                -5.0F, 2.0F, 9.0F, -0.7853981633974483F, -0.13962634015954636F, -0.2617993877991494F);
        addBox(tube02a, "Tube02b", 0, 0,
                -1.0F, -7.0F, -1.0F, 1.0F, 7.0F, 1.0F, 0.0F, -7.0F, 0.0F, 1.3962634015954636F, 0.0F, 0.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 8.0F);
        PartDefinition glowNeck = addEmpty(glowBodyMain, "GlowNeck", 0.0F, 0.0F, -5.0F);
        PartDefinition glowJaw01 = addEmpty(glowNeck, "GlowJaw01", 0.0F, 7.0F, 6.0F, 0.3141592653589793F, 0.0F, 0.0F);
        PartDefinition jawTooth01 = addBox(glowJaw01, "JawTooth01", 78, 48,
                -6.5F, 0.0F, -14.0F, 13.0F, 4.0F, 12.0F, 0.0F, -0.8F, -0.8F, -0.13962634015954636F, 0.0F, 0.0F);
        addBox(jawTooth01, "JawTooth02", 54, 46,
                -4.5F, 0.0F, -4.5F, 9.0F, 4.0F, 9.0F,
                0.0F, 0.0F, -13.9F, -0.07504915783575616F, 0.7853981633974483F, -0.05235987755982988F);
        PartDefinition glowHead01 = addEmpty(glowNeck, "GlowHead01", 0.0F, 5.8F, 5.0F);
        PartDefinition headTooth01 = addBox(glowHead01, "HeadTooth01", 78, 48,
                -6.5F, 0.0F, -6.5F, 13.0F, 4.0F, 12.0F,
                0.0F, 1.9F, -7.5F, -0.13962634015954636F, 0.0F, 3.141592653589793F);
        addBox(headTooth01, "HeadTooth02", 54, 46,
                -4.5F, 0.0F, -4.5F, 9.0F, 4.0F, 9.0F,
                0.0F, 0.0F, -6.4F, -0.07504915783575616F, 0.7853981633974483F, -0.05235987755982988F);
        PartDefinition glowWingL01a = addEmpty(glowBodyMain, "GlowWingL01a",
                6.0F, 13.5F, -4.0F, 0.0F, -0.3490658503988659F, 0.5235987755982988F);
        PartDefinition glowWingL01b = addEmpty(glowWingL01a, "GlowWingL01b",
                6.5F, -1.5F, -4.0F, -0.08726646259971647F, -0.08726646259971647F, 0.0F);
        addBox(glowWingL01b, "WingL01Fire", 116, 48, -1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 4.0F, 1.5F, 2.5F, 8.1F);
        PartDefinition glowWingR01a = addEmpty(glowBodyMain, "GlowWingR01a",
                -6.0F, 13.5F, -4.0F, 0.0F, 0.3490658503988659F, -0.5235987755982988F);
        PartDefinition glowWingR01b = addEmpty(glowWingR01a, "GlowWingR01b",
                -6.5F, -1.5F, -4.0F, -0.08726646259971647F, 0.08726646259971647F, 0.0F);
        addBox(glowWingR01b, "WingR01Fire", 116, 48, -1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 4.0F, -1.5F, 2.5F, 8.1F);
        PartDefinition glowCannonL01 = addEmpty(glowBodyMain, "GlowCannonL01",
                8.0F, -6.0F, 9.0F, -0.5235987755982988F, -0.5235987755982988F, 0.0F);
        addBox(glowCannonL01, "CannonL02", 0, 9,
                -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, -3.2F, -7.5F, -0.2617993877991494F, 0.0F, 0.0F);
        PartDefinition glowCannonR01 = addEmpty(glowBodyMain, "GlowCannonR01",
                -8.0F, -6.0F, 9.0F, -0.5235987755982988F, 0.5235987755982988F, 0.0F);
        addBox(glowCannonR01, "CannonR02", 0, 9, -1.0F, -1.0F, -12.0F, 2.0F, 2.0F, 12.0F, 0.0F, -3.2F, -7.5F);
        PartDefinition glowCannonM01 = addEmpty(glowBodyMain, "GlowCannonM01",
                0.0F, -8.5F, 7.0F, -0.8726646259971648F, 0.0F, 0.0F);
        PartDefinition glowCannonM02 = addEmpty(glowCannonM01, "GlowCannonM02", 1.3F, -1.7F, -3.5F);
        addBox(glowCannonM02, "CannonM03", 28, 15, 0.0F, 0.0F, -6.0F, 1.0F, 1.0F, 6.0F, -0.5F, -0.7F, -2.0F);
        PartDefinition glowCannonM04 = addEmpty(glowCannonM01, "GlowCannonM04", -1.3F, -1.7F, -3.5F);
        addBox(glowCannonM04, "CannonM05", 28, 15, 0.0F, 0.0F, -6.0F, 1.0F, 1.0F, 6.0F, -0.5F, -0.7F, -2.0F);
        PartDefinition glowBodyMain2 = addEmpty(partdefinition, "GlowBodyMain2", 0.0F, 0.0F, 8.0F);
        addBox(glowBodyMain2, "WingL02", 0, 35,
                0.0F, -3.0F, -14.0F, 4.0F, 6.0F, 17.0F, 6.0F, -5.0F, 6.0F, 0.0F, -0.17453292519943295F, 0.0F);
        addMirroredBox(glowBodyMain2, "WingR02", 0, 35,
                -4.0F, -3.0F, -14.0F, 4.0F, 6.0F, 17.0F, -6.0F, -5.0F, 6.0F, 0.0F, 0.17453292519943295F, 0.0F);
        addBox(glowBodyMain2, "WingL03", 30, 40,
                0.0F, 0.0F, -20.0F, 2.0F, 4.0F, 20.0F,
                7.5F, -0.5F, 11.0F, 0.20943951023931953F, -0.2617993877991494F, 0.0F);
        addMirroredBox(glowBodyMain2, "WingR03", 30, 40,
                -2.0F, 0.0F, -20.0F, 2.0F, 4.0F, 20.0F,
                -7.5F, -0.5F, 11.0F, 0.20943951023931953F, 0.2617993877991494F, 0.0F);
        addBox(glowBodyMain2, "WingL04", 0, 47,
                0.0F, 0.0F, -10.0F, 2.0F, 5.0F, 12.0F,
                8.0F, 6.0F, 9.0F, 0.20943951023931953F, -0.3490658503988659F, 0.17453292519943295F);
        addMirroredBox(glowBodyMain2, "WingR04", 0, 47,
                -2.0F, 0.0F, -10.0F, 2.0F, 5.0F, 12.0F,
                -8.0F, 6.0F, 9.0F, 0.20943951023931953F, 0.3490658503988659F, -0.17453292519943295F);
        PartDefinition glowWingL01a2 = addEmpty(glowBodyMain2, "GlowWingL01a2",
                6.0F, 13.5F, -4.0F, 0.0F, -0.3490658503988659F, 0.5235987755982988F);
        PartDefinition wingL01b2 = addBox(glowWingL01a2, "WingL01b", 25, 39,
                0.0F, 0.0F, 0.0F, 3.0F, 5.0F, 8.0F,
                6.5F, -1.5F, -4.0F, -0.08726646259971647F, -0.08726646259971647F, 0.0F);
        addBox(wingL01b2, "WingL01c", 0, 53,
                -3.0F, 0.0F, -6.0F, 3.0F, 5.0F, 6.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.5235987755982988F, 0.0F);
        PartDefinition glowWingR01a2 = addEmpty(glowBodyMain2, "GlowWingR01a2",
                -6.0F, 13.5F, -4.0F, 0.0F, 0.3490658503988659F, -0.5235987755982988F);
        PartDefinition wingR01b = addMirroredBox(glowWingR01a2, "WingR01b", 25, 39,
                -3.0F, 0.0F, 0.0F, 3.0F, 5.0F, 8.0F,
                -6.5F, -1.5F, -4.0F, -0.08726646259971647F, 0.08726646259971647F, 0.0F);
        addMirroredBox(wingR01b, "WingR01c", 0, 53,
                0.0F, 0.0F, -6.0F, 3.0F, 5.0F, 6.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.5235987755982988F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 64);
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
        float angleX = Mth.cos(f2 * 0.08F);

        // water floating
        if (EntityHelper.checkEntityIsInLiquid((Entity) ent)) {
            this.offsetY += angleX * 0.025F + 0.025F;
        }

        // jaw
        this.Jaw01.xRot = angleX * 0.025F + 0.32F;
        // cannon
        this.CannonL02.xRot = angleX * 0.05F - 0.3F;
        this.CannonR02.xRot = -angleX * 0.05F;
        this.CannonM03.xRot = -angleX * 0.05F;
        this.CannonM05.xRot = angleX * 0.05F;

        // seat2 - rider animation
        if (ent.getStateEmotion(ID.S.Emotion) > 0) {
            this.Jaw01.xRot = 0.7F;
        }

        // show thruster fire when moving
        if (f1 > 0.2F) {
            this.WingL01Fire.visible = true;
            this.WingR01Fire.visible = true;
        } else {
            this.WingL01Fire.visible = false;
            this.WingR01Fire.visible = false;
        }
    }
}
