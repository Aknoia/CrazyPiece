package com.aknoia.crazypiece.integration.mmnm;

import net.minecraft.server.level.ServerPlayer;
import xyz.pixelatedw.mineminenomi.data.entity.stats.EntityStatsCapability;
import xyz.pixelatedw.mineminenomi.init.ModNetwork;
import xyz.pixelatedw.mineminenomi.init.ModValues;
import xyz.pixelatedw.mineminenomi.packets.server.SSyncEntityStatsPacket;

/**
 * Mine Mine no Mi's Belly: a long in its entity stats, capped at {@link ModValues#MAX_CURRENCY}.
 * Server only. Call only when Mine Mine no Mi is loaded.
 */
public final class MmnmMoney {
    private MmnmMoney() {}

    public static long get(ServerPlayer player) {
        return EntityStatsCapability.get(player).map(stats -> stats.getBelly()).orElse(0L);
    }

    /** Sets the Belly (capped) and sends the stats to the player. Returns the value now stored. */
    public static long set(ServerPlayer player, long value) {
        long capped = Math.max(0L, Math.min(value, ModValues.MAX_CURRENCY));
        EntityStatsCapability.get(player).ifPresent(stats -> stats.setBelly(capped));
        ModNetwork.sendTo(new SSyncEntityStatsPacket(player), player);
        return get(player);
    }
}
