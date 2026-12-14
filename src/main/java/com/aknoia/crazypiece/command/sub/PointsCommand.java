package com.aknoia.crazypiece.command.sub;

import java.util.Collection;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod points add|set <amount> [targets]} and {@code points get [target]}:
 * edits or shows the players' spendable skill points.
 */
public class PointsCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("points")
                // add <amount> [targets]
                .then(Commands.literal("add")
                        .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> addPoints(ctx, CommandUtils.selfList(ctx), IntegerArgumentType.getInteger(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> addPoints(ctx, EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "amount")))
                                )
                        )
                )
                // set <amount> [targets]
                .then(Commands.literal("set")
                        .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                .executes(ctx -> setPoints(ctx, CommandUtils.selfList(ctx), IntegerArgumentType.getInteger(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setPoints(ctx, EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "amount")))
                                )
                        )
                )
                // get [target]
                .then(Commands.literal("get")
                        .executes(ctx -> getPoints(ctx, CommandUtils.self(ctx)))
                        // Another player's points only for admins
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                                .executes(ctx -> getPoints(ctx, EntityArgument.getPlayer(ctx, "target")))
                        )
                );
    }

    private static int addPoints(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int amount) {
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.addInfo(Info.POINTS, amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.points.added",
                        CommandUtils.styled(amount, ChatFormatting.YELLOW),
                        p.getScoreboardName(),
                        CommandUtils.styled(stats.getInfo(Info.POINTS), ChatFormatting.YELLOW)));
    }

    private static int setPoints(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int amount) {
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.setInfo(Info.POINTS, amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.points.set",
                        p.getScoreboardName(),
                        CommandUtils.styled(amount, ChatFormatting.YELLOW)));
    }

    private static int getPoints(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        PlayerStatsProvider.get(target).ifPresent(stats ->
                ctx.getSource().sendSuccess(() -> CommandUtils.prefixed("command.crazypiece.points.get",
                        target.getScoreboardName(),
                        CommandUtils.styled(stats.getInfo(Info.POINTS), ChatFormatting.GREEN)), false)
        );
        return 1;
    }
}
