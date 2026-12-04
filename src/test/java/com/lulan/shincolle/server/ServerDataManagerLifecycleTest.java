package com.lulan.shincolle.server;

import com.lulan.shincolle.equipdata.EquipDataRegistry;
import com.lulan.shincolle.equipdata.EquipDataSnapshot;
import com.lulan.shincolle.handler.ServerEventHandler;
import com.lulan.shincolle.shipdata.ShipDefinitionRegistry;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Shutdown ordering: the stop sequence must keep the world data alive while logout events still run,
 * and release every server-scoped static only once the server has fully stopped.
 */
class ServerDataManagerLifecycleTest {

    @Test
    void stoppingKeepsDataForLaterLogoutEvents() {
        ServerDataManager.reset();
        ServerDataManager.setNextPlayerID(4321);

        // No server exists here, so save() has nothing to flush; the point is that it is not reset.
        ServerEventHandler.onServerStopping(new ServerStoppingEvent(null));

        assertEquals(4321, ServerDataManager.getNextPlayerID(),
                "ServerStoppingEvent must not clear the data a later logout event still writes");
    }

    @Test
    void stoppedReleasesEveryServerScopedStatic() {
        ServerDataManager.setNextPlayerID(4321);
        long generationBeforeClear = ShipDefinitionRegistry.server().generation();

        ServerEventHandler.onServerStopped(new ServerStoppedEvent(null));

        assertTrue(ShipDefinitionRegistry.server().generation() > generationBeforeClear,
                "the cleared snapshot must advance its generation so cached generations never match it");

        assertFalse(ServerDataManager.isInitialized(), "the data manager must report an uninitialized state");
        assertEquals(-1, ServerDataManager.getNextPlayerID(), "next player id was not released");
        assertEquals(-1, ServerDataManager.getNextShipID(), "next ship id was not released");
        assertNull(ServerDataManager.getAllShipWorldData(), "the ship cache was not released");
        assertNull(ServerDataManager.getAllPlayerWorldData(), "the player cache was not released");
        assertNull(ServerDataManager.getAllTeamWorldData(), "the team map was not released");
        assertNull(ServerDataManager.getAllPlayerTargetClassList(), "the target class map was not released");
        assertNull(ServerDataManager.getUnattackableTargetClass(), "the unattackable class map was not released");
        assertEquals(EquipDataSnapshot.EMPTY, EquipDataRegistry.server(),
                "the equipment snapshot must be empty so the next world cannot reuse it");
        assertTrue(ShipDefinitionRegistry.server().all().isEmpty(),
                "the ship definition snapshot must be empty so the next world cannot reuse it");
    }

    @Test
    void resetAgesTheSessionSoAnInFlightRosterReadIsDiscarded() {
        long staleSession = ServerDataManager.sessionGeneration();
        assertTrue(ServerDataManager.isSessionCurrent(staleSession), "the live session must accept its generation");

        ServerDataManager.reset();

        assertFalse(ServerDataManager.isSessionCurrent(staleSession),
                "a roster read started by the ended session must be discarded");
        assertTrue(ServerDataManager.isSessionCurrent(ServerDataManager.sessionGeneration()),
                "the current session generation must be accepted");
    }

    @Test
    void targetClassToggleIsRejectedOnceTheServerDataIsReleased() {
        ServerDataManager.reset();

        assertFalse(ServerDataManager.setPlayerTargetClass(77, "com.example.Ship"),
                "a target class must not be stored without the map that owns it");
        assertNull(ServerDataManager.getPlayerTargetClass(77), "no target class may be created");
    }

    @Test
    void fleetRosterLookupWithoutAServerReportsNoRoster() {
        ServerDataManager.reset();

        assertNull(ServerDataManager.getFleetRoster(new UUID(0L, 1L), 1), "no server means no roster");
    }
}
