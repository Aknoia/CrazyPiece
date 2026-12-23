package crazypiece.client.doru;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.client.ArmLayer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.fruit.doru.WaxDouble;

/** L'armatura da pugile di Galdino: placche di cera sopra la skin e due guantoni. */
public final class WaxArmor extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final RenderType WAX = RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final int CREAM = 0xFFF5F0DC, SHADE = 0xFFD9CFAF, RED = 0xFFC8453A;

    private WaxArmor(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new WaxArmor(renderer));
            }
        });
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(WaxDouble.TYPE.get(), DoubleRenderer::new));
    }

    /** Il braccio in prima persona, che Minecraft disegna senza gli strati del corpo. */
    public static void drawArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm) {
        if (Forms.of(player) == Form.DORU_CHAMPION) arm(pose, buffers.getBuffer(WAX), light, arm);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (player.isInvisible() || Forms.of(player) != Form.DORU_CHAMPION) return;
        var model = getParentModel();
        VertexConsumer buffer = buffers.getBuffer(WAX);
        on(pose, model.body, () -> {
            box(pose, buffer, light, CREAM, -5.2f, -0.8f, -3.4f, 5.2f, 7, 3.4f);
            box(pose, buffer, light, SHADE, -4.7f, 7, -2.9f, 4.7f, 12.4f, 2.9f);
            box(pose, buffer, light, RED, -5, 9.4f, -3.1f, 5, 11, 3.1f);
        });
        arm(pose, buffer, light, model.rightArm);
        arm(pose, buffer, light, model.leftArm);
        on(pose, model.head, () -> {
            box(pose, buffer, light, CREAM, -4.7f, -8.9f, -4.7f, 4.7f, -5.2f, 4.7f);
            box(pose, buffer, light, CREAM, -4.7f, -5.2f, -3, 4.7f, -0.2f, 4.7f);
            // Lo stoppino acceso.
            box(pose, buffer, light, SHADE, -0.5f, -11, -0.5f, 0.5f, -8.9f, 0.5f);
            box(pose, buffer, LightTexture.FULL_BRIGHT, 0xFFFFB347, -0.9f, -13.2f, -0.9f, 0.9f, -11, 0.9f);
        });
        for (ModelPart leg : new ModelPart[]{model.rightLeg, model.leftLeg}) {
            on(pose, leg, () -> {
                box(pose, buffer, light, CREAM, -2.7f, 0.5f, -2.7f, 2.7f, 8, 2.7f);
                box(pose, buffer, light, SHADE, -3.2f, 8, -3.6f, 3.2f, 12.3f, 3.2f);
            });
        }
    }

    private static void arm(PoseStack pose, VertexConsumer buffer, int light, ModelPart arm) {
        float middle = arm.x < 0 ? -1 : 1;
        on(pose, arm, () -> {
            box(pose, buffer, light, CREAM, middle - 3.4f, -3, -3.2f, middle + 3.4f, 1.6f, 3.2f);
            box(pose, buffer, light, SHADE, middle - 2.6f, 1.6f, -2.6f, middle + 2.6f, 6, 2.6f);
            box(pose, buffer, light, CREAM, middle - 4.2f, 6, -4.2f, middle + 4.2f, 13.6f, 4.2f);
        });
    }

    private static void on(PoseStack pose, ModelPart part, Runnable draw) {
        if (!part.visible) return;
        pose.pushPose();
        part.translateAndRotate(pose);
        pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
        draw.run();
        pose.popPose();
    }

    private static void box(PoseStack pose, VertexConsumer buffer, int light, int color, float x0, float y0, float z0, float x1, float y1, float z1) {
        var at = pose.last();
        side(at, buffer, light, color, -1, 0, 0, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0);
        side(at, buffer, light, color, 1, 0, 0, x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1);
        side(at, buffer, light, color, 0, -1, 0, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1);
        side(at, buffer, light, color, 0, 1, 0, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0);
        side(at, buffer, light, color, 0, 0, -1, x0, y0, z0, x0, y1, z0, x1, y1, z0, x1, y0, z0);
        side(at, buffer, light, color, 0, 0, 1, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1);
    }

    private static void side(PoseStack.Pose at, VertexConsumer buffer, int light, int color, float nx, float ny, float nz, float... corners) {
        for (int i = 0; i < 12; i += 3) {
            buffer.addVertex(at, corners[i], corners[i + 1], corners[i + 2]).setColor(color).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                    .setLight(light).setNormal(at, nx, ny, nz);
        }
    }
}
