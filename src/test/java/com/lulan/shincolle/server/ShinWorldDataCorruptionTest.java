package com.lulan.shincolle.server;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * A damaged save file must cost only the entries that are actually unreadable; it must never abort the
 * whole world-data load or save.
 */
class ShinWorldDataCorruptionTest {

    @BeforeAll
    static void bootstrapMinecraft() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (bootstrapped.getBoolean(null)) return;
        bootstrapped.setBoolean(null, true);
        BuiltInRegistries.bootStrap();
    }

    private static ResourceKey<Level> overworld() {
        return ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath("minecraft", "overworld"));
    }

    @Test
    void unreadableShipDimensionsAreSkippedAndOtherShipsSurvive() {
        CompoundTag root = new CompoundTag();
        root.putInt("nextPlayerID", 7);
        root.putInt("nextShipID", 9);
        ListTag ships = new ListTag();
        ships.add(shipTag(101, "minecraft:overworld"));
        ships.add(shipTag(102, "not a dimension"));
        ships.add(shipTag(103, ""));
        ships.add(shipTag(104, "minecraft:the_nether"));
        root.put("shipData", ships);
        ShinWorldData data = ShinWorldData.load(root);

        assertEquals(Set.of(101, 104), data.shipMap.keySet(),
                "only the ships with a readable dimension may be restored");
        assertEquals(overworld(), data.shipMap.get(101).dimension, "the overworld dimension was not retained");
        assertEquals(7, data.nextPlayerID, "the id counters must survive a damaged entry");
        assertEquals(9, data.nextShipID, "the id counters must survive a damaged entry");
    }

    @Test
    void damagedElementsAndEmptyStringsDoNotAbortTheLoad() {
        CompoundTag root = new CompoundTag();
        ListTag ships = new ListTag();
        ships.add(shipTag(201, "minecraft:overworld"));
        // A wrong value type reads back as empty, which must drop only this entry.
        CompoundTag damaged = new CompoundTag();
        damaged.putInt("sUID", 202);
        damaged.putInt("sDim", 5);
        ships.add(damaged);
        root.put("shipData", ships);

        ListTag unattackable = new ListTag();
        unattackable.add(StringTag.valueOf(""));
        unattackable.add(StringTag.valueOf("com.example.Ship"));
        root.put("UnatkTargetClass", unattackable);

        ShinWorldData data = ShinWorldData.load(root);

        assertEquals(Set.of(201), data.shipMap.keySet(), "a non-compound element must be skipped, not throw");
        assertEquals(1, data.unattackableTargetClass.size(), "an empty class name must be skipped");
        assertEquals("com.example.Ship",
                data.unattackableTargetClass.get("com.example.Ship".hashCode()), "the valid class was lost");
    }

    @Test
    void saveSkipsNullCacheEntriesAndEntriesWithoutADimension() {
        ShinWorldData data = new ShinWorldData();
        data.shipMap.put(301, ship(301, overworld()));
        data.shipMap.put(302, null);
        data.shipMap.put(303, ship(303, null));
        data.teamMap.put(11, null);
        data.customTargetClass.put(22, null);
        data.unattackableTargetClass.put(33, null);

        CompoundTag saved = data.save(new CompoundTag());

        ListTag ships = saved.getList("shipData", Tag.TAG_COMPOUND);
        assertEquals(1, ships.size(), "only the readable ship entry may be written");
        assertEquals(301, ships.getCompound(0).getInt("sUID"), "the readable ship entry was not written");
        assertEquals(0, saved.getList("teamData", Tag.TAG_COMPOUND).size(), "a null team must be skipped");
        assertEquals(0, saved.getList("playerData", Tag.TAG_COMPOUND).size(),
                "a null target class list must be skipped");
        assertEquals(0, saved.getList("UnatkTargetClass", Tag.TAG_STRING).size(),
                "a null unattackable class must be skipped");
    }

    @Test
    void savedEntriesRoundTripThroughLoad() {
        ShinWorldData data = new ShinWorldData();
        data.nextPlayerID = 5;
        data.nextShipID = 6;
        data.shipMap.put(401, ship(401, overworld()));

        ShinWorldData restored = ShinWorldData.load(data.save(new CompoundTag()));

        assertEquals(5, restored.nextPlayerID, "player id counter did not round-trip");
        assertEquals(6, restored.nextShipID, "ship id counter did not round-trip");
        assertEquals(overworld(), restored.shipMap.get(401).dimension, "the saved dimension did not round-trip");
        assertNotNull(restored.shipMap.get(401).entityNBT, "the empty entity NBT must still be present");
    }

    private static CompoundTag shipTag(int uid, String dimension) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("sUID", uid);
        tag.putInt("sEID", uid * 10);
        tag.putString("sDim", dimension);
        tag.putInt("sCID", 1);
        tag.putIntArray("sPOS", new int[]{1, 2, 3});
        return tag;
    }

    private static CacheDataShip ship(int uid, ResourceKey<Level> dimension) {
        return new CacheDataShip(uid * 10, dimension, 1, false, 1, 2, 3, new CompoundTag());
    }
}
