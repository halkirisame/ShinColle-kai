package com.lulan.shincolle.gametest;

import com.lulan.shincolle.api.attribute.ShipAttributeLayout;
import com.lulan.shincolle.api.attribute.ShipAttributeValues;
import com.lulan.shincolle.api.equipment.IShipEquipment;
import com.lulan.shincolle.api.equipment.ResolvedShipEquipment;
import com.lulan.shincolle.api.equipment.ShipEquipmentContext;
import com.lulan.shincolle.api.experimental.equipment.ShipEquipmentHitCallback;
import com.lulan.shincolle.entity.BasicEntityAirplane;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.IShipAttackBase;
import com.lulan.shincolle.entity.battleship.EntityBattleshipRe;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.equip.ShipEquipmentResolver;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.item.BasicEquip;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.CombatHelper;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipSpecialAttackRemainingGameTests {
    private ShipSpecialAttackRemainingGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void heavyAircraftLaunchesWithoutImmediateDamage(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                BasicEntityShip host = ship(helper, entities, ModEntities.BB_RE.get(), new Vec3(1, 8, 2));
                BasicEntityAirplane plane = entities.add(ModEntities.AIRPLANE_T.get().create(helper.getLevel()));
                plane.setHost(host);
                plane.setPos(host.position());
                normal(helper, host);
                normal(helper, plane);
                host.getMissileData(4).type = 2;
                CaptureCow target = cow(helper, entities, new Vec3(15, 6, 2));
                helper.getLevel().addFreshEntity(plane);
                helper.assertTrue(plane.attackEntityWithHeavyAmmo(target), "Heavy launch rejected");
                List<EntityAbyssMissile> missiles = helper.getLevel().getEntitiesOfClass(EntityAbyssMissile.class,
                        plane.getBoundingBox().inflate(2));
                for (EntityAbyssMissile missile : missiles) entities.add(missile);
                helper.assertTrue(missiles.size() == 1, "Heavy aircraft must create one missile");
                helper.assertTrue(target.hits.isEmpty() && target.getHealth() == target.getMaxHealth(),
                        "Launch must not hurt immediately");
                EntityAbyssMissile missile = missiles.get(0);
                helper.assertTrue(missile.getMissileType() == 2 && missile.getHostEntity() == plane,
                        "Aircraft missile type or ownership changed");
                close(helper, missile.getY(), plane.getY() - 0.8, "Launch height");
                helper.succeed();
            }
        }, new Vec3(1, 8, 2), new Vec3(15, 6, 2));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void heavyAircraftDispatchesMotherEquipmentOnlyOnImpact(GameTestHelper helper) throws Exception {
        Field global = ShipEquipmentResolver.class.getDeclaredField("GLOBAL");
        global.setAccessible(true);
        Object resolver = global.get(null);
        Field lookup = ShipEquipmentResolver.class.getDeclaredField("directItemLookup");
        lookup.setAccessible(true);
        Object previous = lookup.get(resolver);
        Hook equipment = new Hook();
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            // A synchronous lookup override avoids registering a test item in the frozen game registry.
            lookup.set(resolver, (Function<ItemStack, IShipEquipment>) stack ->
                    stack.is(Items.STICK) ? equipment : null);
            BasicEntityShip host = ship(helper, entities, ModEntities.BB_RE.get(), new Vec3(1, 8, 2));
            host.getCapaShipInventory().setStackInSlot(0, new ItemStack(Items.STICK));
            BasicEntityAirplane plane = entities.add(ModEntities.AIRPLANE_T.get().create(helper.getLevel()));
            plane.setHost(host);
            plane.setPos(host.position());
            normal(helper, host);
            normal(helper, plane);
            CaptureCow target = cow(helper, entities, new Vec3(15, 6, 2));
            plane.attackEntityWithHeavyAmmo(target);
            List<EntityAbyssMissile> missiles = helper.getLevel().getEntitiesOfClass(EntityAbyssMissile.class,
                    plane.getBoundingBox().inflate(2));
            for (EntityAbyssMissile missile : missiles) entities.add(missile);
            helper.assertTrue(equipment.calls == 0 && missiles.size() == 1, "Callback ran at launch");
            impact(helper, missiles.get(0), target.position());
            helper.assertTrue(equipment.calls == 1 && equipment.owner == host && target.hits.size() == 1,
                    "Impact must dispatch mother's equipment exactly once");
            target.hits.clear();
            plane.attackEntityWithHeavyAmmo(target);
            missiles = helper.getLevel().getEntitiesOfClass(EntityAbyssMissile.class,
                    plane.getBoundingBox().inflate(2));
            for (EntityAbyssMissile missile : missiles) entities.add(missile);
            helper.assertTrue(missiles.size() == 1, "Second missile missing");
            impact(helper, missiles.get(0), helper.absoluteVec(new Vec3(30, 12, 2)));
            helper.assertTrue(equipment.calls == 1 && target.hits.isEmpty(), "Empty impact ran callback");
            helper.succeed();
        } finally {
            lookup.set(resolver, previous);
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void reLightChainsToTwoEligibleTargets(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                EntityBattleshipRe re = (EntityBattleshipRe) ship(helper, entities, ModEntities.BB_RE.get(),
                        new Vec3(1, 5, 2));
                re.setStateMinor(ID.M.ShipLevel, 40);
                re.getAttrs().setAttrsBuffed(ID.Attrs.ATK_L, 100);
                normal(helper, re);
                CaptureCow main = cow(helper, entities, new Vec3(12, 5, 2));
                List<CaptureCow> nearby = new ArrayList<>();
                for (int z = 0; z < 3; z++) nearby.add(cow(helper, entities, new Vec3(14, 5, z)));
                CaptureCow outside = cow(helper, entities, new Vec3(18, 5, 2));
                BasicEntityShip ally = ship(helper, entities, ModEntities.CA_TAKAO.get(), new Vec3(12, 5, 4));
                ally.setPlayerUID(re.getPlayerUID());
                float hp = ally.getHealth();
                helper.assertTrue(re.getLevel() == 40 && re.getAmmoLight() > 0, "Re fixture ignored");
                helper.assertTrue(re.attackEntityWithAmmo(main), "Main light hit rejected");
                helper.assertTrue(main.hits.size() == 1, "Main hit missing");
                close(helper, main.hits.get(0), 100, "Main damage");
                helper.assertTrue(nearby.stream().filter(c -> !c.hits.isEmpty()).count() == 2,
                        "Lv40 must chain to two of three eligible targets");
                for (CaptureCow c : nearby) {
                    if (!c.hits.isEmpty()) close(helper, c.hits.get(0), 20, "Independent chain damage");
                }
                helper.assertTrue(outside.hits.isEmpty() && ally.getHealth() == hp, "Chain hit excluded target");
                helper.succeed();
            }
        }, new Vec3(1, 5, 2), new Vec3(18, 5, 2));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void reChainResetsDamageAndDoesNotSpendZeroDamageSlots(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            EntityBattleshipRe re = (EntityBattleshipRe) ship(helper, entities, ModEntities.BB_RE.get(),
                    new Vec3(1, 5, 2));
            re.setStateMinor(ID.M.ShipLevel, 40);
            CaptureCow main = cow(helper, entities, new Vec3(12, 5, 2));
            CaptureCow first = cow(helper, entities, new Vec3(13, 5, 2));
            CaptureCow second = cow(helper, entities, new Vec3(14, 5, 2));
            for (int rate : new int[]{ID.Attrs.CRI, ID.Attrs.DHIT, ID.Attrs.THIT}) {
                normal(helper, re);
                re.getAttrs().setAttrsBuffed(rate, 1);
                first.hits.clear();
                second.hits.clear();
                re.applyAttackPostMotion(1, main, true, 100);
                float expected = rate == ID.Attrs.CRI ? 30 : rate == ID.Attrs.DHIT ? 40 : 60;
                helper.assertTrue(first.hits.size() == 1 && second.hits.size() == 1, "Chain missing");
                close(helper, first.hits.get(0), expected, "First multiplied chain");
                close(helper, second.hits.get(0), expected, "Second must not inherit first damage");
            }
            first.hits.clear();
            second.hits.clear();
            normal(helper, re);
            re.setStateMinor(ID.M.ShipLevel, 19);
            re.applyAttackPostMotion(1, main, true, 100);
            re.setStateMinor(ID.M.ShipLevel, 40);
            re.applyAttackPostMotion(1, main, false, 100);
            helper.assertTrue(first.hits.isEmpty() && second.hits.isEmpty(), "Low level or rejected main chained");
            // The zero-damage entry is inserted before the next positive-damage candidate.
            first.discard();
            second.discard();
            FakePlayer player = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "chain_ally"));
            player.setPos(main.position().add(1, 0, 0));
            helper.getLevel().addNewPlayer(player);
            boolean previousFriendlyFire = com.lulan.shincolle.handler.ConfigHandler.friendlyFire();
            try {
                com.lulan.shincolle.handler.ConfigHandler.friendlyFire = false;
                CaptureCow last = cow(helper, entities, new Vec3(14, 5, 2));
                re.setStateMinor(ID.M.ShipLevel, 20);
                helper.assertTrue(!com.lulan.shincolle.utility.TeamHelper.doFriendlyFire(re, player),
                        "Expected protected player fixture");
                re.applyAttackPostMotion(1, main, true, 100);
                helper.assertTrue(last.hits.size() == 1, "Protected target spent a chain slot");
            } finally {
                com.lulan.shincolle.handler.ConfigHandler.friendlyFire = previousFriendlyFire;
                helper.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
            }
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void takaoAndAtagoSlowOnlyAcceptedNonOwnerHits(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            FakePlayer owner = new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "slow_owner"));
            LivingEntity zombie = entities.add(EntityType.ZOMBIE.create(helper.getLevel()));
            for (EntityType<? extends BasicEntityShip> type : List.of(ModEntities.CA_TAKAO.get(), ModEntities.CA_ATAGO.get())) {
                BasicEntityShip ship = ship(helper, entities, type, new Vec3(2, 5, 2));
                entities.allowDamage(ship);
                ship.setOwnerUUID(owner.getUUID());
                ship.getAttrs().setAttrsBuffed(ID.Attrs.DODGE, 0);
                ship.setInvulnerable(false);
                ship.invulnerableTime = 0;
                owner.removeAllEffects();
                ship.hurt(helper.getLevel().damageSources().playerAttack(owner), 1);
                helper.assertTrue(!owner.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Owner was slowed");
                ship.invulnerableTime = 0;
                helper.assertTrue(ship.hurt(helper.getLevel().damageSources().mobAttack(zombie), 100),
                        "Zombie damage fixture rejected");
                helper.assertTrue(zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Accepted attacker not slowed");
                zombie.removeAllEffects();
                ship.setInvulnerable(true);
                helper.assertTrue(!ship.hurt(helper.getLevel().damageSources().mobAttack(zombie), 100),
                        "Invulnerable fixture accepted hit");
                helper.assertTrue(!zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Rejected hit slowed attacker");
            }
            for (EntityType<? extends BasicEntityShipHostile> type :
                    List.of(ModEntities.CA_TAKAO_MOB.get(), ModEntities.CA_ATAGO_MOB.get())) {
                BasicEntityShipHostile ship = entities.add(type.create(helper.getLevel()));
                ship.setInvulnerable(true);
                zombie.removeAllEffects();
                helper.assertTrue(!ship.hurt(helper.getLevel().damageSources().mobAttack(zombie), 100),
                        "Hostile invulnerable fixture accepted hit");
                helper.assertTrue(!zombie.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Rejected hostile hit slowed");
            }
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void takaoMarriageChangesOnlyDefaultHeavyMissile(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = ship(helper, entities, ModEntities.CA_TAKAO.get(), new Vec3(2, 5, 2));
            for (boolean married : new boolean[]{false, true}) {
                for (boolean ring : new boolean[]{false, true}) {
                    ship.setStateFlag(ID.F.IsMarried, married);
                    ship.setStateFlag(ID.F.UseRingEffect, ring);
                    helper.assertTrue(ship.getStateFlag(ID.F.IsMarried) == married
                            && ship.getStateFlag(ID.F.UseRingEffect) == ring, "Marriage fixture ignored");
                    for (int variant : new int[]{-1, 8}) {
                        ItemStack ammo = variant < 0 ? ItemStack.EMPTY : new ItemStack(ModItems.EQUIP_AMMO.get());
                        if (!ammo.isEmpty()) BasicEquip.setEquipMeta(ammo, variant);
                        ship.getCapaShipInventory().setStackInSlot(0, ammo);
                        ship.calcShipAttributes(31, false);
                        int expected = variant >= 0 ? 3 : married && ring ? 5 : 0;
                        helper.assertTrue(ship.getMissileData(2).type == expected, "Takao heavy type not finalized");
                        close(helper, ship.getAttackBaseDamage(0, null), ship.getAttrs().getAttackDamage() * 0.125,
                                "Takao melee multiplier changed");
                    }
                }
            }
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void waterTorpedoWaitsThenRetargetsAndAccelerates(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                BasicEntityShip host = ship(helper, entities, ModEntities.BB_RE.get(), new Vec3(0, 8, 0));
                for (BlockPos p : BlockPos.betweenClosed(2, 2, 1, 29, 5, 5)) {
                    helper.setBlock(p, Blocks.WATER);
                }
                Vec3 start = helper.absoluteVec(new Vec3(3, 5.1, 3));
                Vec3 aim = start.add(20, 0, 0);
                TestMissile missile = entities.add(new TestMissile(helper.getLevel()));
                missile.initMissile(host, 0, 2, 1, 0, (float) start.y, aim.x, (float) aim.y, aim.z,
                        160, 0, 1, -0.035F, 1.04F);
                missile.setPos(start);
                // Enter at a falling phase, with upward aim so the reorientation's Y cap is exercised.
                missile.velX = 0.2;
                missile.velY = -0.04;
                missile.velZ = 0;
                missile.tick();
                helper.assertTrue(helper.getLevel().getFluidState(missile.blockPosition()).isSource(),
                        "Torpedo must enter water");
                double waitingX = missile.getX();
                double waitingVx = missile.velX;
                for (int i = 0; i < 3; i++) {
                    missile.tick();
                    close(helper, missile.velX, waitingVx, "Wait must not damp velocity");
                }
                helper.assertTrue(missile.getX() > waitingX, "Wait must still integrate position");
                missile.tick();
                Vec3 direction = aim.subtract(missile.position()).normalize().scale(0.25);
                close(helper, missile.velX, direction.x, "Fourth update reorients");
                close(helper, missile.velY, Math.min(0.003, direction.y), "Reorientation Y cap");
                Vec3 before = new Vec3(missile.velX, missile.velY, missile.velZ);
                missile.tick();
                close(helper, missile.velX, before.x * missile.accY2, "Acceleration X");
                close(helper, missile.velY, before.y * missile.accY2, "Acceleration Y");
                close(helper, missile.velZ, before.z * missile.accY2, "Acceleration Z");
                for (int i = 0; i < 70 && missile.getX() < aim.x - 1; i++) missile.tick();
                helper.assertTrue(missile.getX() >= aim.x - 1 && !missile.isRemoved(), "Torpedo never reached aim");
                helper.succeed();
            }
        }, new Vec3(3, 5, 3), new Vec3(29, 5, 3));
    }

    private static BasicEntityShip ship(GameTestHelper helper, GameTestEntities entities,
                                        EntityType<? extends BasicEntityShip> type, Vec3 pos) {
        BasicEntityShip ship = entities.add(type.create(helper.getLevel()));
        ship.setPlayerUID(7_371_001);
        ship.setStateMinor(ID.M.NumGrudge, 100_000);
        ship.setStateFlag(ID.F.NoFuel, false);
        ship.setAmmoLight(10_000);
        ship.setPos(helper.absoluteVec(pos));
        ship.setHealth(ship.getMaxHealth());
        return ship;
    }

    private static CaptureCow cow(GameTestHelper helper, GameTestEntities entities, Vec3 pos) {
        CaptureCow cow = entities.add(new CaptureCow(helper.getLevel()));
        cow.setPos(helper.absoluteVec(pos));
        cow.setNoAi(true);
        helper.getLevel().addFreshEntity(cow);
        return cow;
    }

    private static void normal(GameTestHelper helper, IShipAttackBase host) {
        host.getAttrs().setAttrsBuffed(ID.Attrs.MISS, 1);
        host.getAttrs().setAttrsBuffed(ID.Attrs.CRI, 0);
        host.getAttrs().setAttrsBuffed(ID.Attrs.DHIT, 0);
        host.getAttrs().setAttrsBuffed(ID.Attrs.THIT, 0);
        host.getRand().setSeed(0);
        helper.assertTrue(CombatHelper.calcMissRate(host, 3) == 0, "Normal hit fixture ignored");
    }

    private static void impact(GameTestHelper helper, EntityAbyssMissile missile, Vec3 pos) throws Exception {
        missile.setPos(pos);
        var method = EntityAbyssMissile.class.getDeclaredMethod("onImpact", Entity.class);
        method.setAccessible(true);
        method.invoke(missile, new Object[]{null});
    }

    private static void close(GameTestHelper helper, double actual, double expected, String message) {
        helper.assertTrue(Math.abs(actual - expected) < 0.0001, message + ": " + actual + " != " + expected);
    }

    private static final class CaptureCow extends Cow {
        private final List<Float> hits = new ArrayList<>();

        private CaptureCow(Level level) { super(EntityType.COW, level); }

        @Override
        public boolean hurt(DamageSource source, float amount) {
            hits.add(amount);
            return true;
        }
    }

    private static final class TestMissile extends EntityAbyssMissile {
        private TestMissile(Level level) { super(ModEntities.ABYSS_MISSILE.get(), level); }
    }

    private static final class Hook implements IShipEquipment, ShipEquipmentHitCallback {
        private int calls;
        private LivingEntity owner;

        @Override
        public ResolvedShipEquipment resolveShipEquipment(ShipEquipmentContext context) {
            return new ResolvedShipEquipment(ShipAttributeValues.zero(ShipAttributeLayout.current()),
                    ResolvedShipEquipment.DEFAULT_COMPATIBILITY);
        }

        @Override
        public void onShipHit(LivingEntity owner, Entity target, float amount, ItemStack stack) {
            this.owner = owner;
            calls++;
        }
    }
}
