package crazypiece.fruit.bara;

import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import net.minecraft.world.level.ClipContext;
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
import crazypiece.fruit.ope.Operated;
import crazypiece.combat.PerBody;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Le mosse di Buggy. Stile: i piedi restano qui, le mani colpiscono da dove non guardi. La ricerca è in docs/frutti/bara.md. */
public final class BaraMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("bara_blade"));
    /** Il Bara Bara Panchi: una mano vuota non taglia. */
    static final ResourceKey<DamageType> FIST = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("bara_fist"));
    private static final int HEADLESS = 10;

    private static final Map<LivingEntity, Integer> HEAD_OFF = PerBody.map();
    private static final Move FESTIVAL = new BaraFestival();

    public static final List<Move> ALL = List.of(new BaraHo(), new Kirihanashi(), new HauBaraHo(), new KinkyuDasshutsu(),
            new BaraSenbei(), FESTIVAL, new KirimomiCircus(), new BaraCar());

    private BaraMoves() {}

    static boolean isScattered(LivingEntity owner) {
        return MoveUse.isUsing(owner, FESTIVAL);
    }

    static boolean isHeadless(LivingEntity owner) {
        return owner.tickCount - HEAD_OFF.getOrDefault(owner, -HEADLESS) < HEADLESS;
    }

    /** La mano deve essere al suo posto e poter colpire. */
    private static boolean hasHand(LivingEntity caster) {
        if (Forms.of(caster) == Form.BARA_CAR) Blows.tell(caster, "bara.in_car");
        else if (BaraPiece.of(caster, BaraPiece.Kind.HAND) != null) Blows.tell(caster, "bara.hand_away");
        else if (Operated.lacks(caster, Operated.Part.ARMS)) Blows.tell(caster, "bara.no_arms");
        else if (BaraHand.isNumb(caster)) Blows.tell(caster, "bara.hand_numb");
        else return true;
        return false;
    }

    private static void sendHand(LivingEntity caster, Vec3 to, boolean crawls) {
        Vec3 from = crawls ? caster.position().add(Blows.ahead(caster).scale(0.6)).add(0, 0.25, 0) : BaraHand.shoulder(caster);
        BaraPiece.send(caster, BaraPiece.Kind.HAND, from, new BaraHand(to, crawls));
    }

    /** La mano parte con le lame fra le dita, capitolo 11. Vuota è il Bara Bara Panchi, capitolo 9. */
    private static final class BaraHo extends Move.Quick {
        private BaraHo() {
            super("bara_ho", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!hasHand(caster)) return;
            Blows.burst(caster, BaraFx.BARA_HO, null, 1);
            sendHand(caster, Aim.end(caster, caster.getEyePosition(), 20), false);
        }
    }

    /** La mano si stacca una seconda volta, capitolo 18: riparte da dove l'hanno fermata. */
    private static final class Kirihanashi extends Move.Quick {
        private static final double RANGE = 10;

        private Kirihanashi() {
            super("kirihanashi", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            BaraPiece hand = BaraPiece.of(caster, BaraPiece.Kind.HAND);
            if (hand == null || !(hand.errand() instanceof BaraHand flying) || !flying.canGoAgain()) {
                Blows.tell(caster, "bara.needs_flying_hand");
                return;
            }
            LivingEntity aimed = Aim.victim(caster, 30);
            Vec3 to = aimed != null ? Blows.centerOf(aimed) : Aim.end(caster, caster.getEyePosition(), 30);
            Vec3 way = to.subtract(hand.position());
            Vec3 from = hand.position();
            Blows.burstAt(caster, BaraFx.KIRIHANASHI, from, 1);
            flying.goAgain(way.length() > RANGE ? from.add(way.normalize().scale(RANGE)) : to);
            // L'avambraccio resta sospeso lì finché la mano non ha finito.
            BaraPiece.send(caster, BaraPiece.Kind.FOREARM, from, (piece, owner) ->
                    BaraPiece.of(owner, BaraPiece.Kind.HAND) == null && piece.fly(BaraHand.shoulder(owner), 2.4));
        }
    }

    /** La mano corre bassa e afferra una caviglia, capitolo 17. */
    private static final class HauBaraHo extends Move.Quick {
        private HauBaraHo() {
            super("hau_bara_ho", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!hasHand(caster)) return;
            LivingEntity aimed = Aim.victim(caster, 16);
            Vec3 to = aimed != null ? aimed.position() : caster.position().add(Blows.ahead(caster).scale(16));
            Blows.burst(caster, BaraFx.HAU_BARA_HO, null, 1);
            sendHand(caster, to.add(0, 0.25, 0), true);
        }
    }

    /** La testa salta via dal collo, capitolo 18: ciò che era diretto lì passa a vuoto. */
    private static final class KinkyuDasshutsu extends Move.Quick {
        private KinkyuDasshutsu() {
            super("kinkyu_dasshutsu", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            HEAD_OFF.put(caster, caster.tickCount);
            Blows.burst(caster, BaraFx.KINKYU_DASSHUTSU, null, 1);
        }
    }

    /** Lame dalle scarpe e il corpo sotto la vita che gira come una sega, capitolo 18. */
    private static final class BaraSenbei extends Move.Quick {
        private static final double RANGE = 14;
        private static final double SPEED = 0.9;
        private static final int TICKS_BETWEEN = 8;

        private BaraSenbei() {
            super("bara_senbei", 180);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (Forms.of(caster) == Form.BARA_CAR) {
                Blows.tell(caster, "bara.in_car");
                return;
            }
            if (BaraPiece.of(caster, BaraPiece.Kind.LEGS) != null) return;
            if (!caster.onGround()) {
                Blows.tell(caster, "needs_ground");
                return;
            }
            Vec3 feet = caster.position().add(0, 0.1, 0), low = feet.add(0, 0.3, 0);
            Vec3 end = caster.level().clip(new ClipContext(low, low.add(Blows.ahead(caster).scale(RANGE)), ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.NONE, caster)).getLocation().subtract(0, 0.3, 0);
            Map<LivingEntity, Integer> hit = new HashMap<>();
            boolean[] back = {false};
            Blows.burst(caster, BaraFx.BARA_SENBEI, null, 1);
            BaraPiece.send(caster, BaraPiece.Kind.LEGS, feet, (legs, owner) -> {
                if (legs.fly(back[0] ? owner.position().add(0, 0.1, 0) : end, SPEED)) {
                    if (back[0]) return true;
                    back[0] = true;
                }
                for (LivingEntity victim : Hits.targets(owner, legs.getBoundingBox().inflate(0.8, 0.3, 0.8))) {
                    if (legs.tickCount - hit.getOrDefault(victim, -TICKS_BETWEEN) < TICKS_BETWEEN) continue;
                    hit.put(victim, legs.tickCount);
                    if (Blows.hurt(owner, victim, DAMAGE, 7)) Blows.burstAt(owner, BaraFx.HAND_HIT, victim.position().add(0, 0.4, 0), 1);
                }
                return false;
            });
        }
    }

    /** Il corpo in un centinaio di pezzi, capitolo 20: taglia chi sta in mezzo, e un colpo solo ne prende pochi. */
    private static final class BaraFestival extends Move.Sustained {
        private static final double RADIUS = 5;
        private static final int TICKS_BETWEEN = 8;

        private BaraFestival() {
            super("bara_festival", 400, BaraFx.BARA_FESTIVAL, 6, 80);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick == 0 && Forms.of(caster) == Form.BARA_CAR) Forms.set(caster, Form.NONE);
            Blows.slow(caster, 4, 3);
            if (tick % TICKS_BETWEEN != 0) return;
            for (LivingEntity victim : Blows.around(caster, Blows.centerOf(caster), RADIUS)) {
                if (!caster.hasLineOfSight(victim) || !Blows.hurt(caster, victim, DAMAGE, 3.2f)) continue;
                Blows.burstAt(caster, BaraFx.HAND_HIT, Blows.centerOf(victim), 0.8f);
            }
        }
    }

    /** I pezzi lo afferrano, lo portano in alto e lo piantano a testa in giù, capitolo 527. */
    private static final class KirimomiCircus extends Move.Quick {
        private static final int LIFT = 22;
        private static final int LONGEST = 60;
        private static final double SPEED = 0.4;

        private KirimomiCircus() {
            super("kirimomi_circus", 320);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!hasHand(caster)) return;
            LivingEntity victim = Aim.victim(caster, 4);
            if (victim == null || !Blows.canHold(caster, victim)) return;
            Blows.burst(caster, BaraFx.KIRIMOMI_CIRCUS, Blows.centerOf(victim), 1);
            Ongoing.start(age -> {
                if (!caster.isAlive() || !victim.isAlive() || caster.level() != victim.level()) return true;
                victim.resetFallDistance();
                if (age <= LIFT) {
                    victim.setDeltaMovement(0, age < LIFT ? SPEED : -1.4, 0);
                    victim.hurtMarked = true;
                    return false;
                }
                if (!victim.onGround() && age < LONGEST) return false;
                Blows.hurt(caster, victim, FIST, 15);
                Fx.burst(Hits.level(caster), BaraFx.CIRCUS_CRASH, new FxAnchor.Point(victim.position(), 0, 0), null, 1);
                return true;
            });
        }
    }

    /** Il corpo si ricompone intorno a due assi con le ruote, capitolo 100: corre e basta. */
    private static final class BaraCar extends Move.Quick {
        private BaraCar() {
            super("bara_car", 300);
        }

        @Override
        protected void cast(LivingEntity caster) {
            boolean car = Forms.of(caster) == Form.BARA_CAR;
            if (!car && BaraPiece.of(caster, BaraPiece.Kind.LEGS) != null) return;
            Blows.onGround(caster, BaraFx.BARA_CAR, 1);
            Forms.set(caster, car ? Form.NONE : Form.BARA_CAR);
        }
    }
}
