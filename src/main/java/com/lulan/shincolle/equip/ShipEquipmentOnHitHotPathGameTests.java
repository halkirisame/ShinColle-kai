package com.lulan.shincolle.equip;

import com.lulan.shincolle.api.attribute.ShipAttributeLayout;
import com.lulan.shincolle.api.attribute.ShipAttributeValues;
import com.lulan.shincolle.api.equipment.IShipEquipment;
import com.lulan.shincolle.api.equipment.ResolvedShipEquipment;
import com.lulan.shincolle.api.equipment.ShipEquipmentContext;
import com.lulan.shincolle.api.equipment.ShipEquipmentProvider;
import com.lulan.shincolle.api.experimental.equipment.ShipEquipmentHitCallback;
import com.lulan.shincolle.equipdata.EquipDataSnapshot;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The attack-hit path must reach the same hook without paying for a full attribute resolution: a
 * resolution whose result was discarded used to run for every equipped stack of every hit.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipEquipmentOnHitHotPathGameTests {

    private ShipEquipmentOnHitHotPathGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void providerHookRunsWithoutResolvingAttributes(GameTestHelper helper) {
        ShipAttributeLayout layout = ShipAttributeLayout.current();
        LivingEntity ship = EntityType.COW.create(helper.getLevel());
        Entity target = EntityType.PIG.create(helper.getLevel());
        if (ship == null || target == null) {
            throw new AssertionError("Failed to create hook test entities");
        }

        AtomicInteger matches = new AtomicInteger();
        AtomicInteger resolutions = new AtomicInteger();
        AtomicInteger hooks = new AtomicInteger();
        class HookProvider implements ShipEquipmentProvider, ShipEquipmentHitCallback {
            @Override
            public boolean matches(ItemStack stack) {
                matches.incrementAndGet();
                return stack.is(Items.STICK);
            }

            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                resolutions.incrementAndGet();
                return new ResolvedShipEquipment(ShipAttributeValues.zero(layout),
                        ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
            }

            @Override
            public void onShipHit(LivingEntity owner, Entity hitTarget, float amount, ItemStack stack) {
                hooks.incrementAndGet();
            }
        }
        ShipEquipmentResolver resolver = new ShipEquipmentResolver(
                ShipEquipmentProviderIndex.of(Map.of(id("hook_provider"), new HookProvider())), stack -> null);

        resolver.dispatchOnShipHit(ship, target, 5F, new ItemStack(Items.STICK), EquipDataSnapshot.EMPTY, layout);

        helper.assertTrue(hooks.get() == 1, "the provider hook must run exactly once, ran " + hooks.get());
        helper.assertTrue(resolutions.get() == 0,
                "the hit path resolved attributes " + resolutions.get() + " time(s) to find one callback");
        helper.assertTrue(matches.get() >= 1, "the provider predicate was never consulted");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void itemHookWinsWithoutConsultingProviders(GameTestHelper helper) {
        ShipAttributeLayout layout = ShipAttributeLayout.current();
        LivingEntity ship = EntityType.COW.create(helper.getLevel());
        Entity target = EntityType.PIG.create(helper.getLevel());
        if (ship == null || target == null) {
            throw new AssertionError("Failed to create hook test entities");
        }

        AtomicInteger providerMatches = new AtomicInteger();
        AtomicInteger resolutions = new AtomicInteger();
        AtomicInteger hooks = new AtomicInteger();
        class HookItem implements IShipEquipment, ShipEquipmentHitCallback {
            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                resolutions.incrementAndGet();
                return new ResolvedShipEquipment(ShipAttributeValues.zero(layout),
                        ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
            }

            @Override
            public void onShipHit(LivingEntity owner, Entity hitTarget, float amount, ItemStack stack) {
                hooks.incrementAndGet();
            }
        }
        HookItem item = new HookItem();
        ShipEquipmentProviderIndex providers = ShipEquipmentProviderIndex.of(Map.of(id("shadowed"), new ShipEquipmentProvider() {
            @Override
            public boolean matches(ItemStack stack) {
                providerMatches.incrementAndGet();
                return true;
            }

            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                return new ResolvedShipEquipment(ShipAttributeValues.zero(layout),
                        ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
            }
        }));
        ShipEquipmentResolver resolver = new ShipEquipmentResolver(providers, stack -> item);

        resolver.dispatchOnShipHit(ship, target, 5F, new ItemStack(Items.STICK), EquipDataSnapshot.EMPTY, layout);

        helper.assertTrue(hooks.get() == 1, "the Item hook must run exactly once, ran " + hooks.get());
        helper.assertTrue(resolutions.get() == 0, "the Item source was resolved on the hit path");
        helper.assertTrue(providerMatches.get() == 0, "a provider was consulted for a canonical Item");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void stacksWithoutAHookAndFailingHooksDoNotBreakTheAttack(GameTestHelper helper) {
        ShipAttributeLayout layout = ShipAttributeLayout.current();
        LivingEntity ship = EntityType.COW.create(helper.getLevel());
        Entity target = EntityType.PIG.create(helper.getLevel());
        if (ship == null || target == null) {
            throw new AssertionError("Failed to create hook test entities");
        }

        AtomicInteger resolutions = new AtomicInteger();
        class PlainProvider implements ShipEquipmentProvider {
            @Override
            public boolean matches(ItemStack stack) {
                return stack.is(Items.STICK);
            }

            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                resolutions.incrementAndGet();
                return new ResolvedShipEquipment(ShipAttributeValues.zero(layout),
                        ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
            }
        }
        new ShipEquipmentResolver(ShipEquipmentProviderIndex.of(Map.of(id("plain"), new PlainProvider())), stack -> null)
                .dispatchOnShipHit(ship, target, 5F, new ItemStack(Items.STICK), EquipDataSnapshot.EMPTY, layout);
        helper.assertTrue(resolutions.get() == 0,
                "a provider without a hit callback must not be resolved on the hit path");

        AtomicBoolean isolated = new AtomicBoolean();
        class ThrowingItem implements IShipEquipment, ShipEquipmentHitCallback {
            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                return new ResolvedShipEquipment(ShipAttributeValues.zero(layout),
                        ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
            }

            @Override
            public void onShipHit(LivingEntity owner, Entity hitTarget, float amount, ItemStack stack) {
                isolated.set(true);
                throw new IllegalStateException("expected hook failure");
            }
        }
        new ShipEquipmentResolver(ShipEquipmentProviderIndex.of(Map.of()), stack -> new ThrowingItem())
                .dispatchOnShipHit(ship, target, 5F, new ItemStack(Items.STICK), EquipDataSnapshot.EMPTY, layout);
        helper.assertTrue(isolated.get(), "a throwing hook must be isolated, not skipped silently");
        helper.succeed();
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "on_hit_test_" + path);
    }
}
