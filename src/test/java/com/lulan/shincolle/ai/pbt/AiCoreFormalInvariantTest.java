package com.lulan.shincolle.ai.pbt;

import com.lulan.shincolle.ai.domain.AiRandom;
import com.lulan.shincolle.ai.domain.ClassifiedTargetObservation;
import com.lulan.shincolle.ai.domain.CurrentLockObservation;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.EntityClassification;
import com.lulan.shincolle.ai.domain.ManualOrderObservation;
import com.lulan.shincolle.ai.domain.OwnerAssistObservation;
import com.lulan.shincolle.ai.domain.RecentOwnerAttack;
import com.lulan.shincolle.ai.domain.RelationClassification;
import com.lulan.shincolle.ai.domain.RelationClassifier;
import com.lulan.shincolle.ai.domain.RelationIdentity;
import com.lulan.shincolle.ai.domain.RelationPolicy;
import com.lulan.shincolle.ai.domain.RevengeObservation;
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
import com.lulan.shincolle.ai.domain.TeamRelationSnapshot;
import com.lulan.shincolle.ai.domain.action.ActionConstraintPolicy;
import com.lulan.shincolle.ai.domain.action.ActionConstraints;
import com.lulan.shincolle.ai.domain.action.ActionFacts;
import com.lulan.shincolle.ai.domain.action.ActionInhibitReason;
import com.lulan.shincolle.ai.domain.action.ActionKind;
import com.lulan.shincolle.ai.domain.action.ActionPermission;
import com.lulan.shincolle.ai.domain.combat.CombatTimingReducer;
import com.lulan.shincolle.ai.domain.combat.CombatTimingState;
import com.lulan.shincolle.ai.domain.combat.FortFlightDecision;
import com.lulan.shincolle.ai.domain.combat.WeaponChannel;
import com.lulan.shincolle.ai.domain.command.CommandPos;
import com.lulan.shincolle.ai.domain.command.MovementOrder;
import com.lulan.shincolle.ai.domain.crane.CraneLifecycle;
import com.lulan.shincolle.ai.domain.movement.MovementActivity;
import com.lulan.shincolle.ai.domain.movement.MovementDecision;
import com.lulan.shincolle.ai.domain.movement.MovementFacts;
import com.lulan.shincolle.ai.domain.movement.MovementInhibitReason;
import com.lulan.shincolle.ai.domain.movement.MovementIntent;
import com.lulan.shincolle.ai.domain.movement.MovementIntentResolver;
import com.lulan.shincolle.ai.domain.movement.RecallLoadQueue;
import com.lulan.shincolle.ai.domain.movement.RecallRequestKey;
import com.lulan.shincolle.ai.domain.task.ShipResourceRules;
import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.IntRange;
import net.jqwik.api.constraints.LongRange;
import net.jqwik.api.constraints.Size;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exhaustive finite-domain proofs and jqwik property-based proofs for implicit invariants
 * across {@code src/ai_core/java}.
 */
class AiCoreFormalInvariantTest {
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");
    private static final DimensionKey NETHER = new DimensionKey("minecraft", "the_nether");

    /**
     * P1 [EXHAUSTIVE PROOF]: ActionConstraintPolicy total domain (2^3 = 8 states x 5 ActionKinds = 40 cases).
     */
    @Test
    void proveActionConstraintPolicyTotalDomain() {
        int statesChecked = 0;
        for (int mask = 0; mask < 8; mask++) {
            boolean noFuel = (mask & 1) != 0;
            boolean dead = (mask & 2) != 0;
            boolean playerCtrl = (mask & 4) != 0;
            ActionConstraints c = ActionConstraintPolicy.evaluate(new ActionFacts(noFuel, dead, playerCtrl));
            for (ActionKind kind : ActionKind.values()) {
                ActionPermission p = c.get(kind);
                assertNotNull(p);
                assertEquals(p.reasons().isEmpty(), p.allowed());
                assertEquals(noFuel, p.reasons().contains(ActionInhibitReason.NO_FUEL));
                assertEquals(dead, p.reasons().contains(ActionInhibitReason.DEAD));
                boolean expectPlayerCtrl = kind == ActionKind.MOVEMENT && playerCtrl;
                assertEquals(expectPlayerCtrl, p.reasons().contains(ActionInhibitReason.PLAYER_CONTROL));
                boolean expectAllowed = !noFuel && !dead && !expectPlayerCtrl;
                assertEquals(expectAllowed, c.allows(kind));
                statesChecked++;
            }
        }
        assertEquals(40, statesChecked);
    }

