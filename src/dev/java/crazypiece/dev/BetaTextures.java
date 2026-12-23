package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini del muco: un grumo lucido, una chiazza, il masso della Meteora e lo strato sul corpo. */
final class BetaTextures {
    private static final Color DARK = new Color(0x6E7434), MAIN = new Color(0xC9CF7A), LIGHT = new Color(0xEEF0C4), SHINE = new Color(0xFFFFF4);

    private BetaTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(64, BetaTextures::glob), assets.resolve("textures/fx/beta_glob.png"));
        HakiTextures.save(YukiTextures.paint(128, BetaTextures::puddle), assets.resolve("textures/fx/beta_puddle.png"));
        HakiTextures.save(YukiTextures.paint(128, BetaTextures::boulder), assets.resolve("textures/fx/beta_boulder.png"));
        HakiTextures.save(coat(), assets.resolve("textures/entity/beta_coat.png"));
    }

    private static void glob(Graphics2D g) {
        g.setColor(DARK);
        g.fillOval(4, 4, 56, 56);
        g.setColor(MAIN);
        g.fillOval(7, 6, 50, 49);
        g.setColor(LIGHT);
        g.fillOval(13, 10, 32, 24);
        g.setColor(SHINE);
        g.fillOval(18, 13, 14, 9);
        g.fillOval(42, 38, 6, 5);
    }

    private static void puddle(Graphics2D g) {
        int[][] blobs = {{16, 22, 90, 80}, {4, 46, 40, 36}, {82, 12, 38, 38}, {72, 78, 46, 38}, {34, 92, 28, 28}, {46, 4, 28, 28}};
        g.setColor(DARK);
        for (int[] b : blobs) g.fillOval(b[0], b[1], b[2], b[3]);
        g.setColor(MAIN);
        for (int[] b : blobs) g.fillOval(b[0] + 3, b[1] + 3, b[2] - 6, b[3] - 7);
        g.setColor(LIGHT);
        g.fillOval(30, 32, 44, 22);
        g.setColor(SHINE);
        g.fillOval(38, 36, 20, 8);
        g.fillOval(90, 20, 14, 7);
        g.fillOval(84, 86, 12, 6);
    }

    /** Un masso avvolto nei fili. */
    private static void boulder(Graphics2D g) {
        g.setColor(new Color(0x3C3A38));
        g.fillPolygon(new int[]{30, 78, 116, 122, 98, 54, 12, 6}, new int[]{12, 5, 34, 78, 116, 123, 98, 48}, 8);
        g.setColor(new Color(0x7C7872));
        g.fillPolygon(new int[]{33, 76, 111, 116, 94, 56, 17, 12}, new int[]{17, 10, 37, 76, 111, 117, 94, 50}, 8);
        g.setColor(new Color(0xA09B93));
        g.fillPolygon(new int[]{33, 76, 84, 44}, new int[]{17, 10, 40, 48}, 4);
        g.setColor(new Color(0x5C5953));
        g.fillPolygon(new int[]{116, 94, 56, 78}, new int[]{76, 111, 117, 84}, 4);
        g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(DARK);
        g.drawArc(-10, 36, 150, 60, 200, 140);
        g.drawArc(34, -8, 60, 150, 100, 150);
        g.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(LIGHT);
        g.drawArc(-10, 35, 150, 60, 200, 140);
        g.drawArc(35, -8, 60, 150, 100, 150);
    }

    private static BufferedImage coat() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(3);
        int[][] parts = {{0, 0, 32, 16}, {16, 16, 24, 16}, {40, 16, 16, 16}, {0, 16, 16, 16}, {16, 48, 16, 16}, {32, 48, 16, 16}};
        for (int[] p : parts) for (int x = p[0]; x < p[0] + p[2]; x++) {
            int run = random.nextInt(7), drip = 3 + random.nextInt(4);
            for (int y = p[1]; y < p[1] + p[3]; y++) {
                int at = (y + run) % 8;
                image.setRGB(x, y, at < 2 ? 0xE0EEF0C4 : at < drip ? 0xC0C9CF7A : 0xC0AEB55E);
            }
        }
        // La faccia resta scoperta.
        for (int y = 10; y < 15; y++) for (int x = 9; x < 15; x++) image.setRGB(x, y, 0x30C9CF7A);
        return image;
    }
}
