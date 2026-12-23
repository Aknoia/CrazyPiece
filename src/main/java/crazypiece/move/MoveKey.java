package crazypiece.move;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

/**
 * Il client avvisa che il tasto della mossa è stato premuto o rilasciato; il resto lo decide il server.
 *
 * @param pressed nome della mossa, vuoto quando il tasto è rilasciato
 */
public record MoveKey(Optional<String> pressed) implements CustomPacketPayload {
    public static final Type<MoveKey> TYPE = new Type<>(CrazyPiece.id("move_key"));
    public static final StreamCodec<ByteBuf, MoveKey> STREAM_CODEC =
            ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs::optional).map(MoveKey::new, MoveKey::pressed);

    public static void handle(MoveKey key, IPayloadContext context) {
        var player = context.player();
        if (key.pressed.isEmpty()) MoveUse.release(player);
        else Moves.find(player, key.pressed.get()).ifPresent(move -> MoveUse.press(player, move));
    }

    @Override
    public Type<MoveKey> type() {
        return TYPE;
    }
}