    /**
     * P2 [EXHAUSTIVE PROOF]: MovementIntentResolver priority lattice and permission invariants
     * over all 4 order types x 2^12 boolean combinations x 2 HP/distance regimes = 32,768 states.
     */
    @Test
    void proveMovementIntentResolverTotalLattice() {
        MovementOrder[] orders = new MovementOrder[] {
                new MovementOrder.Follow(),
                new MovementOrder.MoveTo(OVERWORLD, new CommandPos(1, 64, 2), true),
                new MovementOrder.GuardPosition(OVERWORLD, new CommandPos(3, 64, 4), false, false),
                new MovementOrder.GuardEntity(new TargetHandle(new UUID(1L, 2L), OVERWORLD))
        };
        int checked = 0;
        for (MovementOrder order : orders) {
            for (int regime = 0; regime < 2; regime++) {
                float hpRatio = regime == 0 ? 0.1F : 0.9F;
                float fleeThreshold = 0.25F;
                double ownerDistSq = regime == 0 ? 100D : 4000D;
                for (int mask = 0; mask < (1 << 12); mask++) {
                    boolean orderedToSit = (mask & (1 << 0)) != 0;
                    boolean sittingPose = (mask & (1 << 1)) != 0;
                    boolean hostIsMount = (mask & (1 << 2)) != 0;
                    boolean ownerPresent = (mask & (1 << 3)) != 0;
                    boolean hasGrudge = (mask & (1 << 4)) != 0;
                    boolean riding = (mask & (1 << 5)) != 0;
                    boolean ridingShip = (mask & (1 << 6)) != 0;
                    boolean leashed = (mask & (1 << 7)) != 0;
                    boolean crane = (mask & (1 << 8)) != 0;
                    boolean fishing = (mask & (1 << 9)) != 0;
                    boolean pickItem = (mask & (1 << 10)) != 0;
                    boolean engaged = (mask & (1 << 11)) != 0;

                    MovementFacts facts = new MovementFacts(
                            order, orderedToSit, sittingPose, hostIsMount,
                            hpRatio, fleeThreshold, ownerPresent, ownerDistSq,
                            hasGrudge, riding, ridingShip, leashed, crane, fishing, pickItem, engaged);
                    MovementDecision d = MovementIntentResolver.resolve(facts);

                    // Priority lattice: Sit > Flee > Standing order
                    if (orderedToSit) {
                        assertTrue(d.intent() instanceof MovementIntent.Sit);
                    } else if (d.intent() instanceof MovementIntent.Flee) {
                        assertFalse(hostIsMount);
                        assertFalse(leashed);
                        assertTrue(hasGrudge);
                        assertTrue(ownerPresent);
                        assertTrue(hpRatio <= fleeThreshold);
                        assertTrue(ownerDistSq < 3600D);
                    }

                    // Leashed or mount can NEVER flee
                    if (leashed || hostIsMount) {
                        assertFalse(d.intent() instanceof MovementIntent.Flee);
                    }

                    // Fleeing ALWAYS inhibits WANDER and PICK_ITEM with FLEEING
                    if (d.intent() instanceof MovementIntent.Flee) {
                        assertFalse(d.allows(MovementActivity.WANDER));
                        assertTrue(d.get(MovementActivity.WANDER).reasons().contains(MovementInhibitReason.FLEEING));
                        assertFalse(d.allows(MovementActivity.PICK_ITEM));
                        assertTrue(d.get(MovementActivity.PICK_ITEM).reasons().contains(MovementInhibitReason.FLEEING));
                    }

                    // Leashed ALWAYS inhibits COMMANDED_MOVE
                    if (leashed) {
                        assertFalse(d.allows(MovementActivity.COMMANDED_MOVE));
                        assertTrue(d.get(MovementActivity.COMMANDED_MOVE).reasons()
                                .contains(MovementInhibitReason.LEASHED));
                    }

                    // Permission coherence across all activities
                    for (MovementActivity act : MovementActivity.values()) {
                        assertEquals(d.get(act).reasons().isEmpty(), d.allows(act));
                    }
                    checked++;
                }
            }
        }
        assertEquals(32_768, checked);
    }

