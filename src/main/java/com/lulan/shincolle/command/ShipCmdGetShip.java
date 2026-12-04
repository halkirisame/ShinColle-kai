package com.lulan.shincolle.command;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ShipSummonHandler;
import com.lulan.shincolle.item.FleetCompassItem;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.ChunkPos;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Command: /ship <list|get|del> [page/uid]
 * <p>
 * Subcommands:
 * /ship list [page] - Lists saved ships (own ships at level 0, all ships at OP level 2)
 * /ship get <uid> - Teleports a ship by its UID to the player (OP level 2)
 * /ship del <uid> - Deletes a ship cache entry by UID (OP level 2)
 */
public class ShipCmdGetShip {

    private static final int SHIPS_PER_PAGE = 8;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("ship")
                .then(Commands.literal("roster")
                        .executes(ctx -> FleetCompassItem.showRoster(ctx.getSource().getPlayerOrException(), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(ctx -> FleetCompassItem.showRoster(ctx.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(ctx, "page")))))
                .then(Commands.literal("recall")
                        .then(Commands.argument("uid", IntegerArgumentType.integer(1))
                                .executes(ctx -> FleetCompassItem.recall(ctx.getSource().getPlayerOrException(),
                                        IntegerArgumentType.getInteger(ctx, "uid")))))
                // /ship list [page]
                .then(Commands.literal("list")
                        .executes(ctx -> executeList(ctx.getSource(), 1))
                        .then(Commands.argument("page", IntegerArgumentType.integer(1))
                                .executes(ctx -> executeList(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx,
                                                "page")))))
                // /ship get <uid> (requires OP)
                .then(Commands.literal("get")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("uid", IntegerArgumentType.integer(0))
                                .executes(ctx -> executeGet(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx,
                                                "uid")))))
                // /ship del <uid> (requires OP)
                .then(Commands.literal("del")
                        .requires(s -> s.hasPermission(2))
                        .then(Commands.argument("uid", IntegerArgumentType.integer(0))
                                .executes(ctx -> executeDel(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx,
                                                "uid"))))));
    }

    private static int executeList(CommandSourceStack source, int page) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (CommandSyntaxException e) {
            source.sendFailure(Component.literal("[ShinColle] This command must be run by a player."));
            return 0;
        }

        boolean op = source.hasPermission(2);
        Map<Integer, CacheDataShip> allShipData = ServerDataManager.getAllShipWorldData();
        if (allShipData == null) {
            source.sendFailure(Component.literal("[ShinColle] Ship data is not available."));
            return 0;
        }
        List<Map.Entry<Integer, CacheDataShip>> ships = allShipData.entrySet().stream()
                .filter(entry -> entry.getValue() != null && !entry.getValue().gone
                        && (op || ShipSummonHandler.ownedBy(player, entry.getValue(),
                        listShip(source, entry.getKey()))))
                .sorted(Map.Entry.comparingByKey()).toList();

        int totalShips = ships.size();
        int totalPages = Math.max(1, (totalShips + SHIPS_PER_PAGE - 1) / SHIPS_PER_PAGE);

        if (page > totalPages) {
            page = totalPages;
        }

        source.sendSuccess(() -> Component.literal(
                "[ShinColle] === Ship List ==="), false);

        int startIndex = (page - 1) * SHIPS_PER_PAGE;
        int endIndex = Math.min(startIndex + SHIPS_PER_PAGE, totalShips);

        for (int i = startIndex; i < endIndex; i++) {
            var entry = ships.get(i);
            CacheDataShip record = entry.getValue();
            BasicEntityShip ship = listShip(source, entry.getKey());
            boolean active = ship != null && ship.isAlive();
            String level = "?";
            if (ship != null) {
                level = Integer.toString(ship.getLevel());
            } else if (record.entityNBT != null && record.entityNBT.contains("StateMinor", Tag.TAG_INT_ARRAY)) {
                int[] minor = record.entityNBT.getIntArray("StateMinor");
                if (minor.length > ID.M.ShipLevel) level = Integer.toString(minor[ID.M.ShipLevel]);
            }
            boolean sunk = record.sunk;
            String dimension = (active ? ship.level().dimension()
                    : sunk ? record.sunkDimension : record.dimension).location().toString();
            BlockPos position = active ? ship.blockPosition() : sunk
                    ? new BlockPos(record.sunkX, record.sunkY, record.sunkZ)
                    : new BlockPos(record.posX, record.posY, record.posZ);
            MutableComponent row = Component.literal(String.format(
                    "  UID:%d / Class:%d / Lv:%s / %s / %d, %d, %d / ",
                    entry.getKey(), record.classID, level, dimension, position.getX(), position.getY(), position.getZ()))
                    .append(Component.translatable("chat.shincolle_kai.roster."
                            + (active ? "active" : sunk ? "sunk" : "unloaded")));
            if (op) row.append(" / Owner:" + (record.entityNBT == null ? "" : record.entityNBT.getString("OwnerName")));
            source.sendSuccess(() -> row, false);
        }

        final int finalPage = page;
        source.sendSuccess(() -> Component.literal(
                        String.format("[ShinColle] Page %d of %d (%d ships total)",
                                finalPage, totalPages, totalShips)),
                false);

        return 1;
    }

    private static BasicEntityShip listShip(CommandSourceStack source, int uid) {
        BasicEntityShip ship = ServerDataManager.getShipByUID(uid);
        if (ship == null) ship = findLoadedShip(source.getServer().getAllLevels(), uid);
        return ship;
    }

    private static int executeGet(CommandSourceStack source, int uid) {
        ServerPlayer player;
        try {
            player = source.getPlayerOrException();
        } catch (CommandSyntaxException e) {
            source.sendFailure(Component.literal("[ShinColle] This command must be run by a player."));
            return 0;
        }

        // Try cache lookup first
        BasicEntityShip ship = ServerDataManager.getShipByUID(uid);

        // Fallback: search all loaded levels
        if (ship == null) {
            ship = findLoadedShip(source.getServer().getAllLevels(), uid);
        }

        if (ship != null) {
            if (!ship.teleportForCommand(player.serverLevel(), player.position())) {
                source.sendFailure(Component.literal("[ShinColle] Could not teleport ship with UID " + uid + "."));
                return 0;
            }
            final int shipClass = ship.getShipClass();
            source.sendSuccess(() -> Component.literal(
                            "[ShinColle] Teleported ship UID " + uid + " (class " + shipClass + ") to your position."),
                    false);
            return 1;
        }

        CacheDataShip record = ServerDataManager.getShipWorldData(uid);
        if (record == null) {
            source.sendFailure(Component.literal(
                    "[ShinColle] No saved ship with UID " + uid + "."));
            return 0;
        }
        if (!record.dimension.equals(player.level().dimension())) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship is in another dimension."));
            return 0;
        }
        if (player.distanceToSqr(record.posX, record.posY, record.posZ) >= 4096D) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship is too far away (must be under 64 blocks)."));
            return 0;
        }
        if (record.sunk || record.gone) {
            source.sendFailure(Component.literal(record.sunk
                    ? "[ShinColle] Saved ship is sunk." : "[ShinColle] Saved ship is gone."));
            return 0;
        }
        if (!record.posVerified) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship's position is not verified yet."));
            return 0;
        }
        if (record.entityNBT == null || !record.entityNBT.hasUUID("UUID")) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship has no usable backup."));
            return 0;
        }
        ListTag pos = record.entityNBT.getList("Pos", Tag.TAG_DOUBLE);
        if (pos.size() != 3 || !Double.isFinite(pos.getDouble(0))
                || !Double.isFinite(pos.getDouble(1)) || !Double.isFinite(pos.getDouble(2))) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship has no usable position."));
            return 0;
        }
        ChunkPos chunk = new ChunkPos(BlockPos.containing(pos.getDouble(0), pos.getDouble(1), pos.getDouble(2)));
        ChunkPos recordedChunk = new ChunkPos(new BlockPos(record.posX, record.posY, record.posZ));
        if (!chunk.equals(recordedChunk)) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship position does not match its backup."));
            return 0;
        }
        if (!player.serverLevel().areEntitiesLoaded(chunk.toLong())) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship's entities are not loaded yet."));
            return 0;
        }
        UUID backupUUID = record.entityNBT.getUUID("UUID");
        for (ServerLevel level : source.getServer().getAllLevels()) {
            for (Entity entity : level.getEntities().getAll()) {
                if (entity.getUUID().equals(backupUUID)) {
                    source.sendFailure(Component.literal("[ShinColle] Saved ship is already loaded."));
                    return 0;
                }
            }
        }
        EntityType<?> type = ShipSpawnEgg.getEntityTypeForClass(record.classID);
        Entity restored = type == null ? null : type.create(player.serverLevel());
        if (!(restored instanceof BasicEntityShip recovered)) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship has an unknown class."));
            return 0;
        }
        try {
            recovered.load(record.entityNBT.copy());
        } catch (RuntimeException failure) {
            source.sendFailure(Component.literal("[ShinColle] Could not read saved ship backup."));
            return 0;
        }
        if (recovered.getShipUID() != uid) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship backup has a different UID."));
            return 0;
        }
        if (!recovered.getUUID().equals(backupUUID)) {
            source.sendFailure(Component.literal("[ShinColle] Saved ship backup has a different UUID."));
            return 0;
        }
        recovered.moveTo(player.getX(), player.getY() + 0.5D, player.getZ());
        if (!player.serverLevel().addFreshEntity(recovered)) {
            source.sendFailure(Component.literal("[ShinColle] Could not restore saved ship (duplicate UUID)."));
            return 0;
        }
        ServerDataManager.updateShipID(recovered);
        source.sendSuccess(() -> Component.literal("[ShinColle] Restored ship UID " + uid + " to your position."), false);
        return 1;
    }

    private static BasicEntityShip findLoadedShip(Iterable<ServerLevel> levels, int uid) {
        for (ServerLevel level : levels) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof BasicEntityShip ship && ship.getShipUID() == uid) {
                    return ship;
                }
            }
        }
        return null;
    }

    private static int executeDel(CommandSourceStack source, int uid) {
        if (ServerDataManager.removeShipData(uid)) {
            source.sendSuccess(() -> Component.literal(
                            "[ShinColle] Removed ship cache entry for UID " + uid
                                    + ". (Entity not killed)"),
                    false);
            return 1;
        } else {
            source.sendFailure(Component.literal(
                    "[ShinColle] No ship cache entry found for UID " + uid + "."));
            return 0;
        }
    }
}
