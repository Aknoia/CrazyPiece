package crazypiece.client.bara;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** Pezzi veri del corpo, con la skin del giocatore. Il taglio usa la stessa immagine scurita: così tutto sta in un disegno solo. */
final class SkinCells {
    /** Dove sta ogni parte nella skin, e le sue misure in pixel. */
    enum Part {
        HEAD(0, 0, 8, 8, 8, 0, -8, 0), BODY(16, 16, 8, 12, 4, 0, 0, 0), RIGHT_ARM(40, 16, 4, 12, 4, -6, 0, 0),
        LEFT_ARM(32, 48, 4, 12, 4, 6, 0, 0), RIGHT_LEG(0, 16, 4, 12, 4, -2, 12, 0), LEFT_LEG(16, 48, 4, 12, 4, 2, 12, 0);

        final int u, v, wide, high, deep;
        /** Il centro in alto della parte, in un corpo dritto. */
        final float homeX, homeY, homeZ;

        Part(int u, int v, int wide, int high, int deep, float homeX, float homeY, float homeZ) {
            this.u = u;
            this.v = v;
            this.wide = wide;
            this.high = high;
            this.deep = deep;
            this.homeX = homeX;
            this.homeY = homeY;
            this.homeZ = homeZ;
        }
    }

    /** Un ritaglio di una parte, in pixel dal suo angolo. */
    record Cell(Part part, int x0, int y0, int z0, int x1, int y1, int z1) {
        static Cell whole(Part part) {
            return new Cell(part, 0, 0, 0, part.wide, part.high, part.deep);
        }

        /** Solo le righe da {@code top} a {@code bottom}. */
        static Cell rows(Part part, int top, int bottom) {
            return new Cell(part, 0, top, 0, part.wide, bottom, part.deep);
        }
    }

    private static final int WHOLE = 0xFFFFFFFF;
    private static final int CUT = 0xFF8A5A5A;

    private SkinCells() {}

    static RenderType skinOf(AbstractClientPlayer player) {
        return RenderType.entityCutoutNoCull(player.getSkin().texture());
    }

    /** Disegna il ritaglio con il suo centro nell'origine. */
    static void draw(PoseStack.Pose pose, VertexConsumer buffer, int light, Cell cell) {
        Part part = cell.part;
        float x = (cell.x1 - cell.x0) / 32f, y = (cell.y1 - cell.y0) / 32f, z = (cell.z1 - cell.z0) / 32f;
        int d = part.deep, w = part.wide, h = part.high;
        int side = part.v + d;
        // davanti e dietro
        face(pose, buffer, light, cell.z0 == 0, new float[][]{{-x, -y, -z}, {x, -y, -z}, {x, y, -z}, {-x, y, -z}}, 0, 0, -1,
                part.u + d + cell.x0, side + cell.y0, part.u + d + cell.x1, side + cell.y1);
        face(pose, buffer, light, cell.z1 == d, new float[][]{{x, -y, z}, {-x, -y, z}, {-x, y, z}, {x, y, z}}, 0, 0, 1,
                part.u + 2 * d + w + (w - cell.x1), side + cell.y0, part.u + 2 * d + w + (w - cell.x0), side + cell.y1);
        // destra e sinistra
        face(pose, buffer, light, cell.x0 == 0, new float[][]{{-x, -y, z}, {-x, -y, -z}, {-x, y, -z}, {-x, y, z}}, -1, 0, 0,
                part.u + (d - cell.z1), side + cell.y0, part.u + (d - cell.z0), side + cell.y1);
        face(pose, buffer, light, cell.x1 == w, new float[][]{{x, -y, -z}, {x, -y, z}, {x, y, z}, {x, y, -z}}, 1, 0, 0,
                part.u + d + w + cell.z0, side + cell.y0, part.u + d + w + cell.z1, side + cell.y1);
        // sopra e sotto
        face(pose, buffer, light, cell.y0 == 0, new float[][]{{-x, -y, z}, {x, -y, z}, {x, -y, -z}, {-x, -y, -z}}, 0, -1, 0,
                part.u + d + cell.x0, part.v + d - cell.z1, part.u + d + cell.x1, part.v + d - cell.z0);
        face(pose, buffer, light, cell.y1 == h, new float[][]{{-x, y, -z}, {x, y, -z}, {x, y, z}, {-x, y, z}}, 0, 1, 0,
                part.u + d + w + cell.x0, part.v + cell.z0, part.u + d + w + cell.x1, part.v + cell.z1);
    }

    private static void face(PoseStack.Pose pose, VertexConsumer buffer, int light, boolean outside, float[][] corners,
                             float nx, float ny, float nz, float u0, float v0, float u1, float v1) {
        float[][] uv = {{u0, v0}, {u1, v0}, {u1, v1}, {u0, v1}};
        for (int i = 0; i < 4; i++) {
            buffer.addVertex(pose, corners[i][0], corners[i][1], corners[i][2]).setColor(outside ? WHOLE : CUT)
                    .setUv(uv[i][0] / 64, uv[i][1] / 64).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }
}
