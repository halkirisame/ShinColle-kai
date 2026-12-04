package com.lulan.shincolle.client.network;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.function.Predicate;

/**
 * Bounded retry bookkeeping for effects whose subject entity may not have arrived yet.
 * <p>
 * Entries are retried at most once per {@link #tick(Predicate)} call and expire after
 * {@link #MAX_PENDING_TICKS} ticks. Purely client-side bookkeeping with no Minecraft types, so
 * the bounds and expiry are unit-testable.
 */
public final class PendingEntityRoutes<T> {

    /** Roughly 500 ms at twenty ticks per second. */
    public static final int MAX_PENDING_TICKS = 10;
    public static final int MAX_PENDING_ROUTES = 64;

    private record Entry<T>(T value, int remainingTicks) {
    }

    private final Deque<Entry<T>> pending = new ArrayDeque<>();

    /** Adds an entry, discarding the oldest pending entries when the capacity is reached. */
    public void enqueue(T value) {
        while (pending.size() >= MAX_PENDING_ROUTES) {
            pending.pollFirst();
        }
        pending.addLast(new Entry<>(value, MAX_PENDING_TICKS));
    }

    /**
     * Retries every entry that was pending at the start of this tick once.
     *
     * @param tryShow returns {@code true} when the entry was consumed and must not be retried
     */
    public void tick(Predicate<T> tryShow) {
        int count = pending.size();
        for (int i = 0; i < count; i++) {
            Entry<T> entry = pending.pollFirst();
            if (entry == null) {
                break;
            }
            if (tryShow.test(entry.value())) {
                continue;
            }
            int next = entry.remainingTicks() - 1;
            if (next > 0) {
                pending.addLast(new Entry<>(entry.value(), next));
            }
        }
    }

    public int size() {
        return pending.size();
    }

    public void clear() {
        pending.clear();
    }
}
