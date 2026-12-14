package com.aknoia.crazypiece.stats;

/**
 * Bounty cap per quest chapter, taken from Luffy's bounty at the end of each manga arc. A chapter
 * counts as reached when the final boss of the previous chapter is beaten (FTB Quests reward
 * {@code /onepiecemod bounty chapter <n>}). Bounty gained above the cap is kept aside and paid
 * out when a chapter with a higher cap is reached.
 */
public final class BountyCaps {
    public static final int FIRST_CHAPTER = 1;
    public static final int LAST_CHAPTER = 19;

    private static final long M = 1_000_000L;
    private static final long B = 1_000_000_000L;

    private BountyCaps() {}

    /** The highest bounty a player who reached {@code chapter} can have. */
    public static long capFor(int chapter) {
        if (chapter <= 3) return 30 * M;    // Romance Dawn, East Blue, entering the Grand Line
        if (chapter <= 5) return 100 * M;   // Alabasta, Skypiea
        if (chapter <= 8) return 300 * M;   // Water Seven, Thriller Bark, Sabaody
        if (chapter <= 11) return 400 * M;  // Impel Down, Marineford, Fish-Man Island and Punk Hazard
        if (chapter <= 12) return 500 * M;  // Dressrosa
        if (chapter <= 14) return 1_500 * M; // Whole Cake, Wano acts 1-2
        if (chapter <= 18) return 3 * B;    // Onigashima, Egghead, Elbaph, God Valley
        return Long.MAX_VALUE;              // final saga: no cap
    }
}
