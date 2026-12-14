package com.aknoia.crazypiece.integration.ability;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

//Icona: o una texture singola o una porzione di sprite sheet
public record IconRef(ResourceLocation texture, int v, int texW, int texH) {
	/** Texture singola; la dimensione reale del PNG non è nota (viene disegnata 1:1). */
    public static IconRef single(ResourceLocation rl) {
        return new IconRef(rl, 0, 0, 0);
    }

    /** Texture singola quadrata di cui si conosce il lato (es. 32): viene scalata correttamente. */
    public static IconRef single(ResourceLocation rl, int texSize) {
        return new IconRef(rl, 0, texSize, texSize);
    }

    public void draw(GuiGraphics g, int x, int y, int size) {
        if (texW <= 0 || texH <= 0) {
            // dimensione sconosciuta: comportamento attuale, il PNG deve essere grande 'size'
            g.blit(texture, x, y, 0, 0, size, size, size, size);
        } else {
            // porzione quadrata (lato texW) che parte da v, scalata a size x size
            g.blit(texture, x, y, size, size, 0, v, texW, texW, texW, texH);
        }
    }
}