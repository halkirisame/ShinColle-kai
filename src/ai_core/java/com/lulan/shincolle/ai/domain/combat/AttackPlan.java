package com.lulan.shincolle.ai.domain.combat;

import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * What to fire this tick and how each attack goal moves.
 *
 * @param fire         the weapons to fire now
 * @param airLaunchDue an aircraft launch was due this tick, which flips the next kind even if none launched
 * @param airHeavy     the kind due, meaningful only while a launch is due
 * @param cannon       the range goal's movement
 * @param carrier      the carrier goal's movement
 * @param melee        the melee goal's movement
 * @param holds        for every carried weapon that does not fire while engaging, why
 */
public record AttackPlan(Set<WeaponChannel> fire, boolean airLaunchDue, boolean airHeavy,
                         CombatMovementDirective cannon, CombatMovementDirective carrier,
                         CombatMovementDirective melee, Map<WeaponChannel, Set<AttackHoldReason>> holds) {
    public static final AttackPlan HOLD = new AttackPlan(Set.of(), false, false,
            CombatMovementDirective.NONE, CombatMovementDirective.NONE, CombatMovementDirective.NONE, Map.of());

    public AttackPlan {
        if (!fire.isEmpty() && !(fire instanceof ImmutableChannelSet)) {
            fire = Set.copyOf(EnumSet.copyOf(fire));
        } else if (fire.isEmpty()) {
            fire = Set.of();
        }
        Objects.requireNonNull(cannon, "cannon");
        Objects.requireNonNull(carrier, "carrier");
        Objects.requireNonNull(melee, "melee");
        if (!holds.isEmpty() && !(holds instanceof ChannelHoldsMap)) {
            EnumMap<WeaponChannel, Set<AttackHoldReason>> copy = new EnumMap<>(WeaponChannel.class);
            holds.forEach((channel, reasons) -> copy.put(channel, Set.copyOf(reasons)));
            holds = Map.copyOf(copy);
        } else if (holds.isEmpty()) {
            holds = Map.of();
        }
    }

    static AttackPlan ofResolved(Set<WeaponChannel> fire, boolean airLaunchDue, boolean airHeavy,
                                 CombatMovementDirective cannon, CombatMovementDirective carrier,
                                 CombatMovementDirective melee,
                                 Set<AttackHoldReason> lightHold, Set<AttackHoldReason> heavyHold,
                                 Set<AttackHoldReason> airHold, Set<AttackHoldReason> meleeHold) {
        Map<WeaponChannel, Set<AttackHoldReason>> holds =
                (lightHold == null && heavyHold == null && airHold == null && meleeHold == null)
                        ? Map.of()
                        : new ChannelHoldsMap(lightHold, heavyHold, airHold, meleeHold);
        return new AttackPlan(fire, airLaunchDue, airHeavy, cannon, carrier, melee, holds);
    }

    static final class ImmutableChannelSet extends java.util.AbstractSet<WeaponChannel> {
        private static final WeaponChannel[] CHANNELS = WeaponChannel.values();
        private final int mask;
        private final int size;
        private final Set<WeaponChannel> backing;

        ImmutableChannelSet(int mask) {
            this.mask = mask;
            this.size = Integer.bitCount(mask);
            EnumSet<WeaponChannel> set = EnumSet.noneOf(WeaponChannel.class);
            for (int i = 0; i < CHANNELS.length; i++) {
                if ((mask & (1 << i)) != 0) set.add(CHANNELS[i]);
            }
            this.backing = Set.copyOf(set);
        }

        @Override
        public boolean contains(Object o) {
            return o instanceof WeaponChannel ch && (this.mask & (1 << ch.ordinal())) != 0;
        }

        @Override
        public int size() {
            return this.size;
        }

        @Override
        public java.util.Iterator<WeaponChannel> iterator() {
            return this.backing.iterator();
        }
    }

    private static final class ChannelHoldsMap extends AbstractMap<WeaponChannel, Set<AttackHoldReason>> {
        private final Set<AttackHoldReason> light;
        private final Set<AttackHoldReason> heavy;
        private final Set<AttackHoldReason> air;
        private final Set<AttackHoldReason> melee;
        private final int size;
        private Set<Entry<WeaponChannel, Set<AttackHoldReason>>> entrySetCache;

        private ChannelHoldsMap(Set<AttackHoldReason> light, Set<AttackHoldReason> heavy,
                                Set<AttackHoldReason> air, Set<AttackHoldReason> melee) {
            this.light = light;
            this.heavy = heavy;
            this.air = air;
            this.melee = melee;
            this.size = (light != null ? 1 : 0) + (heavy != null ? 1 : 0)
                    + (air != null ? 1 : 0) + (melee != null ? 1 : 0);
        }

        @Override
        public Set<AttackHoldReason> get(Object key) {
            if (!(key instanceof WeaponChannel ch)) return null;
            return switch (ch) {
                case LIGHT -> this.light;
                case HEAVY -> this.heavy;
                case AIR -> this.air;
                case MELEE -> this.melee;
            };
        }

        @Override
        public boolean containsKey(Object key) {
            return get(key) != null;
        }

        @Override
        public int size() {
            return this.size;
        }

        @Override
        public Set<Entry<WeaponChannel, Set<AttackHoldReason>>> entrySet() {
            Set<Entry<WeaponChannel, Set<AttackHoldReason>>> cached = this.entrySetCache;
            if (cached == null) {
                List<Entry<WeaponChannel, Set<AttackHoldReason>>> entries = new ArrayList<>(this.size);
                if (this.light != null) entries.add(Map.entry(WeaponChannel.LIGHT, this.light));
                if (this.heavy != null) entries.add(Map.entry(WeaponChannel.HEAVY, this.heavy));
                if (this.air != null) entries.add(Map.entry(WeaponChannel.AIR, this.air));
                if (this.melee != null) entries.add(Map.entry(WeaponChannel.MELEE, this.melee));
                cached = Set.copyOf(entries);
                this.entrySetCache = cached;
            }
            return cached;
        }
    }
}
