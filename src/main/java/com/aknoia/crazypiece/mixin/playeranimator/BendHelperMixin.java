package com.aknoia.crazypiece.mixin.playeranimator;

import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import dev.kosmx.playerAnim.impl.animation.BendHelper;

/**
 * Prevents PlayerAnimator from enabling bendylib's "bend" mutator.
 * No cube becomes a BendableCuboid, so rendering stays vanilla.
 * PlayerAnimator's {@code bend(part, null)} branch (which disables the mutator) is unchanged.
 */
@Mixin(value = BendHelper.class, remap = false)
public abstract class BendHelperMixin {
    @Inject(method = "bend(Lnet/minecraft/client/model/geom/ModelPart;FF)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$skipBend(ModelPart modelPart, float a, float b, CallbackInfo ci) {
        ci.cancel();
    }
}
