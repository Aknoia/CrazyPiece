package crazypiece.faction;

import crazypiece.CrazyPiece;
import net.minecraft.core.UUIDUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;
import java.util.UUID;

/** Ciò che si chiede dalla pagina Rango. Se si può, lo decide il server. @param holder chi si sfida, per {@code DARE}  @param amount in Belly, per {@code TRIBUTE} */
public record FactionRequest(Kind kind, Optional<UUID> holder, long amount) implements CustomPacketPayload {
    public enum Kind { LEAVE, TRIAL, DROP, DARE, ACCEPT, REFUSE, ENROLL, WITHDRAW, RISE, DECLINE, INCOME, ESCORT, TRIBUTE }

    public static final Type<FactionRequest> TYPE = new Type<>(CrazyPiece.id("faction_request"));
    public static final StreamCodec<ByteBuf, FactionRequest> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.idMapper(id -> Kind.values()[id], Kind::ordinal), FactionRequest::kind,
                    UUIDUtil.STREAM_CODEC.apply(ByteBufCodecs::optional), FactionRequest::holder, ByteBufCodecs.VAR_LONG, FactionRequest::amount, FactionRequest::new);

    public FactionRequest(Kind kind) {
        this(kind, Optional.empty(), 0);
    }

    public static void handle(FactionRequest request, IPayloadContext context) {
        if (!(context.player() instanceof ServerPlayer player)) return;
        switch (request.kind) {
            case LEAVE -> Factions.leave(player);
            case TRIAL -> Duties.takeTrial(player);
            case DROP -> Duties.fail(player, "dropped");
            case DARE -> request.holder.ifPresent(holder -> Challenge.dare(player, holder, System.currentTimeMillis()));
            case ACCEPT, REFUSE -> Challenge.answer(player, request.kind == Kind.ACCEPT, System.currentTimeMillis());
            case ENROLL, WITHDRAW -> Lottery.enroll(player, request.kind == Kind.ENROLL);
            case RISE, DECLINE -> Lottery.answer(player, request.kind == Kind.RISE, System.currentTimeMillis());
            case INCOME -> Dragons.collect(player);
            case ESCORT -> Dragons.callEscort(player);
            case TRIBUTE -> Dragons.pay(player, request.amount);
        }
    }

    @Override
    public Type<FactionRequest> type() {
        return TYPE;
    }
}
