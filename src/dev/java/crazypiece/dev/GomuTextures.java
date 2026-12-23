package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini della gomma: il pugno sfocato della raffica, la crepa a terra, gli arti neri del Gear 4 e l'oggetto. */
final class GomuTextures {
    private static final Color SKIN = new Color(0xF2B98A);
    private static final Color SKIN_SHADE = new Color(0xC57F52);
    /** Righe di un arto nella skin. */
    private static final int LIMB = 12;

    private GomuTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(fist(), assets.resolve("textures/fx/gomu_fist.png"));
        HakiTextures.save(crack(), assets.resolve("textures/fx/gomu_crack.png"));
        HakiTextures.save(hardened(), assets.resolve("textures/entity/gear_fourth.png"));
        HakiTextures.save(fruit(), assets.resolve("textures/item/gomu_gomu_no_mi.png"));
    }

    private static BufferedImage fist() {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setColor(SKIN);
        graphics.fillRect(3, 3, 10, 10);
        graphics.setColor(SKIN_SHADE);
        for (int y = 5; y < 13; y += 3) graphics.fillRect(6, y, 7, 1);
        graphics.fillRect(3, 12, 10, 1);
        graphics.dispose();
        return image;
    }

    /** Crepe che partono dal centro, dentro un cerchio di terra schiacciata. */
    private static BufferedImage crack() {
        int size = 256;
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        var random = new Random(421);
        graphics.setColor(new Color(20, 16, 14, 90));
        graphics.fillOval(70, 70, 116, 116);
        for (int i = 0; i < 13; i++) {
            double angle = Math.PI * 2 * i / 13 + random.nextDouble() * 0.3, x = 128, y = 128;
            int steps = 5 + random.nextInt(3);
            for (int step = 0; step < steps; step++) {
                double turn = angle + (random.nextDouble() - 0.5) * 0.9, length = 11 + random.nextDouble() * 9;
                double nextX = x + Math.cos(turn) * length, nextY = y + Math.sin(turn) * length;
                graphics.setColor(new Color(18, 14, 12, 235));
                graphics.setStroke(new BasicStroke(6.5f * (steps - step) / steps, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                graphics.drawLine((int) x, (int) y, (int) nextX, (int) nextY);
                x = nextX;
                y = nextY;
            }
        }
        graphics.dispose();
        return image;
    }

    /** Braccia e gambe indurite: nere e lucide, con il bordo a fiamme rosse verso il busto. */
    private static BufferedImage hardened() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int[] limb : new int[][]{{40, 16}, {32, 48}, {0, 16}, {16, 48}}) {
            for (int x = 0; x < 16; x++) {
                int flame = 2 + new int[]{0, 1, 3, 1}[x % 4];
                for (int y = 0; y < LIMB; y++) {
                    if (y < flame) continue;
                    boolean edge = y == flame, shine = x % 4 == 1 && y > flame + 1;
                    image.setRGB(limb[0] + x, limb[1] + 4 + y, edge ? 0xFFB3261C : shine ? 0xFF3B3548 : 0xFF17131F);
                }
            }
            for (int x = 8; x < 12; x++) {
                for (int y = 0; y < 4; y++) image.setRGB(limb[0] + x, limb[1] + y, 0xFF17131F);
            }
        }
        return image;
    }

    /** Il frutto viola a riccioli mangiato da Rufy nel capitolo 1. Il colore viene dalle tavole a colori. */
    private static BufferedImage fruit() {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        String[] rows = {
                ".......gg.......", "......gg........", "...ddddgdddd....", "..dppppgpppplp..", ".dpplppppplpppd.", ".dplpdpppldpppd.",
                ".dplppdppplppdd.", ".dpplppppppppdd.", ".dppppplppplppd.", ".dplpplpdplpdpd.", ".dlpdpplpplpppd.", ".dplpppppppllpd.",
                "..dplpppplppdd..", "...ddppppppdd...", ".....dddddd.....", "................"};
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int color = switch (rows[y].charAt(x)) {
                    case 'g' -> 0xFF5CA05A;
                    case 'd' -> 0xFF3F1F63;
                    case 'p' -> 0xFF7E45B4;
                    case 'l' -> 0xFFB98AE2;
                    default -> 0;
                };
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
