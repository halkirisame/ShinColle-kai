package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.network.C2SInputPacket;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.UUID;

/**
 * Authorization and rate coverage for the pointer/network request handlers.
 * <p>
 * These handlers used to answer by broadcasting to every tracking client, or with
 * no distance, ownership, or permission gate at all. Each test drives the real
 * handler and counts the mod payloads that reach a player.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class C2SRequestAuthorizationGameTests {

    private static final int TEAM_ID = 0;

    private C2SRequestAuthorizationGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void requestSyncModelRepliesOnlyToTheRequester(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            ServerLevel level = helper.getLevel();
            FakePlayer requester = player(level, "request_model_owner", 7401);
            FakePlayer bystander = player(level, "request_model_bystander", 7402);
            BasicEntityShip ship = ship(entities, level, 740100, 7401,
                    helper.absoluteVec(new Vec3(2.5D, 2D, 2.5D)));
            requester.moveTo(ship.getX(), ship.getY(), ship.getZ());

            try (GameTestPacketCapture requesterCapture = GameTestPacketCapture.open(requester);
                 GameTestPacketCapture bystanderCapture = GameTestPacketCapture.open(bystander)) {
                invoke(new C2SInputPacket(C2SInputPacket.Request_SyncModel, ship.getId()),
                        "handleRequestSyncModel", requester);
                helper.assertTrue(requesterCapture.modPacketCount() == 1,
                        "The requester must receive exactly one reply, got "
                                + requesterCapture.modPacketCount());
                helper.assertTrue(bystanderCapture.modPacketCount() == 0,
                        "Another player must not receive the requested sync");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void requestBuffmapRejectsEnemyAndDistantTargets(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            ServerLevel level = helper.getLevel();
            FakePlayer owner = player(level, "buffmap_owner", 7403);
            FakePlayer stranger = player(level, "buffmap_stranger", 7404);
            BasicEntityShip ownShip = ship(entities, level, 740300, 7403,
                    helper.absoluteVec(new Vec3(2.5D, 2D, 2.5D)));
            BasicEntityShip enemyShip = ship(entities, level, 740400, 7404,
                    helper.absoluteVec(new Vec3(4.5D, 2D, 2.5D)));
            owner.moveTo(ownShip.getX(), ownShip.getY(), ownShip.getZ());
            stranger.moveTo(enemyShip.getX(), enemyShip.getY(), enemyShip.getZ());

            try (GameTestPacketCapture capture = GameTestPacketCapture.open(owner)) {
                invoke(new C2SInputPacket(C2SInputPacket.Request_Buffmap, ownShip.getId()),
                        "handleRequestBuffmap", owner);
                helper.assertTrue(capture.modPacketCount() == 1, "The owner must get the buff map");
                invoke(new C2SInputPacket(C2SInputPacket.Request_Buffmap, enemyShip.getId()),
                        "handleRequestBuffmap", owner);
                helper.assertTrue(capture.modPacketCount() == 1,
                        "An enemy ship's buff map must not be readable");
                owner.moveTo(owner.getX(), owner.getY() + 200D, owner.getZ());
                invoke(new C2SInputPacket(C2SInputPacket.Request_Buffmap, ownShip.getId()),
                        "handleRequestBuffmap", owner);
                helper.assertTrue(capture.modPacketCount() == 1,
                        "A target beyond the reply distance must be rejected");
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void requestBurstBeyondTheBudgetIsDropped(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            ServerLevel level = helper.getLevel();
            FakePlayer owner = player(level, "buffmap_burst", 7405);
            BasicEntityShip ship = ship(entities, level, 740500, 7405,
                    helper.absoluteVec(new Vec3(2.5D, 2D, 2.5D)));
            owner.moveTo(ship.getX(), ship.getY(), ship.getZ());

            try (GameTestPacketCapture capture = GameTestPacketCapture.open(owner)) {
                for (int i = 0; i < 25; i++) {
                    invoke(new C2SInputPacket(C2SInputPacket.Request_Buffmap, ship.getId()),
                            "handleRequestBuffmap", owner);
                }
                helper.assertTrue(capture.modPacketCount() == 20,
                        "Exactly one window of requests may be answered, got "
                                + capture.modPacketCount());
            }
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void cmdShipAttrRejectsNonOperatorAndClampsBonus(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            ServerLevel level = helper.getLevel();
            FakePlayer player = player(level, "attrs_non_op", 7406);
            BasicEntityShip ship = ship(entities, level, 740600, 7406,
                    helper.absoluteVec(new Vec3(2.5D, 2D, 2.5D)));
            ship.getAttrs().setAttrsBonus(ID.AttrsBase.HP, 3);

            int[] values = {ship.getId(), 0, 1, Integer.MAX_VALUE, -5, 5, 5, 5, 5};
            invoke(new C2SInputPacket(C2SInputPacket.CmdShipAttr, values), "handleCmdShipAttr", player);
            helper.assertTrue(ship.getAttrs().getAttrsBonus(ID.AttrsBase.HP) == 3,
                    "A player without permission must not set attributes");

            FakePlayer operator = new OperatorPlayer(level, new GameProfile(UUID.randomUUID(), "attrs_operator"));
            operator.moveTo(ship.getX(), ship.getY(), ship.getZ());
            invoke(new C2SInputPacket(C2SInputPacket.CmdShipAttr, values), "handleCmdShipAttr", operator);
            helper.assertTrue(ship.getAttrs().getAttrsBonus(ID.AttrsBase.HP) == Byte.MAX_VALUE,
                    "A huge bonus must clamp to the field's range, got "
                            + ship.getAttrs().getAttrsBonus(ID.AttrsBase.HP));
            helper.assertTrue(ship.getAttrs().getAttrsBonus(ID.AttrsBase.ATK) == 0,
                    "A negative bonus must clamp to zero");
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void setFormationIgnoresAnotherPlayersShipAtACachedEntityId(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            ServerLevel level = helper.getLevel();
            FakePlayer owner = player(level, "formation_owner", 7407);
            FakePlayer stranger = player(level, "formation_stranger", 7408);
            owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));
            CapaTeitoku capa = owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            helper.assertTrue(capa != null, "Formation player must have a capability");

            BasicEntityShip[] owned = new BasicEntityShip[6];
            for (int slot = 0; slot < owned.length; slot++) {
                owned[slot] = ship(entities, level, 740700 + slot, 7407,
                        helper.absoluteVec(new Vec3(1.5D + slot, 2D, 2.5D)));
                capa.setTeamMember(TEAM_ID, slot, owned[slot].getShipUID());
                capa.setTeamSID(TEAM_ID, slot, owned[slot].getId());
                // The last slot's cached entity ID is about to be replaced, so its ship
                // must be resolvable from the persistent UID like a loaded ship is.
                ServerDataManager.updateShipID(owned[slot]);
            }
            // The cached entity ID of the last slot now names a ship of another owner,
            // as it would after an entity ID is reused.
            BasicEntityShip victim = ship(entities, level, 740800, 7408,
                    helper.absoluteVec(new Vec3(9.5D, 2D, 2.5D)));
            victim.setStateMinor(ID.M.FormatType, 4);
            capa.setTeamSID(TEAM_ID, 5, victim.getId());
            helper.assertTrue(capa.getNumberOfShip(level, TEAM_ID) == owned.length,
                    "Fixture must keep six owned ships in the team");

            try (GameTestPacketCapture ignored = GameTestPacketCapture.open(owner)) {
                invoke(new C2SGUIInputPacket(C2SGUIInputPacket.SetFormation,
                        new int[]{owner.getId(), TEAM_ID, 3}), "handleSetFormation", owner);
            }
            helper.assertTrue(victim.getStateMinor(ID.M.FormatType) == 4,
                    "Another player's ship must keep its formation");
            helper.assertTrue(owned[5].getStateMinor(ID.M.FormatType) == 3,
                    "The cached slot's real owner ship must receive the formation");
            for (int slot = 0; slot < 5; slot++) {
                helper.assertTrue(owned[slot].getStateMinor(ID.M.FormatType) == 3,
                        "Every owned ship must receive the selected formation, slot " + slot);
            }
            for (BasicEntityShip member : owned) {
                ServerDataManager.removeShipData(member.getShipUID());
            }
        }
        helper.succeed();
    }

    private static FakePlayer player(ServerLevel level, String name, int uid) {
        FakePlayer player = FakePlayerFactory.get(level, new GameProfile(UUID.randomUUID(), name));
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) {
            throw new AssertionError("Test player has no CapaTeitoku capability");
        }
        capa.setPlayerUID(uid);
        return player;
    }

    private static BasicEntityShip ship(GameTestEntities entities, ServerLevel level, int shipUid, int ownerUid,
                                        Vec3 pos) {
        BasicEntityShip ship = ModEntities.DESTROYER_SHIMAKAZE.get().create(level);
        if (ship == null) {
            throw new AssertionError("Failed to create a test ship");
        }
        ship.moveTo(pos.x, pos.y, pos.z, 0F, 0F);
        ship.setPlayerUID(ownerUid);
        ship.setShipUID(shipUid);
        ship.setStateMinor(ID.M.NumGrudge, 100);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setInvulnerable(true);
        entities.add(ship);
        level.addFreshEntity(ship);
        return ship;
    }

    private static void invoke(C2SInputPacket packet, String methodName, ServerPlayer player) {
        invokeMember(methodName, C2SInputPacket.class, packet, player);
    }

    private static void invoke(C2SGUIInputPacket packet, String methodName, ServerPlayer player) {
        invokeMember(methodName, C2SGUIInputPacket.class, packet, player);
    }

    private static void invokeMember(String methodName, Class<?> packetType, Object packet, ServerPlayer player) {
        try {
            Method handler = packetType.getDeclaredMethod(methodName, ServerPlayer.class);
            handler.setAccessible(true);
            handler.invoke(packet, player);
        } catch (ReflectiveOperationException error) {
            throw new AssertionError("Failed to invoke packet handler " + methodName, error);
        }
    }

    /** FakePlayer reports no permissions, so the operator path needs an explicit one. */
    private static final class OperatorPlayer extends FakePlayer {
        private OperatorPlayer(ServerLevel level, GameProfile profile) {
            super(level, profile);
        }

        @Override
        public boolean hasPermissions(int level) {
            return level <= 2;
        }
    }
}
