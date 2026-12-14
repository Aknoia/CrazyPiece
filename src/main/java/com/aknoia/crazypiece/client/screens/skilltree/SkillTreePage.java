package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.ClientNumberFormat;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.gui.UiSounds;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.List;

/**
 * The skill tree page: top bar with the player's training points, the tree toolbar, the
 * pannable canvas and the node inspector. Lays them out and routes mouse input to them.
 */
public class SkillTreePage {
    private static final String LANG = "gui.crazypiece.skill_tree.";

    private static final int TOPBAR_H = 50;
    private static final int DIVIDER_OFFSET = 135;
    private static final int POINTS_BOX_W = 400;
    private static final int POINTS_BOX_H = 40;
    private static final int CONTENT_MARGIN = 10;
    private static final int BOTTOM_RESERVE = 26;
    private static final int TOOLBAR_H = 26;
    private static final float INSPECTOR_WIDTH_RATIO = 0.26f;
    private static final int MIN_INSPECTOR_W = 220;
    private static final int MAX_INSPECTOR_W = 290;
    private static final int WHEEL_TAB_SCROLL = 40;

    private static final int TOPBAR_DIVIDER = 0xFF40474A;
    private static final int POINTS_TEXT_SECONDARY = 0xFF8BA9B2;

    private final SkillTreeState state;
    private final TreeCanvas canvas;
    private final TreeToolbar toolbar;
    private final NodeInspector inspector;

    public SkillTreePage(SkillTreeState state) {
        this.state = state;
        this.canvas = new TreeCanvas(state);
        this.toolbar = new TreeToolbar(state, canvas);
        this.inspector = new NodeInspector(state);
    }

    /** Syncs the trees with the player and picks the initial tree, node and viewport. */
    public void init() {
        state.primaryTreeKey = SkillTreeData.syncWithPlayer(Minecraft.getInstance().player);
        SkillTreeData.ensureStartNodeUnlocked(state.primaryTreeKey);
        SkillTreeData.updateAllAvailability();

        if (state.selectedTrees.isEmpty()) {
            if (state.primaryTreeKey != null) {
                state.activeTreeKey = state.primaryTreeKey;
                state.selectedTrees.add(state.primaryTreeKey);
            } else if (!SkillTreeData.trees().isEmpty()) {
                // No class yet: show the first tree
                state.activeTreeKey = SkillTreeData.trees().keySet().iterator().next();
                state.selectedTrees.add(state.activeTreeKey);
            }
        }

        SkillTreeDef current = state.currentTree();
        if (current != null && (state.selectedNodeId == null || current.findNode(state.selectedNodeId) == null)) {
            state.selectedNodeId = current.nodes.isEmpty() ? null : current.nodes.get(0).id;
        }

        canvas.resetView();
        toolbar.scrollToTree(state.activeTreeKey);
    }

    /** Called every client tick while the screen is open. */
    public void tick(Player player) {
        inspector.tickPendingUnlock(player);
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        SkillTreeDef current = state.currentTree();
        if (current == null) return;

        GuiDraw.drawFrame(g, x, y, w, h);
        int brandTextX = GuiDraw.drawBrandHeader(g, state.font, x, y, w, TOPBAR_H,
                Component.translatable(LANG + "header"), Component.translatable(LANG + "subheader"));

        int divX = brandTextX + DIVIDER_OFFSET;
        g.fill(divX, y + 10, divX + 1, y + TOPBAR_H - 10, TOPBAR_DIVIDER);

        renderPointsBadge(g, current, x, y, w);

        // Layout
        int contentY = y + TOPBAR_H + 8;
        int layoutH = y + h - BOTTOM_RESERVE - contentY;

        int inspectorW = Math.min(MAX_INSPECTOR_W, Math.max(MIN_INSPECTOR_W, Math.round(w * INSPECTOR_WIDTH_RATIO)));
        int inspectorX = x + w - inspectorW - CONTENT_MARGIN;
        int treeColX = x + CONTENT_MARGIN;
        int treeColW = inspectorX - treeColX - 8;

        toolbar.render(g, mouseX, mouseY, treeColX, contentY, treeColW, TOOLBAR_H);

        state.canvasX = treeColX;
        state.canvasY = contentY + TOOLBAR_H + 5;
        state.canvasWidth = treeColW;
        state.canvasHeight = layoutH - TOOLBAR_H - 5;
        canvas.render(g, mouseX, mouseY);

        inspector.render(g, mouseX, mouseY, inspectorX, contentY, inspectorW, layoutH);

        if (state.allTreesPopupOpen) {
            toolbar.renderAllTreesPopup(g, mouseX, mouseY, treeColX, contentY + TOOLBAR_H + 3, treeColW);
        }
    }

