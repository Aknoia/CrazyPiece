package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * Geometry and panel frame shared by the character pages (choices, extras):
 * category tabs, option card grid, extras grid and the details panel on the right.
 */
public class SelectionLayout {
    private static final String LANG = "gui.crazypiece.character_selection.";

    public static final int CARD_HEIGHT = 39;
    public static final int CARD_GAP = 5;
    public static final int CATEGORY_TAB_H = 20;
    public static final int CATEGORY_TAB_COUNT = 4;
    /** Index of the "progressions" tab, which opens the extras page. */
    public static final int EXTRAS_TAB_INDEX = 3;
    public static final int EXTRA_CARD_H = 46;
    public static final int EXTRA_GAP_Y = 6;
    public static final int EXTRA_COLUMNS = 2;
    public static final int MAX_VISIBLE_EXTRAS = 6;

    private static final int GRID_MARGIN = 14;
    private static final int THREE_COLUMNS_MIN_PANEL_W = 620;
    private static final int ROWS_PER_PAGE = 6;
    private static final int CATEGORY_TAB_GAP = 5;
    private static final int PANEL_HEADER_H = 31;

    private static final int PANEL_BG = 0xF010161D;
    private static final int PANEL_BORDER = 0xFF9D8047;
    private static final int PANEL_HEADER_BG = 0xFF171E26;
    private static final int PANEL_HEADER_LINE = 0xFF35414A;
    private static final int CARD_BORDER_HOVER = 0xFF69737B;

    private final SkillTreeState state;

    public SelectionLayout(SkillTreeState state) {
        this.state = state;
    }

    public int choiceColumns() { return state.panelWidth() >= THREE_COLUMNS_MIN_PANEL_W ? 3 : 2; }
    public int optionsPerPage() { return choiceColumns() * ROWS_PER_PAGE; }
    public int choiceGridX() { return state.left() + GRID_MARGIN; }
    public int choiceGridY() { return state.top() + 82; }
    public int choiceGridWidth() { return choiceColumns() * (choiceCardWidth() + CARD_GAP) - CARD_GAP; }
    public int choiceCardWidth() { return choiceColumns() == 3 ? 128 : 150; }
    public int categoryTabX() { return state.left() + GRID_MARGIN; }
    public int categoryTabY() { return state.top() + 37; }
    public int categoryTabWidth() { return (state.panelWidth() - 28 - (3 * CATEGORY_TAB_GAP)) / CATEGORY_TAB_COUNT; }
    public int categoryTabStep() { return categoryTabWidth() + CATEGORY_TAB_GAP; }
    public int extraCardWidth() { return choiceColumns() == 3 ? 195 : 180; }
    public int extraGridX() { return state.left() + GRID_MARGIN; }
    public int extraGridY() { return state.top() + 82; }

    // Details panel to the right of the grid
    public int detailsX(int panelX) { return panelX + GRID_MARGIN + choiceGridWidth() + 10; }
    public int detailsY(int panelY) { return panelY + 60; }
    public int detailsW(int panelW) { return panelW - choiceGridWidth() - 38; }
    public int detailsH(int panelH) { return panelH - 90; }

    /** Panel background and title of the character pages. */
    public void drawPanel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PANEL_BG);
        g.renderOutline(x, y, w, h, PANEL_BORDER);
        g.fill(x + 1, y + 1, x + w - 1, y + PANEL_HEADER_H, PANEL_HEADER_BG);
        g.fill(x + GRID_MARGIN, y + PANEL_HEADER_H, x + w - GRID_MARGIN, y + PANEL_HEADER_H + 1, PANEL_HEADER_LINE);
        String titleKey = switch (state.page) {
            case CHOICES -> LANG + "panel.choices";
            case EXTRAS -> LANG + "panel.extras";
            default -> "gui.crazypiece.skill_tree.panel.tree";
        };
        g.drawCenteredString(state.font, Component.translatable(titleKey).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD),
                x + w / 2, y + 11, UiColors.WHITE);
    }

    /**
     * Draws a selectable card or tab background.
     *
     * @param hoverBorder whether hovering also changes the border color
     */
    public static void drawCard(GuiGraphics g, int x, int y, int w, int h, boolean selected, boolean hovered, boolean hoverBorder) {
        int fill = selected ? UiColors.CARD_BG_SELECTED : hovered ? UiColors.CARD_BG_HOVER : UiColors.CARD_BG;
        int border = selected ? UiColors.CARD_BORDER_SELECTED : hovered && hoverBorder ? CARD_BORDER_HOVER : UiColors.CARD_BORDER;
        GuiDraw.box(g, x, y, w, h, fill, border);
    }
}
