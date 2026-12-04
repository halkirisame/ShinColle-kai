package com.lulan.shincolle.ai.domain.combat;

import java.util.EnumSet;
import java.util.Set;

/**
 * Chooses the weapons to fire and each attack goal's movement. Each weapon keeps the conditions
 * of the goal that fired it: the range goal (light, heavy), the carrier goal (aircraft) and the
 * melee goal.
 */
public final class CombatDecision {
    private static final AttackHoldReason[] HOLD_REASONS = AttackHoldReason.values();
    @SuppressWarnings("unchecked")
    private static final Set<AttackHoldReason>[] HOLD_CACHE = new Set[1 << HOLD_REASONS.length];
    @SuppressWarnings("unchecked")
    private static final Set<WeaponChannel>[] FIRE_CACHE = buildFireCache();

    private static final int H_NOT_IN_LOADOUT = 1 << AttackHoldReason.NOT_IN_LOADOUT.ordinal();
    private static final int H_NOT_ENABLED = 1 << AttackHoldReason.NOT_ENABLED.ordinal();
    private static final int H_NO_AMMO = 1 << AttackHoldReason.NO_AMMO.ordinal();
    private static final int H_BUSY = 1 << AttackHoldReason.BUSY.ordinal();
    private static final int H_CRANE = 1 << AttackHoldReason.CRANE.ordinal();
    private static final int H_NOT_READY = 1 << AttackHoldReason.NOT_READY.ordinal();
    private static final int H_NOT_AIMED = 1 << AttackHoldReason.NOT_AIMED.ordinal();
    private static final int H_OUT_OF_RANGE = 1 << AttackHoldReason.OUT_OF_RANGE.ordinal();
    private static final int H_NO_LINE_OF_SIGHT = 1 << AttackHoldReason.NO_LINE_OF_SIGHT.ordinal();
    private static final int H_PASSENGER = 1 << AttackHoldReason.PASSENGER.ordinal();

    private static final int CH_LIGHT = 1 << WeaponChannel.LIGHT.ordinal();
    private static final int CH_HEAVY = 1 << WeaponChannel.HEAVY.ordinal();
    private static final int CH_AIR = 1 << WeaponChannel.AIR.ordinal();
    private static final int CH_MELEE = 1 << WeaponChannel.MELEE.ordinal();

    static {
        HOLD_CACHE[0] = Set.of();
        HOLD_CACHE[H_NOT_IN_LOADOUT] = Set.of(AttackHoldReason.NOT_IN_LOADOUT);
    }

    private CombatDecision() { }

    @SuppressWarnings("unchecked")
    private static Set<WeaponChannel>[] buildFireCache() {
        Set<WeaponChannel>[] cache = new Set[16];
        cache[0] = Set.of();
        for (int mask = 1; mask < 16; mask++) {
            cache[mask] = new AttackPlan.ImmutableChannelSet(mask);
        }
        return cache;
    }

    private static Set<AttackHoldReason> holdSet(int mask) {
        Set<AttackHoldReason> cached = HOLD_CACHE[mask];
        if (cached != null) return cached;
        EnumSet<AttackHoldReason> set = EnumSet.noneOf(AttackHoldReason.class);
        int bits = mask;
        while (bits != 0) {
            int bit = Integer.numberOfTrailingZeros(bits);
            set.add(HOLD_REASONS[bit]);
            bits &= bits - 1;
        }
        Set<AttackHoldReason> created = Set.copyOf(set);
        HOLD_CACHE[mask] = created;
        return created;
    }

