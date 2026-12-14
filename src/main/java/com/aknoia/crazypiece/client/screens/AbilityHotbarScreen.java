package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.gui.UiSounds;
import com.aknoia.crazypiece.client.hud.AbilityHotbarOverlay;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.ability.AbilityView;
import com.aknoia.crazypiece.integration.ability.IconRef;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.AbilityInfo;
import com.aknoia.crazypiece.integration.mmnm.MMNMAbilityProvider;
import com.aknoia.crazypiece.integration.tpp.TPPAbilityProvider;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketRequestTechniques;
import com.aknoia.crazypiece.registry.AbilityRegistry;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Full screen editor of the unified ability hotbar: pick a slot, then click an unlocked
 * active ability to assign it. The MinePiece techniques that need a higher bounty are listed
 * too, greyed out and not assignable. Everything is hand-drawn and hit-tested from the layout.
 */
public class AbilityHotbarScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 660;
    private static final int MIN_FIT_HEIGHT = 380;

    private static final String LANG = "gui.crazypiece.ability_hotbar.";

    // Layout
    private static final int TOPBAR_H = 44;
    private static final int SLOT_GAP = 3;
    private static final int MIN_SLOT_SIZE = 26;
    private static final int MAX_SLOT_SIZE = 40;
    private static final int ROW_H = 24;
    private static final int ROW_STEP = 27;
    private static final int FOOTER_H = 34;
    private static final int MARGIN = 10;
    private static final int COLUMN_GAP = 8;
    private static final float INSPECTOR_WIDTH_RATIO = 0.28f;
    private static final int MIN_INSPECTOR_W = 170;
    private static final int MAX_INSPECTOR_W = 340;
    private static final int FILTER_PADDING = 12;
    private static final int FILTER_GAP = 4;
    private static final int FILTER_H = 18;
    private static final int FILTER_ROW_STEP = 21;
    /** Room kept for the ability count to the right of the filters. */
    private static final int COUNT_W = 66;
    private static final int ROW_ICON_SIZE = 18;
    private static final int ROW_BADGE_W = 58;
    private static final int INSPECTOR_ICON_BOX = 44;
    private static final int INSPECTOR_ICON = 32;
    private static final int INSPECTOR_INITIALS_SCALE = 2;
    private static final int LINE_H = 10;
    private static final int SCROLLBAR_W = 4;
    private static final int MIN_THUMB_H = 14;

    // Colors used only by this screen
    private static final int PASSIVE_ROW_BG = 0xFF161C20;
    private static final int PASSIVE_ROW_BORDER = 0xFF2F3A40;
    private static final int LOCKED_ROW_BG = 0xFF14181B;
    private static final int EQUIPPED_TEXT = 0xFF9BE0AD;
    private static final int PASSIVE_PILL_BG = 0xFF2A2517;
    private static final int CLEAR_BG_HOVER = 0xFF4A2B2B;
    private static final int SCROLL_THUMB = 0xFF927441;

    /** What the inspector shows: the hovered row/slot, or the selected slot. */
    private record Inspect(String name, boolean passive, String source, IconRef icon,
                           List<Component> description, List<Component> stats) {}

    /** Tabs above the list. The ones of a mod are shown only if that mod is installed. */
    private enum FilterMode {
        ALL("filter.all", null, null),
        MINE_PIECE("filter.minepiece", Mods.MINE_PIECE, MinePieceAbilityProvider.SOURCE),
        TRUE_PRIME_PIECE("filter.trueprimepiece", Mods.TRUE_PRIME_PIECE, TPPAbilityProvider.SOURCE),
        MINE_MINE_NO_MI("filter.mineminenomi", Mods.MINE_MINE_NO_MI, MMNMAbilityProvider.SOURCE),
        PASSIVE("filter.passive", null, null);

        final String langKey;
        private final String modId;
        private final String source;

        FilterMode(String langSuffix, String modId, String source) {
            this.langKey = LANG + langSuffix;
            this.modId = modId;
            this.source = source;
        }

        boolean isAvailable() {
            return modId == null || Mods.isLoaded(modId);
        }

        boolean accepts(AbilityView ability) {
            if (this == PASSIVE) return ability.passive();
            return source == null || source.equals(ability.source());
        }
    }

    private record FilterTab(FilterMode mode, HitBox box) {}

    private int selectedSlot = 0;
    private int scrollOffset = 0;
    private FilterMode filterMode = FilterMode.ALL;
    private List<FilterTab> filterTabs = List.of();
    private List<AbilityView> allShown = List.of();
    private List<AbilityView> visibleAbilities = List.of();

    public AbilityHotbarScreen() {
        super(Component.translatable(LANG + "title"));
    }

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        super.init();
        filterTabs = layoutFilters();
        // MinePiece techniques come from the server: the list is rebuilt again when they arrive
        if (Mods.isLoaded(Mods.MINE_PIECE)) ModNetwork.sendToServer(new PacketRequestTechniques());
        onAbilitiesChanged();
    }

    /** Rebuilds the list from the abilities the player has now. */
    public void onAbilitiesChanged() {
        Player player = Minecraft.getInstance().player;
        AbilityRegistry.refresh(player);
        allShown = AbilityRegistry.getAll().stream().filter(AbilityHotbarScreen::isShown).toList();
        AbilityHotbarOverlay.resolveFrom(AbilityRegistry.getUnlocked());
        applyFilter();
    }

    /** The unlocked abilities, and the locked MinePiece techniques so the player sees what the bounty will unlock. */
    private static boolean isShown(AbilityView ability) {
        return ability.unlocked()
                || (MinePieceAbilityProvider.SOURCE.equals(ability.source()) && ability.lockReason() != null);
    }

    private void applyFilter() {
        visibleAbilities = allShown.stream().filter(filterMode::accepts).toList();
        scrollOffset = Mth.clamp(scrollOffset, 0, maxOffset());
    }

    // ==========================================
    // LAYOUT (the panel covers the whole window)
    // ==========================================

    private int panelW() { return width; }
    private int panelH() { return height; }
    private int left() { return 0; }
    private int top() { return 0; }

    private int inspectorW() {
        return Mth.clamp(Math.round(width * INSPECTOR_WIDTH_RATIO), MIN_INSPECTOR_W, MAX_INSPECTOR_W);
    }

    private int slotSize() {
        return Mth.clamp((colW() - 40) / Math.max(1, AbilityHotbarOverlay.SLOTS) - SLOT_GAP, MIN_SLOT_SIZE, MAX_SLOT_SIZE);
    }

    private int barH() { return slotSize() + 18; }

    private int colX() { return left() + MARGIN; }
    private int inspectorX() { return left() + panelW() - inspectorW() - MARGIN; }
    private int colW() { return inspectorX() - colX() - COLUMN_GAP; }
    private int contentY() { return top() + TOPBAR_H + 8; }
    private int layoutBottom() { return top() + panelH() - FOOTER_H; }
    private int filterY() { return contentY() + barH() + 6; }
    private int filterRowsH() { return filterTabs.isEmpty() ? 0 : filterTabs.get(filterTabs.size() - 1).box().bottom() - filterY(); }
    private int listY() { return filterY() + filterRowsH() + 6; }
    private int visibleRows() { return Math.max(1, (layoutBottom() - listY() + (ROW_STEP - ROW_H)) / ROW_STEP); }
    private int maxOffset() { return Math.max(0, visibleAbilities.size() - visibleRows()); }

    private HitBox slotRect(int i) {
        int slots = AbilityHotbarOverlay.SLOTS;
        int size = slotSize();
        int totalW = slots * size + (slots - 1) * SLOT_GAP;
        int startX = colX() + (colW() - totalW) / 2;
        return new HitBox(startX + i * (size + SLOT_GAP), contentY() + (barH() - size) / 2, size, size);
    }

    /** Places the tabs side by side, going to a new line when they do not fit (narrow windows). */
    private List<FilterTab> layoutFilters() {
        List<FilterTab> tabs = new ArrayList<>();
        int right = colX() + colW() - COUNT_W;
        int x = colX();
        int y = filterY();
        for (FilterMode mode : FilterMode.values()) {
            if (!mode.isAvailable()) continue;
            int w = font.width(Component.translatable(mode.langKey)) + FILTER_PADDING;
            if (x > colX() && x + w > right) {
                x = colX();
                y += FILTER_ROW_STEP;
            }
            tabs.add(new FilterTab(mode, new HitBox(x, y, w, FILTER_H)));
            x += w + FILTER_GAP;
        }
        return tabs;
    }

    private HitBox rowRect(int row) {
        return new HitBox(colX(), listY() + row * ROW_STEP, colW() - 10, ROW_H);
    }

    private HitBox clearRect() {
        return new HitBox(inspectorX() + 10, layoutBottom() - 30, inspectorW() - 20, 20);
    }

    private HitBox backRect() {
        return new HitBox(left() + 10, top() + panelH() - 26, 96, 18);
    }

    // ==========================================
    // RENDER
    // ==========================================

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        int x = left();
        int y = top();
        int w = panelW();
        int h = panelH();

        GuiDraw.drawFrame(g, x, y, w, h);
        renderTopbar(g, x, y, w);

        Inspect hovered = renderLeftColumn(g, mouseX, mouseY);
        renderInspector(g, mouseX, mouseY, hovered);
        renderFooter(g, mouseX, mouseY, x, y, w, h);

        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderTopbar(GuiGraphics g, int x, int y, int w) {
        GuiDraw.drawBrandHeader(g, font, x, y, w, TOPBAR_H,
                Component.translatable(LANG + "header"), Component.translatable(LANG + "subheader"));

        // Right badge: selected slot and number of filled slots
        int equipped = 0;
        for (int i = 0; i < AbilityHotbarOverlay.SLOTS; i++) {
            if (AbilityHotbarOverlay.getSlot(i) != null) equipped++;
        }
        String badge = I18n.get(LANG + "badge", GuiDraw.slotLabel(selectedSlot), equipped, AbilityHotbarOverlay.SLOTS);
        int badgeW = font.width(badge) + 24;
        int badgeH = 26;
        int badgeX = x + w - badgeW - 14;
        int badgeY = y + (TOPBAR_H - badgeH) / 2;
        GuiDraw.box(g, badgeX, badgeY, badgeW, badgeH, UiColors.BADGE_BG, UiColors.BADGE_BORDER);
        g.drawString(font, "◆", badgeX + 8, badgeY + 9, UiColors.BADGE_DIAMOND);
        g.drawString(font, badge, badgeX + 20, badgeY + 9, UiColors.GOLD_PALE);
    }

    /** Draws the slot bar, the filter tabs and the ability list; returns the hovered entry. */
    private Inspect renderLeftColumn(GuiGraphics g, int mouseX, int mouseY) {
        Inspect hovered = null;
        int cx = colX();
        int cw = colW();

        // Slot bar
        int barY = contentY();
        GuiDraw.box(g, cx, barY, cw, barH(), UiColors.HEADER_BG, UiColors.TOOLBAR_BORDER);

        for (int i = 0; i < AbilityHotbarOverlay.SLOTS; i++) {
            HitBox s = slotRect(i);
            boolean sel = i == selectedSlot;
            boolean hov = s.contains(mouseX, mouseY);
            AbilityView entry = AbilityHotbarOverlay.getSlot(i);

            if (sel) g.fill(s.x() - 2, s.y() - 2, s.right() + 2, s.bottom() + 2, UiColors.SELECTION_GLOW);
            int fill = entry != null ? UiColors.SLOT_FILLED_FILL : hov ? UiColors.HOVER_FILL : UiColors.SLOT_EMPTY_FILL;
            int border = sel ? UiColors.GOLD : entry != null ? UiColors.UNLOCKED : hov ? UiColors.CYAN : UiColors.LOCKED_BORDER;
            GuiDraw.box(g, s, fill, border);

            if (entry != null && entry.icon() != null) {
                GuiDraw.drawIcon(g, entry.icon().texture(), s.x() + 4, s.y() + 4, s.w() - 8);
            } else if (entry != null) {
                // A little lower than the center: the slot number is in the top left corner
                GuiDraw.drawInitials(g, font, entry.name().getString(), s.x() + s.w() / 2 + 1, s.y() + s.h() / 2 + 3, 1);
            }
            g.drawString(font, GuiDraw.slotLabel(i), s.x() + 3, s.y() + 3, sel ? UiColors.GOLD_PALE : UiColors.TEXT_SECONDARY, true);

            if (hov && entry != null) {
                hovered = new Inspect(entry.name().getString(), false, slotSource(i), entry.icon(), entry.description(), entry.stats());
            }
        }

        // Filters: one tab per mod, plus all and passive
        for (FilterTab tab : filterTabs) {
            HitBox f = tab.box();
            boolean active = filterMode == tab.mode();
            boolean hov = f.contains(mouseX, mouseY);
            int fill = active ? UiColors.TAB_BG_ACTIVE : hov ? UiColors.HOVER_FILL : UiColors.TAB_BG;
            int border = active ? UiColors.CYAN : hov ? UiColors.CYAN_MUTED : UiColors.TAB_BORDER;
            int color = active ? UiColors.CYAN_PALE : UiColors.BUTTON_TEXT;
            GuiDraw.box(g, f, fill, border);
            g.drawCenteredString(font, Component.translatable(tab.mode().langKey), f.x() + f.w() / 2, f.y() + 5, color);
        }
        String count = I18n.get(LANG + "count", visibleAbilities.size());
        g.drawString(font, count, cx + cw - font.width(count) - 2, filterY() + 5, UiColors.TEXT_LABEL);

        // Ability list
        int listTop = listY();
        int rows = visibleRows();
        int listH = rows * ROW_STEP - (ROW_STEP - ROW_H);
        GuiDraw.box(g, cx, listTop - 3, cw, listH + 6, UiColors.CANVAS_BG, UiColors.CANVAS_BORDER);

        if (visibleAbilities.isEmpty()) {
            g.drawCenteredString(font, Component.translatable(LANG + "empty"), cx + cw / 2, listTop + listH / 2 - 4, UiColors.TEXT_MUTED);
        }

        for (int row = 0; row < rows; row++) {
            int idx = scrollOffset + row;
            if (idx >= visibleAbilities.size()) break;
            AbilityView ab = visibleAbilities.get(idx);
            HitBox r = rowRect(row);
            boolean hov = r.contains(mouseX, mouseY);
            boolean passive = ab.passive();
            boolean locked = !ab.unlocked();
            int equippedAt = slotOf(ab);

            int fill = passive ? PASSIVE_ROW_BG : locked ? LOCKED_ROW_BG : hov ? UiColors.HOVER_FILL : UiColors.CARD_BG;
            int border = passive ? PASSIVE_ROW_BORDER : locked ? UiColors.LOCKED_BORDER
                    : equippedAt >= 0 ? UiColors.UNLOCKED : hov ? UiColors.CYAN : UiColors.CARD_BORDER;
            GuiDraw.box(g, r.x() + 3, r.y(), r.w() - 6, r.h(), fill, border);

            // Icon ring
            int ringX = r.x() + 8;
            int ringY = r.y() + (ROW_H - ROW_ICON_SIZE) / 2;
            GuiDraw.box(g, ringX, ringY, ROW_ICON_SIZE, ROW_ICON_SIZE, UiColors.ICON_BOX_BG,
                    passive || locked ? UiColors.LOCKED_BORDER : UiColors.ICON_BOX_BORDER);
            if (ab.icon() != null) {
                GuiDraw.drawIcon(g, ab.icon().texture(), ringX + 1, ringY + 1, ROW_ICON_SIZE - 2);
            } else {
                GuiDraw.drawInitials(g, font, ab.name().getString(), ringX + ROW_ICON_SIZE / 2, ringY + ROW_ICON_SIZE / 2, 1);
            }

            // Name
            int textX = ringX + ROW_ICON_SIZE + 7;
            String name = GuiDraw.fit(font, ab.name().getString(), r.w() - (textX - r.x()) - ROW_BADGE_W - 12);
            g.drawString(font, name, textX, r.y() + 8, passive || locked ? UiColors.TEXT_DISABLED : UiColors.TEXT);

            // Type badge on the right
            String typeText = passive ? I18n.get(LANG + "type.passive")
                    : locked ? I18n.get(LANG + "type.locked")
                    : equippedAt >= 0 ? I18n.get(LANG + "type.slot", GuiDraw.slotLabel(equippedAt))
                    : I18n.get(LANG + "type.active");
            int typeColor = passive ? UiColors.GOLD : locked ? UiColors.TEXT_DISABLED
                    : equippedAt >= 0 ? EQUIPPED_TEXT : UiColors.AVAILABLE;
            g.drawString(font, typeText, r.right() - 10 - font.width(typeText), r.y() + 8, typeColor);

            if (hov) {
                String source = I18n.get(passive ? LANG + "source.passive" : locked ? LANG + "source.locked" : LANG + "source.active");
                hovered = new Inspect(ab.name().getString(), passive, source, ab.icon(), ab.description(), ab.stats());
            }
        }

        // Scrollbar
        int max = maxOffset();
        if (max > 0) {
            int trackX = cx + cw - 7;
            g.fill(trackX, listTop, trackX + SCROLLBAR_W, listTop + listH, UiColors.BUTTON_BG);
            int thumbH = Math.max(MIN_THUMB_H, listH * rows / visibleAbilities.size());
            int thumbY = listTop + (listH - thumbH) * scrollOffset / max;
            g.fill(trackX, thumbY, trackX + SCROLLBAR_W, thumbY + thumbH, SCROLL_THUMB);
        }

        return hovered;
    }

    private void renderInspector(GuiGraphics g, int mouseX, int mouseY, Inspect hovered) {
        int x = inspectorX();
        int y = contentY();
        int w = inspectorW();
        int h = layoutBottom() - y;

        GuiDraw.drawInspectorFrame(g, font, x, y, w, h, Component.translatable(LANG + "inspector.title"));

        // Show the hovered element, otherwise the selected slot
        Inspect target = hovered;
        if (target == null) {
        	AbilityView sel = AbilityHotbarOverlay.getSlot(selectedSlot);
            if (sel != null) {
                target = new Inspect(sel.name().getString(), false, slotSource(selectedSlot), sel.icon(), sel.description(), sel.stats());
            }
        }

        if (target == null) {
            g.drawCenteredString(font, Component.translatable(LANG + "slot_empty", GuiDraw.slotLabel(selectedSlot)),
                    x + w / 2, y + h / 2 - 12, UiColors.TEXT_MUTED);
            g.drawCenteredString(font, Component.translatable(LANG + "choose"), x + w / 2, y + h / 2 + 2, UiColors.TEXT_FAINT);
        } else {
            renderInspectTarget(g, target, x, y, w);
        }

        // Clear slot button
        HitBox c = clearRect();
        boolean canClear = AbilityHotbarOverlay.getSlot(selectedSlot) != null;
        boolean hov = canClear && c.contains(mouseX, mouseY);
        g.fill(x + 10, c.y() - 6, x + w - 10, c.y() - 5, UiColors.DIVIDER);
        int fill = !canClear ? UiColors.BUTTON_DISABLED_BG : hov ? CLEAR_BG_HOVER : UiColors.DANGER_BG;
        int border = !canClear ? UiColors.BUTTON_DISABLED_BORDER : UiColors.DANGER_BORDER;
        int color = !canClear ? UiColors.TEXT_DISABLED : UiColors.DANGER_TEXT;
        GuiDraw.box(g, c, fill, border);
        g.drawCenteredString(font, Component.translatable(LANG + "clear_slot", GuiDraw.slotLabel(selectedSlot)),
                c.x() + c.w() / 2, c.y() + 6, color);
    }

    private void renderInspectTarget(GuiGraphics g, Inspect target, int x, int y, int w) {
        // Source pill
        GuiDraw.drawPill(g, font, target.source(), x + w - 8, y + 5,
                target.passive() ? PASSIVE_PILL_BG : UiColors.PILL_AVAILABLE_BG,
                target.passive() ? UiColors.BADGE_BORDER : UiColors.PILL_AVAILABLE_BORDER,
                target.passive() ? UiColors.GOLD_PALE : UiColors.PILL_AVAILABLE_TEXT);

        // Big icon
        int boxX = x + w / 2 - INSPECTOR_ICON_BOX / 2;
        int boxY = y + GuiDraw.INSPECTOR_HEAD_H + 10;
        GuiDraw.drawIconBox(g, boxX, boxY, INSPECTOR_ICON_BOX);
        if (target.icon() != null) {
            GuiDraw.drawIcon(g, target.icon().texture(), boxX + 6, boxY + 6, INSPECTOR_ICON);
        } else {
            GuiDraw.drawInitials(g, font, target.name(), boxX + INSPECTOR_ICON_BOX / 2, boxY + INSPECTOR_ICON_BOX / 2, INSPECTOR_INITIALS_SCALE);
        }

        int cy = boxY + INSPECTOR_ICON_BOX + 8;
        g.drawCenteredString(font, GuiDraw.fit(font, target.name(), w - 16), x + w / 2, cy, UiColors.TEXT);
        cy += 14;
        GuiDraw.divider(g, x + 10, x + w - 10, cy);
        cy += 8;

        int limit = layoutBottom() - 38;
        List<Component> desc = target.description();
        List<Component> stats = target.stats();

        if ((desc == null || desc.isEmpty()) && (stats == null || stats.isEmpty())) {
            g.drawString(font, Component.translatable(LANG + "no_description"), x + 12, cy, UiColors.TEXT_DISABLED);
            return;
        }

        // Description
        if (desc != null) {
            for (Component line : desc) {
                for (FormattedCharSequence seq : font.split(line, w - 24)) {
                    if (cy + 9 > limit) return;
                    g.drawString(font, seq, x + 12, cy, UiColors.TEXT_BODY);
                    cy += LINE_H;
                }
            }
        }

        // Stats
        if (stats != null && !stats.isEmpty()) {
            cy += 4;
            if (cy + 9 > limit) return;
            g.drawString(font, Component.translatable(LANG + "stats").withStyle(ChatFormatting.YELLOW, ChatFormatting.UNDERLINE),
                    x + 12, cy, UiColors.WHITE);
            cy += 12;

            for (Component line : stats) {
                for (FormattedCharSequence seq : font.split(line, w - 24)) {
                    if (cy + 9 > limit) return;
                    g.drawString(font, seq, x + 12, cy, UiColors.WHITE);
                    cy += LINE_H;
                }
            }
        }
    }

    private void renderFooter(GuiGraphics g, int mouseX, int mouseY, int x, int y, int w, int h) {
        HitBox back = backRect();
        GuiDraw.drawButton(g, font, back, Component.translatable(LANG + "back"), back.contains(mouseX, mouseY));
        String hint = I18n.get(LANG + "hint");
        g.drawCenteredString(font, GuiDraw.fit(font, hint, w - 200), x + w / 2, y + h - 21, UiColors.TEXT_FAINT);
    }

    // ==========================================
    // INPUT
    // ==========================================

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Hotbar slots (right click clears)
        for (int i = 0; i < AbilityHotbarOverlay.SLOTS; i++) {
            if (slotRect(i).contains(mouseX, mouseY)) {
                selectedSlot = i;
                if (button == 1) AbilityHotbarOverlay.clearSlot(i);
                UiSounds.click();
                return true;
            }
        }

        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);

        // Filters
        for (FilterTab tab : filterTabs) {
            if (tab.box().contains(mouseX, mouseY)) {
                filterMode = tab.mode();
                scrollOffset = 0;
                applyFilter();
                UiSounds.click();
                return true;
            }
        }

        // Ability list
        for (int row = 0; row < visibleRows(); row++) {
            int idx = scrollOffset + row;
            if (idx >= visibleAbilities.size()) break;
            if (rowRect(row).contains(mouseX, mouseY)) {
            	AbilityView ab = visibleAbilities.get(idx);
                if (!ab.passive() && ab.unlocked()) {
                    AbilityHotbarOverlay.setSlot(selectedSlot,
                            new AbilityView(ab.id(), ab.source(), ab.passive(), ab.name(), ab.icon(), ab.description(), ab.stats(), ab.unlocked(), ab.lockReason()));
                    UiSounds.click();
                }
                return true;
            }
        }

        // Clear slot
        if (AbilityHotbarOverlay.getSlot(selectedSlot) != null && clearRect().contains(mouseX, mouseY)) {
            AbilityHotbarOverlay.clearSlot(selectedSlot);
            UiSounds.click();
            return true;
        }

        // Footer
        if (backRect().contains(mouseX, mouseY)) {
            Minecraft.getInstance().setScreen(new StatsScreen());
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        if (maxOffset() > 0) {
            scrollOffset = Mth.clamp(scrollOffset - (int) Math.signum(delta), 0, maxOffset());
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode >= GLFW.GLFW_KEY_1 && keyCode <= GLFW.GLFW_KEY_9) {
            selectedSlot = Math.min(keyCode - GLFW.GLFW_KEY_1, AbilityHotbarOverlay.SLOTS - 1);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_0) {
            selectedSlot = AbilityHotbarOverlay.SLOTS - 1;
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ==========================================
    // UTILITY
    // ==========================================

    private static String slotSource(int slot) {
        return I18n.get(LANG + "slot", GuiDraw.slotLabel(slot));
    }

    /** Index of the slot the ability is equipped in, or -1. */
    private int slotOf(AbilityView ab) {
        for (int i = 0; i < AbilityHotbarOverlay.SLOTS; i++) {
        	AbilityView e = AbilityHotbarOverlay.getSlot(i);
            if (e != null && Objects.equals(e.id(), ab.id())) return i;
        }
        return -1;
    }

    @Override
    public void removed() {
        super.removed();
        GuiScaleFit.restore();
    }
}
