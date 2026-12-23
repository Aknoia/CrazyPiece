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
 * Le forme di fulmine del Goro Goro, come modelli {@code .obj}. Tutto è fatto di linee spezzate: ogni linea è una croce di
 * due nastri che si assottigliano, così si vede da ogni lato. Le bestie guardano verso X.
 */
final class GoroShapes {
    /** Quante versioni ha ogni forma: alternarle la fa tremare come una scarica vera. */
    static final int VARIANTS = 3;
    static final float COLUMN_HEIGHT = 30;

    private final StringBuilder out = new StringBuilder();
    private final Random random;
    private int vertices;

    private GoroShapes(long seed) {
        random = new Random(seed);
    }

    /** @param assets la cartella {@code assets/crazypiece} */
    static void write(Path assets) {
        for (int i = 0; i < VARIANTS; i++) {
            save(assets, "bolt_" + i, bolt(i));
            save(assets, "column_" + i, column(i));
            save(assets, "eagle_" + i, eagle(i));
            save(assets, "beast_" + i, beast(i));
            save(assets, "dragon_" + i, dragon(i));
        }
    }

    private static void save(Path assets, String name, GoroShapes shape) {
        try {
            var file = assets.resolve("models/fx/goro/" + name + ".obj");
            Files.createDirectories(file.getParent());
            Files.writeString(file, shape.out);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Un fulmine lungo un blocco su X: lo allunga l'effetto. Lo spessore resta quello vero. */
    private static GoroShapes bolt(int variant) {
        var s = new GoroShapes(265 + variant);
        var trunk = s.jagged(v(0, 0, 0), v(1, 0, 0), 24, 0.34f);
        s.stroke(trunk, 0.17f, 0.12f);
        for (int i = 0; i < 6; i++) {
            Vector3f from = trunk.get(3 + i * 3);
            float angle = s.random.nextFloat() * 6.28f, far = 0.5f + s.random.nextFloat() * 0.8f;
            Vector3f to = v(from.x + 0.1f, from.y + (float) Math.cos(angle) * far, from.z + (float) Math.sin(angle) * far);
            s.stroke(s.jagged(from, to, 5, 0.14f), 0.08f, 0);
        }
        return s;
    }

    /** Dal cielo a terra, con raggio 1: un tronco e i fulmini che gli girano intorno. */
    private static GoroShapes column(int variant) {
        var s = new GoroShapes(254 + variant);
        s.stroke(s.jagged(v(0, 0, 0), v(0, COLUMN_HEIGHT, 0), 18, 0.35f), 0.75f, 1.1f);
        for (int i = 0; i < 6; i++) {
            float turn = i * 1.05f + variant * 0.4f;
            var points = new ArrayList<Vector3f>();
            for (int k = 0; k <= 20; k++) {
                float angle = turn + k * 0.32f + (s.random.nextFloat() - 0.5f) * 0.7f;
                float radius = 0.75f + s.random.nextFloat() * 0.45f;
                points.add(v((float) Math.cos(angle) * radius, k * COLUMN_HEIGHT / 20, (float) Math.sin(angle) * radius));
            }
            s.stroke(points, 0.2f, 0.3f);
        }
        return s;
    }

    /** Hino: un'aquila larga cinque blocchi, con le ali alzate in modo diverso in ogni versione. */
    private static GoroShapes eagle(int variant) {
        var s = new GoroShapes(30 + variant);
        float beat = new float[]{0.9f, 0.35f, -0.25f}[variant];
        s.stroke(List.of(v(-1.1f, 0, 0), v(-0.5f, 0.1f, 0), v(0.4f, 0.12f, 0), v(0.95f, 0.38f, 0), v(1.25f, 0.4f, 0)), 0.5f, 0.3f);
        s.stroke(List.of(v(1.2f, 0.42f, 0), v(1.55f, 0.36f, 0), v(1.62f, 0.14f, 0)), 0.24f, 0);
        for (int side = -1; side <= 1; side += 2) {
            var wing = List.of(v(0.35f, 0.15f, side * 0.15f), v(0.75f, 0.2f + beat * 0.6f, side * 1.1f),
                    v(0.45f, 0.15f + beat, side * 1.9f), v(-0.35f, beat * 0.9f, side * 2.7f));
            s.stroke(wing, 0.26f, 0.08f);
            for (int feather = 0; feather < 7; feather++) {
                Vector3f from = along(wing, (feather + 1) / 7.5f);
                Vector3f to = v(from.x - 0.95f - 0.35f * s.random.nextFloat(), from.y - 0.15f, from.z + side * (0.15f + 0.07f * feather));
                s.stroke(s.jagged(from, to, 4, 0.09f), 0.17f, 0);
            }
            s.stroke(s.jagged(v(-1, 0, 0), v(-2.1f, 0.05f, side * 0.45f), 4, 0.1f), 0.2f, 0);
        }
        s.stroke(s.jagged(v(-1, 0, 0), v(-2.3f, 0.1f, 0), 4, 0.1f), 0.2f, 0);
        return s;
    }

    /** Kiten: una bestia a quattro zampe, alta un blocco e mezzo, in tre momenti della corsa. */
    private static GoroShapes beast(int variant) {
        var s = new GoroShapes(100 + variant);
        float stride = new float[]{0.75f, 0, -0.6f}[variant];
        s.stroke(List.of(v(-1, 0.45f, 0), v(-0.4f, 0.62f, 0), v(0.4f, 0.55f, 0), v(0.95f, 0.85f, 0)), 0.6f, 0.42f);
        s.stroke(List.of(v(0.9f, 0.9f, 0), v(1.35f, 0.88f, 0), v(1.7f, 0.68f, 0)), 0.4f, 0.12f);
        s.stroke(List.of(v(1.05f, 0.72f, 0), v(1.55f, 0.42f, 0)), 0.18f, 0);
        for (int side = -1; side <= 1; side += 2) {
            s.stroke(List.of(v(0.95f, 1, side * 0.12f), v(0.8f, 1.4f, side * 0.24f)), 0.2f, 0);
            float front = stride * (side > 0 ? 1 : 0.6f), back = -stride * (side > 0 ? 0.7f : 1);
            s.stroke(List.of(v(0.55f, 0.5f, side * 0.24f), v(0.6f + front * 0.5f, 0.05f, side * 0.28f), v(0.55f + front, -0.5f, side * 0.26f)), 0.24f, 0.08f);
            s.stroke(List.of(v(-0.8f, 0.45f, side * 0.24f), v(-1 + back * 0.4f, 0.05f, side * 0.28f), v(-0.85f + back, -0.5f, side * 0.26f)), 0.26f, 0.08f);
        }
        for (int i = 0; i < 6; i++) {
            Vector3f from = v(0.8f - i * 0.3f, 0.85f - i * 0.03f, 0);
            s.stroke(s.jagged(from, v(from.x - 0.55f, from.y + 0.4f, (s.random.nextFloat() - 0.5f) * 0.5f), 3, 0.08f), 0.16f, 0);
        }
        s.stroke(s.jagged(v(-1, 0.5f, 0), v(-2.2f, 0.8f, 0), 5, 0.16f), 0.22f, 0);
        return s;
    }

    /** Jamboule: un drago lungo nove blocchi, con la testa nell'origine. Le onde del corpo scorrono fra le versioni. */
    private static GoroShapes dragon(int variant) {
        var s = new GoroShapes(60 + variant);
        float phase = variant * 2.1f;
        var spine = new ArrayList<Vector3f>();
        for (int k = 0; k <= 18; k++) {
            float back = k * 0.5f, swing = Math.min(back / 2.5f, 1);
            spine.add(v(-back, (float) Math.sin(back * 1.1f + phase) * 0.7f * swing, (float) Math.cos(back * 0.8f + phase) * 0.6f * swing));
        }
        s.stroke(spine, 0.95f, 0.1f);
        for (int k = 2; k < 17; k++) {
            Vector3f from = spine.get(k);
            s.stroke(s.jagged(from, v(from.x - 0.6f, from.y + 0.95f - k * 0.035f, from.z), 3, 0.1f), 0.22f, 0);
        }
        s.stroke(List.of(v(-0.1f, 0.25f, 0), v(0.7f, 0.42f, 0), v(1.5f, 0.2f, 0)), 0.62f, 0.2f);
        s.stroke(List.of(v(0, -0.2f, 0), v(0.6f, -0.35f, 0), v(1.25f, -0.5f, 0)), 0.36f, 0.1f);
        for (int side = -1; side <= 1; side += 2) {
            s.stroke(List.of(v(0.15f, 0.5f, side * 0.2f), v(-0.5f, 1.05f, side * 0.4f), v(-1.3f, 1.2f, side * 0.6f)), 0.24f, 0);
            s.stroke(s.jagged(v(1.4f, 0.1f, side * 0.15f), v(-0.6f, -0.35f, side * 1.4f), 6, 0.16f), 0.13f, 0);
            for (int leg = 0; leg < 2; leg++) {
                Vector3f hip = spine.get(5 + leg * 7);
                s.stroke(s.jagged(hip, v(hip.x + 0.55f, hip.y - 0.85f, hip.z + side * 0.65f), 3, 0.12f), 0.24f, 0.03f);
            }
        }
        return s;
    }

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private static Vector3f along(List<Vector3f> line, float at) {
        float scaled = at * (line.size() - 1);
        int i = Math.min((int) scaled, line.size() - 2);
        return new Vector3f(line.get(i)).lerp(line.get(i + 1), scaled - i);
    }

    private List<Vector3f> jagged(Vector3f from, Vector3f to, int pieces, float wander) {
        var points = new ArrayList<Vector3f>();
        for (int i = 0; i <= pieces; i++) {
            var point = new Vector3f(from).lerp(to, (float) i / pieces);
            if (i > 0 && i < pieces) {
                // Di lato, mai lungo la linea: dopo l'allungamento gli scatti in avanti diventerebbero enormi.
                Vector3f forward = new Vector3f(to).sub(from).normalize();
                Vector3f off = new Vector3f(random.nextFloat() - 0.5f, random.nextFloat() - 0.5f, random.nextFloat() - 0.5f);
                off.sub(new Vector3f(forward).mul(off.dot(forward))).mul(2 * wander);
                point.add(off);
            }
            points.add(point);
        }
        return points;
    }

    /** Due nastri incrociati, larghi {@code start} all'inizio ed {@code end} alla fine. */
    private void stroke(List<Vector3f> points, float start, float end) {
        int last = points.size() - 1;
        Vector3f whole = new Vector3f(points.get(last)).sub(points.getFirst()).normalize();
        Vector3f side = Math.abs(whole.y) > 0.8f ? v(1, 0, 0) : v(0, 1, 0);
        side.cross(whole).normalize();
        Vector3f other = new Vector3f(whole).cross(side).normalize();
        ribbon(points, side, start, end);
        ribbon(points, other, start, end);
    }

    private void ribbon(List<Vector3f> points, Vector3f side, float start, float end) {
        int last = points.size() - 1;
        for (int i = 0; i <= last; i++) {
            float at = (float) i / last, half = (start + (end - start) * at) / 2;
            for (int edge = -1; edge <= 1; edge += 2) {
                Vector3f p = new Vector3f(side).mul(edge * half).add(points.get(i));
                line("v %.4f %.4f %.4f", p.x, p.y, p.z);
                line("vt %.4f %.4f", at, edge < 0 ? 0f : 1f);
            }
        }
        line("vn 0 1 0");
        for (int i = 0; i < last; i++) {
            int a = vertices + i * 2 + 1;
            out.append("f %1$d/%1$d/1 %2$d/%2$d/1 %3$d/%3$d/1 %4$d/%4$d/1\n".formatted(a, a + 2, a + 3, a + 1));
        }
        vertices += (last + 1) * 2;
    }

    private void line(String format, Object... values) {
        out.append(String.format(Locale.ROOT, format, values)).append('\n');
    }
}
