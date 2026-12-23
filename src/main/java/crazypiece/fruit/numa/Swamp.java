package crazypiece.fruit.numa;

import net.minecraft.world.entity.decoration.ArmorStand;
import crazypiece.combat.Blows;
import crazypiece.combat.Clinging;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

import java.util.Map;

/** La palude senza fondo, capitoli 608 e 612. Chi si agita affonda in fretta, chi sta fermo quasi no. Sul fondo c'è Caribou. */
final class Swamp extends Zone {
    static final int BOTTOM = 100;
    private static final double STILL = 0.35, STRUGGLING = 3;
    private final Map<LivingEntity, Vec3> last = PerBody.map();

    Swamp(LivingEntity owner, Vec3 ground, double radius) {
        super(owner, ground.add(0, 0.05, 0), radius, 200, NumaFx.SWAMP);
    }

    @Override
    protected boolean contains(LivingEntity body) {
        double x = body.getX() - center.x, z = body.getZ() - center.z;
        return x * x + z * z <= radius * radius && Math.abs(body.getY() - center.y) < 1.4;
    }

    @Override
    protected void pass(int age) {
        if (isFrozenOver()) close();
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner || DevilFruit.of(body) == DevilFruit.NUMA || Belly.isInside(body) || body instanceof ArmorStand
                || body instanceof Player player && player.getAbilities().flying) return;
        Vec3 before = last.put(body, body.position());
        boolean struggles = before != null && before.distanceToSqr(body.position()) > 0.0009 || body.swinging;
        // Il conto scende da solo di un quarto a ogni tick: si aggiunge, perché dentro non deve scendere.
        double sunk = Clinging.SUNK.add(body, (struggles ? STRUGGLING : STILL) + 0.25, BOTTOM);
        Blows.slow(body, 5, 2 + (int) (sunk / 30));
        if (body.getDeltaMovement().y > 0) body.setDeltaMovement(body.getDeltaMovement().multiply(1, 0.3, 1));
        if (age % 12 == 0) Blows.burst(body, NumaFx.SINKING, null, (float) (0.4 + sunk / BOTTOM));
        if (age % 20 == 19) Blows.hurt(owner, body, NumaMoves.DAMAGE, 1);
        if (sunk < BOTTOM || body.distanceTo(owner) > 32) return;
        if (Belly.swallow(owner, body)) Clinging.SUNK.clear(body);
    }
}
