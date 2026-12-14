package com.aknoia.crazypiece.mixin.client;

import com.aknoia.crazypiece.client.camera.ThirdPersonTargeting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * Attack handling for the third-person lock-on ({@link ThirdPersonTargeting}).
 * <p>
 * While a target is locked, left clicks hit the locked target instead of whatever the
 * crosshair ray hits, and holding left click does not start mining blocks.
 */
@Mixin(Minecraft.class)
public class MinecraftAttackMixin {
    @Shadow
    @Nullable
    public LocalPlayer player;

    @Shadow
    @Nullable
    public MultiPlayerGameMode gameMode;

    @Shadow
    @Nullable
    public HitResult hitResult;

    @Unique
    @Nullable
    private HitResult crazypiece$savedHitResult = null;

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void crazypiece$redirectAttackToLockedTarget(CallbackInfoReturnable<Boolean> cir) {
        this.crazypiece$savedHitResult = null;
        Minecraft mc = (Minecraft) (Object) this;

        if (this.player == null || this.gameMode == null || mc.options.getCameraType().isFirstPerson()) {
            return;
        }

        LivingEntity target = ThirdPersonTargeting.getCurrentTarget();
        if (target != null && target.isAlive() && ThirdPersonTargeting.isInRange(this.player, target)) {
            // Save the original hit result (e.g. the block behind/in front) and replace it with the target
            this.crazypiece$savedHitResult = this.hitResult;
            this.hitResult = new EntityHitResult(target, target.getBoundingBox().getCenter());
        }
    }

    @Inject(method = "startAttack", at = @At("RETURN"))
    private void crazypiece$restoreHitResult(CallbackInfoReturnable<Boolean> cir) {
        if (this.crazypiece$savedHitResult != null) {
            this.hitResult = this.crazypiece$savedHitResult;
            this.crazypiece$savedHitResult = null;
        }
    }

    /**
     * Prevents starting to mine a block while holding left click with an enemy locked
     * in third person.
     */
    @Inject(method = "continueAttack", at = @At("HEAD"), cancellable = true)
    private void crazypiece$preventMiningWhileLocked(boolean leftClick, CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        if (leftClick && this.player != null && !mc.options.getCameraType().isFirstPerson()
                && ThirdPersonTargeting.hasTargetInFront()) {
            ci.cancel();
        }
    }
}
