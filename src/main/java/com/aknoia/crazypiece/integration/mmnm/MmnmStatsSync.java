package com.aknoia.crazypiece.integration.mmnm;

import java.lang.reflect.Method;
import java.util.Optional;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.LazyOptional;

/**
 * Pushes the CrazyPiece bounty into Mine Mine no Mi's entity stats (via reflection only, so no
 * MMNM class is loaded). Does nothing when MMNM is not installed; failures are ignored.
 */
public final class MmnmStatsSync {
    private static final String STATS_CAPABILITY_CLASS = "xyz.pixelatedw.mineminenomi.data.entity.stats.EntityStatsCapability";

    private MmnmStatsSync() {}

    public static void sync(Player player, PlayerStats stats) {
        if (!Mods.isLoaded(Mods.MINE_MINE_NO_MI)) return;
        try {
            Class<?> capClass = Class.forName(STATS_CAPABILITY_CLASS);
            Method getMethod = capClass.getMethod("get", LivingEntity.class);
            // MMNM 0.11.6 returns java.util.Optional (getLazy is the LazyOptional one): accept both
            Object result = getMethod.invoke(null, player);
            Object statsObj = null;
            if (result instanceof Optional<?> opt) {
                statsObj = opt.orElse(null);
            } else if (result instanceof LazyOptional<?> lazy) {
                statsObj = lazy.resolve().orElse(null);
            }
            if (statsObj != null) {
                Method setBountyMethod = statsObj.getClass().getMethod("setBounty", long.class);
                setBountyMethod.invoke(statsObj, stats.getBounty());
            }
        } catch (Throwable ignored) {
            // Best effort: MMNM layout changed or is unavailable
        }
    }
}
