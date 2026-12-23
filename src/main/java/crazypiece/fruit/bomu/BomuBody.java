package crazypiece.fruit.bomu;

import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import net.neoforged.neoforge.event.level.ExplosionKnockbackEvent;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.tags.ItemTags;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import crazypiece.fruit.Toughness;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Wound;

import java.util.Map;

/** Il corpo di Mr. 5: nessuno scoppio lo tocca, e i suoi pugni scoppiano. Il fuoco lo brucia come chiunque. */
public final class BomuBody {
    private static final int TICKS_BETWEEN_PUNCHES = 20;
    private static final float FULL_BLOW = 0.85f;
    private static final Map<LivingEntity, Integer> LAST_PUNCH = PerBody.map();

    private BomuBody() {}

    public static void register(IEventBus gameBus) {
        new Toughness(DevilFruit.BOMU, (owner, source, amount) -> Wound.of(source) == Wound.BLAST ? 0 : 1, (owner, source) -> {}).register(gameBus);
        gameBus.addListener((ExplosionKnockbackEvent event) -> {
            if (event.getAffectedEntity() instanceof LivingEntity body && isBomb(body)) event.setKnockbackVelocity(Vec3.ZERO);
        });
        // Così Mr. 5 atterra Miss Monday, capitolo 111.
        gameBus.addListener((AttackEntityEvent event) -> {
            LivingEntity fighter = event.getEntity();
            if (fighter.level().isClientSide || !isBomb(fighter) || !(event.getTarget() instanceof LivingEntity victim)) return;
            boolean bare = fighter.getMainHandItem().isEmpty();
            if (Forms.of(fighter) == Form.BOMU_FISTS) {
                // Solo i colpi pieni scoppiano: battere a raffica non serve.
                if ((bare || fighter.getMainHandItem().is(ItemTags.SWORDS)) && event.getEntity().getAttackStrengthScale(0.5f) > FULL_BLOW) {
                    burstOn(fighter, victim, 1.8, 6, 0.7);
                }
                return;
            }
            if (!bare || fighter.tickCount - LAST_PUNCH.getOrDefault(fighter, -TICKS_BETWEEN_PUNCHES) < TICKS_BETWEEN_PUNCHES) return;
            LAST_PUNCH.put(fighter, fighter.tickCount);
            burstOn(fighter, victim, 1.5, 4, 0.5);
        });
        // Un colpo gli fa mollare la presa: è così che Zoro lo ferma.
        gameBus.addListener((LivingDamageEvent.Post event) -> {
            if (event.getSource().getEntity() != null) BomuMoves.letGo(event.getEntity());
        });
    }

    /** Un tick dopo, così il colpo dell'arma e lo scoppio contano tutti e due. */
    private static void burstOn(LivingEntity fighter, LivingEntity victim, double radius, float damage, double push) {
        Ongoing.start(age -> {
            BomuMoves.explode(fighter, Blows.centerOf(victim), radius, damage, push);
            return true;
        });
    }

    private static boolean isBomb(LivingEntity body) {
        return Toughness.has(body, DevilFruit.BOMU);
    }
}
