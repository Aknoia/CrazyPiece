package com.aknoia.crazypiece.mixin.tpp;

import java.util.function.DoubleConsumer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.mcreator.trueprimepiecetwo.procedures.CooldowndecreaseProcedure;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.eventbus.api.Event;

/**
 * Cheaper rewrite of True Prime Piece's cooldown decrease: every cooldown goes down by
 * {@link #COOLDOWN_STEP} per call (clamped at 0) and the player variables are synced only if
 * something actually changed.
 */
@Mixin(value = CooldowndecreaseProcedure.class, remap = false)
public class TPPCooldownDecreaseMixin {
    @Unique
    private static final double COOLDOWN_STEP = 0.1;

    /**
     * @author Aknoia
     * @reason Optimize True Prime Piece Cooldown Decrease
     */
    @Overwrite(remap = false)
    private static void execute(Event event, Entity entity) {
        if (entity == null || entity.level().isClientSide()) {
            return;
        }

        entity.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
            boolean changed = false;

            changed |= crazypiece$step(vars.cooldown1, v -> vars.cooldown1 = v);
            changed |= crazypiece$step(vars.cooldown2, v -> vars.cooldown2 = v);
            changed |= crazypiece$step(vars.cooldown3, v -> vars.cooldown3 = v);
            changed |= crazypiece$step(vars.cooldown4, v -> vars.cooldown4 = v);
            changed |= crazypiece$step(vars.cooldown5, v -> vars.cooldown5 = v);
            changed |= crazypiece$step(vars.cooldown6, v -> vars.cooldown6 = v);
            changed |= crazypiece$step(vars.cooldown7, v -> vars.cooldown7 = v);

            changed |= crazypiece$step(vars.cooldownsave1, v -> vars.cooldownsave1 = v);
            changed |= crazypiece$step(vars.cooldownsave2, v -> vars.cooldownsave2 = v);
            changed |= crazypiece$step(vars.cooldownsave3, v -> vars.cooldownsave3 = v);
            changed |= crazypiece$step(vars.cooldownsave4, v -> vars.cooldownsave4 = v);
            changed |= crazypiece$step(vars.cooldownsave5, v -> vars.cooldownsave5 = v);
            changed |= crazypiece$step(vars.cooldownsave6, v -> vars.cooldownsave6 = v);
            changed |= crazypiece$step(vars.cooldownsave7, v -> vars.cooldownsave7 = v);

            changed |= crazypiece$step(vars.secondcooldownsave1, v -> vars.secondcooldownsave1 = v);
            changed |= crazypiece$step(vars.secondcooldownsave2, v -> vars.secondcooldownsave2 = v);
            changed |= crazypiece$step(vars.secondcooldownsave3, v -> vars.secondcooldownsave3 = v);
            changed |= crazypiece$step(vars.secondcooldownsave4, v -> vars.secondcooldownsave4 = v);
            changed |= crazypiece$step(vars.secondcooldownsave5, v -> vars.secondcooldownsave5 = v);
            changed |= crazypiece$step(vars.secondcooldownsave6, v -> vars.secondcooldownsave6 = v);
            changed |= crazypiece$step(vars.secondcooldownsave7, v -> vars.secondcooldownsave7 = v);

            // Send the network packet ONLY if at least one cooldown actually changed
            if (changed) {
                vars.syncPlayerVariables(entity);
            }
        });
    }

    /** Decreases one cooldown; returns whether its value changed. */
    @Unique
    private static boolean crazypiece$step(double current, DoubleConsumer setter) {
        if (current <= 0.0) {
            if (current < 0.0) {
                setter.accept(0.0);
                return true;
            }
            return false;
        }
        double next = current - COOLDOWN_STEP;
        setter.accept(next < 0.0 ? 0.0 : next);
        return true;
    }
}
