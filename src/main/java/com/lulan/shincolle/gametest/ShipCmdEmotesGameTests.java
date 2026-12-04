package com.lulan.shincolle.gametest;

import com.lulan.shincolle.command.ShipCmdEmotes;
import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.init.ModEntities;
import com.lulan.shincolle.network.ParticlePacketRoute;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import com.lulan.shincolle.reference.Reference;
import com.lulan.shincolle.reference.ID;
import com.lulan.shincolle.server.ServerDataManager;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.CommandBlockEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.lang.reflect.Method;
import java.nio.ByteBuffer;

@GameTestHolder(Reference.MOD_ID)
@PrefixGameTestTemplate(false)
public final class ShipCmdEmotesGameTests {
    private ShipCmdEmotesGameTests() {
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void commandBlockEmotionUsesBlockBaseAndExistingPositionPayload(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try {
                verifyCommandBlock(helper);
            } catch (Exception failure) {
                helper.assertTrue(false, "Command block verification failed: " + failure);
            }
        }, new Vec3(1, 1, 1), new Vec3(2.25D, 2.75D, 3.25D));
    }

    private static void verifyCommandBlock(GameTestHelper helper) throws Exception {
        BlockPos relative = new BlockPos(1, 1, 1);
        helper.setBlock(relative, Blocks.COMMAND_BLOCK);
        BlockPos absolute = helper.absolutePos(relative);
        helper.assertTrue(helper.getLevel().getBlockEntity(absolute) instanceof CommandBlockEntity,
                "command block fixture must exist");
        CommandBlockEntity commandBlock = (CommandBlockEntity) helper.getLevel().getBlockEntity(absolute);
        CommandSourceStack source = commandBlock.getCommandBlock().createCommandSourceStack();
        helper.assertTrue(source.getEntity() == null && source.getLevel() == helper.getLevel(),
                "command block source must be non-entity in this dimension");
        Vec3 executionPosition = helper.absoluteVec(new Vec3(2.25D, 2.75D, 3.25D));
        source = source.withPosition(executionPosition);
        CommandDispatcher<CommandSourceStack> dispatcher = dispatcher();
        helper.assertTrue(dispatcher.execute("shipemotes heart", source) == 1,
                "command block must execute a named emotion");
        BlockPos executionBlock = BlockPos.containing(executionPosition);
        assertPacket(helper, packet(source, 1),
                new Vec3(executionBlock.getX() + 0.5D, executionBlock.getY(), executionBlock.getZ() + 0.5D), 2, 1);
        helper.assertTrue(dispatcher.execute("em 34", source) == 1,
                "command block alias must accept the highest valid emotion ID");
        helper.assertTrue(dispatcher.execute("shipemotes 35", source) == 0,
                "out-of-range emotion must still be rejected");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void consoleEmotionKeepsExecutionPositionAndArgumentRules(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try {
                verifyConsole(helper);
            } catch (Exception failure) {
                helper.assertTrue(false, "Console verification failed: " + failure);
            }
        }, new Vec3(1.25D, 2.75D, 3.5D));
    }

    private static void verifyConsole(GameTestHelper helper) throws Exception {
        Vec3 position = helper.absoluteVec(new Vec3(1.25D, 2.75D, 3.5D));
        CommandSourceStack source = helper.getLevel().getServer().createCommandSourceStack()
                .withLevel(helper.getLevel()).withPosition(position);
        helper.assertTrue(source.getEntity() == null && source.getLevel() == helper.getLevel(),
                "console fixture must be non-entity in this dimension");
        CommandDispatcher<CommandSourceStack> dispatcher = dispatcher();
        helper.assertTrue(dispatcher.execute("emo 34", source) == 1,
                "console must execute a numeric emotion through the alias");
        assertPacket(helper, packet(source, 34), position, 0, 34);
        ShipSummonGameTests.CapturingOwner sender = ShipSummonGameTests.owner(helper);
        CommandSourceStack randomSource = source.withSource(sender).withPosition(sender.position());
        for (int i = 0; i < 10; i++) {
            sender.messages.clear();
            helper.assertTrue(dispatcher.execute("shipemotes", randomSource) == 1,
                    "argument-free command must show an emotion");
            String message = sender.messages.get(0).getString();
            int emotion = Integer.parseInt(message.substring(message.indexOf("ID: ") + 4, message.indexOf(')')));
            helper.assertTrue(emotion >= 0 && emotion < 30, "random emotion must be in 0..29");
            assertPacket(helper, packet(randomSource, emotion), sender.position(), 0, emotion);
        }
        helper.assertTrue(dispatcher.execute("shipemotes unknown_emotion", source) == 0,
                "unknown emotion must still be rejected");
        helper.succeed();
    }

    @GameTest(template = "empty", templateNamespace = "minecraft")
    public static void entitySendersAndShipRaycastCoexist(GameTestHelper helper) {
        GameTestEntities.whenPositionsTicking(helper, () -> {
            try (GameTestEntities entities = GameTestEntities.open(helper)) {
                var player = ShipSummonGameTests.owner(helper);
                player.moveTo(helper.absoluteVec(new Vec3(2, 3, 2)));
                player.setYRot(0);
                player.setXRot(0);
                CommandDispatcher<CommandSourceStack> commands = dispatcher();
                helper.assertTrue(commands.execute("shipemotes love",
                        player.createCommandSourceStack().withPermission(0)) == 1,
                        "player without a viewed ship must succeed");
                assertEntityPacket(helper, player, 1, 0.65F);
                Cow cow = entities.add(EntityType.COW.create(helper.getLevel()));
                cow.moveTo(helper.absoluteVec(new Vec3(5, 3, 2)));
                helper.assertTrue(helper.getLevel().addFreshEntity(cow), "cow fixture must enter level");
                CommandSourceStack asCow = player.createCommandSourceStack().withEntity(cow);
                helper.assertTrue(commands.execute("shipemotes 1", asCow) == 1,
                        "execute-as non-player entity must succeed");
                assertEntityPacket(helper, cow, 1, 0.25F);
                BasicEntityShip ship = entities.add(ModEntities.DESTROYER_I.get().create(helper.getLevel()));
                ship.setShipUID(893_311);
                ship.setStateMinor(ID.M.NumGrudge, 10_000);
                ship.setStateFlag(ID.F.NoFuel, false);
                ship.moveTo(helper.absoluteVec(new Vec3(2, 3, 6)));
                helper.assertTrue(helper.getLevel().addFreshEntity(ship), "ship fixture must enter level");
                Vec3 aim = ship.position().add(0, ship.getBbHeight() * 0.5D, 0).subtract(player.getEyePosition());
                player.setXRot((float) -Math.toDegrees(Math.atan2(aim.y, aim.z)));
                helper.assertTrue(commands.execute("shipemotes 6", player.createCommandSourceStack()) == 1
                        && ship.getStateEmotion(ID.S.Emotion) == 6, "viewed ship must receive emotion");
                helper.assertTrue(commands.execute("shipemotes 7",
                        player.createCommandSourceStack().withEntity(ship)) == 1
                        && ship.getStateEmotion(ID.S.Emotion) == 7, "ship sender must receive its own emotion");
                var hostile = entities.add(ModEntities.DESTROYER_SHIMAKAZE_MOB.get().create(helper.getLevel()));
                hostile.moveTo(helper.absoluteVec(new Vec3(2, 3, 4)));
                helper.assertTrue(helper.getLevel().addFreshEntity(hostile), "hostile fixture must enter level");
                helper.assertTrue(commands.execute("shipemotes 8", player.createCommandSourceStack()) == 1
                        && hostile.getStateEmotion(ID.S.Emotion) == 8, "viewed hostile ship must receive emotion");
                helper.assertTrue(commands.execute("shipemotes 9",
                        player.createCommandSourceStack().withEntity(hostile)) == 1
                        && hostile.getStateEmotion(ID.S.Emotion) == 9, "hostile sender must receive emotion");
                helper.assertTrue(commands.getCompletionSuggestions(commands.parse("shipemotes lo",
                        player.createCommandSourceStack())).join().getList().stream()
                        .anyMatch(suggestion -> suggestion.getText().equals("love")),
                        "Tab must offer emote names");
                helper.succeed();
            } catch (Exception failure) {
                helper.assertTrue(false, "Entity emotion verification failed: " + failure);
            } finally {
                ServerDataManager.removeShipData(893_311);
            }
        }, new Vec3(2, 3, 2), new Vec3(5, 3, 2), new Vec3(2, 3, 6));
    }

    private static void assertEntityPacket(GameTestHelper helper, Entity sender, int emotion, float heightScale)
            throws Exception {
        Method factory = ShipCmdEmotes.class.getDeclaredMethod("entityEmotionPacket", Entity.class, int.class);
        factory.setAccessible(true);
        S2CSpawnParticlePacket packet = (S2CSpawnParticlePacket) factory.invoke(null, sender, emotion);
        byte[] payload = packet.getPayload();
        int height = ((payload[0] & 255) << 8) | (payload[1] & 255);
        helper.assertTrue(packet.route() == ParticlePacketRoute.EMOTION && packet.getType() == 36
                && packet.getEntityId() == sender.getId() && payload.length == 4
                && height == (int) (sender.getBbHeight() * heightScale * 100)
                && payload[2] == 1 && payload[3] == emotion, "entity packet must follow sender with original height");
    }

    private static CommandDispatcher<CommandSourceStack> dispatcher() {
        CommandDispatcher<CommandSourceStack> dispatcher = new CommandDispatcher<>();
        ShipCmdEmotes.register(dispatcher);
        return dispatcher;
    }

    private static S2CSpawnParticlePacket packet(CommandSourceStack source, int emotion) throws Exception {
        Method factory = ShipCmdEmotes.class.getDeclaredMethod(
                "nonEntityEmotionPacket", CommandSourceStack.class, int.class);
        factory.setAccessible(true);
        return (S2CSpawnParticlePacket) factory.invoke(null, source, emotion);
    }

    private static void assertPacket(GameTestHelper helper, S2CSpawnParticlePacket packet,
                                     Vec3 position, int entityType, int emotion) {
        helper.assertTrue(packet.getType() == 36 && packet.getEntityId() == 0,
                "non-entity emotion must use existing type 36 without a host");
        helper.assertTrue(packet.route() == ParticlePacketRoute.POSITION && packet.getPayload().length == 48,
                "non-entity emotion must use the six-double position payload");
        ByteBuffer payload = ByteBuffer.wrap(packet.getPayload());
        helper.assertTrue(payload.getDouble() == position.x && payload.getDouble() == position.y
                        && payload.getDouble() == position.z,
                "emotion payload must preserve execution position");
        helper.assertTrue(payload.getDouble() == 0.5D && payload.getDouble() == entityType
                        && payload.getDouble() == emotion && !payload.hasRemaining(),
                "emotion payload must contain height, source type and requested emotion");
    }
}
