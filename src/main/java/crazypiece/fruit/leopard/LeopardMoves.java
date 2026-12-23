package crazypiece.fruit.leopard;

import crazypiece.move.Aim;
import crazypiece.combat.Blows;
import net.minecraft.network.chat.Component;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.Ongoing;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Le mosse di Rob Lucci che vengono dal frutto e non dai Rokushiki. Stile: scegli una preda, saltale addosso e non lasciarla.
 * La ricerca è in docs/frutti/leopard.md.
 */
public final class LeopardMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("leopard_claw"));
    /** Chi ognuno tiene adesso, con i denti o con la coda. */
    private static final Map<LivingEntity, LivingEntity> HELD = new WeakHashMap<>();

    public static final List<Move> ALL = List.of(
            new Shift("leopard_hybrid", Form.LEOPARD_HYBRID, LeopardFx.LEOPARD_HYBRID),
            new Shift("leopard_beast", Form.LEOPARD_BEAST, LeopardFx.LEOPARD_BEAST),
            new Claws(), new Pounce(), new Bite(), new TailGrip(), new KamieBushin(), new Maul(), new Dash(), new Wheel());

    private LeopardMoves() {}

    private static Vec3 centerOf(LivingEntity body) {
        return body.getBoundingBox().getCenter();
    }

    /** @return falso se in questa forma non si può, e allora lo dice */
    private static boolean needs(LivingEntity caster, boolean hybridOnly) {
        Form form = Forms.of(caster);
        if (hybridOnly ? LeopardBody.isHybrid(form) : LeopardBody.isTransformed(form)) return true;
        tell(caster, hybridOnly ? "needs_hybrid" : "needs_form");
        return false;
    }

    private static void tell(LivingEntity caster, String message) {
        if (caster instanceof Player player) player.displayClientMessage(Component.translatable("message.crazypiece.leopard." + message), true);
    }

    private static boolean hurt(LivingEntity caster, LivingEntity victim, float damage) {
        victim.invulnerableTime = 0;
        return victim.hurt(victim.level().damageSources().source(DAMAGE, caster), damage);
    }

    private static void slow(LivingEntity victim, int ticks, int strength) {
        victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks, strength, false, false));
    }

    private static void burst(LivingEntity caster, FxCue cue, @Nullable Vec3 target) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Body(caster.getId()), target, 1);
    }

    /** Cambiare corpo: la stessa mossa di nuovo riporta umani. */
    private static final class Shift extends Move.Quick {
        private final Form form;
        private final FxCue cue;

        private Shift(String name, Form form, FxCue cue) {
            super(name, 40);
            this.form = form;
            this.cue = cue;
        }

        @Override
        protected void cast(LivingEntity caster) {
            Form next = Forms.of(caster) == form ? Form.NONE : form;
            Fx.burst(Hits.level(caster), cue, new FxAnchor.Ground(caster.getId()), null, 1);
            Forms.set(caster, next);
        }
    }

    /** Unghie affilate come lame, capitolo 349. Tre colpi, cinque più svelti a muscoli compressi; l'ultimo lascia l'odore del sangue. */
    private static final class Claws extends Move.Quick {
        private static final double REACH = 3.5;
        private static final double FACING = 0.5;
        private static final FxCue[] CUES = {LeopardFx.CLAWS_RIGHT, LeopardFx.CLAWS_LEFT};
        private static final int HUNT_TICKS = 100;

        private Claws() {
            super("leopard_claws", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needs(caster, true)) return;
            Form form = Forms.of(caster);
            boolean slim = form == Form.LEOPARD_SLIM;
            int slashes = slim ? 5 : 3, ticksBetween = slim ? 3 : 5;
            Ongoing.start(age -> {
                if (!caster.isAlive() || Forms.of(caster) != form) return true;
                int slash = age / ticksBetween;
                boolean last = slash == slashes - 1;
                if (age % ticksBetween == 0) burst(caster, last ? LeopardFx.CLAWS_CROSS : CUES[slash % CUES.length], null);
                if (age % ticksBetween != 2) return false;
                LivingEntity prey = slash(caster, last ? 6 : slim ? 2.5f : 4);
                if (last && prey != null) hunt(caster, prey);
                return last;
            });
        }

        private static @Nullable LivingEntity slash(LivingEntity caster, float damage) {
            Vec3 look = Aim.look(caster);
            LivingEntity first = null;
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH))) {
                Vec3 toward = centerOf(victim).subtract(caster.getEyePosition());
                if (toward.length() - victim.getBbWidth() / 2 > REACH || toward.normalize().dot(look) < FACING
                        || !caster.hasLineOfSight(victim) || !hurt(caster, victim, damage)) continue;
                Hits.push(victim, look.multiply(0.12, 0, 0.12));
                if (first == null || victim.distanceTo(caster) < first.distanceTo(caster)) first = victim;
            }
            return first;
        }

        /** Più veloce solo mentre corre verso la preda: fuggire non è cacciare. */
        private static void hunt(LivingEntity caster, LivingEntity prey) {
            Ongoing.start(age -> {
                if (!prey.isAlive() || !caster.isAlive() || caster.level() != prey.level()) return true;
                Vec3 way = prey.position().subtract(caster.position()).normalize();
                if (age % 4 == 0 && way.dot(Vec3.directionFromRotation(0, Aim.yaw(caster))) > 0.5) {
                    caster.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 8, 1, false, false, false));
                }
                if (age % 10 == 0 && caster instanceof ServerPlayer viewer) {
                    Fx.show(viewer, LeopardFx.SCENT, new FxAnchor.Point(centerOf(prey), 0, 0), null, 1);
                }
                return age >= HUNT_TICKS;
            });
        }
    }

    /** Si schiaccia, salta ad arco e cade sulla preda, che resta a terra. */
    private static final class Pounce extends Move.Charged {
        private static final int PINNED = 30;
        /** Forza del rallentamento di chi è a terra: nessuna altra mossa ne dà uno così. */
        private static final int PIN = 9;

        private Pounce() {
            super("leopard_pounce", 140, LeopardFx.POUNCE_CHARGE, 12);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (!needs(caster, false)) return;
            double reach = Mth.lerp(charge, 5, 14);
            LivingEntity aimed = Aim.victim(caster, reach);
            Vec3 from = caster.position();
            Vec3 to = aimed == null ? Aim.end(caster, caster.getEyePosition(), reach).subtract(0, caster.getEyeHeight(), 0) : aimed.position();
            double far = from.distanceTo(to);
            int flight = Math.max(Mth.ceil(far / 1.3), 4);
            float damage = Mth.lerp(charge, 6, 10);
            burst(caster, LeopardFx.POUNCE, null);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(0.7))) {
                    land(caster, victim, damage);
                    return true;
                }
                if (age >= flight || age > 2 && caster.horizontalCollision) return true;
                double done = (age + 1.0) / flight;
                Vec3 next = from.lerp(to, done).add(0, far * 0.7 * done * (1 - done), 0);
                caster.setDeltaMovement(next.subtract(caster.position()));
                caster.hurtMarked = true;
                caster.resetFallDistance();
                return false;
            });
        }

        private static void land(LivingEntity caster, LivingEntity victim, float damage) {
            caster.setDeltaMovement(Vec3.ZERO);
            caster.hurtMarked = true;
            if (hurt(caster, victim, damage)) slow(victim, victim instanceof Player ? PINNED / 2 : PINNED, PIN);
            Fx.burst(Hits.level(caster), LeopardFx.POUNCE_LAND, new FxAnchor.Point(victim.position(), 0, 0), null, 1);
        }
    }

    /** Ciò che si tiene stretto finché si preme: la preda si sceglie all'inizio e non cambia. */
    private abstract static class Hold extends Move.Sustained {
        private final double reach;
        private final boolean hybridOnly;

        private Hold(String name, int cooldown, FxCue cue, double reach, boolean hybridOnly) {
            super(name, cooldown, cue, 3, 60);
            this.reach = reach;
            this.hybridOnly = hybridOnly;
        }

        @Override
        protected final void sustain(LivingEntity caster, int tick) {
            if (tick == 0) {
                HELD.remove(caster);
                LivingEntity prey = needs(caster, hybridOnly) ? Aim.victim(caster, reach) : null;
                if (prey != null && Blows.canHold(caster, prey)) HELD.put(caster, prey);
            }
            LivingEntity prey = HELD.get(caster);
            if (prey == null || !prey.isAlive() || prey.level() != caster.level() || prey.distanceTo(caster) > reach + 4) {
                HELD.remove(caster);
                MoveUse.interrupt(caster);
                return;
            }
            grip(caster, prey, tick);
        }

        abstract void grip(LivingEntity caster, LivingEntity prey, int tick);
    }

    /** I denti nella spalla: dovunque vada la preda, lui è lì. */
    private static final class Bite extends Hold {
        private static final int TICKS_BETWEEN = 10;

        private Bite() {
            super("leopard_bite", 180, LeopardFx.BITE, 3, false);
        }

        @Override
        void grip(LivingEntity caster, LivingEntity prey, int tick) {
            Vec3 away = caster.position().subtract(prey.position()).multiply(1, 0, 1).normalize();
            Vec3 latched = prey.position().add(away.scale((prey.getBbWidth() + caster.getBbWidth()) / 2 + 0.15))
                    .add(0, Math.max(prey.getBbHeight() * 0.8 - caster.getEyeHeight(), 0), 0);
            caster.setDeltaMovement(latched.subtract(caster.position()).scale(0.7));
            caster.hurtMarked = true;
            caster.resetFallDistance();
            slow(prey, 6, 1);
            if (tick % TICKS_BETWEEN != 0) return;
            hurt(caster, prey, 3.5f);
            burst(caster, LeopardFx.BITE_TEAR, prey.getEyePosition().lerp(centerOf(prey), 0.5));
        }
    }

    /** La coda avvolge e non lascia andare: così Lucci tiene fermo chi sta per colpire. */
    private static final class TailGrip extends Hold {
        private static final double LEASH = 2.4;

        private TailGrip() {
            super("tail_grip", 240, LeopardFx.TAIL_GRIP, 4, true);
        }

        @Override
        void grip(LivingEntity caster, LivingEntity prey, int tick) {
            Vec3 way = caster.position().subtract(prey.position());
            slow(prey, 6, 4);
            if (way.length() > LEASH) {
                prey.setDeltaMovement(way.normalize().scale(Math.min((way.length() - LEASH) * 0.5, 0.9)).add(0, 0.05, 0));
                prey.hurtMarked = true;
            }
            if (tick % 10 == 0) burst(caster, LeopardFx.TAIL_WRAP, centerOf(prey));
        }
    }

    /**
     * Seimei Kikan, Kami-e Bushin: Lucci comprime i muscoli dell'ibrido. Di nuovo è Kaijo, capitolo 427: li lascia andare e
     * torna grosso.
     */
    private static final class KamieBushin extends Move.Quick {
        private KamieBushin() {
            super("kamie_bushin", 60);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needs(caster, true)) return;
            boolean slim = Forms.of(caster) == Form.LEOPARD_SLIM;
            Fx.burst(Hits.level(caster), slim ? LeopardFx.KAIJO : LeopardFx.KAMIE_BUSHIN, new FxAnchor.Ground(caster.getId()), null, 1);
            Forms.set(caster, slim ? Form.LEOPARD_HYBRID : Form.LEOPARD_SLIM);
        }
    }

    /** Il leopardo intero sbrana: quattro strappi con le zampe addosso, poi scaglia via la preda. Dopo il balzo fa più male. */
    private static final class Maul extends Move.Quick {
        private static final double REACH = 3;
        private static final int TICKS_BETWEEN = 4;
        private static final int TEARS = 4;
        private static final float ON_THE_GROUND = 1.5f;

        private Maul() {
            super("leopard_maul", 200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (Forms.of(caster) != Form.LEOPARD_BEAST) {
                tell(caster, "needs_beast");
                return;
            }
            LivingEntity prey = Aim.victim(caster, REACH);
            if (prey == null || !Blows.canHold(caster, prey)) return;
            var held = prey.getEffect(MobEffects.MOVEMENT_SLOWDOWN);
            float power = held != null && held.getAmplifier() >= Pounce.PIN ? ON_THE_GROUND : 1;
            burst(caster, LeopardFx.MAUL, null);
            Ongoing.start(age -> {
                if (!caster.isAlive() || !prey.isAlive() || caster.level() != prey.level() || Forms.of(caster) != Form.LEOPARD_BEAST
                        || prey.distanceTo(caster) > REACH + 2) return true;
                if (age < TEARS * TICKS_BETWEEN) {
                    slow(prey, 4, Pounce.PIN);
                    if (age % TICKS_BETWEEN == 1) {
                        hurt(caster, prey, 3 * power);
                        burst(caster, LeopardFx.BITE_TEAR, centerOf(prey));
                    }
                    return false;
                }
                hurt(caster, prey, 4 * power);
                prey.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
                Hits.push(prey, Vec3.directionFromRotation(0, Aim.yaw(caster)).scale(1.1).add(0, 0.45, 0));
                burst(caster, LeopardFx.MAUL_THROW, centerOf(prey));
                return true;
            });
        }
    }

    /** Una richiesta di federico: uno scatto raso terra, che finisce con un'artigliata su chi trova davanti. */
    private static final class Dash extends Move.Quick {
        private static final double SPEED = 1.5;
        private static final int LONGEST = 7;
        private static final double REACH = 3.2;
        private static final int LANDS_AT = 2;

        private Dash() {
            super("leopard_dash", 110);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needs(caster, false)) return;
            Vec3 way = Blows.ahead(caster);
            burst(caster, LeopardFx.DASH, null);
            Ongoing.start(age -> {
                if (!caster.isAlive()) return true;
                boolean found = !Hits.targets(caster, caster.getBoundingBox().inflate(0.4, 0, 0.4).expandTowards(way.scale(SPEED * 2))).isEmpty();
                if (!found && age < LONGEST && !(age > 2 && caster.horizontalCollision)) {
                    caster.setDeltaMovement(way.x * SPEED, Math.min(caster.getDeltaMovement().y, 0), way.z * SPEED);
                    caster.hurtMarked = true;
                    caster.resetFallDistance();
                    return false;
                }
                caster.setDeltaMovement(way.scale(0.15));
                caster.hurtMarked = true;
                burst(caster, LeopardFx.DASH_SLASH, null);
                Ongoing.start(after -> {
                    if (after < LANDS_AT) return false;
                    // Una sfera poco avanti: chi è addosso conta, anche se lo slancio lo ha superato di mezzo passo.
                    for (LivingEntity victim : Blows.around(caster, centerOf(caster).add(way.scale(1.3)), REACH)) {
                        if (!caster.hasLineOfSight(victim) || !hurt(caster, victim, 10)) continue;
                        Hits.push(victim, way.scale(0.6).add(0, 0.25, 0));
                        burst(caster, LeopardFx.BITE_TEAR, centerOf(victim));
                    }
                    return true;
                });
                return true;
            });
        }
    }

    /** Una richiesta di federico, solo da ibrido: salta, gira su sé stesso come una ruota e l'impatto a terra ferisce chi è intorno. */
    private static final class Wheel extends Move.Quick {
        private static final double SPEED = 0.55;
        private static final double RISE = 0.95;
        private static final double PULL = 0.13;
        private static final double RADIUS = 3.8;
        /** Se sotto non c'è terreno. */
        private static final int LONGEST = 80;

        private Wheel() {
            super("leopard_wheel", 200);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needs(caster, true)) return;
            if (!caster.onGround()) {
                Blows.tell(caster, "needs_ground");
                return;
            }
            Vec3 way = Blows.ahead(caster);
            burst(caster, LeopardFx.WHEEL, null);
            Ongoing.start(age -> {
                if (!caster.isAlive() || caster.isInWater() || age > LONGEST) return true;
                caster.resetFallDistance();
                double fall = RISE - PULL * age;
                if (fall < 0 && caster.onGround()) {
                    land(caster);
                    return true;
                }
                caster.setDeltaMovement(way.x * SPEED, Math.max(fall, -1.5), way.z * SPEED);
                caster.hurtMarked = true;
                return false;
            });
        }

        private static void land(LivingEntity caster) {
            caster.setDeltaMovement(Vec3.ZERO);
            caster.hurtMarked = true;
            Blows.onGround(caster, LeopardFx.WHEEL_LAND, 1);
            for (LivingEntity victim : Blows.around(caster, caster.position().add(0, 0.5, 0), RADIUS)) {
                Vec3 away = victim.position().subtract(caster.position()).multiply(1, 0, 1);
                float near = 1 - 0.4f * (float) Math.min(away.length() / RADIUS, 1);
                if (hurt(caster, victim, 12 * near)) Hits.push(victim, away.normalize().scale(0.6 * near).add(0, 0.45 * near, 0));
            }
        }
    }
}
