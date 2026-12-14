package com.aknoia.crazypiece.stats.haki;

import java.util.List;

/**
 * Progress of a player in one Haki type, as one of the integrated mods stores it.
 *
 * @param modId    mod the values come from ({@code integration/Mods})
 * @param rank     rank or level in that mod; {@link #NO_RANK} if the mod has none for this type
 * @param exp      current exp
 * @param maxExp   exp of the full bar; 0 if the mod has no exp for this type
 * @param unlocked whether the player has this Haki; meaningful only for {@link HakiType#CONQUEROR}
 * @param steps    next level and advanced techniques, with their requirements
 */
public record HakiProgress(String modId, HakiType type, int rank, float exp, float maxExp, boolean unlocked,
                           List<HakiStep> steps) {
    public static final int NO_RANK = -1;
}
