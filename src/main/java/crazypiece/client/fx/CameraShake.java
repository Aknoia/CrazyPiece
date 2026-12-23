package crazypiece.client.fx;

import com.lowdragmc.photon.client.fx.FXEffectExecutor;
import com.lowdragmc.photon.client.fx.IEffectExecutor;
import com.lowdragmc.photon.client.fx.timeline.PhotonSignals;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

import java.util.ArrayList;
import java.util.List;

/**
 * Scuote la camera quando la timeline di un effetto manda il segnale {@value #SHAKE} sul canale {@value #CHANNEL}. Nei dati:
 * {@code force} in gradi, {@code ticks} di durata, {@code range} in blocchi oltre cui non si sente, {@code at} il nome
 * dell'oggetto da cui parte. Rispetta l'opzione di Minecraft sugli effetti di distorsione.
 */
public final class CameraShake {
    public static final String CHANNEL = "camera";
    public static final String SHAKE = "shake";
    private static final float MAX_DEGREES = 5;

    private static final List<Shake> SHAKES = new ArrayList<>();

    private CameraShake() {}

    private static final class Shake {
        private final float force;
        private final int ticks;
        private int age;

        private Shake(float force, int ticks) {
            this.force = force;
            this.ticks = ticks;
        }
    }

    public static void register(IEventBus gameBus) {
        PhotonSignals.register(CameraShake::onSignal);
        gameBus.addListener((ClientTickEvent.Post event) -> {
            if (!Minecraft.getInstance().isPaused()) SHAKES.removeIf(shake -> ++shake.age >= shake.ticks);
        });
        gameBus.addListener(CameraShake::turn);
    }

    private static void onSignal(@Nullable IEffectExecutor effect, String channel, String name, CompoundTag data, double time) {
        if (!CHANNEL.equals(channel) || !SHAKE.equals(name) || !(effect instanceof FXEffectExecutor executor)
                || executor.getRuntime() == null) return;
        for (var object : executor.getRuntime().getObjects().values()) {
            if (!data.getString("at").equals(object.getName())) continue;
            var at = object.getWorldPosition(new Vector3d());
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            float near = 1 - (float) camera.distanceTo(new Vec3(at.x, at.y, at.z)) / data.getFloat("range");
            if (near > 0) SHAKES.add(new Shake(data.getFloat("force") * near, data.getInt("ticks")));
            return;
        }
    }

    private static void turn(ViewportEvent.ComputeCameraAngles event) {
        if (SHAKES.isEmpty()) return;
        float force = 0;
        for (Shake shake : SHAKES) {
            force += shake.force * Math.max(1 - (shake.age + (float) event.getPartialTick()) / shake.ticks, 0);
        }
        force = Math.min(force, MAX_DEGREES) * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float time = (Minecraft.getInstance().player.tickCount + (float) event.getPartialTick()) * 2.6f;
        // Tre onde con ritmi diversi: insieme non si ripetono.
        event.setYaw(event.getYaw() + force * Mth.sin(time * 1.1f) * 0.7f);
        event.setPitch(event.getPitch() + force * Mth.sin(time * 1.7f + 1) * 0.7f);
        event.setRoll(event.getRoll() + force * Mth.sin(time * 0.9f + 2));
    }
}
