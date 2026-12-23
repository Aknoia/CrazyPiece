package crazypiece.fruit.suna;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import net.minecraft.world.level.ClipContext;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.combat.Grip;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Le mosse di Crocodile. Stile: secca il campo, secca il nemico, poi chiudi. La ricerca è in docs/frutti/suna.md. */
public final class SunaMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("suna_sand"));

    public static final List<Move> ALL = List.of(
            new DesertSpada(), new Barchan(), new DryHand(), new Sables(), new GroundDeath(), new DesertGirasole(), new DesertLaSpada(), new SablesPesado());

    private SunaMoves() {}

    private static boolean cut(LivingEntity caster, LivingEntity victim, float damage, double dries) {
        if (!Blows.hurt(caster, victim, DAMAGE, Thirst.worse(victim, damage))) return false;
        Thirst.dry(caster, victim, dries);
        return true;
    }

    /** Una lama che corre sul terreno: chi è in aria se la vede passare sotto. */
    private static void blade(LivingEntity caster, FxCue cue, Vec3 from, Vec3 way, double reach, float damage, double dries, Set<LivingEntity> already) {
        ServerLevel level = Hits.level(caster);
        Vec3 low = from.add(0, 0.4, 0);
        Vec3 end = level.clip(new ClipContext(low, low.add(way.scale(reach)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getLocation();
        Fx.burst(level, cue, new FxAnchor.Point(low.subtract(0, 0.3, 0), Aim.yaw(caster), 0), end.subtract(0, 0.3, 0), 1);
        int flight = cue.travelTicks();
        Ongoing.start(age -> {
            if (!caster.isAlive()) return true;
            Vec3 a = low.lerp(end, (double) age / flight), b = low.lerp(end, Math.min((age + 1.0) / flight, 1));
            for (LivingEntity victim : Hits.targets(caster, new AABB(a, b).inflate(0.6, 0.5, 0.6))) {
                if (already.add(victim)) cut(caster, victim, damage, dries);
            }
            return age >= flight - 1;
        });
    }

    /** La mano destra diventa una lama che solca il suolo, capitoli 178 e 200. */
    private static final class DesertSpada extends Move.Quick {
        private DesertSpada() {
            super("desert_spada", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            blade(caster, SunaFx.DESERT_SPADA, caster.position(), Blows.ahead(caster), 18, 9, 12, new HashSet<>());
        }
    }

    /** La falce a mezzaluna, capitoli 178 e 541. */
    private static final class Barchan extends Move.Quick {
        private Barchan() {
            super("barchan", 140);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, SunaFx.BARCHAN, null, 1);
            Ongoing.start(age -> {
                if (age < 2) return false;
                for (LivingEntity victim : Blows.inSight(caster, 5, 0.2)) cut(caster, victim, 5, 45);
                return true;
            });
        }
    }

    /** La mano destra che beve, capitolo 201. Bagnata non beve niente. */
    private static final class DryHand extends Move.Sustained {
        private DryHand() {
            super("dry_hand", 280, SunaFx.DRY_HAND, 3, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.slow(caster, 4, 2);
            if (Thirst.isWet(caster)) {
                Blows.tell(caster, "suna.wet");
                MoveUse.interrupt(caster);
                return;
            }
            if (tick != 0) return;
            LivingEntity victim = Aim.victim(caster, 2.5);
            if (victim == null) return;
            Grip.take(caster, victim, maxTicks(), (held, age) -> {
                if (!MoveUse.isUsing(caster, this) || caster.distanceTo(held) > 4) return false;
                if (age % 2 == 0) Thirst.dry(caster, held, 4);
                if (age % 5 == 0) Fx.burst(Hits.level(caster), SunaFx.DRAIN, new FxAnchor.Point(Blows.centerOf(held), 0, 0), palm(caster), 1);
                if (age % 15 == 14) Blows.hurt(caster, held, DAMAGE, Thirst.worse(held, 2.5f));
                return true;
            });
        }

        private static Vec3 palm(LivingEntity caster) {
            Vec3 look = Blows.ahead(caster);
            return caster.getEyePosition().add(look.scale(0.7)).add(-look.z * 0.35, -0.4, look.x * 0.35);
        }
    }

    /** La tempesta che distrugge Yuba, capitoli 155 e 200. */
    private static final class Sables extends Move.Charged {
        private Sables() {
            super("sables", 360, SunaFx.SABLES_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 way = Blows.ahead(caster), from = caster.position().add(way.scale(3));
            Blows.burst(caster, SunaFx.SABLES, null, 1);
            new Sandstorm(caster, Vec3.atBottomCenterOf(Borrowed.ground(caster, BlockPos.containing(from))), 2 + 1.5 * charge, (int) (40 + 60 * charge), way).open();
        }
    }

    /** Ground Secco a mezza carica, Ground Death a carica piena: capitoli 201 e 541. */
    private static final class GroundDeath extends Move.Charged {
        private GroundDeath() {
            super("ground_death", 600, SunaFx.GROUND_DEATH_CHARGE, 40);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (!caster.onGround()) {
                Blows.tell(caster, "suna.needs_ground");
                return;
            }
            boolean death = charge >= 1;
            double radius = death ? 10 : 4 + 3 * charge;
            Blows.onGround(caster, SunaFx.GROUND_DEATH, (float) radius / 10);
            new Barren(caster, caster.position(), radius, !death).open();
            for (LivingEntity victim : Blows.around(caster, caster.position(), radius)) {
                if (victim.onGround() || victim.getY() - caster.getY() < 0.6) cut(caster, victim, death ? 6 : 3, death ? 40 : 15);
            }
        }
    }

    /** Le sabbie mobili, capitolo 178. Dal nulla non nascono: serve sabbia, o terreno che ha già seccato. */
    private static final class DesertGirasole extends Move.Charged {
        private DesertGirasole() {
            super("desert_girasole", 500, SunaFx.DESERT_GIRASOLE_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LivingEntity victim = Aim.victim(caster, 16);
            Vec3 at = victim == null ? Aim.end(caster, caster.getEyePosition(), 16) : victim.position();
            BlockPos ground = Borrowed.ground(caster, BlockPos.containing(at.add(0, 0.1, 0)));
            if (!Barren.isSandy(Hits.level(caster), ground)) {
                Blows.tell(caster, "suna.needs_sand");
                return;
            }
            new Quicksand(caster, Vec3.atBottomCenterOf(ground)).open();
        }
    }

    /** Quattro lame insieme, capitolo 209. */
    private static final class DesertLaSpada extends Move.Quick {
        private static final double APART = 1.3;

        private DesertLaSpada() {
            super("desert_la_spada", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 way = Blows.ahead(caster), side = new Vec3(-way.z, 0, way.x);
            // Tutte e quattro insieme: chi sta fra due lame ne prende una sola.
            Set<LivingEntity> already = new HashSet<>();
            for (int i = 0; i < 4; i++) {
                blade(caster, SunaFx.DESERT_LA_SPADA, caster.position().add(side.scale((i - 1.5) * APART)).add(way.scale(0.8)), way, 10, 12, 15, already);
            }
        }
    }

    /** Una tempesta chiusa nel palmo, capitolo 209. */
    private static final class SablesPesado extends Move.Charged {
        private SablesPesado() {
            super("sables_pesado", 700, SunaFx.SABLES_PESADO_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 at = Aim.end(caster, caster.getEyePosition(), 2.5);
            double radius = 4 + 2 * charge;
            Blows.burstAt(caster, SunaFx.SABLES_PESADO, at, (float) radius / 6);
            for (LivingEntity victim : Blows.around(caster, at, radius)) Thirst.dry(caster, victim, 20);
            Blows.blast(caster, at, radius, DAMAGE, 9 + 14 * charge, 1.2 + 1.4 * charge, 0.6);
        }
    }
}
