package com.aknoia.crazypiece.integration.tpp;

import java.util.List;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.SharedStyle;

import net.minecraft.resources.ResourceLocation;

/**
 * The bonuses True Prime Piece lists for each class in its own class screen: the icon and the text
 * of each one, read from True Prime Piece's textures and language file (nothing is copied). No class
 * of True Prime Piece is used, but the resources exist only when it is installed.
 */
public final class TppClassPerks {
    /** One bonus: {@code icon} is {@code textureHeight} tall and its first 16x16 (or 15x15) square is drawn. */
    public record Perk(ResourceLocation icon, int size, int textureHeight, String textKey) {}

    private static final String SLOT_1 = "tooltip_combat_healing_unlocks_sooner_an";
    private static final String SLOT_2 = "tooltip_bleed_immunity";
    private static final String SLOT_3 = "tooltip_ability_to_craft_unique_medicina";
    private static final String STARTS_WITH = "tooltip_starts_with_regen_potions_x2";

    private TppClassPerks() {}

    public static List<Perk> of(SharedStyle style) {
        return switch (style) {
            case FIGHTER -> List.of(perk("rangeupgrade1", "fighter", SLOT_1), perk("heavyspeedupgrade", "fighter", SLOT_2),
                    perk("burstupgrade", "fighter", SLOT_3),
                    perk("strengthupgrade", "fighter", "tooltip_can_unlock_brawler_style_early"), bag("fighter"));
            case SWORDSMAN -> List.of(perk("swingspeedupgrade", "swordsman", SLOT_1), perk("swordupgrade", "swordsman", SLOT_2),
                    perk("tssupgrade", "swordsman", SLOT_3), bag("swordsman"));
            case SNIPER -> List.of(perk("gunupgrade", "sniper", SLOT_1), perk("luckyshotupgrade", "sniper", SLOT_2),
                    perk("ammoupgrade", "sniper", SLOT_3),
                    perk("sniperupgrade", "sniper", "tooltip_can_unlock_brawler_style_early"), bag("sniper"));
            case DOCTOR -> List.of(perk("combatregenupgrade", "medic", SLOT_1), perk("bleedresupgrade", "medic", SLOT_2),
                    perk("regenupgrade", "medic", SLOT_3),
                    perk("opeupgrade", "medic", "tooltip_unique_medic_moveset_for_ope_ope"), bag("medic"));
            case MUSICIAN -> List.of(perk("gunupgrade", "music", SLOT_1), perk("luckyshotupgrade", "music", SLOT_2),
                    perk("music3", "music", "tooltip_using_music_near_civillians_and"), bag("music"));
        };
    }

    private static Perk perk(String button, String screen, String tooltip) {
        return new Perk(texture("screens/atlas/imagebutton_" + button), 16, 32, key(screen, tooltip));
    }

    private static Perk bag(String screen) {
        return new Perk(texture("screens/bagicon"), 15, 15, key(screen, STARTS_WITH));
    }

    private static ResourceLocation texture(String path) {
        return ResourceLocation.fromNamespaceAndPath(Mods.TRUE_PRIME_PIECE, "textures/" + path + ".png");
    }

    private static String key(String screen, String tooltip) {
        return "gui." + Mods.TRUE_PRIME_PIECE + "." + screen + "classgui." + tooltip;
    }
}