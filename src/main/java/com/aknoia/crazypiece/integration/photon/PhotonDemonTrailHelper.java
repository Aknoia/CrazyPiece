package com.aknoia.crazypiece.integration.photon;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.aknoia.crazypiece.integration.Mods;
import com.lowdragmc.photon.client.fx.EntityEffect;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.fx.FXHelper;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Spawns Photon's {@code photon:demontrail} effect on an entity (Venom fruit of True Prime Piece).
 * <p>
 * Imports Photon classes: call it only when {@code Mods.isLoaded(Mods.PHOTON)}. Photon effects are
 * client-only: call it only on the client, with a client level.
 */
@OnlyIn(Dist.CLIENT)
public final class PhotonDemonTrailHelper {
    private static final ResourceLocation DEMON_TRAIL_ID = ResourceLocation.fromNamespaceAndPath(Mods.PHOTON, "demontrail");
    private static FX cachedDemonTrail;

    private PhotonDemonTrailHelper() {}

    public static void spawnDemonTrail(Level level, LivingEntity target) {
        if (cachedDemonTrail == null) {
            cachedDemonTrail = FXHelper.getFX(DEMON_TRAIL_ID);
        }
        if (cachedDemonTrail == null) {
            return;
        }

        EntityEffect effect = new EntityEffect(cachedDemonTrail, level, target, EntityEffect.AutoRotate.NONE);
        effect.setOffset(new Vector3f(0.0f, 1.0f, 0.0f));
        effect.setRotation(new Quaternionf());
        effect.setDelay(0);
        effect.setForcedDeath(false);
        effect.setAllowMulti(true);
        effect.start();
    }
}
