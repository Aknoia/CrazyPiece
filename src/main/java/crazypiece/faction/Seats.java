package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.WorldData;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Chi tiene i ranghi a posti limitati. Un rango così sta solo qui, mai nella {@link Membership}: i due dati non possono
 * contraddirsi. Le date sono quelle vere, in millisecondi, e arrivano da fuori.
 */
public record Seats(List<Seat> taken) {
    /**
     * @param seen    l'ultima volta che è stato nel mondo
     * @param refused quando ha rifiutato una sfida
     */
    public record Seat(Rank rank, UUID who, String name, long seen, List<Long> refused) {
        private static final Codec<Seat> CODEC = RecordCodecBuilder.create(seat -> seat.group(
                Rank.CODEC.fieldOf("rank").forGetter(Seat::rank),
                UUIDUtil.CODEC.fieldOf("who").forGetter(Seat::who),
                Codec.STRING.fieldOf("name").forGetter(Seat::name),
                Codec.LONG.fieldOf("seen").forGetter(Seat::seen),
                Codec.LONG.listOf().optionalFieldOf("refused", List.of()).forGetter(Seat::refused)).apply(seat, Seat::new));

        private Seat seenAt(long now) {
            return new Seat(rank, who, name, now, refused);
        }
    }

    private static final long ABSENCE = TimeUnit.DAYS.toMillis(14);
    private static final long PATIENCE = TimeUnit.DAYS.toMillis(7);
    private static final long DAY = TimeUnit.DAYS.toMillis(1);
    private static final int REFUSALS = 3;

    private static final Codec<Seats> CODEC = RecordCodecBuilder.create(seats -> seats.group(
            Seat.CODEC.listOf().fieldOf("taken").forGetter(Seats::taken)).apply(seats, Seats::new));
    private static final WorldData<Seats> DATA = WorldData.define("seats", () -> new Seats(List.of()), CODEC);

    static void register(IEventBus gameBus) {
        SeatView.load();
        // Prima di chi, entrando, calcola il volto pubblico.
        gameBus.addListener(EventPriority.HIGH, (PlayerEvent.PlayerLoggedInEvent event) -> seen(event));
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> seen(event));
    }

    private static void seen(PlayerEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        long now = System.currentTimeMillis();
        change(player.server, seat -> seat.who.equals(player.getUUID()) ? seat.seenAt(now) : seat);
        // Drago Celeste si è finché si tiene il posto: chi è mancato troppo a lungo torna un civile.
        if (Membership.of(player).isIn(Faction.CELESTIAL_DRAGONS) && of(player.server, Rank.WORLD_NOBLE).stream().noneMatch(seat -> seat.who.equals(player.getUUID()))) Factions.leave(player);
        SeatView.refresh(player);
    }

    public static List<Seat> of(MinecraftServer server) {
        return DATA.get(server).taken;
    }

    public static List<Seat> of(MinecraftServer server, Rank rank) {
        return of(server).stream().filter(seat -> seat.rank == rank).toList();
    }

    /** Il posto più alto che tiene. */
    public static Optional<Rank> heldBy(MinecraftServer server, UUID who) {
        return of(server).stream().filter(seat -> seat.who.equals(who)).map(Seat::rank).max(Enum::compareTo);
    }

    /** I posti liberi adesso. Chi manca da troppo tempo perde il suo in questo momento, non prima. */
    public static int free(MinecraftServer server, Rank rank, long now) {
        release(server, seat -> seat.rank == rank && server.getPlayerList().getPlayer(seat.who) == null && now - seat.seen > ABSENCE);
        return Math.max(rank.seats() - of(server, rank).size(), 0);
    }

    /**
     * L'unico modo di avere un posto. Chi sale lascia quello che aveva.
     *
     * @return falso se non ce ne sono: in quel caso non tocca nulla
     */
    public static boolean take(ServerPlayer player, Rank rank, long now) {
        MinecraftServer server = player.server;
        if (heldBy(server, player.getUUID()).filter(held -> held == rank).isPresent()) return true;
        if (free(server, rank, now) == 0) return false;
        // Il primo gradino dei Draghi Celesti è l'essere uno di loro: resta anche a chi sale.
        var kept = new ArrayList<>(of(server).stream().filter(seat -> !seat.who.equals(player.getUUID()) || seat.rank.entry() == Rank.Entry.LOTTERY).toList());
        kept.add(new Seat(rank, player.getUUID(), player.getGameProfile().getName(), now, List.of()));
        store(server, kept);
        return true;
    }

    public static void release(MinecraftServer server, Predicate<Seat> which) {
        var kept = of(server).stream().filter(which.negate()).toList();
        if (kept.size() < of(server).size()) store(server, kept);
    }

    /** Chi ha vinto prende il posto di chi ha perso, in un colpo solo. */
    static void hand(ServerPlayer winner, Seat lost, long now) {
        release(winner.server, seat -> seat.rank == lost.rank && seat.who.equals(lost.who));
        take(winner, lost.rank, now);
    }

    /** Segna un rifiuto, al massimo uno al giorno. @return vero se ormai vale come una sconfitta */
    static boolean refuse(MinecraftServer server, Seat refusing, long now) {
        var recent = new ArrayList<>(refusing.refused.stream().filter(at -> now - at < PATIENCE).toList());
        if (recent.isEmpty() || now - recent.getLast() >= DAY) recent.add(now);
        change(server, seat -> seat.rank == refusing.rank && seat.who.equals(refusing.who) ? new Seat(seat.rank, seat.who, seat.name, seat.seen, List.copyOf(recent)) : seat);
        return recent.size() >= REFUSALS;
    }

    private static void change(MinecraftServer server, Function<Seat, Seat> change) {
        var changed = of(server).stream().map(change).toList();
        if (!changed.equals(of(server))) DATA.set(server, new Seats(changed));
    }

    private static void store(MinecraftServer server, List<Seat> seats) {
        var before = of(server);
        DATA.set(server, new Seats(List.copyOf(seats)));
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            SeatView.refresh(player);
            PublicFace.refresh(player);
            boolean had = before.stream().anyMatch(seat -> seat.who.equals(player.getUUID()) && seats.stream().noneMatch(now -> now.who.equals(seat.who) && now.rank.ordinal() >= seat.rank.ordinal()));
            if (had) player.displayClientMessage(Component.translatable("message.crazypiece.seat.lost"), false);
        }
    }
}
