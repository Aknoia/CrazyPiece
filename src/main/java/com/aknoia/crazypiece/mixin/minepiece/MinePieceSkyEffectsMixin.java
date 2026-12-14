package com.aknoia.crazypiece.mixin.minepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.mcreator.minepiece.procedures.SetupDimensionsProcedure;

/**
 * MinePiece replaces the Overworld's sky effects. When it has nothing of its own to draw, its clouds,
 * rain and snow methods still return true ("already drawn"), so Minecraft drew no clouds and no
 * weather in the Overworld. Here they return false in that case, and Minecraft draws its own.
 */
@Mixin(value = SetupDimensionsProcedure.MinepieceModDimensionSpecialEffects.class, remap = false)
public abstract class MinePieceSkyEffectsMixin {
    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$vanillaClouds(CallbackInfoReturnable<Boolean> cir) {
        if (SetupDimensionsProcedure.MinepieceModDimensionSpecialEffects.CUSTOM_CLOUDS.isEmpty()) cir.setReturnValue(false);
    }

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$vanillaWeather(CallbackInfoReturnable<Boolean> cir) {
        if (SetupDimensionsProcedure.MinepieceModDimensionSpecialEffects.CUSTOM_WEATHER.isEmpty()) cir.setReturnValue(false);
    }

    @Inject(method = "tickRain", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$vanillaRainTick(CallbackInfoReturnable<Boolean> cir) {
        if (SetupDimensionsProcedure.MinepieceModDimensionSpecialEffects.CUSTOM_EFFECTS.isEmpty()) cir.setReturnValue(false);
    }

    @Inject(method = "renderSky", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$vanillaSky(CallbackInfoReturnable<Boolean> cir) {
        if (SetupDimensionsProcedure.MinepieceModDimensionSpecialEffects.CUSTOM_SKY.isEmpty()) cir.setReturnValue(false);
    }
}