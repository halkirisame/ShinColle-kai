package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.equip.ShipEquipSlots;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Every registered ship type must expose the ship-equip Curios storage, so a
 * new entity type cannot silently join without the additional equipment
 * column the rest of the ships have.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class CuriosRegisteredShipSlotGameTests {

    private CuriosRegisteredShipSlotGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void registeredShipTypesExposeShipEquipCuriosSlot(GameTestHelper helper) {
        if (!ModList.get().isLoaded("curios")) {
            helper.succeed();
            return;
        }
        Set<ResourceLocation> checked = new HashSet<>();
        List<ResourceLocation> missing = new ArrayList<>();
        for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
            ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
            if (id == null || !Reference.MOD_ID.equals(id.getNamespace())) {
                continue;
            }
            Entity entity = type.create(helper.getLevel());
            if (!(entity instanceof BasicEntityShip) && !(entity instanceof BasicEntityShipHostile)) {
                continue;
            }
            checked.add(id);
            var inventory = CuriosApi.getCuriosInventory((LivingEntity) entity).resolve().orElse(null);
            boolean hasStorage = inventory != null
                    && inventory.getStacksHandler(ShipEquipSlots.SLOT_ID).isPresent();
            if (!hasStorage) {
                missing.add(id);
            }
        }
        helper.assertTrue(checked.size() >= 20,
                "ship scan must cover at least 20 registered types, found " + checked.size());
        helper.assertTrue(checked.contains(ModEntities.GENERIC_SHIP.getId())
                        && checked.contains(ModEntities.GENERIC_SHIP_HOSTILE.getId()),
                "ship scan must include the data-defined ship types");
        helper.assertTrue(missing.isEmpty(),
                "registered ship types without " + ShipEquipSlots.SLOT_ID + " Curios storage: " + missing);
        helper.succeed();
    }
}
