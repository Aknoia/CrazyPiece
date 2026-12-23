package crazypiece.client.leopard;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import crazypiece.CrazyPiece;
import crazypiece.client.ArmLayer;
import crazypiece.client.sculpture.Costumes;
import crazypiece.client.sculpture.SculptedModel;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fruit.leopard.LeopardFx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxBurst;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.Map;
import java.util.WeakHashMap;

/** La coda che afferra in forma ibrida. I corpi sono sculture: vedi {@link Costumes}. */
public final class LeopardView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final RenderType FUR = RenderType.entityCutoutNoCull(CrazyPiece.id("textures/entity/leopard.png"));

    /** Chi avvolge la coda di ognuno, e da quando lo si sa. */
    private record Wrap(LivingEntity prey, int since) {}

    private static final Map<Entity, Wrap> WRAPS = new WeakHashMap<>();
    private static final int WRAP_REACHES = 5;
    private static final String TAIL = "tail_0";

    private final LeopardModel shapes = new LeopardModel();

    private LeopardView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new LeopardView(renderer));
            }
        });
    }

    public static void play(FxBurst burst) {
        var level = Minecraft.getInstance().level;
        if (level == null || !(burst.anchor() instanceof FxAnchor.Body body)) return;
        Entity entity = level.getEntity(body.entityId());
        if (burst.cue().equals(LeopardFx.MAUL.id()) && entity instanceof LivingEntity beast) LeopardGait.maul(beast);
        if (entity == null || !burst.cue().equals(LeopardFx.TAIL_WRAP.id()) || burst.target().isEmpty()) return;
        Vec3 center = burst.target().get();
        LivingEntity prey = null;
        for (var near : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(center, 3, 3, 3), other -> other != entity)) {
            if (prey == null || near.position().distanceToSqr(center) < prey.position().distanceToSqr(center)) prey = near;
        }
        Wrap before = WRAPS.get(entity);
        if (prey != null && (before == null || before.prey != prey)) WRAPS.put(entity, new Wrap(prey, entity.tickCount));
    }

    @Override
    public void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        if (model instanceof SculptedModel<?> body && body.bone(TAIL) != null) body.bone(TAIL).visible = wrapOf(player) == null;
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        Form form = Forms.of(player);
        if (player.isInvisible() || form != Form.LEOPARD_HYBRID && form != Form.LEOPARD_SLIM) return;
        Wrap wrap = wrapOf(player);
        if (wrap == null) return;
        float reach = Mth.clamp((player.tickCount + partialTick - wrap.since) / WRAP_REACHES, 0, 1);
        drawGrip(pose, buffers.getBuffer(FUR), light, wrap.prey.getPosition(partialTick).add(0, wrap.prey.getBbHeight() / 2, 0), reach);
    }

    /** Chi sta stringendo con la coda, o null. */
    private static Wrap wrapOf(AbstractClientPlayer player) {
        if (!FxHolds.shows(player, FxSlot.MOVE, LeopardFx.TAIL_GRIP)) WRAPS.remove(player);
        Wrap wrap = WRAPS.get(player);
        return wrap == null || wrap.prey.isRemoved() ? null : wrap;
    }

    /** La coda esce da dietro, passa di fianco e gira intorno alla preda. */
    private void drawGrip(PoseStack pose, VertexConsumer fur, int light, Vec3 target, float reach) {
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vector3f prey = new Matrix4f(pose.last().pose()).invert().transformPosition(target.subtract(camera).toVector3f());
        Vector3f root = new Vector3f(0, 0.7f, 0.15f), beside = new Vector3f(0.9f, 0.75f, 0.1f);
        int straight = 10, coil = 16;
        int shown = Math.round((straight + coil) * reach);
        float radius = 0.42f;
        Vector3f from = root;
        for (int i = 1; i <= shown; i++) {
            Vector3f to;
            if (i <= straight) {
                float t = (float) i / straight, u = 1 - t;
                Vector3f edge = new Vector3f(prey.x + radius, prey.y + 0.25f, prey.z);
                to = new Vector3f(root).mul(u * u).add(new Vector3f(beside).mul(2 * u * t)).add(edge.mul(t * t));
            } else {
                float turn = (i - straight) / (float) coil * Mth.TWO_PI * 1.6f;
                to = new Vector3f(prey.x + Mth.cos(turn) * radius, prey.y + 0.25f - turn * 0.05f, prey.z + Mth.sin(turn) * radius);
            }
            Vector3f way = new Vector3f(to).sub(from);
            float length = way.length();
            pose.pushPose();
            pose.translate(from.x, from.y, from.z);
            pose.mulPose(new Quaternionf().rotationTo(new Vector3f(0, 0, 1), way.normalize()));
            pose.scale(0.9f, 0.9f, length * 2.15f);
            shapes.drawRope(pose, fur, light);
            pose.popPose();
            from = to;
        }
    }
}
