package com.aknoia.crazypiece.client.gui;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/**
 * Titled panel whose content is written from top to bottom and scrolls with the mouse wheel when it does
 * not fit. Every frame: {@link #begin}, then the content methods, then {@link #end}.
 */
public final class ScrollPanel {
    private static final int SIDE_PADDING = 10;
    private static final int LINE_H = 10;
    private static final int GAP = 6;
    private static final int MARKER_SIZE = 5;
    private static final int TEXT_INDENT = 11;
    private static final int BAR_H = 4;
    private static final int SCROLLBAR_W = 2;
    private static final int SCROLL_STEP = 12;

    private int scroll = 0;
    private int maxScroll = 0;

    // Valid between begin and end
    private GuiGraphics g;
    private Font font;
    private HitBox box;
    private int x;
    private int width;
    private int top;
    private int y;

    /** Back to the top, for when the panel shows something else. */
    public void reset() {
        scroll = 0;
    }

    public boolean mouseScrolled(HitBox box, double mouseX, double mouseY, double delta) {
        if (!box.contains(mouseX, mouseY)) return false;
        scroll = Mth.clamp(scroll - (int) Math.round(delta * SCROLL_STEP), 0, maxScroll);
        return true;
    }

    public void begin(GuiGraphics g, Font font, HitBox box, Component title) {
        this.g = g;
        this.font = font;
        this.box = box;
        this.x = box.x() + SIDE_PADDING;
        this.width = box.w() - 2 * SIDE_PADDING;
        GuiDraw.drawInspectorFrame(g, font, box.x(), box.y(), box.w(), box.h(), title);
        g.enableScissor(box.x() + 1, viewTop(), box.right() - 1, viewBottom());
        this.top = viewTop() + GAP - scroll;
        this.y = top;
    }

    public void end() {
        g.disableScissor();
        int viewH = viewBottom() - viewTop();
        int contentH = y - top + GAP;
        maxScroll = Math.max(0, contentH - viewH);
        scroll = Math.min(scroll, maxScroll);
        if (maxScroll == 0) return;
        int barX = box.right() - 2 - SCROLLBAR_W;
        int thumbH = Math.max(10, viewH * viewH / contentH);
        int thumbY = viewTop() + (viewH - thumbH) * scroll / maxScroll;
        g.fill(barX, viewTop(), barX + SCROLLBAR_W, viewBottom(), UiColors.HEADER_BG);
        g.fill(barX, thumbY, barX + SCROLLBAR_W, thumbY + thumbH, UiColors.GOLD);
    }

    private int viewTop() {
        return box.y() + GuiDraw.INSPECTOR_HEAD_H + 2;
    }

    private int viewBottom() {
        return box.bottom() - 2;
    }

    public void gap() {
        y += GAP;
    }

    public void sectionTitle(Component title) {
        g.drawString(font, title, x, y, UiColors.GOLD_PALE);
        GuiDraw.divider(g, x, x + width, y + LINE_H);
        y += LINE_H + 4;
    }

    /** Section title with a short text at its right. */
    public void sectionTitle(Component title, Component right, int rightColor) {
        GuiDraw.drawRightAligned(g, font, right.getString(), x + width, y, rightColor);
        sectionTitle(title);
    }

    /** Wrapped text. */
    public void text(Component text, int color) {
        wrapped(text, x, width, color);
        y += 2;
    }

    /** Wrapped text with a small square before it. */
    public void bullet(Component text, int markerColor, int textColor) {
        g.fill(x + 1, y + 1, x + 1 + MARKER_SIZE, y + 1 + MARKER_SIZE, markerColor);
        wrapped(text, x + TEXT_INDENT, width - TEXT_INDENT, textColor);
        y += 2;
    }

    /** Bar under a bullet, aligned with its text. */
    public void bulletBar(double ratio, int color) {
        GuiDraw.drawBar(g, x + TEXT_INDENT, y, width - TEXT_INDENT, BAR_H, ratio, color);
        y += BAR_H + 4;
    }

    /** Bar as wide as the panel. */
    public void bar(double ratio, int color) {
        GuiDraw.drawBar(g, x, y, width, BAR_H, ratio, color);
        y += BAR_H + 4;
    }

    /** Label on the left and its value on the right, cut if too long. */
    public void valueLine(Component label, String value, int valueColor) {
        g.drawString(font, label, x, y, UiColors.TEXT_LABEL);
        int room = width - font.width(label) - 6;
        GuiDraw.drawRightAligned(g, font, GuiDraw.fit(font, value, room), x + width, y, valueColor);
        y += LINE_H + 2;
    }

    private void wrapped(Component text, int textX, int maxWidth, int color) {
        for (FormattedCharSequence line : font.split(text, maxWidth)) {
            g.drawString(font, line, textX, y, color);
            y += LINE_H;
        }
    }
}
