package com.aknoia.crazypiece.client.screens.skilltree;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.SharedStyle;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.integration.mmnm.MmnmAbilityTooltips;
import com.aknoia.crazypiece.integration.tpp.TppClassPerks;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRace;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRaceSync;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketChooseRace;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillTreeDef;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * Character creation page: category tabs (faction, race, style, progressions), a paged grid
 * of Mine Mine no Mi options (plus Void Century's races) and a details panel with the techniques and passives of the
 * highlighted option.
 */
public class CharacterChoicesPage {
    private static final String LANG = "gui.crazypiece.character_selection.";
    private static final String[] TAB_KEYS = {LANG + "tab.faction", LANG + "tab.race", LANG + "tab.style", LANG + "tab.extras"};
    private static final int CATEGORY_COUNT = 3;
    private static final int CATEGORY_RACE = 1;
    private static final int CATEGORY_STYLE = 2;

    private static final int CARD_ICON = 29;
    private static final int DETAILS_ICON = 43;
    /** Space between the details icon and the description under it. */
    private static final int DETAILS_ICON_GAP = 6;
    private static final int ABILITY_ICON = 16;
    private static final int ABILITY_ROW_H = 20;
    private static final int TOOLTIP_MAX_W = 240;
    private static final int BULLET_INDENT = 8;
    private static final int PERK_ICON = 16;
    private static final int PERK_STEP = 20;

    private static final int DETAILS_BG = 0xFF171D23;
    private static final int DETAILS_BORDER = 0xFF594B33;
    private static final int TEXT_SOFT = 0xFFB6B1A5;
    private static final int TEXT_TITLE = 0xFFE8E1D1;
    private static final int TEXT_SUMMARY = 0xFFCEC8BA;
    private static final int DETAILS_DIVIDER = 0xFF41413B;
    private static final int ROW_HOVER_BG = 0x1F69B7C5;
    private static final int ROW_HOVER_BORDER = 0x4469B7C5;

    private final SkillTreeState state;
    private final SelectionLayout layout;
    private final Runnable rebuild;
    /** Tooltips already built, by ability core: reading the official texts is too slow for every frame. */
    private final Map<Object, List<FormattedCharSequence>> tooltips = new IdentityHashMap<>();

    public CharacterChoicesPage(SkillTreeState state, SelectionLayout layout, Runnable rebuild) {
        this.state = state;
        this.layout = layout;
        this.rebuild = rebuild;
    }

    // ==========================================
    // DATA
    // ==========================================

    /** Reloads the options of every category and the player's current choices. */
    public void refreshChoices() {
        tooltips.clear();
        Player player = Minecraft.getInstance().player;
        if (player == null || !MineMineNoMiBridge.isLoaded()) return;
        boolean[] missing = MineMineNoMiBridge.getMissing(player);
        for (int i = 0; i < state.choices.length; i++) {
            state.choices[i] = i == CATEGORY_RACE ? raceChoices() : MineMineNoMiBridge.getChoices(i);
            if (!missing[i]) {
                VoidCenturyRace race = i == CATEGORY_RACE ? VoidCenturyRaceSync.getShownRace(player) : null;
                state.selected[i] = race != null ? state.choices[i].indexOf(race)
                        : MineMineNoMiBridge.getCurrentChoice(player, i, state.choices[i]);
            } else if (state.choices[i].isEmpty()) {
                state.selected[i] = -1;
            } else if (state.selected[i] >= state.choices[i].size()) {
                state.selected[i] = -1;
            }
        }
    }

    /**
     * Mine Mine no Mi's races, then Void Century's ones. The order matters: Mine Mine no Mi's packet
     * uses the positions of its own races.
     */
    private static List<Object> raceChoices() {
        List<Object> races = new ArrayList<>(MineMineNoMiBridge.getChoices(CATEGORY_RACE));
        if (Mods.isLoaded(Mods.VOID_CENTURY) && MineMineNoMiBridge.humanIndex(races) >= 0) {
            races.addAll(List.of(VoidCenturyRace.values()));
        }
        return races;
    }

    private static String optionName(Object option) {
        return option instanceof VoidCenturyRace race ? I18n.get(race.nameKey()) : MineMineNoMiBridge.displayName(option);
    }

    /** True if at least one category is still missing and every category has a valid choice. */
    public boolean canSubmitSelection() {
        Player player = Minecraft.getInstance().player;
        if (player == null || !MineMineNoMiBridge.isLoaded()) return false;
        boolean[] missing = MineMineNoMiBridge.getMissing(player);
        boolean anyMissing = false;
        for (int i = 0; i < CATEGORY_COUNT; i++) {
            if (missing[i]) {
                anyMissing = true;
                List<Object> options = state.choices[i];
                if (options.isEmpty() || state.selected[i] < 0 || state.selected[i] >= options.size()) return false;
            } else if (state.selected[i] < 0) {
                return false;
            }
        }
        return anyMissing;
    }

    /**
     * Sends the selection to Mine Mine no Mi, and the race to Void Century. A Void Century race is
     * a human for Mine Mine no Mi.
     *
     * @return true if it was sent (the screen should then close)
     */
    public boolean submit() {
        if (!canSubmitSelection()) return false;
        List<Object> races = state.choices[CATEGORY_RACE];
        int raceIndex = state.selected[CATEGORY_RACE];
        VoidCenturyRace voidCenturyRace = races.get(raceIndex) instanceof VoidCenturyRace race ? race : null;
        if (voidCenturyRace != null) raceIndex = MineMineNoMiBridge.humanIndex(races);
        if (Mods.isLoaded(Mods.VOID_CENTURY)) {
            // First: the server accepts it only while the Mine Mine no Mi race is missing
            ModNetwork.sendToServer(new PacketChooseRace(
                    voidCenturyRace != null ? voidCenturyRace.id() : VoidCenturyRace.HUMAN_ID));
        }
        MineMineNoMiBridge.submitChoices(state.selected[0], raceIndex, state.selected[2]);
        return true;
    }

    /** Number of pages of the current category; also clamps the current page. */
    public int clampOptionPage() {
        int total = state.choices[state.selectedCategory].size();
        int perPage = layout.optionsPerPage();
        int pages = Math.max(1, (total + perPage - 1) / perPage);
        state.optionPage = Math.min(state.optionPage, pages - 1);
        return pages;
    }

    // ==========================================
    // RENDER
    // ==========================================

    public void render(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h, Player player) {
        Font font = state.font;
        boolean[] missing = MineMineNoMiBridge.getMissing(player);
        List<Object> options = state.choices[state.selectedCategory];
        renderTabs(g, mouseX, mouseY);
        g.drawString(font, Component.translatable(CharacterProfilePage.CATEGORY_KEYS[state.selectedCategory]).withStyle(ChatFormatting.GOLD),
                x + 15, y + 64, UiColors.WHITE);
        g.drawString(font, Component.translatable(LANG + "options_count", options.size()).withStyle(ChatFormatting.GRAY),
                x + 128, y + 64, UiColors.WHITE);

        int total = options.size();
        int perPage = layout.optionsPerPage();
        int start = state.optionPage * perPage;
        int cols = layout.choiceColumns();
        int cardWidth = layout.choiceCardWidth();
        int visible = Math.min(perPage, Math.max(0, total - start));
        for (int local = 0; local < visible; local++) {
            int index = start + local;
            int cardX = layout.choiceGridX() + (local % cols) * (cardWidth + SelectionLayout.CARD_GAP);
            int cardY = layout.choiceGridY() + (local / cols) * (SelectionLayout.CARD_HEIGHT + SelectionLayout.CARD_GAP);
            Object option = options.get(index);
            boolean isSelected = state.selected[state.selectedCategory] == index;
            boolean hovered = mouseX >= cardX && mouseX < cardX + cardWidth && mouseY >= cardY && mouseY < cardY + SelectionLayout.CARD_HEIGHT;
            SelectionLayout.drawCard(g, cardX, cardY, cardWidth, SelectionLayout.CARD_HEIGHT, isSelected, hovered, true);

            drawOptionIcon(g, option, cardX + 5, cardY + 5, CARD_ICON);
            String name = GuiDraw.fit(font, optionName(option), cardWidth - 43);
            g.drawString(font, (isSelected ? "§e" : "§f") + name, cardX + 39, cardY + 8, UiColors.WHITE);
            Component status = isSelected
                    ? Component.translatable(LANG + "card.selected").withStyle(ChatFormatting.GREEN)
                    : missing[state.selectedCategory]
                    ? Component.translatable(LANG + "card.available").withStyle(ChatFormatting.GRAY)
                    : Component.translatable(LANG + "card.taken").withStyle(ChatFormatting.DARK_GRAY);
            g.drawString(font, status, cardX + 39, cardY + 22, UiColors.WHITE);
        }

        if (total == 0) {
            g.drawCenteredString(font, Component.translatable(LANG + "no_options"),
                    x + layout.choiceGridWidth() / 2 + 14, y + 130, UiColors.ERROR_TEXT);
        }
        int pages = Math.max(1, (total + perPage - 1) / perPage);
        if (pages > 1) {
            g.drawString(font, Component.translatable(LANG + "page", state.optionPage + 1, pages), x + 75, y + h - 42, TEXT_SOFT);
        }

        renderDetails(g, mouseX, mouseY, layout.detailsX(x), layout.detailsY(y), layout.detailsW(w), layout.detailsH(h));
    }

    /** Category tab row; also drawn on the extras page, where the last tab is the active one. */
    public void renderTabs(GuiGraphics g, int mouseX, int mouseY) {
        Font font = state.font;
        int x = layout.categoryTabX();
        int y = layout.categoryTabY();
        int tabWidth = layout.categoryTabWidth();
        int tabH = SelectionLayout.CATEGORY_TAB_H;
        for (int i = 0; i < TAB_KEYS.length; i++) {
            int tabX = x + i * layout.categoryTabStep();
            boolean active = state.page == ScreenPage.EXTRAS
                    ? i == SelectionLayout.EXTRAS_TAB_INDEX
                    : i == state.selectedCategory && state.page == ScreenPage.CHOICES;
            boolean hovered = mouseX >= tabX && mouseX < tabX + tabWidth && mouseY >= y && mouseY < y + tabH;
            SelectionLayout.drawCard(g, tabX, y, tabWidth, tabH, active, hovered, false);
            String label = I18n.get(TAB_KEYS[i]);
            if (i < CATEGORY_COUNT && state.selected[i] >= 0) label = label + " ✓";
            g.drawCenteredString(font, (active ? "§e" : "§f") + GuiDraw.fit(font, label, tabWidth - 8), tabX + tabWidth / 2, y + 6, UiColors.WHITE);
        }
    }

    /**
     * Draws the icon of an option, or the initials of a Void Century race if its texture is missing.
     *
     * @return false if nothing was drawn
     */
    private boolean drawOptionIcon(GuiGraphics g, Object option, int x, int y, int size) {
        if (option instanceof VoidCenturyRace race) {
            if (Minecraft.getInstance().getResourceManager().getResource(race.icon()).isPresent()) {
                GuiDraw.drawIcon(g, race.icon(), x, y, size);
                return true;
            }
            GuiDraw.drawInitials(g, state.font, optionName(option), x + size / 2, y + size / 2, 2);
            return true;
        }
        ResourceLocation icon = MineMineNoMiBridge.icon(option);
        if (icon == null) return false;
        GuiDraw.drawIcon(g, icon, x, y, size);
        return true;
    }

    private void renderDetails(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        Font font = state.font;
        GuiDraw.box(g, x, y, w, h, DETAILS_BG, DETAILS_BORDER);
        List<Object> options = state.choices[state.selectedCategory];
        int index = state.selected[state.selectedCategory];
        boolean chosen = index >= 0 && index < options.size();
        if (!chosen && !options.isEmpty()) {
            index = Math.min(Math.max(0, state.optionPage * layout.optionsPerPage()), options.size() - 1);
        }
        if (index < 0 || index >= options.size()) {
            g.drawCenteredString(font, Component.translatable(LANG + "no_details"), x + w / 2, y + h / 2, TEXT_SOFT);
            return;
        }

        Object option = options.get(index);
        int textX = drawOptionIcon(g, option, x + 12, y + 12, DETAILS_ICON) ? x + 64 : x + 12;
        int textWidth = Math.max(60, w - (textX - x) - 10);
        g.drawString(font, Component.translatable(chosen ? LANG + "details.choice" : LANG + "details.preview").withStyle(ChatFormatting.GOLD),
                textX, y + 12, UiColors.WHITE);
        g.drawWordWrap(font, Component.literal(optionName(option)), textX, y + 25, textWidth, TEXT_TITLE);

        int summaryY = y + 12 + DETAILS_ICON + DETAILS_ICON_GAP;   // below the icon
        VoidCenturyRace voidCenturyRace = option instanceof VoidCenturyRace race ? race : null;
        String summary = voidCenturyRace != null ? I18n.get(LANG + "race.void_century_note")
                : state.selectedCategory == 0 ? MineMineNoMiBridge.factionDescription(option)
                : state.selectedCategory == CATEGORY_STYLE ? styleSummary(option) : "";
        if (!summary.isBlank()) {
            g.drawWordWrap(font, Component.literal(summary), x + 12, summaryY, w - 24, TEXT_SUMMARY);
            summaryY += font.split(Component.literal(summary), w - 24).size() * 10 + 2;
        }
        if (voidCenturyRace != null) {
            // The rest of this method reads Mine Mine no Mi's registry entries
            g.fill(x + 11, summaryY + 2, x + w - 11, summaryY + 3, DETAILS_DIVIDER);
            int nextY = renderTextList(g, LANG + "passives", voidCenturyRace.bonusesKey(), x + 12, summaryY + 9, w - 24, y + h - 8);
            renderTextList(g, LANG + "techniques", voidCenturyRace.techniquesKey(), x + 12, nextY + 7, w - 24, y + h - 8);
            return;
        }
        if (state.selectedCategory == CATEGORY_STYLE) {
            summaryY = renderTppPerks(g, mouseX, mouseY, option, x + 12, summaryY, w - 24);
        }
        for (String detail : MineMineNoMiBridge.choiceDetails(option, state.selectedCategory)) {
            g.drawString(font, "§8" + GuiDraw.fit(font, detail, w - 24), x + 12, summaryY, UiColors.WHITE);
            summaryY += 11;
        }
        g.fill(x + 11, summaryY + 2, x + w - 11, summaryY + 3, DETAILS_DIVIDER);

        int abilityY = summaryY + 9;
        List<MineMineNoMiBridge.ChoiceAbility> techniques = MineMineNoMiBridge.choiceAbilities(option, false);
        List<MineMineNoMiBridge.ChoiceAbility> passives = MineMineNoMiBridge.choiceAbilities(option, true);
        if (state.selectedCategory == CATEGORY_STYLE && techniques.isEmpty() && passives.isEmpty()) {
            techniques = treeAbilities(option);
        }
        abilityY = renderAbilityRows(g, mouseX, mouseY, techniques, LANG + "techniques", x + 12, abilityY, w - 24, y + h - 22);
        if (!passives.isEmpty()) {
            abilityY += 7;
            renderAbilityRows(g, mouseX, mouseY, passives, LANG + "passives", x + 12, abilityY, w - 24, y + h - 22);
        }
    }

    /**
     * Some addon styles (Bludgeon, Twin Barrel) list no abilities in Mine Mine no Mi's character
     * creator: their techniques are taken from our skill tree of that style, top to bottom.
     */
    private static List<MineMineNoMiBridge.ChoiceAbility> treeAbilities(Object option) {
        SkillTreeDef tree = SkillTreeData.trees().get(SkillTreeData.findTreeKey(MineMineNoMiBridge.styleClassKeyOf(option)));
        if (tree == null) return List.of();
        List<MineMineNoMiBridge.ChoiceAbility> abilities = new ArrayList<>();
        tree.nodes.stream()
                .sorted(Comparator.comparingDouble((SkillNode node) -> node.y).thenComparingDouble(node -> node.x))
                .forEach(node -> abilities.add(new MineMineNoMiBridge.ChoiceAbility(node.name, TreeCanvas.abilityIcon(node.icon), node,
                        node.stats.stream().map(stat -> new MineMineNoMiBridge.AbilityStat(stat.label, stat.value)).toList())));
        return abilities;
    }

    /** The Musician has no Mine Mine no Mi texts of its own: a short description. Empty for the other styles. */
    private static String styleSummary(Object option) {
        SharedStyle style = SharedStyle.fromMmnmId(MineMineNoMiBridge.entryId(option));
        return style == SharedStyle.MUSICIAN && !style.linkedMods().isEmpty()
                ? I18n.get(LANG + "style.musician.description") : "";
    }

    /**
     * The bonuses True Prime Piece gives to this style, as the icons of its class screen; hovering one
     * shows its text. Returns the next y.
     */
    private int renderTppPerks(GuiGraphics g, int mouseX, int mouseY, Object option, int x, int y, int width) {
        SharedStyle style = SharedStyle.fromMmnmId(MineMineNoMiBridge.entryId(option));
        if (style == null || !Mods.isLoaded(Mods.TRUE_PRIME_PIECE)) return y;
        List<TppClassPerks.Perk> perks = TppClassPerks.of(style);
        Font font = state.font;
        g.drawString(font, Component.translatable(LANG + "style.tpp_bonuses")
                .withStyle(ChatFormatting.GOLD), x, y + 2, UiColors.WHITE);
        y += 13;
        int perRow = Math.max(1, width / PERK_STEP);
        for (int i = 0; i < perks.size(); i++) {
            TppClassPerks.Perk perk = perks.get(i);
            int iconX = x + (i % perRow) * PERK_STEP;
            int iconY = y + (i / perRow) * PERK_STEP;
            boolean hovered = mouseX >= iconX - 2 && mouseX < iconX + PERK_ICON + 2 && mouseY >= iconY - 2 && mouseY < iconY + PERK_ICON + 2;
            if (hovered) {
                g.fill(iconX - 2, iconY - 2, iconX + PERK_ICON + 2, iconY + PERK_ICON + 2, ROW_HOVER_BG);
                g.renderOutline(iconX - 2, iconY - 2, PERK_ICON + 4, PERK_ICON + 4, ROW_HOVER_BORDER);
                state.hoveredTooltip = List.copyOf(font.split(Component.translatable(perk.textKey()),
                        Math.min(TOOLTIP_MAX_W, state.screenWidth - 24)));
            }
            int offset = (PERK_ICON - perk.size()) / 2;
            g.blit(perk.icon(), iconX + offset, iconY + offset, 0, 0, perk.size(), perk.size(), perk.size(), perk.textureHeight());
        }
        return y + ((perks.size() + perRow - 1) / perRow) * PERK_STEP + 2;
    }


    /** Draws a heading and the lines of a translated text as a bulleted list; returns the next y. */
    private int renderTextList(GuiGraphics g, String headingKey, String textKey, int x, int y, int width, int bottom) {
        Font font = state.font;
        if (y + font.lineHeight > bottom) return y;
        g.drawString(font, Component.translatable(headingKey).withStyle(ChatFormatting.GOLD), x, y, UiColors.WHITE);
        y += 12;
        for (String line : I18n.get(textKey).split("\n")) {
            boolean first = true;
            for (FormattedCharSequence row : font.split(Component.literal(line), width - BULLET_INDENT)) {
                if (y + font.lineHeight > bottom) return y;
                if (first) g.drawString(font, "\u2022", x, y, UiColors.WHITE);
                g.drawString(font, row, x + BULLET_INDENT, y, TEXT_SUMMARY);
                first = false;
                y += 10;
            }
            y += 1;
        }
        return y;
    }

    private int renderAbilityRows(GuiGraphics g, int mouseX, int mouseY, List<MineMineNoMiBridge.ChoiceAbility> abilities,
                                  String headingKey, int x, int y, int width, int bottom) {
        if (abilities.isEmpty() || y >= bottom) return y;
        Font font = state.font;
        g.drawString(font, Component.translatable(headingKey).withStyle(ChatFormatting.GOLD), x, y, UiColors.WHITE);
        y += 11;
        for (MineMineNoMiBridge.ChoiceAbility ability : abilities) {
            if (y + ABILITY_ICON > bottom) break;
            boolean rowHover = mouseX >= x && mouseX <= x + width && mouseY >= y - 2 && mouseY < y + 18;
            if (rowHover) {
                g.fill(x - 2, y - 2, x + width + 2, y + 18, ROW_HOVER_BG);
                g.renderOutline(x - 2, y - 2, width + 4, 20, ROW_HOVER_BORDER);
                state.hoveredTooltip = tooltips.computeIfAbsent(ability.core(), core -> abilityTooltip(ability));
            }
            ResourceLocation icon = ability.icon();
            if (icon != null) GuiDraw.drawIcon(g, icon, x, y - 2, ABILITY_ICON);
            int textX = x + (icon == null ? 0 : 21);
            int textWidth = Math.max(30, width - (textX - x));
            g.drawString(font, "§f" + GuiDraw.fit(font, ability.name(), textWidth), textX, y + 2, UiColors.WHITE);
            y += ABILITY_ROW_H;
        }
        return y;
    }

    private List<FormattedCharSequence> abilityTooltip(MineMineNoMiBridge.ChoiceAbility ability) {
        List<Component> components = new ArrayList<>();
        components.add(Component.literal(ability.name()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        MmnmAbilityTooltips.Texts texts = MmnmAbilityTooltips.read(ability.core(), Minecraft.getInstance().player);
        if (ability.core() instanceof SkillNode node && node.desc != null && !node.desc.isBlank()) {
            components.add(Component.literal(node.desc).withStyle(ChatFormatting.GRAY));
        }
        for (Component line : texts.description()) {
            components.add(Component.empty().withStyle(ChatFormatting.GRAY).append(line));
        }
        List<Component> stats = new ArrayList<>(texts.stats());
        if (texts.isEmpty()) {
            for (MineMineNoMiBridge.AbilityStat stat : ability.fallbackStats()) {
                stats.add(Component.literal(stat.label() + ": ").withStyle(ChatFormatting.GRAY)
                        .append(Component.literal(stat.value()).withStyle(ChatFormatting.WHITE)));
            }
        }
        if (!stats.isEmpty()) {
            components.add(Component.empty());
            components.add(Component.translatable(LANG + "ability_stats").withStyle(ChatFormatting.GOLD, ChatFormatting.UNDERLINE));
            components.addAll(stats);
        }
        List<FormattedCharSequence> wrapped = new ArrayList<>();
        for (Component component : components) {
            wrapped.addAll(state.font.split(component, Math.min(TOOLTIP_MAX_W, state.screenWidth - 24)));
        }
        return List.copyOf(wrapped);
    }

    // ==========================================
    // INPUT
    // ==========================================

    /** Category tab click: switches category, or opens the extras page. */
    public boolean clickTab(double mouseX, double mouseY) {
        int x = layout.categoryTabX();
        int y = layout.categoryTabY();
        int tabWidth = layout.categoryTabWidth();
        for (int i = 0; i < SelectionLayout.CATEGORY_TAB_COUNT; i++) {
            int tabX = x + i * layout.categoryTabStep();
            if (mouseX >= tabX && mouseX < tabX + tabWidth && mouseY >= y && mouseY < y + SelectionLayout.CATEGORY_TAB_H) {
                if (i == SelectionLayout.EXTRAS_TAB_INDEX) {
                    state.page = ScreenPage.EXTRAS;
                    state.selectedExtra = 0;
                } else {
                    state.page = ScreenPage.CHOICES;
                    state.selectedCategory = i;
                    state.optionPage = 0;
                }
                rebuild.run();
                return true;
            }
        }
        return false;
    }

    /** Option card click: selects the option if the category is still to be chosen. */
    public boolean clickCard(double mouseX, double mouseY) {
        List<Object> options = state.choices[state.selectedCategory];
        int perPage = layout.optionsPerPage();
        int start = state.optionPage * perPage;
        int cols = layout.choiceColumns();
        int cardWidth = layout.choiceCardWidth();
        int visible = Math.min(perPage, options.size() - start);
        for (int local = 0; local < visible; local++) {
            int cardX = layout.choiceGridX() + (local % cols) * (cardWidth + SelectionLayout.CARD_GAP);
            int cardY = layout.choiceGridY() + (local / cols) * (SelectionLayout.CARD_HEIGHT + SelectionLayout.CARD_GAP);
            if (mouseX < cardX || mouseX >= cardX + cardWidth || mouseY < cardY || mouseY >= cardY + SelectionLayout.CARD_HEIGHT) continue;
            Player player = Minecraft.getInstance().player;
            if (player == null || !MineMineNoMiBridge.getMissing(player)[state.selectedCategory]) return true;
            state.selected[state.selectedCategory] = start + local;
            rebuild.run();
            return true;
        }
        return false;
    }
}
