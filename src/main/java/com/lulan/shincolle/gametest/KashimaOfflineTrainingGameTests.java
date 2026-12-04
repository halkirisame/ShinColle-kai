package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipInnateTraitsGate;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.entity.GenericShipEntity;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.shipdata.GenericShipSpawner;
import com.lulan.shincolle.shipdata.ShipDefinitionId;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.List;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KashimaOfflineTrainingGameTests {
    private KashimaOfflineTrainingGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200)
    public static void loadingKashimaPrefetchesOfflineFleet(GameTestHelper helper) {
        var origin = new Vec3(2.5, 2, 2.5);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            var level = helper.getLevel();
            var entities = GameTestEntities.open(helper);
            UUID owner = UUID.randomUUID();
            int ownerUid = 829_163;
            var kashima = entities.add((GenericShipEntity) GenericShipSpawner.create(level,
                    ShipDefinitionId.parse("shincolle_kai:kashima"), false, null));
            var ally = entities.add(ModEntities.DESTROYER_HIBIKI.get().create(level));
            for (var ship : List.of(kashima, ally)) {
                ship.setOwnerUUID(owner);
                ship.setTame(true);
                ship.setPlayerUID(ownerUid);
                ship.moveTo(helper.absoluteVec(origin));
                // The prefetch may finish after both ships have ticked, so they need fuel and no goals.
                ship.setStateMinor(ID.M.NumGrudge, 100_000);
                GameTestEntities.removeAllGoalsEachTick(helper, ship);
                ship.setNoGravity(true);
                ServerDataManager.updateShipID(ship);
            }
            var roster = new CapaTeitoku();
            roster.setPlayerUID(ownerUid);
            roster.setTeamMember(0, 0, kashima.getShipUID());
            roster.setTeamMember(0, 1, ally.getShipUID());
            var player = new CompoundTag();
            var capabilities = new CompoundTag();
            capabilities.put(Reference.MOD_ID + ":teitoku", roster.serializeNBT());
            player.put("ForgeCaps", capabilities);
            var server = level.getServer();
            var directory = server.getWorldPath(LevelResource.PLAYER_DATA_DIR);
            var file = directory.resolve(owner + ".dat");
            try {
                Files.createDirectories(directory);
                NbtIo.writeCompressed(player, file.toFile());
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
            GameTestEntities.onCompletion(helper, () -> {
                try {
                    Files.deleteIfExists(file);
                } catch (IOException error) {
                    throw new UncheckedIOException(error);
                }
            }, "offline Kashima roster fixture");

            helper.assertTrue(server.getPlayerList().getPlayer(owner) == null && level.addFreshEntity(ally),
                    "The owner must be offline with a loaded fleet member");
            helper.assertTrue(ServerDataManager.getFleetRoster(owner, ownerUid) == null
                            && !ShipInnateTraitsGate.trainingSupported(ally),
                    "Experience lookup must not read the offline save before Kashima is loaded");
            helper.assertTrue(level.addFreshEntity(kashima), "Kashima must enter the level and prefetch the roster");
            helper.startSequence()
                    .thenWaitUntil(() -> helper.assertTrue(ShipInnateTraitsGate.trainingSupported(ally),
                            "Waiting for the offline fleet prefetch"))
                    .thenExecute(() -> {
                        roster.setTeamMember(0, 0, 0);
                        ServerDataManager.rememberOfflineFleet(owner, roster);
                        helper.assertTrue(!ShipInnateTraitsGate.trainingSupported(ally),
                                "A newer logout roster must replace a prefetched file");
                    })
                    .thenSucceed();
        }, origin);
    }
}
