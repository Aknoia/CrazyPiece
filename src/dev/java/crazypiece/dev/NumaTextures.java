package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.awt.Polygon;
import java.util.Random;

/** Le immagini della palude: la macchia di fango, una bolla, la sfera sulla testa e le canne della mitragliatrice. */
final class NumaTextures {
    private static final Color DARK = new Color(0x1E1710), MAIN = new Color(0x4A3B2A), LIGHT = new Color(0x7A6243), SHINE = new Color(0xC3A67C);

    private NumaTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(256, NumaTextures::swamp), assets.resolve("textures/fx/numa_swamp.png"));
        HakiTextures.save(YukiTextures.paint(64, NumaTextures::mud), assets.resolve("textures/fx/numa_mud.png"));
        HakiTextures.save(YukiTextures.paint(64, NumaTextures::gatling), assets.resolve("textures/fx/numa_gatling.png"));
    }

    private static void swamp(Graphics2D g) {
        var random = new Random(5);
        var edge = new Polygon();
        for (int i = 0; i < 40; i++) {
            double turn = Math.PI * 2 * i / 40, far = 110 + Math.sin(i * 1.9) * 9 + random.nextInt(6);
            edge.addPoint((int) (128 + Math.cos(turn) * far), (int) (128 + Math.sin(turn) * far));
        }
        g.setColor(DARK);
        g.fill(edge);
        g.setClip(edge);
        g.setColor(MAIN);
        g.fillOval(18, 18, 220, 220);
        g.setStroke(new BasicStroke(5));
        for (int i = 0; i < 6; i++) {
            g.setColor(i % 2 == 0 ? new Color(0x90332718, true) : new Color(0x907A6243, true));
            int r = 104 - i * 17;
            g.drawArc(128 - r, 128 - r, r * 2, r * 2, i * 67, 230);
        }
        for (int i = 0; i < 14; i++) {
            int size = 7 + random.nextInt(14), x = 40 + random.nextInt(170), y = 40 + random.nextInt(170);
            g.setColor(DARK);
            g.fillOval(x, y, size, size);
            g.setColor(LIGHT);
            g.fillOval(x + 1, y + 1, size - 3, size - 3);
            g.setColor(SHINE);
            g.fillOval(x + size / 4, y + size / 5, size / 3, size / 4);
        }
    }

    private static void mud(Graphics2D g) {
        g.setColor(DARK);
        g.fillOval(3, 3, 58, 58);
        g.setColor(MAIN);
        g.fillOval(6, 5, 52, 51);
        g.setColor(LIGHT);
        g.fillOval(12, 9, 32, 22);
        g.setColor(SHINE);
        g.fillOval(17, 12, 13, 7);
    }

    /** Di faccia: sei canne in cerchio. */
    private static void gatling(Graphics2D g) {
        g.setColor(new Color(0x15161A));
        g.fillOval(4, 4, 56, 56);
        g.setColor(new Color(0x6F747D));
        g.fillOval(8, 8, 48, 48);
        g.setColor(new Color(0x3B3F47));
        g.fillOval(13, 13, 38, 38);
        for (int i = 0; i < 6; i++) {
            int x = (int) (32 + Math.cos(i * Math.PI / 3) * 14), y = (int) (32 + Math.sin(i * Math.PI / 3) * 14);
            g.setColor(new Color(0xAEB4BE));
            g.fillOval(x - 7, y - 7, 14, 14);
            g.setColor(new Color(0x08090B));
            g.fillOval(x - 4, y - 4, 8, 8);
        }
    }
}
