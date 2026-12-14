package com.aknoia.crazypiece.mixin.tpp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.trueprimepiecetwo.procedures.OpenmainmenuProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraftforge.network.NetworkHooks;

/**
 * True Prime Piece opens its main menu (class choice) at every login: class and race are chosen in
 * our panel, so the screen is not opened. The rest of the procedure (the first race spins) still runs,
 * and the menu still opens with TPP's own key.
 */
@Mixin(value = OpenmainmenuProcedure.class, remap = false)
public class TPPJoinMenuMixin {
    @Redirect(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraftforge/network/NetworkHooks;openScreen(Lnet/minecraft/server/level/ServerPlayer;Lnet/minecraft/world/MenuProvider;Lnet/minecraft/core/BlockPos;)V"),
            remap = false
    )
    private static void crazypiece$skipJoinMenu(ServerPlayer player, MenuProvider menu, BlockPos pos) {
        // Intentionally empty
    }
}