    public static AttackPlan decide(CombatContext ctx) {
        if (!(ctx.intent() instanceof CombatIntent.Engage)) return AttackPlan.HOLD;
        WeaponReadiness r = ctx.readiness();
        CombatTimingState t = ctx.timing();
        CombatLoadout loadout = ctx.loadout();
        int fireMask = 0;

        boolean inRange = ctx.distanceSq() <= ctx.rangeSq();
        boolean onSight = ctx.onSight();
        int now = ctx.now();
        int aimTime = ctx.aimTime();
        int sharedCannonMask = (r.crane() ? H_CRANE : 0)
                | (!onSight ? H_NO_LINE_OF_SIGHT : 0)
                | (!inRange ? H_OUT_OF_RANGE : 0)
                | (t.aimTicks() < aimTime ? H_NOT_AIMED : 0);

        int lightHoldMask = cannonMask(loadout, r, t, WeaponChannel.LIGHT,
                r.useLight(), r.hasAmmoLight(), sharedCannonMask, now);
        Set<AttackHoldReason> lightHold = null;
        if (lightHoldMask == 0) fireMask |= CH_LIGHT;
        else lightHold = holdSet(lightHoldMask);

        int heavyHoldMask = cannonMask(loadout, r, t, WeaponChannel.HEAVY,
                r.useHeavy(), r.hasAmmoHeavy(), sharedCannonMask, now);
        Set<AttackHoldReason> heavyHold = null;
        if (heavyHoldMask == 0) fireMask |= CH_HEAVY;
        else heavyHold = holdSet(heavyHoldMask);

        boolean airLaunchDue = false;
        boolean airHeavy = false;
        Set<AttackHoldReason> airHold = null;
        if (loadout.has(WeaponChannel.AIR)) {
            int why = (!r.aircraftEnabled() ? H_NOT_ENABLED : 0)
                    | (r.crane() ? H_CRANE : 0)
                    | (!onSight ? H_NO_LINE_OF_SIGHT : 0)
                    | (!inRange ? H_OUT_OF_RANGE : 0)
                    | (now < t.readyAt(WeaponChannel.AIR) ? H_NOT_READY : 0);
            if (why == 0) {
                airLaunchDue = true;
                airHeavy = !r.useAirLight() || r.useAirHeavy() && t.nextAirHeavy();
                if (airHeavy ? r.airHeavyStocked() : r.airLightStocked()) {
                    fireMask |= CH_AIR;
                } else {
                    airHold = holdSet(H_NO_AMMO);
                }
            } else {
                airHold = holdSet(why);
            }
        } else {
            airHold = HOLD_CACHE[H_NOT_IN_LOADOUT];
        }

        boolean inReach = ctx.meleeDistanceSq() <= ctx.meleeReachSq();
        Set<AttackHoldReason> meleeHold = null;
        if (loadout.has(WeaponChannel.MELEE)) {
            int why = (!r.meleeEnabled() ? H_NOT_ENABLED : 0)
                    | (r.passenger() ? H_PASSENGER : 0)
                    | (!inReach ? H_OUT_OF_RANGE : 0)
                    | (now < t.readyAt(WeaponChannel.MELEE) ? H_NOT_READY : 0);
            if (why == 0) fireMask |= CH_MELEE;
            else meleeHold = holdSet(why);
        } else {
            meleeHold = HOLD_CACHE[H_NOT_IN_LOADOUT];
        }

        double engage = ctx.engageFactor();
        boolean cannonHold = ctx.distanceSq() < ctx.rangeSq() * engage * engage && onSight && !ctx.useMelee();
        boolean carrierHold = ctx.distanceSq() < ctx.rangeSq() && onSight && !ctx.useMelee();
        return AttackPlan.ofResolved(FIRE_CACHE[fireMask], airLaunchDue, airHeavy,
                cannonHold ? CombatMovementDirective.STOP : CombatMovementDirective.APPROACH,
                carrierHold ? CombatMovementDirective.STOP : CombatMovementDirective.APPROACH,
                inReach ? CombatMovementDirective.STOP : CombatMovementDirective.APPROACH,
                lightHold, heavyHold, airHold, meleeHold);
    }

    private static int cannonMask(CombatLoadout loadout, WeaponReadiness r, CombatTimingState t,
                                  WeaponChannel channel, boolean use, boolean ammo,
                                  int sharedCannonMask, int now) {
        if (!loadout.has(channel)) {
            return H_NOT_IN_LOADOUT;
        }
        return sharedCannonMask
                | ((!r.cannonsEnabled() || !use) ? H_NOT_ENABLED : 0)
                | (!ammo ? H_NO_AMMO : 0)
                | ((channel == WeaponChannel.HEAVY && r.heavyBusy()) ? H_BUSY : 0)
                | (now < t.readyAt(channel) ? H_NOT_READY : 0);
    }
}
