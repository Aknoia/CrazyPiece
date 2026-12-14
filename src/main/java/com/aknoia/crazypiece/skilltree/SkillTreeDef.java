package com.aknoia.crazypiece.skilltree;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * One skill-tree tab (one per {@link SkillTreeEnums.SkillTreeClasses}): its nodes and the
 * player's resources (points, Doriki) shown on it. Built client-side by the skill-tree screen.
 */
public class SkillTreeDef {
    public final String id;
    public final String title;
    public final String tabLabel;
    public final Map<String, Integer> resources = new LinkedHashMap<>();
    public final List<SkillNode> nodes = new ArrayList<>();

    public SkillTreeDef(String id, String title) {
        this.id = id;
        this.title = title;
        this.tabLabel = title;
    }

    public SkillNode findNode(String nodeId) {
        for (SkillNode n : nodes) if (n.id.equals(nodeId)) return n;
        return null;
    }
}
