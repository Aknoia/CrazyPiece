package crazypiece.client.goro;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Il corpo di chi è in Amaru: tutto fulmine, con le scariche che gli scorrono addosso. */
public final class AmaruBody extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final ResourceLocation TEXTURE = CrazyPiece.id("textures/entity/amaru.png");
    private static final RenderType SKIN = RenderType.entityTranslucentEmissive(TEXTURE);

    private AmaruBody(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new AmaruBody(renderer));
            }
        });
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (Forms.of(player) != Form.AMARU || player.isInvisible()) return;
        getParentModel().renderToBuffer(pose, buffers.getBuffer(SKIN), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
        float scroll = (player.tickCount + partialTick) * 0.03f;
        getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.energySwirl(TEXTURE, scroll % 1, scroll * 1.7f % 1)),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFF304860);
    }
}
