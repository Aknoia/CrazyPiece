package crazypiece.client.bounty;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import crazypiece.bounty.Issuer;
import crazypiece.bounty.Poster;
import crazypiece.bounty.PosterBlock;
import crazypiece.bounty.PosterBlockEntity;
import crazypiece.money.Belly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Volto, nome e cifra su un manifesto. La carta con "WANTED" la disegna già il blocco. */
public final class PosterRenderer implements BlockEntityRenderer<PosterBlockEntity> {
    /** Sul foglio si misura in punti: 48 di larghezza e 64 di altezza, quattro per ogni punto di un blocco. */
    private static final float POINT = 1 / 64f;
    private static final int WIDTH = 48;
    private static final int FACE = 24;
    private static final int FACE_TOP = 15;
    private static final int INK = 0xFF3B2A1A;
    /** Da più lontano le scritte non si leggono, il volto sì. */
    private static final double TEXT_RANGE = 16;

    private final Font font;

    private PosterRenderer(BlockEntityRendererProvider.Context context) {
        font = context.getFont();
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerBlockEntityRenderer(Poster.ENTITY.get(), PosterRenderer::new));
    }

    @Override
    public void render(PosterBlockEntity entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Poster poster = entity.poster();
        if (poster == null) return;
        pose.pushPose();
        pose.translate(0.5, 1, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-entity.getBlockState().getValue(PosterBlock.FACING).toYRot()));
        // Da qui x va a destra e y in basso, dall'angolo in alto a sinistra del foglio.
        pose.translate(-WIDTH / 2f * POINT, 0, -0.5 + 0.5 / 16 + 0.002);
        pose.scale(POINT, -POINT, POINT);
        var skin = Minecraft.getInstance().getSkinManager().getInsecureSkin(poster.profile());
        VertexConsumer buffer = buffers.getBuffer(RenderType.entityCutout(skin.texture()));
        face(pose.last(), buffer, 8, 0, light);
        face(pose.last(), buffer, 40, 0.06f, light);
        if (Vec3.atCenterOf(entity.getBlockPos()).closerThan(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), TEXT_RANGE)) {
            boolean known = !poster.epithet().isEmpty();
            line(Component.literal("DEAD OR ALIVE"), 40.5f, 4.5f, pose, buffers, light);
            if (known) line(Component.literal(poster.epithet()), 44.5f, 5, pose, buffers, light);
            line(Component.literal(poster.profile().getName()), known ? 49 : 46, known ? 5.5f : 7, pose, buffers, light);
            line(poster.issuer() == Issuer.WORLD_GOVERNMENT ? Belly.number(poster.amount()).append("-") : poster.issuer().price(poster.amount()), 54, 8, pose, buffers, light);
        }
        pose.popPose();
    }

    /** @param u da dove comincia nella skin  @param out quanto sporge, perché i capelli stiano sopra il viso */
    private static void face(PoseStack.Pose pose, VertexConsumer buffer, int u, float out, int light) {
        float left = (WIDTH - FACE) / 2f;
        vertex(pose, buffer, left, FACE_TOP + FACE, out, u, 16, light);
        vertex(pose, buffer, left + FACE, FACE_TOP + FACE, out, u + 8, 16, light);
        vertex(pose, buffer, left + FACE, FACE_TOP, out, u + 8, 8, light);
        vertex(pose, buffer, left, FACE_TOP, out, u, 8, light);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, float x, float y, float z, int u, int v, int light) {
        buffer.addVertex(pose, x, y, z).setColor(0xFFF2E4C4).setUv(u / 64f, v / 64f).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, 0, 0, 1);
    }

    /** Una riga al centro, alta quanto chiesto o meno se è troppo lunga. */
    private void line(Component text, float top, float height, PoseStack pose, MultiBufferSource buffers, int light) {
        float scale = Math.min(height / font.lineHeight, (WIDTH - 6f) / font.width(text));
        pose.pushPose();
        pose.translate((WIDTH - font.width(text) * scale) / 2, top + (height - font.lineHeight * scale) / 2, 0.05);
        pose.scale(scale, scale, scale);
        font.drawInBatch(text, 0, 0, INK, false, pose.last().pose(), buffers, Font.DisplayMode.POLYGON_OFFSET, 0, light);
        pose.popPose();
    }
}
