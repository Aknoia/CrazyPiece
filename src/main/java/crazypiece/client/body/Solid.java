package crazypiece.client.body;

import crazypiece.CrazyPiece;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Solidi a facce piatte: lame, aculei, molle. Prendono la luce del mondo e stanno tutti nello stesso disegno. */
public final class Solid {
    private static final RenderType PLAIN = RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    /** Per {@link #blade} e {@link #saw}: il dorso sta in alto nell'immagine, il filo in basso. */
    public static final RenderType STEEL = RenderType.entityCutoutNoCull(CrazyPiece.id("textures/entity/steel_blade.png"));
    public static final RenderType ICE = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/ice_blade.png"));
    private static final int WHITE = 0xFFFFFFFF;
    private static final int PIECES = 8;

    private final PoseStack pose;
    private final MultiBufferSource buffers;
    private final RenderType material;
    private final int light;

    public Solid(PoseStack pose, MultiBufferSource buffers, int light) {
        this(pose, buffers, light, PLAIN);
    }

    public Solid(PoseStack pose, MultiBufferSource buffers, int light, RenderType material) {
        this.pose = pose;
        this.buffers = buffers;
        this.material = material;
        this.light = light;
    }

    private static Vector3f v(float x, float y, float z) {
        return new Vector3f(x, y, z);
    }

