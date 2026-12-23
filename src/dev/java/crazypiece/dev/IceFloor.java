package crazypiece.dev;

import crazypiece.client.gui.Ink;

import java.awt.image.BufferedImage;
import java.util.Random;

/** Il ghiaccio a terra: un'immagine di otto blocchi per lato che si ripete senza giunte. */
final class IceFloor {
    private static final int SIZE = 512;

    private IceFloor() {}

    /** Lastra liscia e limpida: ombre larghe, poche crepe lunghe, qualche bolla. @param sea più scuro, perché sotto c'è acqua */
    static BufferedImage draw(boolean sea) {
        double[] cracks = cracks(sea ? 41 : 43, 13, 260, 1.05), bubbles = bubbles(240, 5);
        return paint((x, y) -> {
            double deep = cloud(x, y, 7, 11), veil = Math.pow(cloud(x + 40, y, 5, 12), 3);
            int color = sea ? mix(0xE00F4C86, 0xE02F8AC8, deep) : mix(0xE64C9FD3, 0xE681C8EC, deep);
            color = mix(color, 0xF0D8F4FF, veil * (sea ? 0.45 : 0.75));
            return mix(color, 0xFAF4FDFF, Math.max(cracks[y * SIZE + x] * 0.85, bubbles[y * SIZE + x] * 0.4));
        });
    }

    private interface Dot {
        int at(int x, int y);
    }

    private static BufferedImage paint(Dot dot) {
        var image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SIZE; y++) for (int x = 0; x < SIZE; x++) image.setRGB(x, y, dot.at(x, y));
        return image;
    }

    /** Linee spezzate che si assottigliano e si ramificano, quanto luce fa ogni punto. */
    private static double[] cracks(long seed, int count, int length, double width) {
        double[] light = new double[SIZE * SIZE];
        var random = new Random(seed);
        for (int i = 0; i < count; i++) {
            crack(light, random, random.nextDouble() * SIZE, random.nextDouble() * SIZE, random.nextDouble() * Math.PI * 2, length, width, 2);
        }
        return light;
    }

    private static void crack(double[] light, Random random, double x, double y, double heading, double length, double width, int forks) {
        double turn = heading;
        int until = 0;
        for (int step = 0; step < length * 2; step++) {
            if (step == until) {
                turn = heading + random.nextGaussian() * 0.38;
                until += 14 + random.nextInt(34);
                if (forks > 0 && random.nextInt(3) == 0) {
                    crack(light, random, x, y, turn + (random.nextBoolean() ? 0.7 : -0.7), length * 0.35, width * 0.7, forks - 1);
                }
            }
            x += Math.cos(turn) * 0.5;
            y += Math.sin(turn) * 0.5;
            stamp(light, x, y, width * (1.15 - step / (length * 2)), 1);
        }
    }

    private static double[] bubbles(int count, long seed) {
        double[] light = new double[SIZE * SIZE];
        var random = new Random(seed);
        for (int i = 0; i < count; i++) stamp(light, random.nextDouble() * SIZE, random.nextDouble() * SIZE, 0.6 + random.nextDouble() * 1.3, 0.4 + random.nextDouble() * 0.6);
        return light;
    }

    private static void stamp(double[] light, double x, double y, double wide, double strength) {
        for (int py = (int) y - 4; py <= y + 4; py++) {
            for (int px = (int) x - 4; px <= x + 4; px++) {
                double away = Math.hypot(px - x, py - y) / wide;
                int at = Math.floorMod(py, SIZE) * SIZE + Math.floorMod(px, SIZE);
                light[at] = Math.max(light[at], strength * Math.exp(-away * away));
            }
        }
    }

    /** Macchie morbide da 0 a 1 che combaciano ai bordi. @param cells quante macchie per lato */
    private static double cloud(double x, double y, int cells, int seed) {
        double sum = 0, part = 0.55;
        for (int octave = 0; octave < 4; octave++, cells *= 2, part *= 0.5) sum += part * noise(x * cells / SIZE, y * cells / SIZE, cells, seed + octave);
        return Math.clamp((sum / 1.03 - 0.5) * 1.7 + 0.5, 0, 1);
    }

    private static double noise(double x, double y, int cells, int seed) {
        int left = (int) Math.floor(x), top = (int) Math.floor(y);
        double across = smooth(x - left), down = smooth(y - top);
        double high = corner(left, top, cells, seed) * (1 - across) + corner(left + 1, top, cells, seed) * across;
        double low = corner(left, top + 1, cells, seed) * (1 - across) + corner(left + 1, top + 1, cells, seed) * across;
        return high * (1 - down) + low * down;
    }

    private static double corner(int x, int y, int cells, int seed) {
        long mixed = Math.floorMod(x, cells) * 374761393L + Math.floorMod(y, cells) * 668265263L + seed * 982451653L;
        mixed = (mixed ^ mixed >> 13) * 1274126177L;
        return ((mixed ^ mixed >> 16) & 0xFFFF) / 65535.0;
    }

    private static double smooth(double at) {
        return at * at * (3 - 2 * at);
    }

    private static int mix(int from, int to, double part) {
        return Ink.mix(from, to, (float) Math.clamp(part, 0, 1));
    }
}