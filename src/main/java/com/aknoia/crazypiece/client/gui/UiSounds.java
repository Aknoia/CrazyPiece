package com.aknoia.crazypiece.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;

/** UI feedback sounds shared by the CrazyPiece screens. */
public final class UiSounds {
    private static final float CLICK_PITCH = 1.2f;
    private static final float LEVEL_UP_PITCH = 1.0f;

    private UiSounds() {}

    /** Plays the standard button click. */
    public static void click() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, CLICK_PITCH));
    }

    /** Plays the level-up jingle (used when a skill node is unlocked). */
    public static void levelUp() {
        Minecraft.getInstance().getSoundManager()
                .play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, LEVEL_UP_PITCH));
    }
}
