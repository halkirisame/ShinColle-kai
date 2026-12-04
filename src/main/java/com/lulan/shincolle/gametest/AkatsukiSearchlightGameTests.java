package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.tileentity.TileEntityLightBlock;
import com.lulan.shincolle.utility.TargetHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.StructureUtils;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.StructureBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Exercises the equipment calculation before checking light and detection consumers. */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class AkatsukiSearchlightGameTests {
    private static final int SHIP_UID = 7_410_002;

    private AkatsukiSearchlightGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void marriedAkatsukiHasSearchlightWithoutEquipment(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = akatsuki(helper, entities);
            for (int i = 0; i < ship.getCapaShipInventory().getSlots(); i++) {
                helper.assertTrue(ship.getCapaShipInventory().getStackInSlot(i).isEmpty(), "Expected empty equipment");
            }
            for (boolean[] flags : new boolean[][]{{true, true}, {false, true}, {true, false}, {false, false}, {true, true}}) {
                flags(helper, ship, flags[0], flags[1]);
                for (int repeat = 0; repeat < 3; repeat++) {
                    ship.calcShipAttributes(31, false);
                    assertLight(helper, ship, flags[0] && flags[1] ? 1 : 0);
                }
            }
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void akatsukiSearchlightAssignmentOverridesEquipment(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = akatsuki(helper, entities);
            flags(helper, ship, false, true);
            ship.calcShipAttributes(31, false);
            float[] empty = ship.getAttrs().getAttrsEquip().clone();
            equipTwoLights(helper, ship);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 2);
            float[] equipped = ship.getAttrs().getAttrsEquip().clone();
            helper.assertTrue(!Arrays.equals(empty, equipped), "Searchlights contributed no equipment attributes");
            flags(helper, ship, true, true);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 1);
            helper.assertTrue(Arrays.equals(equipped, ship.getAttrs().getAttrsEquip()),
                    "Innate searchlight assignment removed equipment attributes");
            flags(helper, ship, true, false);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 2);
            ship.getCapaShipInventory().setStackInSlot(0, ItemStack.EMPTY);
            ship.getCapaShipInventory().setStackInSlot(1, ItemStack.EMPTY);
            flags(helper, ship, true, true);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 1);
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void otherShipsKeepEquipmentSearchlight(GameTestHelper helper) {
        try (GameTestEntities entities = GameTestEntities.open(helper)) {
            BasicEntityShip ship = entities.add(ModEntities.DESTROYER_HIBIKI.get().create(helper.getLevel()));
            helper.assertTrue(ship != null, "Could not create Hibiki");
            flags(helper, ship, true, true);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 0);
            equipTwoLights(helper, ship);
            ship.calcShipAttributes(31, false);
            assertLight(helper, ship, 2);
            helper.succeed();
        }
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", timeoutTicks = 200)
    public static void savedAkatsukiRecalculatesSearchlightAfterEquipmentLoad(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> ShipConsumptionDefaultsGameTests.guarded(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                BasicEntityShip source = akatsuki(helper, entities);
                ShipConsumptionDefaultsGameTests.savedFixture(source, SHIP_UID);
                flags(helper, source, true, true);
                equipTwoLights(helper, source);
                CompoundTag saved = new CompoundTag();
                source.addAdditionalSaveData(saved);
                int[] minor = saved.getIntArray("StateMinor");
                minor[ID.M.LevelSearchlight] = 7;
                saved.putIntArray("StateMinor", minor);
                BasicEntityShip world = akatsuki(helper, entities);
                world.readAdditionalSaveData(saved);
                assertLoadedLights(helper, world);
                BasicEntityShip egg = ShipConsumptionDefaultsGameTests.hatch(helper, entities, saved);
                assertLoadedLights(helper, egg);
                helper.succeed();
            } finally {
                ServerDataManager.removeShipData(SHIP_UID);
            }
        }), ShipConsumptionDefaultsGameTests.SPAWN);
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "searchlight_consumer", timeoutTicks = 200)
    public static void akatsukiSearchlightReachesLightAndDetectionConsumers(GameTestHelper helper) {
        long dayTime = helper.getLevel().getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        BlockPos shipPos = BlockPos.containing(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        BasicEntityShip ship = preparedAkatsuki(helper, entities);
        LivingEntity target = entities.add(EntityType.ZOMBIE.create(helper.getLevel()));
        helper.assertTrue(target != null, "Could not create detection target");
        target.setInvisible(true);
        helper.assertTrue(target.isInvisible(), "Detection target must be invisible");
        helper.assertTrue(ship.getStateMinor(ID.M.LevelFlare) == 0, "Flare must not supply detection");
        helper.getLevel().setDayTime(6000);
        helper.assertTrue(TargetHelper.canDetectTarget(ship, target), "Innate searchlight did not enable daytime detection");
        flags(helper, ship, true, false);
        ship.calcShipAttributes(31, false);
        helper.assertTrue(!TargetHelper.canDetectTarget(ship, target), "Disabled searchlight still detected invisible target");
        flags(helper, ship, true, true);
        ship.calcShipAttributes(31, false);
        GameTestEntities.onCompletion(helper, () -> {
            clearLights(helper, scan);
            helper.getLevel().setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
        }, "searchlight consumer cleanup");
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) >= 11,
                        "Fixture: daytime surface did not settle at raw brightness 11+"))
                .thenExecute(() -> {
                    clearLights(helper, scan);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(),
                            "Searchlight placed a light during bright daytime");
                    helper.getLevel().setDayTime(18000L);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night surface did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    clearLights(helper, scan);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(!lightSources(helper, scan).isEmpty(),
                            "Innate searchlight did not reach the darkness light consumer");
                    clearLights(helper, scan);
                    entities.allowOutOfFuel(ship);
                    ship.setStateFlag(ID.F.NoFuel, true);
                    ship.calcShipAttributes(31, false);
                    assertLight(helper, ship, 1);
                    helper.assertTrue(ship.getStateFlag(ID.F.NoFuel), "Fixture: NoFuel flag was ignored");
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(), "Fuel-less searchlight placed a light");
                }).thenSucceed();
    }

    @GameTest(template = "mount_shore_arena", templateNamespace = Reference.MOD_ID, batch = "searchlight_darkroom", timeoutTicks = 200)
    public static void akatsukiSearchlightLightsDaytimeDarkRoom(GameTestHelper helper) {
        Vec3 spawn = new Vec3(6.5D, 4D, 6.5D);
        BlockPos relativeCenter = BlockPos.containing(spawn);
        List<BlockPos> room = new ArrayList<>();
        for (int x = -2; x <= 2; x++) {
            for (int y = -1; y <= 3; y++) {
                for (int z = -2; z <= 2; z++) {
                    room.add(relativeCenter.offset(x, y, z));
                }
            }
        }
        GameTestEntities.whenPositionsTicking(helper, () -> {
            BlockEntity origin = helper.getLevel().getBlockEntity(helper.absolutePos(BlockPos.ZERO));
            helper.assertTrue(origin instanceof StructureBlockEntity, "Fixture: missing arena structure block");
            StructureBlockEntity structure = (StructureBlockEntity) origin;
            Vec3i size = structure.getStructureSize();
            helper.assertTrue(size.getX() == 27 && size.getY() == 14 && size.getZ() == 13,
                    "Fixture: unexpected arena input dimensions: size=" + size
                            + ", name=" + structure.getStructureName() + ", rotation=" + structure.getRotation());
            BoundingBox bounds = StructureUtils.getStructureBoundingBox(structure);
            BlockPos center = helper.absolutePos(relativeCenter);
            helper.assertTrue(BlockPos.containing(helper.absoluteVec(spawn)).equals(center),
                    "Fixture: rotated spawn and room center disagree");
            Map<BlockPos, BlockState> initial = new LinkedHashMap<>();
            // Validate the entire reserved volume before changing any block.
            for (BlockPos relative : room) {
                BlockPos pos = helper.absolutePos(relative);
                helper.assertTrue(bounds.isInside(pos.offset(-1, -1, -1)) && bounds.isInside(pos.offset(1, 1, 1)),
                        "Fixture: room must remain inside the rotated arena with a margin at " + pos);
                helper.assertTrue(helper.getLevel().isPositionEntityTicking(pos),
                        "Fixture: reserved room chunk is not ticking at " + pos);
                BlockState state = helper.getLevel().getBlockState(pos);
                helper.assertTrue(state.is(Blocks.AIR) && helper.getLevel().getBlockEntity(pos) == null,
                        "Fixture: reserved room is not initially empty air without block entities at " + pos);
                initial.put(pos, state);
            }
            List<Runnable> cleanup = new ArrayList<>();
            GameTestEntities.onCompletion(helper, () -> cleanup.forEach(Runnable::run), "daytime dark-room cleanup");
            for (BlockPos relative : room) {
                BlockPos offset = relative.subtract(relativeCenter);
                boolean shell = Math.abs(offset.getX()) == 2 || offset.getY() == -1 || offset.getY() == 3
                        || Math.abs(offset.getZ()) == 2;
                if (!shell) {
                    continue;
                }
                BlockPos pos = helper.absolutePos(relative);
                BlockState stone = Blocks.STONE.defaultBlockState();
                boolean placed = helper.getLevel().setBlockAndUpdate(pos, stone);
                if (placed) {
                    cleanup.add(() -> {
                        if (helper.getLevel().getBlockState(pos).equals(stone)
                                && helper.getLevel().getBlockEntity(pos) == null) {
                            helper.getLevel().setBlockAndUpdate(pos, initial.get(pos));
                        }
                    });
                }
                helper.assertTrue(placed && helper.getLevel().getBlockState(pos).equals(stone)
                                && helper.getLevel().getBlockEntity(pos) == null,
                        "Fixture: sealed dark-room stone was not set at " + pos);
            }
            // Observe settled light, without holding the shared world clock across ticks.
            helper.startSequence().thenWaitUntil(() -> {
                int sky = helper.getLevel().getBrightness(LightLayer.SKY, center);
                int block = helper.getLevel().getBrightness(LightLayer.BLOCK, center);
                helper.assertTrue(sky == 0 && block == 0,
                        "Fixture: waiting for sealed room darkness, sky=" + sky + ", block=" + block);
            }).thenExecute(() -> {
                long dayTime = helper.getLevel().getDayTime();
                boolean enabled = ConfigHandler.canSearchlight();
                try (GameTestEntities entities = GameTestEntities.open(helper)) {
                    ConfigHandler.canSearchlight = true;
                    helper.getLevel().setDayTime(6000);
                    BasicEntityShip ship = akatsuki(helper, entities);
                    ship.setPos(helper.absoluteVec(spawn));
                    ship.setStateMinor(ID.M.NumGrudge, 500);
                    ship.setStateFlag(ID.F.NoFuel, false);
                    flags(helper, ship, true, true);
                    ship.calcShipAttributes(31, false);
                    ship.tickCount = 0;
                    assertLight(helper, ship, 1);
                    helper.assertTrue(ship.isAlive() && !ship.isRemoved() && ship.getGrudge() == 500
                                    && !ship.getStateFlag(ID.F.NoFuel) && ConfigHandler.canSearchlight()
                                    && ship.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) == 0,
                            "Fixture: daytime searchlight resource, config or period was ignored");
                    helper.assertTrue(ship.blockPosition().equals(center) && helper.getLevel().getDayTime() == 6000,
                            "Fixture: ship position or noon was not set");
                    int brightness = helper.getLevel().getMaxLocalRawBrightness(ship.blockPosition());
                    helper.assertTrue(brightness < 11,
                            "Fixture: noon room must have raw brightness < 11, observed " + brightness);
                    for (int x = -1; x <= 1; x++) {
                        for (int y = 1; y <= 2; y++) {
                            for (int z = -1; z <= 1; z++) {
                                BlockPos pos = center.offset(x, y, z);
                                helper.assertTrue(initial.containsKey(pos) && helper.getLevel().getBlockState(pos).isAir()
                                                && helper.getLevel().getBlockEntity(pos) == null,
                                        "Fixture: searchlight scan must start as empty, unlit air at " + pos);
                            }
                        }
                    }
                    boolean found = false;
                    try {
                        ship.updateSearchlight();
                    } finally {
                        // Track only the new light sources; retain unfamiliar replacements during cleanup.
                        for (int x = -1; x <= 1; x++) {
                            for (int y = 1; y <= 2; y++) {
                                for (int z = -1; z <= 1; z++) {
                                    BlockPos pos = center.offset(x, y, z);
                                    BlockState light = helper.getLevel().getBlockState(pos);
                                    if (light.is(ModBlocks.LIGHT_AIR.get())) {
                                        found = true;
                                        BlockEntity tile = helper.getLevel().getBlockEntity(pos);
                                        if (tile instanceof TileEntityLightBlock) {
                                            cleanup.add(() -> {
                                                if (helper.getLevel().getBlockState(pos).equals(light)
                                                        && helper.getLevel().getBlockEntity(pos) == tile) {
                                                    helper.getLevel().setBlockAndUpdate(pos, initial.get(pos));
                                                }
                                            });
                                        }
                                    }
                                }
                            }
                        }
                    }
                    helper.assertTrue(found, "Daytime dark-room searchlight produced no LIGHT_AIR in scan range"
                            + " (dayTime=" + helper.getLevel().getDayTime() + ", rawBrightness=" + brightness
                            + ", searchlight=" + ship.getStateMinor(ID.M.LevelSearchlight)
                            + ", tick=" + ship.tickCount + ", period=" + ConfigHandler.cdSearchLight() + ")");
                } finally {
                    helper.getLevel().setDayTime(dayTime);
                    ConfigHandler.canSearchlight = enabled;
                }
                helper.succeed();
            });
        }, room.stream().map(Vec3::atCenterOf).toArray(Vec3[]::new));
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "searchlight_brightness", timeoutTicks = 200)
    public static void akatsukiSearchlightFollowsRawBrightness(GameTestHelper helper) {
        long dayTime = helper.getLevel().getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = BlockPos.containing(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.cdSearchLight = 256;
        ConfigHandler.canSearchlight = true;
        BasicEntityShip ship = preparedAkatsuki(helper, entities);
        GameTestEntities.onCompletion(helper, () -> {
            clearLights(helper, scan);
            helper.getLevel().setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "searchlight brightness cleanup");
        helper.getLevel().setDayTime(6000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) >= 11,
                        "Fixture: daytime surface did not settle at raw brightness 11+"))
                .thenExecute(() -> {
                    clearLights(helper, scan);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(),
                            "Searchlight placed a light on a bright daytime surface");
                    helper.getLevel().setDayTime(18000L);
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night surface did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    clearLights(helper, scan);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(!lightSources(helper, scan).isEmpty(),
                            "Searchlight placed no light on a dark night surface");
                    clearLights(helper, scan);
                    ConfigHandler.canSearchlight = false;
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(), "Disabled config placed a searchlight");
                    ConfigHandler.canSearchlight = true;
                    int level = ship.getStateMinor(ID.M.LevelSearchlight);
                    ship.setStateMinor(ID.M.LevelSearchlight, 0);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(), "LevelSearchlight=0 placed a searchlight");
                    ship.setStateMinor(ID.M.LevelSearchlight, level);
                    entities.allowOutOfFuel(ship);
                    ship.setStateFlag(ID.F.NoFuel, true);
                    ship.calcShipAttributes(31, false);
                    assertLight(helper, ship, 1);
                    helper.assertTrue(ship.getStateFlag(ID.F.NoFuel), "Fixture: NoFuel flag was ignored");
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(), "NoFuel searchlight placed a light");
                    ship.setStateFlag(ID.F.NoFuel, false);
                }).thenSucceed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "searchlight_renew", timeoutTicks = 200)
    public static void akatsukiSearchlightRenewsNearbyLight(GameTestHelper helper) {
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = BlockPos.containing(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.cdSearchLight = 256;
        ConfigHandler.canSearchlight = true;
        BasicEntityShip ship = preparedAkatsuki(helper, entities);
        GameTestEntities.onCompletion(helper, () -> {
            clearLights(helper, scan);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "searchlight renewal cleanup");
        BlockPos lightPos = scan.get(0);
        helper.getLevel().setBlockAndUpdate(lightPos, ModBlocks.LIGHT_AIR.get().defaultBlockState());
        BlockEntity tile = helper.getLevel().getBlockEntity(lightPos);
        helper.assertTrue(tile instanceof TileEntityLightBlock, "Fixture: placed light has no light block entity");
        TileEntityLightBlock light = (TileEntityLightBlock) tile;
        light.setTicksRemaining(50);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) >= 11,
                        "Fixture: placed light did not settle at raw brightness 11+"))
                .thenExecute(() -> {
                    helper.assertTrue(light.getTicksRemaining() > 0 && light.getTicksRemaining() <= 50,
                            "Fixture: light lifespan before renewal was not in (0, 50]: "
                                    + light.getTicksRemaining());
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    List<BlockPos> found = lightSources(helper, scan);
                    helper.assertTrue(found.size() == 1 && found.contains(lightPos),
                            "Renewal placed another light: " + found);
                    helper.assertTrue(light.getTicksRemaining() == 200,
                            "Renewal must restore 200 ticks, observed " + light.getTicksRemaining());
                }).thenSucceed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "searchlight_liquid", timeoutTicks = 200)
    public static void akatsukiSearchlightPlacesLiquidLightAndRestoresWater(GameTestHelper helper) {
        long dayTime = helper.getLevel().getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = BlockPos.containing(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        List<BlockPos> scan = searchlightScan(shipPos);
        List<BlockPos> water = new ArrayList<>(scan);
        water.add(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.cdSearchLight = 256;
        ConfigHandler.canSearchlight = true;
        BasicEntityShip ship = preparedAkatsuki(helper, entities);
        GameTestEntities.onCompletion(helper, () -> {
            restoreAir(helper, water);
            helper.getLevel().setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "searchlight water cleanup");
        helper.getLevel().setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: underwater fixture did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    fillWater(helper, water);
                    for (BlockPos pos : water) {
                        helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.WATER)
                                        && helper.getLevel().getFluidState(pos).isSource(),
                                "Fixture: water source was not placed at " + pos);
                    }
                    int brightness = helper.getLevel().getMaxLocalRawBrightness(shipPos);
                    helper.assertTrue(brightness < 11,
                            "Fixture: submerged darkness was not below 11, observed " + brightness);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    List<BlockPos> lights = lightSources(helper, scan);
                    helper.assertTrue(lights.size() == 1,
                            "Underwater searchlight must place exactly one light, found " + lights);
                    BlockPos lightPos = lights.get(0);
                    helper.assertTrue(helper.getLevel().getBlockState(lightPos).is(ModBlocks.LIGHT_LIQUID.get()),
                            "Underwater searchlight must place LIGHT_LIQUID at " + lightPos);
                    helper.assertTrue(helper.getLevel().getFluidState(lightPos).is(Fluids.WATER)
                                    && helper.getLevel().getFluidState(lightPos).isSource(),
                            "LIGHT_LIQUID must expose a water source fluid");
                    BlockEntity tile = helper.getLevel().getBlockEntity(lightPos);
                    helper.assertTrue(tile instanceof TileEntityLightBlock, "LIGHT_LIQUID must own a light block entity");
                    TileEntityLightBlock light = (TileEntityLightBlock) tile;
                    light.setTicksRemaining(0);
                    TileEntityLightBlock.serverTick(helper.getLevel(), lightPos,
                            helper.getLevel().getBlockState(lightPos), light);
                    helper.assertTrue(helper.getLevel().getBlockState(lightPos).is(Blocks.WATER),
                            "Expired underwater light must leave water, found "
                                    + helper.getLevel().getBlockState(lightPos));
                    helper.assertTrue(helper.getLevel().getFluidState(lightPos).isSource(),
                            "Expired underwater light must leave a water source");
                    restoreAir(helper, water);
                }).thenSucceed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "searchlight_flowing", timeoutTicks = 200)
    public static void akatsukiSearchlightSkipsFlowingWater(GameTestHelper helper) {
        long dayTime = helper.getLevel().getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = BlockPos.containing(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.cdSearchLight = 256;
        ConfigHandler.canSearchlight = true;
        BasicEntityShip ship = preparedAkatsuki(helper, entities);
        GameTestEntities.onCompletion(helper, () -> {
            restoreAir(helper, scan);
            helper.getLevel().setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "searchlight flowing-water cleanup");
        helper.getLevel().setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        helper.getLevel().getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: flowing-water fixture did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    for (BlockPos pos : scan) {
                        helper.getLevel().setBlockAndUpdate(pos,
                                Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 1));
                    }
                    for (BlockPos pos : scan) {
                        helper.assertTrue(helper.getLevel().getBlockState(pos).is(Blocks.WATER)
                                        && !helper.getLevel().getFluidState(pos).isSource(),
                                "Fixture: flowing water was not placed at " + pos);
                    }
                    int brightness = helper.getLevel().getMaxLocalRawBrightness(shipPos);
                    helper.assertTrue(brightness < 11,
                            "Fixture: flowing-water darkness was not below 11, observed " + brightness);
                    moveShip(helper, ship, shipPos);
                    ship.tickCount = 0;
                    ship.updateSearchlight();
                    helper.assertTrue(lightSources(helper, scan).isEmpty(),
                            "Flowing water must not receive a light, found " + lightSources(helper, scan));
                    restoreAir(helper, scan);
                }).thenSucceed();
    }

    private static BasicEntityShip akatsuki(GameTestHelper helper, GameTestEntities entities) {
        BasicEntityShip ship = entities.add(ModEntities.DESTROYER_AKATSUKI.get().create(helper.getLevel()));
        helper.assertTrue(ship != null, "Could not create Akatsuki");
        ship.setNoAi(true);
        ship.setInvulnerable(true);
        return ship;
    }

    private static BasicEntityShip preparedAkatsuki(GameTestHelper helper, GameTestEntities entities) {
        BasicEntityShip ship = akatsuki(helper, entities);
        ship.setPos(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        ship.setStateMinor(ID.M.NumGrudge, 500);
        ship.setStateFlag(ID.F.NoFuel, false);
        flags(helper, ship, true, true);
        ship.calcShipAttributes(31, false);
        ship.tickCount = 0;
        assertLight(helper, ship, 1);
        helper.assertTrue(ship.isAlive() && !ship.isRemoved() && ship.getGrudge() == 500
                        && !ship.getStateFlag(ID.F.NoFuel) && ConfigHandler.canSearchlight()
                        && ship.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) == 0,
                "Searchlight resource, config or period fixture was ignored");
        return ship;
    }

    private static void moveShip(GameTestHelper helper, BasicEntityShip ship, BlockPos shipPos) {
        ship.setPos(helper.absoluteVec(ShipConsumptionDefaultsGameTests.SPAWN));
        helper.assertTrue(ship.blockPosition().equals(shipPos), "Fixture: ship did not stay at the fixture position");
    }

    private static List<BlockPos> searchlightScan(BlockPos shipPos) {
        List<BlockPos> positions = new ArrayList<>();
        for (int x = -1; x <= 1; x++) {
            for (int y = 1; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    positions.add(shipPos.offset(x, y, z));
                }
            }
        }
        return positions;
    }

    private static List<BlockPos> lightSources(GameTestHelper helper, List<BlockPos> positions) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : positions) {
            BlockState state = helper.getLevel().getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                found.add(pos);
            }
        }
        return found;
    }

    private static void clearLights(GameTestHelper helper, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            BlockState state = helper.getLevel().getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                helper.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }

    private static void fillWater(GameTestHelper helper, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            helper.getLevel().setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
        }
    }

    private static void restoreAir(GameTestHelper helper, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            helper.getLevel().setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
    }

    private static void flags(GameTestHelper helper, BasicEntityShip ship, boolean married, boolean effect) {
        ship.setStateFlag(ID.F.IsMarried, married);
        ship.setStateFlag(ID.F.UseRingEffect, effect);
        helper.assertTrue(ship.getStateFlag(ID.F.IsMarried) == married && ship.getStateFlag(ID.F.UseRingEffect) == effect,
                "Marriage or ring-effect fixture was ignored");
    }

    private static void equipTwoLights(GameTestHelper helper, BasicEntityShip ship) {
        for (int slot = 0; slot < 2; slot++) {
            ship.getCapaShipInventory().setStackInSlot(slot, new ItemStack(ModItems.EQUIP_SEARCHLIGHT.get()));
            helper.assertTrue(ship.getCapaShipInventory().getStackInSlot(slot).is(ModItems.EQUIP_SEARCHLIGHT.get()),
                    "Searchlight equipment fixture was ignored");
        }
    }

    private static void assertLight(GameTestHelper helper, BasicEntityShip ship, int expected) {
        helper.assertTrue(ship.getStateMinor(ID.M.LevelSearchlight) == expected,
                "Expected searchlight " + expected + ", found " + ship.getStateMinor(ID.M.LevelSearchlight));
    }

    private static void assertLoadedLights(GameTestHelper helper, BasicEntityShip ship) {
        helper.assertTrue(ship.getStateFlag(ID.F.IsMarried) && ship.getStateFlag(ID.F.UseRingEffect),
                "Saved marriage or ring-effect state was not loaded");
        for (int slot = 0; slot < 2; slot++) {
            helper.assertTrue(ship.getCapaShipInventory().getStackInSlot(slot).is(ModItems.EQUIP_SEARCHLIGHT.get()),
                    "Saved searchlight equipment was not loaded");
        }
        assertLight(helper, ship, 1);
        flags(helper, ship, true, false);
        ship.calcShipAttributes(31, false);
        assertLight(helper, ship, 2);
    }
}
