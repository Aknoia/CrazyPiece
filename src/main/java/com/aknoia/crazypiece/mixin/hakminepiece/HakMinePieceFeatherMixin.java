package com.aknoia.crazypiece.mixin.hakminepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.hakminepiece.procedures.PlayerTickEventProcedure;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * HakMinePiece gives its Feather of Infinite Satiety on the first tick of a player in the world. The
 * feather is not given; the rest of that first tick (its login flags) still runs.
 */
@Mixin(value = PlayerTickEventProcedure.class, remap = false)
public class HakMinePieceFeatherMixin {
    @Redirect(method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void crazypiece$noFeather(Player player, ItemStack stack) {
        // Intentionally empty
    }
}