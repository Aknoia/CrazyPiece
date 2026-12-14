package com.aknoia.crazypiece.mixin.minepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.minepiece.procedures.StartMinePieceComplatedProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * MinePiece gives its Skill Selector, compass and raid flag with its first advancement, as soon as a
 * player enters the world. The character is chosen in our panel, so these starting items are not given.
 */
@Mixin(value = StartMinePieceComplatedProcedure.class, remap = false)
public class StartMinePieceItemsMixin {
    @Unique
    private static final String EXECUTE =
            "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/advancements/Advancement;Lnet/minecraft/world/entity/Entity;)V";

    @Redirect(method = EXECUTE, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/minecraftforge/items/ItemHandlerHelper;giveItemToPlayer(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V"))
    private static void crazypiece$noSkillSelector(Player player, ItemStack stack) {
        // Intentionally empty
    }

    @Redirect(method = EXECUTE, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mcreator/minepiece/procedures/GiveCompassProcedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private static void crazypiece$noCompass(Entity entity) {
        // Intentionally empty
    }

    @Redirect(method = EXECUTE, remap = false, at = @At(value = "INVOKE",
            target = "Lnet/mcreator/minepiece/procedures/GiveFlagProcedure;execute(Lnet/minecraft/world/entity/Entity;)V"))
    private static void crazypiece$noRaidFlag(Entity entity) {
        // Intentionally empty
    }
}