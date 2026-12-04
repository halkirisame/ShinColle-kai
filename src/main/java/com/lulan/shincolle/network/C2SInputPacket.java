package com.lulan.shincolle.network;


import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.client.gui.inventory.ContainerShipInventory;
import com.lulan.shincolle.entity.BasicEntityMount;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.BasicEntitySummon;
import com.lulan.shincolle.entity.IShipEmotion;
import com.lulan.shincolle.entity.hime.EntityNorthernHime;
import com.lulan.shincolle.entity.hime.EntitySSNH;
import com.lulan.shincolle.entity.hime.HimeRiding;
import com.lulan.shincolle.equip.curios.ShipCuriosIntegration;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.reference.unitclass.Attrs;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.utility.LogHelper;
import com.lulan.shincolle.utility.PacketHelper;
import com.lulan.shincolle.utility.TargetHelper;
import com.lulan.shincolle.utility.TeamHelper;
import com.lulan.shincolle.utility.TileEntityHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.NetworkEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * Client-to-Server input packet.
 * <p>
 * Sent when the player uses keybinds, issues commands, or makes client-side
 * requests that need server processing (outside of GUI context).
 * <p>
 * Ported from 1.10.2 C2SInputPackets.
 */
public class C2SInputPacket {

    private static final int MAX_VALUES = 9;
    /** Request handlers answer only the requester, so they gate on this distance. */
    private static final double REQUEST_RANGE_SQR = 128.0D * 128.0D;
    /** Requests one player may make inside one window before the rest are dropped. */
    private static final int REQUEST_BUDGET = 20;
    private static final long REQUEST_WINDOW_TICKS = 20L;
    private static final int MAX_ATTRS_BONUS = Byte.MAX_VALUE;
    /** In-flight request budgets, keyed by player. Cleared on logout and server stop. */
    private static final Map<UUID, RequestWindow> REQUEST_WINDOWS = new HashMap<>();

    // ========== Packet IDs ==========

    public static final byte MountMove = 0;
    public static final byte MountGUI = 1;
    public static final byte SyncHandheld = 2;
    public static final byte CmdChOwner = 3;
    public static final byte CmdShipAttr = 4;
    public static final byte Request_SyncModel = 5;
    public static final byte Request_WpSet = 6;
    public static final byte Request_Riding = 7;
    public static final byte Request_ChestSet = 9;
    public static final byte Request_UnitName = 10;
    public static final byte Request_Buffmap = 11;
    public static final byte Request_EntityItemList = 14;
    public static final byte Request_ShipItemList = 15;

    // ========== Fields ==========

    private final byte type;
    private final int[] values;

    // ========== Constructors ==========

    public C2SInputPacket(byte type, int... values) {
        this.type = type;
        this.values = values != null ? values : new int[0];
    }

    /**
     * Decoder constructor
     */
    public C2SInputPacket(FriendlyByteBuf buf) {
        this.type = buf.readByte();
        this.values = PacketHelper.readIntArray(buf, MAX_VALUES);
    }

    /**
     * Encode
     */
    public void encode(FriendlyByteBuf buf) {
        buf.writeByte(type);
        PacketHelper.writeIntArray(buf, values);
    }

    // ========== Handler ==========

