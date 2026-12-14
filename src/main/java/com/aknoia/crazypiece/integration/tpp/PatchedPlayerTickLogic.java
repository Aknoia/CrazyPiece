package com.aknoia.crazypiece.integration.tpp;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.photon.PhotonDemonTrailHelper;

import javax.annotation.Nullable;
import net.mcreator.trueprimepiecetwo.TrueprimepiecetwoMod;
import net.mcreator.trueprimepiecetwo.init.TrueprimepiecetwoModMobEffects;
import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.mcreator.trueprimepiecetwo.procedures.VenomdemontickstuffProcedure;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.DistExecutor;

/**
 * Replacement body of True Prime Piece's {@code PlayerTickProcedure}: {@code PlayerTickProcedureMixin}
 * cancels the original and runs this instead (zoan animation timer, Venom fruit effects and the
 * movement effects).
 * <p>
 * Imports True Prime Piece classes: only reached through the mixin, which is applied only when
 * True Prime Piece is installed.
 */
public final class PatchedPlayerTickLogic {
    /** The Venom demon trail is spawned every this many ticks. */
    private static final int DEMON_TRAIL_INTERVAL = 5;

    private PatchedPlayerTickLogic() {}

    public static void run(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive()) {
            return;
        }

        // Server/network logic runs on the server side only
        if (!living.level().isClientSide()) {
            living.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                if (vars.zoananimationlength > 0.0) {
                    vars.zoananimationlength = Math.max(0.0, vars.zoananimationlength - 1.0);
                    if (entity instanceof Player) {
                        vars.syncPlayerVariables(entity);
                    }
                }

                if ("Venom".equals(vars.devilfruit)) {
                    if (living.hasEffect(MobEffects.POISON)) {
                        living.removeEffect(MobEffects.POISON);
                    }
                    if (vars.transform) {
                        VenomdemontickstuffProcedure.execute(world, x, y, z, entity);
                    }
                }
            });
        } else if (living.tickCount % DEMON_TRAIL_INTERVAL == 0 && Mods.isLoaded(Mods.PHOTON)) {
            // Photon effects are client-only: the Venom demon trail is spawned in the client level,
            // from the TPP variables synced to this client
            living.getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).ifPresent(vars -> {
                if (vars.transform && "Venom".equals(vars.devilfruit)) {
                    DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                            () -> () -> PhotonDemonTrailHelper.spawnDemonTrail(living.level(), living));
                }
            });
        }

        // Movement effects
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.DOWN.get())) {
            living.setDeltaMovement(new Vec3(living.getDeltaMovement().x(), -2.0, living.getDeltaMovement().z()));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.FORCEFORWARDNOLIMIT.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)),
                Math.sin(Math.toRadians(-living.getXRot())),
                Math.cos(Math.toRadians(living.getYRot()))
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.FORCEFORWARD.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)),
                living.getDeltaMovement().y(),
                Math.cos(Math.toRadians(living.getYRot()))
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.FORCE_FORWARD_2.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)) * 3.0,
                living.getDeltaMovement().y(),
                Math.cos(Math.toRadians(living.getYRot())) * 3.0
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.WALKFORWARDSLIGHT.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)) / 2.0,
                living.getDeltaMovement().y(),
                Math.cos(Math.toRadians(living.getYRot())) / 2.0
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.FORCEFORWARD_3.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)) * 14.0,
                living.getDeltaMovement().y() * 14.0,
                Math.cos(Math.toRadians(living.getYRot())) * 14.0
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.KNOCKBACK.get())) {
            applyKnockbackTurn(living, 3.0);
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.KNOCKBACKMINOR.get())) {
            applyKnockbackTurn(living, 1.5);
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.ROCKETEFFECT.get())) {
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)) * 3.0,
                Math.sin(Math.toRadians(-living.getXRot())) * 3.0,
                Math.cos(Math.toRadians(living.getYRot())) * 3.0
            ));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.UP.get())) {
            living.setDeltaMovement(new Vec3(living.getDeltaMovement().x(), 1.0, living.getDeltaMovement().z()));
        }
        if (living.hasEffect((MobEffect) TrueprimepiecetwoModMobEffects.VERYUP.get())) {
            living.setDeltaMovement(new Vec3(living.getDeltaMovement().x(), 2.0, living.getDeltaMovement().z()));
        }
    }

    private static void applyKnockbackTurn(LivingEntity living, double speed) {
        living.setYRot(living.getYRot() + 180.0f);
        living.setXRot(living.getXRot());
        living.setYBodyRot(living.getYRot());
        living.setYHeadRot(living.getYRot());
        living.yRotO = living.getYRot();
        living.xRotO = living.getXRot();
        living.yBodyRotO = living.getYRot();
        living.yHeadRotO = living.getYRot();

        TrueprimepiecetwoMod.queueServerWork(1, () -> {
            if (!living.isAlive()) return;
            living.setDeltaMovement(new Vec3(
                Math.sin(Math.toRadians(living.getYRot() + 180.0f)) * speed,
                0.5,
                Math.cos(Math.toRadians(living.getYRot())) * speed
            ));
            living.setYRot(living.getYRot() + 180.0f);
            living.setXRot(living.getXRot());
            living.setYBodyRot(living.getYRot());
            living.setYHeadRot(living.getYRot());
            living.yRotO = living.getYRot();
            living.xRotO = living.getXRot();
            living.yBodyRotO = living.getYRot();
            living.yHeadRotO = living.getYRot();
        });
    }
}
