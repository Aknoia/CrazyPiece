package com.aknoia.crazypiece.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.Locale;

/**
 * Drawing helpers shared by the hand-drawn CrazyPiece screens (skill tree, character
 * selection, ability hotbar): text fitting, icons, boxes, buttons, headers and pills.
 */
public final class GuiDraw {
    /** Height of the header strip at the top of a side inspector. */
    public static final int INSPECTOR_HEAD_H = 24;
    /** Height of a status pill. */
    public static final int PILL_H = 14;

    private static final String ELLIPSIS = "...";
    private static final int BRAND_MARK_SIZE = 28;
    private static final int BRAND_MARGIN = 12;
    private static final int BRAND_TEXT_GAP = 10;
    private static final int PILL_PADDING = 12;
    private static final int TEXT_HEIGHT = 8;

    private GuiDraw() {}

    /** Key label of a hotbar slot: slots 0..8 show 1..9, slot 9 shows 0. */
    public static String slotLabel(int index) {
        return String.valueOf((index + 1) % 10);
    }

    /** Truncates {@code text} with an ellipsis so that it fits in {@code maxWidth} pixels. */
    public static String fit(Font font, String text, int maxWidth) {
        if (text == null) return "";
        if (font.width(text) <= maxWidth) return text;
        int ellipsisWidth = font.width(ELLIPSIS);
        StringBuilder sb = new StringBuilder();
        for (char ch : text.toCharArray()) {
            if (font.width(sb.toString() + ch) + ellipsisWidth > maxWidth) break;
            sb.append(ch);
        }
        return sb.append(ELLIPSIS).toString();
    }

    /** Blits a square texture scaled to {@code size} pixels, with blending enabled. */
    public static void drawIcon(GuiGraphics g, ResourceLocation icon, int x, int y, int size) {
        if (icon == null) return;
        RenderSystem.enableBlend();
        g.blit(icon, x, y, 0.0f, 0.0f, size, size, size, size);
        RenderSystem.disableBlend();
    }

    /** Two letters that stand for an ability without an icon, or its box would look empty. */
    public static String initials(String abilityName) {
        String name = ChatFormatting.stripFormatting(abilityName)
                .replaceAll("[^\\p{L}\\p{N} ]", " ").trim();
        String[] words = name.split(" +");
        String letters = words.length > 1
                ? words[0].substring(0, 1) + words[1].charAt(0)
                : name.substring(0, Math.min(2, name.length()));
        return letters.toUpperCase(Locale.ROOT);
    }

