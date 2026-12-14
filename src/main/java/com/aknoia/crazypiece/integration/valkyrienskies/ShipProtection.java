package com.aknoia.crazypiece.integration.valkyrienskies;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.valkyrienskies.mod.common.VSGameUtilsKt;

/**
 * Makes Valkyrien Skies ships indestructible by players (outside creative) and explosions.
 * <p>
 * Imports Valkyrien Skies classes: registered on the Forge bus by {@code CrazyPiece} only when
 * the mod is installed.
 */
public final class ShipProtection {
    /** Players cannot break ship blocks (except in creative). */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getLevel() instanceof Level level) || level.isClientSide()) return;

        if (event.getPlayer() != null && event.getPlayer().isCreative()) return;

        BlockPos pos = event.getPos();
        if (isShipBlock(level, pos)) {
            BlockState state = level.getBlockState(pos);

            // Fire can still be put out
            if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE)) {
                return;
            }
            event.setCanceled(true);
        }
    }

    /** Explosions do not destroy ship blocks. */
    @SubscribeEvent
    public static void onExplosionDetonate(ExplosionEvent.Detonate event) {
        Level level = event.getLevel();
        if (level.isClientSide()) return;

        event.getAffectedBlocks().removeIf(pos -> isShipBlock(level, pos));
    }

    private static boolean isShipBlock(Level level, BlockPos pos) {
        return VSGameUtilsKt.isBlockInShipyard(level, pos);
    }
}
