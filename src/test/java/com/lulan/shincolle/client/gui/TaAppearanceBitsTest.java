package com.lulan.shincolle.client.gui;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.battleship.EntityBattleshipTa;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerShimakaze;
import com.lulan.shincolle.reference.ID;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class TaAppearanceBitsTest {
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
    void taExposesAllThreeBitsWhileShimakazeStillHidesItsFirstBit() throws ReflectiveOperationException {
        var method = GuiShipInventory.class.getDeclaredMethod("appearanceBits", BasicEntityShip.class);
        method.setAccessible(true);
        assertArrayEquals(new int[]{0, 1, 2}, (int[]) method.invoke(null, fixture(Ta.class)));
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, (int[]) method.invoke(null, fixture(Shimakaze.class)));
    }

    private static <T> T fixture(Class<T> type) throws ReflectiveOperationException {
        Field field = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return type.cast(((sun.misc.Unsafe) field.get(null)).allocateInstance(type));
    }

    private static final class Ta extends EntityBattleshipTa {
        private Ta() {
            super(null, null);
        }

        @Override
        public int getStateMinor(int id) {
            return id == ID.M.NumState ? 3 : 0;
        }
    }

    private static final class Shimakaze extends EntityDestroyerShimakaze {
        private Shimakaze() {
            super(null, null);
        }

        @Override
        public int getStateMinor(int id) {
            return id == ID.M.NumState ? 6 : 0;
        }
    }
}
