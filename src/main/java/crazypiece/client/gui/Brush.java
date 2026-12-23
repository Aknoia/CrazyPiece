package crazypiece.client.gui;

import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.CrazyPiece;
import crazypiece.client.ClientMoves;
import crazypiece.move.Move;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;
import java.util.function.Consumer;

/**
 * Disegna i pezzi comuni di tutta l'interfaccia: schermata del giocatore, HUD e avvisi. Le forme sono geometria e non immagini,
 * così prendono qualunque misura e colore.
 */
public final class Brush {
    public static final int LINE = 10;
    /** Lato di una casella con l'icona di una mossa. */
    public static final int TILE = 27;
    private static final int ICON = 16;
    private static final int CURVE = 40;

    private final GuiGraphics graphics;
    private final Font font = Minecraft.getInstance().font;
    private final int accent;

    private Brush(GuiGraphics graphics, int accent) {
        this.graphics = graphics;
        this.accent = accent;
    }

    /**
     * Tutto ciò che si disegna in una chiamata parte insieme, invece di un pezzo per volta.
     *
     * @param accent il colore di bordi, testate e scelte
     */
    @SuppressWarnings("deprecation")
    public static void paint(GuiGraphics graphics, int accent, Consumer<Brush> drawing) {
        graphics.drawManaged(() -> drawing.accept(new Brush(graphics, accent)));
    }

    /** Lo stesso pennello con un altro colore. */
    public Brush in(int otherAccent) {
        return new Brush(graphics, otherAccent);
    }

    public Font font() {
        return font;
    }

    public int accent() {
        return accent;
    }

    // ---- forme

    public void fill(float x, float y, float width, float height, int color) {
        down(x, y, width, height, color, color);
    }

    /** Sfuma dall'alto in basso. */
    public void down(float x, float y, float width, float height, int top, int bottom) {
        quad(x, y, top, x, y + height, bottom, x + width, y + height, bottom, x + width, y, top);
    }

    /** Sfuma da sinistra a destra. */
    public void across(float x, float y, float width, float height, int left, int right) {
        quad(x, y, left, x, y + height, left, x + width, y + height, right, x + width, y, right);
    }

    /** I punti vanno dati in senso antiorario, a partire da quello in alto a sinistra: gli altri non si vedono. */
    private void quad(float x1, float y1, int color1, float x2, float y2, int color2,
                      float x3, float y3, int color3, float x4, float y4, int color4) {
        var pose = graphics.pose().last().pose();
        VertexConsumer buffer = graphics.bufferSource().getBuffer(RenderType.gui());
        buffer.addVertex(pose, x1, y1, 0).setColor(color1);
        buffer.addVertex(pose, x2, y2, 0).setColor(color2);
        buffer.addVertex(pose, x3, y3, 0).setColor(color3);
        buffer.addVertex(pose, x4, y4, 0).setColor(color4);
    }

    /** Rettangolo sfumato con gli angoli tagliati a 45 gradi. */
    private void cut(float x, float y, float width, float height, float corner, float lowCorner, int top, int bottom) {
        int high = Ink.mix(top, bottom, corner / height);
        int low = Ink.mix(top, bottom, 1 - lowCorner / height);
        float right = x + width;
        float end = y + height;
        quad(x + corner, y, top, x, y + corner, high, right, y + corner, high, right - corner, y, top);
        down(x, y + corner, width, height - corner - lowCorner, high, low);
        quad(x, end - lowCorner, low, x + lowCorner, end, bottom, right - lowCorner, end, bottom, right, end - lowCorner, low);
    }

    /** Fondo con gli angoli tagliati e bordo di un'unità che scende verso il viola. */
    public void plate(Area area, int corner, int edge, int body) {
        cut(area.x(), area.y(), area.width(), area.height(), corner, corner, edge, Ink.mix(edge, Ink.VIOLET, 0.65f));
        cut(area.x() + 1, area.y() + 1, area.width() - 2, area.height() - 2, corner - 0.5f, corner - 0.5f,
                body, Ink.mix(body, Ink.BASE, 0.35f));
    }

