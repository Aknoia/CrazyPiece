package com.aknoia.crazypiece.item;

import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * Skypiea Pass: a reusable ticket to Void Century's Skypiea dimension (an empty world with islands placed by the
 * mod; the search for ground starts at 0,0). Does nothing if Void Century is missing.
 */
public class SkypieaPassItem extends DimensionPassItem {
    public static final ResourceKey<Level> SKYPIEA = ResourceKey.create(Registries.DIMENSION,
            new ResourceLocation(Mods.VOID_CENTURY, "skypiea"));

    public SkypieaPassItem(Properties props) {
        super(props, SKYPIEA, "skypiea_pass", () -> BlockPos.ZERO);
    }
}
