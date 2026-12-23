package crazypiece.haki;

import crazypiece.combat.Hits;
import crazypiece.combat.Helpless;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.level.Reserve;
import crazypiece.move.Aim;
import crazypiece.move.MoveUse;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * L'Ambizione della Percezione. Sente chi è vicino anche dietro un muro, evita da sola i colpi se non si è occupati in altro,
 * e nella forma più alta mostra dove arriveranno. Chi viene ferito troppo in fretta perde la calma, e con lei quasi tutto.
 */
public final class Observation {
    private static final double RANGE = 24;
    private static final double FUTURE_RANGE = 40;

    private static final double DODGE_COST = 8;
    private static final int TICKS_BETWEEN_DODGES = 10;
    private static final double STEP = 1.2;

    /** Quanta vita persa di fila fa perdere la calma, e per quanto. */
    private static final float SHAKING_WOUNDS = 0.35f;
    private static final int WOUNDS_TICKS = 60;
    private static final int SHAKEN_TICKS = 100;

    private static final int FORESIGHT_INTERVAL = 4;
    private static final int FORESIGHT_TICKS = 40;
    private static final int TICKS_BETWEEN_VISIONS = 15;

    private record Dodge(Entity blow, long time) {}

    private record Wounds(float total, long last) {}

    private static final Map<LivingEntity, Dodge> DODGES = new WeakHashMap<>();
    private static final Map<LivingEntity, Wounds> WOUNDS = new WeakHashMap<>();
    /** Da quando ogni colpo in arrivo è già stato mostrato. */
    private static final Map<Entity, Long> VISIONS = new WeakHashMap<>();

    private Observation() {}

    /** Fin dove sente le presenze chi la tiene accesa; 0 per gli altri. */
    public static double range(LivingEntity owner) {
        if (!Haki.isActive(owner, HakiType.OBSERVATION)) return 0;
        double range = HakiForm.FUTURE_SIGHT.isKnown(owner) ? FUTURE_RANGE : RANGE;
        return Haki.isShaken(owner) ? range / 2 : range;
    }

    static void avoidProjectile(ProjectileImpactEvent event) {
        if (event.getRayTraceResult() instanceof EntityHitResult hit && hit.getEntity() instanceof LivingEntity owner
                && !owner.level().isClientSide && event.getProjectile().getOwner() != owner
                && dodges(owner, event.getProjectile())) {
            event.setCanceled(true);
        }
    }

    static void avoid(LivingIncomingDamageEvent event) {
        var source = event.getSource();
        // Un'esplosione riempie il posto dove ci si sposterebbe, e chi è già stato toccato non può più evitare.
        if (source.getDirectEntity() == null || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(Armament.INTERNAL)) return;
        if (dodges(event.getEntity(), source.getDirectEntity())) event.setCanceled(true);
    }

    /** Un colpo alla volta: circondato, qualcuno lo prende. */
    private static boolean dodges(LivingEntity owner, Entity blow) {
        if (!Haki.isActive(owner, HakiType.OBSERVATION) || Haki.isShaken(owner) || Helpless.is(owner)
                || MoveUse.isBusy(owner) || owner.isUsingItem() || owner.isPassenger()) return false;
        long now = owner.level().getGameTime();
        Dodge last = DODGES.get(owner);
        if (last != null && now - last.time < TICKS_BETWEEN_DODGES) return last.blow == blow;
        if (!Reserve.SPIRIT.spend(owner, DODGE_COST)) return false;
        DODGES.put(owner, new Dodge(blow, now));
        Haki.burst(owner, HakiFx.DODGE);
        stepAside(owner, blow);
        return true;
    }

    /** Di lato rispetto al colpo, ma mai contro un muro o nel vuoto. */
    private static void stepAside(LivingEntity owner, Entity blow) {
        Vec3 from = blow instanceof Projectile ? blow.getDeltaMovement() : owner.position().subtract(blow.position());
        Vec3 side = new Vec3(-from.z, 0, from.x).normalize();
        if (owner.getRandom().nextBoolean()) side = side.reverse();
        for (Vec3 step : new Vec3[]{side, side.reverse()}) {
            AABB there = owner.getBoundingBox().move(step.scale(STEP));
            boolean floor = !owner.level().noCollision(owner, there.expandTowards(0, -2, 0));
            if (floor && owner.level().noCollision(owner, there)) {
                Hits.push(owner, step.scale(0.55));
                return;
            }
        }
    }

    static void feelWound(LivingDamageEvent.Post event) {
        LivingEntity owner = event.getEntity();
        if (owner.level().isClientSide || !Haki.knows(owner, HakiType.OBSERVATION)) return;
        long now = owner.level().getGameTime();
        Wounds before = WOUNDS.get(owner);
        float total = event.getNewDamage() + (before != null && now - before.last < WOUNDS_TICKS ? before.total : 0);
        WOUNDS.put(owner, new Wounds(total, now));
        if (total >= owner.getMaxHealth() * SHAKING_WOUNDS) Haki.shake(owner, SHAKEN_TICKS);
    }

    /** Mostra per un attimo, solo a chi la usa, dove arriveranno i colpi. Katakuri, capitolo 891. */
    static void foresee(ServerPlayer owner) {
        if (owner.tickCount % FORESIGHT_INTERVAL != 0 || !Haki.isActive(owner, HakiType.OBSERVATION)
                || Haki.isShaken(owner) || !HakiForm.FUTURE_SIGHT.isKnown(owner)) return;
        ServerLevel level = owner.serverLevel();
        AABB near = owner.getBoundingBox().inflate(FUTURE_RANGE);
        for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, near, shot -> shot.getOwner() != owner)) {
            Vec3 end = endOf(projectile, owner);
            if (end != null) show(owner, projectile, projectile.position(), end);
        }
        for (LivingEntity enemy : Hits.targets(owner, near)) {
            if (MoveUse.isBusy(enemy)) {
                Vec3 eye = enemy.getEyePosition();
                show(owner, enemy, eye, Aim.end(enemy, eye, FUTURE_RANGE));
            } else if (enemy instanceof Mob mob && mob.getTarget() == owner && mob.isWithinMeleeAttackRange(owner)) {
                Vec3 eye = enemy.getEyePosition();
                Vec3 chest = owner.getBoundingBox().getCenter();
                show(owner, enemy, eye, owner.getBoundingBox().clip(eye, chest).orElse(chest));
            }
        }
    }

    /** Dove un proiettile colpirà l'osservatore, seguendo la sua caduta; nullo se lo manca. */
    private static @Nullable Vec3 endOf(Projectile projectile, LivingEntity owner) {
        Vec3 position = projectile.position();
        Vec3 speed = projectile.getDeltaMovement();
        if (speed.lengthSqr() < 0.01) return null;
        AABB body = owner.getBoundingBox().inflate(0.3);
        for (int tick = 0; tick < FORESIGHT_TICKS; tick++) {
            Vec3 next = position.add(speed);
            var hit = body.clip(position, next);
            if (hit.isPresent()) return hit.get();
            position = next;
            speed = speed.scale(0.99).add(0, -projectile.getGravity(), 0);
        }
        return null;
    }

    private static void show(ServerPlayer owner, Entity blow, Vec3 from, Vec3 to) {
        long now = owner.level().getGameTime();
        Long last = VISIONS.get(blow);
        if (last != null && now - last < TICKS_BETWEEN_VISIONS) return;
        VISIONS.put(blow, now);
        Fx.show(owner, HakiFx.FORESIGHT, new FxAnchor.Point(from, 0, 0), to, 1);
    }
}
