package com.aknoia.crazypiece.faction;

import java.util.Locale;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.faction.FactionTargets.Side;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * CrazyPiece's faction loyalty ("fiducia"), independent of Mine Mine no Mi. Server side only.
 * <ul>
 * <li>Marines, Bounty Hunters and Celestial Dragons: +0.5 for each pirate NPC killed, -0.5 for
 * each Marine NPC killed.</li>
 * <li>Revolutionaries: +0.5 for each Marine NPC killed, -0.5 for each revolutionary NPC killed.</li>
 * <li>+1 once per in-game day (every 24000 ticks of world time) up to 100, if the player is at
 * least level {@link #DAILY_MIN_LEVEL} or has at most {@link #DAILY_LOW_LOYALTY} loyalty.</li>
 * <li>Death keeps {@link #DEATH_KEEP_FRACTION} of it.</li>
 * <li>At {@link PlayerStats#MIN_LOYALTY} the player betrays the faction and becomes a Pirate.</li>
 * <li>Changing faction resets it to 0 ({@link FactionSync}).</li>
 * </ul>
 * Pirates (and players without a faction) have no loyalty. With Mine Mine no Mi installed the
 * value is written into MMNM once per second, so its rank-locked abilities follow it; MMNM's own
 * loyalty changes are cancelled by {@code MmnmLoyaltyBlocker}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class FactionLoyalty {
    public static final double KILL_GAIN = 0.5d;
    public static final double ALLY_KILL_LOSS = 0.5d;
    public static final double DAILY_GAIN = 1.0d;
    public static final long DAILY_INTERVAL_TICKS = 24000L;
    public static final int DAILY_MIN_LEVEL = 20;
    public static final double DAILY_LOW_LOYALTY = 15.0d;
    public static final double DEATH_KEEP_FRACTION = 0.5d;

    private static final int ENFORCE_INTERVAL_TICKS = 20;

    private FactionLoyalty() {}

    /** Whether {@code faction} has loyalty (and so loyalty ranks). */
    public static boolean usesLoyalty(UnifiedFaction faction) {
        return switch (faction) {
            case MARINE, REVOLUTIONARY, BOUNTY_HUNTER, CELESTIAL_DRAGON -> true;
            default -> false;
        };
    }

    /**
     * Adds {@code delta} to the player's loyalty (nothing for factions without loyalty), tells
     * the player and handles the betrayal at the minimum. Syncs the stats to the client.
     */
    public static void alter(ServerPlayer player, PlayerStats stats, double delta) {
        if (delta == 0.0d || !usesLoyalty(stats.getFaction())) return;
        double before = stats.getLoyalty();
        stats.setLoyalty(before + delta);
        double change = stats.getLoyalty() - before;
        if (change == 0.0d) return;

        player.displayClientMessage(Component.translatable(
                change > 0 ? "message.crazypiece.loyalty.increased" : "message.crazypiece.loyalty.dropped",
                format(Math.abs(change)), format(stats.getLoyalty()))
                .withStyle(change > 0 ? ChatFormatting.GREEN : ChatFormatting.RED), true);

        if (change < 0 && stats.getLoyalty() <= PlayerStats.MIN_LOYALTY && betray(player, stats)) return;
        FactionSync.sendToClient(player, stats);
    }

    /** Becomes a Pirate (loyalty reset by the faction change). Returns false if not possible. */
    private static boolean betray(ServerPlayer player, PlayerStats stats) {
        UnifiedFaction old = stats.getFaction();
        if (!FactionSync.change(player, UnifiedFaction.PIRATE)) return false;
        player.sendSystemMessage(Component.translatable("message.crazypiece.faction.betrayal",
                Component.translatable(old.translationKey()),
                Component.translatable(UnifiedFaction.PIRATE.translationKey())).withStyle(ChatFormatting.RED));
        return true;
    }

    /** Loyalty change for killing an NPC of {@code side} while in {@code faction}. */
    public static double killReward(UnifiedFaction faction, Side side) {
        return switch (faction) {
            case MARINE, BOUNTY_HUNTER, CELESTIAL_DRAGON -> side == Side.PIRATE ? KILL_GAIN
                    : side == Side.MARINE ? -ALLY_KILL_LOSS : 0.0d;
            case REVOLUTIONARY -> side == Side.MARINE ? KILL_GAIN
                    : side == Side.REVOLUTIONARY ? -ALLY_KILL_LOSS : 0.0d;
            default -> 0.0d;
        };
    }

    /** Lowest priority, like {@code KillRewardHandler}: a death cancelled by another mod is skipped. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;

        if (victim instanceof ServerPlayer dead) {
            // Death: keep a fraction (also of a negative value, which moves it towards 0)
            PlayerStatsProvider.get(dead).ifPresent(stats -> {
                if (stats.getLoyalty() != 0.0d) {
                    stats.setLoyalty(stats.getLoyalty() * DEATH_KEEP_FRACTION);
                    FactionSync.sendToClient(dead, stats);
                }
            });
            return;
        }

        if (!(event.getSource().getEntity() instanceof ServerPlayer killer) || killer == victim
                || killer instanceof net.minecraftforge.common.util.FakePlayer) return;
        PlayerStatsProvider.get(killer).ifPresent(stats -> {
            if (!usesLoyalty(stats.getFaction())) return;
            double delta = killReward(stats.getFaction(), FactionTargets.classify(victim));
            alter(killer, stats, delta);
        });
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        PlayerStatsProvider.get(player).ifPresent(stats -> {
            // Daily gain: the game time is the same for every player in a tick, so once per day
            if (player.level().getGameTime() % DAILY_INTERVAL_TICKS == 0
                    && usesLoyalty(stats.getFaction()) && stats.getLoyalty() < PlayerStats.MAX_LOYALTY
                    && (stats.getInfo(Info.LEVEL) >= DAILY_MIN_LEVEL || stats.getLoyalty() <= DAILY_LOW_LOYALTY)) {
                alter(player, stats, DAILY_GAIN);
            }
            if (player.tickCount % ENFORCE_INTERVAL_TICKS == 0 && Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
                MineMineNoMiBridge.enforceLoyalty(player, stats.getLoyalty());
            }
        });
    }

    /** One decimal, e.g. {@code 12.5}. */
    public static String format(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
