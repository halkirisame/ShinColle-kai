package com.lulan.shincolle.shipdata;

import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A refresh must take the generation and the definition from one snapshot: two independent volatile
 * reads could pair a new generation with a definition that the new generation no longer contains.
 */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class GenericShipStateSnapshotGameTests {

    private static final String SAMPLE_SHIP = "shincolle_test:sample_ship";

    private GenericShipStateSnapshotGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void refreshKeepsGenerationAndDefinitionFromTheSameSnapshot(GameTestHelper helper) {
        ShipDefinitionRegistry registry = ShipDefinitionRegistry.server();
        Map<ShipDefinitionId, ShipDefinition> original = registry.all();
        ShipDefinitionId id = ShipDefinitionId.parse(SAMPLE_SHIP);
        helper.assertTrue(original.containsKey(id), "the test-resource ship definition is missing");
        try {
            // The registry is shared with the rest of the suite. Holding its monitor (which reload also
            // takes) keeps another test's reload from landing between a refresh and its assertion.
            synchronized (registry) {
                registry.reload(() -> original);
                GenericShipState state = new GenericShipState();
                state.identify(SAMPLE_SHIP);
                CompoundTag saved = new CompoundTag();
                saved.putString("ShipId", SAMPLE_SHIP);
                AtomicInteger restores = new AtomicInteger();
                AtomicInteger applies = new AtomicInteger();

                helper.assertTrue(refresh(state, saved, restores, applies), "the first refresh did not run");
                helper.assertTrue(!state.dormant(), "a defined ship must not be dormant");
                helper.assertTrue(state.generation() == registry.generation(),
                        "the refreshed generation did not match the snapshot it read");

                Map<ShipDefinitionId, ShipDefinition> without = new HashMap<>(original);
                without.remove(id);
                registry.reload(() -> without);
                helper.assertTrue(refresh(state, saved, restores, applies), "the refresh after removal did not run");
                helper.assertTrue(state.dormant(), "a ship missing from the new generation must become dormant");
                helper.assertTrue(state.generation() == registry.generation(),
                        "the generation and the definition came from different snapshots");
                CompoundTag preserved = new CompoundTag();
                helper.assertTrue(state.savePreserved(preserved), "a dormant ship must keep its NBT");
                helper.assertTrue(SAMPLE_SHIP.equals(preserved.getString("ShipId")), "the preserved NBT was lost");

                registry.reload(() -> original);
                helper.assertTrue(refresh(state, saved, restores, applies), "the refresh after restore did not run");
                helper.assertTrue(!state.dormant(), "restoring the definition must wake the ship");
                helper.assertTrue(restores.get() == 1, "the preserved NBT must be restored exactly once");
                helper.assertTrue(applies.get() == 2, "apply must run once per live refresh, ran " + applies.get());
                helper.assertTrue(state.generation() == registry.generation(),
                        "the generation did not follow the restored snapshot");
                helper.assertTrue(!refresh(state, saved, restores, applies),
                        "an unchanged generation must not refresh again");
            }
        } finally {
            registry.reload(() -> original);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void unreadableShipIdStaysDormantInsteadOfThrowing(GameTestHelper helper) {
        ShipDefinitionRegistry registry = ShipDefinitionRegistry.server();
        Map<ShipDefinitionId, ShipDefinition> original = registry.all();
        try {
            synchronized (registry) {
                registry.reload(() -> original);
                GenericShipState state = new GenericShipState();
                state.identify("not a valid id");
                CompoundTag saved = new CompoundTag();

                helper.assertTrue(refresh(state, saved, new AtomicInteger(), new AtomicInteger()),
                        "the refresh did not run");
                helper.assertTrue(state.dormant(), "an unreadable ID must stay dormant");
                helper.assertTrue(state.generation() == registry.generation(),
                        "an unreadable ID must still advance the cached generation");
            }
        } finally {
            registry.reload(() -> original);
        }
        helper.succeed();
    }

    private static boolean refresh(GenericShipState state, CompoundTag saved, AtomicInteger restores,
                                   AtomicInteger applies) {
        return state.refresh(() -> saved.copy(), restored -> restores.incrementAndGet(), applies::incrementAndGet);
    }
}
