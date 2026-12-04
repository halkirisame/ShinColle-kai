package com.lulan.shincolle.equip;

import com.lulan.shincolle.api.equipment.ResolvedShipEquipment;
import com.lulan.shincolle.api.equipment.ShipEquipmentContext;
import com.lulan.shincolle.api.equipment.ShipEquipmentProvider;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * The sealed provider index answers every {@code ItemStack} attachment without taking a monitor, and
 * the predicates see the caller's stack so no defensive copy is made on that path.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipEquipmentProviderIndexHotPathGameTests {

    private static final long FAST_PATH_TIMEOUT_MILLIS = 5_000L;

    private ShipEquipmentProviderIndexHotPathGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void sealedSourceAnswersWithoutTakingItsMonitor(GameTestHelper helper) {
        AtomicReference<Map<ResourceLocation, ShipEquipmentProvider>> registry =
                new AtomicReference<>(Map.of(id("registered"), provider()));
        ShipEquipmentProviderIndex.Source source = new ShipEquipmentProviderIndex.Source(registry::get);
        source.seal();
        ShipEquipmentProviderIndex sealed = source.current();
        helper.assertTrue(sealed.ids().equals(List.of(id("registered"))),
                "the sealed index did not keep its providers: " + sealed.ids());

        registry.set(Map.of(id("late"), provider()));
        helper.assertTrue(source.current() == sealed, "a provider registered after sealing changed the index");

        CountDownLatch holding = new CountDownLatch(1);
        CountDownLatch release = new CountDownLatch(1);
        Thread holder = new Thread(() -> {
            synchronized (source) {
                holding.countDown();
                try {
                    release.await(FAST_PATH_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }, "ship-equipment-provider-monitor");
        holder.setDaemon(true);
        holder.start();
        try {
            helper.assertTrue(awaitQuietly(holding), "the monitor holder never started");
            helper.assertTrue(currentWithin(helper, source) == sealed,
                    "the sealed fast path returned a different index");
        } finally {
            release.countDown();
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void providerPredicateSeesTheCallerStack(GameTestHelper helper) {
        AtomicReference<ItemStack> seen = new AtomicReference<>();
        ShipEquipmentProviderIndex index = ShipEquipmentProviderIndex.of(Map.of(id("identity"), new ShipEquipmentProvider() {
            @Override
            public boolean matches(ItemStack stack) {
                seen.set(stack);
                return false;
            }

            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                return null;
            }
        }));
        ItemStack stack = new ItemStack(Items.STICK);

        index.find(stack);

        helper.assertTrue(seen.get() == stack,
                "a provider predicate must judge the caller's stack without a defensive copy");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void unsealedSourceStillRecognizesLateProviders(GameTestHelper helper) {
        AtomicReference<Map<ResourceLocation, ShipEquipmentProvider>> registry =
                new AtomicReference<>(Map.of());
        ShipEquipmentProviderIndex.Source source = new ShipEquipmentProviderIndex.Source(registry::get);
        helper.assertTrue(source.current().ids().isEmpty(), "an empty provider set matched");

        registry.set(Map.of(id("late"), provider()));
        helper.assertTrue(source.current().ids().equals(List.of(id("late"))),
                "a provider registered before sealing was not recognized");
        helper.succeed();
    }

    private static ShipEquipmentProviderIndex currentWithin(GameTestHelper helper,
                                                            ShipEquipmentProviderIndex.Source source) {
        FutureTask<ShipEquipmentProviderIndex> call = new FutureTask<>(source::current);
        Thread caller = new Thread(call, "ship-equipment-provider-fast-path");
        caller.setDaemon(true);
        caller.start();
        try {
            return call.get(FAST_PATH_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        } catch (TimeoutException timeout) {
            call.cancel(true);
            helper.assertTrue(false, "the sealed fast path blocked on the monitor another thread held");
            return null;
        } catch (Exception failure) {
            helper.assertTrue(false, "the sealed fast path failed: " + failure);
            return null;
        }
    }

    private static boolean awaitQuietly(CountDownLatch latch) {
        try {
            return latch.await(FAST_PATH_TIMEOUT_MILLIS, TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static ShipEquipmentProvider provider() {
        return new ShipEquipmentProvider() {
            @Override
            public boolean matches(ItemStack stack) {
                return false;
            }

            @Override
            public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
                return null;
            }
        };
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(Reference.MOD_ID, "provider_index_test_" + path);
    }
}
