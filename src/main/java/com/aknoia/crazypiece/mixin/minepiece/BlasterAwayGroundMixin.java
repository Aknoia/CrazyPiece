package com.aknoia.crazypiece.mixin.minepiece;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.mcreator.minepiece.procedures.BlasterAwayProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;

/**
 * MinePiece's "blasted away" effect makes a harmless explosion (particles and sound) where a very fast
 * entity hits a block. Mobs walking against some blocks of other mods (True Prime Piece's bar stool
 * and sofa, whose collision is a full block around a small model) get a velocity spike while still on
 * the ground and set it off every tick. An entity really sent flying is in the air or was just hit,
 * so the effect is skipped for one standing on the ground that was not hurt.
 */
@Mixin(value = BlasterAwayProcedure.class, remap = false)
public class BlasterAwayGroundMixin {
    @Inject(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void crazypiece$skipWalkingMobs(@Nullable Event event, LevelAccessor world, Entity entity, CallbackInfo ci) {
        if (entity instanceof LivingEntity living && living.onGround() && living.hurtTime == 0) ci.cancel();
    }
}