package com.lulan.shincolle.ai.pbt;

import com.lulan.shincolle.ai.domain.ClassifiedTargetObservation;
import com.lulan.shincolle.ai.domain.CurrentLockObservation;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.EntityClassification;
import com.lulan.shincolle.ai.domain.OwnerAssistObservation;
import com.lulan.shincolle.ai.domain.RecentOwnerAttack;
import com.lulan.shincolle.ai.domain.RelationClassification;
import com.lulan.shincolle.ai.domain.RelationClassifier;
import com.lulan.shincolle.ai.domain.RelationIdentity;
import com.lulan.shincolle.ai.domain.RelationPolicy;
import com.lulan.shincolle.ai.domain.ShipTargetAuthorityState;
import com.lulan.shincolle.ai.domain.SourceGate;
import com.lulan.shincolle.ai.domain.TargetAuthorityDecision;
import com.lulan.shincolle.ai.domain.TargetAuthorityInput;
import com.lulan.shincolle.ai.domain.TargetCandidate;
import com.lulan.shincolle.ai.domain.TargetCandidateSelector;
import com.lulan.shincolle.ai.domain.TargetEligibilityEvaluator;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.TargetLock;
import com.lulan.shincolle.ai.domain.TargetLockReducer;
import com.lulan.shincolle.ai.domain.TargetPredicateEvaluator;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.domain.TargetPriorityClassifier;
import com.lulan.shincolle.ai.domain.TargetPriorityTier;
import com.lulan.shincolle.ai.domain.TargetScanSchedule;
import com.lulan.shincolle.ai.domain.TargetSource;
import com.lulan.shincolle.ai.domain.TargetState;
import com.lulan.shincolle.ai.domain.TargetTraitClassification;
import com.lulan.shincolle.ai.domain.TargetTraitKind;
import com.lulan.shincolle.ai.domain.combat.WeaponChannel;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.FishingStationPolicy;
import com.lulan.shincolle.ai.domain.command.LegacyCommandCodec;
import com.lulan.shincolle.ai.domain.command.LegacyCommandFields;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.command.ShipCommand;
import com.lulan.shincolle.ai.domain.command.ShipCommandState;
import com.lulan.shincolle.ai.domain.formation.FormationLayoutPlanner;
import com.lulan.shincolle.ai.domain.formation.FormationPattern;
import com.lulan.shincolle.ai.domain.formation.FormationProjection;
import com.lulan.shincolle.ai.domain.formation.FormationProjector;
import com.lulan.shincolle.ai.domain.movement.ConstraintSource;
import com.lulan.shincolle.ai.domain.movement.FormationSlot;
import com.lulan.shincolle.ai.domain.movement.MountedGuardPermission;
import com.lulan.shincolle.ai.domain.movement.MovementActivity;
import com.lulan.shincolle.ai.domain.movement.MovementBody;
import com.lulan.shincolle.ai.domain.movement.MovementConstraint;
import com.lulan.shincolle.ai.domain.movement.MovementDecision;
import com.lulan.shincolle.ai.domain.movement.MovementFacts;
import com.lulan.shincolle.ai.domain.movement.MovementInhibitReason;
import com.lulan.shincolle.ai.domain.movement.MovementIntent;
import com.lulan.shincolle.ai.domain.movement.MovementIntentResolver;
import com.lulan.shincolle.ai.domain.movement.MovementPermission;
import com.lulan.shincolle.ai.domain.movement.MovementPoint;
import com.lulan.shincolle.ai.domain.movement.ShoreFacts;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingAttempt;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingDecision;
import com.lulan.shincolle.ai.domain.movement.ShoreLandingRules;
import com.lulan.shincolle.ai.domain.task.TaskMovePermissions;
import com.lulan.shincolle.ai.domain.task.TaskMoveRequest;
import com.lulan.shincolle.ai.domain.traits.ShipInnateTraits;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.DoubleRange;
import net.jqwik.api.constraints.FloatRange;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.Size;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Property-based regression tests generalizing historical ship AI bug fixes across
 * targeting, cooldown floors, fishing stations, hostile owner identity, mounted task
 * permissions, shore landing, partial formation participation, and owner-assist timing.
 */
