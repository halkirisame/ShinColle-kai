package com.lulan.shincolle.command;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.lulan.shincolle.network.ModNetworking;
import com.lulan.shincolle.network.S2CSpawnParticlePacket;
import com.lulan.shincolle.reference.ID;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.BaseCommandBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;

/**
 * Command: /shipemotes [emote]
 * Aliases: /em, /emo, /emote, /emotes
 * <p>
 * Plays an emote on the ship the player is looking at, or on the sender.
 * Non-entity sources display the emote at their execution position.
 * Available to all players (permission level 0).
 */
public class ShipCmdEmotes {

    /**
     * Emote name to emote ID mapping (35 emotes, IDs 0-34)
     */
    private static final Map<String, Integer> EMOTE_MAP = new HashMap<>();

    static {
        // 0: swt, drop
        EMOTE_MAP.put("swt", 0);
        EMOTE_MAP.put("drop", 0);
        // 1: lv, love, heart
        EMOTE_MAP.put("lv", 1);
        EMOTE_MAP.put("love", 1);
        EMOTE_MAP.put("heart", 1);
        // 2: swt2, wah, panic
        EMOTE_MAP.put("swt2", 2);
        EMOTE_MAP.put("wah", 2);
        EMOTE_MAP.put("panic", 2);
        // 3: ?
        EMOTE_MAP.put("?", 3);
        // 4: !
        EMOTE_MAP.put("!", 4);
        // 5: ...
        EMOTE_MAP.put("...", 5);
        // 6: an, anger, angry
        EMOTE_MAP.put("an", 6);
        EMOTE_MAP.put("anger", 6);
        EMOTE_MAP.put("angry", 6);
        // 7: note, ho
        EMOTE_MAP.put("note", 7);
        EMOTE_MAP.put("ho", 7);
        // 8: sob, cry, sad
        EMOTE_MAP.put("sob", 8);
        EMOTE_MAP.put("cry", 8);
        EMOTE_MAP.put("sad", 8);
        // 9: spit, rice, hungry
        EMOTE_MAP.put("spit", 9);
        EMOTE_MAP.put("rice", 9);
        EMOTE_MAP.put("hungry", 9);
        // 10: spin, dizzy
        EMOTE_MAP.put("spin", 10);
        EMOTE_MAP.put("dizzy", 10);
        // 11: find, ??
        EMOTE_MAP.put("find", 11);
        EMOTE_MAP.put("??", 11);
        // 12: omg, shock
        EMOTE_MAP.put("omg", 12);
        EMOTE_MAP.put("shock", 12);
        // 13: ok, nod
        EMOTE_MAP.put("ok", 13);
        EMOTE_MAP.put("nod", 13);
        // 14: fsh, flash
        EMOTE_MAP.put("fsh", 14);
        EMOTE_MAP.put("flash", 14);
        // 15: kiss
        EMOTE_MAP.put("kiss", 15);
        // 16: lol, ha, heh
        EMOTE_MAP.put("lol", 16);
        EMOTE_MAP.put("ha", 16);
        EMOTE_MAP.put("heh", 16);
        // 17: gg, giggle
        EMOTE_MAP.put("gg", 17);
        EMOTE_MAP.put("giggle", 17);
        // 18: sigh
        EMOTE_MAP.put("sigh", 18);
        // 19: meh, lick
        EMOTE_MAP.put("meh", 19);
        EMOTE_MAP.put("lick", 19);
        // 20: orz, otl
        EMOTE_MAP.put("orz", 20);
        EMOTE_MAP.put("otl", 20);
        // 21: o, oh, yes
        EMOTE_MAP.put("o", 21);
        EMOTE_MAP.put("oh", 21);
        EMOTE_MAP.put("yes", 21);
        // 22: x, no
        EMOTE_MAP.put("x", 22);
        EMOTE_MAP.put("no", 22);
        // 23: surprised
        EMOTE_MAP.put("surprised", 23);
        // 24: rock, bawi
        EMOTE_MAP.put("rock", 24);
        EMOTE_MAP.put("bawi", 24);
        // 25: paper, bo
        EMOTE_MAP.put("paper", 25);
        EMOTE_MAP.put("bo", 25);
        // 26: scissors, gawi, ya, yeah
        EMOTE_MAP.put("scissors", 26);
        EMOTE_MAP.put("gawi", 26);
        EMOTE_MAP.put("ya", 26);
        EMOTE_MAP.put("yeah", 26);
        // 27: -w-
        EMOTE_MAP.put("-w-", 27);
        // 28: -o-
        EMOTE_MAP.put("-o-", 28);
        // 29: blink, wink
        EMOTE_MAP.put("blink", 29);
        EMOTE_MAP.put("wink", 29);
        // 30: pif
        EMOTE_MAP.put("pif", 30);
        // 31: shy, shine
        EMOTE_MAP.put("shy", 31);
        EMOTE_MAP.put("shine", 31);
        // 32: hmm
        EMOTE_MAP.put("hmm", 32);
        // 33: :p
        EMOTE_MAP.put(":p", 33);
        // 34: lll
        EMOTE_MAP.put("lll", 34);
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // Main command with optional emote argument
        dispatcher.register(Commands.literal("shipemotes")
                .executes(ctx -> executeEmote(ctx.getSource(), null))
                .then(Commands.argument("emote", StringArgumentType.string())
                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(EMOTE_MAP.keySet(), builder))
                        .executes(ctx -> executeEmote(ctx.getSource(), StringArgumentType.getString(ctx, "emote")))));

