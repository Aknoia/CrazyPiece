package crazypiece.fruit.mera;

import net.minecraft.world.phys.AABB;
import crazypiece.combat.Breath;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;

/** Come il fuoco fa male, e che cosa consuma. */
final class MeraFire {
    static final ResourceKey<DamageType> DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("mera_fire"));

    private MeraFire() {}

    /** Il ritmo dei colpi lo decide la mossa, non l'immunità temporanea di chi è appena stato colpito. */
    static void burn(LivingEntity caster, LivingEntity victim, float damage, float burnSeconds) {
        if (Breath.isMissing(Hits.level(caster), victim.getBoundingBox())) return;
        victim.invulnerableTime = 0;
        if (victim.hurt(victim.level().damageSources().source(DAMAGE, caster), damage)) {
            victim.igniteForSeconds(burnSeconds);
        }
    }

    /** Il fuoco consuma frecce e simili, tranne quelle di chi lo ha acceso, e scalda ciò che tocca. */
    static void consume(LivingEntity caster, ServerLevel level, AABB area) {
        if (Breath.isMissing(level, area)) return;
        Heat.spread(level, area);
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, area,
                projectile -> projectile.getOwner() != caster)) {
            projectile.discard();
        }
    }
}
