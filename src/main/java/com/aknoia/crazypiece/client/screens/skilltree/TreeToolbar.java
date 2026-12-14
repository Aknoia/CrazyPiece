package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Toolbar above the tree canvas: horizontally scrollable tree tabs, the "all trees" popup and
 * the zoom / center controls. Owns the hit boxes of everything it draws.
 */
public class TreeToolbar {
    private static final String LANG = "gui.crazypiece.skill_tree.";

    private static final int BUTTON_W = 20;
    private static final int BUTTON_H = 18;
    private static final int CENTER_BUTTON_W = 46;
    private static final int ZOOM_READOUT_W = 34;
    private static final int ALL_TREES_BUTTON_W = 56;
    private static final int TAB_H = 18;
    private static final int TAB_GAP = 4;
    private static final int TAB_PADDING = 12;
    private static final int PRIMARY_TAB_EXTRA = 54;
    private static final int PRIMARY_BADGE_W = 40;
    private static final int SCROLL_ARROW_W = 16;
    private static final int ARROW_SCROLL_STEP = 80;
    private static final int DEFAULT_TAB_W = 60;
    private static final int MIN_VISIBLE_TABS_W = 100;

    private static final int POPUP_MAX_W = 520;
    private static final int POPUP_TWO_COLUMNS_MIN_W = 380;
    private static final int POPUP_CARD_H = 22;
    private static final int POPUP_CARD_GAP = 4;
    private static final int POPUP_COLUMN_GAP = 6;
    private static final int POPUP_Z = 300;

    // Tab colors
    private static final int PRIMARY_BG = 0xFF3D321A;
    private static final int PRIMARY_BORDER = 0xFFA78949;
    private static final int PRIMARY_TEXT = 0xFFF2D78E;
    private static final int PRIMARY_BADGE_BG = 0xFF937540;
    private static final int PRIMARY_BADGE_TEXT = 0xFF17140D;
    private static final int SELECTED_TAB_BG = 0xFF162329;
    private static final int SELECTED_TAB_TEXT = 0xFFA9DFEC;

    // Popup colors
    private static final int POPUP_SHADOW = 0xFF0B1014;
    private static final int POPUP_BG = 0xFA141C22;
    private static final int CLOSE_BG = 0xFF1E282E;
    private static final int CLOSE_BG_HOVER = 0xFF3A2929;
    private static final int CLOSE_TEXT = 0xFF9DA8A9;
    private static final int CLOSE_TEXT_HOVER = 0xFFFFB1A6;
    private static final int CARD_BG_CURRENT = 0xFF223A45;
    private static final int CARD_BG_PRIMARY = 0xFF2B2517;
    private static final int CARD_BG_SELECTED = 0xFF19252C;
    private static final int CARD_BG = 0xFF161F25;
    private static final int CARD_BORDER = 0xFF323E45;
    private static final int CARD_NAME = 0xFFDEE5E5;
    private static final int BADGE_SELECTED = 0xFF8BA9B2;

    private final SkillTreeState state;
    private final TreeCanvas canvas;

    private final Map<String, HitBox> tabHitBoxes = new LinkedHashMap<>();
    private final Map<String, HitBox> popupTreeHitBoxes = new LinkedHashMap<>();
    private HitBox zoomInHit;
    private HitBox zoomOutHit;
    private HitBox centerHit;
    private HitBox tabScrollLeftHit;
    private HitBox tabScrollRightHit;
    private HitBox allTreesButtonHit;
    private HitBox popupCloseHit;

    public TreeToolbar(SkillTreeState state, TreeCanvas canvas) {
        this.state = state;
        this.canvas = canvas;
    }

    private int tabWidth(String key, SkillTreeDef tree) {
        boolean isPrimary = key.equals(state.primaryTreeKey);
        return state.font.width(tree.tabLabel) + (isPrimary ? PRIMARY_TAB_EXTRA : TAB_PADDING);
    }

    /** Scrolls the tab strip so that the tab of {@code treeKey} is centered. */
    public void scrollToTree(String treeKey) {
        int xPos = 0;
        int targetTabW = DEFAULT_TAB_W;
        for (Map.Entry<String, SkillTreeDef> entry : SkillTreeData.trees().entrySet()) {
            int tabW = tabWidth(entry.getKey(), entry.getValue());
            if (entry.getKey().equals(treeKey)) {
                targetTabW = tabW;
                break;
            }
            xPos += tabW + TAB_GAP;
        }
        int visibleWidth = Math.max(MIN_VISIBLE_TABS_W, state.lastTabsVisibleWidth);
        state.tabScrollOffset = Math.max(0, xPos - (visibleWidth - targetTabW) / 2);
    }

