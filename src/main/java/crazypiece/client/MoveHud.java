package crazypiece.client;

import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Ink;
import crazypiece.fruit.DevilFruit;
import crazypiece.move.Move;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

/** In basso a destra la mossa scelta o, mentre si sceglie, tutte le caselle con i nomi. */
final class MoveHud {
    private static final int MARGIN = 6;
    private static final int STEP = Brush.TILE + 3;
    private static final int FLASH_MILLIS = 250;

    /** L'ultima mossa scelta vista in ricarica: quando torna pronta lampeggia una volta. */
    private static @Nullable Move cooling;
    private static long readySince;

    private MoveHud() {}

    /** @param open vero mentre si tiene premuto il tasto per scegliere */
    static void draw(GuiGraphics graphics, boolean open) {
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator()) return;
        var slots = ClientMoves.slots();
        if (slots.stream().allMatch(Optional::isEmpty)) return;
        DevilFruit fruit = DevilFruit.of(player);
        int chosen = ClientMoves.chosenSlot();
        Brush.paint(graphics, fruit == null ? Ink.HAKI : fruit.color(), brush -> {
            int x = graphics.guiWidth() - MARGIN - Brush.TILE;
            int y = graphics.guiHeight() - MARGIN - Brush.TILE;
            if (!open) {
                Move move = slots.get(chosen).orElseThrow();
                brush.tile(move, chosen + 1, x, y, true);
                flash(brush, move, x, y);
                return;
            }
            for (int slot = slots.size() - 1; slot >= 0; slot--) {
                Move move = slots.get(slot).orElse(null);
                brush.tile(move, slot + 1, x, y, slot == chosen);
                if (move != null) drawName(brush, ClientMoves.name(move), x - 4, y + 5, slot == chosen, ClientMoves.cooldown(move) > 0);
                y -= STEP;
            }
        });
    }

    private static void drawName(Brush brush, Component name, int right, int y, boolean chosen, boolean waiting) {
        int width = brush.font().width(name) + 18;
        brush.slant(new Area(right - width, y, width, 16), chosen ? Ink.GOLD : Ink.fade(Ink.PANEL, 0.85f));
        brush.text(name, right - width + 9, y + 4, chosen ? Ink.BASE : waiting ? Ink.OFF : Ink.TEXT);
    }

    private static void flash(Brush brush, Move move, int x, int y) {
        if (ClientMoves.cooldown(move) > 0) {
            cooling = move;
            return;
        }
        long now = Util.getMillis();
        if (cooling == move) readySince = now;
        cooling = null;
        float faded = (float) (now - readySince) / FLASH_MILLIS;
        if (faded < 1) brush.fill(x + 1, y + 1, Brush.TILE - 2, Brush.TILE - 2, Ink.fade(Ink.TEXT, 0.7f * (1 - faded)));
    }
}
