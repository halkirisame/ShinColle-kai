package com.lulan.shincolle.ai.domain.combat;

import com.lulan.shincolle.ai.domain.TargetHandle;

import java.util.AbstractMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * The one attack timer of a host. Times are the host's tick count.
 *
 * @param readyAt      per weapon, the first tick it may fire again
 * @param nextAirHeavy the next aircraft launch is heavy, while both kinds are in use
 * @param aimTarget    the target being aimed at; empty while holding fire
 * @param aimTicks     consecutive ticks the aim target has been in sight
 * @param engagedAt    the tick the aim target was taken
 * @param cannonsIdle  the cannons could not aim on the last tick (the range goal could not run), so the aim
 *                     restarts when they can
 */
public record CombatTimingState(Map<WeaponChannel, Integer> readyAt, boolean nextAirHeavy,
                                Optional<TargetHandle> aimTarget, int aimTicks, int engagedAt,
                                boolean cannonsIdle) {
    public CombatTimingState {
        Objects.requireNonNull(aimTarget, "aimTarget");
        if (!(readyAt instanceof ChannelReadyMap)) {
            int light = requireChannel(readyAt, WeaponChannel.LIGHT);
            int heavy = requireChannel(readyAt, WeaponChannel.HEAVY);
            int air = requireChannel(readyAt, WeaponChannel.AIR);
            int melee = requireChannel(readyAt, WeaponChannel.MELEE);
            readyAt = new ChannelReadyMap(light, heavy, air, melee);
        }
    }

    static CombatTimingState of(int light, int heavy, int air, int melee, boolean nextAirHeavy,
                                Optional<TargetHandle> aimTarget, int aimTicks, int engagedAt,
                                boolean cannonsIdle) {
        return new CombatTimingState(new ChannelReadyMap(light, heavy, air, melee),
                nextAirHeavy, aimTarget, aimTicks, engagedAt, cannonsIdle);
    }

    private static int requireChannel(Map<WeaponChannel, Integer> map, WeaponChannel channel) {
        Integer value = map.get(channel);
        if (value == null) {
            throw new IllegalArgumentException("no readyAt for " + channel);
        }
        return value;
    }

    public int readyAt(WeaponChannel channel) {
        return ((ChannelReadyMap) this.readyAt).getInt(channel);
    }

    CombatTimingState withReady(WeaponChannel channel, int tick) {
        ChannelReadyMap current = (ChannelReadyMap) this.readyAt;
        int l = channel == WeaponChannel.LIGHT ? tick : current.light;
        int h = channel == WeaponChannel.HEAVY ? tick : current.heavy;
        int a = channel == WeaponChannel.AIR ? tick : current.air;
        int m = channel == WeaponChannel.MELEE ? tick : current.melee;
        return new CombatTimingState(new ChannelReadyMap(l, h, a, m), this.nextAirHeavy, this.aimTarget,
                this.aimTicks, this.engagedAt, this.cannonsIdle);
    }

    static final class ChannelReadyMap extends AbstractMap<WeaponChannel, Integer> {
        final int light;
        final int heavy;
        final int air;
        final int melee;
        private Set<Entry<WeaponChannel, Integer>> entrySetCache;

        ChannelReadyMap(int light, int heavy, int air, int melee) {
            this.light = light;
            this.heavy = heavy;
            this.air = air;
            this.melee = melee;
        }

        int getInt(WeaponChannel channel) {
            return switch (channel) {
                case LIGHT -> this.light;
                case HEAVY -> this.heavy;
                case AIR -> this.air;
                case MELEE -> this.melee;
            };
        }

        @Override
        public Integer get(Object key) {
            return key instanceof WeaponChannel channel ? getInt(channel) : null;
        }

        @Override
        public boolean containsKey(Object key) {
            return key instanceof WeaponChannel;
        }

        @Override
        public int size() {
            return 4;
        }

        @Override
        public Set<Entry<WeaponChannel, Integer>> entrySet() {
            Set<Entry<WeaponChannel, Integer>> cached = this.entrySetCache;
            if (cached == null) {
                cached = Set.of(
                        Map.entry(WeaponChannel.LIGHT, this.light),
                        Map.entry(WeaponChannel.HEAVY, this.heavy),
                        Map.entry(WeaponChannel.AIR, this.air),
                        Map.entry(WeaponChannel.MELEE, this.melee));
                this.entrySetCache = cached;
            }
            return cached;
        }
    }
}
