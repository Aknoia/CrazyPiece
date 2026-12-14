package com.aknoia.crazypiece.integration.voidcentury;

import com.mojang.serialization.Codec;

import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

/**
 * Runs once per chunk in the biome of the island dimensions ({@code crazypiece:island_sea}) and builds the part of
 * that dimension's Void Century island inside the chunk. Does nothing elsewhere or without Void Century.
 */
public class VoidCenturyIslandFeature extends Feature<NoneFeatureConfiguration> {
    public VoidCenturyIslandFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        VoidCenturyIslands.Island island = VoidCenturyIslands.Island.byDimension(level.getLevel().dimension());
        if (island == null) return false;
        return VoidCenturyIslands.placeChunk(island, level, context.origin());
    }
}
