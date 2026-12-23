package crazypiece.client;

import net.minecraft.client.Camera;
import com.mojang.blaze3d.shaders.FogShape;
import crazypiece.combat.Haze;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.event.ViewportEvent;

/** La nebbia di {@link Haze}, solo negli occhi di chi ce l'ha. */
public final class HazeView {
    private static final float SEES = 7;
    /** Quanto impiega a chiudersi e a riaprirsi. */
    private static final float TICKS = 12;
    private static float thick;
    private static int color;
    private static long last;

    private HazeView() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((ViewportEvent.RenderFog event) -> {
            if (update(event.getCamera()) <= 0) return;
            event.setNearPlaneDistance(Mth.lerp(thick, event.getNearPlaneDistance(), 1));
            event.setFarPlaneDistance(Mth.lerp(thick, Math.min(event.getFarPlaneDistance(), 48), SEES));
            event.setFogShape(FogShape.SPHERE);
            event.setCanceled(true);
        });
        gameBus.addListener((ViewportEvent.ComputeFogColor event) -> {
            if (thick <= 0) return;
            // Di notte la neve non brilla.
            float light = 0.25f + 0.75f * Minecraft.getInstance().level.getSkyDarken(1);
            event.setRed(Mth.lerp(thick, event.getRed(), (color >> 16 & 255) / 255f * light));
            event.setGreen(Mth.lerp(thick, event.getGreen(), (color >> 8 & 255) / 255f * light));
            event.setBlue(Mth.lerp(thick, event.getBlue(), (color & 255) / 255f * light));
        });
    }

    private static float update(Camera camera) {
        long now = System.nanoTime();
        float step = Math.min((now - last) / 5e7f, 2) / TICKS;
        last = now;
        MobEffectInstance haze = camera.getEntity() instanceof LivingEntity eyes ? Haze.of(eyes) : null;
        if (haze != null) color = haze.getEffect().value().getColor();
        thick = Mth.clamp(thick + (haze == null ? -step : step), 0, 1);
        return thick;
    }
}
