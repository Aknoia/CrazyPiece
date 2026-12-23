package crazypiece.client.hie;

import crazypiece.CrazyPiece;
import crazypiece.client.sculpture.SculptedModel;
import net.minecraft.client.model.EntityModel;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import crazypiece.fruit.hie.Frozen;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import crazypiece.fruit.doru.Waxed;

/** Chi è congelato o chiuso nella cera: un guscio sul corpo, qualunque creatura sia, e la brina ai bordi dello schermo di chi lo subisce. */
public final class FrozenView<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final RenderType SHELL = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/hie_shell.png"));
    private static final RenderType WAX = RenderType.entityCutoutNoCull(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final int WAX_COLOR = 0xFFF5F0DC;
    private static final ResourceLocation BRIM = ResourceLocation.withDefaultNamespace("textures/misc/powder_snow_outline.png");
    private static final float THICKNESS = 1.06f;
    private static final float CLOSER = 0.997f;

    private FrozenView(LivingEntityRenderer<T, M> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new FrozenView<>(renderer));
            }
            for (var type : event.getEntityTypes()) {
                if (event.getRenderer(type) instanceof LivingEntityRenderer<?, ?> renderer) addTo(renderer);
            }
        });
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerBelow(VanillaGuiLayers.HOTBAR,
                CrazyPiece.id("frozen"), (graphics, delta) -> {
                    var player = Minecraft.getInstance().player;
                    if (player == null || !Frozen.isFrozen(player)) return;
                    int width = graphics.guiWidth(), height = graphics.guiHeight();
                    RenderSystem.enableBlend();
                    graphics.fill(0, 0, width, height, 0x38A9DDF0);
                    graphics.blit(BRIM, 0, 0, 0, 0, 0, width, height, width, height);
                }));
    }

    private static <T extends LivingEntity, M extends EntityModel<T>> void addTo(LivingEntityRenderer<T, M> renderer) {
        renderer.addLayer(new FrozenView<>(renderer));
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount,
                       float partialTick, float age, float headYaw, float headPitch) {
        boolean waxed = Waxed.isWaxed(body);
        if (!Frozen.isFrozen(body) && !waxed || body.isInvisible()) return;
        pose.pushPose();
        if (getParentModel() instanceof SculptedModel<?>) {
            // Ingrossato, un corpo di tanti pezzi inclinati bucherebbe il guscio: resta uguale e viene un soffio più vicino a chi guarda.
            pose.last().pose().scaleLocal(CLOSER);
        } else {
            // Lo spazio del modello è capovolto e ha l'origine a un blocco e mezzo da terra: si ingrossa restando con i piedi a terra.
            pose.translate(0, 1.5f - 1.5f * THICKNESS, 0);
            pose.scale(THICKNESS, THICKNESS, THICKNESS);
        }
        if (waxed) getParentModel().renderToBuffer(pose, buffers.getBuffer(WAX), light, OverlayTexture.NO_OVERLAY, WAX_COLOR);
        else getParentModel().renderToBuffer(pose, buffers.getBuffer(SHELL), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
    }
}
