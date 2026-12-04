package com.lulan.shincolle.ai.domain.movement;

import com.lulan.shincolle.ai.domain.DimensionKey;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Bounded, shared chunk leases. It knows neither Minecraft loading nor an I/O future. */
public final class RecallLoadQueue {
    public static final Budget DEFAULT = new Budget(1_200L, 120_000_000_000L, 4, 16, 64);
    public static final int TICKET_TIMEOUT = 100;
    public static final int TICKET_REFRESH = 20;

    public record Budget(long ticks, long nanos, int perOwner, int global, int queuedPerOwner) {
        public Budget {
            if (ticks <= 0 || nanos <= 0 || perOwner <= 0 || global <= 0 || queuedPerOwner <= 0) {
                throw new IllegalArgumentException("Positive recall budgets required");
            }
        }
    }

    public record Clock(long tick, long nanos) {
        public boolean elapsed(Clock start, Budget budget) {
            return ticksElapsed(this.tick, start.tick, budget.ticks)
                    || nanosElapsed(this.nanos, start.nanos, budget.nanos);
        }

        private static boolean ticksElapsed(long now, long start, long limit) {
            if (now <= start) return false;
            long diff = now - start;
            return diff < 0L || diff >= limit;
        }

        // System.nanoTime() has an arbitrary signed origin and wraps across Long.MAX_VALUE -> Long.MIN_VALUE.
        private static boolean nanosElapsed(long now, long start, long limit) {
            return (now - start) >= limit;
        }
    }

    public record Chunk(DimensionKey dimension, int x, int z) { }
    public record Lease(long generation, Chunk chunk, Clock started) { }
    public enum Observation { PENDING, REGISTERED, ENTITIES_LOADED_WITHOUT_SHIP }
    public enum Result { WAIT, REGISTERED, ABSENT_AFTER_LOAD, LOAD_BUDGET_EXCEEDED, QUEUE_BUDGET_EXCEEDED, ROSTER_EXPIRED, CANCELLED }
    public enum Phase { QUEUED, LOADING }
    public record View(Phase phase, Chunk chunk, Clock queued, Optional<Clock> firstLoad) { }

    private static final class Entry {
        final RecallRequestKey key;
        final Clock queuedAt;
        Clock firstLoad;
        Chunk chunk;
        LeaseSlot lease;
        long enqueueSeq;
        boolean inWaiting;
        // Intrusive doubly-linked list for global waiting order
        Entry waitPrev;
        Entry waitNext;
        // Intrusive doubly-linked list for owner's queued (non-loading) FIFO order
        Entry ownerPrev;
        Entry ownerNext;

        private Entry(RecallRequestKey key, Clock queuedAt) {
            this.key = key;
            this.queuedAt = queuedAt;
        }
    }

    private static final class LeaseSlot {
        final Lease lease;
        int refCount;

        private LeaseSlot(Lease lease) {
            this.lease = lease;
            this.refCount = 1;
        }
    }

    private static final class MutableInt {
        int value = 1;
    }

    private static final class OwnerState {
        final UUID owner;
        Entry queuedHead;
        Entry queuedTail;
        int queuedCount;
        final Map<Chunk, MutableInt> activeChunkCounts = new HashMap<>(8);
        int queuedOwnersIndex = -1;

        private OwnerState(UUID owner) {
            this.owner = owner;
        }

        private void enqueue(Entry entry) {
            entry.ownerPrev = this.queuedTail;
            entry.ownerNext = null;
            if (this.queuedTail != null) {
                this.queuedTail.ownerNext = entry;
            } else {
                this.queuedHead = entry;
            }
            this.queuedTail = entry;
            this.queuedCount++;
        }

        private void unlinkQueued(Entry entry) {
            Entry prev = entry.ownerPrev;
            Entry next = entry.ownerNext;
            if (prev != null) prev.ownerNext = next;
            else this.queuedHead = next;
            if (next != null) next.ownerPrev = prev;
            else this.queuedTail = prev;
            entry.ownerPrev = null;
            entry.ownerNext = null;
            this.queuedCount--;
        }
    }

    private static final Comparator<OwnerState> BY_HEAD_SEQ =
            Comparator.comparingLong(o -> o.queuedHead.enqueueSeq);

