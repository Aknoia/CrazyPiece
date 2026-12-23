package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Arc2D;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini del fulmine: scariche bianche orlate di celeste, il nastro delle forme, un tamburo e il corpo di Amaru. */
final class GoroTextures {
    private GoroTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        float[][] rims = {{26, 0.10f}, {17, 0.22f}, {10, 0.75f}};
        HakiTextures.save(HakiTextures.bolts(254, new Color(0x4FB4FF), rims, new Color(0xF4FBFF)), assets.resolve("textures/fx/goro_bolts.png"));
        HakiTextures.save(ribbon(), assets.resolve("textures/fx/goro_ribbon.png"));
        HakiTextures.save(drum(), assets.resolve("textures/fx/goro_drum.png"));
        HakiTextures.save(icon(), assets.resolve("textures/item/goro_goro_no_mi.png"));
        HakiTextures.save(amaru(), assets.resolve("textures/entity/amaru.png"));
    }

    /** Di traverso: centro bianco, alone celeste, bordo che sparisce. */
    private static BufferedImage ribbon() {
        var image = new BufferedImage(8, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 64; y++) {
            double away = Math.abs(y + 0.5 - 32) / 32;
            double core = Math.clamp((0.42 - away) / 0.14, 0, 1);
            double halo = Math.pow(1 - away, 1.6) * 0.85;
            int red = (int) (70 + 180 * core), green = (int) (165 + 87 * core), alpha = (int) (255 * Math.max(core, halo));
            for (int x = 0; x < 8; x++) image.setRGB(x, y, alpha << 24 | red << 16 | green << 8 | 255);
        }
        return image;
    }

    /** La pelle chiara di un tamburo, con i tre magatama che girano. */
    private static BufferedImage drum() {
        int size = 128;
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0xB98A2E));
        g.fill(new Ellipse2D.Double(2, 2, 124, 124));
        g.setColor(new Color(0xF3EAD2));
        g.fill(new Ellipse2D.Double(14, 14, 100, 100));
        g.setColor(new Color(0x23263A));
        for (int i = 0; i < 3; i++) {
            var comma = new Area(new Ellipse2D.Double(52, 24, 26, 26));
            comma.add(new Area(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND)
                    .createStrokedShape(new Arc2D.Double(28, 28, 72, 72, 85, 72, Arc2D.OPEN))));
            comma.transform(AffineTransform.getRotateInstance(i * Math.PI * 2 / 3, 64, 64));
            g.fill(comma);
        }
        g.dispose();
        return image;
    }

    /** Provvisoria: l'aspetto ufficiale del frutto non è stato verificato. Gialla, a saette, con il gambo a ricciolo. */
    private static BufferedImage icon() {
        String[] rows = {
                "........gg......", ".......g..g.....", ".......gg.......", "........g.......",
                ".....ooogooo....", "...ooyywyyyyoo..", "..oyywdyywdyyyo.", "..oywdyywdyywdo.",
                ".oyyydwyydwyyddo", ".oywddyywddyywdo", ".oyywdyyywdyyydo", ".oyywdyyywdyyddo",
                "..oydyywydyywdo.", "..oyyydyyyydddo.", "...ooyyydddddoo.", ".....ooooooo...."};
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int color = switch (rows[y].charAt(x)) {
                    case 'g' -> 0xFF4E8A2C;
                    case 'o' -> 0xFF6B3E0A;
                    case 'y' -> 0xFFF7C52B;
                    case 'd' -> 0xFFC9820F;
                    case 'w' -> 0xFFFFF6B8;
                    default -> 0;
                };
                image.setRGB(x, y, color);
            }
        }
        return image;
    }

    /** Sulla disposizione della pelle: un corpo celeste acceso, venato di bianco e giallo. */
    private static BufferedImage amaru() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(200);
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int light = random.nextInt(26);
                image.setRGB(x, y, 0xF0000000 | 34 + light << 16 | 104 + light << 8 | 214 + light);
            }
        }
        var g = image.createGraphics();
        for (int i = 0; i < 34; i++) {
            g.setColor(i % 5 == 0 ? new Color(0xFFF0A0) : new Color(0xF4FBFF));
            var vein = new Path2D.Double();
            double x = random.nextInt(64), y = random.nextInt(64);
            vein.moveTo(x, y);
            for (int k = 0; k < 5; k++) vein.lineTo(x += random.nextInt(7) - 3, y += 2 + random.nextInt(3));
            g.draw(vein);
        }
        // Gli occhi restano due tagli scuri, o il volto sparirebbe.
        g.setColor(new Color(0x14304F));
        g.fillRect(9, 12, 2, 1);
        g.fillRect(13, 12, 2, 1);
        g.dispose();
        return image;
    }
}
