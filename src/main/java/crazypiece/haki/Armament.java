package crazypiece.haki;

import crazypiece.CrazyPiece;
import crazypiece.combat.HitTrait;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.move.Aim;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * L'Ambizione dell'Armatura: chi è rivestito colpisce più forte e para meglio. Se si scontrano due Ambizioni vince la volontà
 * più forte, e l'altra riduce soltanto.
 */
final class Armament {
    private static final ResourceKey<DamageType> EMISSION =
            ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("haki_emission"));
    /** Supera corazze e scudi, perché distrugge da dentro. */
    static final ResourceKey<DamageType> INTERNAL =
            ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("haki_internal"));

    private static final float COAT_BONUS = 0.3f;
    /** In più a ogni colpo di Ambizione, finché la distruzione interna è accesa. */
    private static final float INTERNAL_BONUS = 0.3f;
    private static final float KING_BONUS = 0.5f;
    private static final float GUARD = 0.5f;
    private static final float LOSING_GUARD = 0.8f;
    private static final double STRIKE_COST = 2;
    private static final int RECENTLY_HIT = 10;

    private static final double INTERNAL_COST = 6;
    private static final int TICKS_BETWEEN_INTERNAL = 20;
    /** Quando l'Ambizione di ognuno è entrata in qualcuno l'ultima volta. */
    private static final Map<LivingEntity, Long> LAST_INTERNAL = new WeakHashMap<>();

    private Armament() {}

    /** Va dopo chi può annullare il colpo: un corpo di fuoco che si lascia attraversare, una schivata. */
    static void strike(LivingIncomingDamageEvent event) {
        DamageSource source = event.getSource();
        LivingEntity victim = event.getEntity();
        if (source.getDirectEntity() == null || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;

        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        // La distruzione interna segue un colpo che ha già avuto i suoi bonus: contarli due volte la gonfierebbe.
        boolean melee = Hits.isMelee(source) && !source.is(INTERNAL);
        boolean coated = melee && Haki.isActive(attacker, HakiType.ARMAMENT);
        boolean internal = coated && Haki.isInternal(attacker);
        boolean king = melee && Haki.isActive(attacker, HakiType.CONQUEROR);
        boolean guarded = Haki.isActive(victim, HakiType.ARMAMENT);
        if (!coated && !king && !guarded) return;

        boolean haki = coated || king || HitTrait.HAKI.isIn(source);
        boolean attackerWins = haki && Haki.strength(attacker) > Haki.strength(victim);
        float factor = guarded ? attackerWins ? LOSING_GUARD : GUARD : 1;
        if (!guarded || attackerWins) factor *= 1 + (coated ? COAT_BONUS + (internal ? INTERNAL_BONUS : 0) : 0) + (king ? KING_BONUS : 0);
        float raw = event.getAmount();
        event.setAmount(raw * factor);

        // Chi è appena stato colpito non sente il colpo dopo: non deve costare niente a nessuno.
        if (victim.invulnerableTime > RECENTLY_HIT && !source.is(DamageTypeTags.BYPASSES_COOLDOWN)) return;
        boolean clash = king && Haki.isActive(victim, HakiType.CONQUEROR);
        Vec3 contact = contact(source, victim);
        Fx.burst(Hits.level(victim), clash ? HakiFx.KING_CLASH : HakiFx.IMPACT, new FxAnchor.Point(contact, 0, 0),
                contact.add(victim.getBoundingBox().getCenter().subtract(contact).normalize()), clash ? 0.35f : 1);
        if (coated) {
            if (internal && !source.is(EMISSION)) destroyInside(attacker, victim);
            Haki.drain(attacker, STRIKE_COST);
        }
        if (guarded) Haki.drain(victim, 1 + raw / 4);
    }

    private static Vec3 contact(DamageSource source, LivingEntity victim) {
        AABB box = victim.getBoundingBox();
        Vec3 from = source.getDirectEntity().getEyePosition();
        Vec3 chest = box.getCenter().add(0, box.getYsize() * 0.2, 0);
        return box.clip(from, chest).orElse(chest);
    }

    /** L'onda che parte dal palmo e colpisce senza toccare. Hyogoro la mostra a Rufy nel capitolo 939. */
    static void emit(LivingEntity caster, float charge) {
        float force = 0.5f + charge / 2;
        Vec3 from = caster.getEyePosition();
        Vec3 to = Aim.end(caster, from, 4 + 8 * charge);
        Vec3 look = Aim.look(caster);
        int flight = HakiFx.EMISSION.travelTicks();
        double width = 0.8 + 0.8 * charge;
        float damage = 9 * force * power(caster);
        Fx.burst(Hits.level(caster), HakiFx.EMISSION, new FxAnchor.Body(caster.getId()), to, force);
        Set<LivingEntity> alreadyHit = new HashSet<>();
        Ongoing.start(age -> {
            Vec3 start = from.lerp(to, (double) age / flight);
            Vec3 end = from.lerp(to, (double) (age + 1) / flight);
            for (LivingEntity victim : Hits.targets(caster, new AABB(start, end).inflate(width))) {
                AABB reach = victim.getBoundingBox().inflate(width);
                if (!reach.contains(start) && reach.clip(start, end).isEmpty() || !alreadyHit.add(victim)) continue;
                hurt(caster, victim, EMISSION, damage);
                Hits.push(victim, look.scale(2.2 * force).add(0, 0.35 * force, 0));
            }
            return age + 1 >= flight;
        });
    }

    /** Dopo il colpo l'Ambizione scorre dentro chi è stato toccato e lo rompe dall'interno, capitolo 947. */
    private static void destroyInside(LivingEntity caster, LivingEntity victim) {
        long now = caster.level().getGameTime();
        Long last = LAST_INTERNAL.get(caster);
        if (last != null && now - last < TICKS_BETWEEN_INTERNAL) return;
        LAST_INTERNAL.put(caster, now);
        Haki.drain(caster, INTERNAL_COST);
        Fx.burst(Hits.level(caster), HakiFx.INTERNAL, new FxAnchor.Point(caster.getEyePosition(), 0, 0),
                victim.getBoundingBox().getCenter(), 1);
        Ongoing.start(age -> {
            if (!victim.isAlive() || !caster.isAlive() || victim.level() != caster.level()) return true;
            if (age < HakiFx.INTERNAL_DELAY) return false;
            hurt(caster, victim, INTERNAL, 5 * power(caster));
            Hits.push(victim, victim.position().subtract(caster.position()).normalize().scale(0.6).add(0, 0.2, 0));
            return true;
        });
    }

    private static void hurt(LivingEntity caster, LivingEntity victim, ResourceKey<DamageType> type, float damage) {
        victim.invulnerableTime = 0;
        victim.hurt(victim.level().damageSources().source(type, caster), damage);
    }

    /** Da 1 a 2 con la forza della volontà. */
    private static float power(LivingEntity caster) {
        return 1 + (float) Math.min(Haki.strength(caster), 100) / 100;
    }
}
