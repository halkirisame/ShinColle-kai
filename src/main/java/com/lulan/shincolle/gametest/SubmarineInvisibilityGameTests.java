package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipWanderGoal;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.mojang.authlib.GameProfile;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class SubmarineInvisibilityGameTests {
    private SubmarineInvisibilityGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void unmarriedSubmarinesBecomeInvisibleWithoutAnOwner(GameTestHelper helper) {
        for (EntityType<? extends BasicEntityShip> type : submarines()) {
            BasicEntityShip ship = ship(helper, type, 37);
            helper.assertTrue(!ship.getStateFlag(ID.F.IsMarried) && ship.getOwner() == null,
                    "Must test unmarried ship without an owner");
            ship.tickCount = 128;
            ship.aiStep();
            invisible(helper, ship, (type == ModEntities.SS_HIME.get() || type == ModEntities.SSNH.get()) ? 117 : 77);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void ringDisabledOrEmptyFuelPreventsSelfInvisibility(GameTestHelper helper) {
        for (EntityType<? extends BasicEntityShip> type : submarines()) {
            BasicEntityShip ship = ship(helper, type, 37);
            ship.setStateFlag(ID.F.UseRingEffect, false);
            ship.tickCount = 128;
            ship.aiStep();
            helper.assertTrue(!ship.hasEffect(MobEffects.INVISIBILITY), "Disabled ring must not hide " + type);
            ship.setStateFlag(ID.F.UseRingEffect, true);
            ship.setStateMinor(ID.M.NumGrudge, 0);
            ship.setStateFlag(ID.F.NoFuel, true);
            ship.aiStep();
            helper.assertTrue(ship.getGrudge() == 0 && !ship.hasEffect(MobEffects.INVISIBILITY),
                    "Empty fuel must not hide " + type);
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void onlyNearbyMarriedOwnersShareLevelZeroInvisibility(GameTestHelper helper) {
        Vec3 origin = new Vec3(1, 3, 1);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            FakePlayer owner = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "sub_owner"));
            helper.getLevel().addNewPlayer(owner);
            try {
                helper.assertTrue(helper.getLevel().getPlayerByUUID(owner.getUUID()) == owner,
                        "Owner must resolve in the level");
                for (EntityType<? extends BasicEntityShip> type : submarines()) {
                    BasicEntityShip ship = ship(helper, type, 100);
                    ship.setOwnerUUID(owner.getUUID());
                    ship.setStateFlag(ID.F.IsMarried, true);
                    helper.assertTrue(ship.getStateFlag(ID.F.IsMarried), "Marriage fixture ignored");
                    int duration = (type == ModEntities.SS_HIME.get() || type == ModEntities.SSNH.get()) ? 180 : 140;
                    for (int distance : new int[]{10, 16, 20}) {
                        owner.removeEffect(MobEffects.INVISIBILITY);
                        ship.removeEffect(MobEffects.INVISIBILITY);
                        owner.setPos(ship.position().add(distance, 0, 0));
                        helper.assertTrue(ship.distanceToSqr(owner) == distance * distance, "Distance fixture ignored");
                        ship.tickCount = 128;
                        // The distance above holds only while the ship stays put through its own step: start the
                        // step at rest, and if something still moves it, fail with what was touching it.
                        ship.setDeltaMovement(Vec3.ZERO);
                        Vec3 at = ship.position();
                        ship.aiStep();
                        // The first step above registers this ship's goals, including the random wander. One wander
                        // draw moves the ship in a later step and changes the distance this test holds fixed; the
                        // subject is the invisibility radius, not wandering, so the fixture drops that goal.
                        com.lulan.shincolle.ai.GoalSelectorHelper.stopAndRemove(ship.goalSelector,
                                goal -> goal instanceof ShipWanderGoal);
                        helper.assertTrue(ship.goalSelector.getAvailableGoals().stream()
                                        .noneMatch(goal -> goal.getGoal() instanceof ShipWanderGoal),
                                "Fixture: the wander goal must be removed");
                        helper.assertTrue(ship.position().equals(at), "The ship moved during its step at distance "
                                + distance + ": " + at + " -> " + ship.position() + ", touching "
                                + helper.getLevel().getEntities(ship, ship.getBoundingBox()));
                        invisible(helper, ship, duration);
                        if (distance == 10) invisible(helper, owner, duration);
                        else helper.assertTrue(!owner.hasEffect(MobEffects.INVISIBILITY),
                                "Owner at or beyond 16 blocks must not receive invisibility");
                    }
                }
                helper.succeed();
            } finally {
                helper.getLevel().removePlayerImmediately(owner, net.minecraft.world.entity.Entity.RemovalReason.DISCARDED);
            }
        }, origin, origin.add(20, 0, 0));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void bothSmallHimeGainRidingMoraleBeforeSittingReturn(GameTestHelper helper) {
        for (EntityType<? extends BasicEntityShip> type : List.of(ModEntities.SSNH.get(), ModEntities.NORTHERN_HIME.get())) {
            BasicEntityShip ship = ship(helper, type, 37);
            BasicEntityShip vehicle = ship(helper, ModEntities.DESTROYER_I.get(), 37);
            for (boolean sitting : new boolean[]{false, true}) {
                ship.setOrderedToSit(sitting);
                helper.assertTrue(ship.startRiding(vehicle, true) && ship.isPassenger(), "Riding fixture ignored");
                for (int morale : new int[]{0, 7650, 8000}) {
                    ship.setMorale(morale);
                    ship.tickCount = 64;
                    ship.aiStep();
                    helper.assertTrue(ship.isPassenger() && ship.getMorale() == (morale == 0 ? 150 : morale),
                            "Riding morale must gain 150 only below the threshold, sitting=" + sitting + ", " + type);
                }
                ship.stopRiding();
            }
            ship.setMorale(0);
            ship.tickCount = 64;
            ship.aiStep();
            helper.assertTrue(ship.getMorale() == 0, "Non-passengers must not gain riding morale");
        }
        helper.succeed();
    }

    private static List<EntityType<? extends BasicEntityShip>> submarines() {
        return List.of(ModEntities.SS_KA.get(), ModEntities.SS_YO.get(), ModEntities.SS_SO.get(),
                ModEntities.SS_RO500.get(), ModEntities.SS_U511.get(), ModEntities.SS_HIME.get(), ModEntities.SSNH.get());
    }

    private static BasicEntityShip ship(GameTestHelper helper, EntityType<? extends BasicEntityShip> type, int level) {
        BasicEntityShip ship = type.create(helper.getLevel());
        helper.assertTrue(ship != null, "Could not create " + type);
        ship.setPos(helper.absoluteVec(new Vec3(1, 3, 1)));
        ship.setInvulnerable(true);
        ship.setNoGravity(true);
        ship.setShipLevel(level, true);
        ship.setHealth(ship.getMaxHealth());
        ship.setOrderedToSit(false);
        ship.setStateMinor(ID.M.NumGrudge, 10000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setStateFlag(ID.F.UseRingEffect, true);
        ship.setStateFlag(ID.F.IsMarried, false);
        ship.setStateEmotion(ID.S.State, 0, false);
        helper.assertTrue(ship.isAlive() && ship.getGrudge() == 10000 && !ship.getStateFlag(ID.F.NoFuel)
                && ship.getStateFlag(ID.F.UseRingEffect) && ship.getLevel() == level
                && !ship.canSummonMounts(), "Submarine fixture ignored");
        return ship;
    }

    private static void invisible(GameTestHelper helper, net.minecraft.world.entity.LivingEntity entity, int duration) {
        MobEffectInstance effect = entity.getEffect(MobEffects.INVISIBILITY);
        helper.assertTrue(effect != null && effect.getAmplifier() == 0 && effect.getDuration() == duration,
                entity.getType() + " must receive level zero invisibility for " + duration + " ticks, got " + effect);
    }
}
