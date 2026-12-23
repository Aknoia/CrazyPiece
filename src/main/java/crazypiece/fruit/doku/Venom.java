package crazypiece.fruit.doku;

import net.minecraft.world.entity.decoration.ArmorStand;
import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * I veleni di Magellan nel corpo di qualcuno. Agiscono dopo un po' e si sommano: uno solo si cura con il latte, due insieme no. Il fuoco li
 * consuma.
 */
final class Venom {
    enum Kind { VIOLET, RED }

    private record Dose(LivingEntity owner, long from, long until) {}

    private static final int TICKS_BETWEEN = 20;
    private static final float DAMAGE = 2;
    private static final Map<LivingEntity, Map<Kind, Dose>> SICK = PerBody.map();

    private Venom() {}

    static void register(IEventBus gameBus) {
        gameBus.addListener((LivingEntityUseItemEvent.Finish event) -> {
            var doses = SICK.get(event.getEntity());
            if (event.getItem().is(Items.MILK_BUCKET) && doses != null && doses.size() == 1) SICK.remove(event.getEntity());
        });
    }

    static boolean isSick(LivingEntity body) {
        return SICK.containsKey(body);
    }

    static boolean isImmune(LivingEntity body) {
        return DevilFruit.of(body) == DevilFruit.DOKU && DevilFruit.isActive(body) || body instanceof ArmorStand
                || body instanceof Player player && player.getAbilities().invulnerable;
    }

    /** Una dose dello stesso tipo allunga quella che c'è, senza ricominciare l'attesa. */
    static void infect(LivingEntity owner, LivingEntity victim, Kind kind, int delay, int lasts) {
        if (isImmune(victim) || !victim.isAlive()) return;
        long now = victim.level().getGameTime();
        var doses = SICK.get(victim);
        boolean first = doses == null;
        if (first) SICK.put(victim, doses = new EnumMap<>(Kind.class));
        Dose before = doses.get(kind);
        doses.put(kind, new Dose(owner, before == null ? now + delay : before.from, now + delay + lasts));
        if (first) Ongoing.start(age -> work(victim, age));
    }

    private static boolean work(LivingEntity victim, int age) {
        var doses = SICK.get(victim);
        if (doses == null) return true;
        long now = victim.level().getGameTime();
        doses.values().removeIf(dose -> now >= dose.until);
        if (doses.isEmpty() || !victim.isAlive() || victim.isOnFire() || Heat.isHot(Hits.level(victim), victim.getBoundingBox())) {
            SICK.remove(victim);
            return true;
        }
        if (age % TICKS_BETWEEN != TICKS_BETWEEN - 1) return false;
        Blows.burst(victim, doses.containsKey(Kind.RED) ? DokuFx.RED_DRIP : DokuFx.DRIP, null, victim.getBbHeight() / 1.8f);
        for (Dose dose : List.copyOf(doses.values())) if (now >= dose.from) hurt(dose.owner, victim, DAMAGE);
        return false;
    }

    /** Fra compagni di squadra Minecraft fermerebbe il colpo, ma questo veleno non li distingue. */
    static void hurt(LivingEntity owner, LivingEntity victim, float damage) {
        victim.invulnerableTime = 0;
        victim.hurt(victim.level().damageSources().source(DokuMoves.DAMAGE, victim.isAlliedTo(owner) ? null : owner), damage);
    }
}
