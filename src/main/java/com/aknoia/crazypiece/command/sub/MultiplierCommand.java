package com.aknoia.crazypiece.command.sub;

import java.math.BigDecimal;

import com.aknoia.crazypiece.command.CommandUtils;
import com.aknoia.crazypiece.stats.ProgressionMultipliers;
import com.aknoia.crazypiece.stats.ProgressionMultipliers.Type;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * {@code /onepiecemod multiplier get|set <haki|bounty|xp|tp> <value>|reset}: the world's
 * {@link ProgressionMultipliers}. They apply to later gains only.
 */
public class MultiplierCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> build() {
        LiteralArgumentBuilder<CommandSourceStack> set = Commands.literal("set");
        for (Type type : Type.values()) {
            set.then(Commands.literal(type.id())
                    .then(Commands.argument("value", DoubleArgumentType.doubleArg(0.0d, ProgressionMultipliers.MAX))
                            .executes(ctx -> setValue(ctx, type, DoubleArgumentType.getDouble(ctx, "value")))));
        }
        return Commands.literal("multiplier")
                .requires(s -> s.hasPermission(CommandUtils.ADMIN_PERMISSION))
                .then(Commands.literal("get").executes(MultiplierCommand::list))
                .then(set)
                .then(Commands.literal("reset").executes(MultiplierCommand::reset));
    }

    private static int list(CommandContext<CommandSourceStack> ctx) {
        ProgressionMultipliers data = ProgressionMultipliers.of(ctx.getSource().getServer());
        MutableComponent message = CommandUtils.prefixed("command.crazypiece.multiplier.title");
        for (Type type : Type.values()) {
            message.append("\n").append(Component.translatable("command.crazypiece.multiplier.line",
                    Component.translatable(type.translationKey()), format(data.get(type))));
        }
        ctx.getSource().sendSuccess(() -> message, false);
        return 1;
    }

    private static int setValue(CommandContext<CommandSourceStack> ctx, Type type, double value) {
        ProgressionMultipliers data = ProgressionMultipliers.of(ctx.getSource().getServer());
        data.set(type, value);
        ctx.getSource().sendSuccess(() -> CommandUtils.prefixed("command.crazypiece.multiplier.set",
                Component.translatable(type.translationKey()), format(data.get(type))), true);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx) {
        ProgressionMultipliers.of(ctx.getSource().getServer()).reset();
        ctx.getSource().sendSuccess(() -> CommandUtils.prefixed("command.crazypiece.multiplier.reset"), true);
        return 1;
    }

    /** The value without useless zeros: x1, x1.5, x0.25. */
    private static Component format(double value) {
        String text = BigDecimal.valueOf(value).stripTrailingZeros().toPlainString();
        return CommandUtils.styled("x" + text, ChatFormatting.YELLOW);
    }
}
