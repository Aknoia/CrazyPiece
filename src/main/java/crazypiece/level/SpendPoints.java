package crazypiece.level;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Il giocatore mette dei TP in una statistica. Quanti ne restano lo decide il server. */
public record SpendPoints(Stat stat, int count) implements CustomPacketPayload {
    public static final Type<SpendPoints> TYPE = new Type<>(CrazyPiece.id("spend_points"));
    public static final StreamCodec<ByteBuf, SpendPoints> STREAM_CODEC = StreamCodec.composite(
            Stat.STREAM_CODEC, SpendPoints::stat,
            ByteBufCodecs.VAR_INT, SpendPoints::count,
            SpendPoints::new);

    public static void handle(SpendPoints request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player) StatPoints.spend(player, request.stat, request.count);
    }

    @Override
    public Type<SpendPoints> type() {
        return TYPE;
    }
}
