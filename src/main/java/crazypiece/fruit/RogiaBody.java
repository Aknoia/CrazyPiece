package crazypiece.fruit;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.EntityHitResult;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.combat.HitTrait;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.minecraft.server.level.ServerPlayer;

import java.util.Map;
import java.util.function.Predicate;
import java.util.WeakHashMap;

/**
 * Il corpo di un Rogia: i colpi lo attraversano, tranne quelli con Ambizione o agalmatolite. Come nel manga il potere si
 * spegne nell'acqua.
 */
public final class RogiaBody {
    private static final int TICKS_BETWEEN_EFFECTS = 6;

    private final DevilFruit fruit;
    private final FxCue passing;
    private final Predicate<DamageSource> beatenBy;
    private final Predicate<DamageSource> harmless;
    private final Predicate<LivingEntity> flesh;
    private final Map<ServerPlayer, Integer> lastEffect = new WeakHashMap<>();

    /**
     * @param passing  ciò che si vede quando un colpo passa
     * @param beatenBy ciò che vince su questo elemento, come la lava sul fuoco
     * @param harmless ciò che non lo tocca anche se nessun corpo colpisce, come le fiamme per il fuoco
     */
    public RogiaBody(DevilFruit fruit, FxCue passing, Predicate<DamageSource> beatenBy, Predicate<DamageSource> harmless) {
        this(fruit, passing, beatenBy, harmless, body -> false);
    }

    /** @param flesh quando il corpo smette di essere un elemento, come la sabbia bagnata */
    public RogiaBody(DevilFruit fruit, FxCue passing, Predicate<DamageSource> beatenBy, Predicate<DamageSource> harmless,
                     Predicate<LivingEntity> flesh) {
        this.flesh = flesh;
        this.fruit = fruit;
        this.passing = passing;
        this.beatenBy = beatenBy;
        this.harmless = harmless;
    }

    public void register(IEventBus gameBus) {
        gameBus.addListener((ProjectileImpactEvent event) -> {
            if (event.getRayTraceResult() instanceof EntityHitResult hit
                    && hit.getEntity() instanceof ServerPlayer player && isMadeOfIt(player)) {
                event.setCanceled(true);
                flicker(player);
            }
        });
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            if (event.getEntity() instanceof ServerPlayer player && isMadeOfIt(player) && passesThrough(event.getSource())) {
                event.setCanceled(true);
                if (event.getSource().getDirectEntity() != null) flicker(player);
            }
        });
    }

    public boolean isMadeOfIt(Entity entity) {
        return entity instanceof ServerPlayer player && DevilFruit.of(player) == fruit && DevilFruit.isActive(player) && !flesh.test(player);
    }

    private boolean passesThrough(DamageSource source) {
        if (beatenBy.test(source) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || HitTrait.reachesRogia(source)) return false;
        return source.getDirectEntity() != null || source.is(DamageTypeTags.IS_EXPLOSION) || harmless.test(source);
    }

    private void flicker(ServerPlayer player) {
        int now = player.server.getTickCount();
        Integer last = lastEffect.get(player);
        if (last != null && now - last < TICKS_BETWEEN_EFFECTS) return;
        lastEffect.put(player, now);
        Fx.burst(player.serverLevel(), passing, new FxAnchor.Body(player.getId()), null, 1);
    }
}
