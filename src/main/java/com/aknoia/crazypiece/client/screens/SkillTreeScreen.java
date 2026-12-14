package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.screens.skilltree.CharacterChoicesPage;
import com.aknoia.crazypiece.client.screens.skilltree.ModExtrasPage;
import com.aknoia.crazypiece.client.screens.skilltree.ScreenPage;
import com.aknoia.crazypiece.client.screens.skilltree.SelectionLayout;
import com.aknoia.crazypiece.client.screens.skilltree.SkillTreeData;
import com.aknoia.crazypiece.client.screens.skilltree.SkillTreePage;
import com.aknoia.crazypiece.client.screens.skilltree.SkillTreeState;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * CrazyPiece character screen: character creation (faction / race / style), addon
 * progressions and the Mine Mine no Mi skill tree. This class only coordinates: the pages
 * live in {@code client.screens.skilltree} and share one {@link SkillTreeState}.
 */
public class SkillTreeScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 800;
    private static final int MIN_FIT_HEIGHT = 450;

    private static final String LANG = "gui.crazypiece.";

    private static final int NAV_BUTTON_MAX_W = 105;
    private static final int NAV_BUTTON_H = 18;
    private static final int PAGER_BUTTON_W = 24;
    private static final int CONFIRM_BUTTON_W = 160;

    private final SkillTreeState state = new SkillTreeState();
    private final SelectionLayout selectionLayout = new SelectionLayout(state);
    private final CharacterChoicesPage choicesPage = new CharacterChoicesPage(state, selectionLayout, this::rebuildWidgets);
    private final ModExtrasPage extrasPage = new ModExtrasPage(state, selectionLayout, this::rebuildWidgets);
    private final SkillTreePage treePage = new SkillTreePage(state);

    public SkillTreeScreen() {
        super(Component.translatable(LANG + "skill_tree.title"));
        buildSkillTrees();
    }

    /** Opens the screen on the skill tree page. */
    public static SkillTreeScreen forSkillTree() {
        SkillTreeScreen screen = new SkillTreeScreen();
        screen.state.page = ScreenPage.TREE;
        return screen;
    }

    /** Opens the screen on the character creation page. */
    public static SkillTreeScreen forSelection() {
        SkillTreeScreen screen = new SkillTreeScreen();
        screen.state.page = ScreenPage.CHOICES;
        return screen;
    }

    /** Rebuilds the client-side skill trees from the node cache (called when the cache changes). */
    public static void buildSkillTrees() {
        SkillTreeData.buildSkillTrees();
    }

    @Override
    public void tick() {
        super.tick();
        Player player = Minecraft.getInstance().player;
        SkillTreeData.refreshResources(state.currentTree(), player);
        treePage.tick(player);
    }

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        super.init();
        state.font = font;
        state.screenWidth = width;
        state.screenHeight = height;

        int x = state.left();
        int y = state.top();
        int w = state.panelWidth();
        int h = state.panelHeight();

        if (state.page == ScreenPage.CHOICES) choicesPage.refreshChoices();
        if (state.page == ScreenPage.TREE) treePage.init();

        // Footer navigation button
        int navWidth = Math.min(NAV_BUTTON_MAX_W, (w - 30) / 4);
        int navY = y + h - 22;
        addRenderableWidget(Button.builder(Component.translatable(LANG + "skill_tree.nav.back"), b -> Minecraft.getInstance().setScreen(new StatsScreen()))
                .bounds(x + w - navWidth - 10, navY, navWidth, NAV_BUTTON_H).build());

        if (state.page == ScreenPage.CHOICES) initChoiceControls(x, y, w, h);
    }

    private void initChoiceControls(int x, int y, int w, int h) {
        int pages = choicesPage.clampOptionPage();
        if (pages > 1) {
            addRenderableWidget(Button.builder(Component.literal("◀"), b -> {
                state.optionPage = Math.max(0, state.optionPage - 1);
                rebuildWidgets();
            }).bounds(x + 15, y + h - 45, PAGER_BUTTON_W, NAV_BUTTON_H).build());
            addRenderableWidget(Button.builder(Component.literal("▶"), b -> {
                state.optionPage = Math.min(pages - 1, state.optionPage + 1);
                rebuildWidgets();
            }).bounds(x + 43, y + h - 45, PAGER_BUTTON_W, NAV_BUTTON_H).build());
        }

        if (choicesPage.canSubmitSelection()) {
            addRenderableWidget(Button.builder(Component.translatable(LANG + "character_selection.confirm"), b -> {
                if (choicesPage.submit()) onClose();
            }).bounds(x + w / 2 - CONFIRM_BUTTON_W / 2, y + h - 45, CONFIRM_BUTTON_W, NAV_BUTTON_H).build());
        }
    }

    // ==========================================
    // RENDER
    // ==========================================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        state.hoveredTooltip = null;
        renderBackground(g);
        int x = state.left();
        int y = state.top();
        int w = state.panelWidth();
        int h = state.panelHeight();

        if (state.page == ScreenPage.TREE) {
            treePage.render(g, mouseX, mouseY, x, y, w, h);
        } else {
            selectionLayout.drawPanel(g, x, y, w, h);
            Player player = Minecraft.getInstance().player;
            if (!MineMineNoMiBridge.isLoaded()) {
                g.drawCenteredString(font, Component.translatable(LANG + "character_selection.mmnm_not_loaded"),
                        x + w / 2, y + h / 2, UiColors.ERROR_TEXT);
            } else if (player == null) {
                g.drawCenteredString(font, Component.translatable(LANG + "character_selection.player_unavailable"),
                        x + w / 2, y + h / 2, UiColors.WHITE);
            } else {
                switch (state.page) {
                    case CHOICES -> choicesPage.render(g, mouseX, mouseY, x, y, w, h, player);
                    case EXTRAS -> {
                        choicesPage.renderTabs(g, mouseX, mouseY);
                        extrasPage.render(g, mouseX, mouseY, x, y, w, h);
                    }
                    default -> {}
                }
            }
        }

        super.render(g, mouseX, mouseY, partialTick);

        if (state.hoveredTooltip != null) g.renderTooltip(font, state.hoveredTooltip, mouseX, mouseY);
    }

    // ==========================================
    // INPUT
    // ==========================================

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            switch (state.page) {
                case CHOICES -> {
                    if (choicesPage.clickTab(mouseX, mouseY)) return true;
                    if (choicesPage.clickCard(mouseX, mouseY)) return true;
                }
                case EXTRAS -> {
                    if (choicesPage.clickTab(mouseX, mouseY)) return true;
                    if (extrasPage.click(mouseX, mouseY)) return true;
                }
                case TREE -> {
                    if (treePage.mouseClicked(mouseX, mouseY)) return true;
                }
                default -> {}
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (state.page == ScreenPage.TREE && button == 0 && treePage.mouseDragged(mouseX, mouseY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (state.page == ScreenPage.TREE && treePage.mouseReleased()) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (state.page == ScreenPage.TREE && treePage.mouseScrolled(mouseX, mouseY, delta)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public void removed() {
        super.removed();
        GuiScaleFit.restore();
    }
}
