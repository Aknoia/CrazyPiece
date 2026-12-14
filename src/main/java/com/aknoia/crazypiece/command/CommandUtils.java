package com.aknoia.crazypiece.command;

import java.util.Collection;
import java.util.Collections;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;

import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Stat;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.aknoia.crazypiece.stats.StatsSyncHandler;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;

/**
 * Helpers shared by the {@code /onepiecemod} sub-commands: target resolution, argument parsing
 * and translated feedback messages.
 */
public class CommandUtils {
    /** Translation key of the chat prefix put in front of command feedback ("[OnePiece]"). */
    public static final String PREFIX_KEY = "command.crazypiece.prefix";

    /** Permission level required by the admin sub-commands. */
    public static final int ADMIN_PERMISSION = 2;

    public static ServerPlayer self(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return ctx.getSource().getPlayerOrException();
    }

    /**
     * The command source as a single-element list. From the console (no player) it fails with the
     * vanilla "a player is required" error, instead of doing nothing in silence.
     */
    public static Collection<ServerPlayer> selfList(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        return Collections.singletonList(ctx.getSource().getPlayerOrException());
    }

    /**
     * Parses the {@code stat} argument ({@code vit} or {@code vitality}, ...), or returns
     * {@code null} if it is not a valid {@link Stat}.
     */
    public static Stat parseStat(CommandContext<CommandSourceStack> ctx) {
        return Stat.parse(StringArgumentType.getString(ctx, "stat"));
    }

    /** Sends a translated failure message (shown in red) and returns 0. */
    public static int error(CommandContext<CommandSourceStack> ctx, String key, Object... args) {
        ctx.getSource().sendFailure(Component.translatable(key, args).withStyle(ChatFormatting.RED));
        return 0;
    }

    /** The command prefix followed by the translated message. */
    public static MutableComponent prefixed(String key, Object... args) {
        return Component.translatable(PREFIX_KEY).append(" ").append(Component.translatable(key, args));
    }

    /**
     * A styled literal, used for translation arguments: color codes in a lang value do not
     * carry over to its {@code %s} arguments, so arguments are styled explicitly.
     */
    public static MutableComponent styled(Object value, ChatFormatting... formats) {
        return Component.literal(String.valueOf(value)).withStyle(formats);
    }

    /**
     * For each target that has stats: applies {@code update}, syncs the stats to the client and
     * sends the {@code feedback} message (also broadcast to admins). Returns the number of targets.
     */
    public static int updateStats(CommandContext<CommandSourceStack> ctx, Collection<ServerPlayer> targets,
                                  BiConsumer<ServerPlayer, PlayerStats> update,
                                  BiFunction<ServerPlayer, PlayerStats, Component> feedback) {
        for (ServerPlayer p : targets) {
            PlayerStatsProvider.get(p).ifPresent(stats -> {
                update.accept(p, stats);
                StatsSyncHandler.updateAndSync(p);
                ctx.getSource().sendSuccess(() -> feedback.apply(p, stats), true);
            });
        }
        return targets.size();
    }
}
