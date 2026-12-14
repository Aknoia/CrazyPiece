package com.aknoia.crazypiece.mixin.minepiece;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.minepiece.procedures.GainHakiEXPProcedure;
import net.mcreator.minepiece.procedures.WhenEntityTakesDamageProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/**
 * MinePiece gives Observation Haki exp (twice the Haki multiplier) to the attacker of every ranged
 * hit, and the event it listens to fires for each hit of a multi-hit technique, even on a target
 * that cannot be hurt yet. The gain is now counted once per attacker every
 * {@link #WINDOW_TICKS}: the two gains of the first hit are kept, the later hits give nothing.
 */
@Mixin(value = WhenEntityTakesDamageProcedure.class, remap = false)
public class ObservationExpLimitMixin {
    @Unique
    private static final int WINDOW_TICKS = 20;
    /** Gains MinePiece gives for one ranged hit. */
    @Unique
    private static final int GAINS_PER_HIT = 2;
    /** Above this many attackers the closed windows are removed. */
    @Unique
    private static final int CLEANUP_SIZE = 256;
    /** Attacker -> {tick the window started, gains given in it}. */
    @Unique
    private static final Map<UUID, long[]> crazypiece$windows = new ConcurrentHashMap<>();

    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;D)V",
            remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mcreator/minepiece/procedures/GainHakiEXPProcedure;execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;D)V"))
    private static void crazypiece$limitObservationExp(LevelAccessor world, Entity attacker, double hakiType) {
        if (attacker == null) return;
        long now = attacker.level().getGameTime();
        // Mobs attack too: once in a while the closed windows are dropped, so the map does not grow forever
        if (crazypiece$windows.size() > CLEANUP_SIZE) {
            crazypiece$windows.values().removeIf(w -> now - w[0] >= WINDOW_TICKS || w[0] > now);
        }
        long[] window = crazypiece$windows.compute(attacker.getUUID(), (id, old) ->
                old == null || now - old[0] >= WINDOW_TICKS ? new long[] {now, 0} : old);
        if (window[1] >= GAINS_PER_HIT) return;
        window[1]++;
        GainHakiEXPProcedure.execute(world, attacker, hakiType);
    }
}