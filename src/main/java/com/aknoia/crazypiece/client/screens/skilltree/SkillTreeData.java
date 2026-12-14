package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.skilltree.ClientSkillCache;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityStatus;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.SkillTreeClasses;
import com.aknoia.crazypiece.skilltree.UnlockOption;
import net.minecraft.world.entity.player.Player;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Client-side skill tree model used by the skill tree screen: builds one {@link SkillTreeDef}
 * per class from {@link ClientSkillCache}, mirrors the player's training points and node
 * states from Mine Mine no Mi, and handles affordability and unlocking.
 */
public final class SkillTreeData {
    // Keys of SkillTreeDef.resources
    public static final String RES_MARTIAL = "martial";
    public static final String RES_ACCURACY = "accuracy";
    public static final String RES_TECHNOLOGY = "technology";
    public static final String RES_WEAPON_MASTERY = "weapon_mastery";
    public static final String RES_DORIKI = "doriki";
    public static final String RES_SPENT_TP = "spent_tp";
    public static final String RES_TP_LIMIT = "tp_limit";
    /** Training point limit assumed when the player's limit is unknown. */
    public static final int DEFAULT_TP_LIMIT = 20;

    private static final String[] TRAINING_POINT_KEYS = {RES_MARTIAL, RES_ACCURACY, RES_TECHNOLOGY, RES_WEAPON_MASTERY};

    private static final Map<String, SkillTreeDef> TREES = new LinkedHashMap<>();

    private SkillTreeData() {}

    /** All trees, keyed by class key, in declaration order. */
    public static Map<String, SkillTreeDef> trees() {
        return TREES;
    }

    /** Rebuilds one tree per {@link SkillTreeClasses} and fills it with the cached nodes. */
    public static void buildSkillTrees() {
        TREES.clear();

        for (SkillTreeClasses cls : SkillTreeClasses.values()) {
            TREES.put(cls.key, new SkillTreeDef(cls.key, displayTitle(cls.key)));
        }

        for (SkillNode node : ClientSkillCache.getNodes().values()) {
            SkillTreeDef tree = TREES.get(node.category.key);
            if (tree != null) {
                tree.nodes.add(node);
            }
        }
    }

