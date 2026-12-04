package com.lulan.shincolle.handler;

import com.lulan.shincolle.entity.other.BasicEntityItem;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Turns dropped shipyard blocks and heavy grudge cores into {@link BasicEntityItem}.
 * <p>
 * The blocks hand their saved contents to the vanilla drop path, which spawns a plain
 * {@link ItemEntity}. Those items are the expensive kind: they must survive fire and lava the
 * way the old direct spawn did. Converting on join keeps every vanilla drop path (player
 * mining, explosions, drop keys) consistent without the blocks spawning their own copies.
 */
@Mod.EventBusSubscriber(modid = Reference.MOD_ID)
public final class ShipyardDropProtectionHandler {

    private ShipyardDropProtectionHandler() {
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || event.loadedFromDisk()) {
            return;
        }
        if (!(event.getEntity() instanceof ItemEntity itemEntity)
                || event.getEntity() instanceof BasicEntityItem) {
            return;
        }

        ItemStack stack = itemEntity.getItem();
        if (!stack.is(ModBlocks.SMALL_SHIPYARD.get().asItem())
                && !stack.is(ModBlocks.GRUDGE_HEAVY.get().asItem())) {
            return;
        }

        BasicEntityItem replacement = new BasicEntityItem(
                ModEntities.BASIC_ENTITY_ITEM.get(),
                event.getLevel(),
                itemEntity.getX(), itemEntity.getY(), itemEntity.getZ(),
                stack.copy());
        replacement.setDeltaMovement(itemEntity.getDeltaMovement());
        event.setCanceled(true);
        event.getLevel().addFreshEntity(replacement);
    }
}
