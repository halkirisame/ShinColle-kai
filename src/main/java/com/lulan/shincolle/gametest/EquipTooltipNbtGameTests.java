package com.lulan.shincolle.gametest;

import com.lulan.shincolle.api.attribute.ShipAttributeLayout;
import com.lulan.shincolle.api.attribute.ShipAttributeValues;
import com.lulan.shincolle.equipdata.ClientEquipData;
import com.lulan.shincolle.equipdata.EquipDataSnapshot;
import com.lulan.shincolle.equipdata.EquipDefinition;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.BasicEquip;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Building an equipment tooltip must not mutate the stack. The old code wrote HideFlags into the
 * live stack on every render, which persisted in creative and broke strict NBT matching.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class EquipTooltipNbtGameTests {

    private EquipTooltipNbtGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void appendHoverTextLeavesStackTagUntouched(GameTestHelper helper) {
        EquipDataSnapshot original = ClientEquipData.current();
        Item item = ModItems.EQUIP_CANNON.get();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        helper.assertTrue(itemId != null, "The cannon item must be registered");

        EquipDefinition definition = new EquipDefinition(ResourceLocation.fromNamespaceAndPath(
                "tooltip_test", "no_mutation"), itemId, 0, 0, null,
                ShipAttributeValues.builder(ShipAttributeLayout.current()).build(),
                List.of("cannon"), 1, "grudge", 1, 2, 0);
        EquipDataSnapshot snapshot = new EquipDataSnapshot(Map.of(definition.id(), definition),
                Map.of(itemId, Map.of(0, definition)), Map.of());

        ItemStack stack = new ItemStack(item);
        stack.enchant(Enchantments.SHARPNESS, 1);
        CompoundTag before = stack.save(new CompoundTag());
        List<Component> tooltip = new ArrayList<>();
        try {
            ClientEquipData.install(snapshot);
            ((BasicEquip) item).appendHoverText(stack, helper.getLevel(), tooltip, TooltipFlag.Default.NORMAL);
        } finally {
            ClientEquipData.install(original);
        }

        helper.assertTrue(!tooltip.isEmpty(), "The fixture definition must produce a tooltip");
        helper.assertTrue(!stack.hasTag() || !stack.getTag().contains("HideFlags"),
                "Building a tooltip must not write HideFlags into the stack");
        helper.assertTrue(before.equals(stack.save(new CompoundTag())),
                "Building a tooltip must not change the stack NBT at all");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void legacyHideFlagsStackAlsoStaysUntouched(GameTestHelper helper) {
        EquipDataSnapshot original = ClientEquipData.current();
        Item item = ModItems.EQUIP_CANNON.get();
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(item);
        helper.assertTrue(itemId != null, "The cannon item must be registered");

        EquipDefinition definition = new EquipDefinition(ResourceLocation.fromNamespaceAndPath(
                "tooltip_test", "legacy_hide"), itemId, 0, 0, null,
                ShipAttributeValues.builder(ShipAttributeLayout.current()).build(),
                List.of("cannon"), 1, "grudge", 1, 2, 0);
        EquipDataSnapshot snapshot = new EquipDataSnapshot(Map.of(definition.id(), definition),
                Map.of(itemId, Map.of(0, definition)), Map.of());

        ItemStack stack = new ItemStack(item);
        stack.enchant(Enchantments.SHARPNESS, 1);
        stack.getOrCreateTag().putInt("HideFlags", 1);
        CompoundTag before = stack.save(new CompoundTag());
        try {
            ClientEquipData.install(snapshot);
            ((BasicEquip) item).appendHoverText(stack, helper.getLevel(), new ArrayList<>(),
                    TooltipFlag.Default.NORMAL);
        } finally {
            ClientEquipData.install(original);
        }

        helper.assertTrue(before.equals(stack.save(new CompoundTag())),
                "A legacy HideFlags value must survive tooltip construction unchanged");
        helper.succeed();
    }
}