    private final Budget budget;
    private final Map<RecallRequestKey, Entry> entries = new HashMap<>(64);
    private final Map<Chunk, LeaseSlot> leases = new LinkedHashMap<>(32);
    private final Map<UUID, OwnerState> owners = new HashMap<>(32);
    private final List<OwnerState> queuedOwners = new ArrayList<>(32);
    private Entry waitHead;
    private Entry waitTail;
    private int waitSize;
    private long generation;
    private long enqueueSeq;
    private int nextOwner;

    public RecallLoadQueue() { this(DEFAULT); }
    public RecallLoadQueue(Budget budget) { this.budget = budget; }

    public boolean enqueue(RecallRequestKey key, Chunk chunk, Clock now) {
        Entry entry = entries.get(key);
        if (entry != null && entry.inWaiting) return true;
        OwnerState ownerState = owners.get(key.owner());
        if (ownerState != null && ownerState.queuedCount >= budget.queuedPerOwner) return false;
        if (ownerState == null) {
            ownerState = new OwnerState(key.owner());
            owners.put(key.owner(), ownerState);
        }
        if (entry == null) {
            entry = new Entry(key, now);
            entries.put(key, entry);
        }
        entry.chunk = chunk;
        entry.enqueueSeq = ++enqueueSeq;
        entry.inWaiting = true;
        linkWaiting(entry);
        boolean wasEmpty = ownerState.queuedCount == 0;
        ownerState.enqueue(entry);
        if (wasEmpty) {
            ownerState.queuedOwnersIndex = queuedOwners.size();
            queuedOwners.add(ownerState);
        }
        return true;
    }

    private void linkWaiting(Entry entry) {
        entry.waitPrev = waitTail;
        entry.waitNext = null;
        if (waitTail != null) waitTail.waitNext = entry;
        else waitHead = entry;
        waitTail = entry;
        waitSize++;
    }

    private void unlinkWaiting(Entry entry) {
        Entry prev = entry.waitPrev;
        Entry next = entry.waitNext;
        if (prev != null) prev.waitNext = next;
        else waitHead = next;
        if (next != null) next.waitPrev = prev;
        else waitTail = prev;
        entry.waitPrev = null;
        entry.waitNext = null;
        entry.inWaiting = false;
        waitSize--;
    }

    private void removeQueuedOwner(OwnerState ownerState) {
        int idx = ownerState.queuedOwnersIndex;
        if (idx < 0) return;
        int lastIdx = queuedOwners.size() - 1;
        if (idx != lastIdx) {
            OwnerState moved = queuedOwners.get(lastIdx);
            queuedOwners.set(idx, moved);
            moved.queuedOwnersIndex = idx;
        }
        queuedOwners.remove(lastIdx);
        ownerState.queuedOwnersIndex = -1;
    }

    /** One FIFO request per owner per round; sharing a lease does not extend its original budget. */
    public void promote(Clock now) {
        int ownerCount = queuedOwners.size();
        if (ownerCount == 0) return;
        if (ownerCount > 1) {
            queuedOwners.sort(BY_HEAD_SEQ);
            for (int i = 0; i < ownerCount; i++) {
                queuedOwners.get(i).queuedOwnersIndex = i;
            }
        }
        OwnerState[] active = queuedOwners.toArray(new OwnerState[ownerCount]);
        int start = Math.floorMod(nextOwner++, ownerCount);
        boolean progress;
        do {
            progress = false;
            for (int i = 0; i < ownerCount; i++) {
                OwnerState ownerState = active[(start + i) % ownerCount];
                Entry entry = ownerState.queuedHead;
                if (entry == null) continue;
                if (deadlineEntry(entry, now) != Result.WAIT) continue;
                Chunk chunk = entry.chunk;
                LeaseSlot slot = leases.get(chunk);
                if (slot != null && now.elapsed(slot.lease.started, budget)) continue;
                MutableInt existingCount = ownerState.activeChunkCounts.get(chunk);
                boolean alreadyParticipates = existingCount != null;
                if (!alreadyParticipates && ownerState.activeChunkCounts.size() >= budget.perOwner) continue;
                if (slot == null) {
                    if (leases.size() >= budget.global) continue;
                    slot = new LeaseSlot(new Lease(++generation, chunk, now));
                    leases.put(chunk, slot);
                } else {
                    slot.refCount++;
                }
                entry.lease = slot;
                if (existingCount == null) {
                    ownerState.activeChunkCounts.put(chunk, new MutableInt());
                } else {
                    existingCount.value++;
                }
                ownerState.unlinkQueued(entry);
                if (ownerState.queuedCount == 0) {
                    removeQueuedOwner(ownerState);
                }
                if (entry.firstLoad == null) entry.firstLoad = now;
                progress = true;
            }
        } while (progress);
    }

