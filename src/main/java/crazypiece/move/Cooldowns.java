package crazypiece.move;

import com.mojang.serialization.Codec;
import crazypiece.data.SavedData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.HashMap;
import java.util.Map;

/**
 * Quando ogni mossa torna pronta. Si salva, quindi uscire e rientrare non azzera le ricariche.
 *
 * @param readyAt dal nome della mossa al tempo del mondo, uguale in tutte le dimensioni
 */
public record Cooldowns(Map<String, Long> readyAt) {
    private static final Codec<Cooldowns> CODEC =
            Codec.unboundedMap(Codec.STRING, Codec.LONG).xmap(Cooldowns::new, Cooldowns::readyAt);
    private static final StreamCodec<ByteBuf, Cooldowns> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, String, Long, Map<String, Long>>map(
                    HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_LONG).map(Cooldowns::new, Cooldowns::readyAt);

    private static final DeferredHolder<AttachmentType<?>, AttachmentType<Cooldowns>> TYPE =
            SavedData.register("cooldowns", () -> new Cooldowns(Map.of()), CODEC, STREAM_CODEC);

    public Cooldowns {
        readyAt = Map.copyOf(readyAt);
    }

    static void load() {}

    /** Tick che mancano per riusare la mossa; 0 se è pronta. */
    public static int left(LivingEntity owner, Move move) {
        long ready = owner.getExistingData(TYPE).map(cooldowns -> cooldowns.readyAt.getOrDefault(move.name(), 0L)).orElse(0L);
        return (int) Mth.clamp(ready - owner.level().getGameTime(), 0, move.cooldown());
    }

    static void start(LivingEntity owner, Move move) {
        long now = owner.level().getGameTime();
        var changed = new HashMap<>(owner.getData(TYPE).readyAt);
        changed.values().removeIf(ready -> ready <= now);
        changed.put(move.name(), now + move.cooldown());
        owner.setData(TYPE, new Cooldowns(changed));
    }
}
