package com.lulan.shincolle.client;

import com.lulan.shincolle.client.shipdata.ClientShipDefinitions;
import com.lulan.shincolle.entity.ShipLevelCapSummary;
import com.lulan.shincolle.equipdata.ClientEquipData;
import com.lulan.shincolle.equipdata.EquipDataSnapshot;
import com.lulan.shincolle.shipdata.ShipDefinition;
import com.lulan.shincolle.shipdata.ShipPresentation;
import com.lulan.shincolle.shipdata.ShipPresentationSnapshot;
import net.minecraft.SharedConstants;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class ClientStateResetTest {
    private static final ShipPresentation SAMPLE = new ShipPresentation("Sample",
            ResourceLocation.parse("addon:visual"), new ShipDefinition.Dimensions(1, 2),
            ResourceLocation.parse("shincolle_kai:destroyer"), 0, 0);

    @BeforeAll
    static void bootstrapMinecraft() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        var bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (bootstrapped.getBoolean(null)) {
            return;
        }
        bootstrapped.setBoolean(null, true);
        BuiltInRegistries.bootStrap();
    }

    @Test
    void resetWorldStateKeepsSessionSynchronizedSnapshots() {
        EquipDataSnapshot equipment = new EquipDataSnapshot(Map.of(), Map.of(), Map.of());
        ClientShipDefinitions.install(new ShipPresentationSnapshot(7, Map.of("addon:alpha", SAMPLE)));
        ClientEquipData.install(equipment);
        ClientShipLevelCaps.install(new ShipLevelCapSummary(600, 1000));
        try {
            ClientStateReset.resetWorldState();

            assertSame(SAMPLE, ClientShipDefinitions.get("addon:alpha", 7));
            assertSame(equipment, ClientEquipData.current());
            assertEquals(new ShipLevelCapSummary(600, 1000), ClientShipLevelCaps.current());
        } finally {
            ClientShipDefinitions.clear();
            ClientEquipData.clear();
            ClientShipLevelCaps.clear();
        }
    }

    @Test
    void resetOnLogoutClearsSessionSynchronizedSnapshots() {
        ClientShipDefinitions.install(new ShipPresentationSnapshot(7, Map.of("addon:alpha", SAMPLE)));
        ClientEquipData.install(new EquipDataSnapshot(Map.of(), Map.of(), Map.of()));
        ClientShipLevelCaps.install(new ShipLevelCapSummary(600, 1000));
        try {
            ClientStateReset.resetOnLogout();

            assertNull(ClientShipDefinitions.get("addon:alpha", 7));
            assertSame(EquipDataSnapshot.EMPTY, ClientEquipData.current());
            assertSame(ShipLevelCapSummary.DEFAULT, ClientShipLevelCaps.current());
        } finally {
            ClientShipDefinitions.clear();
            ClientEquipData.clear();
            ClientShipLevelCaps.clear();
        }
    }
}
