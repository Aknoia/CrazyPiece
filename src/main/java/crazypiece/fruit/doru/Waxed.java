package crazypiece.fruit.doru;

import crazypiece.combat.Blows;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.combat.Heat;
import crazypiece.combat.Helpless;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffect;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.Tags;

import java.util.Map;

/** Una statua di cera: viva ma ferma. Abbastanza colpi rompono la cera, il fuoco e Galdino la sciolgono. */
public final class Waxed extends Helpless {
    private static final DeferredHolder<MobEffect, Waxed> EFFECT = define("waxed", Waxed::new);
    private static final float HOLDS = 24;
    /** Contro un giocatore dura un terzo, e poi per un po' non lo si può riprendere. */
    private static final int PLAYER_SHARE = 3;
    private static final int PLAYER_PAUSE = 80;
    private static final Map<LivingEntity, Float> CRACKS = PerBody.map();
    private static final Map<LivingEntity, Long> SAFE_UNTIL = PerBody.map();

    private Waxed() {
        super(0xF5F0DC);
    }

    static void register(IEventBus gameBus) {
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            LivingEntity victim = event.getEntity();
            if (!victim.hasEffect(EFFECT)) return;
            if (event.getSource().is(Heat.DAMAGE) || CRACKS.merge(victim, event.getNewDamage(), Float::sum) >= HOLDS) free(victim);
        });
        gameBus.addListener((EntityTickEvent.Post event) -> {
            if (event.getEntity() instanceof LivingEntity victim && !victim.level().isClientSide && victim.hasEffect(EFFECT)
                    && (victim.isOnFire() || Heat.isHot(Hits.level(victim), victim.getBoundingBox()))) free(victim);
        });
    }

    /** @return falso se non lo si può chiudere */
    static boolean cover(LivingEntity caster, LivingEntity victim, int ticks) {
        long now = victim.level().getGameTime();
        if (victim.getType().is(Tags.EntityTypes.BOSSES) || now < SAFE_UNTIL.getOrDefault(victim, 0L) || !Blows.canHold(caster, victim)) return false;
        int lasts = victim instanceof Player ? ticks / PLAYER_SHARE : ticks;
        CRACKS.remove(victim);
        if (!apply(victim, EFFECT, lasts, DoruFx.WAXED, Math.max(victim.getBbHeight() / 1.8f, victim.getBbWidth() / 1.2f))) return false;
        if (victim instanceof Player) SAFE_UNTIL.put(victim, now + lasts + PLAYER_PAUSE);
        return true;
    }

    static void free(LivingEntity victim) {
        if (victim.removeEffect(EFFECT)) Blows.burst(victim, DoruFx.MELT, null, 1);
    }

    /** Lo sa anche il client, di chiunque. Non si chiama solo {@code is}: vincerebbe quello di {@link Helpless}, che degli altri non sa nulla. */
    public static boolean isWaxed(Entity who) {
        return FxHolds.shows(who, FxSlot.STATUS, DoruFx.WAXED);
    }
}
