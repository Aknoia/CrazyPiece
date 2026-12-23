package crazypiece.fruit.goro;

import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.combat.Relocate;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Le mosse di Enel viste nel manga che non hanno bisogno dell'Arca Maxim. Stile: assassino. Sceglie un punto lontano,
 * colpisce e non è più lì: niente aree che durano, niente difese.
 */
public final class GoroMoves {
    public static final List<Move> ALL = List.of(
            new LightningStep(), new ElThor(), new Vari(), new Hino(), new Kiten(), new Kari(), new Jamboule(), new Amaru());

    private GoroMoves() {}

    private static Vec3 centerOf(LivingEntity body) {
        return body.getBoundingBox().getCenter();
    }

    /** Il corpo di fulmine arriva all'istante: Enel appare alle spalle di chi lo cerca, capitolo 265. Il nome è della mod. */
    private static final class LightningStep extends Move.Quick {
        private static final double RANGE = 24;

        private LightningStep() {
            super("lightning_step", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 from = centerOf(caster);
            LivingEntity victim = Aim.victim(caster, RANGE);
            Vec3 wanted = Aim.end(caster, caster.getEyePosition(), RANGE);
            float yaw = caster.getYRot();
            if (victim != null) {
                Vec3 back = Vec3.directionFromRotation(0, victim.getYHeadRot()).reverse();
                wanted = victim.position().add(back.scale((victim.getBbWidth() + caster.getBbWidth()) / 2 + 0.8));
                yaw = victim.getYHeadRot();
            }
            Relocate.move(caster, wanted, yaw, victim == null ? caster.getXRot() : 0).ifPresent(feet ->
                    Fx.burst(Hits.level(caster), GoroFx.STEP, new FxAnchor.Point(from, 0, 0), centerOf(caster), 1));
        }
    }

    /** Scarica dalle mani, da un milione a 200 milioni di volt. */
    private static final class Vari extends Move.Charged {
        private static final double REACH = 5;
        private static final double MIN_FACING = 0.4;

