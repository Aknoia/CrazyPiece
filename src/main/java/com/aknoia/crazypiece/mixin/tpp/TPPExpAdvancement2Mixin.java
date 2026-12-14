package com.aknoia.crazypiece.mixin.tpp;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

import net.mcreator.trueprimepiecetwo.procedures.Expadvancement2Procedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Disables a True Prime Piece advancement-unlock procedure ({@code Expadvancement2Procedure}).
 */
@Mixin(value = Expadvancement2Procedure.class, remap = false)
public class TPPExpAdvancement2Mixin {
    /**
     * @author Aknoia
     * @reason Disables True Prime Piece Advancements Unlock
     */
    @Overwrite(remap = false)
    private static void execute(Event event, Entity entity) {
        // Intentionally empty
    }
}
