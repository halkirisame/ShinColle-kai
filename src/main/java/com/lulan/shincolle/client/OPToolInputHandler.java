package com.lulan.shincolle.client;

import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.BasicEntitySummon;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.reference.Reference;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class OPToolInputHandler {
    private OPToolInputHandler() { }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS) {
            handlePress(InputConstants.getKey(event.getKey(), event.getScanCode()));
        }
    }

    @SubscribeEvent
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        if (event.getAction() == GLFW.GLFW_PRESS) {
            handlePress(InputConstants.Type.MOUSE.getOrCreate(event.getButton()));
        }
    }

    private static void handlePress(InputConstants.Key input) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.screen != null
                || !mc.player.getMainHandItem().is(ModItems.OP_TOOL.get())) {
            return;
        }
        if (OPToolKeyMappings.TOGGLE.isActiveAndMatches(input)) {
            Entity viewer = mc.getCameraEntity();
            if (viewer == null) return;
            Vec3 start = viewer.getEyePosition(1F);
            Vec3 ray = viewer.getViewVector(1F).scale(32D);
            double distanceSqr = start.distanceToSqr(viewer.pick(32D, 1F, false).getLocation());
            var hit = ProjectileUtil.getEntityHitResult(viewer, start, start.add(ray),
                    viewer.getBoundingBox().expandTowards(ray).inflate(1D),
                    entity -> !entity.isSpectator() && entity.isPickable(), distanceSqr);
            if (hit == null) return;
            Entity target = hit.getEntity();
            if (target instanceof BasicEntityShip || target instanceof BasicEntityShipHostile
                    || target instanceof BasicEntitySummon || target instanceof BasicEntityMount) {
                return;
            }
            ModNetworking.sendToServer(new C2SGUIInputPacket(C2SGUIInputPacket.SetUnatkClass,
                    new int[]{target.getId()}));
        } else if (OPToolKeyMappings.SHOW.isActiveAndMatches(input)) {
            ModNetworking.sendToServer(new C2SGUIInputPacket(C2SGUIInputPacket.ShowUnatkClass, new int[0]));
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.getItemStack().is(ModItems.OP_TOOL.get())) {
            event.getToolTip().add(Component.translatable("gui.shincolle_kai.optool1",
                    OPToolKeyMappings.TOGGLE.getTranslatedKeyMessage()).withStyle(ChatFormatting.RED));
            event.getToolTip().add(Component.translatable("gui.shincolle_kai.optool2",
                    OPToolKeyMappings.SHOW.getTranslatedKeyMessage()).withStyle(ChatFormatting.AQUA));
        }
    }
}
