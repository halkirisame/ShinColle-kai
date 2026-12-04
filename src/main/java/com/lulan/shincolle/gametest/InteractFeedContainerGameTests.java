package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.battleship.EntityBBKongou;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.InteractHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Feeding a container food from the off hand must not overwrite the main hand item.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class InteractFeedContainerGameTests {

    private InteractFeedContainerGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void offhandContainerReturnsToOffhandAndKeepsMainhand(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            FeedShip ship = entities.add(new FeedShip(ModEntities.BB_KONGOU.get(), helper.getLevel()));
            ship.setFoodSaturationMax(100);
            ship.setFoodSaturation(0);
            ship.setStateMinor(ID.M.NumGrudge, 100);
            ship.setStateFlag(ID.F.NoFuel, false);
            helper.assertTrue(ship.getGrudge() == 100 && !ship.getStateFlag(ID.F.NoFuel),
                    "The fixture ship must hold grudge and fuel");

            FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(
                    UUID.fromString("00000000-0000-0000-0000-000000000519"), "feed_offhand_test"));
            ItemStack mainhand = new ItemStack(Items.DIAMOND_SWORD);
            player.setItemInHand(InteractionHand.MAIN_HAND, mainhand);
            ItemStack honey = new ItemStack(Items.HONEY_BOTTLE);
            player.setItemInHand(InteractionHand.OFF_HAND, honey);
            helper.assertTrue(player.getOffhandItem() == honey, "The fixture must hold the honey bottle in the off hand");

            helper.assertTrue(InteractHelper.interactFeed(ship, player, honey),
                    "The off-hand container food must be accepted as food");
            helper.assertTrue(player.getMainHandItem() == mainhand && mainhand.getCount() == 1,
                    "Feeding from the off hand must not overwrite the main hand item");
            helper.assertTrue(player.getOffhandItem().is(Items.GLASS_BOTTLE),
                    "The empty container must return to the off hand, got " + player.getOffhandItem());
        }
        helper.succeed();
    }

    private static final class FeedShip extends EntityBBKongou {
        private FeedShip(EntityType<? extends EntityBBKongou> type, Level level) {
            super(type, level);
        }

        @Override
        public void sendSyncPacketMinor() {
        }
    }
}
