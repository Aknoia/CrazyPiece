package crazypiece.fruit.yuki;

import crazypiece.move.Aim;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.combat.Grip;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import crazypiece.combat.Unconscious;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** Le mosse di Monet. Stile: togli la vista, sparisci, mordi. Non può congelare nessuno. La ricerca è in docs/frutti/yuki.md. */
public final class YukiMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("yuki_snow"));
    static final Move SNOW_EMBRACE = new SnowEmbrace();

    public static final List<Move> ALL = List.of(
            new Fubuki(), new YukiRabi(), new Kamakura(), new KamakuraJussoushi(), new YukiGaki(), SNOW_EMBRACE, new MannenYuki(), new TabiraYuki());

    private YukiMoves() {}

    /** La tormenta, capitolo 687. */
    private static final class Fubuki extends Move.Quick {
        private Fubuki() {
            super("fubuki", 500);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, YukiFx.FUBUKI, null, 1);
            new Blizzard(caster, Aim.end(caster, caster.getEyePosition(), 6)).open();
        }
    }

    /** Conigli di neve che ricadono dall'alto, capitolo 687. Dove cade ognuno si decide quando parte. */
    private static final class YukiRabi extends Move.Quick {
        private static final int RABBITS = 5;
        private static final int TICKS_BETWEEN = 3;

        private YukiRabi() {
            super("yuki_rabi", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, YukiFx.YUKI_RABI, null, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                if (age % TICKS_BETWEEN == 0) throwOne(caster, age / TICKS_BETWEEN);
                return age >= (RABBITS - 1) * TICKS_BETWEEN;
            });
        }

        private static void throwOne(LivingEntity caster, int index) {
            LivingEntity victim = Aim.victim(caster, 28);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 28) : Blows.centerOf(victim);
            Vec3 land = index == 0 ? to : to.add(caster.getRandom().nextGaussian() * 0.35, 0, caster.getRandom().nextGaussian() * 0.35);
            Blows.burst(caster, YukiFx.RABBIT, land, 1);
            Ongoing.start(age -> {
                if (age < YukiFx.RABBIT.travelTicks()) return false;
                for (LivingEntity hit : Blows.around(caster, land, 0.8)) Blows.hurt(caster, hit, DAMAGE, 3);
                Blows.burstAt(caster, YukiFx.SNOW_HIT, land, 0.7f);
                return true;
            });
        }
    }

    /** Il guscio di neve che ferma il Jet Gatling, capitolo 681. */
    private static final class Kamakura extends Move.Quick {
        private static final int LASTS = 80;

        private Kamakura() {
            super("kamakura", 200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 ahead = Blows.ahead(caster);
            BlockPos feet = caster.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(feet.offset(-3, 0, -3), feet.offset(3, 3, 3))) {
                Vec3 out = Vec3.atBottomCenterOf(pos).subtract(caster.position());
                double far = out.length();
                if (far >= 2 && far < 3.1 && out.normalize().dot(ahead) > 0.25) Snow.raise(caster, pos, false, LASTS);
            }
            Blows.onGround(caster, YukiFx.KAMAKURA, 1);
        }
    }

    /** L'igloo a dieci strati, capitolo 683. Il pavimento resta com'è: è la via d'uscita. */
    private static final class KamakuraJussoushi extends Move.Charged {
        private static final int LASTS = 240;
        private static final double INSIDE = 1.9, OUTSIDE = 3.9;

        private KamakuraJussoushi() {
            super("kamakura_jussoushi", 600, YukiFx.KAMAKURA_JUSSOUSHI_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LivingEntity victim = Aim.victim(caster, 12);
            Vec3 center = victim == null ? Aim.end(caster, caster.getEyePosition(), 8).subtract(0, 1, 0) : victim.position();
            BlockPos middle = BlockPos.containing(center);
            Vec3 heart = Vec3.atBottomCenterOf(middle);
            int r = (int) Math.ceil(OUTSIDE);
            int lasts = (int) (LASTS * (0.4 + 0.6 * charge));
            if (victim != null) Blows.pin(victim, 10);
            Blows.burstAt(caster, YukiFx.KAMAKURA_JUSSOUSHI, heart, 1);
            // Sale dal basso, due file per volta.
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        double far = Math.sqrt(x * x + age * age + z * z);
                        if (far > INSIDE && far <= OUTSIDE) Snow.raise(caster, middle.offset(x, age, z), true, lasts);
                    }
                }
                return age >= r;
            });
        }
    }

    /** Il muro di neve che chiude una stanza, capitolo 686. */
    private static final class YukiGaki extends Move.Quick {
        private static final int LASTS = 200;
        private static final int HALF = 5, HIGH = 5;

        private YukiGaki() {
            super("yuki_gaki", 280);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity aimed = Aim.victim(caster, 16);
            Vec3 look = Blows.ahead(caster);
            Vec3 at = aimed == null ? Aim.end(caster, caster.getEyePosition(), 12).subtract(look.scale(0.6)) : aimed.position().subtract(look.scale(2));
            BlockPos base = Borrowed.wall(caster, at, HALF, HIGH, 2, pos -> Snow.raise(caster, pos, false, LASTS));
            Blows.burstAt(caster, YukiFx.YUKI_GAKI, Vec3.atBottomCenterOf(base), 1);
        }
    }

    /** Abbraccia la preda e le porta via il calore, capitolo 683. Il nome è della mod. */
    private static final class SnowEmbrace extends Move.Sustained {
        private static final int ASLEEP_AFTER = 50;

        private SnowEmbrace() {
            super("snow_embrace", 360, YukiFx.SNOW_EMBRACE, 3, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.slow(caster, 4, 4);
            if (tick != 0) return;
            LivingEntity victim = Aim.victim(caster, 3);
            if (victim == null) return;
            // Un giocatore resta preso la metà: si addormenta prima, ma per poco.
            int asleepAfter = victim instanceof Player ? ASLEEP_AFTER / 2 : ASLEEP_AFTER;
            Grip.take(caster, victim, maxTicks(), (held, age) -> {
                if (!MoveUse.isUsing(caster, this) || caster.distanceTo(held) > 4) return false;
                if (age % 10 == 0) Blows.burst(held, YukiFx.COVERED, null, held.getBbHeight() / 1.8f);
                if (age % 20 == 10) Blows.hurt(caster, held, DAMAGE, 1.5f);
                if (age < asleepAfter) return true;
                Unconscious.knockOut(held, held instanceof Player ? 40 : 120);
                MoveUse.interrupt(caster);
                return false;
            });
        }
    }

    /** Un mostro di neve con le zanne, capitoli 686 e 687: si allunga, morde e per un attimo non lascia. */
    private static final class MannenYuki extends Move.Charged {
        private MannenYuki() {
            super("mannen_yuki", 300, YukiFx.MANNEN_YUKI_CHARGE, 16);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LivingEntity aimed = Aim.victim(caster, 5 + 3 * charge);
            Vec3 to = aimed == null ? Aim.end(caster, caster.getEyePosition(), 5 + 3 * charge) : Blows.centerOf(aimed);
            Blows.burst(caster, YukiFx.MANNEN_YUKI, to, 1);
            Ongoing.start(age -> {
                if (age < YukiFx.MANNEN_YUKI.travelTicks()) return false;
                if (!caster.isAlive()) return true;
                for (LivingEntity victim : Blows.around(caster, to, 1.8)) {
                    if (Blows.hurt(caster, victim, DAMAGE, 7 + 7 * charge)) Grip.take(caster, victim, 24, (held, held_age) -> true);
                }
                Blows.burstAt(caster, YukiFx.SNOW_HIT, to, 1.6f);
                return true;
            });
        }
    }

    /** L'ala gelata che taglia come una katana, capitolo 686. Nella mod è il braccio: le ali vengono da Law. */
    private static final class TabiraYuki extends Move.Quick {
        private TabiraYuki() {
            super("tabira_yuki", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, YukiFx.TABIRA_YUKI, null, 1);
            Ongoing.start(age -> {
                if (age < 2) return false;
                for (LivingEntity victim : Blows.inSight(caster, 4, 0.3)) Blows.hurt(caster, victim, DAMAGE, 8);
                return true;
            });
        }
    }
}
