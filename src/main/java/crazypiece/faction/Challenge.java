package crazypiece.faction;

import crazypiece.combat.Defeat;
import crazypiece.combat.Defeats;
import crazypiece.data.GameDay;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/** Una sfida per un posto occupato. Vive solo mentre i due sono presenti, quindi non si salva. */
public final class Challenge {
    private static final long TO_ANSWER = TimeUnit.MINUTES.toMillis(1);
    private static final long TO_FIGHT = TimeUnit.MINUTES.toMillis(10);

    private static final List<Challenge> OPEN = new ArrayList<>();

    private final UUID challenger;
    private final Seats.Seat seat;
    private boolean begun;
    private long until;

    private Challenge(UUID challenger, Seats.Seat seat, long now) {
        this.challenger = challenger;
        this.seat = seat;
        this.until = now + TO_ANSWER;
    }

    static void register(IEventBus gameBus) {
        Defeats.addListener(Challenge::onDefeat);
        gameBus.addListener((ServerTickEvent.Post event) -> {
            if (!OPEN.isEmpty()) expire(event.getServer(), System.currentTimeMillis());
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player) left(player, System.currentTimeMillis());
        });
        gameBus.addListener((ServerStoppedEvent event) -> OPEN.clear());
    }

    static Optional<SeatView.Dare> shownTo(ServerPlayer player) {
        return find(player.getUUID()).map(each -> {
            boolean mine = each.seat.who().equals(player.getUUID());
            return new SeatView.Dare(each.seat.rank(), mine ? name(player.server, each.challenger) : each.seat.name(), mine, each.begun);
        });
    }

    /** Vero se quei due si stanno battendo per un posto. */
    static boolean areFighting(ServerPlayer one, ServerPlayer other) {
        return find(one.getUUID()).filter(each -> each.begun && find(other.getUUID()).orElse(null) == each).isPresent();
    }

    private static Optional<Challenge> find(UUID who) {
        return OPEN.stream().filter(each -> each.challenger.equals(who) || each.seat.who().equals(who)).findFirst();
    }

    /** Sfida chi tiene il posto sopra il suo. */
    public static void dare(ServerPlayer player, UUID holder, long now) {
        Rank rank = Membership.rankOf(player).map(Rank::above).orElse(null);
        if (rank == null || rank.entry() != Rank.Entry.TRIAL || rank.seats() == 0 || find(player.getUUID()).isPresent()) return;
        if (Promotions.missing(player, rank).isPresent()) return;
        // Chi manca da troppo tempo ha già perso il posto: allora basta la prova.
        if (Seats.free(player.server, rank, now) > 0) {
            tell(player, "free", rank.title());
            return;
        }
        var seat = Seats.of(player.server, rank).stream().filter(each -> each.who().equals(holder)).findFirst();
        ServerPlayer defender = player.server.getPlayerList().getPlayer(holder);
        if (seat.isEmpty()) return;
        if (defender == null || find(holder).isPresent()) {
            tell(player, defender == null ? "absent" : "engaged", seat.get().name());
            return;
        }
        Membership.update(player, member -> member.triedOn(GameDay.of(player.server)));
        var dared = new Challenge(player.getUUID(), seat.get(), now);
        OPEN.add(dared);
        dared.show(player.server);
        tell(player, "sent", defender.getName());
        tell(defender, "received", player.getName(), rank.title());
    }

    public static void answer(ServerPlayer player, boolean accepted, long now) {
        find(player.getUUID()).filter(each -> each.seat.who().equals(player.getUUID()) && !each.begun).ifPresent(each -> {
            if (!accepted) {
                each.refused(player.server, now);
                return;
            }
            each.begun = true;
            each.until = now + TO_FIGHT;
            each.show(player.server);
            each.tellBoth(player.server, "begun");
        });
    }

    /** Non rispondere è rifiutare: altrimenti basterebbe far finta di niente. */
    public static void expire(MinecraftServer server, long now) {
        for (Challenge each : List.copyOf(OPEN)) {
            if (now < each.until) continue;
            if (each.begun) {
                each.tellBoth(server, "drawn");
                each.close(server);
            } else {
                each.refused(server, now);
            }
        }
    }

    /** Il titolare che se ne va rifiuta; lo sfidante che se ne va rinuncia. */
    private static void left(ServerPlayer player, long now) {
        find(player.getUUID()).ifPresent(each -> {
            if (each.seat.who().equals(player.getUUID())) each.refused(player.server, now);
            else each.close(player.server);
        });
    }

    private void refused(MinecraftServer server, long now) {
        // Il posto può essere cambiato nel frattempo: conta com'è adesso.
        var current = Seats.of(server, seat.rank()).stream().filter(each -> each.who().equals(seat.who())).findFirst();
        OPEN.remove(this);
        tellBoth(server, "refused");
        ServerPlayer winner = server.getPlayerList().getPlayer(challenger);
        if (current.isPresent() && Seats.refuse(server, current.get(), now) && winner != null) win(winner, current.get(), now);
        show(server);
    }

    private static void onDefeat(Defeat defeat) {
        if (!(defeat.loser() instanceof ServerPlayer loser) || !(defeat.last().getEntity() instanceof ServerPlayer winner)) return;
        find(loser.getUUID()).filter(each -> each.begun && find(winner.getUUID()).orElse(null) == each).ifPresent(each -> {
            OPEN.remove(each);
            if (each.challenger.equals(winner.getUUID())) win(winner, each.seat, System.currentTimeMillis());
            else each.tellBoth(loser.server, "defended");
            each.show(loser.server);
        });
    }

    private static void win(ServerPlayer winner, Seats.Seat seat, long now) {
        // Se intanto ha cambiato fazione, il posto non è più affar suo.
        if (!Membership.of(winner).isIn(seat.rank().faction()) || Seats.of(winner.server, seat.rank()).stream().noneMatch(each -> each.who().equals(seat.who()))) return;
        Seats.hand(winner, seat, now);
        tell(winner, "won", seat.rank().title());
    }

    private void close(MinecraftServer server) {
        OPEN.remove(this);
        show(server);
    }

    private void show(MinecraftServer server) {
        for (UUID who : List.of(challenger, seat.who())) {
            ServerPlayer player = server.getPlayerList().getPlayer(who);
            if (player != null) SeatView.refresh(player);
        }
    }

    private void tellBoth(MinecraftServer server, String how) {
        for (UUID who : List.of(challenger, seat.who())) {
            ServerPlayer player = server.getPlayerList().getPlayer(who);
            if (player != null) tell(player, how, seat.rank().title());
        }
    }

    private static String name(MinecraftServer server, UUID who) {
        ServerPlayer player = server.getPlayerList().getPlayer(who);
        return player == null ? "" : player.getGameProfile().getName();
    }

    private static void tell(ServerPlayer player, String name, Object... arguments) {
        player.displayClientMessage(Component.translatable("message.crazypiece.challenge." + name, arguments), false);
    }
}
