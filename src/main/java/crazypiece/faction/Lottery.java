package crazypiece.faction;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.GameDay;
import crazypiece.data.WorldData;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * L'estrazione dei Draghi Celesti: Nobili Mondiali si nasce, qui si viene estratti. Una volta per giorno di gioco, e solo fra gli
 * iscritti presenti.
 *
 * @param drawnOn il giorno di gioco dell'ultima estrazione
 */
public record Lottery(Set<UUID> enrolled, long drawnOn) {
    private static final Codec<Lottery> CODEC = RecordCodecBuilder.create(lottery -> lottery.group(
            UUIDUtil.CODEC_SET.fieldOf("enrolled").forGetter(Lottery::enrolled),
            Codec.LONG.fieldOf("drawn_on").forGetter(Lottery::drawnOn)).apply(lottery, Lottery::new));
    private static final WorldData<Lottery> DATA = WorldData.define("dragon_lottery", () -> new Lottery(Set.of(), -1), CODEC);
    private static final int CHECK_TICKS = 100;
    private static final long TO_ANSWER = TimeUnit.MINUTES.toMillis(1);

    private record Offer(UUID who, long until) {}

    /** La domanda in attesa di risposta. Non si salva: chi esce ha rifiutato. */
    private static @Nullable Offer offer;

    static void register(IEventBus gameBus) {
        gameBus.addListener((ServerTickEvent.Post event) -> {
            MinecraftServer server = event.getServer();
            if (server.getTickCount() % CHECK_TICKS != 0) return;
            expire(server, System.currentTimeMillis());
            if (DATA.get(server).drawnOn < GameDay.of(server)) draw(server, System.currentTimeMillis());
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (offer != null && offer.who.equals(event.getEntity().getUUID())) offer = null;
        });
        gameBus.addListener((ServerStoppedEvent event) -> offer = null);
    }

    static boolean isEnrolled(ServerPlayer player) {
        return DATA.get(player.server).enrolled.contains(player.getUUID());
    }

    static boolean isOffered(ServerPlayer player) {
        return offer != null && offer.who.equals(player.getUUID());
    }

    public static void enroll(ServerPlayer player, boolean in) {
        Lottery lottery = DATA.get(player.server);
        var enrolled = new HashSet<>(lottery.enrolled);
        if (in && !Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS) ? !enrolled.add(player.getUUID()) : !enrolled.remove(player.getUUID())) return;
        DATA.set(player.server, new Lottery(Set.copyOf(enrolled), lottery.drawnOn));
        if (!in && isOffered(player)) offer = null;
        SeatView.refresh(player);
    }

    /** Chi può uscire adesso: iscritto, presente, non ricercato e non già uno di loro. */
    private static List<ServerPlayer> eligible(MinecraftServer server) {
        var enrolled = DATA.get(server).enrolled;
        return server.getPlayerList().getPlayers().stream().filter(player -> enrolled.contains(player.getUUID()) && PublicFace.of(player).bounty() == 0
                && !Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS)).toList();
    }

    /** Se c'è un posto e qualcuno che può averlo, estrae e fa la domanda. @return chi è uscito */
    public static @Nullable ServerPlayer draw(MinecraftServer server, long now) {
        if (offer != null) return null;
        var eligible = eligible(server);
        if (eligible.isEmpty() || Seats.free(server, Rank.WORLD_NOBLE, now) == 0) return null;
        ServerPlayer drawn = eligible.get(server.overworld().getRandom().nextInt(eligible.size()));
        DATA.set(server, new Lottery(DATA.get(server).enrolled, GameDay.of(server)));
        offer = new Offer(drawn.getUUID(), now + TO_ANSWER);
        SeatView.refresh(drawn);
        tell(drawn, "drawn");
        return drawn;
    }

    /** Il tempo è scaduto: resta tutto com'era, e si estrae di nuovo domani. */
    public static void expire(MinecraftServer server, long now) {
        if (offer == null || now < offer.until) return;
        ServerPlayer player = server.getPlayerList().getPlayer(offer.who);
        offer = null;
        if (player != null) {
            SeatView.refresh(player);
            tell(player, "expired");
        }
    }

    public static void answer(ServerPlayer player, boolean accepted, long now) {
        if (!isOffered(player)) return;
        offer = null;
        // Nel minuto della risposta può essere diventato ricercato, o il posto essere finito.
        if (accepted && PublicFace.of(player).bounty() == 0 && Seats.free(player.server, Rank.WORLD_NOBLE, now) > 0) {
            enroll(player, false);
            Factions.setRank(player, Rank.WORLD_NOBLE);
            tell(player, "accepted");
        } else tell(player, "refused");
        SeatView.refresh(player);
    }

    /** {@code estrai}: fa subito l'estrazione. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("estrai").executes(context -> {
            ServerPlayer drawn = draw(context.getSource().getServer(), System.currentTimeMillis());
            if (drawn == null) context.getSource().sendFailure(Component.translatable("message.crazypiece.lottery.nobody"));
            else context.getSource().sendSuccess(() -> Component.translatable("message.crazypiece.lottery.result", drawn.getName()), true);
            return drawn == null ? 0 : 1;
        });
    }

    private static void tell(ServerPlayer player, String name) {
        player.displayClientMessage(Component.translatable("message.crazypiece.lottery." + name), false);
    }
}
