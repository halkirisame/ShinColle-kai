package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.command.ShipCommandStateAdapter;
import com.lulan.shincolle.ai.domain.command.CommandIssuer;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.CommandStateOp;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.command.ShipCmdGetShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.handler.ShipSummonHandler;
import com.lulan.shincolle.handler.ShipFollowRecallHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.FleetCompassItem;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.server.ShinWorldData;
import com.lulan.shincolle.server.CacheDataShip;
import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityTravelToDimensionEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.ArrayList;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipSummonGameTests {
    private ShipSummonGameTests() { }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void ownerSummonClearsGuardAndSittingAndUpdatesFleetSid(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            FakePlayer owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_001);
            var capa = ServerDataManager.getTeitokuCapability(owner);
            capa.setTeamMember(0, 0, ship.getShipUID());
            capa.setTeamSID(0, 0, -1);
            ShipSummonHandler.request(owner, List.of(ship.getShipUID()), ShipSummonHandler.Source.COMPASS);
            helper.assertTrue(ship.distanceToSqr(owner) <= 9D, "Summoned ship did not arrive");
            helper.assertTrue(ship.getCommandState().movement() instanceof MovementOrder.Follow
                    && !ship.isOrderedToSit(), "Summon retained guard or sitting");
            helper.assertTrue(capa.getTeamSID(0, 0) == ship.getId(), "Summon did not reconnect fleet SID");
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_001);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", timeoutTicks = 100)
    public static void ownerSummonLeavesBoatBehindAfterPassengerTicks(GameTestHelper helper) {
        GameTestEntities entities = GameTestEntities.open(helper);
        FakePlayer owner = owner(helper);
        BasicEntityShip ship = ship(helper, entities, owner, 891_002);
        Boat boat = entities.add(new Boat(helper.getLevel(), ship.getX(), ship.getY(), ship.getZ()));
        boat.setNoGravity(true);
        helper.assertTrue(helper.getLevel().addFreshEntity(boat) && ship.startRiding(boat, true),
                "Fixture did not mount boat");
        Vec3 before = boat.position();
        ShipSummonHandler.request(owner, List.of(ship.getShipUID()), ShipSummonHandler.Source.COMPASS);
        helper.assertTrue(!ship.isPassenger() && ship.distanceToSqr(owner) <= 9D,
                "Summon did not dismount and move ship");
        helper.runAtTickTime(45, () -> {
            helper.assertTrue(!ship.isPassenger() && ship.distanceToSqr(owner) <= 9D,
                    "Passenger ticks returned ship to boat");
            helper.assertTrue(boat.position().distanceToSqr(before) < 0.01D, "Summon moved boat");
            helper.succeed();
        });
        FollowRecallGameTests.attachCompletion(helper, () -> ServerDataManager.removeShipData(891_002));
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void goneDistinguishesDiscardFromUnloadAndDeath(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            FakePlayer owner = owner(helper);
            BasicEntityShip unloaded = ship(helper, entities, owner, 891_003);
            unloaded.remove(Entity.RemovalReason.UNLOADED_TO_CHUNK);
            helper.assertTrue(!ServerDataManager.getShipWorldData(891_003).gone,
                    "Unload marked ship gone");
            BasicEntityShip discarded = ship(helper, entities, owner, 891_004);
            discarded.discard();
            helper.assertTrue(ServerDataManager.getShipWorldData(891_004).gone,
                    "Discard did not mark living ship gone");
            BasicEntityShip dead = ship(helper, entities, owner, 891_005);
            dead.die(helper.getLevel().damageSources().genericKill());
            dead.discard();
            var record = ServerDataManager.getShipWorldData(891_005);
            helper.assertTrue(record.sunk && !record.gone, "Death was classified as gone");
            helper.succeed();
        } finally {
            for (int uid = 891_003; uid <= 891_005; uid++) ServerDataManager.removeShipData(uid);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void goneSurvivesSaveAndOldWorldDataDefaultsFalse(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = ship(helper, entities, owner(helper), 891_006);
            ship.discard();
            ShinWorldData data = helper.getLevel().getDataStorage().computeIfAbsent(
                    ShinWorldData::load, ShinWorldData::new, ShinWorldData.SAVE_ID);
            CompoundTag saved = data.save(new CompoundTag());
            helper.assertTrue(savedShip(saved, 891_006).getBoolean("sGone"), "Save lost gone");
            CompoundTag restored = ShinWorldData.load(saved.copy()).save(new CompoundTag());
            helper.assertTrue(savedShip(restored, 891_006).getBoolean("sGone"), "Round trip lost gone");
            savedShip(saved, 891_006).remove("sGone");
            CompoundTag old = ShinWorldData.load(saved).save(new CompoundTag());
            helper.assertTrue(!savedShip(old, 891_006).getBoolean("sGone"), "Old save did not default gone to false");
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_006);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void compassCommandsRequireInventoryItemAndRunAtPermissionZero(GameTestHelper helper) throws Exception {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            CapturingOwner owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_007);
            CommandDispatcher<CommandSourceStack> commands = new CommandDispatcher<>();
            ShipCmdGetShip.register(commands);
            CommandSourceStack source = owner.createCommandSourceStack().withPermission(0);
            Vec3 before = ship.position();
            helper.assertTrue(commands.execute("ship recall 891007", source) == 0
                    && ship.position().equals(before), "Recall did not require compass");
            owner.getInventory().setItem(10, new ItemStack(ModItems.FLEET_COMPASS.get()));
            helper.assertTrue(commands.execute("ship recall 891007", source) == 1
                    && ship.distanceToSqr(owner) <= 9D, "Inventory compass did not authorize recall");
            helper.assertTrue(commands.execute("ship roster 1", source) == 1, "Level zero roster was refused");
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_007);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void renamedCompassAloneAuthorizesRosterAndRecallInInventoryAndHands(GameTestHelper helper) throws Exception {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            CapturingOwner owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_014);
            CommandDispatcher<CommandSourceStack> commands = new CommandDispatcher<>();
            ShipCmdGetShip.register(commands);
            CommandSourceStack source = owner.createCommandSourceStack().withPermission(0);
            Vec3 before = ship.position();
            owner.getInventory().selected = 0;
            helper.assertTrue(owner.getInventory().isEmpty(), "Fixture must start without any items");
            for (boolean extraNbt : new boolean[]{false, true}) {
                for (int slot : new int[]{10, 0, 40}) {
                    ItemStack compass = new ItemStack(ModItems.FLEET_COMPASS.get());
                    compass.setHoverName(Component.literal("帰港用"));
                    if (extraNbt) compass.getOrCreateTag().putBoolean("Unbreakable", true);
                    owner.getInventory().setItem(slot, compass);
                    helper.assertTrue(owner.getInventory().countItem(ModItems.FLEET_COMPASS.get()) == 1
                                    && compass.hasCustomHoverName() && compass.getCount() == 1,
                            "Fixture must contain only one renamed compass");
                    ship.moveTo(before);
                    helper.assertTrue(commands.execute("ship roster 1", source) == 1,
                            "Renamed compass did not authorize roster in slot " + slot + ", extra NBT: " + extraNbt);
                    helper.assertTrue(commands.execute("ship recall 891014", source) == 1
                                    && ship.distanceToSqr(owner) <= 9D,
                            "Renamed compass did not authorize recall in slot " + slot + ", extra NBT: " + extraNbt);
                    owner.getInventory().setItem(slot, ItemStack.EMPTY);
                }
            }
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_014);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void foreignSunkAndGoneRefusalsDoNotChangeShip(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            CapturingOwner owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_008);
            ship.setOwnerUUID(UUID.randomUUID());
            Vec3 before = ship.position();
            ShipSummonHandler.request(owner, List.of(891_008), ShipSummonHandler.Source.COMPASS);
            assertReason(helper, owner, "not_owned");
            helper.assertTrue(ship.position().equals(before) && ship.isOrderedToSit()
                    && ship.getCommandState().movement() instanceof MovementOrder.GuardPosition,
                    "Foreign refusal changed ship");
            ship.setOwnerUUID(owner.getUUID());
            ServerDataManager.updateShipID(ship);
            CacheDataShip record = ServerDataManager.getShipWorldData(891_008);
            record.setSunkLocation(helper.getLevel().dimension(), 12, 34, 56);
            ShipSummonHandler.request(owner, List.of(891_008), ShipSummonHandler.Source.COMPASS);
            assertReason(helper, owner, "sunk");
            record.clearSunkLocation();
            record.gone = true;
            ShipSummonHandler.request(owner, List.of(891_008), ShipSummonHandler.Source.COMPASS);
            assertReason(helper, owner, "gone");
            helper.assertTrue(ship.position().equals(before) && ship.isOrderedToSit(), "Refusal moved ship");
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_008);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void mountedSummonMovesMountButPlayerControlRefusesIt(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            CapturingOwner owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_009);
            BasicEntityMount mount = entities.add(ModEntities.MOUNT_BAH.get().create(helper.getLevel()));
            mount.setHost(ship);
            mount.moveTo(ship.position());
            mount.setNoGravity(true);
            mount.setInvulnerable(true);
            GameTestEntities.removeAllGoalsEachTick(helper, mount);
            helper.assertTrue(helper.getLevel().addFreshEntity(mount) && ship.startRiding(mount, true),
                    "Fixture did not mount ship");
            ShipSummonHandler.request(owner, List.of(891_009), ShipSummonHandler.Source.COMPASS);
            helper.assertTrue(mount.distanceToSqr(owner) <= 9D && ship.getVehicle() == mount,
                    "Summon did not retain independent mount");
            mount.moveTo(owner.position().add(40D, 0D, 0D));
            ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                    new CommandStateOp.Apply(new ShipCommand.SetSitting(true)));
            FakePlayer pilot = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "summon_pilot"));
            helper.assertTrue(pilot.startRiding(mount, true) && mount.getControllingPassenger() == pilot,
                    "Fixture pilot did not take control");
            Vec3 before = mount.position();
            ShipSummonHandler.request(owner, List.of(891_009), ShipSummonHandler.Source.COMPASS);
            assertReason(helper, owner, "busy");
            helper.assertTrue(mount.position().equals(before) && ship.getVehicle() == mount && ship.isOrderedToSit(),
                    "Busy refusal changed mount or command");
            pilot.stopRiding();
            helper.succeed();
        } finally {
            ServerDataManager.removeShipData(891_009);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void crossDimensionSummonKeepsIdentityAndCancelledTravelKeepsSource(GameTestHelper helper) {
        // The source must index the ship before either request, not just have a loaded destination.
        GameTestEntities.whenPositionsTicking(helper, () -> {
            GameTestEntities entities = GameTestEntities.open(helper);
            CapturingOwner owner = owner(helper);
            BasicEntityShip ship = ship(helper, entities, owner, 891_010);
            ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
            helper.assertTrue(nether != null, "Nether is missing");
            owner.moveTo(owner.getX(), 200D, owner.getZ());
            Vec3 destination = owner.position();
            TicketType<UUID> hold = TicketType.create("ship_summon_transfer_test", UUID::compareTo);
            UUID holder = UUID.randomUUID();
            ChunkPos chunk = new ChunkPos(owner.blockPosition());
            nether.getChunkSource().addRegionTicket(hold, chunk, 2, holder);
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) nether.getChunk(chunk.x + dx, chunk.z + dz);
            }
            FollowRecallGameTests.attachCompletion(helper, () -> {
                Entity moved = nether.getEntity(ship.getUUID());
                if (moved != null) moved.discard();
                nether.getChunkSource().removeRegionTicket(hold, chunk, 2, holder);
                ServerDataManager.removeShipData(891_010);
            });
            owner.setServerLevel(nether);
            boolean[] issued = {false};
            helper.onEachTick(() -> {
                if (issued[0] || !nether.isPositionEntityTicking(owner.blockPosition())) return;
                issued[0] = true;
                helper.assertTrue(helper.getLevel().isPositionEntityTicking(ship.blockPosition()),
                        "Source fixture is not entity ticking");
                GameTestEntities.assertRegistered(helper, ship);
                Consumer<EntityTravelToDimensionEvent> veto = event -> {
                    if (event.getEntity() == ship) event.setCanceled(true);
                };
                MinecraftForge.EVENT_BUS.addListener(veto);
                Vec3 before = ship.position();
                try {
                    ShipSummonHandler.request(owner, List.of(891_010), ShipSummonHandler.Source.COMPASS);
                    assertReason(helper, owner, "transfer_failed");
                    helper.assertTrue(ship.position().equals(before) && !ship.isRemoved() && ship.isOrderedToSit(),
                            "Travel veto changed position or command");
                } finally {
                    MinecraftForge.EVENT_BUS.unregister(veto);
                }
                GameTestEntities.assertRegistered(helper, ship);
                ShipSummonHandler.request(owner, List.of(891_010), ShipSummonHandler.Source.COMPASS);
                helper.assertTrue(ship.isRemoved() && ServerDataManager.getShipWorldData(891_010).dimension.equals(Level.NETHER),
                        "Dimension transfer did not complete");
            });
            helper.succeedWhen(() -> {
                helper.assertTrue(issued[0], "Destination fixture never became entity ticking");
                Entity transferred = nether.getEntity(ship.getUUID());
                helper.assertTrue(transferred instanceof BasicEntityShip && transferred != ship,
                        "Destination UUID not indexed: " + transferred);
                BasicEntityShip moved = (BasicEntityShip) transferred;
                helper.assertTrue(moved.getShipUID() == 891_010, "Transferred UID changed: " + moved.getShipUID());
                helper.assertTrue(moved.position().distanceToSqr(destination) <= 9D, "Wrong destination: " + moved.position());
                helper.assertTrue(helper.getLevel().getEntity(ship.getUUID()) == null, "Source UUID still indexed");
                helper.assertTrue(owner.getUUID().equals(moved.getOwnerUUID()) && !moved.isOrderedToSit()
                        && moved.getCommandState().movement() instanceof MovementOrder.Follow
                        && ServerDataManager.getShipWorldData(891_010).dimension.equals(Level.NETHER),
                        "Transferred ship command, owner or cache was not updated");
            });
        }, new Vec3(43.5D, 5D, 3.5D));
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_border")
    public static void crossDimensionLandingSkipsOutsideBorderAndRefusesBeforeDismount(GameTestHelper helper) {
        ServerLevel nether = helper.getLevel().getServer().getLevel(Level.NETHER);
        var border = nether.getWorldBorder();
        double oldX = border.getCenterX();
        double oldZ = border.getCenterZ();
        double oldSize = border.getSize();
        List<BlockPos> blocks = new ArrayList<>();
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            CapturingOwner owner = owner(helper);
            BasicEntityShip first = ship(helper, entities, owner, 891_011);
            BasicEntityShip second = ship(helper, entities, owner, 891_012);
            Boat boat = entities.add(new Boat(helper.getLevel(), second.getX(), second.getY(), second.getZ()));
            helper.assertTrue(helper.getLevel().addFreshEntity(boat) && second.startRiding(boat, true),
                    "Border control did not mount boat");
            owner.setServerLevel(nether);
            owner.moveTo(-99.5D, 200D, 0.5D);
            for (int x = -8; x <= -6; x++) {
                for (int z = -1; z <= 1; z++) nether.getChunk(x, z);
            }
            border.setCenter(0D, 0D);
            border.setSize(200D);
            for (int y = 200; y <= 202; y++) {
                BlockPos pos = new BlockPos(-100, y, 0);
                nether.setBlockAndUpdate(pos, Blocks.BARRIER.defaultBlockState());
                blocks.add(pos);
            }
            ShipSummonHandler.request(owner, List.of(891_011), ShipSummonHandler.Source.COMPASS);
            Entity moved = nether.getEntity(first.getUUID());
            helper.assertTrue(moved != null && border.isWithinBounds(moved.blockPosition()) && moved.getX() >= -100D,
                    "Cross dimension summon chose outside-border first empty candidate");
            moved.discard();
            for (int x = -100; x <= -97; x++) {
                for (int z = -2; z <= 2; z++) {
                    for (int y = 200; y <= 202; y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        nether.setBlockAndUpdate(pos, Blocks.BARRIER.defaultBlockState());
                        blocks.add(pos);
                    }
                }
            }
            Vec3 before = second.position();
            ShipSummonHandler.request(owner, List.of(891_012), ShipSummonHandler.Source.COMPASS);
            assertReason(helper, owner, "no_landing");
            helper.assertTrue(second.position().equals(before) && second.getVehicle() == boat
                    && second.isOrderedToSit(), "No landing refusal changed source or riding");
            helper.succeed();
        } finally {
            border.setCenter(oldX, oldZ);
            border.setSize(oldSize);
            for (BlockPos pos : blocks) nether.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            ServerDataManager.removeShipData(891_011);
            ServerDataManager.removeShipData(891_012);
        }
    }

    private static CompoundTag savedShip(CompoundTag root, int uid) {
        ListTag list = root.getList("shipData", Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            if (list.getCompound(i).getInt("sUID") == uid) return list.getCompound(i);
        }
        throw new net.minecraft.gametest.framework.GameTestAssertException("Saved ship missing");
    }

    @GameTest(templateNamespace = "minecraft", template = "empty")
    public static void rosterPaginatesOnlyOwnedNotGoneRecordsAndSunkHasNoRecallLink(GameTestHelper helper) {
        CapturingOwner owner = owner(helper);
        owner.setItemInHand(InteractionHand.OFF_HAND, new ItemStack(ModItems.FLEET_COMPASS.get()));
        try {
            for (int i = 0; i < 11; i++) {
                CompoundTag nbt = new CompoundTag();
                nbt.putUUID("Owner", i == 10 ? UUID.randomUUID() : owner.getUUID());
                nbt.putUUID("UUID", UUID.randomUUID());
                nbt.putString("CustomName", Component.Serializer.toJson(Component.literal("Roster " + i)));
                CacheDataShip record = new CacheDataShip(-1, helper.getLevel().dimension(), ID.ShipClass.BBKongou,
                        true, -16.5D, 64D, -0.5D, nbt);
                if (i == 0) record.setSunkLocation(Level.NETHER, 11, 22, 33);
                if (i == 9) record.gone = true;
                ServerDataManager.setShipWorldData(893_000 + i, record);
            }
            FleetCompassItem.showRoster(owner, 1);
            helper.assertTrue(owner.messages.size() == 9, "First roster page must contain eight ships and footer");
            helper.assertTrue(owner.messages.get(0).getSiblings().isEmpty(), "Sunk row included a recall link");
            var footer = owner.messages.get(8);
            helper.assertTrue(footer.getSiblings().stream().anyMatch(part ->
                    part.getStyle().getClickEvent() != null
                            && part.getStyle().getClickEvent().getValue().equals("/ship roster 2")),
                    "Next page must be clickable");
            owner.messages.clear();
            FleetCompassItem.showRoster(owner, 2);
            helper.assertTrue(owner.messages.size() == 2
                    && ((TranslatableContents) owner.messages.get(0).getContents()).getArgs()[0] instanceof Component name
                    && name.getString().equals("Roster 8"), "Roster order, ownership or gone filter changed");
            helper.assertTrue(new ItemStack(ModItems.FLEET_COMPASS.get()).getMaxStackSize() == 1,
                    "Compass must not stack");
            helper.succeed();
        } finally {
            for (int i = 0; i < 11; i++) ServerDataManager.removeShipData(893_000 + i);
        }
    }

    @GameTest(templateNamespace = "minecraft", template = "empty", batch = "isolated_summon_follow", timeoutTicks = 100)
    public static void explicitSummonFinishesConcurrentAutomaticFollowWithoutAnotherMove(GameTestHelper helper) {
        GameTestEntities entities = GameTestEntities.open(helper);
        CapturingOwner owner = owner(helper);
        BasicEntityShip ship = ship(helper, entities, owner, 891_013);
        Vec3 home = owner.position();
        owner.moveTo(ship.position());
        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                new CommandStateOp.Apply(new ShipCommand.SetSitting(false)));
        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                new CommandStateOp.Apply(new ShipCommand.Follow()));
        FollowRecallGameTests.attachCompletion(helper, () -> {
            ShipFollowRecallHandler.forget(owner.getUUID());
            ServerDataManager.removeShipData(891_013);
        });
        int[] ticks = {0};
        boolean[] summoned = {false};
        helper.onEachTick(() -> {
            if (++ticks[0] == 22) owner.moveTo(home);
            owner.setOnGround(true);
            ShipFollowRecallHandler.observe(owner, owner.getServer().getTickCount());
            if (!summoned[0] && ship.shipMovementExecutor().followRecallRequest().isPresent()) {
                summoned[0] = true;
                ShipSummonHandler.request(owner, List.of(891_013), ShipSummonHandler.Source.COMPASS);
            }
        });
        helper.runAtTickTime(70, () -> {
            helper.assertTrue(summoned[0], "Fixture never made an automatic follow request");
            helper.assertTrue(ship.distanceToSqr(owner) <= 9D && ship.shipMovementExecutor().followRecallRequest().isEmpty()
                    && ShipFollowRecallHandler.rosterSnapshot(owner.getUUID()).isEmpty()
                    && ShipFollowRecallHandler.loadTicketCount(owner.getUUID()) == 0
                    && ShipSummonHandler.loadTicketCount(owner.getUUID()) == 0,
                    "Concurrent recalls left a request, ticket or another move");
            helper.succeed();
        });
    }

    static void assertReason(GameTestHelper helper, CapturingOwner owner, String reason) {
        Component message = owner.messages.get(owner.messages.size() - 1);
        helper.assertTrue(message.getContents() instanceof TranslatableContents, "Missing translated result");
        Object[] args = ((TranslatableContents) message.getContents()).getArgs();
        helper.assertTrue(args.length == 2 && args[1] instanceof Component detail
                && detail.getContents() instanceof TranslatableContents text
                && text.getKey().equals("chat.shincolle_kai.summon.reason." + reason),
                "Unexpected result: " + message);
    }

    static final class CapturingOwner extends FakePlayer {
        final List<Component> messages = new ArrayList<>();

        CapturingOwner(ServerLevel level) { super(level, new GameProfile(UUID.randomUUID(), "summon_owner")); }

        @Override
        public void sendSystemMessage(Component message) { messages.add(message); }
    }

    static CapturingOwner owner(GameTestHelper helper) {
        helper.assertTrue(ConfigHandler.canTeleport(), "Fixture requires teleport enabled");
        CapturingOwner owner = new CapturingOwner(helper.getLevel());
        Vec3 at = helper.absoluteVec(new Vec3(3.5D, 5D, 3.5D));
        owner.moveTo(at.x, at.y, at.z);
        return owner;
    }

    static BasicEntityShip ship(GameTestHelper helper, GameTestEntities entities, FakePlayer owner, int uid) {
        BasicEntityShip ship = entities.add(ModEntities.DESTROYER_I.get().create(helper.getLevel()));
        helper.assertTrue(ship != null, "Fixture could not create ship");
        ship.setShipUID(uid);
        ship.setOwnerUUID(owner.getUUID());
        ship.setPlayerUID(ServerDataManager.getTeitokuCapability(owner).getPlayerUID());
        ship.setStateMinor(ID.M.NumGrudge, 10_000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setInvulnerable(true);
        ship.setNoGravity(true);
        Vec3 at = owner.position().add(40D, 0D, 0D);
        ship.moveTo(at.x, at.y, at.z);
        GameTestEntities.removeAllGoalsEachTick(helper, ship);
        helper.assertTrue(helper.getLevel().addFreshEntity(ship), "Fixture could not add ship");
        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                new CommandStateOp.Apply(new ShipCommand.GuardPosition(
                        ShipCommandStateAdapter.handle(ship).dimension(),
                        new CommandPos(ship.blockPosition().getX(), ship.blockPosition().getY(),
                                ship.blockPosition().getZ()), false)));
        ship.applyCommandState(new CommandIssuer.Player(owner.getUUID()),
                new CommandStateOp.Apply(new ShipCommand.SetSitting(true)));
        ServerDataManager.updateShipID(ship);
        helper.assertTrue(ship.isOrderedToSit() && ship.getCommandState().movement() instanceof MovementOrder.GuardPosition,
                "Fixture did not establish sitting guard");
        return ship;
    }
}
