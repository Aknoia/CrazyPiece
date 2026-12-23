package crazypiece.money;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

/**
 * Una mossa di chi sta scambiando.
 *
 * @param slots   le caselle del suo inventario che offre
 * @param version per {@code AGREE}, la proposta che sta guardando: se intanto è cambiata, il suo sì non vale
 */
public record ExchangeAction(Kind kind, List<Integer> slots, long belly, int version) implements CustomPacketPayload {
    public enum Kind { OFFER, AGREE, LEAVE }

    public static final Type<ExchangeAction> TYPE = new Type<>(CrazyPiece.id("exchange_action"));
    public static final StreamCodec<ByteBuf, ExchangeAction> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(id -> Kind.values()[id], Kind::ordinal), ExchangeAction::kind,
            ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(Exchange.SLOTS)), ExchangeAction::slots,
            ByteBufCodecs.VAR_LONG, ExchangeAction::belly,
            ByteBufCodecs.VAR_INT, ExchangeAction::version,
            ExchangeAction::new);

    public static ExchangeAction offer(List<Integer> slots, long belly) {
        return new ExchangeAction(Kind.OFFER, slots, belly, 0);
    }

    public static ExchangeAction agree(int version) {
        return new ExchangeAction(Kind.AGREE, List.of(), 0, version);
    }

    public static ExchangeAction leave() {
        return new ExchangeAction(Kind.LEAVE, List.of(), 0, 0);
    }

    public static void handle(ExchangeAction action, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) Exchange.act(player, action);
    }

    @Override
    public Type<ExchangeAction> type() {
        return TYPE;
    }
}
