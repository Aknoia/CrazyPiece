package crazypiece.fruit.hie;

import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.haki.Haki;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;

/** Le mosse di Kuzan. Stile: cambia il terreno, blocca il nemico, poi rompilo. La ricerca è in docs/frutti/hie.md. */
public final class HieMoves {
    /** In quanti tick Ice Age arriva al bordo: a ogni carica lo stesso tempo, come l'effetto. */
    public static final int ICE_AGE_TICKS = 24;
    /** Ciò che una mossa costruisce dura da tre a quattro minuti. */
    private static final int BUILT_TICKS = 3600;

    public static final List<Move> ALL = List.of(
            new IceAge(), new IceTime(), new IceTimeCapsule(), new IceSaber(), new IceBall(),
            new Partisan(), new PheasantBeak());

    private HieMoves() {}

    /** Kuzan gela il mare fino all'orizzonte, capitoli 319 e 553. Chi tocca terra resta con i piedi nel ghiaccio. */
    private static final class IceAge extends Move.Charged {
        private static final double MIN_RADIUS = 8;
        private static final double MAX_RADIUS = 24;
        private static final int HELD_TICKS = 80;

        private IceAge() {
            super("ice_age", 600, HieFx.ICE_AGE_CHARGE, 40);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            ServerLevel level = Hits.level(caster);
            double radius = Mth.lerp(charge, MIN_RADIUS, MAX_RADIUS);
            Vec3 center = caster.position();
            BlockPos feet = caster.blockPosition();
            Fx.burst(level, HieFx.ICE_AGE, new FxAnchor.Ground(caster.getId()), null, (float) (radius / MAX_RADIUS));
            Set<LivingEntity> held = new HashSet<>();
            Ongoing.start(age -> {
                double from = radius * age / ICE_AGE_TICKS, to = radius * (age + 1) / ICE_AGE_TICKS;
                freezeRing(caster, feet, from, to);
                for (LivingEntity victim : Hits.targets(caster, new AABB(center, center).inflate(to, 4, to))) {
                    double away = victim.position().subtract(center).horizontalDistance();
                    if (away > to || !victim.onGround() && !victim.isInWater() || !held.add(victim)) continue;
                    if (Frozen.hurt(caster, victim, 4)) holdFeet(victim);
                }
                return age + 1 >= ICE_AGE_TICKS;
            });
        }

