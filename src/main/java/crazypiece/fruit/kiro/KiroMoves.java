package crazypiece.fruit.kiro;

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
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/** Le mosse di Miss Valentine. Stile: sali leggera, poi cadi addosso con tutto il peso. La ricerca è in docs/frutti/kiro.md. */
public final class KiroMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("kiro_weight"));

    public static final List<Move> ALL = List.of(new OneKilo(), new KiloPress(), new CrescendoStone(), new KiloGuillotine());

    private KiroMoves() {}

    /** L'ombrello aperto e un chilo appena, capitolo 112. */
    private static final class OneKilo extends Move.Quick {
        private OneKilo() {
            super("one_kilo", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            boolean light = Forms.of(caster) == Form.KIRO_LIGHT;
            if (!light) Blows.onGround(caster, KiroFx.ONE_KILO, 1);
            Forms.set(caster, light ? Form.NONE : Form.KIRO_LIGHT);
        }
    }

    /** Diecimila chili in caduta, capitolo 112. Più è alta, più fa male; se manca resta piantata. */
    private static final class KiloPress extends Move.Quick {
        private static final double LOWEST = 2.5;
        private static final int STUCK = 20;
        private static final int LONGEST_FALL = 100;

        private KiloPress() {
            super("kilo_press", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!caster.level().noCollision(caster, caster.getBoundingBox().expandTowards(0, -LOWEST, 0))) {
                Blows.tell(caster, "kiro.needs_height");
                return;
            }
            double top = caster.getY();
            Forms.set(caster, Form.KIRO_HEAVY);
            Blows.burst(caster, KiroFx.KILO_PRESS, null, 1);
            Ongoing.start(age -> {
                if (Forms.of(caster) != Form.KIRO_HEAVY) return true;
                if (age < 2 || !caster.onGround() && age < LONGEST_FALL) return false;
                boolean hit = land(caster, top - caster.getY());
                Ongoing.start(since -> {
                    if (since < (hit ? 0 : STUCK) && Forms.of(caster) == Form.KIRO_HEAVY) return false;
                    if (Forms.of(caster) == Form.KIRO_HEAVY) Forms.set(caster, Form.NONE);
                    return true;
                });
                return true;
            });
        }

        private static boolean land(LivingEntity caster, double fell) {
            float damage = (float) Math.min(5 + fell * 1.1, 34);
            double radius = Math.min(1.6 + fell * 0.12, 4);
            Blows.onGround(caster, KiroFx.CRATER, (float) radius / 2.5f);
            boolean hit = false;
            for (LivingEntity victim : Blows.around(caster, caster.position(), radius)) {
                if (!Blows.hurt(caster, victim, DAMAGE, damage)) continue;
                hit = true;
                Hits.push(victim, victim.position().subtract(caster.position()).multiply(1, 0, 1).normalize().scale(0.5).add(0, 0.35, 0));
            }
            return hit;
        }
    }

    /** Si siede sul nemico e pesa sempre di più, capitolo 125: 1, 10, 100, 200 chili. */
    private static final class CrescendoStone extends Move.Sustained {
        private static final float[] WEIGHTS = {1.5f, 3, 6, 9, 10};
        private static final int STEP = 20;
        private static final int LONGEST_ON_PLAYERS = 40;
        /** Oltre questa distanza qualcuno l'ha spostata. */
        private static final double OFF = 1.7;
        private static final Map<LivingEntity, LivingEntity> SEAT = PerBody.map();

        private CrescendoStone() {
            super("crescendo_stone", 300, KiroFx.CRESCENDO_STONE, 5, 100);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick == 0) {
                SEAT.remove(caster);
                LivingEntity victim = Aim.victim(caster, 2.5);
                if (victim != null && Blows.canHold(caster, victim)) SEAT.put(caster, victim);
            }
            LivingEntity seat = SEAT.get(caster);
            if (seat == null || !seat.isAlive() || seat.level() != caster.level() || seat instanceof Player && tick >= LONGEST_ON_PLAYERS) {
                getUp(caster);
                return;
            }
            Vec3 way = seat.position().add(0, seat.getBbHeight() * 0.75, 0).subtract(caster.position());
            if (tick > 12 && way.length() > OFF) {
                getUp(caster);
                return;
            }
            caster.setDeltaMovement(way.scale(0.5));
            caster.hurtMarked = true;
            caster.resetFallDistance();
            Blows.pin(seat, 5);
            if (tick % STEP != 10) return;
            int step = Math.min(tick / STEP, WEIGHTS.length - 1);
            Blows.hurt(caster, seat, DAMAGE, WEIGHTS[step]);
            Fx.burst(Hits.level(caster), KiroFx.HEAVIER, new FxAnchor.Point(seat.position(), 0, 0), null, 0.6f + step * 0.25f);
        }

        private static void getUp(LivingEntity caster) {
            SEAT.remove(caster);
            MoveUse.interrupt(caster);
        }
    }

    /** Gambe divaricate su chi non può più muoversi, capitolo 126: tutto il peso in un colpo. */
    private static final class KiloGuillotine extends Move.Quick {
        private static final int DROP = 6;

        private KiloGuillotine() {
            super("kilo_guillotine", 500);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 2.5);
            if (victim == null || !Blows.isDown(victim)) {
                Blows.tell(caster, "kiro.needs_down");
                return;
            }
            Blows.burst(caster, KiroFx.KILO_GUILLOTINE, null, 1);
            caster.setDeltaMovement(0, 0.45, 0);
            caster.hurtMarked = true;
            Ongoing.start(age -> {
                if (!caster.isAlive() || !victim.isAlive()) return true;
                if (age < DROP) return false;
                caster.setDeltaMovement(0, -1, 0);
                caster.hurtMarked = true;
                Blows.hurt(caster, victim, DAMAGE, 28);
                Fx.burst(Hits.level(caster), KiroFx.GUILLOTINE_DROP, new FxAnchor.Point(victim.position(), Aim.yaw(caster), 0), null, 1);
                return true;
            });
        }
    }
}
