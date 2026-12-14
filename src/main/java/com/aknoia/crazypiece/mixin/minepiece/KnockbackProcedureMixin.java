package com.aknoia.crazypiece.mixin.minepiece;

import net.mcreator.minepiece.procedures.KnockbackProcedure;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Halves MinePiece knockback: the knockback values stored in the entity's persistent data are
 * scaled down for the duration of {@code KnockbackProcedure.execute} and restored afterwards.
 */
@Mixin(value = KnockbackProcedure.class, remap = false)
public class KnockbackProcedureMixin {
    @Unique
    private static final double KB_MULTIPLIER = 0.5;

    /**
     * Prefix of the backup tags written in the entity's persistent data. The value is stored in
     * entity NBT: do not change it.
     */
    @Unique
    private static final String BACKUP_TAG_PREFIX = "tuomod_orig_";

    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("HEAD"),
            remap = false
    )
    private static void crazypiece$scaleKnockbackStart(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (entity == null || world.isClientSide()) return;

        CompoundTag data = entity.getPersistentData();
        crazypiece$backupAndScale(data, "knockback", KB_MULTIPLIER);
        crazypiece$backupAndScale(data, "x_knockback", KB_MULTIPLIER);
        crazypiece$backupAndScale(data, "y_knockback", KB_MULTIPLIER);
        crazypiece$backupAndScale(data, "z_knockback", KB_MULTIPLIER);
    }

    @Inject(
            method = "execute(Lnet/minecraft/world/level/LevelAccessor;DDDLnet/minecraft/world/entity/Entity;)V",
            at = @At("RETURN"),
            remap = false
    )
    private static void crazypiece$restoreKnockbackEnd(LevelAccessor world, double x, double y, double z, Entity entity, CallbackInfo ci) {
        if (entity == null) return;

        CompoundTag data = entity.getPersistentData();
        crazypiece$restore(data, "knockback");
        crazypiece$restore(data, "x_knockback");
        crazypiece$restore(data, "y_knockback");
        crazypiece$restore(data, "z_knockback");
    }

    /**
     * If the previous {@code execute} threw, the RETURN injection never ran and a backup is still
     * there: restore it first, so the value is not halved again and the backup does not linger.
     */
    @Unique
    private static void crazypiece$backupAndScale(CompoundTag data, String key, double factor) {
        crazypiece$restore(data, key);
        if (data.contains(key)) {
            double original = data.getDouble(key);
            data.putDouble(BACKUP_TAG_PREFIX + key, original);
            data.putDouble(key, original * factor);
        }
    }

    @Unique
    private static void crazypiece$restore(CompoundTag data, String key) {
        String backupKey = BACKUP_TAG_PREFIX + key;
        if (data.contains(backupKey)) {
            data.putDouble(key, data.getDouble(backupKey));
            data.remove(backupKey);
        }
    }
}
