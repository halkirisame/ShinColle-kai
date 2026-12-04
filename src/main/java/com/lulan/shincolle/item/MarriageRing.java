package com.lulan.shincolle.item;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.utility.ClientRuntimeHelper;
import com.lulan.shincolle.utility.InteractHelper;
import com.lulan.shincolle.utility.TeamHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Marriage Ring - used to marry ship entities, granting stat bonuses.
 * Right-click to toggle active/inactive state.
 * When active: provides water breathing and fly-in-water abilities
 * based on marriage count.
 */
public class MarriageRing extends BasicItem {

    public MarriageRing() {
        super(new Properties().stacksTo(64));
    }

    /**
     * Right-click to toggle ring active/inactive state.
     */
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (!level.isClientSide()) {
            // toggle ring state in NBT
            CompoundTag tag = stack.getOrCreateTag();
            boolean isActive = tag.getBoolean("isActive");
            boolean newState = !isActive;
            tag.putBoolean("isActive", newState);

            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa == null) {
                return InteractionResultHolder.fail(stack);
            }
            boolean anyActive = hasActiveRing(player);
            capa.setHasRing(true);
            capa.setRingActive(anyActive);

            // disable fly when deactivating
            if (!anyActive && !player.getAbilities().instabuild && capa.isRingFlying()) {
                player.getAbilities().flying = false;
                capa.setRingFlying(false);
                player.onUpdateAbilities();
            }

            if (player instanceof ServerPlayer serverPlayer) {
                ModNetworking.sendToPlayer(S2CGUISyncPacket.syncPlayerMisc(capa), serverPlayer);
            }
        }


        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }

    /**
     * Forge 1.20.1 routes item-on-living-entity use through this hook. Consuming
     * the client interaction prevents the ordinary ring toggle from winning over
     * the ship's wedding interaction packet.
     */
    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                   InteractionHand hand) {
        if (!(target instanceof BasicEntityShip ship)
                || !player.isShiftKeyDown()
                || ship.getStateFlag(ID.F.IsMarried)
                || !TeamHelper.checkSameOwner(player, ship)) {
            return InteractionResult.PASS;
        }

        if (!player.level().isClientSide()) {
            InteractHelper.interactWeddingRing(ship, player, stack);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    public static boolean hasAnyRing(Player player) {
        return findRingState(player, false);
    }

    public static boolean hasActiveRing(Player player) {
        return findRingState(player, true);
    }

    private static boolean findRingState(Player player, boolean requireActive) {
        for (ItemStack candidate : player.getInventory().items) {
            if (isMatchingRing(candidate, requireActive)) {
                return true;
            }
        }
        for (ItemStack candidate : player.getInventory().offhand) {
            if (isMatchingRing(candidate, requireActive)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isMatchingRing(ItemStack stack, boolean requireActive) {
        if (stack.isEmpty() || !(stack.getItem() instanceof MarriageRing)) {
            return false;
        }
        return !requireActive || stack.hasTag() && stack.getTag().getBoolean("isActive");
    }

    /**
     * Show enchanted glow when the ring is active.
     */
    @Override
    public boolean isFoil(ItemStack stack) {
        if (stack.hasTag()) {
            assert stack.getTag() != null;
            return stack.getTag().getBoolean("isActive");
        }
        return false;
    }

    /**
     * Ring effects applied every tick while in inventory:
     * - Water breathing (passive, based on marriage count)
     * - Fly mode in water (active, based on marriage count)
     * - Shy emotion on nearby owned ships (server side)
     */
    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean isSelected) {
        if (!(entity instanceof Player owner))
            return;

        CapaTeitoku capa = owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) {
            return;
        }


        // water breathing (passive) - both sides
        int breath = ConfigHandler.ringAbility(level.isClientSide(), 0);
        if (breath >= 0 && capa.getMarriageNum() >= breath
                && (owner.tickCount & 127) == 0) {
            if (owner.getAirSupply() < 300) {
                owner.setAirSupply(300);
            }
        }

        // fly mode in water (active) - both sides
        int flight = ConfigHandler.ringAbility(level.isClientSide(), 1);
        if (flight >= 0 && capa.getMarriageNum() >= flight) {
            if (owner.isInWater() || owner.isInLava()) {
                // not flying and ring is active
                if (!owner.getAbilities().flying && capa.hasRing() && capa.isRingActive()) {
                    owner.getAbilities().flying = true;
                    capa.setRingFlying(true);
                    owner.onUpdateAbilities();
                }
            } else {
                // cancel flying when leave water
                if (capa.isRingFlying() && !owner.getAbilities().instabuild && owner.getAbilities().flying) {
                    owner.getAbilities().flying = false;
                    capa.setRingFlying(false);
                    owner.onUpdateAbilities();
                }
            }
        }

        // server side: shy emotion on nearby ships
        if (!level.isClientSide()) {
            if (isSelected && (entity.tickCount & 63) == 0) {
                AABB aabb = entity.getBoundingBox().inflate(6D, 5D, 6D);
                List<BasicEntityShip> slist = level.getEntitiesOfClass(BasicEntityShip.class, aabb);

                for (BasicEntityShip s : slist) {
                    if (s != null && s.isAlive() && !s.getStateFlag(ID.F.NoFuel)
                            && TeamHelper.checkSameOwner(entity, s)) {
                        s.setStateEmotion(ID.S.Emotion, ID.Emotion.SHY, true);

                        if (s.getRandom().nextInt(5) == 0) {
                            switch (s.getRandom().nextInt(3)) {
                                case 1:
                                    s.applyParticleEmotion(1); // love
                                    break;
                                case 2:
                                    s.applyParticleEmotion(31); // shy
                                    break;
                                default:
                                    s.applyParticleEmotion(15); // kiss
                                    break;
                            }
                        }
                    }
                }
            }
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        Player player = ClientRuntimeHelper.getClientPlayer();
        if (player != null) {
            CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
            if (capa != null) {
                tooltip.add(Component.literal(
                        ChatFormatting.AQUA + Component.translatable("gui.shincolle_kai.ringText").getString() + " "
                                + capa.getMarriageNum()));
                return;
            }
        }


        tooltip.add(Component.literal(
                ChatFormatting.AQUA + Component.translatable("gui.shincolle_kai.ringText").getString()));
    }
}
