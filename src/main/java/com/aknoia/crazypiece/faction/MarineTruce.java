package com.aknoia.crazypiece.faction;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.faction.FactionTargets.Side;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Marine NPCs of every mod ({@link FactionTargets#classify}) never fight players of the Marines
 * faction, even when those players hit them: they do not take them as target, and their attacks
 * and projectiles do not hurt them.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class MarineTruce {
    private MarineTruce() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onChangeTarget(LivingChangeTargetEvent event) {
        if (isMarinePlayer(event.getNewTarget()) && isMarineNpc(event.getEntity())) event.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onAttack(LivingAttackEvent event) {
        if (isMarinePlayer(event.getEntity()) && isMarineNpc(event.getSource().getEntity())) event.setCanceled(true);
    }

    private static boolean isMarineNpc(Entity entity) {
        return entity instanceof LivingEntity living && !(entity instanceof Player)
                && !entity.level().isClientSide() && FactionTargets.classify(living) == Side.MARINE;
    }

    private static boolean isMarinePlayer(Entity entity) {
        return entity instanceof Player player && PlayerStatsProvider.get(player)
                .map(stats -> stats.getFaction() == UnifiedFaction.MARINE).orElse(false);
    }
}