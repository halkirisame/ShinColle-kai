package com.lulan.shincolle.client;

import java.util.ArrayDeque;
import java.util.Queue;
import java.util.function.BooleanSupplier;

/** Client-tick queue; each entry already captures its press-time command and marker. */
public final class PointerGuardOrders {
    private final Queue<Runnable> pending = new ArrayDeque<>();

    public void add(Runnable order) {
        pending.add(order);
    }

    public void flush(boolean paused, boolean inWorld, BooleanSupplier holdingPointer) {
        if (!inWorld) {
            pending.clear();
            return;
        }
        if (paused) {
            return;
        }
        while (!pending.isEmpty()) {
            Runnable order = pending.remove();
            if (holdingPointer.getAsBoolean()) {
                order.run();
            }
        }
    }
}
