package crazypiece.fruit.doku;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Breath;
import crazypiece.combat.Clinging;
import net.minecraft.world.level.ClipContext;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import crazypiece.combat.Relocate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.Tags;
import crazypiece.combat.Unconscious;
import net.minecraft.world.phys.Vec3;
import crazypiece.fruit.doru.Wax;

import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/** Le mosse di Magellan. Stile: contamina il posto e aspetta. Il veleno non distingue gli amici. La ricerca è in docs/frutti/doku.md. */
public final class DokuMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("doku_poison"));
    static final Move DOKU_FUGU = new DokuFugu();
    static final Move DOKU_GUMO = new DokuGumo();

    public static final List<Move> ALL = List.of(new Hydra(), new ChloroBall(), new VenomRoad(), DOKU_FUGU, DOKU_GUMO, new VenomDemon());

    private DokuMoves() {}

    /** Il Venom Demon scioglie anche la cera, capitolo 547. */
    static void eatWax(LivingEntity owner, AABB area) {
        ServerLevel level = Hits.level(owner);
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(area.minX, area.minY, area.minZ), BlockPos.containing(area.maxX, area.maxY, area.maxZ))) {
            if (level.getBlockState(pos).is(Wax.BLOCK)) level.removeBlock(pos, false);
        }
    }

    /** Il pesce palla risponde a chi lo colpisce, capitolo 535. */
    static void shootBack(LivingEntity owner, LivingEntity attacker) {
        if (!DokuFugu.READY.test(owner)) return;
        Blows.burst(owner, DokuFx.FUGU_BALL, Blows.centerOf(attacker), 1);
        Ongoing.start(age -> {
            if (age < DokuFx.FUGU_BALL.travelTicks()) return false;
            if (attacker.isAlive()) {
                Venom.hurt(owner, attacker, 5);
                Venom.infect(owner, attacker, Venom.Kind.VIOLET, 20, 120);
            }
            return true;
        });
    }

    /** Il drago a tre teste, capitoli 531, 534 e 545. Il danno arriva dopo. */
    private static final class Hydra extends Move.Charged {
        private static final double RANGE = 28;
        private static final double SPREAD = 14;
        /** Dove è arrivata la testa di mezzo, e fino a quando il collo resta teso. */
        private record Neck(Vec3 end, long until) {}
        private static final Map<LivingEntity, Neck> NECKS = PerBody.map();
        private static final int NECK_LASTS = 60;

        private Hydra() {
            super("hydra", 320, DokuFx.HYDRA_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            int heads = charge < 0.4f ? 1 : charge < 1 ? 2 : 3;
            Vec3 look = Aim.look(caster), from = caster.getEyePosition();
            LivingEntity aimed = Aim.victim(caster, RANGE);
            for (int i = 0; i < heads; i++) {
                double turn = (heads == 2 ? i - 0.5 : i == 0 ? 0 : i * 2 - 3) * SPREAD;
                Vec3 way = look.yRot((float) Math.toRadians(turn));
                Vec3 to = turn == 0 && aimed != null ? Blows.centerOf(aimed) : caster.level().clip(new ClipContext(from, from.add(way.scale(RANGE)),
                        ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster)).getLocation();
                bite(caster, from, to);
                if (i == 0) NECKS.put(caster, new Neck(to.subtract(way), caster.level().getGameTime() + NECK_LASTS));
            }
        }

        private static void bite(LivingEntity caster, Vec3 from, Vec3 to) {
            Blows.burst(caster, DokuFx.HYDRA, to, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                int flight = DokuFx.HYDRA.travelTicks();
                Vec3 head = from.lerp(to, Math.min((double) age / flight, 1));
                for (LivingEntity victim : caster.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(head, 2.4, 2.4, 2.4), body -> body != caster)) {
                    Venom.infect(caster, victim, Venom.Kind.VIOLET, 40, 160);
                }
                if (age < flight) return false;
                Pool.spill(caster, to, 2.2, Venom.Kind.VIOLET, false);
                return true;
            });
        }

        static @Nullable Vec3 neck(LivingEntity caster) {
            Neck neck = NECKS.remove(caster);
            return neck == null || caster.level().getGameTime() > neck.until ? null : neck.end;
        }
    }

    /** Una bolla di gas lacrimogeno, capitolo 534. */
    private static final class ChloroBall extends Move.Quick {
        private ChloroBall() {
            super("chloro_ball", 180);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 22);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 22) : Blows.centerOf(victim);
            Blows.burst(caster, DokuFx.CHLORO_BALL, to, 1);
            Ongoing.start(age -> {
                if (age < DokuFx.CHLORO_BALL.travelTicks()) return false;
                if (caster.isAlive()) new TearGas(caster, to).open();
                return true;
            });
        }
    }

    /** Scivola nel collo dell'Hydra ed esce dalla testa, capitoli 534 e 545. */
    private static final class VenomRoad extends Move.Quick {
        private VenomRoad() {
            super("venom_road", 40);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 end = Hydra.neck(caster);
            if (end == null) {
                Blows.tell(caster, "doku.no_hydra");
                return;
            }
            Blows.burst(caster, DokuFx.VENOM_ROAD, null, 1);
            Relocate.move(caster, end.subtract(0, 1, 0), caster.getYRot(), caster.getXRot());
            Blows.burst(caster, DokuFx.VENOM_ROAD, null, 1);
        }
    }

    /** Si gonfia e aspetta, capitolo 535. Che cosa succede quando lo colpiscono lo decide {@link DokuBody}. */
    private static final class DokuFugu extends Move.Sustained {
        private static final int TICKS_BETWEEN = 8;
        private static final Map<LivingEntity, Long> LAST = PerBody.map();
        /** Una palla per volta, anche contro una raffica. */
        private static final Predicate<LivingEntity> READY = owner -> {
            long now = owner.level().getGameTime();
            if (now - LAST.getOrDefault(owner, -100L) < TICKS_BETWEEN) return false;
            LAST.put(owner, now);
            return true;
        };

        private DokuFugu() {
            super("doku_fugu", 240, DokuFx.DOKU_FUGU, 3, 30);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.slow(caster, 4, 2);
        }
    }

    /** La nebbia che intorpidisce, capitoli 535 e 542. Prende anche gli amici. */
    private static final class DokuGumo extends Move.Sustained {
        private static final double RADIUS = 4.5;
        private static final int ASLEEP_AT = 40, PLAYER_ASLEEP_AT = 52;

        private DokuGumo() {
            super("doku_gumo", 500, DokuFx.DOKU_GUMO, 5, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Vec3 center = caster.position().add(Blows.ahead(caster).scale(RADIUS)).add(0, 1, 0);
            for (LivingEntity body : caster.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 0, 0, 0).inflate(RADIUS),
                    body -> body != caster && body.distanceToSqr(center) <= RADIUS * RADIUS)) {
                if (Venom.isImmune(body) || !Breath.needsAir(body) || Unconscious.is(body)) continue;
                int limit = body instanceof Player ? PLAYER_ASLEEP_AT : ASLEEP_AT;
                double much = Clinging.NUMBNESS.add(body, 1.5, limit);
                // Il conto scende di mezzo punto al tick: resta un punto pieno per ogni tick passato dentro.
                Blows.slow(body, 10, (int) (much * 4 / limit));
                if (much < limit || body.getType().is(Tags.EntityTypes.BOSSES)) continue;
                Clinging.NUMBNESS.clear(body);
                Unconscious.knockOut(body, body instanceof Player ? 50 : 140);
            }
        }
    }

    /** Il demone di veleno rosso, capitolo 547. I suoi colpi li gestisce {@link DokuBody}. */
    private static final class VenomDemon extends Move.Quick {
        private VenomDemon() {
            super("venom_demon", 2400);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.onGround(caster, DokuFx.VENOM_DEMON, 1);
            Forms.set(caster, Form.DOKU_DEMON);
        }
    }
}
