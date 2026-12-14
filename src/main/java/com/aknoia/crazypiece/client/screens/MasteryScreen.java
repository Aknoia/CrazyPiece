package com.aknoia.crazypiece.client.screens;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.client.gui.GuiScaleFit;
import com.aknoia.crazypiece.client.gui.HitBox;
import com.aknoia.crazypiece.client.gui.UiColors;
import com.aknoia.crazypiece.client.gui.UiSounds;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.tpp.TppMastery;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * True Prime Piece's masteries, in the same style as {@link HakiScreen}: a card for each fighting
 * style and one for the player's TPP fruit, with level and exp bar. The values are read from TPP's
 * own player variables, which TPP keeps synced. Reachable from the Mastery tab of {@link StatsScreen}.
 */
public class MasteryScreen extends Screen {
    /** Smallest size, in GUI pixels, the screen needs: below it the GUI scale is lowered (see {@link GuiScaleFit}). */
    private static final int MIN_FIT_WIDTH = 440;
    private static final int MIN_FIT_HEIGHT = 270;

    private static final int MAX_WIDTH = 420;
    private static final int MAX_HEIGHT = 250;
    private static final int SCREEN_MARGIN = 4;
    private static final int HEADER_H = 36;
    private static final int PADDING = 8;
    private static final int GAP = 6;
    private static final int COLUMNS = 2;
    private static final int ROWS = 3;
    private static final int CARD_PADDING = 6;
    private static final int ACCENT_W = 2;
    private static final int BAR_H = 6;
    private static final int FOOTER_H = 12;

    private static final int BACK_W = 82;
    private static final int BACK_H = 18;

    private static final int ACCENT_STYLE = 0xFFE0A84F;
    private static final int ACCENT_FRUIT = 0xFFB46FE0;
    private static final DecimalFormat EXP_FORMAT =
            new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    public MasteryScreen() {
        super(Component.translatable("gui.crazypiece.mastery.title"));
    }

    private HitBox frame() {
        int w = Math.min(MAX_WIDTH, this.width - 2 * SCREEN_MARGIN);
        int h = Math.min(MAX_HEIGHT, this.height - 2 * SCREEN_MARGIN);
        return new HitBox((this.width - w) / 2, (this.height - h) / 2, w, h);
    }

    private HitBox backButton() {
        HitBox f = frame();
        return new HitBox(f.right() - PADDING - BACK_W, f.y() + (HEADER_H - BACK_H) / 2, BACK_W, BACK_H);
    }

    private HitBox card(int index) {
        HitBox f = frame();
        int top = f.y() + HEADER_H + PADDING;
        int w = (f.w() - 2 * PADDING - (COLUMNS - 1) * GAP) / COLUMNS;
        int h = (f.bottom() - PADDING - FOOTER_H - top - (ROWS - 1) * GAP) / ROWS;
        return new HitBox(f.x() + PADDING + (index % COLUMNS) * (w + GAP), top + (index / COLUMNS) * (h + GAP), w, h);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && backButton().contains(mouseX, mouseY)) {
            UiSounds.click();
            Minecraft.getInstance().setScreen(new StatsScreen());
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float pt) {
        this.renderBackground(g);

        HitBox f = frame();
        GuiDraw.drawFrame(g, f.x(), f.y(), f.w(), f.h());
        GuiDraw.drawBrandHeader(g, this.font, f.x(), f.y(), f.w(), HEADER_H,
                Component.translatable("gui.crazypiece.mastery.title"), Component.translatable("gui.crazypiece.mastery.hint"));
        HitBox back = backButton();
        GuiDraw.drawButton(g, this.font, back, Component.translatable("gui.crazypiece.haki.back"), back.contains(mouseX, mouseY));

        Minecraft mc = Minecraft.getInstance();
        List<TppMastery.Entry> entries = Mods.isLoaded(Mods.TRUE_PRIME_PIECE) && mc.player != null
                ? TppMastery.read(mc.player) : List.of();
        if (entries.isEmpty()) {
            g.drawCenteredString(this.font, Component.translatable("gui.crazypiece.mastery.no_mod"),
                    f.x() + f.w() / 2, f.y() + f.h() / 2, UiColors.TEXT_MUTED);
        } else {
            for (int i = 0; i < entries.size() && i < COLUMNS * ROWS; i++) {
                renderCard(g, entries.get(i), card(i));
            }
            g.drawCenteredString(this.font, GuiDraw.fit(this.font,
                            Component.translatable("gui.crazypiece.mastery.footer").getString(), f.w() - 2 * PADDING),
                    f.x() + f.w() / 2, f.bottom() - PADDING - this.font.lineHeight + 1, UiColors.TEXT_MUTED);
        }
        super.render(g, mouseX, mouseY, pt);
    }

    /** Name and level on top, exp bar with its numbers below. */
    private void renderCard(GuiGraphics g, TppMastery.Entry entry, HitBox b) {
        int accent = entry.fruit() != null ? ACCENT_FRUIT : ACCENT_STYLE;
        GuiDraw.box(g, b, entry.active() ? UiColors.TAB_BG_ACTIVE : UiColors.CARD_BG, entry.active() ? accent : UiColors.CARD_BORDER);
        g.fill(b.x() + 1, b.y() + 1, b.x() + 1 + ACCENT_W, b.bottom() - 1, accent);

        int x = b.x() + CARD_PADDING + ACCENT_W;
        int right = b.right() - CARD_PADDING;
        int y = b.y() + CARD_PADDING;
        Component name = entry.fruit() != null
                ? Component.translatable("gui.crazypiece.mastery.fruit", entry.fruit())
                : Component.translatable("gui.crazypiece.mastery.style." + entry.key());
        g.drawString(this.font, GuiDraw.fit(this.font, name.getString(), right - x), x, y, UiColors.TEXT);
        if (entry.active()) {
            GuiDraw.drawRightAligned(g, this.font, Component.translatable("gui.crazypiece.mastery.active").getString(),
                    right, y, accent);
        }
        g.drawString(this.font, Component.translatable("gui.crazypiece.mastery.level", entry.level()), x, y + 11, accent);

        int barY = y + 23;
        double ratio = entry.maxExp() > 0 ? Mth.clamp(entry.exp() / entry.maxExp(), 0.0, 1.0) : 0.0;
        GuiDraw.drawBar(g, x, barY, right - x, BAR_H, ratio, accent);
        int numbersY = barY + BAR_H + 3;
        if (numbersY + this.font.lineHeight > b.bottom()) return;   // very small windows: the bar is enough
        g.drawString(this.font, Component.translatable("gui.crazypiece.haki.exp",
                EXP_FORMAT.format(entry.exp()), EXP_FORMAT.format(entry.maxExp())), x, numbersY, UiColors.TEXT_MUTED);
        GuiDraw.drawRightAligned(g, this.font, (int) (100.0 * ratio) + "%", right, numbersY, UiColors.TEXT_BODY);
    }

    @Override
    protected void init() {
        GuiScaleFit.fit(this, MIN_FIT_WIDTH, MIN_FIT_HEIGHT);
        super.init();
    }

    @Override
    public void removed() {
        super.removed();
        GuiScaleFit.restore();
    }
}