package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.geom.QuadCurve2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini del leopardo: il pelo a rosette, lo stesso disposto come una skin, i tre solchi e l'oggetto. */
final class LeopardTextures {
    private static final int FUR = 0xFFD9A441;
    private static final int LIGHT = 0xFFEBC574;
    private static final int CENTER = 0xFFB97F2B;
    private static final int SPOT = 0xFF3A2716;
    /** L'ultima fila dei modelli: naso, muso, occhi. */
    private static final int COLORS = 54;

    private LeopardTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(body(), assets.resolve("textures/entity/leopard.png"));
        HakiTextures.save(skin(), assets.resolve("textures/entity/leopard_skin.png"));
        HakiTextures.save(slash(), assets.resolve("textures/fx/leopard_slash.png"));
        HakiTextures.save(fruit(), assets.resolve("textures/item/neko_neko_no_mi_leopard.png"));
    }

    /** Rosette: un anello scuro spezzato con il centro più bruno. */
    private static BufferedImage fur(long seed) {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(seed);
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) image.setRGB(x, y, random.nextInt(7) == 0 ? LIGHT : FUR);
        }
        for (int row = 0; row < 16; row++) {
            for (int column = 0; column < 13; column++) {
                int x = column * 5 + (row % 2) * 2 + random.nextInt(2), y = row * 4 + random.nextInt(2);
                int[][] ring = {{1, 0}, {2, 1}, {1, 2}, {0, 1}};
                int gap = random.nextInt(5);
                for (int i = 0; i < ring.length; i++) if (i != gap) dot(image, x + ring[i][0], y + ring[i][1], SPOT);
                dot(image, x + 1, y + 1, CENTER);
            }
        }
        return image;
    }

    private static void dot(BufferedImage image, int x, int y, int color) {
        if (x < 64 && y < 64) image.setRGB(x, y, color);
    }

    private static BufferedImage body() {
        var image = fur(349);
        int[] colors = {0xFF1B130D, 0xFFF6E8C6, 0xFFF4D53C};
        for (int i = 0; i < colors.length; i++) {
            for (int x = 0; x < 16; x++) {
                for (int y = COLORS; y < 64; y++) image.setRGB(i * 16 + x, y, colors[i]);
            }
        }
        return image;
    }

    /** Ventre e gola chiari, il resto a rosette. */
    private static BufferedImage skin() {
        var image = fur(350);
        for (int x = 20; x < 28; x++) {
            for (int y = 36; y < 48; y++) if (x > 21 && x < 26) image.setRGB(x, y, (x + y) % 5 == 0 ? 0xFFE9D4A4 : 0xFFF6E8C6);
        }
        for (int x = 41; x < 47; x++) for (int y = 13; y < 16; y++) image.setRGB(x, y, 0xFFF6E8C6);
        return image;
    }

    /** Tre solchi paralleli, bianchi al centro e rossi sull'orlo. */
    private static BufferedImage slash() {
        int size = 128;
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int i = -1; i <= 1; i++) {
            var arc = new QuadCurve2D.Double(18 + i * 9, 26 + i * 24, 70 + i * 6, 34 + i * 24, 110 - Math.abs(i) * 8, 84 + i * 20);
            graphics.setColor(new Color(0xCCA3231F, true));
            graphics.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            graphics.draw(arc);
            graphics.setColor(new Color(0xFFF7EE));
            graphics.setStroke(new BasicStroke(4, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            graphics.draw(arc);
        }
        graphics.dispose();
        return image;
    }

    /** Aspetto inventato: il manga non mostra il frutto di Lucci. */
    private static BufferedImage fruit() {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        String[] rows = {
                ".......gg.......", "......gg..gg....", "....ddddddgg....", "..ddooooooodd...", ".doosoooossood..", ".dosbsoosbosod..",
                "dooosoooossoood.", "doooooosoooooood", "dsooosbsoooosood", "dbsooosooosbsood", "dsoooooooooosood", ".doosoooosooood.",
                ".dosbsoosbsoodd.", "..doosoooosodd..", "...dddooooddd...", ".....dddddd....."};
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < rows[y].length() && x < 16; x++) {
                int color = switch (rows[y].charAt(x)) {
                    case 'g' -> 0xFF5CA05A;
                    case 'd' -> 0xFF6E4A1C;
                    case 'o' -> 0xFFE3AE48;
                    case 's' -> SPOT;
                    case 'b' -> CENTER;
                    default -> 0;
                };
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