    /** Draws the initials of an ability centered on a point, enlarged {@code scale} times. */
    public static void drawInitials(GuiGraphics g, Font font, String abilityName, int centerX, int centerY, int scale) {
        g.pose().pushPose();
        g.pose().translate(centerX, centerY, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        g.drawCenteredString(font, initials(abilityName), 0, -TEXT_HEIGHT / 2, UiColors.ABILITY_INITIALS);
        g.pose().popPose();
    }

    /** Fills a rectangle and draws its outline. */
    public static void box(GuiGraphics g, int x, int y, int w, int h, int fill, int border) {
        g.fill(x, y, x + w, y + h, fill);
        g.renderOutline(x, y, w, h, border);
    }

    /** Fills a {@link HitBox} and draws its outline. */
    public static void box(GuiGraphics g, HitBox b, int fill, int border) {
        box(g, b.x(), b.y(), b.w(), b.h(), fill, border);
    }

    /** One-pixel horizontal divider line. */
    public static void divider(GuiGraphics g, int x1, int x2, int y) {
        g.fill(x1, y, x2, y + 1, UiColors.DIVIDER);
    }

    public static void drawRightAligned(GuiGraphics g, Font font, String text, int rightX, int y, int color) {
        if (text == null) return;
        g.drawString(font, text, rightX - font.width(text), y, color);
    }

    /** Flat button with a hover highlight; the caller decides how hover is tested. */
    public static void drawButton(GuiGraphics g, Font font, HitBox b, Component text, boolean hovered) {
        box(g, b, hovered ? UiColors.BUTTON_BG_HOVER : UiColors.BUTTON_BG,
                hovered ? UiColors.CYAN : UiColors.BUTTON_BORDER);
        g.drawCenteredString(font, text, b.x() + b.w() / 2, b.y() + (b.h() - TEXT_HEIGHT) / 2,
                hovered ? UiColors.BUTTON_TEXT_HOVER : UiColors.BUTTON_TEXT);
    }

    /** Outer frame of a full screen panel. */
    public static void drawFrame(GuiGraphics g, int x, int y, int w, int h) {
        box(g, x, y, w, h, UiColors.FRAME_BG, UiColors.FRAME_BORDER);
    }

    /**
     * Top bar with the CrazyPiece brand mark and a two-line title.
     *
     * @return the x coordinate where the title text starts
     */
    public static int drawBrandHeader(GuiGraphics g, Font font, int x, int y, int w, int barH,
                                      Component title, Component subtitle) {
        g.fillGradient(x + 1, y + 1, x + w - 1, y + barH, UiColors.TOPBAR_TOP, UiColors.TOPBAR_BOTTOM);
        g.fill(x + 1, y + barH, x + w - 1, y + barH + 1, UiColors.DIVIDER);

        int markX = x + BRAND_MARGIN;
        int markY = y + (barH - BRAND_MARK_SIZE) / 2;
        box(g, markX, markY, BRAND_MARK_SIZE, BRAND_MARK_SIZE, UiColors.BRAND_MARK_BG, UiColors.BRAND_MARK_BORDER);
        g.drawCenteredString(font, "✦", markX + BRAND_MARK_SIZE / 2, markY + 9, UiColors.GOLD_PALE);

        int textX = markX + BRAND_MARK_SIZE + BRAND_TEXT_GAP;
        g.drawString(font, title, textX, markY + 2, UiColors.GOLD);
        g.drawString(font, subtitle, textX, markY + 14, UiColors.TEXT);
        return textX;
    }

    /** Background, header strip and title of a side inspector panel. */
    public static void drawInspectorFrame(GuiGraphics g, Font font, int x, int y, int w, int h, Component title) {
        g.fillGradient(x, y, x + w, y + h, UiColors.INSPECTOR_TOP, UiColors.INSPECTOR_BOTTOM);
        g.renderOutline(x, y, w, h, UiColors.INSPECTOR_BORDER);
        g.fill(x + 1, y + 1, x + w - 1, y + INSPECTOR_HEAD_H, UiColors.HEADER_BG);
        g.fill(x + 1, y + INSPECTOR_HEAD_H, x + w - 1, y + INSPECTOR_HEAD_H + 1, UiColors.DIVIDER);
        g.drawString(font, title, x + 10, y + 8, UiColors.GOLD);
    }

    /** Small outlined label whose right edge is at {@code rightX}. */
    public static void drawPill(GuiGraphics g, Font font, String text, int rightX, int y,
                                int fill, int border, int color) {
        int pillW = font.width(text) + PILL_PADDING;
        int pillX = rightX - pillW;
        box(g, pillX, y, pillW, PILL_H, fill, border);
        g.drawCenteredString(font, text, pillX + pillW / 2, y + 3, color);
    }

    /** Outlined progress bar filled for {@code ratio} (0..1, clamped). */
    public static void drawBar(GuiGraphics g, int x, int y, int w, int h, double ratio, int color) {
        box(g, x, y, w, h, UiColors.BAR_BG, UiColors.CARD_BORDER);
        int filled = (int) Math.round((w - 2) * Mth.clamp(ratio, 0.0, 1.0));
        g.fill(x + 1, y + 1, x + 1 + filled, y + h - 1, color);
    }

    /** Square frame used behind the big icon of an inspector. */
    public static void drawIconBox(GuiGraphics g, int x, int y, int size) {
        box(g, x, y, size, size, UiColors.ICON_BOX_BG, UiColors.ICON_BOX_BORDER);
    }
}
