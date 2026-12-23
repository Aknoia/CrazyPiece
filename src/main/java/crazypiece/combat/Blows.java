package crazypiece.combat;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.world.level.ClipContext;
import net.minecraft.network.chat.Component;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/** I gesti che quasi ogni mossa del corpo ripete: ferire, trattenere, scegliere chi ha davanti, mostrare. */
public final class Blows {
    /** Forza del rallentamento di chi è inchiodato: niente altro ne dà uno così. */
    private static final int PIN = 9;

    private Blows() {}

    public static Vec3 centerOf(LivingEntity body) {
        return body.getBoundingBox().getCenter();
    }

    /** @return falso se il corpo colpito non l'ha sentito */
    public static boolean hurt(LivingEntity caster, LivingEntity victim, ResourceKey<DamageType> type, float damage) {
        victim.invulnerableTime = 0;
        return victim.hurt(victim.level().damageSources().source(type, caster), damage);
    }

    /**
     * Uno scoppio che ferisce e spinge, più forte al centro. Un muro ripara, e chi non lo sente non vola via.
     *
     * @return il primo ferito, se c'è
     */
    public static @Nullable LivingEntity blast(LivingEntity caster, Vec3 center, double radius, ResourceKey<DamageType> type, float damage,
                                               double push, double lift) {
        LivingEntity first = null;
        for (LivingEntity victim : around(caster, center, radius)) {
            Vec3 middle = centerOf(victim);
            if (caster.level().clip(new ClipContext(center, middle, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getType()
                    != HitResult.Type.MISS) continue;
            double near = 1 - 0.5 * Math.min(middle.distanceTo(center) / radius, 1);
            if (!hurt(caster, victim, type, (float) (damage * near))) continue;
            Vec3 away = middle.subtract(center).multiply(1, 0, 1);
            away = away.length() < 0.2 ? ahead(caster) : away.normalize();
            Hits.push(victim, away.scale(push * near).add(0, lift * near, 0));
            if (first == null) first = victim;
        }
        return first;
    }

    /** Lo inchioda dov'è. */
    public static void pin(LivingEntity victim, int ticks) {
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, PIN, false, false));
    }

    public static void slow(LivingEntity victim, int ticks, int strength) {
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, strength, false, false));
    }

    /** Vero per chi è a terra, trattenuto o senza sensi. */
    public static boolean isDown(LivingEntity victim) {
        var held = victim.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
        return Helpless.is(victim) || held != null && held.getAmplifier() >= PIN;
    }

    /** Vero se lo si può tenere. Se scivola via, chi ci prova lo legge. */
    public static boolean canHold(LivingEntity caster, LivingEntity victim) {
        if (!BodyTrait.SLIPPERY.isOf(victim)) return true;
        tell(caster, "slips_away");
        return false;
    }

    /** Chi sta entro il raggio di un punto. */
    public static List<LivingEntity> around(LivingEntity caster, Vec3 center, double radius) {
        return Hits.targets(caster, AABB.ofSize(center, 0, 0, 0).inflate(radius)).stream()
                .filter(victim -> victim.getBoundingBox().distanceToSqr(center) <= radius * radius).toList();
    }

    /** Chi è davanti, dal più vicino, muri compresi. {@code facing} è il coseno dell'angolo massimo. */
    public static List<LivingEntity> ahead(LivingEntity caster, double reach, double facing) {
        Vec3 look = Aim.look(caster), eye = caster.getEyePosition();
        return Hits.targets(caster, caster.getBoundingBox().inflate(reach)).stream().filter(victim -> {
            Vec3 toward = centerOf(victim).subtract(eye);
            return toward.length() - victim.getBbWidth() / 2 <= reach
                    && (toward.length() < 1 || toward.normalize().dot(look) >= facing);
        }).sorted(Comparator.comparingDouble((LivingEntity victim) -> victim.distanceToSqr(caster))).toList();
    }

    /** Come {@link #ahead}, ma un muro ripara. */
    public static List<LivingEntity> inSight(LivingEntity caster, double reach, double facing) {
        return ahead(caster, reach, facing).stream().filter(caster::hasLineOfSight).toList();
    }

    /** Vero se para con lo scudo un colpo che arriva da lì. */
    public static boolean isGuarding(LivingEntity victim, Vec3 from) {
        return victim.isBlocking() && from.subtract(victim.position()).multiply(1, 0, 1).normalize()
                .dot(Vec3.directionFromRotation(0, victim.getYRot())) > 0;
    }

    public static Vec3 ahead(LivingEntity caster) {
        return Vec3.directionFromRotation(0, Aim.yaw(caster));
    }

    public static void burst(LivingEntity caster, FxCue cue, @Nullable Vec3 target, float power) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Body(caster.getId()), target, power);
    }

    /** Ai piedi, e resta lì. */
    public static void onGround(LivingEntity caster, FxCue cue, float power) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Ground(caster.getId()), null, power);
    }

    public static void burstAt(LivingEntity caster, FxCue cue, Vec3 point, float power) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Point(point, Aim.yaw(caster), 0), null, power);
    }

    /** @param message la chiave dopo {@code message.crazypiece.} */
    public static void tell(LivingEntity caster, String message) {
        if (caster instanceof Player player) player.displayClientMessage(Component.translatable("message.crazypiece." + message), true);
    }
}
