package crazypiece.fruit.hie;

import crazypiece.CrazyPiece;
import crazypiece.combat.Heat;
import crazypiece.combat.Helpless;
import crazypiece.combat.Hits;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Chi è chiuso nel ghiaccio è vivo ma fermo. Un colpo forte rompe il ghiaccio e fa molto più male; il fuoco lo libera e basta.
 * Nel manga la statua in frantumi vuol dire morte: qui sarebbe certa al primo tocco, quindi è una differenza voluta.
 */
public final class Frozen extends Helpless {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("hie_ice"));

    private static final DeferredHolder<MobEffect, Frozen> EFFECT = define("frozen", Frozen::new);
    private static final float STRONG_BLOW = 6;
    private static final float SHATTER_POWER = 2;
    /** Contro un giocatore dura un terzo, e poi per un po' non lo si può ricongelare: stare fermi a lungo non è un gioco. */
    private static final int PLAYER_SHARE = 3;
    private static final int PLAYER_PAUSE = 80;
    private static final Map<Player, Long> SAFE_UNTIL = new WeakHashMap<>();

    private Frozen() {
        super(0xA9DDF0);
    }

    static void register(IEventBus gameBus) {
        gameBus.addListener(EventPriority.LOWEST, (LivingIncomingDamageEvent event) -> {
            LivingEntity victim = event.getEntity();
            if (!victim.hasEffect(EFFECT)) return;
            if (event.getSource().is(Heat.DAMAGE)) {
                victim.removeEffect(EFFECT);
                Fx.burst(Hits.level(victim), HieFx.STEAM, new FxAnchor.Point(victim.getBoundingBox().getCenter(), 0, 0), null, size(victim));
            } else if (event.getSource().getEntity() != null && event.getAmount() >= STRONG_BLOW) {
                victim.removeEffect(EFFECT);
                event.setAmount(event.getAmount() * SHATTER_POWER);
                Fx.burst(Hits.level(victim), HieFx.SHATTER, new FxAnchor.Point(victim.getBoundingBox().getCenter(), 0, 0), null, size(victim));
            }
        });
    }

    /** Il ritmo dei colpi lo decide la mossa, non l'immunità temporanea di chi è appena stato colpito. */
    static boolean hurt(LivingEntity caster, LivingEntity victim, float damage) {
        victim.invulnerableTime = 0;
        return victim.hurt(victim.level().damageSources().source(DAMAGE, caster), damage);
    }

    /**
     * Ferisce e congela. Se il colpo non tocca, perché il corpo è di un altro elemento o c'è uno scudo, non congela neanche.
     *
     * @param ticks quanto dura contro una creatura
     * @param look  {@link HieFx#FROZEN} o {@link HieFx#FROZEN_BALL}
     */
    static void freeze(LivingEntity caster, LivingEntity victim, float damage, int ticks, FxCue look) {
        if (!hurt(caster, victim, damage) || !victim.isAlive() || victim.getType().is(Tags.EntityTypes.BOSSES)) return;
        if (!(victim instanceof Player player)) {
            apply(victim, EFFECT, ticks, look, size(victim));
            return;
        }
        long now = player.level().getGameTime();
        if (now < SAFE_UNTIL.getOrDefault(player, 0L)) return;
        int shorter = ticks / PLAYER_SHARE;
        if (apply(player, EFFECT, shorter, look, size(player))) SAFE_UNTIL.put(player, now + shorter + PLAYER_PAUSE);
    }

    /** Lo sa anche il client, di chiunque. */
    public static boolean isFrozen(Entity who) {
        return FxHolds.shows(who, FxSlot.STATUS, HieFx.FROZEN) || FxHolds.shows(who, FxSlot.STATUS, HieFx.FROZEN_BALL);
    }

    /** 1 per una persona. */
    private static float size(LivingEntity victim) {
        return Math.max(victim.getBbHeight() / 1.8f, victim.getBbWidth() / 1.2f);
    }
}
