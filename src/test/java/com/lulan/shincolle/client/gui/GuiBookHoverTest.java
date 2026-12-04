package com.lulan.shincolle.client.gui;

import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Values;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GuiBookHoverTest {
    @BeforeAll
    static void bootstrapMinecraft() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (bootstrapped.getBoolean(null)) return;
        bootstrapped.setBoolean(null, true);
        BuiltInRegistries.bootStrap();
    }

    @Test
    void tankHoverSelectsTheVisibleRecipeAtEveryCycleState() throws ReflectiveOperationException {
        Field iconMap = Values.class.getDeclaredField("itemIconMap");
        iconMap.setAccessible(true);
        Object previousMap = iconMap.get(null);
        int previousLeft = GuiBook.PageLeftCurrent;
        int previousRight = GuiBook.PageRightCurrent;
        ItemStack[] tanks = {
                new ItemStack(Items.STONE), new ItemStack(Items.DIRT),
                new ItemStack(Items.IRON_INGOT), new ItemStack(Items.GOLD_INGOT)
        };
        // Distinct stack identities isolate icon selection from Forge item registration.
        try {
            iconMap.set(null, Map.of(
                    ID.Icon.Tank0, tanks[0], ID.Icon.Tank1, tanks[1],
                    ID.Icon.Tank2, tanks[2], ID.Icon.Tank3, tanks[3]));
            GuiBook.PageRightCurrent = 1;
            assertAll(IntStream.range(0, tanks.length).mapToObj(index -> () -> {
                GuiBook.PageLeftCurrent = index * 2;
                GuiBook.BookIcon icon = GuiBook.getHoveredIcon(1, 25, 95, 66, 0);
                assertNotNull(icon);
                assertEquals(94, icon.x());
                assertEquals(65, icon.y());
                assertSame(tanks[index], icon.stack(), "Visible tank at cycle state " + index * 2);
                assertSame(tanks[index], GuiBook.getHoveredItem(1, 25, 95, 66, 0));
            }));
        } finally {
            iconMap.set(null, previousMap);
            GuiBook.PageLeftCurrent = previousLeft;
            GuiBook.PageRightCurrent = previousRight;
        }
    }
}
