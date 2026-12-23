package crazypiece.fruit.bomu;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.FxCue;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.projectile.LargeFireball;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.item.PrimedTnt;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.function.Consumer;
import java.util.List;
import java.util.Map;

/** Le mosse di Mr. 5. Stile: resta vicino e fai saltare tutto, lo scoppio ferisce solo gli altri. La ricerca è in docs/frutti/bomu.md. */
public final class BomuMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("bomu_blast"));

    /** Un esplosivo in volo, che un altro Mr. 5 può ingoiare. */
    private static final class Shell {
        final LivingEntity owner;
        Vec3 pos;
        boolean eaten;

        Shell(LivingEntity owner, Vec3 pos) {
            this.owner = owner;
            this.pos = pos;
        }
    }

    private static final List<Shell> FLYING = new ArrayList<>();
    private static final Map<LivingEntity, LivingEntity> HUGGED = PerBody.map();

    public static final List<Move> ALL = List.of(new NoseFancyCannon(), new NoseFancyDouble(), new KickyBomb(),
            new BreezeBreathBomb(), new ZenshinKibaku(), new SwallowBlast(), new BlastFists());

    private BomuMoves() {}

    static void letGo(LivingEntity caster) {
        HUGGED.remove(caster);
    }

    /** Uno scoppio che ferisce e spinge ma non rompe blocchi. Chi è fatto di bombe non lo sente, e quindi non vola via. */
    static @Nullable LivingEntity explode(LivingEntity caster, Vec3 center, double radius, float damage, double push) {
        Blows.burstAt(caster, BomuFx.BLAST, center, (float) radius / 3);
        return harm(caster, center, radius, damage, push, 0.35);
    }

    private static @Nullable LivingEntity harm(LivingEntity caster, Vec3 center, double radius, float damage, double push, double lift) {
        Heat.spark(Hits.level(caster), AABB.ofSize(center, 0, 0, 0).inflate(radius));
        return Blows.blast(caster, center, radius, DAMAGE, damage, push, lift);
    }

    /** Il proiettile va dritto e scoppia sul primo che tocca. */
    private static void fire(LivingEntity caster, FxCue cue, Vec3 to, int delay, Consumer<Vec3> boom) {
        Vec3 from = caster.getEyePosition();
        var shell = new Shell(caster, from);
        FLYING.add(shell);
        int travel = cue.travelTicks();
        Ongoing.start(late -> {
            int age = late - delay;
            if (age < 0) return false;
            Vec3 start = shell.pos, end = from.lerp(to, Math.min((age + 1.0) / travel, 1));
            boolean arrived = age + 1 >= travel;
            for (LivingEntity victim : Hits.targets(caster, new AABB(start, end).inflate(0.4))) {
                if (victim.getBoundingBox().inflate(0.4).clip(start, end).isEmpty() && !victim.getBoundingBox().inflate(0.4).contains(start)) continue;
                end = Blows.centerOf(victim);
                arrived = true;
                break;
            }
            shell.pos = end;
            if (!shell.eaten && !arrived) return false;
            FLYING.remove(shell);
            if (!shell.eaten) boom.accept(end);
            return true;
        });
    }

    /** Dito al naso e schiocco, capitolo 110. */
    private static final class NoseFancyCannon extends Move.Quick {
        private NoseFancyCannon() {
            super("nose_fancy_cannon", 40);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 to = Aim.end(caster, caster.getEyePosition(), 28);
            Blows.burst(caster, BomuFx.NOSE_FANCY_CANNON, to, 1);
            fire(caster, BomuFx.NOSE_FANCY_CANNON, to, 0, at -> explode(caster, at, 3, 9, 0.8));
        }
    }

    /** Capitolo 124: il primo scoppio lancia in aria, il secondo arriva lì. */
    private static final class NoseFancyDouble extends Move.Quick {
        private static final int APART = 6;

        private NoseFancyDouble() {
            super("nose_fancy_double", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 to = Aim.end(caster, caster.getEyePosition(), 28);
            Blows.burst(caster, BomuFx.NOSE_FANCY_DOUBLE, to, 1);
            fire(caster, BomuFx.NOSE_FANCY_DOUBLE, to, 0, at -> {
                Blows.burstAt(caster, BomuFx.BLAST, at, 0.8f);
                LivingEntity thrown = harm(caster, at, 2.5, 7, 0.1, 0.85);
                Ongoing.start(age -> {
                    if (age < APART) return false;
                    explode(caster, thrown == null ? at : Blows.centerOf(thrown), 3, 9, 1.1);
                    return true;
                });
            });
        }
    }

    /** Un calcio alto che scoppia sul bersaglio, capitolo 120. */
    private static final class KickyBomb extends Move.Quick {
        private KickyBomb() {
            super("kicky_bomb", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 3);
            Vec3 at = victim == null ? caster.getEyePosition().add(Aim.look(caster).scale(1.6)) : Blows.centerOf(victim);
            Blows.burst(caster, BomuFx.KICKY_BOMB, at, 1);
            Ongoing.start(age -> {
                if (age < 2) return false;
                harm(caster, at, 1.4, 9, 2.4, 0.65);
                return true;
            });
        }
    }

    /** Il respiro nel tamburo della rivoltella, capitolo 124: sei colpi che nessuno vede. */
    private static final class BreezeBreathBomb extends Move.Sustained {
        private static final int TICKS_BETWEEN = 10;

        private BreezeBreathBomb() {
            super("breeze_breath_bomb", 280, BomuFx.BREEZE_BREATH_BOMB, 10, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % TICKS_BETWEEN != 0) return;
            Vec3 to = Aim.end(caster, caster.getEyePosition(), 40);
            Blows.burst(caster, BomuFx.BREATH_SHOT, to, 1);
            fire(caster, BomuFx.BREATH_SHOT, to, 0, at -> explode(caster, at, 2, 5, 0.5));
        }
    }

    /** Abbraccia e fa saltare tutto il corpo, capitolo 126. Nel manga Zoro lo ferma prima: un colpo libera la vittima. */
    private static final class ZenshinKibaku extends Move.Quick {
        private static final int FUSE = 20;

        private ZenshinKibaku() {
            super("zenshin_kibaku", 600);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 2.5);
            if (victim == null || !Blows.canHold(caster, victim)) return;
            HUGGED.put(caster, victim);
            Blows.burst(caster, BomuFx.ZENSHIN_KIBAKU, null, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive() || !victim.isAlive() || caster.level() != victim.level() || HUGGED.get(caster) != victim) {
                    HUGGED.remove(caster, victim);
                    victim.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                    return true;
                }
                Blows.pin(victim, 4);
                Blows.pin(caster, 4);
                Vec3 beside = caster.position().add(Blows.ahead(caster).scale(0.8)).subtract(victim.position());
                if (beside.length() > 0.3) {
                    victim.setDeltaMovement(beside.scale(0.4));
                    victim.hurtMarked = true;
                }
                if (age < FUSE) return false;
                HUGGED.remove(caster);
                Blows.onGround(caster, BomuFx.ZENSHIN_BLAST, 1);
                harm(caster, Blows.centerOf(caster), 6, 26, 1.8, 0.7);
                return true;
            });
        }
    }

    /** Mangia ciò che sta per scoppiare, capitolo 123. Con il fuoco invece si brucia, come con il Tabasco di Usop al 126. */
    private static final class SwallowBlast extends Move.Quick {
        private static final double REACH = 5;

        private SwallowBlast() {
            super("swallow_blast", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 mouth = caster.getEyePosition();
            for (Shell shell : FLYING) {
                if (shell.owner == caster || shell.pos.distanceTo(mouth) > REACH) continue;
                shell.eaten = true;
                Blows.burst(caster, BomuFx.SWALLOW_BLAST, shell.pos, 1);
                return;
            }
            Entity food = caster.level().getEntities(caster, caster.getBoundingBox().inflate(REACH), SwallowBlast::isFood).stream()
                    .min(Comparator.comparingDouble(entity -> entity.distanceToSqr(caster))).orElse(null);
            if (food == null) {
                Blows.tell(caster, "bomu.nothing_to_swallow");
                return;
            }
            Blows.burst(caster, BomuFx.SWALLOW_BLAST, food.position(), 1);
            food.discard();
            if (!(food instanceof SmallFireball)) return;
            caster.invulnerableTime = 0;
            caster.igniteForSeconds(4);
            caster.hurt(caster.damageSources().inFire(), 4);
        }

        private static boolean isFood(Entity entity) {
            return entity instanceof PrimedTnt || entity instanceof LargeFireball || entity instanceof SmallFireball;
        }
    }

    /** Una richiesta di federico: per dodici secondi lo scoppio sta nei pugni e nella spada. Che cosa fa un colpo lo decide {@link BomuBody}. */
    private static final class BlastFists extends Move.Quick {
        private BlastFists() {
            super("blast_fists", 500);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.onGround(caster, BomuFx.BLAST_FISTS_ON, 1);
            Forms.set(caster, Form.BOMU_FISTS);
        }
    }
}