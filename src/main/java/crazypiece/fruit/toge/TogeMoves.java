package crazypiece.fruit.toge;

import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.util.Mth;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Le mosse di Miss Doublefinger. Stile: un muro non ti ripara, e chi la tocca si punge. La ricerca è in docs/frutti/toge.md. */
public final class TogeMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("toge_spike"));
    /** Quanto la alzano da terra gli aculei sotto i piedi. */
    static final double STILTS = 1.4;

    private static final Move DOUBLE = new DoubleStinger();
    private static final Move SEWING = new SewingStinger();
    private static final Move HEDGEHOG = new StingerHedgehog();

    public static final List<Move> ALL = List.of(new StingerFinger(), DOUBLE, SEWING, HEDGEHOG, new StingerStep(),
            new TogeDoping(), new StingerFlail(), new SeaUrchinStinger());

    private TogeMoves() {}

    static boolean hasSpikesOut(LivingEntity owner) {
        return MoveUse.isUsing(owner, DOUBLE) || MoveUse.isUsing(owner, SEWING) || MoveUse.isUsing(owner, HEDGEHOG);
    }

    /** La stoffa davanti la costringe a ritirare gli aculei, qualunque mossa sia. */
    private static boolean isSnagged(LivingEntity caster, double reach) {
        Vec3 eye = caster.getEyePosition();
        Vec3 low = eye.subtract(0, caster.getBbHeight() * 0.5, 0), way = Aim.look(caster).scale(reach);
        if (Thrust.between(caster.level(), eye, eye.add(way)) != Thrust.SNAGGED
                && Thrust.between(caster.level(), low, low.add(way)) != Thrust.SNAGGED) return false;
        Blows.tell(caster, "toge.snagged");
        Blows.burst(caster, TogeFx.SNAG, null, 1);
        return true;
    }

    private static boolean stab(LivingEntity caster, LivingEntity victim, float damage) {
        if (Thrust.between(caster.level(), caster.getEyePosition(), Blows.centerOf(victim)) != Thrust.REACHES
                || !Blows.hurt(caster, victim, DAMAGE, damage)) return false;
        Blows.burstAt(caster, TogeFx.PRICK, Blows.centerOf(victim), 1);
        return true;
    }

    private static void pierceWall(LivingEntity caster, double reach) {
        Vec3 hole = Thrust.hole(caster, reach);
        if (hole != null) Fx.burst(Hits.level(caster), TogeFx.HOLES, new FxAnchor.Point(hole, 0, 0), hole.add(Aim.look(caster)), 1);
    }

    /** Dieci aghi dalle dita, capitolo 191: passano un muro spesso un blocco. */
    private static final class StingerFinger extends Move.Quick {
        private static final double REACH = 6;

        private StingerFinger() {
            super("stinger_finger", 40);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, TogeFx.STINGER_FINGER, null, 1);
            Ongoing.start(age -> {
                if (age < 2) return false;
                if (isSnagged(caster, REACH)) return true;
                pierceWall(caster, REACH);
                for (LivingEntity victim : Blows.ahead(caster, REACH, 0.93)) stab(caster, victim, 7);
                return true;
            });
        }
    }

    /** Le mani diventano due aculei, capitolo 191. */
    private static final class DoubleStinger extends Move.Sustained {
        private DoubleStinger() {
            super("double_stinger", 140, TogeFx.DOUBLE_STINGER, 3, 40);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % 4 != 0) return;
            if (isSnagged(caster, 4)) {
                MoveUse.interrupt(caster);
                return;
            }
            pierceWall(caster, 4);
            for (LivingEntity victim : Blows.ahead(caster, 4, 0.85)) stab(caster, victim, 2.8f);
        }
    }

    /** I piedi diventano trampoli, capitolo 191: corre in alto e cuce il terreno. */
    private static final class SewingStinger extends Move.Sustained {
        private SewingStinger() {
            super("sewing_stinger", 200, TogeFx.SEWING_STINGER, 4, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % 4 != 0) return;
            Vec3 feet = caster.position(), ground = feet.subtract(0, STILTS + 0.3, 0);
            if (Thrust.between(caster.level(), feet.add(0, 0.2, 0), ground) == Thrust.SNAGGED) {
                Blows.tell(caster, "toge.snagged");
                Blows.burst(caster, TogeFx.SNAG, null, 1);
                MoveUse.interrupt(caster);
                return;
            }
            Blows.burstAt(caster, TogeFx.STITCH, feet.subtract(0, STILTS, 0).add(Blows.ahead(caster).yRot(tick % 8 == 0 ? 1.4f : -1.4f).scale(0.25)), 1);
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.5, 0, 0.5).expandTowards(0, -STILTS - 0.3, 0))) {
                if (!Blows.hurt(caster, victim, DAMAGE, 3.5f)) continue;
                Blows.burstAt(caster, TogeFx.PRICK, victim.getEyePosition(), 1);
            }
        }
    }

    /** Si chiude a palla e rotola, capitolo 191. */
    private static final class StingerHedgehog extends Move.Sustained {
        private static final int TICKS_BETWEEN = 8;
        /** Quando ognuno è stato punto: la palla è veloce, e guardare ogni tanto la farebbe passare attraverso. */
        private static final Map<LivingEntity, Long> LAST = PerBody.map();

        private StingerHedgehog() {
            super("stinger_hedgehog", 240, TogeFx.STINGER_HEDGEHOG, 5, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick % 4 == 0 && isSnagged(caster, 1.4)) {
                MoveUse.interrupt(caster);
                return;
            }
            long now = caster.level().getGameTime();
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.9, 0.2, 0.9))) {
                if (now - LAST.getOrDefault(victim, now - TICKS_BETWEEN) < TICKS_BETWEEN) continue;
                LAST.put(victim, now);
                if (!stab(caster, victim, 4.5f)) continue;
                Hits.push(victim, victim.position().subtract(caster.position()).multiply(1, 0, 1).normalize().scale(0.4).add(0, 0.15, 0));
            }
        }
    }

    /** La suola piena di aculei, capitolo 191: peggio per chi è già a terra. */
    private static final class StingerStep extends Move.Quick {
        private static final float ON_THE_GROUND = 1.8f;

        private StingerStep() {
            super("stinger_step", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, TogeFx.STINGER_STEP, null, 1);
            Ongoing.start(age -> {
                if (age < 3) return false;
                Vec3 foot = caster.position().add(Blows.ahead(caster).scale(1.3));
                if (Thrust.between(caster.level(), foot.add(0, 0.9, 0), foot.subtract(0, 0.15, 0)) == Thrust.SNAGGED) {
                    Blows.burst(caster, TogeFx.SNAG, null, 1);
                    return true;
                }
                Blows.burstAt(caster, TogeFx.STITCH, foot, 2.2f);
                for (LivingEntity victim : Blows.around(caster, foot, 1.5)) stab(caster, victim, Blows.isDown(victim) ? 7 * ON_THE_GROUND : 7);
                return true;
            });
        }
    }

    /** Si punge le spalle, capitolo 192: i muscoli si gonfiano. Costa sangue ma non la uccide. */
    private static final class TogeDoping extends Move.Quick {
        private static final float COST = 4;

        private TogeDoping() {
            super("toge_doping", 900);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (caster.getHealth() <= COST + 1) {
                Blows.tell(caster, "toge.too_weak");
                return;
            }
            caster.setHealth(caster.getHealth() - COST);
            Blows.onGround(caster, TogeFx.TOGE_DOPING, 1);
            Forms.set(caster, Form.TOGE_DOPED);
        }
    }

    /** Le braccia gonfie diventano due mazze chiodate, capitolo 192. */
    private static final class StingerFlail extends Move.Charged {
        private StingerFlail() {
            super("stinger_flail", 140, TogeFx.STINGER_FLAIL_CHARGE, 12);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (Forms.of(caster) != Form.TOGE_DOPED) {
                Blows.tell(caster, "toge.needs_doping");
                return;
            }
            if (isSnagged(caster, 3)) return;
            Vec3 center = caster.position().add(0, 1, 0);
            Blows.onGround(caster, TogeFx.STINGER_FLAIL, 1);
            for (LivingEntity victim : Blows.around(caster, center, 5)) {
                if (!stab(caster, victim, Mth.lerp(charge, 8, 15))) continue;
                Hits.push(victim, victim.position().subtract(caster.position()).multiply(1, 0, 1).normalize().scale(1 + charge).add(0, 0.45, 0));
            }
        }
    }

    /** I capelli diventano un riccio di mare, capitolo 193: una carica breve a testa bassa. */
    private static final class SeaUrchinStinger extends Move.Quick {
        private static final int TICKS = 8;

        private SeaUrchinStinger() {
            super("sea_urchin_stinger", 180);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 way = Blows.ahead(caster);
            Set<LivingEntity> hit = new HashSet<>();
            Blows.burst(caster, TogeFx.SEA_URCHIN_STINGER, null, 1);
            Ongoing.start(age -> {
                boolean over = !caster.isAlive() || age >= TICKS || age > 2 && caster.horizontalCollision || isSnagged(caster, 1.3);
                caster.setDeltaMovement(way.x * (over ? 0.05 : 0.9), caster.getDeltaMovement().y, way.z * (over ? 0.05 : 0.9));
                caster.hurtMarked = true;
                if (over) return true;
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.5, 0, 0.5).expandTowards(way))) {
                    if (hit.add(victim) && stab(caster, victim, 9)) Hits.push(victim, way.scale(0.7).add(0, 0.3, 0));
                }
                return false;
            });
        }
    }
}
