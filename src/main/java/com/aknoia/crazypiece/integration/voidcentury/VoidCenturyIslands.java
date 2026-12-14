package com.aknoia.crazypiece.integration.voidcentury;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.EnumMap;
import java.util.Map;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Dressrosa, Whole Cake Island and Elbaph of Void Century, each in a sea dimension of Crazy Piece
 * ({@code crazypiece:dressrosa}, {@code crazypiece:whole_cake}, {@code crazypiece:elbaph}).
 * <p>
 * Void Century builds each island chunk by chunk with a feature ({@code voidcentury:dressrosa}, ...), whose public
 * method {@code (WorldGenLevel, chunk origin, island corner) -> boolean} places the part of the island inside one
 * chunk. Its own feature only works in the overworld at the island's map position; {@link VoidCenturyIslandFeature}
 * calls that method in our dimensions with the island centred on 0,0. The method is found by its signature, so it
 * works with any Void Century build; the island size (to centre it) is read with the obfuscated names of the known
 * builds and falls back to a fixed corner.
 */
public final class VoidCenturyIslands {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PACKAGE = "net.mcreator.voidcentury.o.";
    /** Corner used when the island size cannot be read. */
    private static final int FALLBACK_HALF_SIZE = 256;

    public enum Island {
        DRESSROSA("dressrosa", "dressrosa", 0),
        WHOLE_CAKE("whole_cake", "wholecake", 1),
        ELBAPH("elbaph", "elbaph", 2);

        public final ResourceKey<Level> dimension;
        final String featureId;
        final int index;

        Island(String dimension, String featureId, int index) {
            this.dimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(CrazyPiece.MODID, dimension));
            this.featureId = featureId;
            this.index = index;
        }

        public static Island byDimension(ResourceKey<Level> dimension) {
            for (Island island : values()) {
                if (island.dimension == dimension) return island;
            }
            return null;
        }
    }

    /**
     * Obfuscated names per Void Century build, to read an island's size: template method of the site class,
     * template width and depth methods, then owner class and static field of the Dressrosa, Whole Cake and Elbaph
     * sites.
     */
    private static final String[][] NAMES = {
            // 6.5-fix
            {"pxvu", "exr", "tzpx", "nzfu", "exr", "hos", "exr", "qkhg", "wyh"},
            // 6.52
            {"ric", "xkdi", "eocf", "uut", "xkdi", "lge", "xkdi", "hfzv", "wkeb"},
    };

    private static final Map<Island, BlockPos> CORNERS = new EnumMap<>(Island.class);
    private static final Map<Island, int[]> SIZES = new EnumMap<>(Island.class);
    private static final Map<Island, Placer> PLACERS = new EnumMap<>(Island.class);
    private static volatile boolean broken;

    private record Placer(Object feature, Method method) {
    }

    private VoidCenturyIslands() {
    }

    public static boolean available() {
        return Mods.isLoaded(Mods.VOID_CENTURY) && !broken;
    }

    /** Builds the part of the island inside the chunk at {@code chunkOrigin}. */
    public static boolean placeChunk(Island island, WorldGenLevel level, BlockPos chunkOrigin) {
        if (!available()) return false;
        Placer placer = placer(island);
        if (placer == null) return false;
        try {
            return (boolean) placer.method.invoke(placer.feature, level, chunkOrigin, corner(island));
        } catch (ReflectiveOperationException | RuntimeException e) {
            disable("building " + island + " failed", e);
            return false;
        }
    }

    /** Roughly the middle of the island, where the pass looks for ground: islands are centred on 0,0. */
    public static BlockPos centre(Island island) {
        return BlockPos.ZERO;
    }

    private static synchronized Placer placer(Island island) {
        Placer placer = PLACERS.get(island);
        if (placer != null || broken) return placer;
        Feature<?> feature = ForgeRegistries.FEATURES.getValue(new ResourceLocation(Mods.VOID_CENTURY, island.featureId));
        if (feature == null) {
            disable("no feature " + Mods.VOID_CENTURY + ":" + island.featureId, null);
            return null;
        }
        for (Method method : feature.getClass().getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (method.getReturnType() == boolean.class && !Modifier.isStatic(method.getModifiers())
                    && params.length == 3 && params[0] == WorldGenLevel.class && params[1] == BlockPos.class
                    && params[2] == BlockPos.class) {
                placer = new Placer(feature, method);
                PLACERS.put(island, placer);
                return placer;
            }
        }
        disable("Void Century's island feature has no chunk method", null);
        return null;
    }

    /**
     * The island's area, as Void Century computes it in the overworld (corner to corner plus size, full height):
     * its island spawns work inside it.
     */
    public static AABB area(Island island, Level level) {
        BlockPos corner = corner(island);
        int[] size = SIZES.get(island);
        return new AABB(corner.getX(), level.getMinBuildHeight(), corner.getZ(),
                corner.getX() + size[0], level.getMaxBuildHeight(), corner.getZ() + size[1]);
    }

    /** The island's corner, chosen so that it is centred on 0,0. */
    private static synchronized BlockPos corner(Island island) {
        BlockPos corner = CORNERS.get(island);
        if (corner != null) return corner;
        int[] size = size(island);
        if (size == null) size = new int[]{2 * FALLBACK_HALF_SIZE, 2 * FALLBACK_HALF_SIZE};
        SIZES.put(island, size);
        corner = new BlockPos(-(size[0] / 2) & -16, 0, -(size[1] / 2) & -16);
        CORNERS.put(island, corner);
        return corner;
    }

    /** {width, depth} of the island, or null with an unknown Void Century build. */
    private static int[] size(Island island) {
        ClassLoader loader = Feature.class.getClassLoader();
        Feature<?> feature = ForgeRegistries.FEATURES.getValue(new ResourceLocation(Mods.VOID_CENTURY, island.featureId));
        if (feature != null) loader = feature.getClass().getClassLoader();
        for (String[] n : NAMES) {
            try {
                String[] owner = {n[3 + island.index * 2], n[4 + island.index * 2]};
                Object site = Class.forName(PACKAGE + owner[0], true, loader).getField(owner[1]).get(null);
                Object template = site.getClass().getMethod(n[0]).invoke(site);
                if (template == null) continue;
                int width = (int) template.getClass().getMethod(n[1]).invoke(template);
                int depth = (int) template.getClass().getMethod(n[2]).invoke(template);
                return new int[]{width, depth};
            } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
                // another build: try the next names
            }
        }
        LOGGER.warn("Size of Void Century's {} unknown: placed with its corner at -{} -{}", island, FALLBACK_HALF_SIZE,
                FALLBACK_HALF_SIZE);
        return null;
    }

    private static void disable(String why, Throwable e) {
        if (!broken) LOGGER.warn("Void Century islands turned off: {}", why, e);
        broken = true;
    }
}
