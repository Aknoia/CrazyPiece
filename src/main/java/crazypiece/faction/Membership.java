package crazypiece.faction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import crazypiece.data.SavedData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.UnaryOperator;

/**
 * La fazione di un giocatore e che cosa ci ha fatto. Gli altri client non lo ricevono: per loro c'è {@link PublicFace}.
 *
 * @param rank     il gradino raggiunto, esclusi i posti limitati: quelli sono in {@link Seats}
 * @param joined   il giorno di gioco in cui è entrato nell'ultima fazione
 * @param prize    la taglia più grossa che ha preso
 * @param exposed  vero se è un rivoluzionario scoperto
 * @param papers   quante volte ha comprato il giornale dal contatto dei rivoluzionari
 * @param paidOn   il giorno dell'ultimo stipendio
 * @param triedOn  il giorno dell'ultima prova
 * @param finished gli incarichi già fatti nel giorno {@code finishedOn}
 */
public record Membership(Optional<Rank> rank, long merit, Optional<Long> joined, long prize, boolean exposed, int papers, long paidOn,
                         long triedOn, Optional<Duty> duty, long finishedOn, List<ResourceLocation> finished) {
    static final Membership CIVILIAN = new Membership(Optional.empty(), 0, Optional.empty(), 0, false, 0, -1, -1, Optional.empty(), -1, List.of());
    private static final Codec<Membership> CODEC = RecordCodecBuilder.create(member -> member.group(
            Rank.CODEC.optionalFieldOf("rank").forGetter(Membership::rank),
            Codec.LONG.optionalFieldOf("merit", 0L).forGetter(Membership::merit),
            Codec.LONG.optionalFieldOf("joined").forGetter(Membership::joined),
            Codec.LONG.optionalFieldOf("prize", 0L).forGetter(Membership::prize),
            Codec.BOOL.optionalFieldOf("exposed", false).forGetter(Membership::exposed),
            Codec.INT.optionalFieldOf("papers", 0).forGetter(Membership::papers),
            Codec.LONG.optionalFieldOf("paid_on", -1L).forGetter(Membership::paidOn),
            Codec.LONG.optionalFieldOf("tried_on", -1L).forGetter(Membership::triedOn),
            Duty.CODEC.optionalFieldOf("duty").forGetter(Membership::duty),
            Codec.LONG.optionalFieldOf("finished_on", -1L).forGetter(Membership::finishedOn),
            ResourceLocation.CODEC.listOf().optionalFieldOf("finished", List.of()).forGetter(Membership::finished)).apply(member, Membership::new));
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Membership>> TYPE =
            SavedData.register("membership", () -> CIVILIAN, CODEC, ByteBufCodecs.fromCodec(CODEC));

    static void load() {}

    /** Sul client si conosce solo il proprio giocatore. */
    public static Membership of(Player player) {
        return player.getExistingData(TYPE).orElse(CIVILIAN);
    }

    /** Il rango vero di un giocatore: un posto limitato, se ne tiene uno, o il suo gradino. Come {@link #of}, sul client vale solo per sé. */
    public static Optional<Rank> rankOf(Player player) {
        Optional<Rank> own = of(player).rank;
        return SeatView.of(player).held().filter(held -> own.isPresent() && held.faction() == own.get().faction() && held.ordinal() > own.get().ordinal()).or(() -> own);
    }

    /** L'unico punto che la cambia: qui si ricalcola anche ciò che vedono gli altri. */
    static void update(ServerPlayer player, UnaryOperator<Membership> change) {
        Membership before = of(player);
        Membership after = change.apply(before);
        if (after.equals(before)) return;
        player.setData(TYPE, after);
        if (before.faction() != after.faction()) {
            Seats.release(player.server, seat -> seat.who().equals(player.getUUID()) && seat.rank().faction() != after.faction());
            SeatView.refresh(player);
            if (before.isIn(Faction.PIRATES)) Crews.leave(player);
        }
        PublicFace.refresh(player);
        // Richiama questo metodo se si sale, quindi più gradini insieme si salgono uno per volta.
        Promotions.check(player);
    }

    public @Nullable Faction faction() {
        return rank.map(Rank::faction).orElse(null);
    }

    public boolean isIn(Faction wanted) {
        return faction() == wanted;
    }

    /** Entrare fa ripartire tutto da zero, tranne il conto dei giornali e il ricordo di quando si è entrati. */
    Membership join(Rank first, long day) {
        return new Membership(Optional.of(first), 0, Optional.of(day), 0, false, papers, -1, -1, Optional.empty(), -1, List.of());
    }

    Membership leave() {
        return new Membership(Optional.empty(), 0, joined, 0, false, papers, -1, -1, Optional.empty(), -1, List.of());
    }

    Membership withRank(Rank reached) {
        return new Membership(Optional.of(reached), merit, joined, prize, exposed, papers, paidOn, triedOn, duty, finishedOn, finished);
    }

    Membership withMerit(long total) {
        return new Membership(rank, Math.max(total, 0), joined, prize, exposed, papers, paidOn, triedOn, duty, finishedOn, finished);
    }

    Membership withPrize(long bounty) {
        return new Membership(rank, merit, joined, Math.max(prize, bounty), exposed, papers, paidOn, triedOn, duty, finishedOn, finished);
    }

    Membership discovered() {
        return new Membership(rank, merit, joined, prize, true, papers, paidOn, triedOn, duty, finishedOn, finished);
    }

    Membership withPaper() {
        return new Membership(rank, merit, joined, prize, exposed, papers + 1, paidOn, triedOn, duty, finishedOn, finished);
    }

    Membership paidOn(long day) {
        return new Membership(rank, merit, joined, prize, exposed, papers, day, triedOn, duty, finishedOn, finished);
    }

    Membership triedOn(long day) {
        return new Membership(rank, merit, joined, prize, exposed, papers, paidOn, day, duty, finishedOn, finished);
    }

    Membership withDuty(@Nullable Duty taken) {
        return new Membership(rank, merit, joined, prize, exposed, papers, paidOn, triedOn, Optional.ofNullable(taken), finishedOn, finished);
    }

    /** L'incarico è chiuso, riuscito o no: oggi non si ripete. */
    Membership finish(ResourceLocation assignment, long day) {
        var today = new ArrayList<>(finishedOn == day ? finished : List.of());
        today.add(assignment);
        return new Membership(rank, merit, joined, prize, exposed, papers, paidOn, triedOn, Optional.empty(), day, List.copyOf(today));
    }

    boolean hasFinished(ResourceLocation assignment, long day) {
        return finishedOn == day && finished.contains(assignment);
    }
}
