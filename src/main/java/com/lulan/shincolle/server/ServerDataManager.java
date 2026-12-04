package com.lulan.shincolle.server;

import com.lulan.shincolle.capability.CapabilityHandler;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.team.TeamData;
import com.lulan.shincolle.utility.LogHelper;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.DimensionDataStorage;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.server.ServerLifecycleHooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Server-side data manager for ShinColle.
 * <p>
 * Replaces the 1.10.2 ServerProxy. This is NOT a proxy — it is a static
 * server-side data manager that handles:
 * - Player UID assignment and caching
 * - Ship UID assignment and caching
 * - Team data management (create, disband, ally, ban)
 * - Custom target class lists per player
 * - Unattackable entity class list
 * - Persistent world data save/load via ShinWorldData (SavedData)
 * <p>
 * All methods are server-side only (do NOT call from client).
 */
public class ServerDataManager {

    public static final int MAX_CUSTOM_TARGET_CLASSES = 64;
    public static final int MAX_TARGET_CLASS_NAME_LENGTH = 128;
    private static final int RADAR_START_TICK = 100;

    // ========== Data maps ==========

    /**
     * Server ticks counter
     */
    public static int serverTicks = 0;
    /**
     * Player custom target class: <player UID, <class name hash, class name>>
     */
    private static HashMap<Integer, HashMap<Integer, String>> customTargetClass = null;
    /**
     * Unattackable target class: <class name hash, class name>
     */
    private static HashMap<Integer, String> unattackableTargetClass = null;
    /**
     * Team data: <team ID (= player UID), TeamData>
     */
    private static HashMap<Integer, TeamData> mapTeamID = null;
    /**
     * Player UID cache (runtime only, not saved): <player UID, CacheDataPlayer>
     */
    private static HashMap<Integer, CacheDataPlayer> mapPlayerID = null;
    /**
     * Last known player UID by player UUID (runtime only, not saved). Lets owner lookups keep
     * working while a player's admiral capability is unavailable: <player UUID, player UID>
     */
    private static HashMap<UUID, Integer> mapPlayerUUID = null;
    private static final ConcurrentHashMap<UUID, CompletableFuture<Optional<CapaTeitoku>>> offlineFleetRosters =
            new ConcurrentHashMap<>();
    /** Roster reads still in flight; cancelled when the server session that started them ends. */
    private static final Set<CompletableFuture<?>> ACTIVE_PREFETCHES = ConcurrentHashMap.newKeySet();
    /** Incremented per server session; a read that finishes after its session ended must not be published. */
    private static final AtomicLong SESSION_GENERATION = new AtomicLong();
    /**
     * Ship UID cache (saved): <ship UID, CacheDataShip>
     */
    private static HashMap<Integer, CacheDataShip> mapShipID = null;
    /**
     * Next auto-increment IDs (-1 = not initialized)
     */
    private static int nextPlayerID = -1;
    private static int nextShipID = -1;
    /**
     * Reference to the SavedData instance
     */
    private static ShinWorldData worldData = null;
    /**
     * Initialization flag
     */
    private static boolean initialized = false;

    // ========== Initialization ==========

    /**
     * Initialize server data manager. Called when overworld loads.
     *
     * @param overworld the overworld ServerLevel
     */
    public static void init(ServerLevel overworld) {
        LogHelper.info("init server data manager");
        SESSION_GENERATION.incrementAndGet();

        // Init default maps
        customTargetClass = new HashMap<>();
        unattackableTargetClass = new HashMap<>();
        mapPlayerID = new HashMap<>();
        mapPlayerUUID = new HashMap<>();
        offlineFleetRosters.clear();
        ACTIVE_PREFETCHES.clear();
        mapShipID = new HashMap<>();
        mapTeamID = new HashMap<>();
        nextPlayerID = -1;
        nextShipID = -1;
        serverTicks = 0;

        // Load from disk
        DimensionDataStorage storage = overworld.getDataStorage();
        worldData = storage.computeIfAbsent(ShinWorldData::load, ShinWorldData::new, ShinWorldData.SAVE_ID);

        nextPlayerID = worldData.nextPlayerID;
        nextShipID = worldData.nextShipID;
        mapTeamID = worldData.teamMap;
        mapShipID = worldData.shipMap;
        customTargetClass = worldData.customTargetClass;
        unattackableTargetClass = worldData.unattackableTargetClass;

        LogHelper.info("loaded world data: " + mapTeamID.size() + " teams, "
                + mapShipID.size() + " ships, nextPID=" + nextPlayerID + " nextSID=" + nextShipID);

        initialized = true;
    }

