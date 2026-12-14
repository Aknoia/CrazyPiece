package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRace;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRaceSync;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;

/** Reads the player's faction, race and fighting style for the screens (there is no page of its own anymore). */
public final class CharacterProfilePage {
    private static final String LANG = "gui.crazypiece.character_selection.";
    /** Labels of the three Mine Mine no Mi character categories, by category index. */
    static final String[] CATEGORY_KEYS = {LANG + "faction", LANG + "race", LANG + "style"};

    private CharacterProfilePage() {}

    /** Names of the player's faction, race (Mine Mine no Mi's or Void Century's) and fighting style. */
    public static String[] readProfile(Player player) {
        String[] profile = MineMineNoMiBridge.getProfile(player);
        VoidCenturyRace race = VoidCenturyRaceSync.getShownRace(player);
        if (race != null) profile[1] = I18n.get(race.nameKey());
        return profile;
    }
}
