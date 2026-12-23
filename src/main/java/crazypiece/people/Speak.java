package crazypiece.people;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Il giocatore chiede a un personaggio una delle sue {@link Choice}. */
public record Speak(int resident, String choice) implements CustomPacketPayload {
    public static final Type<Speak> TYPE = new Type<>(CrazyPiece.id("speak"));
    public static final StreamCodec<ByteBuf, Speak> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Speak::resident,
            ByteBufCodecs.stringUtf8(128), Speak::choice,
            Speak::new);

    public static void handle(Speak request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        People.near(player, request.resident).ifPresent(resident -> {
            People.choose(player, resident, request.choice);
            People.show(player, resident, false);
        });
    }

    @Override
    public Type<Speak> type() {
        return TYPE;
    }
}
