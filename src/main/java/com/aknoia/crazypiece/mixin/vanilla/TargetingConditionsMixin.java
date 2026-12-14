package com.aknoia.crazypiece.mixin.vanilla;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.aknoia.crazypiece.faction.NpcFactionTruce;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.entity.player.Player;

/**
 * Hides cross-mod allies ({@link NpcFactionTruce#isCrossModAlly}) from the target search of every
 * mob goal that uses {@link TargetingConditions} (nearest attackable target, hurt-by target,
 * MinePiece's and Mine Mine no Mi's NPC goals). Without this, cancelling {@code setTarget} alone
 * keeps a goal stuck on the nearest ally and the real enemy behind it is never picked.
 */
@Mixin(TargetingConditions.class)
public abstract class TargetingConditionsMixin {
    @Inject(method = "test", at = @At("HEAD"), cancellable = true)
    private void crazypiece$skipCrossModAllies(LivingEntity attacker, LivingEntity target,
            CallbackInfoReturnable<Boolean> cir) {
        // Cheap exits first: this runs for every candidate of every target search
        if (!(attacker instanceof Mob) || target instanceof Player || target == null) return;
        if (NpcFactionTruce.isCrossModAlly(attacker, target)) cir.setReturnValue(false);
    }
}
