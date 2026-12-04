package com.lulan.shincolle.handler;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.IShipAttackBase;
import com.lulan.shincolle.entity.ShipLevelCapSummary;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.equipdata.EquipDataLoader;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.MarriageRing;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CEntitySyncPacket;
import com.lulan.shincolle.network.S2CEquipDataSyncPacket;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.network.S2CShipLevelCapPacket;
import com.lulan.shincolle.equipdata.EquipDataRegistry;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.shipdata.ShipDefinitionRegistry;
import com.lulan.shincolle.utility.EntityHelper;
import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.TeamHelper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.util.ArrayList;
import java.util.List;

/**
 * Server-side event handler for ShinColle.
 * <p>
 * Manages the ServerDataManager lifecycle:
 * - Initializes when overworld loads
 * - Saves and resets on server stop
 * - Ticks every server tick
 * - Updates player UIDs on login
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ServerEventHandler {

    @SubscribeEvent
    public static void onRingBreakSpeed(PlayerEvent.BreakSpeed event) {
        Player player = event.getEntity();
        int limit = ConfigHandler.ringAbility(player.level().isClientSide(), 2);
        if (limit <= 0 || !EntityHelper.checkEntityIsInLiquid(player)) return;
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa != null && capa.hasRing() && capa.isRingActive()) {
            int married = Math.min(capa.getMarriageNum(), limit);
            event.setNewSpeed(event.getNewSpeed() * 5F * (1F + 0.2F * married));
        }
    }

    @SubscribeEvent
    public static void onRingFireAttack(LivingAttackEvent event) {
        if (!(event.getEntity() instanceof Player player) || player.level().isClientSide()
                || !event.getSource().is(DamageTypeTags.IS_FIRE)) return;
        int threshold = ConfigHandler.ringAbility(false, 4);
        if (threshold < 0) return;
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa != null && capa.hasRing() && capa.isRingActive() && capa.getMarriageNum() >= threshold) {
            if (player.isOnFire()) player.clearFire();
            event.setCanceled(true);
        }
    }

    /** Marks, in a player's persisted NBT, that the first-login guide book was already given. */
    static final String GUIDE_BOOK_GIVEN_TAG = Reference.MOD_ID + ":guide_book_given";

    /**
     * Initialize ServerDataManager when the overworld level loads.
     */
    @SubscribeEvent
    public static void onLevelLoad(LevelEvent.Load event) {
        if (event.getLevel() instanceof ServerLevel serverLevel) {
            if (serverLevel.dimension() == Level.OVERWORLD) {
                ServerDataManager.init(serverLevel);
            }
        }
    }

    /**
     * Save the world data while the server is still fully loaded. Player logout events fire after
     * this point, so the maps must stay alive: clearing them here re-inserted the old world's fleet
     * into the next world and dropped the last ship cache save.
     */
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        ServerDataManager.save();
    }

    /**
     * Release every server-scoped static once the server has fully stopped. Each clear runs even if
     * another throws, so one failure cannot leave the rest of the previous world's data behind.
     */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        try {
            ServerDataManager.reset();
        } finally {
            try {
                EquipDataLoader.clearServerSnapshot();
            } finally {
                ShipDefinitionRegistry.clearServerSnapshot();
            }
        }
    }

    /**
     * Tick the ServerDataManager every server tick.
     */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ServerDataManager.onServerTick();
        }
    }

    /**
     * Player periodic server tick:
     * - updates ring ownership/active state
     * - keeps player UID initialized
     * - runs hostile mob/boss spawn ticks
     * - decrements team cooldown
     */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.START) {
            return;
        }

        Player player = event.player;
        if (player == null || player.level().isClientSide()) {
            return;
        }

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        // Caps are invalidated while the player entity is being removed (death,
        // dimension change) but the player keeps ticking for a few more ticks.
        if (capa == null) {
            return;
        }

        // [PORT] 1.10.2 -> 1.20.1: keep ring possession tracking used by ring-gated
        // systems (spawn, movement buffs).
        if ((player.tickCount & 15) == 0) {
            updateRingState(player, capa);
        }

        // every 32 ticks: ensure UID exists and run slower periodic logic
        if (player.tickCount > 0 && (player.tickCount & 31) == 0) {
            if (capa.getPlayerUID() < 100) {
                ServerDataManager.updatePlayerID(player);
                if (capa.getPlayerUID() < 100) {
                    LogHelper.debug("player tick: failed to initialize player UID, skip spawn tick");
                    return;
                }
            }

            if ((player.tickCount & 127) == 0) {
                TeamHelper.updateTeamList(player, capa);
                EntityHelper.spawnMobShip(player, capa);
            }
        }

        EntityHelper.spawnBossShip(player, capa);

        int teamCooldown = capa.getTeamCooldown();
        if (teamCooldown > 0) {
            int remaining = teamCooldown - 1;
            capa.setTeamCooldown(remaining);
            if (player instanceof ServerPlayer serverPlayer
                    && (remaining == 0 || (player.tickCount % 20) == 0)) {
                ModNetworking.sendToPlayer(S2CGUISyncPacket.syncPlayerMisc(capa), serverPlayer);
            }
        }
    }

    /**
     * Assign or update player UID on login.
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        updatePlayerCacheOnServer(event.getEntity(), true);
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            giveGuideBookOnFirstLogin(serverPlayer, ConfigHandler.giveGuideBookOnFirstJoin());
        }
    }

    /**
     * Give the player one guide book ({@code DeskItemBook}) the first time they log in.
     * <p>
     * The given-once marker lives under {@link Player#PERSISTED_NBT_TAG} so it survives
     * death/respawn. No marker is written while {@code giveBookEnabled} is false, so
     * turning the setting back on later still gives the book on the next login.
     *
     * @param player          the logging-in server player
     * @param giveBookEnabled current value of {@code ConfigHandler.giveGuideBookOnFirstJoin()},
     *                        passed in rather than read here so tests can exercise both
     *                        branches without touching the live {@code ConfigValue}
     */
    static void giveGuideBookOnFirstLogin(ServerPlayer player, boolean giveBookEnabled) {
        if (!giveBookEnabled) {
            return;
        }

        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        if (persisted.getBoolean(GUIDE_BOOK_GIVEN_TAG)) {
            return;
        }

        ItemStack book = new ItemStack(ModItems.DESK_ITEM_BOOK.get());
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }

        persisted.putBoolean(GUIDE_BOOK_GIVEN_TAG, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
    }

    /** Send the authoritative equipment snapshot on login and after every datapack reload. */
    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        List<Entity> recalculatedShips = event.getPlayer() == null
                ? recalculateLoadedShipAttributes(event.getPlayerList().getServer())
                : List.of();

        // Definitions must arrive before the attributes calculated from them.
        S2CEquipDataSyncPacket packet = new S2CEquipDataSyncPacket(EquipDataRegistry.server());
        var ships = new com.lulan.shincolle.network.S2CShipDefinitionSyncPacket(
                com.lulan.shincolle.shipdata.ShipDefinitionRegistry.server().snapshot());
        for (ServerPlayer player : event.getPlayers()) {
            ModNetworking.sendToPlayer(packet, player);
            ModNetworking.sendToPlayer(ships, player);
        }
        for (Entity ship : recalculatedShips) {
            ModNetworking.sendToAllTracking(S2CEntitySyncPacket.syncAllAttrs(ship), ship);
        }
        LogHelper.info("Synchronized " + EquipDataRegistry.server().byId().size()
                + " ship equipment definitions to " + event.getPlayers().size() + " player(s); recalculated "
                + recalculatedShips.size() + " loaded ship(s)");
    }

    private static List<Entity> recalculateLoadedShipAttributes(MinecraftServer server) {
        List<Entity> recalculated = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof BasicEntityShip ship) {
                    ship.calcShipAttributes(31, false);
                    recalculated.add(ship);
                } else if (entity instanceof BasicEntityShipHostile hostile) {
                    hostile.calcShipAttributes(31, false);
                    recalculated.add(hostile);
                }
            }
        }
        return recalculated;
    }

    /**
     * Update player cache on respawn.
     */
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        updatePlayerCacheOnServer(event.getEntity(), true);
    }

    /**
     * Update player cache on dimension change.
     */
    @SubscribeEvent
    public static void onPlayerChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        updatePlayerCacheOnServer(event.getEntity(), true);
    }

    /** Send custom ship state when a client begins tracking an existing entity. */
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (event.getTarget() instanceof BasicEntityShip ship) {
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncAllMisc(ship), player);
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncAllAttrs(ship), player);
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncRiders(ship), player);
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncUnitName(ship), player);
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncBuffMap(ship), player);
        } else if (event.getTarget() instanceof BasicEntityShipHostile hostile) {
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncAllAttrs(hostile), player);
        } else if (event.getTarget() instanceof BasicEntityMount mount) {
            // [FIX] 2026-08-21: restore the host reference when an existing mount
            // begins tracking. syncRiders also carries the mount host entity ID.
            LogHelper.diag("DIAG: mount tracking sync sent mount=" + mount.getId()
                    + " host=" + mount.getHostEntity() + " player=" + player.getGameProfile().getName());
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncRiders(mount), player);
        }
    }

    /**
     * Save player data on logout.
     */
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!event.getEntity().level().isClientSide()) {
            Player player = event.getEntity();
            CapaTeitoku capa = ServerDataManager.getTeitokuCapability(player);
            if (capa != null && capa.getPlayerUID() > 0) {
                updatePlayerCacheOnServer(player, false);
                ServerDataManager.rememberOfflineFleet(player.getUUID(), capa);
                LogHelper.info("player logged out: " + player.getGameProfile().getName()
                        + " uid=" + capa.getPlayerUID());
            }
        }
    }

    /**
     * Handle entity death side effects (kill count, morale and nearby emote
     * reaction).
     */
    @SubscribeEvent
    public static void onEntityDeath(LivingDeathEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }

        LivingEntity deadEntity = event.getEntity();

        if (deadEntity instanceof BasicEntityShip ship) {
            // [PORT] 1.10.2 -> 1.20.1: keep ship cache update on ship death.
            ship.updateShipCacheDataWithoutNewID();
        }

        Entity killerEntity = event.getSource().getDirectEntity();
        // A missile is the direct damage source, but its causing attacker receives the kill reward.
        if (killerEntity == null || killerEntity instanceof EntityAbyssMissile) {
            killerEntity = event.getSource().getEntity();
        }

        if (killerEntity instanceof BasicEntityShip killerShip) {
            // [PORT] 1.10.2 -> 1.20.1: restore direct-kill reward contract.
            killerShip.addKills();
            killerShip.addMorale(2);
        } else if (killerEntity instanceof IShipAttackBase attackBase
                && attackBase.getHostEntity() instanceof BasicEntityShip hostShip) {
            // [PORT] 1.10.2 -> 1.20.1: summon/projectile kills count for host ship.
            hostShip.addKills();
        }

        if (deadEntity instanceof BasicEntityShip deadShip) {
            // [PORT] 1.10.2 -> 1.20.1: restore nearby shock reaction when ship dies.
            deadShip.applyParticleEmotion(8);
            EntityHelper.applyShipEmotesAOE(deadShip.level(), deadShip.getX(), deadShip.getY(), deadShip.getZ(), 16D,
                    6);
        } else if (deadEntity instanceof BasicEntityShipHostile) {
            // [PORT] 1.10.2 -> 1.20.1: keep hostile death AOE reaction path.
            EntityHelper.applyShipEmotesAOEHostile(
                    deadEntity.level(), deadEntity.getX(), deadEntity.getY(), deadEntity.getZ(), 48D, 6);
        }
    }

    private static void updatePlayerCacheOnServer(Player player, boolean synchronizeLevelCaps) {
        if (player != null && !player.level().isClientSide()) {
            if (synchronizeLevelCaps && player instanceof ServerPlayer serverPlayer) {
                sendShipLevelCaps(serverPlayer, captureCurrentShipLevelCaps());
            }
            ServerDataManager.updatePlayerID(player);
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa != null && capa.getPlayerUID() > 0) {
                TeamHelper.updateTeamList(player, capa);
            }
            if (player instanceof ServerPlayer serverPlayer && capa != null) {
                syncPlayerCapability(serverPlayer, capa);
            }
        }
    }

    /** Broadcast the latest common-config level caps after a live server config reload. */
    public static void broadcastCurrentShipLevelCaps() {
        ShipLevelCapSummary snapshot = captureCurrentShipLevelCaps();
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            server.execute(() -> ModNetworking.sendToAll(new S2CShipLevelCapPacket(snapshot)));
        }
    }

    private static ShipLevelCapSummary captureCurrentShipLevelCaps() {
        int unmarriedCap = ConfigHandler.maxLevelUnmarried;
        int absoluteCap = ConfigHandler.maxLevel;
        return new ShipLevelCapSummary(unmarriedCap, absoluteCap);
    }

    private static void sendShipLevelCaps(ServerPlayer player, ShipLevelCapSummary summary) {
        ModNetworking.sendToPlayer(new S2CShipLevelCapPacket(summary), player);
    }

    /**
     * Custom player capabilities are local objects on each logical side. Forge
     * does not mirror them automatically, so send the authoritative state at
     * every player-entity lifecycle boundary.
     */
    private static void syncPlayerCapability(ServerPlayer player, CapaTeitoku capa) {
        ModNetworking.sendToPlayer(S2CGUISyncPacket.syncPlayerFull(capa), player);
        ModNetworking.sendToPlayer(S2CGUISyncPacket.syncShipsAll(capa), player);
        ModNetworking.sendToPlayer(S2CGUISyncPacket.syncUnitNames(capa), player);
        ModNetworking.sendToPlayer(S2CGUISyncPacket.syncTargetClasses(
                ServerDataManager.getPlayerTargetClass(capa.getPlayerUID())), player);
        ModNetworking.sendToPlayer(S2CGUISyncPacket.syncTeamData(capa,
                TeamHelper.getTeamDataByUID(capa.getPlayerUID()),
                ServerDataManager.getAllTeamWorldData()), player);
    }

    private static void updateRingState(Player player, CapaTeitoku capa) {
        boolean wasPresent = capa.hasRing();
        boolean wasActive = capa.isRingActive();
        boolean wasFlying = capa.isRingFlying();
        boolean hasRing = MarriageRing.hasAnyRing(player);
        boolean isActive = MarriageRing.hasActiveRing(player);

        if ((!hasRing || !isActive) && capa.isRingFlying()) {
            if (!player.getAbilities().instabuild && player.getAbilities().flying) {
                player.getAbilities().flying = false;
                player.onUpdateAbilities();
            }
            capa.setRingFlying(false);
        }

        capa.setHasRing(hasRing);
        capa.setRingActive(isActive);

        if (wasPresent != hasRing || wasActive != isActive) {
            LogHelper.diag("DIAG: ring state player=" + player.getName().getString()
                    + " hasRing=" + hasRing + " isActive=" + isActive);
        }

        if (player instanceof ServerPlayer serverPlayer
                && (wasPresent != capa.hasRing() || wasActive != capa.isRingActive()
                || wasFlying != capa.isRingFlying())) {
            ModNetworking.sendToPlayer(S2CGUISyncPacket.syncPlayerMisc(capa), serverPlayer);
        }
    }

}
