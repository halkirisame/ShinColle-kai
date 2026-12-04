package com.lulan.shincolle.ai.domain.combat;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Pure transitions of a host's attack timer. */
public final class CombatTimingReducer {
    /** The delays a fresh attack goal started with. */
    static final int INITIAL_LIGHT = 20;
    static final int INITIAL_HEAVY = 40;
    static final int INITIAL_AIR = 20;
    static final int INITIAL_MELEE = 20;
    /** What a stuck reset sets the delays back to. */
    static final int STUCK_RESET_DELAY = 20;

    private CombatTimingReducer() { }

    private static int saturatingAdd(int base, long delta) {
        long sum = (long) base + delta;
        if (sum > Integer.MAX_VALUE) return Integer.MAX_VALUE;
        if (sum < Integer.MIN_VALUE) return Integer.MIN_VALUE;
        return (int) sum;
    }

    /** Continuous skills pause the ordinary weapon intervals rather than letting them expire. */
    public static CombatTimingState pauseForSkill(CombatTimingState state) {
        return CombatTimingState.of(
                saturatingAdd(state.readyAt(WeaponChannel.LIGHT), 1L),
                saturatingAdd(state.readyAt(WeaponChannel.HEAVY), 1L),
                saturatingAdd(state.readyAt(WeaponChannel.AIR), 1L),
                saturatingAdd(state.readyAt(WeaponChannel.MELEE), 1L),
                state.nextAirHeavy(), state.aimTarget(), state.aimTicks(),
                saturatingAdd(state.engagedAt(), 1L), state.cannonsIdle());
    }

    /**
     * The timer of a host that starts to engage now, as a fresh attack goal starting now: a goal
     * counted its start tick as the first tick of a delay, so a delay set on start ends one tick
     * earlier than the same delay set after a shot. The first aircraft launch is heavy, as the
     * carrier goal's launch type started false.
     */
    public static CombatTimingState initial(int now) {
        return CombatTimingState.of(
                onStart(now, INITIAL_LIGHT),
                onStart(now, INITIAL_HEAVY),
                onStart(now, INITIAL_AIR),
                onStart(now, INITIAL_MELEE),
                true, Optional.empty(), 0, now, false);
    }

    private static int onStart(int now, long delay) {
        return saturatingAdd(now, delay - 1L);
    }

    /**
     * Holding fire drops the aim. Engaging a new target restarts the aim and, as the range goal's
     * start did, keeps the cannons from firing before one (light) or two (heavy) aim times.
     */
    public static CombatTimingState onIntent(CombatTimingState s, CombatIntent intent, int now, int aimTime) {
        if (!(intent instanceof CombatIntent.Engage engage)) return dropAim(s);
        if (s.aimTarget().isPresent() && s.aimTarget().get().equals(engage.target())) return s;
        return new CombatTimingState(aimFloors(s, now, aimTime), s.nextAirHeavy(), Optional.of(engage.target()), 0, now,
                s.cannonsIdle());
    }

    /** The range goal's start: the cannons wait at least one (light) or two (heavy) aim times. */
    private static Map<WeaponChannel, Integer> aimFloors(CombatTimingState s, int now, int aimTime) {
        int light = Math.max(s.readyAt(WeaponChannel.LIGHT), onStart(now, aimTime));
        int heavy = Math.max(s.readyAt(WeaponChannel.HEAVY), onStart(now, (long) aimTime * 2L));
        return new CombatTimingState.ChannelReadyMap(light, heavy,
                s.readyAt(WeaponChannel.AIR), s.readyAt(WeaponChannel.MELEE));
    }

    /**
     * Whether the cannons may aim: the range goal could run, as the host carries a cannon, one of them
     * may fire (type, use flag and ammunition) and the crane is not loading.
     */
    public static boolean cannonsCanAim(CombatLoadout loadout, WeaponReadiness r) {
        return (loadout.has(WeaponChannel.LIGHT) || loadout.has(WeaponChannel.HEAVY)) && r.cannonsEnabled() && !r.crane();
    }

