package crazypiece.fruit.kira;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.entity.npc.AbstractVillager;
import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.monster.Enemy;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.combat.Helpless;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.move.Move;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Le mosse di Jozu. Stile: mettiti davanti, prendi il colpo, poi travolgi chi l'ha dato. La ricerca è in docs/frutti/kira.md. */
public final class KiraMoves {
    /** Quanto lontano arrivano le braccia. */
    private static final double GRASP = 3.5;
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("kira_ram"));

    /** Chi protegge ognuno, adesso. */
    private static final Map<LivingEntity, LivingEntity> WARDS = PerBody.map();
    /** Chi sta facendo una mossa che non deve costare vigore. */
    private static final Set<LivingEntity> STRIKING = PerBody.set();

    public static final List<Move> ALL = List.of(new DiamondBody(), new DiamondShield(), new BrilliantPunk(),
            new DiamondQuake(), new DiamondKick(), new DiamondThrow(), new DiamondFall());

    private KiraMoves() {}

    /** Durante uno scudo o una carica il diamante non costa vigore: la mossa ha già la sua ricarica. */
    static boolean isBusy(LivingEntity owner) {
        return WARDS.containsKey(owner) || STRIKING.contains(owner);
    }

    static @Nullable LivingEntity guardOf(LivingEntity ward) {
        for (var guard : WARDS.entrySet()) {
            if (guard.getValue() == ward && guard.getKey().isAlive() && guard.getKey().distanceTo(ward) < 4) return guard.getKey();
        }
        return null;
    }

    /** Diventa diamante finché dura la mossa. Chi lo era già lo resta. */
    private static Runnable harden(LivingEntity caster) {
        boolean before = Forms.of(caster) == Form.KIRA_DIAMOND;
        Forms.set(caster, Form.KIRA_DIAMOND);
        return () -> {
            if (!before && Forms.of(caster) == Form.KIRA_DIAMOND) Forms.set(caster, Form.NONE);
        };
    }

    /** Diamante senza costo finché dura il colpo. */
    private static Runnable strike(LivingEntity caster) {
        STRIKING.add(caster);
        Runnable soften = harden(caster);
        return () -> {
            STRIKING.remove(caster);
            soften.run();
        };
    }

    /** @return chi si può prendere da davanti, o nessuno: in quel caso chi ci prova lo legge */
    private static @Nullable LivingEntity grab(LivingEntity caster) {
        LivingEntity victim = Aim.victim(caster, GRASP);
        if (victim == null) {
            Blows.tell(caster, "kira.nobody_to_grab");
            return null;
        }
        return Blows.canHold(caster, victim) ? victim : null;
    }

    /** Tiene chi è stato preso in un punto, dovunque lui voglia andare. */
    private static void carry(LivingEntity victim, Vec3 spot) {
        victim.setDeltaMovement(spot.subtract(victim.position()));
        victim.hurtMarked = true;
        victim.resetFallDistance();
        victim.stopUsingItem();
    }

    /** Il gesto con cui Jozu ferma il taglio di Mihawk, capitolo 553. */
    private static final class DiamondBody extends Move.Quick {
        private DiamondBody() {
            super("diamond_body", 80);
        }

        @Override
        protected void cast(LivingEntity caster) {
            boolean diamond = Forms.of(caster) == Form.KIRA_DIAMOND;
            Blows.onGround(caster, diamond ? KiraFx.DIAMOND_OFF : KiraFx.DIAMOND_BODY, 1);
            Forms.set(caster, diamond ? Form.NONE : Form.KIRA_DIAMOND);
        }
    }

    /** Un balzo davanti a chi sta per essere colpito. */
    private static final class DiamondShield extends Move.Quick {
        private static final double RANGE = 12;
        private static final int LEAP = 6;
        private static final int GUARD = 40;
        private static final double AHEAD = 1.3;

        private DiamondShield() {
            super("diamond_shield", 280);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity ward = Aim.victim(caster, RANGE);
            if (ward == null || !isFriend(ward)) {
                Blows.tell(caster, "kira.needs_ally");
                return;
            }
            Vec3 danger = danger(caster, ward), from = caster.position();
            Vec3 spot = ward.position().add(danger.scale(AHEAD + ward.getBbWidth() / 2));
            WARDS.put(caster, ward);
            Runnable soften = harden(caster);
            Blows.burst(caster, KiraFx.DIAMOND_SHIELD, null, 1);
            Ongoing.start(age -> {
                if (!caster.isAlive() || !ward.isAlive() || caster.level() != ward.level() || Helpless.is(caster) || age >= LEAP + GUARD) {
                    WARDS.remove(caster);
                    soften.run();
                    return true;
                }
                if (age > LEAP) return false;
                double done = Math.min((age + 1.0) / LEAP, 1);
                Vec3 next = from.lerp(spot, done).add(0, from.distanceTo(spot) * 0.35 * done * (1 - done), 0);
                caster.setDeltaMovement(next.subtract(caster.position()));
                caster.hurtMarked = true;
                caster.resetFallDistance();
                return false;
            });
        }

        /** Un mob ostile non si protegge. */
        private static boolean isFriend(LivingEntity ward) {
            return ward instanceof Player || ward instanceof AbstractVillager || ward instanceof TamableAnimal pet && pet.isTame();
        }

        /** Da dove arriva il pericolo: il nemico più vicino, o davanti a chi si protegge. */
        private static Vec3 danger(LivingEntity caster, LivingEntity ward) {
            return Hits.targets(caster, ward.getBoundingBox().inflate(20)).stream().filter(Enemy.class::isInstance)
                    .min(Comparator.comparingDouble(enemy -> enemy.distanceToSqr(ward)))
                    .map(enemy -> enemy.position().subtract(ward.position()).multiply(1, 0, 1).normalize())
                    .orElseGet(() -> Vec3.directionFromRotation(0, ward.getYHeadRot()));
        }
    }

    /** Capitolo 560: la spalla di diamante contro un avversario. Parte piano, poi niente la ferma. */
    private static final class BrilliantPunk extends Move.Charged {
        private static final double RANGE = 16;

        private BrilliantPunk() {
            super("brilliant_punk", 280, KiraFx.BRILLIANT_PUNK_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Vec3 way = Blows.ahead(caster), from = caster.position();
            double range = RANGE * Mth.lerp(charge, 0.35f, 1);
            float power = Mth.lerp(charge, 0.5f, 1);
            Runnable soften = strike(caster);

            Set<LivingEntity> hit = new HashSet<>();
            Blows.burst(caster, KiraFx.BRILLIANT_PUNK, null, 1);
            Ongoing.start(age -> {
                double gone = caster.position().subtract(from).horizontalDistance();
                if (!caster.isAlive() || Helpless.is(caster) || gone >= range || age > 40 || age > 3 && caster.horizontalCollision) {
                    soften.run();

                    caster.setDeltaMovement(way.scale(0.1));
                    caster.hurtMarked = true;
                    return true;
                }
                double speed = Math.min(0.25 + age * 0.12, 1.3);
                caster.setDeltaMovement(way.x * speed, Math.min(caster.getDeltaMovement().y, 0) - 0.08, way.z * speed);
                caster.hurtMarked = true;
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.6, 0, 0.6).expandTowards(way.scale(speed)))) {
                    if (!hit.add(victim)) continue;
                    boolean first = hit.size() == 1;
                    victim.stopUsingItem();
                    if (!Blows.hurt(caster, victim, DAMAGE, (first ? 16 : 9) * power)) continue;
                    Hits.push(victim, way.scale((first ? 2.6 : 1) * power).add(0, first ? 0.55 : 0.35, 0));
                    Blows.burstAt(caster, KiraFx.PUNK_HIT, Blows.centerOf(victim), first ? 1 : 0.6f);
                }
                return false;
            });
        }
    }

    /** Una richiesta di federico: il pugno di diamante fa tremare il terreno. Tre onde corrono via, e saltarle è il modo di evitarle. */
    private static final class DiamondQuake extends Move.Quick {
        private static final int LANDS_AT = 6;
        private static final int WAVES = 3;
        private static final int TICKS_BETWEEN = 5;
        private static final double SPEED = 1.2;
        private static final double RADIUS = 9;

        private DiamondQuake() {
            super("diamond_quake", 240);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!caster.onGround()) {
                Blows.tell(caster, "needs_ground");
                return;
            }
            Runnable soften = strike(caster);
            Blows.onGround(caster, KiraFx.DIAMOND_QUAKE, 1);
            Vec3 center = caster.position();
            Ongoing.start(age -> {
                if (!caster.isAlive()) {
                    soften.run();
                    return true;
                }
                if (age == LANDS_AT + 4) soften.run();
                boolean running = age < LANDS_AT;
                for (int wave = 0; wave < WAVES; wave++) {
                    double far = (age - LANDS_AT - wave * TICKS_BETWEEN) * SPEED;
                    if (far >= RADIUS) continue;
                    running = true;
                    if (far >= 0) shake(caster, center, far, wave == 0 ? 8 : 4);
                }
                return !running;
            });
        }

        /** Chi sta a terra, nell'anello che l'onda attraversa in questo tick. */
        private static void shake(LivingEntity caster, Vec3 center, double far, float damage) {
            for (LivingEntity victim : Hits.targets(caster, AABB.ofSize(center, 2 * RADIUS + 2, 3, 2 * RADIUS + 2))) {
                Vec3 away = victim.position().subtract(center).multiply(1, 0, 1);
                if (!victim.onGround() || away.length() < far || away.length() >= far + SPEED) continue;
                float near = 1 - 0.4f * (float) (far / RADIUS);
                if (!Blows.hurt(caster, victim, DAMAGE, damage * near)) continue;
                Hits.push(victim, new Vec3(0, 0.22, 0));
                Blows.slow(victim, 20, 2);
            }
        }
    }

    /** Una richiesta di federico: un calcio dritto con la gamba di diamante. Nessuno scudo lo para. */
    private static final class DiamondKick extends Move.Quick {
        private static final int LANDS_AT = 4;
        private static final double REACH = 3.4;

        private DiamondKick() {
            super("diamond_kick", 120);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Runnable soften = strike(caster);
            Blows.burst(caster, KiraFx.DIAMOND_KICK, null, 1);
            Ongoing.start(age -> {
                if (age == LANDS_AT && caster.isAlive()) {
                    Vec3 way = Blows.ahead(caster);
                    for (LivingEntity victim : Blows.inSight(caster, REACH, 0.6)) {
                        victim.stopUsingItem();
                        if (!Blows.hurt(caster, victim, DAMAGE, 13)) continue;
                        Hits.push(victim, way.scale(1.9).add(0, 0.4, 0));
                        Blows.burstAt(caster, KiraFx.PUNK_HIT, Blows.centerOf(victim), 0.6f);
                    }
                }
                if (age < LANDS_AT + 6) return false;
                soften.run();
                return true;
            });
        }
    }

    /** Una richiesta di federico: lo solleva sopra la testa e lo scaglia in avanti. Il danno arriva quando tocca terra. */
    private static final class DiamondThrow extends Move.Quick {
        private static final int LIFTED = 9;
        private static final int LONGEST = 60;

        private DiamondThrow() {
            super("diamond_throw", 260);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = grab(caster);
            if (victim == null) return;
            Runnable soften = strike(caster);
            Blows.burst(caster, KiraFx.DIAMOND_THROW, null, 1);
            Vec3 from = victim.position();
            Ongoing.start(age -> {
                if (!caster.isAlive() || !victim.isAlive() || caster.level() != victim.level() || Helpless.is(caster)) {
                    soften.run();
                    return true;
                }
                if (age < LIFTED) {
                    Vec3 over = caster.position().add(0, caster.getBbHeight() + 0.25, 0);
                    carry(victim, from.lerp(over, Math.min((age + 1) / 6.0, 1)));
                    return false;
                }
                soften.run();
                victim.setDeltaMovement(Blows.ahead(caster).scale(1.45).add(0, 0.42, 0));
                victim.hurtMarked = true;
                Ongoing.start(flown -> crash(caster, victim, flown));
                return true;
            });
        }

        private static boolean crash(LivingEntity caster, LivingEntity victim, int flown) {
            if (!victim.isAlive() || flown > LONGEST) return true;
            victim.resetFallDistance();
            if (flown < 3 || !victim.onGround() && !victim.horizontalCollision && !victim.isInWater()) return false;
            Blows.hurt(caster, victim, DAMAGE, 14);
            Blows.slow(victim, 30, 3);
            Blows.burstAt(caster, KiraFx.CRASH, victim.position(), 1);
            return true;
        }
    }

    /** Una richiesta di federico: si lancia in aria con lui e ricadono insieme. Il diamante non sente l'urto, l'altro sì. */
    private static final class DiamondFall extends Move.Quick {
        private static final int GRABBED = 4;
        /** Un mob si vede dov'era qualche tick prima: lo si tiene avanti di tanto, o in volo sembra staccato. */
        private static final int MOB_LAG = 4;
        private static final double RISE = 1.25;
        private static final double PULL = 0.13;
        private static final int LONGEST = 100;

        private DiamondFall() {
            super("diamond_fall", 360);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = grab(caster);
            if (victim == null) return;
            Runnable soften = strike(caster);
            Blows.burst(caster, KiraFx.DIAMOND_FALL, null, 1);
            Vec3 way = Blows.ahead(caster), from = victim.position();
            Ongoing.start(age -> {
                if (!caster.isAlive() || !victim.isAlive() || caster.level() != victim.level() || Helpless.is(caster) || age > LONGEST) {
                    soften.run();
                    return true;
                }
                caster.resetFallDistance();
                double hug = (caster.getBbWidth() + victim.getBbWidth()) / 2 + 0.1;
                Vec3 arms = caster.position().add(way.scale(hug)).add(0, 0.25, 0);
                if (age < GRABBED) {
                    carry(victim, from.lerp(arms, (age + 1.0) / GRABBED));
                    return false;
                }
                double speed = Math.max(RISE - PULL * (age - GRABBED), -1.5);
                // Un soffitto li rimanda giù subito.
                if (speed > 0 && age > GRABBED + 1 && caster.verticalCollision) speed = -0.6;
                if (speed < 0 && (caster.onGround() || caster.isInWater())) {
                    soften.run();
                    caster.setDeltaMovement(Vec3.ZERO);
                    caster.hurtMarked = true;
                    victim.resetFallDistance();
                    Blows.hurt(caster, victim, DAMAGE, 18);
                    Blows.pin(victim, 20);
                    Blows.onGround(caster, KiraFx.FALL_LAND, 1);
                    return true;
                }
                caster.setDeltaMovement(way.x * 0.12, speed, way.z * 0.12);
                caster.hurtMarked = true;
                carry(victim, arms.add(new Vec3(way.x * 0.12, speed, way.z * 0.12).scale(victim instanceof Player ? 1 : MOB_LAG)));
                return false;
            });
        }
    }
}