class AiPastBugsPropertyTest {
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");
    private static final DimensionKey NETHER = new DimensionKey("minecraft", "the_nether");
    private static final DimensionKey END = new DimensionKey("minecraft", "the_end");

    /** Hostile automatic targeting never locks an invisible entity (player or non-player). */
    @Property(tries = 500)
    void hostileAutomaticNeverTargetsInvisibleEntities(
            @ForAll boolean player,
            @ForAll boolean playerInvuln,
            @ForAll boolean entityInvuln,
            @ForAll boolean invisibleDetectable,
            @ForAll boolean losEligible,
            @ForAll boolean sameOwner,
            @ForAll boolean allied,
            @ForAll boolean banned,
            @ForAll boolean friendlyShip,
            @ForAll boolean mobShipsAttackPlayer) {
        EntityClassification entity = new EntityClassification(
                true, player, playerInvuln, entityInvuln, true, invisibleDetectable, losEligible);
        RelationClassification relation = new RelationClassification(sameOwner, allied, banned);
        TargetTraitClassification traits = new TargetTraitClassification(
                false, false, false, friendlyShip, false, false, false, true, true, true, Set.of());
        TargetPredicatePolicy policy = new TargetPredicatePolicy(true, true, true, 3, mobShipsAttackPlayer);
        ClassifiedTargetObservation obs = new ClassifiedTargetObservation(entity, relation, traits);

        assertFalse(TargetPredicateEvaluator.test(TargetPredicateKind.HOSTILE_AUTOMATIC, obs, policy));
        assertFalse(TargetEligibilityEvaluator.test(TargetPredicateKind.HOSTILE_AUTOMATIC, obs, policy));
    }

    /** Held AUTO lock preempts only to ANTI_AIR candidates when anti-air preemption is active. */
    @Property(tries = 400)
    void heldAutoLockPreemptsToAntiAirAndIgnoresNonAntiAir(
            @ForAll @Size(min = 1, max = 12) List<@IntRange(min = 1, max = 500) Integer> distSeeds,
            @ForAll boolean includeAntiAir) {
        TargetHandle source = new TargetHandle(new UUID(1L, 0L), OVERWORLD);
        TargetHandle heldHandle = new TargetHandle(new UUID(1L, 999L), OVERWORLD);
        TargetLock held = new TargetLock(heldHandle, TargetSource.AUTO, 10L);
        EntityClassification validMob = new EntityClassification(true, false, false, false, false, true, true);
        RelationClassification banned = new RelationClassification(false, false, true);
        TargetTraitClassification normalTraits = new TargetTraitClassification(
                false, false, false, false, false, false, true, false, false, false, Set.of());
        TargetTraitClassification aaTraits = new TargetTraitClassification(
                true, false, false, false, false, false, false, false, false, false,
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE));

        List<TargetCandidate> candidates = new ArrayList<>();
        for (int i = 0; i < distSeeds.size(); i++) {
            boolean isAa = includeAntiAir && i == 0;
            candidates.add(new TargetCandidate(
                    new TargetHandle(new UUID(20L, i + 1L), OVERWORLD),
                    new ClassifiedTargetObservation(validMob, banned, isAa ? aaTraits : normalTraits),
                    distSeeds.get(i)));
        }

        TargetPredicatePolicy policy = new TargetPredicatePolicy(false, true, true, 0, true);
        TargetState scan = TargetCandidateSelector.selectAutomatic(
                100L, source, candidates, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy, Optional.of(held), b -> 0);

