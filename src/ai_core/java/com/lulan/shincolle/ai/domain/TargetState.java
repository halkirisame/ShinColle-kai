package com.lulan.shincolle.ai.domain;

import java.util.AbstractList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.RandomAccess;

/** Tick-derived shadow result; this is not combat-target authority. */
public record TargetState(
        long observedAtTick,
        TargetHandle source,
        List<TargetCandidate> orderedEligibleCandidates,
        Optional<TargetHandle> selectedTarget) {

    public TargetState {
        if (observedAtTick < 0L) {
            throw new IllegalArgumentException("Observed tick must be non-negative");
        }
        Objects.requireNonNull(source, "source");
        selectedTarget = Objects.requireNonNull(selectedTarget, "selectedTarget");
        if (!(orderedEligibleCandidates instanceof ValidatedCandidates validated
                && validated.matches(source, selectedTarget.orElse(null)))) {
            orderedEligibleCandidates = List.copyOf(
                    Objects.requireNonNull(orderedEligibleCandidates, "orderedEligibleCandidates"));
            TargetHandle selected = selectedTarget.orElse(null);
            DimensionKey sourceDim = source.dimension();
            boolean foundSelected = selected == null;
            for (int i = 0, size = orderedEligibleCandidates.size(); i < size; i++) {
                TargetHandle handle = orderedEligibleCandidates.get(i).handle();
                if (handle.equals(source) || !handle.dimension().equals(sourceDim)) {
                    throw new IllegalArgumentException(
                            "Eligible candidates must exclude the source and stay in the source dimension");
                }
                if (!foundSelected && handle.equals(selected)) {
                    foundSelected = true;
                }
            }
            if (!foundSelected) {
                throw new IllegalArgumentException("Selected target must be an eligible candidate");
            }
        }
    }

    static TargetState ofValidated(long observedAtTick, TargetHandle source,
                                   TargetCandidate[] ownedOrdered, TargetHandle selected) {
        return new TargetState(observedAtTick, source,
                new ValidatedCandidates(ownedOrdered, source, selected), Optional.of(selected));
    }

    public static TargetState empty(long observedAtTick, TargetHandle source) {
        return new TargetState(observedAtTick, source, List.of(), Optional.empty());
    }

    public Optional<TargetCandidate> selectedCandidate() {
        TargetHandle selected = this.selectedTarget.orElse(null);
        if (selected == null) {
            return Optional.empty();
        }
        for (int i = 0, size = this.orderedEligibleCandidates.size(); i < size; i++) {
            TargetCandidate candidate = this.orderedEligibleCandidates.get(i);
            if (candidate.handle().equals(selected)) {
                return Optional.of(candidate);
            }
        }
        return Optional.empty();
    }

    private static final class ValidatedCandidates extends AbstractList<TargetCandidate> implements RandomAccess {
        private final TargetCandidate[] items;
        private final TargetHandle boundSource;
        private final TargetHandle boundSelected;

        private ValidatedCandidates(TargetCandidate[] items, TargetHandle boundSource, TargetHandle boundSelected) {
            this.items = items;
            this.boundSource = boundSource;
            this.boundSelected = boundSelected;
        }

        private boolean matches(TargetHandle source, TargetHandle selected) {
            return this.boundSource == source && this.boundSelected == selected;
        }

        @Override
        public TargetCandidate get(int index) {
            return this.items[index];
        }

        @Override
        public int size() {
            return this.items.length;
        }
    }
}
