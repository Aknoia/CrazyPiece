package com.aknoia.crazypiece.faction;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.hakminepiece.HakMinePieceFactionSync;
import com.aknoia.crazypiece.integration.minepiece.MinePieceFactionSync;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyFactionSync;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.mojang.logging.LogUtils;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps one faction ({@link UnifiedFaction}, saved in {@link PlayerStats}) in sync across Mine
 * Mine no Mi, HakMinePiece, MinePiece and Void Century. Server side only.
 * <ul>
 * <li><b>Our change</b> ({@link #change}, from the faction panel): written to every installed
 * mod.</li>
 * <li><b>Changes made by the other mods</b> are adopted, not overwritten: once per second the
 * MMNM faction, the Void Century organization and the HakMinePiece {@code organization} are
 * compared with the values seen after our last write. If one changed by itself (MMNM betrayal or
 * sake cup, Void Century's Organization Changer, HakMinePiece's selector, commands), it becomes
 * the new faction and is propagated to the others.</li>
 * <li><b>MinePiece's resets</b> (it sets every player back to Pirate on respawn and on skill
 * selection) are not choices: its tags are written again.</li>
 * </ul>
 * {@link UnifiedFaction#NONE} (nothing chosen, or an MMNM-only faction such as bandit) writes
 * nothing. On login, a player without a saved faction takes the MMNM one, or else the Void
 * Century one.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class FactionSync {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int CHECK_INTERVAL_TICKS = 20;

    /**
     * What the other mods held after our last write or check. {@code hmpOrganization} and
     * {@code vcOrganization} are NaN and {@code minePieceTags} null when the mod is missing or
     * unreadable.
     */
    private record Snapshot(String mmnmFaction, double hmpOrganization, double vcOrganization,
                            MinePieceFactionSync.Tags minePieceTags) {}

    private static final Map<UUID, Snapshot> LAST_SEEN = new ConcurrentHashMap<>();

    private FactionSync() {}

    /**
     * Sets the player's faction, resets the loyalty ({@link FactionLoyalty}) and writes the faction
     * to every installed mod.
     *
     * @return false if the faction is not selectable or already the current one
     */
    public static boolean change(ServerPlayer player, UnifiedFaction faction) {
        if (faction == UnifiedFaction.NONE || !faction.isAvailable()) return false;
        return PlayerStatsProvider.get(player).map(stats -> {
            if (stats.getFaction() == faction) return false;
            stats.setFaction(faction);
            stats.setLoyalty(0.0d);
            applyToMods(player, faction);
            sendToClient(player, stats);
            return true;
        }).orElse(false);
    }

    /**
     * Whether the player has not chosen a faction yet and has to do it in the character selection,
     * not in the faction panel. Always false without Mine Mine no Mi, which the selection needs.
     * Works on both sides.
     */
    public static boolean isFirstChoiceMissing(Player player, PlayerStats stats) {
        return stats.getFaction() == UnifiedFaction.NONE && MineMineNoMiBridge.isLoaded()
                && MineMineNoMiBridge.getMissing(player)[0];
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PlayerStatsProvider.get(player).ifPresent(stats -> {
            if (stats.isLoyaltyMissing()) {
                // Saved before CrazyPiece had its own loyalty: start from the MMNM one
                double mmnmLoyalty = MineMineNoMiBridge.getLoyalty(player);
                if (!Double.isNaN(mmnmLoyalty)) stats.setLoyalty(mmnmLoyalty);
                stats.clearLoyaltyMissing();
            }
            UnifiedFaction faction = stats.getFaction();
            if (faction == UnifiedFaction.NONE && Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
                // Faction chosen before this system existed (MMNM character creator)
                faction = UnifiedFaction.fromMmnmId(MineMineNoMiBridge.getFactionId(player));
                stats.setFaction(faction);
            }
            // Not before the character selection: Void Century copies HakMinePiece's default (Pirate) to new players
            if (faction == UnifiedFaction.NONE && Mods.isLoaded(Mods.VOID_CENTURY) && !isFirstChoiceMissing(player, stats)) {
                faction = UnifiedFaction.fromVcOrganization(VoidCenturyFactionSync.getOrganization(player));
                stats.setFaction(faction);
            }
            applyToMods(player, faction);
            sendToClient(player, stats);
        });
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        LAST_SEEN.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % CHECK_INTERVAL_TICKS != 0) return;
        PlayerStatsProvider.get(player).ifPresent(stats -> check(player, stats));
    }

    private static void check(ServerPlayer player, PlayerStats stats) {
        Snapshot last = LAST_SEEN.get(player.getUUID());
        if (last == null) {
            LAST_SEEN.put(player.getUUID(), readSnapshot(player));
            return;
        }

        // 1. MMNM changed by itself (betrayal, sake cup, commands, character creator, reset)
        if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
            String mmnm = MineMineNoMiBridge.getFactionId(player);
            if (!mmnm.equals(last.mmnmFaction())) {
                adopt(player, stats, UnifiedFaction.fromMmnmId(mmnm));
                return;
            }
        }

        // Until the faction is chosen in the character selection, the other mods only hold their defaults
        // (HakMinePiece and MinePiece start everyone as Pirate, Void Century copies it): nothing to adopt
        if (isFirstChoiceMissing(player, stats)) {
            LAST_SEEN.put(player.getUUID(), readSnapshot(player));
            return;
        }

        // 2. Void Century changed by itself (Organization Changer, deposed Celestial Dragon). It also
        //    rewrites MinePiece's tags and HakMinePiece's organization, so it is checked before them.
        if (Mods.isLoaded(Mods.VOID_CENTURY)) {
            double organization = VoidCenturyFactionSync.getOrganization(player);
            if (!Double.isNaN(organization) && Double.compare(organization, last.vcOrganization()) != 0) {
                UnifiedFaction chosen = UnifiedFaction.fromVcOrganization(organization);
                if (chosen != UnifiedFaction.NONE) {
                    adopt(player, stats, chosen);
                    return;
                }
                // Unknown value: remember it so it is not checked again
                last = new Snapshot(last.mmnmFaction(), last.hmpOrganization(), organization, last.minePieceTags());
                LAST_SEEN.put(player.getUUID(), last);
            }
        }

        // 3. MinePiece tags changed: HakMinePiece's selector writes them, MinePiece resets them
        if (!Mods.isLoaded(Mods.MINE_PIECE)) return;
        UnifiedFaction current = stats.getFaction();
        MinePieceFactionSync.Tags tags = MinePieceFactionSync.read(player);
        boolean unchanged = current == UnifiedFaction.NONE
                ? tags.equals(last.minePieceTags())
                : tags.equals(MinePieceFactionSync.desired(player, current, tags));
        if (unchanged) return;

        if (Mods.isLoaded(Mods.HAK_MINE_PIECE)) {
            double organization = HakMinePieceFactionSync.getOrganization(player);
            if (!Double.isNaN(organization) && Double.compare(organization, last.hmpOrganization()) != 0) {
                UnifiedFaction chosen = UnifiedFaction.fromHmpOrganization(organization);
                if (chosen != UnifiedFaction.NONE) {
                    adopt(player, stats, chosen);
                    return;
                }
            }
        }

        if (current == UnifiedFaction.NONE) {
            // Not managed: just remember MinePiece's own change
            LAST_SEEN.put(player.getUUID(), new Snapshot(last.mmnmFaction(), last.hmpOrganization(),
                    last.vcOrganization(), tags));
        } else {
            MinePieceFactionSync.apply(player, current);
        }
    }

    /** Makes a faction chosen through another mod the player's faction. */
    private static void adopt(ServerPlayer player, PlayerStats stats, UnifiedFaction faction) {
        boolean changed = stats.getFaction() != faction;
        stats.setFaction(faction);
        if (changed) stats.setLoyalty(0.0d);
        applyToMods(player, faction);
        if (changed) sendToClient(player, stats);
    }

    /** The faction panel reads the faction and the loyalty from the client copy of the stats. */
    static void sendToClient(ServerPlayer player, PlayerStats stats) {
        ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
    }

    /** Writes {@code faction} where it differs, then remembers what the mods hold. */
    private static void applyToMods(ServerPlayer player, UnifiedFaction faction) {
        if (faction != UnifiedFaction.NONE) {
            if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)
                    && !faction.mmnmId().equals(MineMineNoMiBridge.getFactionId(player))
                    && !MineMineNoMiBridge.setFaction(player, faction.mmnmId())) {
                LOGGER.warn("Could not write faction {} to Mine Mine no Mi for {}", faction.id(), player.getGameProfile().getName());
            }
            if (Mods.isLoaded(Mods.HAK_MINE_PIECE) && faction.hmpOrganization() >= 0
                    && Double.compare(HakMinePieceFactionSync.getOrganization(player), faction.hmpOrganization()) != 0
                    && !HakMinePieceFactionSync.setOrganization(player, faction.hmpOrganization())) {
                LOGGER.warn("Could not write faction {} to HakMinePiece for {}", faction.id(), player.getGameProfile().getName());
            }
            if (Mods.isLoaded(Mods.VOID_CENTURY) && faction.vcOrganization() >= 0
                    && Double.compare(VoidCenturyFactionSync.getOrganization(player), faction.vcOrganization()) != 0) {
                VoidCenturyFactionSync.setOrganization(player, faction.vcOrganization());
            }
            if (Mods.isLoaded(Mods.MINE_PIECE)) {
                MinePieceFactionSync.apply(player, faction);
            }
        }
        LAST_SEEN.put(player.getUUID(), readSnapshot(player));
    }

    private static Snapshot readSnapshot(ServerPlayer player) {
        return new Snapshot(
                MineMineNoMiBridge.getFactionId(player),
                Mods.isLoaded(Mods.HAK_MINE_PIECE) ? HakMinePieceFactionSync.getOrganization(player) : Double.NaN,
                Mods.isLoaded(Mods.VOID_CENTURY) ? VoidCenturyFactionSync.getOrganization(player) : Double.NaN,
                Mods.isLoaded(Mods.MINE_PIECE) ? MinePieceFactionSync.read(player) : null);
    }
}
