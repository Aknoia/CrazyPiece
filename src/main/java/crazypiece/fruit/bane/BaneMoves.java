package crazypiece.fruit.bane;

import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.DevilFruit;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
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

import java.util.List;
import java.util.Map;

/** Le mosse di Bellamy. Stile: ogni parete ti rende più veloce, in campo aperto vali poco. La ricerca è in docs/frutti/bane.md. */
public final class BaneMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("bane_spring"));

    /** Quanto è carico il pugno che ognuno porta con sé. */
    private static final Map<LivingEntity, Float> LOADED = PerBody.map();
    private static final Move HOPPER = new SpringHopper();

    public static final List<Move> ALL = List.of(new SpringSnipe(), HOPPER, new SpringDeathKnock());

    private BaneMoves() {}

    /** Il pugno di chi arriva volando: ferisce e sbalza chi incontra, poi il volo finisce. */
    private static void strikeFlying(LivingEntity caster, BaneFlight flight, float damage, double push) {
        Ongoing.start(age -> {
            LivingEntity victim = flight.isDown() ? null : flight.met();
            if (victim != null) {
                if (Blows.hurt(caster, victim, DAMAGE, damage)) Hits.push(victim, flight.way().scale(push).add(0, 0.3, 0));
                Blows.burstAt(caster, BaneFx.SPRING_HIT, Blows.centerOf(victim), 0.7f + damage / 40);
                flight.end();
                return true;
            }
            BaneFlight.Step step = flight.step();
            if (step == BaneFlight.Step.FLYING) return false;
            if (step == BaneFlight.Step.TOUCHED) Blows.burstAt(caster, BaneFx.BOUNCE, caster.position(), 0.8f);
            flight.end();
            return true;
        });
    }

    /** Le gambe si chiudono contro una superficie, capitolo 231. */
    private static final class SpringSnipe extends Move.Charged {
        private SpringSnipe() {
            super("spring_snipe", 80, BaneFx.SPRING_SNIPE_CHARGE, 12);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (BaneFlight.surface(caster) == null) {
                Blows.tell(caster, "bane.needs_surface");
                return;
            }
            float force = BaneBody.isCompressed(caster) ? 0.5f + charge / 2 : charge;
            Blows.burst(caster, BaneFx.SPRING_SNIPE, null, 1);
            var flight = BaneFlight.start(caster, Aim.look(caster), Mth.lerp(force, 1.4, 2.4), Mth.lerp(force, 8, 20));
            strikeFlying(caster, flight, Mth.lerp(force, 7, 12), 1.1);
        }
    }

    /** Da una parete all'altra, ogni volta più veloce, capitolo 232. Al rilascio si lancia. */
    private static final class SpringHopper extends Move.Sustained {
        private static final int MAX_BOUNCES = 5;
        private static final double RANGE = 24;

        private SpringHopper() {
            super("spring_hopper", 360, BaneFx.SPRING_HOPPER, 4, 140);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick != 0) return;
            if (BaneFlight.surface(caster) == null) {
                Blows.tell(caster, "bane.needs_surface");
                MoveUse.interrupt(caster);
                return;
            }
            Vec3 look = Aim.look(caster);
            var flight = BaneFlight.start(caster, caster.onGround() && look.y < 0.2 ? new Vec3(look.x, 0.25, look.z) : look, speed(0), RANGE);
            int[] bounces = {0};
            Ongoing.start(age -> {
                if (!MoveUse.isUsing(caster, HOPPER)) {
                    flight.end();
                    if (!flight.isDown() && caster.isAlive() && DevilFruit.isActive(caster)) launch(caster, bounces[0]);
                    return true;
                }
                switch (flight.step()) {
                    case FLYING -> {
                        return false;
                    }
                    case TOUCHED -> {
                        bounces[0] = Math.min(bounces[0] + 1, MAX_BOUNCES);
                        Blows.burstAt(caster, BaneFx.BOUNCE, caster.position(), 0.6f + bounces[0] * 0.15f);
                        flight.bounce(speed(bounces[0]), RANGE);
                        return false;
                    }
                    default -> {
                        // Nessuna superficie da spingere, o un pugno lo ha preso in volo: è finita.
                        flight.end();
                        MoveUse.interrupt(caster);
                        return true;
                    }
                }
            });
        }

        private static double speed(int bounces) {
            return 1 + bounces * 0.3;
        }

        private static void launch(LivingEntity caster, int bounces) {
            Blows.burst(caster, BaneFx.SPRING_SNIPE, null, 1);
            strikeFlying(caster, BaneFlight.start(caster, Aim.look(caster), speed(bounces) + 0.4, RANGE), 6 + bounces * 3, 0.8 + bounces * 0.25);
        }
    }

    /** Un braccio diventa una molla compressa, capitolo 707. Lo si porta carico finché non trova chi colpire. */
    private static final class SpringDeathKnock extends Move.Charged {
        private SpringDeathKnock() {
            super("spring_death_knock", 240, BaneFx.SPRING_DEATH_KNOCK_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LOADED.put(caster, charge);
            Forms.set(caster, Form.BANE_LOADED);
        }
    }

    /** Il pugno pronto: parte da solo sul primo nemico a tiro. Dopo tre secondi la molla si scarica a vuoto. */
    public static final Form.Life LOADED_FIST = (owner, age) -> {
        float charge = LOADED.getOrDefault(owner, 0f);
        LivingEntity victim = Aim.victim(owner, Mth.lerp(charge, 4, 7));
        if (victim == null) return true;
        Vec3 way = Aim.look(owner);
        Blows.burst(owner, BaneFx.SPRING_DEATH_KNOCK, Blows.centerOf(victim), 1);
        if (Blows.hurt(owner, victim, DAMAGE, Mth.lerp(charge, 7, 18))) {
            Hits.push(victim, way.scale(Mth.lerp(charge, 1.2, 3)).add(0, 0.4, 0));
        }
        return false;
    };
}
