package crazypiece.combat;

import crazypiece.CrazyPiece;
import crazypiece.fx.Fx;
import crazypiece.fx.FxCue;
import crazypiece.fx.FxPhase;
import crazypiece.fx.FxSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Creeper;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

/**
 * Uno stato che toglie ogni azione: niente passi, colpi o mosse. Se ne ha uno alla volta, il nuovo sostituisce il vecchio, così
 * lo slot STATUS ha un solo padrone. Il corpo fermo lo ottiene {@link crazypiece.mixin.LivingEntityMixin}.
 */
public abstract class Helpless extends MobEffect {
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(Registries.MOB_EFFECT, CrazyPiece.ID);

    protected Helpless(int color) {
        super(MobEffectCategory.HARMFUL, color);
    }

    protected static <T extends Helpless> DeferredHolder<MobEffect, T> define(String name, Supplier<T> state) {
        return EFFECTS.register(name, state);
    }

    public static void register(IEventBus modBus, IEventBus gameBus) {
        EFFECTS.register(modBus);
        gameBus.addListener((MobEffectEvent.Expired event) -> end(event));
        gameBus.addListener((MobEffectEvent.Remove event) -> end(event));
        stop(gameBus, AttackEntityEvent.class);
        stop(gameBus, PlayerInteractEvent.EntityInteract.class);
        stop(gameBus, PlayerInteractEvent.EntityInteractSpecific.class);
        stop(gameBus, PlayerInteractEvent.RightClickItem.class);
        stop(gameBus, PlayerInteractEvent.RightClickBlock.class);
        stop(gameBus, PlayerInteractEvent.LeftClickBlock.class);
    }

    private static <E extends PlayerEvent & ICancellableEvent> void stop(IEventBus gameBus, Class<E> action) {
        gameBus.addListener(action, event -> {
            if (is(event.getEntity())) event.setCanceled(true);
        });
    }

    /** Sul client si sa solo di sé stessi; degli altri si vede l'effetto. */
    public static boolean is(LivingEntity who) {
        for (MobEffectInstance active : who.getActiveEffects()) {
            if (active.getEffect().value() instanceof Helpless) return true;
        }
        return false;
    }

    /**
     * @param look  ciò che si vede finché dura
     * @param power quanto è grande ciò che si vede
     * @return falso se la vittima ne è immune
     */
    protected static boolean apply(LivingEntity victim, DeferredHolder<MobEffect, ? extends Helpless> state, int ticks, FxCue look, float power) {
        var instance = new MobEffectInstance(state, ticks, 0, false, false, false);
        if (!victim.canBeAffected(instance)) return false;
        victim.getActiveEffects().stream().map(MobEffectInstance::getEffect)
                .filter(active -> active.value() instanceof Helpless && !active.is(state)).toList().forEach(victim::removeEffect);
        if (!victim.addEffect(instance)) return false;
        victim.stopUsingItem();
        if (victim instanceof Creeper creeper) creeper.setSwellDir(-1);
        Fx.hold(victim, FxSlot.STATUS, look, FxPhase.LOOP, power);
        return true;
    }

    private static void end(MobEffectEvent event) {
        var ended = event.getEffectInstance();
        if (ended != null && ended.getEffect().value() instanceof Helpless && !event.getEntity().level().isClientSide) {
            Fx.release(event.getEntity(), FxSlot.STATUS);
        }
    }
}
