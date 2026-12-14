package com.aknoia.crazypiece.faction;

import java.util.Locale;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;

/**
 * The factions shared by the integrated mods (see {@code docs/analisi_fazioni.md}, "Tabella di
 * verità"). Each one maps to a Mine Mine no Mi faction, a HakMinePiece {@code organization} value,
 * a Void Century organization and a set of MinePiece entity tags (see {@code MinePieceFactionSync}).
 * <p>
 * {@link #NONE} means "not chosen / not managed": nothing is written to the other mods.
 */
public enum UnifiedFaction {
    NONE("", -1, -1),
    PIRATE("pirate", 0, 0),
    MARINE("marine", 1, 1),
    REVOLUTIONARY("revolutionary_army", 2, 2),
    /** Exists only in Mine Mine no Mi: HakMinePiece and Void Century have no value for it. */
    BOUNTY_HUNTER("bounty_hunter", -1, -1),
    /**
     * Void Century's Celestial Dragons (World Government). Exists only with Void Century, which also
     * writes 3 into HakMinePiece's {@code organization}; in Mine Mine no Mi it is the World Government.
     */
    CELESTIAL_DRAGON("world_government", 3, 3);

    private final String mmnmPath;
    private final int hmpOrganization;
    private final int vcOrganization;

    UnifiedFaction(String mmnmPath, int hmpOrganization, int vcOrganization) {
        this.mmnmPath = mmnmPath;
        this.hmpOrganization = hmpOrganization;
        this.vcOrganization = vcOrganization;
    }

    /** Stable id used in NBT and packets, e.g. {@code pirate}; {@code ""} for {@link #NONE}. */
    public String id() {
        return this == NONE ? "" : name().toLowerCase(Locale.ROOT);
    }

    /** Mine Mine no Mi registry id, e.g. {@code mineminenomi:marine}; {@code ""} for {@link #NONE}. */
    public String mmnmId() {
        return mmnmPath.isEmpty() ? "" : Mods.MINE_MINE_NO_MI + ":" + mmnmPath;
    }

    /** HakMinePiece {@code organization} value, or -1 if HakMinePiece has none for this faction. */
    public int hmpOrganization() {
        return hmpOrganization;
    }

    /** Void Century organization value, or -1 if Void Century has none for this faction. */
    public int vcOrganization() {
        return vcOrganization;
    }

    /** Translation key of the display name, e.g. {@code gui.crazypiece.faction.name.pirate}. */
    public String translationKey() {
        return "gui." + CrazyPiece.MODID + ".faction.name." + (this == NONE ? "none" : id());
    }

    /** Whether at least one installed mod knows this faction (so choosing it has an effect). */
    public boolean isAvailable() {
        return switch (this) {
            case NONE -> false;
            case BOUNTY_HUNTER -> Mods.isLoaded(Mods.MINE_MINE_NO_MI);
            case CELESTIAL_DRAGON -> Mods.isLoaded(Mods.VOID_CENTURY);
            default -> Mods.isLoaded(Mods.MINE_MINE_NO_MI) || Mods.isLoaded(Mods.HAK_MINE_PIECE)
                    || Mods.isLoaded(Mods.MINE_PIECE) || Mods.isLoaded(Mods.VOID_CENTURY);
        };
    }

    /** The faction with the given {@link #id()}, or {@link #NONE}. */
    public static UnifiedFaction fromId(String id) {
        for (UnifiedFaction f : values()) {
            if (f != NONE && f.id().equals(id)) return f;
        }
        return NONE;
    }

    /**
     * The faction matching a Mine Mine no Mi registry id, or {@link #NONE} for an empty id and for
     * the MMNM-only factions that cannot be chosen here (civilian, bandit, and world government
     * without Void Century).
     */
    public static UnifiedFaction fromMmnmId(String mmnmId) {
        for (UnifiedFaction f : values()) {
            if (f != NONE && f.mmnmId().equals(mmnmId) && f.isKnownToSync()) return f;
        }
        return NONE;
    }

    /** The faction matching a HakMinePiece {@code organization} value, or {@link #NONE}. */
    public static UnifiedFaction fromHmpOrganization(double organization) {
        for (UnifiedFaction f : values()) {
            if (f.hmpOrganization >= 0 && f.hmpOrganization == organization && f.isKnownToSync()) return f;
        }
        return NONE;
    }

    /** The faction matching a Void Century organization value, or {@link #NONE}. */
    public static UnifiedFaction fromVcOrganization(double organization) {
        for (UnifiedFaction f : values()) {
            if (f.vcOrganization >= 0 && f.vcOrganization == organization) return f;
        }
        return NONE;
    }

    /** {@link #CELESTIAL_DRAGON} is adopted from the other mods only when Void Century is installed. */
    private boolean isKnownToSync() {
        return this != CELESTIAL_DRAGON || Mods.isLoaded(Mods.VOID_CENTURY);
    }
}
