package crazypiece.dev;

import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;

/** Le immagini del fumo di Smoker: il pugno guantato in cima al braccio e la testa del serpente. */
final class MokuTextures {
    private static final Color LINE = new Color(0x5C606C), GLOVE = new Color(0xD9DBE2), LIGHT = new Color(0xFFFFFF), SHADE = new Color(0xA9ADB9);

    private MokuTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(64, MokuTextures::fist), assets.resolve("textures/fx/moku_fist.png"));
        HakiTextures.save(YukiTextures.paint(64, MokuTextures::snake), assets.resolve("textures/fx/moku_snake.png"));
    }

    private static void fist(Graphics2D g) {
        g.setColor(LINE);
        g.fillRoundRect(6, 10, 52, 46, 18, 18);
        g.setColor(SHADE);
        g.fillRoundRect(9, 13, 46, 40, 14, 14);
        g.setColor(GLOVE);
        for (int i = 0; i < 4; i++) g.fillRoundRect(10 + i * 11, 14, 10, 24, 8, 8);
        g.setColor(LIGHT);
        for (int i = 0; i < 4; i++) g.fillOval(12 + i * 11, 16, 6, 5);
        g.setColor(LINE);
        g.fillRoundRect(12, 36, 32, 13, 10, 10);
        g.setColor(GLOVE);
        g.fillRoundRect(14, 38, 28, 9, 8, 8);
    }

    private static void snake(Graphics2D g) {
        g.setColor(LINE);
        g.fillOval(6, 8, 52, 48);
        g.setColor(GLOVE);
        g.fillOval(9, 11, 46, 42);
        g.setColor(LIGHT);
        g.fillOval(14, 13, 24, 12);
        g.setColor(LINE);
        g.fillPolygon(new int[]{16, 28, 26}, new int[]{24, 29, 33}, 3);
        g.fillPolygon(new int[]{48, 36, 38}, new int[]{24, 29, 33}, 3);
        g.fillArc(16, 28, 32, 22, 190, 160);
        g.setColor(LIGHT);
        g.fillPolygon(new int[]{20, 25, 22}, new int[]{41, 42, 49}, 3);
        g.fillPolygon(new int[]{44, 39, 42}, new int[]{41, 42, 49}, 3);
    }
}
