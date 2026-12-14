package com.aknoia.crazypiece.stats;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.minepiece.MinePieceStatsSync;
import com.aknoia.crazypiece.integration.mmnm.MmnmStatsSync;
import com.aknoia.crazypiece.integration.tpp.TppStatsSync;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncHotbar;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Server-side entry point for applying the player's stats: sets the attribute modifiers
 * ({@link StatAttributes}), pushes the bounty into the integrated mods and sends the stats to the
 * client. Runs on login and respawn, plus a periodic maintenance tick
 * ({@link PassiveBuffLimiter}, {@link OutOfCombatRegen} and the MinePiece bounty, which must stay
 * equal to ours).
 * <p>
 * Related handlers: {@link CombatStatsEvents} (dodge/defense), {@link KillRewardHandler}
 * (death/kill rewards).
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class StatsSyncHandler {

    /** Applies the stats and sends them to the client. Safe to call with {@code null}. */
    public static void updateAndSync(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) return;
        PlayerStatsProvider.get(player).ifPresent(stats -> applyAndSync(player, stats));
    }

    /**
     * Applies the stats to the player's attributes and syncs the bounty with the other mods
     * (neutralizing their duplicated stat boosts). Does not send anything to the client.
     */
    public static void applyStats(ServerPlayer player, PlayerStats stats) {
        if (player == null || player.level().isClientSide()) return;

        StatAttributes.apply(player, stats);

        MinePieceStatsSync.sync(player, stats);
        TppStatsSync.sync(player, stats);
        MmnmStatsSync.sync(player, stats);
    }

    /** {@link #applyStats} followed by a {@link PacketSyncStats} to the player. */
    static void applyAndSync(ServerPlayer player, PlayerStats stats) {
        applyStats(player, stats);
        ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
    }

    /** Low-frequency (once per second) server-side maintenance. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.level().isClientSide()) return;
        if (event.player instanceof ServerPlayer serverPlayer) {
            if (serverPlayer.tickCount % PlayerStatsConfigs.MAINTENANCE_INTERVAL_TICKS == 0) {
                PassiveBuffLimiter.neutralizePassiveBuffs(serverPlayer);
                OutOfCombatRegen.applyOutOfCombatRegen(serverPlayer);
                // Our bounty wins over the changes MinePiece and Void Century make to PlayerBounty
                PlayerStatsProvider.get(serverPlayer).ifPresent(stats -> MinePieceStatsSync.enforce(serverPlayer, stats));
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            PlayerStatsProvider.get(serverPlayer).ifPresent(stats -> {
                applyAndSync(serverPlayer, stats);
                // The hotbar changes only from the client, so it is sent once per login
                ModNetwork.sendToPlayer(new PacketSyncHotbar(stats.getHotbar()), serverPlayer);
            });
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            PlayerStatsProvider.get(serverPlayer).ifPresent(stats -> applyAndSync(serverPlayer, stats));
            // The new player starts at 20 HP: after a death it gets the whole (higher) max health.
            // Coming back from the End keeps the health it had.
            if (!event.isEndConquered()) serverPlayer.setHealth(serverPlayer.getMaxHealth());
        }
    }
}
