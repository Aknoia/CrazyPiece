package crazypiece.bounty;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** L'epiteto scritto nella pagina Taglia. */
public record ChooseEpithet(String text) implements CustomPacketPayload {
    public static final Type<ChooseEpithet> TYPE = new Type<>(CrazyPiece.id("choose_epithet"));
    public static final StreamCodec<ByteBuf, ChooseEpithet> STREAM_CODEC =
            ByteBufCodecs.stringUtf8(256).map(ChooseEpithet::new, ChooseEpithet::text);

    public static void handle(ChooseEpithet request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) Bounties.name(player, request.text);
    }

    @Override
    public Type<ChooseEpithet> type() {
        return TYPE;
    }
}
