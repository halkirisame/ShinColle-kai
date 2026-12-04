package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.destroyer.EntityDestroyerI;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import java.util.function.Consumer;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GrudgeConsumptionScaleGameTests {
    private GrudgeConsumptionScaleGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void halfScaleCarriesOddIdleCost(GameTestHelper helper) {
        fixture(helper, 0.5D, ship -> {
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 998, "First idle cost must truncate 2.5 to 2");
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 995, "Second idle cost must include the carried half");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sittingSkipsIdleAndMovementAtUnitScale(GameTestHelper helper) {
        fixture(helper, 1D, ship -> {
            ship.setOrderedToSit(true);
            helper.assertTrue(ship.isOrderedToSit(), "Sitting fixture ignored");
            ship.consume();
            ship.setPos(ship.getX() + 10D, ship.getY(), ship.getZ());
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 1000, "Sitting must skip both periodic costs");
            ship.setOrderedToSit(false);
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 995, "Standing must charge idle, not deferred travel");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void halfScaleFollowsHungerAndDoesNotScaleRefueling(GameTestHelper helper) {
        fixture(helper, 0.5D, ship -> {
            ship.decrGrudgeNum(4);
            helper.assertTrue(ship.getGrudge() == 998, "Light attack cost must be halved");
            ship.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 0));
            helper.assertTrue(ship.hasEffect(MobEffects.HUNGER), "Hunger fixture ignored");
            ship.decrGrudgeNum(4);
            helper.assertTrue(ship.getGrudge() == 992, "Hunger must apply before scaling");
            ship.decrGrudgeNum(-4);
            helper.assertTrue(ship.getGrudge() == 996, "Negative refueling must not be halved");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void zeroScaleAndSittingStillRefuel(GameTestHelper helper) {
        fixture(helper, 0D, ship -> {
            ship.decrGrudgeNum(4);
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 1000, "Zero scale must not consume grudge");
            ship.setOrderedToSit(true);
            ship.setStateMinor(ID.M.NumGrudge, 0);
            ship.setStateFlag(ID.F.NoFuel, true);
            ship.getAttrs().setAttrsBuffed(ID.Attrs.GRUDGE, 1F);
            ship.getCapaShipInventory().setStackInSlot(6, new ItemStack(ModItems.GRUDGE.get()));
            helper.assertTrue(ship.getGrudge() == 0 && ship.getStateFlag(ID.F.NoFuel)
                    && ship.getCapaShipInventory().getStackInSlot(6).getCount() == 1, "Refuel fixture ignored");
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 300 && !ship.getStateFlag(ID.F.NoFuel)
                    && ship.getCapaShipInventory().getStackInSlot(6).isEmpty(), "Sitting must still refuel");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void unitScalePreservesIdleAndLoadClearsFraction(GameTestHelper helper) {
        fixture(helper, 1D, ship -> {
            ship.consume();
            helper.assertTrue(ship.getGrudge() == 995, "Unit scale must preserve original idle cost");
            ConfigHandler.grudgeConsumptionScale = 0.5D;
            ship.decrGrudgeNum(1);
            CompoundTag saved = ship.saveWithoutId(new CompoundTag());
            ship.readAdditionalSaveData(saved);
            ship.setStateMinor(ID.M.NumGrudge, 1000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.decrGrudgeNum(1);
            helper.assertTrue(ship.getGrudge() == 1000, "Loading must reset the unsaved fraction");
        });
    }

    private static void fixture(GameTestHelper helper, double scale, Consumer<TestShip> check) {
        double previous = ConfigHandler.grudgeConsumptionScale;
        boolean easy = ConfigHandler.easyMode;
        try {
            ConfigHandler.grudgeConsumptionScale = scale;
            ConfigHandler.easyMode = false;
            TestShip ship = new TestShip(helper.getLevel());
            ship.setStateMinor(ID.M.NumGrudge, 1000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setOrderedToSit(false);
            ship.setGrudgeConsumption(5);
            ship.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1, 2, 1)));
            helper.assertTrue(ship.getGrudge() == 1000 && !ship.getStateFlag(ID.F.NoFuel)
                    && !ship.isOrderedToSit() && ship.getGrudgeConsumption() == 5
                    && !ship.hasEffect(MobEffects.HUNGER), "Consumption fixture ignored");
            check.accept(ship);
            helper.succeed();
        } finally {
            ConfigHandler.grudgeConsumptionScale = previous;
            ConfigHandler.easyMode = easy;
        }
    }

    private static final class TestShip extends EntityDestroyerI {
        private TestShip(Level level) {
            super(ModEntities.DESTROYER_I.get(), level);
        }

        private void consume() {
            updateConsumeItem();
        }
    }
}
