package com.aknoia.crazypiece.skilltree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityEffect;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityStatus;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.SkillTreeClasses;

/**
 * One skill-tree node, parsed from a skill JSON by {@link SkillNodeReloadListener#parseNode}.
 * {@link #costs} and {@link #minDoriki} mirror the first {@link UnlockOption} (legacy fields
 * still read by the skill-tree screen).
 */
public class SkillNode {
    public final String id;
    public final String name;
    public final String icon;
    public final String fallback;

    public final float x;
    public final float y;

    /** Point costs of the first unlock option. */
    public final Map<String, Integer> costs = new LinkedHashMap<>();
    /** Minimum Doriki of the first unlock option. */
    public int minDoriki;
    public final String desc;

    public AbilityStatus status;
    public final SkillTreeClasses category;
    public final AbilityEffect effect;
    public final List<StatEntry> stats = new ArrayList<>();
    public final List<String> prereqs = new ArrayList<>();
    public final List<UnlockOption> options = new ArrayList<>();

    /** Client-side handle to the matching Mine Mine no Mi node, if any (set by the screen). */
    public Object liveNode;

    public SkillNode(String id, String name, String icon, String fallback, float x, float y,
                     AbilityStatus status, SkillTreeClasses category, String desc, AbilityEffect effect) {
        this.id = id;
        this.name = name;
        this.icon = icon;
        this.fallback = fallback;
        this.x = x;
        this.y = y;
        this.status = status;
        this.category = category;
        this.desc = desc;
        this.effect = effect;
    }

    /**
     * No-op. It used to precompute a prerequisite text list that nothing read; kept only because
     * {@code ClientSkillCache} still calls it.
     */
    public void rebuildPrerequisites() {
        // Intentionally empty
    }
}
