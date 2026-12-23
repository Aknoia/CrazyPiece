package crazypiece.fruit.gasu;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Blows;
import crazypiece.combat.Breath;
import crazypiece.fruit.DevilFruit;
import crazypiece.fx.FxCue;
import crazypiece.combat.Heat;
import crazypiece.combat.Hits;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Gas sospeso nell'aria. Il fuoco di chiunque lo accende, e allora scoppia tutto insieme. */
final class GasCloud extends Zone {
    private static final int TICKS_BETWEEN_HARM = 20;
    private static final int LOOKS_FOR_FIRE = 5;
    private static final double DRIFT = 0.12;

    private final float poison;
    private final float blast;
    private final int fuse;
    private final @Nullable Vec3 drift;

    /**
     * @param poison danno a ogni secondo passato dentro, 0 se si respira
     * @param blast  danno se si accende
     * @param fuse   dopo quanti tick si accende da sé, 0 se non lo fa
     * @param drift  verso dove si sposta, se si sposta
     */
    GasCloud(LivingEntity owner, Vec3 center, double radius, int ticks, FxCue puff, float poison, float blast, int fuse, @Nullable Vec3 drift) {
        super(owner, center, radius, ticks, puff);
        this.poison = poison;
        this.blast = blast;
        this.fuse = fuse;
        this.drift = drift;
    }

    /** Lui sa che cosa sta per succedere: il proprio scoppio non lo tocca. */
    static void lightOwn(LivingEntity caster, AABB flame) {
        for (GasCloud cloud : touching(GasCloud.class, Hits.level(caster), flame)) {
            if (cloud.owner == caster) cloud.explode(false);
        }
    }

    @Override
    protected void pass(int age) {
        if (drift != null) {
            Vec3 next = center.add(drift.scale(DRIFT));
            if (level.getBlockState(BlockPos.containing(next)).getCollisionShape(level, BlockPos.containing(next)).isEmpty()) center = next;
        }
        if (fuse > 0 && age >= fuse) explode(false);
        else if (age > 2 && (Heat.isHot(level, area()) || age % LOOKS_FOR_FIRE == 0 && hasFlames())) explode(true);
    }

    private boolean hasFlames() {
        return level.getBlockStatesIfLoaded(area().deflate(radius * 0.2)).anyMatch(state -> state.getBlock() instanceof BaseFireBlock || state.is(Blocks.LAVA));
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body.isOnFire()) {
            explode(true);
            return;
        }
        if (poison == 0 || body == owner || DevilFruit.of(body) == DevilFruit.GASU || !Breath.needsAir(body)) return;
        if (age % TICKS_BETWEEN_HARM == TICKS_BETWEEN_HARM - 1) Blows.hurt(owner, body, GasuMoves.GAS, poison);
        body.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 80, 0, false, false));
    }

    /** @param byOthers il fuoco degli altri scoppia in faccia anche a lui */
    private void explode(boolean byOthers) {
        close();
        GasuMoves.explode(owner, center, radius * 1.25, blast, 0.9);
        if (byOthers && owner.isAlive() && owner.level() == level && contains(owner)) {
            owner.invulnerableTime = 0;
            owner.hurt(level.damageSources().inFire(), blast / 3);
        }
    }
}
