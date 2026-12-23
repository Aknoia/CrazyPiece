package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.awt.Polygon;
import java.util.Random;

/** Le immagini della sabbia: la falce, il terreno secco, le crepe e l'imbuto delle sabbie mobili. */
final class SunaTextures {
    private static final Color DARK = new Color(0x7A5526), SAND = new Color(0xD9B36C), LIGHT = new Color(0xF3E0B0);

    private SunaTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(32, SunaTextures::grain), assets.resolve("textures/fx/suna_grain.png"));
        HakiTextures.save(YukiTextures.paint(128, SunaTextures::sickle), assets.resolve("textures/fx/suna_sickle.png"));
        HakiTextures.save(YukiTextures.paint(256, g -> ground(g, true)), assets.resolve("textures/fx/suna_barren.png"));
        HakiTextures.save(YukiTextures.paint(256, g -> ground(g, false)), assets.resolve("textures/fx/suna_cracks.png"));
        HakiTextures.save(YukiTextures.paint(256, SunaTextures::funnel), assets.resolve("textures/fx/suna_funnel.png"));
    }

    /** Un granello pieno, bianco: il colore lo mette la ricetta. */
    private static void grain(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.fillPolygon(new int[]{9, 23, 28, 20, 8, 4}, new int[]{4, 6, 17, 28, 25, 13}, 6);
    }

    private static void sickle(Graphics2D g) {
        var moon = new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(4, 4, 120, 120));
        moon.subtract(new java.awt.geom.Area(new java.awt.geom.Ellipse2D.Float(-22, 12, 108, 104)));
        g.setColor(DARK);
        g.fill(moon);
        g.setColor(SAND);
        g.setClip(moon);
        g.fillOval(-6, 6, 126, 116);
        g.setColor(LIGHT);
        g.setStroke(new BasicStroke(3));
        for (int i = 0; i < 5; i++) g.drawOval(-30 + i * 6, 8 + i * 2, 130, 112 - i * 4);
    }

    /** Un disco con i bordi mangiati; dentro, le crepe a poligoni del fango secco. */
    private static void ground(Graphics2D g, boolean sand) {
        var random = new Random(11);
        if (sand) {
            var edge = new Polygon();
            for (int i = 0; i < 48; i++) {
                double turn = Math.PI * 2 * i / 48, far = 108 + random.nextInt(18);
                edge.addPoint((int) (128 + Math.cos(turn) * far), (int) (128 + Math.sin(turn) * far));
            }
            g.setColor(new Color(0xE0D9B36C, true));
            g.fill(edge);
            g.setClip(edge);
            for (int i = 0; i < 900; i++) {
                g.setColor(i % 3 == 0 ? DARK : LIGHT);
                g.fillRect(random.nextInt(256), random.nextInt(256), 2, 1);
            }
        }
        g.setColor(new Color(sand ? 0x907A5526 : 0xE05A3E1C, true));
        for (int i = 0; i < 11; i++) {
            double turn = Math.PI * 2 * i / 11 + random.nextDouble() * 0.4;
            double x = 128, y = 128;
            for (int step = 0; step < 9; step++) {
                double bend = turn + (random.nextDouble() - 0.5) * 1.3, long_ = 9 + random.nextInt(6);
                double nx = x + Math.cos(bend) * long_, ny = y + Math.sin(bend) * long_;
                g.setStroke(new BasicStroke(Math.max(5 - step * 0.5f, 1)));
                g.drawLine((int) x, (int) y, (int) nx, (int) ny);
                if (step > 1 && random.nextBoolean()) {
                    double side = bend + (random.nextBoolean() ? 1.1 : -1.1);
                    g.setStroke(new BasicStroke(1.6f));
                    g.drawLine((int) nx, (int) ny, (int) (nx + Math.cos(side) * 16), (int) (ny + Math.sin(side) * 16));
                }
                x = nx;
                y = ny;
            }
        }
    }

    private static void funnel(Graphics2D g) {
        for (int r = 124; r > 0; r -= 2) {
            float deep = 1 - r / 124f;
            int alpha = (int) Math.min(255, (124 - r) * 16 + 30);
            g.setColor(new Color((int) (217 - 120 * deep), (int) (179 - 110 * deep), (int) (108 - 70 * deep), alpha));
            g.fillOval(128 - r, 128 - r, r * 2, r * 2);
        }
        for (int arm = 0; arm < 5; arm++) {
            double px = 0, py = 0;
            for (int i = 0; i < 70; i++) {
                double far = 8 + i * 1.62, turn = Math.PI * 2 * arm / 5 + i * 0.075;
                double x = 128 + Math.cos(turn) * far, y = 128 + Math.sin(turn) * far;
                g.setColor(new Color(arm % 2 == 0 ? 0xB0F3E0B0 : 0x907A5526, true));
                g.setStroke(new BasicStroke(1.5f + i * 0.05f));
                if (i > 0) g.drawLine((int) px, (int) py, (int) x, (int) y);
                px = x;
                py = y;
            }
        }
    }
}
