package com.aknoia.crazypiece.client.screens;

import net.minecraft.client.Minecraft;

/**
 * Client-only entry points for the arena, called from common code through
 * {@code DistExecutor} so that dedicated servers never load client classes.
 */
public class ArenaClient {
    public static void openRaidScreen() {
        Minecraft.getInstance().setScreen(new RaidSelectScreen());
    }
}
