package crazypiece.combat;

import net.minecraft.world.phys.AABB;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Le domande e i gesti comuni a ogni colpo, di qualunque origine. */
public final class Hits {
    /** I danni delle mosse di un frutto. */
    public static final TagKey<DamageType> DEVIL_FRUIT = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("devil_fruit"));

    /** Fra questi, quelli dati con il corpo: l'Ambizione dell'Armatura li riveste come un pugno. */
    static final TagKey<DamageType> BODY_BLOW = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("body_blow"));

    private Hits() {}

    /** Vero se a colpire è stato il corpo di qualcuno, o l'arma che ha in mano, e non un elemento del suo frutto. */
    public static boolean isMelee(DamageSource source) {
        return source.getEntity() instanceof LivingEntity && source.getEntity() == source.getDirectEntity()
                && (!source.is(DEVIL_FRUIT) || source.is(BODY_BLOW));
    }

    /** Le mosse partono solo sul server. */
    public static ServerLevel level(LivingEntity caster) {
        return (ServerLevel) caster.level();
    }

    public static List<LivingEntity> targets(LivingEntity caster, AABB area) {
        return caster.level().getEntitiesOfClass(LivingEntity.class, area,
                victim -> victim != caster && victim.isAlive() && !victim.isSpectator());
    }

    public static void push(LivingEntity victim, Vec3 speed) {
        victim.setDeltaMovement(victim.getDeltaMovement().add(BodyTrait.LIGHT.isOf(victim) ? speed.scale(BodyTrait.LIGHT_PUSH) : speed));
        victim.hurtMarked = true;
    }
}