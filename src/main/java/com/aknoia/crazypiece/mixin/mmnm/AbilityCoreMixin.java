package com.aknoia.crazypiece.mixin.mmnm;

import com.aknoia.crazypiece.integration.mmnm.MmnmHakiLink;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;

/**
 * The Haki abilities unlock from the MinePiece Haki. MMNM's unlock event is not enough: its addons
 * ask the ability directly (Blitz does it for the techniques that need Haki).
 */
@Mixin(value = AbilityCore.class, remap = false)
public class AbilityCoreMixin {

    @Inject(method = "canUnlock", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$unlockFromMinePieceHaki(LivingEntity entity, CallbackInfoReturnable<Boolean> cir) {
        if (!MmnmHakiLink.isEnabled()) return;
        Boolean unlocked = MmnmHakiLink.canUnlock(entity, (AbilityCore<?>) (Object) this);
        if (unlocked != null) cir.setReturnValue(unlocked);
    }
}
