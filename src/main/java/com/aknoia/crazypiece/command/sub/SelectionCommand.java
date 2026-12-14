package com.aknoia.crazypiece.command.sub;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketResetMMNMSelection;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerPlayer;

/**
 * {@code /onepiecemod selection reset [target]}: clears the player's Mine Mine no Mi selection so
 * it can be chosen again from the Crazy Piece panel.
 */
public class SelectionCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("selection")
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(CommandUtils.ADMIN_PERMISSION))
                        .executes(ctx -> resetSelection(ctx, CommandUtils.self(ctx)))
                        .then(Commands.argument("target", EntityArgument.player())
                                .requires(source -> source.hasPermission(CommandUtils.ADMIN_PERMISSION))
                                .executes(ctx -> resetSelection(ctx, EntityArgument.getPlayer(ctx, "target")))
                        )
                );
    }

    private static int resetSelection(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        try {
            if (!MineMineNoMiBridge.resetSelection(target)) {
                return CommandUtils.error(ctx, "command.crazypiece.selection.unavailable");
            }
            ModNetwork.sendToPlayer(new PacketResetMMNMSelection(), target);
            ctx.getSource().sendSuccess(() -> CommandUtils.prefixed("command.crazypiece.selection.reset",
                    target.getScoreboardName()), true);
            return 1;
        } catch (RuntimeException ex) {
            return CommandUtils.error(ctx, "command.crazypiece.selection.reset_failed", String.valueOf(ex.getMessage()));
        }
    }
}
