package com.lulan.shincolle.ai.perf;

import com.lulan.shincolle.ai.ShipResourceGate;
import com.lulan.shincolle.ai.domain.DimensionKey;
import com.lulan.shincolle.ai.domain.TargetHandle;
import com.lulan.shincolle.ai.domain.TargetObservationProfiler;
import com.lulan.shincolle.ai.domain.TargetPredicateFacts;
import com.lulan.shincolle.ai.domain.TargetPredicateKind;
import com.lulan.shincolle.ai.domain.TargetPredicatePolicy;
import com.lulan.shincolle.ai.domain.TargetTraitClassification;
import com.lulan.shincolle.ai.domain.TargetTraitClassifier;
import com.lulan.shincolle.ai.domain.TargetTraitKind;
import com.lulan.shincolle.ai.domain.action.ActionInhibitReason;
import com.lulan.shincolle.ai.domain.task.ShipResourceRules;
import com.lulan.shincolle.ai.observation.MinecraftTargetClassificationAdapter;
import com.lulan.shincolle.ai.observation.MinecraftTargetResolver;
import com.lulan.shincolle.ai.observation.TargetTraitAssignment;
import com.lulan.shincolle.capability.CapaShipInventory;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.IShipFloating;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.server.ServerDataManager;
import com.lulan.shincolle.team.TeamData;
import com.lulan.shincolle.utility.EntityHelper;
import com.lulan.shincolle.utility.TargetHelper;
import com.lulan.shincolle.utility.TeamHelper;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.RegistryObject;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.lang.management.ManagementFactory;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.IntSupplier;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Deterministic wall-clock and thread-allocation microbenchmark suite for server-side
 * tick hotpaths (target classification, team relation lookup, water depth/buoyancy,
 * auto-pump gating, and target resolution).
 * Runs a quick sanity pass during normal {@code test} and full rounds under {@code -Dai.bench=true}.
 */
class ServerHotpathBenchmarkTest {
    private static final boolean FULL = Boolean.parseBoolean(System.getProperty("ai.bench", "false"));
    private static final DimensionKey OVERWORLD = new DimensionKey("minecraft", "overworld");

    @BeforeAll
    static void bootstrapRegistries() throws ReflectiveOperationException {
        SharedConstants.tryDetectVersion();
        Field bootstrapped = Bootstrap.class.getDeclaredField("isBootstrapped");
        bootstrapped.setAccessible(true);
        if (!bootstrapped.getBoolean(null)) {
            bootstrapped.setBoolean(null, true);
            BuiltInRegistries.bootStrap();
        }
        Blocks.AIR.defaultBlockState().initCache();
        Blocks.WATER.defaultBlockState().initCache();
    }

