package com.lulan.shincolle.item;

import com.lulan.shincolle.reference.Reference;
import net.minecraft.world.entity.item.ItemEntity;

/** Applies the configured expiration while retaining Minecraft's merge and pickup rules. */
public final class HostileEggLifetime {
    public static final String MANAGED_LIFETIME_MARKER = Reference.MOD_ID + ":hostile_egg_lifetime";

    private HostileEggLifetime() { }

    public static void apply(ItemEntity drop, int lifetime) {
        if (lifetime < 0) {
            drop.setUnlimitedLifetime();
        } else {
            drop.lifespan = lifetime;
            drop.getPersistentData().putBoolean(MANAGED_LIFETIME_MARKER, true);
        }
    }
}
