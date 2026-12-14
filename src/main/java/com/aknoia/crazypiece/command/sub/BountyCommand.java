package com.aknoia.crazypiece.command.sub;

import java.text.NumberFormat;
import java.util.Collection;
import java.util.Locale;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.stats.BountyCaps;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod bounty add|set <amount> [targets]}: edits the players' bounty (Berries).
 */
public class BountyCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("bounty")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.literal("add")
                        .then(Commands.argument("amount", LongArgumentType.longArg(1))
                                .executes(ctx -> addBounty(ctx, CommandUtils.selfList(ctx), LongArgumentType.getLong(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> addBounty(ctx, EntityArgument.getPlayers(ctx, "targets"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", LongArgumentType.longArg(0))
                                .executes(ctx -> setBounty(ctx, CommandUtils.selfList(ctx), LongArgumentType.getLong(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setBounty(ctx, EntityArgument.getPlayers(ctx, "targets"), LongArgumentType.getLong(ctx, "amount")))
                                )
                        )
                )
                // Quest chapter reached: "reach" never lowers it (FTB Quests rewards), "set" is for admins
                .then(Commands.literal("chapter")
                        .then(chapterBranch("reach", false))
                        .then(chapterBranch("set", true))
                );
    }

    private static LiteralArgumentBuilder<CommandSourceStack> chapterBranch(String name, boolean exact) {
        return Commands.literal(name)
                .then(Commands.argument("chapter", IntegerArgumentType.integer(BountyCaps.FIRST_CHAPTER, BountyCaps.LAST_CHAPTER))
                        .executes(ctx -> setChapter(ctx, CommandUtils.selfList(ctx), IntegerArgumentType.getInteger(ctx, "chapter"), exact))
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> setChapter(ctx, EntityArgument.getPlayers(ctx, "targets"),
                                        IntegerArgumentType.getInteger(ctx, "chapter"), exact))
                        )
                );
    }

    private static int setChapter(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, int chapter, boolean exact) {
        NumberFormat nf = NumberFormat.getInstance(Locale.ITALY);
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> {
                    if (exact) stats.setBountyChapter(chapter);
                    else stats.reachBountyChapter(chapter);
                },
                (p, stats) -> {
                    long cap = BountyCaps.capFor(stats.getBountyChapter());
                    return CommandUtils.prefixed("command.crazypiece.bounty.chapter",
                            p.getScoreboardName(),
                            CommandUtils.styled(String.valueOf(stats.getBountyChapter()), ChatFormatting.GOLD),
                            CommandUtils.styled(cap == Long.MAX_VALUE ? "-" : nf.format(cap), ChatFormatting.GOLD),
                            CommandUtils.styled(nf.format(stats.getPendingBounty()), ChatFormatting.GOLD));
                });
    }

    private static int addBounty(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, long amount) {
        NumberFormat nf = NumberFormat.getInstance(Locale.ITALY);
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.addBounty(amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.bounty.added",
                        CommandUtils.styled(nf.format(amount), ChatFormatting.GOLD),
                        p.getScoreboardName(),
                        CommandUtils.styled(nf.format(stats.getBounty()), ChatFormatting.GOLD)));
    }

    private static int setBounty(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, long amount) {
        NumberFormat nf = NumberFormat.getInstance(Locale.ITALY);
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.setBounty(amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.bounty.set",
                        p.getScoreboardName(),
                        CommandUtils.styled(nf.format(amount), ChatFormatting.GOLD)));
    }
}
