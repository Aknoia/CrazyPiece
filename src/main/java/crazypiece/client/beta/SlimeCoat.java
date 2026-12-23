package crazypiece.client.beta;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.fruit.beta.BetaBody;
import crazypiece.CrazyPiece;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.util.FastColor;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.RenderType;

/** Lo strato di muco di Trebol: un secondo corpo lucido e gonfio, che si assottiglia mentre incassa. */
public final class SlimeCoat extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final RenderType SLIME = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/beta_coat.png"));

    private SlimeCoat(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new SlimeCoat(renderer));
            }
        });
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        float share = BetaBody.layer(player) / BetaBody.LAYER;
        if (player.isInvisible() || share <= 0) return;
        float wobble = Mth.sin(age * 0.15f) * 0.015f;
        float wide = 1.06f + 0.26f * share + wobble, tall = 1.02f + 0.05f * share - wobble;
        pose.pushPose();
        pose.translate(0, 1.5f - 1.5f * tall, 0);
        pose.scale(wide, tall, wide);
        getParentModel().renderToBuffer(pose, buffers.getBuffer(SLIME), light, OverlayTexture.NO_OVERLAY, FastColor.ARGB32.color((int) (110 + 110 * share), 0xFFFFFF));
        pose.popPose();
    }
}
