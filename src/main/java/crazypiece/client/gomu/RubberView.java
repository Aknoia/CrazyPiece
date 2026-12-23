package crazypiece.client.gomu;

import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fruit.gomu.GomuFx;
import crazypiece.fx.FxBurst;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** Il corpo di Rufy cambia forma: pancia gonfia nel Fusen, pelle rossa in Gear 2, muscoli neri in Gear 4. */
public final class RubberView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final RenderType HARDENED = RenderType.entityTranslucent(CrazyPiece.id("textures/entity/gear_fourth.png"));
    private static final int RED_SKIN = 0x70FF4A3C;
    /** Quanto si allarga il busto rispetto al normale. */
    /** Chi sta soffiando nel braccio, e da quale tick della sua vita. */
    private static final Map<AbstractClientPlayer, Integer> BLOWING = new WeakHashMap<>();
    private static final float GIANT_ARM = 1.8f;
    private static final float BALLOON = 2.4f;
    private static final float BOUNDMAN = 1.35f;
    /** La pancia nasce al centro del busto, non alla sua attaccatura al collo. */
    private static final float ARM_OUT = 4.5f;

    private RubberView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (!(event.getSkin(skin) instanceof PlayerRenderer renderer)) continue;
                renderer.addLayer(new StretchLayer(renderer));
                renderer.addLayer(new RubberView(renderer));
            }
        });
    }

    public static void play(FxBurst burst) {
        Stretch.start(burst);
    }

    @Override
    public void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        blowIntoArm(player, model);
        boolean balloon = FxHolds.shows(player, FxSlot.MOVE, GomuFx.FUSEN);
        float wide = balloon ? BALLOON : Forms.of(player) == Form.GEAR_FOURTH ? BOUNDMAN : 1;
        if (wide == 1) return;
        float deep = balloon ? BALLOON * 1.6f : BOUNDMAN * 1.2f;
        swell(model.body, wide, deep);
        swell(model.jacket, wide, deep);
        float out = ARM_OUT * (wide - 1);
        for (ModelPart right : new ModelPart[]{model.rightArm, model.rightSleeve}) right.x -= out;
        for (ModelPart left : new ModelPart[]{model.leftArm, model.leftSleeve}) left.x += out;
        if (balloon) return;
        for (ModelPart limb : new ModelPart[]{model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) swell(limb, 1.35f, 1.35f);
    }

    /** Gear Third: soffia nel pollice e il braccio si gonfia piano. */
    private static void blowIntoArm(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        if (!FxHolds.shows(player, FxSlot.MOVE, GomuFx.GIGANT_PISTOL_CHARGE)) {
            BLOWING.remove(player);
            return;
        }
        int since = BLOWING.computeIfAbsent(player, body -> body.tickCount);
        float wide = 1 + GIANT_ARM * Math.min((player.tickCount - since) / 40f, 1);
        swell(model.rightArm, wide, wide);
        swell(model.rightSleeve, wide, wide);
    }

    private static void swell(ModelPart part, float wide, float deep) {
        part.xScale = wide;
        part.zScale = deep;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        var model = getParentModel();
        Form form = Forms.of(player);
        if (!player.isInvisible() && form == Form.GEAR_SECOND) {
            model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(player.getSkin().texture())), light,
                    OverlayTexture.NO_OVERLAY, RED_SKIN);
        } else if (!player.isInvisible() && form == Form.GEAR_FOURTH) {
            model.renderToBuffer(pose, buffers.getBuffer(HARDENED), light, OverlayTexture.NO_OVERLAY);
        }
        // Il modello è uno per tutti i giocatori: chi viene dopo lo ritrova normale.
        for (ModelPart part : new ModelPart[]{model.body, model.jacket, model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) {
            swell(part, 1, 1);
        }
    }
}
