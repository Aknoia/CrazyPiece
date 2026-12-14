package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.integration.Mods;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Overview of the extra progressions added by optional Mine Mine no Mi addons (Blitz Utility,
 * Awaken Path, BlackBlades). Only installed addons are listed.
 */
public class ModExtrasPage {
    private static final String LANG = "gui.crazypiece.character_selection.extras.";

    private static final int CARD_ICON = 34;
    private static final int DETAILS_ICON = 54;

    private static final int DETAILS_BG = 0xFF171D23;
    private static final int DETAILS_BORDER = 0xFF594B33;
    private static final int TITLE_ACTIVE = 0xFFFFD98B;
    private static final int TEXT_TITLE = 0xFFE8E1D1;
    private static final int TEXT_SOFT = 0xFFB6B1A5;
    private static final int DETAILS_DIVIDER = 0xFF41413B;

    private static final String[] BLACK_BLADES = {"Yoru", "Enma", "Shusui", "Wado Ichimonji"};
    private static final String[] BLACK_BLADE_TEXTURES = {
            "yoru_blackblade.png", "enma_blackblade.png", "shusui_blackblade.png", "wado_ichimonji_blackblade.png"};

    private record ExtraOption(Component title, String source, ResourceLocation icon, Component description) {}

    private final SkillTreeState state;
    private final SelectionLayout layout;
    private final Runnable rebuild;

    public ModExtrasPage(SkillTreeState state, SelectionLayout layout, Runnable rebuild) {
        this.state = state;
        this.layout = layout;
        this.rebuild = rebuild;
    }

    private static List<ExtraOption> getExtraOptions() {
        List<ExtraOption> extras = new ArrayList<>();
        /*if (Mods.isLoaded(Mods.MMNM_BLITZ_UTILITY)) {
            extras.add(new ExtraOption(Component.translatable(LANG + "blitz_utility.title"), "Blitz Utility",
                    ResourceLocation.fromNamespaceAndPath(Mods.MMNM_BLITZ_UTILITY, "textures/gui/icons/nitoryu.png"),
                    Component.translatable(LANG + "blitz_utility.description")));
        }*/
        if (Mods.isLoaded(Mods.MMNM_AWAKEN_PATH)) {
            extras.add(new ExtraOption(Component.translatable(LANG + "awaken_path.title"), "Awaken Path",
                    ResourceLocation.fromNamespaceAndPath(Mods.MINE_MINE_NO_MI, "textures/items/fruits/generic/generic_fruit_1.png"),
                    Component.translatable(LANG + "awaken_path.description")));
        }
        if (Mods.isLoaded(Mods.MMNM_BLACKBLADES)) {
            for (int i = 0; i < BLACK_BLADES.length; i++) {
                extras.add(new ExtraOption(Component.translatable(LANG + "blackblades.title", BLACK_BLADES[i]), "BlackBlades",
                        ResourceLocation.fromNamespaceAndPath(Mods.MMNM_BLACKBLADES, "textures/item/" + BLACK_BLADE_TEXTURES[i]),
                        Component.translatable(LANG + "blackblades.description")));
            }
        }
        return extras;
    }

    private int cardX(int i) {
        return layout.extraGridX() + (i % SelectionLayout.EXTRA_COLUMNS) * (layout.extraCardWidth() + SelectionLayout.CARD_GAP);
    }

    private int cardY(int i) {
        return layout.extraGridY() + (i / SelectionLayout.EXTRA_COLUMNS) * (SelectionLayout.EXTRA_CARD_H + SelectionLayout.EXTRA_GAP_Y);
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        Font font = state.font;
        List<ExtraOption> extras = getExtraOptions();
        // Below the category tabs, like the choices page
        g.drawString(font, Component.translatable(LANG + "title").withStyle(ChatFormatting.GOLD), x + 15, y + 64, UiColors.WHITE);
        g.drawString(font, Component.translatable(LANG + "subtitle").withStyle(ChatFormatting.GRAY), x + 135, y + 64, UiColors.WHITE);
        int visible = Math.min(SelectionLayout.MAX_VISIBLE_EXTRAS, extras.size());
        int cardWidth = layout.extraCardWidth();
        int cardHeight = SelectionLayout.EXTRA_CARD_H;
        for (int i = 0; i < visible; i++) {
            ExtraOption option = extras.get(i);
            int cardX = cardX(i);
            int cardY = cardY(i);
            boolean active = state.selectedExtra == i;
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardWidth && mouseY >= cardY && mouseY < cardY + cardHeight;
            SelectionLayout.drawCard(g, cardX, cardY, cardWidth, cardHeight, active, hovered, false);
            GuiDraw.drawIcon(g, option.icon(), cardX + 5, cardY + 5, CARD_ICON);
            g.drawString(font, GuiDraw.fit(font, option.title().getString(), cardWidth - 49), cardX + 44, cardY + 8,
                    active ? TITLE_ACTIVE : TEXT_TITLE);
            g.drawString(font, "§7" + option.source(), cardX + 44, cardY + 23, UiColors.WHITE);
        }

        int detailsX = layout.detailsX(x);
        int detailsY = layout.detailsY(y);
        int detailsW = layout.detailsW(w);
        int detailsH = layout.detailsH(h);
        GuiDraw.box(g, detailsX, detailsY, detailsW, detailsH, DETAILS_BG, DETAILS_BORDER);
        if (!extras.isEmpty()) {
            int index = state.selectedExtra < 0 || state.selectedExtra >= extras.size() ? 0 : state.selectedExtra;
            ExtraOption option = extras.get(index);
            GuiDraw.drawIcon(g, option.icon(), detailsX + 12, detailsY + 12, DETAILS_ICON);
            g.drawString(font, "§6" + option.source(), detailsX + 75, detailsY + 16, UiColors.WHITE);
            g.drawWordWrap(font, option.title(), detailsX + 75, detailsY + 30, detailsW - 87, TEXT_TITLE);
            g.fill(detailsX + 11, detailsY + 77, detailsX + detailsW - 11, detailsY + 78, DETAILS_DIVIDER);
            g.drawWordWrap(font, option.description(), detailsX + 12, detailsY + 87, detailsW - 24, TEXT_SOFT);
        }
    }

    /** Extra card click: selects it. */
    public boolean click(double mouseX, double mouseY) {
        List<ExtraOption> extras = getExtraOptions();
        int cardWidth = layout.extraCardWidth();
        int visible = Math.min(extras.size(), SelectionLayout.MAX_VISIBLE_EXTRAS);
        for (int i = 0; i < visible; i++) {
            int cardX = cardX(i);
            int cardY = cardY(i);
            if (mouseX < cardX || mouseX >= cardX + cardWidth || mouseY < cardY || mouseY >= cardY + SelectionLayout.EXTRA_CARD_H) continue;
            state.selectedExtra = i;
            rebuild.run();
            return true;
        }
        return false;
    }
}
