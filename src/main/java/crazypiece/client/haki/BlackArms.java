package crazypiece.client.haki;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import crazypiece.client.sculpture.SculptedModel;
import crazypiece.haki.Haki;
import crazypiece.haki.HakiType;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

/** Le braccia nere e lucide di chi usa l'Armatura, disegnate sopra la pelle e la manica. La distruzione interna le sfuma di rosso. */
public final class BlackArms extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>
        implements ArmLayer {
    private static final RenderType BLACK = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/armament.png"));
    /** Splende da sola: anche al buio si vede chi la tiene pronta. */
    private static final RenderType RED = RenderType.entityTranslucentEmissive(CrazyPiece.id("textures/entity/internal.png"));

    /** Le altre due sono disposte come una skin: su un corpo scolpito lascerebbero buchi, quindi lì il nero è pieno. */
    private static final RenderType PLAIN = RenderType.entityTranslucent(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final int SCULPTED_BLACK = 0xD8120F18, SCULPTED_RED = 0x70D0182C;

    BlackArms(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (player.isInvisible()) return;
        PlayerModel<AbstractClientPlayer> model = getParentModel();
        if (model instanceof SculptedModel<?>) {
            drawSculptedArm(pose, buffers, light, player, model.rightArm);
            drawSculptedArm(pose, buffers, light, player, model.leftArm);
            return;
        }
        drawArm(pose, buffers, light, player, model.rightArm, model.rightSleeve);
        drawArm(pose, buffers, light, player, model.leftArm, model.leftSleeve);
    }

    public static void drawArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player,
                               ModelPart arm, ModelPart sleeve) {
        if (!Haki.isActive(player, HakiType.ARMAMENT)) return;
        drawLayer(pose, buffers.getBuffer(BLACK), light, arm, sleeve);
        if (Haki.isInternal(player)) drawLayer(pose, buffers.getBuffer(RED), light, arm, sleeve);
    }

    public static void drawSculptedArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm) {
        if (!Haki.isActive(player, HakiType.ARMAMENT)) return;
        VertexConsumer plain = buffers.getBuffer(PLAIN);
        arm.render(pose, plain, light, OverlayTexture.NO_OVERLAY, SCULPTED_BLACK);
        if (Haki.isInternal(player)) arm.render(pose, plain, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, SCULPTED_RED);
    }

    private static void drawLayer(PoseStack pose, VertexConsumer buffer, int light, ModelPart arm, ModelPart sleeve) {
        arm.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
        sleeve.render(pose, buffer, light, OverlayTexture.NO_OVERLAY);
    }
}
