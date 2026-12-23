package crazypiece.client.sculpture;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Tutti i cubi di un osso, anche inclinati, già girati e fusi in un pezzo solo: dieci corpi scolpiti sono duemila cubi a fotogramma. Le facce
 * sepolte dentro altri cubi dello stesso osso non si vedranno mai, e qui non ci sono.
 */
final class Clump extends ModelPart.Cube {
    private static final int SAMPLES = 5;
    private static final float ABOVE = 0.02f;

    /** Un cubo del file, con l'origine nel perno dell'osso e l'alto negativo. {@code turned} porta dal cubo all'osso. */
    record Box(Vector3f min, Vector3f max, int u, int v, int width, int height, int depth, Matrix4f turned) {}

    /** Quattro angoli in blocchi, nell'ordine di Minecraft. */
    private record Face(Vector3f[] corners, float[] u, float[] v, Vector3f normal) {}

    private final Face[] faces;

    /** @param boxes almeno uno: il primo dà la misura a chi chiede quanto è grande l'osso, come le frecce piantate */
    Clump(List<Box> boxes, float textureWidth, float textureHeight) {
        super(0, 0, boxes.getFirst().min.x, boxes.getFirst().min.y, boxes.getFirst().min.z, boxes.getFirst().width, boxes.getFirst().height,
                boxes.getFirst().depth, 0, 0, 0, false, textureWidth, textureHeight, Set.of());
        List<Matrix4f> inside = boxes.stream().map(box -> new Matrix4f(box.turned).invert()).toList();
        List<Face> seen = new ArrayList<>();
        for (Box box : boxes) {
            for (Face face : faces(box, textureWidth, textureHeight)) if (!isBuried(face, box, boxes, inside)) seen.add(face);
        }
        faces = seen.stream().map(Clump::toBlocks).toArray(Face[]::new);
    }

    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer buffer, int light, int overlay, int color) {
        Matrix4f place = pose.pose();
        var normal = new Vector3f();
        var at = new Vector3f();
        for (Face face : faces) {
            pose.transformNormal(face.normal.x, face.normal.y, face.normal.z, normal);
            for (int i = 0; i < 4; i++) {
                place.transformPosition(face.corners[i], at);
                buffer.addVertex(at.x, at.y, at.z, color, face.u[i], face.v[i], overlay, light, normal.x, normal.y, normal.z);
            }
        }
    }

    /** Le sei facce con la texture a scatola, come le dispone {@link ModelPart.Cube}. */
    private static List<Face> faces(Box box, float textureWidth, float textureHeight) {
        float x = box.min.x, y = box.min.y, z = box.min.z, X = box.max.x, Y = box.max.y, Z = box.max.z;
        float[][] near = {{x, y, z}, {X, y, z}, {X, Y, z}, {x, Y, z}}, far = {{x, y, Z}, {X, y, Z}, {X, Y, Z}, {x, Y, Z}};
        int side = box.u + box.depth, middle = side + box.width, top = box.v + box.depth, bottom = top + box.height;
        List<Face> faces = new ArrayList<>();
        class Net {
            void add(float[] a, float[] b, float[] c, float[] d, int u1, int v1, int u2, int v2, float nx, float ny, float nz) {
                Vector3f[] corners = new Vector3f[4];
                float[][] from = {a, b, c, d};
                for (int i = 0; i < 4; i++) corners[i] = box.turned.transformPosition(new Vector3f(from[i]));
                float left = u1 / textureWidth, right = u2 / textureWidth, up = v1 / textureHeight, down = v2 / textureHeight;
                faces.add(new Face(corners, new float[]{right, left, left, right}, new float[]{up, up, down, down},
                        box.turned.transformDirection(new Vector3f(nx, ny, nz))));
            }
        }
        var net = new Net();
        net.add(far[1], far[0], near[0], near[1], side, box.v, middle, top, 0, -1, 0);
        net.add(near[2], near[3], far[3], far[2], middle, top, middle + box.width, box.v, 0, 1, 0);
        net.add(near[0], far[0], far[3], near[3], box.u, top, side, bottom, -1, 0, 0);
        net.add(near[1], near[0], near[3], near[2], side, top, middle, bottom, 0, 0, -1);
        net.add(far[1], near[1], near[2], far[2], middle, top, middle + box.depth, bottom, 1, 0, 0);
        net.add(far[0], far[1], far[2], far[3], middle + box.depth, top, middle + box.depth + box.width, bottom, 0, 0, 1);
        return faces;
    }

    private static boolean isBuried(Face face, Box own, List<Box> boxes, List<Matrix4f> inside) {
        for (int i = 0; i < SAMPLES * SAMPLES; i++) {
            float s = (float) (i % SAMPLES) / (SAMPLES - 1), t = (float) (i / SAMPLES) / (SAMPLES - 1);
            Vector3f point = new Vector3f(face.corners[1]).lerp(face.corners[0], s)
                    .lerp(new Vector3f(face.corners[2]).lerp(face.corners[3], s), t).add(new Vector3f(face.normal).mul(ABOVE));
            boolean covered = false;
            for (int j = 0; j < boxes.size() && !covered; j++) {
                Box other = boxes.get(j);
                if (other == own) continue;
                Vector3f here = inside.get(j).transformPosition(point, new Vector3f());
                covered = here.x > other.min.x && here.x < other.max.x && here.y > other.min.y && here.y < other.max.y
                        && here.z > other.min.z && here.z < other.max.z;
            }
            if (!covered) return false;
        }
        return true;
    }

    private static Face toBlocks(Face face) {
        for (Vector3f corner : face.corners) corner.div(16);
        return face;
    }
}
