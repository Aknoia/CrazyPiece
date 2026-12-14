package com.aknoia.crazypiece.mixin.tpp;

import java.util.ArrayList;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.trueprimepiecetwo.procedures.GumPistolOnEntityTickUpdateProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.LivingEntity;

/**
 * True Prime Piece clears every effect of its Gum Pistol entities each tick with
 * {@code removeAllEffects}. That method removes while iterating the effect map, so when removing
 * one effect adds or removes another (another mod's effect or event listener) the server crashed
 * with a ConcurrentModificationException. The effects are removed one by one from a copy instead.
 */
@Mixin(value = GumPistolOnEntityTickUpdateProcedure.class, remap = false)
public class TPPGumPistolEffectsMixin {
    @Redirect(
            method = "execute",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;removeAllEffects()Z", remap = true),
            remap = false
    )
    private static boolean crazypiece$removeEffectsSafely(LivingEntity entity) {
        return crazypiece$removeAll(entity);
    }

    @Unique
    private static boolean crazypiece$removeAll(LivingEntity entity) {
        if (entity.level().isClientSide || entity.getActiveEffectsMap().isEmpty()) return false;
        boolean removed = false;
        for (MobEffect effect : new ArrayList<>(entity.getActiveEffectsMap().keySet())) {
            removed |= entity.removeEffect(effect);
        }
        return removed;
    }
}