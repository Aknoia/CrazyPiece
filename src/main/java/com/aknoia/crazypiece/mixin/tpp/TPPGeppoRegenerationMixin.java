package com.aknoia.crazypiece.mixin.tpp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.mcreator.trueprimepiecetwo.procedures.GepporegenerationProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Disables True Prime Piece's Geppo regeneration.
 */
@Mixin(value = GepporegenerationProcedure.class, remap = false)
public class TPPGeppoRegenerationMixin {
    /**
     * @author Aknoia
     * @reason Disables True Prime Piece Geppo Regeneration
     */
    @Overwrite(remap = false)
    private static void execute(Event event, Entity entity) {
        // Intentionally empty
    }
}
