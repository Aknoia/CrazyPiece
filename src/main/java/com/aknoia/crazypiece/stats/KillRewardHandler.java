package com.aknoia.crazypiece.stats;

import java.util.HashMap;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketKillRewardNotification;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.ProgressionMultipliers.Type;

import com.aknoia.crazypiece.faction.FactionTargets;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Death and kill consequences: a dying player loses part of their bounty; a player killing a
 * hostile mob or another player gains exp and bounty proportional to the victim's max health.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class KillRewardHandler {
    /** Time before the same player rewards the same killer again (10 minutes). */
    private static final int PVP_REPEAT_COOLDOWN_TICKS = 10 * 60 * 20;
    /** "killer UUID>victim UUID" -> server tick of the last rewarded kill. */
    private static final Map<String, Long> LAST_PVP_REWARD = new HashMap<>();

    private KillRewardHandler() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityDeath(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer deadPlayer && !(deadPlayer instanceof FakePlayer)) {
            PlayerStatsProvider.get(deadPlayer).ifPresent(stats -> {
                long currentBounty = stats.getBounty();
                if (currentBounty > 0) {
                    long lostBounty = Math.round(currentBounty * PlayerStatsConfigs.DEATH_BOUNTY_LOSS_FRACTION);
                    stats.setBounty(Math.max(0, currentBounty - lostBounty));
                    StatsSyncHandler.applyAndSync(deadPlayer, stats);
                }
            });
        }

        if (event.getSource().getEntity() instanceof ServerPlayer killer) {
            LivingEntity victim = event.getEntity();
            if (isRewardedKill(killer, victim)) {
                PlayerStatsProvider.get(killer).ifPresent(stats -> {
                    // Exp proportional to the victim's max health, with the hostile bonus
                    // (hostile mobs and players are the only rewarded kills)
                    double gainedExp = Math.max(PlayerStatsConfigs.KILL_EXP_MIN,
                            victim.getMaxHealth() * PlayerStatsConfigs.KILL_EXP_PER_MAX_HEALTH)
                            * PlayerStatsConfigs.KILL_EXP_HOSTILE_MULTIPLIER;
                    ProgressionMultipliers multipliers = ProgressionMultipliers.of(killer.server);
                    long roundedExp = Math.round(gainedExp * multipliers.get(Type.XP));
                    int levelsGained = stats.addExp(roundedExp,
                            ProgressionMultipliers.trainingPointsPerLevel(killer.server));
                    ModNetwork.sendToPlayer(
                            new PacketKillRewardNotification(
                                    roundedExp,
                                    stats.getInfo(Info.EXP),
                                    stats.getExpNeeded(),
                                    levelsGained,
                                    stats.getInfo(Info.LEVEL)),
                            killer);

                    // Bounty proportional to the exp before its multiplier: each multiplier works on its own
                    long gainedBounty = Math.round(gainedExp * PlayerStatsConfigs.KILL_BOUNTY_PER_EXP
                            * multipliers.get(Type.BOUNTY));
                    stats.addBounty(gainedBounty);

                    StatsSyncHandler.applyAndSync(killer, stats);
                });
            }
        }
    }

    /**
     * Only hostile mobs and other players give exp and bounty. A mob is hostile if it is an
     * {@link Enemy}, if its type is in the monster category, or if it belongs to a faction
     * ({@link FactionTargets}): True Prime Piece's pirates and Marines, for example, are tameable
     * animals in code but monsters by category. A mob tamed by someone gives nothing. Machines of other mods
     * (FakePlayer) neither get nor give anything, and the same player gives a reward to the same
     * killer once every {@link #PVP_REPEAT_COOLDOWN_TICKS}, so two accounts cannot farm each other.
     */
    private static boolean isRewardedKill(ServerPlayer killer, LivingEntity victim) {
        if (victim == null || victim == killer || killer instanceof FakePlayer || victim instanceof FakePlayer) return false;
        if (victim instanceof Player) return firstRecentPvpKill(killer, victim);
        if (victim instanceof OwnableEntity ownable && ownable.getOwnerUUID() != null) return false;
        return victim instanceof Enemy || victim.getType().getCategory() == MobCategory.MONSTER
                || FactionTargets.classify(victim) != FactionTargets.Side.NONE;
    }

    /** Records the kill; false if this killer was already rewarded for this victim a short time ago. */
    private static boolean firstRecentPvpKill(ServerPlayer killer, LivingEntity victim) {
        long now = killer.server.getTickCount();
        LAST_PVP_REWARD.values().removeIf(time -> now - time >= PVP_REPEAT_COOLDOWN_TICKS || time > now);
        Long last = LAST_PVP_REWARD.putIfAbsent(killer.getUUID() + ">" + victim.getUUID(), now);
        return last == null;
    }

    /** Clears the in-memory kill times (they belong to the server that stops). */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        LAST_PVP_REWARD.clear();
    }
}