    public void scrollTabs(int amount) {
        state.tabScrollOffset = Math.max(0, state.tabScrollOffset - amount);
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        Font font = state.font;
        GuiDraw.box(g, x, y, w, h, UiColors.HEADER_BG, UiColors.TOOLBAR_BORDER);

        // Zoom and center controls on the right
        int btnY = y + (h - BUTTON_H) / 2;
        int right = x + w - 6;
        centerHit = new HitBox(right - CENTER_BUTTON_W, btnY, CENTER_BUTTON_W, BUTTON_H);
        zoomInHit = new HitBox(centerHit.x() - 2 - BUTTON_W, btnY, BUTTON_W, BUTTON_H);
        zoomOutHit = new HitBox(zoomInHit.x() - 2 - ZOOM_READOUT_W - BUTTON_W, btnY, BUTTON_W, BUTTON_H);

        drawButton(g, zoomOutHit, Component.literal("−"), mouseX, mouseY);
        int zoomVal = Math.round(state.treeZoom * 100);
        g.drawCenteredString(font, zoomVal + "%", zoomOutHit.x() + BUTTON_W + ZOOM_READOUT_W / 2, btnY + 5, UiColors.BUTTON_TEXT);
        drawButton(g, zoomInHit, Component.literal("+"), mouseX, mouseY);
        drawButton(g, centerHit, Component.translatable(LANG + "center"), mouseX, mouseY);

        // Tree tabs on the left
        int labelX = x + 7;
        g.drawString(font, Component.translatable(LANG + "multiclass"), labelX, y + 9, UiColors.TEXT_LABEL);

        int tabY = y + (h - TAB_H) / 2;
        allTreesButtonHit = new HitBox(labelX + 72, tabY, ALL_TREES_BUTTON_W, TAB_H);
        drawButton(g, allTreesButtonHit,
                state.allTreesPopupOpen
                        ? Component.translatable(LANG + "all_trees.close")
                        : Component.translatable(LANG + "all_trees.open", SkillTreeData.trees().size()),
                mouseX, mouseY);

        int tabsStartX = allTreesButtonHit.right() + 6;
        int tabsMaxX = zoomOutHit.x() - 8;

        tabHitBoxes.clear();

        Map<String, SkillTreeDef> trees = SkillTreeData.trees();
        int totalTabsW = 0;
        for (Map.Entry<String, SkillTreeDef> entry : trees.entrySet()) {
            totalTabsW += tabWidth(entry.getKey(), entry.getValue()) + TAB_GAP;
        }

        int visibleStartX;
        int visibleMaxX;
        if (totalTabsW > tabsMaxX - tabsStartX) {
            tabScrollLeftHit = new HitBox(tabsStartX, tabY, SCROLL_ARROW_W, TAB_H);
            tabScrollRightHit = new HitBox(tabsMaxX - SCROLL_ARROW_W, tabY, SCROLL_ARROW_W, TAB_H);

            visibleStartX = tabsStartX + SCROLL_ARROW_W + 3;
            visibleMaxX = tabsMaxX - SCROLL_ARROW_W - 3;
            state.lastTabsVisibleWidth = visibleMaxX - visibleStartX;
            int maxScroll = Math.max(0, totalTabsW - state.lastTabsVisibleWidth);
            state.tabScrollOffset = Mth.clamp(state.tabScrollOffset, 0, maxScroll);

            drawButton(g, tabScrollLeftHit, Component.literal("◀"), mouseX, mouseY);
            drawButton(g, tabScrollRightHit, Component.literal("▶"), mouseX, mouseY);
        } else {
            tabScrollLeftHit = null;
            tabScrollRightHit = null;
            visibleStartX = tabsStartX;
            visibleMaxX = tabsMaxX;
            state.lastTabsVisibleWidth = visibleMaxX - visibleStartX;
            state.tabScrollOffset = 0;
        }

        int currX = visibleStartX - state.tabScrollOffset;
        g.enableScissor(visibleStartX, y, visibleMaxX, y + h);

        for (Map.Entry<String, SkillTreeDef> entry : trees.entrySet()) {
            String key = entry.getKey();
            SkillTreeDef tree = entry.getValue();
            boolean isPrimary = key.equals(state.primaryTreeKey);
            boolean isSelected = state.selectedTrees.contains(key);
            boolean isCurrent = key.equals(state.activeTreeKey);

            int tabW = tabWidth(key, tree);
            if (currX + tabW >= visibleStartX && currX <= visibleMaxX) {
                int fill = isPrimary ? PRIMARY_BG : isCurrent ? UiColors.TAB_BG_ACTIVE : isSelected ? SELECTED_TAB_BG : UiColors.TAB_BG;
                int border = isPrimary ? PRIMARY_BORDER : isCurrent ? UiColors.CYAN : isSelected ? UiColors.CYAN_MUTED : UiColors.TAB_BORDER;
                int textColor = isPrimary ? PRIMARY_TEXT : isCurrent ? UiColors.CYAN_PALE : isSelected ? SELECTED_TAB_TEXT : UiColors.BUTTON_TEXT;

                GuiDraw.box(g, currX, tabY, tabW, TAB_H, fill, border);
                int textX = currX + 6;
                g.drawString(font, tree.tabLabel, textX, tabY + 5, textColor);

                if (isPrimary) {
                    int badgeX = textX + font.width(tree.tabLabel) + 4;
                    g.fill(badgeX, tabY + 3, badgeX + PRIMARY_BADGE_W, tabY + TAB_H - 3, PRIMARY_BADGE_BG);
                    g.drawCenteredString(font, Component.translatable(LANG + "primary_short"),
                            badgeX + PRIMARY_BADGE_W / 2, tabY + 5, PRIMARY_BADGE_TEXT);
                }

                tabHitBoxes.put(key, new HitBox(currX, tabY, tabW, TAB_H));
            }
            currX += tabW + TAB_GAP;
        }

        g.disableScissor();
    }

