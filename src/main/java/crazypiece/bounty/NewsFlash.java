package crazypiece.bounty;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.function.Consumer;

/** Una notizia appena uscita, per tutti. */
public record NewsFlash(News news) implements CustomPacketPayload {
    public static final Type<NewsFlash> TYPE = new Type<>(CrazyPiece.id("news_flash"));
    public static final StreamCodec<ByteBuf, NewsFlash> STREAM_CODEC = ByteBufCodecs.fromCodec(News.CODEC).map(NewsFlash::new, NewsFlash::news);
    private static Consumer<News> receiver = news -> {};

    /** La parte che si vede sta nel client, che qui non si può nominare. */
    public static void setReceiver(Consumer<News> shown) {
        receiver = shown;
    }

    public static void handle(NewsFlash flash, IPayloadContext context) {
        receiver.accept(flash.news);
    }

    @Override
    public Type<NewsFlash> type() {
        return TYPE;
    }
}