        /** Un anello di un blocco al massimo: a raggio 24 sono circa 150 colonne per tick. */
        private static void freezeRing(LivingEntity caster, BlockPos feet, double from, double to) {
            int reach = Mth.ceil(to);
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    double away = Math.sqrt(x * x + z * z);
                    if (away >= from && away < to) MeltingIce.cover(caster, feet.getX() + x, feet.getY(), feet.getZ() + z, BUILT_TICKS);
                }
            }
        }

        /** Non è congelato: può ancora colpire e usare mosse, ma non fare un passo. */
        private static void holdFeet(LivingEntity victim) {
            int ticks = victim instanceof Player ? HELD_TICKS / 3 : HELD_TICKS;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, 9, false, false));
        }
    }

    /** Il corpo toccato diventa una statua: Robin al capitolo 320, Rufy al 321. */
    private static final class IceTime extends Move.Quick {
        private static final double REACH = 3.2;

        private IceTime() {
            super("ice_time", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, REACH);
            Vec3 touched = victim == null ? Aim.end(caster, caster.getEyePosition(), 1.2) : victim.getBoundingBox().getCenter();
            Fx.burst(Hits.level(caster), HieFx.ICE_TIME, new FxAnchor.Body(caster.getId()), touched, 1);
            if (victim != null) Frozen.freeze(caster, victim, 4, 120, HieFx.FROZEN);
        }
    }

    /** Un'onda di ghiaccio corre sul terreno, passa sull'acqua gelandola e chiude il primo che incontra. Contro Saul, 397. */
    private static final class IceTimeCapsule extends Move.Quick {
        private static final int RANGE = 16;

        private IceTimeCapsule() {
            super("ice_time_capsule", 200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            ServerLevel level = Hits.level(caster);
            Vec3 ahead = Vec3.directionFromRotation(0, Aim.yaw(caster));
            Vec3 side = new Vec3(-ahead.z, 0, ahead.x);
            Vec3 from = caster.position();
            int[] ground = {caster.getBlockY()};
            Ongoing.start(age -> {
                Vec3 at = from.add(ahead.scale(age + 1.5));
                OptionalInt height = coverRow(caster, at, side, ground[0]);
                // Un muro o un vuoto la fermano.
                if (height.isEmpty() || Math.abs(height.getAsInt() - ground[0]) > 2) return true;
                ground[0] = height.getAsInt();
                Vec3 crest = new Vec3(at.x, ground[0], at.z);
                Fx.burst(level, HieFx.ICE_TIME_CAPSULE, new FxAnchor.Point(crest, Aim.yaw(caster), 0), null, 1);
                for (LivingEntity victim : Hits.targets(caster, new AABB(crest, crest).inflate(1.2, 0, 1.2).expandTowards(0, 2.5, 0))) {
                    Frozen.freeze(caster, victim, 6, 120, HieFx.FROZEN);
                    return true;
                }
                return age + 1 >= RANGE;
            });
        }

        private static OptionalInt coverRow(LivingEntity caster, Vec3 at, Vec3 side, int feet) {
            for (int off = -1; off <= 1; off += 2) {
                Vec3 beside = at.add(side.scale(off));
                MeltingIce.cover(caster, Mth.floor(beside.x), feet, Mth.floor(beside.z), BUILT_TICKS);
            }
            return MeltingIce.cover(caster, Mth.floor(at.x), feet, Mth.floor(at.z), BUILT_TICKS);
        }
    }

    /** L'erba strappata e gelata col fiato diventa una lama, capitolo 320. Un fendente solo, poi si rompe. */
    private static final class IceSaber extends Move.Quick {
        private static final double REACH = 4;
        private static final double HALF_ARC = Math.cos(Math.toRadians(65));
        /** A metà del fendente, quando la lama passa davanti. */
        private static final int LANDS_AT = 5;

        private IceSaber() {
            super("ice_saber", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Fx.burst(Hits.level(caster), HieFx.ICE_SABER, new FxAnchor.Body(caster.getId()), null, 1);
            Ongoing.start(age -> {
                if (age < LANDS_AT) return false;
                Vec3 look = Aim.look(caster);
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH))) {
                    Vec3 toward = victim.getBoundingBox().getCenter().subtract(caster.getEyePosition());
                    if (toward.length() - victim.getBbWidth() / 2 > REACH || toward.normalize().dot(look) < HALF_ARC
                            || !caster.hasLineOfSight(victim)) continue;
                    if (Frozen.hurt(caster, victim, 9)) Hits.push(victim, look.multiply(0.3, 0, 0.3).add(0, 0.15, 0));
                }
                return true;
            });
        }
    }

    /** Una sfera chiude il bersaglio, ma Barbabianca la rompe con la sua forza, capitolo 567. */
    private static final class IceBall extends Move.Quick {
        private static final double REACH = 12;
        private static final int SEALED = 100;
        /** Quanto regge contro chi ha una volontà più forte di chi l'ha lanciata. */
        private static final int SEALED_STRONGER = 24;
        /** Sotto questa forza, quella di un golem di ferro, nessuno la rompe: neanche contro chi è alle prime armi. */
        private static final double STRONG = 25;

        private IceBall() {
            super("ice_ball", 280);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, REACH);
            Vec3 at = victim == null ? Aim.end(caster, caster.getEyePosition(), REACH) : victim.getBoundingBox().getCenter();
            Fx.burst(Hits.level(caster), HieFx.ICE_BALL, new FxAnchor.Body(caster.getId()), at, 1);
            if (victim == null) return;
            int ticks = Haki.strength(victim) > Math.max(STRONG, Haki.strength(caster)) ? SEALED_STRONGER : SEALED;
            Ongoing.start(age -> {
                if (age + 1 < HieFx.ICE_BALL.travelTicks()) return false;
                if (victim.isAlive()) Frozen.freeze(caster, victim, 5, ticks, HieFx.FROZEN_BALL);
                return true;
            });
        }
    }

    /** Lance sospese che partono una dopo l'altra, capitolo 567. Ognuna segue lo sguardo di quando parte. */
    private static final class Partisan extends Move.Charged {
        private static final double RANGE = 32;
        private static final int MAX_SPEARS = 6;
        private static final int TICKS_BETWEEN = 3;

        private Partisan() {
            super("partisan", 140, HieFx.PARTISAN_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            int spears = 1 + Math.round(charge * (MAX_SPEARS - 1));
            Fx.burst(Hits.level(caster), HieFx.COMMAND, new FxAnchor.Body(caster.getId()), null, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                if (age % TICKS_BETWEEN == 0) launch(caster, age / TICKS_BETWEEN);
                return age / TICKS_BETWEEN >= spears - 1;
            });
        }

        /** I posti sono gli stessi in cui l'effetto della carica le mostra sospese. */
        private static Vec3 hanging(LivingEntity caster, int spear) {
            double across = (spear % 2 == 0 ? 1 : -1) * (0.7 + 0.5 * (spear / 2));
            double above = 0.9 - 0.3 * (spear / 2);
            Vec3 ahead = Vec3.directionFromRotation(0, Aim.yaw(caster));
            return caster.getEyePosition().add(new Vec3(-ahead.z, 0, ahead.x).scale(across)).add(0, above, 0);
        }

        private static void launch(LivingEntity caster, int spear) {
            ServerLevel level = Hits.level(caster);
            Vec3 from = hanging(caster, spear);
            LivingEntity aimed = Aim.victim(caster, RANGE);
            Vec3 to = aimed == null ? Aim.end(caster, caster.getEyePosition(), RANGE) : aimed.getBoundingBox().getCenter();
            Fx.burst(level, HieFx.PARTISAN, new FxAnchor.Point(from, 0, 0), to, 1);
            int flight = HieFx.PARTISAN.travelTicks();
            Ongoing.start(age -> {
                Vec3 start = from.lerp(to, (double) age / flight), end = from.lerp(to, (double) (age + 1) / flight);
                for (LivingEntity victim : Hits.targets(caster, new AABB(start, end).inflate(0.5))) {
                    AABB body = victim.getBoundingBox().inflate(0.4);
                    if (!body.contains(start) && body.clip(start, end).isEmpty()) continue;
                    Frozen.hurt(caster, victim, 6);
                    return true;
                }
                if (age + 1 < flight) return false;
                // Dove si pianta resta un blocco di ghiaccio, buono come riparo o come gradino.
                MeltingIce.place(caster, BlockPos.containing(to.subtract(to.subtract(from).normalize().scale(0.3))),
                        MeltingIce.Kind.SOLID, BUILT_TICKS);
                return true;
            });
        }
    }

    /** Un enorme fagiano di ghiaccio, contro Ace: vola piano, gela ciò che sorvola, e un muro di fuoco lo annulla. */
    private static final class PheasantBeak extends Move.Charged {
        private static final int RANGE = 40;
        private static final double BLOCKS_PER_TICK = 1;
        private static final double RADIUS = 2.4;

        private PheasantBeak() {
            super("pheasant_beak", 500, HieFx.PHEASANT_BEAK_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            ServerLevel level = Hits.level(caster);
            float power = Mth.lerp(charge, 0.5f, 1);
            double radius = RADIUS * power;
            Vec3 look = Aim.look(caster);
            Vec3 from = caster.getEyePosition().add(look.scale(2));
            double length = Aim.end(caster, caster.getEyePosition(), RANGE * power).distanceTo(caster.getEyePosition()) - 2;
            int stretch = HieFx.PHEASANT_BEAK.travelTicks();
            Set<LivingEntity> struck = new HashSet<>();
            Fx.burst(level, HieFx.COMMAND, new FxAnchor.Body(caster.getId()), null, 1);
            Ongoing.start(age -> {
                double gone = age * BLOCKS_PER_TICK;
                Vec3 at = from.add(look.scale(gone));
                AABB body = AABB.ofSize(at, 0, 0, 0).inflate(radius);
                if (Heat.isHot(level, body)) {
                    Fx.burst(level, HieFx.STEAM, new FxAnchor.Point(at, 0, 0), null, 3 * power);
                    return true;
                }
                if (gone >= length) {
                    land(caster, at, radius, power, struck);
                    return true;
                }
                if (age % stretch == 0) {
                    Fx.burst(level, HieFx.PHEASANT_BEAK, new FxAnchor.Point(at, 0, 0), at.add(look.scale(stretch * BLOCKS_PER_TICK)), power);
                }
                for (LivingEntity victim : Hits.targets(caster, body)) {
                    if (struck.add(victim)) Frozen.freeze(caster, victim, 14 * power, 80, HieFx.FROZEN);
                }
                freezeBelow(caster, at, Mth.floor(radius));
                return false;
            });
        }

        private static void freezeBelow(LivingEntity caster, Vec3 at, int radius) {
            BlockPos below = BlockPos.containing(at);
            for (int x = -radius; x <= radius; x++) {
                for (int z = -radius; z <= radius; z++) {
                    MeltingIce.cover(caster, below.getX() + x, below.getY(), below.getZ() + z, BUILT_TICKS);
                }
            }
        }

        /** Dove si schianta crescono guglie di ghiaccio, mai addosso a qualcuno. */
        private static void land(LivingEntity caster, Vec3 at, double radius, float power, Set<LivingEntity> struck) {
            ServerLevel level = Hits.level(caster);
            Fx.burst(level, HieFx.PHEASANT_END, new FxAnchor.Point(at, 0, 0), null, power);
            for (LivingEntity victim : Hits.targets(caster, AABB.ofSize(at, 0, 0, 0).inflate(radius * 1.8))) {
                if (struck.add(victim)) Frozen.freeze(caster, victim, 12 * power, 80, HieFx.FROZEN);
            }
            BlockPos center = BlockPos.containing(at);
            int reach = Mth.ceil(radius);
            for (int x = -reach; x <= reach; x++) {
                for (int z = -reach; z <= reach; z++) {
                    double away = Math.sqrt(x * x + z * z);
                    if (away > reach) continue;
                    OptionalInt ground = MeltingIce.cover(caster, center.getX() + x, center.getY(), center.getZ() + z, BUILT_TICKS);
                    int height = (int) Math.round((reach - away) * 1.3 * level.random.nextFloat());
                    for (int y = 0; y < height && ground.isPresent(); y++) {
                        MeltingIce.place(caster, new BlockPos(center.getX() + x, ground.getAsInt() + y, center.getZ() + z),
                                MeltingIce.Kind.SOLID, BUILT_TICKS);
                    }
                }
            }
        }
    }
}
