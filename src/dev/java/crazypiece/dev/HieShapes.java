package crazypiece.dev;

import org.joml.Vector3f;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * Le forme di ghiaccio del Hie Hie, come modelli {@code .obj}: solidi sfaccettati, il contrario delle linee del fulmine. Ogni
 * faccia prende una delle otto tinte di {@code hie_ice.png} secondo come guarda la luce. Ciò che vola guarda verso X, ciò che
 * cresce sale lungo Y con la base nell'origine.
 */
final class HieShapes {
    static final int VARIANTS = 3;
    private static final int SHADES = 8;
    private static final Vector3f LIGHT = v(0.35f, 0.85f, 0.4f).normalize();

    private final StringBuilder out = new StringBuilder();
    private final Random random;
    private int faces;

    private HieShapes(long seed) {
        random = new Random(seed);
    }

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        for (int i = 0; i < VARIANTS; i++) {
            save(assets, "crystals_" + i, crystals(i));
            save(assets, "crest_" + i, crest(i));
            save(assets, "shard_" + i, shard(i));
        }
        save(assets, "spear", spear());
        save(assets, "ball", ball());
        save(assets, "pheasant", pheasant());
    }

    private static void save(Path assets, String name, HieShapes shape) {
        try {
            var file = assets.resolve("models/fx/hie/" + name + ".obj");
            Files.createDirectories(file.getParent());
            Files.writeString(file, shape.out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Un ciuffo di cristalli alto circa uno. */
    private static HieShapes crystals(int variant) {
        var s = new HieShapes(319 + variant);
        s.spike(v(0, -0.1f, 0), v(s.off(0.15f), 1, s.off(0.15f)), 0.17f);
        for (int i = 0; i < 5; i++) {
            float angle = i * 1.257f + s.random.nextFloat() * 0.6f, lean = 0.25f + s.random.nextFloat() * 0.35f;
            float height = 0.35f + s.random.nextFloat() * 0.4f;
            float x = (float) Math.cos(angle), z = (float) Math.sin(angle);
            s.spike(v(x * 0.12f, -0.1f, z * 0.12f), v(x * lean, height, z * lean), 0.08f + s.random.nextFloat() * 0.05f);
        }
        return s;
    }

    /** La cresta dell'onda: cristalli piegati in avanti, alti due blocchi. */
    private static HieShapes crest(int variant) {
        var s = new HieShapes(397 + variant);
        for (int i = 0; i < 9; i++) {
            float across = (i - 4) * 0.33f, height = 1.9f - Math.abs(across) * 0.75f + s.off(0.35f);
            float back = -0.35f * s.random.nextFloat();
            s.spike(v(back, -0.2f, across), v(back + 0.35f + height * 0.35f, height, across + s.off(0.2f)), 0.2f + s.random.nextFloat() * 0.08f);
        }
        return s;
    }

    private static HieShapes shard(int variant) {
        var s = new HieShapes(320 + variant);
        s.gem(v(-0.5f, 0, 0), v(0.5f, s.off(0.15f), 0), v(0, 0.12f + 0.1f * variant, 0.05f), v(0, 0, 0.22f), 0.35f + 0.1f * variant);
        return s;
    }

    /** Una lancia lunga due blocchi e mezzo, con la punta avanti. */
    private static HieShapes spear() {
        var s = new HieShapes(567);
        s.gem(v(-1.5f, 0, 0), v(0.35f, 0, 0), v(0, 0.075f, 0), v(0, 0, 0.075f), 0.8f);
        s.gem(v(0.05f, 0, 0), v(1.05f, 0, 0), v(0, 0.2f, 0), v(0, 0, 0.11f), 0.3f);
        for (int side = -1; side <= 1; side += 2) {
            s.gem(v(0.25f, side * 0.05f, 0), v(-0.3f, side * 0.34f, 0), v(0.09f, 0, 0), v(0, 0, 0.05f), 0.4f);
        }
        return s;
    }

    /** Una sfera di raggio uno, a facce. */
    private static HieShapes ball() {
        var s = new HieShapes(568);
        float g = 1.618f;
        Vector3f[] p = {v(-1, g, 0), v(1, g, 0), v(-1, -g, 0), v(1, -g, 0), v(0, -1, g), v(0, 1, g), v(0, -1, -g), v(0, 1, -g),
                v(g, 0, -1), v(g, 0, 1), v(-g, 0, -1), v(-g, 0, 1)};
        for (Vector3f point : p) point.normalize();
        int[][] triangles = {{0, 11, 5}, {0, 5, 1}, {0, 1, 7}, {0, 7, 10}, {0, 10, 11}, {1, 5, 9}, {5, 11, 4}, {11, 10, 2}, {10, 7, 6},
                {7, 1, 8}, {3, 9, 4}, {3, 4, 2}, {3, 2, 6}, {3, 6, 8}, {3, 8, 9}, {4, 9, 5}, {2, 4, 11}, {6, 2, 10}, {8, 6, 7}, {9, 8, 1}};
        for (int[] t : triangles) {
            Vector3f a = p[t[0]], b = p[t[1]], c = p[t[2]];
            Vector3f ab = middle(a, b).normalize(), bc = middle(b, c).normalize(), ca = middle(c, a).normalize();
            s.face(a, ab, ca);
            s.face(ab, b, bc);
            s.face(ca, bc, c);
            s.face(ab, bc, ca);
        }
        return s;
    }

    /** Il fagiano plana: ali aperte larghe sette blocchi e una coda lunga come il corpo. */
    private static HieShapes pheasant() {
        var s = new HieShapes(572);
        s.gem(v(-1.5f, 0.05f, 0), v(1.5f, 0.1f, 0), v(0, 0.55f, 0), v(0, 0, 0.5f), 0.6f);
        s.gem(v(0.8f, 0.2f, 0), v(2.1f, 0.85f, 0), v(-0.15f, 0.26f, 0), v(0, 0, 0.24f), 0.35f);
        s.gem(v(1.75f, 0.75f, 0), v(2.6f, 0.8f, 0), v(0, 0.27f, 0), v(0, 0, 0.22f), 0.4f);
        s.gem(v(2.4f, 0.82f, 0), v(3.3f, 0.6f, 0), v(0, 0.14f, 0), v(0, 0, 0.1f), 0.25f);
        for (int i = 0; i < 3; i++) s.gem(v(2 - i * 0.08f, 0.95f, 0), v(1.2f - i * 0.25f, 1.55f - i * 0.22f, 0), v(0.08f, 0.08f, 0), v(0, 0, 0.05f), 0.5f);
        for (int side = -1; side <= 1; side += 2) {
            var bone = List.of(v(0.7f, 0.25f, side * 0.3f), v(1.15f, 0.75f, side * 1.5f), v(0.55f, 0.95f, side * 3));
            s.gem(bone.get(0), bone.get(1), v(0, 0.16f, 0), v(0.22f, 0, 0), 0.4f);
            s.gem(bone.get(1), bone.get(2), v(0, 0.12f, 0), v(0.18f, 0, 0), 0.3f);
            for (int i = 0; i < 11; i++) {
                float at = i / 10f;
                Vector3f from = at < 0.5f ? new Vector3f(bone.get(0)).lerp(bone.get(1), at * 2) : new Vector3f(bone.get(1)).lerp(bone.get(2), at * 2 - 1);
                float length = 1.25f + 0.7f * (float) Math.sin(at * 2.4f);
                s.gem(from, v(from.x - length, from.y - 0.25f, from.z + side * (0.1f + at * 0.9f)), v(0, 0.045f, 0), v(0.05f, 0, side * 0.2f), 0.45f);
            }
        }
        for (int i = -2; i <= 2; i++) {
            float length = 4.2f - Math.abs(i) * 0.8f;
            s.gem(v(-1.1f, 0.1f, i * 0.1f), v(-1.1f - length, 0.3f - Math.abs(i) * 0.1f, i * 0.55f), v(0, 0.06f, 0), v(0, 0, 0.2f), 0.55f);
        }
        return s;
    }

    // ---- pezzi

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f middle(Vector3f a, Vector3f b) {
        return new Vector3f(a).add(b).mul(0.5f);
    }

    private float off(float most) {
        return (random.nextFloat() * 2 - 1) * most;
    }

    /** Un cristallo a sei facce: si allarga fino a due terzi, poi va a punta. */
    private void spike(Vector3f base, Vector3f tip, float radius) {
        Vector3f along = new Vector3f(tip).sub(base);
        Vector3f side = Math.abs(along.y) > Math.abs(along.x) ? v(1, 0, 0) : v(0, 1, 0);
        side = side.cross(new Vector3f(along).normalize(), new Vector3f()).normalize();
        Vector3f other = new Vector3f(along).normalize().cross(side, new Vector3f());
        List<Vector3f> low = new ArrayList<>(), high = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            float angle = i * (float) Math.PI / 3, wide = radius * (0.85f + random.nextFloat() * 0.3f);
            Vector3f out = new Vector3f(side).mul((float) Math.cos(angle) * wide).add(new Vector3f(other).mul((float) Math.sin(angle) * wide));
            low.add(new Vector3f(out).mul(0.75f).add(base));
            high.add(new Vector3f(out).add(new Vector3f(along).mul(0.6f + random.nextFloat() * 0.12f)).add(base));
        }
        for (int i = 0; i < 6; i++) {
            int next = (i + 1) % 6;
            face(low.get(i), low.get(next), high.get(i));
            face(high.get(i), low.get(next), high.get(next));
            face(high.get(i), high.get(next), tip);
        }
    }

    /** Un solido a due punte con la sezione a rombo: {@code a} e {@code b} sono i mezzi assi, {@code waist} dove è più largo. */
    private void gem(Vector3f from, Vector3f to, Vector3f a, Vector3f b, float waist) {
        Vector3f center = new Vector3f(from).lerp(to, waist);
        Vector3f[] around = {new Vector3f(center).add(a), new Vector3f(center).add(b), new Vector3f(center).sub(a), new Vector3f(center).sub(b)};
        for (int i = 0; i < 4; i++) {
            face(from, around[i], around[(i + 1) % 4]);
            face(around[i], to, around[(i + 1) % 4]);
        }
    }

    /** Il materiale si vede da entrambi i lati, quindi il verso non conta: conta solo verso dove guarda la luce. */
    private void face(Vector3f a, Vector3f b, Vector3f c) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(c).sub(a)).normalize();
        Vector3f outward = normal.y < 0 ? new Vector3f(normal).negate() : normal;
        float lit = Math.clamp(0.15f + 0.75f * Math.abs(outward.dot(LIGHT)) + off(0.12f), 0, 0.999f);
        int shade = (int) (lit * SHADES);
        float left = (shade + 0.04f) / SHADES, right = (shade + 0.96f) / SHADES;
        vertex(a, normal, left, 0.02f);
        vertex(b, normal, right, 0.02f);
        vertex(c, normal, (left + right) / 2, 0.98f);
        int first = faces++ * 3 + 1;
        out.append("f %1$d/%1$d/%1$d %2$d/%2$d/%2$d %3$d/%3$d/%3$d\n".formatted(first, first + 1, first + 2));
    }

    private void vertex(Vector3f at, Vector3f normal, float u, float w) {
        out.append(String.format(Locale.ROOT, "v %.4f %.4f %.4f\nvt %.4f %.4f\nvn %.3f %.3f %.3f\n", at.x, at.y, at.z, u, w, normal.x, normal.y, normal.z));
    }
}
