package com.aknoia.crazypiece.command.sub;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * {@code /onepiecemod help}: lists the sub-commands. Keep the lines in step with
 * {@link com.aknoia.crazypiece.command.ModCommands}.
 */
public class HelpCommand {
    private static final String KEY_PREFIX = "command.crazypiece.help.";
    private static final String[] LINES = {
            "title",
            "stats_get", "stats_set", "stats_add", "stats_reset",
            "points_add", "points_set", "points_get",
            "level_add", "level_set",
            "bounty_add", "bounty_set",
            "loyalty_add", "loyalty_set",
            "multiplier_get", "multiplier_set", "multiplier_reset",
            "selection_reset",
            "dump_haki", "dump_nbt",
            "valid_stats", "stats_key"
    };
    private static final String FOOTER = "§6§l============================================";

    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("help")
                .executes(ctx -> {
                    MutableComponent msg = Component.empty();
                    for (String line : LINES) {
                        msg.append(Component.translatable(KEY_PREFIX + line)).append("\n");
                    }
                    msg.append(FOOTER);
                    ctx.getSource().sendSuccess(() -> msg, false);
                    return 1;
                });
    }
}
