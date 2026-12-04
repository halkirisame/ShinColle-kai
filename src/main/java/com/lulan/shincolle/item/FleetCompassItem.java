package com.lulan.shincolle.item;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ShipSummonHandler;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.server.CacheDataShip;
import com.lulan.shincolle.server.ServerDataManager;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Map;

public final class FleetCompassItem extends Item {
    private static final int PAGE_SIZE = 8;

    public FleetCompassItem() { super(new Properties().stacksTo(1)); }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer owner) showRoster(owner, 1);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.shincolle_kai.fleet_compass.tooltip").withStyle(ChatFormatting.GRAY));
    }

    private static boolean hasCompass(ServerPlayer owner) {
        if (owner.getInventory().hasAnyMatching(stack -> stack.is(ModItems.FLEET_COMPASS.get()))) return true;
        owner.sendSystemMessage(Component.translatable("chat.shincolle_kai.roster.needs_compass"));
        return false;
    }

    public static int recall(ServerPlayer owner, int uid) {
        if (!hasCompass(owner)) return 0;
        ShipSummonHandler.request(owner, List.of(uid), ShipSummonHandler.Source.COMPASS);
        return 1;
    }

    public static int showRoster(ServerPlayer owner, int requestedPage) {
        if (!hasCompass(owner)) return 0;
        var records = ServerDataManager.getAllShipWorldData();
        if (records == null) {
            // Ship data is not loaded yet (before the world finishes loading): show the same
            // answer as an empty roster instead of crashing the command path.
            owner.sendSystemMessage(Component.translatable("chat.shincolle_kai.roster.empty"));
            return 1;
        }
        List<Map.Entry<Integer, CacheDataShip>> ships = records.entrySet().stream()
                .filter(entry -> !entry.getValue().gone && ShipSummonHandler.ownedBy(owner, entry.getValue(),
                        ShipSummonHandler.findShip(owner.getServer(), entry.getKey(), entry.getValue())))
                .sorted(Map.Entry.comparingByKey()).toList();
        if (ships.isEmpty()) {
            owner.sendSystemMessage(Component.translatable("chat.shincolle_kai.roster.empty"));
            return 1;
        }
        int pages = (ships.size() + PAGE_SIZE - 1) / PAGE_SIZE;
        int page = Math.max(1, Math.min(requestedPage, pages));
        for (int index = (page - 1) * PAGE_SIZE; index < Math.min(page * PAGE_SIZE, ships.size()); index++) {
            var entry = ships.get(index);
            CacheDataShip record = entry.getValue();
            BasicEntityShip ship = ShipSummonHandler.findShip(owner.getServer(), entry.getKey(), record);
            boolean sunk = record.sunk;
            boolean active = ship != null && ship.isAlive();
            Component name = active ? ship.getDisplayName() : record.savedName();
            String dimension = (sunk ? record.sunkDimension : active ? ship.level().dimension() : record.dimension)
                    .location().toString();
            int x = sunk ? record.sunkX : active ? ship.blockPosition().getX() : record.posX;
            int y = sunk ? record.sunkY : active ? ship.blockPosition().getY() : record.posY;
            int z = sunk ? record.sunkZ : active ? ship.blockPosition().getZ() : record.posZ;
            MutableComponent row = Component.translatable("chat.shincolle_kai.roster.entry", name,
                    Component.translatable("chat.shincolle_kai.roster." + (sunk ? "sunk" : active ? "active" : "unloaded")),
                    dimension, x, y, z);
            if (!sunk) row.append(" ").append(link("recall", "/ship recall " + entry.getKey()));
            owner.sendSystemMessage(row);
        }
        MutableComponent footer = Component.translatable("chat.shincolle_kai.roster.page", page, pages);
        if (page > 1) footer.append(" ").append(link("previous", "/ship roster " + (page - 1)));
        if (page < pages) footer.append(" ").append(link("next", "/ship roster " + (page + 1)));
        owner.sendSystemMessage(footer);
        return 1;
    }

    private static Component link(String label, String command) {
        return Component.translatable("chat.shincolle_kai.roster." + label).withStyle(style ->
                style.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }
}
