package crazypiece.fruit.bane;

import net.minecraft.core.Direction;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import crazypiece.combat.PerBody;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.Map;

/**
 * Un volo in linea retta da una superficie alla prossima. Il server decide la direzione, le collisioni di Minecraft fermano il
 * corpo: non finisce mai dentro un muro.
 */
final class BaneFlight {
    private static final Map<LivingEntity, BaneFlight> NOW = PerBody.map();
    private static final double TOUCH = 0.4;
    private static final double STEP = 0.2;

    private final LivingEntity who;
    private Vec3 way;
    private double speed;
    private double left;
    private Vec3 last;
    private boolean down;

    private BaneFlight(LivingEntity who, Vec3 way, double speed, double range) {
        this.who = who;
        this.way = way.normalize();
        this.speed = speed;
        this.left = range;
        this.last = who.position();
    }

    static BaneFlight start(LivingEntity who, Vec3 way, double speed, double range) {
        var flight = new BaneFlight(who, way, speed, range);
        NOW.put(who, flight);
        return flight;
    }

    /** @return vero se era in volo: allora cade */
    static boolean knockDown(LivingEntity who) {
        BaneFlight flight = NOW.get(who);
        if (flight == null || flight.down) return false;
        flight.down = true;
        return true;
    }

    /** La superficie che le molle possono spingere, come direzione che se ne allontana. Senza, non si parte. */
    static @Nullable Vec3 surface(LivingEntity who) {
        Vec3 found = null;
        for (Direction side : Direction.values()) {
            Vec3 away = Vec3.atLowerCornerOf(side.getNormal());
            if (who.level().noCollision(who, who.getBoundingBox().move(away.scale(-TOUCH)))) continue;
            // Contano di più quella da cui si allontana guardando, e poi il terreno.
            if (found == null || away.dot(who.getLookAngle()) > found.dot(who.getLookAngle()) + 0.1) found = away;
        }
        return found;
    }

    enum Step { FLYING, TOUCHED, OVER }

    /** Un tick di volo. */
    Step step() {
        // Conta la strada fatta davvero: il corpo di un giocatore lo muove il suo gioco, che può restare indietro.
        left -= Math.max(who.position().distanceTo(last), 0.1);
        last = who.position();
        if (down || left <= 0 || !who.isAlive()) return Step.OVER;
        double free = 0, wanted = Math.min(speed, left);
        while (free < wanted && who.level().noCollision(who, who.getBoundingBox().move(way.scale(free + STEP)))) free += STEP;
        free = Math.min(free, wanted);
        who.setDeltaMovement(way.scale(free));
        who.hurtMarked = true;
        who.resetFallDistance();
        return free < wanted - STEP ? Step.TOUCHED : Step.FLYING;
    }

    /** Da qui riparte: verso dove guarda se se ne allontana, altrimenti rimbalza come una palla. */
    void bounce(double faster, double range) {
        Vec3 look = who.getLookAngle(), next = way;
        for (Direction.Axis axis : Direction.Axis.values()) {
            double part = way.get(axis);
            if (Math.abs(part) < 0.05) continue;
            Vec3 along = Vec3.ZERO.with(axis, Math.signum(part));
            if (who.level().noCollision(who, who.getBoundingBox().move(along.scale(TOUCH)))) continue;
            next = look.dot(along) < -0.2 ? look : next.with(axis, -next.get(axis));
        }
        way = next.normalize();
        speed = faster;
        left = range;
    }

    /** Chi si trova sulla strada in questo tick. */
    @Nullable LivingEntity met() {
        return Hits.targets(who, who.getBoundingBox().inflate(0.5).expandTowards(way.scale(speed))).stream()
                .min(Comparator.comparingDouble(victim -> victim.distanceToSqr(who))).orElse(null);
    }

    Vec3 way() {
        return way;
    }

    boolean isDown() {
        return down;
    }

    void end() {
        NOW.remove(who, this);
        who.setDeltaMovement(down ? new Vec3(0, -0.6, 0) : way.scale(0.15));
        who.hurtMarked = true;
    }
}
