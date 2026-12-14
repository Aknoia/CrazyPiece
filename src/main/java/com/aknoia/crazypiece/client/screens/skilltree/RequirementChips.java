package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.ClientNumberFormat;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.PointType;
import com.aknoia.crazypiece.skilltree.UnlockOption;
import com.aknoia.crazypiece.stats.haki.HakiHelper;
import com.aknoia.crazypiece.stats.haki.HakiType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * Turns the unlock options of a skill node into requirement "chips" (one per requirement,
 * options separated by an "OR" label), each marked as met or missing for the local player.
 */
public final class RequirementChips {
    private static final String LANG = "gui.crazypiece.skill_tree.requirement.";

    public enum State { OK, MISSING, LABEL }

    /** One requirement; {@code newRow} forces the chip onto a new line. */
    public record Chip(String text, State state, boolean newRow) {}

    private RequirementChips() {}

    public static List<Chip> build(SkillNode node, Player player, boolean unlocked) {
        List<Chip> out = new ArrayList<>();

        for (UnlockOption opt : node.options) {
            List<Chip> parts = new ArrayList<>();

            for (Map.Entry<String, Integer> c : opt.costs.entrySet()) {
                PointType pt = pointTypeByKey(c.getKey());
                boolean ok = pt != null && partOk(player, null, null, 0, null, Map.of(pt, c.getValue()));
                parts.add(chip(c.getValue() + " " + prettyName(c.getKey()), ok, unlocked));
            }
            if (opt.neededClass != null) {
                parts.add(chip(I18n.get(LANG + "class", prettyName(opt.neededClass)),
                        partOk(player, opt.neededClass, null, 0, null, null), unlocked));
            }
            if (opt.neededRace != null) {
                parts.add(chip(I18n.get(LANG + "race", prettyName(opt.neededRace)),
                        partOk(player, null, opt.neededRace, 0, null, null), unlocked));
            }
            if (opt.minDoriki > 0) {
                parts.add(chip(I18n.get(LANG + "doriki", ClientNumberFormat.grouped(opt.minDoriki)),
                        partOk(player, null, null, opt.minDoriki, null, null), unlocked));
            }
            for (HakiType h : opt.neededHaki) {
                parts.add(chip(I18n.get(LANG + "haki", prettyName(h.key)),
                        player != null && HakiHelper.hasHaki(player, h), unlocked));
            }

            for (String ability : opt.neededAbilities) {
                parts.add(chip(I18n.get(LANG + "ability", MineMineNoMiBridge.abilityName(ability)),
                        MineMineNoMiBridge.hasOrCanUnlockAbility(player, ability), unlocked));
            }

            if (parts.isEmpty()) continue;
            if (!out.isEmpty()) out.add(new Chip(I18n.get(LANG + "or"), State.LABEL, true));
            out.addAll(parts);
        }
        return out;
    }

    private static Chip chip(String text, boolean ok, boolean unlocked) {
        return new Chip(text, (unlocked || ok) ? State.OK : State.MISSING, false);
    }

    /** Checks a single requirement by wrapping it in a one-requirement option. */
    private static boolean partOk(Player p, String cls, String race, int doriki,
                                  Set<HakiType> haki, Map<PointType, Integer> costs) {
        if (p == null) return false;
        return MineMineNoMiBridge.isUnlockOptionSatisfied(p,
                new UnlockOption(cls, race, doriki, haki, null, costs));
    }

    private static PointType pointTypeByKey(String key) {
        for (PointType t : PointType.values()) {
            if (t.key.equalsIgnoreCase(key)) return t;
        }
        return null;
    }

    /** "NAIBU_NAKAI" -> "Naibu Nakai", "BRAWLER" -> "Brawler". */
    private static String prettyName(String raw) {
        StringBuilder sb = new StringBuilder();
        for (String w : raw.toLowerCase(Locale.ROOT).split("[_\\s]+")) {
            if (w.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1));
        }
        return sb.toString();
    }
}
