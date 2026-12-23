package crazypiece.client.fx;

import com.lowdragmc.photon.client.fx.EntityEffectExecutor;
import com.zigythebird.playeranimcore.animation.RawAnimation;
import crazypiece.fx.FxHold;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

/** A ogni tick allinea gli effetti continui che si vedono allo stato deciso dal server. */
public final class FxHoldView {
    private static final Map<LivingEntity, Map<FxSlot, Playing>> PLAYING = new IdentityHashMap<>();

    private FxHoldView() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((ClientTickEvent.Post event) -> tick(Minecraft.getInstance().level));
    }

    private static void tick(@Nullable ClientLevel level) {
        // Chi è uscito dalla vista porta con sé i propri effetti: Photon li chiude insieme all'entità.
        PLAYING.keySet().removeIf(owner -> owner.isRemoved() || owner.level() != level);
        if (level == null) return;
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof LivingEntity owner)) continue;
            Map<FxSlot, FxHold> wanted = owner.getExistingData(FxHolds.TYPE).map(FxHolds::active).orElse(Map.of());
            Map<FxSlot, Playing> playing = PLAYING.get(owner);
            if (wanted.isEmpty() && playing == null) continue;
            if (playing == null) PLAYING.put(owner, playing = new EnumMap<>(FxSlot.class));
            for (FxSlot slot : FxSlot.values()) {
                align(owner, playing, slot, wanted.get(slot));
            }
            if (playing.isEmpty()) PLAYING.remove(owner);
            // Chi carica una mossa guarda dove mira: così l'effetto resta attaccato al braccio.
            if (wanted.containsKey(FxSlot.MOVE)) owner.yBodyRot = owner.yHeadRot;
        }
    }

    private static void align(LivingEntity owner, Map<FxSlot, Playing> playing, FxSlot slot, @Nullable FxHold wanted) {
        Playing current = playing.get(slot);
        if (current != null && (wanted == null || current.isStale(wanted))) {
            current.release(owner);
            playing.remove(slot);
            current = null;
        }
        if (wanted == null) return;
        if (current == null) {
            playing.put(slot, Playing.start(owner, wanted));
        } else if (current.hold.phase() != wanted.phase()) {
            playing.put(slot, current.moveTo(wanted));
        } else {
            current.keepPose(owner);
        }
    }

    /** @param executor nullo se manca il file .fx: l'animazione parte lo stesso */
    private record Playing(FxHold hold, @Nullable EntityEffectExecutor executor, @Nullable RawAnimation animation) {
        static Playing start(LivingEntity owner, FxHold hold) {
            return new Playing(hold, startEffect(owner, hold),
                    owner instanceof AbstractClientPlayer player ? FxAnimations.hold(player, hold.cue(), hold.phase()) : null);
        }

        private static @Nullable EntityEffectExecutor startEffect(LivingEntity owner, FxHold hold) {
            var fx = FxClient.load(hold.cue());
            if (fx == null) return null;
            var executor = new EntityEffectExecutor(fx, owner.level(), owner,
                    hold.upright() ? EntityEffectExecutor.AutoRotate.NONE : EntityEffectExecutor.AutoRotate.LOOK);
            executor.setScale(hold.power(), hold.power(), hold.power());
            executor.setAllowMulti(true);
            executor.setStartSection(hold.phase().section());
            executor.start();
            return executor;
        }

        /** Altro effetto, altra potenza, ritorno alla carica, oppure grafica buttata via da un ricaricamento delle risorse. */
        boolean isStale(FxHold wanted) {
            return !hold.cue().equals(wanted.cue()) || hold.power() != wanted.power()
                    || wanted.phase().compareTo(hold.phase()) < 0
                    || executor != null && (executor.getRuntime() == null || !executor.getRuntime().isValid());
        }

        Playing moveTo(FxHold wanted) {
            String section = wanted.phase().section();
            if (executor != null && !section.equals(executor.getRuntime().sections().current())) {
                executor.getRuntime().sections().jumpTo(section);
            }
            // L'animazione passa da sola dalla carica al ciclo.
            return new Playing(wanted, executor, animation);
        }

        /** Un gesto breve, come un colpo che scivola via, sostituisce la posa: finito quello, si torna a tenerla. */
        void keepPose(LivingEntity owner) {
            if (animation != null && owner instanceof AbstractClientPlayer player) FxAnimations.resume(player, animation);
        }

        void release(LivingEntity owner) {
            if (executor != null && executor.getRuntime() != null) executor.getRuntime().destroy(false);
            if (animation != null && owner instanceof AbstractClientPlayer player) FxAnimations.stop(player, animation);
        }
    }
}
