package crazypiece.fx;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;

/** Dove nasce un effetto: sul corpo di un'entità, ai suoi piedi o in un punto del mondo. */
public sealed interface FxAnchor {
    /** @param lift blocchi sopra gli occhi da cui parte un effetto con bersaglio */
    record Body(int entityId, float lift) implements FxAnchor {
        static final StreamCodec<ByteBuf, Body> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Body::entityId,
                ByteBufCodecs.FLOAT, Body::lift,
                Body::new);

        public Body(int entityId) {
            this(entityId, 0);
        }
    }

    /** Ai piedi dell'entità, che fa il gesto; l'effetto poi resta lì, sempre dritto. */
    record Ground(int entityId) implements FxAnchor {
        static final StreamCodec<ByteBuf, Ground> STREAM_CODEC =
                ByteBufCodecs.VAR_INT.map(Ground::new, Ground::entityId);
    }

    record Point(Vec3 pos, float yRot, float xRot) implements FxAnchor {
        static final StreamCodec<ByteBuf, Point> STREAM_CODEC = StreamCodec.composite(
                FxBurst.VEC3, Point::pos,
                ByteBufCodecs.FLOAT, Point::yRot,
                ByteBufCodecs.FLOAT, Point::xRot,
                Point::new);
    }

    StreamCodec<ByteBuf, FxAnchor> STREAM_CODEC = ByteBufCodecs.VAR_INT.dispatch(
            anchor -> switch (anchor) {
                case Body body -> 0;
                case Ground ground -> 1;
                case Point point -> 2;
            },
            kind -> switch (kind) {
                case 0 -> Body.STREAM_CODEC;
                case 1 -> Ground.STREAM_CODEC;
                default -> Point.STREAM_CODEC;
            });
}
