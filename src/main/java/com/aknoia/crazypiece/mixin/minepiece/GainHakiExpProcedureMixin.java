package com.aknoia.crazypiece.mixin.minepiece;

import com.aknoia.crazypiece.stats.ProgressionMultipliers;

import net.mcreator.minepiece.procedures.GainHakiEXPProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Applies the world's haki multiplier to the haki exp MinePiece gives, on top of its own integer
 * game rule.
 */
@Mixin(value = GainHakiEXPProcedure.class, remap = false)
public class GainHakiExpProcedureMixin {
    /** Local variable slot of the exp to add: first set to 0, then to the value of the game rule. */
    @Unique
    private static final int HAKI_EXP_SLOT = 4;

    @ModifyVariable(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;Lnet/minecraft/world/entity/Entity;D)V",
            at = @At("STORE"),
            index = HAKI_EXP_SLOT,
            remap = false
    )
    private static double crazypiece$multiplyHakiExp(double hakiExp, LevelAccessor world, Entity entity, double hakiType) {
        return hakiExp * ProgressionMultipliers.get(world.getServer(), ProgressionMultipliers.Type.HAKI);
    }
}
