package com.aknoia.crazypiece.command.sub;

import java.text.NumberFormat;
import java.util.Arrays;
import java.util.Collection;
import java.util.Locale;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.PlayerStats.Stat;
import com.aknoia.crazypiece.stats.PlayerStatsConfigs;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod stats set|add|reset|get}: edits or shows the players' stat points.
 */
public class StatsCommand {
    private static final String SEPARATOR = " §7------------------------------------";
    private static final String FOOTER = "§6§l======================================";

    private static RequiredArgumentBuilder<CommandSourceStack, String> statNameArg() {
        return Commands.argument("stat", StringArgumentType.word())
                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(
                        Arrays.stream(Stat.values()).map(st -> st.name().toLowerCase(Locale.ROOT)), b));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("stats")
                // set <stat> <amount> [targets]
                .then(Commands.literal("set")
                        .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .then(statNameArg()
                                .then(Commands.argument("amount", IntegerArgumentType.integer(0))
                                        .executes(ctx -> setStat(ctx, CommandUtils.selfList(ctx)))
                                        .then(Commands.argument("targets", EntityArgument.players())
                                                .executes(ctx -> setStat(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                        )
                                )
                        )
                )
                // add <stat> <amount> [targets]
                .then(Commands.literal("add")
                        .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .then(statNameArg()
                                .then(Commands.argument("amount", IntegerArgumentType.integer(1))
                                        .executes(ctx -> addStat(ctx, CommandUtils.selfList(ctx)))
                                        .then(Commands.argument("targets", EntityArgument.players())
                                                .executes(ctx -> addStat(ctx, EntityArgument.getPlayers(ctx, "targets")))
                                        )
                                )
                        )
                )
                // reset [targets] [refund:true]
                .then(Commands.literal("reset")
                        .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .executes(ctx -> resetStats(ctx, CommandUtils.selfList(ctx), true))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> resetStats(ctx, EntityArgument.getPlayers(ctx, "targets"), true))
                                .then(Commands.argument("refund", BoolArgumentType.bool())
                                        .executes(ctx -> resetStats(ctx, EntityArgument.getPlayers(ctx, "targets"), BoolArgumentType.getBool(ctx, "refund")))
                                )
                        )
                )
                // get [target]
                .then(Commands.literal("get")
                        .executes(ctx -> getStatsSheet(ctx, CommandUtils.self(ctx)))
                        // Another player's sheet only for admins
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                                .executes(ctx -> getStatsSheet(ctx, EntityArgument.getPlayer(ctx, "target")))
                        )
                );
    }

    private static int setStat(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        Stat st = CommandUtils.parseStat(ctx);
        if (st == null) return CommandUtils.error(ctx, "command.crazypiece.stats.invalid_stat");
        // Never above the cap the panel respects
        int amount = Math.min(IntegerArgumentType.getInteger(ctx, "amount"), PlayerStatsConfigs.MAX_PER_STAT);
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.set(st, amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.stats.set",
                        statName(st),
                        p.getScoreboardName(),
                        CommandUtils.styled(amount, ChatFormatting.YELLOW)));
    }

    private static int addStat(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets) {
        Stat st = CommandUtils.parseStat(ctx);
        if (st == null) return CommandUtils.error(ctx, "command.crazypiece.stats.invalid_stat");
        int amount = IntegerArgumentType.getInteger(ctx, "amount");
        // updateStats runs update and feedback one player at a time, so a single holder is enough
        int[] added = new int[1];
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> {
                    int before = stats.get(st);
                    int after = (int) Math.min((long) before + amount, Math.max(before, PlayerStatsConfigs.MAX_PER_STAT));
                    added[0] = after - before;
                    stats.set(st, after);
                },
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.stats.added",
                        CommandUtils.styled(added[0], ChatFormatting.YELLOW),
                        statName(st),
                        p.getScoreboardName(),
                        CommandUtils.styled(stats.get(st), ChatFormatting.YELLOW)));
    }

    /** Translated, colored stat name for feedback messages. */
    private static MutableComponent statName(Stat st) {
        return Component.translatable(st.translationKey()).withStyle(ChatFormatting.AQUA);
    }

    /**
     * Resets the invested stat points. With {@code refund} the training points they cost today
     * ({@link com.aknoia.crazypiece.stats.PlayerStats#investedCost}: 1 per point) are given back.
     */
    private static int resetStats(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, boolean refund) {
        // updateStats runs update and feedback one player at a time, so a single holder is enough
        int[] refunded = new int[1];
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> {
                    refunded[0] = refund ? (int) Math.min(stats.investedCost(), Integer.MAX_VALUE) : 0;
                    long points = (long) stats.getInfo(Info.POINTS) + refunded[0];
                    stats.setInfo(Info.POINTS, (int) Math.min(points, Integer.MAX_VALUE));
                    stats.reset();
                },
                (p, stats) -> refund
                        ? CommandUtils.prefixed("command.crazypiece.stats.reset_refund",
                                p.getScoreboardName(),
                                CommandUtils.styled(refunded[0], ChatFormatting.YELLOW))
                        : CommandUtils.prefixed("command.crazypiece.stats.reset_no_refund",
                                p.getScoreboardName()));
    }

    private static String oneDecimal(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    private static int getStatsSheet(CommandContext<CommandSourceStack> ctx, ServerPlayer t) {
        PlayerStatsProvider.get(t).ifPresent(stats -> {
            NumberFormat nf = NumberFormat.getInstance(Locale.ITALY);
            MutableComponent msg = Component.translatable("command.crazypiece.stats.sheet.header",
                            CommandUtils.styled(t.getScoreboardName().toUpperCase(Locale.ROOT), ChatFormatting.GOLD, ChatFormatting.BOLD))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.level",
                            stats.getInfo(Info.LEVEL), (int) stats.getInfo(Info.EXP), (int) stats.getExpNeeded()))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.bounty",
                            CommandUtils.styled(nf.format(stats.getBounty()), ChatFormatting.GOLD)))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.points",
                            CommandUtils.styled(stats.getInfo(Info.POINTS), ChatFormatting.GREEN)))
                    .append("\n").append(SEPARATOR)
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.vitality",
                            stats.get(Stat.VIT),
                            CommandUtils.styled(oneDecimal(stats.getHealthBonus()), ChatFormatting.GRAY)))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.strength",
                            stats.get(Stat.STR),
                            CommandUtils.styled(oneDecimal(stats.getDamageBonus()), ChatFormatting.GRAY)))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.defense",
                            stats.get(Stat.DEF),
                            CommandUtils.styled(oneDecimal(PlayerStats.damageReduction(stats.getDefense()) * 100), ChatFormatting.GRAY)))
                    .append("\n").append(Component.translatable("command.crazypiece.stats.sheet.agility",
                            stats.get(Stat.AGI),
                            CommandUtils.styled(oneDecimal(stats.getDodgeChance() * 100), ChatFormatting.GRAY)))
                    .append("\n").append(FOOTER);
            ctx.getSource().sendSuccess(() -> msg, false);
        });
        return 1;
    }
}
