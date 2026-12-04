package com.lulan.shincolle.shipdata;

import com.lulan.shincolle.entity.GenericHostileShipEntity;
import com.lulan.shincolle.entity.GenericShipEntity;
import com.lulan.shincolle.gametest.GameTestEntities;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.visualdata.ShipVisualPresentation;
import com.lulan.shincolle.visualdata.ShipVisualRenderMath;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class KashimaDefinitionGameTests {
    private static final ShipDefinitionId KASHIMA = ShipDefinitionId.parse("shincolle_kai:kashima");

    private KashimaDefinitionGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "isolated_kashima_appearance")
    public static void kashimaExposesCaseToggleAndShrinkingDefinitionClearsItsBit(GameTestHelper helper) {
        fixture(helper, entities -> {
            ShipDefinitionRegistry registry = ShipDefinitionRegistry.server();
            var original = registry.all();
            GenericShipEntity ship = (GenericShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, false, null);
            GenericShipEntity yukikaze = (GenericShipEntity) GenericShipSpawner.create(helper.getLevel(),
                    ShipDefinitionId.parse("shincolle_kai:yukikaze"), false, null);
            helper.assertTrue(ship != null && yukikaze != null, "Appearance fixtures not spawnable");
            entities.add(ship);
            entities.add(yukikaze);
            helper.assertTrue(ship.getStateMinor(ID.M.NumState) == 2 && ship.isAppearanceBitToggleable(1)
                    && !ship.isAppearanceBitToggleable(2) && !yukikaze.isAppearanceBitToggleable(1),
                    "Only Kashima must expose the second appearance toggle");
            helper.assertTrue(ship.getStateEmotion(ID.S.State) == 0, "Kashima case must be hidden by default");
            ship.setStateEmotion(ID.S.State, 3, false);
            var reduced = new ShipDefinitionValidator().validate(KASHIMA, com.google.gson.JsonParser.parseString("""
                    {"schema":1,"ship_type":"shincolle_kai:destroyer","visual":"shincolle_kai:kashima",
                     "base_stats":{},"appearance_states":1}
                    """), ignored -> { });
            var fixture = new java.util.HashMap<>(original);
            fixture.put(KASHIMA, reduced);
            try {
                registry.reload(() -> fixture);
                ship.initialize(KASHIMA);
                helper.assertTrue(ship.getStateMinor(ID.M.NumState) == 1 && ship.getStateEmotion(ID.S.State) == 1
                        && !ship.isAppearanceBitToggleable(1), "Shrinking appearance count must clear inaccessible bits");
                registry.reload(() -> original);
                ship.initialize(KASHIMA);
                helper.assertTrue(ship.getStateMinor(ID.M.NumState) == 2 && ship.getStateEmotion(ID.S.State) == 1,
                        "Restoring the definition must not restore the cleared case bit");
            } finally {
                registry.reload(() -> original);
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void officialKashimaSpawnsAlliedWithSupportStatsOnDedicatedServer(GameTestHelper helper) {
        fixture(helper, entities -> {
            GenericShipEntity ship = (GenericShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, false, null);
            helper.assertTrue(ship != null, "official allied definition not spawnable");
            entities.add(ship);
            place(helper, ship);
            checkDefinition(helper, ship);
            helper.assertTrue(ship.getStateMinor(ID.M.NumGrudge) > 0 && !ship.getStateFlag(ID.F.NoFuel), "missing fuel");
            int[] attributes = {ID.Attrs.HP, ID.Attrs.ATK_L, ID.Attrs.DEF, ID.Attrs.SPD, ID.Attrs.MOV, ID.Attrs.HIT};
            float[] base = {40F, 8F, .08F, 1F, .36F, 8F};
            float[] growth = {.34F, .32F, .10F, .5F, .8F, .4F};
            float[] coefficient = {1F, .133F, .00133F, .004F, .002F, .02F};
            for (int level : new int[]{1, 25, 100}) {
                ship.setShipLevel(level, false);
                helper.assertTrue(ship.getLevel() == level, "level fixture ignored");
                ship.calcShipAttributes(31, false);
                for (int stat = 0; stat < attributes.length; stat++) {
                    float expected = (base[stat] + level * coefficient[stat] * growth[stat])
                            * (float) ConfigHandler.scaleShip[stat];
                    helper.assertTrue(Math.abs(ship.getAttrs().getAttrsRaw(attributes[stat]) - expected) < .0001F,
                            "support base/growth differs at level " + level + " attribute " + attributes[stat]);
                }
            }
        });
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void officialKashimaSpawnsHostileWithServerDefinitionAndNoClientAdapter(GameTestHelper helper) {
        fixture(helper, entities -> {
            GenericHostileShipEntity ship = (GenericHostileShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, true, null);
            helper.assertTrue(ship != null, "official hostile definition not spawnable");
            entities.add(ship);
            place(helper, ship);
            checkDefinition(helper, ship);
            helper.assertTrue(!ship.definitionState().dormant(), "hostile definition missing");
        });
    }

    private static void checkDefinition(GameTestHelper helper, Mob entity) {
        DefinitionBackedShip ship = (DefinitionBackedShip) entity;
        ShipDefinition definition = ship.definitionState().definition();
        helper.assertTrue(definition != null && definition.id().equals(KASHIMA), "wrong definition identity");
        helper.assertTrue(definition.visual().equals(new ResourceLocation("shincolle_kai", "kashima")), "wrong visual ID");
        helper.assertTrue(!definition.construction().enabled() && definition.spawn().enabled() && definition.spawn().weight() == 35,
                "Kashima acquisition settings changed");
        helper.assertTrue(ship.getShipId().equals(KASHIMA.toString()) && !ship.definitionState().dormant(), "entity not initialized");
        helper.assertTrue(!entity.level().isClientSide(), "test is not running on dedicated server");
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void kashimaPresentationReadsExistingServerStateWithoutMovingTheEntity(GameTestHelper helper) {
        fixture(helper, entities -> {
            GenericShipEntity ship = (GenericShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, false, null);
            helper.assertTrue(ship != null, "official allied definition not spawnable");
            entities.add(ship);
            place(helper, ship);
            Vec3 position = ship.position();
            var bounds = ship.getBoundingBox();
            helper.assertTrue(ship.isAppearanceBitToggleable(0), "equipment toggle not exposed by existing GUI contract");
            for (int state : new int[]{0, 1, 2, 3}) {
                ship.setStateEmotion(ID.S.State, state, true);
                helper.assertTrue(ship.getStateEmotion(ID.S.State) == state, "model-state fixture ignored");
                helper.assertTrue(ShipVisualPresentation.equipmentVisible(ship.getStateEmotion(ID.S.State)) == ((state & 1) != 0),
                        "equipment visibility differs from cannon bit");
            }
            for (int emotion = 0; emotion < 10; emotion++) {
                ship.setStateEmotion(ID.S.Emotion, emotion, true);
                helper.assertTrue(ship.getStateEmotion(ID.S.Emotion) == emotion, "emotion fixture ignored");
                var view = ShipVisualPresentation.emotion(ship.getStateEmotion(ID.S.Emotion), false);
                helper.assertTrue(view.face() >= 0 && view.face() < 10 && view.mouth() >= 0 && view.mouth() < 6,
                        "invalid static expression");
            }
            helper.assertTrue(ship.position().equals(position) && ship.getBoundingBox().equals(bounds),
                    "presentation state moved entity or changed collision");
        });
    }

    private static void fixture(GameTestHelper helper, java.util.function.Consumer<GameTestEntities> test) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                test.accept(entities);
                helper.succeed();
            }
        }, new Vec3(1.5, 2, 1.5));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void kashimaDrawingScaleLeavesAlliedAndHostileCollisionDimensionsUnchanged(GameTestHelper helper) {
        fixture(helper, entities -> {
            GenericShipEntity allied = (GenericShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, false, null);
            GenericHostileShipEntity hostile = (GenericHostileShipEntity) GenericShipSpawner.create(helper.getLevel(), KASHIMA, true, null);
            helper.assertTrue(allied != null && hostile != null, "scale fixtures not spawnable");
            entities.add(allied);
            entities.add(hostile);
            place(helper, allied);
            place(helper, hostile);
            helper.assertTrue(allied.getStateMinor(ID.M.NumGrudge) > 0 && !allied.getStateFlag(ID.F.NoFuel), "missing fuel");
            for (int level = 0; level <= 3; level++) {
                allied.setScaleLevel(level);
                hostile.setScaleLevel(level);
                helper.assertTrue(allied.getScaleLevel() == level && hostile.getScaleLevel() == level, "scale fixture ignored");
                float width = 0.5F * (1 + level * 0.5F);
                float height = 1.5F * (1 + level * 0.5F);
                var alliedSize = allied.getDimensions(allied.getPose());
                var hostileSize = hostile.getDimensions(hostile.getPose());
                var bounds = allied.getBoundingBox();
                helper.assertTrue(alliedSize.width == width && hostileSize.width == width
                        && alliedSize.height == height && hostileSize.height == height, "collision formula changed");
                helper.assertTrue(ShipVisualRenderMath.scale(0.46F, level) == 0.46F * (1 + level), "drawing scale ratio changed");
                helper.assertTrue(ShipVisualRenderMath.shadow(0.35F, level) == 0.35F + level * 0.4F, "shadow formula changed");
                helper.assertTrue(allied.getBoundingBox().equals(bounds), "drawing calculation changed collision");
            }
        });
    }

    private static void place(GameTestHelper helper, Mob entity) {
        entity.setNoAi(true);
        entity.setInvulnerable(true);
        entity.setPos(helper.absoluteVec(new Vec3(1.5, 2, 1.5)));
        helper.assertTrue(helper.getLevel().addFreshEntity(entity), "entity spawn rejected");
        GameTestEntities.assertRegistered(helper, entity);
    }
}
