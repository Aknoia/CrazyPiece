package crazypiece.fruit.goro;

import crazypiece.CrazyPiece;
import crazypiece.combat.Hits;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Come il fulmine fa male. Il danno è fra quelli da fulmine di Minecraft: chi ne è immune lo è anche a questo. */
final class Lightning {
    static final ResourceKey<DamageType> DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("goro_lightning"));
    private static final float AMARU_POWER = 1.5f;

    private Lightning() {}

    /** Il ritmo delle scariche lo decide la mossa, non l'immunità temporanea di chi è appena stato colpito. */
    static void strike(LivingEntity caster, LivingEntity victim, float damage) {
        victim.invulnerableTime = 0;
        victim.hurt(victim.level().damageSources().source(DAMAGE, caster),
                Forms.of(caster) == Form.AMARU ? damage * AMARU_POWER : damage);
    }

    /** Colpisce tutti lungo una linea spessa {@code radius}. */
    static void strikeLine(LivingEntity caster, Vec3 from, Vec3 to, double radius, float damage) {
        for (LivingEntity victim : Hits.targets(caster, new AABB(from, to).inflate(radius))) {
            AABB reach = victim.getBoundingBox().inflate(radius);
            if (reach.contains(from) || reach.clip(from, to).isPresent()) strike(caster, victim, damage);
        }
    }
}