    /** Tab/title text of a class key: {@code TWIN_BARREL} -> {@code Twin Barrel}. */
    private static String displayTitle(String classKey) {
        StringBuilder sb = new StringBuilder();
        for (String word : classKey.toLowerCase(Locale.ROOT).split("_")) {
            if (word.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(word.substring(0, 1).toUpperCase(Locale.ROOT)).append(word.substring(1));
        }
        return sb.toString();
    }

    /**
     * The tree key matching {@code key} ignoring case and underscores ({@code blackleg} ->
     * {@code BLACKLEG}, {@code twin_barrel} -> {@code TWIN_BARREL}), or null.
     */
    public static String findTreeKey(String key) {
        if (key == null || key.isBlank()) return null;
        String wanted = key.replace("_", "");
        for (String treeKey : TREES.keySet()) {
            if (treeKey.replace("_", "").equalsIgnoreCase(wanted)) return treeKey;
        }
        return null;
    }

    /**
     * Key of {@link SkillTreeDef#resources} for a point cost key: unlock options use
     * {@code PointType} keys ({@code MARTIAL}, {@code WEAPON_MASTERY}), resources the lower-case
     * {@code RES_*} keys.
     */
    public static String resourceKey(String costKey) {
        return costKey == null ? "" : costKey.toLowerCase(Locale.ROOT);
    }

    /**
     * Re-reads the training points and Doriki of the player into {@code tree}. This is the only
     * place the resources are read from Mine Mine no Mi, so the screen and the sync agree.
     */
    public static void refreshResources(SkillTreeDef tree, Player player) {
        if (player == null || tree == null) return;

        for (String key : TRAINING_POINT_KEYS) {
            int value = MineMineNoMiBridge.getTrainingPoints(
                    player, MineMineNoMiBridge.toTrainingPointEnumName(key));
            tree.resources.put(key, value);
        }
        tree.resources.put(RES_DORIKI, (int) Math.round(MineMineNoMiBridge.getDoriki(player)));
    }

    /**
     * Copies the player's resources into every tree and links each node to its live Mine Mine
     * no Mi node, taking the unlock state from it.
     *
     * @return the key of the player's primary tree, or null if none
     */
    public static String syncWithPlayer(Player player) {
        if (player == null || !MineMineNoMiBridge.isLoaded()) return null;

        // MMNM returns lower-case keys ("brawler"), the trees use the SkillTreeClasses keys ("BRAWLER")
        String primaryKey = findTreeKey(MineMineNoMiBridge.getPrimaryTreeKey(player));

        int spent = MineMineNoMiBridge.getSpentTrainingPoints(player);
        int limit = MineMineNoMiBridge.getTrainingPointsLimit(player);

        for (SkillTreeDef tree : TREES.values()) {
            refreshResources(tree, player);
            tree.resources.put(RES_SPENT_TP, spent);
            tree.resources.put(RES_TP_LIMIT, limit);

            for (SkillNode node : tree.nodes) {
                Object live = MineMineNoMiBridge.findLiveNode(player, node.id);
                if (live == null) live = MineMineNoMiBridge.findLiveNode(player, node.name);
                node.liveNode = live;
                readLiveStatus(node, player);
            }
        }
        return primaryKey;
    }

    /** The state Mine Mine no Mi gives to the node, if it is linked to one of its nodes. */
    private static void readLiveStatus(SkillNode node, Player player) {
        if (node.liveNode == null) return;
        if (MineMineNoMiBridge.nodeUnlocked(node.liveNode, player)) {
            node.status = AbilityStatus.UNLOCKED;
        } else if (MineMineNoMiBridge.nodeUnlockable(node.liveNode, player)) {
            node.status = AbilityStatus.AVAILABLE;
        } else {
            node.status = AbilityStatus.LOCKED;
        }
    }

    /**
     * Shows the first node of the primary tree as unlocked if none of its nodes is, so the tree has
     * a starting point. Only for a node without a Mine Mine no Mi node: for the others MMNM's state
     * is the one shown, never a local guess.
     */
    public static void ensureStartNodeUnlocked(String primaryKey) {
        if (primaryKey == null) return;
        SkillTreeDef primaryTree = TREES.get(primaryKey);
        if (primaryTree == null) return;
        boolean primaryHasUnlocked = primaryTree.nodes.stream()
                .anyMatch(n -> n.status == AbilityStatus.UNLOCKED);
        if (!primaryHasUnlocked && !primaryTree.nodes.isEmpty() && primaryTree.nodes.get(0).liveNode == null) {
            primaryTree.nodes.get(0).status = AbilityStatus.UNLOCKED;
        }
    }

    public static void updateAllAvailability() {
        for (SkillTreeDef tree : TREES.values()) {
            updateAvailability(tree);
        }
    }

    /**
     * Marks every non-unlocked node AVAILABLE if all its prerequisites are unlocked, else LOCKED. The
     * nodes linked to a Mine Mine no Mi node keep the state MMNM gives ({@link #syncWithPlayer}).
     */
    public static void updateAvailability(SkillTreeDef tree) {
        if (tree == null) return;
        for (SkillNode node : tree.nodes) {
            if (node.status == AbilityStatus.UNLOCKED || node.liveNode != null) continue;
            if (node.prereqs.isEmpty()) {
                node.status = AbilityStatus.AVAILABLE;
            } else {
                boolean allPrereqsDone = node.prereqs.stream().allMatch(pid -> {
                    SkillNode parent = tree.findNode(pid);
                    return parent != null && parent.status == AbilityStatus.UNLOCKED;
                });
                node.status = allPrereqsDone ? AbilityStatus.AVAILABLE : AbilityStatus.LOCKED;
            }
        }
    }

    public static int spentTp(SkillTreeDef tree) {
        return tree.resources.getOrDefault(RES_SPENT_TP, 0);
    }

    public static int tpLimit(SkillTreeDef tree) {
        return tree.resources.getOrDefault(RES_TP_LIMIT, DEFAULT_TP_LIMIT);
    }

    /** Whether the player meets one unlock option of the node and stays within the TP limit. */
    public static boolean canAfford(SkillNode node, SkillTreeDef tree, Player player) {
        int spent = spentTp(tree);
        int limit = tpLimit(tree);

        if (!node.options.isEmpty() && player != null) {
            for (UnlockOption opt : node.options) {
                if (!MineMineNoMiBridge.isUnlockOptionSatisfied(player, opt)) continue;
                int totalCost = opt.costs.values().stream().mapToInt(Integer::intValue).sum();
                if (limit <= 0 || (spent + totalCost) <= limit) {
                    return true;
                }
            }
            return false;
        }

        // Fallback for legacy nodes without unlock options
        if (node.minDoriki > 0 && tree.resources.getOrDefault(RES_DORIKI, 0) < node.minDoriki) {
            return false;
        }
        int totalCost = 0;
        for (Map.Entry<String, Integer> cost : node.costs.entrySet()) {
            int needed = cost.getValue();
            totalCost += needed;
            if (tree.resources.getOrDefault(resourceKey(cost.getKey()), 0) < needed) return false;
        }
        return limit <= 0 || (spent + totalCost) <= limit;
    }

    /**
     * Asks Mine Mine no Mi to unlock the node. Nothing changes locally: the node becomes
     * UNLOCKED only when the server confirms (see {@link #checkPendingUnlock}).
     *
     * @return true if the request was sent. Nodes without a matching MMNM node cannot be
     *         confirmed by the server, so they cannot be unlocked.
     */
    public static boolean requestUnlock(SkillNode node, SkillTreeDef current, Player player) {
        if (node == null || current == null || player == null || node.liveNode == null
                || node.status != AbilityStatus.AVAILABLE || !canAfford(node, current, player)) {
            return false;
        }
        return MineMineNoMiBridge.unlockNode(player, node.liveNode);
    }

    /**
     * Called every client tick while an unlock request is pending. MMNM answers a successful
     * unlock with {@code SUnlockAbilityNodePacket}, which unlocks the live node on the client;
     * a refused request gets no answer, so the wait ends after {@code ticksLeft} ticks.
     *
     * @return true if the node has just been confirmed as unlocked
     */
    public static boolean checkPendingUnlock(SkillNode node, Player player) {
        if (node == null || node.liveNode == null || player == null) return false;
        if (!MineMineNoMiBridge.nodeUnlocked(node.liveNode, player)) return false;

        node.status = AbilityStatus.UNLOCKED;
        int spent = MineMineNoMiBridge.getSpentTrainingPoints(player);
        for (SkillTreeDef tree : TREES.values()) {
            refreshResources(tree, player);
            tree.resources.put(RES_SPENT_TP, spent);
            // The unlock can make other MMNM nodes unlockable
            for (SkillNode other : tree.nodes) readLiveStatus(other, player);
        }
        updateAllAvailability();
        return true;
    }
}
