package crazypiece.client.doku;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import net.minecraft.client.model.geom.ModelPart;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.RenderType;

/** Il demone di Magellan: un gigante di veleno rosso che copre il corpo e ne copia i gesti, con ossa scure e un teschio. */
public final class DemonView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final RenderType SLIME = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/doku_demon.png"));
    private static final float SIZE = 2.1f;

    private DemonView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new DemonView(renderer));
            }
        });
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (player.isInvisible() || Forms.of(player) != Form.DOKU_DEMON) return;
        pose.pushPose();
        // In prima persona si vedono solo le braccia: il gigante intero coprirebbe lo schermo.
        float size = FirstPersonMode.isFirstPersonPass() ? 1.05f : SIZE;
        // Lo spazio del modello è capovolto e ha l'origine a un blocco e mezzo da terra: si ingrossa restando con i piedi a terra.
        pose.translate(0, 1.5f - 1.5f * size, 0);
        pose.scale(size, size, size);
        // La pelle verde del veleno prende luce da sé: al buio resta leggibile.
        getParentModel().renderToBuffer(pose, buffers.getBuffer(SLIME), glow(light), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }

    private static int glow(int light) {
        return LightTexture.pack(Math.max(LightTexture.block(light), 9), LightTexture.sky(light));
    }

    /** Il braccio in prima persona, che Minecraft disegna senza gli strati del corpo. */
    public static void drawArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm) {
        if (Forms.of(player) != Form.DOKU_DEMON) return;
        pose.pushPose();
        pose.scale(1.05f, 1.05f, 1.05f);
        arm.render(pose, buffers.getBuffer(SLIME), glow(light), OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
