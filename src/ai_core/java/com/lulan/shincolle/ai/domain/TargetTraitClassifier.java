package com.lulan.shincolle.ai.domain;


import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public final class TargetTraitClassifier {
    private static final Set<TargetTraitKind> EMPTY_TRAITS = Set.of();
    private static final Set<TargetTraitKind> SHIP_TRAITS = Set.of(TargetTraitKind.SHIP);
    private static final Set<TargetTraitKind> AIRPLANE_TRAITS = Set.of(
            TargetTraitKind.AIRBORNE, TargetTraitKind.ANTI_AIR_ELIGIBLE, TargetTraitKind.SUMMONED);
    private static final Set<TargetTraitKind> MISSILE_TRAITS = Set.of(
            TargetTraitKind.ANTI_AIR_ELIGIBLE, TargetTraitKind.SPECIAL);
    private static final Set<TargetTraitKind> SUBMARINE_TRAITS = Set.of(
            TargetTraitKind.SUBMARINE, TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE);
    private static final Set<TargetTraitKind> SUBMARINE_SHIP_TRAITS = Set.of(
            TargetTraitKind.SUBMARINE, TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE, TargetTraitKind.SHIP);

    private TargetTraitClassifier() {
    }

    public static TargetTraitClassification classify(TargetPredicateFacts facts) {
        return classify(facts, EMPTY_TRAITS);
    }

    public static TargetTraitClassification classify(
            TargetPredicateFacts facts,
            Set<TargetTraitKind> registeredTraits) {
        Objects.requireNonNull(facts, "facts");
        Set<TargetTraitKind> checkedRegisteredTraits = Objects.requireNonNull(registeredTraits, "registeredTraits");
        Set<TargetTraitKind> traits = resolveTraits(facts, checkedRegisteredTraits);
        return new TargetTraitClassification(
                facts.airplane(),
                facts.abyssMissile(),
                facts.submarine(),
                facts.friendlyShip(),
                facts.mount(),
                facts.hostileShip(),
                facts.monsterOrSlime(),
                facts.shipOwner(),
                facts.playerOwned(),
                facts.customAttackClassListed(),
                traits);
    }

    private static Set<TargetTraitKind> resolveTraits(
            TargetPredicateFacts facts,
            Set<TargetTraitKind> registeredTraits) {
        boolean airplane = facts.airplane();
        boolean abyssMissile = facts.abyssMissile();
        boolean submarine = facts.submarine();
        boolean ship = facts.friendlyShip() || facts.hostileShip();
        if (registeredTraits.isEmpty()) {
            int mask = (airplane ? 1 : 0)
                    | (abyssMissile ? 2 : 0)
                    | (submarine ? 4 : 0)
                    | (ship ? 8 : 0);
            switch (mask) {
                case 0:
                    return EMPTY_TRAITS;
                case 1:
                    return AIRPLANE_TRAITS;
                case 2:
                    return MISSILE_TRAITS;
                case 4:
                    return SUBMARINE_TRAITS;
                case 8:
                    return SHIP_TRAITS;
                case 12:
                    return SUBMARINE_SHIP_TRAITS;
                default:
                    break;
            }
        }
        EnumSet<TargetTraitKind> traits = registeredTraits.isEmpty()
                ? EnumSet.noneOf(TargetTraitKind.class)
                : EnumSet.copyOf(registeredTraits);
        if (airplane) {
            traits.add(TargetTraitKind.AIRBORNE);
            traits.add(TargetTraitKind.ANTI_AIR_ELIGIBLE);
            traits.add(TargetTraitKind.SUMMONED);
        }
        if (abyssMissile) {
            traits.add(TargetTraitKind.ANTI_AIR_ELIGIBLE);
            traits.add(TargetTraitKind.SPECIAL);
        }
        if (submarine) {
            traits.add(TargetTraitKind.SUBMARINE);
            traits.add(TargetTraitKind.ANTI_SUBMARINE_ELIGIBLE);
        }
        if (ship) {
            traits.add(TargetTraitKind.SHIP);
        }
        return traits;
    }
}
