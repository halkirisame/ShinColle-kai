package com.lulan.shincolle.gametest;

import com.lulan.shincolle.ai.ShipFollowOwnerGoal;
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
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class DivisionSixFollowGameTests {
    private static final AtomicInteger NEXT_UID = new AtomicInteger(95_000_000);

    private DivisionSixFollowGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft",
            batch = "isolated_division_six_follow", timeoutTicks = 240)
    public static void combinedAkatsukiFollowsOwnerAfterControlFlagBoundary(GameTestHelper helper) {
        follow(helper, true);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft",
            batch = "isolated_raiden_follow", timeoutTicks = 240)
    public static void combinedInazumaFollowsOwnerAfterControlFlagBoundary(GameTestHelper helper) {
        follow(helper, false);
    }

    private static void follow(GameTestHelper helper, boolean divisionSix) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            Scene scene = new Scene(helper, divisionSix);
            helper.onEachTick(scene::tick);
        }, new Vec3(1, 12, 1), new Vec3(12, 12, 4), new Vec3(23, 12, 8));
    }

    /** Keeps every normal goal and lets the server tick both the base and its passengers. */
    private static final class Scene {
        private final GameTestHelper helper;
        private final GameTestEntities entities;
        private final int uid = NEXT_UID.getAndAdd(10);
        private final List<BasicEntityShip> ships = new ArrayList<>();
        private final List<Vec3> starts = new ArrayList<>();
        private final FakePlayer owner;
        private final BasicEntityShip base;
        private final boolean divisionSix;
        private double releasedX;
        private boolean observedFollow;

        Scene(GameTestHelper helper, boolean divisionSix) {
            this.helper = helper;
            this.divisionSix = divisionSix;
            this.entities = GameTestEntities.open(helper);
            Map<BlockPos, BlockState> floor = new LinkedHashMap<>();
            GameTestEntities.onCompletion(helper, () -> floor.forEach((pos, state) ->
                    helper.getLevel().setBlock(pos, state, 2)), "follow floor");
            for (BlockPos relative : BlockPos.betweenClosed(new BlockPos(1, 11, 1), new BlockPos(23, 11, 8))) {
                BlockPos pos = helper.absolutePos(relative).immutable();
                floor.put(pos, helper.getLevel().getBlockState(pos));
                helper.getLevel().setBlock(pos, Blocks.STONE.defaultBlockState(), 2);
            }
            this.owner = FakePlayerFactory.get(helper.getLevel(),
                    new GameProfile(UUID.randomUUID(), "combined_follow"));
            this.owner.moveTo(helper.absoluteVec(new Vec3(5, 12, 4)));
            helper.getLevel().addNewPlayer(this.owner);
            var online = new FormationGameTestOwner(this.owner);
            GameTestEntities.onCompletion(helper, () -> {
                online.close();
                helper.getLevel().removePlayerImmediately(this.owner, Entity.RemovalReason.DISCARDED);
            }, "combined follow owner");
            var capa = this.owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElseThrow(
                    () -> new GameTestAssertException("Owner capability missing"));
            capa.setPlayerUID(this.uid);
            if (divisionSix) {
                this.base = add(ModEntities.DESTROYER_AKATSUKI.get());
                add(ModEntities.DESTROYER_HIBIKI.get());
            } else {
                this.base = add(ModEntities.DESTROYER_INAZUMA.get());
            }
            if (divisionSix) add(ModEntities.DESTROYER_INAZUMA.get());
            add(ModEntities.DESTROYER_IKAZUCHI.get());
            for (int slot = 0; slot < this.ships.size(); slot++) {
                capa.setTeamMember(0, slot, this.ships.get(slot).getShipUID());
                helper.assertTrue(capa.isShipInTeam(0, this.ships.get(slot).getShipUID()),
                        "Combination fleet fixture must hold");
            }
        }

        private <T extends BasicEntityShip> T add(EntityType<T> type) {
            T ship = this.entities.add(type.create(this.helper.getLevel()));
            int slot = this.ships.size();
            ship.setOwnerUUID(this.owner.getUUID());
            ship.setPlayerUID(this.uid);
            ship.setShipUID(this.uid + slot + 1);
            ship.setStateMinor(ID.M.NumGrudge, 100_000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setEntitySit(false);
            ship.setStateFlag(ID.F.PassiveAI, true);
            ship.setStateFlag(ID.F.PickItem, false);
            ship.setStateMinor(ID.M.CraneState, 0);
            ship.setStateMinor(ID.M.FormatType, 0);
            ship.setStateMinor(ID.M.FollowMin, 1);
            ship.setStateMinor(ID.M.FollowMax, 2);
            ship.calcShipAttributes(31, false);
            ship.setHealth(ship.getMaxHealth());
            ship.setInvulnerable(true);
            Vec3 at = this.helper.absoluteVec(new Vec3(4 + slot * 0.6, 12, 4));
            ship.moveTo(at);
            this.starts.add(at);
            this.ships.add(ship);
            this.helper.assertTrue(this.helper.getLevel().addFreshEntity(ship), "Follow ship must spawn");
            this.helper.assertTrue(ship.getOwner() == this.owner && !ship.isOrderedToSit()
                            && !ship.getStateFlag(ID.F.NoFuel) && ship.getStateMinor(ID.M.NumGrudge) > 0
                            && ship.getStateMinor(ID.M.CraneState) == 0 && ship.getHealth() == ship.getMaxHealth()
                            && ship.getStateMinor(ID.M.FormatType) == 0
                            && ship.getStateMinor(ID.M.FollowMin) == 1 && ship.getStateMinor(ID.M.FollowMax) == 2
                            && ship.getStateFlag(ID.F.CanFollow),
                    "Owner, fuel, standing, crane, health and follow settings must hold");
            return ship;
        }

        void tick() {
            int now = this.base.tickCount;
            if (now <= 140) {
                // Only setup is pinned: no goals, flags or entity ticks are replaced.
                for (int slot = 0; slot < this.ships.size(); slot++) {
                    BasicEntityShip ship = this.ships.get(slot);
                    if (ship.isPassenger()) continue;
                    ship.getNavigation().stop();
                    ship.setDeltaMovement(Vec3.ZERO);
                    ship.moveTo(this.starts.get(slot));
                }
                if (now == 128 || now == 140) assertCombined();
                if (now == 140) {
                    this.helper.assertTrue(this.base.getNavigation().isDone(), "No pre-existing path at release");
                    this.releasedX = this.base.getX();
                    this.owner.moveTo(this.base.position().add(10, 0, 0));
                    this.helper.assertTrue(this.base.distanceToSqr(this.owner) > 90,
                            "Owner must leave follow-start range after combination and control-flag updates");
                }
                return;
            }
            assertCombined();
            boolean following = MovementPlanParityGameTests.selector(this.base).getRunningGoals()
                    .anyMatch(goal -> goal.getGoal() instanceof ShipFollowOwnerGoal);
            this.observedFollow |= following;
            if (following && this.base.getX() - this.releasedX > 1) {
                this.helper.assertTrue(this.base.getControllingPassenger() == null,
                        "Combined ship passengers must not control the base");
                this.helper.succeed();
            } else if (now >= 180) {
                this.helper.assertTrue(false, "Combined base did not start following after owner left: tick="
                        + now + " followObserved=" + this.observedFollow + " dx="
                        + (this.base.getX() - this.releasedX) + " controller="
                        + this.base.getControllingPassenger());
            }
        }

        private void assertCombined() {
            this.helper.assertTrue(this.base.getPassengers().size() == (this.divisionSix ? 3 : 1)
                            && this.ships.stream().filter(ship -> ship != this.base)
                            .allMatch(ship -> ship.getVehicle() == this.base),
                    "Automatic combination must persist across normal ticks");
            this.helper.assertTrue(this.divisionSix
                            ? this.base instanceof EntityDestroyerAkatsuki akatsuki && akatsuki.getRiderType() == 7
                            && this.base.getFirstPassenger() instanceof EntityDestroyerHibiki
                            : this.base instanceof EntityDestroyerInazuma inazuma && inazuma.isRaiden()
                            && this.base.getFirstPassenger() instanceof EntityDestroyerIkazuchi,
                    "Expected composition and first Mob passenger must hold");
        }
    }
}
