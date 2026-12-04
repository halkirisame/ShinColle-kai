package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.client.PointerGuardOrders;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.PointerItem;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PointerAirInputGameTests {

    private PointerAirInputGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sneakSprintLeftClickOnAirClearsTeam(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "air_clear", 6101)) {
                PointerSingleModeGameTests.addShip(context, 0, 96101, new Vec3(4.5D, 2D, 1.5D));
                helper.assertTrue(context.capa().getTeamMember(0, 0) == 96101, "Team fixture is empty.");
                context.player().setShiftKeyDown(true);
                context.player().setSprinting(false);
                helper.assertTrue(!context.player().isSprinting(), "Fixture must be standing still.");
                List<C2SGUIInputPacket> sent = new ArrayList<>();
                invokeLeftClick(context.player(), null, miss(context.player()), true, sent);
                helper.assertTrue(sent.size() == 1, "Air clear must send exactly one packet.");
                helper.assertTrue(packetType(sent.get(0)) == C2SGUIInputPacket.ClearTeam,
                        "Air clear sent SetMove instead of ClearTeam.");
                PointerSingleModeGameTests.invokePacketHandler(sent.get(0), "handleClearTeam", context.player());
                for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                    helper.assertTrue(context.capa().getTeamMember(0, slot) == 0,
                            "Air clear left a ship in slot " + slot);
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sprintInputDoesNotChangeGuardType(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "guard_sprint", 6102)) {
                context.player().setShiftKeyDown(true);
                BlockHitResult block = block(helper);
                for (boolean running : new boolean[]{false, true}) {
                    context.player().setSprinting(running);
                    helper.assertTrue(context.player().isSprinting() == running, "Sprint fixture was not applied.");
                    List<C2SGUIInputPacket> sent = new ArrayList<>();
                    invokeLeftClick(context.player(), block, true, sent);
                    helper.assertTrue(sent.isEmpty(), "Block swing must not send a guard order.");
                    invokeAttackPress(context.player(), null, block, true, sent);
                    helper.assertTrue(sent.size() == 1 && packetType(sent.get(0)) == C2SGUIInputPacket.SetMove,
                            "Block input must remain a position order.");
                    int[] values = packetValues(sent.get(0));
                    helper.assertTrue(values[3] == (running ? 0 : 1) && values[7] == 0,
                            "Sprint input changed guard type or release-on-arrival.");
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sprintInputChangesFormationWhileStanding(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "air_formation", 6103)) {
                PointerItem.setMode(context.player().getMainHandItem(), PointerItem.MODE_FORMATION);
                context.player().setShiftKeyDown(false);
                context.player().setSprinting(false);
                helper.assertTrue(!context.player().isSprinting(), "Fixture must be standing still.");
                try {
                    List<C2SGUIInputPacket> sent = new ArrayList<>();
                    boolean canceled = invokeLeftClick(context.player(), null, miss(context.player()),
                            true, sent);
                    helper.assertTrue(!canceled && sent.isEmpty(),
                            "Standing sprint input did not queue the formation change.");
                    helper.assertTrue((boolean) formationField("formatFlag").get(null)
                            && (int) formationField("formatCD").get(null) == 20,
                            "Formation change was not queued for 20 ticks.");
                } catch (ReflectiveOperationException e) {
                    throw new GameTestAssertException("Cannot inspect formation queue: " + e);
                } finally {
                    resetFormationQueue();
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sneakLeftClickOnBlockStillGuardsPosition(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "guard_block", 6104)) {
                context.player().setShiftKeyDown(true);
                context.player().setSprinting(false);
                BlockHitResult block = block(helper);
                ItemStack pointer = context.player().getMainHandItem();
                for (int mode = 0; mode < 6; mode++) {
                    PointerItem.setMode(pointer, mode);
                    List<C2SGUIInputPacket> sent = new ArrayList<>();
                    invokeAttackPress(context.player(), null, block, true, sent);
                    if (mode > PointerItem.MODE_FORMATION) {
                        helper.assertTrue(sent.isEmpty(), "Caress mode sent a guard order.");
                    } else {
                        helper.assertTrue(sent.size() == 1 && packetType(sent.get(0)) == C2SGUIInputPacket.SetMove,
                                "Block guard sent the wrong packet.");
                        int[] values = packetValues(sent.get(0));
                        BlockPos destination = block.getBlockPos().above();
                        helper.assertTrue(values[2] == mode && values[3] == 1 && values[7] == 0
                                && values[4] == destination.getX() && values[5] == destination.getY()
                                && values[6] == destination.getZ(), "Block guard changed destination or flags.");
                    }
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sneakLeftClickOnAirDoesNothing(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "air_sneak", 6105)) {
                context.player().setShiftKeyDown(true);
                context.player().setSprinting(false);
                for (int mode = 0; mode < 6; mode++) {
                    PointerItem.setMode(context.player().getMainHandItem(), mode);
                    List<C2SGUIInputPacket> sent = new ArrayList<>();
                    invokeLeftClick(context.player(), miss(context.player()), false, sent);
                    helper.assertTrue(sent.isEmpty(), "Sneak alone on air sent an order.");
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void pointerBlocksCreativeAndSneakingMiningOnly(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "block_mining", 6106)) {
                BlockPos pos = block(helper).getBlockPos();
                var pointer = ModItems.POINTER.get();
                for (GameType mode : new GameType[]{GameType.SURVIVAL, GameType.CREATIVE}) {
                    context.player().setGameMode(mode);
                    helper.assertTrue(context.player().isCreative() == (mode == GameType.CREATIVE),
                            "Game mode fixture was not applied.");
                    for (boolean sneak : new boolean[]{false, true}) {
                        context.player().setShiftKeyDown(sneak);
                        helper.assertTrue(context.player().isShiftKeyDown() == sneak,
                                "Sneaking fixture was not applied.");
                        helper.assertTrue(pointer.canAttackBlock(context.level().getBlockState(pos),
                                        context.level(), pos, context.player())
                                        == (mode == GameType.SURVIVAL && !sneak),
                                "Pointer mining permission differs for " + mode + ", sneak=" + sneak);
                    }
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void blockGuardSwingsNeverSendOrders(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "guard_press", 6107)) {
                context.player().setShiftKeyDown(true);
                BlockHitResult block = block(helper);
                List<C2SGUIInputPacket> sent = new ArrayList<>();
                for (int tick = 0; tick < 20; tick++) {
                    boolean canceled = invokeLeftClick(context.player(), null, block, false, sent);
                    helper.assertTrue(canceled && sent.isEmpty(),
                            "Swing sent a guard order; only a press may send it.");
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void continuedSwingDoesNotBlockEntityTeamInput(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "entity_press", 6108)) {
                var ship = PointerSingleModeGameTests.addShip(context, 0, 96108, new Vec3(4.5D, 2D, 1.5D));
                context.player().setShiftKeyDown(true);
                List<C2SGUIInputPacket> sent = new ArrayList<>();
                invokeLeftClick(context.player(), new EntityHitResult(ship), null, false, sent);
                helper.assertTrue(sent.size() == 1 && packetType(sent.get(0)) == C2SGUIInputPacket.AddTeam,
                        "Continued swing blocked entity team input.");
                helper.succeed();
            }
        });
    }

    private static BlockHitResult miss(Player player) {
        Vec3 end = player.getEyePosition().add(0D, 64D, 0D);
        return BlockHitResult.miss(end, Direction.DOWN, BlockPos.containing(end));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void twoDistantBlockPressesBeforeTickSetThenReleaseGuard(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "distant_press", 6109)) {
                var player = context.player();
                player.setGameMode(GameType.SURVIVAL);
                player.setShiftKeyDown(true);
                player.setSprinting(false);
                player.setXRot(-90F);
                PointerItem.setMode(player.getMainHandItem(), PointerItem.MODE_SINGLE);
                helper.assertTrue(!player.isCreative() && player.isShiftKeyDown() && !player.isSprinting()
                                && player.getXRot() == -90F
                                && PointerItem.getMode(player.getMainHandItem()) == PointerItem.MODE_SINGLE,
                        "Distant press input fixture was not applied.");
                var ship = PointerSingleModeGameTests.addShip(context, 0, 96109, new Vec3(4.5D, 2D, 1.5D));
                ship.setStateMinor(ID.M.NumGrudge, 1000);
                ship.setStateFlag(ID.F.NoFuel, false);
                PointerSingleModeGameTests.select(context.capa(), 0);
                helper.assertTrue(ship.getStateMinor(ID.M.NumGrudge) > 0
                                && !ship.getStateFlag(ID.F.NoFuel) && !ship.hasGuardDestination()
                                && context.capa().isShipSelected(0, 0),
                        "Distant press needs a selected, fueled ship without a guard.");
                BlockPos pos = player.blockPosition().above(8);
                context.level().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
                try {
                    helper.assertTrue(context.level().getBlockState(pos).is(Blocks.STONE),
                            "Distant block fixture was not applied.");
                    HitResult nearHit = player.pick(4.5D, 1.0F, true);
                    HitResult distantHit = player.pick(64D, 1.0F, true);
                    helper.assertTrue(nearHit.getType() == HitResult.Type.MISS
                                    && distantHit instanceof BlockHitResult distantBlock
                                    && distantHit.getType() == HitResult.Type.BLOCK
                                    && distantBlock.getBlockPos().equals(pos),
                            "Fixture must be a vanilla-range MISS and a pointer-range BLOCK.");
                    long tick = context.level().getGameTime();
                    PointerGuardOrders orders = new PointerGuardOrders();
                    List<C2SGUIInputPacket> sent = new ArrayList<>();
                    // PRESS, RELEASE, PRESS: no swing or tick is needed between press callbacks.
                    invokeAttackPress(player.getMainHandItem(), player, null, distantHit,
                            true, orders::add, sent::add);
                    invokeAttackPress(player.getMainHandItem(), player, null, distantHit,
                            true, orders::add, sent::add);
                    helper.assertTrue(sent.isEmpty(), "Presses sent guard orders before END.");
                    orders.flush(false, true, () -> player.getMainHandItem().getItem() instanceof PointerItem);
                    helper.assertTrue(sent.size() == 2 && packetType(sent.get(1)) == C2SGUIInputPacket.SetMove
                                    && java.util.Arrays.equals(packetValues(sent.get(0)), packetValues(sent.get(1)))
                                    && context.level().getGameTime() == tick,
                            "END must send both distant presses in order without a swing.");
                    helper.assertTrue(packetType(sent.get(0)) == C2SGUIInputPacket.SetMove,
                            "First distant press must send a guard order.");
                    PointerSingleModeGameTests.invokePacketHandler(sent.get(0), "handleSetMove", player);
                    helper.assertTrue(ship.hasGuardDestination(), "First distant press did not set the guard.");
                    PointerSingleModeGameTests.invokePacketHandler(sent.get(1), "handleSetMove", player);
                    helper.assertTrue(!ship.hasGuardDestination() && ship.getStateFlag(ID.F.CanFollow),
                            "Second distant press did not release the guard and restore follow.");
                    orders.flush(false, true, () -> true);
                    helper.assertTrue(sent.size() == 2, "A later END resent distant guard orders.");
                } finally {
                    context.level().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
                }
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void attackPressOnlySendsForModifiedBlockWithoutEntity(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "press_filter", 6110)) {
                var ship = PointerSingleModeGameTests.addShip(context, 0, 96110, new Vec3(4.5D, 2D, 1.5D));
                BlockHitResult block = block(helper);
                List<C2SGUIInputPacket> sent = new ArrayList<>();
                invokeAttackPress(context.player(), new EntityHitResult(ship), block, true, sent);
                invokeAttackPress(context.player(), null, block, false, sent);
                invokeAttackPress(context.player(), null, miss(context.player()), true, sent);
                helper.assertTrue(sent.isEmpty(), "Entity, missing modifier or MISS sent a press guard order.");
                helper.succeed();
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void guardPressWaitsForCarriedSlotSyncAndKeepsPressContents(GameTestHelper helper) {
        PointerSingleModeGameTests.whenFixtureTicking(helper, () -> {
            try (var context = PointerSingleModeGameTests.createContext(helper, "press_slot_sync", 6111)) {
                var player = context.player();
                player.setGameMode(GameType.SURVIVAL);
                player.setShiftKeyDown(true);
                player.setSprinting(false);
                ItemStack pointer = player.getMainHandItem();
                PointerItem.setMode(pointer, PointerItem.MODE_SINGLE);
                player.getInventory().setItem(1, pointer);
                player.getInventory().setItem(0, new ItemStack(Items.STONE));
                player.getInventory().selected = 0;
                helper.assertTrue(!player.isCreative() && player.isShiftKeyDown() && !player.isSprinting()
                                && player.getMainHandItem().is(Items.STONE)
                                && player.getInventory().getItem(1).getItem() instanceof PointerItem,
                        "Press fixture needs a local pointer but an unsynchronized server stone slot.");
                var ship = PointerSingleModeGameTests.addShip(context, 0, 96111, new Vec3(4.5D, 2D, 1.5D));
                ship.setStateMinor(ID.M.NumGrudge, 1000);
                ship.setStateFlag(ID.F.NoFuel, false);
                PointerSingleModeGameTests.select(context.capa(), 0);
                helper.assertTrue(ship.getStateMinor(ID.M.NumGrudge) > 0
                                && !ship.getStateFlag(ID.F.NoFuel) && !ship.hasGuardDestination()
                                && context.capa().isShipSelected(0, 0),
                        "Slot sync needs a selected, fueled ship without a guard.");
                PointerGuardOrders orders = new PointerGuardOrders();
                List<C2SGUIInputPacket> sent = new ArrayList<>();
                BlockHitResult hit = block(helper);
                invokeAttackPress(pointer, player, null, hit, true, orders::add, sent::add);
                helper.assertTrue(sent.isEmpty() && player.getMainHandItem().is(Items.STONE)
                                && !ship.hasGuardDestination(),
                        "Press sent a guard before the carried slot was synchronized.");
                PointerItem.setMode(pointer, PointerItem.MODE_FORMATION);
                player.setSprinting(true);
                player.setShiftKeyDown(false);
                // The carried-item update precedes the client END flush.
                player.getInventory().selected = 1;
                helper.assertTrue(player.getMainHandItem() == pointer && player.isSprinting()
                                && !player.isShiftKeyDown()
                                && PointerItem.getMode(pointer) == PointerItem.MODE_FORMATION,
                        "Carried slot sync and post-press changes were not applied.");
                orders.flush(false, true, () -> player.getMainHandItem().getItem() instanceof PointerItem);
                helper.assertTrue(sent.size() == 1 && packetType(sent.get(0)) == C2SGUIInputPacket.SetMove,
                        "END did not send exactly one captured guard after carried slot sync.");
                int[] values = packetValues(sent.get(0));
                BlockPos destination = hit.getBlockPos().above();
                helper.assertTrue(values[2] == PointerItem.MODE_SINGLE && values[3] == 1
                                && values[4] == destination.getX() && values[5] == destination.getY()
                                && values[6] == destination.getZ() && values[7] == 0,
                        "END recomputed the guard instead of preserving press-time contents.");
                PointerSingleModeGameTests.invokePacketHandler(sent.get(0), "handleSetMove", player);
                helper.assertTrue(ship.hasGuardDestination(), "Synchronized guard was rejected by the server.");
                orders.flush(false, true, () -> true);
                helper.assertTrue(sent.size() == 1, "A later END resent the guard.");
                invokeAttackPress(pointer, player, null, hit, true, orders::add, sent::add);
                player.getInventory().selected = 0;
                helper.assertTrue(player.getMainHandItem().is(Items.STONE),
                        "Post-press switch away from the pointer was not applied.");
                orders.flush(false, true, () -> player.getMainHandItem().getItem() instanceof PointerItem);
                player.getInventory().selected = 1;
                orders.flush(false, true, () -> player.getMainHandItem().getItem() instanceof PointerItem);
                helper.assertTrue(sent.size() == 1 && ship.hasGuardDestination(),
                        "Switching away must discard the pending guard, not postpone it.");
                helper.succeed();
            }
        });
    }

    private static BlockHitResult block(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 1, 2));
        helper.getLevel().setBlockAndUpdate(pos, Blocks.STONE.defaultBlockState());
        helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.STONE), "Block fixture was not applied.");
        return new BlockHitResult(Vec3.atCenterOf(pos).add(0D, 0.5D, 0D), Direction.UP, pos, false);
    }

    private static boolean invokeLeftClick(Player player, HitResult blockHit, boolean sprintDown,
                                             List<C2SGUIInputPacket> sent) {
        return invokeLeftClick(player, null, blockHit, sprintDown, sent);
    }

    private static boolean invokeLeftClick(Player player, EntityHitResult entityHit, HitResult blockHit,
                                          boolean sprintDown, List<C2SGUIInputPacket> sent) {
        try {
            Method method = PointerItem.class.getDeclaredMethod("handleLeftClick", ItemStack.class, Player.class,
                    EntityHitResult.class, HitResult.class, boolean.class, Consumer.class);
            method.setAccessible(true);
            return (boolean) method.invoke(ModItems.POINTER.get(), player.getMainHandItem(), player,
                    entityHit, blockHit, sprintDown, (Consumer<C2SGUIInputPacket>) sent::add);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("Cannot execute pointer input: " + e);
        }
    }

    private static void invokeAttackPress(Player player, EntityHitResult entityHit, HitResult blockHit,
                                          boolean guardPositionDown, List<C2SGUIInputPacket> sent) {
        PointerGuardOrders orders = new PointerGuardOrders();
        invokeAttackPress(player.getMainHandItem(), player, entityHit, blockHit,
                guardPositionDown, orders::add, sent::add);
        orders.flush(false, true, () -> player.getMainHandItem().getItem() instanceof PointerItem);
    }

    private static void invokeAttackPress(ItemStack stack, Player player, EntityHitResult entityHit, HitResult blockHit,
                                          boolean guardPositionDown, Consumer<Runnable> queueOrder,
                                          Consumer<C2SGUIInputPacket> sendPacket) {
        try {
            Method method = PointerItem.class.getDeclaredMethod("handleAttackPress", ItemStack.class, Player.class,
                    EntityHitResult.class, HitResult.class, boolean.class, Consumer.class, Consumer.class);
            method.setAccessible(true);
            method.invoke(ModItems.POINTER.get(), stack, player,
                    entityHit, blockHit, guardPositionDown, queueOrder, sendPacket);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("Cannot execute pointer press: " + e);
        }
    }

    private static byte packetType(C2SGUIInputPacket packet) {
        try {
            Field field = C2SGUIInputPacket.class.getDeclaredField("type");
            field.setAccessible(true);
            return field.getByte(packet);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("Cannot inspect packet type: " + e);
        }
    }

    private static int[] packetValues(C2SGUIInputPacket packet) {
        try {
            Field field = C2SGUIInputPacket.class.getDeclaredField("values");
            field.setAccessible(true);
            return (int[]) field.get(packet);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("Cannot inspect packet values: " + e);
        }
    }

    private static Field formationField(String name) throws ReflectiveOperationException {
        Field field = PointerItem.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static void resetFormationQueue() {
        try {
            formationField("formatFlag").setBoolean(null, false);
            formationField("formatAddID").setInt(null, 0);
            formationField("formatCD").setInt(null, 0);
        } catch (ReflectiveOperationException e) {
            throw new GameTestAssertException("Cannot reset formation queue: " + e);
        }
    }
}
