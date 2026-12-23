package crazypiece.fx;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

/**
 * Un effetto continuo acceso.
 *
 * @param upright resta dritto invece di seguire lo sguardo
 */
public record FxHold(ResourceLocation cue, FxPhase phase, float power, boolean upright) {
    static final StreamCodec<ByteBuf, FxHold> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, FxHold::cue,
            FxPhase.STREAM_CODEC, FxHold::phase,
            ByteBufCodecs.FLOAT, FxHold::power,
            ByteBufCodecs.BOOL, FxHold::upright,
            FxHold::new);
}
