package crazypiece.faction;

import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Che cosa un giocatore sa dei posti limitati: una copia per la sua schermata. Il dato vero è in {@link Seats}.
 *
 * @param held    il posto che tiene lui
 * @param holders chi tiene gli altri, solo della sua fazione: fuori, quelli dei rivoluzionari sono un segreto
 * @param dare    una sfida che lo riguarda
 * @param enrolled se è iscritto all'estrazione dei Draghi Celesti
 * @param offered  se è stato estratto e deve rispondere
 */
public record SeatView(Optional<Rank> held, List<Holder> holders, Optional<Dare> dare, boolean enrolled, boolean offered) {
    public record Holder(Rank rank, UUID who, String name) {
        private static final StreamCodec<ByteBuf, Holder> STREAM_CODEC = StreamCodec.composite(
                Rank.STREAM_CODEC, Holder::rank, UUIDUtil.STREAM_CODEC, Holder::who, ByteBufCodecs.STRING_UTF8, Holder::name, Holder::new);
    }

    /** @param other l'avversario  @param mine vero se il posto è di chi legge  @param begun vero se si combatte già */
    public record Dare(Rank rank, String other, boolean mine, boolean begun) {
        private static final StreamCodec<ByteBuf, Dare> STREAM_CODEC = StreamCodec.composite(
                Rank.STREAM_CODEC, Dare::rank, ByteBufCodecs.STRING_UTF8, Dare::other, ByteBufCodecs.BOOL, Dare::mine, ByteBufCodecs.BOOL, Dare::begun, Dare::new);
    }

    private static final SeatView EMPTY = new SeatView(Optional.empty(), List.of(), Optional.empty(), false, false);
    private static final StreamCodec<ByteBuf, SeatView> STREAM_CODEC = StreamCodec.composite(
            Rank.STREAM_CODEC.apply(ByteBufCodecs::optional), SeatView::held,
            Holder.STREAM_CODEC.apply(ByteBufCodecs.list()), SeatView::holders,
            Dare.STREAM_CODEC.apply(ByteBufCodecs::optional), SeatView::dare,
            ByteBufCodecs.BOOL, SeatView::enrolled,
            ByteBufCodecs.BOOL, SeatView::offered,
            SeatView::new);
    private static final DeferredHolder<AttachmentType<?>, AttachmentType<SeatView>> TYPE = SavedData.registerCopy("seat_view", () -> EMPTY, STREAM_CODEC);

    static void load() {}

    public static SeatView of(Player player) {
        return player.getExistingData(TYPE).orElse(EMPTY);
    }

    static void refresh(ServerPlayer player) {
        Faction faction = Membership.of(player).faction();
        var view = new SeatView(Seats.heldBy(player.server, player.getUUID()),
                Seats.of(player.server).stream().filter(seat -> seat.rank().faction() == faction).map(seat -> new Holder(seat.rank(), seat.who(), seat.name())).toList(),
                Challenge.shownTo(player), Lottery.isEnrolled(player), Lottery.isOffered(player));
        if (!view.equals(of(player))) player.setData(TYPE, view);
    }

    public List<Holder> holders(Rank rank) {
        return holders.stream().filter(holder -> holder.rank == rank).toList();
    }

    public boolean isFull(Rank rank) {
        return holders(rank).size() >= rank.seats();
    }
}
