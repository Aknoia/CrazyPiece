package crazypiece.faction;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.Util;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.UUID;

/** Ciò che si chiede dalla pagina Ciurma. Se si può, lo decide {@link Crews}. @param who a chi si riferisce, dove serve  @param text un nome o un ruolo */
public record CrewRequest(Kind kind, UUID who, String text) implements CustomPacketPayload {
    public enum Kind { FOUND, INVITE, ACCEPT, REFUSE, LEAVE, EXPEL, ROLE, FIGHT, PEACE }

    public static final Type<CrewRequest> TYPE = new Type<>(CrazyPiece.id("crew_request"));
    public static final StreamCodec<ByteBuf, CrewRequest> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(id -> Kind.values()[id], Kind::ordinal), CrewRequest::kind,
            UUIDUtil.STREAM_CODEC, CrewRequest::who, ByteBufCodecs.stringUtf8(256), CrewRequest::text, CrewRequest::new);

    public static CrewRequest of(Kind kind) {
        return new CrewRequest(kind, Util.NIL_UUID, "");
    }

    public static void handle(CrewRequest request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        switch (request.kind) {
            case FOUND -> Crews.found(player, request.text);
            case INVITE -> Crews.invite(player, request.who);
            case ACCEPT, REFUSE -> Crews.answer(player, request.kind == Kind.ACCEPT);
            case LEAVE -> Crews.leave(player);
            case EXPEL -> Crews.expel(player, request.who);
            case ROLE -> Crews.name(player, request.who, request.text);
            case FIGHT, PEACE -> Crews.allowFriendlyFire(player, request.kind == Kind.FIGHT);
        }
    }

    @Override
    public Type<CrewRequest> type() {
        return TYPE;
    }
}
