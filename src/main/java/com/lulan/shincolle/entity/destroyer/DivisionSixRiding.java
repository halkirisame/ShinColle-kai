package com.lulan.shincolle.entity.destroyer;

import com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules;
import com.lulan.shincolle.ai.domain.riding.DivisionSixFleetRules.Passenger;
import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipRiderType;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.utility.TeamHelper;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** Minecraft boundary for the existing passenger graph, without saved or synced flags. */
final class DivisionSixRiding {
    private DivisionSixRiding() {
    }

    static Passenger passenger(Entity entity) {
        if (entity instanceof EntityDestroyerHibiki) return Passenger.HIBIKI;
        if (entity instanceof EntityDestroyerInazuma) return Passenger.INAZUMA;
        if (entity instanceof EntityDestroyerIkazuchi) return Passenger.IKAZUCHI;
        return null;
    }

    static Set<Passenger> aboard(EntityDestroyerAkatsuki akatsuki) {
        var aboard = EnumSet.noneOf(Passenger.class);
        for (Entity rider : akatsuki.getPassengers()) {
            Passenger member = passenger(rider);
            if (member != null) aboard.add(member);
        }
        return aboard;
    }

    static int riderType(BasicEntityShip ship) {
        return ship.getVehicle() instanceof EntityDestroyerAkatsuki akatsuki ? akatsuki.getRiderType() : 0;
    }

    static boolean ready(BasicEntityShip ship) {
        return ship.isAlive() && !ship.isOrderedToSit() && !ship.getStateFlag(ID.F.NoFuel)
                && ship.getStateMinor(ID.M.CraneState) == 0;
    }

    static void alignPassenger(BasicEntityShip mount, Entity passenger) {
        if (passenger instanceof BasicEntityShip ship && passenger instanceof IShipRiderType) {
            ship.yBodyRot = mount.yBodyRot;
            ship.yBodyRotO = mount.yBodyRotO;
            ship.setYRot(mount.getYRot());
            ship.yRotO = mount.yRotO;
        }
    }

    static void dismount(BasicEntityShip ship, Entity vehicle) {
        if (ship instanceof EntityDestroyerAkatsuki) {
            ship.ejectPassengers();
        } else if (vehicle instanceof EntityDestroyerAkatsuki akatsuki) {
            akatsuki.ejectPassengers();
        } else if (ship instanceof EntityDestroyerIkazuchi && vehicle instanceof EntityDestroyerInazuma) {
            ship.stopRiding();
        } else if (ship instanceof EntityDestroyerInazuma) {
            for (Entity rider : ship.getPassengers()) {
                if (rider instanceof EntityDestroyerIkazuchi) rider.stopRiding();
            }
        }
        if (ship instanceof EntityDestroyerAkatsuki && ship.getStateMinor(ID.M.CraneState) > 0) {
            ship.stopRiding();
        }
    }

    static void tick(BasicEntityShip ship) {
        if (ship.level().isClientSide() || ship.tickCount % 32 != 0) return;
        if (ship.getStateFlag(ID.F.NoFuel) || ship.getStateMinor(ID.M.CraneState) > 0) {
            dismount(ship, ship.getVehicle());
        }
        if (ship instanceof EntityDestroyerAkatsuki akatsuki) {
            tickAkatsuki(akatsuki);
        } else if (ship instanceof EntityDestroyerIkazuchi thunder) {
            if (thunder.isRaiden()) addMorale(thunder);
            if (ship.tickCount % 128 == 0) tryRaiden(thunder);
        } else if (ship instanceof EntityDestroyerInazuma lightning) {
            if (lightning.isRaiden()) addMorale(lightning);
            if (ship.tickCount % 128 == 0) tryRaiden(lightning);
        }
    }

    private static void addMorale(BasicEntityShip ship) {
        if (ship.getMorale() < (int) (ID.Morale.L_Excited * 1.5F)) ship.addMorale(100);
    }

    private static List<DivisionSixFleetRules.Fleet> fleets(EntityDestroyerAkatsuki akatsuki,
                                                          BasicEntityShip candidate) {
        var owner = ServerDataManager.getPlayerByUID(akatsuki.getPlayerUID());
        if (owner == null) return null;
        var capa = owner.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        if (capa == null) return null;
        var result = new ArrayList<DivisionSixFleetRules.Fleet>();
        for (int team = 0; team < CapaTeitoku.TEAM_NUM; team++) {
            var members = EnumSet.noneOf(Passenger.class);
            for (Entity rider : akatsuki.getPassengers()) {
                Passenger member = passenger(rider);
                if (member != null && capa.isShipInTeam(team, ((BasicEntityShip) rider).getShipUID())) {
                    members.add(member);
                }
            }
            if (candidate != null && capa.isShipInTeam(team, candidate.getShipUID())) {
                members.add(passenger(candidate));
            }
            result.add(new DivisionSixFleetRules.Fleet(capa.isShipInTeam(team, akatsuki.getShipUID()), members));
        }
        return result;
    }

