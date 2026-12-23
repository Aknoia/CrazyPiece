package crazypiece.dev;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Le immagini dell'Ope Ope: il cubo in cui Law chiude ciò che stacca, e il frutto a forma di cuore. */
final class OpeTextures {
    private OpeTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(cube(), assets.resolve("textures/fx/ope_cube.png"));
        HakiTextures.save(fruit(), assets.resolve("textures/item/ope_ope_no_mi.png"));
    }

    /** Un cubo di vetro visto di spigolo: solo gli orli, il ripieno si intuisce. */
    private static BufferedImage cube() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(new Color(0x30FFFFFF, true));
        graphics.fillPolygon(new int[]{32, 58, 58, 32, 6, 6}, new int[]{4, 18, 46, 60, 46, 18}, 6);
        graphics.setColor(Color.WHITE);
        graphics.setStroke(new BasicStroke(2.5f));
        graphics.drawPolygon(new int[]{32, 58, 58, 32, 6, 6}, new int[]{4, 18, 46, 60, 46, 18}, 6);
        graphics.drawPolyline(new int[]{6, 32, 58}, new int[]{18, 32, 18}, 3);
        graphics.drawLine(32, 32, 32, 60);
        graphics.dispose();
        return image;
    }

    /** Nel manga ha la forma di un cuore. Il colore è una scelta della mod. */
    private static BufferedImage fruit() {
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        String[] rows = {
                "........g.......", ".......g........", "..ddd..g.ddd....", ".drrrdggdrrrd...", "drhrrrddrrsrrd..", "drrrsrrrrrrrrd..",
                "drsrrrrrsrrrrd..", "drrrrsrrrrsrrd..", ".drrrrrrrrrrd...", ".drrsrrrrsrrd...", "..drrrrrrrrd....", "...drrrsrrd.....",
                "....drrrrd......", ".....drrd.......", "......dd........", "................"};
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int color = switch (rows[y].charAt(x)) {
                    case 'g' -> 0xFF4F9A58;
                    case 'd' -> 0xFF6A1626;
                    case 'r' -> 0xFFD2394C;
                    case 's' -> 0xFF9E2438;
                    case 'h' -> 0xFFF6A0A8;
                    default -> 0;
                };
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
