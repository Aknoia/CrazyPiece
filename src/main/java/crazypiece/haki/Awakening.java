package crazypiece.haki;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import crazypiece.CrazyPiece;
import crazypiece.level.Experience;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.function.Consumer;

/** Ci si risveglia vincendo uno scontro difficile, un tipo alla volta. Nessun oggetto lo fa. */
final class Awakening {
    /** I nemici che valgono una grande impresa, l'unica che risveglia il Re: {@code tags/entity_type/great_feat.json}. */
    private static final TagKey<EntityType<?>> GREAT_FEAT =
            TagKey.create(Registries.ENTITY_TYPE, CrazyPiece.id("great_feat"));
    /** Vincere con questa parte della vita, o meno, vuol dire aver rischiato. */
    private static final float NARROW_WIN = 0.35f;

    private Awakening() {}

    static void afterFight(LivingDeathEvent event) {
        LivingEntity loser = event.getEntity();
        if (!(loser instanceof Enemy || loser instanceof Player)
                || !(loser.getKillCredit() instanceof ServerPlayer winner) || winner == loser || !winner.isAlive()) return;
        boolean great = loser.getType().is(GREAT_FEAT);
        if (!great && winner.getHealth() > winner.getMaxHealth() * NARROW_WIN) return;
        for (HakiType type : HakiType.values()) {
            if (Haki.knows(winner, type)) continue;
            if (Experience.of(winner).level() >= type.minLevel() && (great || type != HakiType.CONQUEROR)) awaken(winner, type);
            return;
        }
    }

    private static void awaken(LivingEntity who, HakiType type) {
        Haki.awaken(who, type);
        Haki.burst(who, HakiFx.AWAKEN);
    }

    /**
     * Comandi di prova: {@code haki risveglia <tipo> [chi]}, {@code haki recupera [chi]} toglie esaurimento e agitazione,
     * {@code haki dimentica [chi]} riporta a chi non si è mai risvegliato. Valgono anche per un mob.
     */
    static LiteralArgumentBuilder<CommandSourceStack> command() {
        var awaken = Commands.literal("risveglia");
        for (HakiType type : HakiType.values()) {
            awaken.then(on(type.getSerializedName(), who -> awaken(who, type)));
        }
        return Commands.literal("haki").then(awaken)
                .then(on("recupera", Haki::recover))
                .then(on("dimentica", Haki::forget));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> on(String name, Consumer<LivingEntity> action) {
        return Commands.literal(name)
                .executes(context -> run(context, context.getSource().getPlayerOrException(), action))
                .then(Commands.argument("chi", EntityArgument.entity())
                        .executes(context -> run(context, EntityArgument.getEntity(context, "chi"), action)));
    }

    private static int run(CommandContext<CommandSourceStack> context, Entity who, Consumer<LivingEntity> action) {
        if (!(who instanceof LivingEntity living)) {
            context.getSource().sendFailure(Component.translatable("message.crazypiece.haki.not_living"));
            return 0;
        }
        action.accept(living);
        context.getSource().sendSuccess(() -> Component.translatable("message.crazypiece.haki.done", who.getDisplayName()), false);
        return 1;
    }
}
