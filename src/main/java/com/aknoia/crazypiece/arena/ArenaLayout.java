package com.aknoia.crazypiece.arena;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Single source of truth for the arena dimension and every coordinate used by the arena code
 * ({@link ArenaBuilder}, {@link ArenaRepair}, {@link ArenaProtection}, {@link ArenaManager}).
 * <p>
 * Note: the values were collected as-is from those classes and are not fully consistent with
 * each other. For example the repair volume goes up to y=90 ({@link #REPAIR_MAX}) while the
 * player bounds stop at y=76 ({@link #PLAYER_BOUNDS}), and the bounds start at y=55 while the
 * structure starts at y=64. They are kept distinct on purpose: changing any of them changes
 * gameplay.
 * <p>
 * The structure template ({@code arena.nbt}) is 47 x 12 x 47 blocks, so from
 * {@link #STRUCTURE_ORIGIN} it spans x/z -25..21 and y 64..75. The repair volume therefore also
 * covers empty air around and above it (x/z up to 25, y up to 90).
 */
public final class ArenaLayout {
    /** The arena dimension ({@code crazypiece:arena}). */
    public static final ResourceKey<Level> DIMENSION =
            ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(CrazyPiece.MODID, "arena"));

    /** Structure template placed in the arena dimension ({@code data/crazypiece/structures/arena.nbt}). */
    public static final ResourceLocation STRUCTURE_ID = new ResourceLocation(CrazyPiece.MODID, "arena");

    // ---------- Structure placement (ArenaBuilder) ----------

    /** Minimum corner of the arena structure. */
    public static final BlockPos STRUCTURE_ORIGIN = new BlockPos(-25, 64, -25);
    /** A known solid block of the structure: if it is air, the structure has not been placed yet. */
    public static final BlockPos BUILT_CHECK_POS = new BlockPos(0, 64, 0);
    /** Size (in blocks, from the origin) of the area whose chunks are loaded before placing the structure. */
    public static final int CHUNK_LOAD_SPAN = 60;

    // ---------- Self-repair volume (ArenaRepair), corners included ----------

    public static final BlockPos REPAIR_MIN = new BlockPos(-25, 64, -25);
    public static final BlockPos REPAIR_MAX = new BlockPos(25, 90, 25);

    // ---------- Protection (ArenaProtection) and raids (ArenaManager) ----------

    /** Players and mobs outside this box are teleported back inside. */
    public static final AABB PLAYER_BOUNDS = new AABB(-26, 55, -26, 26, 76, 26);
    /**
     * Where players enter the arena and where they are sent back when they leave the bounds.
     * Raid participants are spread around it (see {@link ArenaManager}).
     */
    public static final Vec3 PLAYER_ENTRY = new Vec3(0.5, 65, -18.5);
    /** Where mobs that leave the bounds are teleported back. */
    public static final Vec3 MOB_RETURN = new Vec3(-2, 66, 0);

    /** Center of the raid enemies' spawn ring. */
    public static final double ENEMY_CENTER_X = -2;
    public static final double ENEMY_CENTER_Z = 0;
    /** Y at which raid enemies are spawned. */
    public static final double ENEMY_FLOOR_Y = 66;

    private ArenaLayout() {}
}
