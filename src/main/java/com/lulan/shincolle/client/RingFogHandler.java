package com.lulan.shincolle.client;

import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RingFogHandler {
    private RingFogHandler() { }

    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        int limit = ConfigHandler.ringAbility(true, 3);
        if (limit < 0 || event.getType() != FogType.WATER && event.getType() != FogType.LAVA) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        var capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null || !capa.hasRing() || !capa.isRingActive()) return;
        float factor = limit == 0 ? 0 : (float) (limit - capa.getMarriageNum()) / limit;
        if (factor >= 1) return;
        float[] distances = fogDistances(event.getNearPlaneDistance(), event.getFarPlaneDistance(), factor);
        event.setNearPlaneDistance(distances[0]);
        event.setFarPlaneDistance(distances[1]);
        event.setCanceled(true);
    }

    /**
     * Fog planes for the ring effect. A disabled ring (factor &lt;= 0) uses finite,
     * ordered distances so the shader never divides by {@code far - near == 0}.
     */
    static float[] fogDistances(float near, float far, float factor) {
        if (factor <= 0F) {
            return new float[]{1.0E6F, 2.0E6F};
        }
        float scaledNear = near / factor;
        float scaledFar = far / factor;
        if (scaledFar <= scaledNear) {
            scaledFar = scaledNear + 1.0F;
        }
        return new float[]{scaledNear, scaledFar};
    }
}