    private static void tickAkatsuki(EntityDestroyerAkatsuki akatsuki) {
        Set<Passenger> aboard = aboard(akatsuki);
        if (!DivisionSixFleetRules.isValid(aboard)) {
            akatsuki.ejectPassengers();
        } else {
            var fleets = fleets(akatsuki, null);
            if (fleets != null) {
                var retained = DivisionSixFleetRules.retained(fleets, aboard);
                for (Entity rider : akatsuki.getPassengers()) {
                    Passenger member = passenger(rider);
                    if (member != null && !retained.contains(member)) rider.stopRiding();
                }
            }
        }
        if (akatsuki.getRiderType() != 0) {
            addMorale(akatsuki);
            for (Entity rider : akatsuki.getPassengers()) {
                if (rider instanceof BasicEntityShip ship) addMorale(ship);
            }
        }
        if (akatsuki.tickCount % 128 == 0) tryDivisionSix(akatsuki);
    }

    private static void tryDivisionSix(EntityDestroyerAkatsuki akatsuki) {
        if (!ready(akatsuki) || akatsuki.isPassenger() || akatsuki.getRiderType() == 7
                || akatsuki.getHealth() <= akatsuki.getMaxHealth() * 0.5F) return;
        if (fleets(akatsuki, null) == null) return;
        var candidates = akatsuki.level().getEntitiesOfClass(BasicEntityShip.class,
                akatsuki.getBoundingBox().inflate(6, 5, 6), candidate -> passenger(candidate) != null
                        && ready(candidate) && TeamHelper.checkSameOwner(akatsuki, candidate)
                        && (!candidate.isPassenger() || candidate instanceof EntityDestroyerIkazuchi
                        && candidate.getVehicle() instanceof EntityDestroyerInazuma)
                        && (candidate.getPassengers().isEmpty() || candidate instanceof EntityDestroyerInazuma
                        && allIkazuchi(candidate.getPassengers())));
        candidates.sort(Comparator.comparingDouble(akatsuki::distanceToSqr));
        for (Passenger next : Passenger.values()) {
            if (aboard(akatsuki).contains(next)) continue;
            BasicEntityShip selected = null;
            for (BasicEntityShip candidate : candidates) {
                if (passenger(candidate) != next) continue;
                var fleets = fleets(akatsuki, candidate);
                if (DivisionSixFleetRules.canJoin(fleets, aboard(akatsuki), next)) {
                    selected = candidate;
                    break;
                }
            }
            if (selected == null || !selected.startRiding(akatsuki)) break;
        }
        for (Entity rider : akatsuki.getPassengers()) {
            if (rider instanceof EntityDestroyerInazuma) {
                for (Entity nested : rider.getPassengers()) {
                    if (nested instanceof EntityDestroyerIkazuchi) nested.stopRiding();
                }
            }
        }
    }

    private static boolean allIkazuchi(List<Entity> passengers) {
        for (int i = 0, n = passengers.size(); i < n; i++) {
            if (!(passengers.get(i) instanceof EntityDestroyerIkazuchi)) {
                return false;
            }
        }
        return true;
    }

    private static void tryRaiden(BasicEntityShip initiator) {
        if (!ready(initiator) || initiator.isPassenger() || riderType(initiator) != 0
                || initiator.getHealth() <= initiator.getMaxHealth() * 0.5F) return;
        if (initiator instanceof EntityDestroyerIkazuchi thunder && thunder.isRaiden()
                || initiator instanceof EntityDestroyerInazuma lightning && lightning.isRaiden()) return;
        var candidates = initiator.level().getEntitiesOfClass(BasicEntityShip.class,
                initiator.getBoundingBox().inflate(4, 4, 4), candidate ->
                        (initiator instanceof EntityDestroyerIkazuchi && candidate instanceof EntityDestroyerInazuma
                        || initiator instanceof EntityDestroyerInazuma && candidate instanceof EntityDestroyerIkazuchi)
                        && ready(candidate) && !candidate.isPassenger() && riderType(candidate) == 0
                        && candidate.getPassengers().isEmpty() && TeamHelper.checkSameOwner(initiator, candidate));
        candidates.sort(Comparator.comparingDouble(initiator::distanceToSqr));
        if (!candidates.isEmpty()) {
            BasicEntityShip candidate = candidates.get(0);
            if (initiator instanceof EntityDestroyerIkazuchi) {
                initiator.startRiding(candidate);
            } else if (initiator.getPassengers().isEmpty()) {
                candidate.startRiding(initiator);
            }
        }
    }
}
