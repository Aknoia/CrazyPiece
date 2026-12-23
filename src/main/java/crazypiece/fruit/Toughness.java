package crazypiece.fruit;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import crazypiece.combat.HitTrait;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.server.level.ServerPlayer;
import crazypiece.combat.Wound;

import java.util.function.BiConsumer;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Quanta parte di un colpo passa in un corpo. Che cosa succede dopo resta del frutto: Sube devia, Supa scopre chi colpisce,
 * Bara si divide.
 *
 * @param law   la parte che passa, da 0 a 1
 * @param shrug che cosa fa il corpo quando non sente niente
 */
public record Toughness(DevilFruit fruit, Law law, BiConsumer<ServerPlayer, DamageSource> shrug) {
    private static final int TICKS_BETWEEN_SHRUGS = 6;

    @FunctionalInterface
    public interface Law {
        float passing(ServerPlayer owner, DamageSource source, float amount);
    }

    /** La regola più comune: una parte per ogni natura, chi non c'è passa intero, e Ambizione e agalmatolite vincono sempre. */
    public static Law of(Map<Wound, Float> passing) {
        return (owner, source, amount) -> HitTrait.reachesRogia(source) ? 1 : passing.getOrDefault(Wound.of(source), 1f);
    }

    public void register(IEventBus gameBus) {
        Map<ServerPlayer, Integer> lastShrug = new WeakHashMap<>();
        // Prima dell'Armatura, che ascolta per ultima e deve contare il suo bonus sul danno giusto.
        gameBus.addListener((LivingIncomingDamageEvent event) -> {
            DamageSource source = event.getSource();
            if (!(event.getEntity() instanceof ServerPlayer owner) || !isOf(owner) || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                    || source.is(DamageTypeTags.IS_FALL) || source.is(DamageTypes.FLY_INTO_WALL)) return;
            float passing = law.passing(owner, source, event.getAmount());
            if (passing >= 1) return;
            if (passing > 0) event.setAmount(event.getAmount() * passing);
            else event.setCanceled(true);
            int now = owner.server.getTickCount();
            Integer last = lastShrug.get(owner);
            if (last != null && now - last < TICKS_BETWEEN_SHRUGS) return;
            lastShrug.put(owner, now);
            shrug.accept(owner, source);
        });
    }

    private boolean isOf(ServerPlayer owner) {
        return has(owner, fruit);
    }

    /** Vero se è lui ad avere quel frutto, e il mare non lo spegne. */
    public static boolean has(LivingEntity owner, DevilFruit fruit) {
        return DevilFruit.of(owner) == fruit && DevilFruit.isActive(owner);
    }
}
