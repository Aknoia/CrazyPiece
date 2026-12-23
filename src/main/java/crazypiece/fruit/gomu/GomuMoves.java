package crazypiece.fruit.gomu;

import crazypiece.CrazyPiece;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Le mosse di Rufy. Stile: colpisci da lontano, lanciati addosso, cambia marcia. Le marce sono in {@link Gears}. La ricerca è
 * in docs/frutti/gomu.md.
 */
public final class GomuMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("gomu_blow"));
    /** Dagli occhi alla spalla: da lì parte ciò che si allunga. */
    private static final float SHOULDER = -0.3f;
    private static final float BOUNDMAN_POWER = 1.6f;
    private static final float SHRUNK_POWER = 0.4f;

    private static final Move FUSEN = new Fusen();

    public static final List<Move> ALL = List.of(
            new Pistol(), new Gatling(), new Bazooka(), new Muchi(), new Rocket(),
            FUSEN, new GigantPistol(), new GearSecond(), new GearFourth(), new KongGun());

    private GomuMoves() {}

    private static Form gear(LivingEntity caster) {
        return Forms.of(caster);
    }

    private static Vec3 centerOf(LivingEntity body) {
        return body.getBoundingBox().getCenter();
    }

    /** Un essere vivo davanti, o il punto a cui arriva l'arto. */
    private static Vec3 aim(LivingEntity caster, double reach) {
        LivingEntity victim = Aim.victim(caster, reach);
        return victim == null ? Aim.end(caster, caster.getEyePosition(), reach) : centerOf(victim);
    }

    private static void stretch(LivingEntity caster, FxCue cue, Vec3 to, float power) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Body(caster.getId(), SHOULDER), to, power);
    }

    private static boolean hit(LivingEntity caster, LivingEntity victim, float damage, Vec3 push) {
        float power = switch (gear(caster)) {
            case GEAR_FOURTH -> BOUNDMAN_POWER;
            case SHRUNK -> SHRUNK_POWER;
            default -> 1;
        };
        // Il ritmo dei colpi lo decide la mossa, non l'immunità temporanea di chi è appena stato colpito.
        victim.invulnerableTime = 0;
        if (!victim.hurt(victim.level().damageSources().source(DAMAGE, caster), damage * power)) return false;
        Hits.push(victim, push);
        return true;
    }

    /** Quando l'arto arriva, colpisce chi sta lungo la sua strada. */
    private static void land(LivingEntity caster, FxCue cue, Vec3 to, double radius, float damage, Vec3 push) {
        Vec3 from = caster.getEyePosition();
        Ongoing.start(age -> {
            if (!caster.isAlive()) return true;
            if (age + 1 < cue.travelTicks()) return false;
            for (LivingEntity victim : Hits.targets(caster, new AABB(from, to).inflate(radius + 0.5))) {
                AABB body = victim.getBoundingBox().inflate(radius);
                if (body.contains(from) || body.clip(from, to).isPresent()) hit(caster, victim, damage, push);
            }
            return true;
        });
    }

    private static void tell(LivingEntity caster, String message) {
        if (caster instanceof Player player) player.displayClientMessage(Component.translatable(message), true);
    }

    /** Il primo pugno del manga, capitolo 1. In Gear 2 parte carico e arriva subito. */
    private static final class Pistol extends Move.Charged {
        private Pistol() {
            super("pistol", 40, GomuFx.PISTOL_CHARGE, 16);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            boolean jet = gear(caster) == Form.GEAR_SECOND;
            float pull = jet ? 1 : charge;
            FxCue cue = jet ? GomuFx.JET_PISTOL : GomuFx.PISTOL;
            Vec3 to = aim(caster, Mth.lerp(pull, 6, 14));
            stretch(caster, cue, to, 0.6f + 0.4f * pull);
            land(caster, cue, to, 0.3, Mth.lerp(pull, 5, 10), Aim.look(caster).scale(0.4 + 0.5 * pull).add(0, 0.15, 0));
        }
    }

    /** La raffica, capitoli 30 e 65. Le braccia vere sono due: le altre sono scie. */
    private static final class Gatling extends Move.Sustained {
        private static final double REACH = 7;
        private static final double FACING = 0.8;

        private Gatling() {
            super("gatling", 180, GomuFx.GATLING, 5, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            var random = caster.getRandom();
            Vec3 look = Aim.look(caster);
            if (tick % 2 == 0) {
                Vec3 spread = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(1.1);
                Vec3 to = caster.getEyePosition().add(look.scale(REACH)).add(spread);
                stretch(caster, tick % 4 == 0 ? GomuFx.GATLING_FIST : GomuFx.GATLING_FIST_LEFT, to, 1);
            }
            if (tick % (gear(caster) == Form.GEAR_SECOND ? 2 : 4) != 0) return;
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH))) {
                Vec3 toward = centerOf(victim).subtract(caster.getEyePosition());
                if (toward.length() - victim.getBbWidth() / 2 > REACH || toward.normalize().dot(look) < FACING
                        || !caster.hasLineOfSight(victim)) continue;
                hit(caster, victim, 2, look.scale(0.12).add(0, 0.03, 0));
            }
        }
    }

    /** Due palmi insieme, capitolo 65: più spinta che danno. */
    private static final class Bazooka extends Move.Charged {
        private Bazooka() {
            super("bazooka", 140, GomuFx.BAZOOKA_CHARGE, 16);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 to = aim(caster, Mth.lerp(charge, 5, 9));
            stretch(caster, GomuFx.BAZOOKA, to, 0.6f + 0.4f * charge);
            land(caster, GomuFx.BAZOOKA, to, 0.9, Mth.lerp(charge, 3, 7), Aim.look(caster).scale(1.2 + 1.6 * charge).add(0, 0.4, 0));
        }
    }

    /** Il calcio a frusta passa da destra a sinistra e porta via tutti con sé. */
    private static final class Muchi extends Move.Quick {
        private static final double REACH = 6;
        private static final int LANDS_AT = 3;

        private Muchi() {
            super("muchi", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 ahead = Vec3.directionFromRotation(0, Aim.yaw(caster));
            Fx.burst(Hits.level(caster), GomuFx.MUCHI, new FxAnchor.Body(caster.getId(), -0.9f),
                    caster.getEyePosition().add(0, -0.9, 0).add(ahead.scale(REACH)), 1);
            Vec3 left = new Vec3(ahead.z, 0, -ahead.x);
            Ongoing.start(age -> {
                if (age < LANDS_AT) return false;
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH, 1, REACH))) {
                    Vec3 toward = centerOf(victim).subtract(centerOf(caster)).multiply(1, 0, 1);
                    if (toward.length() - victim.getBbWidth() / 2 > REACH || toward.normalize().dot(ahead) < 0.15
                            || !caster.hasLineOfSight(victim)) continue;
                    hit(caster, victim, 6, left.scale(0.9).add(ahead.scale(0.3)).add(0, 0.25, 0));
                }
                return true;
            });
        }
    }

    /** Si aggrappa e si lancia come una fionda. In Gear 4 gli basta calciare l'aria: così Boundman vola, capitolo 784. */
    private static final class Rocket extends Move.Quick {
        private static final double RANGE = 22;
        private static final double SPEED = 1.5;
        private static final double KICK = 1.9;
        private static final int MAX_FLIGHT = 26;

        private Rocket() {
            super("rocket", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, RANGE);
            Vec3 eye = caster.getEyePosition();
            Vec3 to = victim == null ? Aim.end(caster, eye, RANGE) : centerOf(victim);
            boolean grabs = victim != null || to.distanceTo(eye) < RANGE - 0.1;
            if (!grabs && gear(caster) == Form.GEAR_FOURTH) {
                Fx.burst(Hits.level(caster), GomuFx.AIR_KICK, new FxAnchor.Body(caster.getId()), null, 1);
                launch(caster, Aim.look(caster).scale(KICK));
                return;
            }
            stretch(caster, GomuFx.ROCKET, to, 1);
            if (grabs) Ongoing.start(age -> age >= GomuFx.ROCKET.travelTicks() && fly(caster, victim, to, age - GomuFx.ROCKET.travelTicks()));
        }

        private static void launch(LivingEntity caster, Vec3 speed) {
            caster.setDeltaMovement(speed);
            caster.hurtMarked = true;
            caster.resetFallDistance();
        }

        /** @return vero quando è arrivato, o quando qualcosa lo ferma */
        private static boolean fly(LivingEntity caster, LivingEntity victim, Vec3 grabbed, int age) {
            if (!caster.isAlive() || caster.isShiftKeyDown()) return true;
            Vec3 way = (victim == null ? grabbed : centerOf(victim)).subtract(centerOf(caster));
            if (victim != null && way.length() < 1.6 + victim.getBbWidth() / 2) {
                hit(caster, victim, 8, way.normalize().scale(1.1).add(0, 0.3, 0));
                launch(caster, way.normalize().scale(-0.25).add(0, 0.35, 0));
                return true;
            }
            if (way.length() < 1.4 || age >= MAX_FLIGHT || victim != null && !victim.isAlive()) {
                // Lo slancio che resta basta a salire sul bordo afferrato.
                launch(caster, way.normalize().multiply(0.4, 0, 0.4).add(0, 0.45, 0));
                return true;
            }
            launch(caster, way.normalize().scale(SPEED));
            return false;
        }
    }

    static boolean isInflated(LivingEntity who) {
        return MoveUse.isUsing(who, FUSEN);
    }

    /** Il proiettile rimbalza verso chi l'ha tirato, o da dove è venuto. */
    static void sendBack(LivingEntity body, Projectile projectile) {
        Entity shooter = projectile.getOwner();
        double speed = Math.max(projectile.getDeltaMovement().length(), 0.8);
        Vec3 way = shooter == null || shooter == body ? projectile.getDeltaMovement().reverse()
                : shooter.getEyePosition().subtract(projectile.position());
        projectile.setOwner(body);
        projectile.setDeltaMovement(way.normalize().scale(speed * 1.1));
        projectile.hasImpulse = true;
        projectile.hurtMarked = true;
        Fx.burst(Hits.level(body), GomuFx.BOING, new FxAnchor.Body(body.getId()), null, 1.4f);
    }

    /** Si gonfia e rimanda indietro le palle di cannone, capitolo 260. */
    private static final class Fusen extends Move.Sustained {
        private static final double BELLY = 0.7;

        private Fusen() {
            super("fusen", 200, GomuFx.FUSEN, 5, 100);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            AABB belly = caster.getBoundingBox().inflate(BELLY);
            // Un proiettile veloce salterebbe la pancia fra un tick e l'altro: quello lo ferma l'urto con il corpo.
            for (Projectile projectile : caster.level().getEntitiesOfClass(Projectile.class, belly,
                    each -> each.getOwner() != caster && each.getDeltaMovement().lengthSqr() > 0.01)) sendBack(caster, projectile);
            if (tick % 5 != 0) return;
            for (LivingEntity victim : Hits.targets(caster, belly)) {
                Hits.push(victim, centerOf(victim).subtract(centerOf(caster)).multiply(1, 0, 1).normalize().scale(0.9).add(0, 0.25, 0));
            }
        }
    }

    /** Gear 3: l'aria passa dalle ossa al braccio, che diventa quello di un gigante. Poi Rufy resta piccolo. */
    private static final class GigantPistol extends Move.Charged {
        private static final int BACK_AT = 14;

        private GigantPistol() {
            super("gigant_pistol", 600, GomuFx.GIGANT_PISTOL_CHARGE, 40);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 to = aim(caster, Mth.lerp(charge, 8, 18));
            stretch(caster, GomuFx.GIGANT_PISTOL, to, 0.5f + 0.5f * charge);
            land(caster, GomuFx.GIGANT_PISTOL, to, 0.8 + charge, Mth.lerp(charge, 9, 24), Aim.look(caster).scale(1 + 1.4 * charge).add(0, 0.4, 0));
            Ongoing.start(age -> {
                if (age < BACK_AT) return false;
                if (caster.isAlive()) Forms.set(caster, Form.SHRUNK);
                return true;
            });
        }
    }

    /** Pompa il sangue più in fretta, capitolo 387. Di nuovo per tornare normale. */
    private static final class GearSecond extends Move.Quick {
        private GearSecond() {
            super("gear_second", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (gear(caster) == Form.GEAR_SECOND) {
                Forms.set(caster, Form.NONE);
            } else if (gear(caster) != Form.NONE) {
                tell(caster, "message.crazypiece.gomu.busy_gear");
            } else {
                Fx.burst(Hits.level(caster), GomuFx.GEAR_SECOND, new FxAnchor.Ground(caster.getId()), null, 1);
                Forms.set(caster, Form.GEAR_SECOND);
            }
        }
    }

    /** Soffia nei muscoli induriti dall'Armatura, capitolo 784. */
    private static final class GearFourth extends Move.Quick {
        private GearFourth() {
            super("gear_fourth", 1200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!Haki.isActive(caster, HakiType.ARMAMENT)) {
                tell(caster, "message.crazypiece.haki.needs_armament");
            } else if (gear(caster) == Form.SHRUNK || gear(caster) == Form.GEAR_FOURTH) {
                tell(caster, "message.crazypiece.gomu.busy_gear");
            } else {
                Fx.burst(Hits.level(caster), GomuFx.GEAR_FOURTH, new FxAnchor.Ground(caster.getId()), null, 1);
                Forms.set(caster, Form.GEAR_FOURTH);
            }
        }
    }

    /** Il pugno rientra nel braccio come una molla e si scarica da vicino su Doflamingo, capitolo 784. */
    private static final class KongGun extends Move.Charged {
        private KongGun() {
            super("kong_gun", 160, GomuFx.KONG_GUN_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (gear(caster) != Form.GEAR_FOURTH) {
                tell(caster, "message.crazypiece.gomu.needs_gear_fourth");
                return;
            }
            Vec3 to = aim(caster, 9);
            stretch(caster, GomuFx.KONG_GUN, to, 0.6f + 0.4f * charge);
            land(caster, GomuFx.KONG_GUN, to, 1.2, Mth.lerp(charge, 9, 17), Aim.look(caster).scale(1.5 + 2 * charge).add(0, 0.4, 0));
        }
    }
}
