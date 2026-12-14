package com.aknoia.crazypiece.registry;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyIslandFeature;

import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * World generation features of the mod, used by the datapack files in {@code data/crazypiece/worldgen/}.
 */
public class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(ForgeRegistries.FEATURES, CrazyPiece.MODID);

    /** Builds Void Century's Dressrosa, Whole Cake Island or Elbaph in their dimensions. */
    public static final RegistryObject<Feature<NoneFeatureConfiguration>> VOID_CENTURY_ISLAND = FEATURES.register(
            "void_century_island", () -> new VoidCenturyIslandFeature(NoneFeatureConfiguration.CODEC));

    public static void register(IEventBus bus) {
        FEATURES.register(bus);
    }
}
