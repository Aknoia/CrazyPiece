package crazypiece.move;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Il giocatore cambia una casella rapida.
 *
 * @param move nome della mossa, vuoto per svuotare la casella
 */
public record SetQuickSlot(int slot, String move) implements CustomPacketPayload {
    public static final Type<SetQuickSlot> TYPE = new Type<>(CrazyPiece.id("set_quick_slot"));
    public static final StreamCodec<ByteBuf, SetQuickSlot> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, SetQuickSlot::slot,
            ByteBufCodecs.STRING_UTF8, SetQuickSlot::move,
            SetQuickSlot::new);

    public static void handle(SetQuickSlot change, IPayloadContext context) {
        var player = context.player();
        if (change.slot < 0 || change.slot >= QuickSlots.COUNT) return;
        if (change.move.isEmpty() || Moves.find(player, change.move).isPresent()) {
            QuickSlots.put(player, change.slot, change.move);
        }
    }

    @Override
    public Type<SetQuickSlot> type() {
        return TYPE;
    }
}
