package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini del veleno: una testa di drago, una pozza, una goccia, la bolla e la pelle del demone. */
final class DokuTextures {
    private static final Color DEEP = new Color(0x3E1457), MAIN = new Color(0x8E3FB5), LIGHT = new Color(0xD98CF0), SHINE = new Color(0xF7E0FF);

    private DokuTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(YukiTextures.paint(128, DokuTextures::dragon), assets.resolve("textures/fx/doku_dragon.png"));
        HakiTextures.save(YukiTextures.paint(128, g -> pool(g, DEEP, MAIN, LIGHT)), assets.resolve("textures/fx/doku_pool.png"));
        HakiTextures.save(YukiTextures.paint(128, g -> pool(g, new Color(0x4A0612), new Color(0xC4142B), new Color(0xFF7A6B))), assets.resolve("textures/fx/doku_red_pool.png"));
        HakiTextures.save(YukiTextures.paint(64, g -> drop(g, DEEP, MAIN, LIGHT)), assets.resolve("textures/fx/doku_drop.png"));
        HakiTextures.save(YukiTextures.paint(64, g -> drop(g, new Color(0x4A0612), new Color(0xC4142B), new Color(0xFF7A6B))), assets.resolve("textures/fx/doku_red_drop.png"));
        HakiTextures.save(YukiTextures.paint(64, DokuTextures::bubble), assets.resolve("textures/fx/doku_bubble.png"));
        HakiTextures.save(demon(), assets.resolve("textures/entity/doku_demon.png"));
    }

    /** Di faccia: la testa viene verso chi guarda, con la bocca aperta. */
    private static void dragon(Graphics2D g) {
        g.setColor(DEEP);
        g.fillPolygon(new int[]{18, 40, 34}, new int[]{4, 34, 44}, 3);
        g.fillPolygon(new int[]{110, 88, 94}, new int[]{4, 34, 44}, 3);
        g.fillOval(16, 22, 96, 98);
        g.setColor(MAIN);
        g.fillOval(20, 25, 88, 88);
        g.setColor(LIGHT);
        g.fillOval(30, 29, 48, 20);
        g.setColor(DEEP);
        g.fillOval(34, 64, 60, 46);
        g.setColor(SHINE);
        for (int i = 0; i < 4; i++) {
            int x = 38 + i * 14;
            g.fillPolygon(new int[]{x, x + 10, x + 5}, new int[]{68, 68, 84}, 3);
            g.fillPolygon(new int[]{x, x + 10, x + 5}, new int[]{107, 107, 92}, 3);
        }
        g.fillPolygon(new int[]{32, 54, 50}, new int[]{46, 54, 60}, 3);
        g.fillPolygon(new int[]{96, 74, 78}, new int[]{46, 54, 60}, 3);
    }

    private static void pool(Graphics2D g, Color deep, Color main, Color light) {
        int[][] blobs = {{14, 20, 92, 84}, {4, 48, 46, 40}, {78, 14, 42, 44}, {70, 74, 48, 40}, {30, 88, 34, 32}, {40, 6, 32, 30}};
        g.setColor(deep);
        for (int[] b : blobs) g.fillOval(b[0], b[1], b[2], b[3]);
        g.setColor(new Color(main.getRed(), main.getGreen(), main.getBlue(), 235));
        for (int[] b : blobs) g.fillOval(b[0] + 3, b[1] + 3, b[2] - 6, b[3] - 6);
        g.setColor(light);
        g.fillOval(34, 34, 26, 10);
        g.fillOval(74, 62, 14, 7);
        g.fillOval(88, 28, 14, 6);
        g.setColor(deep);
        g.setStroke(new BasicStroke(2));
        g.drawOval(52, 72, 12, 10);
        g.drawOval(28, 58, 8, 7);
    }

    private static void drop(Graphics2D g, Color deep, Color main, Color light) {
        g.setColor(deep);
        g.fillOval(12, 20, 40, 40);
        g.fillPolygon(new int[]{15, 32, 49}, new int[]{33, 2, 33}, 3);
        g.setColor(main);
        g.fillOval(15, 23, 34, 34);
        g.fillPolygon(new int[]{18, 32, 46}, new int[]{34, 9, 34}, 3);
        g.setColor(light);
        g.fillOval(21, 30, 9, 14);
    }

    private static void bubble(Graphics2D g) {
        g.setColor(new Color(0x90D98CF0, true));
        g.fillOval(3, 3, 58, 58);
        g.setColor(MAIN);
        g.setStroke(new BasicStroke(3));
        g.drawOval(3, 3, 58, 58);
        g.setColor(SHINE);
        g.fillOval(15, 12, 16, 10);
        g.fillOval(42, 40, 6, 6);
    }

    /** Lo schema di una skin: veleno rosso semitrasparente che cola, ossa scure in mezzo e un teschio al posto della faccia. */
    private static BufferedImage demon() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(7);
        int[][] parts = {{0, 0, 32, 16}, {16, 16, 24, 16}, {40, 16, 16, 16}, {0, 16, 16, 16}, {16, 48, 16, 16}, {32, 48, 16, 16}};
        for (int[] p : parts) for (int x = p[0]; x < p[0] + p[2]; x++) {
            int run = random.nextInt(6);
            for (int y = p[1]; y < p[1] + p[3]; y++) {
                boolean streak = (y + run) % 7 < 2;
                image.setRGB(x, y, streak ? 0xC8FF5A4A : 0xA8C4142B);
            }
        }
        // Costole e ossa lunghe.
        for (int y = 21; y < 31; y += 2) for (int x = 20; x < 28; x++) if (x != 23 && x != 24) image.setRGB(x, y, 0xE62A0710);
        for (int y = 20; y < 32; y++) for (int x : new int[]{23, 24, 45, 5, 21, 37}) if (x == 23 || x == 24 || x == 45 || x == 5) image.setRGB(x, y, 0xE62A0710);
        for (int y = 52; y < 64; y++) for (int x : new int[]{21, 37}) image.setRGB(x, y, 0xE62A0710);
        String[] face = {"........", ".wwwwww.", "wwwwwwww", "wddwwddw", "wdDwwDdw", "wwwddwww", ".wwwwww.", ".wdwdwd."};
        for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) {
            int color = switch (face[y].charAt(x)) {
                case 'w' -> 0xF0F4D9C8;
                case 'd' -> 0xF02A0710;
                case 'D' -> 0xFFFF3B2A;
                default -> 0;
            };
            if (color != 0) image.setRGB(8 + x, 8 + y, color);
        }
        return image;
    }
}
