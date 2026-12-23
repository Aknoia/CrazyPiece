package crazypiece.data;

import com.mojang.serialization.Codec;
import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

/** Dove ogni sistema registra il proprio dato del giocatore. Non esiste una classe unica che li contiene tutti. */
public final class SavedData {
    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CrazyPiece.ID);

    private SavedData() {}

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    /** Un dato salvato, che resta dopo la morte. Sul client lo conosce solo il proprietario. */
    public static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> register(
            String name, Supplier<T> initial, Codec<T> codec, StreamCodec<ByteBuf, T> streamCodec) {
        return TYPES.register(name, () -> AttachmentType.builder(initial)
                .serialize(codec)
                .copyOnDeath()
                .sync((owner, viewer) -> owner == viewer, streamCodec)
                .build());
    }

    /** Un dato che vive quanto l'entità e che conosce chiunque la veda. */
    public static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> registerVisible(
            String name, Supplier<T> initial, StreamCodec<ByteBuf, T> streamCodec) {
        return TYPES.register(name, () -> AttachmentType.builder(initial).sync(streamCodec).build());
    }

    /** Una copia, non salvata, di un dato che sta altrove. Sul client la conosce solo il proprietario. */
    public static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> registerCopy(
            String name, Supplier<T> initial, StreamCodec<ByteBuf, T> streamCodec) {
        return TYPES.register(name, () -> AttachmentType.builder(initial).sync((owner, viewer) -> owner == viewer, streamCodec).build());
    }

    /** Un dato che vive quanto l'entità e non si invia: serve solo a chi lo scrive. */
    public static <T> DeferredHolder<AttachmentType<?>, AttachmentType<T>> registerTransient(String name, Supplier<T> initial) {
        return TYPES.register(name, () -> AttachmentType.builder(initial).build());
    }
}
