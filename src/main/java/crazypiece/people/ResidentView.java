package crazypiece.people;

import crazypiece.CrazyPiece;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/**
 * Ciò che la schermata di un personaggio mostra.
 *
 * @param opening vero se il giocatore gli ha appena parlato; falso se è la risposta a una richiesta
 */
public record ResidentView(int resident, boolean opening, Component greeting, List<Good> goods, List<Line> lines) implements CustomPacketPayload {
    /** Una {@link Choice} senza la sua azione, che resta sul server. */
    public record Line(String id, Component about, Component button, Optional<Component> locked, boolean hold) {
        private static final StreamCodec<RegistryFriendlyByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8, Line::id,
                ComponentSerialization.STREAM_CODEC, Line::about,
                ComponentSerialization.STREAM_CODEC, Line::button,
                ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs::optional), Line::locked,
                ByteBufCodecs.BOOL, Line::hold,
                Line::new);
    }

    public static final Type<ResidentView> TYPE = new Type<>(CrazyPiece.id("resident_view"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ResidentView> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ResidentView::resident,
            ByteBufCodecs.BOOL, ResidentView::opening,
            ComponentSerialization.STREAM_CODEC, ResidentView::greeting,
            Good.STREAM_CODEC.apply(ByteBufCodecs.list()), ResidentView::goods,
            Line.STREAM_CODEC.apply(ByteBufCodecs.list()), ResidentView::lines,
            ResidentView::new);

    /** Impostato dalla parte client. */
    private static Consumer<ResidentView> receiver = view -> {};

    public static void setReceiver(Consumer<ResidentView> receiver) {
        ResidentView.receiver = receiver;
    }

    public static void handle(ResidentView view, IPayloadContext context) {
        receiver.accept(view);
    }

    @Override
    public Type<ResidentView> type() {
        return TYPE;
    }
}
