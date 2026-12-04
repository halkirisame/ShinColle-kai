package com.lulan.shincolle.gametest;

import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerAkatsukiMob;
import com.lulan.shincolle.entity.destroyer.EntityDestroyerHibikiMob;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModBlocks;
import com.lulan.shincolle.item.ShipSpawnEgg;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.TargetHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;

/** Hostile ships spawned through the production spawn-egg path and their searchlight. */
@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class HostileAkatsukiSearchlightGameTests {

    private HostileAkatsukiSearchlightGameTests() {
    }

    @GameTest(template = "arena", batch = "hostile_akatsuki_searchlight", timeoutTicks = 200)
    public static void hostileAkatsukiSearchlightLightsDarkness(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostileFromEgg(helper, entities, ID.ShipClass.DDAkatsuki, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearLights(level, scan);
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile Akatsuki searchlight cleanup");
        level.setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night arena did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearLights(level, scan);
                    for (BlockPos pos : scan) {
                        helper.assertTrue(level.getBlockState(pos).is(Blocks.AIR)
                                        && level.getBlockEntity(pos) == null,
                                "Fixture: searchlight scan must start as empty, unlit air at " + pos);
                    }
                    helper.assertTrue(hostile instanceof EntityDestroyerAkatsukiMob,
                            "Production spawn path did not create the hostile Akatsuki");
                    helper.assertTrue(hostile.isAlive() && !hostile.isRemoved(), "Fixture: hostile is not alive");
                    helper.assertTrue(hostile.getStateMinor(ID.M.LevelSearchlight) == 0,
                            "Fixture: hostile Akatsuki must start without LevelSearchlight");
                    helper.assertTrue(hostile.getStateMinor(ID.M.LevelFlare) == 0,
                            "Fixture: hostile Akatsuki must start without LevelFlare");
                    helper.assertTrue(!hostile.getStateFlag(ID.F.NoFuel), "Fixture: hostile must not run out of fuel");
                    helper.assertTrue(ConfigHandler.canSearchlight(), "Fixture: searchlight config was ignored");
                    helper.assertTrue(ConfigHandler.cdSearchLight() == 256, "Fixture: searchlight period was ignored");
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) < 11,
                            "Fixture: hostile must stand in darkness");
                    hostile.tickCount = 0;
                    helper.assertTrue(hostile.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) == 0,
                            "Fixture: searchlight period gate is not open");
                    hostile.updateSearchlight();
                    List<BlockPos> lights = searchlightBlocks(level, scan);
                    helper.assertTrue(!lights.isEmpty(),
                            "Hostile Akatsuki should place a light in darkness.");
                    for (BlockPos pos : lights) {
                        helper.assertTrue(level.getBlockState(pos).is(ModBlocks.LIGHT_AIR.get()),
                                "Hostile Akatsuki searchlight must place LIGHT_AIR at " + pos);
                    }
                    Mob target = entities.add(EntityType.ZOMBIE.create(level));
                    helper.assertTrue(target != null, "Could not create detection target");
                    target.setInvisible(true);
                    helper.assertTrue(target.isInvisible(), "Detection target must be invisible");
                    helper.assertTrue(!TargetHelper.canDetectTarget(hostile, target),
                            "Hostile Akatsuki must not detect an invisible target without LevelSearchlight");
                }).thenSucceed();
    }

    @GameTest(template = "arena", batch = "hostile_hibiki_searchlight", timeoutTicks = 200)
    public static void hostileHibikiWithoutSearchlightStaysDark(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        long dayTime = level.getDayTime();
        boolean enabled = ConfigHandler.canSearchlight();
        int period = ConfigHandler.cdSearchLight();
        BlockPos shipPos = helper.absolutePos(new BlockPos(2, 2, 2));
        List<BlockPos> scan = searchlightScan(shipPos);
        GameTestEntities entities = GameTestEntities.open(helper);
        ConfigHandler.canSearchlight = true;
        ConfigHandler.cdSearchLight = 256;
        BasicEntityShipHostile hostile = spawnHostileFromEgg(helper, entities, ID.ShipClass.DDHibiki, shipPos);
        GameTestEntities.onCompletion(helper, () -> {
            clearLights(level, scan);
            level.setDayTime(dayTime);
            ConfigHandler.canSearchlight = enabled;
            ConfigHandler.cdSearchLight = period;
        }, "hostile Hibiki searchlight cleanup");
        level.setDayTime(18000L);
        helper.startSequence().thenWaitUntil(() -> helper.assertTrue(
                        level.getMaxLocalRawBrightness(shipPos) < 11,
                        "Fixture: night arena did not settle below raw brightness 11"))
                .thenExecute(() -> {
                    moveHostile(helper, hostile, shipPos);
                    clearLights(level, scan);
                    for (BlockPos pos : scan) {
                        helper.assertTrue(level.getBlockState(pos).is(Blocks.AIR)
                                        && level.getBlockEntity(pos) == null,
                                "Fixture: searchlight scan must start as empty, unlit air at " + pos);
                    }
                    helper.assertTrue(hostile instanceof EntityDestroyerHibikiMob,
                            "Production spawn path did not create the hostile Hibiki");
                    helper.assertTrue(hostile.isAlive() && !hostile.isRemoved(), "Fixture: hostile is not alive");
                    helper.assertTrue(hostile.getStateMinor(ID.M.LevelSearchlight) == 0,
                            "Fixture: hostile Hibiki must not carry LevelSearchlight");
                    helper.assertTrue(hostile.getStateMinor(ID.M.LevelFlare) == 0,
                            "Fixture: hostile Hibiki must not carry LevelFlare");
                    helper.assertTrue(!hostile.getStateFlag(ID.F.NoFuel), "Fixture: hostile must not run out of fuel");
                    helper.assertTrue(ConfigHandler.canSearchlight(), "Fixture: searchlight config was ignored");
                    helper.assertTrue(ConfigHandler.cdSearchLight() == 256, "Fixture: searchlight period was ignored");
                    helper.assertTrue(level.getMaxLocalRawBrightness(hostile.blockPosition()) < 11,
                            "Fixture: hostile must stand in darkness");
                    hostile.tickCount = 0;
                    helper.assertTrue(hostile.tickCount % Math.max(1, ConfigHandler.cdSearchLight()) == 0,
                            "Fixture: searchlight period gate is not open");
                    hostile.updateSearchlight();
                    helper.assertTrue(searchlightBlocks(level, scan).isEmpty(),
                            "Hostile Hibiki must not place a light without a searchlight.");
                }).thenSucceed();
    }

    private static BasicEntityShipHostile spawnHostileFromEgg(GameTestHelper helper, GameTestEntities entities,
                                                              int shipClass, BlockPos shipPos) {
        EntityType<?> type = ShipSpawnEgg.getEntityTypeForClass(shipClass + ShipSpawnEgg.MOB_OFFSET);
        helper.assertTrue(type != null, "No entity type for hostile ship class " + shipClass);
        Entity entity = type.create(helper.getLevel());
        helper.assertTrue(entity instanceof BasicEntityShipHostile,
                "Hostile ship class " + shipClass + " did not create a BasicEntityShipHostile");
        BasicEntityShipHostile hostile = entities.add((BasicEntityShipHostile) entity);
        hostile.initAttrs(0);
        moveHostile(helper, hostile, shipPos);
        if (!helper.getLevel().addFreshEntity(hostile)) {
            throw new AssertionError("Failed to add hostile ship for searchlight test.");
        }
        return hostile;
    }

    private static void moveHostile(GameTestHelper helper, BasicEntityShipHostile hostile, BlockPos shipPos) {
        hostile.moveTo(shipPos.getX() + 0.5D, shipPos.getY(), shipPos.getZ() + 0.5D, 0F, 0F);
        helper.assertTrue(hostile.blockPosition().equals(shipPos),
                "Searchlight must stay at this arena's relative light position");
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

    private static List<BlockPos> searchlightBlocks(ServerLevel level, List<BlockPos> positions) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                found.add(pos);
            }
        }
        return found;
    }

    private static void clearLights(ServerLevel level, List<BlockPos> positions) {
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            if (state.is(ModBlocks.LIGHT_AIR.get()) || state.is(ModBlocks.LIGHT_LIQUID.get())) {
                level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            }
        }
    }
}