    /** Badge on the right of the top bar with training points, spent/limit and Doriki. */
    private void renderPointsBadge(GuiGraphics g, SkillTreeDef current, int x, int y, int w) {
        Font font = state.font;
        int boxX = x + w - POINTS_BOX_W - 14;
        int boxY = y + (TOPBAR_H - POINTS_BOX_H) / 2;
        GuiDraw.box(g, boxX, boxY, POINTS_BOX_W, POINTS_BOX_H, UiColors.BADGE_BG, UiColors.BADGE_BORDER);
        g.drawString(font, "◆", boxX + 8, boxY + 15, UiColors.BADGE_DIAMOND);

        // First line: the four training point types
        String ptsLine = I18n.get(LANG + "points.line",
                current.resources.getOrDefault(SkillTreeData.RES_MARTIAL, 0),
                current.resources.getOrDefault(SkillTreeData.RES_ACCURACY, 0),
                current.resources.getOrDefault(SkillTreeData.RES_TECHNOLOGY, 0),
                current.resources.getOrDefault(SkillTreeData.RES_WEAPON_MASTERY, 0));
        g.drawString(font, GuiDraw.fit(font, ptsLine, POINTS_BOX_W - 28), boxX + 22, boxY + 6, UiColors.GOLD_PALE);

        // Second line: spent/limit training points and Doriki
        int doriki = current.resources.getOrDefault(SkillTreeData.RES_DORIKI, 0);
        int spentTp = SkillTreeData.spentTp(current);
        int limitTp = SkillTreeData.tpLimit(current);
        List<String> parts = new ArrayList<>();
        if (limitTp > 0) parts.add(I18n.get(LANG + "points.spent", spentTp, limitTp));
        if (doriki > 0) parts.add(I18n.get(LANG + "points.doriki", ClientNumberFormat.grouped(doriki)));
        String secText = parts.isEmpty() ? I18n.get(LANG + "points.fallback") : String.join(" · ", parts);
        g.drawString(font, GuiDraw.fit(font, secText, POINTS_BOX_W - 28), boxX + 22, boxY + 21, POINTS_TEXT_SECONDARY);
    }

    public boolean mouseClicked(double mouseX, double mouseY) {
        if (state.allTreesPopupOpen) {
            toolbar.clickPopup(mouseX, mouseY);
            return true;
        }
        if (toolbar.click(mouseX, mouseY)) return true;
        if (inspector.click(mouseX, mouseY)) return true;

        // Click a node, or start dragging the canvas
        if (state.canvasContains(mouseX, mouseY)) {
            SkillNode clicked = canvas.findNodeAt(mouseX, mouseY);
            if (clicked != null) {
                state.selectedNodeId = clicked.id;
                UiSounds.click();
                return true;
            }
            state.draggingTree = true;
            state.dragMouseX = mouseX;
            state.dragMouseY = mouseY;
            state.dragPanX = state.treePanX;
            state.dragPanY = state.treePanY;
            return true;
        }
        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY) {
        if (!state.draggingTree) return false;
        state.treePanX = state.dragPanX + (float) (mouseX - state.dragMouseX);
        state.treePanY = state.dragPanY + (float) (mouseY - state.dragMouseY);
        return true;
    }

    public boolean mouseReleased() {
        if (!state.draggingTree) return false;
        state.draggingTree = false;
        return true;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int top = state.top();
        int left = state.left();
        // Wheel over the toolbar band scrolls the tabs horizontally
        if (mouseY >= top + 45 && mouseY <= top + 85 && mouseX >= left && mouseX <= left + state.panelWidth()) {
            toolbar.scrollTabs((int) (delta * WHEEL_TAB_SCROLL));
            return true;
        }
        // Wheel over the canvas zooms
        if (state.canvasContains(mouseX, mouseY)) {
            canvas.zoomByWheel(delta);
            return true;
        }
        return false;
    }
}
