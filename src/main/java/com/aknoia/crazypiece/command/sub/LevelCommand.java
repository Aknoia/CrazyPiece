package com.aknoia.crazypiece.command.sub;

import java.util.Collection;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.PlayerStatsConfigs;
import com.aknoia.crazypiece.stats.ProgressionMultipliers;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod level add|set <amount> [targets]}: edits the players' level, never above
 * {@link PlayerStatsConfigs#MAX_LEVEL}. {@code add} also grants
 * {@link ProgressionMultipliers#trainingPointsPerLevel} training points per level actually gained.
 */
public class LevelCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("level")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.literal("add")
                        .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                .executes(ctx -> addLevel(ctx, CommandUtils.selfList(ctx), IntegerArgumentType.getInteger(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> addLevel(ctx, EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "amount")))
                                )
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("level", IntegerArgumentType.integer(1, PlayerStatsConfigs.MAX_LEVEL))
                                .executes(ctx -> setLevel(ctx, CommandUtils.selfList(ctx), IntegerArgumentType.getInteger(ctx, "level")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setLevel(ctx, EntityArgument.getPlayers(ctx, "targets"), IntegerArgumentType.getInteger(ctx, "level")))
                                )
                        )
                );
    }

    private static int addLevel(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int amount) {
        // updateStats runs update and feedback one player at a time, so a single holder is enough
        int[] gained = new int[1];
        int pointsPerLevel = ProgressionMultipliers.trainingPointsPerLevel(ctx.getSource().getServer());
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> {
                    int current = stats.getInfo(Info.LEVEL);
                    int target = (int) Math.min((long) current + amount, PlayerStatsConfigs.MAX_LEVEL);
                    gained[0] = Math.max(0, target - current);
                    setClampedLevel(stats, target);
                    stats.addInfo(Info.POINTS, gained[0] * pointsPerLevel);
                },
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.level.added",
                        CommandUtils.styled(gained[0], ChatFormatting.YELLOW),
                        p.getScoreboardName(),
                        CommandUtils.styled(stats.getInfo(Info.LEVEL), ChatFormatting.YELLOW),
                        CommandUtils.styled(gained[0] * pointsPerLevel, ChatFormatting.YELLOW)));
    }

    private static int setLevel(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int level) {
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> setClampedLevel(stats, level),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.level.set",
                        p.getScoreboardName(),
                        CommandUtils.styled(stats.getInfo(Info.LEVEL), ChatFormatting.YELLOW)));
    }

    /**
     * Sets the level within 1..MAX_LEVEL. A level that changes starts with no exp (the exp of
     * the old level could be more than the new one needs); at the max level the exp is always
     * cleared, as {@link PlayerStats#addExp} does.
     */
    private static void setClampedLevel(PlayerStats stats, int level) {
        int clamped = Math.max(1, Math.min(level, PlayerStatsConfigs.MAX_LEVEL));
        if (clamped != stats.getInfo(Info.LEVEL) || clamped >= PlayerStatsConfigs.MAX_LEVEL) stats.setInfo(Info.EXP, 0);
        stats.setInfo(Info.LEVEL, clamped);
    }
}
