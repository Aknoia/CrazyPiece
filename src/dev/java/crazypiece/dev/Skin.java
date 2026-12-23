package crazypiece.dev;

import java.awt.image.BufferedImage;
import java.util.Random;

/** Disegna la pelle di un personaggio, 64 per 64, una fascia per volta. Un leggero rumore e i lati più scuri le tolgono l'aria di plastica. */
final class Skin {
    /** Una parte del corpo: angolo della sua mappa nella skin e misure. */
    enum Part {
        HEAD(0, 0, 8, 8, 8), HAT(32, 0, 8, 8, 8), BODY(16, 16, 8, 12, 4), JACKET(16, 32, 8, 12, 4),
        RIGHT_ARM(40, 16, 4, 12, 4), RIGHT_SLEEVE(40, 32, 4, 12, 4), LEFT_ARM(32, 48, 4, 12, 4), LEFT_SLEEVE(48, 48, 4, 12, 4),
        RIGHT_LEG(0, 16, 4, 12, 4), RIGHT_PANTS(0, 32, 4, 12, 4), LEFT_LEG(16, 48, 4, 12, 4), LEFT_PANTS(0, 48, 4, 12, 4);

        final int u, v, width, height, depth;

        Part(int u, int v, int width, int height, int depth) {
            this.u = u;
            this.v = v;
            this.width = width;
            this.height = height;
            this.depth = depth;
        }
    }

    static final Part[] ARMS = {Part.RIGHT_ARM, Part.LEFT_ARM}, SLEEVES = {Part.RIGHT_SLEEVE, Part.LEFT_SLEEVE};
    static final Part[] LEGS = {Part.RIGHT_LEG, Part.LEFT_LEG}, PANTS = {Part.RIGHT_PANTS, Part.LEFT_PANTS};

    final BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
    private final Random random;

    Skin(long seed) {
        random = new Random(seed);
    }

    /** @param color 0 lascia un buco, per i vestiti aperti */
    private void dot(int x, int y, int color, float light) {
        if (color == 0) {
            image.setRGB(x, y, 0);
            return;
        }
        float shade = light * (0.96f + random.nextFloat() * 0.08f);
        int red = Math.min(Math.round((color >> 16 & 255) * shade), 255);
        int green = Math.min(Math.round((color >> 8 & 255) * shade), 255);
        int blue = Math.min(Math.round((color & 255) * shade), 255);
        image.setRGB(x, y, 0xFF000000 | red << 16 | green << 8 | blue);
    }

    /** Le righe da {@code from} compresa a {@code to} esclusa, tutto intorno. */
    Skin band(int from, int to, int color, Part... parts) {
        for (Part part : parts) {
            for (int y = from; y < to; y++) {
                for (int x = 0; x < 2 * (part.width + part.depth); x++) {
                    boolean side = x < part.depth || x >= part.depth + part.width && x < 2 * part.depth + part.width;
                    dot(part.u + x, part.v + part.depth + y, color, side ? 0.88f : 1);
                }
            }
        }
        return this;
    }

    /** La faccia di sopra e quella di sotto. */
    Skin ends(int top, int bottom, Part... parts) {
        for (Part part : parts) {
            for (int x = 0; x < part.width; x++) {
                for (int y = 0; y < part.depth; y++) {
                    if (top != 0) dot(part.u + part.depth + x, part.v + y, top, 1.04f);
                    if (bottom != 0) dot(part.u + part.depth + part.width + x, part.v + y, bottom, 0.8f);
                }
            }
        }
        return this;
    }

    /** Un rettangolo sul davanti. */
    Skin front(Part part, int x, int y, int width, int height, int color) {
        return rect(part.u + part.depth + x, part.v + part.depth + y, width, height, color);
    }

    Skin back(Part part, int x, int y, int width, int height, int color) {
        return rect(part.u + 2 * part.depth + part.width + x, part.v + part.depth + y, width, height, color);
    }

    private Skin rect(int left, int top, int width, int height, int color) {
        for (int x = left; x < left + width; x++) {
            for (int y = top; y < top + height; y++) dot(x, y, color, 1);
        }
        return this;
    }

    /** Pelle ovunque, capelli sopra e dietro, occhi. */
    static Skin body(long seed, int skin, int hair, int eyes) {
        var it = new Skin(seed);
        it.band(0, 8, skin, Part.HEAD).ends(hair, skin, Part.HEAD);
        it.band(0, 2, hair, Part.HEAD);
        it.back(Part.HEAD, 0, 0, 8, 6, hair);
        it.front(Part.HEAD, 0, 2, 1, 1, hair).front(Part.HEAD, 7, 2, 1, 1, hair);
        it.front(Part.HEAD, 1, 4, 1, 1, 0xF4F4F4).front(Part.HEAD, 6, 4, 1, 1, 0xF4F4F4);
        it.front(Part.HEAD, 2, 4, 1, 1, eyes).front(Part.HEAD, 5, 4, 1, 1, eyes);
        it.front(Part.HEAD, 3, 5, 2, 1, darker(skin));
        it.band(0, 12, skin, ARMS).ends(skin, skin, ARMS);
        return it;
    }

    static int darker(int color) {
        return (color >> 1 & 0x7F7F7F) + (color >> 2 & 0x3F3F3F);
    }
}
