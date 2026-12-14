package com.aknoia.crazypiece.arena;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Self-repairing arena: keeps a snapshot of every block in the
 * {@link ArenaLayout#REPAIR_MIN}..{@link ArenaLayout#REPAIR_MAX} volume and, a slice per tick,
 * restores any block that differs from it. It waits while a raid is running.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class ArenaRepair {
    private static final BlockPos MIN = ArenaLayout.REPAIR_MIN;
    private static final BlockPos MAX = ArenaLayout.REPAIR_MAX;

    private static final int SX = MAX.getX() - MIN.getX() + 1;
    private static final int SY = MAX.getY() - MIN.getY() + 1;
    private static final int SZ = MAX.getZ() - MIN.getZ() + 1;
    private static final int TOTAL = SX * SY * SZ;
    /** Blocks checked per server tick. */
    private static final int BLOCKS_PER_TICK = 3500;
    /** Block update flag used when restoring (send to clients). */
    private static final int SET_BLOCK_FLAGS = 2;

    private static BlockState[] snapshot;
    private static int cursor = 0;

    /** Call right after placing the structure. */
    public static void takeSnapshot(ServerLevel level) {
        snapshot = new BlockState[TOTAL];
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 0; i < TOTAL; i++) {
            snapshot[i] = level.getBlockState(posOf(i, p));
        }
        cursor = 0;
    }

    private static BlockPos.MutableBlockPos posOf(int i, BlockPos.MutableBlockPos p) {
        int x = i % SX;
        int z = (i / SX) % SZ;
        int y = i / (SX * SZ);
        return p.set(MIN.getX() + x, MIN.getY() + y, MIN.getZ() + z);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        // Not during a raid: it would remove at once the blocks the abilities place for a while
        if (e.phase != TickEvent.Phase.END || snapshot == null || ArenaManager.isActive()) return;
        ServerLevel arena = e.getServer().getLevel(ArenaLayout.DIMENSION);
        if (arena == null) return;

        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int n = 0; n < BLOCKS_PER_TICK; n++) {
            posOf(cursor, p);
            if (arena.hasChunkAt(p)) {
                BlockState expected = snapshot[cursor];
                if (arena.getBlockState(p) != expected) {
                    arena.setBlock(p, expected, SET_BLOCK_FLAGS);
                }
            }
            cursor = (cursor + 1) % TOTAL;
        }
    }
}
