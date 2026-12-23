package crazypiece.dev;

import crazypiece.client.gui.Ink;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import java.util.Random;

/** Le immagini del ghiaccio: le otto tinte delle forme, i due blocchi, il guscio di chi è congelato e l'oggetto. */
final class HieTextures {
    private static final Color DEEP = new Color(0x2F6C93);
    private static final Color SKY = new Color(0xA9DDF0);
    private static final Color WHITE = new Color(0xF2FBFF);

    private HieTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        HakiTextures.save(shades(), assets.resolve("textures/fx/hie_ice.png"));
        HakiTextures.save(flake(), assets.resolve("textures/fx/hie_flake.png"));
        HakiTextures.save(IceFloor.draw(true), assets.resolve("textures/block/melting_ice.png"));
        HakiTextures.save(IceFloor.draw(false), assets.resolve("textures/block/frost.png"));
        HakiTextures.save(shell(), assets.resolve("textures/entity/hie_shell.png"));
        HakiTextures.save(icon(), assets.resolve("textures/item/hie_hie_no_mi.png"));
    }

    /** Da 0, blu profondo, a 1, bianco. */
    private static int ice(double light, int alpha) {
        double at = Math.clamp(light, 0, 1) * 2;
        Color from = at < 1 ? DEEP : SKY, to = at < 1 ? SKY : WHITE;
        double part = at < 1 ? at : at - 1;
        int red = (int) (from.getRed() + (to.getRed() - from.getRed()) * part);
        int green = (int) (from.getGreen() + (to.getGreen() - from.getGreen()) * part);
        int blue = (int) (from.getBlue() + (to.getBlue() - from.getBlue()) * part);
        return alpha << 24 | red << 16 | green << 8 | blue;
    }

    /** Macchie morbide, da 0 a 1. */
    private static double noise(double x, double y, int seed) {
        int left = (int) Math.floor(x), top = (int) Math.floor(y);
        double across = smooth(x - left), down = smooth(y - top);
        double high = dot(left, top, seed) * (1 - across) + dot(left + 1, top, seed) * across;
        double low = dot(left, top + 1, seed) * (1 - across) + dot(left + 1, top + 1, seed) * across;
        return high * (1 - down) + low * down;
    }

    private static double smooth(double at) {
        return at * at * (3 - 2 * at);
    }

    private static double dot(int x, int y, int seed) {
        long mixed = x * 374761393L + y * 668265263L + seed * 982451653L;
        mixed = (mixed ^ mixed >> 13) * 1274126177L;
        return ((mixed ^ mixed >> 16) & 0xFFFF) / 65535.0;
    }

    private static int blend(int from, int to, double part) {
        return Ink.mix(from, to, (float) Math.clamp(part, 0, 1));
    }

    /**
     * Otto strisce, una per tinta, dal blu profondo al celeste. Ogni striscia contiene un triangolo: dentro nuvole e venature
     * bianche, lungo gli spigoli una luce netta.
     */
    private static BufferedImage shades() {
        int wide = 96, high = 192;
        var image = new BufferedImage(wide * 8, high, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < image.getWidth(); x++) {
            for (int y = 0; y < high; y++) {
                double lit = x / wide / 7.0, across = (x % wide + 0.5) / wide, up = 1 - (y + 0.5) / high;
                double edge = Math.min(up * 0.6, Math.min(across - up / 2, 1 - up / 2 - across));
                double cloud = noise(x / 13.0, y / 17.0, 7) * 0.65 + noise(x / 5.0, y / 6.0, 8) * 0.35;
                int color = blend(0xB00B3F78, 0xC82E9BDB, lit * 1.1 + (cloud - 0.5) * 0.35);
                color = blend(color, 0xE8C4F3FF, Math.max(lit - 0.6, 0) * 1.4 + up * 0.18);
                if (Math.abs(noise(x / 19.0 + cloud, y / 27.0, 9) - 0.5) < 0.018) color = blend(color, 0xFFE9FCFF, 0.7);
                image.setRGB(x, y, blend(color, 0xFFF6FEFF, Math.pow(Math.clamp(1 - edge / 0.09, 0, 1), 1.6)));
            }
        }
        return image;
    }

    /** Una scintilla a quattro punte: la luce presa da una scheggia che gira. */
    private static BufferedImage flake() {
        int size = 128;
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                double dx = (x + 0.5) / 64 - 1, dy = (y + 0.5) / 64 - 1, away = Math.hypot(dx, dy);
                double star = 0.02 / (Math.abs(dx * dy) + 0.02) * Math.max(1 - away, 0);
                double light = Math.clamp(star * star * 1.6 + Math.exp(-away * away * 60), 0, 1);
                image.setRGB(x, y, (int) (255 * light) << 24 | blend(0x66C8FF, 0xFFFFFF, light * 1.4) & 0xFFFFFF);
            }
        }
        return image;
    }
    /** Copre qualunque corpo: sotto si intravede chi c'è. */
    private static BufferedImage shell() {
        return slabs(128, 60, 320, 0xA01A66A6, 0xB44DB4E8, 0xF0F0FCFF);
    }

    /** Lastre a facce che combaciano sui bordi, ognuna della sua tinta, con una vena chiara dove due si toccano. */
    private static BufferedImage slabs(int size, int count, long seed, int deep, int light, int vein) {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(seed);
        double[][] centers = new double[count][];
        // Due centri troppo vicini farebbero una macchia bianca al posto di una vena.
        double apart = 0.62 * size / Math.sqrt(count);
        for (int i = 0; i < count; ) {
            double[] center = {random.nextDouble() * size, random.nextDouble() * size, random.nextDouble()};
            boolean free = true;
            for (int j = 0; j < i; j++) free &= away(centers[j], center[0], center[1], size) > apart;
            if (free) centers[i++] = center;
        }
        for (int x = 0; x < size; x++) {
            for (int y = 0; y < size; y++) {
                double near = Double.MAX_VALUE, second = Double.MAX_VALUE, tint = 0;
                for (double[] center : centers) {
                    double away = away(center, x, y, size);
                    if (away < near) {
                        second = near;
                        near = away;
                        tint = center[2];
                    } else if (away < second) second = away;
                }
                int color = blend(deep, light, tint * 0.75 + near / size * 0.6 + random.nextDouble() * 0.08);
                image.setRGB(x, y, blend(color, vein, 1.3 - (second - near) / 1.6));
            }
        }
        return image;
    }
    /** La distanza su un'immagine che si ripete: il bordo destro tocca il sinistro. */
    private static double away(double[] center, double x, double y, int size) {
        double dx = Math.abs(center[0] - x), dy = Math.abs(center[1] - y);
        return Math.hypot(Math.min(dx, size - dx), Math.min(dy, size - dy));
    }

    /** Provvisoria: nelle fonti lette l'aspetto del frutto risulta sconosciuto. Celeste e a facce, con il gambo a ricciolo. */
    private static BufferedImage icon() {
        String[] rows = {
                ".......gg.......", "......g..g......", ".......g.g......", "........gg......",
                "....oooogooo....", "...owwllogllo...", "..owwllldollldo.", ".owwlllddllllddo",
                ".owlllddwwlllddo", ".olllddwwllllddo", ".ollddowwllldddo", ".olddllowlldddo.",
                "..oddllloddddlo.", "..odddllldddloo.", "...oodddddddoo..", ".....oooooo....."};
        var image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 16; y++) {
            for (int x = 0; x < 16; x++) {
                int color = switch (rows[y].charAt(x)) {
                    case 'g' -> 0xFF4E9A6A;
                    case 'o' -> 0xFF1D3F5C;
                    case 'w' -> ice(1, 255);
                    case 'l' -> ice(0.55, 255);
                    case 'd' -> ice(0.25, 255);
                    default -> 0;
                };
                image.setRGB(x, y, color);
            }
        }
        return image;
    }
}
