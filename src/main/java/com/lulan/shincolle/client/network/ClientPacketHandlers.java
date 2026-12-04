package com.lulan.shincolle.client.network;

import com.lulan.shincolle.client.MountSkillClient;
import com.lulan.shincolle.client.ShipItemPeekHandler;
import com.lulan.shincolle.client.gui.inventory.ContainerLargeShipyard;
import com.lulan.shincolle.client.gui.inventory.ContainerSmallShipyard;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.network.S2CAttackAnimationPacket;
import com.lulan.shincolle.network.S2CEquipDataSyncPacket;
import com.lulan.shincolle.network.S2CEntitySyncPacket;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.network.S2CMountSkillPacket;
import com.lulan.shincolle.network.S2CReactPacket;
import com.lulan.shincolle.network.S2CShipItemListPacket;
import com.lulan.shincolle.network.S2CShipLevelCapPacket;
import com.lulan.shincolle.network.S2CShipyardStockPacket;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import com.lulan.shincolle.utility.LogHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;

/**
 * Client-only entry points for every server-to-client packet.
 * <p>
 * Packets never reference this class except inside a {@code DistExecutor} supplier, so a dedicated
 * server can load and verify them without resolving any client class.
 */
public final class ClientPacketHandlers {

    private ClientPacketHandlers() {
    }

    public static void handleShipyardStock(S2CShipyardStockPacket msg) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }
        AbstractContainerMenu menu = minecraft.player.containerMenu;
        if (menu.containerId != msg.getContainerId()) {
            return;
        }
        if (menu instanceof ContainerSmallShipyard smallShipyard) {
            smallShipyard.setMatStockFromServer(msg.getStocks());
        } else if (menu instanceof ContainerLargeShipyard largeShipyard) {
            largeShipyard.setMatStockFromServer(msg.getStocks());
        }
    }

    public static void handleAttackAnimation(S2CAttackAnimationPacket msg) {
        if (!msg.isValid()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        Entity entity = minecraft.level.getEntity(msg.entityId());
        if (entity instanceof IShipEmotion emotion) {
            msg.applyTo(emotion);
        }
    }

    public static void handleEntitySync(S2CEntitySyncPacket msg) {
        ClientEntitySyncHandler.handle(msg);
    }

    public static void handleGuiSync(S2CGUISyncPacket msg) {
        ClientGuiSyncHandler.handle(msg);
    }

    public static void handleReact(S2CReactPacket msg) {
        try {
            int[] values = msg.getValues();
            switch (msg.getType()) {
                case S2CReactPacket.CmdChOwner:
                    handleCmdChOwner(values);
                    break;
                case S2CReactPacket.CmdShipInfo:
                    handleCmdShipInfo();
                    break;
                case S2CReactPacket.CmdShipAttr:
                    handleCmdShipAttr(values);
                    break;
                case S2CReactPacket.CmdShipList:
                    handleCmdShipList(values);
                    break;
                case S2CReactPacket.FlareEffect:
                    handleFlareEffect(values);
                    break;
                default:
                    LogHelper.debug("S2CReactPacket: unknown type=" + msg.getType());
                    break;
            }
        } catch (Exception e) {
            LogHelper.debug("S2CReactPacket: handler error type=" + msg.getType()
                    + " err=" + e.getMessage());
        }
    }

    public static void handleSpawnParticle(S2CSpawnParticlePacket msg) {
        ClientParticleRouteQueue.handle(msg);
    }

    public static void handleShipItemList(S2CShipItemListPacket msg) {
        ShipItemPeekHandler.acceptItemList(msg.entityId(), msg.equipStacks(), msg.curiosStacks(),
                msg.cargoStacks());
    }

    public static void handleMountSkill(S2CMountSkillPacket msg) {
        MountSkillClient.receive(msg);
    }

    public static void handleShipLevelCap(S2CShipLevelCapPacket msg) {
        msg.applyToClient();
    }

    public static void handleEquipDataSync(S2CEquipDataSyncPacket msg) {
        msg.applyToClient();
    }

    // ========== Reaction handlers ==========

    /**
     * Change owner command reaction.
     * values: 0:sender eid, 1:owner eid
     * Client-side: raycasts to target ship, then sends C2SInputPacket.CmdChOwner
     */
    private static void handleCmdChOwner(int[] values) {
        if (values.length < 2) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult ehr = (EntityHitResult) mc.hitResult;
            Entity target = ehr.getEntity();
            if (target instanceof com.lulan.shincolle.entity.BasicEntityShip) {
                com.lulan.shincolle.network.ModNetworking.sendToServer(
                        new com.lulan.shincolle.network.C2SInputPacket(
                                com.lulan.shincolle.network.C2SInputPacket.CmdChOwner,
                                values[1], target.getId()));
            }
        }
    }

    /**
     * Ship info command reaction.
     * Client-side: raycasts to target ship and prints its state locally.
     */
    private static void handleCmdShipInfo() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult ehr = (EntityHitResult) mc.hitResult;
            Entity target = ehr.getEntity();
            if (target instanceof com.lulan.shincolle.entity.BasicEntityShip ship && mc.player != null) {
                mc.player.sendSystemMessage(Component.literal(
                        "[ShinColle] Ship: " + ship.getName().getString() +
                                " | Level: " + ship.getLevel() +
                                " | HP: " + String.format("%.0f/%.0f", ship.getHealth(), ship.getMaxHealth())));
            }
        }
    }

    /**
     * Set ship attrs command reaction.
     * values: 0:sender eid, 1:ship lv, 2-7:bonus values
     * Client-side: raycasts to target ship, sends C2SInputPacket.CmdShipAttr
     */
    private static void handleCmdShipAttr(int[] values) {
        if (values.length < 2) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.ENTITY) {
            EntityHitResult ehr = (EntityHitResult) mc.hitResult;
            Entity target = ehr.getEntity();
            if (target instanceof com.lulan.shincolle.entity.BasicEntityShip) {
                // Forward the attr values with target entity id
                int[] sendValues = new int[values.length + 1];
                sendValues[0] = target.getId();
                System.arraycopy(values, 1, sendValues, 1, values.length - 1);
                com.lulan.shincolle.network.ModNetworking.sendToServer(
                        new com.lulan.shincolle.network.C2SInputPacket(
                                com.lulan.shincolle.network.C2SInputPacket.CmdShipAttr, sendValues));
            }
        }
    }

    /**
     * Ship list command reaction.
     * values: 0:total size, 1:page num, 2:list size
     * Client-side: displays paginated ship list in chat
     */
    private static void handleCmdShipList(int[] values) {
        if (values.length < 3) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.sendSystemMessage(Component.literal(
                    "[ShinColle] Ship List: page " + values[1] +
                            " | total=" + values[0] + " | showing=" + values[2]));
        }
    }

    /**
     * Flare light effect.
     * values: 0:x, 1:y, 2:z
     */
    private static void handleFlareEffect(int[] values) {
        if (values.length < 3) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        double x = values[0] + 0.5;
        double y = values[1] + 0.5;
        double z = values[2] + 0.5;
        for (int i = 0; i < 8; i++) {
            mc.level.addParticle(net.minecraft.core.particles.ParticleTypes.FLAME,
                    x + (mc.level.random.nextDouble() - 0.5) * 2,
                    y + mc.level.random.nextDouble() * 2,
                    z + (mc.level.random.nextDouble() - 0.5) * 2,
                    0, 0.05, 0);
        }
    }
}
