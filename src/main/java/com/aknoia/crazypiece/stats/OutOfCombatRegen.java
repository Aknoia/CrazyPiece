package com.aknoia.crazypiece.stats;

import com.aknoia.crazypiece.CrazyPiece;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Tracks when each player was last in combat and heals players that have been out of combat
 * for {@link PlayerStatsConfigs#OUT_OF_COMBAT_TICKS}. Combat is reported by
 * {@link CombatStatsEvents}; healing runs from the periodic tick in {@link StatsSyncHandler}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class OutOfCombatRegen {
    private static final Map<UUID, Long> LAST_COMBAT_TICK = new ConcurrentHashMap<>();

    private OutOfCombatRegen() {}

    /** Records that the player is in combat now. */
    static void markCombat(ServerPlayer player) {
        LAST_COMBAT_TICK.put(player.getUUID(), player.level().getGameTime());
    }

    /** Heals a percentage of max health if the player is hurt and out of combat. */
    static void applyOutOfCombatRegen(ServerPlayer player) {
        if (!player.isAlive() || player.getHealth() >= player.getMaxHealth()) return;
        long now = player.level().getGameTime();
        Long lastCombat = LAST_COMBAT_TICK.get(player.getUUID());
        if (lastCombat != null && (now - lastCombat) < PlayerStatsConfigs.OUT_OF_COMBAT_TICKS) return;

        float healAmount = Math.max(PlayerStatsConfigs.OUT_OF_COMBAT_MIN_HEAL,
                player.getMaxHealth() * PlayerStatsConfigs.OUT_OF_COMBAT_HEAL_PERCENT);
        player.heal(healAmount);
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer serverPlayer) {
            LAST_COMBAT_TICK.remove(serverPlayer.getUUID());
        }
    }
}
