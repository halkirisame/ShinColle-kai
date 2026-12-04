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

public class ModelMountHbH extends ShipModelBaseAdv<Entity> {

    public static final ModelLayerLocation LAYER_LOCATION = new ModelLayerLocation(
            new ResourceLocation(Reference.MOD_ID, "mount_hbh"), "main");

    private final ModelPart BodyMain;
    private final ModelPart Back02;
    private final ModelPart Back02b;
    private final ModelPart Back02c;
    private final ModelPart Back02d;
    private final ModelPart Back02e;
    private final ModelPart Neck;
    private final ModelPart Jaw;
    private final ModelPart GlowBodyMain;
    private final ModelPart GlowBack02;
    private final ModelPart GlowBack02b;
    private final ModelPart GlowBack02c;
    private final ModelPart GlowBack02d;
    private final ModelPart GlowBack02e;
    private final ModelPart GlowNeck;
    private final ModelPart GlowJaw;

    public ModelMountHbH(ModelPart root) {
        super(RenderType::entityCutout);
        this.scale = 0.8F;
        this.offsetX = 0F;
        this.offsetY = 1.05F;
        this.offsetZ = 0F;
        this.BodyMain = root.getChild("BodyMain");
        this.Back02 = this.BodyMain.getChild("Back02");
        this.Back02b = this.Back02.getChild("Back02b");
        this.Back02c = this.Back02b.getChild("Back02c");
        this.Back02d = this.Back02c.getChild("Back02d");
        this.Back02e = this.Back02d.getChild("Back02e");
        this.Neck = this.Back02e.getChild("Neck");
        this.Jaw = this.Neck.getChild("Jaw");

        this.GlowBodyMain = root.getChild("GlowBodyMain");
        this.GlowBack02 = this.GlowBodyMain.getChild("GlowBack02");
        this.GlowBack02b = this.GlowBack02.getChild("GlowBack02b");
        this.GlowBack02c = this.GlowBack02b.getChild("GlowBack02c");
        this.GlowBack02d = this.GlowBack02c.getChild("GlowBack02d");
        this.GlowBack02e = this.GlowBack02d.getChild("GlowBack02e");
        this.GlowNeck = this.GlowBack02e.getChild("GlowNeck");
        this.GlowJaw = this.GlowNeck.getChild("GlowJaw");

    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        PartDefinition bodyMain = addBox(partdefinition, "BodyMain", 0, 0,
                -9.0F, -2.0F, 14.0F, 18.0F, 10.0F, 9.0F, 0.0F, 0.0F, 0.0F);
        PartDefinition back01 = addBox(bodyMain, "Back01", 29, 22,
                0.0F, 0.0F, 0.0F, 13.0F, 10.0F, 13.0F, 1.0F, -7.0F, 19.0F, 0.0F, 0.13962634015954636F, 0.0F);
        addBox(back01, "Back01b", 29, 22, 0.0F, 0.0F, 0.0F, 13.0F, 10.0F, 13.0F, 0.0F, -10.0F, 0.0F);
        PartDefinition equipBaseL = addBox(bodyMain, "EquipBaseL", 64, 30,
                -6.0F, -4.0F, -7.0F, 11.0F, 11.0F, 21.0F, 14.5F, 2.0F, 5.0F, 0.0F, -0.05235987755982988F, 0.0F);
        PartDefinition equipL01 = addBox(equipBaseL, "EquipL01", 66, 31,
                -6.0F, 0.0F, -7.0F, 10.0F, 4.0F, 20.0F, 0.5F, -8.0F, 1.0F);
        PartDefinition canonBase = addBox(equipL01, "CanonBase", 0, 21,
                0.0F, 0.0F, 0.0F, 7.0F, 9.0F, 7.0F, -3.5F, -9.0F, 3.0F);
        PartDefinition neck_1 = addBox(canonBase, "Neck_1", 0, 37,
                -4.0F, -6.0F, -0.5F, 8.0F, 8.0F, 9.0F,
                3.5F, -1.0F, 3.0F, -0.2617993877991494F, -0.08726646259971647F, 0.0F);
        addMirroredBox(neck_1, "Jaw_1", 0, 0,
                -5.0F, -1.0F, -15.0F, 10.0F, 4.0F, 13.0F, 0.0F, -5.0F, 3.0F, 0.8726646259971648F, 0.0F, 0.0F);
        addBox(neck_1, "Head_1", 0, 0,
                -5.0F, -4.0F, -17.0F, 10.0F, 4.0F, 17.0F, 0.1F, -2.5F, 3.0F, -0.36425021489121656F, 0.0F, 0.0F);
        addBox(equipL01, "EquipCannonPlate", 0, 0, 0.0F, 0.0F, 0.0F, 4.0F, 3.0F, 1.0F, -3.0F, 1.8F, -7.5F);
        PartDefinition back02 = addBox(bodyMain, "Back02", 29, 22,
                -14.0F, 0.0F, 0.0F, 13.0F, 10.0F, 13.0F, 0.0F, -7.0F, 19.0F, 0.0F, -0.13962634015954636F, 0.0F);
        PartDefinition back02b = addBox(back02, "Back02b", 29, 22,
                0.0F, 0.0F, 0.0F, 13.0F, 10.0F, 13.0F, -14.0F, -10.0F, 0.0F);
        PartDefinition back02c = addBox(back02b, "Back02c", 0, 0,
                -4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 9.0F, 3.5F, 2.0F, 8.0F, -0.44F, 1.22F, 0.0F);
        PartDefinition back02d = addBox(back02c, "Back02d", 0, 0,
                -4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 9.0F,
                0.0F, 0.0F, -8.0F, 0.5235987755982988F, -0.6981317007977318F, -0.2617993877991494F);
        PartDefinition back02e = addBox(back02d, "Back02e", 0, 0,
                -4.0F, -4.0F, -9.0F, 8.0F, 8.0F, 9.0F,
                0.0F, 0.0F, -8.0F, 0.3490658503988659F, -0.3490658503988659F, 0.0F);
        PartDefinition neck = addBox(back02e, "Neck", 0, 37,
                -4.0F, -4.0F, -7.0F, 8.0F, 8.0F, 9.0F,
                0.0F, 0.0F, -10.0F, -0.17453292519943295F, 0.08726646259971647F, -0.08726646259971647F);
        addBox(neck, "Head", 0, 0,
                -5.0F, -4.0F, -17.0F, 10.0F, 4.0F, 17.0F, 0.0F, -1.0F, -4.0F, 0.08726646259971647F, 0.0F, 0.0F);
        addMirroredBox(neck, "Jaw", 0, 0,
                -5.0F, -1.0F, -15.0F, 10.0F, 4.0F, 14.0F, 0.0F, -0.8F, -3.0F, 0.6283185307179586F, 0.0F, 0.0F);
        PartDefinition equipBaseR = addBox(bodyMain, "EquipBaseR", 64, 30,
                -6.0F, -4.0F, -7.0F, 11.0F, 11.0F, 21.0F, -13.5F, 2.0F, 5.0F, 0.0F, 0.05235987755982988F, 0.0F);
        addBox(equipBaseR, "EquipR01", 66, 31, -5.0F, 0.0F, -7.0F, 10.0F, 4.0F, 20.0F, -0.5F, -8.0F, 1.0F);
        PartDefinition glowBodyMain = addEmpty(partdefinition, "GlowBodyMain", 0.0F, 0.0F, 0.0F);
        PartDefinition glowEquipBaseL = addEmpty(glowBodyMain, "GlowEquipBaseL",
                14.5F, 2.0F, 5.0F, 0.0F, -0.05235987755982988F, 0.0F);
        PartDefinition glowEquipL01 = addEmpty(glowEquipBaseL, "GlowEquipL01", 0.5F, -8.0F, 1.0F);
        PartDefinition glowEquipCannonPlate = addBox(glowEquipL01, "GlowEquipCannonPlate", 0, 0,
                0.0F, 0.0F, 0.0F, 4.0F, 3.0F, 1.0F, -3.0F, 1.8F, -7.5F);
        addBox(glowEquipCannonPlate, "EquipCannon01", 47, 0,
                0.0F, 0.0F, -7.0F, 1.0F, 1.0F, 7.0F,
                1.5F, 1.0F, 0.5F, -0.31869712141416456F, -0.08726646259971647F, 0.0F);
        PartDefinition glowCanonBase = addEmpty(glowEquipL01, "GlowCanonBase", -3.5F, -9.0F, 3.0F);
        PartDefinition glowNeck_1 = addEmpty(glowCanonBase, "GlowNeck_1",
                3.5F, -1.0F, 3.0F, -0.2617993877991494F, -0.08726646259971647F, 0.0F);
        PartDefinition glowHead_1 = addEmpty(glowNeck_1, "GlowHead_1",
                0.1F, -2.5F, 3.0F, -0.36425021489121656F, 0.0F, 0.0F);
        addBox(glowHead_1, "HeadTooth_1", 22, 46,
                -4.5F, 0.0F, -6.5F, 9.0F, 4.0F, 12.0F, 0.0F, -2.0F, -8.0F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition glowJaw_1 = addEmpty(glowNeck_1, "GlowJaw_1",
                0.0F, -5.0F, 3.0F, 0.8726646259971648F, 0.0F, 0.0F);
        addBox(glowJaw_1, "JawTooth_1", 22, 46,
                -4.5F, 0.0F, -14.0F, 9.0F, 3.0F, 12.0F, 0.1F, -0.6F, -0.3F, -0.20943951023931953F, 0.0F, 0.0F);
        PartDefinition road01u = addBox(glowNeck_1, "Road01u", 86, 16,
                -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, -4.7F, -3.0F);
        PartDefinition road02u = addBox(road01u, "Road02u", 86, 16,
                -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, 0.0F, -12.0F);
        addBox(road02u, "Road03u", 86, 16, -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, 0.0F, -12.0F);
        PartDefinition road01v = addBox(glowNeck_1, "Road01v", 86, 16,
                -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, 3.2F, -2.4F, -0.0349F, 0.0F, -3.141592653589793F);
        PartDefinition road02v = addBox(road01v, "Road02v", 86, 16,
                -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, 0.0F, -12.0F);
        addBox(road02v, "Road03v", 86, 16, -4.5F, 0.0F, -12.0F, 9.0F, 1.0F, 12.0F, 0.0F, 0.0F, -12.0F);
        PartDefinition glowBack02 = addEmpty(glowBodyMain, "GlowBack02",
                0.0F, -7.0F, 19.0F, 0.0F, -0.13962634015954636F, 0.0F);
        PartDefinition glowBack02b = addEmpty(glowBack02, "GlowBack02b", -14.0F, -10.0F, 0.0F);
        PartDefinition glowBack02c = addEmpty(glowBack02b, "GlowBack02c", 3.5F, 2.0F, 8.0F, -0.44F, 1.22F, 0.0F);
        PartDefinition glowBack02d = addEmpty(glowBack02c, "GlowBack02d",
                0.0F, 0.0F, -8.0F, 0.5235987755982988F, -0.6981317007977318F, -0.2617993877991494F);
        PartDefinition glowBack02e = addEmpty(glowBack02d, "GlowBack02e",
                0.0F, 0.0F, -8.0F, 0.3490658503988659F, -0.3490658503988659F, 0.0F);
        PartDefinition glowNeck = addEmpty(glowBack02e, "GlowNeck",
                0.0F, 0.0F, -10.0F, -0.17453292519943295F, 0.08726646259971647F, -0.08726646259971647F);
        PartDefinition glowHead = addEmpty(glowNeck, "GlowHead", 0.0F, -1.0F, -4.0F, 0.08726646259971647F, 0.0F, 0.0F);
        addBox(glowHead, "HeadTooth", 22, 46,
                -4.5F, 0.0F, -6.5F, 9.0F, 4.0F, 12.0F, 0.0F, -2.0F, -8.0F, 0.17453292519943295F, 0.0F, 0.0F);
        PartDefinition road01 = addBox(glowHead, "Road01", 55, 0,
                -5.5F, 0.0F, 0.0F, 11.0F, 1.0F, 14.0F, 0.0F, -5.0F, -23.0F);
        PartDefinition road02 = addBox(road01, "Road02", 55, 0,
                -5.5F, 0.0F, 0.0F, 11.0F, 1.0F, 14.0F, 0.0F, 0.0F, 14.0F);
        PartDefinition road03 = addBox(road02, "Road03", 55, 0,
                -5.5F, 0.0F, 0.0F, 11.0F, 1.0F, 14.0F,
                0.4F, 0.1F, 12.0F, 0.08726646259971647F, -0.36425021489121656F, -0.017453292519943295F);
        PartDefinition road04 = addBox(road03, "Road04", 55, 0,
                -5.5F, 0.0F, 0.0F, 10.0F, 1.0F, 14.0F,
                -2.6F, 0.1F, 10.0F, 0.03839724354387525F, 0.8651597102135892F, 0.013962634015954637F);
        addBox(road04, "Road05", 55, 0,
                -5.5F, 0.0F, 0.0F, 11.0F, 1.0F, 14.0F, 0.0F, 0.0F, 14.0F, -0.6981317007977318F, 0.0F, 0.0F);
        PartDefinition glowJaw = addEmpty(glowNeck, "GlowJaw", 0.0F, -0.8F, -3.0F, 0.6283185307179586F, 0.0F, 0.0F);
        addBox(glowJaw, "JawTooth", 22, 46,
                -4.5F, 0.0F, -14.0F, 9.0F, 3.0F, 12.0F, 0.0F, -1.6F, -0.3F, -0.17453292519943295F, 0.0F, 0.0F);

        return LayerDefinition.create(meshdefinition, 128, 64);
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
        if (ent.getIsSitting()) {
            this.translateLegacyPose(0F, 0.12F, 0F);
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
        this.renderShipModel(poseStack, buffer, packedLight, packedOverlay,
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
