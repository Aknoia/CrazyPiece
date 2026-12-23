package crazypiece.money;

import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;

/** Collega i Belly al gioco. */
public final class Money {
    private Money() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        Wallet.load();
        FruitOfTheDay.register();
        Shop.register(gameBus);
        Earnings.register();
        Exchange.register(gameBus);
        TreasureModifier.register(modBus);
    }

    /** {@code soldi [chi [cifra]]}: senza cifra legge, con la cifra imposta. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("soldi")
                .executes(context -> show(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("chi", EntityArgument.player())
                        .executes(context -> show(context, EntityArgument.getPlayer(context, "chi")))
                        .then(Commands.argument("cifra", LongArgumentType.longArg(0)).executes(context -> {
                            ServerPlayer player = EntityArgument.getPlayer(context, "chi");
                            Wallet.set(player, LongArgumentType.getLong(context, "cifra"));
                            return show(context, player);
                        })));
    }

    private static int show(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        context.getSource().sendSuccess(() -> Component.translatable("message.crazypiece.money", player.getDisplayName(),
                Belly.text(Wallet.of(player))), false);
        return 1;
    }
}
