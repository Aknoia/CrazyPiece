package com.aknoia.crazypiece.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.config.ConfigTracker;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.event.server.ServerStartingEvent;

/**
 * Our preferred values for some options of the other mods. Each one is written once: once per
 * installation for client and common options, once per world for server options. After that the
 * player's own changes are kept. Only Forge's config API is used, so no class of those mods is loaded.
 */
public final class OtherModDefaults {
    private static final Logger LOGGER = LogUtils.getLogger();
    /** Client and common options already written in this installation. */
    private static final String APPLIED_FILE = CrazyPiece.MODID + "-applied-defaults.txt";
    private static final String WORLD_DATA = CrazyPiece.MODID + "_applied_defaults";

    private record Option(String modId, ModConfig.Type type, List<String> path, Object value) {
        String key() {
            return modId + "/" + type.extension() + "/" + String.join(".", path);
        }
    }

    private static final String MMNM_FRUITS = "Devil Fruits / Abilities";
    private static final List<Option> OPTIONS = List.of(
            new Option(Mods.VOID_CENTURY, ModConfig.Type.COMMON, List.of("techniques", "wanderingMasters"), true),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.COMMON, List.of("techniques", "wanderingMasterMinutes"), 60),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.COMMON, List.of("techniques", "wanderingMasterSwitch"), true),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.CLIENT, List.of("particles", "hdParticlesShader"), true),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.CLIENT, List.of("particles", "uhdParticles"), true),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.CLIENT, List.of("particles", "attackModels"), true),
            new Option(Mods.VOID_CENTURY, ModConfig.Type.CLIENT, List.of("particles", "animatedParticles"), true),
            new Option(Mods.MINE_MINE_NO_MI, ModConfig.Type.SERVER, List.of("General", "Stats to Keep", "Keep Devil Fruit"), true),
            new Option(Mods.MINE_MINE_NO_MI, ModConfig.Type.SERVER, List.of(MMNM_FRUITS, "Yami Power"), true),
            new Option(Mods.MINE_MINE_NO_MI, ModConfig.Type.SERVER, List.of(MMNM_FRUITS, "Enable Awakenings"), true),
            new Option(Mods.MINE_MINE_NO_MI, ModConfig.Type.SERVER, List.of(MMNM_FRUITS, "Devil Fruit Extended Weakness Checks"), true));

    private OtherModDefaults() {}

    /** Mod bus. Client and common configs are loaded by now. */
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            Path file = FMLPaths.CONFIGDIR.get().resolve(APPLIED_FILE);
            Set<String> applied = readLines(file);
            int before = applied.size();
            apply(option -> option.type() != ModConfig.Type.SERVER, applied);
            if (applied.size() != before) writeLines(file, applied);
        });
    }

    /** Forge bus. The world's server configs are loaded by now. */
    public static void onServerStarting(ServerStartingEvent event) {
        WorldData data = event.getServer().overworld().getDataStorage()
                .computeIfAbsent(WorldData::load, WorldData::new, WORLD_DATA);
        int before = data.applied.size();
        apply(option -> option.type() == ModConfig.Type.SERVER, data.applied);
        if (data.applied.size() != before) data.setDirty();
    }

    /** Writes the options not yet in {@code applied}, and adds them to it. */
    private static void apply(Predicate<Option> filter, Set<String> applied) {
        for (Option option : OPTIONS) {
            if (!filter.test(option) || applied.contains(option.key()) || !Mods.isLoaded(option.modId())) continue;
            // The dedicated server has no client configs: looking for them would only warn at every start
            if (option.type() == ModConfig.Type.CLIENT && !FMLEnvironment.dist.isClient()) continue;
            ForgeConfigSpec.ConfigValue<Object> value = find(option);
            if (value == null) continue;
            try {
                value.set(option.value());
                value.save();
                applied.add(option.key());
            } catch (RuntimeException e) {
                LOGGER.warn("Could not set {}", option.key(), e);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static ForgeConfigSpec.ConfigValue<Object> find(Option option) {
        for (ModConfig config : ConfigTracker.INSTANCE.configSets().get(option.type())) {
            if (!config.getModId().equals(option.modId()) || !(config.getSpec() instanceof ForgeConfigSpec spec)
                    || !spec.isLoaded()) continue;
            Object value = spec.getValues().get(option.path());
            if (value instanceof ForgeConfigSpec.ConfigValue<?> configValue
                    && configValue.getDefault().getClass() == option.value().getClass()) {
                return (ForgeConfigSpec.ConfigValue<Object>) configValue;
            }
        }
        LOGGER.warn("Option {} not found or of another type", option.key());
        return null;
    }

    private static Set<String> readLines(Path file) {
        try {
            return Files.exists(file) ? new HashSet<>(Files.readAllLines(file, StandardCharsets.UTF_8)) : new HashSet<>();
        } catch (IOException e) {
            LOGGER.warn("Could not read {}", file, e);
            return new HashSet<>();
        }
    }

    private static void writeLines(Path file, Set<String> lines) {
        try {
            Files.write(file, lines.stream().sorted().toList(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", file, e);
        }
    }

    /** Server options already written in this world. */
    private static final class WorldData extends SavedData {
        private static final String APPLIED = "applied";
        private final Set<String> applied = new HashSet<>();

        private static WorldData load(CompoundTag tag) {
            WorldData data = new WorldData();
            for (Tag key : tag.getList(APPLIED, Tag.TAG_STRING)) data.applied.add(key.getAsString());
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag list = new ListTag();
            applied.stream().sorted().forEach(key -> list.add(StringTag.valueOf(key)));
            tag.put(APPLIED, list);
            return tag;
        }
    }
}