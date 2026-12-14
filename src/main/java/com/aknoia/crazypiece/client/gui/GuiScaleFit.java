package com.aknoia.crazypiece.client.gui;

import com.mojang.blaze3d.platform.Window;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/**
 * Keeps our screens readable with a large GUI scale: while one is open, the scale is lowered just
 * enough for the screen to get the space it needs, and it goes back to the player's choice when
 * the screen closes.
 */
public final class GuiScaleFit {
    private GuiScaleFit() {}

    /**
     * Call first in {@code Screen.init()}: lowers the GUI scale until the screen is at least
     * {@code minWidth} x {@code minHeight} GUI pixels (never below 1) and updates the screen's size.
     */
    public static void fit(Screen screen, int minWidth, int minHeight) {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        int scale = playerScale(mc);
        while (scale > 1 && (scaled(window.getWidth(), scale) < minWidth || scaled(window.getHeight(), scale) < minHeight)) {
            scale--;
        }
        if (window.getGuiScale() != scale) window.setGuiScale(scale);
        screen.width = window.getGuiScaledWidth();
        screen.height = window.getGuiScaledHeight();
    }

    /** Call in {@code Screen.removed()}: gives back the GUI scale chosen in the options. */
    public static void restore() {
        Minecraft mc = Minecraft.getInstance();
        Window window = mc.getWindow();
        int scale = playerScale(mc);
        if (window.getGuiScale() != scale) window.setGuiScale(scale);
    }

    private static int playerScale(Minecraft mc) {
        return mc.getWindow().calculateScale(mc.options.guiScale().get(), mc.isEnforceUnicode());
    }

    /** GUI pixels for a framebuffer size, rounded up as Minecraft does. */
    private static int scaled(int pixels, int scale) {
        return (pixels + scale - 1) / scale;
    }
}