    /** Un pannello con la sua testata. Quello principale di una pagina è uno solo. */
    public void frame(Area area, boolean main, Component title, @Nullable Component end) {
        int corner = main ? 8 : 4;
        plate(area, corner, main ? Ink.mix(accent, Ink.TEXT, 0.45f) : Ink.mix(accent, Ink.BASE, 0.2f), Ink.PANEL);
        cut(area.x() + 1, area.y() + 1, area.width() - 2, 19, corner - 0.5f, 0, Ink.mix(Ink.PANEL, accent, main ? 0.36f : 0.18f), Ink.PANEL);
        across(area.x() + 9, area.y() + 20, area.width() - 18, 1, accent, Ink.PANEL);
        int room = area.width() - 18;
        if (end != null) {
            right(end, area.right() - 9, area.y() + 8, Ink.MUTED);
            room -= font.width(end) + 6;
        }
        fit(title, area.x() + 9, area.y() + 8, room, Ink.TEXT);
    }

    /** Riga inclinata: piena di colore se è scelta. */
    public void slant(Area area, int color) {
        float lean = area.height() / 4f;
        quad(area.x() + lean, area.y(), color, area.x(), area.bottom(), color,
                area.right() - lean, area.bottom(), color, area.right(), area.y(), color);
    }

    public void diamond(float x, float y, float radius, int color) {
        quad(x, y - radius, color, x - radius, y, color, x, y + radius, color, x + radius, y, color);
    }

    /** @param edge colore al bordo; trasparente per un alone */
    public void oval(float x, float y, float radiusX, float radiusY, int center, int edge) {
        for (int i = 0; i < CURVE; i++) {
            float from = Mth.TWO_PI * i / CURVE;
            float to = Mth.TWO_PI * (i + 1) / CURVE;
            float toX = x + radiusX * Mth.cos(to);
            float toY = y + radiusY * Mth.sin(to);
            float fromX = x + radiusX * Mth.cos(from);
            float fromY = y + radiusY * Mth.sin(from);
            quad(x, y, center, toX, toY, edge, fromX, fromY, edge, fromX, fromY, edge);
        }
    }

    public void lock(int x, int y, int color) {
        fill(x + 1, y, 6, 1, color);
        fill(x + 1, y, 1, 4, color);
        fill(x + 6, y, 1, 4, color);
        fill(x, y + 4, 8, 6, color);
        fill(x + 3, y + 6, 2, 2, Ink.BASE);
    }

    /** Alta 5. */
    public void bar(int x, int y, int width, float fraction, int color) {
        float filled = (width - 2) * Mth.clamp(fraction, 0, 1);
        fill(x, y, width, 5, Ink.mix(color, Ink.BASE, 0.55f));
        fill(x + 1, y + 1, width - 2, 3, Ink.BASE);
        fill(x + 1, y + 1, filled, 3, color);
        fill(x + 1, y + 1, filled, 1, Ink.mix(color, Ink.TEXT, 0.4f));
    }

    /** Un'etichetta alta 13; restituisce quanto è larga. */
    public int pill(Component text, int x, int y, boolean on) {
        int width = pillWidth(font, text);
        plate(new Area(x, y, width, 13), 3, on ? Ink.mix(accent, Ink.TEXT, 0.4f) : Ink.mix(accent, Ink.BASE, 0.35f), on ? accent : Ink.PANEL);
        text(text, x + 6, y + 3, on ? Ink.BASE : Ink.TEXT);
        return width;
    }

    public static int pillWidth(Font font, Component text) {
        return font.width(text) + 11;
    }

    /** Il nome di un tasto, alto 12; restituisce quanto è largo. */
    public int keycap(Component key, int x, int y) {
        int width = font.width(key) + 8;
        plate(new Area(x, y, width, 12), 3, Ink.mix(accent, Ink.TEXT, 0.5f), Ink.mix(accent, Ink.TEXT, 0.15f));
        text(key, x + 4, y + 2, Ink.BASE);
        return width;
    }

    // ---- icone

    /** @param path sotto {@code textures/gui/sprites} */
    public boolean hasIcon(String path) {
        var id = CrazyPiece.id(path);
        return Minecraft.getInstance().getGuiSprites().getSprite(id).contents().name().equals(id);
    }

    /** @param tint bianco lascia l'icona com'è */
    public void icon(ResourceLocation sprite, int x, int y, int size, int tint) {
        graphics.setColor((tint >> 16 & 255) / 255f, (tint >> 8 & 255) / 255f, (tint & 255) / 255f, (tint >>> 24) / 255f);
        graphics.flush();
        graphics.blitSprite(sprite, x, y, size, size);
        graphics.setColor(1, 1, 1, 1);
    }

