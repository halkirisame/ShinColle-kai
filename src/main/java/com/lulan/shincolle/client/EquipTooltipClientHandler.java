package com.lulan.shincolle.client;

import com.lulan.shincolle.item.BasicEquip;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.ClientRuntimeHelper;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;

/**
 * Hides and reveals the enchantment lines of equipment tooltips with Ctrl.
 * <p>
 * The old implementation wrote {@code HideFlags} into the live stack on every render, which
 * persisted in creative, broke strict NBT matching and could mutate shared client stacks. This
 * handler edits only the tooltip list for the current frame.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID, value = Dist.CLIENT)
public final class EquipTooltipClientHandler {

    /** Vanilla's HideFlags bit for the enchantment block ({@code ItemStack.TooltipPart.ENCHANTMENTS}). */
    private static final int HIDE_ENCHANTMENTS = 1;

    private EquipTooltipClientHandler() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof BasicEquip) || !stack.isEnchanted()) {
            return;
        }

        List<Component> enchantLines = new ArrayList<>();
        ItemStack.appendEnchantmentNames(enchantLines, stack.getEnchantmentTags());
        if (enchantLines.isEmpty()) {
            return;
        }

        List<Component> tooltip = event.getToolTip();
        if (ClientRuntimeHelper.isControlDown()) {
            // Stacks saved by an older build carry HideFlags:1, so vanilla omitted these lines.
            // Add them back for the reveal; the stack itself is never modified.
            if (hidesEnchantments(stack)) {
                tooltip.addAll(enchantLines);
            }
            return;
        }
        tooltip.removeAll(enchantLines);
    }

    private static boolean hidesEnchantments(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.contains("HideFlags", 99)
                && (tag.getInt("HideFlags") & HIDE_ENCHANTMENTS) != 0;
    }
}