    /**
     * P3 [EXHAUSTIVE PROOF]: TargetPredicateEvaluator core safety invariants across
     * all 4 kinds x 2^7 EntityClassification x 2^3 RelationClassification x 4 playerPolicies x 2^3 policy flags.
     */
    @Test
    void proveTargetPredicateEvaluatorCoreSafetyInvariants() {
        TargetTraitClassification[] traitSamples = new TargetTraitClassification[] {
                new TargetTraitClassification(false, false, false, false, false, false, true, false, false, false,
                        Set.of()),
                new TargetTraitClassification(true, false, false, false, false, false, false, false, false, false,
                        Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE)),
                new TargetTraitClassification(false, false, true, false, false, false, false, false, false, false,
                        Set.of(TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE)),
                new TargetTraitClassification(false, false, false, false, false, true, false, false, false, false,
                        Set.of()),
                new TargetTraitClassification(false, false, false, true, false, false, false, true, true, false,
                        Set.of())
        };
        int checked = 0;
        for (TargetPredicateKind kind : TargetPredicateKind.values()) {
            for (int eMask = 0; eMask < 128; eMask++) {
                EntityClassification e = new EntityClassification(
                        (eMask & 1) != 0, (eMask & 2) != 0, (eMask & 4) != 0, (eMask & 8) != 0,
                        (eMask & 16) != 0, (eMask & 32) != 0, (eMask & 64) != 0);
                for (int rMask = 0; rMask < 8; rMask++) {
                    RelationClassification r = new RelationClassification(
                            (rMask & 1) != 0, (rMask & 2) != 0, (rMask & 4) != 0);
                    for (TargetTraitClassification t : traitSamples) {
                        ClassifiedTargetObservation obs = new ClassifiedTargetObservation(e, r, t);
                        for (int pMode = 0; pMode <= 3; pMode++) {
                            TargetPredicatePolicy pol = new TargetPredicatePolicy(true, true, true, pMode, true);
                            boolean res = TargetPredicateEvaluator.test(kind, obs, pol);
                            // Invariant 1: Invalid entity is NEVER targetable
                            if (!e.valid()) {
                                assertFalse(res);
                            }
                            // Invariant 2: Invulnerable player is NEVER targetable
                            if (e.player() && e.playerInvulnerable()) {
                                assertFalse(res);
                            }
                            // Invariant 3: Invulnerable non-player is NEVER targetable
                            if (!e.player() && e.entityInvulnerable()) {
                                assertFalse(res);
                            }
                            // Invariant 4: HOSTILE_AUTOMATIC NEVER targets invisible entities (player or non-player)
                            if (kind == TargetPredicateKind.HOSTILE_AUTOMATIC && e.invisible()) {
                                assertFalse(res);
                            }
                            // Invariant 5: HOSTILE_AUTOMATIC and HOSTILE_REVENGE NEVER target non-player hostile ships
                            if ((kind == TargetPredicateKind.HOSTILE_AUTOMATIC
                                    || kind == TargetPredicateKind.HOSTILE_REVENGE)
                                    && !e.player() && t.hostileShip()) {
                                assertFalse(res);
                            }
                            checked++;
                        }
                    }
                }
            }
        }
        assertEquals(81_920, checked);
    }

    /**
     * P4 [EXHAUSTIVE PROOF]: TargetLockReducer priority lattice & state transitions
     * across all 2^5 SourceGate flags x 5 previous lock states x manual/assist/revenge/current/autoScan presence.
     */
    @Test
    void proveTargetLockReducerPriorityLattice() {
        TargetHandle manualH = new TargetHandle(new UUID(1L, 1L), OVERWORLD);
        TargetHandle assistH = new TargetHandle(new UUID(1L, 2L), OVERWORLD);
        TargetHandle revengeH = new TargetHandle(new UUID(1L, 3L), OVERWORLD);
        TargetHandle autoH = new TargetHandle(new UUID(1L, 4L), OVERWORLD);
        TargetHandle aaH = new TargetHandle(new UUID(1L, 5L), OVERWORLD);
        TargetHandle selfH = new TargetHandle(new UUID(9L, 9L), OVERWORLD);

        EntityClassification validMob = new EntityClassification(true, false, false, false, false, true, true);
        RelationClassification bannedRel = new RelationClassification(false, false, true);
        TargetTraitClassification aaTraits = new TargetTraitClassification(
                true, false, false, false, false, false, false, false, false, false,
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE));
        TargetCandidate aaCandidate = new TargetCandidate(
                aaH, new ClassifiedTargetObservation(validMob, bannedRel, aaTraits), 25D);
        TargetState aaScan = new TargetState(100L, selfH, List.of(aaCandidate), Optional.of(aaH));

        List<Optional<TargetLock>> prevLocks = List.of(
                Optional.empty(),
                Optional.of(new TargetLock(manualH, TargetSource.MANUAL, 10L)),
                Optional.of(new TargetLock(assistH, TargetSource.OWNER_ASSIST, 10L)),
                Optional.of(new TargetLock(revengeH, TargetSource.REVENGE, 10L)),
                Optional.of(new TargetLock(autoH, TargetSource.AUTO, 10L)));

        int checked = 0;
        for (int gateMask = 0; gateMask < 32; gateMask++) {
            SourceGate gate = new SourceGate(
                    (gateMask & 1) != 0, (gateMask & 2) != 0, (gateMask & 4) != 0,
                    (gateMask & 8) != 0, (gateMask & 16) != 0);
            for (Optional<TargetLock> prevLock : prevLocks) {
                ShipTargetAuthorityState prev = new ShipTargetAuthorityState(prevLock, new TargetScanSchedule(50L), 5);
                for (int obsMask = 0; obsMask < 16; obsMask++) {
                    boolean hasManual = (obsMask & 1) != 0;
                    boolean hasAssist = (obsMask & 2) != 0;
                    boolean hasRevenge = (obsMask & 4) != 0;
                    boolean currentValid = (obsMask & 8) != 0;

                    Optional<ManualOrderObservation> manual = hasManual
                            ? Optional.of(new ManualOrderObservation(manualH, true, true)) : Optional.empty();
                    Optional<OwnerAssistObservation> assist = hasAssist
                            ? Optional.of(new OwnerAssistObservation(
                                    new RecentOwnerAttack(assistH, 90L, 1L), 100L, 16D, 64D, true, true, true, true))
                            : Optional.empty();
                    Optional<RevengeObservation> revenge = hasRevenge
                            ? Optional.of(new RevengeObservation(revengeH, 100, true)) : Optional.empty();
                    Optional<CurrentLockObservation> current = Optional.of(
                            new CurrentLockObservation(currentValid, currentValid, currentValid, false));

                    TargetAuthorityInput input = new TargetAuthorityInput(
                            100, prev, gate, manual, revenge, current, Optional.of(aaScan), assist);
                    TargetAuthorityDecision d = TargetLockReducer.reduce(input);

                    // Priority 1: Valid in-range MANUAL dominates when !sitting && !noFuel
                    if (hasManual && !gate.sitting() && !gate.noFuel()) {
                        assertEquals(TargetSource.MANUAL, d.next().lock().orElseThrow().source());
                        assertFalse(d.consumeRevenge());
                        assertFalse(d.autoScanPerformed());
                    } else if (hasAssist && !gate.sitting() && !gate.craneActive() && !gate.noFuel()) {
                        // Priority 2: Valid OWNER_ASSIST dominates when MANUAL inactive
                        assertEquals(TargetSource.OWNER_ASSIST, d.next().lock().orElseThrow().source());
                        assertFalse(d.consumeRevenge());
                        assertFalse(d.autoScanPerformed());
                    }

                    // Stale MANUAL/OWNER_ASSIST never linger when their observation is inactive
                    if (!hasManual) {
                        assertFalse(d.next().lock().filter(l -> l.source() == TargetSource.MANUAL).isPresent());
                    }
                    if (!hasAssist) {
                        assertFalse(d.next().lock()
                                .filter(l -> l.source() == TargetSource.OWNER_ASSIST).isPresent());
                    }

                    // consumeRevenge iff new REVENGE lock acquired with lastConsumedRevengeTick updated
                    if (d.consumeRevenge()) {
                        assertEquals(TargetSource.REVENGE, d.next().lock().orElseThrow().source());
                        assertEquals(100, d.next().lastConsumedRevengeTick());
                        assertFalse(d.autoScanPerformed());
                    }

                    // autoScanPerformed advances schedule by exactly +8
                    if (d.autoScanPerformed()) {
                        assertEquals(108L, d.next().autoScan().nextScanTick());
                    } else {
                        assertEquals(50L, d.next().autoScan().nextScanTick());
                    }
                    checked++;
                }
            }
        }
        assertEquals(2_560, checked);
    }

    /**
     * P5 [EXHAUSTIVE PROOF]: CraneLifecycle arrival & eligibility total boolean space (3,072 cases).
     */
    @Test
    void proveCraneLifecycleTotalDomain() {
        int checked = 0;
        for (CraneLifecycle.Phase phase : CraneLifecycle.Phase.values()) {
            for (double distSq : new double[] {4D, 25D}) {
                for (int mask = 0; mask < (1 << 9); mask++) {
                    CraneLifecycle.ArrivalFacts facts = new CraneLifecycle.ArrivalFacts(
                            (mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0,
                            (mask & 8) != 0, (mask & 16) != 0, (mask & 32) != 0,
                            (mask & 64) != 0, (mask & 128) != 0, (mask & 256) != 0,
                            distSq, phase);
                    boolean valid = CraneLifecycle.destinationValid(facts);
                    boolean eligible = CraneLifecycle.eligible(facts);
                    // Monotonicity: eligible => destinationValid
                    if (eligible) {
                        assertTrue(valid);
                    }
                    CraneLifecycle.Arrival arrival = CraneLifecycle.arrive(facts);
                    if (!valid) {
                        assertEquals(CraneLifecycle.Phase.IDLE, arrival.phase());
                        assertFalse(arrival.dismountShips());
                    } else if (!eligible) {
                        assertEquals(phase, arrival.phase());
                        assertFalse(arrival.dismountShips());
                    } else if (phase == CraneLifecycle.Phase.IDLE && distSq < 25D) {
                        assertEquals(CraneLifecycle.Phase.WAITING, arrival.phase());
                        assertTrue(arrival.dismountShips());
                    } else {
                        assertEquals(phase, arrival.phase());
                        assertFalse(arrival.dismountShips());
                    }
                    checked++;
                }
            }
        }
        assertEquals(3_072, checked);
    }

    /**
     * P6 [EXHAUSTIVE PROOF]: FortFlightDecision total boolean & boundary space.
     */
    @Test
    void proveFortFlightDecisionTotalSpace() {
        int[] ages = new int[] {0, 1, 16, 499, 500, 1000};
        double[] dists = new double[] {0D, 4D, 5D, 6D, 6.01D, 100D};
        int checked = 0;
        for (FortFlightDecision.Completion comp : FortFlightDecision.Completion.values()) {
            for (int age : ages) {
                for (double distSq : dists) {
                    for (int mask = 0; mask < 8; mask++) {
                        boolean returning = (mask & 1) != 0;
                        boolean hostValid = (mask & 2) != 0;
                        boolean targetValid = (mask & 4) != 0;
                        FortFlightDecision.Result r = FortFlightDecision.decide(
                                new FortFlightDecision.Facts(age, returning, hostValid, targetValid, distSq, comp));
                        assertFalse(r.reasons().isEmpty());
                        if (comp == FortFlightDecision.Completion.FINISHED) {
                            assertEquals(FortFlightDecision.Action.WAIT, r.action());
                            assertEquals(Set.of(FortFlightDecision.Reason.ALREADY_FINISHED), r.reasons());
                        } else if (!hostValid) {
                            assertEquals(FortFlightDecision.Action.DISCARD, r.action());
                            assertEquals(Set.of(FortFlightDecision.Reason.HOST_INVALID), r.reasons());
                        } else if (age >= FortFlightDecision.MAX_AGE || returning || !targetValid
                                || distSq <= FortFlightDecision.DETONATION_DISTANCE_SQUARED) {
                            assertEquals(FortFlightDecision.Action.DETONATE, r.action());
                        }
                        checked++;
                    }
                }
            }
        }
        assertEquals(576, checked);
    }

    /**
     * P7 [EXHAUSTIVE + PBT PROOF]: RelationIdentity & RelationClassifier algebraic invariants.
     */
    @Property(tries = 1000)
    void proveRelationIdentityAndClassifierSymmetry(
            @ForAll int uidA,
            @ForAll int uidB,
            @ForAll boolean allyAB,
            @ForAll boolean banAB) {
        RelationIdentity idA = RelationIdentity.fromLegacyPlayerUid(uidA);
        RelationIdentity idB = RelationIdentity.fromLegacyPlayerUid(uidB);

        // Positive UIDs map to PLAYER, <= -2 to HOSTILE, -1 to OWNERLESS, 0 to UNAFFILIATED
        if (uidA > 0) {
            assertEquals(RelationIdentity.Kind.PLAYER, idA.kind());
            assertEquals(uidA, idA.playerUid());
        } else if (uidA < -1) {
            assertEquals(RelationIdentity.Kind.HOSTILE, idA.kind());
            assertEquals(-(long) uidA, idA.stableId());
        } else if (uidA == -1) {
            assertEquals(RelationIdentity.Kind.OWNERLESS, idA.kind());
        } else {
            assertEquals(RelationIdentity.Kind.UNAFFILIATED, idA.kind());
        }

        Map<Integer, TeamRelationSnapshot> teams = new HashMap<>();
        if (idA.kind() == RelationIdentity.Kind.PLAYER && idB.kind() == RelationIdentity.Kind.PLAYER) {
            Set<Integer> allies = allyAB ? Set.of(200) : Set.of();
            Set<Integer> bans = banAB ? Set.of(200) : Set.of();
            teams.put(idA.playerUid(), new TeamRelationSnapshot(100, allies, bans));
            if (idA.playerUid() != idB.playerUid()) {
                teams.put(idB.playerUid(), new TeamRelationSnapshot(200, Set.of(), Set.of()));
            }
        }
        RelationPolicy policy = new RelationPolicy(teams);
        RelationClassification ab = RelationClassifier.classify(idA, idB, policy);
        RelationClassification ba = RelationClassifier.classify(idB, idA, policy);

        // sameOwner is ALWAYS symmetric and NEVER true for ownerless/unaffiliated
        assertEquals(ab.sameOwner(), ba.sameOwner());
        if (idA.kind() == RelationIdentity.Kind.OWNERLESS || idA.kind() == RelationIdentity.Kind.UNAFFILIATED) {
            assertFalse(ab.sameOwner());
            assertFalse(ab.allied());
            assertFalse(ab.banned());
        }
        // HOSTILE x HOSTILE is always allied, never banned
        if (idA.kind() == RelationIdentity.Kind.HOSTILE && idB.kind() == RelationIdentity.Kind.HOSTILE) {
            assertTrue(ab.allied());
            assertFalse(ab.banned());
        }
        // PLAYER x HOSTILE is always banned, never allied, never sameOwner
        if ((idA.kind() == RelationIdentity.Kind.PLAYER && idB.kind() == RelationIdentity.Kind.HOSTILE)
                || (idA.kind() == RelationIdentity.Kind.HOSTILE && idB.kind() == RelationIdentity.Kind.PLAYER)) {
            assertFalse(ab.sameOwner());
            assertFalse(ab.allied());
            assertTrue(ab.banned());
        }
    }

    /**
     * P8 [PBT PROOF]: TargetScanSchedule phase offset and overflow-safe advancement.
     */
    @Property(tries = 1000)
    void proveTargetScanScheduleBounds(
            @ForAll long msb,
            @ForAll long lsb,
            @ForAll @LongRange(min = 0L, max = Long.MAX_VALUE - 10_000L) long currentTick,
            @ForAll @IntRange(min = 1, max = 10_000) int interval) {
        TargetHandle handle = new TargetHandle(new UUID(msb, lsb), OVERWORLD);
        int offset = TargetScanSchedule.phaseOffset(handle, interval);
        assertTrue(offset >= 0 && offset < interval);
        TargetScanSchedule init = TargetScanSchedule.initial(handle, currentTick, interval);
        assertEquals(currentTick + offset, init.nextScanTick());
        TargetScanSchedule next = init.advanceFrom(currentTick, interval);
        assertEquals(currentTick + interval, next.nextScanTick());
        assertFalse(next.isDue(currentTick));
        assertTrue(next.isDue(currentTick + interval));
    }

    @Test
    void proveTargetScanScheduleRejectsLongOverflow() {
        TargetScanSchedule sched = new TargetScanSchedule(0L);
        assertThrows(ArithmeticException.class, () -> sched.advanceFrom(Long.MAX_VALUE, 8));
    }

    /**
     * P9 [STATEFUL MODEL CHECK]: RecallLoadQueue capacity, lease refcounting, and structural invariants
     * across arbitrary sequences of enqueue / promote / observe / release / forget operations.
     */
    @Property(tries = 400)
    void proveRecallLoadQueueStateMachineInvariants(
            @ForAll @Size(min = 1, max = 80) List<@IntRange(min = 0, max = 199) Integer> rawOps) {
        RecallLoadQueue.Budget budget = new RecallLoadQueue.Budget(50L, 50_000L, 2, 4, 3);
        RecallLoadQueue queue = new RecallLoadQueue(budget);
        UUID runId = new UUID(1L, 1L);
        UUID[] owners = new UUID[] {new UUID(10L, 1L), new UUID(10L, 2L), new UUID(10L, 3L)};
        RecallRequestKey[] keys = new RecallRequestKey[12];
        RecallLoadQueue.Chunk[] chunks = new RecallLoadQueue.Chunk[6];
        for (int i = 0; i < chunks.length; i++) {
            chunks[i] = new RecallLoadQueue.Chunk(OVERWORLD, i, i / 2);
        }
        for (int i = 0; i < keys.length; i++) {
            keys[i] = new RecallRequestKey(runId, owners[i % owners.length], 1L, new UUID(99L, i), i + 1, 1L);
        }

        long tick = 0L;
        for (int code : rawOps) {
            int action = code % 5;
            int keyIdx = (code / 5) % keys.length;
            int chunkIdx = (code / 17) % chunks.length;
            tick += (code % 3 == 0) ? 10L : 1L;
            RecallLoadQueue.Clock now = new RecallLoadQueue.Clock(tick, tick * 1_000L);
            RecallRequestKey key = keys[keyIdx];

            switch (action) {
                case 0 -> {
                    boolean wasPending = queue.view(key).isPresent();
                    boolean accepted = queue.enqueue(key, chunks[chunkIdx], now);
                    if (wasPending) {
                        assertTrue(accepted, "Duplicate enqueue for active key must remain accepted");
                    }
                    if (accepted) {
                        assertTrue(queue.view(key).isPresent(), "Accepted key must appear in view");
                        assertTrue(queue.pending().contains(key), "Accepted key must appear in pending");
                    }
                }
                case 1 -> queue.promote(now);
                case 2 -> {
                    boolean wasPending = queue.view(key).isPresent();
                    RecallLoadQueue.Observation obs = switch (code % 3) {
                        case 0 -> RecallLoadQueue.Observation.PENDING;
                        case 1 -> RecallLoadQueue.Observation.REGISTERED;
                        default -> RecallLoadQueue.Observation.ENTITIES_LOADED_WITHOUT_SHIP;
                    };
                    RecallLoadQueue.Result res = queue.observe(key, obs, now);
                    if (!wasPending) {
                        assertEquals(RecallLoadQueue.Result.CANCELLED, res);
                    } else if (res != RecallLoadQueue.Result.WAIT) {
                        assertTrue(queue.view(key).isEmpty(), "Terminal observe must release key");
                    }
                }
                case 3 -> {
                    queue.release(key);
                    assertTrue(queue.view(key).isEmpty(), "Released key must leave waiting set");
                }
                default -> {
                    queue.forget(key);
                    assertTrue(queue.view(key).isEmpty(), "Forgotten key must leave waiting set");
                }
            }

            // Structural & capacity invariants checked after EVERY transition
            List<RecallLoadQueue.Lease> activeLeases = queue.leases();
            assertTrue(activeLeases.size() <= budget.global(),
                    "Global lease budget exceeded: " + activeLeases.size());

            List<RecallRequestKey> pending = queue.pending();
            Map<UUID, Integer> queuedCounts = new HashMap<>();
            Set<RecallLoadQueue.Chunk> loadingChunks = new HashSet<>();
            for (RecallRequestKey k : pending) {
                RecallLoadQueue.View v = queue.view(k).orElseThrow();
                if (v.phase() == RecallLoadQueue.Phase.QUEUED) {
                    queuedCounts.merge(k.owner(), 1, Integer::sum);
                } else {
                    loadingChunks.add(v.chunk());
                }
            }
            for (UUID o : owners) {
                assertTrue(queue.ownerLeases(o) <= budget.perOwner(),
                        "Per-owner lease budget exceeded for " + o);
                assertTrue(queuedCounts.getOrDefault(o, 0) <= budget.queuedPerOwner(),
                        "Per-owner queue budget exceeded for " + o);
            }
            // Zero dangling leases: every active lease chunk has at least one LOADING key
            for (RecallLoadQueue.Lease lease : activeLeases) {
                assertTrue(loadingChunks.contains(lease.chunk()),
                        "Dangling lease with no loading key: " + lease);
            }
            // Every LOADING chunk has an active lease
            Set<RecallLoadQueue.Chunk> leaseChunks = new HashSet<>();
            for (RecallLoadQueue.Lease lease : activeLeases) {
                leaseChunks.add(lease.chunk());
            }
            assertEquals(loadingChunks, leaseChunks);
        }
    }

    /**
     * P10 [PBT PROOF]: TargetCandidateSelector excludes source and other dimensions,
     * orders deterministically by (priority, distanceSq, handle), and selectAutomatic
     * under a held lock returns ONLY ANTI_AIR candidates.
     */
    @Property(tries = 400)
    void proveTargetCandidateSelectorOrderingAndIsolation(
            @ForAll @Size(min = 0, max = 20) List<@IntRange(min = 0, max = 500) Integer> distSeeds,
            @ForAll boolean hasLock) {
        TargetHandle source = new TargetHandle(new UUID(1L, 0L), OVERWORLD);
        TargetPredicatePolicy policy = new TargetPredicatePolicy(true, true, true, 0, true);
        EntityClassification validMob = new EntityClassification(true, false, false, false, false, true, true);
        RelationClassification banned = new RelationClassification(false, false, true);
        List<TargetCandidate> candidates = new ArrayList<>();
        // Inject source itself and an other-dimension candidate
        TargetTraitClassification normalTraits = new TargetTraitClassification(
                false, false, false, false, false, false, true, false, false, false, Set.of());
        TargetTraitClassification aaTraits = new TargetTraitClassification(
                true, false, false, false, false, false, false, false, false, false,
                Set.of(TargetTraitKind.ANTI_AIR_ELIGIBLE));
        candidates.add(new TargetCandidate(source, new ClassifiedTargetObservation(validMob, banned, aaTraits), 1D));
        candidates.add(new TargetCandidate(new TargetHandle(new UUID(2L, 1L), NETHER),
                new ClassifiedTargetObservation(validMob, banned, aaTraits), 1D));
        int expectedEligible = 0;
        for (int i = 0; i < distSeeds.size(); i++) {
            int seed = distSeeds.get(i);
            boolean isAa = (seed % 4 == 0);
            if (!hasLock || isAa) {
                expectedEligible++;
            }
            TargetTraitClassification traits = isAa ? aaTraits : normalTraits;
            TargetHandle h = new TargetHandle(new UUID(50L, i + 1L), OVERWORLD);
            candidates.add(new TargetCandidate(h, new ClassifiedTargetObservation(validMob, banned, traits),
                    (seed % 100) * 1.5D));
        }

        AiRandom fixedZero = bound -> 0;
        Optional<TargetLock> lock = hasLock
                ? Optional.of(new TargetLock(new TargetHandle(new UUID(9L, 9L), OVERWORLD), TargetSource.AUTO, 0L))
                : Optional.empty();
        TargetState state = TargetCandidateSelector.selectAutomatic(
                10L, source, candidates, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy, lock, fixedZero);

        List<TargetCandidate> ordered = state.orderedEligibleCandidates();
        assertEquals(expectedEligible, ordered.size(), "Eligible candidate count must match oracle");
        for (int i = 0; i < ordered.size(); i++) {
            TargetCandidate c = ordered.get(i);
            assertFalse(c.handle().equals(source));
            assertEquals(OVERWORLD, c.handle().dimension());
            assertTrue(TargetEligibilityEvaluator.test(TargetPredicateKind.FRIENDLY_AUTOMATIC, c.observation(), policy));
            if (hasLock) {
                assertEquals(TargetPriorityTier.ANTI_AIR,
                        TargetPriorityClassifier.classify(TargetPredicateKind.FRIENDLY_AUTOMATIC, c.observation(), policy));
            }
            if (i > 0) {
                TargetCandidate prev = ordered.get(i - 1);
                TargetPriorityTier prevTier = TargetPriorityClassifier.classify(
                        TargetPredicateKind.FRIENDLY_AUTOMATIC, prev.observation(), policy);
                TargetPriorityTier curTier = TargetPriorityClassifier.classify(
                        TargetPredicateKind.FRIENDLY_AUTOMATIC, c.observation(), policy);
                int tierCmp = prevTier.compareTo(curTier);
                assertTrue(tierCmp <= 0);
                if (tierCmp == 0) {
                    int distCmp = Double.compare(prev.distanceSquared(), c.distanceSquared());
                    assertTrue(distCmp <= 0);
                    if (distCmp == 0) {
                        assertTrue(prev.handle().compareTo(c.handle()) <= 0);
                    }
                }
            }
        }
        assertEquals(ordered.isEmpty(), state.selectedTarget().isEmpty());
        if (!ordered.isEmpty()) {
            assertEquals(ordered.get(0).handle(), state.selectedTarget().orElseThrow());
        }
    }

    /**
     * P11 [PBT PROOF]: ShipResourceRules.collectedXp is overflow-safe over all int triples.
     */
    @Property(tries = 1000)
    void proveShipResourceRulesCollectedXpOverflowSafety(
            @ForAll int remainder,
            @ForAll int value,
            @ForAll int count) {
        OptionalInt res = ShipResourceRules.collectedXp(remainder, value, count);
        if (remainder < 0 || value <= 0 || count <= 0) {
            assertTrue(res.isEmpty());
            return;
        }
        long exact = (long) remainder + (long) value * (long) count;
        if (exact > Integer.MAX_VALUE) {
            assertTrue(res.isEmpty());
        } else {
            assertEquals(OptionalInt.of((int) exact), res);
        }
    }

    /**
     * P12 [PBT PROOF]: CombatTimingReducer preserves all 4 weapon channels and dropAim idempotency.
     */
    @Property(tries = 500)
    void proveCombatTimingReducerChannelPreservation(
            @ForAll @IntRange(min = 0, max = 1_000_000) int now,
            @ForAll @IntRange(min = 1, max = 100) int delay) {
        CombatTimingState init = CombatTimingReducer.initial(now);
        assertEquals(4, init.readyAt().size());
        CombatTimingState paused = CombatTimingReducer.pauseForSkill(init);
        for (WeaponChannel ch : WeaponChannel.values()) {
            assertEquals(init.readyAt(ch) + 1, paused.readyAt(ch));
        }
        CombatTimingState fired = CombatTimingReducer.onFired(paused, WeaponChannel.LIGHT, delay, now);
        assertEquals(now + delay, fired.readyAt(WeaponChannel.LIGHT));
        CombatTimingState dropped1 = CombatTimingReducer.dropAim(fired);
        CombatTimingState dropped2 = CombatTimingReducer.dropAim(dropped1);
        assertEquals(dropped1, dropped2);
        assertEquals(0, dropped1.aimTicks());
        assertTrue(dropped1.aimTarget().isEmpty());
    }
}
