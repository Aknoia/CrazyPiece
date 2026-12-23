package crazypiece.fx;

import crazypiece.CrazyPiece;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * Gli effetti continui accesi su un corpo. Il server è l'unico a cambiarli; NeoForge li invia a chi vede quel
 * corpo, anche a chi arriva dopo. Non si salvano: un effetto non sopravvive all'uscita.
 */
public record FxHolds(Map<FxSlot, FxHold> active) {
    private static final FxHolds NONE = new FxHolds(Map.of());

    private static final StreamCodec<ByteBuf, FxHolds> STREAM_CODEC =
            ByteBufCodecs.<ByteBuf, FxSlot, FxHold, Map<FxSlot, FxHold>>map(
                    HashMap::new, FxSlot.STREAM_CODEC, FxHold.STREAM_CODEC).map(FxHolds::new, FxHolds::active);

    private static final DeferredRegister<AttachmentType<?>> TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, CrazyPiece.ID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<FxHolds>> TYPE =
            TYPES.register("fx_holds", () -> AttachmentType.builder(() -> NONE).sync(STREAM_CODEC).build());

    public FxHolds {
        active = Map.copyOf(active);
    }

    public static void register(IEventBus modBus) {
        TYPES.register(modBus);
    }

    /** Vero se quell'effetto è acceso su quel corpo. Lo sa anche il client. */
    public static boolean shows(Entity owner, FxSlot slot, FxCue cue) {
        FxHold hold = owner.getExistingData(TYPE).map(holds -> holds.active.get(slot)).orElse(null);
        return hold != null && hold.cue().equals(cue.id());
    }

    /** Una copia con lo slot cambiato; {@code null} lo svuota. */
    FxHolds with(FxSlot slot, @Nullable FxHold hold) {
        var changed = new HashMap<>(active);
        if (hold == null) changed.remove(slot);
        else changed.put(slot, hold);
        return new FxHolds(changed);
    }
}
