package com.aknoia.crazypiece.mixin.tpp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.mcreator.trueprimepiecetwo.procedures.LoadremovesetmovesdupeProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Disables True Prime Piece's duplicated-ability remover that runs on load.
 */
@Mixin(value = LoadremovesetmovesdupeProcedure.class, remap = false)
public class TPPLoadRemoveDupeAbilitiesMixin {
    /**
     * @author Aknoia
     * @reason Disables True Prime Piece Duplicated Ability Remover
     */
    @Overwrite(remap = false)
    private static void execute(Event event, Entity entity) {
        // Intentionally empty
    }
}
