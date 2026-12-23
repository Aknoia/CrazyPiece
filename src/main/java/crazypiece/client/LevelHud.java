package crazypiece.client;

import crazypiece.CrazyPiece;
import crazypiece.client.gui.Area;
import crazypiece.client.gui.Brush;
import crazypiece.client.gui.Glide;
import crazypiece.client.gui.Ink;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import crazypiece.level.Experience;
import crazypiece.level.Reserve;
import crazypiece.level.StatPoints;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/** La targa in basso a sinistra: livello, XP, riserve e Ambizione. Le riserve compaiono solo quando non sono piene. */
final class LevelHud {
    private static final int ACCENT = Ink.STEEL;
    private static final int MARGIN = 6;
    private static final int WIDTH = 124;
    private static final int MIN_WIDTH = 84;
    private static final int LOW = 24;
    /** Più alta coprirebbe la prima riga della chat. */
    private static final int HIGH = 33;
    private static final int BARS_LEFT = 48;
    /** Metà della barra degli oggetti, e quanto sporge la casella della seconda mano. */
    private static final int HOTBAR = 91;
    private static final int OFFHAND = 29;
    private static final int ABOVE_HEARTS = 56;

    private static final Glide XP = new Glide();
    private static final Glide VIGOR = new Glide();
    private static final Glide SPIRIT = new Glide();

    private LevelHud() {}

    static void register(IEventBus modBus) {
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerAboveAll(CrazyPiece.id("level"), LevelHud::draw));
    }

    private static void draw(GuiGraphics graphics, DeltaTracker delta) {
        var minecraft = Minecraft.getInstance();
        var player = minecraft.player;
        if (player == null || player.isSpectator() || minecraft.options.hideGui) return;
        Brush.paint(graphics, ACCENT, brush -> {
            // Fino alla barra degli oggetti, seconda mano compresa. Se non c'è posto la targa sale sopra i cuori.
            int room = graphics.guiWidth() / 2 - HOTBAR - (player.getOffhandItem().isEmpty() ? 0 : OFFHAND) - MARGIN - 2;
            boolean beside = room >= MIN_WIDTH;
            int bottom = graphics.guiHeight() - (beside ? MARGIN : ABOVE_HEARTS);
            int top = drawPlate(brush, player, beside ? Math.min(room, WIDTH) : WIDTH, bottom);
            drawHaki(brush, player, top - 16);
        });
    }

    /** Restituisce dove comincia. */
    private static int drawPlate(Brush brush, Player player, int width, int bottom) {
        var experience = Experience.of(player);
        int free = StatPoints.free(player);
        float vigor = Reserve.VIGOR.fraction(player);
        float spirit = Reserve.SPIRIT.fraction(player);
        int height = free > 0 || vigor < 1 || spirit < 1 ? HIGH : LOW;
        int top = bottom - height;
        brush.plate(new Area(MARGIN, top, width, height), 5, ACCENT, Ink.mix(Ink.PANEL, ACCENT, 0.12f));
        brush.title(Component.literal("" + experience.level()), MARGIN + 7, top + 5, Ink.TEXT);
        if (free > 0) brush.text(Component.translatable("hud.crazypiece.points", free), MARGIN + 7, top + 22, Ink.GOLD);
        int y = top + (height == LOW ? 10 : 5);
        y = bar(brush, width, y, XP.to(experience.needed() == 0 ? 1 : (float) experience.gained() / experience.needed()), Ink.GOLD);
        if (vigor < 1) y = bar(brush, width, y, VIGOR.to(vigor), Ink.VIGOR);
        if (spirit < 1) bar(brush, width, y, SPIRIT.to(spirit), Ink.HAKI);
        return top;
    }

    private static int bar(Brush brush, int width, int y, float fraction, int color) {
        brush.bar(MARGIN + BARS_LEFT, y, width - BARS_LEFT - 8, fraction, color);
        return y + 9;
    }

    /** Ciò che è acceso, una cosa per riga, oppure perché non funziona. */
    private static void drawHaki(Brush brush, Player player, int y) {
        int exhausted = Haki.exhaustedTicks(player);
        if (exhausted > 0) {
            brush.in(Ink.BAD).pill(Component.translatable("hud.crazypiece.haki.exhausted", (exhausted + 19) / 20), MARGIN, y, true);
            return;
        }
        for (HakiType type : HakiType.values()) {
            if (!Haki.isActive(player, type)) continue;
            y = pill(brush.in(Ink.HAKI), "haki.crazypiece." + type.getSerializedName(), y);
            if (type == HakiType.ARMAMENT && Haki.isInternal(player)) y = pill(brush.in(Ink.BAD), "haki.crazypiece.form.internal_destruction", y);
            if (type == HakiType.OBSERVATION && Haki.isShaken(player)) y = pill(brush.in(Ink.BAD), "hud.crazypiece.haki.shaken", y);
        }
    }

    private static int pill(Brush brush, String key, int y) {
        brush.pill(Component.translatable(key), MARGIN, y, true);
        return y - 15;
    }
}
