package crazypiece.dev;


import java.awt.BasicStroke;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.util.function.Consumer;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.Graphics2D;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.awt.RenderingHints;

/** Segni disegnati che più frutti usano: crepe, fori, tagli e lame d'acciaio, la lama di ghiaccio e lo scoppio di Mr. 5. */
final class MarkTextures {
    private static final int SIZE = 128;

    private MarkTextures() {}

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        Path fx = assets.resolve("textures/fx");
        HakiTextures.save(paint(MarkTextures::crack), fx.resolve("mark_crack.png"));
        HakiTextures.save(paint(MarkTextures::holes), fx.resolve("mark_holes.png"));
        HakiTextures.save(pixels(256, MarkTextures::cut), fx.resolve("mark_cut.png"));
        HakiTextures.save(pixels(256, MarkTextures::petal), fx.resolve("mark_petal.png"));
        HakiTextures.save(pixels(256, MarkTextures::cross), fx.resolve("mark_cross.png"));
        HakiTextures.save(blast(), fx.resolve("bomu_blast.png"));
        Path body = assets.resolve("textures/entity");
        HakiTextures.save(blade(0x39424E, 0x93A0AE, 0xFFFFFF, false), body.resolve("steel_blade.png"));
        HakiTextures.save(blade(0x2F7FB8, 0x8FD4F5, 0xFFFFFF, true), body.resolve("ice_blade.png"));
        HakiTextures.save(steelSkin(), body.resolve("steel_skin.png"));
    }

    private static BufferedImage paint(Consumer<Graphics2D> drawing) {
        var image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        var graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        drawing.accept(graphics);
        graphics.dispose();
        return image;
    }

    /** Crepe che partono dal centro e si assottigliano, con un labbro chiaro che dà spessore. */
    private static void crack(Graphics2D g) {
        var random = new Random(112);
        for (int i = 0; i < 9; i++) branch(g, random, 64, 64, i * Math.PI * 2 / 9 + random.nextDouble() * 0.4, 7, 6.5f);
        g.setColor(new Color(0xE01A1512, true));
        g.fill(new Ellipse2D.Double(56, 57, 16, 14));
    }

    private static void branch(Graphics2D g, Random random, double x, double y, double angle, int left, float width) {
        if (left == 0) return;
        double length = 7 + random.nextDouble() * 4, turned = angle + (random.nextDouble() - 0.5) * 0.9;
        double toX = x + Math.cos(turned) * length, toY = y + Math.sin(turned) * length;
        g.setStroke(new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(new Color(0x70D8CCBC, true));
        g.draw(new Line2D.Double(x + 1.6, y + 1.6, toX + 1.6, toY + 1.6));
        g.setColor(new Color(0xF01A1512, true));
        g.draw(new Line2D.Double(x, y, toX, toY));
        if (left < 6 && random.nextInt(3) == 0) branch(g, random, toX, toY, turned + (random.nextBoolean() ? 0.9 : -0.9), left - 2 > 0 ? left - 2 : 0, width * 0.6f);
        branch(g, random, toX, toY, angle, left - 1, width * 0.82f);
    }

    /** Fori rotondi fitti, più radi verso il bordo. */
    private static void holes(Graphics2D g) {
        for (int i = 0; i < 19; i++) {
            double far = 11.5 * Math.sqrt(i) * 1.12, turn = i * 2.39996;
            double x = 64 + Math.cos(turn) * far, y = 64 + Math.sin(turn) * far, r = 5;
            g.setColor(new Color(0xA0D8CCBC, true));
            g.fill(new Ellipse2D.Double(x - r - 1, y - r - 1, 2 * r + 3.5, 2 * r + 3.5));
            g.setColor(new Color(0xFF14100E));
            g.fill(new Ellipse2D.Double(x - r, y - r, 2 * r, 2 * r));
        }
    }

    /** Un taglio: il filo bianco al centro, l'acciaio intorno, un alone che sfuma e qualche riga più corta di fianco. */
    private static int slash(double along, double off) {
        double x = Math.abs(along);
        if (x >= 1) return 0;
        double body = Math.pow(1 - x * x, 0.8);
        double side = Math.abs(off) / (0.055 * body + 1.0E-4);
        double glow = Math.max(1 - Math.abs(off) / (0.17 * body + 1.0E-4), 0);
        int color = 0;
        if (glow > 0) color = shade(0xC9DCEC, glow * glow * 0.45);
        if (side < 1.35) color = side < 0.45 ? 0xFFFFFFFF : mix(0xFFFFFFFF, 0xFF8FA0B2, Math.min((side - 0.45) / 0.55, 1));
        if (side >= 1 && side < 1.35) color = shade(0x54616F, 1 - (side - 1) / 0.35 * 0.6);
        for (double[] streak : new double[][]{{0.11, 0.55, -0.12}, {-0.1, 0.42, 0.2}}) {
            double u = (along - streak[2]) / streak[1];
            if (Math.abs(u) < 1 && Math.abs(off - streak[0] * body) < 0.011 * (1 - u * u)) color = 0xD8E8F0F7;
        }
        return color;
    }

    private static int cut(double x, double y) {
        return slash(x, y);
    }

    private static int cross(double x, double y) {
        double d = Math.sqrt(0.5);
        int one = slash((x + y) * d, (y - x) * d), two = slash((x - y) * d, (x + y) * d);
        return (one >>> 24) > (two >>> 24) || (one >>> 24) == (two >>> 24) && (one & 0xFF) > (two & 0xFF) ? one : two;
    }

    /** Una lama ricurva in piedi: dorso scuro, sguscio, piano spazzolato, e il filo chiaro dal lato in cui taglia. */
    private static int petal(double x, double y) {
        double tall = 0.97;
        if (Math.abs(y) >= tall) return 0;
        double open = 1 - y * y / (tall * tall), back = -0.42 + 0.72 * open, edge = -0.42 + 0.16 * open;
        if (x > back + 0.02 || x < edge - 0.02) return 0;
        double across = (back - x) / Math.max(back - edge, 1.0E-4);
        double brushed = noise(y * 9 + 40, across * 70) * 0.16 - 0.08;
        double band = 0.16 * Math.max(Math.sin(y * 5.5 + across * 1.2), 0);
        if (across < 0.07 || across > 1.0) return 0xFF39424E;
        if (across < 0.3) return grey(0.47 + brushed + band * 0.5);
        if (across < 0.36) return grey(0.36);
        if (across < 0.62) return grey(0.68 + brushed + band);
        if (across < 0.67) return 0xFFF4F8FC;
        return mix(0xFFB9C6D3, 0xFFFFFFFF, (across - 0.67) / 0.33);
    }

    /** La lama in mano: il dorso in alto, il filo in basso, dalla base a sinistra alla punta a destra. */
    private static BufferedImage blade(int dark, int mid, int light, boolean clear) {
        var image = new BufferedImage(128, 32, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 32; y++) for (int x = 0; x < 128; x++) {
            double brushed = noise(x * 0.09, y * 1.7) * 0.34 - 0.17;
            // Due riflessi di traverso, come su una lama lucida.
            double bar = Math.max(1 - Math.abs((x + y * 0.8) % 58 - 24) / 7, 0) * 0.45;
            double wavy = 21 + Math.sin(x * 0.35) * 1.3 + noise(x * 0.3, 3) * 1.6;
            double lit = y < 2 ? 0.05 : y < 8 ? 0.42 + brushed : y < 11 ? 0.2 + brushed * 0.5 : y < 17 ? 0.55 + brushed + bar : y == 17 ? 0.95
                    : y < wavy ? 0.7 + brushed * 0.5 + bar * 0.6 : y < 29 ? 0.88 : 1;
            int color = lit < 0.5 ? mix(0xFF000000 | dark, 0xFF000000 | mid, lit * 2) : mix(0xFF000000 | mid, 0xFF000000 | light, lit * 2 - 1);
            image.setRGB(x, y, clear ? color & 0xFFFFFF | (int) (150 + 105 * Math.min(Math.max(lit, 0), 1)) << 24 : color);
        }
        return image;
    }

    /** L'acciaio che copre un corpo intero, disposto come una skin: righe di spazzola e un riflesso largo. */
    private static BufferedImage steelSkin() {
        var image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < 64; y++) for (int x = 0; x < 64; x++) {
            double lit = 0.5 + noise(x * 0.18, y * 1.7) * 0.26 - 0.13 + Math.max(1 - Math.abs((x + y * 2) % 32 - 12) / 6.0, 0) * 0.3;
            image.setRGB(x, y, grey(lit) & 0xFFFFFF | 0xDC000000);
        }
        return image;
    }

    private static final int FRAME = 128, FRAMES = 4, SAMPLES = 3;

    /** Un batuffolo dello scoppio: da che parte va, quanto è lontano e grosso, quanto in fretta si spegne. */
    private record Puff(double x, double y, double z, double far, double size, double cools) {}

    /** Sedici fotogrammi: un lampo, una palla di nubi gialle e arancioni che si gonfia, poi fumo che si sfalda. */
    private static BufferedImage blast() {
        var random = new Random(110);
        var puffs = new ArrayList<Puff>();
        for (int i = 0; i < 58; i++) {
            double z = 1 - 2 * (i + 0.5) / 58, turn = i * 2.39996 + random.nextDouble() * 0.5, flat = Math.sqrt(1 - z * z);
            boolean inside = i % 4 == 0;
            puffs.add(new Puff(Math.cos(turn) * flat, Math.sin(turn) * flat, z, inside ? 0.45 : 0.8 + random.nextDouble() * 0.25,
                    (inside ? 0.4 : 0.24) + random.nextDouble() * 0.13, 0.75 + random.nextDouble() * 0.6));
        }
        var image = new BufferedImage(FRAME * FRAMES, FRAME * FRAMES, BufferedImage.TYPE_INT_ARGB);
        for (int frame = 0; frame < FRAMES * FRAMES; frame++) {
            double time = frame / (FRAMES * FRAMES - 1.0);
            for (int y = 0; y < FRAME; y++) for (int x = 0; x < FRAME; x++) {
                double red = 0, green = 0, blue = 0, alpha = 0;
                for (int k = 0; k < SAMPLES * SAMPLES; k++) {
                    double px = 2 * (x + (k % SAMPLES + 0.5) / SAMPLES) / FRAME - 1, py = 2 * (y + (k / SAMPLES + 0.5) / SAMPLES) / FRAME - 1;
                    int color = cloud(puffs, time, px, py);
                    double a = (color >>> 24) / 255.0;
                    red += (color >> 16 & 255) * a;
                    green += (color >> 8 & 255) * a;
                    blue += (color & 255) * a;
                    alpha += a;
                }
                if (alpha == 0) continue;
                int full = (int) Math.round(alpha / (SAMPLES * SAMPLES) * 255);
                image.setRGB(frame % FRAMES * FRAME + x, frame / FRAMES * FRAME + y,
                        full << 24 | (int) (red / alpha) << 16 | (int) (green / alpha) << 8 | (int) (blue / alpha));
            }
        }
        return image;
    }

    private static final int[] HEAT = {0x2E2926, 0x4A3F38, 0x8A2E10, 0xD9480C, 0xFF7A1A, 0xFFB52E, 0xF9E45C, 0xFFFBE0};

    private static int cloud(List<Puff> puffs, double time, double x, double y) {
        double spread = 0.68 * (1 - Math.pow(1 - time, 3.2)) + 0.05;
        double rough = noise(x * 7 + 20, y * 7 + 20 - time * 3) * 0.09 + noise(x * 15 + 50, y * 15 + 50) * 0.04 - 0.06;
        Puff top = null;
        double high = -9, bestX = 0, bestY = 0, bestSize = 1;
        for (Puff puff : puffs) {
            // Alla fine ogni nube si consuma per conto suo.
            double gone = Math.max((time - 0.5) / 0.5, 0) * puff.cools;
            double size = puff.size * (0.45 + 0.75 * Math.sqrt(time)) * (1 - gone * gone) + rough * Math.min(time * 4, 1);
            if (size <= 0.02) continue;
            double dx = x - puff.x * puff.far * spread, dy = y - puff.y * puff.far * spread - time * time * -0.06, left = size * size - dx * dx - dy * dy;
            if (left <= 0) continue;
            double z = puff.z * puff.far * spread + Math.sqrt(left);
            if (z <= high) continue;
            high = z;
            top = puff;
            bestX = dx / size;
            bestY = dy / size;
            bestSize = size;
        }
        if (top == null) return 0;
        double up = Math.sqrt(Math.max(1 - bestX * bestX - bestY * bestY, 0));
        double lit = -bestX * 0.35 - bestY * 0.55 + up * 0.75;
        // Il calore cala dal bordo verso il centro; la luce sposta di un gradino, come nei cartoni.
        double core = 1 - Math.sqrt(x * x + y * y) / (spread + 0.35);
        double heat = 1.12 - time * 1.35 * top.cools + core * 0.35 + lit * 0.2;
        double step = Math.max(Math.min(heat * (HEAT.length - 1), HEAT.length - 1), 0);
        int low = (int) step;
        double between = step - low, soft = Math.min(Math.max((between - 0.38) / 0.24, 0), 1);
        int color = low + 1 < HEAT.length ? mix(0xFF000000 | HEAT[low], 0xFF000000 | HEAT[low + 1], soft) : 0xFF000000 | HEAT[low];
        // Un filo scuro intorno a ogni nube la stacca da quella dietro.
        if (up * bestSize < 0.035 && time > 0.12) color = mix(color, 0xFF3A1408, 0.45);
        double left = 1 - Math.pow(Math.max((time - 0.7) / 0.3, 0), 1.5) * 0.75;
        return color & 0xFFFFFF | (int) (255 * left) << 24;
    }

    // ---- colori e rumore

    private interface Pixel {
        /** @return il colore in un punto, con x e y da -1 a 1 */
        int at(double x, double y);
    }

    /** Quattro campioni per punto, così i bordi sono morbidi. */
    private static BufferedImage pixels(int size, Pixel pixel) {
        var image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < size; y++) for (int x = 0; x < size; x++) {
            double red = 0, green = 0, blue = 0, alpha = 0;
            for (int k = 0; k < 4; k++) {
                int color = pixel.at(2 * (x + 0.25 + k % 2 * 0.5) / size - 1, 2 * (y + 0.25 + k / 2 * 0.5) / size - 1);
                double a = (color >>> 24) / 255.0;
                red += (color >> 16 & 255) * a;
                green += (color >> 8 & 255) * a;
                blue += (color & 255) * a;
                alpha += a;
            }
            if (alpha > 0) image.setRGB(x, y, (int) Math.round(alpha / 4 * 255) << 24 | (int) (red / alpha) << 16 | (int) (green / alpha) << 8 | (int) (blue / alpha));
        }
        return image;
    }

    private static int shade(int color, double alpha) {
        return color & 0xFFFFFF | (int) (Math.min(Math.max(alpha, 0), 1) * 255) << 24;
    }

    private static int grey(double lit) {
        return lit < 0.5 ? mix(0xFF2F3843, 0xFF93A0AE, lit * 2) : mix(0xFF93A0AE, 0xFFF7FAFD, lit * 2 - 1);
    }

    private static int mix(int from, int to, double part) {
        double p = Math.min(Math.max(part, 0), 1);
        int mixed = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            mixed |= (int) Math.round((from >>> shift & 255) * (1 - p) + (to >>> shift & 255) * p) << shift;
        }
        return mixed;
    }

    /** Rumore morbido da 0 a 1. */
    private static double noise(double x, double y) {
        int left = (int) Math.floor(x), top = (int) Math.floor(y);
        double u = x - left, v = y - top;
        u = u * u * (3 - 2 * u);
        v = v * v * (3 - 2 * v);
        return (grain(left, top) * (1 - u) + grain(left + 1, top) * u) * (1 - v) + (grain(left, top + 1) * (1 - u) + grain(left + 1, top + 1) * u) * v;
    }

    private static double grain(int x, int y) {
        int n = x * 374761393 + y * 668265263;
        n = (n ^ n >>> 13) * 1274126177;
        return ((n ^ n >>> 16) & 0xFFFF) / 65535.0;
    }
}