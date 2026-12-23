package crazypiece.fruit.moku;

import net.minecraft.world.phys.AABB;
import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.combat.BodyTrait;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.combat.Grip;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.util.Mth;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.core.registries.Registries;
import crazypiece.combat.Relocate;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/** Le mosse di Smoker. Stile: insegui, afferra e tieni fermo, poco danno. La ricerca è in docs/frutti/moku.md. */
public final class MokuMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("moku_smoke"));

    public static final List<Move> ALL = List.of(
            new WhiteBlow(), new WhiteOut(), new WhiteSnake(), new WhiteVine(), new WhiteLauncher());

    private static final int TICKS_BETWEEN_PUFFS = 8;

    private MokuMoves() {}

    /** Il fumo tiene finché non arriva il fuoco, capitolo 158, chi è preso non si gonfia, capitolo 168, o non si va troppo lontano. */
    private static boolean smokeHolds(LivingEntity caster, LivingEntity victim, double leash) {
        return !Heat.isHot(Hits.level(caster), victim.getBoundingBox()) && !victim.isOnFire() && !BodyTrait.SWOLLEN.isOf(victim)
                && caster.distanceTo(victim) <= leash;
    }

    private static boolean wrap(LivingEntity caster, LivingEntity victim, int ticks, double leash) {
        return Grip.take(caster, victim, ticks, (held, age) -> {
            if (!smokeHolds(caster, held, leash)) return false;
            if (age % TICKS_BETWEEN_PUFFS == 0) {
                Blows.burst(held, MokuFx.WRAP, null, held.getBbHeight() / 1.8f);
                if (caster.distanceTo(held) > 2.5) Blows.burst(caster, MokuFx.SMOKE_ARM, Blows.centerOf(held), 1);
            }
            return true;
        });
    }

    /** Il pugno che parte sul fumo, capitoli 100, 158 e 662. Contro un muro fa più male. */
    private static final class WhiteBlow extends Move.Quick {
        private static final int SLAM_WITHIN = 10;

        private WhiteBlow() {
            super("white_blow", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 14);
            Vec3 to = victim == null ? Aim.end(caster, caster.getEyePosition(), 14) : Blows.centerOf(victim);
            Vec3 way = Aim.look(caster);
            Blows.burst(caster, MokuFx.WHITE_BLOW, to, 1);
            Ongoing.start(age -> {
                if (age < MokuFx.WHITE_BLOW.travelTicks()) return false;
                for (LivingEntity hit : Blows.around(caster, to, 1.3)) {
                    if (!Blows.hurt(caster, hit, DAMAGE, 6)) continue;
                    Blows.burstAt(caster, MokuFx.SMOKE_HIT, Blows.centerOf(hit), 1);
                    Hits.push(hit, way.multiply(1, 0.3, 1).scale(1.5).add(0, 0.2, 0));
                    slam(caster, hit);
                }
                return true;
            });
        }

        private static void slam(LivingEntity caster, LivingEntity thrown) {
            Ongoing.start(age -> {
                if (age > SLAM_WITHIN || !thrown.isAlive() || !caster.isAlive()) return true;
                if (!thrown.horizontalCollision) return false;
                Blows.hurt(caster, thrown, DAMAGE, 5);
                Blows.burstAt(caster, MokuFx.SMOKE_HIT, Blows.centerOf(thrown), 1.4f);
                Blows.pin(thrown, 10);
                return true;
            });
        }
    }

    /** I due pugni diventano fumo e legano, capitolo 100: due braccia, quindi due nemici. */
    private static final class WhiteOut extends Move.Quick {
        private static final int ARMS = 2;

        private WhiteOut() {
            super("white_out", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Blows.burst(caster, MokuFx.WHITE_OUT, null, 1);
            int taken = 0;
            for (LivingEntity victim : Blows.inSight(caster, 10, 0.4)) {
                if (taken == ARMS) return;
                if (!wrap(caster, victim, 70, 14)) continue;
                Blows.hurt(caster, victim, DAMAGE, 2);
                taken++;
            }
        }
    }

    /** Il serpente insegue chi scappa, capitolo 158. Ace lo ferma mettendoci il fuoco. */
    private static final class WhiteSnake extends Move.Quick {
        private static final double SPEED = 0.75;
        /** Quanto può girare in un tick: chi scarta all'ultimo lo fa passare oltre. */
        private static final double TURN = 0.28;
        private static final int LONGEST = 70;

        private WhiteSnake() {
            super("white_snake", 200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity aimed = Aim.victim(caster, 28);
            LivingEntity prey = aimed != null ? aimed : Blows.inSight(caster, 28, 0.8).stream().findFirst().orElse(null);
            Blows.burst(caster, MokuFx.WHITE_SNAKE, null, 1);
            Vec3[] head = {caster.getEyePosition().subtract(0, 0.3, 0)}, way = {Aim.look(caster)};
            Ongoing.start(age -> {
                if (age >= LONGEST || !caster.isAlive()) return true;
                ServerLevel level = Hits.level(caster);
                if (prey != null && prey.isAlive() && prey.level() == level) {
                    Vec3 toward = Blows.centerOf(prey).subtract(head[0]).normalize();
                    way[0] = way[0].add(toward.scale(TURN)).normalize();
                }
                Vec3 next = head[0].add(way[0].scale(SPEED));
                AABB mouth = AABB.ofSize(next, 0.9, 0.9, 0.9);
                boolean wall = !level.noCollision(AABB.ofSize(next, 0.2, 0.2, 0.2));
                if (wall || Heat.isHot(level, mouth)) {
                    Blows.burstAt(caster, MokuFx.SMOKE_HIT, head[0], 0.8f);
                    return true;
                }
                head[0] = next;
                Fx.burst(level, MokuFx.SNAKE_PUFF, new FxAnchor.Point(next, 0, 0), next.add(way[0]), 1);
                for (LivingEntity victim : Hits.targets(caster, mouth)) {
                    Blows.hurt(caster, victim, DAMAGE, 5);
                    wrap(caster, victim, 40, 40);
                    return true;
                }
                return false;
            });
        }
    }

    /** La spirale che avvolge tutto il corpo e lo solleva, capitolo 168. */
    private static final class WhiteVine extends Move.Sustained {
        private static final double LIFT = 1.8;
        private static final Map<LivingEntity, LivingEntity> VICTIM = PerBody.map();

        private WhiteVine() {
            super("white_vine", 320, MokuFx.WHITE_VINE, 4, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            Blows.slow(caster, 4, 3);
            if (tick == 0) {
                VICTIM.remove(caster);
                LivingEntity victim = Aim.victim(caster, 12);
                if (victim == null) return;
                double top = victim.getY() + LIFT;
                boolean taken = Grip.take(caster, victim, maxTicks(), (held, age) -> {
                    if (!MoveUse.isUsing(caster, this) || !smokeHolds(caster, held, 16)) return false;
                    held.setDeltaMovement(0, Mth.clamp((top - held.getY()) * 0.3, -0.2, 0.35), 0);
                    held.hurtMarked = true;
                    held.resetFallDistance();
                    if (age % TICKS_BETWEEN_PUFFS == 0) {
                        Blows.burst(held, MokuFx.VINE_SPIRAL, null, held.getBbHeight() / 1.8f);
                        Blows.burst(caster, MokuFx.SMOKE_ARM, Blows.centerOf(held), 1);
                    }
                    return true;
                });
                if (taken) VICTIM.put(caster, victim);
                return;
            }
            LivingEntity victim = VICTIM.get(caster);
            if (victim != null && Grip.isHeld(victim) && tick % 20 == 0) Blows.hurt(caster, victim, DAMAGE, 2);
        }
    }

    /** Tutto il corpo diventa fumo e si lancia, capitolo 559: riappare sopra il primo che inghiotte. */
    private static final class WhiteLauncher extends Move.Charged {
        private static final double SPEED = 1.2;

        private WhiteLauncher() {
            super("white_launcher", 360, MokuFx.WHITE_LAUNCHER_CHARGE, 16);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 way = Aim.look(caster);
            int longest = Mth.ceil((8 + 12 * charge) / SPEED);
            float damage = 5 + 4 * charge;
            Forms.set(caster, Form.MOKU_CLOUD);
            Ongoing.start(age -> {
                if (!caster.isAlive() || Forms.of(caster) != Form.MOKU_CLOUD) return true;
                Blows.burst(caster, MokuFx.WHITE_LAUNCHER, null, 1);
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.6))) {
                    Relocate.move(caster, victim.position().add(0, 0.1, 0), caster.getYRot(), 60);
                    stop(caster);
                    Blows.burstAt(caster, MokuFx.SMOKE_HIT, Blows.centerOf(victim), 1.8f);
                    if (Blows.hurt(caster, victim, DAMAGE, damage)) wrap(caster, victim, 40, 6);
                    return true;
                }
                if (age >= longest || age > 2 && (caster.horizontalCollision || caster.verticalCollision && way.y < -0.2)) {
                    stop(caster);
                    return true;
                }
                caster.setDeltaMovement(way.scale(SPEED));
                caster.hurtMarked = true;
                caster.resetFallDistance();
                return false;
            });
        }

        private static void stop(LivingEntity caster) {
            caster.setDeltaMovement(Vec3.ZERO);
            caster.hurtMarked = true;
            Forms.set(caster, Form.NONE);
        }
    }
}
