package com.aknoia.crazypiece.command.sub;

import java.util.Collection;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.faction.FactionLoyalty;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod loyalty add|set <amount> [targets]}: edits the players' CrazyPiece loyalty
 * (from {@link PlayerStats#MIN_LOYALTY} to {@link PlayerStats#MAX_LOYALTY}). Replaces MMNM's
 * {@code /loyalty}, whose changes are cancelled. No betrayal and no faction check: the value is
 * set as given.
 */
public class LoyaltyCommand {
    private static final double MAX_STEP = PlayerStats.MAX_LOYALTY - PlayerStats.MIN_LOYALTY;

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("loyalty")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.literal("add")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(-MAX_STEP, MAX_STEP))
                                .executes(ctx -> addLoyalty(ctx, CommandUtils.selfList(ctx), DoubleArgumentType.getDouble(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> addLoyalty(ctx, EntityArgument.getPlayers(ctx, "targets"), DoubleArgumentType.getDouble(ctx, "amount")))
                                )
                        )
                )
                .then(Commands.literal("set")
                        .then(Commands.argument("amount", DoubleArgumentType.doubleArg(PlayerStats.MIN_LOYALTY, PlayerStats.MAX_LOYALTY))
                                .executes(ctx -> setLoyalty(ctx, CommandUtils.selfList(ctx), DoubleArgumentType.getDouble(ctx, "amount")))
                                .then(Commands.argument("targets", EntityArgument.players())
                                        .executes(ctx -> setLoyalty(ctx, EntityArgument.getPlayers(ctx, "targets"), DoubleArgumentType.getDouble(ctx, "amount")))
                                )
                        )
                );
    }

    private static int addLoyalty(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, double amount) {
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.setLoyalty(stats.getLoyalty() + amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.loyalty.added",
                        CommandUtils.styled(FactionLoyalty.format(amount), ChatFormatting.GREEN),
                        p.getScoreboardName(),
                        CommandUtils.styled(FactionLoyalty.format(stats.getLoyalty()), ChatFormatting.GREEN)));
    }

    private static int setLoyalty(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets, double amount) {
        return CommandUtils.updateStats(ctx, targets,
                (p, stats) -> stats.setLoyalty(amount),
                (p, stats) -> CommandUtils.prefixed("command.crazypiece.loyalty.set",
                        p.getScoreboardName(),
                        CommandUtils.styled(FactionLoyalty.format(stats.getLoyalty()), ChatFormatting.GREEN)));
    }
}
