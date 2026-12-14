package com.aknoia.crazypiece.mixin.tpp;

import net.mcreator.trueprimepiecetwo.procedures.BetterentityaimProcedure;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.eventbus.api.Event;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Unique;

/**
 * Cheaper rewrite of True Prime Piece's mob aim procedure: a mob simply looks at its current
 * target when it is close enough.
 */
@Mixin(BetterentityaimProcedure.class)
public abstract class BetterEntityAimProcedureMixin {
    /** Mobs aim at targets within 25 blocks (squared distance). */
    @Unique
    private static final double MAX_AIM_DISTANCE_SQR = 625.0D;

    /**
     * @author Aknoia
     * @reason Rewrite Mob Aim procedure to Optimize (No useless checks or sorts)
     */
    @Overwrite(remap = false)
    private static void execute(Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null || entity instanceof Player) {
            return;
        }
        if (entity instanceof Mob mob) {
            LivingEntity target = mob.getTarget();
            if (target != null && mob.distanceToSqr(target) <= MAX_AIM_DISTANCE_SQR) {
                mob.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(target.getX(), target.getY(), target.getZ()));
            }
        }
    }
}
