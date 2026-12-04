package com.lulan.shincolle.client.network;

import com.lulan.shincolle.client.particle.EntityParticleVisuals;
import com.lulan.shincolle.client.particle.SkillAttackVisuals;
import com.lulan.shincolle.network.EmotionParticlePayload;
import com.lulan.shincolle.network.ParticlePacketRoute;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import com.lulan.shincolle.network.SkillVisualEffect;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.ParticleHelper;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.nio.ByteBuffer;

/**
 * Applies {@link S2CSpawnParticlePacket} on the client.
 * <p>
 * Entity-attached effects may arrive before the entities they name. Those routes are kept in a
 * bounded queue and retried once per client tick instead of re-posting themselves onto the client
 * task queue, which used to spin the main thread until the deadline expired.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT)
public final class ClientParticleRouteQueue {

    private static final PendingEntityRoutes<EntityRoute> PENDING = new PendingEntityRoutes<>();

    private record EntityRoute(ParticlePacketRoute route, int entityId, byte type, byte[] payload) {
    }

    private ClientParticleRouteQueue() {
    }

    public static void handle(S2CSpawnParticlePacket msg) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        ParticlePacketRoute route = msg.route();
        if (route == ParticlePacketRoute.INVALID) {
            return;
        }
        if (route == ParticlePacketRoute.FLUID_FILL || route == ParticlePacketRoute.CRANE_TRANSFER
                || route == ParticlePacketRoute.EQUIPMENT_SMOKE || route == ParticlePacketRoute.MOUNT_CANNON_SMOKE
                || route == ParticlePacketRoute.PURPLE_BEAM || route == ParticlePacketRoute.YAMATO_CHARGE
                || route == ParticlePacketRoute.YAMATO_BEAM
                || route == ParticlePacketRoute.DUAL_BEAM || route == ParticlePacketRoute.SUPPORT_LINE) {
            enqueueOrShow(mc, new EntityRoute(route, msg.getEntityId(), msg.getType(), msg.getPayload()));
            return;
        }

        if (route == ParticlePacketRoute.REPAIR_GODDESS) {
            Entity saved = mc.level.getEntity(msg.getEntityId());
            if (saved != null) {
                ParticleHelper.spawnSparkleParticle(saved, 8, 0.1F, saved.getBbWidth() * 2F, 0F, 0F,
                        0F, 0.03F, 0F, 1F, saved.getBbHeight() * 0.4F);
            }
            return;
        }

        if (msg.getType() == com.lulan.shincolle.ai.ShipSkillAttackGate.VISUAL_PACKET_TYPE) {
            Entity source = mc.level.getEntity(msg.getEntityId());
            if (source == null || msg.getPayload().length != 49) {
                return;
            }
            FriendlyByteBuf skill = new FriendlyByteBuf(Unpooled.wrappedBuffer(msg.getPayload()));
            try {
                int effect = skill.readUnsignedByte();
                if (effect >= SkillVisualEffect.values().length) {
                    return;
                }
                double[] values = new double[6];
                for (int i = 0; i < values.length; i++) {
                    values[i] = skill.readDouble();
                    if (!Double.isFinite(values[i])) {
                        return;
                    }
                }
                SkillAttackVisuals.show(SkillVisualEffect.values()[effect], source,
                        values[0], values[1], values[2], values[3], values[4], values[5]);
            } finally {
                skill.release();
            }
            return;
        }

        double x, y, z, lookX = 0, lookY = 1, lookZ = 0;

        // Healing sparkle (type 23). The original spawns this through
        // spawnAttackParticleAtEntity, so it needs the entity rather than a
        // position and cannot go through the position-based switch below.
        if (route == ParticlePacketRoute.HEAL) {
            Entity healed = mc.level.getEntity(msg.getEntityId());
            if (healed == null) {
                return;
            }
            // Original 1.10.2 arguments: type 2, scale 0.075, radius width*1.5,
            // two unused slots, RGBA, height*0.4. The heal packet carries no
            // colour payload, so the original's green heal tint is used.
            ParticleHelper.spawnSparkleParticle(healed, 2,
                    0.075F, healed.getBbWidth() * 1.5F, 0F, 0F,
                    0.3F, 1F, 0.3F, 1F, healed.getBbHeight() * 0.4F);
            return;
        }

        // Special handling for emotion particles (type 36)
        if (route == ParticlePacketRoute.EMOTION) {
            Entity entity = mc.level.getEntity(msg.getEntityId());
            if (entity == null) {
                return;
            }
            // Decode height, entity type and emotion type from the 4-byte payload
            byte[] payload = msg.getPayload();
            if (payload.length >= 4) {
                EmotionParticlePayload emotion = EmotionParticlePayload.decode(payload);
                ParticleHelper.spawnEmotionParticle(entity, emotion.height(), emotion.entityType(),
                        emotion.emotionType());
            }
            return;
        }

        byte type = msg.getType();
        byte[] payload = msg.getPayload();
        if (payload.length >= 48) {
            // Full payload: 6 doubles (position + look direction)
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));
            try {
                x = buf.readDouble();
                y = buf.readDouble();
                z = buf.readDouble();
                lookX = buf.readDouble();
                lookY = buf.readDouble();
                lookZ = buf.readDouble();
            } finally {
                buf.release();
            }
        } else if (payload.length >= 24) {
            // Partial payload: 3 doubles (position only)
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.wrappedBuffer(payload));
            try {
                x = buf.readDouble();
                y = buf.readDouble();
                z = buf.readDouble();
            } finally {
                buf.release();
            }
        } else {
            // No position payload: derive from entity
            Entity entity = mc.level.getEntity(msg.getEntityId());
            if (entity == null) {
                return;
            }
            x = entity.getX();
            y = entity.getY();
            z = entity.getZ();
            if (type >= 10 && type <= 13 || type == 34) {
                lookY = entity.getBbHeight() * 1.3D;
            }
        }

        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)
                || !Double.isFinite(lookX) || !Double.isFinite(lookY) || !Double.isFinite(lookZ)) {
            return;
        }
        if (route == ParticlePacketRoute.ORDER_REJECTED) {
            ParticleHelper.spawnOrderRejectedParticle(mc.level, x, y, z, lookX, lookY, lookZ);
            return;
        }

        LogHelper.debug("DEBUG: particle packet received: type=" + type
                + " entityId=" + msg.getEntityId() + " payloadLen=" + payload.length
                + " resolved=(" + x + "," + y + "," + z + ") vec=(" + lookX + "," + lookY + "," + lookZ + ")");
        ParticleHelper.spawnAttackParticleAt(mc.level, x, y, z, lookX, lookY, lookZ, type);
    }

    private static void enqueueOrShow(Minecraft mc, EntityRoute request) {
        if (tryShowEntityRoute(mc, request)) {
            return;
        }
        PENDING.enqueue(request);
    }

    /**
     * @return {@code true} when the route was consumed (shown or permanently rejected) and must not
     *         be retried
     */
    private static boolean tryShowEntityRoute(Minecraft mc, EntityRoute request) {
        if (mc.level == null) {
            return true;
        }
        Entity source = mc.level.getEntity(request.entityId());
        ByteBuffer values = ByteBuffer.wrap(request.payload());
        Entity target = null;
        boolean needsTarget = request.route() == ParticlePacketRoute.PURPLE_BEAM
                || request.route() == ParticlePacketRoute.DUAL_BEAM
                || request.route() == ParticlePacketRoute.YAMATO_BEAM
                || request.route() == ParticlePacketRoute.SUPPORT_LINE;
        if (needsTarget) {
            target = mc.level.getEntity(values.getInt());
        }
        if (source == null || needsTarget && target == null) {
            return false;
        }
        double a = values.getDouble();
        double b = values.getDouble();
        double c = values.getDouble();
        if (!Double.isFinite(a) || !Double.isFinite(b) || !Double.isFinite(c)) {
            return true;
        }
        EntityParticleVisuals.show(request.route(), source, target, a, b, c,
                request.type() == ParticlePacketRoute.YAMATO_BOSS_BEAM_TYPE);
        return true;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            PENDING.clear();
            return;
        }
        PENDING.tick(request -> tryShowEntityRoute(mc, request));
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        PENDING.clear();
    }

    @SubscribeEvent
    public static void onPlayerClone(ClientPlayerNetworkEvent.Clone event) {
        PENDING.clear();
    }

    public static void clear() {
        PENDING.clear();
    }
}
