package com.aknoia.crazypiece.mixin.valkyrienskies;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

/**
 * Fire on Valkyrien Skies ships does not burn or spread: it just ages and goes out.
 */
@Mixin(FireBlock.class)
public class FireBlockMixin {
    /** Vanilla maximum value of {@link FireBlock#AGE}. */
    @Unique
    private static final int MAX_FIRE_AGE = 15;
    /** Block update flag used when aging the fire. */
    @Unique
    private static final int AGE_UPDATE_FLAGS = 4;
    /** Base delay of the next fire tick (vanilla value), plus a random part. */
    @Unique
    private static final int TICK_DELAY_BASE = 30;
    @Unique
    private static final int TICK_DELAY_RANDOM = 10;

    /** Ship blocks are not consumed by fire. */
    @Inject(method = "tryCatchFire", at = @At("HEAD"), cancellable = true, remap = false)
    private void crazypiece$onTryCatchFire(Level level, BlockPos pos, int chance, RandomSource random, int age, Direction face, CallbackInfo ci) {
        if (!level.isClientSide() && VSGameUtilsKt.isBlockInShipyard(level, pos)) {
            ci.cancel();
        }
    }

    /** Fire on a ship does not spread to other blocks. */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void crazypiece$onFireTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci) {
        if (VSGameUtilsKt.isBlockInShipyard(level, pos)) {
            // No valid block below/next to the fire anymore: remove it
            if (!state.canSurvive(level, pos)) {
                level.removeBlock(pos, false);
                ci.cancel();
                return;
            }

            // Age the fire until it goes out by itself, without spreading
            int age = state.getValue(FireBlock.AGE);
            if (age < MAX_FIRE_AGE) {
                level.setBlock(pos, state.setValue(FireBlock.AGE, age + 1), AGE_UPDATE_FLAGS);
                level.scheduleTick(pos, (FireBlock) (Object) this, TICK_DELAY_BASE + random.nextInt(TICK_DELAY_RANDOM));
            } else {
                level.removeBlock(pos, false);
            }

            // Cancel the vanilla FireBlock tick (which would spread new fire around)
            ci.cancel();
        }
    }
}
