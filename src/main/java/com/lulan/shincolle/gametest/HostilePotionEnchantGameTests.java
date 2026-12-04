package com.lulan.shincolle.gametest;

import com.lulan.shincolle.api.attribute.CoreShipAttributes;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.EnchantHelper;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostilePotionEnchantGameTests {
    private HostilePotionEnchantGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void hostileStrengthRebuildsPotionAndCombinedLayersAtSixteenTicks(GameTestHelper helper) {
        double scale = ConfigHandler.scaleShip[ID.AttrsBase.ATK];
        try {
            ConfigHandler.scaleShip[ID.AttrsBase.ATK] = 1D;
            BasicEntityShipHostile enemy = enemy(helper);
            float before = enemy.getAttrs().getAttrsBuffed(ID.Attrs.ATK_L);
            enemy.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 400, 0));
            helper.assertTrue(enemy.hasEffect(MobEffects.DAMAGE_BOOST), "Strength fixture ignored");
            enemy.tickCount = 15;
            enemy.tickCount++;
            enemy.tick();
            helper.assertTrue(enemy.tickCount == 16, "Must cross exactly one attribute boundary");
            helper.assertTrue(enemy.getAttrs().getAttrsPotion(ID.Attrs.ATK_L) == 15F,
                    "Hostile strength must populate the potion layer");
            helper.assertTrue(Math.abs(enemy.getAttrs().getAttrsBuffed(ID.Attrs.ATK_L) - before - 15F) < 0.001F,
                    "Hostile strength must also reach the combined layer");
            helper.succeed();
        } finally {
            ConfigHandler.scaleShip[ID.AttrsBase.ATK] = scale;
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void hostileSaturationHealsAtThirtyTwoTicksWithoutFriendlyMorale(GameTestHelper helper) {
        BasicEntityShipHostile enemy = enemy(helper);
        enemy.setHealth(enemy.getMaxHealth() * 0.5F);
        float before = enemy.getHealth();
        float expected = Math.max(1F, enemy.getMaxHealth() * 0.01F) + 2F;
        enemy.addEffect(new MobEffectInstance(MobEffects.SATURATION, 400, 0));
        helper.assertTrue(enemy.getEffect(MobEffects.SATURATION).getDuration() == 400
                && before + expected < enemy.getMaxHealth(), "Saturation fixture ignored");
        enemy.tickCount = 31;
        enemy.tickCount++;
        enemy.tick();
        helper.assertTrue(enemy.tickCount == 32 && (enemy.tickCount & 255) != 0,
                "Must avoid hostile natural healing boundary");
        helper.assertTrue(Math.abs(enemy.getHealth() - before - expected) < 0.001F,
                "Hostile saturation must heal once without friendly-only operations");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void protectionAndSpecialDamageEnchantmentsUseRarityCoefficients(GameTestHelper helper) {
        Enchantment[] enchantments = {Enchantments.BLAST_PROTECTION, Enchantments.FIRE_PROTECTION,
                Enchantments.PROJECTILE_PROTECTION, Enchantments.SMITE, Enchantments.BANE_OF_ARTHROPODS,
                Enchantments.ALL_DAMAGE_PROTECTION, Enchantments.SHARPNESS, Enchantments.POWER_ARROWS};
        float[] hp = {0.20F, 0.15F, 0.15F, 0F, 0F, 0.10F, 0F, 0F};
        float[] attack = {0F, 0F, 0F, 0.16F, 0.16F, 0F, 0.08F, 0.08F};
        for (int i = 0; i < enchantments.length; i++) {
            for (int level : new int[]{1, 3}) {
                ItemStack equipment = new ItemStack(Items.DIAMOND_CHESTPLATE);
                equipment.enchant(enchantments[i], level);
                var values = EnchantHelper.calcEnchantEffect(equipment);
                helper.assertTrue(Math.abs(values.get(CoreShipAttributes.HP) - hp[i] * level) < 0.00001F
                        && Math.abs(values.get(CoreShipAttributes.ATK_L) - attack[i] * level) < 0.00001F
                        && Math.abs(values.get(CoreShipAttributes.KB)
                                - (i == 0 ? 0.1F * level : 0F)) < 0.00001F,
                        "Incorrect coefficient for " + enchantments[i] + " level " + level);
            }
        }
        helper.succeed();
    }

    private static BasicEntityShipHostile enemy(GameTestHelper helper) {
        BasicEntityShipHostile enemy = ModEntities.BB_KONGOU_MOB.get().create(helper.getLevel());
        helper.assertTrue(enemy != null, "Could not create hostile Kongou");
        enemy.setInvulnerable(true);
        enemy.setNoGravity(true);
        enemy.setPos(helper.absoluteVec(new net.minecraft.world.phys.Vec3(1, 2, 1)));
        enemy.calcShipAttributes(31, false);
        enemy.setHealth(enemy.getMaxHealth());
        helper.assertTrue(enemy.isAlive() && enemy.getMaxHealth() > 10F, "Hostile health fixture ignored");
        return enemy;
    }
}
