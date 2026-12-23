package crazypiece.mixin;

import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import crazypiece.combat.Helpless;
import org.spongepowered.asm.mixin.injection.Inject;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import crazypiece.move.Motion;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Chi è svenuto o congelato è immobile come un morto: niente passi, niente salti, niente intelligenza artificiale. */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {
    @Inject(method = "isImmobile", at = @At("HEAD"), cancellable = true)
    private void crazypiece$stayDown(CallbackInfoReturnable<Boolean> result) {
        if (Helpless.is((LivingEntity) (Object) this)) result.setReturnValue(true);
    }

    /** Chi scivola, plana o rotola si muove a modo suo. */
    @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
    private void crazypiece$moveOwnWay(Vec3 input, CallbackInfo info) {
        if (!((Object) this instanceof Player player) || !Motion.travel(player, input)) return;
        player.calculateEntityAnimation(false);
        info.cancel();
    }
}
