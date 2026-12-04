package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.GenericShipEntity;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.shipdata.GenericShipSpawner;
import com.lulan.shincolle.shipdata.ShipDefinitionId;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipCmdGetDimensionGameTests {
    private ShipCmdGetDimensionGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 600)
    public static void shipGetTransfersAcrossDimensionsOnlyAfterSuccessfulAddition(GameTestHelper helper) {
        var overworld = helper.getLevel();
        var nether = overworld.getServer().getLevel(Level.NETHER);
        helper.assertTrue(nether != null, "Nether fixture must be available");
        var admin = new FakePlayer(nether, new GameProfile(UUID.randomUUID(), "ship_get_admin"));
        admin.setPos(1.5, 64, 1.5);
        var chunk = new ChunkPos(admin.blockPosition());
        if (nether.setChunkForced(chunk.x, chunk.z, true)) {
            GameTestEntities.onCompletion(helper, () -> nether.setChunkForced(chunk.x, chunk.z, false),
                    "restore access to the Nether destination chunk");
        }
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(nether.isPositionEntityTicking(admin.blockPosition()),
                        "waiting for the destination to accept visible entities"))
                .thenExecute(() -> assertTransfer(helper, admin))
                .thenSucceed();
    }

    private static void assertTransfer(GameTestHelper helper, FakePlayer admin) {
        var overworld = helper.getLevel();
        var nether = admin.serverLevel();
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = entities.add(ModEntities.DESTROYER_HIBIKI.get().create(overworld));
            ship.moveTo(helper.absoluteVec(new Vec3(2.5, 2, 2.5)));
            ship.tame(admin);
            ship.getCapaShipInventory().setStackInSlot(8, new ItemStack(Items.DIAMOND, 3));
            helper.assertTrue(overworld.addFreshEntity(ship), "Ship fixture must spawn");
            GameTestEntities.assertRegistered(helper, ship);
            ServerDataManager.updateShipID(ship);
            int uid = ship.getShipUID();
            String command = "ship get " + uid;
            var source = admin.createCommandSourceStack().withPermission(2);
            var commands = overworld.getServer().getCommands();
            Consumer<EntityJoinLevelEvent> reject = event -> {
                if (event.getLevel() == nether && event.getEntity().getUUID().equals(ship.getUUID())) {
                    event.setCanceled(true);
                }
            };
            MinecraftForge.EVENT_BUS.addListener(reject);
            try {
                helper.assertTrue(commands.performPrefixedCommand(source, command) == 0
                                && overworld.getEntity(ship.getUUID()) == ship,
                        "A refused transfer must keep the original ship in the overworld");
            } finally {
                MinecraftForge.EVENT_BUS.unregister(reject);
            }

            helper.assertTrue(commands.performPrefixedCommand(source, command) == 1, "Transfer should succeed when allowed");
            var copy = nether.getEntity(ship.getUUID());
            if (copy != null) entities.add(copy);
            helper.assertTrue(copy instanceof BasicEntityShip, "Transferred ship is not indexed in the Nether");
            BasicEntityShip moved = (BasicEntityShip) copy;
            helper.assertTrue(moved.getShipUID() == uid && admin.getUUID().equals(moved.getOwnerUUID()),
                    "Transfer must preserve ship UID and owner UUID");
            helper.assertTrue(moved.position().equals(admin.position()), "Ship must move to the command sender");
            helper.assertTrue(ItemStack.matches(moved.getCapaShipInventory().getStackInSlot(8), new ItemStack(Items.DIAMOND, 3)),
                    "Transfer must preserve cargo");
            helper.assertTrue(overworld.getEntity(ship.getUUID()) == null && ServerDataManager.getShipByUID(uid) == moved,
                    "Only the destination ship should remain and the cache must point to it");
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void shipGetLeavesDormantShipAtItsOriginalLocation(GameTestHelper helper) {
        Vec3 relativeOrigin = new Vec3(2.5, 2, 2.5);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            var level = helper.getLevel();
            var nether = level.getServer().getLevel(Level.NETHER);
            helper.assertTrue(nether != null, "Nether fixture must be available");
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var ship = entities.add((GenericShipEntity) GenericShipSpawner.create(level,
                        ShipDefinitionId.parse("shincolle_kai:kashima"), false, null));
                Vec3 origin = helper.absoluteVec(relativeOrigin);
                Vec3 destination = origin.add(48, 0, 0);
                ship.moveTo(origin);
                CompoundTag saved = ship.saveWithoutId(new CompoundTag());
                saved.putString("ShipId", "removed_ship_addon:ship");
                ship.load(saved);
                helper.assertTrue(ship.definitionState().dormant() && level.addFreshEntity(ship),
                        "Dormant ship fixture must spawn");
                helper.assertTrue(!ship.teleportForCommand(level, destination), "A no-op cannot report success");

                BasicEntityShip[] copy = {null};
                Consumer<EntityJoinLevelEvent> observe = event -> {
                    if (event.getLevel() == nether && event.getEntity() instanceof BasicEntityShip moved
                            && moved.getUUID().equals(ship.getUUID())) {
                        copy[0] = entities.add(moved);
                    }
                };
                MinecraftForge.EVENT_BUS.addListener(observe);
                try {
                    helper.assertTrue(!ship.teleportForCommand(nether, destination) && copy[0] == null,
                            "A dormant copy that ignores the destination must not be added");
                    helper.assertTrue(level.getEntity(ship.getUUID()) == ship && ship.position().equals(origin),
                            "A refused transfer must keep the original ship and coordinates");
                } finally {
                    MinecraftForge.EVENT_BUS.unregister(observe);
                }
            }
            helper.succeed();
        }, relativeOrigin);
    }
}
