package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;

/** Le immagini della cera: l'arpione, un anello e la palla in cui Galdino si chiude. */
final class DoruTextures {
    private static final Color CREAM = new Color(0xF5F0DC), LIGHT = new Color(0xFFFFFF), SHADE = new Color(0xD6CBA8), LINE = new Color(0x9C8C62);

    private DoruTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(64, DoruTextures::harpoon), assets.resolve("textures/fx/doru_harpoon.png"));
        HakiTextures.save(YukiTextures.paint(128, DoruTextures::ball), assets.resolve("textures/fx/doru_ball.png"));
        HakiTextures.save(YukiTextures.paint(64, DoruTextures::drop), assets.resolve("textures/fx/doru_drop.png"));
    }

    /** La punta guarda a destra. */
    private static void harpoon(Graphics2D g) {
        g.setColor(LINE);
        g.fillRect(2, 27, 44, 10);
        g.fillPolygon(new int[]{36, 62, 36, 42}, new int[]{14, 32, 50, 32}, 4);
        g.setColor(CREAM);
        g.fillRect(3, 29, 42, 6);
        g.fillPolygon(new int[]{39, 59, 39, 45}, new int[]{18, 32, 46, 32}, 4);
        g.setColor(LIGHT);
        g.fillRect(4, 29, 40, 2);
        g.fillPolygon(new int[]{40, 57, 45}, new int[]{20, 31, 31}, 3);
    }

    private static void ball(Graphics2D g) {
        g.setColor(LINE);
        g.fillOval(4, 4, 120, 120);
        g.setColor(SHADE);
        g.fillOval(7, 7, 114, 114);
        g.setColor(CREAM);
        g.fillOval(9, 8, 104, 102);
        g.setColor(LIGHT);
        g.fillOval(28, 20, 34, 22);
        // La cera cola dall'alto.
        g.setColor(LIGHT);
        for (int[] run : new int[][]{{48, 8, 40}, {62, 6, 62}, {78, 8, 34}, {92, 14, 28}}) g.fillRoundRect(run[0], run[1], 9, run[2], 9, 9);
        g.setColor(SHADE);
        g.setStroke(new BasicStroke(2.5f));
        g.drawArc(12, 58, 104, 34, 190, 160);
        g.drawArc(12, 82, 104, 26, 200, 140);
    }

    private static void drop(Graphics2D g) {
        g.setColor(LINE);
        g.fillOval(14, 22, 36, 38);
        g.fillPolygon(new int[]{17, 32, 47}, new int[]{34, 4, 34}, 3);
        g.setColor(CREAM);
        g.fillOval(17, 25, 30, 32);
        g.fillPolygon(new int[]{20, 32, 44}, new int[]{35, 10, 35}, 3);
        g.setColor(LIGHT);
        g.fillOval(23, 32, 8, 12);
    }
}
