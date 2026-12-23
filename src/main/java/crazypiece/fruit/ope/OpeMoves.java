package crazypiece.fruit.ope;

import crazypiece.CrazyPiece;
import crazypiece.combat.Hits;
import crazypiece.combat.Ongoing;
import crazypiece.combat.Relocate;
import crazypiece.fx.Fx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxCue;
import crazypiece.fruit.ope.Operated.Part;
import crazypiece.move.Aim;
import crazypiece.move.Move;
import crazypiece.move.MoveUse;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/** Le mosse di Trafalgar Law. Stile: scegli dove aprire la Room, poi smonta il nemico. La ricerca è in docs/frutti/ope.md. */
public final class OpeMoves {
    static final ResourceKey<DamageType> DAMAGE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("ope_cut"));
    /** Danno dentro il corpo: armatura e scudo non c'entrano. */
    static final ResourceKey<DamageType> INSIDE = ResourceKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("ope_inside"));

    public static final List<Move> ALL = List.of(
            new OpenRoom(), new Shambles(), new Amputate(), new Takt(), new Mes(), new InjectionShot(), new CounterShock(),
            new RadioKnife(), new GammaKnife());

    private OpeMoves() {}

    private static void tell(LivingEntity caster, String what) {
        if (caster instanceof Player player) player.displayClientMessage(Component.translatable("message.crazypiece.ope." + what), true);
    }

    private static @Nullable Room needsRoom(LivingEntity caster) {
        Room room = Room.of(caster);
        if (room == null) tell(caster, "needs_room");
        return room;
    }

    private static boolean needsSword(LivingEntity caster) {
        if (caster.getMainHandItem().is(ItemTags.SWORDS)) return true;
        tell(caster, "needs_sword");
        return false;
    }

    private static Vec3 centerOf(Entity body) {
        return body.getBoundingBox().getCenter();
    }

    private static void burst(LivingEntity caster, FxCue cue, @Nullable Vec3 target) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Body(caster.getId()), target, 1);
    }

    private static void at(LivingEntity caster, FxCue cue, Vec3 spot, float power) {
        Fx.burst(Hits.level(caster), cue, new FxAnchor.Point(spot, 0, Aim.yaw(caster)), null, power);
    }

    private static boolean hurt(LivingEntity caster, LivingEntity victim, ResourceKey<DamageType> kind, float damage) {
        victim.invulnerableTime = 0;
        return victim.hurt(victim.level().damageSources().source(kind, caster), damage);
    }

    private static int partTicks(LivingEntity victim, int forPlayers) {
        return victim instanceof Player ? forPlayers : forPlayers * 2;
    }

    /** Più tieni, più è grande. Se è già aperta la chiude. */
    private static final class OpenRoom extends Move.Charged {
        private OpenRoom() {
            super("room", 120, OpeFx.ROOM_CHARGE, 30);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            if (Room.of(caster) != null) Room.close(caster);
            else Room.open(caster, Mth.lerp(charge, 8, 24));
        }
    }

    /** Scambia due posti: sé e ciò che guarda, oppure i due bersagli scelti da accovacciato. Un oggetto a terra vale un uomo. */
    private static final class Shambles extends Move.Quick {
        private static final double REACH = 48;
        private static final Map<LivingEntity, Entity> MARKED = new WeakHashMap<>();

        private Shambles() {
            super("shambles", 30);
        }

        @Override
        protected void cast(LivingEntity caster) {
            Room room = needsRoom(caster);
            if (room == null) return;
            Entity aimed = aimed(caster, room);
            if (aimed == null) return;
            if (!caster.isShiftKeyDown()) {
                swap(caster, caster, aimed);
                return;
            }
            Entity marked = MARKED.remove(caster);
            if (marked == null || marked == aimed || !marked.isAlive() || marked.level() != caster.level() || !room.contains(marked)) {
                MARKED.put(caster, aimed);
                if (caster instanceof ServerPlayer viewer) {
                    Fx.show(viewer, OpeFx.SHAMBLES_MARK, new FxAnchor.Point(centerOf(aimed), 0, 0), null, 1);
                }
            } else {
                swap(caster, marked, aimed);
            }
        }

        private static @Nullable Entity aimed(LivingEntity caster, Room room) {
            Vec3 eye = caster.getEyePosition(), end = eye.add(Aim.look(caster).scale(REACH));
            var hit = ProjectileUtil.getEntityHitResult(caster.level(), caster, eye, end, new AABB(eye, end).inflate(1),
                    body -> (body instanceof LivingEntity && !body.isSpectator() || body instanceof ItemEntity) && body.isAlive()
                            && room.contains(body) && caster.hasLineOfSight(body), 0.5f);
            return hit == null ? null : hit.getEntity();
        }

        private static void swap(LivingEntity caster, Entity one, Entity other) {
            Vec3 first = centerOf(one), second = centerOf(other);
            if (!Relocate.swap(one, other)) {
                tell(caster, "no_space");
                return;
            }
            burst(caster, OpeFx.SHAMBLES, null);
            at(caster, OpeFx.SHAMBLES_SPOT, first, 1);
            at(caster, OpeFx.SHAMBLES_SPOT, second, 1);
        }
    }

    /** Stacca senza ferire: in alto le braccia, in basso le gambe. */
    private static final class Amputate extends Move.Quick {
        private static final double REACH = 16;
        private static final double WIDTH = 0.9;
        private static final int TICKS = 60;

        private Amputate() {
            super("amputate", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needsSword(caster)) return;
            Room room = needsRoom(caster);
            if (room == null) return;
            burst(caster, OpeFx.AMPUTATE, null);
            Vec3 eye = caster.getEyePosition(), look = Aim.look(caster);
            Vec3 ahead = Vec3.directionFromRotation(0, Aim.yaw(caster));
            for (LivingEntity victim : Hits.targets(caster, caster.getBoundingBox().inflate(REACH))) {
                Vec3 way = centerOf(victim).subtract(eye), flat = way.multiply(1, 0, 1);
                if (flat.length() > REACH || flat.normalize().dot(ahead) < WIDTH || !room.contains(victim)
                        || !Operated.canBe(victim) || !caster.hasLineOfSight(victim)) continue;
                double height = eye.y + look.y / Math.max(look.horizontalDistance(), 0.1) * flat.length();
                boolean high = height > victim.getY() + victim.getBbHeight() * 0.5;
                Operated.take(victim, high ? Part.ARMS : Part.LEGS, partTicks(victim, TICKS));
                at(caster, OpeFx.SEVER, victim.position().add(0, victim.getBbHeight() * (high ? 0.75 : 0.4), 0), 1);
            }
        }
    }

    /** Solleva tutto ciò che ha davanti e al rilascio lo scaglia, come la nave del G-5 al capitolo 660. */
    private static final class Takt extends Move.Sustained {
        private static final double FACING = 0.7;
        private static final double HEIGHT = 3.5;

        private Takt() {
            super("takt", 180, OpeFx.TAKT, 5, 60);
        }

        @Override
        protected void sustain(LivingEntity caster, int tick) {
            if (tick > 0) return;
            Room room = needsRoom(caster);
            List<Entity> lifted = room == null ? List.of() : lifted(caster, room);
            if (lifted.isEmpty()) {
                MoveUse.interrupt(caster);
                return;
            }
            double[] heights = lifted.stream().mapToDouble(body -> body.getY() + HEIGHT).toArray();
            for (Entity body : lifted) at(caster, OpeFx.TAKT_LIFT, body.position(), Math.max(body.getBbWidth(), 0.5f));
            Ongoing.start(age -> {
                boolean holds = MoveUse.isUsing(caster, this) && Room.of(caster) == room;
                Vec3 thrown = Aim.look(caster).scale(1.5).add(0, 0.1, 0);
                for (int i = 0; i < heights.length; i++) {
                    Entity body = lifted.get(i);
                    if (!body.isAlive() || body.level() != caster.level()) continue;
                    body.setDeltaMovement(holds ? new Vec3(0, Mth.clamp((heights[i] - body.getY()) * 0.2, -0.3, 0.5), 0) : thrown);
                    body.hurtMarked = true;
                    body.resetFallDistance();
                    if (!holds && body instanceof LivingEntity victim) crash(caster, victim);
                }
                if (!holds) burst(caster, OpeFx.TAKT_THROW, null);
                return !holds;
            });
        }

        private static List<Entity> lifted(LivingEntity caster, Room room) {
            Vec3 look = Aim.look(caster);
            return caster.level().getEntities(caster, room.box(), body -> room.contains(body) && body.isAlive() && !body.isSpectator()
                    && (body instanceof LivingEntity victim && Operated.canBe(victim) || body instanceof Projectile
                    || body instanceof FallingBlockEntity || body instanceof ItemEntity)
                    && centerOf(body).subtract(caster.getEyePosition()).normalize().dot(look) > FACING);
        }

        private static void crash(LivingEntity caster, LivingEntity victim) {
            Ongoing.start(age -> {
                if (!victim.isAlive() || age > 60) return true;
                victim.resetFallDistance();
                if (age < 2 || !victim.horizontalCollision && !victim.onGround()) return false;
                hurt(caster, victim, DAMAGE, 8);
                at(caster, OpeFx.TAKT_CRASH, victim.position(), 1);
                return true;
            });
        }
    }

    /** Il cuore, dentro il suo cubo: chi lo ha perso vive, ma chi lo tiene può stringerlo. Capitolo 662. */
    private static final class Mes extends Move.Quick {
        private static final double REACH = 3;
        private static final int KEPT = 1200;
        private static final Map<LivingEntity, LivingEntity> HEARTS = new WeakHashMap<>();

        private Mes() {
            super("mes", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity patient = HEARTS.get(caster);
            if (patient != null) {
                burst(caster, OpeFx.MES, null);
                hurt(caster, patient, INSIDE, 5);
                at(caster, OpeFx.HEART_SQUEEZE, centerOf(patient), 1);
                return;
            }
            LivingEntity victim = Aim.victim(caster, REACH);
            burst(caster, OpeFx.MES, null);
            if (victim == null || !Operated.canBe(victim) || Operated.lacks(victim, Part.HEART)) return;
            HEARTS.put(caster, victim);
            Operated.take(victim, Part.HEART, KEPT);
            at(caster, OpeFx.HEART_OUT, centerOf(victim).add(0, victim.getBbHeight() * 0.2, 0), 1);
            Ongoing.start(age -> {
                if (caster.isAlive() && !caster.isRemoved() && caster.level() == victim.level() && !victim.isRemoved()
                        && Operated.lacks(victim, Part.HEART)) return false;
                HEARTS.remove(caster, victim);
                Operated.giveBack(victim, Part.HEART);
                return true;
            });
        }
    }

    private static final class InjectionShot extends Move.Quick {
        private static final double REACH = 6;
        private static final double WIDTH = 0.6;

        private InjectionShot() {
            super("injection_shot", 100);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needsSword(caster)) return;
            Vec3 eye = caster.getEyePosition(), end = Aim.end(caster, eye, REACH);
            burst(caster, OpeFx.INJECTION_SHOT, end);
            for (LivingEntity victim : Hits.targets(caster, new AABB(eye, end).inflate(1))) {
                if (victim.getBoundingBox().inflate(WIDTH).clip(eye, end).isPresent() && hurt(caster, victim, DAMAGE, 9)) {
                    Hits.push(victim, Aim.look(caster).multiply(0.5, 0, 0.5));
                }
            }
        }
    }

    /** I due pollici contro il corpo, come un defibrillatore. Capitolo 781. */
    private static final class CounterShock extends Move.Quick {
        private CounterShock() {
            super("counter_shock", 160);
        }

        @Override
        protected void cast(LivingEntity caster) {
            LivingEntity victim = Aim.victim(caster, 3);
            burst(caster, OpeFx.COUNTER_SHOCK, null);
            if (victim == null || !hurt(caster, victim, DAMAGE, 12)) return;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, victim instanceof Player ? 20 : 40, 9, false, false));
            Hits.push(victim, Aim.look(caster).multiply(0.6, 0, 0.6).add(0, 0.25, 0));
        }
    }

    /** Il taglio che non si richiude: braccia e gambe restano staccate a lungo. Capitoli 759 e 760. */
    private static final class RadioKnife extends Move.Quick {
        private static final int TICKS = 160;

        private RadioKnife() {
            super("radio_knife", 500);
        }

        @Override
        protected void cast(LivingEntity caster) {
            if (!needsSword(caster)) return;
            Room room = needsRoom(caster);
            if (room == null) return;
            burst(caster, OpeFx.RADIO_KNIFE, null);
            LivingEntity victim = Aim.victim(caster, 5);
            if (victim == null || !room.contains(victim)) return;
            hurt(caster, victim, DAMAGE, 6);
            if (!Operated.canBe(victim) || !victim.isAlive()) return;
            Operated.take(victim, Part.ARMS, partTicks(victim, TICKS));
            Operated.take(victim, Part.LEGS, partTicks(victim, TICKS));
            Ongoing.start(age -> {
                if (!victim.isAlive() || !Operated.lacks(victim, Part.LEGS)) return true;
                if (age % 20 == 0) at(caster, OpeFx.RADIO_SPARK, centerOf(victim), 1);
                return false;
            });
        }
    }

    /** Raggi gamma dentro il corpo. Fuori non resta niente, dentro è distrutto. Capitolo 781. */
    private static final class GammaKnife extends Move.Charged {
        private GammaKnife() {
            super("gamma_knife", 600, OpeFx.GAMMA_KNIFE_CHARGE, 20);
        }

        @Override
        protected void cast(LivingEntity caster, float charge) {
            Room room = needsRoom(caster);
            if (room == null) return;
            LivingEntity victim = Aim.victim(caster, 3);
            burst(caster, OpeFx.GAMMA_KNIFE, null);
            if (victim == null || !room.contains(victim) || !hurt(caster, victim, INSIDE, Mth.lerp(charge, 6, 22))) return;
            for (LivingEntity one : List.of(caster, victim)) {
                if (one instanceof ServerPlayer viewer) {
                    Fx.show(viewer, OpeFx.GAMMA_SHIVER, new FxAnchor.Point(centerOf(victim), 0, 0), null, 1);
                }
            }
        }
    }
}
