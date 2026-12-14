package com.aknoia.crazypiece.stats;

import com.aknoia.crazypiece.CrazyPiece;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Halves the knockback players receive. Only covers knockback that goes through
 * {@code LivingEntity.knockback} (melee hits, projectiles, mods that call it): abilities that set
 * the velocity directly are not affected.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class PlayerKnockbackReduction {

    private static final float MULTIPLIER = 0.5f;

    private PlayerKnockbackReduction() {}

    @SubscribeEvent
    public static void onKnockBack(LivingKnockBackEvent event) {
        if (event.getEntity() instanceof Player) {
            event.setStrength(event.getStrength() * MULTIPLIER);
        }
    }
}
