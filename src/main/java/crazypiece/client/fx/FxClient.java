package crazypiece.client.fx;

import com.lowdragmc.photon.client.fx.EntityEffectExecutor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.fx.FXHelper;
import com.mojang.logging.LogUtils;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxBurst;
import crazypiece.fx.FxCue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.HashSet;
import java.util.Set;

/** Avvia una volta un effetto, su un corpo o in un punto del mondo. */
public final class FxClient {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Set<ResourceLocation> MISSING = new HashSet<>();

    private FxClient() {}

    /** Tiene pronti gli effetti: il primo lancio non blocca il gioco per compilare gli shader. */
    public static void preload(FxCue... cues) {
        for (FxCue cue : cues) FXHelper.keepPreloaded(cue.id());
    }

    public static void play(FxBurst burst) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        switch (burst.anchor()) {
            case FxAnchor.Body(int entityId, float lift) -> {
                Entity entity = level.getEntity(entityId);
                if (entity != null) playOnBody(burst, level, entity, lift);
            }
            case FxAnchor.Ground(int entityId) -> {
                Entity entity = level.getEntity(entityId);
                if (entity == null) return;
                animate(burst, entity);
                playInWorld(burst, level, entity, entity.position(), Vec3.directionFromRotation(0, entity.getYRot()));
            }
            case FxAnchor.Point point -> {
                Vec3 direction = burst.target().map(target -> target.subtract(point.pos()))
                        .orElseGet(() -> Vec3.directionFromRotation(point.xRot(), point.yRot()));
                playInWorld(burst, level, null, point.pos(), direction);
            }
        }
    }

    private static void playOnBody(FxBurst burst, ClientLevel level, Entity entity, float lift) {
        animate(burst, entity);
        if (burst.target().isPresent()) {
            Vec3 origin = entity.getEyePosition().add(0, lift, 0);
            playInWorld(burst, level, entity, origin, burst.target().get().subtract(origin));
            return;
        }
        FX fx = load(burst.cue());
        if (fx == null) return;
        var executor = new EntityEffectExecutor(fx, level, entity, EntityEffectExecutor.AutoRotate.LOOK);
        executor.setScale(burst.power(), burst.power(), burst.power());
        executor.setAllowMulti(true);
        executor.start();
    }

    private static void animate(FxBurst burst, Entity entity) {
        if (entity instanceof AbstractClientPlayer player) FxAnimations.play(player, burst.cue());
    }

    private static void playInWorld(FxBurst burst, ClientLevel level, @Nullable Entity owner, Vec3 origin, Vec3 direction) {
        FX fx = load(burst.cue());
        if (fx == null) return;
        var executor = new WorldFxExecutor(fx, level, owner, origin, direction, burst.travelTicks());
        executor.setScale(burst.power(), burst.power(), burst.power());
        executor.start();
    }

    /** Senza file .fx la mossa funziona lo stesso, e il log lo dice una volta sola. */
    static @Nullable FX load(ResourceLocation cue) {
        FX fx = FXHelper.getFX(cue);
        if (fx == null && MISSING.add(cue)) {
            LOGGER.error("Missing effect file {}", FXHelper.fileLocation(cue));
        }
        return fx;
    }
}
