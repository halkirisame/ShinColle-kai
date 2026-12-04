package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.InteractHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Boundary inputs that used to crash: a use context without a player, and a player whose admiral
 * data is not attached.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NullGuardGameTests {

    private NullGuardGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void spawnEggWithoutPlayerRefusesInsteadOfCrashing(GameTestHelper helper) {
        BlockPos pos = helper.absolutePos(new BlockPos(2, 2, 2));
        helper.getLevel().setBlock(pos, Blocks.STONE.defaultBlockState(), 3);
        ItemStack egg = new ItemStack(ModItems.SHIP_SPAWN_EGG.get());
        UseOnContext context = new UseOnContext(helper.getLevel(), null, InteractionHand.MAIN_HAND, egg,
                new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false));

        helper.assertTrue(egg.useOn(context) == InteractionResult.FAIL,
                "A spawn egg used without a player must refuse the spawn");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void missingAdmiralDataRejectsWithoutConsuming(GameTestHelper helper) {
        FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(
                UUID.fromString("00000000-0000-0000-0000-000000005196"), "null_guard_test"));
        player.invalidateCaps();
        helper.assertTrue(!player.getCapability(CapaTeitokuProvider.CAPABILITY).isPresent(),
                "The fixture player must have no admiral data attached");

        ItemStack paper = new ItemStack(ModItems.OWNER_PAPER.get());
        player.setItemInHand(InteractionHand.MAIN_HAND, paper);
        InteractionResultHolder<ItemStack> paperResult =
                paper.getItem().use(helper.getLevel(), player, InteractionHand.MAIN_HAND);
        helper.assertTrue(paperResult.getResult() == InteractionResult.PASS && !paper.hasTag(),
                "The owner paper must not write anything without admiral data");

        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = entities.add(ModEntities.BB_KONGOU.get().create(helper.getLevel()));
            ship.setStateMinor(ID.M.NumGrudge, 100);
            ship.setStateFlag(ID.F.NoFuel, false);
            ItemStack ring = new ItemStack(ModItems.MARRIAGE_RING.get(), 2);

            helper.assertTrue(!InteractHelper.interactWeddingRing(ship, player, ring),
                    "A wedding ring must be refused without admiral data");
            helper.assertTrue(ring.getCount() == 2, "The refused ring must not be consumed");
            helper.assertTrue(!ship.getStateFlag(ID.F.IsMarried), "The refused ring must not marry the ship");
        }
        helper.succeed();
    }
}
