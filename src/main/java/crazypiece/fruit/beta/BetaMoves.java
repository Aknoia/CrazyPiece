package crazypiece.fruit.beta;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import net.minecraft.world.level.ClipContext;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.phys.EntityHitResult;
import crazypiece.combat.Grip;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.combat.Ongoing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Le mosse di Trebol. Stile: incolla tutto, tira, lancia, e alla fine accendi. La ricerca è in docs/frutti/beta.md. */
public final class BetaMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("beta_mucus"));
    static final ResourceKey<DamageType> BLAST = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("beta_blast"));

    public static final List<Move> ALL = List.of(new BetaChain(), new BetaMeteora(), new BetaLauncher(), new Hanamizu(), new BetaIgnite());

    private BetaMoves() {}

    /** Un filo che lega un nemico a lui o, da accovacciato, al suolo: capitoli 738 e 744. */
    private static final class BetaChain extends Move.Quick {
        private BetaChain() {
            super("beta_chain", 140);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, BetaFx.BETA_CHAIN, null, 1);
            LivingEntity victim = Aim.victim(caster, 24);
            if (victim == null || !Strand.tie(caster, victim, caster.isCrouching() ? victim.position().add(0, 0.1, 0) : null)) return;
            Blows.hurt(caster, victim, DAMAGE, 3);
            Mucus.stick(caster, victim, 2);
        }
    }

    /** Fa girare ciò che ha incollato e lo scaglia, capitolo 738. Nel manga è una nave: qui, senza nessuno attaccato, vola un masso finto. */
    private static final class BetaMeteora extends Move.Charged {
        private static final int TURNS_FOR = 24;
        private static final double WIDE = 4.5;

        private BetaMeteora() {
            super("beta_meteora", 440, BetaFx.BETA_METEORA_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Blows.burst(caster, BetaFx.BETA_METEORA, null, 1);
            LivingEntity victim = Strand.heldBy(caster);
            if (victim == null || !swing(caster, victim, charge)) hurl(caster, charge);
        }

        private static boolean swing(LivingEntity caster, LivingEntity victim, float charge) {
            // Un giocatore resta preso la metà: gira la metà, ma parte lo stesso.
            int turns = victim instanceof Player ? TURNS_FOR / 2 : TURNS_FOR;
            double start = Math.atan2(victim.getZ() - caster.getZ(), victim.getX() - caster.getX());
            return Grip.take(caster, victim, TURNS_FOR + 2, (held, age) -> {
                if (age >= turns) {
                    Strand.letGo(held);
                    fling(caster, held, charge);
                    return false;
                }
                double turn = start + Math.PI * 4 * age / TURNS_FOR;
                Vec3 wanted = caster.position().add(Math.cos(turn) * WIDE, 1.6, Math.sin(turn) * WIDE);
                Vec3 step = wanted.subtract(held.position());
                held.setDeltaMovement(step.length() > 2 ? step.normalize().scale(2) : step);
                held.hurtMarked = true;
                held.resetFallDistance();
                return true;
            });
        }

        private static void fling(LivingEntity caster, LivingEntity thrown, float charge) {
            thrown.setDeltaMovement(Aim.look(caster).scale(1.4 + charge).add(0, 0.35, 0));
            thrown.hurtMarked = true;
            Ongoing.start(age -> {
                if (!thrown.isAlive() || !caster.isAlive()) return true;
                boolean stopped = thrown.horizontalCollision || age > 3 && thrown.onGround();
                if (!stopped && age < 40) return false;
                land(caster, thrown.position().add(0, 0.6, 0), charge);
                return true;
            });
        }

        private static void hurl(LivingEntity caster, float charge) {
            LivingEntity aimed = Aim.victim(caster, 32);
            Vec3 to = aimed == null ? Aim.end(caster, caster.getEyePosition(), 32) : Blows.centerOf(aimed);
            Blows.burst(caster, BetaFx.BOULDER, to, 1);
            Ongoing.start(age -> {
                if (age < BetaFx.BOULDER.travelTicks()) return false;
                if (caster.isAlive()) land(caster, to.subtract(Aim.look(caster).scale(0.4)), charge);
                return true;
            });
        }

        private static void land(LivingEntity caster, Vec3 at, float charge) {
            Blows.burstAt(caster, BetaFx.CRASH, at, 1);
            Blows.blast(caster, at, 3.5, DAMAGE, 8 + 12 * charge, 0.9, 0.4);
        }
    }

    /** Palle di muco che si attaccano e aspettano, capitolo 780. */
    private static final class BetaLauncher extends Move.Sustained {
        private static final int TICKS_BETWEEN = 2;

        private BetaLauncher() {
            super("beta_launcher", 280, BetaFx.BETA_LAUNCHER, 4, 50);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % TICKS_BETWEEN != 0) return;
            var random = caster.getRandom();
            Vec3 from = caster.getEyePosition(), way = Aim.look(caster).add(random.nextGaussian() * 0.05, random.nextGaussian() * 0.04, random.nextGaussian() * 0.05);
            Vec3 end = caster.level().clip(new ClipContext(from, from.add(way.scale(26)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getLocation();
            EntityHitResult hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, from, end, new AABB(from, end).inflate(1),
                    body -> body instanceof LivingEntity && body.isAlive() && !body.isSpectator(), 0.4f);
            LivingEntity victim = hit == null ? null : (LivingEntity) hit.getEntity();
            Vec3 to = victim == null ? end : hit.getLocation();
            Blows.burst(caster, BetaFx.GLOB, to, 1);
            Ongoing.start(age -> {
                if (age < BetaFx.GLOB.travelTicks()) return false;
                if (!caster.isAlive()) return true;
                if (victim == null) {
                    if (!caster.level().noCollision(AABB.ofSize(to, 0.4, 0.4, 0.4))) Mucus.spill(caster, to);
                } else if (victim.isAlive() && !Blows.isGuarding(victim, from)) {
                    Blows.hurt(caster, victim, DAMAGE, 0.6f);
                    Mucus.stick(caster, victim, 1);
                }
                return true;
            });
        }
    }

    /** Dalle narici, dritto come una spada: capitolo 760. */
    private static final class Hanamizu extends Move.Quick {
        private Hanamizu() {
            super("hanamizu", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 from = caster.getEyePosition(), to = Aim.end(caster, from, 14);
            Blows.burst(caster, BetaFx.HANAMIZU, to, 1);
            Set<LivingEntity> already = new HashSet<>();
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                int flight = BetaFx.HANAMIZU.travelTicks();
                Vec3 a = from.lerp(to, (double) age / flight), b = from.lerp(to, Math.min((age + 1.0) / flight, 1));
                for (LivingEntity victim : Hits.targets(caster, new AABB(a, b).inflate(0.3))) {
                    if (victim.getBoundingBox().inflate(0.3).clip(a, b).isEmpty() && !victim.getBoundingBox().inflate(0.3).contains(a) || !already.add(victim)) continue;
                    if (Blows.isGuarding(victim, from)) return true;
                    if (Blows.hurt(caster, victim, DAMAGE, 9)) Mucus.stick(caster, victim, 1.5);
                }
                return age >= flight - 1;
            });
        }
    }

    /** L'accendino del capitolo 782. Il nome della mossa è della mod. */
    private static final class BetaIgnite extends Move.Quick {
        private static final int SPARK_AT = 8;

        private BetaIgnite() {
            super("beta_ignite", 500);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, BetaFx.BETA_IGNITE, null, 1);
            Ongoing.start(age -> {
                if (age < SPARK_AT) return false;
                if (caster.isAlive() && DevilFruit.isActive(caster)) Mucus.ignite(caster);
                return true;
            });
        }
    }
}