    /**
     * Reset on server stop. Roster reads started by the ending session are cancelled, and their
     * generation is rotated first so one that is already running cannot publish anything afterwards.
     */
    public static void reset() {
        save();
        SESSION_GENERATION.incrementAndGet();
        for (CompletableFuture<?> prefetch : ACTIVE_PREFETCHES) {
            prefetch.cancel(true);
        }
        ACTIVE_PREFETCHES.clear();
        customTargetClass = null;
        unattackableTargetClass = null;
        mapTeamID = null;
        mapPlayerID = null;
        mapPlayerUUID = null;
        offlineFleetRosters.clear();
        mapShipID = null;
        nextPlayerID = -1;
        nextShipID = -1;
        worldData = null;
        initialized = false;
        serverTicks = 0;
    }

    /**
     * Save data to disk
     */
    public static void save() {
        if (worldData != null) {
            prepareForWorldDataSave(worldData);
            worldData.setDirty();
            LogHelper.debug("server data marked dirty for save");
        }
    }

    /**
     * Sync live server state into the given world data right before it is written to disk.
     * Running here aligns autosaves, manual saves and shutdown saves with the entity storage
     * write that follows immediately in the same level save.
     */
    static void prepareForWorldDataSave(ShinWorldData target) {
        if (!initialized || worldData == null || target != worldData) {
            return;
        }
        syncLoadedShipPositions();
        target.nextPlayerID = nextPlayerID;
        target.nextShipID = nextShipID;
        target.teamMap = mapTeamID != null ? mapTeamID : new HashMap<>();
        target.shipMap = mapShipID != null ? mapShipID : new HashMap<>();
        target.customTargetClass = customTargetClass != null ? customTargetClass : new HashMap<>();
        target.unattackableTargetClass = unattackableTargetClass != null ? unattackableTargetClass
                : new HashMap<>();
    }

