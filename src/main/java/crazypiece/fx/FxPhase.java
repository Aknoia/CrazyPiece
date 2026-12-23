package crazypiece.fx;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** La fase di un effetto continuo: i nomi in minuscolo sono quelli delle sezioni nella timeline di Photon. */
public enum FxPhase {
    WINDUP("windup"), LOOP("loop");

    static final StreamCodec<ByteBuf, FxPhase> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> values()[id], FxPhase::ordinal);

    private final String section;

    FxPhase(String section) {
        this.section = section;
    }

    public String section() {
        return section;
    }
}