    private void corner(VertexConsumer buffer, int color, Vector3f at, Vector3f normal, float u, float v) {
        buffer.addVertex(pose.last(), at.x, at.y, at.z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(pose.last(), normal.x, normal.y, normal.z);
    }

    /** I due colori sono dei primi due vertici e degli ultimi due. */
    private void face(int from, int to, Vector3f a, Vector3f b, Vector3f c, Vector3f d) {
        face(from, to, a, b, c, d, 0.5f, 0.5f, 0.5f, 0.5f);
    }

    /** Sull'immagine {@code a} e {@code d} stanno in {@code u0}, {@code a} e {@code b} in {@code v0}. */
    private void face(int from, int to, Vector3f a, Vector3f b, Vector3f c, Vector3f d, float u0, float u1, float v0, float v1) {
        Vector3f normal = new Vector3f(b).sub(a).cross(new Vector3f(d).sub(a));
        if (normal.lengthSquared() < 1.0E-9f) normal = new Vector3f(c).sub(a).cross(new Vector3f(d).sub(a));
        if (normal.lengthSquared() < 1.0E-9f) return;
        normal.normalize();
        // Va chiesto ogni volta: se nel frattempo si è disegnato altro, quello di prima è già chiuso.
        VertexConsumer buffer = buffers.getBuffer(material);
        corner(buffer, from, a, normal, u0, v0);
        corner(buffer, from, b, normal, u1, v0);
        corner(buffer, to, c, normal, u1, v1);
        corner(buffer, to, d, normal, u0, v1);
    }

    /** Misure in pixel del modello, sedici per blocco. */
    public void box(int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        float[] x = {x0 / 16, x1 / 16}, y = {y0 / 16, y1 / 16}, z = {z0 / 16, z1 / 16};
        int[][] faces = {{0, 1, 3, 2}, {5, 4, 6, 7}, {1, 0, 4, 5}, {2, 3, 7, 6}, {0, 2, 6, 4}, {3, 1, 5, 7}};
        for (int[] face : faces) {
            var corners = new Vector3f[4];
            for (int i = 0; i < 4; i++) corners[i] = v(x[face[i] & 1], y[face[i] >> 1 & 1], z[face[i] >> 2]);
            face(color, color, corners[1], corners[0], corners[3], corners[2]);
        }
    }

    private static Vector3f[] around(Vector3f way) {
        Vector3f side = Math.abs(way.y) > 0.9f ? v(1, 0, 0) : v(0, 1, 0);
        Vector3f one = new Vector3f(way).cross(side).normalize();
        return new Vector3f[]{one, new Vector3f(way).cross(one).normalize()};
    }

    /** Un aculeo a sei facce, dal colore della base a quello della punta. */
    public void spike(int base, int tip, Vector3f from, Vector3f to, float radius) {
        Vector3f way = new Vector3f(to).sub(from).normalize();
        Vector3f[] side = around(way);
        int sides = 6;
        for (int i = 0; i < sides; i++) {
            Vector3f a = rim(from, side, radius, i, sides), b = rim(from, side, radius, i + 1, sides);
            Vector3f c = new Vector3f(b).lerp(to, 0.7f).lerp(to, 0.1f), d = new Vector3f(a).lerp(to, 0.7f).lerp(to, 0.1f);
            face(base, tip, a, b, c, d);
            face(tip, tip, d, c, to, to);
        }
    }

    private static Vector3f rim(Vector3f center, Vector3f[] side, float radius, int step, int steps) {
        float angle = Mth.TWO_PI * step / steps;
        return new Vector3f(center).add(new Vector3f(side[0]).mul(Mth.cos(angle) * radius)).add(new Vector3f(side[1]).mul(Mth.sin(angle) * radius));
    }

    /** Una lama appena ricurva, con il dorso spesso e il filo sottile. {@code edgeWay} dice da che parte sta il filo. */
    public void blade(Vector3f from, Vector3f to, Vector3f edgeWay, float width) {
        Vector3f way = new Vector3f(to).sub(from);
        Vector3f out = new Vector3f(edgeWay).normalize(), thick = new Vector3f(way).cross(edgeWay).normalize(width * 0.14f);
        for (int i = 0; i < PIECES; i++) {
            float t0 = (float) i / PIECES, t1 = (i + 1f) / PIECES;
            Vector3f back0 = back(from, way, out, width, t0), back1 = back(from, way, out, width, t1);
            Vector3f edge0 = edge(from, way, out, width, t0), edge1 = edge(from, way, out, width, t1);
            Vector3f ridge0 = new Vector3f(back0).lerp(edge0, 0.55f), ridge1 = new Vector3f(back1).lerp(edge1, 0.55f);
            Vector3f half0 = new Vector3f(thick).mul(full(t0)), half1 = new Vector3f(thick).mul(full(t1));
            for (int side = -1; side <= 1; side += 2) {
                Vector3f a = new Vector3f(half0).mul(side * 0.7f).add(back0), b = new Vector3f(half1).mul(side * 0.7f).add(back1);
                Vector3f c = new Vector3f(half1).mul(side).add(ridge1), d = new Vector3f(half0).mul(side).add(ridge0);
                face(WHITE, WHITE, a, b, c, d, t0, t1, 0.08f, 0.55f);
                face(WHITE, WHITE, d, c, edge1, edge0, t0, t1, 0.55f, 0.99f);
            }
            face(WHITE, WHITE, new Vector3f(half0).mul(0.7f).add(back0), new Vector3f(half1).mul(0.7f).add(back1),
                    new Vector3f(half1).mul(-0.7f).add(back1), new Vector3f(half0).mul(-0.7f).add(back0), t0, t1, 0.02f, 0.05f);
        }
    }

    private static Vector3f back(Vector3f from, Vector3f way, Vector3f out, float width, float t) {
        return new Vector3f(way).mul(t).add(from).add(new Vector3f(out).mul(-width * 0.35f * Mth.sin(t * Mth.PI)));
    }

    private static Vector3f edge(Vector3f from, Vector3f way, Vector3f out, float width, float t) {
        return back(from, way, out, width, t).add(new Vector3f(out).mul(width * Mth.lerp(Math.min(t / 0.6f, 1), 0.6f, 1) * full(t)));
    }

    /** Intera fin quasi in fondo, poi si chiude in punta. */
    private static float full(float t) {
        return t < 0.6f ? 1 : Mth.sqrt(Math.max(1 - (t - 0.6f) * (t - 0.6f) / 0.16f, 0));
    }
    /** Una sega rotonda intorno a un asse, con i denti piegati nel verso in cui gira. */
    public void saw(int color, int teeth, Vector3f center, Vector3f axis, float inner, float outer, float turn) {
        Vector3f[] side = around(new Vector3f(axis).normalize());
        int count = 10;
        for (int i = 0; i < count; i++) {
            float at = turn + Mth.TWO_PI * i / count, next = turn + Mth.TWO_PI * (i + 1) / count;
            Vector3f a = polar(center, side, inner, at), b = polar(center, side, inner, next);
            Vector3f tip = polar(center, side, outer, next + 0.15f), low = polar(center, side, outer * 0.78f, at + 0.1f);
            face(color, teeth, a, b, tip, low, 0, 1, 0.35f, 1);
        }
    }

    private static Vector3f polar(Vector3f center, Vector3f[] side, float radius, float angle) {
        return new Vector3f(center).add(new Vector3f(side[0]).mul(Mth.cos(angle) * radius)).add(new Vector3f(side[1]).mul(Mth.sin(angle) * radius));
    }

    /** Una molla da un punto all'altro: più è corta, più le spire si toccano. */
    public void coil(int light, int dark, Vector3f from, Vector3f to, float radius, int turns, float wire) {
        Vector3f way = new Vector3f(to).sub(from);
        Vector3f[] side = around(new Vector3f(way).normalize());
        Vector3f along = new Vector3f(way).normalize(wire);
        int steps = turns * 10;
        for (int i = 0; i < steps; i++) {
            float angle = Mth.TWO_PI * i / 10, next = Mth.TWO_PI * (i + 1) / 10;
            Vector3f at = new Vector3f(from).lerp(to, (float) i / steps), then = new Vector3f(from).lerp(to, (i + 1f) / steps);
            Vector3f a = polar(at, side, radius, angle), b = polar(then, side, radius, next);
            Vector3f inA = polar(at, side, radius - wire * 1.6f, angle), inB = polar(then, side, radius - wire * 1.6f, next);
            Vector3f aUp = new Vector3f(a).add(along), bUp = new Vector3f(b).add(along);
            face(light, light, a, b, bUp, aUp);
            face(light, dark, aUp, bUp, new Vector3f(inB).add(along), new Vector3f(inA).add(along));
            face(light, dark, a, b, inB, inA);
        }
    }

    /** Un ombrello aperto, a spicchi di due colori, con la punta in {@code top}. */
    public void umbrella(int one, int two, Vector3f top, float radius, float depth) {
        int slices = 10;
        Vector3f[] side = {v(1, 0, 0), v(0, 0, 1)};
        for (int i = 0; i < slices; i++) {
            float at = Mth.TWO_PI * i / slices, next = Mth.TWO_PI * (i + 1) / slices;
            Vector3f middle = new Vector3f(top).add(0, depth * 0.35f, 0), low = new Vector3f(top).add(0, depth, 0);
            int color = i % 2 == 0 ? one : two;
            Vector3f a = polar(middle, side, radius * 0.6f, at), b = polar(middle, side, radius * 0.6f, next);
            face(color, color, top, top, b, a);
            face(color, color, a, b, polar(low, side, radius, next), polar(low, side, radius, at));
        }
    }
}