    @Test
    void benchmarkServerHotpaths() throws Exception {
        HashMap<Integer, TeamData> prevTeams = swapStaticField(
                ServerDataManager.class, "mapTeamID", new HashMap<Integer, TeamData>());
        HashMap<Integer, String> prevUnattackable = swapStaticField(
                ServerDataManager.class, "unattackableTargetClass", new HashMap<Integer, String>());
        Field roValueField = RegistryObject.class.getDeclaredField("value");
        roValueField.setAccessible(true);
        Object prevDrum = roValueField.get(ModItems.EQUIP_DRUM);
        roValueField.set(ModItems.EQUIP_DRUM, Items.BUCKET);

        TeamData team100 = new TeamData(100, "Team100", "Admiral100");
        team100.addTeamAlly(300);
        team100.addTeamBanned(400);
        ServerDataManager.getAllTeamWorldData().put(100, team100);
        TeamData team200 = new TeamData(200, "Team200", "Admiral200");
        ServerDataManager.getAllTeamWorldData().put(200, team200);
        ServerDataManager.getUnattackableTargetClass().put("ArmorStand".hashCode(), "ArmorStand");

        try (AutoCloseable ignored = TargetTraitAssignment.overrideForTest(type -> Set.of())) {
            List<BenchResult> results = new ArrayList<>();
            results.add(benchTeamHelperAllyPlayerVsMob());
            results.add(benchTeamHelperBannedPlayerVsHostile());
            results.add(benchTeamHelperAllyPlayerVsOtherPlayer());
            results.add(benchTargetHelperUnattackList());
            results.add(benchTargetTraitClassifierMix());
            results.add(benchClassificationAdapterMob());
            results.add(benchClassificationAdapterDirectMob());
            results.add(benchTargetResolverResolve());
            results.add(benchTargetResolverStatic());
            results.add(benchEntityHelperWaterTwoPass());
            results.add(benchEntityHelperWaterNavigator());
            results.add(benchEntityHelperMoveInFluidNoCollision());
            results.add(benchShipResourceGateTickPumpOff());
            results.add(benchShipResourceGateTickPumpStepOff());
            results.add(benchShipResourceGateTickPumpOnOffTick());
            results.add(benchShipResourceGateTickPumpStepOnOffTick());
            results.add(benchShipResourceRulesDecide());

            if (FULL) {
                StringBuilder out = new StringBuilder();
                out.append("\n=== SERVER HOTPATH BENCHMARK RESULTS ===\n");
                out.append(String.format(Locale.ROOT,
                        "%-44s | %10s | %12s | %10s%n",
                        "Benchmark", "ns/op", "ops/sec", "bytes/op"));
                out.append("-".repeat(86)).append('\n');
                for (BenchResult r : results) {
                    out.append(String.format(Locale.ROOT,
                            "%-44s | %10.1f | %12.0f | %10.1f%n",
                            r.name, r.nsPerOp, r.opsPerSec(), r.bytesPerOp));
                }
                out.append("=== END SERVER HOTPATH BENCHMARK RESULTS ===\n");
                System.out.print(out);
            }

            for (BenchResult r : results) {
                assertTrue(r.nsPerOp >= 0D, "Elapsed time must be non-negative for " + r.name);
                assertTrue(r.sink > 0L, "Benchmark produced empty/zero output for " + r.name);
            }
        } finally {
            roValueField.set(ModItems.EQUIP_DRUM, prevDrum);
            swapStaticField(ServerDataManager.class, "mapTeamID", prevTeams);
            swapStaticField(ServerDataManager.class, "unattackableTargetClass", prevUnattackable);
        }
    }

