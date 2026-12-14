package com.aknoia.crazypiece.client.screens;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Keeps Void Century's own race selection screen closed: the race is chosen in our character
 * selection ({@code VoidCenturyRaceSync#choose}). The screen is recognised by its title key, which
 * is the same in every Void Century build, unlike its obfuscated class name. When Mine Mine no Mi
 * is missing our selection is not there, so Void Century's screen is left alone.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT)
public final class VoidCenturyRaceScreenBlocker {
    private static final String RACE_TITLE_KEY = "voidcentury.race.title";

    private VoidCenturyRaceScreenBlocker() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!Mods.isLoaded(Mods.VOID_CENTURY) || !MineMineNoMiBridge.isLoaded()) return;
        Screen screen = event.getNewScreen();
        if (screen != null && screen.getTitle().getContents() instanceof TranslatableContents title
                && RACE_TITLE_KEY.equals(title.getKey())) {
            event.setCanceled(true);
        }
    }
}
