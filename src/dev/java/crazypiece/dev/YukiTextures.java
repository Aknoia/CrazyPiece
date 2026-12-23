package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.util.function.Consumer;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.awt.RenderingHints;

/** Le immagini della neve di Monet: un coniglio, le fauci del mostro e la lama. */
final class YukiTextures {
    private static final Color LINE = new Color(0x8FA6C0), WHITE = new Color(0xF7FAFF), SHADE = new Color(0xCFE0F2), DEEP = new Color(0x33445C);

    private YukiTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(paint(32, YukiTextures::flake), assets.resolve("textures/fx/yuki_flake.png"));
        HakiTextures.save(paint(64, YukiTextures::rabbit), assets.resolve("textures/fx/yuki_rabbit.png"));
        HakiTextures.save(paint(128, YukiTextures::jaws), assets.resolve("textures/fx/yuki_jaws.png"));
        HakiTextures.save(paint(128, YukiTextures::blade), assets.resolve("textures/fx/yuki_blade.png"));
    }

    static BufferedImage paint(int size, Consumer<Graphics2D> drawing) {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawing.accept(graphics);
        graphics.dispose();
        return image;
    }

    private static void flake(Graphics2D g) {
        g.setColor(new Color(0xB0FFFFFF, true));
        g.fillOval(3, 3, 26, 26);
        g.setColor(Color.WHITE);
        g.fillOval(8, 8, 16, 16);
    }

    private static void rabbit(Graphics2D g) {
        g.setStroke(new BasicStroke(2.5f));
        for (int ear : new int[]{18, 34}) {
            g.setColor(WHITE);
            g.fillOval(ear, 3, 12, 30);
            g.setColor(LINE);
            g.drawOval(ear, 3, 12, 30);
            g.setColor(SHADE);
            g.fillOval(ear + 4, 9, 4, 18);
        }
        g.setColor(WHITE);
        g.fillOval(8, 20, 48, 40);
        g.setColor(SHADE);
        g.fillArc(8, 20, 48, 40, 200, 140);
        g.setColor(WHITE);
        g.fillOval(10, 20, 44, 32);
        g.setColor(LINE);
        g.drawOval(8, 20, 48, 40);
        g.setColor(DEEP);
        g.fillOval(20, 34, 5, 8);
        g.fillOval(39, 34, 5, 8);
        g.drawLine(29, 45, 35, 45);
    }

    /** Di fronte: due file di zanne con il buio in mezzo. */
    private static void jaws(Graphics2D g) {
        g.setColor(SHADE);
        g.fillOval(6, 4, 116, 120);
        g.setColor(WHITE);
        g.fillOval(10, 6, 108, 108);
        g.setColor(DEEP);
        g.fillOval(20, 34, 88, 68);
        g.setColor(WHITE);
        for (int i = 0; i < 6; i++) {
            int x = 22 + i * 14, bend = Math.abs(i * 2 - 5) * 3;
            g.fillPolygon(new int[]{x, x + 14, x + 7}, new int[]{34 + bend, 34 + bend, 62 + bend / 2}, 3);
            g.fillPolygon(new int[]{x, x + 14, x + 7}, new int[]{104 - bend, 104 - bend, 78 - bend / 2}, 3);
        }
        g.setColor(DEEP);
        g.fillPolygon(new int[]{30, 52, 48}, new int[]{16, 26, 30}, 3);
        g.fillPolygon(new int[]{98, 76, 80}, new int[]{16, 26, 30}, 3);
    }

    /** Un arco sottile, netto fuori e sfumato dentro. */
    private static void blade(Graphics2D g) {
        var moon = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(6, 6, 116, 116));
        moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(-10, 10, 112, 108)));
        g.setColor(SHADE);
        g.fill(moon);
        moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(-6, 6, 118, 116)));
        g.setColor(Color.WHITE);
        g.fill(moon);
    }
}
