package crazypiece.fruit.supa;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EquipmentSlot;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.util.Mth;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Le mosse di Mr. 1. Stile: lascia che la spada rimbalzi, poi taglia mentre è scoperto. La ricerca è in docs/frutti/supa.md. */
public final class SupaMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("supa_blade"));

    /** Quando lo Spiral Hollow di ognuno ha morso l'ultima volta. */
    private static final Map<LivingEntity, Long> LAST_HOLLOW = PerBody.map();
    private static final Move SPIDER = new Spider();

    public static final List<Move> ALL = List.of(SPIDER, new SparklingDaisy(), new SparClaw(), new SpiralHollow(),
            new SparBreak(), new AtomicSpar(), new AtomicSpurt());

    private SupaMoves() {}

    static boolean isSpider(LivingEntity owner) {
        return MoveUse.isUsing(owner, SPIDER);
    }

    /** Fermo a braccia aperte, senza guardia: è il corpo la guardia, capitolo 193. */
    private static final class Spider extends Move.Sustained {
        private Spider() {
            super("spider", 200, SupaFx.SPIDER, 4, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.pin(caster, 3);
        }
    }

    /** Palmi uniti e dita aperte, capitolo 194: un ventaglio di tagli che si allarga volando. */
    private static final class SparklingDaisy extends Move.Charged {
        private static final double FACING = 0.8;

        private SparklingDaisy() {
            super("sparkling_daisy", 160, SupaFx.SPARKLING_DAISY_CHARGE, 12);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            double range = Mth.lerp(charge, 6, 14);
            Vec3 from = caster.getEyePosition(), look = Aim.look(caster);
            int travel = SupaFx.SPARKLING_DAISY.travelTicks();
            Set<LivingEntity> hit = new HashSet<>();
            Blows.burst(caster, SupaFx.SPARKLING_DAISY, from.add(look.scale(range)), 1);
            Ongoing.start(age -> {
                double reached = range * (age + 1) / travel;
                for (LivingEntity victim : Hits.targets(caster, AABB.ofSize(from, 0, 0, 0).inflate(reached + 1))) {
                    Vec3 toward = Blows.centerOf(victim).subtract(from);
                    if (toward.length() - 0.5 > reached || toward.normalize().dot(look) < FACING || !caster.hasLineOfSight(victim) || !hit.add(victim)) continue;
                    if (!Blows.hurt(caster, victim, DAMAGE, Mth.lerp(charge, 6, 12))) continue;
                    Hits.push(victim, look.scale(0.5).add(0, 0.15, 0));
                    Blows.burstAt(caster, SupaFx.SLICE, Blows.centerOf(victim), 0.8f);
                }
                return age + 1 >= travel;
            });
        }
    }

    /** Una mano che si chiude ad artiglio, capitolo 194. */
    private static final class SparClaw extends Move.Quick {
        private static final int GRIP = 10;

        private SparClaw() {
            super("spar_claw", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, SupaFx.SPAR_CLAW, null, 1);
            Ongoing.start(age -> {
                if (age < 2) return false;
                LivingEntity victim = Aim.victim(caster, 3.5);
                if (victim == null) return true;
                if (Blows.isGuarding(victim, caster.position())) {
                    Blows.burst(victim, SupaFx.CLANG, null, 1);
                    return true;
                }
                if (Blows.hurt(caster, victim, DAMAGE, 7) && !BodyTrait.SLIPPERY.isOf(victim)) Blows.pin(victim, GRIP);
                return true;
            });
        }
    }

    /** Lame rotonde che girano intorno agli avambracci, capitolo 195: un trapano, che consuma anche la corazza. */
    private static final class SpiralHollow extends Move.Sustained {
        private static final int TICKS_BETWEEN = 4;
        private static final int ARMOR_WEAR = 6;

        private SpiralHollow() {
            super("spiral_hollow", 200, SupaFx.SPIRAL_HOLLOW, 5, 50);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % TICKS_BETWEEN != 0) return;
            for (LivingEntity victim : Blows.inSight(caster, 3, 0.7)) {
                if (!Blows.hurt(caster, victim, DAMAGE, 2.4f)) continue;
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    if (slot.isArmor()) victim.getItemBySlot(slot).hurtAndBreak(ARMOR_WEAR, victim, slot);
                }
                Blows.slow(victim, 8, 2);
                Blows.burst(caster, SupaFx.HOLLOW_BITE, Blows.centerOf(victim), 1);
                LAST_HOLLOW.put(caster, caster.level().getGameTime());
            }
        }
    }

    /** Dieci tagli orizzontali con le due braccia, capitolo 195. Solo su chi è già stato aperto dallo Spiral Hollow. */
    private static final class SparBreak extends Move.Quick {
        private static final int WINDOW = 40;
        private static final int CUTS = 10;

        private SparBreak() {
            super("spar_break", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Long last = LAST_HOLLOW.get(caster);
            if (last == null || caster.level().getGameTime() - last > WINDOW) {
                Blows.tell(caster, "supa.needs_hollow");
                return;
            }
            LAST_HOLLOW.remove(caster);
            Blows.burst(caster, SupaFx.SPAR_BREAK, null, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                for (LivingEntity victim : Blows.inSight(caster, 4, 0.6)) {
                    if (!Blows.hurt(caster, victim, DAMAGE, 2.2f)) continue;
                    if (age == CUTS - 1) Hits.push(victim, Blows.ahead(caster).scale(1.2).add(0, 0.35, 0));
                }
                return age >= CUTS - 1;
            });
        }
    }

    /** Le braccia incrociate si aprono, capitolo 195: un taglio a X che vola e taglia anche ciò che gli lanciano contro. */
    private static final class AtomicSpar extends Move.Quick {
        private static final double WIDTH = 1.6;

        private AtomicSpar() {
            super("atomic_spar", 180);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 from = caster.getEyePosition(), to = Aim.end(caster, from, 28);
            int travel = SupaFx.ATOMIC_SPAR.travelTicks();
            Vec3 look = Aim.look(caster);
            Set<LivingEntity> hit = new HashSet<>();
            Blows.burst(caster, SupaFx.ATOMIC_SPAR, to, 1);
            Ongoing.start(age -> {
                Vec3 start = from.lerp(to, (double) age / travel), end = from.lerp(to, (age + 1.0) / travel);
                AABB path = new AABB(start, end).inflate(WIDTH);
                for (Projectile thrown : caster.level().getEntitiesOfClass(Projectile.class, path, thrown -> thrown.getOwner() != caster)) {
                    Blows.burstAt(caster, SupaFx.CLANG, thrown.position(), 0.6f);
                    thrown.discard();
                }
                for (LivingEntity victim : Hits.targets(caster, path)) {
                    AABB body = victim.getBoundingBox().inflate(WIDTH / 2);
                    if (!body.contains(start) && body.clip(start, end).isEmpty() || !hit.add(victim) || !Blows.hurt(caster, victim, DAMAGE, 13)) continue;
                    Hits.push(victim, look.scale(0.7).add(0, 0.2, 0));
                    Blows.burstAt(caster, SupaFx.SLICE, Blows.centerOf(victim), 1.2f);
                }
                return age + 1 >= travel;
            });
        }
    }

    /** Lame sotto i piedi, capitolo 195: pattina dritto sul terreno attraverso chi trova. */
    private static final class AtomicSpurt extends Move.Charged {
        private static final double SPEED = 1.6;
        private static final int LONGEST = 40;

        private AtomicSpurt() {
            super("atomic_spurt", 400, SupaFx.ATOMIC_SPURT_CHARGE, 16);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (!caster.onGround()) {
                Blows.tell(caster, "needs_ground");
                return;
            }
            Vec3 way = Blows.ahead(caster), from = caster.position();
            double range = Mth.lerp(charge, 14, LONGEST);
            Set<LivingEntity> hit = new HashSet<>();
            Blows.burst(caster, SupaFx.ATOMIC_SPURT, null, 1);
            Ongoing.start(age -> {
                double gone = caster.position().subtract(from).horizontalDistance();
                // Oltre il bordo non vola: le lame non toccano più niente e cade.
                boolean over = age > 2 && !caster.onGround();
                if (!caster.isAlive() || gone >= range || over || age > LONGEST || age > 2 && caster.horizontalCollision) {
                    caster.setDeltaMovement(way.scale(over ? 0.25 : 0.05));
                    caster.hurtMarked = true;
                    return true;
                }
                caster.setDeltaMovement(way.x * SPEED, -0.1, way.z * SPEED);
                caster.hurtMarked = true;
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.6, 0, 0.6).expandTowards(way.scale(SPEED)))) {
                    if (!hit.add(victim) || !Blows.hurt(caster, victim, DAMAGE, Mth.lerp(charge, 8, 14))) continue;
                    Blows.burstAt(caster, SupaFx.SLICE, Blows.centerOf(victim), 1);
                }
                return false;
            });
        }
    }
}
