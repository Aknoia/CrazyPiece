package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.stats.PlayerStats.Stat;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.aknoia.crazypiece.stats.StatsSyncHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. Spends training points to buy up to {@link #MAX_POINTS_PER_REQUEST} points
 * of one stat, then re-applies and re-syncs the stats.
 */
public class PacketUpgradeStat {
    private static final int MAX_POINTS_PER_REQUEST = 10;

    private final Stat statType;
    private final int value;

    public PacketUpgradeStat(Stat statType, int value) {
        this.statType = statType;
        this.value = value;
    }

    public PacketUpgradeStat(FriendlyByteBuf buf) {
        this.statType = buf.readEnum(Stat.class);
        this.value = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(statType);
        buf.writeVarInt(value);
    }

    /** Registered with consumerMainThread: already runs on the server thread. */
    public void handle(Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer player = ctx.get().getSender();
        if (player != null) {
            int amount = Math.max(1, Math.min(value, MAX_POINTS_PER_REQUEST));

            player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(stats -> {
                if (stats.upgradeStats(statType, amount) > 0) {
                    StatsSyncHandler.applyStats(player, stats);
                    ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
                }
            });
        }
        ctx.get().setPacketHandled(true);
    }
}
