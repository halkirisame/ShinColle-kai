package com.lulan.shincolle.client.render;

import com.lulan.shincolle.client.model.ShipModelBaseAdv;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.*;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

/**
 * Render layer that displays held items in ship entity hands.
 * Ported from 1.10.2 LayerShipHeldItem to 1.20.1 RenderLayer system.
 * <p>
 * Uses ShipModelBaseAdv arm chain transforms (getArmForSide) to position
 * the held item correctly relative to the model's arm parts.
 */
@OnlyIn(Dist.CLIENT)
public class LayerShipHeldItem<T extends BasicEntityShip> extends RenderLayer<T, EntityModel<T>> {

    private final Quaternionf rotTmp = new Quaternionf();

    public LayerShipHeldItem(RenderLayerParent<T, EntityModel<T>> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                       T entity, float limbSwing, float limbSwingAmount, float partialTick,
                       float ageInTicks, float netHeadYaw, float headPitch) {
        // Check AI option
        if (!entity.canShowHeldItem())
            return;

        // [PORT] 1.10.2 parity: the original overrides getHeldItemMainhand() to
        // return the ship's own inventory slot 22 (offhand: 23). The port kept
        // those reads in getMainHandItemShip()/getOffHandItemShip() instead of
        // overriding the vanilla accessors, so reading getMainHandItem() here
        // always saw the empty vanilla equipment slot and nothing ever drew.
        // Read the ship's slots directly rather than overriding the vanilla
        // accessor, which vanilla also consults for melee damage and drops.
        ItemStack mainHand = entity.getMainHandItemShip();
        ItemStack offHand = entity.getOffHandItemShip();

        if (!mainHand.isEmpty()) {
            renderHeldItem(poseStack, buffer, packedLight, entity, mainHand,
                    ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT);
        }

        if (!offHand.isEmpty()) {
            renderHeldItem(poseStack, buffer, packedLight, entity, offHand,
                    ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT);
        }
    }

    private void renderHeldItem(PoseStack poseStack, MultiBufferSource buffer, int packedLight,
                                T entity, ItemStack stack, ItemDisplayContext displayContext,
                                HumanoidArm arm) {
        poseStack.pushPose();

        if (entity.isCrouching()) {
            poseStack.translate(0.0F, 0.2F, 0.0F);
        }

        // Only render for ShipModelBaseAdv models
        EntityModel<T> model = this.getParentModel();
        if (model instanceof ShipModelBaseAdv<?> advModel) {
            // Upstream's outer setRotationAngles translation also remained active for layers.
            advModel.applyLegacyPoseTranslation(poseStack);
            boolean isBlock = stack.getItem() instanceof BlockItem;
            float[] offset = advModel.getHeldItemOffset(entity, arm, isBlock ? 1 : 0);
            float[] rotate = advModel.getHeldItemRotate(entity, arm, isBlock ? 1 : 0);

            if (advModel.getArmForSide(arm) != null) {
                boolean leftHand = arm == HumanoidArm.LEFT;

                // Apply configurable offset
                poseStack.translate(
                        (offset[0] + (float) ConfigHandler.scaleHeldItem[1]) * (leftHand ? -1F : 1F),
                        offset[1] + (float) ConfigHandler.scaleHeldItem[2],
                        offset[2] + (float) ConfigHandler.scaleHeldItem[3]);

                advModel.applyHeldItemArmTransform(poseStack, arm);
                poseStack.mulPose(this.rotTmp.rotationX((-90F + rotate[0]) * Mth.DEG_TO_RAD));
                poseStack.mulPose(this.rotTmp.rotationY((180F + rotate[1]) * Mth.DEG_TO_RAD));
                poseStack.mulPose(this.rotTmp.rotationZ(rotate[2] * Mth.DEG_TO_RAD));
                poseStack.translate((leftHand ? -1 : 1) / 16F, 0.125F, -0.625F);

                float scale = (float) ConfigHandler.scaleHeldItem[0];

                // Different scaling for different item types (matches original isFull3D
                // behavior)
                if (stack.getItem() instanceof SwordItem || stack.getItem() instanceof DiggerItem) {
                    // Weapon/tool: thinner on X axis
                    poseStack.scale(scale * 0.5F, scale, scale);
                } else if (isBlock) {
                    // Block item: slightly smaller
                    poseStack.scale(scale * 0.75F, scale * 0.75F, scale * 0.75F);
                } else {
                    // Other items: full scale
                    poseStack.scale(scale, scale, scale);
                }

                Minecraft.getInstance().getItemRenderer().renderStatic(
                        entity, stack, displayContext, leftHand,
                        poseStack, buffer, entity.level(), packedLight,
                        OverlayTexture.NO_OVERLAY, entity.getId());
            }
        }

        poseStack.popPose();
    }
}
