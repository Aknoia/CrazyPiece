package crazypiece.combat;

import crazypiece.haki.HakiFx;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

/** Chi ha perso i sensi. Un colpo lo risveglia: altrimenti in Minecraft svenire vorrebbe dire morire. */
public final class Unconscious extends Helpless {
    private static final DeferredHolder<MobEffect, Unconscious> EFFECT = define("unconscious", Unconscious::new);

    private Unconscious() {
        super(0x1A1020);
    }

    public static void register(IEventBus gameBus) {
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            if (event.getSource().getEntity() != null && is(event.getEntity())) event.getEntity().removeEffect(EFFECT);
        });
    }

    /** Sul client si sa solo di sé stessi; degli altri si vede l'effetto. */
    public static boolean is(LivingEntity who) {
        return who.hasEffect(EFFECT);
    }

    public static void knockOut(LivingEntity victim, int ticks) {
        apply(victim, EFFECT, ticks, HakiFx.UNCONSCIOUS, 1);
    }
}
