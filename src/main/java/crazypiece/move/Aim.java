package crazypiece.move;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Dove guarda chi lancia. Un mob mira con la testa, che può essere girata rispetto al corpo. */
public final class Aim {
    private Aim() {}

    public static Vec3 look(LivingEntity caster) {
        return Vec3.directionFromRotation(caster.getXRot(), yaw(caster));
    }

    public static float yaw(LivingEntity caster) {
        return caster instanceof Player ? caster.getYRot() : caster.getYHeadRot();
    }

    /** Dove arriva un tiro dritto: il primo blocco, o la distanza massima. */
    public static Vec3 end(LivingEntity caster, Vec3 from, double range) {
        return caster.level().clip(new ClipContext(from, from.add(look(caster).scale(range)),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getLocation();
    }

    /** Il primo essere vivo davanti, entro la portata e non dietro un muro. */
    public static @Nullable LivingEntity victim(LivingEntity caster, double reach) {
        Vec3 eye = caster.getEyePosition();
        Vec3 end = eye.add(look(caster).scale(reach));
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, eye, end,
                new AABB(eye, end).inflate(1), target -> target instanceof LivingEntity && target.isAlive()
                        && !target.isSpectator() && caster.hasLineOfSight(target), 0.5f);
        return hit == null ? null : (LivingEntity) hit.getEntity();
    }
}
