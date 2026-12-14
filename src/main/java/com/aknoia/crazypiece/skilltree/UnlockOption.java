package com.aknoia.crazypiece.skilltree;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

import com.aknoia.crazypiece.skilltree.SkillTreeEnums.PointType;
import com.aknoia.crazypiece.stats.haki.HakiType;

/**
 * One alternative way to unlock a skill node: required class/race, minimum Doriki, required
 * Haki, required Mine Mine no Mi abilities (ids) and up to two point costs (keyed by {@link PointType#key}). Blank strings become null.
 */
public class UnlockOption {
    /** Max number of different point types per option. */
    private static final int MAX_POINT_TYPES = 2;

    public final Map<String, Integer> costs = new LinkedHashMap<>();
    public final Set<HakiType> neededHaki = EnumSet.noneOf(HakiType.class);
    public final Set<String> neededAbilities = new LinkedHashSet<>();
    public final String neededClass;
    public final String neededRace;
    public final int minDoriki;

    public UnlockOption(String neededClass, String neededRace, int minDoriki,
                        Set<HakiType> neededHaki, Set<String> neededAbilities,
                        Map<PointType, Integer> pointCosts) {
        this.neededClass = (neededClass != null && !neededClass.isBlank()) ? neededClass : null;
        this.neededRace = (neededRace != null && !neededRace.isBlank()) ? neededRace : null;
        this.minDoriki = Math.max(0, minDoriki);
        if (neededHaki != null) {
            this.neededHaki.addAll(neededHaki);
        }
        if (neededAbilities != null) {
            this.neededAbilities.addAll(neededAbilities);
        }
        if (pointCosts != null) {
            if (pointCosts.size() > MAX_POINT_TYPES) {
                throw new IllegalArgumentException("Each option can have at most " + MAX_POINT_TYPES + " point types");
            }
            for (Map.Entry<PointType, Integer> entry : pointCosts.entrySet()) {
                PointType type = entry.getKey();
                Integer amount = entry.getValue();
                if (type != null && amount != null && amount > 0) {
                    this.costs.put(type.key, amount);
                }
            }
        }
    }
}
