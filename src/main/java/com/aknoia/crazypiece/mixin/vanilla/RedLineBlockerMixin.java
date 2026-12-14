package com.aknoia.crazypiece.mixin.vanilla;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Predicate;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

/**
 * Keeps the Red Line (the X band {@link #RED_LINE_MIN_X}..{@link #RED_LINE_MAX_X}) free of
 * structures: only the allowed ones (Void Century's Mary Geoise) can generate there.
 */
@Mixin(Structure.class)
public abstract class RedLineBlockerMixin {
    /** West edge (block X) of the Red Line band. */
    @Unique
    private static final int RED_LINE_MIN_X = -3000;
    /** East edge (block X) of the Red Line band. */
    @Unique
    private static final int RED_LINE_MAX_X = -950;

    /** Only a compile-time constant of {@link Mods} is used: the class is not loaded here. */
    @Unique
    private static final Set<ResourceLocation> ALLOWED_STRUCTURES = Set.of(
            ResourceLocation.parse(Mods.VOID_CENTURY + ":mariejois")
    );

    /** Whether each biome source has Overworld biomes; looked up once per source (worldgen runs on several threads). */
    @Unique
    private static final Map<BiomeSource, Boolean> CRAZYPIECE$OVERWORLD_SOURCES =
            Collections.synchronizedMap(new WeakHashMap<>());

    @Unique
    private static boolean crazypiece$isOverworld(BiomeSource biomeSource) {
        return CRAZYPIECE$OVERWORLD_SOURCES.computeIfAbsent(biomeSource,
                source -> source.possibleBiomes().stream().anyMatch(biome -> biome.is(BiomeTags.IS_OVERWORLD)));
    }

    @Inject(method = "generate", at = @At("HEAD"), cancellable = true)
    private void crazypiece$blockInRedLine(
            RegistryAccess registryAccess,
            ChunkGenerator chunkGenerator,
            BiomeSource biomeSource,
            RandomState randomState,
            StructureTemplateManager templateManager,
            long seed,
            ChunkPos chunkPos,
            int references,
            LevelHeightAccessor heightAccessor,
            Predicate<Holder<Biome>> biomePredicate,
            CallbackInfoReturnable<StructureStart> cir
    ) {
        int blockX = chunkPos.getMiddleBlockX();

        // The Red Line exists only in the Overworld: the Nether, the End and other dimensions keep their structures
        if (blockX >= RED_LINE_MIN_X && blockX <= RED_LINE_MAX_X && crazypiece$isOverworld(biomeSource)) {
            Structure self = (Structure) (Object) this;
            Optional<Registry<Structure>> registryOpt = registryAccess.registry(Registries.STRUCTURE);

            if (registryOpt.isPresent()) {
                ResourceLocation id = registryOpt.get().getKey(self);
                if (id != null && !ALLOWED_STRUCTURES.contains(id)) {
                    cir.setReturnValue(StructureStart.INVALID_START);
                }
            }
        }
    }
}
