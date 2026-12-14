package com.aknoia.crazypiece.island;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.mojang.logging.LogUtils;

import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Before the worlds of a save are loaded, copies the region files of each {@link MapIsland} from the mod jar
 * ({@code /crazypiece_islands/<id>/}, listed in {@code regions.txt}) into the island dimension's folder of the save.
 * A marker file with {@link #VERSION} records the copy, so it happens once per save: changes made by players on the
 * island are kept. Raising the version copies the files again over the old ones (and over the players' changes).
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class MapIslandInstaller {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MARKER = "crazypiece_island.txt";
    private static final String VERSION = "1";

    private MapIslandInstaller() {
    }

    @SubscribeEvent
    public static void onServerAboutToStart(ServerAboutToStartEvent event) {
        Path root = event.getServer().getWorldPath(LevelResource.ROOT);
        for (MapIsland island : MapIsland.values()) {
            install(island, root);
        }
    }

    private static void install(MapIsland island, Path root) {
        Path folder = DimensionType.getStorageFolder(island.dimension, root);
        Path marker = folder.resolve(MARKER);
        try {
            if (Files.isRegularFile(marker) && VERSION.equals(Files.readString(marker, StandardCharsets.UTF_8).trim())) {
                return;
            }
            String base = "/crazypiece_islands/" + island.id + "/";
            List<String> files = regionFiles(base);
            if (files.isEmpty()) {
                LOGGER.error("No region files for the island {} in the mod jar", island.id);
                return;
            }
            Path regions = folder.resolve("region");
            Files.createDirectories(regions);
            for (String file : files) {
                try (InputStream in = MapIslandInstaller.class.getResourceAsStream(base + file)) {
                    if (in == null) throw new IOException("missing " + base + file);
                    Files.copy(in, regions.resolve(file), StandardCopyOption.REPLACE_EXISTING);
                }
            }
            Files.writeString(marker, VERSION, StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Could not copy the island {} into the save", island.id, e);
        }
    }

    private static List<String> regionFiles(String base) throws IOException {
        List<String> files = new ArrayList<>();
        try (InputStream in = MapIslandInstaller.class.getResourceAsStream(base + "regions.txt")) {
            if (in == null) return files;
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                // Plain region file names only, never a path
                if (line.matches("r\\.-?\\d+\\.-?\\d+\\.mca")) files.add(line);
            }
        }
        return files;
    }
}
