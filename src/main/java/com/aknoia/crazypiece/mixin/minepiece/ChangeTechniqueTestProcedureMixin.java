package com.aknoia.crazypiece.mixin.minepiece;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.mcreator.minepiece.procedures.ChangeTechniqueTestProcedure;

/**
 * MinePiece skips every technique that costs more than its bounty grade allows. While CrazyPiece lists
 * the techniques held back only by that limit, the cost is seen as 0; every other check stays.
 * Outside that listing nothing changes.
 */
@Mixin(value = ChangeTechniqueTestProcedure.class, remap = false)
public class ChangeTechniqueTestProcedureMixin {

    @ModifyVariable(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/item/ItemStack;DDD)Z",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0,   // the first double argument: the cost
            remap = false
    )
    private static double crazypiece$ignoreCostWhileListing(double cost) {
        return MinePieceAbilities.isListingAllCosts() ? 0.0d : cost;
    }
}
