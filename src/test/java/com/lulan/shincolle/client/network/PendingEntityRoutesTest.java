package com.lulan.shincolle.client.network;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PendingEntityRoutesTest {

    @Test
    void missingEntityStaysQueuedWithoutBeingRetriedInTheSameTurn() {
        PendingEntityRoutes<String> queue = new PendingEntityRoutes<>();
        queue.enqueue("route");

        int[] attempts = {0};
        queue.tick(value -> {
            attempts[0]++;
            return false;
        });

        assertEquals(1, attempts[0]);
        assertEquals(1, queue.size());
    }

    @Test
    void routeExpiresAfterThePendingTickBudget() {
        PendingEntityRoutes<String> queue = new PendingEntityRoutes<>();
        queue.enqueue("route");

        for (int tick = 1; tick < PendingEntityRoutes.MAX_PENDING_TICKS; tick++) {
            queue.tick(value -> false);
            assertEquals(1, queue.size(), "route must survive until its last retry");
        }

        queue.tick(value -> false);
        assertEquals(0, queue.size());
    }

    @Test
    void arrivalConsumesOnlyTheRouteThatWasShown() {
        PendingEntityRoutes<String> queue = new PendingEntityRoutes<>();
        queue.enqueue("waiting");
        queue.enqueue("arrived");

        List<String> attempted = new ArrayList<>();
        queue.tick(value -> {
            attempted.add(value);
            return "arrived".equals(value);
        });
        assertEquals(List.of("waiting", "arrived"), attempted);
        assertEquals(1, queue.size());

        List<String> remaining = new ArrayList<>();
        queue.tick(value -> {
            remaining.add(value);
            return false;
        });
        assertEquals(List.of("waiting"), remaining);
    }

    @Test
    void oldestRoutesAreDiscardedBeyondThePendingCapacity() {
        PendingEntityRoutes<Integer> queue = new PendingEntityRoutes<>();
        int overflow = 5;
        for (int value = 0; value < PendingEntityRoutes.MAX_PENDING_ROUTES + overflow; value++) {
            queue.enqueue(value);
        }
        assertEquals(PendingEntityRoutes.MAX_PENDING_ROUTES, queue.size());

        List<Integer> seen = new ArrayList<>();
        queue.tick(value -> {
            seen.add(value);
            return false;
        });
        assertEquals(overflow, seen.get(0));
        assertEquals(PendingEntityRoutes.MAX_PENDING_ROUTES + overflow - 1, seen.get(seen.size() - 1));
    }

    @Test
    void clearDiscardsEveryPendingRoute() {
        PendingEntityRoutes<String> queue = new PendingEntityRoutes<>();
        queue.enqueue("first");
        queue.enqueue("second");

        queue.clear();

        assertEquals(0, queue.size());
    }
}
