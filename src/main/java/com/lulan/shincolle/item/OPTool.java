package com.lulan.shincolle.item;

import net.minecraft.world.item.ItemStack;

/**
 * OP Tool - operator/debug tool with enchanted glow effect.
 */
public class OPTool extends BasicItem {

    public OPTool() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return true;
    }
}
