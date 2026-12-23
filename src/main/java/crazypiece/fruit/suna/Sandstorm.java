package crazypiece.fruit.suna;

import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.combat.Borrowed;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Haze;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Sables, capitoli 155 e 200. Una volta partita non la guida più nessuno, nemmeno lui. */
final class Sandstorm extends Zone {
    private static final double SPEED = 0.32;
    private final Vec3 way;

    Sandstorm(LivingEntity owner, Vec3 ground, double radius, int ticks, Vec3 way) {
        super(owner, ground, radius, ticks, SunaFx.STORM);
        this.way = way;
    }

    @Override
    protected boolean contains(LivingEntity body) {
        double x = body.getX() - center.x, z = body.getZ() - center.z;
        return x * x + z * z <= radius * radius && body.getY() > center.y - 2 && body.getY() < center.y + 8;
    }

    @Override
    protected void pass(int age) {
        Vec3 next = center.add(way.scale(SPEED));
        BlockPos at = BlockPos.containing(next.add(0, 1.2, 0));
        if (!level.getBlockState(at).getCollisionShape(level, at).isEmpty()) {
            close();
            return;
        }
        BlockPos ground = Borrowed.ground(owner, at);
        center = new Vec3(next.x, ground.getY(), next.z);
        // Il disegno di ogni soffio resta dov'è nato: uno ogni quattro tick segue la tempesta senza scatti.
        if (age % 4 == 2) Blows.burstAt(owner, SunaFx.STORM_TRAIL, center, (float) (radius / DRAWN_RADIUS));
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner || body instanceof Player player && player.getAbilities().flying) return;
        Vec3 out = body.position().subtract(center).multiply(1, 0, 1);
        double far = Math.max(out.length(), 0.3);
        Vec3 spin = new Vec3(-out.z / far, 0, out.x / far).scale(0.4).subtract(out.scale(0.12 / far)).add(way.scale(SPEED));
        // Più su uscirebbe dall'area e la tempesta lo perderebbe.
        double rise = body.getY() < center.y + radius - 0.9 ? 0.28 : 0;
        body.setDeltaMovement(spin.x, rise, spin.z);
        body.hurtMarked = true;
        body.resetFallDistance();
        if (DevilFruit.of(body) != DevilFruit.SUNA) Haze.over(body, Haze.SAND);
        if (age % 10 == 0) {
            Blows.hurt(owner, body, SunaMoves.DAMAGE, Thirst.worse(body, 2));
            Thirst.dry(owner, body, 6);
        }
    }
}
