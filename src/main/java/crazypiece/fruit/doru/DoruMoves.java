package crazypiece.fruit.doru;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Grip;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Le mosse di Galdino. Stile: blocca, confondi con i sosia, poi chiudi con l'armatura. La ricerca è in docs/frutti/doru.md. */
public final class DoruMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("doru_wax"));
    static final Move DORU_BALL = new DoruBall();

    public static final List<Move> ALL = List.of(
            new CandleLock(), new CandleJacket(), new WaxHarpoon(), new CandleWall(), DORU_BALL,
            new DoruYakata(), new CandleChampion(), new CandleService(), new DoruKaijo());

    /** Chi ha i piedi nella cera. Toglierlo di qui la scioglie. */
    private static final Map<LivingEntity, Boolean> SHACKLED = PerBody.map();

    private DoruMoves() {}

    static boolean isShackled(LivingEntity body) {
        return SHACKLED.containsKey(body);
    }

    /** I piedi chiusi, capitoli 121 e 123. Il nemico colpisce ancora, e più forte: Luffy usò il blocco come martello. */
    private static final class CandleLock extends Move.Quick {
        private static final int LASTS = 100;

        private CandleLock() {
            super("candle_lock", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 16);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 16) : victim.position();
            Blows.burst(caster, DoruFx.CANDLE_LOCK, to, 1);
            Ongoing.start(age -> {
                if (age < DoruFx.CANDLE_LOCK.travelTicks()) return false;
                if (!caster.isAlive()) return true;
                for (LivingEntity caught : Blows.around(caster, to.add(0, 0.3, 0), 1.2)) {
                    if (!Blows.hurt(caster, caught, DAMAGE, 2)) continue;
                    boolean taken = Grip.take(caster, caught, LASTS, (held, since) -> {
                        if (!isShackled(held) || held.isOnFire() || Heat.isHot(Hits.level(held), held.getBoundingBox())) {
                            SHACKLED.remove(held);
                            Blows.burst(held, DoruFx.MELT, null, 0.7f);
                            return false;
                        }
                        held.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 10, 0, false, false));
                        if (since % 20 == 0) Blows.onGround(held, DoruFx.SHACKLE, held.getBbWidth() / 0.6f);
                        return true;
                    });
                    if (taken) SHACKLED.put(caught, true);
                    return true;
                }
                return true;
            });
        }
    }

    /** Anelli di cera intorno a tutto il corpo, capitolo 121. */
    private static final class CandleJacket extends Move.Charged {
        private CandleJacket() {
            super("candle_jacket", 360, DoruFx.CANDLE_JACKET_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            LivingEntity victim = Aim.victim(caster, 12);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 12) : Blows.centerOf(victim);
            Blows.burst(caster, DoruFx.CANDLE_JACKET, to, 1);
            Ongoing.start(age -> {
                if (age < DoruFx.CANDLE_JACKET.travelTicks()) return false;
                if (victim != null && victim.isAlive() && caster.isAlive() && Blows.hurt(caster, victim, DAMAGE, 2)) {
                    Waxed.cover(caster, victim, (int) (60 + 100 * charge));
                }
                return true;
            });
        }
    }

    /** L'arpione, capitolo 123. */
    private static final class WaxHarpoon extends Move.Quick {
        private WaxHarpoon() {
            super("wax_harpoon", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 26);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 26) : Blows.centerOf(victim);
            Blows.burst(caster, DoruFx.WAX_HARPOON, to, 1);
            Ongoing.start(age -> {
                if (age < DoruFx.WAX_HARPOON.travelTicks()) return false;
                for (LivingEntity hit : Blows.around(caster, to, 0.7)) {
                    if (Blows.hurt(caster, hit, DAMAGE, 8)) Hits.push(hit, Aim.look(caster).scale(0.5));
                }
                return true;
            });
        }
    }

    /** Una parete di cera, capitoli 545 e 546: è quella che ferma il veleno di Magellan. */
    private static final class CandleWall extends Move.Quick {
        private CandleWall() {
            super("candle_wall", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 at = caster.position().add(Blows.ahead(caster).scale(3));
            BlockPos base = Borrowed.wall(caster, at, 3, 4, 1, pos -> Wax.raise(caster, pos, 120));
            Blows.burstAt(caster, DoruFx.CANDLE_WALL, Vec3.atBottomCenterOf(base), 1);
        }
    }

    /** Chiuso in una palla di cera, capitolo 176. Che cosa la rompe lo decide {@link DoruBody}. */
    private static final class DoruBall extends Move.Sustained {
        private DoruBall() {
            super("doru_ball", 400, DoruFx.DORU_BALL, 5, 100);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.pin(caster, 4);
            if (Heat.isHot(Hits.level(caster), caster.getBoundingBox()) || caster.isOnFire()) MoveUse.interrupt(caster);
        }
    }

    /** Il salone delle statue, capitoli 126 e 529. */
    private static final class DoruYakata extends Move.Quick {
        private static final int DOUBLES = 4;

        private DoruYakata() {
            super("doru_yakata", 600);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.onGround(caster, DoruFx.DORU_YAKATA, 1);
            List<WaxDouble> doubles = new ArrayList<>();
            for (int i = 0; i < DOUBLES; i++) {
                double turn = Math.toRadians(caster.getYRot() + 45 + 360.0 / DOUBLES * i);
                for (double far = 3; far >= 1; far--) {
                    WaxDouble twin = WaxDouble.make(caster, caster.position().add(Math.cos(turn) * far, 0, Math.sin(turn) * far), i % 2 == 0);
                    if (twin == null) continue;
                    doubles.add(twin);
                    break;
                }
            }
            if (doubles.isEmpty()) return;
            for (Mob mob : caster.level().getEntitiesOfClass(Mob.class, caster.getBoundingBox().inflate(24), mob -> mob.getTarget() == caster)) {
                mob.setTarget(doubles.get(caster.getRandom().nextInt(doubles.size())));
            }
        }
    }

    /** L'armatura da pugile, capitoli 125 e 546. */
    private static final class CandleChampion extends Move.Quick {
        private CandleChampion() {
            super("candle_champion", 1200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.onGround(caster, DoruFx.CANDLE_CHAMPION, 1);
            Forms.set(caster, Form.DORU_CHAMPION);
        }
    }

    /** Il candelabro gigante, capitoli 121 e 126. */
    private static final class CandleService extends Move.Charged {
        private CandleService() {
            super("candle_service", 1400, DoruFx.CANDLE_SERVICE_CHARGE, 40);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (charge < 1) {
                Blows.tell(caster, "doru.not_ready");
                return;
            }
            Vec3 look = Blows.ahead(caster);
            BlockPos foot = Borrowed.ground(caster, BlockPos.containing(Aim.end(caster, caster.getEyePosition(), 6).subtract(look)));
            var candles = new Candelabra(caster, foot);
            if (!candles.stands()) {
                candles.melt();
                Blows.tell(caster, "doru.no_room");
                return;
            }
            Blows.burstAt(caster, DoruFx.CANDLE_SERVICE, Vec3.atBottomCenterOf(foot), 1);
            candles.open();
        }
    }

    /** Scioglie la propria cera, capitolo 547. */
    private static final class DoruKaijo extends Move.Quick {
        private static final int RADIUS = 4;

        private DoruKaijo() {
            super("doru_kaijo", 40);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Vec3 at = Aim.end(caster, caster.getEyePosition(), 16);
            LivingEntity aimed = Aim.victim(caster, 16);
            Vec3 center = aimed == null ? at : Blows.centerOf(aimed);
            Blows.burst(caster, DoruFx.DORU_KAIJO, null, 1);
            Blows.burstAt(caster, DoruFx.MELT, center, 1.6f);
            ServerLevel level = Hits.level(caster);
            BlockPos middle = BlockPos.containing(center);
            for (BlockPos pos : BlockPos.betweenClosed(middle.offset(-RADIUS, -RADIUS, -RADIUS), middle.offset(RADIUS, RADIUS, RADIUS))) {
                if (level.getBlockState(pos).is(Wax.BLOCK)) level.removeBlock(pos, false);
            }
            for (LivingEntity body : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 0, 0, 0).inflate(RADIUS))) {
                SHACKLED.remove(body);
                if (Waxed.isWaxed(body)) Waxed.free(body);
                if (body instanceof WaxDouble twin && twin.owner() == caster) twin.melt();
            }
        }
    }
}
