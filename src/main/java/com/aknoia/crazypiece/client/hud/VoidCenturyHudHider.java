package com.aknoia.crazypiece.client.hud;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.config.CrazyConfig;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Hides the panels Void Century draws in battle mode (combat, movement, guard, abilities, status).
 * <p>
 * Void Century draws them in one overlay together with the Belly and Haki energy panels, and shows
 * them only if MinePiece's battle mode is on in the client data. Canceling the overlay would hide all
 * of them, so the battle mode reads as off just while Void Century's overlays are drawn. Nothing is
 * sent to the server and the real battle mode does not change.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class VoidCenturyHudHider {
    /** Player whose battle mode has to be turned on again after the overlay; null most of the time. */
    private static Player masked = null;

    private VoidCenturyHudHider() {}

    /** Last priority: if another mod cancels the overlay, its Post event never comes. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onOverlayPre(RenderGuiOverlayEvent.Pre event) {
        restore();   // an overlay that fails while drawing has no Post event
        if (!CrazyConfig.hideVoidCenturyBattleHud) return;
        if (!event.getOverlay().id().getNamespace().equals(Mods.VOID_CENTURY)) return;
        if (!Mods.isLoaded(Mods.MINE_PIECE)) return;

        Player player = Minecraft.getInstance().player;
        if (player != null && MinePieceAbilities.isBattleMode(player)) {
            MinePieceAbilities.setClientBattleMode(player, false);
            masked = player;
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onOverlayPost(RenderGuiOverlayEvent.Post event) {
        restore();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGuiPost(RenderGuiEvent.Post event) {
        restore();
    }

    private static void restore() {
        if (masked == null) return;
        MinePieceAbilities.setClientBattleMode(masked, true);
        masked = null;
    }
}
