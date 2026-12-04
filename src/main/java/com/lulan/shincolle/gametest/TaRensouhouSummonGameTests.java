package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.battleship.EntityBattleshipTa;
import com.lulan.shincolle.entity.other.EntityRensouhou;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class TaRensouhouSummonGameTests {
    private TaRensouhouSummonGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_ta_summon")
    public static void taLightAttackSelectsRegisteredSummonTypeWithoutDirectDamage(GameTestHelper helper) {
        Vec3 at = new Vec3(4D, 4D, 4D);
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                EntityBattleshipTa ship = entities.add(ModEntities.BB_TA.get().create(helper.getLevel()));
                helper.assertTrue(ship != null, "Could not create Ta");
                ship.moveTo(helper.absoluteVec(at));
                ship.setStateMinor(ID.M.NumGrudge, 10000);
                ship.setStateFlag(ID.F.NoFuel, false);
                RecordingTarget target = entities.add(new RecordingTarget(helper.getLevel()));
                target.moveTo(helper.absoluteVec(at.add(2D, 0D, 0D)));
                for (int bit : new int[]{1, 0}) {
                    ship.setStateEmotion(ID.S.State, bit, false);
                    ship.setNumServant(1);
                    ship.setStateMinor(ID.M.NumAmmoLight, 1000);
                    helper.assertTrue(ship.getStateEmotion(ID.S.State) == bit && ship.getNumServant() == 1
                            && ship.getStateMinor(ID.M.NumAmmoLight) == 1000
                            && ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel),
                            "Summon fixture was not applied");
                    boolean attacked = ship.attackEntityWithAmmo(target);
                    List<EntityRensouhou> summons = helper.getLevel().getEntitiesOfClass(EntityRensouhou.class,
                            ship.getBoundingBox().inflate(2D));
                    summons.forEach(entities::add);
                    helper.assertTrue(attacked && summons.size() == 1, "Ta must summon exactly one turret");
                    EntityRensouhou summon = summons.get(0);
                    helper.assertTrue(summon.getType() == (bit == 1
                            ? ModEntities.RENSOUHOU.get() : ModEntities.RENSOUHOU_S.get()),
                            "Ta appearance bit0 must select the registered summon type");
                    helper.assertTrue(summon.getTarget() == target, "Summon target was lost");
                    helper.assertTrue(ship.getNumServant() == 0, "Summon stock must be consumed");
                    helper.assertTrue(ship.getStateMinor(ID.M.NumAmmoLight) == 1000 - 4 * ship.getAmmoConsumption(),
                            "Summon must consume four light ammunition costs");
                    helper.assertTrue(target.hits == 0, "Summoning must not directly hurt the target");
                    summon.discard();
                    helper.assertTrue(!ship.attackEntityWithAmmo(target), "Empty stock must reject the attack");
                    helper.assertTrue(helper.getLevel().getEntitiesOfClass(EntityRensouhou.class,
                            ship.getBoundingBox().inflate(2D)).isEmpty(), "Empty stock must not summon");
                    helper.assertTrue(ship.getStateMinor(ID.M.NumAmmoLight) == 1000 - 8 * ship.getAmmoConsumption(),
                            "Keep the ammunition-before-stock order");
                }
                ship.setNumServant(1);
                ship.setStateMinor(ID.M.NumAmmoLight, 0);
                helper.assertTrue(!ship.attackEntityWithAmmo(target) && ship.getNumServant() == 1,
                        "Insufficient ammunition must not consume stock");
                helper.succeed();
            }
        }, at);
    }

    private static final class RecordingTarget extends Cow {
        int hits;

        RecordingTarget(Level level) {
            super(EntityType.COW, level);
        }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            this.hits++;
            return false;
        }
    }
}
