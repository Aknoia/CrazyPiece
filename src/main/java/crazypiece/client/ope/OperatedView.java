package crazypiece.client.ope;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.client.sculpture.SculptedModel;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fruit.ope.Operated;
import crazypiece.fruit.ope.Operated.Part;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;

/**
 * Un corpo operato: le parti staccate restano sospese lì accanto, con il taglio pieno e azzurro, e al posto del cuore c'è un
 * vuoto a forma di cubo. Vale per ogni corpo umano; gli altri mostrano solo l'effetto del taglio.
 */
public final class OperatedView {
    private static final int CUT = 0xFF5CC8E8;
    private static final int RIM = 0xFFEAFBFF;
    private static final int HOLLOW = 0xFF2B1B4D;
    /** In pixel del modello: quasi mezzo blocco. */
    private static final float ARMS_APART = 5;
    private static final float LEGS_APART = 7;

    /** In pixel, dal perno della parte. Quelli delle braccia e delle gambe sono del lato destro: a sinistra sono a specchio. */
    private record Box(float x0, float y0, float z0, float x1, float y1, float z1) {
        Box mirrored() {
            return new Box(-x1, y0, z0, -x0, y1, z1);
        }
    }

    /** Dove il taglio si vede: moncone e braccio, bacino e gamba, bordo e vuoto del cuore. */
    private record Cuts(Box stump, Box arm, Box hips, Box leg, Box rim, Box hollow) {}

    private static final Cuts HUMAN = new Cuts(new Box(-3.1f, -2.1f, -2.1f, 1.1f, -1.9f, 2.1f), new Box(-3.1f, -2.2f, -2.1f, 1.1f, -2, 2.1f),
            new Box(-4.1f, 12, -2.1f, 4.1f, 12.2f, 2.1f), new Box(-2.1f, -0.2f, -2.1f, 2.1f, 0, 2.1f),
            new Box(-0.6f, 1.8f, -2.35f, 3.6f, 6, -2.2f), new Box(0, 2.4f, -2.45f, 3, 5.4f, -2.3f));
    /** Misurati sul leopardo: ha spalle larghe che si staccano di lato, e il petto più in fuori. */
    private static final Cuts SCULPTED = new Cuts(new Box(-3, -3, -3.2f, -1.6f, 3.5f, 3.4f), new Box(-1.3f, -4, -3.2f, -0.7f, 3.5f, 3.4f),
            new Box(-4.4f, 12, -2.4f, 4.4f, 12.5f, 2.4f), new Box(-3.1f, -1.7f, -3.2f, 1.5f, -1.1f, 2.7f),
            new Box(-0.6f, 1.8f, -5.3f, 3.6f, 6, -3), new Box(0, 2.4f, -5.4f, 3, 5.4f, -3));

    /** Il leopardo a quattro zampe: il cuore si vede sul fianco, perché davanti lo copre la testa. */
    private static final Cuts BEAST = new Cuts(new Box(-2.1f, -2.6f, -2.6f, -1.5f, 4.6f, 3), new Box(1.2f, -2.6f, -2.6f, 1.7f, 4.6f, 3),
            new Box(-4.8f, -2.5f, -3.1f, 4.8f, 2.9f, 2.9f), new Box(1.3f, -2.4f, -3, 1.8f, 5, 3),
            new Box(3.6f, -3.1f, -8.6f, 4.3f, 1.1f, -4.4f), new Box(3.6f, -2.5f, -8, 4.5f, 0.5f, -5));

    private OperatedView() {}

    /** Con la posa già decisa e prima che il corpo si disegni. Minecraft rimette a posto queste misure a ogni posa. */
    public static void beforeBody(LivingEntity body, HumanoidModel<?> model, PoseStack pose, MultiBufferSource buffers) {
        boolean arms = Operated.lacks(body, Part.ARMS), legs = Operated.lacks(body, Part.LEGS), heart = Operated.lacks(body, Part.HEART);
        if (!arms && !legs && !heart || body.isInvisible()) return;
        VertexConsumer buffer = buffers.getBuffer(RenderType.debugQuads());
        boolean beast = Forms.of(body) == Form.LEOPARD_BEAST;
        Cuts cuts = beast ? BEAST : model instanceof SculptedModel<?> ? SCULPTED : HUMAN;
        if (arms) {
            draw(pose, model.rightArm, buffer, cuts.stump, CUT);
            draw(pose, model.leftArm, buffer, cuts.stump.mirrored(), CUT);
            model.rightArm.x -= ARMS_APART;
            model.leftArm.x += ARMS_APART;
            draw(pose, model.rightArm, buffer, cuts.arm, CUT);
            draw(pose, model.leftArm, buffer, cuts.arm.mirrored(), CUT);
        }
        if (legs) {
            draw(pose, model.body, buffer, cuts.hips, CUT);
            if (beast) {
                model.rightLeg.x -= ARMS_APART;
                model.leftLeg.x += ARMS_APART;
            } else {
                model.rightLeg.z -= LEGS_APART;
                model.leftLeg.z += LEGS_APART;
            }
            draw(pose, model.rightLeg, buffer, cuts.leg, CUT);
            draw(pose, model.leftLeg, buffer, cuts.leg.mirrored(), CUT);
        }
        if (heart) {
            draw(pose, model.body, buffer, cuts.rim, RIM);
            draw(pose, model.body, buffer, cuts.hollow, HOLLOW);
        }
        if (model instanceof PlayerModel<?> skin) {
            skin.rightSleeve.copyFrom(model.rightArm);
            skin.leftSleeve.copyFrom(model.leftArm);
            skin.rightPants.copyFrom(model.rightLeg);
            skin.leftPants.copyFrom(model.leftLeg);
        }
    }

    private static void draw(PoseStack pose, ModelPart part, VertexConsumer buffer, Box box, int color) {
        pose.pushPose();
        part.translateAndRotate(pose);
        float[] x = {box.x0 / 16, box.x1 / 16}, y = {box.y0 / 16, box.y1 / 16}, z = {box.z0 / 16, box.z1 / 16};
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        for (int[] face : faces) {
            for (int corner : face) buffer.addVertex(pose.last(), x[corner & 1], y[corner >> 1 & 1], z[corner >> 2]).setColor(color);
        }
        pose.popPose();
    }
}