    /**
     * Re-record the position of every visible loaded ship whose saved record disagrees with
     * where the ship really is. The record is otherwise refreshed by the ship's own tick, so
     * this closes the gap when the server saves without an unload boundary.
     */
    private static void syncLoadedShipPositions() {
        MinecraftServer server = getServer();
        if (server == null || mapShipID == null) {
            return;
        }
        List<BasicEntityShip> loaded = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getEntities().getAll()) {
                if (entity instanceof BasicEntityShip ship && !ship.isRemoved() && ship.getShipUID() > 0) {
                    loaded.add(ship);
                }
            }
        }
        for (BasicEntityShip ship : loaded) {
            if (ship.isRemoved()) {
                continue;
            }
            CacheDataShip record = mapShipID.get(ship.getShipUID());
            if (record == null) {
                continue;
            }
            ChunkPos recorded = new ChunkPos(new BlockPos(record.posX, record.posY, record.posZ));
            ChunkPos current = ship.chunkPosition();
            if (!record.dimension.equals(ship.level().dimension())
                    || record.entityID != ship.getId()
                    || recorded.x != current.x || recorded.z != current.z) {
                updateShipID(ship, true);
            }
        }
    }

    public static boolean isInitialized() {
        return initialized;
    }

    // ========== Server access ==========

    public static MinecraftServer getServer() {
        return ServerLifecycleHooks.getCurrentServer();
    }

    public static ServerLevel getOverworld() {
        MinecraftServer server = getServer();
        return server != null ? server.getLevel(Level.OVERWORLD) : null;
    }

    // ========== Next ID management ==========

    public static int getNextPlayerID() {
        return nextPlayerID;
    }

    public static void setNextPlayerID(int id) {
        LogHelper.debug("set next player id " + id);
        nextPlayerID = id;
        markDirty();
    }

    public static int getNextShipID() {
        return nextShipID;
    }

    public static void setNextShipID(int id) {
        LogHelper.debug("set next ship id " + id);
        nextShipID = id;
        markDirty();
    }

    private static void markDirty() {
        if (worldData != null) {
            worldData.nextPlayerID = nextPlayerID;
            worldData.nextShipID = nextShipID;
            worldData.setDirty();
        }
    }

    // ========== Team data ==========

    public static TeamData getTeamData(int tid) {
        if (tid > 0 && mapTeamID != null)
            return mapTeamID.get(tid);
        return null;
    }

    public static void setTeamData(TeamData data) {
        if (data != null && data.getTeamID() > 0 && mapTeamID != null) {
            mapTeamID.put(data.getTeamID(), data);
            markDirty();
        }
    }

    public static void removeTeamData(int tid) {
        if (tid > 0 && mapTeamID != null && mapTeamID.containsKey(tid)) {
            mapTeamID.remove(tid);
            markDirty();
        }
    }

    public static HashMap<Integer, TeamData> getAllTeamWorldData() {
        return mapTeamID;
    }

    /**
     * Create a new team for a player
     */
    public static boolean teamCreate(Player player, String tname) {
        CapaTeitoku capa = getTeitokuCapability(player);
        if (capa == null)
            return false;

        if (capa.getTeamCooldown() > 0) {
            LogHelper.diag("DIAG: team create rejected player=" + player.getGameProfile().getName()
                    + " cooldown=" + capa.getTeamCooldown());
            return false;
        }

        int pUID = capa.getPlayerUID();
        if (pUID > 0 && tname != null && tname.length() > 1 && mapTeamID != null) {
            // Creation must never replace existing registrations or their relations.
            if (mapTeamID.containsKey(pUID)) {
                authorizeTeam(player);
                return false;
            }
            if (mapTeamID.values().stream()
                    .anyMatch(team -> player.getUUID().equals(team.getTeamLeaderUUID()))) return false;
            TeamData tdata = new TeamData();
            tdata.setTeamID(pUID);
            tdata.setTeamName(tname);
            tdata.setTeamLeaderName(player.getGameProfile().getName());
            tdata.setTeamLeaderUUID(player.getUUID());
            LogHelper.debug("create team: " + pUID + " " + tname);

            setTeamData(tdata);
            capa.setTeamCooldown(ConfigHandler.teamCooldown());
            updatePlayerID(player);
            return true;
        }
        return false;
    }

    /**
     * Disband a player's team
     */
    public static boolean teamDisband(Player player) {
        if (player == null)
            return false;
        CapaTeitoku capa = getTeitokuCapability(player);
        if (capa == null || capa.getTeamCooldown() > 0) {
            if (capa != null) {
                LogHelper.diag("DIAG: team disband rejected player=" + player.getGameProfile().getName()
                        + " cooldown=" + capa.getTeamCooldown());
            }
            return false;
        }

        int pUID = capa.getPlayerUID();
        if (authorizeTeam(player)) {
            LogHelper.debug("remove team: " + pUID);
            removeTeamData(pUID);
            capa.setTeamCooldown(ConfigHandler.teamCooldown());
            updatePlayerID(player);
            return true;
        }
        return false;
    }

    /**
     * Rename a team
     */
    public static void teamRename(int tid, String tname) {
        if (tid > 0 && tname != null && tname.length() > 1 && mapTeamID != null && mapTeamID.containsKey(tid)) {
            TeamData tdata = getTeamData(tid);
            if (tdata != null) {
                tdata.setTeamName(tname);
                markDirty();
            }
        }
    }

    /**
     * Add ally: team2 as team1's ally (unilateral)
     */
    public static void teamAddAlly(int tid1, int tid2) {
        if (tid1 > 0 && tid2 > 0 && tid1 != tid2 && mapTeamID != null
                && mapTeamID.containsKey(tid1) && mapTeamID.containsKey(tid2)) {
            LogHelper.debug("add ally: " + tid1 + " add " + tid2);
            TeamData tdata = getTeamData(tid1);
            if (tdata != null) {
                tdata.addTeamAlly(tid2);
                markDirty();
            }
        }
    }

    /**
     * Remove ally: bilateral removal
     */
    public static void teamRemoveAlly(int tid1, int tid2) {
        if (tid1 > 0 && tid2 > 0 && mapTeamID != null
                && mapTeamID.containsKey(tid1) && mapTeamID.containsKey(tid2)) {
            LogHelper.debug("remove ally: " + tid1 + " and " + tid2);
            TeamData tdata1 = getTeamData(tid1);
            if (tdata1 != null)
                tdata1.removeTeamAlly(tid2);
            TeamData tdata2 = getTeamData(tid2);
            if (tdata2 != null)
                tdata2.removeTeamAlly(tid1);
            markDirty();
        }
    }

    /**
     * Ban team: bilateral ban
     */
    public static void teamAddBan(int tid1, int tid2) {
        if (tid1 > 0 && tid2 > 0 && tid1 != tid2 && mapTeamID != null
                && mapTeamID.containsKey(tid1) && mapTeamID.containsKey(tid2)) {
            LogHelper.debug("ban team: " + tid1 + " ban " + tid2);
            TeamData tdata1 = getTeamData(tid1);
            if (tdata1 != null)
                tdata1.addTeamBanned(tid2);
            TeamData tdata2 = getTeamData(tid2);
            if (tdata2 != null)
                tdata2.addTeamBanned(tid1);
            markDirty();
        }
    }

    /**
     * Unban team: unilateral unban
     */
    public static void teamRemoveBan(int tid1, int tid2) {
        if (tid1 > 0 && tid2 > 0 && mapTeamID != null
                && mapTeamID.containsKey(tid1) && mapTeamID.containsKey(tid2)) {
            LogHelper.debug("unban team: " + tid1 + " unban " + tid2);
            TeamData tdata1 = getTeamData(tid1);
            if (tdata1 != null)
                tdata1.removeTeamBanned(tid2);
            markDirty();
        }
    }

    /** Claim only legacy data tied to this player's persisted positive numeric UID. */
    public static boolean authorizeTeam(Player player) {
        CapaTeitoku capa = getTeitokuCapability(player);
        if (capa == null || capa.getPlayerUID() <= 0) return false;
        TeamData team = getTeamData(capa.getPlayerUID());
        if (team == null) return false;
        if (team.hasTeamLeaderIdentity() && !player.getUUID().equals(team.getTeamLeaderUUID())) return false;
        if (team.hasTeamLeaderIdentity() && player.getGameProfile().getName().equals(team.getTeamLeaderName())) return true;
        team.setTeamLeaderUUID(player.getUUID());
        team.setTeamLeaderName(player.getGameProfile().getName());
        markDirty();
        return true;
    }

    /** Called only by the permission-gated administrator command. No merging or overwriting. */
    public static boolean migrateLegacyTeam(int oldId, Player target) {
        TeamData old = getTeamData(oldId);
        CapaTeitoku capa = getTeitokuCapability(target);
        if (old == null || old.hasTeamLeaderIdentity() || capa == null || capa.getPlayerUID() <= 0) return false;
        int newId = capa.getPlayerUID();
        if (oldId != newId && getTeamData(newId) != null) return false;
        if (mapTeamID.values().stream().anyMatch(team -> team != old
                && target.getUUID().equals(team.getTeamLeaderUUID()))) return false;
        mapTeamID.remove(oldId);
        old.setTeamID(newId);
        old.setTeamLeaderUUID(target.getUUID());
        old.setTeamLeaderName(target.getGameProfile().getName());
        mapTeamID.put(newId, old);
        for (TeamData team : mapTeamID.values()) {
            team.getTeamAllyList().replaceAll(id -> id == oldId ? newId : id);
            team.getTeamBannedList().replaceAll(id -> id == oldId ? newId : id);
        }
        markDirty();
        MinecraftServer server = getServer();
        if (server != null) {
            for (ServerPlayer online : server.getPlayerList().getPlayers()) {
                CapaTeitoku onlineCapa = getTeitokuCapability(online);
                if (onlineCapa != null) {
                    ModNetworking.sendToPlayer(S2CGUISyncPacket.syncTeamData(onlineCapa,
                            getTeamData(onlineCapa.getPlayerUID()), mapTeamID), online);
                }
            }
        }
        return true;
    }

    // ========== Player data ==========

    public static CacheDataPlayer getPlayerWorldData(int uid) {
        if (uid > 0 && mapPlayerID != null)
            return mapPlayerID.get(uid);
        return null;
    }

    public static void setPlayerWorldData(int uid, CacheDataPlayer data) {
        if (uid > 0 && data != null && mapPlayerID != null) {
            mapPlayerID.put(uid, data);
        }
    }

    public static HashMap<Integer, CacheDataPlayer> getAllPlayerWorldData() {
        return mapPlayerID;
    }

    /**
     * Last player UID recorded for this player UUID, or 0 if none (never registered since the server started).
     */
    public static int getKnownPlayerUID(UUID uuid) {
        if (uuid == null || mapPlayerUUID == null)
            return 0;
        Integer uid = mapPlayerUUID.get(uuid);
        return uid == null ? 0 : uid;
    }

    /**
     * Update or assign player UID on login
     */
    public static void updatePlayerID(Player player) {
        LogHelper.debug("update player: " + player.getGameProfile().getName()
                + " uuid=" + player.getUUID() + " eid=" + player.getId());

        CapaTeitoku capa = getTeitokuCapability(player);
        if (capa == null)
            return;
        offlineFleetRosters.remove(player.getUUID());

        int pid = capa.getPlayerUID();

        if (pid > 0) {
            // Existing player — update cache
            LogHelper.info("update player: update uid: " + pid);
            setPlayerWorldData(pid, new CacheDataPlayer(
                    player.getId(), player.level().dimension(),
                    capa.hasTeam(), player.getX(), player.getY(), player.getZ(),
                    capa.serializeNBT()));

            // Safety: ensure nextPlayerID is ahead
            if (getNextPlayerID() <= 0 || getNextPlayerID() <= pid) {
                LogHelper.info("update player: next player UID too low, shifting +100000");
                setNextPlayerID(pid + 100000);
            }
            rememberPlayerUID(player, pid);
        } else {
            // New player — assign UID
            pid = getNextPlayerID();
            if (pid <= 0)
                pid = 100; // init value

            LogHelper.info("update player: create uid: " + pid);
            capa.setPlayerUID(pid);
            setPlayerWorldData(pid, new CacheDataPlayer(
                    player.getId(), player.level().dimension(),
                    capa.hasTeam(), player.getX(), player.getY(), player.getZ(),
                    capa.serializeNBT()));
            setNextPlayerID(pid + 1);
            rememberPlayerUID(player, pid);
        }
    }

    private static void rememberPlayerUID(Player player, int uid) {
        if (uid > 0 && mapPlayerUUID != null)
            mapPlayerUUID.put(player.getUUID(), uid);
    }

    public static void rememberOfflineFleet(UUID owner, CapaTeitoku state) {
        CapaTeitoku saved = new CapaTeitoku();
        saved.copyFrom(state);
        offlineFleetRosters.put(owner, CompletableFuture.completedFuture(Optional.of(saved)));
    }

    public static void prefetchFleetRoster(UUID owner) {
        MinecraftServer server = getServer();
        if (server == null || owner == null || server.getPlayerList().getPlayer(owner) != null) return;
        if (offlineFleetRosters.containsKey(owner)) return;
        long generation = SESSION_GENERATION.get();
        Path file = server.getWorldPath(LevelResource.PLAYER_DATA_DIR).resolve(owner + ".dat");
        CompletableFuture<Optional<CapaTeitoku>> prefetch = CompletableFuture
                .supplyAsync(() -> readOfflineFleet(file, owner), Util.ioPool())
                .thenApplyAsync(saved -> {
                    if (!isSessionCurrent(generation)) {
                        // The world that asked for this roster is gone; publishing it would leak across worlds.
                        return Optional.<CapaTeitoku>empty();
                    }
                    return saved.map(tag -> {
                        CapaTeitoku roster = new CapaTeitoku();
                        roster.deserializeNBT(tag);
                        return roster;
                    });
                }, server)
                .exceptionally(error -> {
                    LogHelper.warn("Could not prepare saved fleet for " + owner + ": " + error.getMessage());
                    return Optional.empty();
                });
        ACTIVE_PREFETCHES.add(prefetch);
        prefetch.whenComplete((roster, error) -> ACTIVE_PREFETCHES.remove(prefetch));
        if (offlineFleetRosters.putIfAbsent(owner, prefetch) != null) {
            // Another thread published a read for this owner first; keep one read per offline player.
            prefetch.cancel(true);
        }
    }

    /** Whether the server session that started a roster read still owns the published data. */
    static boolean isSessionCurrent(long generation) {
        return generation == SESSION_GENERATION.get();
    }

    /** The current server session generation, exposed so the lifecycle test can age a read. */
    static long sessionGeneration() {
        return SESSION_GENERATION.get();
    }

    /** Experience awards consult live or completed data without waiting for file reads. */
    public static CapaTeitoku getFleetRoster(UUID owner, int uid) {
        MinecraftServer server = getServer();
        if (server == null || owner == null || uid <= 0) {
            return null;
        }
        ServerPlayer player = server.getPlayerList().getPlayer(owner);
        CapaTeitoku roster = player != null ? getTeitokuCapability(player)
                : completedRoster(offlineFleetRosters.get(owner));
        return roster != null && roster.getPlayerUID() == uid ? roster : null;
    }

    /** A still-running or cancelled read has no roster; {@code getNow} would throw on the cancelled one. */
    private static CapaTeitoku completedRoster(CompletableFuture<Optional<CapaTeitoku>> saved) {
        if (saved == null || !saved.isDone() || saved.isCompletedExceptionally()) {
            return null;
        }
        return saved.getNow(Optional.empty()).orElse(null);
    }

    private static Optional<CompoundTag> readOfflineFleet(Path file, UUID owner) {
        if (!Files.isRegularFile(file)) {
            return Optional.empty();
        }
        try {
            return Optional.ofNullable(CapabilityHandler.readSavedFleet(file));
        } catch (IOException | RuntimeException error) {
            LogHelper.warn("Could not read saved fleet for " + owner + ": " + error.getMessage());
            return Optional.empty();
        }
    }

    // ========== Ship data ==========

    public static CacheDataShip getShipWorldData(int uid) {
        if (uid > 0 && mapShipID != null)
            return mapShipID.get(uid);
        return null;
    }

    public static void setShipWorldData(int uid, CacheDataShip data) {
        if (uid > 0 && data != null && mapShipID != null) {
            mapShipID.put(uid, data);
            markDirty();
        }
    }

    public static HashMap<Integer, CacheDataShip> getAllShipWorldData() {
        return mapShipID;
    }

    public static boolean removeShipData(int shipUid) {
        if (shipUid <= 0 || mapShipID == null) {
            return false;
        }
        CacheDataShip removed = mapShipID.remove(shipUid);
        if (removed != null) {
            markDirty();
            return true;
        }
        return false;
    }

    /**
     * Update or assign ship UID.
     */
    public static void updateShipID(BasicEntityShip ship) {
        updateShipID(ship, false);
    }

    /**
     * Update or assign ship UID, recording whether the position was taken at a boundary that
     * proves it matches the entity's real saved position (a chunk unload or a server save).
     */
    public static void updateShipID(BasicEntityShip ship, boolean posVerified) {
        LogHelper.debug("update ship: " + ship);

        int uid = ship.getShipUID();

        if (uid > 0) {
            // Existing ship — update cache
            LogHelper.debug("update ship: update sid " + uid + " eid: " + ship.getId()
                    + " dim: " + ship.level().dimension().location());

            CacheDataShip previous = mapShipID != null ? mapShipID.get(uid) : null;
            ship = checkShipIsDupe(ship, uid);

            CacheDataShip sdata = new CacheDataShip(
                    ship.getId(), ship.level().dimension(),
                    ship.getShipClass(), ship.isRemoved(),
                    ship.getX(), ship.getY(), ship.getZ(),
                    createShipNBTBackup(ship));
            if (ship.isAlive()) {
                sdata.clearSunkLocation();
            } else if (previous != null && previous.sunk) {
                sdata.setSunkLocation(previous.sunkDimension, previous.sunkX, previous.sunkY, previous.sunkZ);
            }
            sdata.gone = ship.isRemoved() && ship.getRemovalReason().shouldDestroy() && !sdata.sunk;
            sdata.posVerified = posVerified;

            setShipWorldData(uid, sdata);

            // Safety: ensure nextShipID is ahead
            if (getNextShipID() <= 0 || getNextShipID() <= uid) {
                LogHelper.debug("update ship: next ship id too low, shifting +100000");
                setNextShipID(uid + 100000);
            }
        } else {
            // New ship — assign UID
            uid = getNextShipID();
            if (uid <= 0)
                uid = 100; // init value

            LogHelper.debug("update ship: create sid: " + uid + " eid: " + ship.getId()
                    + " dim: " + ship.level().dimension().location());
            ship.setShipUID(uid);

            CacheDataShip sdata = new CacheDataShip(
                    ship.getId(), ship.level().dimension(),
                    ship.getShipClass(), ship.isRemoved(),
                    ship.getX(), ship.getY(), ship.getZ(),
                    createShipNBTBackup(ship));

            sdata.gone = ship.isRemoved() && ship.getRemovalReason().shouldDestroy() && !sdata.sunk;
            sdata.posVerified = posVerified;
            setShipWorldData(uid, sdata);
            setNextShipID(uid + 1);
        }
    }

    /**
     * Check for duplicate ships with the same UID — delete the older one
     */
    public static BasicEntityShip checkShipIsDupe(BasicEntityShip ship, int uid) {
        if (mapShipID == null || !mapShipID.containsKey(uid))
            return ship;

        CacheDataShip olddata = mapShipID.get(uid);

        // Try to find the old entity in the same dimension
        MinecraftServer server = getServer();
        if (server == null)
            return ship;

        ServerLevel level = server.getLevel(olddata.dimension);
        if (level == null)
            return ship;

        Entity ent = level.getEntity(olddata.entityID);

        if (ent instanceof BasicEntityShip oldShip
                && oldShip.getId() != ship.getId()
                && oldShip.getShipUID() == uid) {
            LogHelper.info("ships with same uid found: uid: " + uid);
            LogHelper.info("  ent1: eid: " + oldShip.getId() + " ticks: " + oldShip.tickCount);
            LogHelper.info("  ent2: eid: " + ship.getId() + " ticks: " + ship.tickCount);

            if (oldShip.tickCount > 200 && ship.tickCount > 200
                    && oldShip.isAlive() && ship.isAlive()) {
                if (oldShip.tickCount > ship.tickCount) {
                    LogHelper.info("  older entity: " + oldShip.getId() + " is deleted.");
                    oldShip.discard();
                } else {
                    LogHelper.info("  older entity: " + ship.getId() + " is deleted.");
                    ship.discard();
                    ship = oldShip;
                }
            }
        }

        return ship;
    }

    /**
     * Update ship owner ID from owner's capability
     */
    public static void updateShipOwnerID(BasicEntityShip ship) {
        Entity owner = ship.getOwner();

        if (owner instanceof Player player) {
            CapaTeitoku capa = getTeitokuCapability(player);
            if (capa == null) {
                return;
            }
            int pid = capa.getPlayerUID();
            LogHelper.debug("update ship: set owner id: " + pid + " on " + ship);
            ship.setPlayerUID(pid);
        } else {
            LogHelper.debug("update ship: get owner id fail, owner offline or no data: " + ship);
        }
    }

    /**
     * Atomically update both vanilla tame ownership and ShinColle's numeric
     * owner identity, then persist and synchronize the ship cache.
     */
    public static boolean changeShipOwner(BasicEntityShip ship, ServerPlayer newOwner) {
        if (ship == null || newOwner == null || !ship.isAlive()) {
            return false;
        }

        CapaTeitoku capa = getTeitokuCapability(newOwner);
        if (capa == null) {
            return false;
        }
        if (capa.getPlayerUID() <= 0) {
            updatePlayerID(newOwner);
        }
        int newUid = capa.getPlayerUID();
        if (newUid <= 0) {
            return false;
        }

        ship.tame(newOwner);
        ship.setOwnerUUID(newOwner.getUUID());
        ship.setPlayerUID(newUid);
        ship.ownerName = newOwner.getName().getString();
        updateShipID(ship);
        ship.sendSyncPacketAll();
        return true;
    }

    // ========== Custom target class ==========

    public static HashMap<Integer, String> getPlayerTargetClass(int pid) {
        if (pid > 0 && customTargetClass != null)
            return customTargetClass.get(pid);
        return null;
    }

    /**
     * Toggle (add/remove) a target class for a player. Returns true if added.
     */
    public static boolean setPlayerTargetClass(int pid, String str) {
        if (!isValidTargetClassName(str) || pid <= 0 || customTargetClass == null)
            return false;

        HashMap<Integer, String> tarList = getPlayerTargetClass(pid);

        if (tarList != null) {
            String s = tarList.get(str.hashCode());
            if (str.equals(s)) {
                tarList.remove(str.hashCode());
                markDirty();
                return false; // removed
            }
            if (s != null || tarList.size() >= MAX_CUSTOM_TARGET_CLASSES) {
                return false;
            }
            tarList.put(str.hashCode(), str);
            markDirty();
        } else {
            tarList = new HashMap<>();
            tarList.put(str.hashCode(), str);
            customTargetClass.put(pid, tarList);
            markDirty();
        }

        return true; // added
    }

    public static boolean hasPlayerTargetClass(int pid, String str) {
        HashMap<Integer, String> tarList = getPlayerTargetClass(pid);
        return tarList != null && str != null && str.equals(tarList.get(str.hashCode()));
    }

    public static boolean isValidTargetClassName(String str) {
        if (str == null || str.length() <= 1 || str.length() > MAX_TARGET_CLASS_NAME_LENGTH) {
            return false;
        }
        for (int i = 0; i < str.length(); i++) {
            char c = str.charAt(i);
            if (!Character.isJavaIdentifierPart(c) && c != '$') {
                return false;
            }
        }
        return true;
    }

    public static void setPlayerTargetClass(int pid, HashMap<Integer, String> map) {
        if (pid > 0 && customTargetClass != null) {
            HashMap<Integer, String> sanitized = new HashMap<>();
            if (map != null) {
                for (String value : map.values()) {
                    if (sanitized.size() >= MAX_CUSTOM_TARGET_CLASSES) {
                        break;
                    }
                    if (isValidTargetClassName(value)
                            && !sanitized.containsKey(value.hashCode())) {
                        sanitized.put(value.hashCode(), value);
                    }
                }
            }
            customTargetClass.put(pid, sanitized);
            markDirty();
        }
    }

    public static HashMap<Integer, HashMap<Integer, String>> getAllPlayerTargetClassList() {
        return customTargetClass;
    }

    // ========== Unattackable target class ==========

    public static HashMap<Integer, String> getUnattackableTargetClass() {
        return unattackableTargetClass;
    }

    /**
     * Toggle unattackable target. Returns true if added.
     */
    public static boolean addUnattackableTargetClass(String target) {
        if (target == null || unattackableTargetClass == null)
            return false;

        int key = target.hashCode();
        if (unattackableTargetClass.containsKey(key)) {
            unattackableTargetClass.remove(key);
            markDirty();
            return false; // removed
        } else {
            unattackableTargetClass.put(key, target);
            markDirty();
            return true; // added
        }
    }

    // ========== Player entity lookup ==========

    /**
     * Find a ServerPlayer by their ShinColle UID
     */
    public static ServerPlayer getPlayerByUID(int uid) {
        if (uid <= 0)
            return null;
        MinecraftServer server = getServer();
        if (server == null)
            return null;

        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            CapaTeitoku capa = getTeitokuCapability(player);
            if (capa != null && capa.getPlayerUID() == uid) {
                return player;
            }
        }
        return null;
    }

    /**
     * Find a BasicEntityShip by its ship UID
     */
    public static BasicEntityShip getShipByUID(int uid) {
        if (uid <= 0 || mapShipID == null)
            return null;

        CacheDataShip data = mapShipID.get(uid);
        if (data == null)
            return null;

        MinecraftServer server = getServer();
        if (server == null)
            return null;

        ServerLevel level = server.getLevel(data.dimension);
        if (level == null)
            return null;

        Entity ent = level.getEntity(data.entityID);
        if (ent instanceof BasicEntityShip ship && ship.getShipUID() == uid) {
            return ship;
        }

        return null;
    }

    // ========== Server tick ==========

    /**
     * Called every server tick
     */
    public static void onServerTick() {
        if (!initialized)
            return;

        serverTicks++;
        if (serverTicks > 23999)
            serverTicks = 0;

        // Auto-save every 6000 ticks (~5 minutes)
        if (serverTicks % 6000 == 0) {
            save();
        }
        if (serverTicks > RADAR_START_TICK && serverTicks % ConfigHandler.radarUpdate() == 0) {
            syncRadarShipLists();
        }
    }

    private static void syncRadarShipLists() {
        MinecraftServer server = getServer();
        if (server == null || mapShipID == null)
            return;
        List<ServerPlayer> online = server.getPlayerList().getPlayers();
        if (online.isEmpty())
            return;

        Map<Integer, ServerPlayer> byUid = new HashMap<>();
        for (ServerPlayer player : online) {
            CapaTeitoku capa = getTeitokuCapability(player);
            if (capa != null && capa.getPlayerUID() > 0) {
                byUid.put(capa.getPlayerUID(), player);
            }
        }

        Map<Integer, List<Integer>> lists = collectRadarShipIds(server, byUid);
        lists.forEach((uid, ids) -> ModNetworking.sendToPlayer(
                S2CGUISyncPacket.syncIntList(S2CGUISyncPacket.SyncGUI_ShipList, ids), byUid.get(uid)));
    }

    /** Collect loaded ships for each online admiral, retaining empty lists to clear stale radar entries. */
    public static Map<Integer, List<Integer>> collectRadarShipIds(
            MinecraftServer server, Map<Integer, ServerPlayer> byUid) {
        Map<Integer, List<Integer>> lists = new HashMap<>();
        byUid.keySet().forEach(uid -> lists.put(uid, new ArrayList<>()));
        if (server == null || mapShipID == null || byUid.isEmpty())
            return lists;

        for (Map.Entry<Integer, CacheDataShip> entry : mapShipID.entrySet()) {
            CacheDataShip data = entry.getValue();
            if (data == null || data.dimension == null)
                continue;
            ServerLevel level = server.getLevel(data.dimension);
            if (level == null)
                continue;
            Entity entity = level.getEntity(data.entityID);
            if (!(entity instanceof BasicEntityShip ship) || ship.getShipUID() != entry.getKey())
                continue;
            int ownerUid = ship.getPlayerUID();
            ServerPlayer owner = byUid.get(ownerUid);
            if (owner == null || owner.level().dimension() != ship.level().dimension())
                continue;
            lists.get(ownerUid).add(data.entityID);
        }
        return lists;
    }

    // ========== Utility ==========

    /**
     * Get CapaTeitoku from player, or null
     */
    public static CapaTeitoku getTeitokuCapability(Player player) {
        if (player == null)
            return null;
        return player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
    }

    /**
     * Check if a player is an operator
     */
    public static boolean checkOP(Player player) {
        if (player instanceof ServerPlayer sp) {
            return sp.hasPermissions(2);
        }
        return false;
    }

    /**
     * Create a full NBT backup of the ship entity for recovery purposes.
     * Saves all entity data including attributes, inventory, and state.
     *
     * @param ship the ship entity to back up
     * @return CompoundTag containing the full entity NBT, or empty tag on failure
     */
    private static CompoundTag createShipNBTBackup(BasicEntityShip ship) {
        try {
            CompoundTag nbt = new CompoundTag();
            ship.saveWithoutId(nbt);
            return nbt;
        } catch (Exception e) {
            LogHelper.info("ship NBT backup failed for sid " + ship.getShipUID() + ": " + e);
            return new CompoundTag();
        }
    }
}
