package com.lulan.shincolle.ai.domain;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Pure target eligibility, priority, canonical-ordering, and selection pipeline. */
public final class TargetCandidateSelector {
    private static final int RANDOM_POOL_SIZE = 3;
    private static final Comparator<TargetCandidate> DISTANCE_THEN_HANDLE = (a, b) -> {
        int dist = Double.compare(a.distanceSquared(), b.distanceSquared());
        return dist != 0 ? dist : a.handle().compareTo(b.handle());
    };

    private TargetCandidateSelector() {
    }

    /** Held authority may select only a newly observed, eligible anti-air target. */
    public static TargetState selectAutomatic(
            long observedAtTick,
            TargetHandle source,
            List<TargetCandidate> candidates,
            TargetPredicateKind kind,
            TargetPredicatePolicy policy,
            Optional<TargetLock> currentLock,
            AiRandom boundedIndexSource) {
        return selectInternal(observedAtTick, source, candidates, kind, policy,
                currentLock.isPresent(), boundedIndexSource, TargetSelectionProfiler.NONE);
    }

    public static TargetState select(
            long observedAtTick,
            TargetHandle source,
            List<TargetCandidate> candidates,
            TargetPredicateKind kind,
            TargetPredicatePolicy policy,
            AiRandom boundedIndexSource) {
        return selectInternal(observedAtTick, source, candidates, kind, policy,
                false, boundedIndexSource, TargetSelectionProfiler.NONE);
    }

    public static TargetState select(
            long observedAtTick,
            TargetHandle source,
            List<TargetCandidate> candidates,
            TargetPredicateKind kind,
            TargetPredicatePolicy policy,
            AiRandom boundedIndexSource,
            TargetSelectionProfiler profiler) {
        return selectInternal(observedAtTick, source, candidates, kind, policy,
                false, boundedIndexSource, profiler);
    }

    private static TargetState selectInternal(
            long observedAtTick,
            TargetHandle source,
            List<TargetCandidate> candidates,
            TargetPredicateKind kind,
            TargetPredicatePolicy policy,
            boolean antiAirOnly,
            AiRandom boundedIndexSource,
            TargetSelectionProfiler profiler) {
        if (observedAtTick < 0L) {
            throw new IllegalArgumentException("Observed tick must be non-negative");
        }
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(candidates, "candidates");
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(policy, "policy");
        Objects.requireNonNull(boundedIndexSource, "boundedIndexSource");
        Objects.requireNonNull(profiler, "profiler");

        int total = candidates.size();
        if (total == 0) {
            profiler.recordSelection(0, 0);
            return TargetState.empty(observedAtTick, source);
        }

        DimensionKey sourceDim = source.dimension();
        TargetCandidate[] eligible = new TargetCandidate[total];
        boolean singleTierMode = antiAirOnly || kind != TargetPredicateKind.FRIENDLY_AUTOMATIC;
        byte[] tiers = singleTierMode ? null : new byte[total];
        int count = 0;
        int c0 = 0, c1 = 0, c2 = 0, c3 = 0;

        for (int i = 0; i < total; i++) {
            TargetCandidate candidate = Objects.requireNonNull(candidates.get(i), "candidate");
            TargetHandle handle = candidate.handle();
            if (!handle.equals(source)
                    && handle.dimension().equals(sourceDim)
                    && TargetEligibilityEvaluator.test(kind, candidate.observation(), policy)) {
                if (singleTierMode) {
                    if (antiAirOnly
                            && TargetPriorityClassifier.classify(kind, candidate.observation(), policy)
                                    != TargetPriorityTier.ANTI_AIR) {
                        continue;
                    }
                    eligible[count++] = candidate;
                } else {
                    int ordinal = TargetPriorityClassifier.classify(kind, candidate.observation(), policy).ordinal();
                    eligible[count] = candidate;
                    tiers[count] = (byte) ordinal;
                    count++;
                    switch (ordinal) {
                        case 0 -> c0++;
                        case 1 -> c1++;
                        case 2 -> c2++;
                        default -> c3++;
                    }
                }
            }
        }

        profiler.recordSelection(total, count);
        if (count == 0) {
            return TargetState.empty(observedAtTick, source);
        }

        TargetCandidate[] ordered;
        int highestTierSize;
        if (singleTierMode || c0 == count || c1 == count || c2 == count || c3 == count) {
            ordered = count == total ? eligible : Arrays.copyOf(eligible, count);
            sortRange(ordered, 0, count);
            highestTierSize = count;
        } else {
            int o0 = 0;
            int o1 = c0;
            int o2 = o1 + c1;
            int o3 = o2 + c2;
            int w0 = o0, w1 = o1, w2 = o2, w3 = o3;
            ordered = new TargetCandidate[count];
            for (int i = 0; i < count; i++) {
                switch (tiers[i]) {
                    case 0 -> ordered[w0++] = eligible[i];
                    case 1 -> ordered[w1++] = eligible[i];
                    case 2 -> ordered[w2++] = eligible[i];
                    default -> ordered[w3++] = eligible[i];
                }
            }
            if (c0 > 1) sortRange(ordered, o0, o0 + c0);
            if (c1 > 1) sortRange(ordered, o1, o1 + c1);
            if (c2 > 1) sortRange(ordered, o2, o2 + c2);
            if (c3 > 1) sortRange(ordered, o3, o3 + c3);
            highestTierSize = c0 > 0 ? c0 : (c1 > 0 ? c1 : (c2 > 0 ? c2 : c3));
        }

        int selectedIndex = 0;
        if (highestTierSize > 2) {
            selectedIndex = boundedIndexSource.nextBoundedInt(RANDOM_POOL_SIZE);
            if (selectedIndex < 0 || selectedIndex >= RANDOM_POOL_SIZE) {
                throw new IllegalArgumentException("Bounded index source returned an invalid index");
            }
        }

        return TargetState.ofValidated(observedAtTick, source, ordered, ordered[selectedIndex].handle());
    }

    private static void sortRange(TargetCandidate[] arr, int from, int to) {
        if (to - from > 1) {
            Arrays.sort(arr, from, to, DISTANCE_THEN_HANDLE);
        }
    }
}
