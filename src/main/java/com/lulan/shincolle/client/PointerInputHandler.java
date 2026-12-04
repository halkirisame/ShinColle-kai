package com.lulan.shincolle.client;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.PointerItem;
import com.lulan.shincolle.item.SoulTalismanItem;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.ParticleHelper;
import com.lulan.shincolle.utility.PointerInputModifiers;
import com.lulan.shincolle.utility.PointerInputModifiers.Action;
import com.lulan.shincolle.utility.TeamHelper;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Client-only pointer input bridge.
 * <p>
 * Restores legacy key behavior:
 * - Sprint + hotbar 1-9: switch selected team (without changing selected hotbar slot)
 * - Player list key (TAB by default) on main-hand pointer: toggle caress mode (0-2 <-> 3-5)
 * <p>
 * Adds the mode switch itself:
 * - Mode modifier + mouse wheel: step through single / group / formation in both directions
 * - Mode modifier held (default: sneak): draw the three modes with the current one marked
 * <p>
 * Also draws where your ships have been told to go. The destination already lives on the
 * ship ({@code ID.M.GuardX/Y/Z}) and is already synced ({@code S2CEntitySyncPacket.syncGuard}),
 * so this reads what the client has rather than introducing state of its own.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class PointerInputHandler {

    /** Panel inset from the top-left corner, in GUI pixels. */
    private static final int PanelX = 6;
    private static final int PanelY = 6;
    /** Line height for the three-row carousel. */
    private static final int LineHeight = 11;
    /** Left padding for mode names, leaving room for the marker on the current row. */
    private static final int TextIndent = 12;

    private static final int ColorCurrent = 0xFFFFFF55;
    private static final int ColorOther = 0xFF9A9A9A;
    private static final int ColorMarker = 0xFFFFFF55;
    private static final int ColorBackdrop = 0x90000000;
    private static final PointerGuardOrders PENDING_GUARD_ORDERS = new PointerGuardOrders();

    private PointerInputHandler() {
    }

    /** Drops the marker cadence and queued guard orders held across a connection or level. */
    public static void reset() {
        markerTick = 0;
        PENDING_GUARD_ORDERS.flush(false, false, () -> false);
    }

    @SubscribeEvent
    public static void onAttackMousePress(InputEvent.MouseButton.Pre event) {
        if (event.getAction() == GLFW.GLFW_PRESS
                && Minecraft.getInstance().options.keyAttack.matchesMouse(event.getButton())) {
            handleAttackPress();
        }
    }

    @SubscribeEvent
    public static void onAttackKeyPress(InputEvent.Key event) {
        if (event.getAction() == GLFW.GLFW_PRESS
                && Minecraft.getInstance().options.keyAttack.matches(event.getKey(), event.getScanCode())) {
            handleAttackPress();
        }
    }

    private static void handleAttackPress() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null || mc.getOverlay() != null) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof PointerItem pointer) {
            pointer.handleAttackPressClient(stack, player, PENDING_GUARD_ORDERS::add);
        }
    }

    /** Keep a guard command from also mining the clicked block. */
    @SubscribeEvent
    public static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (!event.getLevel().isClientSide() || !(event.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        if (player.getMainHandItem().getItem() == ModItems.POINTER.get()
                && PointerInputModifiers.isDown(Action.GUARD_POSITION, player)) {
            event.setCanceled(true);
        }
    }

    /**
     * Configured mode modifier + wheel steps the pointer mode instead of the hotbar.
     * <p>
     * Scrolling up moves to the previous mode, matching the vanilla hotbar where scrolling
     * up lowers the selected index. The event is cancelled so the hotbar does not move at
     * the same time.
     */
    @SubscribeEvent
    public static void onMouseScrolling(InputEvent.MouseScrollingEvent event) {
        double delta = event.getScrollDelta();
        if (delta == 0D) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        ItemStack pointer = getActivePointer(mc);
        boolean talisman = false;
        if (pointer.isEmpty()) {
            pointer = getActiveTalisman(mc, true);
            if (pointer.isEmpty()) return;
            talisman = true;
        }

        LocalPlayer player = mc.player;
        if (player == null) {
            return;
        }
        if (mc.options.keySprint.isDown() || player.isSprinting()) {
            return;
        }

        int direction = delta > 0D ? -1 : 1;
        int mode;
        if (talisman) {
            mode = SoulTalismanItem.cycleMode(SoulTalismanItem.getMode(pointer), direction);
            SoulTalismanItem.setMode(pointer, mode);
        } else {
            mode = PointerItem.cycleMode(PointerItem.getMode(pointer), direction);
            PointerItem.setMode(pointer, mode);
        }

        ModNetworking.sendToServer(new C2SGUIInputPacket(
                C2SGUIInputPacket.SyncPlayerItem,
                new int[]{player.getId(), 0, mode}));

        event.setCanceled(true);
    }

    /** Draw the mode carousel while the mode modifier is active with a pointer in hand. */
    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options.hideGui) {
            return;
        }

        ItemStack talisman = getActiveTalisman(mc, false);
        if (!talisman.isEmpty() && getPointerInUse(mc.player).isEmpty()) {
            renderTalismanPanel(event.getGuiGraphics(), mc, talisman);
            return;
        }
        ItemStack pointer = getActivePointer(mc);
        if (pointer.isEmpty()) {
            return;
        }

        renderModePanel(event.getGuiGraphics(), mc, PointerItem.getMode(pointer));
    }

    private static ItemStack getActiveTalisman(Minecraft mc, boolean requireModifier) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) return ItemStack.EMPTY;
        if (requireModifier && (!PointerInputModifiers.isDown(Action.CYCLE_MODE, player)
                || mc.options.keySprint.isDown() || player.isSprinting())) return ItemStack.EMPTY;
        if (player.getMainHandItem().getItem() instanceof SoulTalismanItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof SoulTalismanItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    private static void renderTalismanPanel(GuiGraphics graphics, Minecraft mc, ItemStack stack) {
        int mode = SoulTalismanItem.getMode(stack);
        Component[] rows = new Component[mode == SoulTalismanItem.MODE_RELEASE_NEXT ? 5 : 4];
        int widest = 0;
        for (int i = 0; i < 4; i++) rows[i] = SoulTalismanItem.modeName(i);
        if (rows.length > 4) {
            rows[4] = Component.translatable("tooltip.shincolle_kai.soul_talisman.next",
                    SoulTalismanItem.nextShipName(stack, mc.player));
        }
        for (Component row : rows) widest = Math.max(widest, mc.font.width(row));
        graphics.fill(PanelX - 3, PanelY - 3,
                PanelX + TextIndent + widest + 3, PanelY + LineHeight * rows.length, ColorBackdrop);
        for (int i = 0; i < rows.length; i++) {
            int y = PanelY + i * LineHeight;
            if (i == mode) graphics.drawString(mc.font, ">", PanelX + 2, y, ColorMarker, false);
            graphics.drawString(mc.font, rows[i], PanelX + TextIndent, y, i == mode ? ColorCurrent : ColorOther, false);
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.getItem() instanceof SoulTalismanItem && SoulTalismanItem.getMode(stack) == SoulTalismanItem.MODE_RELEASE_NEXT) {
            event.getToolTip().add(Component.translatable("tooltip.shincolle_kai.soul_talisman.next",
                    SoulTalismanItem.nextShipName(stack, event.getEntity())));
        }
    }

    /**
     * The three rows always read [previous, current, next] with the marker fixed on the
     * middle row, so the list rotates under a stationary cursor rather than the cursor
     * travelling down a fixed list. That keeps the next mode in either direction visible.
     */
    private static void renderModePanel(GuiGraphics graphics, Minecraft mc, int mode) {
        Component[] rows = new Component[]{
            modeName(PointerItem.cycleMode(mode, -1)),
            modeName(mode),
            modeName(PointerItem.cycleMode(mode, 1)),
        };

        int widest = 0;
        for (Component row : rows) {
            widest = Math.max(widest, mc.font.width(row));
        }

        graphics.fill(PanelX - 3, PanelY - 3,
                PanelX + TextIndent + widest + 3, PanelY + LineHeight * rows.length,
                ColorBackdrop);

        for (int i = 0; i < rows.length; i++) {
            boolean current = i == 1;
            int y = PanelY + i * LineHeight;
            if (current) {
                graphics.drawString(mc.font, ">", PanelX + 2, y, ColorMarker, false);
            }
            graphics.drawString(mc.font, rows[i], PanelX + TextIndent, y,
                    current ? ColorCurrent : ColorOther, false);
        }
    }

    private static Component modeName(int mode) {
        return Component.translatable("gui." + Reference.MOD_ID + ".pointer"
                + PointerItem.baseMode(mode));
    }

    /**
     * The pointer this input applies to, or empty when the mode controls should stay out of
     * the way. Shared by the wheel handler and the overlay so that what is shown and what
     * responds cannot drift apart.
     */
    private static ItemStack getActivePointer(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) {
            return ItemStack.EMPTY;
        }
        if (!PointerInputModifiers.isDown(Action.CYCLE_MODE, player)
                || mc.options.keySprint.isDown() || player.isSprinting()) {
            return ItemStack.EMPTY;
        }
        return getPointerInUse(player);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        if (event.phase == TickEvent.Phase.END) {
            PENDING_GUARD_ORDERS.flush(mc.isPaused(), mc.level != null && mc.player != null,
                    () -> mc.player.getMainHandItem().getItem() instanceof PointerItem);
        }
        LocalPlayer player = mc.player;
        if (player == null || mc.level == null || mc.screen != null) {
            return;
        }

        ItemStack pointerInUse = getPointerInUse(player);
        if (pointerInUse.isEmpty()) {
            return;
        }

        boolean sprintDown = mc.options.keySprint.isDown();
        if (event.phase == TickEvent.Phase.START) {
            if (sprintDown) handleSprintTeamSwitch(player, mc);
            return;
        }
        renderDestinationMarkers(mc, player, pointerInUse);
        if (sprintDown) {
            return;
        }

        ItemStack mainHand = player.getMainHandItem();
        if (!mainHand.isEmpty() && mainHand.getItem() == ModItems.POINTER.get()) {
            while (mc.options.keyPlayerList.consumeClick()) {
                int mode = PointerItem.toggleCaressMode(PointerItem.getMode(mainHand));
                PointerItem.setMode(mainHand, mode);

                ModNetworking.sendToServer(new C2SGUIInputPacket(
                        C2SGUIInputPacket.SyncPlayerItem,
                        new int[]{player.getId(), 0, mode}));
            }
        }
    }


    /**
     * Upstream's marker code sits inside nested 8/16/32 tick gates, so the
     * effective refresh interval is 32 ticks rather than eight.
     */
    private static final int MarkerIntervalTicks = 32;
    /** How far from the player to look for owned ships, in blocks. */
    private static final double MarkerSearchRange = 64D;
    /** Own counter: goal/entity tick counts are parity-gated and would skip (2-3). */
    private static int markerTick;

    /**
     * Draw where each of your ships has been ordered to go.
     * <p>
     * Only while a pointer is held and not in caress mode, so it stays out of the way the
     * rest of the time. Caress is checked on the raw mode rather than {@link
     * PointerItem#baseMode}, which would strip the band and let the markers show there too.
     */
    private static void renderDestinationMarkers(Minecraft mc, LocalPlayer player, ItemStack pointer) {
        if (mc.level == null || mc.options.hideGui) {
            return;
        }
        if (PointerItem.getMode(pointer) > PointerItem.MODE_FORMATION) {
            return;
        }

        markerTick++;
        if (markerTick % MarkerIntervalTicks != 0) {
            return;
        }

        AABB search = player.getBoundingBox().inflate(MarkerSearchRange);
        Set<BlockPos> markedDestinations = new HashSet<>();
        for (BasicEntityShip ship : mc.level.getEntitiesOfClass(BasicEntityShip.class, search)) {
            if (!ship.isAlive() || !TeamHelper.checkSameOwner(player, ship)) {
                continue;
            }

            if (!ship.hasGuardDestination() || !ship.isGuardedInCurrentDimension()) {
                continue;
            }

            int destY = ship.getStateMinor(ID.M.GuardY);
            double destX = ship.getStateMinor(ID.M.GuardX) + 0.5D;
            double destZ = ship.getStateMinor(ID.M.GuardZ) + 0.5D;

            BlockPos destination = new BlockPos((int) Math.floor(destX), destY, (int) Math.floor(destZ));
            if (markedDestinations.add(destination)) {
                Vec3 markerOrigin = waypointMarkerOrigin(destination);
                ParticleHelper.spawnWaypointMarkerAt(mc.level, markerOrigin.x, markerOrigin.y, markerOrigin.z);
            }
            ParticleHelper.spawnGuardLineTo(ship, destX, destY + 0.2D, destZ);
        }
    }

    /**
     * Returns the block-surface origin expected by {@code ParticleTeam} markers.
     * The particle renderer supplies its own small vertical clearance.
     */
    static Vec3 waypointMarkerOrigin(BlockPos destination) {
        return Vec3.atBottomCenterOf(destination);
    }

    private static void handleSprintTeamSwitch(LocalPlayer player, Minecraft mc) {
        for (int i = 0; i < mc.options.keyHotbarSlots.length; i++) {
            while (mc.options.keyHotbarSlots[i].consumeClick()) {
                if (i < CapaTeitoku.TEAM_NUM) {
                    ModNetworking.sendToServer(new C2SGUIInputPacket(
                            C2SGUIInputPacket.SetSelect,
                            new int[]{player.getId(), 0, i}));
                }
            }
        }

    }

    private static ItemStack getPointerInUse(LocalPlayer player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && main.getItem() == ModItems.POINTER.get()) {
            return main;
        }

        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && off.getItem() == ModItems.POINTER.get()) {
            return off;
        }

        return ItemStack.EMPTY;
    }
}
