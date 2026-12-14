package com.aknoia.crazypiece.mixin.tpp;

import javax.annotation.Nullable;

import com.aknoia.crazypiece.integration.tpp.PatchedPlayerTickLogic;

import net.mcreator.trueprimepiecetwo.procedures.PlayerTickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Replaces True Prime Piece's player tick procedure with {@link PatchedPlayerTickLogic}.
 */
@Mixin(value = PlayerTickProcedure.class, remap = false)
public class PlayerTickProcedureMixin {
    @Inject(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false
    )
    private static void crazypiece$patchedExecute(
            @Nullable Event event,
            LevelAccessor world,
            double x,
            double y,
            double z,
            Entity entity,
            CallbackInfo ci
    ) {
        PatchedPlayerTickLogic.run(event, world, x, y, z, entity);
        ci.cancel();
    }
}
