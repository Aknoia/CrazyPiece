package com.aknoia.crazypiece.stats.haki;

import java.util.Locale;

import com.aknoia.crazypiece.CrazyPiece;

/**
 * The three One Piece Haki types.
 * <p>
 * Display texts live in the lang files: {@link #translationKey()} for the name, plus the
 * {@code .subtitle} and {@code .rank.0}..{@code .rank.4} suffixes for the subtitle and rank names.
 */
public enum HakiType {
    OBSERVATION("OBSERVATION"),
    ARMAMENT("ARMAMENT"),
    CONQUEROR("CONQUEROR");

    /** Highest rank: the ranks go from 0 to 4 (lang keys {@code .rank.0}..{@code .rank.4}). */
    public static final int MAX_RANK = 4;

    /** Key used in the skill JSON files ({@code needed_haki}). */
    public final String key;

    HakiType(String key) {
        this.key = key;
    }

    /** Translation key of the display name, e.g. {@code haki.crazypiece.observation}. */
    public String translationKey() {
        return "haki." + CrazyPiece.MODID + "." + name().toLowerCase(Locale.ROOT);
    }
}