    public void icon(String path, int x, int y, int tint) {
        if (hasIcon(path)) icon(CrazyPiece.id(path), x, y, ICON, tint);
        else diamond(x + ICON / 2f, y + ICON / 2f, 4, tint);
    }

    /** L'icona di una mossa, 16 per 16. Se manca, le prime due lettere: basta per lo sviluppo. */
    public void moveIcon(Move move, int x, int y) {
        String path = "move/" + move.name();
        if (hasIcon(path)) icon(CrazyPiece.id(path), x, y, ICON, 0xFFFFFFFF);
        else center(Component.literal(ClientMoves.name(move).getString().substring(0, 2)), x, y + 4, ICON, ClientMoves.color(move));
    }

    /**
     * Una casella rapida.
     *
     * @param move   vuoto se la casella lo è
     * @param number da 1
     */
    public void tile(@Nullable Move move, int number, int x, int y, boolean chosen) {
        plate(new Area(x, y, TILE, TILE), 4, chosen ? Ink.GOLD : Ink.mix(accent, Ink.BASE, 0.3f),
                move == null ? Ink.PANEL : Ink.mix(Ink.PANEL, ClientMoves.color(move), 0.3f));
        if (move != null) {
            moveIcon(move, x + 4, y + 4);
            int left = ClientMoves.cooldown(move);
            if (left > 0) {
                float waiting = Math.min((float) left / Math.max(move.cooldown(), 1), 1);
                fill(x + 1, y + 1, TILE - 2, (TILE - 2) * waiting, Ink.fade(Ink.BASE, 0.75f));
                center(Component.literal("" + (left + 19) / 20), x, y + 9, TILE, Ink.TEXT);
            }
        }
        fill(x + 18, y + 17, 8, 9, chosen ? Ink.GOLD : Ink.ROW);
        text(Component.literal("" + number), x + 20, y + 18, chosen ? Ink.BASE : Ink.TEXT);
    }

    public void item(ItemStack stack, int x, int y, int scale) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(scale, scale, 1);
        graphics.renderItem(stack, 0, 0);
        graphics.pose().popPose();
    }

    /** Quanti sono, sopra l'immagine dell'oggetto, che sta più avanti del resto. */
    public void count(int amount, int end, int y) {
        graphics.pose().pushPose();
        graphics.pose().translate(0, 0, 200);
        String text = "" + amount;
        graphics.drawString(font, text, end - font.width(text), y, Ink.TEXT);
        graphics.pose().popPose();
    }

    // ---- testo

    /** Il volto di una skin, con i capelli. */
    public void face(PlayerSkin skin, int x, int y, int size) {
        // Le forme aspettano la fine del pannello, una skin no: senza questo il fondo la coprirebbe.
        graphics.flush();
        PlayerFaceRenderer.draw(graphics, skin, x, y, size);
    }

    public void text(Component text, int x, int y, int color) {
        graphics.drawString(font, text, x, y, color, false);
    }

    public void right(Component text, int end, int y, int color) {
        text(text, end - font.width(text) + 1, y, color);
    }

    public void center(Component text, int x, int y, int width, int color) {
        text(text, x + (width - font.width(text)) / 2, y, color);
    }

    /** Il testo, accorciato se non entra. */
    public void fit(Component text, int x, int y, int width, int color) {
        if (font.width(text) <= width) {
            text(text, x, y, color);
            return;
        }
        var dots = FormattedText.of("...");
        var shorter = FormattedText.composite(font.substrByWidth(text, width - font.width(dots)), dots);
        graphics.drawString(font, Language.getInstance().getVisualOrder(shorter), x, y, color, false);
    }

    /** Un titolo: grande il doppio e maiuscolo. */
    public void title(Component text, int x, int y, int color) {
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(2, 2, 1);
        text(upper(text), 0, 0, color);
        graphics.pose().popPose();
    }

    public static Component upper(Component text) {
        return Component.literal(text.getString().toUpperCase(Locale.ROOT));
    }

    /** Testo che va a capo; restituisce dove continuare a scrivere. */
    public int paragraph(Component text, int x, int y, int width, int color) {
        for (FormattedCharSequence line : font.split(text, width)) {
            graphics.drawString(font, line, x, y, color, false);
            y += LINE;
        }
        return y;
    }
}
