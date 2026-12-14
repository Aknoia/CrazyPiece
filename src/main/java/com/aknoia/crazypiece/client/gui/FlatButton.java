package com.aknoia.crazypiece.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

/**
 * A vanilla button (focus, tooltip, narration) drawn in the flat style of the CrazyPiece screens.
 * Used for tabs and list entries too: {@link #selected()} marks the current one, {@link #accent(int)}
 * adds a colored strip on the left and aligns the text to it.
 */
public class FlatButton extends Button {
    private static final int TEXT_MARGIN = 4;
    private static final int ACCENT_W = 2;
    private static final int NO_COLOR = 0;

    private boolean selected = false;
    private int accent = NO_COLOR;
    private int textColor = UiColors.BUTTON_TEXT;

    public FlatButton(HitBox box, Component text, OnPress onPress) {
        super(box.x(), box.y(), box.w(), box.h(), text, onPress, DEFAULT_NARRATION);
    }

    public FlatButton selected() {
        this.selected = true;
        return this;
    }

    public FlatButton accent(int color) {
        this.accent = color;
        return this;
    }

    public FlatButton textColor(int color) {
        this.textColor = color;
        return this;
    }

    @Override
    protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean highlighted = this.active && isHoveredOrFocused();
        int fill;
        int border;
        int color;
        if (selected) {
            fill = UiColors.TAB_BG_ACTIVE;
            border = accent == NO_COLOR ? UiColors.GOLD : accent;
            color = UiColors.GOLD_PALE;
        } else if (!this.active) {
            fill = UiColors.BUTTON_DISABLED_BG;
            border = UiColors.BUTTON_DISABLED_BORDER;
            color = UiColors.TEXT_DISABLED;
        } else {
            fill = highlighted ? UiColors.BUTTON_BG_HOVER : UiColors.BUTTON_BG;
            border = highlighted ? UiColors.CYAN : UiColors.BUTTON_BORDER;
            color = highlighted ? UiColors.BUTTON_TEXT_HOVER : textColor;
        }
        int x = getX();
        int y = getY();
        GuiDraw.box(g, x, y, this.width, this.height, fill, border);

        Font font = Minecraft.getInstance().font;
        int textY = y + (this.height - 8) / 2;
        if (accent == NO_COLOR) {
            String text = GuiDraw.fit(font, getMessage().getString(), this.width - 2);
            g.drawCenteredString(font, text, x + this.width / 2, textY, color);
        } else {
            g.fill(x + 1, y + 1, x + 1 + ACCENT_W, y + this.height - 1, accent);
            int textX = x + 1 + ACCENT_W + TEXT_MARGIN;
            g.drawString(font, GuiDraw.fit(font, getMessage().getString(), x + this.width - TEXT_MARGIN - textX),
                    textX, textY, color);
        }
    }
}
