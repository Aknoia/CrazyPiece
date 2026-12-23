package crazypiece.fruit.numa;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import net.minecraft.tags.DamageTypeTags;
import crazypiece.fruit.DevilFruit;
import net.neoforged.bus.api.EventPriority;
import net.minecraft.tags.FluidTags;
import crazypiece.combat.Grip;
import crazypiece.combat.Haze;
import crazypiece.combat.Hits;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.combat.Ongoing;
import crazypiece.combat.PerBody;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.minecraft.world.entity.Pose;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Map;

/**
 * Chi è dentro il corpo di Caribou, capitolo 612. Il suo corpo vero resta nel mondo, invisibile e addosso a lui: così non si può perdere. Esce
 * dopo pochi secondi, se colpisce abbastanza da dentro, o appena Caribou muore, esce o cambia mondo. Torna sempre in un posto libero.
 */
public final class Belly {
    /** Un giocatore resta dentro la metà. */
    private static final int LASTS = 120;
    private static final int BLOWS_TO_GET_OUT = 6;
    private static final double WIDEST = 1.6;
    private static final Map<LivingEntity, Belly> INSIDE = PerBody.map();

    private final LivingEntity owner;
    private final LivingEntity victim;
    /** Dov'era prima: se intorno a Caribou non c'è posto, torna lì. */
    private final Vec3 before;
    private int blows;
    private boolean out;

    private Belly(LivingEntity owner, LivingEntity victim) {
        this.owner = owner;
        this.victim = victim;
        this.before = victim.position();
    }

    static void register(IEventBus gameBus) {
        // Da dentro non lo raggiunge nessuno, nemmeno il muro in cui Caribou si infila.
        gameBus.addListener(EventPriority.HIGH, (LivingIncomingDamageEvent event) -> {
            if (isInside(event.getEntity()) && !event.getSource().is(NumaMoves.DAMAGE) && !event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
                event.setCanceled(true);
            }
        });
        gameBus.addListener((PlayerEvent.PlayerLoggedOutEvent event) -> letOut(event.getEntity()));
        gameBus.addListener((PlayerEvent.PlayerChangedDimensionEvent event) -> letOut(event.getEntity()));
        gameBus.addListener((LivingDeathEvent event) -> letOut(event.getEntity()));
        gameBus.addListener((ServerStoppingEvent event) -> List.copyOf(INSIDE.values()).forEach(Belly::spit));
    }

    /** Chi esce di scena libera chi ha dentro, e se è dentro esce lui. */
    private static void letOut(LivingEntity who) {
        for (Belly belly : List.copyOf(INSIDE.values())) if (belly.owner == who || belly.victim == who) belly.spit();
    }

    public static boolean isInside(LivingEntity body) {
        return INSIDE.containsKey(body);
    }

    static boolean isFull(LivingEntity owner) {
        return INSIDE.values().stream().anyMatch(belly -> belly.owner == owner);
    }

    /** @return falso se non ci sta, è un boss, scivola via o c'è già qualcuno dentro */
    static boolean swallow(LivingEntity owner, LivingEntity victim) {
        if (isFull(owner) || isInside(victim) || isInside(owner) || isFull(victim) || victim.getBbWidth() > WIDEST) return false;
        var belly = new Belly(owner, victim);
        if (!Grip.take(owner, victim, LASTS, (held, age) -> !belly.out)) return false;
        INSIDE.put(victim, belly);
        victim.stopRiding();
        victim.ejectPassengers();
        Blows.burst(owner, NumaFx.SWALLOW, null, 1);
        Ongoing.start(belly::tick);
        return true;
    }

    private boolean tick(int age) {
        if (out) return true;
        if (!Grip.isHeld(victim) || !owner.isAlive() || owner.isRemoved() || !victim.isAlive() || owner.level() != victim.level()
                || !DevilFruit.isActive(owner) || age >= LASTS) {
            spit();
            return true;
        }
        victim.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 5, 0, false, false));
        Haze.over(victim, Haze.MUD);
        if (victim.distanceToSqr(owner) > 0.25) put(owner.position());
        victim.resetFallDistance();
        if (victim.swinging && victim.swingTime == 1 && ++blows >= BLOWS_TO_GET_OUT) {
            spit();
            return true;
        }
        if (age % 10 == 9) Blows.hurt(owner, victim, NumaMoves.DAMAGE, 1.5f);
        return false;
    }

    private void put(Vec3 feet) {
        victim.teleportTo(feet.x, feet.y, feet.z);
        victim.setDeltaMovement(Vec3.ZERO);
    }

    static void spitFrom(LivingEntity owner) {
        for (Belly belly : List.copyOf(INSIDE.values())) if (belly.owner == owner) belly.spit();
    }

    private void spit() {
        if (out) return;
        out = true;
        INSIDE.remove(victim, this);
        Grip.free(victim);
        victim.removeEffect(MobEffects.INVISIBILITY);
        victim.removeEffect(Haze.MUD);
        Vec3 ahead = Blows.ahead(owner);
        Vec3 spot = safeSpot(ahead);
        put(spot);
        if (owner.level() == victim.level() && owner.isAlive() && spot != before) {
            Blows.burst(owner, NumaFx.SPIT, null, 1);
            // La spinta non deve portarlo dove il posto scelto lo aveva appena salvato.
            if (isSafe(spot.add(ahead)) && isSafe(spot.add(ahead.scale(2))) && isSafe(spot.add(ahead.scale(3)))) Hits.push(victim, ahead.scale(0.5).add(0, 0.2, 0));
        }
    }

    /** Davanti, di lato, dietro, addosso a Caribou e, se niente va bene, dov'era stato preso. */
    private Vec3 safeSpot(Vec3 ahead) {
        if (owner.level() != victim.level()) return before;
        Vec3 side = new Vec3(-ahead.z, 0, ahead.x), at = owner.position();
        for (Vec3 way : List.of(ahead.scale(2), ahead.add(side).scale(1.5), ahead.subtract(side).scale(1.5), side.scale(2), side.scale(-2),
                ahead.scale(-2), Vec3.ZERO)) {
            for (int rise = 1; rise >= -3; rise--) {
                Vec3 spot = at.add(way).add(0, rise, 0);
                if (isSafe(spot)) return spot;
            }
        }
        return before;
    }

    /** Ci sta, ha qualcosa sotto i piedi e niente che bruci. */
    private boolean isSafe(Vec3 feet) {
        var level = victim.level();
        AABB body = victim.getDimensions(Pose.STANDING).makeBoundingBox(feet);
        BlockPos below = BlockPos.containing(feet.x, feet.y - 0.2, feet.z);
        return level.isLoaded(below) && level.getWorldBorder().isWithinBounds(body) && level.noBlockCollision(victim, body)
                && !level.getBlockState(below).getCollisionShape(level, below).isEmpty() && !level.getBlockState(below).is(Blocks.MAGMA_BLOCK)
                && level.getBlockStates(body.inflate(0.3, 0, 0.3)).noneMatch(state -> state.getFluidState().is(FluidTags.LAVA) || state.getBlock() instanceof BaseFireBlock);
    }
}
