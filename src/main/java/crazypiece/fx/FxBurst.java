package crazypiece.fx;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;
import java.util.function.Consumer;

/** Il pacchetto che avvia una volta un effetto sui client vicini. */
public record FxBurst(ResourceLocation cue, FxAnchor anchor, Optional<Vec3> target, float power, int travelTicks)
        implements CustomPacketPayload {
    static final StreamCodec<ByteBuf, Vec3> VEC3 = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x,
            ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z,
            Vec3::new);

    public static final Type<FxBurst> TYPE = new Type<>(CrazyPiece.id("fx_burst"));
    public static final StreamCodec<ByteBuf, FxBurst> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, FxBurst::cue,
            FxAnchor.STREAM_CODEC, FxBurst::anchor,
            VEC3.apply(ByteBufCodecs::optional), FxBurst::target,
            ByteBufCodecs.FLOAT, FxBurst::power,
            ByteBufCodecs.VAR_INT, FxBurst::travelTicks,
            FxBurst::new);

    /** Impostato dalla parte client: questo package non conosce classi del client. */
    private static Consumer<FxBurst> receiver = burst -> {};

    public static void setReceiver(Consumer<FxBurst> receiver) {
        FxBurst.receiver = receiver;
    }

    public static void handle(FxBurst burst, IPayloadContext context) {
        receiver.accept(burst);
    }

    @Override
    public Type<FxBurst> type() {
        return TYPE;
    }
}
