package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.handler.RecallLoadObservation;
import com.lulan.shincolle.handler.ShipSummonHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipSummonLoadGameTests {
    private static final TicketType<UUID> PREPARE = TicketType.create("ship_summon_test", UUID::compareTo);

    private ShipSummonLoadGameTests() { }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void realNegativeBoundaryUnloadIsRestoredAndDuplicateRequestIsPending(GameTestHelper helper) {
        new Rig(helper, 0, Ending.ARRIVE);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void completedAbsentLoadMarksGoneAndReleasesTicket(GameTestHelper helper) {
        new Rig(helper, 1, Ending.ABSENT);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void changedRecordLocationDoesNotBecomeGone(GameTestHelper helper) {
        new Rig(helper, 2, Ending.MOVED_RECORD);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void ownershipTransferDuringLoadRefusesWithoutChangingCommand(GameTestHelper helper) {
        new Rig(helper, 3, Ending.TRANSFER);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void shipDeathDuringLoadRefusesBeforeMoving(GameTestHelper helper) {
        new Rig(helper, 10, Ending.SHIP_DEATH);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_reload", timeoutTicks = 1000)
    public static void disabledReloadThenEnabledRejectsLateRegistration(GameTestHelper helper) {
        new Rig(helper, 4, Ending.OFF_ON);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void ownerLogoutRejectsLateRegistrationWithoutNotification(GameTestHelper helper) {
        new Rig(helper, 5, Ending.LOGOUT);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void ownerDeathRejectsLateRegistrationWithoutNotification(GameTestHelper helper) {
        new Rig(helper, 6, Ending.OWNER_DEATH);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void ownerDimensionChangeUsesCurrentDestination(GameTestHelper helper) {
        new Rig(helper, 7, Ending.OWNER_DIMENSION);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_loading", timeoutTicks = 1000)
    public static void netherUnloadedShipArrivesOnceInOverworldWithSameIdentity(GameTestHelper helper) {
        new Rig(helper, 8, Ending.NETHER_SOURCE);
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_expiry", timeoutTicks = 2200)
    public static void loadBudgetExpiryForgetsKeyAndAllowsNewRequest(GameTestHelper helper) {
        new Rig(helper, 9, Ending.EXPIRE);
    }

    private enum Ending { ARRIVE, ABSENT, MOVED_RECORD, TRANSFER, OFF_ON, LOGOUT, OWNER_DEATH,
        OWNER_DIMENSION, NETHER_SOURCE, EXPIRE, SHIP_DEATH }

    private static final class Rig {
        final GameTestHelper helper;
        final Ending ending;
        final GameTestEntities entities;
        final ShipSummonGameTests.CapturingOwner owner;
        final ServerLevel source;
        final Vec3 point;
        final ChunkPos chunk;
        final UUID holder = UUID.randomUUID();
        final int uid;
        final List<BasicEntityShip> delayed = new ArrayList<>();
        final boolean oldTeleport = ConfigHandler.canTeleport();
        BasicEntityShip original;
        UUID identity;
        Consumer<EntityJoinLevelEvent> listener;
        AutoCloseable barrier;
        RecallLoadObservation.CompletionProbe probe;
        long createdAt = -1;
        long requestedAt = -1;
        long releasedAt = -1;
        int messagesAtCancel;
        boolean released;
        boolean mutated;

        Rig(GameTestHelper helper, int lane, Ending ending) {
            this.helper = helper;
            this.ending = ending;
            entities = GameTestEntities.open(helper);
            owner = ShipSummonGameTests.owner(helper);
            source = ending == Ending.NETHER_SOURCE ? helper.getLevel().getServer().getLevel(Level.NETHER) : helper.getLevel();
            helper.assertTrue(source != null, "Source level missing");
            point = new Vec3(-262_144D - lane * 1024D - 16.5D, 200D, -262_144.5D);
            chunk = new ChunkPos(BlockPos.containing(point));
            uid = 892_000 + lane;
            source.getChunkSource().addRegionTicket(PREPARE, chunk, 2, holder);
            for (int x = -2; x <= 2; x++) {
                for (int z = -2; z <= 2; z++) source.getChunk(chunk.x + x, chunk.z + z);
            }
            FollowRecallGameTests.attachCompletion(helper, this::close);
            helper.onEachTick(this::tick);
        }

        void tick() {
            long now = helper.getLevel().getServer().getTickCount();
            if (original == null) {
                if (!source.isPositionEntityTicking(BlockPos.containing(point))) return;
                original = entities.allowTravel(entities.add(ModEntities.DESTROYER_I.get().create(source)));
                original.moveTo(point);
                original.setOwnerUUID(owner.getUUID());
                original.setShipUID(uid);
                original.setStateMinor(ID.M.NumGrudge, 10_000);
                original.setStateFlag(ID.F.NoFuel, false);
                original.setInvulnerable(true);
                original.setNoGravity(true);
                original.setPersistenceRequired();
                GameTestEntities.removeAllGoalsEachTick(helper, original);
                helper.assertTrue(source.addFreshEntity(original), "Could not create unloaded source");
                identity = original.getUUID();
                original.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                        new CommandStateOp.Apply(new ShipCommand.GuardPosition(
                                ShipCommandStateAdapter.handle(original).dimension(),
                                new CommandPos(original.blockPosition().getX(), 200, original.blockPosition().getZ()), false)));
                original.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                        new CommandStateOp.Apply(new ShipCommand.SetSitting(true)));
                ServerDataManager.updateShipID(original);
                helper.assertTrue(new ChunkPos(new BlockPos(ServerDataManager.getShipWorldData(uid).posX, 200,
                        ServerDataManager.getShipWorldData(uid).posZ)).equals(chunk), "Negative boundary cache chunk differs");
                createdAt = now;
                source.getChunkSource().removeRegionTicket(PREPARE, chunk, 2, holder);
                return;
            }
            if (requestedAt < 0) {
                if (source.hasChunk(chunk.x, chunk.z)) {
                    helper.assertTrue(now - createdAt < 550, "Source chunk did not really unload");
                    return;
                }
                helper.assertTrue(original.isRemoved() && original.getRemovalReason() == Entity.RemovalReason.UNLOADED_TO_CHUNK
                        && source.getEntity(identity) == null && !ServerDataManager.getShipWorldData(uid).gone,
                        "Fixture did not save and remove real chunk entity");
                probe = RecallLoadObservation.probeCompletionForTest(source, chunk);
                boolean holdRegistration = ending != Ending.ARRIVE && ending != Ending.NETHER_SOURCE
                        && ending != Ending.ABSENT && ending != Ending.MOVED_RECORD;
                if (holdRegistration) barrier = RecallLoadObservation.holdCompletionForTest(source, chunk);
                listener = event -> {
                    if (event.getLevel() != source || !event.loadedFromDisk()
                            || !(event.getEntity() instanceof BasicEntityShip ship) || !ship.getUUID().equals(identity)) return;
                    if (ending == Ending.ARRIVE || ending == Ending.NETHER_SOURCE) {
                        GameTestEntities.removeAllGoalsEachTick(helper, ship);
                        return;
                    }
                    if (!released) {
                        event.setCanceled(true);
                        delayed.add(ship);
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(listener);
                requestedAt = now;
                ShipSummonHandler.request(owner, List.of(uid), ShipSummonHandler.Source.COMPASS);
                helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 1, "Load did not acquire lease");
                ShipSummonHandler.request(owner, List.of(uid), ShipSummonHandler.Source.COMPASS);
                ShipSummonGameTests.assertReason(helper, owner, "pending");
                if (ending == Ending.MOVED_RECORD) ServerDataManager.getShipWorldData(uid).posX += 32;
                return;
            }
            if (ending == Ending.ABSENT || ending == Ending.MOVED_RECORD) {
                if (!probe.completed()) return;
                helper.assertTrue(!delayed.isEmpty(), "Disk entity was not rejected");
                helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0, "Absent load kept lease");
                helper.assertTrue(ServerDataManager.getShipWorldData(uid).gone == (ending == Ending.ABSENT),
                        "Absent completion changed wrong record");
                ShipSummonGameTests.assertReason(helper, owner, ending == Ending.ABSENT ? "gone" : "load_failed");
                helper.succeed();
                return;
            }
            if (!mutated && !delayed.isEmpty() && source.isPositionEntityTicking(BlockPos.containing(point))) {
                mutated = true;
                BasicEntityShip late = delayed.get(0);
                helper.assertTrue(late.isOrderedToSit() && late.getCommandState().movement() instanceof MovementOrder.GuardPosition,
                        "Restored fixture did not retain sitting guard: " + late.getCommandState());
                if (ending == Ending.TRANSFER) {
                    var other = new ShipSummonGameTests.CapturingOwner(source);
                    helper.assertTrue(ServerDataManager.changeShipOwner(late, other), "Transfer fixture failed");
                } else if (ending == Ending.SHIP_DEATH) {
                    late.setHealth(0F);
                } else if (ending == Ending.OFF_ON) {
                    ConfigHandler.COMMON.canTeleport.set(false);
                    ShipSummonHandler.onConfigReload();
                    ConfigHandler.COMMON.canTeleport.set(true);
                    helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0, "OFF reload kept lease");
                } else if (ending == Ending.LOGOUT) {
                    ShipSummonHandler.onLogout(new PlayerEvent.PlayerLoggedOutEvent(owner));
                } else if (ending == Ending.OWNER_DEATH) {
                    owner.setHealth(0F);
                } else if (ending == Ending.OWNER_DIMENSION) {
                    ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
                    owner.setServerLevel(nether);
                    owner.moveTo(helper.absoluteVec(new Vec3(3.5D, 200D, 3.5D)));
                    nether.getChunk(owner.blockPosition());
                }
                messagesAtCancel = owner.messages.size();
                if (ending != Ending.EXPIRE) release(now);
            }
            if (ending == Ending.EXPIRE && !released && now - requestedAt >= 1201) {
                helper.assertTrue(!delayed.isEmpty(), "Expiry fixture never restored disk entity");
                helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0, "Expired load retained lease");
                ShipSummonGameTests.assertReason(helper, owner, "load_failed");
                ShipSummonHandler.request(owner, List.of(uid), ShipSummonHandler.Source.COMPASS);
                helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 1, "Expired UID stayed pending");
                release(now);
            }
            Entity found = owner.serverLevel().getEntity(identity);
            if (ending == Ending.ARRIVE || ending == Ending.NETHER_SOURCE || ending == Ending.OWNER_DIMENSION
                    || ending == Ending.EXPIRE) {
                if (!(found instanceof BasicEntityShip ship) || ship.distanceToSqr(owner) > 9D) return;
                helper.assertTrue(ship != original && ship.getShipUID() == uid && owner.getUUID().equals(ship.getOwnerUUID())
                        && !ship.isOrderedToSit() && ship.getCommandState().movement() instanceof MovementOrder.Follow,
                        "Restoration changed identity or did not apply follow");
                helper.assertTrue(ServerDataManager.getShipWorldData(uid).dimension.equals(owner.level().dimension())
                        && ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0, "Arrival retained source dimension or ticket");
                long count = 0;
                for (ServerLevel level : helper.getLevel().getServer().getAllLevels()) {
                    for (Entity entity : level.getAllEntities()) {
                        if (entity instanceof BasicEntityShip candidate && candidate.getShipUID() == uid) count++;
                    }
                }
                helper.assertTrue(count == 1, "Restoration duplicated UID");
                helper.succeed();
            } else if (released && now - releasedAt >= 5) {
                BasicEntityShip late = (BasicEntityShip) source.getEntity(identity);
                helper.assertTrue(late != null && late.position().distanceToSqr(point) < 0.01D
                        && (ending == Ending.SHIP_DEATH || late.isOrderedToSit()
                                && late.getCommandState().movement() instanceof MovementOrder.GuardPosition),
                        "Refused or cancelled late registration moved or changed ship: " + late
                                + (late == null ? "" : ", " + late.getCommandState()));
                helper.assertTrue(ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0, "Cancellation kept lease");
                if (ending == Ending.TRANSFER) ShipSummonGameTests.assertReason(helper, owner, "not_owned");
                else if (ending == Ending.SHIP_DEATH) ShipSummonGameTests.assertReason(helper, owner, "not_found");
                else helper.assertTrue(owner.messages.size() == messagesAtCancel, "Cancellation notified owner");
                helper.succeed();
            }
        }

        void release(long now) {
            released = true;
            releasedAt = now;
            // The product releases its own lease on cancellation. The test, not that cancelled request,
            // must keep a late registration accessible, just as a player returning to this chunk would.
            source.getChunkSource().addRegionTicket(PREPARE, chunk, 2, holder);
            closeBarrier();
            for (BasicEntityShip ship : delayed) {
                GameTestEntities.removeAllGoalsEachTick(helper, ship);
                helper.assertTrue(source.addFreshEntity(ship), "Delayed entity did not register");
            }
        }

        void closeBarrier() {
            if (barrier == null) return;
            try {
                barrier.close();
                barrier = null;
            } catch (Exception error) {
                throw new IllegalStateException(error);
            }
        }

        void close() {
            if (listener != null) MinecraftForge.EVENT_BUS.unregister(listener);
            closeBarrier();
            if (probe != null) probe.close();
            ShipSummonHandler.onLogout(new PlayerEvent.PlayerLoggedOutEvent(owner));
            for (BasicEntityShip ship : delayed) {
                if (source.getEntity(ship.getUUID()) == null && !ship.isRemoved()) {
                    source.addFreshEntity(ship);
                    ship.discard();
                }
            }
            if (identity != null) {
                for (ServerLevel level : helper.getLevel().getServer().getAllLevels()) {
                    Entity ship = level.getEntity(identity);
                    if (ship != null) ship.discard();
                }
            }
            source.getChunkSource().removeRegionTicket(PREPARE, chunk, 2, holder);
            entities.close();
            ServerDataManager.removeShipData(uid);
            if (ending == Ending.OFF_ON) ConfigHandler.COMMON.canTeleport.set(oldTeleport);
        }
    }
}
