package com.lulan.shincolle.gametest;

import com.lulan.shincolle.command.ShipCmdGetShip;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Runs a ship through real chunk saving, unloading and reloading: the record must follow the
 * ship at the unload boundary, an old position must not restore a duplicate, and a later
 * dimension transfer must leave exactly one ship in every dimension.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipCmdGetLifecycleGameTests {
    private static final TicketType<UUID> CHUNK_TICKET =
            TicketType.create("ship_cmd_get_lifecycle", UUID::compareTo);
    private static final Vec3 A = new Vec3(-524_288.5D, 200D, -524_288.5D);
    private static final Vec3 B = A.add(128D, 0D, 0D);
    private static final int UID = 894_080;
    private static final int WAIT_LIMIT = 550;

    private ShipCmdGetLifecycleGameTests() {
    }

    @GameTest(templateNamespace = "minecraft", template = "empty",
            batch = "isolated_ship_get_lifecycle", timeoutTicks = 1600)
    public static void realChunkUnloadUpdatesVerifiedPositionAndRefusesStaleRestore(GameTestHelper helper) {
        new Rig(helper);
    }

    private static final class Rig {
        final GameTestHelper helper;
        final GameTestEntities entities;
        final ShipSummonGameTests.CapturingOwner owner;
        final ServerLevel level;
        final ChunkPos chunkA = new ChunkPos(BlockPos.containing(A));
        final ChunkPos chunkB = new ChunkPos(BlockPos.containing(B));
        final UUID holderA = UUID.randomUUID();
        final UUID holderB = UUID.randomUUID();
        BasicEntityShip ship;
        UUID identity;
        ServerLevel nether;
        Vec3 netherAt;
        ChunkPos netherChunk;
        boolean netherForced;
        int stage;
        long stageAt;

        Rig(GameTestHelper helper) {
            this.helper = helper;
            this.entities = GameTestEntities.open(helper);
            this.owner = ShipSummonGameTests.owner(helper);
            this.level = helper.getLevel();
            GameTestEntities.onCompletion(helper, this::close, "ship get lifecycle fixture");
            this.stageAt = level.getServer().getTickCount();
            helper.onEachTick(this::tick);
        }

        void tick() {
            long now = level.getServer().getTickCount();
            switch (stage) {
                case 0 -> {
                    level.getChunkSource().addRegionTicket(CHUNK_TICKET, chunkA, 2, holderA);
                    loadAround(chunkA);
                    stage = 1;
                }
                case 1 -> {
                    if (!level.isPositionEntityTicking(BlockPos.containing(A))) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "A chunk never started ticking");
                        return;
                    }
                    ship = entities.allowTravel(ModEntities.DESTROYER_I.get().create(level));
                    prepare(ship);
                    helper.assertTrue(level.addFreshEntity(ship), "ship fixture must enter the level");
                    ship.updateShipCacheData(true);
                    identity = ship.getUUID();
                    CacheDataShip record = ServerDataManager.getShipWorldData(UID);
                    helper.assertTrue(record != null && !record.posVerified
                                    && chunkOf(record).equals(chunkA),
                            "initial registration must record A without a verified position");
                    level.getChunkSource().addRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
                    loadAround(chunkB);
                    stage = 2;
                    stageAt = now;
                }
                case 2 -> {
                    if (!level.isPositionEntityTicking(BlockPos.containing(B))) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "B chunk never started ticking");
                        return;
                    }
                    ship.moveTo(B.x, B.y, B.z);
                    helper.assertTrue(ship.chunkPosition().equals(chunkB) && level.getEntity(identity) == ship,
                            "fixture must move the ship into B");
                    CacheDataShip record = ServerDataManager.getShipWorldData(UID);
                    helper.assertTrue(chunkOf(record).equals(chunkA) && !record.posVerified,
                            "the record must still describe A before the real unload");
                    level.getChunkSource().removeRegionTicket(CHUNK_TICKET, chunkA, 2, holderA);
                    level.getChunkSource().removeRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
                    stage = 3;
                    stageAt = now;
                }
                case 3 -> {
                    if (level.hasChunk(chunkB.x, chunkB.z)) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "B chunk did not really unload");
                        return;
                    }
                    helper.assertTrue(ship.isRemoved()
                                    && ship.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK,
                            "fixture did not save and remove the real chunk entity");
                    CacheDataShip record = ServerDataManager.getShipWorldData(UID);
                    helper.assertTrue(record.dimension.equals(level.dimension())
                                    && chunkOf(record).equals(chunkB) && record.posVerified,
                            "the real unload must sync the record to B and verify the position");
                    owner.moveTo(A.x, A.y, A.z);
                    CommandDispatcher<CommandSourceStack> commands = commands();
                    owner.messages.clear();
                    boolean refused;
                    try {
                        refused = commands.execute("ship get " + UID,
                                        owner.createCommandSourceStack().withPermission(2)) == 0
                                && owner.messages.stream().anyMatch(
                                        message -> message.getString().contains("too far"))
                                && level.getEntity(identity) == null;
                    } catch (CommandSyntaxException failure) {
                        refused = false;
                    }
                    helper.assertTrue(refused,
                            "a restore from the old position A must be refused and create nothing");
                    level.getChunkSource().addRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
                    loadAround(chunkB);
                    stage = 4;
                    stageAt = now;
                }
                case 4 -> {
                    Entity loaded = level.getEntity(identity);
                    if (!(loaded instanceof BasicEntityShip restored)) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "B chunk never reloaded the ship");
                        return;
                    }
                    entities.allowTravel(restored);
                    GameTestEntities.removeAllGoalsEachTick(helper, restored);
                    helper.assertTrue(restored.getShipUID() == UID && countShips(identity) == 1,
                            "reloading B must restore the one original ship");
                    nether = level.getServer().getLevel(Level.NETHER);
                    helper.assertTrue(nether != null, "Nether fixture must be available");
                    netherAt = new Vec3(100.5D, 200D, 100.5D);
                    netherChunk = new ChunkPos(BlockPos.containing(netherAt));
                    netherForced = nether.setChunkForced(netherChunk.x, netherChunk.z, true);
                    nether.getChunk(netherChunk.x, netherChunk.z);
                    stage = 5;
                    stageAt = now;
                }
                case 5 -> {
                    if (!nether.isPositionEntityTicking(BlockPos.containing(netherAt))) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "Nether chunk never started ticking");
                        return;
                    }
                    BasicEntityShip restored = (BasicEntityShip) level.getEntity(identity);
                    helper.assertTrue(restored != null && restored.teleportForCommand(nether, netherAt),
                            "the reloaded ship must transfer to the Nether");
                    Entity moved = nether.getEntity(identity);
                    helper.assertTrue(moved instanceof BasicEntityShip && countShips(identity) == 1,
                            "a dimension transfer must leave exactly one ship in all dimensions");
                    entities.allowTravel((BasicEntityShip) moved);
                    GameTestEntities.removeAllGoalsEachTick(helper, (BasicEntityShip) moved);
                    level.getChunkSource().removeRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
                    stage = 6;
                    stageAt = now;
                }
                case 6 -> {
                    if (level.hasChunk(chunkB.x, chunkB.z)) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "B chunk did not unload again");
                        return;
                    }
                    level.getChunkSource().addRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
                    loadAround(chunkB);
                    stage = 7;
                    stageAt = now;
                }
                case 7 -> {
                    if (!level.hasChunk(chunkB.x, chunkB.z)) {
                        helper.assertTrue(now - stageAt < WAIT_LIMIT, "B chunk never reloaded");
                        return;
                    }
                    if (now - stageAt < 20) {
                        return;
                    }
                    helper.assertTrue(countShips(identity) == 1 && level.getEntity(identity) == null,
                            "reloading B after the transfer must not restore a stale ship");
                    helper.succeed();
                }
                default -> throw new IllegalStateException("stage " + stage);
            }
        }

        void prepare(BasicEntityShip target) {
            target.moveTo(A.x, A.y, A.z);
            target.setOwnerUUID(owner.getUUID());
            target.setShipUID(UID);
            var capa = ServerDataManager.getTeitokuCapability(owner);
            helper.assertTrue(capa != null, "fixture owner must have admiral data");
            target.setPlayerUID(capa.getPlayerUID());
            target.setStateMinor(ID.M.NumGrudge, 10_000);
            target.setStateFlag(ID.F.NoFuel, false);
            target.setInvulnerable(true);
            target.setNoGravity(true);
            target.setPersistenceRequired();
            target.setStateMinor(ID.M.LevelChunkLoader, 0);
            target.clearChunkLoader();
            GameTestEntities.removeAllGoalsEachTick(helper, target);
        }

        void loadAround(ChunkPos chunk) {
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) {
                    level.getChunk(chunk.x + x, chunk.z + z);
                }
            }
        }

        ChunkPos chunkOf(CacheDataShip record) {
            return new ChunkPos(new BlockPos(record.posX, record.posY, record.posZ));
        }

        int countShips(UUID uuid) {
            int count = 0;
            for (ServerLevel candidate : level.getServer().getAllLevels()) {
                for (Entity entity : candidate.getEntities().getAll()) {
                    if (entity.getUUID().equals(uuid)) {
                        count++;
                    }
                }
            }
            return count;
        }

        void close() {
            level.getChunkSource().removeRegionTicket(CHUNK_TICKET, chunkA, 2, holderA);
            level.getChunkSource().removeRegionTicket(CHUNK_TICKET, chunkB, 2, holderB);
            if (netherForced && nether != null && netherChunk != null) {
                nether.setChunkForced(netherChunk.x, netherChunk.z, false);
            }
            entities.close();
            ServerDataManager.removeShipData(UID);
        }
    }

    private static CommandDispatcher<CommandSourceStack> commands() {
        var commands = new CommandDispatcher<CommandSourceStack>();
        ShipCmdGetShip.register(commands);
        return commands;
    }
}