    /**
     * The cannons aim only while they may, as the range goal counted sight only while it ran. While they
     * may not, the aim stays at zero; on the tick they may again, the aim restarts under the floors the
     * goal's start set, and the sight of that tick counts.
     */
    public static CombatTimingState onCannonSight(CombatTimingState s, boolean canAim, boolean onSight, int now,
                                                  int aimTime) {
        if (!canAim) {
            if (s.cannonsIdle() && s.aimTicks() == 0) return s;
            return new CombatTimingState(s.readyAt(), s.nextAirHeavy(), s.aimTarget(), 0, s.engagedAt(), true);
        }
        CombatTimingState t = !s.cannonsIdle() ? s
                : new CombatTimingState(aimFloors(s, now, aimTime), s.nextAirHeavy(), s.aimTarget(), 0, s.engagedAt(),
                        false);
        return onSight(t, onSight);
    }

    public static CombatTimingState dropAim(CombatTimingState s) {
        if (s.aimTarget().isEmpty() && s.aimTicks() == 0) return s;
        return new CombatTimingState(s.readyAt(), s.nextAirHeavy(), Optional.empty(), 0, s.engagedAt(), s.cannonsIdle());
    }

    public static CombatTimingState onSight(CombatTimingState s, boolean onSight) {
        int aim = onSight ? saturatingAdd(s.aimTicks(), 1L) : 0;
        if (aim == s.aimTicks()) return s;
        return new CombatTimingState(s.readyAt(), s.nextAirHeavy(), s.aimTarget(), aim, s.engagedAt(), s.cannonsIdle());
    }

    public static CombatTimingState onFired(CombatTimingState s, WeaponChannel channel, int delay, int now) {
        return s.withReady(channel, saturatingAdd(now, delay));
    }

    /** An aircraft launch was due; the next one is the other kind, whether this one launched or not. */
    public static CombatTimingState onAirLaunchDue(CombatTimingState s, boolean heavy) {
        return new CombatTimingState(s.readyAt(), !heavy, s.aimTarget(), s.aimTicks(), s.engagedAt(), s.cannonsIdle());
    }

    /** Whether every one of the weapons has waited past its ready tick for more than the threshold. */
    public static boolean stuck(CombatTimingState s, Set<WeaponChannel> channels, int now, int threshold) {
        for (WeaponChannel channel : channels) {
            long waited = (long) now - (long) Math.max(s.readyAt(channel), s.engagedAt());
            if (waited <= (long) threshold) return false;
        }
        return !channels.isEmpty();
    }

    /**
     * Sets the weapons back to a short delay. Resetting the cannons also drops the aim, as the
     * range goal's stop cleared its sight time; the goal was not restarted, so no aim floor applies.
     */
    public static CombatTimingState onStuckReset(CombatTimingState s, Set<WeaponChannel> channels, int now) {
        if (channels.isEmpty()) return s;
        int resetTick = saturatingAdd(now, STUCK_RESET_DELAY);
        boolean resetLight = channels.contains(WeaponChannel.LIGHT);
        boolean resetHeavy = channels.contains(WeaponChannel.HEAVY);
        boolean resetAir = channels.contains(WeaponChannel.AIR);
        boolean resetMelee = channels.contains(WeaponChannel.MELEE);
        int l = resetLight ? resetTick : s.readyAt(WeaponChannel.LIGHT);
        int h = resetHeavy ? resetTick : s.readyAt(WeaponChannel.HEAVY);
        int a = resetAir ? resetTick : s.readyAt(WeaponChannel.AIR);
        int m = resetMelee ? resetTick : s.readyAt(WeaponChannel.MELEE);
        boolean cannons = resetLight || resetHeavy;
        return CombatTimingState.of(l, h, a, m, s.nextAirHeavy(), s.aimTarget(),
                cannons ? 0 : s.aimTicks(), s.engagedAt(), s.cannonsIdle());
    }
}
