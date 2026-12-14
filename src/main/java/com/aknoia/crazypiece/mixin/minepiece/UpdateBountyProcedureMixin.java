package com.aknoia.crazypiece.mixin.minepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.aknoia.crazypiece.stats.PlayerStatsProvider;

import net.mcreator.minepiece.network.MinepieceModVariables;
import net.mcreator.minepiece.procedures.UpdateBountyProcedure;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

/**
 * MinePiece announces in chat every change of {@code PlayerBounty}. Void Century and MinePiece itself
 * also change it, and our sync puts the CrazyPiece bounty back within a second, so the chat showed a
 * wrong gain followed by a loss. MinePiece now looks at the bounty only while it equals the CrazyPiece
 * one: it announces the real changes once, and the ones we undo never.
 */
@Mixin(value = UpdateBountyProcedure.class, remap = false)
public class UpdateBountyProcedureMixin {
    /** MinePiece stores the bounty in thousands. */
    @Unique
    private static final double BOUNTY_UNIT = 1000.0d;
    @Unique
    private static final double BOUNTY_EPSILON = 1.0e-6d;

    @Inject(method = "execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$onlyOurBounty(LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof ServerPlayer player)) return;
        MinepieceModVariables.PlayerVariables vars = player
                .getCapability(MinepieceModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
        if (vars == null) return;
        double ours = PlayerStatsProvider.get(player).map(stats -> stats.getBounty() / BOUNTY_UNIT).orElse(vars.PlayerBounty);
        if (Math.abs(vars.PlayerBounty - ours) > BOUNTY_EPSILON) ci.cancel();
    }
}