package com.aknoia.crazypiece.mixin.minepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import net.mcreator.minepiece.procedures.PlayerTickEventProcedure;
import net.minecraft.world.level.GameRules;

/**
 * MinePiece starts a raid by itself every few minutes from its player tick, if the game rule
 * {@code minepieceAutoRaidStart} is on. That read is the only one in the procedure and is forced to
 * false here, whatever the rule says: no automatic raid, no countdown messages. Raids start only by
 * hand, with the Raid Flag (or MinePiece's operator command), which do not pass through this check.
 */
@Mixin(value = PlayerTickEventProcedure.class, remap = false)
public class NoAutoRaidMixin {
    @Redirect(
            method = "execute(Lnet/minecraftforge/eventbus/api/Event;Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/GameRules;getBoolean(Lnet/minecraft/world/level/GameRules$Key;)Z",
                    remap = true),
            remap = false
    )
    private static boolean crazypiece$noAutoRaid(GameRules rules, GameRules.Key<GameRules.BooleanValue> key) {
        return false;
    }
}