    public void handle(Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer sender = ctx.getSender();
            if (sender == null)
                return;

            try {
                switch (type) {
                    case MountMove:
                        handleMountMove(sender);
                        break;
                    case MountGUI:
                        handleMountGUI(sender);
                        break;
                    case SyncHandheld:
                        handleSyncHandheld(sender);
                        break;
                    case CmdChOwner:
                        handleCmdChOwner(sender);
                        break;
                    case CmdShipAttr:
                        handleCmdShipAttr(sender);
                        break;
                    case Request_SyncModel:
                        handleRequestSyncModel(sender);
                        break;
                    case Request_Riding:
                        handleRequestRiding(sender);
                        break;
                    case Request_UnitName:
                        handleRequestUnitName(sender);
                        break;
                    case Request_Buffmap:
                        handleRequestBuffmap(sender);
                        break;
                    case Request_WpSet:
                        handleRequestWpSet(sender);
                        break;
                    case Request_ChestSet:
                        handleRequestChestSet(sender);
                        break;
                    case Request_ShipItemList:
                        handleRequestShipItemList(sender);
                        break;
                    default:
                        LogHelper.debug("C2SInputPacket: unknown type=" + type);
                        break;
                }
            } catch (Exception e) {
                LogHelper.debug("C2SInputPacket: handler error type=" + type
                        + " err=" + e.getMessage());
            }
        });
        ctx.setPacketHandled(true);
    }

    // ========== Handler Methods ==========

    /**
     * Mount movement key input
     */
    private void handleMountMove(ServerPlayer player) {
        if (values.length < 1)
            return;

        if (player.isPassenger() && player.getVehicle() instanceof BasicEntityMount mount) {
            BasicEntityShip ship = mount.getHost();
            boolean sameOwner = ship != null && TargetHelper.checkSameOwner(player, ship);

            LogHelper.diag("DIAG: mount key recv keys=" + Integer.toBinaryString(values[0])
                    + " host=" + ship + " sameOwner=" + sameOwner);
            if (sameOwner) {
                mount.setMountKeyInput(values[0]);
            }
        } else {
            LogHelper.diag("DIAG: mount key recv rejected: not riding a mount, vehicle="
                    + player.getVehicle());
        }
    }

    /**
     * Mount open GUI key
     */
    private void handleMountGUI(ServerPlayer player) {
        // open host ship's GUI when on mount
        if (player.isPassenger() && player.getVehicle() instanceof BasicEntityMount mount) {
            BasicEntityShip ship = mount.getHost();

            if (ship != null && TargetHelper.checkSameOwner(player, ship)) {
                ship.openGUI(player);
            }
        }
        // ship riding on player
        else if (!player.getPassengers().isEmpty()
                && player.getPassengers().get(0) instanceof BasicEntityShip ship) {
            if (TargetHelper.checkSameOwner(player, ship)) {
                ship.openGUI(player);
            }
        }
    }

    /**
     * Sync current handheld item slot
     */
    private void handleSyncHandheld(ServerPlayer player) {
        if (values.length < 1)
            return;
        int slot = values[0];
        if (slot >= 0 && slot < 9 && player.getInventory().selected != slot) {
            // Move the slot the same way a hotbar key press does: leaving an item in
            // use or the attack cooldown running would let a client bypass both.
            player.getInventory().selected = slot;
            player.stopUsingItem();
            player.resetAttackStrengthTicker();
        }
    }

    /**
     * Command: change owner
     */
    private void handleCmdChOwner(ServerPlayer player) {
        // Require OP level 2
        if (!player.hasPermissions(2)) {
            LogHelper.info("C2SInputPacket: Player " + player.getName().getString()
                    + " tried to use CmdChOwner without permission");
            return;
        }

        // values: 0:owner eid, 1:ship eid
        if (values.length < 2)
            return;

        ServerLevel level = player.serverLevel();
        Entity ownerEntity = level.getEntity(values[0]);
        Entity shipEntity = level.getEntity(values[1]);

        if (ownerEntity instanceof ServerPlayer newOwner && shipEntity instanceof BasicEntityShip ship) {
            if (ServerDataManager.changeShipOwner(ship, newOwner)) {
                LogHelper.debug("C2SInputPacket: CmdChOwner - changed owner of " + ship + " to " + newOwner);
            }
        }
    }

    /**
     * Command: set ship attributes (admin/debug)
     */
    private void handleCmdShipAttr(ServerPlayer player) {
        // Require OP level 2
        if (!player.hasPermissions(2)) {
            LogHelper.info("C2SInputPacket: Player " + player.getName().getString()
                    + " tried to use CmdShipAttr without permission");
            return;
        }

        // values: 0:ship eid, 1:(unused world id), 2:level, 3-8:bonus values
        if (values.length < 3)
            return;

        ServerLevel level = player.serverLevel();
        Entity entity = level.getEntity(values[0]);

        if (entity instanceof BasicEntityShip ship) {
            if (values.length >= 9) {
                Attrs shipAttrs = ship.getAttrs();
                shipAttrs.setAttrsBonus(ID.AttrsBase.HP, clampAttrsBonus(values[3]));
                shipAttrs.setAttrsBonus(ID.AttrsBase.ATK, clampAttrsBonus(values[4]));
                shipAttrs.setAttrsBonus(ID.AttrsBase.DEF, clampAttrsBonus(values[5]));
                shipAttrs.setAttrsBonus(ID.AttrsBase.SPD, clampAttrsBonus(values[6]));
                shipAttrs.setAttrsBonus(ID.AttrsBase.MOV, clampAttrsBonus(values[7]));
                shipAttrs.setAttrsBonus(ID.AttrsBase.HIT, clampAttrsBonus(values[8]));
                ship.setShipLevel(values[2], true);
            } else {
                ship.setShipLevel(values[2], true);
            }
        }
    }

    /**
     * Bonus attributes are stored as bytes; keep a raw packet value inside the
     * range the field can hold instead of letting it wrap to a negative bonus.
     */
    private static int clampAttrsBonus(int value) {
        return Mth.clamp(value, 0, MAX_ATTRS_BONUS);
    }

    /**
     * Request server to sync model/emotion display
     */
    private void handleRequestSyncModel(ServerPlayer player) {
        // values: 0:entity id, 1:(unused world id)
        if (values.length < 1 || !consumeRequestBudget(player))
            return;

        Entity entity = player.serverLevel().getEntity(values[0]);
        if (!isRequestTargetVisible(player, entity))
            return;

        // syncEmotion casts to IShipEmotion; some summons (e.g. Rensouhou) do not
        // implement it, so keep the same guard the entity's own sync method uses.
        if ((entity instanceof BasicEntityShip || entity instanceof BasicEntityShipHostile
                || entity instanceof BasicEntitySummon) && entity instanceof IShipEmotion) {
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncEmotion(entity), player);
        }
    }

    /**
     * Request riding: make ship ride player
     */
    private void handleRequestRiding(ServerPlayer player) {
        // values: 0:entity id, 1:(unused world id)
        if (values.length < 1)
            return;

        ServerLevel level = player.serverLevel();
        Entity entity = level.getEntity(values[0]);

        if (entity instanceof BasicEntityShip ship
                && (ship instanceof EntityNorthernHime || ship instanceof EntitySSNH)
                && ship.level() == player.level() && player.distanceToSqr(ship) <= 64D
                && HimeRiding.canRideOwner(ship, player, InteractionHand.MAIN_HAND)) {
            ship.rideOwner(player);
        }
    }

    /**
     * Request unit name sync
     */
    private void handleRequestUnitName(ServerPlayer player) {
        // values: 0:entity id, 1:(unused world id)
        if (values.length < 1 || !consumeRequestBudget(player))
            return;

        Entity entity = player.serverLevel().getEntity(values[0]);
        if (entity instanceof BasicEntityShip ship && isRequestTargetVisible(player, ship)) {
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncUnitName(ship), player);
        }
    }

    /**
     * Request buff map sync
     */
    private void handleRequestBuffmap(ServerPlayer player) {
        // values: 0:entity id, 1:(unused world id)
        if (values.length < 1 || !consumeRequestBudget(player))
            return;

        Entity entity = player.serverLevel().getEntity(values[0]);
        if (!(entity instanceof BasicEntityShip ship) || !isRequestTargetVisible(player, ship))
            return;

        // A buff map describes the ship's internals; only its owner or an ally sees it.
        if (TeamHelper.checkSameOwner(player, ship) || TeamHelper.checkIsAlly(player, ship)) {
            ModNetworking.sendToPlayer(S2CEntitySyncPacket.syncBuffMap(ship), player);
        }
    }

    /**
     * Whether the sender may read a request target: same dimension and inside the
     * reply distance. The request handlers answer only the requester.
     */
    private static boolean isRequestTargetVisible(ServerPlayer sender, Entity target) {
        return target != null && target.level() == sender.level()
                && target.distanceToSqr(sender) <= REQUEST_RANGE_SQR;
    }

    /**
     * Take one request from the player's window. A burst beyond the budget is
     * dropped silently instead of reaching the handlers.
     */
    private static boolean consumeRequestBudget(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        RequestWindow window = REQUEST_WINDOWS.computeIfAbsent(player.getUUID(), key -> new RequestWindow());
        if (window.used == 0 || now < window.startTick || now - window.startTick >= REQUEST_WINDOW_TICKS) {
            window.startTick = now;
            window.used = 0;
        }
        if (window.used >= REQUEST_BUDGET) {
            return false;
        }
        window.used++;
        return true;
    }

    private static final class RequestWindow {
        private long startTick;
        private int used;
    }

    /** Keeps the request budget from outliving the player or the server. */
    @Mod.EventBusSubscriber(modid = Reference.MOD_ID)
    private static final class RequestBudgetEvents {
        private RequestBudgetEvents() {
        }

        @SubscribeEvent
        public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() != null) {
                REQUEST_WINDOWS.remove(event.getEntity().getUUID());
            }
        }

        @SubscribeEvent
        public static void onServerStopped(ServerStoppedEvent event) {
            REQUEST_WINDOWS.clear();
        }
    }

    /**
     * Waypoint pairing
     */
    private void handleRequestWpSet(ServerPlayer player) {
        // values: 0:legacy player UID (ignored), 1-3:from xyz, 4-6:to xyz
        if (values.length < 7)
            return;
        BlockPos posFrom = new BlockPos(values[1], values[2], values[3]);
        BlockPos posTo = new BlockPos(values[4], values[5], values[6]);
        int playerUid = player.getCapability(com.lulan.shincolle.capability.CapaTeitokuProvider.CAPABILITY)
                .map(com.lulan.shincolle.capability.CapaTeitoku::getPlayerUID)
                .orElse(-1);
        TileEntityHelper.pairingWaypoints(player, playerUid, player.serverLevel(), posFrom, posTo);
    }

    /**
     * Chest and waypoint pairing
     */
    private void handleRequestChestSet(ServerPlayer player) {
        // values: 0:legacy player UID (ignored), 1-3:waypoint xyz, 4-6:chest xyz
        if (values.length < 7)
            return;
        BlockPos posWp = new BlockPos(values[1], values[2], values[3]);
        BlockPos posChest = new BlockPos(values[4], values[5], values[6]);
        int playerUid = player.getCapability(com.lulan.shincolle.capability.CapaTeitokuProvider.CAPABILITY)
                .map(com.lulan.shincolle.capability.CapaTeitoku::getPlayerUID)
                .orElse(-1);
        TileEntityHelper.pairingWaypointAndChest(player, playerUid, player.serverLevel(), posWp, posChest);
    }

    /**
     * The stacks a ship is carrying, for the peek overlay. Only the owner gets
     * an answer: a ship's cargo is not public information on a shared world.
     */
    private void handleRequestShipItemList(ServerPlayer player) {
        if (this.values.length < 1)
            return;

        Entity entity = player.serverLevel().getEntity(this.values[0]);
        if (!(entity instanceof BasicEntityShip ship))
            return;

        if (!ship.isOwnedBy(player) && !player.hasPermissions(2))
            return;

        if (player.distanceToSqr(ship) > 32D * 32D)
            return;

        CapaShipInventory inv = ship.getCapaShipInventory();
        java.util.List<ItemStack> equipStacks = new java.util.ArrayList<>();
        for (int i = 0; i < ContainerShipInventory.EQUIP_SLOTS && i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                equipStacks.add(stack.copy());
            }
        }
        java.util.List<ItemStack> cargoStacks = new java.util.ArrayList<>();
        for (int i = ContainerShipInventory.EQUIP_SLOTS; i < inv.getSlots(); i++) {
            ItemStack stack = inv.getStackInSlot(i);
            if (!stack.isEmpty()) {
                cargoStacks.add(stack.copy());
            }
        }

        // Third-party equipment (Curios slot) isn't part of CapaShipInventory,
        // so it needs its own section - drawn separately from the peek would
        // otherwise silently omit it.
        java.util.List<ItemStack> curiosStacks = new java.util.ArrayList<>();
        if (ModList.get().isLoaded("curios")) {
            for (ItemStack stack : ShipCuriosIntegration.getEquippedStacks(ship)) {
                curiosStacks.add(stack.copy());
            }
        }

        ModNetworking.sendToPlayer(
                new S2CShipItemListPacket(ship.getId(), equipStacks, curiosStacks, cargoStacks), player);
    }

    // ========== Getters ==========

    public byte getType() {
        return type;
    }

    public int[] getValues() {
        return values;
    }
}
