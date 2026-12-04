package com.lulan.shincolle.tileentity;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.level.block.Blocks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class TileEntityCraneModeTest {

    @BeforeAll
    static void bootstrapMinecraft() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        // Another test class in the same JVM may already have bootstrapped the registries.
        if (bootstrapped.getBoolean(null)) return;
        bootstrapped.setBoolean(null, true);
        BuiltInRegistries.bootStrap();
    }

    @Test
    void everyModeUsesTheUpstreamTranslationKeyAndArgument() {
        assertEquals(25, TileEntityCrane.MODE_COUNT);

        String[] conditionKeys = {"nowait", "untilfull", "untilempty", "excess", "remain"};
        for (int mode = 0; mode < conditionKeys.length; mode++) {
            TranslatableContents contents = labelContents(mode);
            assertEquals("gui.shincolle_kai.crane." + conditionKeys[mode], contents.getKey(), "mode " + mode);
            assertEquals(0, contents.getArgs().length, "mode " + mode);
        }

        String[] tenths = {"0.8", "1.6", "2.4", "3.2", "4.0"};
        for (int mode = 5; mode <= 9; mode++) {
            assertLabel(mode, "waitsec", tenths[mode - 5]);
        }
        for (int mode = 10; mode <= 14; mode++) {
            assertLabel(mode, "waitsec", Integer.toString((mode - 9) * 5));
        }
        for (int mode = 15; mode <= 19; mode++) {
            assertLabel(mode, "waitmin", Integer.toString(mode - 14));
        }
        for (int mode = 20; mode < TileEntityCrane.MODE_COUNT; mode++) {
            assertLabel(mode, "waitmin", Integer.toString((mode - 19) * 10));
        }
    }

    @Test
    void loadClampsSavedModeToTheSupportedRange() {
        assertEquals(TileEntityCrane.MODE_COUNT - 1, loadedMode(99));
        assertEquals(0, loadedMode(-5));
        assertEquals(12, loadedMode(12));
    }

    private static void assertLabel(int mode, String key, String argument) {
        TranslatableContents contents = labelContents(mode);
        assertEquals("gui.shincolle_kai.crane." + key, contents.getKey(), "mode " + mode);
        assertEquals(1, contents.getArgs().length, "mode " + mode);
        assertEquals(argument, contents.getArgs()[0], "mode " + mode);
    }

    private static TranslatableContents labelContents(int mode) {
        Component label = TileEntityCrane.getModeLabel(mode);
        return assertInstanceOf(TranslatableContents.class, label.getContents());
    }

    private static int loadedMode(int savedMode) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("CraneMode", savedMode);
        TileEntityCrane tile = new TileEntityCrane(null, BlockPos.ZERO, Blocks.AIR.defaultBlockState());
        tile.load(tag);
        return tile.getCraneMode();
    }
}
