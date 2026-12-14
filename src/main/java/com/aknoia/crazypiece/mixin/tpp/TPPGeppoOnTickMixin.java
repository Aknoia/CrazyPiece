package com.aknoia.crazypiece.mixin.tpp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.mcreator.trueprimepiecetwo.procedures.GeppoontickProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Disables True Prime Piece's Geppo (air jump) and agility tick logic.
 */
@Mixin(value = GeppoontickProcedure.class, remap = false)
public class TPPGeppoOnTickMixin {
    /**
     * @author Aknoia
     * @reason Disables True Prime Piece Geppo and Agility
     */
    @Overwrite(remap = false)
    private static void execute(Event event, Entity entity) {
        // Intentionally empty
    }
}