    private BenchResult benchTeamHelperAllyPlayerVsMob() {
        return run("TeamHelper.checkIsAlly(player vs mob)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    boolean a = TeamHelper.checkIsAlly(100, 0);
                    boolean b = TeamHelper.checkIsBanned(100, 0);
                    return (a ? 1 : 0) + (b ? 2 : 0) + 1;
                });
    }

    private BenchResult benchTeamHelperBannedPlayerVsHostile() {
        return run("TeamHelper.checkIsBanned(player vs hostile)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    boolean a = TeamHelper.checkIsAlly(100, -100);
                    boolean b = TeamHelper.checkIsBanned(100, -100);
                    return (a ? 1 : 0) + (b ? 2 : 0) + 1;
                });
    }

    private BenchResult benchTeamHelperAllyPlayerVsOtherPlayer() {
        return run("TeamHelper.checkIsAlly(player vs player)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    boolean a = TeamHelper.checkIsAlly(100, 200);
                    boolean b = TeamHelper.checkIsBanned(100, 200);
                    return (a ? 1 : 0) + (b ? 2 : 0) + 1;
                });
    }

    private BenchResult benchTargetHelperUnattackList() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 64, 80);
        Zombie target = allocateZombie(level, UUID.randomUUID());
        return run("TargetHelper.checkUnattackTargetList",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () ->
                        TargetHelper.isEntityInvulnerable(target) ? 2 : 1);
    }

    private BenchResult benchTargetTraitClassifierMix() {
        TargetPredicateFacts mobFacts = new TargetPredicateFacts(
                true, true, true, false, false, false, false, false, false,
                false, true, false, false, false, false, false, false, true, false, false, false);
        TargetPredicateFacts shipFacts = new TargetPredicateFacts(
                true, true, true, false, false, false, false, false, false,
                false, true, false, false, false, true, false, false, false, true, true, false);
        TargetPredicateFacts subFacts = new TargetPredicateFacts(
                true, true, true, false, false, false, false, false, false,
                false, true, false, false, true, false, false, true, false, true, false, false);
        TargetPredicateFacts airFacts = new TargetPredicateFacts(
                true, true, true, false, false, false, false, false, false,
                false, true, true, false, false, false, false, false, false, true, false, false);
        Set<TargetTraitKind> empty = Set.of();
        return run("TargetTraitClassifier.classify(4-mix)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    TargetTraitClassification c0 = TargetTraitClassifier.classify(mobFacts, empty);
                    TargetTraitClassification c1 = TargetTraitClassifier.classify(shipFacts, empty);
                    TargetTraitClassification c2 = TargetTraitClassifier.classify(subFacts, empty);
                    TargetTraitClassification c3 = TargetTraitClassifier.classify(airFacts, empty);
                    return c0.traits().size() + c1.traits().size() + c2.traits().size() + c3.traits().size() + 1;
                });
    }

    private BenchResult benchClassificationAdapterMob() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 64, 80);
        StubShip source = StubShip.create(level, 100, false, 10);
        Zombie target = allocateZombie(level, UUID.randomUUID());
        TargetPredicatePolicy policy = new TargetPredicatePolicy(false, true, true, 0, false);
        return run("TargetClassificationAdapter.classify(mob)",
                FULL ? 20_000 : 300, FULL ? 100_000 : 500, () ->
                        MinecraftTargetClassificationAdapter.classify(
                                source, target, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy,
                                100L, TargetObservationProfiler.NOOP)
                                .classification().value().entity().valid() ? 2 : 1);
    }

    private BenchResult benchClassificationAdapterDirectMob() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 64, 80);
        StubShip source = StubShip.create(level, 100, false, 10);
        Zombie target = allocateZombie(level, UUID.randomUUID());
        TargetPredicatePolicy policy = new TargetPredicatePolicy(false, true, true, 0, false);
        return run("TargetClassificationAdapter.direct(mob)",
                FULL ? 20_000 : 300, FULL ? 100_000 : 500, () ->
                        MinecraftTargetClassificationAdapter.classifyDirect(
                                source, target, TargetPredicateKind.FRIENDLY_AUTOMATIC, policy)
                                .entity().valid() ? 2 : 1);
    }

    private BenchResult benchTargetResolverResolve() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 64, 80);
        UUID targetId = UUID.randomUUID();
        Zombie target = allocateZombie(level, targetId);
        level.registerEntity(targetId, target);
        TargetHandle handle = new TargetHandle(targetId, OVERWORLD);
        return run("MinecraftTargetResolver(new+resolve)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () ->
                        new MinecraftTargetResolver(level).resolve(handle).isPresent() ? 2 : 1);
    }

    private BenchResult benchTargetResolverStatic() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 64, 80);
        UUID targetId = UUID.randomUUID();
        Zombie target = allocateZombie(level, targetId);
        level.registerEntity(targetId, target);
        TargetHandle handle = new TargetHandle(targetId, OVERWORLD);
        return run("MinecraftTargetResolver.resolveEntity",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () ->
                        MinecraftTargetResolver.resolveEntity(level, handle) != null ? 2 : 1);
    }

    private BenchResult benchEntityHelperWaterTwoPass() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubFloatingMob mob = StubFloatingMob.create(level, 0.5D, 48.25D, 0.5D);
        return run("EntityHelper.depth+floating(2-pass,16w)",
                FULL ? 20_000 : 300, FULL ? 100_000 : 500, () -> {
                    EntityHelper.updateShipDepth(mob);
                    EntityHelper.updateShipFloatingGeneric(mob, mob);
                    return mob.getShipDepth() > 0D && mob.getShipFloatingDepth() > 0D ? 1 : 0;
                });
    }

    private BenchResult benchEntityHelperWaterNavigator() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubFloatingMob mob = StubFloatingMob.create(level, 0.5D, 48.25D, 0.5D);
        return run("EntityHelper.updateShipNavigator(16-water)",
                FULL ? 20_000 : 300, FULL ? 100_000 : 500, () -> {
                    EntityHelper.updateShipNavigator(mob);
                    return mob.getShipDepth() > 0D && mob.getShipFloatingDepth() > 0D ? 1 : 0;
                });
    }

    private BenchResult benchEntityHelperMoveInFluidNoCollision() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubFloatingMob mob = StubFloatingMob.create(level, 0.5D, 63.5D, 0.5D);
        mob.setInWaterFlag(true);
        mob.setShipDepth(1.0D);
        mob.setShipFloatingDepth(0.05D);
        Vec3 travel = Vec3.ZERO;
        return run("EntityHelper.moveEntityInFluid(no-coll)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    EntityHelper.moveEntityInFluid(mob, mob, travel);
                    return mob.getDeltaMovement() != null ? 1 : 0;
                });
    }

    private BenchResult benchShipResourceGateTickPumpOff() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubShip ship = StubShip.create(level, 100, false, 5);
        return run("ShipResourceGate.tickPump(AutoPump OFF)",
                FULL ? 30_000 : 300, FULL ? 150_000 : 500, () -> {
                    ShipResourceGate.TickResult r = ShipResourceGate.tickPump(ship);
                    return r.decision().allowed() ? 2 : 1;
                });
    }

    private BenchResult benchShipResourceGateTickPumpStepOff() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubShip ship = StubShip.create(level, 100, false, 5);
        return run("ShipResourceGate.tickPumpStep(OFF)",
                FULL ? 30_000 : 300, FULL ? 150_000 : 500, () -> {
                    ShipResourceGate.tickPumpStep(ship);
                    return 1;
                });
    }

    private BenchResult benchShipResourceGateTickPumpOnOffTick() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubShip ship = StubShip.create(level, 100, true, 5);
        return run("ShipResourceGate.tickPump(ON, off-tick)",
                FULL ? 30_000 : 300, FULL ? 150_000 : 500, () -> {
                    ShipResourceGate.TickResult r = ShipResourceGate.tickPump(ship);
                    return r.decision().allowed() ? 2 : 1;
                });
    }

    private BenchResult benchShipResourceGateTickPumpStepOnOffTick() throws Exception {
        StubServerLevel level = StubServerLevel.create(Level.OVERWORLD, 48, 64);
        StubShip ship = StubShip.create(level, 100, true, 5);
        return run("ShipResourceGate.tickPumpStep(ON,off-tk)",
                FULL ? 30_000 : 300, FULL ? 150_000 : 500, () -> {
                    ShipResourceGate.tickPumpStep(ship);
                    return 1;
                });
    }

    private BenchResult benchShipResourceRulesDecide() {
        ShipResourceRules.PumpFacts offFacts = new ShipResourceRules.PumpFacts(
                false, false, false, Set.of(), false, false, false, 50, 5);
        ShipResourceRules.PumpFacts onOffTick = new ShipResourceRules.PumpFacts(
                true, false, false, Set.of(), false, false, true, 50, 5);
        ShipResourceRules.PumpFacts blocked = new ShipResourceRules.PumpFacts(
                false, true, false, Set.of(ActionInhibitReason.NO_FUEL), false, false, false, 50, 8);
        return run("ShipResourceRules.decide(3-mix)",
                FULL ? 40_000 : 500, FULL ? 200_000 : 1_000, () -> {
                    int a = ShipResourceRules.decide(offFacts).reasons().size();
                    int b = ShipResourceRules.decide(onOffTick).reasons().size();
                    int c = ShipResourceRules.decide(blocked).reasons().size();
                    return a + b + c + 1;
                });
    }

    private static Zombie allocateZombie(ServerLevel level, UUID uuid) throws Exception {
        sun.misc.Unsafe unsafe = unsafe();
        StubZombie zombie = (StubZombie) unsafe.allocateInstance(StubZombie.class);
        writeField(Entity.class, zombie, "level", level);
        writeField(Entity.class, zombie, "uuid", uuid);
        writeField(Entity.class, zombie, "type", EntityType.ZOMBIE);
        writeField(Entity.class, zombie, "position", Vec3.ZERO);
        writeField(Entity.class, zombie, "blockPosition", BlockPos.ZERO);
        writeField(Entity.class, zombie, "bb", new AABB(0D, 0D, 0D, 0.6D, 1.95D, 0.6D));
        writeField(Entity.class, zombie, "deltaMovement", Vec3.ZERO);
        return zombie;
    }

    private static final class StubZombie extends Zombie {
        private StubZombie() {
            super(null);
        }

        @Override
        public boolean isAlive() {
            return true;
        }

        @Override
        public boolean isInvisible() {
            return false;
        }
    }

    private static sun.misc.Unsafe unsafe() throws ReflectiveOperationException {
        Field field = Class.forName("sun.misc.Unsafe").getDeclaredField("theUnsafe");
        field.setAccessible(true);
        return (sun.misc.Unsafe) field.get(null);
    }

    private static void writeField(Class<?> owner, Object target, String name, Object value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        field.set(target, value);
    }

    @SuppressWarnings("unchecked")
    private static <T> T swapStaticField(Class<?> owner, String name, T value)
            throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        field.setAccessible(true);
        T prev = (T) field.get(null);
        field.set(null, value);
        return prev;
    }

    private static final class StubServerLevel extends ServerLevel {
        private ResourceKey<Level> dimKey;
        private int waterMinY;
        private int waterMaxY;
        private Map<UUID, Entity> byUuid;

        private StubServerLevel() {
            super(null, null, null, null, null, null, null, false, 0L, null, false, null);
        }

        static StubServerLevel create(ResourceKey<Level> dimKey, int waterMinY, int waterMaxY)
                throws ReflectiveOperationException {
            StubServerLevel level = (StubServerLevel) unsafe().allocateInstance(StubServerLevel.class);
            level.dimKey = dimKey;
            level.waterMinY = waterMinY;
            level.waterMaxY = waterMaxY;
            level.byUuid = new HashMap<>();
            writeField(Level.class, level, "isClientSide", false);
            return level;
        }

        void registerEntity(UUID id, Entity entity) {
            this.byUuid.put(id, entity);
        }

        @Override
        public ResourceKey<Level> dimension() {
            return this.dimKey;
        }

        @Override
        public Entity getEntity(UUID uuid) {
            return this.byUuid.get(uuid);
        }

        @Override
        public int getMinBuildHeight() {
            return -64;
        }

        @Override
        public int getMaxBuildHeight() {
            return 320;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            int y = pos.getY();
            if (y >= this.waterMinY && y < this.waterMaxY) {
                return Blocks.WATER.defaultBlockState();
            }
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public FluidState getFluidState(BlockPos pos) {
            int y = pos.getY();
            if (y >= this.waterMinY && y < this.waterMaxY) {
                return Fluids.WATER.defaultFluidState();
            }
            return Fluids.EMPTY.defaultFluidState();
        }
    }

    private static final class StubFloatingMob extends Mob implements IShipFloating {
        private double depth;
        private double floatingDepth;
        private boolean canFloatUp;
        private boolean inWater;

        private StubFloatingMob() {
            super(null, null);
        }

        static StubFloatingMob create(ServerLevel level, double x, double y, double z)
                throws ReflectiveOperationException {
            StubFloatingMob mob = (StubFloatingMob) unsafe().allocateInstance(StubFloatingMob.class);
            writeField(Entity.class, mob, "level", level);
            writeField(Entity.class, mob, "position", new Vec3(x, y, z));
            writeField(Entity.class, mob, "blockPosition", BlockPos.containing(x, y, z));
            writeField(Entity.class, mob, "bb", new AABB(x - 0.3D, y, z - 0.3D, x + 0.3D, y + 1.6D, z + 0.3D));
            writeField(Entity.class, mob, "deltaMovement", Vec3.ZERO);
            return mob;
        }

        void setInWaterFlag(boolean value) {
            this.inWater = value;
        }

        @Override
        public boolean isInWater() {
            return this.inWater;
        }

        @Override
        public boolean isInLava() {
            return false;
        }

        @Override
        public double getShipDepth() {
            return this.depth;
        }

        @Override
        public void setShipDepth(double par1) {
            this.depth = par1;
        }

        @Override
        public double getShipFloatingDepth() {
            return this.floatingDepth;
        }

        @Override
        public void setShipFloatingDepth(double par1) {
            this.floatingDepth = par1;
        }

        @Override
        public int getStateMinor(int id) {
            return 0;
        }

        @Override
        public void setStateMinor(int state, int par1) {
        }

        @Override
        public boolean getStateFlag(int flag) {
            return flag == ID.F.CanFloatUp && this.canFloatUp;
        }

        @Override
        public void setStateFlag(int id, boolean flag) {
            if (id == ID.F.CanFloatUp) {
                this.canFloatUp = flag;
            }
        }

        @Override
        public boolean getUpdateFlag(int id) {
            return false;
        }

        @Override
        public void setUpdateFlag(int id, boolean value) {
        }
    }

    private static final class StubShip extends BasicEntityShip {
        private int uid;
        private boolean autoPump;
        private boolean sitting;
        private boolean noFuel;
        private boolean dead;
        private CapaShipInventory inv;

        private StubShip() {
            super(null, null);
        }

        static StubShip create(ServerLevel level, int uid, boolean autoPump, int tickCount)
                throws ReflectiveOperationException {
            StubShip ship = (StubShip) unsafe().allocateInstance(StubShip.class);
            writeField(Entity.class, ship, "level", level);
            writeField(Entity.class, ship, "uuid", UUID.randomUUID());
            writeField(Entity.class, ship, "type", EntityType.ZOMBIE);
            writeField(Entity.class, ship, "position", Vec3.ZERO);
            writeField(Entity.class, ship, "blockPosition", BlockPos.ZERO);
            writeField(Entity.class, ship, "bb", new AABB(0D, 0D, 0D, 0.5D, 1.6D, 0.5D));
            writeField(Entity.class, ship, "deltaMovement", Vec3.ZERO);
            ship.uid = uid;
            ship.autoPump = autoPump;
            ship.tickCount = tickCount;
            ship.inv = new CapaShipInventory(24, ship) {
                @Override
                public int getSlots() {
                    return 24;
                }

                @Override
                public ItemStack getStackInSlot(int slot) {
                    return ItemStack.EMPTY;
                }
            };
            return ship;
        }

        @Override
        public int getEquipType() {
            return 1;
        }

        @Override
        public int getPlayerUID() {
            return this.uid;
        }

        @Override
        public boolean getStateFlag(int id) {
            if (id == ID.F.AutoPump) {
                return this.autoPump;
            }
            if (id == ID.F.NoFuel) {
                return this.noFuel;
            }
            return false;
        }

        @Override
        public boolean isOrderedToSit() {
            return this.sitting;
        }

        @Override
        public boolean isDeadOrDying() {
            return this.dead;
        }

        @Override
        public boolean isAlive() {
            return !this.dead;
        }

        @Override
        public int getLevel() {
            return 50;
        }

        @Override
        public byte getShipType() {
            return ID.ShipType.DESTROYER;
        }

        @Override
        public CapaShipInventory getCapaShipInventory() {
            return this.inv;
        }
    }

    private BenchResult run(String name, int warmup, int iterations, IntSupplier body) {
        long sink = 0L;
        for (int i = 0; i < warmup; i++) {
            sink += body.getAsInt();
        }
        long allocBefore = currentThreadAllocatedBytes();
        long start = System.nanoTime();
        for (int i = 0; i < iterations; i++) {
            sink += body.getAsInt();
        }
        long elapsed = System.nanoTime() - start;
        long allocAfter = currentThreadAllocatedBytes();
        double nsPerOp = (double) elapsed / iterations;
        double bytesPerOp = allocBefore >= 0 && allocAfter >= allocBefore
                ? (double) (allocAfter - allocBefore) / iterations
                : -1D;
        return new BenchResult(name, nsPerOp, bytesPerOp, sink);
    }

    private static long currentThreadAllocatedBytes() {
        java.lang.management.ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        if (bean instanceof com.sun.management.ThreadMXBean sunBean && sunBean.isThreadAllocatedMemorySupported()) {
            return sunBean.getCurrentThreadAllocatedBytes();
        }
        return -1L;
    }

    private record BenchResult(String name, double nsPerOp, double bytesPerOp, long sink) {
        double opsPerSec() {
            return nsPerOp > 0D ? 1_000_000_000D / nsPerOp : 0D;
        }
    }
}
