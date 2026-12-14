package com.aknoia.crazypiece.mixin.minepiece;

import net.mcreator.minepiece.procedures.PlayAnimationEntity2Procedure;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses MinePiece's "death" entity animation.
 */
@Mixin(value = PlayAnimationEntity2Procedure.class, remap = false)
public class PlayAnimationEntityProcedureMixin {
    @Inject(method = "execute", at = @At("HEAD"), cancellable = true)
    private static void crazypiece$skipDeathAnimation(Entity entity, String animeName, CallbackInfo ci) {
        if ("death".equals(animeName)) {
            ci.cancel();
        }
    }
}