    private void drawButton(GuiGraphics g, HitBox box, Component text, int mouseX, int mouseY) {
        GuiDraw.drawButton(g, state.font, box, text, box.containsInclusive(mouseX, mouseY));
    }

    /** Dropdown listing every tree; drawn above the canvas. */
    public void renderAllTreesPopup(GuiGraphics g, int mouseX, int mouseY, int x, int y, int maxW) {
        Font font = state.font;
        Map<String, SkillTreeDef> trees = SkillTreeData.trees();
        int popupW = Math.min(maxW, POPUP_MAX_W);
        int cols = popupW > POPUP_TWO_COLUMNS_MIN_W ? 2 : 1;
        int rows = (trees.size() + cols - 1) / cols;
        int popupH = 28 + rows * (POPUP_CARD_H + POPUP_CARD_GAP) + 8;
        popupTreeHitBoxes.clear();

        g.pose().pushPose();
        g.pose().translate(0, 0, POPUP_Z);

        g.fill(x - 1, y - 1, x + popupW + 1, y + popupH + 1, POPUP_SHADOW);
        GuiDraw.box(g, x, y, popupW, popupH, POPUP_BG, PRIMARY_BORDER);

        g.drawString(font, Component.translatable(LANG + "all_trees.title", trees.size()), x + 10, y + 8, UiColors.GOLD_PALE);
        popupCloseHit = new HitBox(x + popupW - 20, y + 5, 16, 16);
        boolean closeHover = popupCloseHit.containsInclusive(mouseX, mouseY);
        g.fill(popupCloseHit.x(), popupCloseHit.y(), popupCloseHit.right(), popupCloseHit.bottom(), closeHover ? CLOSE_BG_HOVER : CLOSE_BG);
        g.drawCenteredString(font, "✕", popupCloseHit.x() + 8, popupCloseHit.y() + 4, closeHover ? CLOSE_TEXT_HOVER : CLOSE_TEXT);

        int colW = (popupW - 20 - (cols - 1) * POPUP_COLUMN_GAP) / cols;
        int idx = 0;
        for (Map.Entry<String, SkillTreeDef> entry : trees.entrySet()) {
            String key = entry.getKey();
            SkillTreeDef tree = entry.getValue();
            int cardX = x + 10 + (idx % cols) * (colW + POPUP_COLUMN_GAP);
            int cardY = y + 26 + (idx / cols) * (POPUP_CARD_H + POPUP_CARD_GAP);

            HitBox hit = new HitBox(cardX, cardY, colW, POPUP_CARD_H);
            popupTreeHitBoxes.put(key, hit);

            boolean isPrimary = key.equals(state.primaryTreeKey);
            boolean isSelected = state.selectedTrees.contains(key);
            boolean isCurrent = key.equals(state.activeTreeKey);
            boolean hover = hit.containsInclusive(mouseX, mouseY);

            int bg = isCurrent ? CARD_BG_CURRENT : hover ? UiColors.HOVER_FILL : isPrimary ? CARD_BG_PRIMARY : isSelected ? CARD_BG_SELECTED : CARD_BG;
            int border = isCurrent ? UiColors.CYAN : isPrimary ? PRIMARY_BORDER : isSelected ? UiColors.CYAN_MUTED : CARD_BORDER;
            GuiDraw.box(g, hit, bg, border);

            int nameColor = isPrimary ? PRIMARY_TEXT : isCurrent ? UiColors.CYAN_PALE : CARD_NAME;
            g.drawString(font, GuiDraw.fit(font, tree.title, colW - 75), cardX + 6, cardY + 6, nameColor);

            String badge = I18n.get(isPrimary ? LANG + "badge.primary" : isCurrent ? LANG + "badge.active"
                    : isSelected ? LANG + "badge.selected" : LANG + "badge.add");
            int badgeColor = isPrimary ? UiColors.GOLD_PALE : isCurrent ? UiColors.AVAILABLE : isSelected ? BADGE_SELECTED : UiColors.TEXT_FAINT;
            GuiDraw.drawRightAligned(g, font, badge, cardX + colW - 6, cardY + 7, badgeColor);

            idx++;
        }

        g.pose().popPose();
    }

