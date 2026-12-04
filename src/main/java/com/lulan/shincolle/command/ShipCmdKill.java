package com.lulan.shincolle.command;

import com.lulan.shincolle.entity.BasicEntityShip;
import com.lulan.shincolle.entity.BasicEntityShipHostile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Command: /shipkill <classId> [range] [friendly|hostile]
 * <p>
 * Removes ships of the selected faction and class within horizontal range at all heights.
 * Requires OP level 2.
 */
public class ShipCmdKill {

    private static final int DEFAULT_RANGE = 64;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("shipkill")
                .requires(s -> s.hasPermission(2))
                .then(Commands.argument("classId", IntegerArgumentType.integer(0))
                        .executes(ctx -> execute(ctx.getSource(),
                                IntegerArgumentType.getInteger(ctx, "classId"),
                                DEFAULT_RANGE, false))
                        .then(Commands.argument("range", IntegerArgumentType.integer(1))
                                .executes(ctx -> execute(ctx.getSource(),
                                        IntegerArgumentType.getInteger(ctx,
                                                "classId"),
                                        IntegerArgumentType.getInteger(ctx,
                                                "range"), false))
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                                List.of("friendly", "hostile"), builder))
                                        .executes(ctx -> {
                                            String faction = StringArgumentType.getString(ctx, "faction");
                                            if (!faction.equals("friendly") && !faction.equals("hostile")) {
                                                ctx.getSource().sendFailure(Component.literal(
                                                        "[ShinColle] Faction must be friendly or hostile."));
                                                return 0;
                                            }
                                            return execute(ctx.getSource(), IntegerArgumentType.getInteger(ctx, "classId"),
                                                    IntegerArgumentType.getInteger(ctx, "range"),
                                                    faction.equals("hostile"));
                                        })))));
    }

    private static int execute(CommandSourceStack source, int classId, int range, boolean hostile) {
        ServerLevel level = source.getLevel();
        Vec3 pos = source.getPosition();

        AABB searchArea = new AABB(
                pos.x - range, level.getMinBuildHeight(), pos.z - range,
                pos.x + range, level.getMaxBuildHeight(), pos.z + range);

        int killCount = 0;

        if (hostile) {
            List<BasicEntityShipHostile> ships = level.getEntitiesOfClass(
                    BasicEntityShipHostile.class, searchArea, entity -> entity.getShipClass() == classId);
            for (BasicEntityShipHostile ship : ships) {
                ship.discard();
                killCount++;
            }
        } else {
            List<BasicEntityShip> ships = level.getEntitiesOfClass(
                    BasicEntityShip.class, searchArea, entity -> entity.getShipClass() == classId);
            for (BasicEntityShip ship : ships) {
                ship.discard();
                killCount++;
            }
        }

        final int finalCount = killCount;
        source.sendSuccess(() -> Component.literal(
                        "[ShinColle] Killed " + finalCount + " ship(s) of class " + classId
                                + " within range " + range + "."),
                true);

        return killCount;
    }
}
