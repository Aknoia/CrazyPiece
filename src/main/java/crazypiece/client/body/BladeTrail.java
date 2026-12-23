package crazypiece.client.body;

import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.client.renderer.LightTexture;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import crazypiece.combat.PerBody;
import com.mojang.blaze3d.vertex.PoseStack;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** La scia di una lama: ricorda dov'era nei fotogrammi appena passati e riempie lo spazio fino a dov'è adesso. */
public final class BladeTrail {
    /** Senza ombre e senza coprire ciò che sta dietro. Mostra un lato solo, quindi ogni pezzo si disegna due volte. */
    private static final RenderType AIR = RenderType.beaconBeam(ResourceLocation.withDefaultNamespace("textures/misc/white.png"), true);
    /** Per quanti tick resta. */
    private static final float LASTS = 3.5f;

    /** La lama in un istante, nello spazio del corpo. */
    private record Step(float age, Vector3f middle, Vector3f tip) {}

    private static final Map<Entity, Map<String, Deque<Step>>> TRAILS = PerBody.map();

    private record Corner(Vector3f at, int color) {}

    /** Le scie del mondo aspettano l'acqua e il ghiaccio: disegnate prima, li cancellerebbero o ne sarebbero coperte. */
    private static final List<Corner> WAITING = new ArrayList<>();
    /** Fuori dal mondo, cioè nella mano in prima persona e nell'inventario, si disegna subito. */
    private static boolean inWorld;

    private BladeTrail() {}

    public static void register(IEventBus gameBus) {
        gameBus.addListener((RenderLevelStageEvent event) -> {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
                WAITING.clear();
                inWorld = true;
            } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
                inWorld = false;
                if (WAITING.isEmpty()) return;
                var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
                VertexConsumer buffer = buffers.getBuffer(AIR);
                WAITING.forEach(corner -> put(buffer, corner));
                buffers.endBatch(AIR);
                WAITING.clear();
            }
        });
    }

    /**
     * @param blade il nome della lama, perché un corpo può averne più di una
     * @param age   tick dall'inizio del gesto
     */
    static void draw(PoseStack pose, MultiBufferSource buffers, Entity owner, String blade, float age, ModelPart arm, Vector3f root, Vector3f tip, int color) {
        var steps = TRAILS.computeIfAbsent(owner, who -> new HashMap<>()).computeIfAbsent(blade, name -> new ArrayDeque<>());
        if (!steps.isEmpty() && age < steps.getLast().age) steps.clear();
        if (steps.isEmpty() || age > steps.getLast().age) {
            var place = new Matrix4f().translate(arm.x / 16, arm.y / 16, arm.z / 16).rotateZYX(arm.zRot, arm.yRot, arm.xRot);
            steps.addLast(new Step(age, place.transformPosition(new Vector3f(root).lerp(tip, 0.45f)), place.transformPosition(new Vector3f(tip))));
        }
        while (age - steps.getFirst().age > LASTS) steps.removeFirst();
        List<Corner> corners = new ArrayList<>();
        Step before = null;
        for (Step step : steps) {
            if (before != null) {
                int old = fade(color, before, age), now = fade(color, step, age);
                var piece = List.of(corner(pose, before.middle, old & 0xFFFFFF), corner(pose, step.middle, now & 0xFFFFFF),
                        corner(pose, step.tip, now), corner(pose, before.tip, old));
                corners.addAll(piece);
                corners.addAll(piece.reversed());
            }
            before = step;
        }
        if (inWorld) WAITING.addAll(corners);
        else if (!corners.isEmpty()) {
            VertexConsumer buffer = buffers.getBuffer(AIR);
            corners.forEach(corner -> put(buffer, corner));
        }
    }

    private static int fade(int color, Step step, float age) {
        float left = 1 - (age - step.age) / LASTS;
        return color & 0xFFFFFF | (int) ((color >>> 24) * left * left) << 24;
    }

    private static Corner corner(PoseStack pose, Vector3f at, int color) {
        return new Corner(pose.last().pose().transformPosition(at, new Vector3f()), color);
    }

    private static void put(VertexConsumer buffer, Corner corner) {
        buffer.addVertex(corner.at.x, corner.at.y, corner.at.z).setColor(corner.color).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT).setNormal(0, 1, 0);
    }
}