        // Aliases
        for (String alias : new String[]{"em", "emo", "emote", "emotes"}) {
            dispatcher.register(Commands.literal(alias)
                    .executes(ctx -> executeEmote(ctx.getSource(), null))
                    .then(Commands.argument("emote", StringArgumentType.string())
                            .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(EMOTE_MAP.keySet(), builder))
                            .executes(
                                    ctx -> executeEmote(ctx.getSource(), StringArgumentType.getString(ctx, "emote")))));
        }
    }

    private static int executeEmote(CommandSourceStack source, String emoteName) {
        if (emoteName == null) {
            return showEmote(source, source.getLevel().random.nextInt(30));
        }
        // Try to parse as integer ID first
        Integer emoteId = null;
        try {
            int id = Integer.parseInt(emoteName);
            if (id >= 0 && id <= 34) {
                emoteId = id;
            }
        } catch (NumberFormatException ignored) {
            // Not an integer, try name lookup
        }

        // Try name lookup
        if (emoteId == null) {
            emoteId = EMOTE_MAP.get(emoteName.toLowerCase());
        }

        if (emoteId == null) {
            source.sendFailure(Component.literal("[ShinColle] Unknown emote: " + emoteName
                    + ". Press Tab to see available emotes."));
            return 0;
        }

        return showEmote(source, emoteId);
    }

    private static int showEmote(CommandSourceStack source, int emoteId) {
        Entity sender = source.getEntity();
        if (sender == null) {
            S2CSpawnParticlePacket packet = nonEntityEmotionPacket(source, emoteId);
            Vec3 position = nonEntityEmotionPosition(source);
            ModNetworking.sendToNear(packet, new PacketDistributor.TargetPoint(
                    position.x, position.y, position.z, 64D, source.getLevel().dimension()));
            source.sendSuccess(() -> Component.literal("[ShinColle] Emote (ID: " + emoteId + ") shown."), false);
            return 1;
        }

        Entity target = sender;
        if (sender instanceof ServerPlayer player) {
            Vec3 eyePos = player.getEyePosition();
            Vec3 lookVec = player.getLookAngle();
            double range = 32.0;
            Vec3 endPos = eyePos.add(lookVec.scale(range));
            AABB searchArea = player.getBoundingBox().expandTowards(lookVec.scale(range)).inflate(1.0);
            EntityHitResult result = ProjectileUtil.getEntityHitResult(player, eyePos, endPos, searchArea,
                    e -> !e.isSpectator(), range * range);
            if (result != null && (result.getEntity() instanceof BasicEntityShip
                    || result.getEntity() instanceof BasicEntityShipHostile)) {
                target = result.getEntity();
            }
        }

        boolean appliedToShip = true;
        if (target instanceof BasicEntityShip ship) {
            ship.setStateEmotion(ID.S.Emotion, emoteId, true);
            ship.applyParticleEmotion(emoteId);
        } else if (target instanceof BasicEntityShipHostile hostileShip) {
            hostileShip.setStateEmotion(ID.S.Emotion, emoteId, true);
            hostileShip.applyParticleEmotion(emoteId);
        } else {
            appliedToShip = false;
            ModNetworking.sendToNear(entityEmotionPacket(sender, emoteId), new PacketDistributor.TargetPoint(
                    sender.getX(), sender.getY(), sender.getZ(), 64D, sender.level().dimension()));
        }

        String outcome = appliedToShip ? "applied to ship." : "shown.";
        source.sendSuccess(() -> Component.literal(
                "[ShinColle] Emote (ID: " + emoteId + ") " + outcome), false);

        return 1;
    }

    private static S2CSpawnParticlePacket entityEmotionPacket(Entity sender, int emotion) {
        int height = (int) (sender.getBbHeight() * (sender instanceof Player ? 0.65F : 0.25F) * 100);
        byte[] payload = {(byte) (height >> 8), (byte) height, 1, (byte) emotion};
        return new S2CSpawnParticlePacket((byte) 36, sender.getId(), payload);
    }

    private static S2CSpawnParticlePacket nonEntityEmotionPacket(CommandSourceStack source, int emotion) {
        Vec3 position = nonEntityEmotionPosition(source);
        int entityType = source.source instanceof BaseCommandBlock ? 2 : 0;
        return S2CSpawnParticlePacket.position(36, 0, position.x, position.y, position.z,
                0.5D, entityType, emotion);
    }

    private static Vec3 nonEntityEmotionPosition(CommandSourceStack source) {
        Vec3 position = source.getPosition();
        if (source.source instanceof BaseCommandBlock) {
            BlockPos block = BlockPos.containing(position);
            return new Vec3(block.getX() + 0.5D, block.getY(), block.getZ() + 0.5D);
        }
        return position;
    }
}
