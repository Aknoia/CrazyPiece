package crazypiece.dev;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Le immagini dell'Ambizione: quattro fulmini neri orlati di rosso, un'onda nera, e le braccia nere e lucide sulla pelle del giocatore. */
final class HakiTextures {
    private static final int CELL = 256;

    private HakiTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        float[][] rims = {{20, 0.08f}, {14, 0.18f}, {9, 0.95f}};
        save(bolts(1010, new Color(0.92f, 0.07f, 0.13f), rims, new Color(0.03f, 0.01f, 0.04f)), assets.resolve("textures/fx/haki_bolts.png"));
        save(ring(), assets.resolve("textures/fx/haki_ring.png"));
        save(redArms(), assets.resolve("textures/entity/internal.png"));
        save(arms(), assets.resolve("textures/entity/armament.png"));
    }

    static void save(BufferedImage image, Path file) {
        try {
            Files.createDirectories(file.getParent());
            ImageIO.write(image, "png", file.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Quattro fulmini, uno per casella.
     *
     * @param rims larghezza e forza di ogni orlo, dal più largo
     */
    static BufferedImage bolts(long seed, Color rim, float[][] rims, Color core) {
        var image = new BufferedImage(CELL * 2, CELL * 2, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(seed);
        for (int cell = 0; cell < 4; cell++) {
            var graphics = image.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            graphics.translate(cell % 2 * CELL, cell / 2 * CELL);
            graphics.clipRect(2, 2, CELL - 4, CELL - 4);
            var branches = new ArrayList<List<double[]>>();
            var trunk = path(random, CELL * 0.5, 14, CELL * (0.35 + 0.3 * random.nextDouble()), CELL - 14, 46);
            branches.add(trunk);
            for (int i = 0; i < 5; i++) {
                double[] from = trunk.get((int) (trunk.size() * (0.1 + 0.15 * i)));
                double side = i % 2 == 0 ? 1 : -1;
                branches.add(path(random, from[0], from[1], from[0] + side * (30 + random.nextInt(45)),
                        Math.min(from[1] + 45 + random.nextInt(60), CELL - 16), 16));
            }
            // Prima tutti gli orli, poi tutti i centri: dove i rami si toccano il nero resta unito.
            for (float[] edge : rims) {
                fill(graphics, branches, edge[0], new Color(rim.getRed(), rim.getGreen(), rim.getBlue(), (int) (255 * edge[1])));
            }
            fill(graphics, branches, 5.5f, core);
            graphics.dispose();
        }
        return image;
    }

    /** Ogni ramo è una lama: larga dove nasce, una punta dove finisce. */
    private static void fill(Graphics2D graphics, List<List<double[]>> branches, float width, Color color) {
        graphics.setColor(color);
        for (int b = 0; b < branches.size(); b++) {
            var points = branches.get(b);
            var blade = new Path2D.Double(Path2D.WIND_NON_ZERO);
            int last = points.size() - 1;
            blade.moveTo(points.getFirst()[0], points.getFirst()[1]);
            for (int i = 1; i < last; i++) edge(blade, points, i, half(width, b, i, last));
            blade.lineTo(points.get(last)[0], points.get(last)[1]);
            for (int i = last - 1; i > 0; i--) edge(blade, points, i, -half(width, b, i, last));
            blade.closePath();
            graphics.fill(blade);
        }
    }

    private static double half(float width, int branch, int point, int last) {
        return width / 2 * (branch == 0 ? 1.3 : 0.8) * Math.pow(1 - (double) point / last, 0.7);
    }

    private static void edge(Path2D blade, List<double[]> points, int i, double offset) {
        double[] a = points.get(i - 1), p = points.get(i), b = points.get(i + 1);
        double length = Math.hypot(b[0] - a[0], b[1] - a[1]) + 0.001;
        blade.lineTo(p[0] - (b[1] - a[1]) / length * offset, p[1] + (b[0] - a[0]) / length * offset);
    }

    /** Un anello d'inchiostro: netto fuori, sfumato verso il centro. */
    private static BufferedImage ring() {
        var image = new BufferedImage(CELL, CELL, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < CELL; y++) {
            for (int x = 0; x < CELL; x++) {
                double radius = Math.hypot(x + 0.5 - CELL / 2.0, y + 0.5 - CELL / 2.0) / (CELL / 2.0);
                double outside = Math.clamp((0.96 - radius) / 0.04, 0, 1);
                double inside = Math.clamp((radius - 0.55) / 0.37, 0, 1);
                int alpha = (int) (235 * outside * Math.pow(inside, 2.5));
                image.setRGB(x, y, alpha << 24 | 0x0C0814);
            }
        }
        return image;
    }
    /** Una linea spezzata: ogni metà si sposta di lato, sempre meno. */
    private static List<double[]> path(Random random, double x0, double y0, double x1, double y1, double wander) {
        List<double[]> points = List.of(new double[]{x0, y0}, new double[]{x1, y1});
        for (; wander > 4; wander *= 0.52) {
            var finer = new ArrayList<double[]>();
            for (int i = 0; i + 1 < points.size(); i++) {
                double[] a = points.get(i), b = points.get(i + 1);
                double length = Math.hypot(b[0] - a[0], b[1] - a[1]) + 0.001;
                double shift = (random.nextDouble() * 2 - 1) * wander;
                finer.add(a);
                finer.add(new double[]{(a[0] + b[0]) / 2 - (b[1] - a[1]) / length * shift,
                        (a[1] + b[1]) / 2 + (b[0] - a[0]) / length * shift});
            }
            finer.add(points.getLast());
            points = finer;
        }
        return points;
    }

    /** Nella disposizione della pelle: braccia e maniche. Dal gomito in giù è tutto nero, sopra sfuma a chiazze. */
    private static BufferedImage arms() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(597);
        int[][] parts = {{40, 16}, {40, 32}, {32, 48}, {48, 48}};
        for (int[] part : parts) {
            for (int x = 0; x < 16; x++) {
                // Il lato della mano: metà destra della riga alta.
                if (x >= 8 && x < 12) for (int y = 0; y < 4; y++) image.setRGB(part[0] + x, part[1] + y, lacquer(x, 14, random));
                int edge = 6 + random.nextInt(3);
                for (int y = 4; y < 16; y++) {
                    int alpha = y >= edge ? 255 : y == edge - 1 ? 130 : 0;
                    if (alpha > 0) image.setRGB(part[0] + x, part[1] + y, lacquer(x, y, random) & 0xFFFFFF | alpha << 24);
                }
            }
        }
        return image;
    }

    /** Sopra il nero: più rosso sul pugno, che sfuma fino a sparire al gomito. */
    private static BufferedImage redArms() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        var random = new Random(947);
        int[][] parts = {{40, 16}, {40, 32}, {32, 48}, {48, 48}};
        for (int[] part : parts) {
            for (int x = 0; x < 16; x++) {
                if (x >= 8 && x < 12) for (int y = 0; y < 4; y++) image.setRGB(part[0] + x, part[1] + y, red(0.62, random));
                for (int y = 7; y < 16; y++) {
                    image.setRGB(part[0] + x, part[1] + y, red(0.62 * Math.pow((y - 6) / 9.0, 1.6), random));
                }
            }
        }
        return image;
    }

    private static int red(double strength, Random random) {
        int alpha = (int) (255 * Math.clamp(strength + random.nextDouble() * 0.1 - 0.05, 0, 1));
        return alpha << 24 | 205 + random.nextInt(30) << 16 | 14 << 8 | 26;
    }

    /** Quasi nero, con una striscia di luce verticale su ogni faccia: il riflesso che nel manga resta bianco. */
    private static int lacquer(int x, int y, Random random) {
        int column = x % 4;
        int shine = column == 1 ? y > 7 && y < 12 ? 120 : 46 : column == 2 ? 20 : 4;
        int noise = random.nextInt(6);
        int red = 14 + shine * 80 / 100 + noise, green = 11 + shine * 78 / 100 + noise, blue = 22 + shine + noise;
        return 0xFF000000 | red << 16 | green << 8 | Math.min(blue, 255);
    }
}
