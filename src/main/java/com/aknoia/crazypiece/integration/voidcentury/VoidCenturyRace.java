package com.aknoia.crazypiece.integration.voidcentury;

import java.util.Locale;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.resources.ResourceLocation;

/**
 * The Void Century races offered by our race selection, next to the Mine Mine no Mi ones. Mine
 * Mine no Mi does not have them, so there the player is a human. No Void Century class is used.
 */
public enum VoidCenturyRace {
    GIANT,
    SKYPIEAN,
    BUCCANEER;

    /** Void Century's id of its default race, the one without techniques and passives. */
    public static final String HUMAN_ID = "human";

    private final ResourceLocation icon = ResourceLocation.fromNamespaceAndPath(CrazyPiece.MODID,
            "textures/races/race_" + id() + ".png");

    /** Void Century's id: the value it saves and the last argument of its race command. */
    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** Our own texture: Void Century has no race icons. */
    public ResourceLocation icon() {
        return icon;
    }

    public String nameKey() {
        return "gui.crazypiece.character_selection.race." + id();
    }

    /** Text with one bonus per line. The values come from Void Century's code (6.5-fix). */
    public String bonusesKey() {
        return nameKey() + ".bonuses";
    }

    /** Text with one technique per line. */
    public String techniquesKey() {
        return nameKey() + ".techniques";
    }

    /** The race with this Void Century id, or null if our selection does not offer it. */
    @Nullable
    public static VoidCenturyRace fromId(String id) {
        for (VoidCenturyRace race : values()) {
            if (race.id().equals(id)) return race;
        }
        return null;
    }
}
