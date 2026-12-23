package crazypiece.fruit.yuki;

import net.minecraft.world.entity.decoration.ArmorStand;
import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import crazypiece.combat.Haze;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** La tormenta: chi c'è dentro vede poco e la perde di vista, lei no. */
final class Blizzard extends Zone {
    Blizzard(LivingEntity owner, Vec3 center) {
        super(owner, center, 8, 200, YukiFx.BLIZZARD);
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner) {
            if (age % 5 == 0) body.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 12, 0, false, false));
        } else if (DevilFruit.of(body) != DevilFruit.YUKI && !(body instanceof ArmorStand) && age % 5 == 0) {
            Haze.over(body, Haze.SNOW);
            Blows.slow(body, 15, 0);
            if (body instanceof Mob mob && mob.getTarget() == owner) mob.setTarget(null);
        }
    }
}
