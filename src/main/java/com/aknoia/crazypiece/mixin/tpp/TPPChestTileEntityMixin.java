package com.aknoia.crazypiece.mixin.tpp;

import net.mcreator.trueprimepiecetwo.block.entity.DiamondChestTileEntity;
import net.mcreator.trueprimepiecetwo.block.entity.GoldChestTileEntity;
import net.mcreator.trueprimepiecetwo.block.entity.IronChestTileEntity;
import net.mcreator.trueprimepiecetwo.block.entity.MythicChestTileEntity;
import net.mcreator.trueprimepiecetwo.block.entity.NormalChestTileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.object.PlayState;

/**
 * True Prime Piece chests reference an animation that does not exist in their GeckoLib model.
 * Stopping the animation controller avoids the resulting log spam / errors.
 */
@Mixin(value = {
        NormalChestTileEntity.class,
        IronChestTileEntity.class,
        GoldChestTileEntity.class,
        DiamondChestTileEntity.class,
        MythicChestTileEntity.class
}, remap = false)
public class TPPChestTileEntityMixin {

    @Inject(method = "predicate", at = @At("HEAD"), cancellable = true)
    private void crazypiece$stopMissingAnimation(AnimationState<?> event, CallbackInfoReturnable<PlayState> cir) {
        cir.setReturnValue(PlayState.STOP);
    }
}
