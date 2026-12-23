package crazypiece.data;

import com.mojang.serialization.Codec;
import crazypiece.CrazyPiece;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.IOUtilities;

import java.util.function.Supplier;

/**
 * Un dato del mondo, nel salvataggio dell'Overworld: si legge anche per chi è uscito. Non confonderlo con {@link SavedData},
 * che è del giocatore. Il valore è immutabile, quindi l'unico modo di cambiarlo è {@link #set}.
 */
public final class WorldData<T> {
    private final String name;
    private final Codec<T> codec;
    private final net.minecraft.world.level.saveddata.SavedData.Factory<Stored> factory;

    private WorldData(String name, Supplier<T> initial, Codec<T> codec) {
        this.name = CrazyPiece.ID + "_" + name;
        this.codec = codec;
        this.factory = new net.minecraft.world.level.saveddata.SavedData.Factory<>(() -> new Stored(initial.get()),
                (tag, registries) -> new Stored(codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), tag.get("value"))
                        .getOrThrow(message -> new IllegalStateException(this.name + ": " + message))));
    }

    public static <T> WorldData<T> define(String name, Supplier<T> initial, Codec<T> codec) {
        return new WorldData<>(name, initial, codec);
    }

    public T get(MinecraftServer server) {
        return stored(server).value;
    }

    public void set(MinecraftServer server, T value) {
        Stored stored = stored(server);
        stored.value = value;
        stored.setDirty();
    }

    /** Torna solo quando i dati del mondo sono sul disco. */
    public static void flush(MinecraftServer server) {
        server.overworld().getDataStorage().save();
        // save mette in coda e basta: senza questa attesa il file può essere ancora quello vecchio.
        IOUtilities.waitUntilIOWorkerComplete();
    }

    private Stored stored(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(factory, name);
    }

    private final class Stored extends net.minecraft.world.level.saveddata.SavedData {
        private T value;

        private Stored(T value) {
            this.value = value;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.put("value", codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value).getOrThrow());
            return tag;
        }
    }
}