    /** Handles a left click while the popup is open; any click closes it. */
    public void clickPopup(double mouseX, double mouseY) {
        if (popupCloseHit != null && popupCloseHit.containsInclusive(mouseX, mouseY)) {
            state.allTreesPopupOpen = false;
            return;
        }
        for (Map.Entry<String, HitBox> entry : popupTreeHitBoxes.entrySet()) {
            if (entry.getValue().containsInclusive(mouseX, mouseY)) {
                String key = entry.getKey();
                state.selectTree(key);
                state.allTreesPopupOpen = false;
                canvas.resetView();
                scrollToTree(key);
                return;
            }
        }
        state.allTreesPopupOpen = false;
    }

    /** Handles a left click on the toolbar; returns true if consumed. */
    public boolean click(double mouseX, double mouseY) {
        if (allTreesButtonHit != null && allTreesButtonHit.containsInclusive(mouseX, mouseY)) {
            state.allTreesPopupOpen = true;
            return true;
        }

        if (tabScrollLeftHit != null && tabScrollLeftHit.containsInclusive(mouseX, mouseY)) {
            state.tabScrollOffset = Math.max(0, state.tabScrollOffset - ARROW_SCROLL_STEP);
            return true;
        }
        if (tabScrollRightHit != null && tabScrollRightHit.containsInclusive(mouseX, mouseY)) {
            state.tabScrollOffset += ARROW_SCROLL_STEP;
            return true;
        }

        if (zoomInHit != null && zoomInHit.containsInclusive(mouseX, mouseY)) {
            state.treeZoom = Math.min(TreeCanvas.MAX_ZOOM, state.treeZoom + TreeCanvas.BUTTON_ZOOM_STEP);
            return true;
        }
        if (zoomOutHit != null && zoomOutHit.containsInclusive(mouseX, mouseY)) {
            state.treeZoom = Math.max(TreeCanvas.MIN_ZOOM, state.treeZoom - TreeCanvas.BUTTON_ZOOM_STEP);
            return true;
        }
        if (centerHit != null && centerHit.containsInclusive(mouseX, mouseY)) {
            canvas.resetView();
            return true;
        }

        // Tab switch (single tree: replaces the current one)
        for (Map.Entry<String, HitBox> tabEntry : tabHitBoxes.entrySet()) {
            if (tabEntry.getValue().containsInclusive(mouseX, mouseY)) {
                String key = tabEntry.getKey();
                state.selectTree(key);
                canvas.resetView();
                scrollToTree(key);
                return true;
            }
        }
        return false;
    }
}
