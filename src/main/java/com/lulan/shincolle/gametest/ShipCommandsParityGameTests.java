package com.lulan.shincolle.gametest;

import com.lulan.shincolle.command.ShipCmdClearDrop;
import com.lulan.shincolle.command.ShipCmdGetShip;
import com.lulan.shincolle.command.ShipCmdKill;
import com.lulan.shincolle.command.ShipCmdShipAttrs;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.server.ShinWorldData;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipCommandsParityGameTests {
    private static final Vec3 AT = new Vec3(2, 3, 2);
    private static final TicketType<UUID> FIXTURE_TICKET =
            TicketType.create("ship_commands_parity_fixture", UUID::compareTo);

    private ShipCommandsParityGameTests() { }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void killSelectsFactionAndAllHeights(GameTestHelper helper) {
        whenTicking(helper, () -> verifyKill(helper));
    }

    private static void verifyKill(GameTestHelper helper) throws Exception {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            Vec3 at = helper.absoluteVec(AT);
            at = new Vec3(at.x, 100D, at.z);
            var owner = ShipSummonGameTests.owner(helper);
            var friendly = entities.add(ModEntities.DESTROYER_SHIMAKAZE.get().create(helper.getLevel()));
            var high = entities.add(ModEntities.DESTROYER_SHIMAKAZE.get().create(helper.getLevel()));
            var low = entities.add(ModEntities.DESTROYER_SHIMAKAZE.get().create(helper.getLevel()));
            int uid = 894_001;
            for (BasicEntityShip ship : List.of(friendly, high, low)) {
                prepare(ship, owner.getUUID(), uid++, at);
                helper.assertTrue(helper.getLevel().addFreshEntity(ship), "friendly fixture must enter level");
            }
            high.setPos(at.x, at.y + 100D, at.z);
            low.setPos(at.x, at.y - 100D, at.z);
            BasicEntityShip other = ship(helper, entities, owner.getUUID(), 894_004, at.add(1, 0, 0));
            var hostile = entities.add(ModEntities.DESTROYER_SHIMAKAZE_MOB.get().create(helper.getLevel()));
            hostile.moveTo(at);
            helper.assertTrue(helper.getLevel().addFreshEntity(hostile)
                    && hostile.getShipClass() == friendly.getShipClass()
                    && other.getShipClass() != friendly.getShipClass(), "fixture must distinguish class and faction");
            var commands = commands();
            var source = helper.getLevel().getServer().createCommandSourceStack().withPosition(at);
            helper.assertTrue(commands.execute("shipkill " + friendly.getShipClass() + " 64", source) == 3
                    && friendly.isRemoved() && high.isRemoved() && low.isRemoved()
                    && !hostile.isRemoved() && !other.isRemoved(), "default must remove only friendly class at all heights");
            helper.assertTrue(commands.execute("shipkill " + hostile.getShipClass() + " 64 hostile", source) == 1
                    && hostile.isRemoved() && !other.isRemoved(), "hostile must remove only hostile class");
            helper.succeed();
        } finally {
            clean(894_001, 894_004);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void attrsPreservesEveryOmittedBonus(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                owner.moveTo(helper.absoluteVec(AT));
                BasicEntityShip ship = ship(helper, entities, owner.getUUID(), 894_010,
                        owner.position().add(0, 0, 4));
                Vec3 aim = ship.position().add(0, ship.getBbHeight() * 0.5D, 0).subtract(owner.getEyePosition());
                owner.setYRot(0);
                owner.setXRot((float) -Math.toDegrees(Math.atan2(aim.y, aim.z)));
                byte[] original = {10, 11, 12, 13, 14, 15};
                ship.getAttrs().setAttrsBonus(original.clone());
                var commands = commands();
                var source = owner.createCommandSourceStack().withPermission(2);
                helper.assertTrue(commands.execute("shipattrs 20", source) == 1 && ship.getLevel() == 20
                        && Arrays.equals(original, ship.getAttrs().getAttrsBonus()), "level-only must retain all bonuses");
                for (int count = 1; count <= 6; count++) {
                    String command = "shipattrs 20";
                    for (int i = 0; i < count; i++) command += " " + (5 + i);
                    helper.assertTrue(commands.execute(command, source) == 1, "partial bonus command must succeed");
                    for (int i = 0; i < 6; i++) {
                        helper.assertTrue(ship.getAttrs().getAttrsBonus(i) == (i < count ? 5 + i : original[i]),
                                "only supplied bonus prefix may change");
                    }
                }
                helper.assertTrue(owner.messages.get(owner.messages.size() - 1).getString()
                        .contains("HP=5 ATK=6 DEF=7 SPD=8 MOV=9 HIT=10"), "success must report effective bonuses");
                helper.succeed();
            } catch (Exception failure) {
                helper.assertTrue(false, "Attribute command failed: " + failure);
            } finally {
                clean(894_010, 894_010);
            }
        }, AT, AT.add(0, 0, 4));
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void clearDropKeepsOrdinaryItemsAndCoversAllHeights(GameTestHelper helper) {
        whenTicking(helper, () -> verifyClearDrop(helper));
    }

    private static void verifyClearDrop(GameTestHelper helper) throws Exception {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            Vec3 at = helper.absoluteVec(AT);
            BasicEntityItem special = entities.add(ModEntities.BASIC_ENTITY_ITEM.get().create(helper.getLevel()));
            special.setEntityItemStack(new ItemStack(Items.DIAMOND));
            special.moveTo(at.x, 250D, at.z);
            ItemEntity ordinary = entities.add(new ItemEntity(helper.getLevel(), at.x, at.y, at.z,
                    new ItemStack(Items.DIAMOND)));
            helper.assertTrue(helper.getLevel().addFreshEntity(special)
                    && helper.getLevel().addFreshEntity(ordinary), "both drop types must enter level");
            helper.assertTrue(commands().execute("shipcleardrop",
                    helper.getLevel().getServer().createCommandSourceStack().withPosition(at)) == 1
                    && special.isRemoved() && !ordinary.isRemoved(), "only special drops at every height may be removed");
            helper.succeed();
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void listUsesSavedRecordsOwnershipAndEightShipPages(GameTestHelper helper) {
        whenTicking(helper, () -> verifyList(helper));
    }

    private static void verifyList(GameTestHelper helper) throws Exception {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            var owner = ShipSummonGameTests.owner(helper);
            BasicEntityShip live = ship(helper, entities, owner.getUUID(), 894_020, helper.absoluteVec(AT));
            live.setShipLevel(27, false);
            ServerDataManager.updateShipID(live);
            CacheDataShip record = ServerDataManager.getShipWorldData(894_020);
            record.entityNBT.putUUID("Owner", UUID.randomUUID());
            record.entityNBT.putString("OwnerName", "saved_owner");
            for (int uid = 894_021; uid <= 894_029; uid++) {
                CacheDataShip saved = record(owner.getUUID(), helper.absoluteVec(AT));
                saved.dimension = Level.NETHER;
                saved.isDead = true;
                ServerDataManager.setShipWorldData(uid, saved);
            }
            ServerDataManager.getShipWorldData(894_021).entityNBT.remove("StateMinor");
            ServerDataManager.getShipWorldData(894_022).setSunkLocation(Level.END, -4, 50, 7);
            ServerDataManager.getShipWorldData(894_029).gone = true;
            CacheDataShip foreign = record(UUID.randomUUID(), helper.absoluteVec(AT));
            foreign.entityNBT.putString("OwnerName", "foreign_owner");
            ServerDataManager.setShipWorldData(894_030, foreign);
            BasicEntityShip transferred = ship(helper, entities, UUID.randomUUID(), 894_031,
                    helper.absoluteVec(AT.add(1, 0, 0)));
            ServerDataManager.getShipWorldData(894_031).entityNBT.putUUID("Owner", owner.getUUID());
            helper.assertTrue(!owner.getUUID().equals(transferred.getOwnerUUID()),
                    "live foreign owner must disagree with snapshot");
            var commands = commands();
            var source = owner.createCommandSourceStack().withPermission(0);
            commands.execute("ship list", source);
            var first = rows(owner.messages);
            helper.assertTrue(first.size() == 8 && first.get(0).contains("UID:894020")
                    && first.get(0).contains("Lv:27") && first.get(0).contains("Active")
                    && first.get(1).contains("Lv:?") && first.get(1).contains("minecraft:the_nether")
                    && first.get(1).contains("Unloaded") && first.get(2).contains("minecraft:the_end")
                    && first.get(2).contains("-4, 50, 7") && first.get(2).contains("Sunk"),
                    "saved/live level, location, state and UID sorting must be correct: " + first);
            helper.assertTrue(first.stream().noneMatch(row -> row.contains("Owner:")), "non-OP must not show owners");
            owner.messages.clear();
            commands.execute("ship list 2", source);
            helper.assertTrue(rows(owner.messages).size() == 1
                    && rows(owner.messages).get(0).contains("UID:894028"), "second page must exclude gone/foreign records");
            owner.messages.clear();
            int pages = (ServerDataManager.getAllShipWorldData().size() + 7) / 8;
            for (int page = 1; page <= pages; page++) commands.execute("ship list " + page, source.withPermission(2));
            var all = rows(owner.messages);
            helper.assertTrue(all.stream().anyMatch(row -> row.contains("UID:894030") && row.contains("foreign_owner"))
                    && all.stream().anyMatch(row -> row.contains("UID:894020") && row.contains("saved_owner"))
                    && all.stream().noneMatch(row -> row.contains("UID:894029")), "OP must show all owners but not gone");
            helper.succeed();
        } finally {
            clean(894_020, 894_031);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void getRestoresAbsentUnloadedRecordWithSameUidAndUuid(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                owner.moveTo(helper.absoluteVec(AT));
                BasicEntityShip old = ship(helper, entities, owner.getUUID(), 894_040, owner.position().add(4, 0, 0));
                UUID uuid = old.getUUID();
                old.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
                CacheDataShip record = ServerDataManager.getShipWorldData(894_040);
                // This is a backup identity check, not the real unload boundary: a direct
                // remove(UNLOADED_TO_CHUNK) does not pass the F1/F2 position boundary, so the
                // recorded position is marked verified here by hand. The real boundary is
                // exercised by ShipCmdGetLifecycleGameTests.
                record.posVerified = true;
                helper.assertTrue(record.isDead && !record.sunk && !record.gone
                        && helper.getLevel().getEntity(uuid) == null
                        && helper.getLevel().areEntitiesLoaded(old.chunkPosition().toLong()), "absence fixture must be loaded");
                var commands = commands();
                commands.execute("ship list", owner.createCommandSourceStack().withPermission(0));
                helper.assertTrue(rows(owner.messages).size() == 1 && rows(owner.messages).get(0).contains("Unloaded"),
                        "actual chunk-unload removal must not be shown as sunk");
                helper.assertTrue(commands.execute("ship get 894040",
                        owner.createCommandSourceStack().withPermission(2)) == 1, "absent backup must restore");
                Entity restored = helper.getLevel().getEntity(uuid);
                helper.assertTrue(restored instanceof BasicEntityShip, "same UUID must be registered");
                BasicEntityShip ship = entities.add((BasicEntityShip) restored);
                helper.assertTrue(ship.getShipUID() == 894_040 && ship.getOwnerUUID().equals(owner.getUUID())
                        && ship.position().equals(owner.position().add(0, 0.5D, 0))
                        && ServerDataManager.getShipByUID(894_040) == ship
                        && java.util.stream.StreamSupport.stream(helper.getLevel().getAllEntities().spliterator(), false)
                                .filter(entity -> entity instanceof BasicEntityShip s && s.getShipUID() == 894_040)
                                .count() == 1, "restore must preserve identity, update cache, and add exactly one ship");
                helper.succeed();
            } catch (Exception failure) {
                helper.assertTrue(false, "Restore command failed: " + failure);
            } finally {
                clean(894_040, 894_040);
            }
        }, AT, AT.add(4, 0, 0));
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void getRefusesUnsafeBackupsWithoutLoadingEntities(GameTestHelper helper) {
        whenTicking(helper, () -> verifyRefusals(helper));
    }

    private static void verifyRefusals(GameTestHelper helper) throws Exception {
        var owner = ShipSummonGameTests.owner(helper);
        owner.moveTo(helper.absoluteVec(AT));
        CacheDataShip record = record(owner.getUUID(), owner.position());
        ServerDataManager.setShipWorldData(894_050, record);
        var source = owner.createCommandSourceStack().withPermission(2);
        var commands = commands();
        try {
            record.dimension = Level.NETHER;
            assertRefusal(helper, commands, source, owner, 894_050, "another dimension");
            record.dimension = helper.getLevel().dimension();
            record.posX += 65;
            assertRefusal(helper, commands, source, owner, 894_050, "too far");
            record.posX -= 65;
            Vec3 original = owner.position();
            owner.moveTo(record.posX - 64D, record.posY, record.posZ);
            assertRefusal(helper, commands, owner.createCommandSourceStack().withPermission(2), owner, 894_050,
                    "too far");
            owner.moveTo(original);
            record.sunk = true;
            assertRefusal(helper, commands, source, owner, 894_050, "sunk");
            record.sunk = false;
            record.gone = true;
            assertRefusal(helper, commands, source, owner, 894_050, "gone");
            record.gone = false;
            owner.moveTo(-20_000_000D, 100, -20_000_000D);
            record.posX = -20_000_001;
            record.posY = 100;
            record.posZ = -20_000_001;
            ListTag position = new ListTag();
            for (double value : new double[]{-20_000_000.5D, 100D, -20_000_000.5D}) position.add(DoubleTag.valueOf(value));
            record.entityNBT.put("Pos", position);
            ChunkPos chunk = new ChunkPos(-1_250_001, -1_250_001);
            helper.assertTrue(!helper.getLevel().areEntitiesLoaded(chunk.toLong()), "negative boundary fixture must be unloaded");
            assertRefusal(helper, commands, owner.createCommandSourceStack().withPermission(2), owner, 894_050,
                    "not loaded");
            helper.assertTrue(!helper.getLevel().areEntitiesLoaded(chunk.toLong())
                    && helper.getLevel().getEntity(record.entityNBT.getUUID("UUID")) == null,
                    "get must not load or recreate an unobserved ship");
            helper.succeed();
        } finally {
            clean(894_050, 894_050);
        }
    }

    private static void assertRefusal(GameTestHelper helper, CommandDispatcher<CommandSourceStack> commands,
                                      CommandSourceStack source, ShipSummonGameTests.CapturingOwner owner,
                                      int uid, String reason) throws Exception {
        owner.messages.clear();
        helper.assertTrue(commands.execute("ship get " + uid, source) == 0
                && owner.messages.stream().anyMatch(message -> message.getString().contains(reason)),
                "must reject backup with reason " + reason);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void getRefusesBackupBeforePositionIsVerified(GameTestHelper helper) {
        whenTicking(helper, () -> {
            var owner = ShipSummonGameTests.owner(helper);
            owner.moveTo(helper.absoluteVec(AT));
            CacheDataShip record = record(owner.getUUID(), owner.position());
            record.posVerified = false;
            ServerDataManager.setShipWorldData(894_051, record);
            try {
                assertRefusal(helper, commands(), owner.createCommandSourceStack().withPermission(2), owner, 894_051,
                        "not verified");
                helper.succeed();
            } finally {
                clean(894_051, 894_051);
            }
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void getRefusesBackupWhenRecordedChunkDiffers(GameTestHelper helper) {
        whenTicking(helper, () -> {
            var owner = ShipSummonGameTests.owner(helper);
            owner.moveTo(helper.absoluteVec(AT));
            CacheDataShip record = record(owner.getUUID(), owner.position());
            ChunkPos backupChunk = new ChunkPos(owner.blockPosition());
            record.posX = (backupChunk.x + 1) * 16;
            record.posZ = backupChunk.getMinBlockZ();
            record.posY = Mth.floor(owner.getY());
            ListTag position = new ListTag();
            for (double value : new double[]{owner.getX(), owner.getY(), owner.getZ()}) {
                position.add(DoubleTag.valueOf(value));
            }
            record.entityNBT.put("Pos", position);
            ServerDataManager.setShipWorldData(894_052, record);
            try {
                assertRefusal(helper, commands(), owner.createCommandSourceStack().withPermission(2), owner, 894_052,
                        "does not match");
                helper.succeed();
            } finally {
                clean(894_052, 894_052);
            }
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity", timeoutTicks = 400)
    public static void getRefusesBackupWhenUuidIsLoadedElsewhere(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "Nether fixture must be available");
        Vec3 netherAt = new Vec3(100.5D, 200D, 100.5D);
        ChunkPos netherChunk = new ChunkPos(BlockPos.containing(netherAt));
        UUID holder = UUID.randomUUID();
        nether.getChunkSource().addRegionTicket(FIXTURE_TICKET, netherChunk, 2, holder);
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                nether.getChunk(netherChunk.x + x, netherChunk.z + z);
            }
        }
        GameTestEntities.onCompletion(helper,
                () -> nether.getChunkSource().removeRegionTicket(FIXTURE_TICKET, netherChunk, 2, holder),
                "release the Nether fixture chunk");
        int[] ticks = {0};
        helper.onEachTick(() -> {
            ticks[0]++;
            if (ticks[0] < 5) {
                return;
            }
            if (!nether.isPositionEntityTicking(BlockPos.containing(netherAt))) {
                helper.assertTrue(ticks[0] < 200, "Nether chunk never started ticking");
                return;
            }
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                owner.moveTo(helper.absoluteVec(AT));
                UUID uuid = UUID.randomUUID();
                ItemEntity duplicate = entities.allowTravel(new ItemEntity(nether, netherAt.x, netherAt.y,
                        netherAt.z, new ItemStack(Items.DIAMOND)));
                duplicate.setUUID(uuid);
                helper.assertTrue(nether.addFreshEntity(duplicate), "duplicate UUID fixture must enter the Nether");
                CacheDataShip record = record(owner.getUUID(), owner.position());
                record.entityNBT.putUUID("UUID", uuid);
                ListTag position = new ListTag();
                for (double value : new double[]{owner.getX(), owner.getY(), owner.getZ()}) {
                    position.add(DoubleTag.valueOf(value));
                }
                record.entityNBT.put("Pos", position);
                ServerDataManager.setShipWorldData(894_053, record);
                try {
                    assertRefusal(helper, commands(), owner.createCommandSourceStack().withPermission(2),
                            owner, 894_053, "already loaded");
                } finally {
                    ServerDataManager.removeShipData(894_053);
                }
            } catch (Exception failure) {
                helper.assertTrue(false, "Duplicate UUID refusal failed: " + failure);
            }
            helper.succeed();
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void saveSyncsMovedLoadedShipAndMarksPositionVerified(GameTestHelper helper) {
        whenTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                BasicEntityShip ship = ship(helper, entities, owner.getUUID(), 894_054, helper.absoluteVec(AT));
                CacheDataShip before = ServerDataManager.getShipWorldData(894_054);
                helper.assertTrue(!before.posVerified, "initial registration must not verify the position");
                ChunkPos start = ship.chunkPosition();
                ship.moveTo((start.x + 1) * 16 + 8, ship.getY(), start.z * 16 + 8);
                helper.assertTrue(ship.chunkPosition().x == start.x + 1, "fixture must move to another chunk");
                ServerDataManager.save();
                CacheDataShip after = ServerDataManager.getShipWorldData(894_054);
                helper.assertTrue(after.posVerified && new ChunkPos(
                                new BlockPos(after.posX, after.posY, after.posZ)).equals(ship.chunkPosition()),
                        "save boundary must record the moved position as verified");
                helper.succeed();
            } finally {
                clean(894_054, 894_054);
            }
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void posVerifiedSurvivesSaveAndOldWorldDataDefaultsFalse(GameTestHelper helper) {
        CacheDataShip record = record(ShipSummonGameTests.owner(helper).getUUID(), helper.absoluteVec(AT));
        ServerDataManager.setShipWorldData(894_055, record);
        try {
            ShinWorldData data = helper.getLevel().getDataStorage().computeIfAbsent(
                    ShinWorldData::load, ShinWorldData::new, ShinWorldData.SAVE_ID);
            CompoundTag saved = data.save(new CompoundTag());
            helper.assertTrue(savedShip(saved, 894_055).getBoolean("sPosVerified"), "Save lost posVerified");
            CompoundTag roundTrip = ShinWorldData.load(saved.copy()).save(new CompoundTag());
            helper.assertTrue(savedShip(roundTrip, 894_055).getBoolean("sPosVerified"),
                    "Round trip lost posVerified");
            savedShip(saved, 894_055).remove("sPosVerified");
            CompoundTag old = ShinWorldData.load(saved).save(new CompoundTag());
            helper.assertTrue(!savedShip(old, 894_055).getBoolean("sPosVerified"),
                    "Old save did not default posVerified to false");
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(894_055);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void worldDataDiskSaveSyncsMovedShipWithoutExplicitManagerSave(GameTestHelper helper) {
        whenTicking(helper, () -> {
            Path tempFile = Files.createTempFile("shincolle_world_data_", ".dat");
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                BasicEntityShip ship = ship(helper, entities, owner.getUUID(), 894_056, helper.absoluteVec(AT));
                ChunkPos start = ship.chunkPosition();
                ship.moveTo((start.x + 1) * 16 + 8, ship.getY(), start.z * 16 + 8);
                helper.assertTrue(ship.chunkPosition().x == start.x + 1, "fixture must move to another chunk");
                ShinWorldData data = helper.getLevel().getDataStorage().computeIfAbsent(
                        ShinWorldData::load, ShinWorldData::new, ShinWorldData.SAVE_ID);
                data.setDirty(false);
                data.save(tempFile.toFile());
                CompoundTag disk = NbtIo.readCompressed(tempFile.toFile());
                CompoundTag reloaded = ShinWorldData.load(disk.getCompound("data")).save(new CompoundTag());
                CompoundTag persisted = savedShip(reloaded, 894_056);
                int[] savedPos = persisted.getIntArray("sPOS");
                helper.assertTrue(persisted.getBoolean("sPosVerified")
                                && savedPos.length >= 3
                                && new ChunkPos(new BlockPos(savedPos[0], savedPos[1], savedPos[2]))
                                        .equals(ship.chunkPosition()),
                        "disk save must sync and persist the moved ship position as verified");
                helper.succeed();
            } finally {
                Files.deleteIfExists(tempFile);
                clean(894_056, 894_056);
            }
        });
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "ship_commands_parity")
    public static void syncLoadedShipPositionsSkipsShipDiscardedDuringDupeCheck(GameTestHelper helper) {
        whenTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var owner = ShipSummonGameTests.owner(helper);
                BasicEntityShip newer = ship(helper, entities, owner.getUUID(), 894_057, helper.absoluteVec(AT));
                BasicEntityShip older = ship(helper, entities, owner.getUUID(), 894_057,
                        helper.absoluteVec(AT.add(1, 0, 0)));
                newer.tickCount = 250;
                older.tickCount = 300;
                ServerDataManager.updateShipID(older, false);
                ServerDataManager.save();
                CacheDataShip after = ServerDataManager.getShipWorldData(894_057);
                helper.assertTrue(older.isRemoved() && !newer.isRemoved(),
                        "duplicate check must discard the older ship and keep the newer one");
                helper.assertTrue(after != null && !after.gone && after.entityID == newer.getId(),
                        "discarded duplicate must not overwrite the surviving ship record");
                helper.succeed();
            } finally {
                clean(894_057, 894_057);
            }
        });
    }

    @FunctionalInterface
    private interface CheckedAction {
        void run() throws Exception;
    }

    private static void whenTicking(GameTestHelper helper, CheckedAction action) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try {
                action.run();
            } catch (Exception failure) {
                helper.assertTrue(false, "Command verification failed: " + failure);
            }
        }, AT);
    }

    private static List<String> rows(List<Component> messages) {
        return messages.stream().map(Component::getString).filter(text -> text.startsWith("  UID:")).toList();
    }

    private static CacheDataShip record(UUID owner, Vec3 position) {
        CompoundTag nbt = new CompoundTag();
        nbt.putUUID("UUID", UUID.randomUUID());
        nbt.putUUID("Owner", owner);
        nbt.putString("OwnerName", "saved_owner");
        nbt.putIntArray("StateMinor", new int[]{20});
        CacheDataShip record = new CacheDataShip(-1, Level.OVERWORLD, 0, false,
                position.x, position.y, position.z, nbt);
        // Fixture records stand for a position already seen at a save or unload boundary unless
        // a test clears the flag to model an old world.
        record.posVerified = true;
        return record;
    }

    private static CompoundTag savedShip(CompoundTag root, int uid) {
        ListTag list = root.getList("shipData", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            if (list.getCompound(i).getInt("sUID") == uid) {
                return list.getCompound(i);
            }
        }
        throw new GameTestAssertException("Saved ship missing");
    }

    private static BasicEntityShip ship(GameTestHelper helper, GameTestEntities entities, UUID owner, int uid, Vec3 at) {
        BasicEntityShip ship = entities.add(ModEntities.DESTROYER_I.get().create(helper.getLevel()));
        prepare(ship, owner, uid, at);
        helper.assertTrue(helper.getLevel().addFreshEntity(ship), "ship fixture must enter level");
        ServerDataManager.updateShipID(ship);
        return ship;
    }

    private static void prepare(BasicEntityShip ship, UUID owner, int uid, Vec3 at) {
        ship.setShipUID(uid);
        ship.setOwnerUUID(owner);
        ship.setStateMinor(ID.M.NumGrudge, 10_000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setNoGravity(true);
        ship.moveTo(at);
    }

    private static void clean(int first, int last) {
        for (int uid = first; uid <= last; uid++) ServerDataManager.removeShipData(uid);
    }

    private static CommandDispatcher<CommandSourceStack> commands() {
        var commands = new CommandDispatcher<CommandSourceStack>();
        ShipCmdKill.register(commands);
        ShipCmdShipAttrs.register(commands);
        ShipCmdClearDrop.register(commands);
        ShipCmdGetShip.register(commands);
        return commands;
    }
}
