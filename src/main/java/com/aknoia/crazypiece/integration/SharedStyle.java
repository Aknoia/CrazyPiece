package com.aknoia.crazypiece.integration;

import java.util.List;
import java.util.stream.Stream;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;

/**
 * The fighting styles that exist in more than one mod, with the id each mod gives them. Choosing one
 * in the character selection sets it in all of them. No class of the other mods is used here.
 */
public enum SharedStyle {
    FIGHTER(Mods.MINE_MINE_NO_MI + ":brawler", "Fighter", "fighter"),
    SWORDSMAN(Mods.MINE_MINE_NO_MI + ":swordsman", "Swordsman", "swordsman"),
    SNIPER(Mods.MINE_MINE_NO_MI + ":sniper", "Sniper", "sniper"),
    DOCTOR(Mods.MINE_MINE_NO_MI + ":doctor", "Medic", null),
    /** Only True Prime Piece has it: we add it to Mine Mine no Mi's registry. */
    MUSICIAN(CrazyPiece.MODID + ":musician", "Musician", null);

    private final String mmnmId;
    private final String tppRole;
    @Nullable
    private final String voidCenturyId;

    SharedStyle(String mmnmId, String tppRole, @Nullable String voidCenturyId) {
        this.mmnmId = mmnmId;
        this.tppRole = tppRole;
        this.voidCenturyId = voidCenturyId;
    }

    /** Value of True Prime Piece's {@code role} variable. */
    public String tppRole() {
        return tppRole;
    }

    /** Void Century's style id, or null if neither Void Century nor MinePiece has this style. */
    @Nullable
    public String voidCenturyId() {
        return voidCenturyId;
    }

    /** The installed mods, besides Mine Mine no Mi, that get this style too. */
    public List<String> linkedMods() {
        Stream<String> mods = voidCenturyId == null
                ? Stream.of(Mods.TRUE_PRIME_PIECE)
                : Stream.of(Mods.MINE_PIECE, Mods.VOID_CENTURY, Mods.TRUE_PRIME_PIECE);
        return mods.filter(Mods::isLoaded).toList();
    }

    /** The style with this registry id in Mine Mine no Mi, or null if only that mod has it. */
    @Nullable
    public static SharedStyle fromMmnmId(String id) {
        for (SharedStyle style : values()) {
            if (style.mmnmId.equals(id)) return style;
        }
        return null;
    }
}