        private Vari() {
            super("vari", 50, GoroFx.VARI_CHARGE, 40);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            ServerLevel level = Hits.level(caster);
            Vec3 look = Aim.look(caster);
            Vec3 hands = caster.getEyePosition().add(look.scale(0.7)).add(0, -0.3, 0);
            float power = 0.5f + charge;
            boolean hit = false;
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH))) {
                Vec3 to = centerOf(victim).subtract(hands);
                if (victim.distanceTo(caster) > REACH || to.normalize().dot(look) < MIN_FACING
                        || !caster.hasLineOfSight(victim)) continue;
                Lightning.strike(caster, victim, 4 + 18 * charge);
                Fx.burst(level, GoroFx.VARI, new FxAnchor.Body(caster.getId(), -0.4f), centerOf(victim), power);
                hit = true;
            }
            if (!hit) Fx.burst(level, GoroFx.VARI, new FxAnchor.Body(caster.getId(), -0.4f), Aim.end(caster, hands, 3), power);
        }
    }

    /** Il fulmine scalda l'aria fino a farla scoppiare: spazza via fiamme e proiettili, come contro Wiper. */
    private static final class Kari extends Move.Quick {
        private static final double RADIUS = 6;

        private Kari() {
            super("kari", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            Vec3 center = centerOf(caster);
            AABB area = AABB.ofSize(center, 0, 0, 0).inflate(RADIUS);
            Fx.burst(level, GoroFx.KARI, new FxAnchor.Body(caster.getId()), null, 1);
            caster.clearFire();
            level.getEntitiesOfClass(Projectile.class, area, projectile -> projectile.getOwner() != caster)
                    .forEach(Projectile::discard);
            BlockPos.betweenClosedStream(area).filter(pos -> level.getBlockState(pos).getBlock() instanceof BaseFireBlock)
                    .map(BlockPos::immutable).toList().forEach(pos -> level.removeBlock(pos, false));
            for (LivingEntity victim : Hits.targets(caster, area)) {
                Vec3 out = centerOf(victim).subtract(center);
                if (out.length() > RADIUS + victim.getBbWidth() / 2) continue;
                Lightning.strike(caster, victim, 6);
                Hits.push(victim, out.multiply(1, 0, 1).normalize().scale(1.2).add(0, 0.35, 0));
            }
        }
    }

    /** Il giudizio dal cielo. Mirando in alto parte invece dalla mano, in avanti. */
    private static final class ElThor extends Move.Charged {
        private static final double RANGE = 64;
        private static final double BEAM_RANGE = 48;
        private static final float LOOKING_UP = -25;
        /** Quando la colonna tocca terra: lo stesso istante è scritto nell'effetto. */
        private static final int STRIKE_AT = 6;
        private static final int TICKS_BETWEEN_PULSES = 4;
        private static final int PULSES = 3;
        private static final double RADIUS = 3;
        private static final double HEIGHT = 30;
        private static final float DAMAGE = 9;

        private ElThor() {
            super("el_thor", 240, GoroFx.EL_THOR_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            float power = 0.4f + 0.6f * charge;
            ServerLevel level = Hits.level(caster);
            if (caster.getXRot() < LOOKING_UP) {
                Vec3 from = caster.getEyePosition();
                Vec3 to = Aim.end(caster, from, BEAM_RANGE);
                Fx.burst(level, GoroFx.EL_THOR_BEAM, new FxAnchor.Body(caster.getId(), -0.2f), to, power);
                pulse(() -> Lightning.strikeLine(caster, from, to, RADIUS * power / 2, DAMAGE * power));
                return;
            }
            Vec3 ground = ground(caster);
            FxAnchor hand = new FxAnchor.Body(caster.getId(), 0.7f);
            Fx.burst(level, GoroFx.EL_THOR_CALL, hand, caster.getEyePosition().add(0, HEIGHT, 0), 1);
            Fx.burst(level, GoroFx.EL_THOR, new FxAnchor.Point(ground, 0, 0), null, power);
            pulse(() -> {
                double radius = RADIUS * power;
                AABB column = new AABB(ground, ground).inflate(radius, 1, radius).expandTowards(0, HEIGHT, 0);
                for (LivingEntity victim : Hits.targets(caster, column)) {
                    double away = victim.position().subtract(ground).horizontalDistance();
                    if (away <= radius + victim.getBbWidth() / 2) Lightning.strike(caster, victim, DAMAGE * power);
                }
            });
        }

        private static void pulse(Runnable strike) {
            Ongoing.start(age -> {
                int since = age - STRIKE_AT;
                if (since < 0) return false;
                if (since % TICKS_BETWEEN_PULSES == 0) strike.run();
                return since >= TICKS_BETWEEN_PULSES * (PULSES - 1);
            });
        }

        /** Sotto il nemico mirato, o sotto il punto guardato. */
        private static Vec3 ground(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, RANGE);
            Vec3 point = victim != null ? victim.position().add(0, 0.1, 0) : Aim.end(caster, caster.getEyePosition(), RANGE);
            Vec3 above = point.subtract(Aim.look(caster).multiply(1, 0, 1).normalize().scale(0.1));
            return caster.level().clip(new ClipContext(above, above.add(0, -RANGE, 0), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.ANY, caster)).getLocation();
        }
    }

    /** Il primo tamburo: un'aquila da 30 milioni di volt piomba sul nemico più vicino a dove si guarda. */
    private static final class Hino extends Move.Quick {
        private static final double RANGE = 40;
        private static final double MIN_FACING = 0.94;
        private static final double BLAST = 2.5;

        private Hino() {
            super("hino", 140);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            beatDrums(caster);
            LivingEntity prey = prey(caster);
            Vec3 from = caster.getEyePosition().add(0, 1.6, 0);
            Vec3 to = prey != null ? centerOf(prey) : Aim.end(caster, caster.getEyePosition(), RANGE);
            Fx.burst(level, GoroFx.HINO, new FxAnchor.Point(from, 0, 0), to, 1);
            Ongoing.start(age -> {
                if (age < GoroFx.HINO.travelTicks()) return false;
                for (LivingEntity victim : Hits.targets(caster, AABB.ofSize(to, 0, 0, 0).inflate(BLAST))) {
                    if (victim.getBoundingBox().distanceToSqr(to) <= BLAST * BLAST) Lightning.strike(caster, victim, 12);
                }
                return true;
            });
        }

        private static @Nullable LivingEntity prey(LivingEntity caster) {
            Vec3 eye = caster.getEyePosition();
            Vec3 look = Aim.look(caster);
            LivingEntity best = null;
            double facing = MIN_FACING;
            for (LivingEntity near : Hits.targets(caster, new AABB(eye, eye.add(look.scale(RANGE))).inflate(RANGE / 3))) {
                Vec3 to = centerOf(near).subtract(eye);
                double dot = to.normalize().dot(look);
                if (dot <= facing || to.length() > RANGE || !caster.hasLineOfSight(near)) continue;
                facing = dot;
                best = near;
            }
            return best;
        }
    }

    /** Una bestia di fulmine che corre sul terreno e ne segue la forma. Enel contro Zoro. */
    private static final class Kiten extends Move.Quick {
        private static final int STEPS = 9;
        private static final double STEP = 2.8;
        private static final double MAX_CLIMB = 2.5;
        private static final double MAX_DROP = 6;

        private Kiten() {
            super("kiten", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            beatDrums(caster);
            Vec3 forward = Vec3.directionFromRotation(0, Aim.yaw(caster)).scale(STEP);
            Vec3[] at = {caster.position().add(0, 0.6, 0)};
            Set<LivingEntity> bitten = new HashSet<>();
            int ticks = GoroFx.KITEN.travelTicks();
            Ongoing.start(age -> {
                if (age % ticks != 0) return false;
                Vec3 next = next(caster, at[0], forward);
                if (next == null) return true;
                Fx.burst(level, GoroFx.KITEN, new FxAnchor.Point(at[0], 0, 0), next, 1);
                for (LivingEntity victim : Hits.targets(caster, new AABB(at[0], next).inflate(1.1))) {
                    if (!bitten.add(victim)) continue;
                    Lightning.strike(caster, victim, 11);
                    Hits.push(victim, forward.normalize().scale(0.5).add(0, 0.35, 0));
                }
                at[0] = next;
                return age / ticks + 1 >= STEPS;
            });
        }

        /** Il prossimo appoggio; nullo davanti a un muro o a un vuoto. */
        private static @Nullable Vec3 next(LivingEntity caster, Vec3 at, Vec3 forward) {
            Vec3 over = at.add(forward).add(0, MAX_CLIMB, 0);
            var ground = caster.level().clip(new ClipContext(over, over.add(0, -MAX_CLIMB - MAX_DROP, 0),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, caster));
            if (ground.getType() == HitResult.Type.MISS || ground.isInside()) return null;
            return ground.getLocation().add(0, 0.6, 0);
        }
    }

    /** Due tamburi insieme: un drago da 60 milioni di volt attraversa tutto ciò che ha davanti. */
    private static final class Jamboule extends Move.Quick {
        private static final double RANGE = 34;
        private static final double RADIUS = 1.8;

        private Jamboule() {
            super("jamboule", 280);
        }

        @Override
        protected void cast(LivingEntity caster) {
            beatDrums(caster);
            Vec3 from = caster.getEyePosition();
            Vec3 to = Aim.end(caster, from, RANGE);
            int flight = GoroFx.JAMBOULE.travelTicks();
            Set<LivingEntity> burned = new HashSet<>();
            Fx.burst(Hits.level(caster), GoroFx.JAMBOULE, new FxAnchor.Body(caster.getId()), to, 1);
            Ongoing.start(age -> {
                Vec3 start = from.lerp(to, (double) age / flight);
                Vec3 end = from.lerp(to, (double) (age + 1) / flight);
                for (LivingEntity victim : Hits.targets(caster, new AABB(start, end).inflate(RADIUS))) {
                    if (burned.add(victim)) Lightning.strike(caster, victim, 20);
                }
                return age + 1 >= flight;
            });
        }
    }

    /** I tamburi compaiono sulla schiena solo mentre li batte: nel manga Enel li porta sempre. */
    private static void beatDrums(LivingEntity caster) {
        Fx.burst(Hits.level(caster), GoroFx.DRUMS, new FxAnchor.Body(caster.getId()), null, 1);
    }

    /** 200 milioni di volt: il corpo diventa un gigante di fulmine e ogni scarica è più forte. */
    private static final class Amaru extends Move.Quick {
        private Amaru() {
            super("amaru", 1800);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Fx.burst(Hits.level(caster), GoroFx.AMARU_START, new FxAnchor.Ground(caster.getId()), null, 1);
            Forms.set(caster, Form.AMARU);
        }
    }
}
