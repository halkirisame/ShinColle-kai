package com.lulan.shincolle.client;

import com.lulan.shincolle.client.render.ModelPoseProbe;
import com.lulan.shincolle.client.shipdata.ClientShipDefinitions;
import com.lulan.shincolle.client.visual.ShipAuraClient;
import com.lulan.shincolle.client.visual.ShipVisualClient;
import com.lulan.shincolle.equipdata.ClientEquipData;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * One place that drops client-side static holders at the end of a level or a connection.
 *
 * <p>A dimension change fires {@code LevelEvent.Unload} on the client without re-sending the
 * session-wide synchronized snapshots, so that path must only drop world-scoped state.
 * {@link #resetOnLogout()} additionally drops the session snapshots and belongs to
 * {@code ClientPlayerNetworkEvent.LoggingOut} alone.
 */
@OnlyIn(Dist.CLIENT)
public final class ClientStateReset {
    private ClientStateReset() {
    }

    /** World/dimension-scoped volatile state. Safe to call on a client level unload. */
    public static void resetWorldState() {
        ShipItemPeekHandler.reset();
        ShipVisualClient.reset();
        ShipAuraClient.reset();
        MountInputHandler.reset();
        MountSkillClient.reset();
        PointerInputHandler.reset();
        ModelPoseProbe.reset();
    }

    /** The whole session: world state plus the synchronized snapshots the server re-sends on login. */
    public static void resetOnLogout() {
        resetWorldState();
        ClientShipDefinitions.clear();
        ClientEquipData.clear();
        ClientShipLevelCaps.clear();
    }
}