        SourceGate gate = new SourceGate(true, false, false, false, true);
        ShipTargetAuthorityState prev = new ShipTargetAuthorityState(Optional.of(held), new TargetScanSchedule(50L), 0);
        CurrentLockObservation current = new CurrentLockObservation(
                true, true, true, false, TargetPriorityTier.NORMAL);
        TargetAuthorityDecision decision = TargetLockReducer.reduce(new TargetAuthorityInput(
                100, prev, gate, Optional.empty(), Optional.empty(), Optional.of(current), Optional.of(scan)));

        assertTrue(decision.autoScanPerformed());
        if (includeAntiAir) {
            assertEquals(new TargetHandle(new UUID(20L, 1L), OVERWORLD),
                    decision.next().lock().orElseThrow().target());
        } else {
            assertEquals(heldHandle, decision.next().lock().orElseThrow().target());
        }
    }

    /** Light, heavy, and melee post-attack delays never drop below 1 tick under innate fire-rate traits. */
    @Property(tries = 1000)
    void postAttackDelayNeverDropsBelowOneTickForOrdinaryChannels(
            @ForAll ShipInnateTraits.Profile profile,
            @ForAll WeaponChannel channel,
            @ForAll @IntRange(min = 0, max = 5000) int rawDelay) {
        int adjusted = profile.postAttackDelay(channel, rawDelay);
        if (profile != ShipInnateTraits.Profile.YUKIKAZE || channel == WeaponChannel.AIR) {
            assertEquals(rawDelay, adjusted);
        } else {
            assertTrue(adjusted >= 1, "Minimum post-attack delay must be >= 1 tick");
            assertTrue(adjusted <= Math.max(1, rawDelay));
        }
    }

    /** Fishing station guard flag survives legacy codec round-trip and releases only when fishing turns off. */
    @Property(tries = 500)
    void fishingStationRoundTripsAndEndsOnlyWhenFishingDisabled(
            @ForAll @IntRange(min = 0, max = 2) int dimIndex,
            @ForAll @IntRange(min = -30_000, max = 30_000) int x,
            @ForAll @IntRange(min = -64, max = 320) int y,
            @ForAll @IntRange(min = -30_000, max = 30_000) int z,
            @ForAll boolean releaseOnArrival,
            @ForAll boolean acceptedWhileFishing,
            @ForAll boolean currentlyFishing,
            @ForAll boolean sitting) {
        DimensionKey dim = dimIndex == 0 ? OVERWORLD : (dimIndex == 1 ? NETHER : END);
        CommandPos pos = new CommandPos(x, y, z);
        ShipCommand accepted = FishingStationPolicy.accepted(
                new ShipCommand.GuardPosition(dim, pos, releaseOnArrival), acceptedWhileFishing);
        ShipCommand.GuardPosition guardCmd = assertInstanceOf(ShipCommand.GuardPosition.class, accepted);
        assertEquals(acceptedWhileFishing, guardCmd.fishingStation());

        MovementOrder.GuardPosition order = new MovementOrder.GuardPosition(
                guardCmd.dimension(), guardCmd.position(), guardCmd.releaseOnArrival(), guardCmd.fishingStation());
        ShipCommandState state = new ShipCommandState(order, sitting, Optional.empty());
        LegacyCommandFields encoded = LegacyCommandCodec.encode(state);
        ShipCommandState decoded = LegacyCommandCodec.decode(encoded, dim);

        assertEquals(state, decoded);
        assertEquals(!currentlyFishing && acceptedWhileFishing,
                FishingStationPolicy.shouldEnd(decoded.movement(), currentlyFishing));
    }

    /** Hostile entities sharing a negative owner PID (<= -2) remain same-owner and allied; 0 and -1 never match. */
    @Property(tries = 500)
    void negativeHostileOwnerPidMatchesItsOwnSummonsWhileSentinelUidsNeverMatch(
            @ForAll @IntRange(min = Integer.MIN_VALUE, max = -2) int hostilePid,
            @ForAll @IntRange(min = -1, max = 0) int sentinelUid) {
        RelationIdentity hostileA = RelationIdentity.fromLegacyPlayerUid(hostilePid);
        RelationIdentity hostileB = RelationIdentity.fromLegacyPlayerUid(hostilePid);
        RelationClassification sameHostile = RelationClassifier.classify(hostileA, hostileB, RelationPolicy.empty());
        assertTrue(sameHostile.sameOwner());
        assertTrue(sameHostile.allied());
        assertFalse(sameHostile.banned());

        RelationIdentity sentinelA = RelationIdentity.fromLegacyPlayerUid(sentinelUid);
        RelationIdentity sentinelB = RelationIdentity.fromLegacyPlayerUid(sentinelUid);
        RelationClassification sameSentinel = RelationClassifier.classify(sentinelA, sentinelB, RelationPolicy.empty());
        assertFalse(sameSentinel.sameOwner());
        assertFalse(sameSentinel.allied());
        assertFalse(sameSentinel.banned());
    }

    /** Mounted task walks never override fleeing or combat engagement; mining shuffles never override riding/bounds. */
    @Property(tries = 500)
    void mountedTaskAndGuardPermissionsRespectFleeingAndEngagement(
            @ForAll boolean sittingPose,
            @ForAll boolean hasGrudge,
            @ForAll boolean leashed,
            @ForAll boolean crane,
            @ForAll boolean engaged,
            @ForAll @FloatRange(min = 0.01F, max = 1.0F) float hpRatio,
            @ForAll @DoubleRange(min = 0D, max = 4000D) double ownerDistSq) {
        MovementOrder guardOrder = new MovementOrder.GuardPosition(OVERWORLD, new CommandPos(10, 64, 10), false, false);
        MovementFacts shipFacts = new MovementFacts(
                guardOrder, false, sittingPose, false, hpRatio, 0.25F, true, ownerDistSq,
                hasGrudge, true, false, leashed, crane, false, true, engaged);
        MovementDecision shipDecision = MovementIntentResolver.resolve(shipFacts);
        boolean shipFleeing = shipDecision.intent() instanceof MovementIntent.Flee;

        // Mount guarding while carried ship flees must inhibit COMMANDED_MOVE with FLEEING
        MovementFacts mountFacts = new MovementFacts(
                guardOrder, false, false, true, 1.0F, 0.25F, true, ownerDistSq,
                true, false, false, false, false, false, true, false);
        MovementDecision mountDecision = MovementIntentResolver.resolve(mountFacts);
        MovementDecision composed = MountedGuardPermission.compose(mountDecision, true, shipDecision.intent());
        if (shipFleeing) {
            assertFalse(composed.allows(MovementActivity.COMMANDED_MOVE));
            assertTrue(composed.get(MovementActivity.COMMANDED_MOVE).reasons()
                    .contains(MovementInhibitReason.FLEEING));
        } else {
            assertEquals(mountDecision, composed);
        }

        // Fixed-point mounted task walk must be inhibited whenever fleeing or engaged
        MovementPermission vehicleWalk = TaskMovePermissions.of(
                shipFacts, new MovementConstraint.Unconstrained(),
                new TaskMoveRequest.FishingSpot(new MovementPoint(10D, 64D, 10D)), MovementBody.VEHICLE);
        if (shipFleeing) {
            assertFalse(vehicleWalk.allowed());
            assertTrue(vehicleWalk.reasons().contains(MovementInhibitReason.FLEEING));
        }
        if (engaged) {
            assertFalse(vehicleWalk.allowed());
            assertTrue(vehicleWalk.reasons().contains(MovementInhibitReason.ENGAGED));
        }

        // MiningShuffle while riding is ALWAYS inhibited by RIDING even on VEHICLE
        MovementPermission mining = TaskMovePermissions.of(
                shipFacts, new MovementConstraint.Within(
                        new MovementPoint(0D, 64D, 0D), 5D, ConstraintSource.GUARD_POSITION),
                new TaskMoveRequest.MiningShuffle(new MovementPoint(100D, 64D, 0D)), MovementBody.VEHICLE);
        assertFalse(mining.allowed());
        assertTrue(mining.reasons().contains(MovementInhibitReason.RIDING));
        assertTrue(mining.reasons().contains(MovementInhibitReason.OUTSIDE_REGION));
    }

    /** Shore landing never lifts when ledge exceeds maxUpStep, headroom is blocked, or attempt limit is active. */
    @Property(tries = 500)
    void shoreLandingRulesRespectHeightHeadroomAndAttemptBudget(
            @ForAll @DoubleRange(min = -60D, max = 250D) double waterTopY,
            @ForAll @DoubleRange(min = 0.2D, max = 2.5D) double ledgeDelta,
            @ForAll @DoubleRange(min = 0.5D, max = 1.5D) double maxUpStep,
            @ForAll boolean headroomClear,
            @ForAll @IntRange(min = 0, max = 25) int priorTicks,
            @ForAll @LongRange(min = 100L, max = 200L) long now) {
        double ledgeTopY = waterTopY + ledgeDelta;
        ShoreLandingAttempt prior = new ShoreLandingAttempt(1L, priorTicks, 150L);
        ShoreFacts facts = new ShoreFacts(true, false, false, false, true,
                waterTopY, true, OptionalDouble.of(ledgeTopY), headroomClear, ledgeTopY, maxUpStep, now, 1L);
        ShoreLandingDecision decision = ShoreLandingRules.decide(facts, prior);

        boolean tooHigh = ledgeTopY - waterTopY > maxUpStep + 0.01D;
        boolean blockedByLimit = priorTicks >= ShoreLandingRules.LIFT_TICK_LIMIT && now < 150L;
        if (tooHigh || !headroomClear || blockedByLimit) {
            assertEquals(ShoreLandingDecision.Action.NONE, decision.action());
        } else {
            assertEquals(ShoreLandingDecision.Action.LIFT, decision.action());
            int expectedTicks = (priorTicks >= ShoreLandingRules.LIFT_TICK_LIMIT ? 0 : priorTicks) + 1;
            assertEquals(expectedTicks, decision.next().liftTicks());
            if (expectedTicks == ShoreLandingRules.LIFT_TICK_LIMIT) {
                assertEquals(now + ShoreLandingRules.RETRY_DELAY, decision.next().blockedUntil());
            }
        }
    }

    /** Formation projector requires >= 5 living members and layout planner places all 6 slots at distinct blocks. */
    @Property(tries = 500)
    void formationProjectionThresholdsAndDistinctSlotGeometry(
            @ForAll FormationPattern pattern,
            @ForAll boolean alongX,
            @ForAll boolean positive,
            @ForAll @IntRange(min = 0, max = 6) int aliveCount,
            @ForAll boolean hasUnresolved) {
        CommandPos anchor = new CommandPos(100, 64, -50);
        FormationLayoutPlanner.Facing facing = new FormationLayoutPlanner.Facing(alongX, positive);
        Set<CommandPos> placed = new HashSet<>();
        for (int slot = 0; slot <= FormationSlot.LAST; slot++) {
            placed.add(FormationLayoutPlanner.place(pattern, new FormationSlot(slot), facing, anchor));
        }
        assertEquals(6, placed.size(), "All 6 formation slots must occupy distinct block positions");

        List<FormationProjector.Member> members = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            FormationProjector.Resolution res = i < aliveCount ? FormationProjector.Resolution.ALIVE
                    : (hasUnresolved && i == aliveCount ? FormationProjector.Resolution.UNRESOLVED
                            : FormationProjector.Resolution.DEAD);
            members.add(new FormationProjector.Member(new FormationSlot(i), 100 + i, res, 0.35F + i * 0.01F));
        }
        FormationProjection proj = FormationProjector.project(new FormationProjector.Observation(
                true, FormationProjector.Membership.MEMBER, pattern.ordinal() + 1, 100, members));
        if (aliveCount < 5) {
            if (hasUnresolved) {
                assertEquals(new FormationProjection.Pending(FormationProjection.Reason.MEMBERS_UNRESOLVED), proj);
            } else {
                assertEquals(new FormationProjection.Inactive(
                        FormationProjection.Reason.INSUFFICIENT_LIVING_MEMBERS), proj);
            }
        } else {
            FormationProjection.Active active = assertInstanceOf(FormationProjection.Active.class, proj);
            assertEquals(pattern, active.pattern());
            assertTrue(active.minimumMovement() >= 0.35F - 1e-6F);
        }
    }

    /** Owner-assist never erases prior valid attacks on canceled/non-positive damage and respects [0, 200] window. */
    @Property(tries = 500)
    void ownerAssistWindowAndPriorityOrdering(
            @ForAll @LongRange(min = 1000L, max = 5000L) long occurredAt,
            @ForAll @LongRange(min = -50L, max = 300L) long delta,
            @ForAll float badDamage,
            @ForAll boolean canceled) {
        TargetHandle target = new TargetHandle(new UUID(7L, 8L), OVERWORLD);
        RecentOwnerAttack prev = new RecentOwnerAttack(target, occurredAt, 10L);
        RecentOwnerAttack next = new RecentOwnerAttack(new TargetHandle(new UUID(7L, 9L), OVERWORLD), occurredAt, 11L);
        if (canceled || !Float.isFinite(badDamage) || badDamage <= 0F) {
            assertEquals(Optional.of(prev), RecentOwnerAttack.confirm(Optional.of(prev), next, badDamage, canceled));
        }

        OwnerAssistObservation obs = new OwnerAssistObservation(
                prev, occurredAt + delta, 100D, 64D, true, true, true, true);
        assertEquals(delta >= 0L && delta <= 200L, obs.valid());

        // Priority tier strict ordering: ANTI_AIR < ANTI_SUBMARINE < PVP_FIRST < NORMAL
        TargetPredicatePolicy allOn = new TargetPredicatePolicy(true, true, true, 0, true);
        EntityClassification mob = new EntityClassification(true, false, false, false, false, true, true);
        RelationClassification banned = new RelationClassification(false, false, true);
        TargetPriorityTier aa = TargetPriorityClassifier.classify(TargetPredicateKind.FRIENDLY_AUTOMATIC,
                new ClassifiedTargetObservation(mob, banned, new TargetTraitClassification(
                        true, false, false, false, false, false, false, false, false, false,
                        Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE))), allOn);
        TargetPriorityTier asw = TargetPriorityClassifier.classify(TargetPredicateKind.FRIENDLY_AUTOMATIC,
                new ClassifiedTargetObservation(mob, banned, new TargetTraitClassification(
                        false, false, true, false, false, false, false, false, false, false,
                        Set.of(TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE))), allOn);
        TargetPriorityTier pvp = TargetPriorityClassifier.classify(TargetPredicateKind.FRIENDLY_AUTOMATIC,
                new ClassifiedTargetObservation(mob, banned, new TargetTraitClassification(
                        false, false, false, true, false, false, false, true, true, false, Set.of())), allOn);
        TargetPriorityTier normal = TargetPriorityClassifier.classify(TargetPredicateKind.FRIENDLY_AUTOMATIC,
                new ClassifiedTargetObservation(mob, banned, new TargetTraitClassification(
                        false, false, false, false, false, false, true, false, false, false, Set.of())), allOn);
        assertTrue(aa.compareTo(asw) < 0 && asw.compareTo(pvp) < 0 && pvp.compareTo(normal) < 0);
    }
}
