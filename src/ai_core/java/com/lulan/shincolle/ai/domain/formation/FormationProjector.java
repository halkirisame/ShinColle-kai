package com.lulan.shincolle.ai.domain.formation;

import com.lulan.shincolle.ai.domain.movement.FormationSlot;
import java.util.List;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.LOAD_PREPARATION;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.OWNER_UNAVAILABLE;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.MEMBERSHIP_UNAVAILABLE;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.MEMBERS_UNRESOLVED;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.NOT_MEMBER;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.FORMATION_DISABLED;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.INSUFFICIENT_LIVING_MEMBERS;
import static com.lulan.shincolle.ai.domain.formation.FormationProjection.Reason.INVALID_OBSERVATION;

/** Projects the official team using only the members actually resolved in its level. */
public final class FormationProjector {
    private FormationProjector() { }
    public enum Membership { OWNER_UNAVAILABLE, UNAVAILABLE, MEMBER, NOT_MEMBER }
    public enum Resolution { ALIVE, DEAD, UNRESOLVED }
    public record Member(FormationSlot slot, int uid, Resolution resolution, float movement) { }
    public record Observation(boolean registered, Membership membership, int teamFormat,
                              int hostUid, List<Member> members) {
        public Observation { members = List.copyOf(members); }
    }

    public static FormationProjection project(Observation facts) {
        if (!facts.registered()) return new FormationProjection.Pending(LOAD_PREPARATION);
        if (facts.membership() == Membership.OWNER_UNAVAILABLE)
            return new FormationProjection.Pending(OWNER_UNAVAILABLE);
        if (facts.membership() == Membership.UNAVAILABLE)
            return new FormationProjection.Pending(MEMBERSHIP_UNAVAILABLE);
        if (facts.membership() == Membership.NOT_MEMBER) return new FormationProjection.Inactive(NOT_MEMBER);
        if (facts.teamFormat() == 0) return new FormationProjection.Inactive(FORMATION_DISABLED);
        var pattern = FormationPattern.fromLegacy(facts.teamFormat());
        if (pattern.isEmpty()) return new FormationProjection.Pending(INVALID_OBSERVATION);
        List<Member> members = facts.members();
        if (members.size() > FormationSlot.LAST + 1) {
            return new FormationProjection.Pending(INVALID_OBSERVATION);
        }
        int slotMask = 0;
        int seenCount = 0;
        int uid0 = 0, uid1 = 0, uid2 = 0, uid3 = 0, uid4 = 0;
        int alive = 0, compacted = -1;
        boolean unresolved = false;
        float minMovement = 10F;
        Member host = null;
        for (int i = 0, size = members.size(); i < size; i++) {
            Member member = members.get(i);
            int uid = member.uid();
            float movement = member.movement();
            int slotBit = 1 << member.slot().index();
            if (uid <= 0 || (slotMask & slotBit) != 0 || !Float.isFinite(movement) || movement < 0F) {
                return new FormationProjection.Pending(INVALID_OBSERVATION);
            }
            if ((seenCount > 0 && uid == uid0) || (seenCount > 1 && uid == uid1)
                    || (seenCount > 2 && uid == uid2) || (seenCount > 3 && uid == uid3)
                    || (seenCount > 4 && uid == uid4)) {
                return new FormationProjection.Pending(INVALID_OBSERVATION);
            }
            switch (seenCount++) {
                case 0 -> uid0 = uid;
                case 1 -> uid1 = uid;
                case 2 -> uid2 = uid;
                case 3 -> uid3 = uid;
                case 4 -> uid4 = uid;
                default -> { }
            }
            slotMask |= slotBit;
            if (uid == facts.hostUid()) host = member;
            Resolution res = member.resolution();
            if (res == Resolution.UNRESOLVED) unresolved = true;
            else if (res == Resolution.ALIVE) {
                if (uid == facts.hostUid()) compacted = alive;
                alive++;
                if (movement < minMovement) minMovement = movement;
            }
        }
        if (host == null) return new FormationProjection.Pending(INVALID_OBSERVATION);
        if (alive < 5) return unresolved ? new FormationProjection.Pending(MEMBERS_UNRESOLVED)
                : new FormationProjection.Inactive(INSUFFICIENT_LIVING_MEMBERS);
        if (host.resolution() != Resolution.ALIVE) return new FormationProjection.Pending(MEMBERS_UNRESOLVED);
        FormationSlot slot = pattern.get() == FormationPattern.DIAMOND && alive == 5
                ? new FormationSlot(compacted) : host.slot();
        return new FormationProjection.Active(pattern.get(), slot, minMovement);
    }
}
