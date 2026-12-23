package crazypiece.mixin;

import crazypiece.client.haki.Presences;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chi usa la Percezione vede il contorno delle presenze anche dietro i muri. */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {
    @Inject(method = "shouldEntityAppearGlowing", at = @At("HEAD"), cancellable = true)
    private void crazypiece$sense(Entity entity, CallbackInfoReturnable<Boolean> result) {
        if (Presences.isSensed(entity)) result.setReturnValue(true);
    }
}
