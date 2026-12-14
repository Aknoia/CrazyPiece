package com.aknoia.crazypiece.client.hud;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.client.gui.GuiDraw;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Shield next to the crosshair with the state of MinePiece's guard, drawn while the CrazyPiece
 * battle mode is on.
 * <p>
 * The guard starts when the player sneaks: MinePiece does it for the players with a character or a
 * fruit, {@link MinePieceAbilities} for the others. Its icon has to be drawn here
 * because Void Century replaces MinePiece's with its own, which is shown only in MinePiece's battle
 * mode. The textures are MinePiece's.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class GuardIndicator {
    private static final String OVERLAY_ID = "guard_indicator";

    private static final ResourceLocation GUARD = texture("guard");
    private static final ResourceLocation PERFECT = texture("guard_just");
    private static final ResourceLocation COOLDOWN = texture("icon_guard_cooldown");

    private static final int ICON_SIZE = 8;
    /** The shield is as big as the others: the rest of the texture is the flash around it. */
    private static final int PERFECT_SIZE = 16;
    /** From the crosshair to the center of the icon, so that the flash does not cover the crosshair. */
    private static final int CENTER_OFFSET_X = 16;

    private GuardIndicator() {}

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Mods.MINE_PIECE, "textures/screens/" + name + ".png");
    }

    @SubscribeEvent
    public static void onRegisterOverlays(RegisterGuiOverlaysEvent event) {
        if (!Mods.isLoaded(Mods.MINE_PIECE)) return;
        event.registerAbove(VanillaGuiOverlay.CROSSHAIR.id(), OVERLAY_ID, GuardIndicator::render);
    }

    private static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        Minecraft mc = Minecraft.getInstance();
        if (!AbilityHotbarOverlay.isActive() || mc.options.hideGui || mc.player == null) return;

        int centerX = width / 2 + CENTER_OFFSET_X;
        int centerY = height / 2;
        switch (MinePieceAbilities.getGuard(mc.player)) {
            case PERFECT -> drawCentered(g, PERFECT, centerX, centerY, PERFECT_SIZE);
            case NORMAL -> drawCentered(g, GUARD, centerX, centerY, ICON_SIZE);
            case COOLDOWN -> drawCentered(g, COOLDOWN, centerX, centerY, ICON_SIZE);
            case NONE -> { }
        }
    }

    private static void drawCentered(GuiGraphics g, ResourceLocation icon, int centerX, int centerY, int size) {
        GuiDraw.drawIcon(g, icon, centerX - size / 2, centerY - size / 2, size);
    }
}
