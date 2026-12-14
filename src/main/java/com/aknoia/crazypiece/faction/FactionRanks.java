package com.aknoia.crazypiece.faction;

import java.util.List;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.stats.PlayerStats;

/**
 * CrazyPiece's faction ranks, computed from {@link PlayerStats} alone (so on both sides and
 * without any other mod). Names and order are Void Century's rank chains; the requirement is:
 * <ul>
 * <li>Pirates: the CrazyPiece bounty, with Void Century's thresholds. Yonko and Pirate King also
 * need a raid in Void Century: here the requirement is only shown, not checked.</li>
 * <li>Marines, Revolutionaries and Celestial Dragons: the loyalty ({@link FactionLoyalty}).</li>
 * <li>Bounty Hunters and players without a faction: no ranks.</li>
 * </ul>
 */
public final class FactionRanks {
    /** What a chain's requirements measure. */
    public enum Metric { BOUNTY, LOYALTY }

    /**
     * One rank.
     *
     * @param id          Void Century id, e.g. {@code yonko}
     * @param requirement minimum bounty or loyalty
     * @param hasExtra    whether a further requirement is shown ({@link #extraKey})
     */
    public record Rank(String id, long requirement, boolean hasExtra) {
        public String titleKey() {
            return "gui." + CrazyPiece.MODID + ".rank." + id;
        }

        public String extraKey() {
            return titleKey() + ".extra";
        }
    }

    /** Ranks of a faction, lowest first. */
    public record Chain(Metric metric, List<Rank> ranks) {}

    /**
     * The player's place in a chain.
     *
     * @param current highest rank reached, or null
     * @param next    next rank, or null at the top
     */
    public record Progress(Chain chain, Rank current, Rank next) {}

    private static final Map<UnifiedFaction, Chain> CHAINS = Map.of(
            UnifiedFaction.PIRATE, new Chain(Metric.BOUNTY, List.of(
                    rank("worst_generation", 100_000_000L),
                    rank("warlord_of_the_sea", 1_000_000_000L),
                    new Rank("yonko", 3_000_000_000L, true),
                    new Rank("pirate_king", 5_000_000_000L, true),
                    rank("joyboy", 20_000_000_000L),
                    rank("davy_jones", 30_000_000_000L))),
            UnifiedFaction.MARINE, new Chain(Metric.LOYALTY, List.of(
                    rank("seaman_recruit", 0),
                    rank("petty_officer", 10),
                    rank("lieutenant", 20),
                    rank("captain", 30),
                    rank("commander", 40), // Commodore (Void Century id)
                    rank("rear_admiral", 55),
                    rank("vice_admiral", 70),
                    rank("admiral", 85),
                    rank("fleet_admiral", 100))),
            UnifiedFaction.REVOLUTIONARY, new Chain(Metric.LOYALTY, List.of(
                    rank("officer", 10),
                    rank("deputy_commander", 25),
                    rank("army_commander", 40),
                    rank("chief_of_staff", 55),
                    rank("supreme_commander", 70),
                    rank("new_regime_mastermind", 85),
                    rank("new_regime_king", 100))),
            UnifiedFaction.CELESTIAL_DRAGON, new Chain(Metric.LOYALTY, List.of(
                    rank("cp9", 10),
                    rank("cp0", 25),
                    rank("commander_in_chief", 40),
                    rank("gods_knights", 60),
                    rank("gorosei", 80),
                    rank("imu", 100))));

    private FactionRanks() {}

    private static Rank rank(String id, long requirement) {
        return new Rank(id, requirement, false);
    }

    /** The chain of {@code faction}, or null if it has no ranks. */
    public static Chain chain(UnifiedFaction faction) {
        return CHAINS.get(faction);
    }

    /** The player's rank and next rank, or null if the faction has no ranks. */
    public static Progress progress(PlayerStats stats) {
        Chain chain = chain(stats.getFaction());
        if (chain == null) return null;
        double value = chain.metric() == Metric.BOUNTY ? stats.getBounty() : stats.getLoyalty();
        Rank current = null;
        Rank next = null;
        for (Rank rank : chain.ranks()) {
            if (value >= rank.requirement()) {
                current = rank;
            } else {
                next = rank;
                break;
            }
        }
        return new Progress(chain, current, next);
    }
}