    public Result deadline(RecallRequestKey key, Clock now) {
        Entry entry = entries.get(key);
        return entry == null ? Result.WAIT : deadlineEntry(entry, now);
    }

    private Result deadlineEntry(Entry entry, Clock now) {
        LeaseSlot slot = entry.lease;
        if (entry.firstLoad != null && now.elapsed(entry.firstLoad, budget)
                || slot != null && now.elapsed(slot.lease.started, budget)) {
            return Result.LOAD_BUDGET_EXCEEDED;
        }
        return slot == null && now.elapsed(entry.queuedAt, budget) ? Result.QUEUE_BUDGET_EXCEEDED : Result.WAIT;
    }

    /** Expiry is tested before registration, including at the exact deadline. */
    public Result observe(RecallRequestKey key, Observation observed, Clock now) {
        Entry entry = entries.get(key);
        if (entry == null || !entry.inWaiting) return Result.CANCELLED;
        Result result = deadlineEntry(entry, now);
        if (result == Result.WAIT) {
            result = switch (observed) {
                case REGISTERED -> Result.REGISTERED;
                case ENTITIES_LOADED_WITHOUT_SHIP -> entry.lease != null ? Result.ABSENT_AFTER_LOAD : Result.WAIT;
                case PENDING -> Result.WAIT;
            };
        }
        if (result != Result.WAIT) releaseEntry(entry);
        return result;
    }

    /** Keeps cumulative clocks for a still-live roster entry that has become indexed. */
    public void release(RecallRequestKey key) {
        Entry entry = entries.get(key);
        if (entry != null && entry.inWaiting) {
            releaseEntry(entry);
        }
    }

    private void releaseEntry(Entry entry) {
        unlinkWaiting(entry);
        OwnerState ownerState = owners.get(entry.key.owner());
        LeaseSlot slot = entry.lease;
        entry.lease = null;
        if (slot != null) {
            if (--slot.refCount <= 0) {
                leases.remove(slot.lease.chunk, slot);
            }
            if (ownerState != null) {
                MutableInt ownerCount = ownerState.activeChunkCounts.get(slot.lease.chunk);
                if (ownerCount != null && --ownerCount.value <= 0) {
                    ownerState.activeChunkCounts.remove(slot.lease.chunk);
                }
            }
        } else if (ownerState != null) {
            ownerState.unlinkQueued(entry);
            if (ownerState.queuedCount == 0) {
                removeQueuedOwner(ownerState);
            }
        }
        if (ownerState != null && ownerState.queuedCount == 0 && ownerState.activeChunkCounts.isEmpty()) {
            owners.remove(ownerState.owner);
        }
    }

    public void forget(RecallRequestKey key) {
        Entry entry = entries.remove(key);
        if (entry != null && entry.inWaiting) {
            releaseEntry(entry);
        }
    }

    public Optional<View> view(RecallRequestKey key) {
        Entry entry = entries.get(key);
        if (entry == null || !entry.inWaiting) return Optional.empty();
        return Optional.of(new View(entry.lease != null ? Phase.LOADING : Phase.QUEUED,
                entry.chunk, entry.queuedAt, Optional.ofNullable(entry.firstLoad)));
    }

    public List<RecallRequestKey> pending() {
        if (waitSize == 0) return List.of();
        RecallRequestKey[] keys = new RecallRequestKey[waitSize];
        int i = 0;
        for (Entry cur = waitHead; cur != null; cur = cur.waitNext) {
            keys[i++] = cur.key;
        }
        return List.of(keys);
    }

    public List<Lease> leases() {
        if (leases.isEmpty()) return List.of();
        Lease[] arr = new Lease[leases.size()];
        int i = 0;
        for (LeaseSlot slot : leases.values()) {
            arr[i++] = slot.lease;
        }
        return List.of(arr);
    }

    public int ownerLeases(UUID owner) {
        OwnerState ownerState = owners.get(owner);
        return ownerState == null ? 0 : ownerState.activeChunkCounts.size();
    }
}
