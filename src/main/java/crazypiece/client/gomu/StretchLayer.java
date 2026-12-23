package crazypiece.client.gomu;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * L'arto che si allunga: un tubo teso con la pelle della skin e in fondo un pugno intero, al posto dell'arto vero. Scalare
 * l'osso stirerebbe anche le dita.
 */
final class StretchLayer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    /** Le braccia nere dell'Armatura e le gambe del Gear 4 hanno la stessa disposizione della skin. */
    private static final RenderType BLACK = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/gear_fourth.png"));
    private static final int RED_SKIN = 0x70FF4A3C;
    private static final float FIST = 5 / 16f;
    private static final float ROOT = 2 / 16f;

    /** Dove sta un arto nella skin: il pezzo sotto e la manica sopra. */
    private record Skin(int u, int v, int overU, int overV) {}

    private static final Skin RIGHT_ARM = new Skin(40, 16, 40, 32);
    private static final Skin LEFT_ARM = new Skin(32, 48, 48, 48);
    private static final Skin RIGHT_LEG = new Skin(0, 16, 0, 32);

    StretchLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    /** L'arto vero sparisce finché al suo posto c'è quello allungato. */
    @Override
    public void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        Stretch stretch = Stretch.of(player);
        if (stretch == null) return;
        switch (stretch.limb()) {
            case RIGHT_ARM -> hide(model.rightArm, model.rightSleeve);
            case LEFT_ARM -> hide(model.leftArm, model.leftSleeve);
            case BOTH_ARMS -> {
                hide(model.rightArm, model.rightSleeve);
                hide(model.leftArm, model.leftSleeve);
            }
            case RIGHT_LEG -> hide(model.rightLeg, model.rightPants);
        }
    }

    private static void hide(ModelPart limb, ModelPart over) {
        limb.visible = over.visible = false;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        Stretch stretch = Stretch.of(player);
        if (stretch == null || player.isInvisible()) return;
        float reach = stretch.reach(player, partialTick);
        if (reach < 0) return;
        Vec3 tip = stretch.tip(player, partialTick);
        var model = getParentModel();
        boolean slim = player.getSkin().model() == PlayerSkin.Model.SLIM;
        switch (stretch.limb()) {
            case RIGHT_ARM -> limb(pose, buffers, light, player, model.rightArm, RIGHT_ARM, slim ? 3 : 4, tip, reach, stretch.width());
            case LEFT_ARM -> limb(pose, buffers, light, player, model.leftArm, LEFT_ARM, slim ? 3 : 4, tip, reach, stretch.width());
            case BOTH_ARMS -> {
                Vec3 across = tip.subtract(player.getEyePosition()).cross(new Vec3(0, 1, 0)).normalize().scale(0.22 * stretch.width());
                limb(pose, buffers, light, player, model.rightArm, RIGHT_ARM, slim ? 3 : 4, tip.add(across), reach, stretch.width());
                limb(pose, buffers, light, player, model.leftArm, LEFT_ARM, slim ? 3 : 4, tip.subtract(across), reach, stretch.width());
            }
            case RIGHT_LEG -> limb(pose, buffers, light, player, model.rightLeg, RIGHT_LEG, 4, tip, reach, stretch.width());
        }
    }

    private static void limb(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart joint,
                             Skin skin, int pixels, Vec3 tip, float reach, float width) {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f root = new Vector3f(joint.x, joint.y, joint.z).div(16);
        Vector3f way = new Matrix4f(pose.last().pose()).invert().transformPosition(tip.subtract(camera).toVector3f()).sub(root);
        float length = Math.max(way.length() * reach, 0.5f);
        pose.pushPose();
        pose.translate(root.x, root.y, root.z);
        pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 1, 0), way.normalize()));
        var body = new Tube(pose, light, pixels, length, width);
        body.draw(buffers.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture())), skin.u, skin.v, 0, -1);
        body.draw(buffers.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture())), skin.overU, skin.overV, 0.06f, -1);
        if (Forms.of(player) == Form.GEAR_SECOND) {
            body.draw(buffers.getBuffer(RenderType.entityTranslucent(player.getSkin().texture())), skin.u, skin.v, 0.08f, RED_SKIN);
        }
        if (Haki.isActive(player, HakiType.ARMAMENT)) body.draw(buffers.getBuffer(BLACK), skin.u, skin.v, 0.1f, -1);
        pose.popPose();
    }

    /** Il tubo si allarga verso il pugno: per il braccio gigante è un cono, per quello normale quasi non si vede. */
    private record Tube(PoseStack pose, int light, int pixels, float length, float width) {
        void draw(VertexConsumer buffer, int u, int v, float inflate, int color) {
            float fist = Math.min(FIST * width, length * 0.6f);
            float wrist = 0.8f + (width - 1) * 0.55f;
            box(buffer, u, v, color, -ROOT, length - fist, 0.8f + inflate, wrist + inflate, 0, 8);
            box(buffer, u, v, color, length - fist, length, 1.15f * width + inflate, 1.15f * width + inflate, 7, 12);
        }

        /** Le righe da {@code top} a {@code bottom} dell'arto, tese fra {@code from} e {@code to}. */
        private void box(VertexConsumer buffer, int u, int v, int color, float from, float to, float thickFrom, float thickTo, int top, int bottom) {
            float x0 = pixels / 32f * thickFrom, z0 = 4 / 32f * thickFrom, x1 = pixels / 32f * thickTo, z1 = 4 / 32f * thickTo;
            int row = v + 4;
            side(buffer, color, -x0, -z0, x0, -z0, -x1, -z1, x1, -z1, 0, -1, from, to, u + 4, pixels, row + top, row + bottom);
            side(buffer, color, x0, -z0, x0, z0, x1, -z1, x1, z1, 1, 0, from, to, u + 4 + pixels, 4, row + top, row + bottom);
            side(buffer, color, x0, z0, -x0, z0, x1, z1, -x1, z1, 0, 1, from, to, u + 8 + pixels, pixels, row + top, row + bottom);
            side(buffer, color, -x0, z0, -x0, -z0, -x1, z1, -x1, -z1, -1, 0, from, to, u, 4, row + top, row + bottom);
            cap(buffer, color, x1, z1, to, 1, u + 4 + pixels, v);
            if (thickFrom > 0.8f * 1.2f) cap(buffer, color, x0, z0, from, -1, u + 4, v);
        }

        private void cap(VertexConsumer buffer, int color, float x, float z, float at, int facing, int u, int v) {
            vertex(buffer, color, -x, at, -z, u, v, 0, facing, 0);
            vertex(buffer, color, x, at, -z, u + pixels, v, 0, facing, 0);
            vertex(buffer, color, x, at, z, u + pixels, v + 4, 0, facing, 0);
            vertex(buffer, color, -x, at, z, u, v + 4, 0, facing, 0);
        }

        private void side(VertexConsumer buffer, int color, float ax, float az, float bx, float bz, float cx, float cz, float dx, float dz,
                          float normalX, float normalZ, float from, float to, int u, int wide, int top, int bottom) {
            vertex(buffer, color, ax, from, az, u, top, normalX, 0, normalZ);
            vertex(buffer, color, bx, from, bz, u + wide, top, normalX, 0, normalZ);
            vertex(buffer, color, dx, to, dz, u + wide, bottom, normalX, 0, normalZ);
            vertex(buffer, color, cx, to, cz, u, bottom, normalX, 0, normalZ);
        }

        private void vertex(VertexConsumer buffer, int color, float x, float y, float z, float u, float v, float normalX, float normalY, float normalZ) {
            var last = pose.last();
            buffer.addVertex(last, x, y, z).setColor(color).setUv(u / 64, v / 64).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(last, normalX, normalY, normalZ);
        }
    }
}
