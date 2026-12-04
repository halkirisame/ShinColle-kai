package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerAkatsuki;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerHibiki;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerIkazuchi;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerInazuma;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.mojang.authlib.GameProfile;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DivisionSixRidingGameTests {
    private static final AtomicInteger NEXT_UID = new AtomicInteger(90_000_000);

    private DivisionSixRidingGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void sameFleetDivisionSixBoardsAtFirstAttempt(GameTestHelper helper) {
        start(helper, false);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void existingRaidenFlattensAtFirstDivisionSixAttempt(GameTestHelper helper) {
        start(helper, true);
    }

    private static void start(GameTestHelper helper, boolean paired) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            if (paired) {
                helper.assertTrue(fleet.ikazuchi.startRiding(fleet.inazuma), "Initial natural pair must board");
                helper.assertTrue(cooldown(fleet.ikazuchi) == 0, "Initial pair has no boarding cooldown");
            }
            helper.onEachTick(() -> {
                if (fleet.akatsuki.tickCount < 128) return;
                helper.assertTrue(fleet.akatsuki.tickCount == 128, "Observe first attempt, not the next one");
                fleet.assertFull();
                helper.assertTrue(fleet.inazuma.getPassengers().isEmpty(), "No nested passenger may remain");
                helper.succeed();
            });
        }, new Vec3(2, 12, 2), new Vec3(6, 12, 6));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void hostileRaidenBoardsOnlySameScale(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            var entities = GameTestEntities.open(helper);
            var thunder = entities.add(ModEntities.DESTROYER_IKAZUCHI_MOB.get().create(helper.getLevel()));
            var lightning = entities.add(ModEntities.DESTROYER_INAZUMA_MOB.get().create(helper.getLevel()));
            var different = entities.add(ModEntities.DESTROYER_INAZUMA_MOB.get().create(helper.getLevel()));
            thunder.setScaleLevel(0);
            lightning.setScaleLevel(0);
            different.setScaleLevel(1);
            for (Mob mob : List.of(thunder, lightning, different)) {
                GameTestEntities.removeAllGoalsEachTick(helper, mob);
                mob.setNoGravity(true);
                mob.setInvulnerable(true);
                mob.moveTo(helper.absoluteVec(new Vec3(4, mob == different ? 13 : 12, 4)));
                helper.assertTrue(helper.getLevel().addFreshEntity(mob), "Hostile fixture must spawn");
            }
            helper.onEachTick(() -> {
                if (thunder.tickCount < 128) return;
                helper.assertTrue(thunder.getVehicle() == lightning && !different.isVehicle(),
                        "Hostile thunder must choose matching scale lightning");
                helper.succeed();
            });
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void missingHibikiPreventsDivisionSix(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            fleet.capa.setTeamMember(0, 1, 0);
        }, fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 0, "Hibiki must board first"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void partialStacksRequireOneCommonFleet(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            fleet.capa.setTeamMember(0, 3, 0);
            fleet.team(1, fleet.akatsuki, fleet.hibiki, fleet.ikazuchi);
        }, fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 3
                        && fleet.inazuma.getRidingState() == 1 && fleet.hibiki.getRidingState() == 2
                        && fleet.ikazuchi.getVehicle() != fleet.akatsuki,
                "Separate pairwise fleet memberships cannot create composition 7"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void hibikiAloneCreatesCompositionOne(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            fleet.capa.setTeamMember(0, 2, 0);
            fleet.capa.setTeamMember(0, 3, 0);
        }, fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 1 && fleet.hibiki.getRidingState() == 1,
                "Hibiki alone is a valid partial stack"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void nearestHibikiBoardsAndOccupiedCandidateStaysOut(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            var nearest = fleet.add(ModEntities.DESTROYER_HIBIKI.get(), 4);
            nearest.moveTo(fleet.akatsuki.position().add(0.05, 0, 0));
            var farther = fleet.add(ModEntities.DESTROYER_HIBIKI.get(), 5);
            farther.moveTo(fleet.akatsuki.position().add(1, 0, 0));
            fleet.hibiki.moveTo(fleet.akatsuki.position().add(2, 0, 0));
            helper.assertTrue(fleet.entities.add(EntityType.CHICKEN.create(
                    helper.getLevel())).startRiding(fleet.hibiki), "Occupied candidate fixture");
        }, fleet -> {
            helper.assertTrue(fleet.akatsuki.getRiderType() == 7 && fleet.hibiki.getVehicle() == null,
                    "Occupied Hibiki stays out; available nearest candidate boards");
            helper.assertTrue(fleet.akatsuki.getPassengers().stream().allMatch(e -> e.getPassengers().isEmpty()),
                    "No nested passenger is imported");
            helper.assertTrue(fleet.akatsuki.getPassengers().stream().filter(EntityDestroyerHibiki.class::isInstance)
                    .map(EntityDestroyerHibiki.class::cast).allMatch(ship -> ship.getShipUID() == fleet.uid + 5),
                    "Nearest of the available Hibiki candidates boards");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void friendlyRaidenStartsWithoutFleetCondition(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            fleet.akatsuki.setEntitySit(true);
            fleet.team(0);
        }, fleet ->
                helper.assertTrue(fleet.ikazuchi.getVehicle() == fleet.inazuma && fleet.inazuma.isRaiden()
                        && fleet.ikazuchi.getRidingState() == 2 && fleet.inazuma.getRidingState() == 2,
                        "Raiden starts independently of division-six eligibility"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void seatedLightningAndForeignVehicleAreNotTaken(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            fleet.inazuma.setEntitySit(true);
            helper.assertTrue(fleet.inazuma.isOrderedToSit(), "Seat fixture must hold");
            helper.assertTrue(fleet.ikazuchi.startRiding(fleet.owner), "Player vehicle fixture");
            fleet.owner.moveTo(fleet.akatsuki.position().add(1, 0, 0));
        }, fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 1 && !fleet.inazuma.isPassenger()
                        && fleet.ikazuchi.getVehicle() == fleet.owner,
                "Seated lightning cannot pair; player-mounted thunder is not stolen"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void raidenTransferFailureLeavesThreeAndNoNesting(GameTestHelper helper) {
        firstAttempt(helper, fleet -> {
            helper.assertTrue(fleet.ikazuchi.startRiding(fleet.inazuma), "Initial pair fixture");
            fleet.capa.setTeamMember(0, 3, 0);
        }, fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 3
                        && !fleet.ikazuchi.isPassenger() && fleet.inazuma.getPassengers().isEmpty(),
                "Unselected thunder is dismounted at the end of the first attempt"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void refusedThunderTransferLeavesThreeAndNoNesting(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            helper.assertTrue(fleet.ikazuchi.startRiding(fleet.inazuma), "Initial pair fixture");
            helper.onEachTick(() -> {
                if (fleet.akatsuki.tickCount == 127) {
                    try {
                        Field field = Entity.class.getDeclaredField("boardingCooldown");
                        field.setAccessible(true);
                        field.setInt(fleet.ikazuchi, 60);
                    } catch (ReflectiveOperationException error) {
                        throw new GameTestAssertException("Cannot set failed-transfer fixture: " + error);
                    }
                    helper.assertTrue(cooldown(fleet.ikazuchi) == 60, "Refused ride fixture must hold");
                }
                if (fleet.akatsuki.tickCount < 128) return;
                helper.assertTrue(fleet.akatsuki.tickCount == 128 && fleet.akatsuki.getRiderType() == 3
                                && !fleet.ikazuchi.isPassenger() && fleet.inazuma.getPassengers().isEmpty(),
                        "Failed normal transfer leaves valid composition 3 immediately");
                helper.succeed();
            });
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void removingThunderFromFirstFleetKeepsCompositionThree(GameTestHelper helper) {
        retention(helper, fleet -> {
            fleet.team(1, fleet.hibiki, fleet.inazuma, fleet.ikazuchi);
            fleet.capa.setTeamMember(0, 3, 0);
        }, 3);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void removingAkatsukiFromSecondFleetKeepsCompositionThree(GameTestHelper helper) {
        retention(helper, fleet -> {
            fleet.capa.setTeamMember(0, 3, 0);
            fleet.team(1, fleet.akatsuki, fleet.hibiki, fleet.inazuma, fleet.ikazuchi);
            fleet.capa.setTeamMember(1, 0, 0);
        }, 3);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void validThreeBeatsInvalidFiveFleet(GameTestHelper helper) {
        retention(helper, fleet -> {
            fleet.capa.setTeamMember(0, 2, 0);
            fleet.team(1, fleet.akatsuki, fleet.hibiki, fleet.inazuma);
        }, 3);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void removingAkatsukiFromEveryFleetDismountsAll(GameTestHelper helper) {
        retention(helper, fleet -> fleet.capa.setTeamMember(0, 0, 0), 0);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void removingHibikiDismountsInvalidComposition(GameTestHelper helper) {
        retention(helper, fleet -> fleet.hibiki.stopRiding(), 0);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void removingLightningFromCompositionThreeKeepsHibiki(GameTestHelper helper) {
        retention(helper, fleet -> {
            fleet.ikazuchi.stopRiding();
            fleet.capa.setTeamMember(0, 2, 0);
        }, 1);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void offlineOwnerDoesNotDismountStack(GameTestHelper helper) {
        retention(helper, fleet -> {
            fleet.online.close();
            fleet.capa.setTeamMember(0, 0, 0);
        }, 7);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 220)
    public static void offlineOwnerDoesNotStartStack(GameTestHelper helper) {
        firstAttempt(helper, fleet -> fleet.online.close(),
                fleet -> helper.assertTrue(fleet.akatsuki.getRiderType() == 0, "Offline fleet cannot start stack"));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void acceptedDamageAndFuelAndCraneDismountImmediately(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            fleet.boardFull();
            helper.assertTrue(!fleet.akatsuki.hurt(fleet.akatsuki.damageSources().magic(), 5)
                    && fleet.akatsuki.getRiderType() == 7, "Rejected damage must preserve stack");
            fleet.entities.allowDamage(fleet.hibiki);
            fleet.hibiki.setInvulnerable(false);
            helper.assertTrue(fleet.hibiki.hurt(fleet.hibiki.damageSources().magic(), 5),
                    "Passenger damage must be accepted");
            helper.assertTrue(fleet.akatsuki.getPassengers().isEmpty(), "Passenger damage dismounts all");
            Fleet pair = new Fleet(helper);
            helper.assertTrue(pair.ikazuchi.startRiding(pair.inazuma), "Unharmed pair fixture");
            pair.entities.allowDamage(pair.inazuma);
            pair.inazuma.setInvulnerable(false);
            helper.assertTrue(pair.inazuma.hurt(pair.inazuma.damageSources().magic(), 5)
                    && !pair.ikazuchi.isPassenger(), "Lightning damage splits pair");
            Fleet fuel = new Fleet(helper);
            fuel.boardFull();
            fuel.entities.allowOutOfFuel(fuel.ikazuchi);
            fuel.ikazuchi.setStateFlag(ID.F.NoFuel, true);
            helper.assertTrue(fuel.akatsuki.getPassengers().isEmpty(), "Passenger fuel loss dismounts all");
            Fleet crane = new Fleet(helper);
            crane.boardFull();
            crane.inazuma.setStateTimer(ID.T.CrandDelay, 0);
            crane.inazuma.setStateMinor(ID.M.CraneState, 1);
            helper.assertTrue(crane.inazuma.getStateMinor(ID.M.CraneState) == 1
                    && crane.akatsuki.getPassengers().isEmpty(), "Accepted crane start dismounts all");
            helper.succeed();
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void recursiveSaveRestoresDerivedStateAndSeatPropagation(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            fleet.boardFull();
            fleet.akatsuki.setEntitySit(true);
            fleet.akatsuki.setRiderAndMountSit();
            helper.assertTrue(List.of(fleet.akatsuki, fleet.hibiki, fleet.inazuma, fleet.ikazuchi).stream()
                    .allMatch(BasicEntityShip::isOrderedToSit), "Seat propagates without dismounting");
            fleet.assertFull();
            CompoundTag saved = new CompoundTag();
            helper.assertTrue(fleet.akatsuki.save(saved), "Stack must save");
            var loaded = (EntityDestroyerAkatsuki) EntityType.loadEntityRecursive(saved, helper.getLevel(), e -> e);
            helper.assertTrue(loaded != null && loaded.getRiderType() == 7 && loaded.getRidingState() == 1
                            && loaded.getPassengers().size() == 3,
                    "Recursive vanilla passenger load restores graph and derived state");
            for (Entity rider : loaded.getPassengers()) {
                helper.assertTrue(((com.lulan.shincolle.entity.IShipRiderType) rider).getRiderType() == 7,
                        "Restored passenger derives composition immediately");
            }
            for (Entity rider : loaded.getPassengers()) {
                rider.discard();
            }
            loaded.discard();
            helper.succeed();
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 100)
    public static void stackAndRaidenMoraleRiseOnThirtyTwoTickBoundary(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet stack = new Fleet(helper);
            stack.boardFull();
            Fleet pair = new Fleet(helper);
            helper.assertTrue(pair.ikazuchi.startRiding(pair.inazuma), "Morale pair fixture");
            var members = List.of(stack.akatsuki, stack.hibiki, stack.inazuma, stack.ikazuchi,
                    pair.inazuma, pair.ikazuchi);
            for (BasicEntityShip ship : members) ship.setMorale(0);
            helper.onEachTick(() -> {
                if (stack.akatsuki.tickCount < 33) return;
                for (BasicEntityShip ship : members) {
                    helper.assertTrue(ship.getMorale() >= 100, "Each combined ship gains morale");
                }
                helper.succeed();
            });
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void divisionSixPositionsAndBodyYawFollowMount(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            fleet.boardFull();
            fleet.akatsuki.yBodyRot = 90;
            fleet.akatsuki.yBodyRotO = 80;
            fleet.akatsuki.setYRot(100);
            fleet.akatsuki.yRotO = 95;
            fleet.akatsuki.setStateEmotion(ID.S.Emotion, ID.Emotion.NORMAL, false);
            for (boolean sitting : List.of(false, true)) {
                fleet.akatsuki.setEntitySit(sitting);
                for (Entity rider : fleet.akatsuki.getPassengers()) fleet.akatsuki.positionRider(rider);
                seat(helper, fleet.akatsuki, fleet.hibiki, 0.2, (sitting ? 0.22 : 0.68) - 0.45);
                seat(helper, fleet.akatsuki, fleet.inazuma, 0.48, (sitting ? -0.08 : 0.68) + 0.1);
                seat(helper, fleet.akatsuki, fleet.ikazuchi, 0.68, (sitting ? -0.08 : 0.68) + 0.6);
                for (BasicEntityShip rider : List.of(fleet.hibiki, fleet.inazuma, fleet.ikazuchi)) {
                    helper.assertTrue(rider.yBodyRot == 90 && rider.yBodyRotO == 80
                                    && rider.getYRot() == 100 && rider.yRotO == 95,
                            "Body and entity yaw, including previous frame, follow mount");
                }
            }
            fleet.inazuma.stopRiding();
            fleet.akatsuki.positionRider(fleet.ikazuchi);
            helper.assertTrue(Math.abs(fleet.ikazuchi.getX() - fleet.akatsuki.getX()) < 0.0001
                            && Math.abs(fleet.ikazuchi.getY() - fleet.akatsuki.getY()
                            - fleet.akatsuki.getPassengersRidingOffset() - fleet.ikazuchi.getMyRidingOffset()) < 0.0001,
                    "Thunder without lightning uses ordinary mount position, not stale coordinates");
            helper.succeed();
        }, new Vec3(4, 12, 4));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void raidenPositionsAndBodyYawFollowLightning(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            helper.assertTrue(fleet.ikazuchi.startRiding(fleet.inazuma), "Raiden position fixture");
            fleet.inazuma.yBodyRot = 90;
            fleet.inazuma.yBodyRotO = 80;
            fleet.inazuma.setYRot(100);
            fleet.inazuma.yRotO = 95;
            for (boolean sitting : List.of(false, true)) {
                fleet.inazuma.setEntitySit(sitting);
                for (int emotion : List.of((int) ID.Emotion.NORMAL, (int) ID.Emotion.BORED)) {
                    fleet.inazuma.setStateEmotion(ID.S.Emotion, emotion, false);
                    fleet.inazuma.positionRider(fleet.ikazuchi);
                    seat(helper, fleet.inazuma, fleet.ikazuchi, 0.2,
                            (sitting ? 0.26 : 0.68) + (emotion == ID.Emotion.BORED ? -0.6 : -0.45));
                    helper.assertTrue(fleet.ikazuchi.yBodyRot == 90 && fleet.ikazuchi.yBodyRotO == 80
                                    && fleet.ikazuchi.getYRot() == 100 && fleet.ikazuchi.yRotO == 95,
                            "Thunder follows lightning yaw");
                }
            }
            helper.succeed();
        }, new Vec3(4, 12, 4));
    }

    private static void seat(GameTestHelper helper, BasicEntityShip mount, BasicEntityShip rider,
                             double x, double y) {
        helper.assertTrue(Math.abs(rider.getX() - mount.getX() - x) < 0.0001
                        && Math.abs(rider.getY() - mount.getY() - rider.getMyRidingOffset() - y) < 0.0001
                        && Math.abs(rider.getZ() - mount.getZ()) < 0.0001,
                "Seat must match original offset: " + rider.getType() + " at " + rider.position());
    }

    private static void firstAttempt(GameTestHelper helper, java.util.function.Consumer<Fleet> setup,
                                     java.util.function.Consumer<Fleet> verify) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            setup.accept(fleet);
            helper.onEachTick(() -> {
                if (fleet.akatsuki.tickCount < 128) return;
                helper.assertTrue(fleet.akatsuki.tickCount == 128, "Observe first attempt only");
                verify.accept(fleet);
                helper.succeed();
            });
        }, new Vec3(2, 12, 2), new Vec3(6, 12, 6));
    }

    private static void retention(GameTestHelper helper, java.util.function.Consumer<Fleet> change,
                                  int expected) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Fleet fleet = new Fleet(helper);
            fleet.boardFull();
            change.accept(fleet);
            helper.onEachTick(() -> {
                if (fleet.akatsuki.tickCount < 33) return;
                helper.assertTrue(fleet.akatsuki.getRiderType() == expected,
                        "Fleet retention must resolve within 32 ticks: expected " + expected
                                + ", actual " + fleet.akatsuki.getRiderType());
                helper.succeed();
            });
        }, new Vec3(4, 12, 4));
    }

    private static int cooldown(Entity entity) {
        try {
            Field field = Entity.class.getDeclaredField("boardingCooldown");
            field.setAccessible(true);
            return field.getInt(entity);
        } catch (ReflectiveOperationException error) {
            throw new GameTestAssertException("Cannot inspect initial boarding cooldown: " + error);
        }
    }

    private static final class Fleet {
        final GameTestHelper helper;
        final GameTestEntities entities;
        final FakePlayer owner;
        final FormationGameTestOwner online;
        final CapaTeitoku capa;
        final int uid = NEXT_UID.getAndAdd(10);
        final EntityDestroyerAkatsuki akatsuki;
        final EntityDestroyerHibiki hibiki;
        final EntityDestroyerInazuma inazuma;
        final EntityDestroyerIkazuchi ikazuchi;

        Fleet(GameTestHelper helper) {
            this.helper = helper;
            this.entities = GameTestEntities.open(helper);
            this.owner = FakePlayerFactory.get(helper.getLevel(), new GameProfile(UUID.randomUUID(), "div6_owner"));
            this.owner.moveTo(helper.absoluteVec(new Vec3(4, 22, 4)));
            helper.getLevel().addNewPlayer(this.owner);
            this.online = new FormationGameTestOwner(this.owner);
            GameTestEntities.onCompletion(helper, () -> {
                online.close();
                helper.getLevel().removePlayerImmediately(this.owner, Entity.RemovalReason.DISCARDED);
            }, "division six owner");
            this.capa = this.owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElseThrow(
                    () -> new GameTestAssertException("Owner capability missing"));
            this.capa.setPlayerUID(this.uid);
            this.akatsuki = add(ModEntities.DESTROYER_AKATSUKI.get(), 0);
            this.hibiki = add(ModEntities.DESTROYER_HIBIKI.get(), 1);
            this.inazuma = add(ModEntities.DESTROYER_INAZUMA.get(), 2);
            this.ikazuchi = add(ModEntities.DESTROYER_IKAZUCHI.get(), 3);
        }

        void team(int team, BasicEntityShip... members) {
            for (int slot = 0; slot < CapaTeitoku.SLOT_NUM; slot++) {
                this.capa.setTeamMember(team, slot, slot < members.length ? members[slot].getShipUID() : 0);
            }
        }

        void boardFull() {
            for (BasicEntityShip rider : List.of(this.hibiki, this.inazuma, this.ikazuchi)) {
                this.helper.assertTrue(rider.startRiding(this.akatsuki), "Direct stack fixture must board");
            }
            assertFull();
        }

        <T extends BasicEntityShip> T add(EntityType<T> type, int slot) {
            T ship = this.entities.add(type.create(this.helper.getLevel()));
            ship.setOwnerUUID(this.owner.getUUID());
            ship.setPlayerUID(this.uid);
            ship.setShipUID(this.uid + slot + 1);
            ship.setStateMinor(ID.M.NumGrudge, 100_000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setEntitySit(false);
            ship.setStateMinor(ID.M.CraneState, 0);
            ship.calcShipAttributes(31, false);
            ship.setHealth(ship.getMaxHealth());
            ship.setInvulnerable(true);
            ship.setNoGravity(true);
            ship.moveTo(this.helper.absoluteVec(new Vec3(3 + slot * 0.6, 12, 4)));
            GameTestEntities.removeAllGoalsEachTick(this.helper, ship);
            this.helper.assertTrue(this.helper.getLevel().addFreshEntity(ship), "Fleet ship must spawn");
            this.capa.setTeamMember(0, slot, ship.getShipUID());
            this.capa.setTeamSID(0, slot, ship.getId());
            this.helper.assertTrue(ship.getOwner() == this.owner && ship.getPlayerUID() == this.uid
                            && this.capa.isShipInTeam(0, ship.getShipUID()) && !ship.isOrderedToSit()
                            && !ship.getStateFlag(ID.F.NoFuel) && ship.getHealth() > ship.getMaxHealth() * 0.5,
                    "Owner, fleet, standing, fuel and health fixture must hold");
            return ship;
        }

        void assertFull() {
            this.helper.assertTrue(this.hibiki.getVehicle() == this.akatsuki
                            && this.inazuma.getVehicle() == this.akatsuki
                            && this.ikazuchi.getVehicle() == this.akatsuki && this.akatsuki.getRiderType() == 7,
                    "All three must be direct passengers with composition 7");
            this.helper.assertTrue(this.akatsuki.getRidingState() == 1 && this.hibiki.getRidingState() == 2
                            && this.inazuma.getRidingState() == 3 && this.ikazuchi.getRidingState() == 2,
                    "Derived riding poses must match composition 7");
        }
    }
}
