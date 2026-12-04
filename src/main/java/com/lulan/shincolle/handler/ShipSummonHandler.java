package com.lulan.shincolle.handler;

import com.lulan.shincolle.ai.ShipActionGate;
import com.lulan.shincolle.ai.ShipMovementExecutor;
import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.action.ActionKind;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.ai.domain.command.SummonFacts;
import com.lulan.shincolle.ai.domain.command.SummonPolicy;
import com.lulan.shincolle.ai.domain.command.SummonRefusal;
import com.lulan.shincolle.ai.domain.movement.MovementBody;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.MovementReason;
import com.lulan.shincolle.ai.domain.movement.MovementStep;
import com.lulan.shincolle.ai.domain.movement.RecallLoadQueue;
import com.lulan.shincolle.ai.domain.movement.RecallRequestKey;
import com.lulan.shincolle.ai.domain.movement.TeleportSafety;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.portal.PortalInfo;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.ITeleporter;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/** Explicit owner requests, separate from automatic follow recalls. Server thread only. */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShipSummonHandler {
    public enum Source { COMPASS, FLEET }

    private static final TicketType<Long> SUMMON_LOAD =
            TicketType.create("ship_summon_load", Long::compareTo, RecallLoadQueue.TICKET_TIMEOUT);
    private static final int LOAD_RADIUS = 2;
    private static final Map<Integer, Pending> PENDING = new LinkedHashMap<>();
    private static final Map<Long, LoadTicket> TICKETS = new HashMap<>();
    private static final RecallLoadQueue LOADS = new RecallLoadQueue();
    private static MinecraftServer server;
    private static volatile UUID serverRun = UUID.randomUUID();
    private static long sequence;

    private record Pending(ServerPlayer owner, int uid, UUID ship, ServerLevel level, ChunkPos chunk,
                           RecallRequestKey key, Component name) { }
    private record LoadTicket(ServerLevel level, ChunkPos chunk, long refreshed) { }

    private ShipSummonHandler() { }

    /** UUID lookup deliberately does not trust the cached runtime entity ID. */
    public static BasicEntityShip findShip(MinecraftServer current, int uid, CacheDataShip record) {
        if (record == null || record.entityNBT == null || !record.entityNBT.hasUUID("UUID")) return null;
        ServerLevel level = current.getLevel(record.dimension);
        Entity entity = level == null ? null : level.getEntity(record.entityNBT.getUUID("UUID"));
        return entity instanceof BasicEntityShip ship && ship.getShipUID() == uid ? ship : null;
    }

    /** Live ownership wins over a possibly older save snapshot. */
    public static boolean ownedBy(ServerPlayer owner, CacheDataShip record, BasicEntityShip ship) {
        if (ship != null) return owner.getUUID().equals(ship.getOwnerUUID());
        return record != null && record.entityNBT != null && record.entityNBT.hasUUID("Owner")
                && owner.getUUID().equals(record.entityNBT.getUUID("Owner"));
    }

    public static void request(ServerPlayer owner, List<Integer> shipUids, Source source) {
        if (server != owner.getServer()) {
            clearAll();
            server = owner.getServer();
            serverRun = UUID.randomUUID();
        }
        int arrived = 0;
        int loading = 0;
        Map<SummonRefusal, Integer> refusals = new EnumMap<>(SummonRefusal.class);
        Map<SummonRefusal, Component> details = new EnumMap<>(SummonRefusal.class);
        for (int uid : shipUids.stream().distinct().toList()) {
            CacheDataShip record = ServerDataManager.getShipWorldData(uid);
            BasicEntityShip ship = findShip(server, uid, record);
            Component name = ship != null ? ship.getDisplayName()
                    : record != null ? record.savedName() : Component.literal("#" + uid);
            Optional<SummonRefusal> refused = refusal(owner, record, ship);
            boolean waiting = false;
            if (refused.isEmpty() && PENDING.containsKey(uid)) refused = Optional.of(SummonRefusal.PENDING);
            if (refused.isEmpty()) {
                if (ship != null) {
                    refused = execute(owner, uid, ship);
                } else {
                    ServerLevel level = server.getLevel(record.dimension);
                    if (level == null || record.entityNBT == null || !record.entityNBT.hasUUID("UUID")) {
                        refused = Optional.of(SummonRefusal.LOAD_FAILED);
                    } else {
                        ChunkPos chunk = new ChunkPos(new BlockPos(record.posX, record.posY, record.posZ));
                        UUID identity = record.entityNBT.getUUID("UUID");
                        RecallRequestKey key = new RecallRequestKey(serverRun, owner.getUUID(), 0L, identity, uid, ++sequence);
                        if (LOADS.enqueue(key, new RecallLoadQueue.Chunk(
                                new DimensionKey(record.dimension.location().getNamespace(),
                                        record.dimension.location().getPath()), chunk.x, chunk.z), clock())) {
                            PENDING.put(uid, new Pending(owner, uid, identity, level, chunk, key, name));
                            waiting = true;
                        } else refused = Optional.of(SummonRefusal.LOAD_FAILED);
                    }
                }
            }
            if (refused.isPresent()) {
                SummonRefusal reason = refused.get();
                refusals.merge(reason, 1, Integer::sum);
                details.putIfAbsent(reason, reason(reason, record));
            } else if (waiting) loading++;
            else arrived++;
            if (source == Source.COMPASS && shipUids.size() == 1) {
                owner.sendSystemMessage(refused.isPresent()
                        ? Component.translatable("chat.shincolle_kai.summon.refused", name, reason(refused.get(), record))
                        : Component.translatable(waiting ? "chat.shincolle_kai.summon.loading"
                                : "chat.shincolle_kai.summon.success", name));
            }
        }
        LOADS.promote(clock());
        syncTickets();
        if (source != Source.COMPASS || shipUids.size() != 1) {
            MutableComponent message = Component.translatable("chat.shincolle_kai.summon.summary",
                    arrived, loading, refusals.values().stream().mapToInt(Integer::intValue).sum());
            refusals.forEach((reason, count) -> message.append(Component.translatable(
                    "chat.shincolle_kai.summon.reason_count", details.get(reason), count)));
            owner.sendSystemMessage(message);
        }
    }

    private static Optional<SummonRefusal> refusal(ServerPlayer owner, CacheDataShip record, BasicEntityShip ship) {
        return SummonPolicy.refusal(new SummonFacts(ConfigHandler.canTeleport(), record != null,
                ownedBy(owner, record, ship), record != null && record.sunk, record != null && record.gone));
    }

    private static Optional<SummonRefusal> execute(ServerPlayer owner, int uid, BasicEntityShip ship) {
        CacheDataShip record = ServerDataManager.getShipWorldData(uid);
        Optional<SummonRefusal> refused = refusal(owner, ship.isAlive() ? record : null, ship);
        if (refused.isPresent()) return refused;
        if (!owner.isAlive() || owner.isRemoved()) return Optional.of(SummonRefusal.OWNER_GONE);
        if (!ship.isAlive()) return Optional.of(SummonRefusal.NOT_FOUND);
        Mob host = ship.getVehicle() instanceof BasicEntityMount mount ? mount : ship;
        if (ShipActionGate.blocked(host, ActionKind.MOVEMENT)) return Optional.of(SummonRefusal.BUSY);
        ServerLevel destination = owner.serverLevel();
        BlockPos target = owner.blockPosition();
        if (!destination.hasChunkAt(target) || !destination.getWorldBorder().isWithinBounds(target)) {
            return Optional.of(SummonRefusal.NO_LANDING);
        }
        MovementPoint landing = null;
        for (MovementPoint point : TeleportSafety.landings(new MovementPoint(owner.getX(), owner.getY(), owner.getZ()))) {
            BlockPos pos = BlockPos.containing(point.x(), point.y(), point.z());
            if (!destination.hasChunkAt(pos) || !destination.getWorldBorder().isWithinBounds(pos)) continue;
            if (destination.noCollision(host, host.getBoundingBox().move(point.x() - host.getX(),
                    point.y() - host.getY(), point.z() - host.getZ()))) {
                landing = point;
                break;
            }
        }
        if (landing == null) return Optional.of(SummonRefusal.NO_LANDING);
        if (ship.level() == destination) {
            if (host == ship) ship.stopRiding();
            if (!ShipMovementExecutor.tryTeleport(host, new MovementStep.Teleport(MovementBody.SELF, landing,
                    MovementReason.OWNER_SUMMON, ShipCommandStateAdapter.handle(owner).dimension()))) {
                return Optional.of(SummonRefusal.NO_LANDING);
            }
        } else {
            ship.stopRiding();
            ship.ejectPassengers();
            MovementPoint at = landing;
            Entity transferred = ship.changeDimension(destination, new ITeleporter() {
                @Override
                public PortalInfo getPortalInfo(Entity entity, ServerLevel to,
                                                Function<ServerLevel, PortalInfo> defaultPortalInfo) {
                    return new PortalInfo(new Vec3(at.x(), at.y(), at.z()), Vec3.ZERO,
                            entity.getYRot(), entity.getXRot());
                }

                @Override
                public Entity placeEntity(Entity entity, ServerLevel from, ServerLevel to, float yaw,
                                          Function<Boolean, Entity> repositionEntity) {
                    Entity moved = repositionEntity.apply(false);
                    if (moved != null) moved.moveTo(at.x(), at.y(), at.z(), moved.getYRot(), moved.getXRot());
                    return moved;
                }
            });
            if (!(transferred instanceof BasicEntityShip moved)) return Optional.of(SummonRefusal.TRANSFER_FAILED);
            ship = moved;
        }
        CommandIssuer issuer = new CommandIssuer.Player(owner.getUUID());
        ship.applyCommandState(issuer, new CommandStateOp.Apply(new ShipCommand.SetSitting(false)));
        ship.applyCommandState(issuer, new CommandStateOp.Apply(new ShipCommand.Follow()));
        ship.setTarget(null);
        ship.setEntityTarget(null);
        ServerDataManager.updateShipID(ship);
        CapaTeitoku capa = ServerDataManager.getTeitokuCapability(owner);
        if (capa != null) {
            for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
                boolean changed = false;
                for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                    if (capa.getTeamMember(team, slot) == uid) {
                        capa.setTeamSID(team, slot, ship.getId());
                        changed = true;
                    }
                }
                if (changed) ModNetworking.sendToPlayer(S2CGUISyncPacket.syncShipsInTeam(capa, team), owner);
            }
        }
        return Optional.empty();
    }

    private static RecallLoadQueue.Clock clock() {
        return new RecallLoadQueue.Clock(server.getTickCount(), System.nanoTime());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.START || server != event.getServer()) return;
        for (Pending pending : List.copyOf(PENDING.values())) {
            if (!pending.owner.isAlive() || pending.owner.isRemoved() || !ConfigHandler.canTeleport()) {
                finish(pending);
                continue;
            }
            CacheDataShip record = ServerDataManager.getShipWorldData(pending.uid);
            BasicEntityShip ship = findShip(server, pending.uid, record);
            RecallLoadQueue.Observation observation = ship != null ? RecallLoadQueue.Observation.REGISTERED
                    : RecallLoadObservation.entitiesLoaded(pending.level, pending.chunk)
                    ? RecallLoadQueue.Observation.ENTITIES_LOADED_WITHOUT_SHIP : RecallLoadQueue.Observation.PENDING;
            RecallLoadQueue.Result result = LOADS.observe(pending.key, observation, clock());
            if (result == RecallLoadQueue.Result.WAIT) continue;
            finish(pending);
            Optional<SummonRefusal> refused;
            if (result == RecallLoadQueue.Result.REGISTERED) {
                refused = execute(pending.owner, pending.uid, ship);
            } else if (result == RecallLoadQueue.Result.ABSENT_AFTER_LOAD && record != null
                    && record.dimension.equals(pending.level.dimension())
                    && new ChunkPos(new BlockPos(record.posX, record.posY, record.posZ)).equals(pending.chunk)
                    && java.util.stream.StreamSupport.stream(server.getAllLevels().spliterator(), false)
                            .noneMatch(level -> level.getEntity(pending.ship) != null)) {
                record.gone = true;
                ServerDataManager.setShipWorldData(pending.uid, record);
                refused = Optional.of(SummonRefusal.GONE);
            } else refused = Optional.of(SummonRefusal.LOAD_FAILED);
            pending.owner.sendSystemMessage(refused.isPresent()
                    ? Component.translatable("chat.shincolle_kai.summon.failed", pending.name,
                            reason(refused.get(), ServerDataManager.getShipWorldData(pending.uid)))
                    : Component.translatable("chat.shincolle_kai.summon.arrived", pending.name));
        }
        LOADS.promote(clock());
        syncTickets();
    }

    private static void finish(Pending pending) {
        PENDING.remove(pending.uid);
        LOADS.forget(pending.key);
        syncTickets();
    }

    private static void syncTickets() {
        var leases = LOADS.leases();
        for (var item : List.copyOf(TICKETS.entrySet())) {
            if (leases.stream().anyMatch(lease -> lease.generation() == item.getKey())) continue;
            LoadTicket ticket = item.getValue();
            ticket.level.getChunkSource().removeRegionTicket(SUMMON_LOAD, ticket.chunk, LOAD_RADIUS, item.getKey());
            TICKETS.remove(item.getKey());
        }
        for (var lease : leases) {
            LoadTicket ticket = TICKETS.get(lease.generation());
            if (ticket != null && server.getTickCount() - ticket.refreshed < RecallLoadQueue.TICKET_REFRESH) continue;
            ServerLevel level = ticket != null ? ticket.level : PENDING.values().stream()
                    .filter(pending -> LOADS.view(pending.key).filter(view -> view.chunk().equals(lease.chunk())).isPresent())
                    .map(Pending::level).findFirst().orElseThrow();
            ChunkPos chunk = new ChunkPos(lease.chunk().x(), lease.chunk().z());
            level.getChunkSource().addRegionTicket(SUMMON_LOAD, chunk, LOAD_RADIUS, lease.generation());
            TICKETS.put(lease.generation(), new LoadTicket(level, chunk, server.getTickCount()));
        }
    }

    private static Component reason(SummonRefusal reason, CacheDataShip record) {
        String key = "chat.shincolle_kai.summon.reason." + reason.name().toLowerCase(Locale.ROOT);
        return reason == SummonRefusal.SUNK && record != null
                ? Component.translatable(key, record.sunkDimension.location().toString(),
                        record.sunkX, record.sunkY, record.sunkZ)
                : Component.translatable(key);
    }

    public static int loadTicketCount(UUID owner) { return LOADS.ownerLeases(owner); }

    private static void forget(UUID owner) {
        for (Pending pending : List.copyOf(PENDING.values())) {
            if (pending.owner.getUUID().equals(owner)) finish(pending);
        }
    }

    private static void clearAll() {
        for (Pending pending : List.copyOf(PENDING.values())) finish(pending);
        syncTickets();
        server = null;
    }

    /** Capture OFF now, so an OFF→ON reload cannot revive old requests. */
    public static void onConfigReload() {
        if (ConfigHandler.canTeleport()) return;
        MinecraftServer current = ServerLifecycleHooks.getCurrentServer();
        UUID expectedRun = serverRun;
        if (current != null) current.execute(() -> {
            if (server == current && serverRun.equals(expectedRun)) clearAll();
        });
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) { forget(event.getEntity().getUUID()); }

    @SubscribeEvent
    public static void onOwnerDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer owner) forget(owner.getUUID());
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) { clearAll(); }
}
