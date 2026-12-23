package crazypiece.level;

import crazypiece.combat.Hits;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.function.IntFunction;

/** Collega livello e statistiche al gioco: ingresso, rinascita, danno dei frutti e comandi di prova. */
public final class Levels {
    private Levels() {}

    public static void register(IEventBus modBus, IEventBus gameBus, ModContainer mod) {
        LevelConfig.register(modBus, mod);
        Stat.register(modBus);
        Kills.register(modBus);
        Experience.load();
        StatPoints.load();
        Reserve.load();
        gameBus.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) Stat.apply(player);
        });
        // Dopo NeoForge, che in questo stesso evento copia i dati salvati sul nuovo corpo.
        gameBus.addListener(EventPriority.LOW, (PlayerEvent.Clone event) -> {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;
            Stat.apply(player);
            player.setHealth(event.isWasDeath() ? player.getMaxHealth() : event.getOriginal().getHealth());
        });
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (event.getSource().is(Hits.DEVIL_FRUIT) && event.getSource().getEntity() instanceof LivingEntity caster
                    && caster.getAttributes().hasAttribute(Stat.Custom.FRUIT_POWER)) {
                event.setAmount(event.getAmount() * (float) caster.getAttributeValue(Stat.Custom.FRUIT_POWER));
            }
        });
    }

    /** Quanti XP vale quel mob, intero. */
    public static double worth(Mob mob) {
        return Kills.worth(mob);
    }

    /** {@code livello [giocatore [numero]]}: senza numero legge, con il numero imposta. */
    public static LiteralArgumentBuilder<CommandSourceStack> levelCommand() {
        return command("livello", 1, Experience::atLevel);
    }

    /** {@code xp [giocatore [totale]]}: senza totale legge, con il totale imposta. */
    public static LiteralArgumentBuilder<CommandSourceStack> xpCommand() {
        return command("xp", 0, Experience::new);
    }

    /** {@code azzera_tp [giocatore]}: restituisce tutti i TP spesi. */
    public static LiteralArgumentBuilder<CommandSourceStack> resetCommand() {
        return Commands.literal("azzera_tp")
                .executes(context -> reset(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("giocatore", EntityArgument.player())
                        .executes(context -> reset(context, EntityArgument.getPlayer(context, "giocatore"))));
    }

    private static int reset(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        StatPoints.reset(player);
        return show(context, player);
    }

    private static LiteralArgumentBuilder<CommandSourceStack> command(String name, int min, IntFunction<Experience> wanted) {
        return Commands.literal(name)
                .executes(context -> show(context, context.getSource().getPlayerOrException()))
                .then(Commands.argument("giocatore", EntityArgument.player())
                        .executes(context -> show(context, EntityArgument.getPlayer(context, "giocatore")))
                        .then(Commands.argument("numero", IntegerArgumentType.integer(min)).executes(context -> {
                            ServerPlayer player = EntityArgument.getPlayer(context, "giocatore");
                            int number = IntegerArgumentType.getInteger(context, "numero");
                            Experience.set(player, wanted.apply(name.equals("livello") ? Math.min(number, LevelConfig.maxLevel()) : number));
                            return show(context, player);
                        })));
    }

    private static int show(CommandContext<CommandSourceStack> context, ServerPlayer player) {
        var experience = Experience.of(player);
        context.getSource().sendSuccess(() -> Component.translatable("message.crazypiece.level",
                player.getDisplayName(), experience.level(), experience.gained(), experience.needed(), experience.total(),
                StatPoints.free(player)), false);
        return experience.level();
    }
}
