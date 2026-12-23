package crazypiece.fx;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Un effetto continuo per slot: accendere il secondo spegne il primo. */
public enum FxSlot {
    /** STATUS è ciò che si subisce, come perdere i sensi: non deve spegnere ciò che si fa. */
    MOVE, FORM, AURA, STATUS;

    static final StreamCodec<ByteBuf, FxSlot> STREAM_CODEC =
            ByteBufCodecs.idMapper(id -> values()[id], FxSlot::ordinal);
}
