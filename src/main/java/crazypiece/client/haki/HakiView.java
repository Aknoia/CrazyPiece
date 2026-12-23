package crazypiece.client.haki;

import com.mojang.math.Axis;
import crazypiece.CrazyPiece;
import crazypiece.combat.Unconscious;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.haki.HakiFx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

import java.util.Map;
import java.util.WeakHashMap;

/** Ciò che dell'Ambizione si vede senza Photon: braccia nere, corpi a terra, il buio di chi sviene. */
public final class HakiView {
    private static final float FALL_TICKS = 8;
    private static final int DARK = 0x07050C;

    /** Da quando ogni corpo è a terra, per farlo cadere invece di apparire già steso. */
    private static final Map<LivingEntity, Integer> DOWN_SINCE = new WeakHashMap<>();

    private HakiView() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new BlackArms(renderer));
            }
        });
        modBus.addListener((RegisterGuiLayersEvent event) -> event.registerBelow(VanillaGuiLayers.HOTBAR,
                CrazyPiece.id("unconscious"), (graphics, delta) -> {
                    var player = Minecraft.getInstance().player;
                    if (player == null || !Unconscious.is(player)) return;
                    // Gli occhi provano a riaprirsi: il buio non è mai fermo.
                    float open = 0.5f + 0.5f * Mth.sin((player.tickCount + delta.getGameTimeDeltaPartialTick(false)) * 0.12f);
                    graphics.fill(0, 0, graphics.guiWidth(), graphics.guiHeight(), (int) (210 + 40 * open) << 24 | DARK);
                }));
        // Per ultimo: se qualcuno annulla il disegno prima di qui, la fine non arriva e la posa resterebbe spostata.
        gameBus.addListener(EventPriority.LOWEST, HakiView::layDown);
        gameBus.addListener(HakiView::standUp);
    }

    private static boolean isDown(LivingEntity body) {
        return FxHolds.shows(body, FxSlot.STATUS, HakiFx.UNCONSCIOUS);
    }

    private static void layDown(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity body = event.getEntity();
        var pose = event.getPoseStack();
        pose.pushPose();
        if (!isDown(body)) {
            DOWN_SINCE.remove(body);
            return;
        }
        float since = body.tickCount + event.getPartialTick() - DOWN_SINCE.computeIfAbsent(body, down -> down.tickCount);
        float fallen = Mth.clamp(since / FALL_TICKS, 0, 1);
        float yaw = Mth.rotLerp(event.getPartialTick(), body.yBodyRotO, body.yBodyRot);
        pose.mulPose(Axis.YP.rotationDegrees(-yaw));
        // Di schiena, un po' sollevato: altrimenti metà del corpo finirebbe nel terreno.
        pose.translate(0, 0.15f * fallen, 0);
        pose.mulPose(Axis.XP.rotationDegrees(-90 * fallen * fallen));
        pose.mulPose(Axis.YP.rotationDegrees(yaw));
    }

    private static void standUp(RenderLivingEvent.Post<?, ?> event) {
        event.getPoseStack().popPose();
    }
}
