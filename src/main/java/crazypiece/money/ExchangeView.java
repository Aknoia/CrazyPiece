package crazypiece.money;

import crazypiece.CrazyPiece;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.function.Consumer;

/**
 * Lo scambio come lo vede uno dei due.
 *
 * @param open  falso quando è finito, comunque sia andata
 * @param other l'altro giocatore
 * @param slots le caselle che offre chi guarda
 */
public record ExchangeView(boolean open, int other, int version, List<Integer> slots, Half mine, Half theirs) implements CustomPacketPayload {
    public record Half(List<ItemStack> stacks, long belly, boolean agreed) {
        static final Half NOTHING = new Half(List.of(), 0, false);
        private static final StreamCodec<RegistryFriendlyByteBuf, Half> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), Half::stacks,
                ByteBufCodecs.VAR_LONG, Half::belly,
                ByteBufCodecs.BOOL, Half::agreed,
                Half::new);
    }

    public static final Type<ExchangeView> TYPE = new Type<>(CrazyPiece.id("exchange_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ExchangeView> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ExchangeView::open,
            ByteBufCodecs.VAR_INT, ExchangeView::other,
            ByteBufCodecs.VAR_INT, ExchangeView::version,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), ExchangeView::slots,
            Half.STREAM_CODEC, ExchangeView::mine,
            Half.STREAM_CODEC, ExchangeView::theirs,
            ExchangeView::new);

    static ExchangeView closed() {
        return new ExchangeView(false, 0, 0, List.of(), Half.NOTHING, Half.NOTHING);
    }

    /** Impostato dalla parte client. */
    private static Consumer<ExchangeView> receiver = view -> {};

    public static void setReceiver(Consumer<ExchangeView> receiver) {
        ExchangeView.receiver = receiver;
    }

    public static void handle(ExchangeView view, IPayloadContext context) {
        receiver.accept(view);
    }

    @Override
    public Type<ExchangeView> type() {
        return TYPE;
    }
}
