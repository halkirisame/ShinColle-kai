package com.lulan.shincolle.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

public final class FrameClientInput {
    private FrameClientInput() { }

    public static void entityInside(Entity entity) {
        Minecraft minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || entity != player && entity != player.getVehicle()) return;
        var keys = minecraft.options;
        if (keys.keyUp.isDown() || keys.keyDown.isDown() || keys.keyLeft.isDown() || keys.keyRight.isDown()) {
            player.push(0, 0.4, 0);
            if (player.getVehicle() != null) player.getVehicle().push(0, 0.4, 0);
        }
    }
}
