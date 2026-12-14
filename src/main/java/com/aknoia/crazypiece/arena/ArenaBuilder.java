package com.aknoia.crazypiece.arena;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

/**
 * Places the arena structure template in the arena dimension.
 */
public class ArenaBuilder {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Block update flag used when placing the template (send to clients). */
    private static final int PLACE_FLAGS = 2;

    /** Places the structure only if it is missing, then takes the repair snapshot. */
    public static void ensureBuilt(ServerLevel level) {
        loadChunks(level);
        if (!level.getBlockState(ArenaLayout.BUILT_CHECK_POS).isAir()) return;
        place(level);
        ArenaRepair.takeSnapshot(level);
    }

    /** ALWAYS places the structure, overwriting what is there (used on server start). */
    public static void place(ServerLevel level) {
        loadChunks(level);
        BlockPos origin = ArenaLayout.STRUCTURE_ORIGIN;
        level.getServer().getStructureManager()
                .get(ArenaLayout.STRUCTURE_ID)
                .ifPresentOrElse(
                        t -> t.placeInWorld(level, origin, origin,
                                new StructurePlaceSettings(), level.getRandom(), PLACE_FLAGS),
                        () -> LOGGER.warn("Arena structure {} not found", ArenaLayout.STRUCTURE_ID)
                );
    }

    /** Loads the arena chunks, otherwise the placement may be incomplete. */
    private static void loadChunks(ServerLevel level) {
        BlockPos origin = ArenaLayout.STRUCTURE_ORIGIN;
        int span = ArenaLayout.CHUNK_LOAD_SPAN;
        for (int cx = (origin.getX() >> 4) - 1; cx <= (origin.getX() + span) >> 4; cx++)
            for (int cz = (origin.getZ() >> 4) - 1; cz <= (origin.getZ() + span) >> 4; cz++)
                level.getChunk(cx, cz);
    }
}
