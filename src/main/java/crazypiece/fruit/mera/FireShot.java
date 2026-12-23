package crazypiece.fruit.mera;

import net.minecraft.world.phys.AABB;
import crazypiece.combat.Breath;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.combat.Ongoing;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.Set;

/** Fuoco che vola dritto al passo con il suo effetto: brucia chi attraversa ed esplode in fondo. */
final class FireShot implements Ongoing.Effect {
    /**
     * @param radius      quanto è largo in volo
     * @param damage      a chi attraversa
     * @param blastRadius dell'esplosione finale, 0 se non esplode
     * @param blastDamage a chi è nell'esplosione e non è già stato colpito
     * @param push        spinta: in avanti per chi è attraversato, verso l'esterno per chi è nell'esplosione
     */
    record Force(double radius, float damage, double blastRadius, float blastDamage, float burnSeconds, double push) {
        Force times(float power) {
            return new Force(radius * power, damage * power, blastRadius * power, blastDamage * power, burnSeconds,
                    push * power);
        }
    }

    private final LivingEntity caster;
    private final Vec3 from;
    private final Vec3 to;
    private final int travelTicks;
    private final Force force;
    private final Set<LivingEntity> alreadyHit = new HashSet<>();

    FireShot(LivingEntity caster, Vec3 from, Vec3 to, int travelTicks, Force force) {
        this.caster = caster;
        this.from = from;
        this.to = to;
        this.travelTicks = travelTicks;
        this.force = force;
    }

    @Override
    public boolean tick(int age) {
        Vec3 start = from.lerp(to, (double) age / travelTicks);
        Vec3 end = from.lerp(to, (double) (age + 1) / travelTicks);
        if (Breath.isMissing(Hits.level(caster), AABB.ofSize(end, 0.1, 0.1, 0.1))) return true;
        Heat.spread(Hits.level(caster), new AABB(start, end).inflate(force.radius));
        for (LivingEntity victim : Hits.targets(caster, new AABB(start, end).inflate(force.radius))) {
            AABB reach = victim.getBoundingBox().inflate(force.radius);
            if (reach.contains(start) || reach.clip(start, end).isPresent()) hit(victim, force.damage, to.subtract(from));
        }
        if (age + 1 < travelTicks) return false;

        if (force.blastRadius > 0) {
            AABB area = AABB.ofSize(to, 0, 0, 0).inflate(force.blastRadius);
            Heat.spread(Hits.level(caster), area);
            for (LivingEntity victim : Hits.targets(caster, area)) {
                if (victim.getBoundingBox().distanceToSqr(to) <= force.blastRadius * force.blastRadius) {
                    hit(victim, force.blastDamage, victim.getBoundingBox().getCenter().subtract(to));
                }
            }
        }
        return true;
    }

    private void hit(LivingEntity victim, float damage, Vec3 direction) {
        if (!alreadyHit.add(victim)) return;
        MeraFire.burn(caster, victim, damage, force.burnSeconds);
        if (force.push > 0) {
            Hits.push(victim, direction.normalize().scale(force.push).add(0, force.push * 0.25, 0));
        }
    }
}
