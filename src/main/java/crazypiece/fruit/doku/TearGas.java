package crazypiece.fruit.doku;

import crazypiece.combat.Blows;
import crazypiece.combat.Breath;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import crazypiece.move.MoveUse;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Il gas lacrimogeno della Chloro Ball, capitolo 534: gli occhi bruciano e chi sta caricando perde il filo. */
final class TearGas extends Zone {
    TearGas(LivingEntity owner, Vec3 center) {
        super(owner, center, 3.5, 90, DokuFx.TEAR_GAS);
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (Venom.isImmune(body) || !Breath.needsAir(body)) return;
        body.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
        if (body instanceof Mob mob) mob.setTarget(null);
        if (age % 15 == 0) MoveUse.interrupt(body);
        if (age % 30 == 0) Blows.burst(body, DokuFx.SNEEZE, null, 1);
    }
}
