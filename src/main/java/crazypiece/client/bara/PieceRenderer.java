package crazypiece.client.bara;

import net.minecraft.client.player.AbstractClientPlayer;
import com.mojang.math.Axis;
import crazypiece.fruit.bara.BaraPiece;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import crazypiece.client.body.Solid;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** I pezzi di Buggy lontani dal corpo: la mano con ciò che impugna, l'avambraccio sospeso, le gambe che girano come una sega. */
public final class PieceRenderer extends EntityRenderer<BaraPiece> {
    private static final int STEEL = 0xFFAEB8C4, EDGE = 0xFFF5F8FA;
    /** La riga in cui il braccio si stacca, e quella in cui si stacca la mano. */
    static final int ELBOW = 5, WRIST = 9;

    private PieceRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event.registerEntityRenderer(BaraPiece.TYPE.get(), PieceRenderer::new));
        BaraView.register(modBus);
    }

    @Override
    public void render(BaraPiece piece, float yaw, float partialTick, PoseStack pose, MultiBufferSource buffers, int light) {
        if (!(piece.owner() instanceof AbstractClientPlayer owner)) return;
        VertexConsumer skin = buffers.getBuffer(SkinCells.skinOf(owner));
        pose.pushPose();
        switch (piece.kind()) {
            case HAND -> {
                aim(piece, partialTick, pose);
                boolean alone = BaraPiece.of(owner, BaraPiece.Kind.FOREARM) != null;
                pose.pushPose();
                // Il braccio pende verso il basso nella skin: qui la mano deve stare davanti.
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                pose.scale(1.15f, -1.15f, -1.15f);
                SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.rows(SkinCells.Part.RIGHT_ARM, alone ? WRIST : ELBOW, 12));
                pose.popPose();
                holdItem(owner, pose, buffers, light);
            }
            case FOREARM -> {
                aim(piece, partialTick, pose);
                pose.mulPose(Axis.XP.rotationDegrees(-90));
                pose.scale(1.15f, -1.15f, -1.15f);
                SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.rows(SkinCells.Part.RIGHT_ARM, ELBOW, WRIST));
            }
            case LEGS -> {
                pose.mulPose(Axis.YP.rotation((piece.tickCount + partialTick) * 1.4f));
                pose.scale(0.94f, -0.94f, -0.94f);
                for (int side = -1; side <= 1; side += 2) {
                    pose.pushPose();
                    pose.translate(side * 2 / 16f, -6 / 16f, 0);
                    pose.mulPose(Axis.XP.rotation(side * 0.35f));
                    SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.whole(side < 0 ? SkinCells.Part.RIGHT_LEG : SkinCells.Part.LEFT_LEG));
                    pose.popPose();
                }
                var solid = new Solid(pose, buffers, light, Solid.STEEL);
                for (int side = -1; side <= 1; side += 2) {
                    solid.blade(new Vector3f(side * 0.1f, -0.06f, side * 0.1f), new Vector3f(side * 0.25f, -0.06f, side * 1.05f),
                            new Vector3f(side, 0, 0), 0.16f);
                }
            }
        }
        pose.popPose();
        super.render(piece, yaw, partialTick, pose, buffers, light);
    }

    /** Dopo, davanti è verso Z positiva. */
    private static void aim(BaraPiece piece, float partialTick, PoseStack pose) {
        pose.translate(0, 0.2f, 0);
        pose.mulPose(Axis.YP.rotationDegrees(-piece.getViewYRot(partialTick)));
        pose.mulPose(Axis.XP.rotationDegrees(piece.getViewXRot(partialTick)));
    }

    /** La lama in avanti: di lato si legge come un affondo. */
    private static void holdItem(AbstractClientPlayer owner, PoseStack pose, MultiBufferSource buffers, int light) {
        ItemStack item = owner.getMainHandItem();
        if (item.isEmpty()) return;
        pose.pushPose();
        pose.translate(0, 0, 0.28f);
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(-90));
        Minecraft.getInstance().getItemRenderer().renderStatic(owner, item, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, pose, buffers,
                owner.level(), light, OverlayTexture.NO_OVERLAY, owner.getId());
        pose.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(BaraPiece piece) {
        return ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    }
}
