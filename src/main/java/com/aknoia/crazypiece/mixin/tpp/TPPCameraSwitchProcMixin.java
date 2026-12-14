package com.aknoia.crazypiece.mixin.tpp;

import net.mcreator.trueprimepiecetwo.procedures.CameraswitchprocProcedure;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

/**
 * Stops True Prime Piece from drawing {@code spaceler.png}, which breaks the sky.
 */
@Mixin(value = CameraswitchprocProcedure.class, remap = false)
public abstract class TPPCameraSwitchProcMixin {
    /**
     * @author Aknoia
     * @reason Stops True Prime Piece Function from drawing "spaceler.png" (it breaks the sky)
     */
    @Overwrite(remap = false)
    private static boolean execute(Event event, ResourceKey<Level> dimension) {
        return false;
    }
}
