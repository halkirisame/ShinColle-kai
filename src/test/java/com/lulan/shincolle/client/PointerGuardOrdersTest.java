package com.lulan.shincolle.client;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PointerGuardOrdersTest {
    @Test
    void defersEveryPressUntilFlushAndPreservesOrder() {
        PointerGuardOrders orders = new PointerGuardOrders();
        List<Integer> sent = new ArrayList<>();
        orders.add(() -> sent.add(1));
        orders.add(() -> sent.add(2));
        assertTrue(sent.isEmpty());
        orders.flush(false, true, () -> true);
        assertEquals(List.of(1, 2), sent);
        orders.flush(false, true, () -> true);
        assertEquals(List.of(1, 2), sent, "The next END must not resend drained orders");
    }

    @Test
    void missingPointerDiscardsAllOrdersWithoutCarryingThemToAnotherTick() {
        PointerGuardOrders orders = new PointerGuardOrders();
        List<Integer> sent = new ArrayList<>();
        orders.add(() -> sent.add(1));
        orders.add(() -> sent.add(2));
        orders.flush(false, true, () -> false);
        orders.flush(false, true, () -> true);
        assertTrue(sent.isEmpty());
    }

    @Test
    void rechecksTheMainHandBeforeEachOrder() {
        PointerGuardOrders orders = new PointerGuardOrders();
        List<Integer> sent = new ArrayList<>();
        boolean[] holdingPointer = {true};
        orders.add(() -> {
            sent.add(1);
            holdingPointer[0] = false;
        });
        orders.add(() -> sent.add(2));
        orders.flush(false, true, () -> holdingPointer[0]);
        holdingPointer[0] = true;
        orders.flush(false, true, () -> holdingPointer[0]);
        assertEquals(List.of(1), sent);
    }

    @Test
    void pausedEndPreservesEveryPressUntilTheFirstUnpausedEnd() {
        PointerGuardOrders orders = new PointerGuardOrders();
        List<Integer> sent = new ArrayList<>();
        orders.add(() -> sent.add(1));
        orders.add(() -> sent.add(2));
        orders.flush(true, true, () -> true);
        orders.flush(true, true, () -> true);
        assertTrue(sent.isEmpty(), "Paused END must not send orders ahead of carried-slot sync");
        orders.flush(false, true, () -> true);
        assertEquals(List.of(1, 2), sent, "Resume must send every captured press in order");
        orders.flush(false, true, () -> true);
        assertEquals(List.of(1, 2), sent, "The next END must not resend resumed orders");
    }

    @Test
    void leavingTheWorldDiscardsOrdersEvenWhilePaused() {
        for (boolean paused : new boolean[]{false, true}) {
            PointerGuardOrders orders = new PointerGuardOrders();
            List<Integer> sent = new ArrayList<>();
            orders.add(() -> sent.add(1));
            orders.add(() -> sent.add(2));
            orders.flush(paused, false, () -> true);
            assertTrue(sent.isEmpty(), "Leaving the world must not send pending orders");
            orders.flush(false, true, () -> true);
            assertTrue(sent.isEmpty(), "Pending orders must not reach another world");
        }
    }

    @Test
    void switchingAwayWhilePausedDiscardsOrdersOnResume() {
        PointerGuardOrders orders = new PointerGuardOrders();
        List<Integer> sent = new ArrayList<>();
        orders.add(() -> sent.add(1));
        orders.flush(true, true, () -> false);
        orders.flush(false, true, () -> false);
        orders.flush(false, true, () -> true);
        assertTrue(sent.isEmpty(), "Resume must discard orders if the main hand is no longer a pointer");
    }
}
