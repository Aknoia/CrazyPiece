package crazypiece.fruit.suna;

import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Desert Girasole, capitolo 178: un imbuto che gira piano e tira tutto al centro. Il ghiaccio lo ferma. */
final class Quicksand extends Zone {
    Quicksand(LivingEntity owner, Vec3 ground) {
        super(owner, ground.add(0, 0.05, 0), 5.5, 140, SunaFx.QUICKSAND);
    }

    @Override
    protected boolean contains(LivingEntity body) {
        double x = body.getX() - center.x, z = body.getZ() - center.z;
        return x * x + z * z <= radius * radius && Math.abs(body.getY() - center.y) < 0.8;
    }

    @Override
    protected void pass(int age) {
        if (isFrozenOver()) close();
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner || DevilFruit.of(body) == DevilFruit.SUNA || body instanceof Player player && player.getAbilities().flying) return;
        Vec3 way = center.subtract(body.position()).multiply(1, 0, 1);
        double far = way.length();
        Blows.slow(body, 4, 5);
        if (far > 0.6) {
            // Chi cammina verso il bordo rallenta, ma con uno scatto si salva.
            body.setDeltaMovement(body.getDeltaMovement().multiply(0.6, 1, 0.6).add(way.scale(0.09 / far)).add(-way.z / far * 0.05, 0, way.x / far * 0.05));
            body.hurtMarked = true;
        } else {
            Blows.pin(body, 4);
        }
        if (age % 20 == 10) {
            Blows.hurt(owner, body, SunaMoves.DAMAGE, Thirst.worse(body, 2));
            Thirst.dry(owner, body, 8);
        }
    }
}
