package crazypiece.fruit.mera;

import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Le mosse di Ace e Sabo viste nel manga. Stile: padrone del campo. Con le barriere decide dove si combatte, e colpisce
 * da lontano chi resta chiuso dentro.
 */
public final class MeraMoves {
    public static final List<Move> ALL = List.of(
            new Hiken(), new Higan(), new Kagero(), new Shiranui(), new Otebisha(), new Jujika(), new KaenRyuo(),
            new Hotarubi(), new Hibashira(), new Enjomo(), new Kyokaen(), new Entei());

    private MeraMoves() {}

    /** Lancia un effetto dagli occhi, sollevato di {@code lift}, con il fuoco che lo segue. */
    private static void shoot(LivingEntity caster, FxCue cue, float lift, double range, float power, FireShot.Force force) {
        Vec3 to = Aim.end(caster, caster.getEyePosition(), range);
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Body(caster.getId(), lift), to, power);
        Ongoing.start(new FireShot(caster, caster.getEyePosition().add(0, lift, 0), to, cue.travelTicks(), force));
    }

    /** Pugno di fuoco. Ace, capitolo 159; Sabo, capitolo 744. */
    private static final class Hiken extends Move.Charged {
        private static final float MIN_POWER = 0.4f;
        private static final FireShot.Force FULL = new FireShot.Force(3, 8, 8, 6, 5, 1);

        private Hiken() {
            super("hiken", 30, MeraFx.CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            float power = MIN_POWER + (1 - MIN_POWER) * charge;
            shoot(caster, MeraFx.HIKEN, 0, 48, power, FULL.times(power));
        }
    }

    /** Pistola di fuoco: proiettili dalle dita. Ace, capitolo 440. */
    private static final class Higan extends Move.Sustained {
        private static final double RANGE = 48;
        private static final int TICKS_PER_SHOT = 3;
        private static final FireShot.Force FORCE = new FireShot.Force(0.6, 2.5f, 0, 0, 2, 0);
        private static final double HAND_SIDE = 0.35;

        private Higan() {
            super("higan", 40, MeraFx.HIGAN, 5, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % TICKS_PER_SHOT != 0) return;
            double side = tick / TICKS_PER_SHOT % 2 == 0 ? HAND_SIDE : -HAND_SIDE;
            Vec3 look = Aim.look(caster);
            Vec3 right = Vec3.directionFromRotation(0, Aim.yaw(caster) + 90);
            Vec3 eye = caster.getEyePosition();
            Vec3 from = eye.add(look.scale(0.9)).add(right.scale(side)).add(0, -0.2, 0);
            Vec3 to = Aim.end(caster, eye, RANGE);
            // Un proiettile si ferma sul primo che incontra.
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(Hits.level(caster), caster, eye, to,
                    new AABB(eye, to).inflate(1),
                    target -> target instanceof LivingEntity && target.isAlive() && !target.isSpectator(), 0.3f);
            if (hit != null) to = hit.getEntity().getBoundingBox().clip(eye, to).orElse(hit.getLocation());
            Fx.burst(Hits.level(caster), MeraFx.HIGAN_SHOT, new FxAnchor.Point(from, 0, 0), to, 1);
            Ongoing.start(new FireShot(caster, from, to, MeraFx.HIGAN_SHOT.travelTicks(), FORCE));
        }
    }

    /** Missile di fuoco dal palmo: consuma i proiettili che incontra e respinge. Ace contro Smoker, capitolo 158. */
    private static final class Kagero extends Move.Quick {
        private static final double RANGE = 24;
        private static final double CLEARS = 2;

        private Kagero() {
            super("kagero", 40);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 from = caster.getEyePosition();
            Vec3 to = Aim.end(caster, from, RANGE);
            int flight = MeraFx.KAGERO.travelTicks();
            ServerLevel level = Hits.level(caster);
            shoot(caster, MeraFx.KAGERO, 0, RANGE, 1, new FireShot.Force(1.3, 5, 3.5, 4, 3, 1.3));
            Ongoing.start(age -> {
                AABB passed = new AABB(from.lerp(to, (double) age / flight), from.lerp(to, (double) (age + 1) / flight));
                MeraFire.consume(caster, level, passed.inflate(CLEARS));
                return age + 1 >= flight;
            });
        }
    }

    /** Fuochi del mare: due lance che trapassano. Ace contro Barbanera, capitoli 440-441. */
    private static final class Shiranui extends Move.Quick {
        private Shiranui() {
            super("shiranui", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            shoot(caster, MeraFx.SHIRANUI, 0, 56, 1, new FireShot.Force(1.6, 9, 0, 0, 8, 0));
        }
    }

    /** Due getti, prima con la destra e poi con la sinistra. Sabo contro Im, capitolo 1085. */
    private static final class Otebisha extends Move.Quick {
        private static final int SECOND_JET = 8;
        private static final FireShot.Force FORCE = new FireShot.Force(1.5, 6, 5, 4, 4, 0.5);

        private Otebisha() {
            super("otebisha", 90);
        }

        @Override
        protected void cast(LivingEntity caster) {
            shoot(caster, MeraFx.OTEBISHA, 0, 44, 1, FORCE);
            Ongoing.start(age -> {
                if (age < SECOND_JET) return false;
                if (caster.isAlive() && !caster.isRemoved()) {
                    shoot(caster, MeraFx.OTEBISHA_LEFT, 0, 44, 1, FORCE);
                }
                return true;
            });
        }
    }

    /** Croce di fuoco dalle dita incrociate. Ace contro Barbanera, capitolo 441. */
    private static final class Jujika extends Move.Quick {
        private Jujika() {
            super("jujika", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            shoot(caster, MeraFx.JUJIKA, 0, 40, 1, new FireShot.Force(3.5, 9, 8, 9, 6, 0.6));
        }
    }

    /** Artiglio del drago in fiamme: afferra, fa girare e scaraventa via. Sabo contro Burgess, capitolo 787. */
    private static final class KaenRyuo extends Move.Quick {
        private static final double REACH = 4;
        private static final int GRAB_TICKS = 10;
        private static final double MAX_WIDTH = 2;
        private static final double BREATH_REACH = 14;
        private static final double BREATH_RADIUS = 2.5;

        private KaenRyuo() {
            super("kaen_ryuo", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Fx.burst(Hits.level(caster), MeraFx.KAEN_RYUO, new FxAnchor.Body(caster.getId()), null, 1);
            LivingEntity victim = Aim.victim(caster, REACH);
            if (victim == null) return;
            Ongoing.start(age -> {
                if (!victim.isAlive() || !caster.isAlive() || victim.level() != caster.level()) return true;
                if (age < GRAB_TICKS) {
                    if (victim.getBbWidth() <= MAX_WIDTH) whirl(caster, victim, age);
                    return false;
                }
                MeraFire.burn(caster, victim, 15, 6);
                Hits.push(victim, Aim.look(caster).scale(3).add(0, 0.5, 0));
                breathe(caster, victim);
                return true;
            });
        }

        /** Gira il nemico davanti a sé, un giro intero durante la presa. */
        private static void whirl(LivingEntity caster, LivingEntity victim, int age) {
            float turn = 360f * age / GRAB_TICKS;
            Vec3 front = Vec3.directionFromRotation(0, Aim.yaw(caster)).scale(2);
            Vec3 circle = Vec3.directionFromRotation(0, Aim.yaw(caster) + turn);
            Vec3 pull = caster.position().add(front).add(circle).add(0, 0.4, 0).subtract(victim.position());
            victim.setDeltaMovement(pull.scale(0.6));
            victim.setYRot(Aim.yaw(caster) + turn);
            victim.setYHeadRot(victim.getYRot());
            victim.hurtMarked = true;
            victim.fallDistance = 0;
        }

        /** Il soffio brucia anche chi sta dietro al nemico afferrato. */
        private static void breathe(LivingEntity caster, LivingEntity grabbed) {
            Vec3 eye = caster.getEyePosition();
            Vec3 look = Aim.look(caster);
            AABB area = new AABB(eye, eye.add(look.scale(BREATH_REACH))).inflate(BREATH_RADIUS);
            for (LivingEntity victim : Hits.targets(caster, area)) {
                if (victim == grabbed) continue;
                MeraFire.burn(caster, victim, 8, 5);
                Hits.push(victim, look.scale(1.2).add(0, 0.3, 0));
            }
        }
    }

    /** Lucciole che circondano il nemico, poi Hidaruma le accende. Ace contro Barbanera, capitolo 441. */
    private static final class Hotarubi extends Move.Quick {
        private static final double RANGE = 32;
        private static final double RADIUS = 7;
        /** Quando le lucciole si accendono: lo stesso istante è scritto nell'effetto. */
        private static final int IGNITE_AT = 26;

        private Hotarubi() {
            super("hotarubi", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            Vec3 eye = caster.getEyePosition();
            Vec3 end = Aim.end(caster, eye, RANGE);
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(level, caster, eye, end, new AABB(eye, end).inflate(1),
                    target -> target instanceof LivingEntity && target.isAlive() && !target.isSpectator(), 0.5f);
            Vec3 center = hit == null ? end : hit.getEntity().getBoundingBox().getCenter();
            Fx.burst(level, MeraFx.HOTARUBI, new FxAnchor.Body(caster.getId()), center, 1);
            Ongoing.start(age -> {
                if (age < IGNITE_AT) return false;
                for (LivingEntity victim : Hits.targets(caster, AABB.ofSize(center, 0, 0, 0).inflate(RADIUS))) {
                    if (victim.getBoundingBox().distanceToSqr(center) > RADIUS * RADIUS) continue;
                    MeraFire.burn(caster, victim, 12, 6);
                }
                return true;
            });
        }
    }

    /** Enkai raccoglie il fuoco intorno al corpo, Hibashira lo alza in una colonna. Ace, capitolo 440. */
    private static final class Hibashira extends Move.Quick {
        private static final double RADIUS = 5.5;
        private static final double HEIGHT = 24;
        private static final int RISE_AT = 6;
        private static final int LIFE = 40;

        private Hibashira() {
            super("hibashira", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            Vec3 feet = caster.position();
            Fx.burst(level, MeraFx.HIBASHIRA, new FxAnchor.Ground(caster.getId()), null, 1);
            Ongoing.start(age -> {
                if (age < RISE_AT) return false;
                AABB column = new AABB(feet, feet).inflate(RADIUS, 0, RADIUS).expandTowards(0, HEIGHT, 0);
                MeraFire.consume(caster, level, column);
                if ((age - RISE_AT) % 10 == 0) {
                    for (LivingEntity victim : Hits.targets(caster, column)) {
                        Vec3 out = victim.position().subtract(feet).multiply(1, 0, 1);
                        if (out.length() > RADIUS + victim.getBbWidth() / 2) continue;
                        MeraFire.burn(caster, victim, 4, 4);
                        Hits.push(victim, out.normalize().scale(0.35).add(0, 1.1, 0));
                    }
                }
                return age >= LIFE;
            });
        }
    }

    /** Barriera di fiamme che chiude il passaggio: resta dov'è, tutto intorno. Ace, contro chi insegue. */
    private static final class Enjomo extends Move.Quick {
        private static final double RADIUS = 14;
        private static final double HALF_THICKNESS = 1.3;
        private static final double HEIGHT = 9;
        private static final int RISE_AT = 5;
        private static final int LIFE = 160;
        private static final int BURN_EVERY = 10;

        private Enjomo() {
            super("enjomo", 300);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            Vec3 center = caster.position();
            Fx.burst(level, MeraFx.ENJOMO, new FxAnchor.Ground(caster.getId()), null, 1);
            AABB area = new AABB(center, center).inflate(RADIUS + 2, 1, RADIUS + 2).expandTowards(0, HEIGHT, 0);
            Map<LivingEntity, Integer> burnedAt = new HashMap<>();
            Ongoing.start(age -> {
                if (age < RISE_AT) return false;
                for (LivingEntity victim : Hits.targets(caster, area)) {
                    Vec3 out = victim.position().subtract(center).multiply(1, 0, 1);
                    double fromWall = out.length() - RADIUS;
                    if (Math.abs(fromWall) > HALF_THICKNESS + victim.getBbWidth() / 2) continue;
                    // Respinge dalla parte da cui si arriva: chi è dentro resta dentro, chi è fuori resta fuori.
                    Vec3 back = out.normalize().scale(fromWall < 0 ? -0.7 : 0.7);
                    victim.setDeltaMovement(back.x, 0.15, back.z);
                    victim.hurtMarked = true;
                    if (age - burnedAt.getOrDefault(victim, -BURN_EVERY) < BURN_EVERY) continue;
                    burnedAt.put(victim, age);
                    MeraFire.burn(caster, victim, 3, 4);
                }
                return age >= LIFE;
            });
        }
    }

    /** Specchio di fiamme: un muro enorme davanti a sé che ferma ciò che arriva. Ace contro Aokiji, capitolo 572. */
    private static final class Kyokaen extends Move.Sustained {
        private static final double DISTANCE = 5;
        private static final double RISE = 1.5;
        private static final double RADIUS = 6.5;
        private static final double HALF_THICKNESS = 2;

        private Kyokaen() {
            super("kyokaen", 80, MeraFx.KYOKAEN, 5, 100);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            ServerLevel level = Hits.level(caster);
            Vec3 look = Aim.look(caster);
            Vec3 center = caster.getEyePosition().add(look.scale(DISTANCE)).add(0, RISE, 0);
            AABB area = AABB.ofSize(center, 0, 0, 0).inflate(RADIUS + HALF_THICKNESS);
            Heat.spread(level, area);
            for (Projectile projectile : level.getEntitiesOfClass(Projectile.class, area,
                    projectile -> projectile.getOwner() != caster && isInWall(projectile, center, look))) {
                projectile.discard();
            }
            if (tick % 10 != 0) return;
            for (LivingEntity victim : Hits.targets(caster, area)) {
                if (!isInWall(victim, center, look)) continue;
                MeraFire.burn(caster, victim, 3, 3);
                Hits.push(victim, look.scale(0.8).add(0, 0.15, 0));
            }
        }

        /** Il muro è un disco che sta di fronte allo sguardo. */
        private static boolean isInWall(Entity entity, Vec3 center, Vec3 look) {
            Vec3 offset = entity.getBoundingBox().getCenter().subtract(center);
            double depth = offset.dot(look);
            return Math.abs(depth) <= HALF_THICKNESS && offset.subtract(look.scale(depth)).length() <= RADIUS;
        }
    }

    /** Imperatore delle fiamme: un sole sopra la testa, scagliato. Ace contro Barbanera, capitolo 441. */
    private static final class Entei extends Move.Charged {
        private static final float MIN_POWER = 0.35f;
        private static final float LIFT = 12;
        private static final FireShot.Force FULL = new FireShot.Force(7, 22, 20, 26, 10, 1.6);

        private Entei() {
            super("entei", 600, MeraFx.ENTEI_CHARGE, 50);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            float power = MIN_POWER + (1 - MIN_POWER) * charge;
            shoot(caster, MeraFx.ENTEI, LIFT, 72, power, FULL.times(power));
        }
    }
}
