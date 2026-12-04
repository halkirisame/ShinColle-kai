package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.other.EntityAbyssMissile;
import com.lulan.shincolle.entity.other.EntityProjectileBeam;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.network.C2SGUIInputPacket;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.utility.TargetHelper;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestAssertException;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class OPToolGameTests {
    private static final Vec3 ORIGIN = new Vec3(2, 8, 2);
    private static final Vec3 COW = ORIGIN.add(5, 0, 0);
    private static final Vec3 PIG = COW.add(0, 0, 1);

    private OPToolGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void operatorTogglesServerResolvedClassAndShowsTranslatedList(GameTestHelper helper) {
        run(helper, fixture -> {
            Operator player = fixture.operator(true);
            Cow cow = fixture.spawn(EntityType.COW, COW);
            helper.assertTrue(ServerDataManager.checkOP(player), "Operator fixture must have server permission.");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, "SpoofedClass");
            helper.assertTrue(fixture.list().size() == 1 && "Cow".equals(fixture.list().get("Cow".hashCode()))
                    && TargetHelper.isEntityInvulnerable(cow), "Server must toggle Cow, never the supplied string.");
            assertNotice(helper, player, 0, "add", "Cow");
            fixture.send(player, C2SGUIInputPacket.ShowUnatkClass, new int[0], null);
            assertNotice(helper, player, 1, "show", "[Cow]");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, null);
            helper.assertTrue(fixture.list().isEmpty() && !TargetHelper.isEntityInvulnerable(cow),
                    "The second press must remove Cow.");
            assertNotice(helper, player, 2, "remove", "Cow");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void nonOperatorCannotToggleOrShowUnattackableClasses(GameTestHelper helper) {
        run(helper, fixture -> {
            Operator player = fixture.operator(false);
            Cow cow = fixture.spawn(EntityType.COW, COW);
            helper.assertTrue(!ServerDataManager.checkOP(player), "Non-operator fixture must lack server permission.");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, "Cow");
            fixture.send(player, C2SGUIInputPacket.ShowUnatkClass, new int[0], null);
            helper.assertTrue(fixture.list().isEmpty() && player.notices.isEmpty(),
                    "Non-operators must neither mutate the list nor receive an OP reply.");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void operatorInputChecksEntityIdAndThirtyFourBlockBoundary(GameTestHelper helper) {
        run(helper, fixture -> {
            Operator player = fixture.operator(true);
            Cow cow = fixture.spawn(EntityType.COW, ORIGIN.add(40, 0, 0));
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[0], "Cow");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{Integer.MAX_VALUE}, "Cow");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, "Cow");
            cow.setPos(player.position().add(34.01D, 0, 0));
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, null);
            helper.assertTrue(fixture.list().isEmpty() && player.notices.isEmpty(),
                    "Missing/unknown IDs, 40 blocks and more than 34 blocks must be rejected.");
            cow.setPos(player.position().add(34D, 0, 0));
            helper.assertTrue(player.distanceToSqr(cow) == 34D * 34D, "Boundary fixture must be exactly 34 blocks.");
            fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{cow.getId()}, null);
            helper.assertTrue(TargetHelper.isEntityInvulnerable(cow), "The 32+2 block boundary must be accepted.");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void operatorCannotRegisterConcreteShipsSummonsOrMounts(GameTestHelper helper) {
        run(helper, fixture -> {
            Operator player = fixture.operator(true);
            List<EntityType<?>> types = List.of(ModEntities.BB_YAMATO.get(), ModEntities.BB_YAMATO_MOB.get(),
                    ModEntities.RENSOUHOU.get(), ModEntities.MOUNT_HBH.get());
            for (EntityType<?> type : types) {
                Entity target = fixture.spawn(type, COW);
                if (target instanceof BasicEntityShip ship) fixture.entities().allowOutOfFuel(ship);
                fixture.send(player, C2SGUIInputPacket.SetUnatkClass, new int[]{target.getId()},
                        target.getClass().getSimpleName());
                helper.assertTrue(fixture.list().isEmpty() && player.notices.isEmpty(),
                        "Concrete ship/summon/mount subclass must be rejected: " + target.getClass().getSimpleName());
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void yamatoBeamSpareRegisteredCowButHurtsUnregisteredPig(GameTestHelper helper) {
        run(helper, fixture -> {
            BasicEntityShip host = fixture.host();
            Cow cow = fixture.spawn(EntityType.COW, COW);
            Pig pig = fixture.spawn(EntityType.PIG, PIG);
            Entity enemy = fixture.spawn(EntityType.ZOMBIE, ORIGIN.add(12, 0, 0));
            ServerDataManager.addUnattackableTargetClass("Cow");
            helper.assertTrue(TargetHelper.isEntityInvulnerable(cow) && !TargetHelper.isEntityInvulnerable(pig),
                    "Only Cow must be protected.");
            float cowHealth = cow.getHealth();
            float pigHealth = pig.getHealth();
            helper.assertTrue(host.getAttackBaseDamage(2, enemy) == 4F, "Beam fixture must have positive heavy damage.");
            helper.assertTrue(!host.attackEntityWithHeavyAmmo(enemy) && host.getStateEmotion(ID.S.Phase) > 0,
                    "Yamato must charge first.");
            helper.assertTrue(host.attackEntityWithHeavyAmmo(enemy), "Charged Yamato must fire.");
            var beams = helper.getLevel().getEntitiesOfClass(EntityProjectileBeam.class, host.getBoundingBox().inflate(3));
            helper.assertTrue(beams.size() == 1, "The actual Yamato attack must create one beam.");
            EntityProjectileBeam beam = fixture.entities().add(beams.get(0));
            beam.tick();
            helper.assertTrue(pig.getHealth() < pigHealth, "Unregistered pig must take real collateral beam damage.");
            helper.assertTrue(cow.getHealth() == cowHealth, "Registered cow must take no beam damage.");
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void missileSplashSparesRegisteredCowButHurtsUnregisteredPig(GameTestHelper helper) {
        run(helper, fixture -> {
            BasicEntityShip host = fixture.host();
            Cow cow = fixture.spawn(EntityType.COW, COW);
            Pig pig = fixture.spawn(EntityType.PIG, PIG);
            ServerDataManager.addUnattackableTargetClass("Cow");
            helper.assertTrue(TargetHelper.isEntityInvulnerable(cow) && !TargetHelper.isEntityInvulnerable(pig),
                    "Only Cow must be protected.");
            TestMissile missile = fixture.entities().add(new TestMissile(helper.getLevel()));
            missile.initMissile(host, 0, 0, 4F, 0.15F, (float) host.getY(),
                    cow.getX(), (float) cow.getY(), cow.getZ(), 160, 0, 0.5F, 0, 0);
            missile.setPos(cow.position());
            float cowHealth = cow.getHealth();
            float pigHealth = pig.getHealth();
            missile.impact(cow);
            helper.assertTrue(missile.isRemoved() && pig.getHealth() < pigHealth,
                    "The impact must explode and hurt the unregistered pig.");
            helper.assertTrue(cow.getHealth() == cowHealth, "Registered cow must take no splash damage.");
        });
    }

    private static void assertNotice(GameTestHelper helper, Operator player, int index, String action, String suffix) {
        Component message = player.notices.get(index);
        helper.assertTrue(message.getContents() instanceof TranslatableContents contents
                        && contents.getKey().equals("chat.shincolle_kai.optool." + action)
                        && contents.getArgs().length == 0
                        && message.getSiblings().stream().map(Component::getString).reduce("", String::concat).trim().equals(suffix),
                "OP reply must use an existing translation with the class/list appended.");
    }

    private static void run(GameTestHelper helper, Consumer<Fixture> check) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            var list = ServerDataManager.getUnattackableTargetClass();
            helper.assertTrue(list != null, "Server class list must be initialized.");
            var previous = new HashMap<>(list);
            list.clear();
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                check.accept(new Fixture(helper, entities));
                helper.succeed();
            } finally {
                list.clear();
                list.putAll(previous);
            }
        }, ORIGIN, COW, PIG, ORIGIN.add(40, 0, 0));
    }

    private record Fixture(GameTestHelper helper, GameTestEntities entities) {
        private HashMap<Integer, String> list() { return ServerDataManager.getUnattackableTargetClass(); }

        private Operator operator(boolean op) {
            Operator player = entities.add(new Operator(helper.getLevel(), op));
            player.setPos(helper.absoluteVec(ORIGIN));
            return player;
        }

        private <T extends Entity> T spawn(EntityType<T> type, Vec3 position) {
            T entity = entities.add(type.create(helper.getLevel()));
            helper.assertTrue(entity != null, "Entity fixture must exist.");
            entity.setPos(helper.absoluteVec(position));
            helper.assertTrue(helper.getLevel().addFreshEntity(entity), "Entity fixture must enter the level.");
            helper.assertTrue(helper.getLevel().getEntity(entity.getId()) == entity, "Entity ID must be indexed.");
            return entity;
        }

        private BasicEntityShip host() {
            BasicEntityShip ship = spawn(ModEntities.BB_YAMATO.get(), ORIGIN);
            ship.setPlayerUID(7_139_001);
            ship.setStateMinor(ID.M.NumGrudge, 100_000);
            ship.setStateFlag(ID.F.NoFuel, false);
            ship.setStateMinor(ID.M.NumAmmoHeavy, 1000);
            ship.getAttrs().setAttrsBuffed(ID.Attrs.MISS, 1F);
            ship.getAttrs().setAttrsBuffed(ID.Attrs.CRI, 0F);
            ship.getAttrs().setAttrsBuffed(ID.Attrs.ATK_H, 4F);
            helper.assertTrue(ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel)
                    && ship.getStateMinor(ID.M.NumAmmoHeavy) > 0 && ship.getAttrs().getAttrsBuffed(ID.Attrs.MISS) == 1F,
                    "Host must have fuel, ammo and guaranteed missile hit rate.");
            return ship;
        }

        private void send(Operator player, byte type, int[] values, String text) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            try {
                new C2SGUIInputPacket(type, values, text).encode(buf);
                C2SGUIInputPacket received = new C2SGUIInputPacket(buf);
                String name = type == C2SGUIInputPacket.SetUnatkClass ? "handleSetUnatkClass" : "handleShowUnatkClass";
                var method = C2SGUIInputPacket.class.getDeclaredMethod(name, ServerPlayer.class);
                method.setAccessible(true);
                method.invoke(received, player);
            } catch (ReflectiveOperationException error) {
                throw new GameTestAssertException("Cannot invoke OP packet handler: " + error);
            } finally {
                buf.release();
            }
        }
    }

    private static final class Operator extends FakePlayer {
        private final boolean op;
        private final List<Component> notices = new ArrayList<>();

        private Operator(ServerLevel level, boolean op) {
            super(level, new GameProfile(UUID.randomUUID(), "op_tool_test"));
            this.op = op;
        }

        @Override
        public boolean hasPermissions(int required) { return op; }

        @Override
        public void sendSystemMessage(Component message) { notices.add(message); }
    }

    private static final class TestMissile extends EntityAbyssMissile {
        private TestMissile(Level level) { super(ModEntities.ABYSS_MISSILE.get(), level); }
        private void impact(Entity target) { onImpact(target); }
    }
}
