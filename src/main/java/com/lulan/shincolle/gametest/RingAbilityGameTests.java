package com.lulan.shincolle.gametest;

import com.lulan.shincolle.capability.CapaTeitoku;
import com.lulan.shincolle.capability.CapaTeitokuProvider;
import com.lulan.shincolle.handler.ConfigHandler;
import com.lulan.shincolle.init.ModItems;
import com.lulan.shincolle.network.S2CGUISyncPacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.utility.EntityHelper;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.UUID;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class RingAbilityGameTests {
    private RingAbilityGameTests() { }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ring_ability_config")
    public static void fullAndMiscPacketsDeliverSeparateClientSettings(GameTestHelper helper) throws Exception {
        int[] server = ConfigHandler.ringAbility;
        int[] client = ConfigHandler.syncedRingAbility;
        try {
            int[] settings = {-1, 2, 13, 0, 9};
            ConfigHandler.ringAbility = settings.clone();
            ConfigHandler.syncedRingAbility = null;
            helper.assertTrue(ConfigHandler.ringAbility(true, 2) == 13
                            && ConfigHandler.syncedRingAbility != ConfigHandler.ringAbility,
                    "before delivery the client must initialize from a separate local settings copy");
            ConfigHandler.ringAbility[2] = 14;
            helper.assertTrue(ConfigHandler.ringAbility(true, 2) == 13,
                    "later local settings changes must not overwrite the client mirror");
            ConfigHandler.ringAbility[2] = 13;
            CapaTeitoku source = new CapaTeitoku();
            source.setHasRing(true);
            source.setRingActive(true);
            source.setMarriageNum(7);
            source.setFormatID(0, 12345);
            for (boolean full : new boolean[]{false, true}) {
                ConfigHandler.syncedRingAbility = new int[]{99, 99, 99, 99, 99};
                FriendlyByteBuf wire = new FriendlyByteBuf(Unpooled.buffer());
                FriendlyByteBuf payload = null;
                try {
                    (full ? S2CGUISyncPacket.syncPlayerFull(source) : S2CGUISyncPacket.syncPlayerMisc(source))
                            .encode(wire);
                    helper.assertTrue(wire.readByte() == (full ? S2CGUISyncPacket.SyncPlayerProp
                            : S2CGUISyncPacket.SyncPlayerProp_Misc), "packet must use the real misc/full writer");
                    int length = wire.readVarInt();
                    payload = new FriendlyByteBuf(Unpooled.wrappedBuffer(wire.readByteArray(length)));
                    CapaTeitoku target = new CapaTeitoku();
                    Method read = S2CGUISyncPacket.class.getDeclaredMethod("readPlayerMisc",
                            FriendlyByteBuf.class, CapaTeitoku.class);
                    read.setAccessible(true);
                    read.invoke(null, payload, target);
                    helper.assertTrue(target.hasRing() && target.isRingActive() && target.getMarriageNum() == 7,
                            "capability must round-trip to another instance");
                    helper.assertTrue(Arrays.equals(ConfigHandler.syncedRingAbility, settings)
                                    && Arrays.equals(ConfigHandler.ringAbility, settings)
                                    && ConfigHandler.ringAbility != ConfigHandler.syncedRingAbility,
                            "delivery must not overwrite or alias the logical server settings");
                    ConfigHandler.syncedRingAbility[2] = 8;
                    helper.assertTrue(ConfigHandler.ringAbility(true, 2) == 8
                                    && ConfigHandler.ringAbility(false, 2) == 13,
                            "one accessor must choose the appropriate side");
                    if (full) helper.assertTrue(payload.readInt() == 12345, "full payload suffix must follow settings");
                    else helper.assertTrue(!payload.isReadable(), "misc reader must consume all settings");
                } finally {
                    if (payload != null) payload.release();
                    wire.release();
                }
            }
        } finally {
            ConfigHandler.ringAbility = server;
            ConfigHandler.syncedRingAbility = client;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ring_ability_config")
    public static void liquidMiningMultipliesCurrentSpeedAndRespectsLimits(GameTestHelper helper) {
        int[] settings = ConfigHandler.ringAbility;
        try {
            ConfigHandler.ringAbility = new int[]{0, 6, 30, 20, 12};
            FakePlayer player = player(helper);
            CapaTeitoku capa = capability(helper, player);
            BlockPos water = helper.absolutePos(new BlockPos(1, 2, 1));
            helper.getLevel().setBlock(water, Blocks.WATER.defaultBlockState(), 3);
            player.moveTo(Vec3.atCenterOf(water));
            helper.assertTrue(EntityHelper.checkEntityIsInLiquid(player), "fixture feet must be liquid");
            capa.setMarriageNum(3);
            helper.assertTrue(Math.abs(speed(player, 1) - 8) < 0.0001, "three marriages must produce speed 8");
            helper.assertTrue(Math.abs(speed(player, 2) - 16) < 0.0001,
                    "existing new-speed correction must be multiplied, not overwritten");
            capa.setMarriageNum(40);
            helper.assertTrue(Math.abs(speed(player, 1) - 35) < 0.0001, "marriages must cap at the setting");
            capa.setRingActive(false);
            helper.assertTrue(speed(player, 1) == 1, "inactive ring must not boost");
            capa.setRingActive(true);
            capa.setHasRing(false);
            helper.assertTrue(speed(player, 1) == 1, "missing ring must not boost");
            capa.setHasRing(true);
            ConfigHandler.ringAbility[2] = 0;
            helper.assertTrue(speed(player, 1) == 1, "zero mining setting must disable");
            ConfigHandler.ringAbility[2] = -1;
            helper.assertTrue(speed(player, 1) == 1, "negative mining setting must disable");
            ConfigHandler.ringAbility[2] = 30;
            player.moveTo(Vec3.atCenterOf(water.above(2)));
            helper.assertTrue(!EntityHelper.checkEntityIsInLiquid(player) && speed(player, 1) == 1,
                    "land must not boost");
        } finally {
            ConfigHandler.ringAbility = settings;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ring_ability_config")
    public static void fireImmunityUsesDamageTagThresholdAndActiveRing(GameTestHelper helper) {
        int[] settings = ConfigHandler.ringAbility;
        try {
            ConfigHandler.ringAbility = new int[]{0, 6, 30, 20, 12};
            FakePlayer player = player(helper);
            CapaTeitoku capa = capability(helper, player);
            capa.setMarriageNum(12);
            player.setSecondsOnFire(30);
            helper.assertTrue(player.isOnFire(), "fixture must actually burn");
            helper.assertTrue(attack(player, player.damageSources().onFire()).isCanceled() && !player.isOnFire(),
                    "fire tag damage must cancel and extinguish at the threshold");
            capa.setMarriageNum(11);
            helper.assertTrue(!attack(player, player.damageSources().onFire()).isCanceled(), "below threshold is not immune");
            capa.setMarriageNum(12);
            ConfigHandler.ringAbility[4] = -1;
            helper.assertTrue(!attack(player, player.damageSources().onFire()).isCanceled(), "negative disables immunity");
            ConfigHandler.ringAbility[4] = 12;
            helper.assertTrue(!attack(player, player.damageSources().fall()).isCanceled(), "non-fire damage must remain");
            capa.setRingActive(false);
            helper.assertTrue(!attack(player, player.damageSources().onFire()).isCanceled(), "inactive ring is not immune");
            capa.setRingActive(true);
            capa.setHasRing(false);
            helper.assertTrue(!attack(player, player.damageSources().onFire()).isCanceled(), "missing ring is not immune");
        } finally {
            ConfigHandler.ringAbility = settings;
        }
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft", batch = "ring_ability_config")
    public static void breathingUsesServerSettingsWithoutClientMirrorInterference(GameTestHelper helper) {
        int[] server = ConfigHandler.ringAbility;
        int[] client = ConfigHandler.syncedRingAbility;
        try {
            ConfigHandler.ringAbility = new int[]{0, -1, 30, 20, 12};
            ConfigHandler.syncedRingAbility = new int[]{-1, -1, -1, -1, -1};
            FakePlayer player = player(helper);
            capability(helper, player);
            player.tickCount = 128;
            player.setAirSupply(20);
            var ring = ModItems.MARRIAGE_RING.get();
            ring.inventoryTick(ring.getDefaultInstance(), helper.getLevel(), player, 0, false);
            helper.assertTrue(player.getAirSupply() == 300, "existing breathing must use the server accessor");
        } finally {
            ConfigHandler.ringAbility = server;
            ConfigHandler.syncedRingAbility = client;
        }
        helper.succeed();
    }

    private static FakePlayer player(GameTestHelper helper) {
        return new FakePlayer(helper.getLevel(), new GameProfile(UUID.randomUUID(), "ring_ability"));
    }

    private static CapaTeitoku capability(GameTestHelper helper, FakePlayer player) {
        CapaTeitoku capa = player.getCapability(CapaTeitokuProvider.CAPABILITY).orElse(null);
        helper.assertTrue(capa != null, "player must have the real admiral capability");
        capa.setHasRing(true);
        capa.setRingActive(true);
        return capa;
    }

    private static float speed(FakePlayer player, float currentSpeed) {
        PlayerEvent.BreakSpeed event = new PlayerEvent.BreakSpeed(player, Blocks.STONE.defaultBlockState(), 1,
                player.blockPosition());
        event.setNewSpeed(currentSpeed);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getNewSpeed();
    }

    private static LivingAttackEvent attack(FakePlayer player, DamageSource source) {
        LivingAttackEvent event = new LivingAttackEvent(player, source, 1);
        MinecraftForge.EVENT_BUS.post(event);
        return event;
    }
}
