package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import net.minecraft.client.gui.Font;
import net.minecraft.util.FormattedCharSequence;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mutable UI state of {@link com.aknoia.crazypiece.client.screens.SkillTreeScreen}, shared by
 * all of its page renderers so that each value lives in exactly one place. Also computes the
 * panel geometry, which depends on the current page and on the window size.
 */
public class SkillTreeState {
    // Preferred panel sizes per page
    private static final int CHOICES_WIDTH = 700;
    private static final int CHOICES_HEIGHT = 376;
    private static final int TREE_WIDTH = 1180;
    private static final int TREE_HEIGHT = 640;
    private static final int MIN_PANEL_WIDTH = 280;
    private static final int MIN_PANEL_HEIGHT = 190;
    private static final int SCREEN_MARGIN_X = 16;
    private static final int SCREEN_MARGIN_Y = 32;
    private static final int MIN_TOP = 6;

    // Screen
    public ScreenPage page = ScreenPage.CHOICES;
    public Font font;
    public int screenWidth;
    public int screenHeight;
    /** Tooltip to draw on top of everything this frame, or null. */
    public List<FormattedCharSequence> hoveredTooltip;

    // Character selection
    public int selectedCategory;
    public int selectedExtra = -1;
    public int optionPage;
    public final int[] selected = new int[]{-1, -1, -1};
    @SuppressWarnings("unchecked")
    public final List<Object>[] choices = new List[]{List.of(), List.of(), List.of()};

    // Skill tree (keys are SkillTreeClasses keys; chosen by SkillTreePage.init)
    public String primaryTreeKey = null;
    public String activeTreeKey = null;
    public final Set<String> selectedTrees = new LinkedHashSet<>();
    public String selectedNodeId = null;
    public boolean allTreesPopupOpen = false;
    public int tabScrollOffset = 0;
    public int lastTabsVisibleWidth = 300;
    /** Node whose unlock request is waiting for the server, or null. */
    public SkillNode pendingUnlockNode = null;
    /** Ticks left before giving up on {@link #pendingUnlockNode} (the server does not answer refusals). */
    public int pendingUnlockTicks = 0;

    // Tree canvas viewport
    public float treeZoom = 1.0f;
    public float treePanX = 0.0f;
    public float treePanY = 0.0f;
    public boolean draggingTree = false;
    public double dragMouseX;
    public double dragMouseY;
    public float dragPanX;
    public float dragPanY;
    public int canvasX;
    public int canvasY;
    public int canvasWidth;
    public int canvasHeight;

    public int panelWidth() {
        int preferred = page == ScreenPage.TREE ? TREE_WIDTH : CHOICES_WIDTH;
        return Math.min(preferred, Math.max(MIN_PANEL_WIDTH, screenWidth - SCREEN_MARGIN_X));
    }

    public int panelHeight() {
        int preferred = page == ScreenPage.TREE ? TREE_HEIGHT : CHOICES_HEIGHT;
        return Math.min(preferred, Math.max(MIN_PANEL_HEIGHT, screenHeight - SCREEN_MARGIN_Y));
    }

    public boolean isUnlockPending() {
        return pendingUnlockNode != null;
    }

    public int left() {
        return (screenWidth - panelWidth()) / 2;
    }

    public int top() {
        return Math.max(MIN_TOP, (screenHeight - panelHeight()) / 2);
    }

    /** Whether the point is inside the tree canvas (edges included). */
    public boolean canvasContains(double mouseX, double mouseY) {
        return mouseX >= canvasX && mouseX <= canvasX + canvasWidth
                && mouseY >= canvasY && mouseY <= canvasY + canvasHeight;
    }

    /** The tree shown in the canvas: the active one, else the primary one, else the first one. */
    public SkillTreeDef currentTree() {
        Map<String, SkillTreeDef> trees = SkillTreeData.trees();
        if (activeTreeKey != null && trees.containsKey(activeTreeKey)) {
            return trees.get(activeTreeKey);
        }
        if (primaryTreeKey != null && trees.containsKey(primaryTreeKey)) {
            return trees.get(primaryTreeKey);
        }
        return trees.isEmpty() ? null : trees.values().iterator().next();
    }

    /** Makes {@code key} the only selected tree and selects its first node. */
    public void selectTree(String key) {
        selectedTrees.clear();
        selectedTrees.add(key);
        activeTreeKey = key;
        SkillTreeDef tree = SkillTreeData.trees().get(key);
        selectedNodeId = (tree != null && !tree.nodes.isEmpty()) ? tree.nodes.get(0).id : null;
    }
}
