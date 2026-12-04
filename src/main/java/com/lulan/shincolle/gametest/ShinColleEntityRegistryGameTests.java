package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.*;
import com.lulan.shincolle.api.attribute.CoreShipAttributes;
import com.lulan.shincolle.api.attribute.ShipAttributeLayout;
import com.lulan.shincolle.api.attribute.ShipAttributeValues;
import com.lulan.shincolle.api.equipment.ShipAttackEffect;
import com.lulan.shincolle.attribute.LegacyShipAttributeBridge;
import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.client.gui.inventory.ContainerDesk;
import com.lulan.shincolle.client.gui.inventory.ContainerFormation;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.client.gui.inventory.ContainerSmallShipyard;
import com.lulan.shincolle.crafting.EquipCalc;
import com.lulan.shincolle.crafting.LargeRecipes;
import com.lulan.shincolle.crafting.ResourceYieldPolicy;
import com.lulan.shincolle.crafting.ShipCalc;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityAirplane;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.IShipAttackBase;
import com.lulan.shincolle.block.BlockWaypoint;
import com.lulan.shincolle.entity.other.EntityFloatingFort;
import com.lulan.shincolle.entity.other.EntityProjectileBeam;
import com.lulan.shincolle.entity.other.EntityProjectileStatic;
import com.lulan.shincolle.equipdata.ClientEquipData;
import com.lulan.shincolle.equipdata.EquipDataRegistry;
import com.lulan.shincolle.equipdata.EquipDataSnapshot;
import com.lulan.shincolle.equipdata.EquipDefinition;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.BasicEquip;
import com.lulan.shincolle.item.IShipResourceItem;
import com.lulan.shincolle.item.MarriageRing;
import com.lulan.shincolle.item.PointerItem;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.network.C2SInputPacket;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.network.S2CEquipDataSyncPacket;
import com.lulan.shincolle.network.S2CShipyardStockPacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.reference.unitclass.AttrsAdv;
import com.lulan.shincolle.reference.unitclass.ResourceAmount;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.team.TeamData;
import com.lulan.shincolle.tileentity.BasicTileMulti;
import com.lulan.shincolle.tileentity.TileEntityCrane;
import com.lulan.shincolle.tileentity.TileEntitySmallShipyard;
import com.lulan.shincolle.tileentity.TileMultiGrudgeHeavy;
import com.lulan.shincolle.tileentity.TileEntityWaypoint;
import com.lulan.shincolle.utility.ClientRuntimeHelper;
import com.lulan.shincolle.utility.CombatHelper;
import com.lulan.shincolle.utility.MulitBlockHelper;
import com.lulan.shincolle.utility.PacketHelper;
import com.lulan.shincolle.utility.TargetHelper;
import com.lulan.shincolle.utility.TileEntityHelper;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.GoalSelector;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.RegistryObject;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Consumer;
import java.util.function.IntSupplier;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShinColleEntityRegistryGameTests {

    private ShinColleEntityRegistryGameTests() {
    }

    private static void withEntities(GameTestHelper helper, Consumer<GameTestEntities> test) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            test.accept(entities);
        }
    }

    private static void waitForEntityChunks(GameTestHelper helper, Runnable verification, Vec3... positions) {
        helper.startSequence().thenWaitUntil(() -> {
            for (Vec3 position : positions) {
                helper.assertTrue(helper.getLevel().isPositionEntityTicking(BlockPos.containing(position)),
                        "Waiting for a registry fixture chunk to tick entities at " + position);
            }
        }).thenExecute(GameTestVerification.namedFailure(verification)).thenSucceed();
    }

    @GameTest(template = "arena")
    public static void criticalEntityTypesCreate(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            assertCanCreate(helper, level, ModEntities.BB_KIRISHIMA_MOB.get(), "bb_kirishima_mob");
            assertCanCreate(helper, level, ModEntities.SS_KA.get(), "ss_ka");
            assertCanCreate(helper, level, ModEntities.ABYSS_MISSILE.get(), "abyss_missile");
            assertCanCreate(helper, level, ModEntities.BASIC_ENTITY_ITEM.get(), "basic_entity_item");

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void criticalItemsServerSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TooltipFlag tooltipFlag = TooltipFlag.Default.NORMAL;

        assertItemTooltipSafe(level, ModItems.MARRIAGE_RING.get(), "marriage_ring", tooltipFlag);
        assertItemTooltipSafe(level, ModItems.POINTER.get(), "pointer", tooltipFlag);
        assertItemTooltipSafe(level, ModItems.EQUIP_CANNON.get(), "equip_cannon", tooltipFlag);

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void allRegisteredItemsTooltipServerSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        TooltipFlag tooltipFlag = TooltipFlag.Default.NORMAL;

        for (RegistryObject<Item> itemObject : ModItems.ITEMS.getEntries()) {
            Item item = itemObject.get();
            assert itemObject.getId() != null;
            assertItemTooltipSafe(level, item, itemObject.getId().toString(), tooltipFlag);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void allRegisteredEntityTypesCreate(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            for (RegistryObject<EntityType<?>> typeObject : ModEntities.ENTITIES.getEntries()) {
                EntityType<?> type = typeObject.get();
                assert typeObject.getId() != null;
                assertCanCreate(helper, level, type, typeObject.getId().toString());
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void pointerAndRingServerInteractionSafe(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer fakePlayer = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000001"), "shincolle_gametest"));

        ItemStack pointer = new ItemStack(ModItems.POINTER.get());
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, pointer);
        InteractionResultHolder<ItemStack> pointerUse = ModItems.POINTER.get().use(level, fakePlayer,
                InteractionHand.MAIN_HAND);
        if (pointerUse.getResult() != InteractionResult.PASS) {
            throw new AssertionError("Pointer use result is not PASS on server: " + pointerUse.getResult());
        }
        ModItems.POINTER.get().inventoryTick(pointer, level, fakePlayer, 0, true);

        ItemStack ring = new ItemStack(ModItems.MARRIAGE_RING.get(), 64);
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, ring);
        ModItems.MARRIAGE_RING.get().use(level, fakePlayer, InteractionHand.MAIN_HAND);
        if (ring.getMaxStackSize() != 64 || ring.getCount() != 64 || !ring.getOrCreateTag().getBoolean("isActive")) {
            throw new AssertionError("Marriage ring should be active after first use.");
        }
        ModItems.MARRIAGE_RING.get().use(level, fakePlayer, InteractionHand.MAIN_HAND);
        if (ring.getCount() != 64 || ring.getOrCreateTag().getBoolean("isActive")) {
            throw new AssertionError("Marriage ring should be inactive after second use.");
        }
        for (int i = 0; i < 5; i++) {
            ModItems.MARRIAGE_RING.get().inventoryTick(ring, level, fakePlayer, 0, true);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void pointerModeNbtAndInvalidModeGuard(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer fakePlayer = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000002"), "shincolle_gametest_mode"));

        ItemStack pointer = new ItemStack(ModItems.POINTER.get());
        PointerItem.setMode(pointer, PointerItem.MODE_FORMATION);
        if (PointerItem.getMode(pointer) != PointerItem.MODE_FORMATION) {
            throw new AssertionError("Pointer mode NBT round-trip failed.");
        }

        PointerItem.setMode(pointer, 3);
        fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, pointer);
        InteractionResultHolder<ItemStack> useResult = ModItems.POINTER.get().use(level, fakePlayer,
                InteractionHand.MAIN_HAND);
        if (useResult.getResult() != InteractionResult.SUCCESS) {
            throw new AssertionError("Pointer invalid mode should return SUCCESS guard path on server.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void pointerOpenItemGuiOpensFormationMenu(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createFollowTestOwner(helper, level,
                UUID.fromString("00000000-0000-0000-0000-000000000004"),
                "shincolle_pointer_open_item_gui");
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));

        C2SGUIInputPacket packet = new C2SGUIInputPacket(
                C2SGUIInputPacket.OpenItemGUI,
                new int[]{player.getId(), 0, 0});
        invokePacketHandler(packet, "handleOpenItemGUI", player);

        if (!(player.containerMenu instanceof ContainerFormation)) {
            throw new AssertionError("Pointer OpenItemGUI should open ContainerFormation menu on server.");
        }

        player.closeContainer();
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void formationSetUnitNamePacketUpdatesTeamName(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createFollowTestOwner(helper, level,
                UUID.fromString("00000000-0000-0000-0000-000000000005"),
                "shincolle_set_unit_name");

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);


        int teamId = 2;
        String expectedName = "Unit-Alpha";
        C2SGUIInputPacket packet = new C2SGUIInputPacket(
                C2SGUIInputPacket.SetUnitName,
                new int[]{player.getId(), 0, teamId},
                expectedName);
        invokePacketHandler(packet, "handleSetUnitName", player);

        String actualName = capa.getUnitName(teamId);
        if (!expectedName.equals(actualName)) {
            throw new AssertionError("SetUnitName packet should update team name. expected="
                    + expectedName + " actual=" + actualName);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void formationSwapShipPacketSwapsSelectedTeamSlots(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createFollowTestOwner(helper, level,
                UUID.fromString("00000000-0000-0000-0000-000000000006"),
                "shincolle_swap_ship");

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);


        int teamId = 3;
        capa.setSelectTeam(teamId);

        int slotA = 1;
        int slotB = 4;
        int memberA = 1111;
        int sidA = 2111;
        int memberB = 4444;
        int sidB = 2444;
        capa.setTeamMember(teamId, slotA, memberA);
        capa.setTeamSID(teamId, slotA, sidA);
        capa.setTeamMember(teamId, slotB, memberB);
        capa.setTeamSID(teamId, slotB, sidB);

        C2SGUIInputPacket packet = new C2SGUIInputPacket(
                C2SGUIInputPacket.SwapShip,
                new int[]{player.getId(), 0, slotA, slotB});
        invokePacketHandler(packet, "handleSwapShip", player);

        if (capa.getTeamMember(teamId, slotA) != memberB || capa.getTeamSID(teamId, slotA) != sidB) {
            throw new AssertionError("SwapShip should move slotB values into slotA for selected team.");
        }
        if (capa.getTeamMember(teamId, slotB) != memberA || capa.getTeamSID(teamId, slotB) != sidA) {
            throw new AssertionError("SwapShip should move slotA values into slotB for selected team.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void deskBreakPacketSupportsTeamIdPayload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createFollowTestOwner(helper, level,
                UUID.fromString("00000000-0000-0000-0000-000000000007"),
                "shincolle_desk_break_by_id");

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);


        int myTid = 8001;
        int allyTid = 8002;
        capa.setPlayerUID(myTid);

        ServerDataManager.setTeamData(new TeamData(myTid, "DeskBreakOwner", "desk_break_owner"));
        ServerDataManager.setTeamData(new TeamData(allyTid, "DeskBreakAlly", "desk_break_ally"));
        ServerDataManager.teamAddAlly(myTid, allyTid);

        // The desk commands are only reachable from the desk menu.
        openDeskMenu(player);
        C2SGUIInputPacket packet = new C2SGUIInputPacket(
                C2SGUIInputPacket.Desk_Break,
                new int[]{allyTid});
        invokePacketHandler(packet, "handleDeskBreak", player);

        TeamData myTeam = ServerDataManager.getTeamData(myTid);
        TeamData allyTeam = ServerDataManager.getTeamData(allyTid);
        if (myTeam == null || allyTeam == null) {
            throw new AssertionError("TeamData missing after desk break packet test setup.");
        }
        if (myTeam.isTeamAlly(allyTid) || allyTeam.isTeamAlly(myTid)) {
            throw new AssertionError("Desk_Break packet with team ID should remove alliance on both teams.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void deskUnbanPacketSupportsTeamIdPayload(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = createFollowTestOwner(helper, level,
                UUID.fromString("00000000-0000-0000-0000-000000000008"),
                "shincolle_desk_unban_by_id");

        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);


        int myTid = 8101;
        int bannedTid = 8102;
        capa.setPlayerUID(myTid);

        ServerDataManager.setTeamData(new TeamData(myTid, "DeskUnbanOwner", "desk_unban_owner"));
        ServerDataManager.setTeamData(new TeamData(bannedTid, "DeskUnbanTarget", "desk_unban_target"));
        ServerDataManager.teamAddBan(myTid, bannedTid);

        // The desk commands are only reachable from the desk menu.
        openDeskMenu(player);
        C2SGUIInputPacket packet = new C2SGUIInputPacket(
                C2SGUIInputPacket.Desk_Unban,
                new int[]{bannedTid});
        invokePacketHandler(packet, "handleDeskUnban", player);

        TeamData myTeam = ServerDataManager.getTeamData(myTid);
        TeamData bannedTeam = ServerDataManager.getTeamData(bannedTid);
        if (myTeam == null || bannedTeam == null) {
            throw new AssertionError("TeamData missing after desk unban packet test setup.");
        }
        if (myTeam.isTeamBanned(bannedTid)) {
            throw new AssertionError("Desk_Unban packet with team ID should clear ban from player team.");
        }
        if (!bannedTeam.isTeamBanned(myTid)) {
            throw new AssertionError("Desk_Unban should remain unilateral; target team keeps hostile relation.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void syncTeamDataPacketIncludesKnownTeamIds(GameTestHelper helper) {
        CapaTeitoku capa = new CapaTeitoku();
        capa.setPlayerUID(8201);

        TeamData myTeam = new TeamData(8201, "DeskSyncOwner", "desk_sync_owner");
        myTeam.addTeamAlly(8203);
        myTeam.addTeamBanned(8202);

        HashMap<Integer, TeamData> allTeams = new HashMap<>();
        allTeams.put(8205, new TeamData(8205, "DeskTeamC", "desk_c"));
        allTeams.put(8201, myTeam);
        allTeams.put(8202, new TeamData(8202, "DeskTeamB", "desk_b"));

        S2CGUISyncPacket packet = S2CGUISyncPacket.syncTeamData(capa, myTeam, allTeams);
        if (packet.getType() != S2CGUISyncPacket.SyncPlayerProp_TeamData) {
            throw new AssertionError("syncTeamData should create SyncPlayerProp_TeamData packet.");
        }

        FriendlyByteBuf payload = new FriendlyByteBuf(Unpooled.wrappedBuffer(packet.getPayload()));
        String teamName = PacketHelper.readNullableString(payload);
        List<Integer> allyList = PacketHelper.readIntList(payload);
        List<Integer> banList = PacketHelper.readIntList(payload);
        List<Integer> knownTeamIds = PacketHelper.readIntList(payload);

        if (!"DeskSyncOwner".equals(teamName)) {
            throw new AssertionError("syncTeamData should include current team name in payload.");
        }
        if (!allyList.equals(List.of(8203))) {
            throw new AssertionError("syncTeamData should include ally list in payload.");
        }
        if (!banList.equals(List.of(8202))) {
            throw new AssertionError("syncTeamData should include ban list in payload.");
        }
        if (!knownTeamIds.equals(List.of(8201, 8202, 8205))) {
            throw new AssertionError("syncTeamData should include sorted known team IDs.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void craneTileBtnAppliesExplicitValues(GameTestHelper helper) {
        TileEntityCrane tile = new TileEntityCrane(BlockPos.ZERO, Blocks.AIR.defaultBlockState());

        try {
            Method method = C2SGUIInputPacket.class
                    .getDeclaredMethod("handleCraneBtn", TileEntityCrane.class, int.class, int.class);
            method.setAccessible(true);

            // [PORT] 1.10.2 -> 1.20.1: packet payload must apply explicit values, not blind
            // toggles.
            method.invoke(null, tile, (int) ID.B.Crane_Power, 1);
            if (!tile.isActive()) {
                throw new AssertionError("Crane_Power value=1 should enable crane.");
            }
            method.invoke(null, tile, (int) ID.B.Crane_Power, 0);
            if (tile.isActive()) {
                throw new AssertionError("Crane_Power value=0 should disable crane.");
            }

            method.invoke(null, tile, (int) ID.B.Crane_Mode, -3);
            if (tile.getCraneMode() != 0) {
                throw new AssertionError("Crane_Mode should clamp low values to 0.");
            }
            method.invoke(null, tile, (int) ID.B.Crane_Mode, 999);
            if (tile.getCraneMode() != TileEntityCrane.MODE_COUNT - 1) {
                throw new AssertionError("Crane_Mode should clamp high values to max mode index.");
            }

            method.invoke(null, tile, (int) ID.B.Crane_Dict, 1);
            if (!tile.isCheckDict()) {
                throw new AssertionError("Crane_Dict value=1 should enable dict check.");
            }
            method.invoke(null, tile, (int) ID.B.Crane_Dict, 0);
            if (tile.isCheckDict()) {
                throw new AssertionError("Crane_Dict value=0 should disable dict check.");
            }

            method.invoke(null, tile, (int) ID.B.Crane_Red, 2);
            if (tile.getRedSignalMode() != 2) {
                throw new AssertionError("Crane_Red should keep explicit mode 2.");
            }
            method.invoke(null, tile, (int) ID.B.Crane_Red, 3);
            if (tile.getRedSignalMode() != 0) {
                throw new AssertionError("Crane_Red values above 2 should wrap to 0.");
            }

            method.invoke(null, tile, (int) ID.B.Crane_Liquid, 1);
            if (tile.getLiquidMode() != 1) {
                throw new AssertionError("Crane_Liquid should apply explicit mode value.");
            }
            method.invoke(null, tile, (int) ID.B.Crane_Energy, 2);
            if (tile.getEnergyMode() != 2) {
                throw new AssertionError("Crane_Energy should apply explicit mode value.");
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Reflection call to handleCraneBtn failed.", e);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipInvPagePacketUpdatesOpenedContainerPage(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            ServerPlayer player = FakePlayerFactory.get(level, new GameProfile(
                    UUID.fromString("00000000-0000-0000-0000-000000000009"),
                    "shincolle_ship_inv_page"));

            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in inventory-page packet test.");
            }
            ship.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 2.5D, 0F, 0F);
            if (!level.addFreshEntity(ship)) {
                throw new AssertionError("Failed to add ship for inventory-page packet test.");
            }

            ship.tame(player);
            ship.setOwnerUUID(player.getUUID());
            player.getCapability(CapaTeitokuProvider.CAPABILITY).ifPresent(capa -> capa.setPlayerUID(9009));
            ship.setStateMinor(ID.M.PlayerUID, 9009);
            ship.setStateMinor(ID.M.DrumState, 2);
            player.moveTo(ship.getX(), ship.getY(), ship.getZ());
            ship.openGUI(player);
            if (!(player.containerMenu instanceof ContainerShipInventory menu)) {
                throw new AssertionError("Ship GUI should open ContainerShipInventory in inventory-page packet test.");
            }
            if (!com.lulan.shincolle.utility.TeamHelper.checkSameOwner(player, ship)
                    || !ship.isAlive() || ship.level() != player.level()
                    || menu.getShip() != ship || !menu.stillValid(player)
                    || level.getEntity(ship.getId()) != ship) {
                throw new AssertionError("Authorized ship menu failed its server validation guards: owned="
                        + com.lulan.shincolle.utility.TeamHelper.checkSameOwner(player, ship)
                        + " alive=" + ship.isAlive()
                        + " sameLevel=" + (ship.level() == player.level())
                        + " sameMenuShip=" + (menu.getShip() == ship)
                        + " stillValid=" + menu.stillValid(player)
                        + " entityResolved=" + (level.getEntity(ship.getId()) == ship));
            }

            C2SGUIInputPacket packet = new C2SGUIInputPacket(
                    C2SGUIInputPacket.ShipBtn,
                    new int[]{ship.getId(), 0, ID.B.ShipInv_InvPage, 2});
            invokePacketHandler(packet, "handleShipBtn", player);

            int invPageCap = ship.getCapaShipInventory().getInventoryPage();
            if (invPageCap != 2) {
                throw new AssertionError(
                        "ShipInv_InvPage should update capability inventory page to 2, actual=" + invPageCap);
            }
            if (menu.getInventoryPage() != 2) {
                throw new AssertionError("ShipInv_InvPage should update opened ContainerShipInventory page to 2.");
            }

            ServerPlayer otherPlayer = FakePlayerFactory.get(level, new GameProfile(
                    UUID.fromString("00000000-0000-0000-0000-000000000010"),
                    "shincolle_ship_inv_unauthorized"));
            otherPlayer.moveTo(ship.getX(), ship.getY(), ship.getZ());
            otherPlayer.getCapability(CapaTeitokuProvider.CAPABILITY).ifPresent(capa -> capa.setPlayerUID(9010));
            C2SGUIInputPacket unauthorized = new C2SGUIInputPacket(
                    C2SGUIInputPacket.ShipBtn,
                    new int[]{ship.getId(), 0, ID.B.ShipInv_InvPage, 1});
            invokePacketHandler(unauthorized, "handleShipBtn", otherPlayer);
            if (ship.getCapaShipInventory().getInventoryPage() != 2) {
                throw new AssertionError("A non-owner must not change another ship's GUI state.");
            }

            player.closeContainer();
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void teamRuntimeEntityIdsAreNotPersisted(GameTestHelper helper) {
        CapaTeitoku source = new CapaTeitoku();
        source.setTeamMember(2, 3, 12345);
        source.setTeamSID(2, 3, 67890);
        source.setShipSelected(2, 3, true);

        CapaTeitoku loaded = new CapaTeitoku();
        loaded.deserializeNBT(source.serializeNBT());
        if (loaded.getTeamMember(2, 3) != 12345 || loaded.getTeamSID(2, 3) != -1
                || !loaded.isShipSelected(2, 3)) {
            throw new AssertionError("Ship UID and selection must survive; runtime entity ID must be invalidated.");
        }

        loaded.clearTeamEntityIDs();
        if (loaded.getTeamMember(2, 3) != 12345 || loaded.getTeamSID(2, 3) != -1) {
            throw new AssertionError("Clearing runtime entity IDs must not erase persistent team membership.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void pointerSelectionAndModeAreAppliedServerSide(GameTestHelper helper) {
        ServerPlayer player = createFollowTestOwner(helper, helper.getLevel(),
                UUID.fromString("00000000-0000-0000-0000-000000000011"),
                "shincolle_pointer_selection");
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) {
            throw new AssertionError("Test player has no CapaTeitoku capability.");
        }
        capa.setTeamMember(0, 0, 1001);
        capa.setTeamMember(0, 1, 1002);
        capa.setShipSelected(0, 0, true);

        ItemStack pointer = new ItemStack(ModItems.POINTER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, pointer);
        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SyncPlayerItem,
                new int[]{player.getId(), 0, PointerItem.MODE_GROUP}), "handleSyncPlayerItem", player);
        if (PointerItem.getMode(player.getMainHandItem()) != PointerItem.MODE_GROUP) {
            throw new AssertionError("Pointer mode was not applied to the authoritative server stack.");
        }

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetSelect,
                new int[]{player.getId(), 0, PointerItem.MODE_GROUP, 1002}), "handleSetSelect", player);
        if (!capa.isShipSelected(0, 0) || !capa.isShipSelected(0, 1)) {
            throw new AssertionError("Group mode should toggle the addressed ship without clearing the existing selection.");
        }

        invokePacketHandler(new C2SGUIInputPacket(C2SGUIInputPacket.SetSelect,
                new int[]{player.getId(), 0, PointerItem.MODE_SINGLE, 1002}), "handleSetSelect", player);
        if (capa.isShipSelected(0, 0) || !capa.isShipSelected(0, 1)) {
            throw new AssertionError("Single mode should retain only the addressed ship.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void hostileShipsParticipateInVanillaEnemyClassification(GameTestHelper helper) {
        withEntities(helper, entities -> {
            Entity entity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
            if (!(entity instanceof BasicEntityShipHostile) || !(entity instanceof Enemy)) {
                throw new AssertionError("Hostile ship must implement vanilla Enemy classification.");
            }
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void hostileBossBarSurvivesNbtReload(GameTestHelper helper) {
        withEntities(helper, entities -> {
            Entity sourceEntity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
            Entity loadedEntity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
            if (!(sourceEntity instanceof BasicEntityShipHostile source)
                    || !(loadedEntity instanceof BasicEntityShipHostile loaded)) {
                throw new AssertionError("Failed to create hostile ships for boss bar reload test.");
            }

            source.initAttrs(2);
            float savedHealth = source.getMaxHealth() * 0.35F;
            source.setHealth(savedHealth);
            CompoundTag saved = new CompoundTag();
            source.saveWithoutId(saved);

            loaded.load(saved);
            if (loaded.getScaleLevel() != 2) {
                throw new AssertionError("Boss scale level was not restored from NBT.");
            }
            if (Math.abs(loaded.getHealth() - savedHealth) > 0.01F) {
                throw new AssertionError("Loading boss bar state must not heal the boss. expected="
                        + savedHealth + " actual=" + loaded.getHealth());
            }

            ServerBossEvent firstEvent = extractBossEvent(loaded);
            if (firstEvent == null) {
                throw new AssertionError("NBT-loaded boss did not recreate its ServerBossEvent.");
            }
            loaded.creatBossEvent();
            if (extractBossEvent(loaded) != firstEvent) {
                throw new AssertionError("Boss event recreation must be idempotent.");
            }

            ServerPlayer player = createFollowTestOwner(helper, helper.getLevel(),
                    UUID.fromString("00000000-0000-0000-0000-000000000012"),
                    "shincolle_boss_bar_reload");
            loaded.startSeenByPlayer(player);
            if (!firstEvent.getPlayers().contains(player)) {
                throw new AssertionError("Tracking player was not registered with the restored boss event.");
            }

            loaded.stopSeenByPlayer(player);
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipAiSettingsClampUntrustedPacketValues(GameTestHelper helper) {
        withEntities(helper, entities -> {
            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in AI clamp test.");
            }

            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_FollowMin, Integer.MAX_VALUE);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_FollowMax, Integer.MIN_VALUE);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_FleeHP, 500);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_WpStay, -10);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_Task, 99);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_TaskSide, -1);
            ship.setStateFlag(ID.F.NoFuel, false);
            C2SGUIInputPacket.applyShipGUIButton(ship, ID.B.ShipInv_NoFuel, 1);

            if (ship.getStateMinor(ID.M.FollowMin) != 1 || ship.getStateMinor(ID.M.FollowMax) != 2
                    || ship.getStateMinor(ID.M.FleeHP) != 100 || ship.getStateMinor(ID.M.WpStay) != 0
                    || ship.getStateMinor(ID.M.Task) != 4
                    || ship.getStateMinor(ID.M.TaskSide) != 0x1FFFFF
                    || ship.getStateFlag(ID.F.NoFuel)) {
                throw new AssertionError("Ship AI packet values were not clamped to server-owned ranges.");
            }
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void friendlyTargetSelectorRejectsPassiveMobsAndUsesCustomList(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            Entity cow = entities.add(EntityType.COW.create(level));
            Entity zombie = entities.add(EntityType.ZOMBIE.create(level));
            if (!(entity instanceof BasicEntityShip ship) || cow == null || zombie == null) {
                throw new AssertionError("Failed to create entities for target selector test.");
            }
            cow.moveTo(2.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D);
            zombie.moveTo(3.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D);
            level.addFreshEntity(cow);
            ((Mob) zombie).setPersistenceRequired();
            level.addFreshEntity(zombie);

            int playerUid = 54321;
            ship.setStateMinor(ID.M.PlayerUID, playerUid);
            ship.setStateFlag(ID.F.OnSightChase, false);
            TargetHelper.Selector selector = new TargetHelper.Selector(ship);
            if (selector.test(cow)) {
                throw new AssertionError("Friendly ships must not automatically target passive mobs.");
            }
            if (!selector.test(zombie)) {
                throw new AssertionError("Friendly ships should target vanilla monsters.");
            }

            ServerDataManager.setPlayerTargetClass(playerUid, cow.getClass().getSimpleName());
            if (!selector.test(cow)) {
                throw new AssertionError("The per-player custom target class list is not used by the selector.");
            }
            ServerDataManager.setPlayerTargetClass(playerUid, cow.getClass().getSimpleName());
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void clientRuntimeHelperServerGuardSafe(GameTestHelper helper) {
        if (ClientRuntimeHelper.getClientPlayer() != null) {
            throw new AssertionError("ClientRuntimeHelper#getClientPlayer must be null on dedicated server.");
        }
        if (ClientRuntimeHelper.isControlDown()) {
            throw new AssertionError("ClientRuntimeHelper#isControlDown must be false on dedicated server.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void tooltipFallbackAndHideFlagsServerBehavior(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        ItemStack ring = new ItemStack(ModItems.MARRIAGE_RING.get());
        List<Component> ringTooltip = new ArrayList<>();
        ModItems.MARRIAGE_RING.get().appendHoverText(ring, level, ringTooltip, TooltipFlag.Default.NORMAL);
        if (ringTooltip.isEmpty()) {
            throw new AssertionError("MarriageRing tooltip fallback should provide at least one line on server.");
        }

        Item basicEquipItem = null;
        Item baseTooltipEquipItem = null;
        for (RegistryObject<Item> itemObject : ModItems.ITEMS.getEntries()) {
            Item candidate = itemObject.get();
            if (candidate instanceof BasicEquip) {
                basicEquipItem = candidate;
                try {
                    Class<?> declaringClass = candidate.getClass()
                            .getMethod("appendHoverText", ItemStack.class, Level.class, List.class, TooltipFlag.class)
                            .getDeclaringClass();
                    if (declaringClass == BasicEquip.class) {
                        baseTooltipEquipItem = candidate;
                        break;
                    }
                } catch (ReflectiveOperationException e) {
                    throw new AssertionError("Failed to inspect BasicEquip tooltip method.", e);
                }
            }
        }
        if (basicEquipItem == null) {
            throw new AssertionError("No BasicEquip item found in registry.");
        }

        if (baseTooltipEquipItem != null) {
            ItemStack equip = new ItemStack(baseTooltipEquipItem);
            equip.getOrCreateTag();
            List<Component> equipTooltip = new ArrayList<>();
            baseTooltipEquipItem.appendHoverText(equip, level, equipTooltip, TooltipFlag.Default.NORMAL);
            int hideFlags = equip.getOrCreateTag().getInt("HideFlags");
            if (hideFlags != 0 && hideFlags != 1) {
                throw new AssertionError("BasicEquip HideFlags should stay within expected range [0,1], got: "
                        + hideFlags);
            }
        }

        helper.succeed();
    }

    @GameTest(template = "arena", batch = "isolated_critical_entity_spawn_and_tick_server_safe")
    public static void criticalEntitySpawnAndTickServerSafe(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            assertCanSpawnAndTick(helper, level, ModEntities.BB_KIRISHIMA_MOB.get(), "bb_kirishima_mob");
            assertCanSpawnAndTick(helper, level, ModEntities.SS_KA.get(), "ss_ka");
            assertCanSpawnAndTick(helper, level, ModEntities.ABYSS_MISSILE.get(), "abyss_missile");
            assertCanSpawnAndTick(helper, level, ModEntities.BASIC_ENTITY_ITEM.get(), "basic_entity_item");

            helper.succeed();
        });
    }

    @GameTest(template = "arena", batch = "isolated_black_hole_special_effect_spawns_static_projectile")
    public static void blackHoleSpecialEffectSpawnsStaticProjectile(GameTestHelper helper) {
        Vec3 hostPosition = new Vec3(0.5D, helper.getLevel().getSharedSpawnPos().getY() + 1D, 0.5D);
        waitForEntityChunks(helper, () -> verifyBlackHoleSpecialEffectSpawnsStaticProjectile(helper, hostPosition),
                hostPosition);
    }

    private static void verifyBlackHoleSpecialEffectSpawnsStaticProjectile(GameTestHelper helper, Vec3 hostPosition) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity hostEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(hostEntity instanceof IShipAttackBase host)) {
                throw new AssertionError("BB_KONGOU does not implement IShipAttackBase in test context.");
            }

            hostEntity.moveTo(hostPosition.x, hostPosition.y, hostPosition.z, 0F, 0F);
            if (!level.addFreshEntity(hostEntity)) {
                throw new AssertionError("Failed to add host entity for black hole special effect test.");
            }

            double x = hostEntity.getX();
            double y = hostEntity.getY();
            double z = hostEntity.getZ();
            CombatHelper.specialAttackEffect(host, 5, new float[]{(float) x, (float) y, (float) z});

            AABB search = new AABB(x - 2D, y - 2D, z - 2D, x + 2D, y + 2D, z + 2D);
            List<EntityProjectileStatic> effects = level.getEntitiesOfClass(EntityProjectileStatic.class, search);
            effects.forEach(entities::add);
            if (effects.isEmpty()) {
                throw new AssertionError("Black hole special effect did not spawn EntityProjectileStatic.");
            }

        });
    }

    @GameTest(template = "arena")
    public static void floatingFortHeavyAttackDetonatesAndDespawns(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity hostEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            Entity targetEntity = entities.add(ModEntities.SS_KA.get().create(level));
            Entity floatingEntity = entities.add(ModEntities.FLOATING_FORT.get().create(level));

            if (!(hostEntity instanceof IShipAttackBase host)) {
                throw new AssertionError("BB_KONGOU is not IShipAttackBase in floating fort test.");
            }
            if (!(floatingEntity instanceof EntityFloatingFort floatingFort)) {
                throw new AssertionError("FLOATING_FORT entity type did not create EntityFloatingFort.");
            }
            if (targetEntity == null) {
                throw new AssertionError("Failed to create SS_KA target entity.");
            }

            hostEntity.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            targetEntity.moveTo(2.0D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(hostEntity) || !level.addFreshEntity(targetEntity)) {
                throw new AssertionError("Failed to add host or target entity for floating fort test.");
            }

            floatingFort.initAttrs(host, targetEntity, 0, (float) hostEntity.getY());
            if (!level.addFreshEntity(floatingFort)) {
                throw new AssertionError("Failed to add floating fort entity for test.");
            }

            boolean attacked = floatingFort.attackEntityWithHeavyAmmo(targetEntity);
            if (!attacked) {
                throw new AssertionError("Floating fort heavy attack should detonate when target is close.");
            }
            if (floatingFort.isAlive()) {
                throw new AssertionError("Floating fort should despawn after heavy impact attack.");
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena", batch = "hostile_searchlight_darkness", timeoutTicks = 200)
    public static void hostileSearchlightLightsDarkness(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostile(helper, entities, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearSearchlights(level, scan);
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile searchlight cleanup");
        level.setDayTime(6000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) >= 11,
                        "Fixture: daytime arena did not settle at raw brightness 11+"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearSearchlights(level, scan);
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) >= 11,
                            "Fixture: hostile must stand in bright daylight");
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should not place a light in bright daylight.");
                    level.setDayTime(18000L);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night arena did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearSearchlights(level, scan);
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) < 11,
                            "Fixture: hostile must stand in darkness");
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(!searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should place a light in darkness.");
                }).thenSucceed();
    }

    @GameTest(template = "arena", batch = "hostile_searchlight_nofuel", timeoutTicks = 200)
    public static void hostileSearchlightSkipsWhenNoFuel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostile(helper, entities, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearSearchlights(level, scan);
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile no-fuel searchlight cleanup");
        level.setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: darkness for the no-fuel searchlight did not settle"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearSearchlights(level, scan);
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) < 11,
                            "Fixture: no-fuel test must run in darkness");
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    hostile.setStateFlag(ID.F.NoFuel, true);
                    helper.assertTrue(hostile.getStateFlag(ID.F.NoFuel), "Fixture: NoFuel flag was ignored");
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should not place a light when NoFuel flag is set.");
                }).thenSucceed();
    }

    @GameTest(template = "arena", batch = "hostile_searchlight_notalive", timeoutTicks = 200)
    public static void hostileSearchlightSkipsWhenNotAlive(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostile(helper, entities, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearSearchlights(level, scan);
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile not-alive searchlight cleanup");
        level.setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: darkness for the not-alive searchlight did not settle"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearSearchlights(level, scan);
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) < 11,
                            "Fixture: not-alive test must run in darkness");
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    // This discard is the test setup, not cleanup: it creates the not-alive
                    // state that updateSearchlight() must refuse. The scope still owns removal.
                    hostile.discard();
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should not place a light when entity is not alive.");
                }).thenSucceed();
    }

    @GameTest(template = "arena", batch = "hostile_searchlight_boundaries", timeoutTicks = 200)
    public static void hostileSearchlightBrightnessBoundaries(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        BlockPos brightnessTenSource = shipPos.offset(5, 0, 0);
        BlockPos brightnessElevenSource = shipPos.offset(4, 0, 0);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostile(helper, entities, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearSearchlights(level, scan);
            level.setBlockAndUpdate(brightnessTenSource, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(brightnessElevenSource, Blocks.AIR.defaultBlockState());
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile brightness boundary cleanup");
        level.setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night brightness for the boundary test did not settle"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearSearchlights(level, scan);
                    level.setBlockAndUpdate(brightnessTenSource, Blocks.GLOWSTONE.defaultBlockState());
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) == 10,
                        "Fixture: glowstone five blocks away did not settle at raw brightness 10"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(!searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should place LIGHT_AIR at raw brightness 10.");
                    clearSearchlights(level, scan);
                    level.setBlockAndUpdate(brightnessTenSource, Blocks.AIR.defaultBlockState());
                    level.setBlockAndUpdate(brightnessElevenSource, Blocks.GLOWSTONE.defaultBlockState());
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) == 11,
                        "Fixture: glowstone four blocks away did not settle at raw brightness 11"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    hostile.setStateMinor(ID.M.LevelSearchlight, 1);
                    hostile.tickCount = 0;
                    hostile.updateSearchlight();
                    helper.assertTrue(searchlightBlocks(level, scan).isEmpty(),
                            "Searchlight should not place LIGHT_AIR at raw brightness 11.");
                    level.setBlockAndUpdate(brightnessElevenSource, Blocks.AIR.defaultBlockState());
                }).thenSucceed();
    }

    private static BasicEntityShipHostile spawnHostile(GameTestHelper helper, GameTestEntities entities,
                                                       BlockPos shipPos) {
        Entity entity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
        if (!(entity instanceof BasicEntityShipHostile hostile)) {
            throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in searchlight test.");
        }
        moveHostile(helper, hostile, shipPos);
        if (!helper.getLevel().addFreshEntity(hostile)) {
            throw new AssertionError("Failed to add hostile ship for searchlight test.");
        }
        return hostile;
    }

    private static void moveHostile(GameTestHelper helper, BasicEntityShipHostile hostile, BlockPos shipPos) {
        hostile.moveTo(shipPos.getX() + 0.5D, shipPos.getY(), shipPos.getZ() + 0.5D, 0F, 0F);
        helper.assertTrue(hostile.blockPosition().equals(shipPos),
                "Searchlight must stay at this arena's relative light position");
    }

    private static List<BlockPos> searchlightScan(BlockPos shipPos) {
        List<BlockPos> positions = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    positions.add(shipPos.offset(x, y, z));
                }
            }
        }
        return positions;
    }

    private static List<BlockPos> searchlightBlocks(ServerLevel level, List<BlockPos> positions) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                found.add(pos);
            }
        }
        return found;
    }

    private static void clearSearchlights(ServerLevel level, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    @GameTest(template = "arena", batch = "isolated_ship_pick_item_goal_respects_fuel_and_pick_flag")
    public static void shipPickItemGoalRespectsFuelAndPickFlag(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in pick-item goal test.");
            }

            // Position relative to this test's own structure: absolute world
            // coordinates are shared by every test here, and game tests run
            // concurrently, so another test's dropped items would decide the result.
            Vec3 shipPos = helper.absoluteVec(new Vec3(0.5D, 1.0D, 0.5D));
            BlockPos clearFrom = BlockPos.containing(shipPos.x - 2D, shipPos.y - 1D, shipPos.z - 2D);
            BlockPos clearTo = BlockPos.containing(shipPos.x + 2D, shipPos.y + 3D, shipPos.z + 2D);
            for (BlockPos pos : BlockPos.betweenClosed(clearFrom, clearTo)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }

            ship.moveTo(shipPos.x, shipPos.y, shipPos.z, 0F, 0F);
            if (!level.addFreshEntity(ship)) {
                throw new AssertionError("Failed to add ship entity for pick-item goal test.");
            }

            // The goal is only usable when there is something to pick up, so the
            // guard flags can only be exercised with an item actually present.
            ItemEntity bait = entities.add(new ItemEntity(level, shipPos.x + 1D, shipPos.y, shipPos.z,
                    new ItemStack(Items.STICK)));
            if (!level.addFreshEntity(bait)) {
                throw new AssertionError("Failed to add bait item for pick-item goal test.");
            }

            // [PORT] 1.10.2 -> 1.20.1: lock AI guard behavior for item pickup goal.
            ShipPickItemGoal goal = new ShipPickItemGoal(ship, 6.0F);

            ship.setStateFlag(ID.F.PickItem, true);
            ship.setStateFlag(ID.F.NoFuel, false);
            if (!goal.canUse()) {
                throw new AssertionError("ShipPickItemGoal should be usable when PickItem=true and NoFuel=false.");
            }

            ship.setStateFlag(ID.F.NoFuel, true);
            if (goal.canUse()) {
                throw new AssertionError("ShipPickItemGoal should be blocked when NoFuel=true.");
            }

            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setStateFlag(ID.F.PickItem, false);
            if (goal.canUse()) {
                throw new AssertionError("ShipPickItemGoal should be blocked when PickItem=false.");
            }

            ship.setStateFlag(ID.F.PickItem, true);
            ship.setOrderedToSit(true);
            if (goal.canUse()) {
                throw new AssertionError("ShipPickItemGoal should be blocked when ship is sitting.");
            }
            ship.setOrderedToSit(false);

            ship.setStateMinor(ID.M.CraneState, 1);
            if (goal.canUse()) {
                throw new AssertionError("ShipPickItemGoal should be blocked when CraneState > 0.");
            }
            ship.setStateMinor(ID.M.CraneState, 0);

            helper.succeed();
        });
    }

    @GameTest(template = "arena", batch = "isolated_yamato_beam_travels_after_initialization")
    public static void yamatoBeamTravelsAfterInitialization(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity hostEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(hostEntity instanceof IShipAttackBase host)) {
                throw new AssertionError("BB_KONGOU does not implement IShipAttackBase for beam travel test.");
            }

            hostEntity.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            EntityProjectileBeam beam = entities.add(
                    new EntityProjectileBeam(ModEntities.PROJECTILE_BEAM.get(), level));
            beam.initBeam(host, 1.0D, 0.0D, 0.0D, 1.0F);
            Vec3 initialPosition = beam.position();
            beam.tick();

            if (beam.position().distanceToSqr(initialPosition) < 15.99D) {
                throw new AssertionError("Yamato beam did not travel four blocks after one tick. initial="
                        + initialPosition + " actual=" + beam.position());
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena", batch = "isolated_goal_throttles_fire_on_both_tick_parities")
    public static void goalThrottlesFireOnBothTickParities(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in goal throttle parity test.");
            }

            assertStartInitializesThrottleFields(new ShipFollowOwnerGoal(ship), ship, 101,
                    "nextParticleTick");
            ShipRangeAttackGoal rangeAttackGoal = new ShipRangeAttackGoal(ship);
            assertGoalRunsEveryTick(rangeAttackGoal);
            assertStartInitializesThrottleFields(rangeAttackGoal, ship, 101,
                    "nextRepathTick");
            ShipAttackOnCollideGoal collideGoal = new ShipAttackOnCollideGoal(ship, 1.0D);
            assertGoalRunsEveryTick(collideGoal);
            assertStartInitializesThrottleFields(collideGoal, ship, 101,
                    "nextRepathTick");

            Entity carrierEntity = entities.add(ModEntities.CV_AKAGI.get().create(level));
            if (!(carrierEntity instanceof com.lulan.shincolle.entity.IShipAircraftAttack carrier)) {
                throw new AssertionError("CV_AKAGI is not IShipAircraftAttack in goal throttle parity test.");
            }
            ShipCarrierAttackGoal carrierAttackGoal = new ShipCarrierAttackGoal(carrier);
            assertGoalRunsEveryTick(carrierAttackGoal);
            assertStartInitializesThrottleFields(carrierAttackGoal, carrierEntity, 101,
                    "nextRepathTick");

            Entity airplaneEntity = entities.add(ModEntities.AIRPLANE.get().create(level));
            if (!(airplaneEntity instanceof BasicEntityAirplane airplane)) {
                throw new AssertionError("AIRPLANE is not BasicEntityAirplane in goal throttle parity test.");
            }
            ShipAircraftAttackGoal aircraftAttackGoal = new ShipAircraftAttackGoal(airplane);
            assertGoalRunsEveryTick(aircraftAttackGoal);
            assertStartInitializesThrottleFields(aircraftAttackGoal, airplane, 101,
                    "nextCirclePathTick");

            assertDeclaredIntFields(ShipFollowOwnerGoal.class, "nextParticleTick");
            assertDeclaredIntFields(ShipRangeAttackGoal.class, "nextRepathTick");
            assertDeclaredIntFields(ShipCarrierAttackGoal.class, "nextRepathTick");
            assertDeclaredIntFields(ShipAttackOnCollideGoal.class, "nextRepathTick");
            assertDeclaredIntFields(ShipAircraftAttackGoal.class, "nextCirclePathTick");

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipFollowOwnerGoalRespectsCoreGuards(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in follow-owner goal test.");
            }

            ServerPlayer owner = createFollowTestOwner(helper, level,
                    UUID.fromString("00000000-0000-0000-0000-000000000003"),
                    "shincolle_follow_owner");
            owner.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);

            ship.moveTo(24.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(ship)) {
                throw new AssertionError("Failed to add ship entity for follow-owner goal test.");
            }

            // [PORT] 1.10.2 -> 1.20.1: lock owner-follow activation and guard branches.
            ship.tame(owner);
            ship.setOwnerUUID(owner.getUUID());
            ship.setEntitySit(false);
            ship.setStateFlag(ID.F.CanFollow, true);
            ship.setStateMinor(ID.M.CraneState, 0);
            ship.setStateMinor(ID.M.NumGrudge, 120);
            ship.setStateMinor(ID.M.FollowMin, 2);
            ship.setStateMinor(ID.M.FollowMax, 6);

            ShipFollowOwnerGoal goal = new ShipFollowOwnerGoal(ship);
            boolean ownerResolved = ship.getOwner() != null;

            if (ownerResolved) {
                if (!goal.canUse()) {
                    throw new AssertionError(
                            "ShipFollowOwnerGoal should be usable with valid owner and follow conditions.");
                }

                ship.setStateFlag(ID.F.CanFollow, false);
                if (goal.canUse()) {
                    throw new AssertionError("ShipFollowOwnerGoal should be blocked when CanFollow=false.");
                }

                ship.setStateFlag(ID.F.CanFollow, true);
                ship.setStateMinor(ID.M.NumGrudge, 0);
                if (goal.canUse()) {
                    throw new AssertionError("ShipFollowOwnerGoal should be blocked when NumGrudge<=0.");
                }

                ship.setStateMinor(ID.M.NumGrudge, 120);
                ship.setStateMinor(ID.M.CraneState, 1);
                if (goal.canUse()) {
                    throw new AssertionError("ShipFollowOwnerGoal should be blocked when CraneState>=1.");
                }

                ship.setStateMinor(ID.M.CraneState, 0);
                ship.setEntitySit(true);
                if (goal.canUse()) {
                    throw new AssertionError("ShipFollowOwnerGoal should be blocked when ship is sitting.");
                }
            } else {
                if (goal.canUse()) {
                    throw new AssertionError(
                            "ShipFollowOwnerGoal should not activate when owner resolution is unavailable.");
                }
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void lightCruiserSkillAttackGoalUsesLegacyPriority(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            assertLightCruiserGoalPriority(helper, level, ModEntities.CL_TENRYUU.get(), "cl_tenryuu");
            assertLightCruiserGoalPriority(helper, level, ModEntities.CL_TATSUTA.get(), "cl_tatsuta");

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    /**
     * A mount that its host is not riding is an orphan and removes itself.
     * <p>
     * This test previously asserted the opposite: that such a mount chases and teleports to its
     * host. That behaviour was added by the port and is what made discarded mounts pile up around
     * a ship, which leaves a duplicate mount behind. Upstream 1.10.2 kills the mount instead
     * ({@code host.getRidingEntity() != this -> setDead()} in BasicEntityMount.onUpdate). The
     * assertion was inverted on 2026-09-09 by the project owner's decision.
     */
    public static void mountWithoutItsHostRidingIsDiscarded(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity hostEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(hostEntity instanceof BasicEntityShip host)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in mount-orphan test.");
            }

            Entity mountEntity = entities.add(ModEntities.MOUNT_BAH.get().create(level));
            if (!(mountEntity instanceof BasicEntityMount mount)) {
                throw new AssertionError("MOUNT_BAH is not BasicEntityMount in mount-orphan test.");
            }

            host.moveTo(48.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            mount.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);

            if (!level.addFreshEntity(host)) {
                throw new AssertionError("Failed to add host ship entity in mount-orphan test.");
            }
            if (!level.addFreshEntity(mount)) {
                throw new AssertionError("Failed to add mount entity in mount-orphan test.");
            }

            mount.setHost(host);
            mount.setAIList();

            double initialDistSq = mount.distanceToSqr(host);
            if (initialDistSq <= 1024.0D) {
                throw new AssertionError("Mount-orphan test requires long initial distance. actual=" + initialDistSq);
            }

            for (int i = 0; i < 20; i++) {
                mount.tick();
                if (mount.isRemoved()) {
                    break;
                }
            }

            if (!mount.isRemoved()) {
                throw new AssertionError("Mount whose host is not riding it should be discarded, not chased to"
                        + " the host. finalDistSq=" + mount.distanceToSqr(host));
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void mountFollowHostBlockedWhenRidden(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity hostEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(hostEntity instanceof BasicEntityShip host)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in mount-ridden test.");
            }

            Entity mountEntity = entities.add(ModEntities.MOUNT_BAH.get().create(level));
            if (!(mountEntity instanceof BasicEntityMount mount)) {
                throw new AssertionError("MOUNT_BAH is not BasicEntityMount in mount-ridden test.");
            }

            ServerPlayer rider = createFollowTestOwner(helper, level,
                    UUID.fromString("00000000-0000-0000-0000-000000000007"),
                    "shincolle_mount_rider");

            host.moveTo(48.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            mount.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            rider.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);

            if (!level.addFreshEntity(host)) {
                throw new AssertionError("Failed to add host ship entity in mount-ridden test.");
            }
            if (!level.addFreshEntity(mount)) {
                throw new AssertionError("Failed to add mount entity in mount-ridden test.");
            }

            mount.setHost(host);
            mount.setAIList();

            if (!rider.startRiding(mount, true)) {
                throw new AssertionError("Failed to mount rider onto BasicEntityMount in mount-ridden test.");
            }

            double initialDistSq = mount.distanceToSqr(host);
            if (initialDistSq <= 1024.0D) {
                throw new AssertionError("Mount-ridden test requires long initial distance. actual=" + initialDistSq);
            }

            for (int i = 0; i < 20; i++) {
                mount.tick();
            }

            double finalDistSq = mount.distanceToSqr(host);
            if (finalDistSq < 256.0D) {
                throw new AssertionError("Mount follow should be blocked while ridden. finalDistSq=" + finalDistSq);
            }

            rider.stopRiding();
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipSpawnEggSpecificClassPriorityAndLegacyTypeConversion(GameTestHelper helper) {
        ItemStack classOnly = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        ShipSpawnEgg.setShipClass(classOnly, ID.ShipClass.DDShimakaze);

        ItemStack mixed = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        CompoundTag mixedTag = mixed.getOrCreateTag();
        mixedTag.putByte("BuildType", (byte) 1);
        mixedTag.putInt(ShipSpawnEgg.TAG_SHIP_TYPE, ID.ShipClass.DDShimakaze + 2);

        int convertedClass = ShipSpawnEgg.getShipClass(mixed);
        if (convertedClass != ID.ShipClass.DDShimakaze) {
            throw new AssertionError("Legacy ShipType metadata conversion failed. expected="
                    + ID.ShipClass.DDShimakaze + " actual=" + convertedClass);
        }

        String expectedDescription = classOnly.getDescriptionId();
        String actualDescription = mixed.getDescriptionId();
        if (!expectedDescription.equals(actualDescription)) {
            throw new AssertionError("Specific-class egg name should override BuildType name. expected="
                    + expectedDescription + " actual=" + actualDescription);
        }

        int expectedIcon = ShipSpawnEgg.getEggIcon(classOnly);
        int actualIcon = ShipSpawnEgg.getEggIcon(mixed);
        if (expectedIcon != actualIcon) {
            throw new AssertionError("Specific-class egg icon should override BuildType icon. expected="
                    + expectedIcon + " actual=" + actualIcon);
        }

        ItemStack hostileLegacy = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        hostileLegacy.getOrCreateTag().putInt(ShipSpawnEgg.TAG_SHIP_TYPE,
                ShipSpawnEgg.MOB_OFFSET + ID.ShipClass.DDI + 2);
        int hostileConverted = ShipSpawnEgg.getShipClass(hostileLegacy);
        int expectedHostileClass = ShipSpawnEgg.MOB_OFFSET + ID.ShipClass.DDI;
        if (hostileConverted != expectedHostileClass) {
            throw new AssertionError("Hostile legacy ShipType metadata conversion failed. expected="
                    + expectedHostileClass + " actual=" + hostileConverted);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipSpawnEggIconMappingMatchesLegacyCategories(GameTestHelper helper) {
        ItemStack smallBuild = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        smallBuild.getOrCreateTag().putByte("BuildType", (byte) 0);
        if (ShipSpawnEgg.getEggIcon(smallBuild) != 0) {
            throw new AssertionError("Small build egg icon mismatch. expected=0 actual="
                    + ShipSpawnEgg.getEggIcon(smallBuild));
        }

        ItemStack largeBuild = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        largeBuild.getOrCreateTag().putByte("BuildType", (byte) 1);
        if (ShipSpawnEgg.getEggIcon(largeBuild) != 1) {
            throw new AssertionError("Large build egg icon mismatch. expected=1 actual="
                    + ShipSpawnEgg.getEggIcon(largeBuild));
        }

        assertEggIconForShipClass(ID.ShipClass.DDI, 2);
        assertEggIconForShipClass(ID.ShipClass.CLTenryuu, 3);
        assertEggIconForShipClass(ID.ShipClass.CAAtago, 4);
        assertEggIconForShipClass(ID.ShipClass.BBKongou, 5);
        assertEggIconForShipClass(ID.ShipClass.APWA, 6);
        assertEggIconForShipClass(ID.ShipClass.SSKA, 7);
        assertEggIconForShipClass(ID.ShipClass.CVWD, 8);
        assertEggIconForShipClass(ID.ShipClass.CVHime, 9);
        assertEggIconForShipClass(ID.ShipClass.CVKaga, 10);

        assertEggIconForShipClass(ID.ShipClass.DDI + ShipSpawnEgg.MOB_OFFSET, 2);
        assertEggIconForShipClass(ID.ShipClass.CVKaga + ShipSpawnEgg.MOB_OFFSET, 10);

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipSpawnEggModelLayerAssignmentsMatchLegacy(GameTestHelper helper) {
        // [PORT] 1.10.2 -> 1.20.1: lock legacy icon->texture assignment to avoid silent
        // model drift in spawn eggs.
        assertModelLayer0("ship_spawn_egg.json", "shincolle_kai:item/ship_spawn_egg_primary");
        assertModelLayer0("ship_spawn_egg_l.json", "shincolle_kai:item/ship_spawn_egg_l");
        assertModelLayer0("ship_spawn_egg_dd.json", "shincolle_kai:item/ship_spawn_egg_0");
        assertModelLayer0("ship_spawn_egg_cl.json", "shincolle_kai:item/ship_spawn_egg_1");
        assertModelLayer0("ship_spawn_egg_ca.json", "shincolle_kai:item/ship_spawn_egg_2");
        assertModelLayer0("ship_spawn_egg_bb.json", "shincolle_kai:item/ship_spawn_egg_3");
        assertModelLayer0("ship_spawn_egg_ap.json", "shincolle_kai:item/ship_spawn_egg_4");
        assertModelLayer0("ship_spawn_egg_ss.json", "shincolle_kai:item/ship_spawn_egg_5");
        assertModelLayer0("ship_spawn_egg_wd.json", "shincolle_kai:item/ship_spawn_egg_6");
        assertModelLayer0("ship_spawn_egg_hime.json", "shincolle_kai:item/ship_spawn_egg_7");
        assertModelLayer0("ship_spawn_egg_cv.json", "shincolle_kai:item/ship_spawn_egg_8");

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void hostileGoalListContainsWanderAndOpenDoor(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity entity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(level));
            if (!(entity instanceof BasicEntityShipHostile hostile)) {
                throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in hostile goal list test.");
            }

            hostile.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(hostile)) {
                throw new AssertionError("Failed to add hostile ship for goal list test.");
            }

            invokeNoArgProtected(hostile, "clearAITasks");
            invokeNoArgProtected(hostile, "setAIList");

            GoalSelector selector = extractGoalSelector(hostile);
            boolean hasWander = false;
            boolean hasOpenDoor = false;

            for (WrappedGoal wrappedGoal : selector.getAvailableGoals()) {
                Goal goal = wrappedGoal.getGoal();
                if (goal instanceof ShipHostileWanderGoal) {
                    hasWander = true;
                }
                if (goal instanceof ShipOpenDoorGoal) {
                    hasOpenDoor = true;
                }
            }

            if (!hasWander || !hasOpenDoor) {
                throw new AssertionError("Hostile goal list missing expected mobility goals. hasWander="
                        + hasWander + " hasOpenDoor=" + hasOpenDoor);
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void hostileTargetSelectorHoldsOnlyTheAuthorityGoal(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity entity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(level));
            if (!(entity instanceof BasicEntityShipHostile hostile)) {
                throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in target-priority test.");
            }

            hostile.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(hostile)) {
                throw new AssertionError("Failed to add hostile ship for target-priority test.");
            }

            invokeNoArgProtected(hostile, "clearAITargetTasks");
            invokeNoArgProtected(hostile, "setAITargetList");

            GoalSelector targetSelector = extractTargetSelector(hostile);
            int authorityPriority = findGoalPriority(targetSelector, ShipTargetAuthorityGoal.class);

            if (authorityPriority != 1) {
                throw new AssertionError("Hostile target authority priority mismatch. expected=1 actual="
                        + authorityPriority);
            }
            if (targetSelector.getAvailableGoals().size() != 1) {
                throw new AssertionError("Hostile target selector must hold only the target authority goal. goals="
                        + targetSelector.getAvailableGoals().size());
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void hostileShipEggDropRatesMatchScaleLevels(GameTestHelper helper) {
        withEntities(helper, entities -> {
            Entity entity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(helper.getLevel()));
            if (!(entity instanceof BasicEntityShipHostile hostile)) {
                throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in egg drop test.");
            }

            final int samples = 3000;
            int[] minimumDrops = {450, 850, 2550, samples};
            int[] maximumDrops = {750, 1150, 2850, samples};
            int expectedShipClass = hostile.getShipClass();

            for (int scaleLevel = 0; scaleLevel <= 3; scaleLevel++) {
                hostile.initAttrs(scaleLevel);
                int drops = 0;
                for (int attempt = 0; attempt < samples; attempt++) {
                    ItemStack egg = hostile.getDropEgg();
                    if (!egg.isEmpty()) {
                        if (ShipSpawnEgg.getShipClass(egg) != expectedShipClass) {
                            throw new AssertionError("Hostile drop egg lost its ship class.");
                        }
                        drops++;
                    }
                }

                if (drops < minimumDrops[scaleLevel] || drops > maximumDrops[scaleLevel]) {
                    throw new AssertionError("Unexpected hostile egg drop rate for scale=" + scaleLevel
                            + " drops=" + drops);
                }
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena", batch = "isolated_hostile_range_target_goal_acquires_friendly_ship")
    public static void hostileTargetAuthorityAcquiresFriendlyShip(GameTestHelper helper) {
        double entityY = helper.getLevel().getSharedSpawnPos().getY() + 1D;
        Vec3 hostilePosition = new Vec3(0.5D, entityY, 0.5D);
        Vec3 friendlyPosition = new Vec3(4.5D, entityY, 0.5D);
        waitForEntityChunks(helper,
                GameTestVerification.namedFailure(
                        () -> verifyHostileTargetAuthorityAcquiresFriendlyShip(helper, hostilePosition, friendlyPosition)),
                hostilePosition, friendlyPosition);
    }

    private static void verifyHostileTargetAuthorityAcquiresFriendlyShip(GameTestHelper helper,
                                                                          Vec3 hostilePosition,
                                                                          Vec3 friendlyPosition) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity hostileEntity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(level));
            Entity friendlyEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));

            if (!(hostileEntity instanceof BasicEntityShipHostile hostile)) {
                throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in hostile target-acquire test.");
            }
            if (!(friendlyEntity instanceof BasicEntityShip friendly)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in hostile target-acquire test.");
            }

            hostile.moveTo(hostilePosition.x, hostilePosition.y, hostilePosition.z, 0F, 0F);
            friendly.moveTo(friendlyPosition.x, friendlyPosition.y, friendlyPosition.z, 0F, 0F);

            if (!level.addFreshEntity(hostile)) {
                throw new AssertionError("Failed to add hostile ship for hostile target-acquire test.");
            }
            if (!level.addFreshEntity(friendly)) {
                throw new AssertionError("Failed to add friendly ship for hostile target-acquire test.");
            }

            invokeNoArgProtected(hostile, "clearAITargetTasks");
            invokeNoArgProtected(hostile, "setAITargetList");

            GoalSelector selector = extractTargetSelector(hostile);
            ShipTargetAuthorityGoal rangeGoal = null;
            for (WrappedGoal wrappedGoal : selector.getAvailableGoals()) {
                if (wrappedGoal.getGoal() instanceof ShipTargetAuthorityGoal goal) {
                    rangeGoal = goal;
                    break;
                }
            }

            if (rangeGoal == null) {
                throw new AssertionError("Hostile target selector has no ShipTargetAuthorityGoal instance.");
            }

            rangeGoal.tick();
            Entity selected = hostile.getEntityTarget();
            if (!(selected instanceof BasicEntityShip)) {
                throw new AssertionError("Hostile acquired unexpected target type. expected=friendly ship actual="
                        + (selected == null ? "null" : selected.getType().toShortString()));
            }

        });
    }

    @GameTest(template = "arena", batch = "isolated_friendly_range_target_goal_acquires_hostile_ship")
    public static void friendlyTargetAuthorityAcquiresHostileShip(GameTestHelper helper) {
        Vec3 friendlyPos = helper.absoluteVec(new Vec3(0.5D, 1.0D, 0.5D));
        Vec3 hostilePos = helper.absoluteVec(new Vec3(4.5D, 1.0D, 0.5D));
        // addFreshEntity can succeed while a neighbouring chunk's entity section is still HIDDEN.
        // Wait before creating the synchronous fixture so its spatial query can observe both ships.
        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(helper.getLevel().isPositionEntityTicking(BlockPos.containing(friendlyPos)),
                    "Waiting for the friendly ship's chunk to tick entities");
            helper.assertTrue(helper.getLevel().isPositionEntityTicking(BlockPos.containing(hostilePos)),
                    "Waiting for the hostile ship's chunk to tick entities");
        }).thenExecute(GameTestVerification.namedFailure(
                () -> verifyFriendlyTargetAuthorityAcquiresHostileShip(helper, friendlyPos, hostilePos)))
                .thenSucceed();
    }

    private static void verifyFriendlyTargetAuthorityAcquiresHostileShip(GameTestHelper helper,
                                                                         Vec3 friendlyPos, Vec3 hostilePos) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();

            Entity friendlyEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            Entity hostileEntity = entities.add(ModEntities.BB_KIRISHIMA_MOB.get().create(level));

            if (!(friendlyEntity instanceof BasicEntityShip friendly)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in friendly target-acquire test.");
            }
            if (!(hostileEntity instanceof BasicEntityShipHostile hostile)) {
                throw new AssertionError("BB_KIRISHIMA_MOB is not BasicEntityShipHostile in friendly target-acquire test.");
            }

            // Keep the line-of-sight corridor explicit even though the fixed flat world leaves it clear.
            BlockPos clearFrom = BlockPos.containing(
                    Math.min(friendlyPos.x, hostilePos.x) - 1D, friendlyPos.y - 1D, friendlyPos.z - 1D);
            BlockPos clearTo = BlockPos.containing(
                    Math.max(friendlyPos.x, hostilePos.x) + 1D, friendlyPos.y + 3D, friendlyPos.z + 1D);
            for (BlockPos pos : BlockPos.betweenClosed(clearFrom, clearTo)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }

            friendly.moveTo(friendlyPos.x, friendlyPos.y, friendlyPos.z, 0F, 0F);
            hostile.moveTo(hostilePos.x, hostilePos.y, hostilePos.z, 0F, 0F);

            if (!level.addFreshEntity(friendly)) {
                throw new AssertionError("Failed to add friendly ship for friendly target-acquire test.");
            }
            if (!level.addFreshEntity(hostile)) {
                throw new AssertionError("Failed to add hostile ship for friendly target-acquire test.");
            }

            invokeNoArgProtected(friendly, "clearAITargetTasks");
            invokeNoArgProtected(friendly, "setAITargetList");

            GoalSelector selector = extractTargetSelector(friendly);
            ShipTargetAuthorityGoal rangeGoal = null;
            for (WrappedGoal wrappedGoal : selector.getAvailableGoals()) {
                if (wrappedGoal.getGoal() instanceof ShipTargetAuthorityGoal goal) {
                    rangeGoal = goal;
                    break;
                }
            }

            if (rangeGoal == null) {
                throw new AssertionError("Friendly target selector has no ShipTargetAuthorityGoal instance.");
            }

            rangeGoal.tick();
            Entity selected = friendly.getEntityTarget();
            if (!(selected instanceof BasicEntityShipHostile)) {
                throw new AssertionError("Friendly acquired unexpected target type. expected=hostile ship actual="
                        + (selected == null ? "null" : selected.getType().toShortString())
                        + (selected != null ? " id=" + selected.getId() : "")
                        + " selfId=" + friendly.getId());
            }
        });
    }

    @GameTest(template = "arena")
    public static void shipCalcRollTablesExcludeRemovedKanmusuClasses(GameTestHelper helper) {
        Set<Integer> forbiddenSmall = new HashSet<>();
        forbiddenSmall.add((int) ID.ShipClass.DDAkatsuki);
        forbiddenSmall.add((int) ID.ShipClass.DDHibiki);
        forbiddenSmall.add((int) ID.ShipClass.DDIkazuchi);
        forbiddenSmall.add((int) ID.ShipClass.DDInazuma);
        forbiddenSmall.add((int) ID.ShipClass.DDShimakaze);
        forbiddenSmall.add((int) ID.ShipClass.SSU511);
        forbiddenSmall.add((int) ID.ShipClass.SSRo500);
        forbiddenSmall.add((int) ID.ShipClass.CLTenryuu);
        forbiddenSmall.add((int) ID.ShipClass.CLTatsuta);
        forbiddenSmall.add((int) ID.ShipClass.CAAtago);
        forbiddenSmall.add((int) ID.ShipClass.CATakao);

        Set<Integer> forbiddenLarge = new HashSet<>();
        forbiddenLarge.add((int) ID.ShipClass.BBKongou);
        forbiddenLarge.add((int) ID.ShipClass.BBHiei);
        forbiddenLarge.add((int) ID.ShipClass.BBHaruna);
        forbiddenLarge.add((int) ID.ShipClass.BBKirishima);
        forbiddenLarge.add((int) ID.ShipClass.CVKaga);
        forbiddenLarge.add((int) ID.ShipClass.CVAkagi);
        forbiddenLarge.add((int) ID.ShipClass.BBNagato);
        forbiddenLarge.add((int) ID.ShipClass.BBYamato);

        RandomSource random = RandomSource.create(0x5C0FFEE);

        for (int i = 0; i < 2048; i++) {
            int[] matsSmall = new int[]{
                    60 + random.nextInt(700),
                    60 + random.nextInt(700),
                    60 + random.nextInt(700),
                    60 + random.nextInt(700)
            };
            int rolledSmall = ((com.lulan.shincolle.shipdata.ShipChoice.BuiltIn) ShipCalc.rollShipType(0, matsSmall, random)).shipClass();
            if (forbiddenSmall.contains(rolledSmall)) {
                throw new AssertionError("Small build roll returned forbidden class: " + rolledSmall);
            }

            int[] matsLarge = new int[]{
                    200 + random.nextInt(2400),
                    200 + random.nextInt(2400),
                    200 + random.nextInt(2400),
                    200 + random.nextInt(2400)
            };
            int rolledLarge = ((com.lulan.shincolle.shipdata.ShipChoice.BuiltIn) ShipCalc.rollShipType(1, matsLarge, random)).shipClass();
            if (forbiddenLarge.contains(rolledLarge)) {
                throw new AssertionError("Large build roll returned forbidden class: " + rolledLarge);
            }
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void largeShipyardMultiblockReformsAfterStaleCoreCleanup(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        // [PORT] 1.10.2 -> 1.20.1: keep this fixture near template height so low-Y
        // worlds are covered by regression tests.
        BlockPos core = helper.absolutePos(new BlockPos(2, 4, 2));

        // Base layer: full 3x3 polymetal
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlock(core.offset(dx, -2, dz), ModBlocks.POLYMETAL.get().defaultBlockState(), 3);
            }
        }

        // Mid layer: four polymetal corners
        level.setBlock(core.offset(-1, -1, -1), ModBlocks.POLYMETAL.get().defaultBlockState(), 3);
        level.setBlock(core.offset(-1, -1, 1), ModBlocks.POLYMETAL.get().defaultBlockState(), 3);
        level.setBlock(core.offset(1, -1, -1), ModBlocks.POLYMETAL.get().defaultBlockState(), 3);
        level.setBlock(core.offset(1, -1, 1), ModBlocks.POLYMETAL.get().defaultBlockState(), 3);

        // Top center: heavy grudge core block
        level.setBlock(core, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);

        BlockPos staleCorePos = core.offset(6, 0, 0);
        if (!(level.getBlockEntity(core) instanceof TileMultiGrudgeHeavy coreTile)) {
            throw new AssertionError("Large shipyard core tile was not created.");
        }
        coreTile.setCorePos(staleCorePos);

        BlockPos polyPos = core.offset(-1, -1, -1);
        if (!(level.getBlockEntity(polyPos) instanceof BasicTileMulti polyTile)) {
            throw new AssertionError("Polymetal multiblock tile was not created.");
        }
        polyTile.setCorePos(staleCorePos);

        int formType = MulitBlockHelper.checkMultiBlockForm(level, core.getX(), core.getY(), core.getZ());
        if (formType <= 0) {
            throw new AssertionError("Large shipyard form check failed after stale core cleanup: " + formType);
        }
        MulitBlockHelper.setupStructure(level, core.getX(), core.getY(), core.getZ(), formType);

        if (!(level.getBlockEntity(core) instanceof TileMultiGrudgeHeavy formedCore) || !formedCore.hasCorePos()) {
            throw new AssertionError("Large shipyard core was not formed after stale core cleanup.");
        }
        if (!formedCore.getCorePos().equals(core)) {
            throw new AssertionError("Core position mismatch after structure setup: " + formedCore.getCorePos());
        }

        if (!(level.getBlockEntity(polyPos) instanceof BasicTileMulti formedPoly) || !formedPoly.hasCorePos()) {
            throw new AssertionError("Polymetal tile did not join formed structure.");
        }
        if (!formedPoly.getCorePos().equals(core)) {
            throw new AssertionError("Polymetal core position mismatch: " + formedPoly.getCorePos());
        }

        // Verify helper path also sees structure as occupied after successful setup.
        int checkResult = MulitBlockHelper.checkMultiBlockForm(level, core.getX(), core.getY(), core.getZ());
        if (checkResult != -1) {
            throw new AssertionError("Structure occupancy check should fail once formed, got: " + checkResult);
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipyardsRejectInvalidBuildsAndAllowInstantConstruction(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos largePos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(largePos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(largePos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(largePos) instanceof TileMultiGrudgeHeavy large)) {
            throw new AssertionError("Large shipyard tile was not created.");
        }
        large.setCorePos(large.getBlockPos());
        helper.assertTrue(large.hasCorePos(), "Construction fixture must represent a formed large core");
        large.setBuildType(1);
        large.setPowerGoal(1); // Simulates stale saved state from an earlier valid recipe.
        for (int i = 0; i < 4; i++) {
            large.setMatStock(i, 1000);
            large.setMatBuild(i, 1); // Below LargeRecipes.MIN_MATERIAL.
        }
        if (large.canBuild()) {
            throw new AssertionError("Large shipyard accepted an invalid material recipe.");
        }

        BlockPos smallPos = helper.absolutePos(new BlockPos(6, 2, 2));
        level.setBlock(smallPos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(smallPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(smallPos) instanceof TileEntitySmallShipyard small)) {
            throw new AssertionError("Small shipyard tile was not created.");
        }
        small.setBuildType(3);
        small.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_END,
                new ItemStack(ModItems.INSTANT_CON_MAT.get()));
        TileEntitySmallShipyard.serverTick(level, smallPos, level.getBlockState(smallPos), small);
        if (small.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_END).isEmpty()) {
            throw new AssertionError("Small shipyard consumed instant material without valid inputs.");
        }

        for (int material = 0; material < 4; material++) {
            small.setMatStock(material, 16);
            small.setMatBuild(material, 16);
        }
        TileEntitySmallShipyard.serverTick(level, smallPos, level.getBlockState(smallPos), small);
        if (!small.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_END).isEmpty()) {
            throw new AssertionError("Small shipyard did not consume instant material for a valid build.");
        }
        if (small.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_OUTPUT).isEmpty()) {
            throw new AssertionError("Instant construction did not complete the valid small build.");
        }
        for (int material = 0; material < 4; material++) {
            if (small.getMatBuild(material) != 16) {
                throw new AssertionError("Small shipyard forgot selected material amount " + material);
            }
        }

        for (int material = 0; material < 4; material++) {
            large.setMatStock(material, 100);
            large.setMatBuild(material, 100);
        }
        large.setBuildType(1);
        large.setPowerConsumed(LargeRecipes.calculateFuelCost(400));
        TileMultiGrudgeHeavy.serverTick(level, largePos, level.getBlockState(largePos), large);
        if (large.getInventory().getStackInSlot(TileMultiGrudgeHeavy.SLOT_OUTPUT).isEmpty()) {
            throw new AssertionError("Prepared construction did not complete the valid large build.");
        }
        for (int material = 0; material < 4; material++) {
            if (large.getMatBuild(material) != 100) {
                throw new AssertionError("Large shipyard forgot selected material amount " + material);
            }
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void smallShipyardProcessesUnifiedMaterialAndFuelInputs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shipyardPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shipyardPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(shipyardPos) instanceof TileEntitySmallShipyard shipyard)) {
            throw new AssertionError("Small shipyard tile was not created for unified input test.");
        }

        shipyard.getInventory().setStackInSlot(0, new ItemStack(ModItems.ABYSS_METAL.get()));
        shipyard.getInventory().setStackInSlot(1, new ItemStack(Items.COAL));
        shipyard.getInventory().setStackInSlot(2, new ItemStack(ModItems.POLYMETAL_NODULE.get()));
        shipyard.getInventory().setStackInSlot(3, new ItemStack(ModItems.GRUDGE.get()));
        shipyard.getInventory().setStackInSlot(4, new ItemStack(ModItems.AMMO.get()));

        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);

        for (int material = 0; material < 4; material++) {
            if (shipyard.getMatStock(material) <= 0) {
                throw new AssertionError("Unified input did not add small shipyard stock " + material);
            }
        }
        if (shipyard.getPowerRemained() <= 0) {
            throw new AssertionError("Unified input did not convert coal into small shipyard power.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void smallShipyardAcceptsLavaContainersThroughFuelSlot(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shipyardPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shipyardPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(shipyardPos) instanceof TileEntitySmallShipyard shipyard)) {
            throw new AssertionError("Small shipyard tile was not created for lava bucket slot test.");
        }

        ItemStack lavaBucket = new ItemStack(Items.LAVA_BUCKET);
        if (!shipyard.isItemValidForSlot(4, lavaBucket)) {
            throw new AssertionError("Small shipyard fuel slot rejected a lava bucket.");
        }
        if (shipyard.isItemValidForSlot(4, new ItemStack(Items.WATER_BUCKET))) {
            throw new AssertionError("Small shipyard fuel slot accepted a water bucket.");
        }

        FakePlayer player = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("8bca041a-83ae-48b3-9937-59dbfa4d7e52"), "shipyard_lava_slot"));
        player.setPos(shipyardPos.getX() + 0.5, shipyardPos.getY() + 0.5, shipyardPos.getZ() + 0.5);
        ContainerSmallShipyard menu = new ContainerSmallShipyard(1, player.getInventory(), shipyard);
        if (menu.getSlot(ContainerSmallShipyard.CONTAINER_OUTPUT_SLOT).x != 33
                || menu.getSlot(ContainerSmallShipyard.CONTAINER_OUTPUT_SLOT).y != 53) {
            throw new AssertionError("Empty-container output is not directly below the grudge input.");
        }
        player.getInventory().setItem(9, lavaBucket);
        menu.quickMoveStack(player, ContainerSmallShipyard.SHIPYARD_SLOT_COUNT);
        if (!shipyard.getInventory().getStackInSlot(4).is(Items.LAVA_BUCKET)) {
            throw new AssertionError("Small shipyard quick-move did not place the lava bucket in the fuel slot.");
        }
        for (int slot = 0; slot < ContainerSmallShipyard.FUEL_SLOT; slot++) {
            if (!shipyard.getInventory().getStackInSlot(slot).isEmpty()) {
                throw new AssertionError("Small shipyard quick-move placed lava in material slot " + slot);
            }
        }
        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);

        ItemStack remainder = shipyard.getInventory()
                .getStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT);
        if (!remainder.is(Items.BUCKET) || remainder.getCount() != 1) {
            throw new AssertionError("Small shipyard did not send the empty bucket to the output slot: "
                    + remainder);
        }
        if (!shipyard.getInventory().getStackInSlot(4).isEmpty()) {
            throw new AssertionError("Small shipyard did not clear the lava input slot after consumption.");
        }
        if (!shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_OUTPUT).isEmpty()) {
            throw new AssertionError("Empty bucket incorrectly occupied the build output slot.");
        }
        int expectedPower = (int) (20000 * shipyard.getFuelMagni());
        if (shipyard.getPowerRemained() != expectedPower) {
            throw new AssertionError("Small shipyard converted the lava bucket to the wrong power value. expected="
                    + expectedPower + " actual=" + shipyard.getPowerRemained());
        }

        shipyard.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT, ItemStack.EMPTY);
        shipyard.setPowerRemained(0);
        ItemStack lavaTank = new ItemStack(ModItems.SHIP_TANK.get());
        IFluidHandlerItem tankHandler = lavaTank.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElseThrow(
                () -> new AssertionError("Ship tank did not expose an item fluid handler."));
        if (tankHandler.fill(new FluidStack(Fluids.LAVA, 2500), IFluidHandler.FluidAction.EXECUTE) != 2500) {
            throw new AssertionError("Could not prepare a ship tank with 2,500 mB of lava.");
        }
        if (!shipyard.isItemValidForSlot(4, lavaTank)) {
            throw new AssertionError("Small shipyard fuel slot rejected a lava-filled fluid container.");
        }

        player.getInventory().setItem(10, lavaTank);
        menu.quickMoveStack(player, ContainerSmallShipyard.SHIPYARD_SLOT_COUNT + 1);
        if (!shipyard.getInventory().getStackInSlot(4).is(ModItems.SHIP_TANK.get())) {
            throw new AssertionError("Small shipyard quick-move did not place the lava tank in the fuel slot.");
        }
        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);

        ItemStack retainedTank = shipyard.getInventory().getStackInSlot(4);
        IFluidHandlerItem retainedTankHandler = retainedTank.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                .orElseThrow(() -> new AssertionError("Retained ship tank lost its item fluid handler."));
        if (retainedTankHandler.getFluidInTank(0).getAmount() != 1500) {
            throw new AssertionError("Small shipyard ejected a tank before draining all lava.");
        }
        if (!shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT).isEmpty()) {
            throw new AssertionError("Small shipyard output a tank that still contained lava.");
        }

        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);
        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);

        ItemStack drainedTank = shipyard.getInventory()
                .getStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT);
        IFluidHandlerItem drainedTankHandler = drainedTank.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM)
                .orElseThrow(() -> new AssertionError("Drained ship tank lost its item fluid handler."));
        if (!drainedTankHandler.getFluidInTank(0).isEmpty()) {
            throw new AssertionError("Small shipyard did not drain one bucket of lava from the fluid container.");
        }
        int expectedTankPower = (int) (20000 * shipyard.getFuelMagni() * 2.5F);
        if (shipyard.getPowerRemained() != expectedTankPower) {
            throw new AssertionError("Small shipyard converted the lava fluid container to the wrong power value. "
                    + "expected=" + expectedTankPower + " actual=" + shipyard.getPowerRemained());
        }

        shipyard.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT, ItemStack.EMPTY);
        shipyard.setPowerRemained(shipyard.getPowerMax());
        player.getInventory().setItem(11, new ItemStack(Items.LAVA_BUCKET));
        menu.quickMoveStack(player, ContainerSmallShipyard.SHIPYARD_SLOT_COUNT + 2);
        TileEntitySmallShipyard.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);
        if (!shipyard.getInventory().getStackInSlot(4).is(Items.LAVA_BUCKET)) {
            throw new AssertionError("Full fuel storage did not retain one lava bucket in the fuel slot.");
        }
        if (!shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_CONTAINER_OUTPUT).isEmpty()) {
            throw new AssertionError("Full fuel storage emitted an empty bucket without consuming lava.");
        }
        for (int slot = 0; slot < ContainerSmallShipyard.FUEL_SLOT; slot++) {
            if (!shipyard.getInventory().getStackInSlot(slot).isEmpty()) {
                throw new AssertionError("Quick-moved lava entered material slot " + slot);
            }
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipyardsAcceptLavaThroughFluidCapability(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos smallPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(smallPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(smallPos) instanceof TileEntitySmallShipyard small)) {
            throw new AssertionError("Small shipyard tile was not created for fluid test.");
        }
        IFluidHandler smallFluid = small.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(
                () -> new AssertionError("Small shipyard did not expose a fluid handler."));
        assertLavaFuelConversion(smallFluid, small.getPowerRemained(), small.getFuelMagni(),
                () -> TileEntitySmallShipyard.serverTick(level, smallPos, level.getBlockState(smallPos), small),
                small::getPowerRemained, "small shipyard");

        BlockPos largePos = helper.absolutePos(new BlockPos(6, 2, 2));
        level.setBlock(largePos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(largePos) instanceof TileMultiGrudgeHeavy large)) {
            throw new AssertionError("Large shipyard tile was not created for fluid test.");
        }
        large.setCorePos(large.getBlockPos());
        helper.assertTrue(large.hasCorePos(), "Fluid fixture must represent a formed large core");
        IFluidHandler largeFluid = large.getCapability(ForgeCapabilities.FLUID_HANDLER).orElseThrow(
                () -> new AssertionError("Large shipyard did not expose a fluid handler."));
        assertLavaFuelConversion(largeFluid, large.getPowerRemained(), large.getFuelMagni(),
                () -> TileMultiGrudgeHeavy.serverTick(level, largePos, level.getBlockState(largePos), large),
                large::getPowerRemained, "large shipyard");

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void largeShipyardRecyclesShipSpawnEggs(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shipyardPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shipyardPos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(shipyardPos) instanceof TileMultiGrudgeHeavy shipyard)) {
            throw new AssertionError("Large shipyard tile was not created for spawn egg recycling.");
        }
        shipyard.setCorePos(shipyard.getBlockPos());
        helper.assertTrue(shipyard.hasCorePos(), "Egg recycling fixture must represent a formed core");

        ItemStack egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        ShipSpawnEgg.setShipClass(egg, ID.ShipClass.DDI);
        if (!shipyard.isItemValidForSlot(2, egg)) {
            throw new AssertionError("Large shipyard rejected a ship spawn egg input.");
        }
        shipyard.getInventory().setStackInSlot(2, egg);
        TileMultiGrudgeHeavy.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);

        if (!shipyard.getInventory().getStackInSlot(2).isEmpty()) {
            throw new AssertionError("Large shipyard did not consume a recycled ship spawn egg.");
        }
        for (int material = 0; material < 4; material++) {
            if (shipyard.getMatStock(material) <= 0) {
                throw new AssertionError("Ship spawn egg recycling did not add material stock index " + material);
            }
        }

        helper.succeed();
    }

    @GameTest(template = "arena", batch = "resource_amount_config")
    public static void shipyardResourcePolicyUsesEasyModeExactlyOnce(GameTestHelper helper) {
        boolean originalEasyMode = ConfigHandler.easyMode;

        try {
            ServerLevel level = helper.getLevel();
            ConfigHandler.easyMode = true;
            assertEasyModeValue(true);

            TileEntitySmallShipyard easySmall = createSmallShipyard(helper, new BlockPos(2, 2, 2),
                    "EasyMode resource input");
            TileMultiGrudgeHeavy easyLarge = createLargeShipyard(helper, new BlockPos(6, 2, 2),
                    "EasyMode resource input");
            assertSmallShipyardResourceSequence(level, easySmall, 90, "EasyMode small shipyard");
            assertLargeShipyardResourceSequence(level, easyLarge, 90, "EasyMode large shipyard");

            TileEntitySmallShipyard dismantleSmall = createSmallShipyard(helper, new BlockPos(10, 2, 2),
                    "EasyMode dismantling");
            TileMultiGrudgeHeavy dismantleLarge = createLargeShipyard(helper, new BlockPos(2, 5, 2),
                    "EasyMode dismantling");
            assertSmallShipyardDismantling(level, dismantleSmall, "EasyMode small shipyard");
            assertLargeShipyardDismantling(level, dismantleLarge, "EasyMode large shipyard");

            ItemStack excessiveInput = new ItemStack(ModItems.EQUIP_CANNON.get());
            BasicEquip.setEquipMeta(excessiveInput, 0);
            TileEntitySmallShipyard overflowSmall = createSmallShipyard(helper, new BlockPos(6, 5, 2),
                    "overflow rejection");
            TileMultiGrudgeHeavy overflowLarge = createLargeShipyard(helper, new BlockPos(10, 5, 2),
                    "overflow rejection");
            assertSmallShipyardRejectsExcess(level, overflowSmall, excessiveInput);
            assertLargeShipyardRejectsExcess(level, overflowLarge, excessiveInput);
            assertSmallShipyardCatchesPolicyOverflow(overflowSmall);

            ConfigHandler.easyMode = false;
            assertEasyModeValue(false);
            TileEntitySmallShipyard normalSmall = createSmallShipyard(helper, new BlockPos(2, 8, 2),
                    "normal-mode resource input");
            TileMultiGrudgeHeavy normalLarge = createLargeShipyard(helper, new BlockPos(6, 8, 2),
                    "normal-mode resource input");
            assertSmallShipyardResourceSequence(level, normalSmall, 9, "normal-mode small shipyard");
            assertLargeShipyardResourceSequence(level, normalLarge, 9, "normal-mode large shipyard");
        } finally {
            ConfigHandler.easyMode = originalEasyMode;
        }
        assertEasyModeValue(originalEasyMode);
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipyardStockNbtKeepsLegacyIntArray(GameTestHelper helper) {
        int[] expected = {32768, 65535, 500000, 1000000};

        TileEntitySmallShipyard small = createSmallShipyard(helper, new BlockPos(2, 2, 2),
                "stock NBT save");
        setShipyardStocks(small, expected);
        CompoundTag smallTag = small.saveWithFullMetadata();
        assertStockTag(smallTag, expected, "small shipyard");
        TileEntitySmallShipyard loadedSmall = createSmallShipyard(helper, new BlockPos(6, 2, 2),
                "stock NBT load");
        loadedSmall.load(smallTag);
        assertShipyardStocks(loadedSmall, expected, "loaded small shipyard");

        TileMultiGrudgeHeavy large = createLargeShipyard(helper, new BlockPos(2, 5, 2),
                "stock NBT save");
        setShipyardStocks(large, expected);
        CompoundTag largeTag = large.saveWithFullMetadata();
        assertStockTag(largeTag, expected, "large shipyard");
        TileMultiGrudgeHeavy loadedLarge = createLargeShipyard(helper, new BlockPos(6, 5, 2),
                "stock NBT load");
        loadedLarge.load(largeTag);
        assertShipyardStocks(loadedLarge, expected, "loaded large shipyard");

        helper.succeed();
    }

    @GameTest(template = "arena", batch = "resource_amount_config")
    public static void largeShipyardInputAndReleaseModesHandleMaterials(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos shipyardPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(shipyardPos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(shipyardPos) instanceof TileMultiGrudgeHeavy shipyard)) {
            throw new AssertionError("Large shipyard tile was not created for inventory mode test.");
        }
        shipyard.setCorePos(shipyard.getBlockPos());
        helper.assertTrue(shipyard.hasCorePos(), "Inventory mode fixture must represent a formed core");

        boolean originalEasyMode = ConfigHandler.easyMode;
        try {
            ConfigHandler.easyMode = false;
            assertEasyModeValue(false);

            int firstInput = TileMultiGrudgeHeavy.SLOT_INPUT_START;
            shipyard.getInventory().setStackInSlot(firstInput, new ItemStack(ModItems.ABYSS_METAL.get()));
            TileMultiGrudgeHeavy.serverTick(level, shipyardPos, level.getBlockState(shipyardPos), shipyard);
            if (shipyard.getMatStock(1) != 1) {
                throw new AssertionError("Large shipyard old fuel slot did not add material stock.");
            }
            if (!shipyard.getInventory().getStackInSlot(firstInput).isEmpty()) {
                throw new AssertionError("Large shipyard old fuel slot did not consume material input.");
            }

            shipyard.setMatStock(1, 0);
            shipyard.setMatStock(0, 20);
            shipyard.setSelectMat(0);
            shipyard.setInvMode(1);
            tickLargeShipyard(level, shipyard, 2);
            assertStack(shipyard, firstInput, ModItems.GRUDGE_BLOCK_ITEM.get(), 2,
                    "release mode compressed grudge");
            if (shipyard.getMatStock(0) != 2) {
                throw new AssertionError("Release mode did not deduct two compressed grudge outputs.");
            }

            tickLargeShipyard(level, shipyard, 2);
            assertStack(shipyard, firstInput + 1, ModItems.GRUDGE.get(), 2,
                    "release mode single grudge");
            if (shipyard.getMatStock(0) != 0) {
                throw new AssertionError("Release mode did not deduct two single grudge outputs.");
            }

            for (int slot = TileMultiGrudgeHeavy.SLOT_INPUT_START;
                 slot <= TileMultiGrudgeHeavy.SLOT_INPUT_END; slot++) {
                shipyard.getInventory().setStackInSlot(slot, new ItemStack(Items.DIRT, 64));
            }
            shipyard.setMatStock(0, 20);
            tickLargeShipyard(level, shipyard, 1);
            if (shipyard.getMatStock(0) != 20) {
                throw new AssertionError("Blocked release mode consumed stock without an available slot.");
            }

            clearLargeShipyardInputs(shipyard);
            shipyard.setMatStock(0, 0);
            shipyard.setSelectMat(2);
            shipyard.setMatStock(2, 9);
            tickLargeShipyard(level, shipyard, 1);
            assertStack(shipyard, firstInput, ModItems.AMMO_1.get(), 1,
                    "release mode compressed ammunition");

            clearLargeShipyardInputs(shipyard);
            shipyard.setSelectMat(3);
            shipyard.setMatStock(3, 10);
            tickLargeShipyard(level, shipyard, 2);
            assertStack(shipyard, firstInput, ModItems.POLYMETAL_BLOCK_ITEM.get(), 1,
                    "release mode compressed polymetal");
            assertStack(shipyard, firstInput + 1, ModItems.POLYMETAL_NODULE.get(), 1,
                    "release mode single polymetal");

            clearLargeShipyardInputs(shipyard);
            shipyard.setMatStock(3, 0);
            shipyard.setSelectMat(0);
            shipyard.setMatStock(0, 9);
            tickLargeShipyard(level, shipyard, 1);
            tickLargeShipyard(level, shipyard, 3);
            if (shipyard.getMatStock(0) != 0
                    || !shipyard.getInventory().getStackInSlot(firstInput).is(ModItems.GRUDGE_BLOCK_ITEM.get())) {
                throw new AssertionError("Release mode reabsorbed its own material output.");
            }
            shipyard.setInvMode(0);
            tickLargeShipyard(level, shipyard, 1);
            if (shipyard.getMatStock(0) != 9
                    || !shipyard.getInventory().getStackInSlot(firstInput).isEmpty()) {
                throw new AssertionError("Recycle mode did not resume material intake.");
            }

            IItemHandler handler = shipyard.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(
                    () -> new AssertionError("Large shipyard did not expose an item handler."));
            shipyard.getInventory().setStackInSlot(firstInput, new ItemStack(ModItems.GRUDGE.get()));
            shipyard.setInvMode(1);
            if (!handler.extractItem(firstInput, 1, false).is(ModItems.GRUDGE.get())) {
                throw new AssertionError("Release mode did not allow automated input-slot extraction.");
            }
            shipyard.getInventory().setStackInSlot(firstInput, new ItemStack(ModItems.GRUDGE.get()));
            shipyard.setInvMode(0);
            if (!handler.extractItem(firstInput, 1, false).isEmpty()) {
                throw new AssertionError("Recycle mode allowed automated input-slot extraction.");
            }

            clearLargeShipyardInputs(shipyard);
            shipyard.setMatStock(0, 90);
            shipyard.setInvMode(1);
            ConfigHandler.easyMode = true;
            assertEasyModeValue(true);
            tickLargeShipyard(level, shipyard, 1);
            assertStack(shipyard, firstInput, ModItems.GRUDGE_BLOCK_ITEM.get(), 1,
                    "EasyMode compressed grudge release");
            if (shipyard.getMatStock(0) != 0) {
                throw new AssertionError("EasyMode release did not deduct 90 stock.");
            }
        } finally {
            ConfigHandler.easyMode = originalEasyMode;
        }
        assertEasyModeValue(originalEasyMode);
        helper.succeed();
    }

    private static void tickLargeShipyard(ServerLevel level, TileMultiGrudgeHeavy shipyard, int ticks) {
        for (int tick = 0; tick < ticks; tick++) {
            TileMultiGrudgeHeavy.serverTick(level, shipyard.getBlockPos(),
                    level.getBlockState(shipyard.getBlockPos()), shipyard);
        }
    }

    private static void clearLargeShipyardInputs(TileMultiGrudgeHeavy shipyard) {
        for (int slot = TileMultiGrudgeHeavy.SLOT_INPUT_START;
             slot <= TileMultiGrudgeHeavy.SLOT_INPUT_END; slot++) {
            shipyard.getInventory().setStackInSlot(slot, ItemStack.EMPTY);
        }
    }

    private static void assertStack(TileMultiGrudgeHeavy shipyard, int slot, Item expectedItem,
                                    int expectedCount, String description) {
        ItemStack actual = shipyard.getInventory().getStackInSlot(slot);
        if (!actual.is(expectedItem) || actual.getCount() != expectedCount) {
            throw new AssertionError(description + " expected " + expectedItem + " x" + expectedCount
                    + " but got " + actual + ".");
        }
    }

    @GameTest(template = "arena")
    public static void shipyardStockPacketPreservesFullIntegerValues(GameTestHelper helper) {
        int[] expected = {32768, 65535, 500000, 1000000};
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        new S2CShipyardStockPacket(37, expected).encode(buffer);

        S2CShipyardStockPacket decoded = new S2CShipyardStockPacket(buffer);
        if (decoded.getContainerId() != 37) {
            throw new AssertionError("Shipyard stock packet lost its container id.");
        }
        if (!Arrays.equals(decoded.getStocks(), expected)) {
            throw new AssertionError("Shipyard stock packet truncated full integer values: "
                    + Arrays.toString(decoded.getStocks()));
        }
        buffer.release();
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipyardItemHandlersRestrictAutomationDirections(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();

        BlockPos smallPos = helper.absolutePos(new BlockPos(2, 2, 2));
        level.setBlock(smallPos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(smallPos) instanceof TileEntitySmallShipyard small)) {
            throw new AssertionError("Small shipyard tile was not created for item handler test.");
        }
        IItemHandler smallHandler = small.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(
                () -> new AssertionError("Small shipyard did not expose an item handler."));
        assertShipyardAutomationHandler(smallHandler, TileEntitySmallShipyard.SLOT_INPUT_START,
                TileEntitySmallShipyard.SLOT_OUTPUT, small.getInventory(), "small shipyard");

        BlockPos largePos = helper.absolutePos(new BlockPos(6, 2, 2));
        level.setBlock(largePos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(largePos) instanceof TileMultiGrudgeHeavy large)) {
            throw new AssertionError("Large shipyard tile was not created for item handler test.");
        }
        IItemHandler largeHandler = large.getCapability(ForgeCapabilities.ITEM_HANDLER).orElseThrow(
                () -> new AssertionError("Large shipyard did not expose an item handler."));
        assertShipyardAutomationHandler(largeHandler, TileMultiGrudgeHeavy.SLOT_INPUT_START,
                TileMultiGrudgeHeavy.SLOT_OUTPUT, large.getInventory(), "large shipyard");

        helper.succeed();
    }

    private static TileEntitySmallShipyard createSmallShipyard(GameTestHelper helper, BlockPos relativePos,
                                                                 String scenario) {
        ServerLevel level = helper.getLevel();
        BlockPos absolutePos = helper.absolutePos(relativePos);
        level.setBlock(absolutePos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(absolutePos, ModBlocks.SMALL_SHIPYARD.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(absolutePos) instanceof TileEntitySmallShipyard shipyard)) {
            throw new AssertionError("Small shipyard tile was not created for " + scenario + ".");
        }
        return shipyard;
    }

    private static TileMultiGrudgeHeavy createLargeShipyard(GameTestHelper helper, BlockPos relativePos,
                                                              String scenario) {
        ServerLevel level = helper.getLevel();
        BlockPos absolutePos = helper.absolutePos(relativePos);
        level.setBlock(absolutePos, Blocks.AIR.defaultBlockState(), 3);
        level.setBlock(absolutePos, ModBlocks.GRUDGE_HEAVY.get().defaultBlockState(), 3);
        if (!(level.getBlockEntity(absolutePos) instanceof TileMultiGrudgeHeavy shipyard)) {
            throw new AssertionError("Large shipyard tile was not created for " + scenario + ".");
        }
        shipyard.setCorePos(shipyard.getBlockPos());
        helper.assertTrue(shipyard.hasCorePos(), "Resource fixture must represent a formed large core");
        shipyard.setInvMode(0);
        return shipyard;
    }

    private static void assertSmallShipyardResourceSequence(ServerLevel level, TileEntitySmallShipyard shipyard,
                                                              int expectedPerItem, String description) {
        ItemStack resourceStack = new ItemStack(ModItems.GRUDGE_BLOCK_ITEM.get());
        ResourceAmount baseAmount = ((IShipResourceItem) resourceStack.getItem()).getResourceAmount(resourceStack);
        for (int attempt = 1; attempt <= 3; attempt++) {
            shipyard.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START,
                    resourceStack.copy());
            TileEntitySmallShipyard.serverTick(level, shipyard.getBlockPos(),
                    level.getBlockState(shipyard.getBlockPos()), shipyard);
            assertShipyardStocks(shipyard, new int[]{expectedPerItem * attempt, 0, 0, 0},
                    description + " input " + attempt);
            if (!shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START).isEmpty()) {
                throw new AssertionError(description + " did not consume resource input " + attempt + ".");
            }
        }
        if (!baseAmount.equals(new ResourceAmount(9, 0, 0, 0))
                || !((IShipResourceItem) resourceStack.getItem()).getResourceAmount(resourceStack)
                .equals(baseAmount)) {
            throw new AssertionError(description + " mutated the resource item's base amount.");
        }
    }

    private static void assertLargeShipyardResourceSequence(ServerLevel level, TileMultiGrudgeHeavy shipyard,
                                                              int expectedPerItem, String description) {
        ItemStack resourceStack = new ItemStack(ModItems.GRUDGE_BLOCK_ITEM.get());
        ResourceAmount baseAmount = ((IShipResourceItem) resourceStack.getItem()).getResourceAmount(resourceStack);
        for (int attempt = 1; attempt <= 3; attempt++) {
            shipyard.getInventory().setStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START,
                    resourceStack.copy());
            TileMultiGrudgeHeavy.serverTick(level, shipyard.getBlockPos(),
                    level.getBlockState(shipyard.getBlockPos()), shipyard);
            assertShipyardStocks(shipyard, new int[]{expectedPerItem * attempt, 0, 0, 0},
                    description + " input " + attempt);
            if (!shipyard.getInventory().getStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START).isEmpty()) {
                throw new AssertionError(description + " did not consume resource input " + attempt + ".");
            }
        }
        if (!baseAmount.equals(new ResourceAmount(9, 0, 0, 0))
                || !((IShipResourceItem) resourceStack.getItem()).getResourceAmount(resourceStack)
                .equals(baseAmount)) {
            throw new AssertionError(description + " mutated the resource item's base amount.");
        }
    }

    private static void assertSmallShipyardDismantling(ServerLevel level, TileEntitySmallShipyard shipyard,
                                                        String description) {
        ItemStack egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        ShipSpawnEgg.setShipClass(egg, ID.ShipClass.DDRO);
        shipyard.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START, egg);
        TileEntitySmallShipyard.serverTick(level, shipyard.getBlockPos(),
                level.getBlockState(shipyard.getBlockPos()), shipyard);
        if (!shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START).isEmpty()) {
            throw new AssertionError(description + " did not consume the dismantled ship egg.");
        }
        assertEasyDismantlingStocks(shipyard, description);
    }

    private static void assertLargeShipyardDismantling(ServerLevel level, TileMultiGrudgeHeavy shipyard,
                                                        String description) {
        ItemStack egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        ShipSpawnEgg.setShipClass(egg, ID.ShipClass.DDRO);
        shipyard.getInventory().setStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START, egg);
        TileMultiGrudgeHeavy.serverTick(level, shipyard.getBlockPos(),
                level.getBlockState(shipyard.getBlockPos()), shipyard);
        if (!shipyard.getInventory().getStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START).isEmpty()) {
            throw new AssertionError(description + " did not consume the dismantled ship egg.");
        }
        assertEasyDismantlingStocks(shipyard, description);
    }

    private static void assertSmallShipyardRejectsExcess(ServerLevel level, TileEntitySmallShipyard shipyard,
                                                          ItemStack excessiveInput) {
        int[] initial = {1000000, 22, 33, 44};
        setShipyardStocks(shipyard, initial);
        shipyard.getInventory().setStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START,
                excessiveInput.copy());
        TileEntitySmallShipyard.serverTick(level, shipyard.getBlockPos(),
                level.getBlockState(shipyard.getBlockPos()), shipyard);
        assertShipyardStocks(shipyard, initial, "small shipyard after excessive input rejection");
        if (shipyard.getInventory().getStackInSlot(TileEntitySmallShipyard.SLOT_INPUT_START).isEmpty()) {
            throw new AssertionError("Small shipyard consumed an excessive resource item.");
        }
    }

    private static void assertLargeShipyardRejectsExcess(ServerLevel level, TileMultiGrudgeHeavy shipyard,
                                                          ItemStack excessiveInput) {
        int[] initial = {1000000, 22, 33, 44};
        setShipyardStocks(shipyard, initial);
        shipyard.getInventory().setStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START,
                excessiveInput.copy());
        TileMultiGrudgeHeavy.serverTick(level, shipyard.getBlockPos(),
                level.getBlockState(shipyard.getBlockPos()), shipyard);
        assertShipyardStocks(shipyard, initial, "large shipyard after excessive input rejection");
        if (shipyard.getInventory().getStackInSlot(TileMultiGrudgeHeavy.SLOT_INPUT_START).isEmpty()) {
            throw new AssertionError("Large shipyard consumed an excessive resource item.");
        }
    }

    private static void assertSmallShipyardCatchesPolicyOverflow(TileEntitySmallShipyard shipyard) {
        int[] initial = {11, 22, 33, 44};
        setShipyardStocks(shipyard, initial);
        IShipResourceItem overflowingResource = stack ->
                new ResourceAmount(Integer.MAX_VALUE, 1, 1, 1);
        ItemStack registeredStack = new ItemStack(ModItems.GRUDGE.get());

        try {
            Method method = TileEntitySmallShipyard.class.getDeclaredMethod("addResourceItem",
                    IShipResourceItem.class, ItemStack.class);
            method.setAccessible(true);
            Object result = method.invoke(shipyard, overflowingResource, registeredStack);
            if (!(result instanceof Boolean accepted) || accepted) {
                throw new AssertionError("Small shipyard accepted a resource amount that overflowed EasyMode.");
            }
        } catch (ReflectiveOperationException e) {
            Throwable cause = e.getCause() == null ? e : e.getCause();
            throw new AssertionError("Small shipyard did not catch ResourceYieldPolicy overflow.", cause);
        }
        assertShipyardStocks(shipyard, initial, "small shipyard after policy overflow rejection");
    }

    private static void assertEasyDismantlingStocks(TileEntitySmallShipyard shipyard, String description) {
        for (int resource = 0; resource < 4; resource++) {
            assertEasyDismantlingStock(shipyard.getMatStock(resource), description, resource);
        }
    }

    private static void assertEasyDismantlingStocks(TileMultiGrudgeHeavy shipyard, String description) {
        for (int resource = 0; resource < 4; resource++) {
            assertEasyDismantlingStock(shipyard.getMatStock(resource), description, resource);
        }
    }

    private static void assertEasyDismantlingStock(int actual, String description, int resource) {
        if (actual < 120 || actual > 190 || actual % ResourceYieldPolicy.EASY_MODE_MULTIPLIER != 0) {
            throw new AssertionError(description + " applied the dismantling multiplier incorrectly at index "
                    + resource + ": " + actual);
        }
    }

    private static void setShipyardStocks(TileEntitySmallShipyard shipyard, int[] values) {
        for (int resource = 0; resource < values.length; resource++) {
            shipyard.setMatStock(resource, values[resource]);
        }
    }

    private static void setShipyardStocks(TileMultiGrudgeHeavy shipyard, int[] values) {
        for (int resource = 0; resource < values.length; resource++) {
            shipyard.setMatStock(resource, values[resource]);
        }
    }

    private static void assertShipyardStocks(TileEntitySmallShipyard shipyard, int[] expected,
                                              String description) {
        for (int resource = 0; resource < expected.length; resource++) {
            if (shipyard.getMatStock(resource) != expected[resource]) {
                throw new AssertionError(description + " stock mismatch at index " + resource + ": expected="
                        + expected[resource] + " actual=" + shipyard.getMatStock(resource));
            }
        }
    }

    private static void assertShipyardStocks(TileMultiGrudgeHeavy shipyard, int[] expected,
                                              String description) {
        for (int resource = 0; resource < expected.length; resource++) {
            if (shipyard.getMatStock(resource) != expected[resource]) {
                throw new AssertionError(description + " stock mismatch at index " + resource + ": expected="
                        + expected[resource] + " actual=" + shipyard.getMatStock(resource));
            }
        }
    }

    private static void assertStockTag(CompoundTag tag, int[] expected, String description) {
        int[] stored = tag.getIntArray("MatsStock");
        if (stored.length != 4 || !Arrays.equals(stored, expected)) {
            throw new AssertionError(description + " changed the MatsStock int[4] NBT: "
                    + Arrays.toString(stored));
        }
    }

    private static void assertEasyModeValue(boolean expected) {
        if (ConfigHandler.easyMode != expected || ConfigHandler.easyMode() != expected) {
            throw new AssertionError("GameTest could not set EasyMode to " + expected + ".");
        }
    }

    private static void assertShipyardAutomationHandler(IItemHandler handler, int inputSlot, int outputSlot,
                                                         net.minecraftforge.items.ItemStackHandler inventory,
                                                         String description) {
        ItemStack validInput = new ItemStack(Items.COAL);
        ItemStack simulatedRemainder = handler.insertItem(inputSlot, validInput.copy(), true);
        if (!simulatedRemainder.isEmpty() || !handler.getStackInSlot(inputSlot).isEmpty()) {
            throw new AssertionError(description + " simulated input insertion changed inventory or was rejected.");
        }
        if (!handler.insertItem(inputSlot, validInput.copy(), false).isEmpty()) {
            throw new AssertionError(description + " rejected valid automated input.");
        }

        ItemStack invalidInput = new ItemStack(Items.DIRT);
        if (handler.insertItem(inputSlot + 1, invalidInput.copy(), false).getCount() != invalidInput.getCount()) {
            throw new AssertionError(description + " accepted an unrelated automated input.");
        }
        if (!handler.extractItem(inputSlot, 1, false).isEmpty()
                || handler.getStackInSlot(inputSlot).isEmpty()) {
            throw new AssertionError(description + " allowed automated extraction from an input slot.");
        }
        if (handler.insertItem(outputSlot, validInput.copy(), false).getCount() != validInput.getCount()) {
            throw new AssertionError(description + " allowed automated insertion into its output slot.");
        }

        inventory.setStackInSlot(outputSlot, new ItemStack(Items.DIAMOND));
        ItemStack extracted = handler.extractItem(outputSlot, 1, false);
        if (!extracted.is(Items.DIAMOND) || !handler.getStackInSlot(outputSlot).isEmpty()) {
            throw new AssertionError(description + " did not allow automated output extraction.");
        }
    }

    @GameTest(template = "arena")
    public static void serverboundPacketsRejectOversizedAndTruncatedArrays(GameTestHelper helper) {
        FriendlyByteBuf exact = new FriendlyByteBuf(Unpooled.buffer());
        exact.writeByte(C2SInputPacket.MountMove);
        PacketHelper.writeIntArray(exact, new int[9]);
        new C2SInputPacket(exact);

        FriendlyByteBuf oversizedInput = new FriendlyByteBuf(Unpooled.buffer());
        oversizedInput.writeByte(C2SInputPacket.MountMove);
        oversizedInput.writeVarInt(10);
        assertPacketDecodeRejected(() -> new C2SInputPacket(oversizedInput),
                "C2SInputPacket accepted an oversized array length.");

        FriendlyByteBuf truncatedInput = new FriendlyByteBuf(Unpooled.buffer());
        truncatedInput.writeByte(C2SInputPacket.MountMove);
        truncatedInput.writeVarInt(9);
        for (int i = 0; i < 8; i++) {
            truncatedInput.writeInt(i);
        }
        assertPacketDecodeRejected(() -> new C2SInputPacket(truncatedInput),
                "C2SInputPacket accepted a truncated array payload.");

        FriendlyByteBuf oversizedGui = new FriendlyByteBuf(Unpooled.buffer());
        oversizedGui.writeByte(C2SGUIInputPacket.ShipBtn);
        oversizedGui.writeVarInt(8);
        assertPacketDecodeRejected(() -> new C2SGUIInputPacket(oversizedGui),
                "C2SGUIInputPacket accepted an oversized array length.");

        FriendlyByteBuf oversizedString = new FriendlyByteBuf(Unpooled.buffer());
        oversizedString.writeByte(C2SGUIInputPacket.ShipBtn);
        oversizedString.writeVarInt(0);
        oversizedString.writeBoolean(true);
        oversizedString.writeUtf("x".repeat(129));
        assertPacketDecodeRejected(() -> new C2SGUIInputPacket(oversizedString),
                "C2SGUIInputPacket accepted an overlength string.");

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipInventoryInsertionIsAtomicAndCargoOnly(GameTestHelper helper) {
        CapaShipInventory inventory = new CapaShipInventory(CapaShipInventory.EquipSlots + 2, null);
        inventory.setStackInSlot(CapaShipInventory.EquipSlots, new ItemStack(Items.IRON_INGOT, 63));
        inventory.setStackInSlot(CapaShipInventory.EquipSlots + 1, new ItemStack(Items.STONE, 64));

        ItemStack rejected = new ItemStack(Items.IRON_INGOT, 2);
        if (inventory.addItemStackToInventory(rejected)) {
            throw new AssertionError("A full cargo inventory accepted a stack that did not completely fit.");
        }
        if (inventory.getStackInSlot(CapaShipInventory.EquipSlots).getCount() != 63
                || rejected.getCount() != 2) {
            throw new AssertionError("Failed cargo insertion partially mutated source or destination.");
        }
        if (inventory.getFirstSlotForItem() != -1) {
            throw new AssertionError("Empty equipment slots were exposed as general cargo slots.");
        }

        inventory.setStackInSlot(CapaShipInventory.EquipSlots + 1, ItemStack.EMPTY);
        ItemStack accepted = new ItemStack(Items.IRON_INGOT, 2);
        if (!inventory.addItemStackToInventory(accepted) || !accepted.isEmpty()) {
            throw new AssertionError("Cargo insertion failed despite sufficient total capacity.");
        }
        if (inventory.getStackInSlot(CapaShipInventory.EquipSlots).getCount() != 64
                || inventory.getStackInSlot(CapaShipInventory.EquipSlots + 1).getCount() != 1) {
            throw new AssertionError("Cargo insertion did not split the stack across available capacity.");
        }
        for (int slot = 0; slot < CapaShipInventory.EquipSlots; slot++) {
            if (!inventory.getStackInSlot(slot).isEmpty()) {
                throw new AssertionError("Cargo insertion polluted equipment slot " + slot + ".");
            }
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentEnchantTypeControlsWeaponAndArmorStats(GameTestHelper helper) {
        float[] raw = new float[Attrs.AttrsLength];
        float[] enchant = new float[Attrs.AttrsLength];
        raw[ID.Attrs.ATK_L] = 10F;
        raw[ID.Attrs.DEF] = 0.5F;
        raw[ID.Attrs.XP] = 1F;
        raw[ID.Attrs.GRUDGE] = 1F;
        enchant[ID.Attrs.ATK_L] = 0.5F;
        enchant[ID.Attrs.DEF] = 0.5F;
        enchant[ID.Attrs.XP] = 0.25F;
        enchant[ID.Attrs.GRUDGE] = 0.25F;

        float[] weapon = LegacyShipAttributeBridge.toLegacyArray(EquipCalc.calcEquipStatWithEnchant(1,
                LegacyShipAttributeBridge.fromLegacyArray(raw), LegacyShipAttributeBridge.fromLegacyArray(enchant)));
        float[] armor = LegacyShipAttributeBridge.toLegacyArray(EquipCalc.calcEquipStatWithEnchant(2,
                LegacyShipAttributeBridge.fromLegacyArray(raw), LegacyShipAttributeBridge.fromLegacyArray(enchant)));
        assertFloatEquals(15F, weapon[ID.Attrs.ATK_L], "Weapon enchant did not modify attack.");
        assertFloatEquals(0.5F, weapon[ID.Attrs.DEF], "Weapon enchant incorrectly modified defense.");
        assertFloatEquals(1.25F, weapon[ID.Attrs.XP], "Weapon enchant did not modify XP gain.");
        assertFloatEquals(1F, weapon[ID.Attrs.GRUDGE], "Weapon enchant incorrectly modified grudge gain.");
        assertFloatEquals(10F, armor[ID.Attrs.ATK_L], "Armor enchant incorrectly modified attack.");
        assertFloatEquals(0.75F, armor[ID.Attrs.DEF], "Armor enchant did not modify defense.");
        assertFloatEquals(1F, armor[ID.Attrs.XP], "Armor enchant incorrectly modified XP gain.");
        assertFloatEquals(1.25F, armor[ID.Attrs.GRUDGE], "Armor enchant did not modify grudge gain.");

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentIndexesResolveTheSameDefinition(GameTestHelper helper) {
        EquipDefinition byItemVariant = EquipDataRegistry.server().byItemVariant(
                new ResourceLocation(Reference.MOD_ID, "equip_cannon"), 0);
        EquipDefinition byLegacyId = EquipDataRegistry.server().byLegacyId(0);
        if (byItemVariant == null || byLegacyId == null) {
            throw new AssertionError("Built-in cannon definition was not loaded into both indexes.");
        }
        if (byItemVariant != byLegacyId) {
            throw new AssertionError("Item/variant and legacy indexes did not return the same definition instance.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentDefinitionCreatesMatchingVariant(GameTestHelper helper) {
        EquipDefinition definition = EquipDataRegistry.server().get(
                new ResourceLocation(Reference.MOD_ID, "aircraft_fhellcatb"));
        if (definition == null) {
            throw new AssertionError("Built-in aircraft definition was not loaded.");
        }
        ItemStack stack = EquipCalc.createItemStack(definition, 0);
        if (stack.isEmpty() || BasicEquip.getEquipMeta(stack) != definition.variant()) {
            throw new AssertionError("Definition did not create an ItemStack with its JSON variant.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentDefinitionWithUnknownItemFailsSafely(GameTestHelper helper) {
        EquipDefinition definition = new EquipDefinition(
                new ResourceLocation(Reference.MOD_ID, "missing_item_test"),
                new ResourceLocation(Reference.MOD_ID, "missing_equipment_item"),
                7, ID.EquipType.CANNON_SI, null, ShipAttributeValues.zero(ShipAttributeLayout.current()),
                List.of("cannon"),
                1, "ammo", 0, 0, ID.EquipType.CANNON_SI);
        if (!EquipCalc.createItemStack(definition, 0).isEmpty()) {
            throw new AssertionError("An unregistered equipment item produced a non-empty ItemStack.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentDefinitionCopiesMutableConstructorInputs(GameTestHelper helper) {
        ResourceLocation item = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "equip_cannon");
        ShipAttributeValues.Builder stats = ShipAttributeValues.builder(ShipAttributeLayout.current());
        stats.set(CoreShipAttributes.HP, 12.5F);
        List<String> compatible = new ArrayList<>(List.of("cannon"));
        EquipDefinition definition = new EquipDefinition(
                ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "immutable_constructor"),
                item, 4, ID.EquipType.CANNON_TW_LO, 204, stats.build(), compatible,
                1, "ammo", 8, 11, ID.EquipType.CANNON_TW_LO);

        stats.set(CoreShipAttributes.HP, 99F);
        compatible.clear();
        if (definition.stats().get(CoreShipAttributes.HP) != 12.5F || !definition.isCompatibleWith("cannon")) {
            throw new AssertionError("Equipment definition retained mutable constructor input references.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSnapshotDoesNotExposeMutableDefinitionState(GameTestHelper helper) {
        ResourceLocation item = ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "equip_cannon");
        EquipDefinition definition = createSyncTestDefinition("immutable_snapshot", item, 5,
                ID.EquipType.CANNON_TW_LO, 305, 6F);
        Map<ResourceLocation, EquipDefinition> definitions = new HashMap<>();
        definitions.put(definition.id(), definition);
        Map<Integer, EquipDefinition> variants = new HashMap<>();
        variants.put(definition.variant(), definition);
        Map<ResourceLocation, Map<Integer, EquipDefinition>> itemVariants = new HashMap<>();
        itemVariants.put(item, variants);
        Map<Integer, EquipDefinition> legacyDefinitions = new HashMap<>();
        legacyDefinitions.put(definition.legacyEquipId(), definition);
        EquipDataSnapshot snapshot = new EquipDataSnapshot(definitions, itemVariants, legacyDefinitions);

        float originalHp = snapshot.get(definition.id()).stats().get(CoreShipAttributes.HP);
        ShipAttributeValues modifiedStats = snapshot.get(definition.id()).stats().toBuilder()
                .set(CoreShipAttributes.HP, originalHp + 100F).build();
        if (snapshot.get(definition.id()).stats().get(CoreShipAttributes.HP) != originalHp
                || modifiedStats.get(CoreShipAttributes.HP) == originalHp) {
            throw new AssertionError("Equipment definition did not preserve immutable attribute values.");
        }

        assertUnsupportedMutation(() -> snapshot.get(definition.id()).compatible().add("mutable"),
                "Equipment definition exposed a mutable compatibility list.");
        assertUnsupportedMutation(() -> snapshot.byId().clear(),
                "Equipment snapshot exposed a mutable definition index.");
        assertUnsupportedMutation(() -> snapshot.byItemVariant().get(item).clear(),
                "Equipment snapshot exposed a mutable nested item/variant index.");
        assertUnsupportedMutation(() -> snapshot.byLegacyId().clear(),
                "Equipment snapshot exposed a mutable legacy index.");

        definitions.clear();
        variants.clear();
        itemVariants.clear();
        legacyDefinitions.clear();
        if (snapshot.get(definition.id()) == null || snapshot.byItemVariant(item, definition.variant()) == null
                || snapshot.byLegacyId(definition.legacyEquipId()) == null) {
            throw new AssertionError("Equipment snapshot retained mutable source map references.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSyncRoundTripPreservesEveryField(GameTestHelper helper) {
        ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_cannon");
        EquipDefinition withLegacy = createSyncTestDefinition("sync_round_trip_legacy", item, 4,
                ID.EquipType.CANNON_TW_LO, 204, 1.25F);
        EquipDefinition withoutLegacy = createSyncTestDefinition("sync_round_trip_modern", item, 41,
                ID.EquipType.CANNON_TR, null, 2.5F);
        EquipDataSnapshot source = createSyncTestSnapshot(List.of(withLegacy, withoutLegacy),
                Map.of(item, Map.of(4, withLegacy, 41, withoutLegacy)), Map.of(204, withLegacy));

        S2CEquipDataSyncPacket decodedPacket = roundTripEquipDataPacket(source);
        if (!decodedPacket.isValid()) {
            throw new AssertionError("Valid equipment snapshot failed to decode: " + decodedPacket.decodeError());
        }
        EquipDataSnapshot decoded = decodedPacket.snapshot();
        assertEquipDefinitionEquals(withLegacy, decoded.get(withLegacy.id()));
        assertEquipDefinitionEquals(withoutLegacy, decoded.get(withoutLegacy.id()));
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSyncIndexesShareDefinitionInstances(GameTestHelper helper) {
        ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_airplane");
        EquipDefinition definition = createSyncTestDefinition("sync_shared_instance", item, 7,
                ID.EquipType.AIR_F_LO, 702, 3.0F);
        EquipDataSnapshot source = createSyncTestSnapshot(List.of(definition),
                Map.of(item, Map.of(7, definition)), Map.of(702, definition));
        EquipDataSnapshot decoded = roundTripEquipDataPacket(source).snapshot();

        EquipDefinition byId = decoded.get(definition.id());
        if (byId == null || byId != decoded.byItemVariant(item, 7) || byId != decoded.byLegacyId(702)) {
            throw new AssertionError("Decoded equipment indexes do not share the byId definition instance.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentResyncRemovesStaleDefinitions(GameTestHelper helper) {
        EquipDataSnapshot original = ClientEquipData.current();
        try {
            ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_drum");
            EquipDefinition stale = createSyncTestDefinition("sync_stale", item, 1,
                    ID.EquipType.DRUM_LO, 111, 4.0F);
            EquipDefinition current = createSyncTestDefinition("sync_current", item, 2,
                    ID.EquipType.DRUM_LO, 222, 5.0F);
            ClientEquipData.install(createSyncTestSnapshot(List.of(stale),
                    Map.of(item, Map.of(1, stale)), Map.of(111, stale)));
            ClientEquipData.install(createSyncTestSnapshot(List.of(current),
                    Map.of(item, Map.of(2, current)), Map.of(222, current)));

            if (ClientEquipData.current().get(stale.id()) != null
                    || ClientEquipData.current().byItemVariant(item, 1) != null
                    || ClientEquipData.current().byLegacyId(111) != null) {
                throw new AssertionError("A removed equipment definition survived full snapshot replacement.");
            }
        } finally {
            ClientEquipData.install(original);
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSyncPreservesItemVariantCollisionWinner(GameTestHelper helper) {
        ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_cannon");
        EquipDefinition loser = createSyncTestDefinition("sync_item_loser", item, 6,
                ID.EquipType.CANNON_TW_LO, null, 6.0F);
        EquipDefinition winner = createSyncTestDefinition("sync_item_winner", item, 6,
                ID.EquipType.CANNON_TW_HI, null, 7.0F);
        EquipDataSnapshot server = createSyncTestSnapshot(List.of(loser, winner),
                Map.of(item, Map.of(6, winner)), Map.of());
        EquipDataSnapshot client = roundTripEquipDataPacket(server).snapshot();

        if (server.byItemVariant(item, 6) != winner
                || client.byItemVariant(item, 6) != client.get(winner.id())) {
            throw new AssertionError("The resolved item/variant collision winner changed during synchronization.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSyncPreservesLegacyCollisionWinner(GameTestHelper helper) {
        ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_cannon");
        EquipDefinition loser = createSyncTestDefinition("sync_legacy_loser", item, 8,
                ID.EquipType.CANNON_TW_HI, 808, 8.0F);
        EquipDefinition winner = createSyncTestDefinition("sync_legacy_winner", item, 9,
                ID.EquipType.CANNON_TR, 808, 9.0F);
        EquipDataSnapshot server = createSyncTestSnapshot(List.of(loser, winner), Map.of(), Map.of(808, winner));
        EquipDataSnapshot client = roundTripEquipDataPacket(server).snapshot();

        if (server.byLegacyId(808) != winner || client.byLegacyId(808) != client.get(winner.id())) {
            throw new AssertionError("The resolved legacy-ID collision winner changed during synchronization.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentSyncRejectsPartialSnapshotsAtomically(GameTestHelper helper) {
        EquipDataSnapshot original = ClientEquipData.current();
        ResourceLocation item = new ResourceLocation(Reference.MOD_ID, "equip_cannon");
        EquipDefinition retained = createSyncTestDefinition("sync_retained", item, 3,
                ID.EquipType.CANNON_TW_LO, 303, 10.0F);
        EquipDataSnapshot retainedSnapshot = createSyncTestSnapshot(List.of(retained),
                Map.of(item, Map.of(3, retained)), Map.of(303, retained));
        try {
            ClientEquipData.install(retainedSnapshot);

            FriendlyByteBuf excessiveCount = new FriendlyByteBuf(Unpooled.buffer());
            excessiveCount.writeVarInt(S2CEquipDataSyncPacket.WIRE_VERSION);
            excessiveCount.writeVarInt(S2CEquipDataSyncPacket.MAX_DEFINITIONS + 1);
            assertInvalidSyncKeepsSnapshot(decodeEquipDataPacket(excessiveCount), retainedSnapshot,
                    "definition count overflow");

            FriendlyByteBuf invalidStats = new FriendlyByteBuf(Unpooled.buffer());
            invalidStats.writeVarInt(S2CEquipDataSyncPacket.WIRE_VERSION);
            invalidStats.writeVarInt(1);
            writeSyncTestResourceLocation(invalidStats, retained.id());
            writeSyncTestResourceLocation(invalidStats, retained.item());
            invalidStats.writeVarInt(retained.variant());
            invalidStats.writeVarInt(retained.equipType());
            invalidStats.writeBoolean(false);
            invalidStats.writeVarInt(257);
            assertInvalidSyncKeepsSnapshot(decodeEquipDataPacket(invalidStats), retainedSnapshot,
                    "invalid stats count");

            FriendlyByteBuf missingReference = new FriendlyByteBuf(Unpooled.buffer());
            missingReference.writeVarInt(S2CEquipDataSyncPacket.WIRE_VERSION);
            missingReference.writeVarInt(1);
            writeSyncTestDefinition(missingReference, retained);
            missingReference.writeVarInt(1);
            writeSyncTestResourceLocation(missingReference, item);
            missingReference.writeVarInt(3);
            writeSyncTestResourceLocation(missingReference,
                    new ResourceLocation(Reference.MOD_ID, "sync_missing_definition"));
            assertInvalidSyncKeepsSnapshot(decodeEquipDataPacket(missingReference), retainedSnapshot,
                    "missing definition reference");
        } finally {
            ClientEquipData.install(original);
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentServerAndClientSnapshotsAreSeparate(GameTestHelper helper) {
        EquipDataSnapshot original = ClientEquipData.current();
        try {
            EquipDataSnapshot decodedServerCopy = roundTripEquipDataPacket(EquipDataRegistry.server()).snapshot();
            ClientEquipData.install(decodedServerCopy);
            if (EquipDataRegistry.server() == EquipDataRegistry.client()) {
                throw new AssertionError("Server and client equipment snapshots share the same object.");
            }
        } finally {
            ClientEquipData.install(original);
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentEmptyClientSnapshotUsesSafeDefaults(GameTestHelper helper) {
        EquipDataSnapshot empty = EquipDataSnapshot.EMPTY;
        ResourceLocation missing = new ResourceLocation(Reference.MOD_ID, "sync_missing");
        if (empty.get(missing) != null || empty.byItemVariant(missing, 0) != null
                || empty.byLegacyId(0) != null || !empty.all().isEmpty()) {
            throw new AssertionError("An unsynchronized client equipment snapshot did not use safe empty defaults.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void resourceAmountConversionsAreDefensiveAndExact(GameTestHelper helper) {
        int[] source = new int[]{1, 2, 3, 4};
        ResourceAmount amount = ResourceAmount.fromArray(source);
        source[0] = 99;
        if (!amount.equals(new ResourceAmount(1, 2, 3, 4))) {
            throw new AssertionError("ResourceAmount retained its source array.");
        }

        int[] firstArray = amount.toArray();
        int[] secondArray = amount.toArray();
        firstArray[1] = 99;
        if (firstArray == secondArray || !Arrays.equals(secondArray, new int[]{1, 2, 3, 4})) {
            throw new AssertionError("ResourceAmount.toArray did not return an independent array.");
        }

        ResourceAmount sum = amount.plus(new ResourceAmount(4, 3, 2, 1));
        if (!sum.equals(new ResourceAmount(5, 5, 5, 5)) || !amount.isNonNegative()
                || new ResourceAmount(-1, 0, 0, 0).isNonNegative()) {
            throw new AssertionError("ResourceAmount arithmetic or non-negative check changed values.");
        }

        try {
            ResourceAmount.fromArray(new int[]{1, 2, 3});
            throw new AssertionError("ResourceAmount accepted an array with the wrong length.");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            new ResourceAmount(Integer.MAX_VALUE, 0, 0, 0).plus(new ResourceAmount(1, 0, 0, 0));
            throw new AssertionError("ResourceAmount.plus allowed integer overflow.");
        } catch (ArithmeticException expected) {
            // expected
        }

        try {
            new ResourceAmount(Integer.MAX_VALUE, 0, 0, 0).times(2);
            throw new AssertionError("ResourceAmount.times allowed integer overflow.");
        } catch (ArithmeticException expected) {
            // expected
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void resourceYieldPolicyAppliesMultiplierWithoutMutation(GameTestHelper helper) {
        ResourceAmount base = new ResourceAmount(1, 2, 3, 4);
        ResourceAmount multiplied = ResourceYieldPolicy.applyMultiplier(base,
                ResourceYieldPolicy.EASY_MODE_MULTIPLIER);
        if (!multiplied.equals(new ResourceAmount(10, 20, 30, 40))) {
            throw new AssertionError("Resource yield policy did not apply the requested multiplier.");
        }
        if (!base.equals(new ResourceAmount(1, 2, 3, 4))) {
            throw new AssertionError("Resource yield policy changed its immutable input.");
        }
        if (!ResourceYieldPolicy.applyMultiplier(base, 1).equals(base)) {
            throw new AssertionError("Identity resource multiplier changed the resource values.");
        }
        try {
            ResourceYieldPolicy.applyMultiplier(new ResourceAmount(Integer.MAX_VALUE, 1, 1, 1),
                    ResourceYieldPolicy.EASY_MODE_MULTIPLIER);
            throw new AssertionError("Resource yield policy allowed integer overflow.");
        } catch (ArithmeticException expected) {
            // expected
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentResourceValuesFollowEquipVariant(GameTestHelper helper) {
        ItemStack low = new ItemStack(ModItems.EQUIP_AIRPLANE.get());
        BasicEquip.setEquipMeta(low, 0);
        ItemStack high = new ItemStack(ModItems.EQUIP_AIRPLANE.get());
        BasicEquip.setEquipMeta(high, 3);

        int[] lowValue = getShipResourceValue(low);
        int[] highValue = getShipResourceValue(high);
        assertResourceRanges(lowValue, new int[][]{{80, 99}, {100, 129}, {120, 159}, {150, 199}},
                "low-tier aircraft");
        assertResourceRanges(highValue, new int[][]{{130, 179}, {170, 229}, {210, 279}, {230, 304}},
                "high-tier aircraft");
        if (Arrays.equals(lowValue, highValue)) {
            throw new AssertionError("Different aircraft variants returned the same resource values.");
        }
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void equipmentResourceValuesIgnoreDurabilityDamage(GameTestHelper helper) {
        ItemStack recon = new ItemStack(ModItems.EQUIP_AIRPLANE.get());
        BasicEquip.setEquipMeta(recon, 13);
        recon.setDamageValue(3);

        if (BasicEquip.getEquipMeta(recon) != 13) {
            throw new AssertionError("Test setup lost the equipment variant after setting durability damage.");
        }
        int[] value = getShipResourceValue(recon);
        assertResourceRanges(value, new int[][]{{3, 14}, {5, 18}, {5, 18}, {11, 26}},
                "recon aircraft with unrelated durability damage");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void ordinaryResourceItemsKeepTheirValues(GameTestHelper helper) {
        assertResourceValue(new ItemStack(ModItems.GRUDGE.get()), new int[]{1, 0, 0, 0}, "grudge");
        assertResourceValue(new ItemStack(ModItems.GRUDGE_1.get()), new int[]{1, 0, 0, 0}, "grudge_1");
        assertResourceValue(new ItemStack(ModItems.POLYMETAL_NODULE.get()), new int[]{0, 0, 0, 1},
                "polymetal_nodule");
        assertResourceValue(new ItemStack(ModItems.AMMO.get()), new int[]{0, 0, 1, 0}, "ammo");
        assertResourceValue(new ItemStack(ModItems.AMMO_1.get()), new int[]{0, 0, 9, 0}, "ammo_1");
        assertResourceValue(new ItemStack(ModItems.AMMO_2.get()), new int[]{0, 0, 4, 0}, "ammo_2");
        assertResourceValue(new ItemStack(ModItems.AMMO_3.get()), new int[]{0, 0, 36, 0}, "ammo_3");
        assertResourceValue(new ItemStack(ModItems.ABYSSIUM_BLOCK_ITEM.get()), new int[]{0, 9, 0, 0},
                "abyssium_block");
        assertResourceValue(new ItemStack(ModItems.GRUDGE_BLOCK_ITEM.get()), new int[]{9, 0, 0, 0},
                "grudge_block");
        assertResourceValue(new ItemStack(ModItems.GRUDGE_HEAVY_DECO_BLOCK_ITEM.get()),
                new int[]{81, 0, 0, 0}, "grudge_heavy_deco_block");
        assertResourceValue(new ItemStack(ModItems.POLYMETAL_GRAVEL_BLOCK_ITEM.get()),
                new int[]{0, 0, 0, 4}, "polymetal_gravel_block");
        assertResourceValue(new ItemStack(ModItems.POLYMETAL_BLOCK_ITEM.get()), new int[]{0, 0, 0, 9},
                "polymetal_block");
        assertResourceValue(new ItemStack(ModItems.GRUDGE_HEAVY_BLOCK_ITEM.get()), new int[]{81, 0, 0, 0},
                "grudge_heavy_block");

        ItemStack abyssMetal = new ItemStack(ModItems.ABYSS_METAL.get());
        assertResourceValue(abyssMetal, new int[]{0, 1, 0, 0}, "abyss_metal");
        ItemStack legacyPolymetalAbyssMetal = abyssMetal.copy();
        legacyPolymetalAbyssMetal.setDamageValue(1);
        assertResourceValue(legacyPolymetalAbyssMetal, new int[]{0, 0, 0, 1},
                "abyss_metal legacy damage/meta 1");
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void marriageRingScanChecksEveryInventoryAndOffhandStack(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000015"), "shincolle_ring_scan"));
        player.getInventory().clearContent();

        ItemStack inactive = new ItemStack(ModItems.MARRIAGE_RING.get(), 64);
        ItemStack active = new ItemStack(ModItems.MARRIAGE_RING.get(), 64);
        active.getOrCreateTag().putBoolean("isActive", true);
        helper.assertTrue(inactive.getMaxStackSize() == 64 && active.getCount() == 64
                        && !ItemStack.isSameItemSameTags(inactive, active),
                "Active and inactive ring bundles incorrectly merged.");
        player.getInventory().setItem(0, inactive);
        player.getInventory().setItem(1, active);
        if (!MarriageRing.hasAnyRing(player) || !MarriageRing.hasActiveRing(player)) {
            throw new AssertionError("Ring state depended on the first matching inventory stack.");
        }

        active.split(1);
        helper.assertTrue(active.getCount() == 63 && MarriageRing.hasActiveRing(player),
                "Splitting an active ring bundle lost the remaining active rings.");

        active.getOrCreateTag().putBoolean("isActive", false);
        ItemStack activeOffhand = new ItemStack(ModItems.MARRIAGE_RING.get());
        activeOffhand.getOrCreateTag().putBoolean("isActive", true);
        player.getInventory().offhand.set(0, activeOffhand);
        if (!MarriageRing.hasActiveRing(player)) {
            throw new AssertionError("Active marriage ring in offhand was not detected.");
        }

        player.getInventory().clearContent();
        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void craneOwnerUuidPersistsAndRejectsAnotherPlayer(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer owner = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000016"), "shincolle_crane_owner"));
            FakePlayer other = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000017"), "shincolle_crane_other"));
            CapaTeitoku ownerCapa = owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            CapaTeitoku otherCapa = other.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (ownerCapa == null || otherCapa == null) {
                throw new AssertionError("Crane ownership test players have no Teitoku capability.");
            }
            ownerCapa.setPlayerUID(9401);
            otherCapa.setPlayerUID(9402);
            owner.getAbilities().instabuild = false;
            other.getAbilities().instabuild = false;

            BlockPos cranePos = helper.absolutePos(new BlockPos(2, 2, 2));
            level.setBlock(cranePos, ModBlocks.CRANE.get().defaultBlockState(), 3);
            if (!(level.getBlockEntity(cranePos) instanceof TileEntityCrane crane)) {
                throw new AssertionError("Crane block did not create its block entity.");
            }
            if (!crane.claimOrVerifyOwner(owner) || crane.claimOrVerifyOwner(other)) {
                throw new AssertionError("Crane claim did not bind the authenticated owner UUID.");
            }
            if (!crane.canUse(owner) || (!other.hasPermissions(2) && crane.canUse(other))) {
                throw new AssertionError("Crane access control did not enforce its owner UUID.");
            }

            CompoundTag saved = crane.getUpdateTag();
            TileEntityCrane loaded = new TileEntityCrane(cranePos, ModBlocks.CRANE.get().defaultBlockState());
            loaded.load(saved);
            if (!owner.getUUID().equals(loaded.getOwnerUUID()) || loaded.getPlayerUID() != 9401) {
                throw new AssertionError("Crane owner identity did not survive NBT save/load.");
            }
            if (loaded.claimOrVerifyOwner(other)) {
                throw new AssertionError("Reloaded crane could be claimed by another player.");
            }

            Entity otherShipEntity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            Entity ownerShipEntity = entities.add(ModEntities.BB_HIEI.get().create(level));
            if (!(otherShipEntity instanceof BasicEntityShip otherShip)
                    || !(ownerShipEntity instanceof BasicEntityShip ownerShip)) {
                throw new AssertionError("Failed to create ships for crane ownership filter test.");
            }
            otherShip.setOwnerUUID(other.getUUID());
            otherShip.setPlayerUID(9401);
            ownerShip.setOwnerUUID(owner.getUUID());
            ownerShip.setPlayerUID(9401);
            for (BasicEntityShip ship : java.util.List.of(otherShip, ownerShip)) {
                ship.setStateMinor(ID.M.NumGrudge, 100);
                ship.setStateFlag(ID.F.NoFuel, false);
                ship.setInvulnerable(true);
                ship.setGuardedPos(cranePos.getX(), cranePos.getY(), cranePos.getZ(), level.dimension(), 1);
                ship.setStateFlag(ID.F.CanFollow, false);
                ship.setStateTimer(ID.T.CrandDelay, 0);
                ship.setStateMinor(ID.M.CraneState, 1);
                helper.assertTrue(ship.getStateMinor(ID.M.CraneState) == 1 && ship.hasGuardDestination()
                                && ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel),
                        "Ownership fixture must satisfy all non-ownership capture conditions.");
            }
            otherShip.moveTo(cranePos.getX() + 0.5D, cranePos.getY() - 2D, cranePos.getZ() + 0.5D, 0F, 0F);
            ownerShip.moveTo(cranePos.getX() + 1.5D, cranePos.getY() - 2D, cranePos.getZ() + 0.5D, 0F, 0F);
            otherShip.setStateTimer(ID.T.CrandDelay, 0);
            ownerShip.setStateTimer(ID.T.CrandDelay, 0);
            if (!level.addFreshEntity(otherShip) || !level.addFreshEntity(ownerShip)) {
                throw new AssertionError("Failed to add ships for crane ownership filter test.");
            }
            invokeNoArgProtected(crane, "checkCraningShip");
            if (crane.getDockedShip() != ownerShip) {
                throw new AssertionError("Crane selected another player's ship as its transfer destination.");
            }


            helper.succeed();
        }), new Vec3(2.5D, 0D, 2.5D), new Vec3(3.5D, 0D, 2.5D));
    }

    @GameTest(template = "arena")
    public static void teamCooldownRejectsCreateAndDisbandReplay(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        FakePlayer player = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000018"), "shincolle_team_cooldown"));
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null || !ServerDataManager.isInitialized()) {
            throw new AssertionError("Team cooldown test requires initialized server data and capability.");
        }
        int uid = 9501;
        capa.setPlayerUID(uid);
        ServerDataManager.removeTeamData(uid);

        capa.setTeamCooldown(10);
        if (ServerDataManager.teamCreate(player, "CooldownTest")) {
            throw new AssertionError("Team creation ignored an active cooldown.");
        }
        capa.setTeamCooldown(0);
        if (!ServerDataManager.teamCreate(player, "CooldownTest")) {
            throw new AssertionError("Team creation failed after cooldown expired.");
        }
        capa.setTeamCooldown(10);
        if (ServerDataManager.teamDisband(player) || ServerDataManager.getTeamData(uid) == null) {
            throw new AssertionError("Team disband replay ignored an active cooldown.");
        }
        capa.setTeamCooldown(0);
        if (!ServerDataManager.teamDisband(player) || ServerDataManager.getTeamData(uid) != null) {
            throw new AssertionError("Team disband failed after cooldown expired.");
        }

        helper.succeed();
    }

    @GameTest(template = "arena")
    public static void shipOwnerTransferUpdatesUuidAndNumericOwnerTogether(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("BB_KONGOU is not BasicEntityShip in owner-transfer test.");
            }
            FakePlayer newOwner = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000019"), "shincolle_new_owner"));
            CapaTeitoku capa = newOwner.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Owner-transfer test player has no Teitoku capability.");
            }
            capa.setPlayerUID(9601);
            ship.setOwnerUUID(UUID.fromString("00000000-0000-0000-0000-000000000099"));
            ship.setPlayerUID(1234);
            if (!level.addFreshEntity(ship) || !ServerDataManager.changeShipOwner(ship, newOwner)) {
                throw new AssertionError("Server owner transfer failed.");
            }
            // FakePlayer is not registered in ServerLevel's normal player lookup,
            // so TamableAnimal#isOwnedBy cannot resolve it even when the persisted
            // UUID is correct. Assert the two authoritative owner fields directly.
            if (!newOwner.getUUID().equals(ship.getOwnerUUID()) || ship.getPlayerUID() != 9601) {
                throw new AssertionError("Owner transfer left identity inconsistent. expectedUuid=" + newOwner.getUUID()
                        + " actualUuid=" + ship.getOwnerUUID() + " expectedUid=9601 actualUid=" + ship.getPlayerUID()
                        + " vanillaOwned=" + ship.isOwnedBy(newOwner));
            }

            int shipUid = ship.getShipUID();
            ServerDataManager.removeShipData(shipUid);
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipOwnerUidResyncRepairsMatchingUuidOwner(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000020"), "uid_resync_owner"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Owner UID resync test player has no Teitoku capability.");
            }
            capa.setPlayerUID(9601);

            BasicEntityShip ship = createOwnerUidResyncShip(level, entities, player.getUUID(), 1234);
            if (!ship.resyncOwnerUid(player) || ship.getPlayerUID() != 9601
                    || !player.getName().getString().equals(ship.ownerName)) {
                throw new AssertionError("Matching UUID owner did not repair the ship owner UID and name.");
            }

            ServerDataManager.removeShipData(ship.getShipUID());
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipOwnerUidResyncRejectsDifferentUuid(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000021"), "uid_resync_other"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Different-owner UID resync test player has no Teitoku capability.");
            }
            capa.setPlayerUID(9602);

            BasicEntityShip ship = createOwnerUidResyncShip(level, entities,
                    UUID.fromString("00000000-0000-0000-0000-000000000099"), 1234);
            if (ship.resyncOwnerUid(player) || ship.getPlayerUID() != 1234) {
                throw new AssertionError("A different UUID owner changed the ship owner UID.");
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipOwnerUidResyncRejectsUnassignedPlayerUid(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000022"), "uid_resync_zero"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Zero-UID resync test player has no Teitoku capability.");
            }
            capa.setPlayerUID(0);

            BasicEntityShip ship = createOwnerUidResyncShip(level, entities, player.getUUID(), 1234);
            if (ship.resyncOwnerUid(player) || ship.getPlayerUID() != 1234) {
                throw new AssertionError("An unassigned player UID changed the ship owner UID.");
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipOwnerUidResyncSkipsMatchingUid(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000023"), "uid_resync_same"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Matching-UID resync test player has no Teitoku capability.");
            }
            capa.setPlayerUID(9603);

            BasicEntityShip ship = createOwnerUidResyncShip(level, entities, player.getUUID(), 9603);
            if (ship.resyncOwnerUid(player) || ship.getPlayerUID() != 9603) {
                throw new AssertionError("An already matching owner UID was reported as changed.");
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipInteractionResyncsOwnerUidBeforeWedding(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000024"), "uid_resync_wedding"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                throw new AssertionError("Wedding UID resync test player has no Teitoku capability.");
            }
            capa.setPlayerUID(9604);
            player.getAbilities().instabuild = false;
            player.setShiftKeyDown(true);
            ItemStack ring = new ItemStack(ModItems.MARRIAGE_RING.get());
            player.setItemInHand(InteractionHand.MAIN_HAND, ring);

            BasicEntityShip ship = createOwnerUidResyncShip(level, entities, player.getUUID(), 1234);
            InteractionResult result = ship.mobInteract(player, InteractionHand.MAIN_HAND);
            if (!result.consumesAction() || ship.getPlayerUID() != 9604
                    || !ship.getStateFlag(ID.F.IsMarried) || !ring.isEmpty()) {
                throw new AssertionError("Owner UID resync did not allow wedding interaction to consume the ring.");
            }

            ServerDataManager.removeShipData(ship.getShipUID());
            helper.succeed();
        });
    }

    private static BasicEntityShip createOwnerUidResyncShip(ServerLevel level, GameTestEntities entities,
                                                              UUID ownerUuid, int ownerUid) {
        Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
        if (!(entity instanceof BasicEntityShip ship)) {
            throw new AssertionError("BB_KONGOU is not BasicEntityShip in owner UID resync test.");
        }
        ship.setOwnerUUID(ownerUuid);
        ship.setPlayerUID(ownerUid);
        if (!level.addFreshEntity(ship)) {
            throw new AssertionError("Could not add BB_KONGOU for owner UID resync test.");
        }
        return ship;
    }

    @GameTest(template = "arena")
    public static void shipMovementFloorAppliesWhenEquipMovNegative(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship) || !level.addFreshEntity(ship)) {
                throw new AssertionError("Could not create and add BB_KONGOU for MOV floor test.");
            }

            AttrsAdv attrs = (AttrsAdv) ship.getAttrs();
            float moraleMov = attrs.getAttrsMorale(ID.Attrs.MOV);
            float potionMov = attrs.getAttrsPotion(ID.Attrs.MOV);
            if (moraleMov != 0F || potionMov != 0F) {
                throw new AssertionError("Unexpected initial MOV contributions. morale=" + moraleMov
                        + " potion=" + potionMov);
            }

            float rawMov = 0.4F;
            float equipMov = -0.7F;
            attrs.setAttrsRaw(ID.Attrs.MOV, rawMov);
            attrs.setAttrsEquip(ID.Attrs.MOV, equipMov);
            ship.calcShipAttributes(0, false);

            float buffedMov = attrs.getAttrsBuffed(ID.Attrs.MOV);
            float expected = rawMov * BasicEntityShip.MIN_MOV_RATIO;
            AttributeInstance movement = ship.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement == null || Math.abs(buffedMov) > 1.0E-5F
                    || Math.abs(movement.getBaseValue() - expected) > 1.0E-5D) {
                throw new AssertionError("Friendly MOV floor not applied. raw=" + rawMov + " equip=" + equipMov
                        + " buffed=" + buffedMov + " expected=" + expected
                        + " actual=" + (movement == null ? "missing" : movement.getBaseValue()));
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void hostileShipMovementFloorAppliesWhenEquipMovNegative(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity entity = entities.add(ModEntities.BB_YAMATO_MOB.get().create(level));
            if (!(entity instanceof BasicEntityShipHostile ship) || !level.addFreshEntity(ship)) {
                throw new AssertionError("Could not create and add BB_YAMATO_MOB for MOV floor test.");
            }

            AttrsAdv attrs = (AttrsAdv) ship.getAttrs();
            float moraleMov = attrs.getAttrsMorale(ID.Attrs.MOV);
            float potionMov = attrs.getAttrsPotion(ID.Attrs.MOV);
            if (moraleMov != 0F || potionMov != 0F) {
                throw new AssertionError("Unexpected initial hostile MOV contributions. morale=" + moraleMov
                        + " potion=" + potionMov);
            }

            float rawMov = 0.4F;
            float equipMov = -0.7F;
            attrs.setAttrsRaw(ID.Attrs.MOV, rawMov);
            attrs.setAttrsEquip(ID.Attrs.MOV, equipMov);
            ship.calcShipAttributes(0, false);

            float buffedMov = attrs.getAttrsBuffed(ID.Attrs.MOV);
            float expected = rawMov * BasicEntityShip.MIN_MOV_RATIO;
            AttributeInstance movement = ship.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement == null || Math.abs(buffedMov) > 1.0E-5F
                    || Math.abs(movement.getBaseValue() - expected) > 1.0E-5D) {
                throw new AssertionError("Hostile MOV floor not applied. raw=" + rawMov + " equip=" + equipMov
                        + " buffed=" + buffedMov + " expected=" + expected
                        + " actual=" + (movement == null ? "missing" : movement.getBaseValue()));
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void shipMovementAboveFloorPreservesEquipMov(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            Entity entity = entities.add(ModEntities.BB_KONGOU.get().create(level));
            if (!(entity instanceof BasicEntityShip ship) || !level.addFreshEntity(ship)) {
                throw new AssertionError("Could not create and add BB_KONGOU for MOV regression test.");
            }

            AttrsAdv attrs = (AttrsAdv) ship.getAttrs();
            float moraleMov = attrs.getAttrsMorale(ID.Attrs.MOV);
            float potionMov = attrs.getAttrsPotion(ID.Attrs.MOV);
            if (moraleMov != 0F || potionMov != 0F) {
                throw new AssertionError("Unexpected initial MOV contributions. morale=" + moraleMov
                        + " potion=" + potionMov);
            }

            float rawMov = 0.4F;
            float equipMov = -0.05F;
            float expected = rawMov + equipMov;
            attrs.setAttrsRaw(ID.Attrs.MOV, rawMov);
            attrs.setAttrsEquip(ID.Attrs.MOV, equipMov);
            ship.calcShipAttributes(0, false);

            float buffedMov = attrs.getAttrsBuffed(ID.Attrs.MOV);
            AttributeInstance movement = ship.getAttribute(Attributes.MOVEMENT_SPEED);
            if (movement == null || Math.abs(buffedMov - expected) > 1.0E-5F
                    || Math.abs(movement.getBaseValue() - expected) > 1.0E-5D) {
                throw new AssertionError("Friendly MOV above floor changed unexpectedly. raw=" + rawMov
                        + " equip=" + equipMov + " buffed=" + buffedMov + " expected=" + expected
                        + " actual=" + (movement == null ? "missing" : movement.getBaseValue()));
            }

            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void targetClassPacketRequiresObservedNearbyEntity(GameTestHelper helper) {
        withEntities(helper, entities -> {
            ServerLevel level = helper.getLevel();
            FakePlayer player = FakePlayerFactory.get(level,
                    new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000020"), "shincolle_target_class"));
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            Entity cow = entities.add(EntityType.COW.create(level));
            if (capa == null || cow == null) {
                throw new AssertionError("Failed to create target-class packet test state.");
            }
            int uid = 9701;
            capa.setPlayerUID(uid);
            HashMap<Integer, String> oversizedLegacyList = new HashMap<>();
            for (int i = 0; i < 100; i++) {
                String name = "LegacyClass" + i;
                oversizedLegacyList.put(name.hashCode(), name);
            }
            ServerDataManager.setPlayerTargetClass(uid, oversizedLegacyList);
            HashMap<Integer, String> sanitized = ServerDataManager.getPlayerTargetClass(uid);
            if (sanitized == null || sanitized.size() != ServerDataManager.MAX_CUSTOM_TARGET_CLASSES) {
                throw new AssertionError("Oversized target-class state was not capped during migration.");
            }
            ServerDataManager.setPlayerTargetClass(uid, new HashMap<>());
            player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.POINTER.get()));

            Vec3 playerPos = helper.absoluteVec(new Vec3(1.5D, 2D, 1.5D));
            Vec3 cowPos = helper.absoluteVec(new Vec3(3.5D, 2D, 1.5D));
            for (BlockPos pos : BlockPos.betweenClosed(
                    BlockPos.containing(playerPos.x - 1D, playerPos.y - 1D, playerPos.z - 1D),
                    BlockPos.containing(cowPos.x + 1D, cowPos.y + 3D, cowPos.z + 1D))) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
            player.moveTo(playerPos.x, playerPos.y, playerPos.z, 0F, 0F);
            cow.moveTo(cowPos.x, cowPos.y, cowPos.z, 0F, 0F);
            if (!level.addFreshEntity(cow)) {
                throw new AssertionError("Failed to add observed entity for target-class packet test.");
            }

            C2SGUIInputPacket forged = new C2SGUIInputPacket(C2SGUIInputPacket.SetTarClass,
                    new int[]{player.getId(), 0, cow.getId()}, "Zombie");
            invokePacketHandler(forged, "handleSetTarClass", player);
            if (ServerDataManager.hasPlayerTargetClass(uid, "Zombie")) {
                throw new AssertionError("Packet persisted a class name that did not match its target entity.");
            }

            String observedClass = cow.getClass().getSimpleName();
            C2SGUIInputPacket observed = new C2SGUIInputPacket(C2SGUIInputPacket.SetTarClass,
                    new int[]{player.getId(), 0, cow.getId()}, observedClass);
            invokePacketHandler(observed, "handleSetTarClass", player);
            if (!ServerDataManager.hasPlayerTargetClass(uid, observedClass)) {
                throw new AssertionError("Packet rejected an observed nearby target class.");
            }

            ServerDataManager.setPlayerTargetClass(uid, observedClass);
            helper.succeed();
        });
    }

    @GameTest(template = "arena")
    public static void waypointPairingRequiresActualWaypointOwner(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer owner = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000013"), "shincolle_waypoint_owner"));
        ServerPlayer otherPlayer = FakePlayerFactory.get(level,
                new GameProfile(UUID.fromString("00000000-0000-0000-0000-000000000014"), "shincolle_waypoint_other"));

        int ownerUid = 9100;
        owner.getCapability(CapaTeitokuProvider.CAPABILITY).ifPresent(capa -> capa.setPlayerUID(ownerUid));
        BlockPos from = helper.absolutePos(new BlockPos(2, 2, 2));
        BlockPos to = helper.absolutePos(new BlockPos(5, 2, 2));
        level.setBlock(from, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
        level.setBlock(to, ModBlocks.WAYPOINT.get().defaultBlockState(), 3);
        TileEntityWaypoint fromWaypoint = (TileEntityWaypoint) level.getBlockEntity(from);
        TileEntityWaypoint toWaypoint = (TileEntityWaypoint) level.getBlockEntity(to);
        if (fromWaypoint == null || toWaypoint == null) {
            throw new AssertionError("Waypoint block did not create its block entity.");
        }
        BlockWaypoint waypointBlock = (BlockWaypoint) ModBlocks.WAYPOINT.get();
        waypointBlock.setPlacedBy(level, from, level.getBlockState(from), owner,
                new ItemStack(ModItems.WAYPOINT_BLOCK_ITEM.get()));
        waypointBlock.setPlacedBy(level, to, level.getBlockState(to), owner,
                new ItemStack(ModItems.WAYPOINT_BLOCK_ITEM.get()));
        if (fromWaypoint.getPlayerUID() != ownerUid || !owner.getUUID().equals(fromWaypoint.getOwnerUUID())
                || toWaypoint.getPlayerUID() != ownerUid || !owner.getUUID().equals(toWaypoint.getOwnerUUID())) {
            throw new AssertionError("Waypoint placement did not persist its owner identity.");
        }

        owner.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TARGET_WRENCH.get()));
        otherPlayer.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.TARGET_WRENCH.get()));
        Vec3 pairingPos = Vec3.atCenterOf(from);
        owner.moveTo(pairingPos.x, pairingPos.y, pairingPos.z, 0F, 0F);
        otherPlayer.moveTo(pairingPos.x, pairingPos.y, pairingPos.z, 0F, 0F);

        // A forged legacy UID is insufficient: the authenticated player's UUID
        // must be the owner before a route may be changed.
        TileEntityHelper.pairingWaypoints(otherPlayer, ownerUid, level, from, to);
        if (fromWaypoint.hasNextWaypoint()) {
            throw new AssertionError("A non-owner changed a waypoint route using a forged UID.");
        }

        TileEntityHelper.pairingWaypoints(owner, ownerUid, level, from, to);
        if (!to.equals(fromWaypoint.getNextWaypoint()) || !from.equals(toWaypoint.getLastWaypoint())) {
            throw new AssertionError("The actual owner could not pair their waypoints.");
        }
        helper.succeed();
    }

    private static void assertLavaFuelConversion(IFluidHandler fluidHandler, int initialPower, float fuelMagnifier,
                                                  Runnable serverTick, IntSupplier powerAfterTick, String shipyardName) {
        if (fluidHandler.fill(new FluidStack(Fluids.WATER, 1000), IFluidHandler.FluidAction.EXECUTE) != 0) {
            throw new AssertionError(shipyardName + " accepted a non-lava fluid.");
        }
        if (fluidHandler.fill(new FluidStack(Fluids.LAVA, 1000), IFluidHandler.FluidAction.EXECUTE) != 1000) {
            throw new AssertionError(shipyardName + " did not accept one lava bucket through its fluid handler.");
        }

        serverTick.run();

        int expectedPower = initialPower + (int) (20000 * fuelMagnifier);
        if (powerAfterTick.getAsInt() != expectedPower) {
            throw new AssertionError(shipyardName + " converted lava to the wrong power value. expected="
                    + expectedPower + " actual=" + powerAfterTick.getAsInt());
        }
        if (!fluidHandler.getFluidInTank(0).isEmpty()) {
            throw new AssertionError(shipyardName + " did not consume the converted lava.");
        }
    }

    private static void assertPacketDecodeRejected(Runnable decoder, String message) {
        try {
            decoder.run();
        } catch (RuntimeException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static void assertFloatEquals(float expected, float actual, String message) {
        if (Math.abs(expected - actual) > 0.0001F) {
            throw new AssertionError(message + " expected=" + expected + " actual=" + actual);
        }
    }

    private static ServerPlayer createFollowTestOwner(GameTestHelper helper, ServerLevel level, UUID uuid,
                                                      String name) {
        try {
            Method m = GameTestHelper.class.getMethod("makeMockPlayer");
            Object obj = m.invoke(helper);
            if (obj instanceof ServerPlayer serverPlayer) {
                return serverPlayer;
            }
        } catch (ReflectiveOperationException ignored) {
            // Fallback below.
        }

        return FakePlayerFactory.get(level, new GameProfile(uuid, name));
    }

    private static GoalSelector extractGoalSelector(Mob mob) {
        try {
            Field goalSelectorField = Mob.class.getDeclaredField("goalSelector");
            goalSelectorField.setAccessible(true);
            Object value = goalSelectorField.get(mob);
            if (value instanceof GoalSelector selector) {
                return selector;
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inspect goal selector via reflection.", e);
        }

        throw new AssertionError("Failed to resolve goal selector via reflection.");
    }

    private static GoalSelector extractTargetSelector(Mob mob) {
        try {
            Field targetSelectorField = Mob.class.getDeclaredField("targetSelector");
            targetSelectorField.setAccessible(true);
            Object value = targetSelectorField.get(mob);
            if (value instanceof GoalSelector selector) {
                return selector;
            }
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inspect target selector via reflection.", e);
        }

        throw new AssertionError("Failed to resolve target selector via reflection.");
    }

    private static ServerBossEvent extractBossEvent(BasicEntityShipHostile hostile) {
        try {
            Field field = BasicEntityShipHostile.class.getDeclaredField("bossEvent");
            field.setAccessible(true);
            return (ServerBossEvent) field.get(hostile);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inspect hostile boss event via reflection.", e);
        }
    }

    private static void assertLightCruiserGoalPriority(GameTestHelper helper, ServerLevel level,
                                                       EntityType<?> type, String id) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            Entity entity = entities.add(type.create(level));
            if (!(entity instanceof BasicEntityShip ship)) {
                throw new AssertionError("Entity is not BasicEntityShip in light cruiser AI test: " + id);
            }

            ship.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(ship)) {
                throw new AssertionError("Failed to add entity for light cruiser AI test: " + id);
            }

            invokeNoArgProtected(ship, "clearAITasks");
            invokeNoArgProtected(ship, "setAIList");

            GoalSelector selector = extractGoalSelector(ship);
            int skillPriority = findGoalPriority(selector, ShipSkillAttackGoal.class);
            int rangePriority = findGoalPriority(selector, ShipRangeAttackGoal.class);

            if (skillPriority != 0) {
                throw new AssertionError("SkillAttack goal priority mismatch for " + id + ". expected=0 actual="
                        + skillPriority);
            }

            if (rangePriority != 11) {
                throw new AssertionError("RangeAttack goal priority mismatch for " + id + ". expected=11 actual="
                        + rangePriority);
            }
        }

    }

    private static int findGoalPriority(GoalSelector selector, Class<? extends Goal> goalClass) {
        int bestPriority = Integer.MAX_VALUE;
        for (WrappedGoal wrappedGoal : selector.getAvailableGoals()) {
            if (goalClass.isInstance(wrappedGoal.getGoal())) {
                bestPriority = Math.min(bestPriority, wrappedGoal.getPriority());
            }
        }

        return bestPriority == Integer.MAX_VALUE ? -1 : bestPriority;
    }

    private static void openDeskMenu(ServerPlayer player) {
        // The radar desk item opens guiType 1; no block placement is needed to make
        // the desk menu valid for the command.
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(ModItems.DESK_ITEM_RADAR.get()));
        player.containerMenu = new ContainerDesk(1, player.getInventory(), 1, null);
    }

    private static void invokePacketHandler(C2SGUIInputPacket packet, String methodName, ServerPlayer player) {
        try {
            Method method = C2SGUIInputPacket.class.getDeclaredMethod(methodName, ServerPlayer.class);
            method.setAccessible(true);
            method.invoke(packet, player);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to invoke packet handler method: " + methodName, e);
        }
    }

    private static void invokeNoArgProtected(Object instance, String methodName) {
        Class<?> current = instance.getClass();
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(methodName);
                method.setAccessible(true);
                method.invoke(instance);
                return;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            } catch (ReflectiveOperationException e) {
                throw new AssertionError("Failed to invoke protected method: " + methodName, e);
            }
        }

        throw new AssertionError("Failed to find protected method: " + methodName);
    }

    private static void assertDeclaredIntFields(Class<?> type, String... fieldNames) {
        for (String fieldName : fieldNames) {
            try {
                Field field = type.getDeclaredField(fieldName);
                if (field.getType() != int.class) {
                    throw new AssertionError(type.getSimpleName() + "." + fieldName
                            + " must hold an entity tick as an int.");
                }
            } catch (NoSuchFieldException e) {
                throw new AssertionError("Missing independent throttle field "
                        + type.getSimpleName() + "." + fieldName, e);
            }
        }
    }

    private static void assertStartInitializesThrottleFields(Goal goal, Entity entity, int now,
                                                              String... fieldNames) {
        entity.tickCount = now;
        goal.start();
        for (String fieldName : fieldNames) {
            int actual = readIntField(goal, fieldName);
            if (actual != now) {
                throw new AssertionError(goal.getClass().getSimpleName() + "." + fieldName
                        + " should initialize to the current entity tick. expected=" + now + " actual=" + actual);
            }
        }
    }

    private static void assertGoalRunsEveryTick(Goal goal) {
        if (!goal.requiresUpdateEveryTick()) {
            throw new AssertionError(goal.getClass().getSimpleName()
                    + " must request every-tick updates for real-time attack delays.");
        }
    }

    private static void assertGoalThrottleTiming(Goal goal, Entity entity, String fieldName,
                                                  int interval, int firstTick) {
        entity.tickCount = firstTick;
        goal.start();
        if (readIntField(goal, fieldName) != firstTick) {
            throw new AssertionError("Throttle did not initialize for immediate first execution: " + fieldName);
        }

        goal.tick();
        int firstNext = readIntField(goal, fieldName);
        if (firstNext != firstTick + interval) {
            throw new AssertionError("Throttle did not fire immediately. field=" + fieldName
                    + " expected=" + (firstTick + interval) + " actual=" + firstNext);
        }

        int skippedTick = firstTick + interval + 2;
        entity.tickCount = skippedTick;
        goal.tick();
        int skippedNext = readIntField(goal, fieldName);
        if (skippedNext != skippedTick + interval) {
            throw new AssertionError("Throttle should schedule from now after skipped ticks. field=" + fieldName
                    + " expected=" + (skippedTick + interval) + " actual=" + skippedNext);
        }

        int restartTick = skippedTick + 2;
        entity.tickCount = restartTick;
        goal.start();
        goal.tick();
        int restartNext = readIntField(goal, fieldName);
        if (restartNext != restartTick + interval) {
            throw new AssertionError("Throttle should fire immediately after restart. field=" + fieldName
                    + " expected=" + (restartTick + interval) + " actual=" + restartNext);
        }
    }

    private static int readIntField(Object instance, String fieldName) {
        try {
            Field field = instance.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            return field.getInt(instance);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to inspect throttle field "
                    + instance.getClass().getSimpleName() + "." + fieldName, e);
        }
    }

    private static void assertUnsupportedMutation(Runnable mutation, String message) {
        try {
            mutation.run();
        } catch (UnsupportedOperationException expected) {
            return;
        }
        throw new AssertionError(message);
    }

    private static EquipDefinition createSyncTestDefinition(String path, ResourceLocation item, int variant,
                                                              int equipType, Integer legacyId, float seed) {
        float[] stats = new float[Attrs.AttrsLength];
        for (int i = 0; i < stats.length; i++) {
            stats[i] = seed + i * 0.125F;
        }
        return new EquipDefinition(new ResourceLocation(Reference.MOD_ID, path), item, variant, equipType,
                legacyId, LegacyShipAttributeBridge.fromLegacyArray(stats), List.of("cannon", "aircraft"),
                3, "polymetal", 17, 29, equipType);
    }

    private static int[] getShipResourceValue(ItemStack stack) {
        if (!(stack.getItem() instanceof IShipResourceItem resource)) {
            throw new AssertionError("Test item does not implement IShipResourceItem: " + stack.getItem());
        }
        return resource.getResourceAmount(stack).toArray();
    }

    private static void assertResourceRanges(int[] actual, int[][] ranges, String description) {
        if (actual.length != ranges.length) {
            throw new AssertionError("Resource value length mismatch for " + description + ".");
        }
        for (int i = 0; i < ranges.length; i++) {
            if (actual[i] < ranges[i][0] || actual[i] > ranges[i][1]) {
                throw new AssertionError("Resource value outside expected range for " + description
                        + " at index " + i + ": " + actual[i] + " not in "
                        + ranges[i][0] + ".." + ranges[i][1]);
            }
        }
    }

    private static void assertResourceValue(ItemStack stack, int[] expected, String description) {
        int[] actual = getShipResourceValue(stack);
        if (!Arrays.equals(expected, actual)) {
            throw new AssertionError("Resource value changed for " + description + ". expected="
                    + Arrays.toString(expected) + " actual=" + Arrays.toString(actual));
        }
    }

    private static EquipDataSnapshot createSyncTestSnapshot(
            List<EquipDefinition> definitions,
            Map<ResourceLocation, Map<Integer, EquipDefinition>> itemVariants,
            Map<Integer, EquipDefinition> legacyDefinitions) {
        Map<ResourceLocation, EquipDefinition> byId = new HashMap<>();
        for (EquipDefinition definition : definitions) {
            byId.put(definition.id(), definition);
        }
        return new EquipDataSnapshot(byId, itemVariants, legacyDefinitions);
    }

    private static S2CEquipDataSyncPacket roundTripEquipDataPacket(EquipDataSnapshot snapshot) {
        FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            new S2CEquipDataSyncPacket(snapshot).encode(buffer);
            return new S2CEquipDataSyncPacket(buffer);
        } finally {
            buffer.release();
        }
    }

    private static S2CEquipDataSyncPacket decodeEquipDataPacket(FriendlyByteBuf buffer) {
        try {
            return new S2CEquipDataSyncPacket(buffer);
        } finally {
            buffer.release();
        }
    }

    private static void assertInvalidSyncKeepsSnapshot(S2CEquipDataSyncPacket packet,
                                                        EquipDataSnapshot expected, String caseName) {
        if (packet.isValid() || packet.applyToClient()) {
            throw new AssertionError("Malformed equipment sync was accepted: " + caseName);
        }
        if (ClientEquipData.current() != expected) {
            throw new AssertionError("Malformed equipment sync replaced existing state: " + caseName);
        }
    }

    private static void writeSyncTestDefinition(FriendlyByteBuf buffer, EquipDefinition definition) {
        writeSyncTestResourceLocation(buffer, definition.id());
        writeSyncTestResourceLocation(buffer, definition.item());
        buffer.writeVarInt(definition.variant());
        buffer.writeVarInt(definition.equipType());
        buffer.writeBoolean(definition.legacyEquipId() != null);
        if (definition.legacyEquipId() != null) {
            buffer.writeVarInt(definition.legacyEquipId());
        }
        List<Map.Entry<ResourceLocation, Float>> stats = definition.stats().asMap().entrySet().stream()
                .filter(entry -> entry.getValue() != 0F)
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .toList();
        buffer.writeVarInt(stats.size());
        for (Map.Entry<ResourceLocation, Float> stat : stats) {
            writeSyncTestResourceLocation(buffer, stat.getKey());
            buffer.writeFloat(stat.getValue());
        }
        List<Map.Entry<ResourceLocation, ShipAttackEffect>> attackEffects = definition.attackEffects().entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparing(ResourceLocation::toString)))
                .toList();
        buffer.writeVarInt(attackEffects.size());
        for (Map.Entry<ResourceLocation, ShipAttackEffect> entry : attackEffects) {
            writeSyncTestResourceLocation(buffer, entry.getKey());
            buffer.writeVarInt(entry.getValue().amplifier());
            buffer.writeVarInt(entry.getValue().durationTicks());
            buffer.writeVarInt(entry.getValue().chancePercent());
        }
        buffer.writeVarInt(definition.compatible().size());
        for (String compatible : definition.compatible()) {
            buffer.writeUtf(compatible, 128);
        }
        buffer.writeVarInt(definition.enchantType());
        buffer.writeUtf(definition.developMaterial(), 128);
        buffer.writeVarInt(definition.developAmount());
        buffer.writeVarInt(definition.rareMean());
        buffer.writeVarInt(definition.rollType());
    }

    private static void writeSyncTestResourceLocation(FriendlyByteBuf buffer, ResourceLocation value) {
        buffer.writeUtf(value.toString(), 256);
    }

    private static void assertEquipDefinitionEquals(EquipDefinition expected, EquipDefinition actual) {
        if (actual == null || !expected.id().equals(actual.id()) || !expected.item().equals(actual.item())
                || expected.variant() != actual.variant() || expected.equipType() != actual.equipType()
                || !Objects.equals(expected.legacyEquipId(), actual.legacyEquipId())
                || !expected.stats().asMap().equals(actual.stats().asMap())
                || !expected.attackEffects().equals(actual.attackEffects())
                || !expected.compatible().equals(actual.compatible())
                || expected.enchantType() != actual.enchantType()
                || !expected.developMaterial().equals(actual.developMaterial())
                || expected.developAmount() != actual.developAmount()
                || expected.rareMean() != actual.rareMean() || expected.rollType() != actual.rollType()) {
            throw new AssertionError("Equipment definition changed during synchronization. expected="
                    + expected.id() + " actual=" + (actual == null ? "null" : actual.id()));
        }
    }

    private static void assertCanCreate(GameTestHelper helper, ServerLevel level, EntityType<?> type, String id) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            Entity entity = entities.add(type.create(level));
            if (entity == null) {
                throw new AssertionError("EntityType#create returned null: " + id);
            }
        }
    }

    private static void assertEggIconForShipClass(int shipClass, int expectedIcon) {
        ItemStack egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        ShipSpawnEgg.setShipClass(egg, shipClass);
        int actualIcon = ShipSpawnEgg.getEggIcon(egg);
        if (actualIcon != expectedIcon) {
            throw new AssertionError("Ship egg icon mismatch for class=" + shipClass + " expected="
                    + expectedIcon + " actual=" + actualIcon);
        }
    }

    private static void assertModelLayer0(String modelFileName, String expectedTexture) {
        Path modelPath = Path.of("src", "main", "resources", "assets", Reference.MOD_ID, "models", "item", modelFileName);
        try {
            String content = Files.readString(modelPath);
            String expectedLine = "\"layer0\": \"" + expectedTexture + "\"";
            if (!content.contains(expectedLine)) {
                throw new AssertionError("Spawn egg model texture mismatch in " + modelFileName + " expected="
                        + expectedTexture);
            }
        } catch (Exception e) {
            throw new AssertionError("Failed to validate spawn egg model file: " + modelPath, e);
        }
    }

    private static void assertCanSpawnAndTick(GameTestHelper helper, ServerLevel level,
                                              EntityType<?> type, String id) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            Entity entity = entities.add(type.create(level));
            if (entity == null) {
                throw new AssertionError("EntityType#create returned null: " + id);
            }
            if (entity instanceof BasicEntityShip ship) {
                // only spawning and one tick are under test, not what a fueled ship would do
                entities.allowOutOfFuel(ship);
            }

            entity.moveTo(0.5D, level.getSharedSpawnPos().getY() + 1D, 0.5D, 0F, 0F);
            if (!level.addFreshEntity(entity)) {
                throw new AssertionError("Failed to add entity to level: " + id);
            }

            try {
                entity.tick();
            } catch (Throwable t) {
                throw new AssertionError("Entity tick failed on dedicated server: " + id, t);
            }
        }
    }

    private static void assertItemTooltipSafe(ServerLevel level, Item item, String id, TooltipFlag tooltipFlag) {
        ItemStack stack = new ItemStack(item);
        if (stack.isEmpty()) {
            throw new AssertionError("Failed to create ItemStack: " + id);
        }

        List<Component> tooltip = new ArrayList<>();
        item.appendHoverText(stack, level, tooltip, tooltipFlag);
    }
}
