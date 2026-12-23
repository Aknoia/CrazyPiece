package crazypiece.client.kira;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.client.ArmLayer;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.minecraft.util.FastColor;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.neoforged.bus.api.IEventBus;
import crazypiece.fruit.kira.KiraFx;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import crazypiece.client.body.Recent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Il corpo di diamante: facce piatte sopra la skin, che si accendono e si spengono con l'angolo da cui si guardano. */
public final class DiamondView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final RenderType GEM = RenderType.entityTranslucent(ResourceLocation.withDefaultNamespace("textures/misc/white.png"));
    private static final float GROWN = 0.45f;
    /** Tick fra il busto e le gambe, mentre il diamante avanza. */
    private static final int SPREADS_IN = 7;
    private static final Vector3f SUN = new Vector3f(0.35f, 0.8f, 0.45f).normalize();
    private static final int DEEP = 0x3FA39C, MAIN = 0xA6F7E6, HOT = 0xFFFFFF;

    /** Un triangolo con la sua inclinazione. */
    private record Facet(Vector3f a, Vector3f b, Vector3f c, Vector3f normal) {}

    private static final List<Facet> HEAD = facets(1, -4, -8, -4, 4, 0, 4), BODY = facets(2, -4, 0, -2, 4, 12, 2),
            RIGHT_ARM = facets(3, -3, -2, -2, 1, 10, 2), LEFT_ARM = facets(4, -1, -2, -2, 3, 10, 2), LEG = facets(5, -2, 0, -2, 2, 12, 2);

    private DiamondView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new DiamondView(renderer));
            }
        });
    }

    /** Il braccio in prima persona, che Minecraft disegna senza gli strati del corpo. */
    public static void drawArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm) {
        if (Forms.of(player) == Form.KIRA_DIAMOND) draw(pose, buffers.getBuffer(GEM), light, arm, arm.x < 0 ? RIGHT_ARM : LEFT_ARM);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        boolean forearm = FxHolds.shows(player, FxSlot.MOVE, KiraFx.BRILLIANT_PUNK_CHARGE);
        if (player.isInvisible() || Forms.of(player) != Form.KIRA_DIAMOND && !forearm) return;
        var model = getParentModel();
        VertexConsumer buffer = buffers.getBuffer(GEM);
        float since = Recent.age(player, KiraFx.DIAMOND_BODY, partialTick, SPREADS_IN);
        if (forearm && Forms.of(player) != Form.KIRA_DIAMOND) {
            draw(pose, buffer, light, model.rightArm, RIGHT_ARM);
            return;
        }
        draw(pose, buffer, light, model.body, BODY);
        if (since >= 0 && since < 2) return;
        draw(pose, buffer, light, model.rightArm, RIGHT_ARM);
        draw(pose, buffer, light, model.leftArm, LEFT_ARM);
        draw(pose, buffer, light, model.head, HEAD);
        if (since >= 0 && since < 5) return;
        draw(pose, buffer, light, model.rightLeg, LEG);
        draw(pose, buffer, light, model.leftLeg, LEG);
    }

    private static void draw(PoseStack pose, VertexConsumer buffer, int light, ModelPart part, List<Facet> facets) {
        if (!part.visible) return;
        pose.pushPose();
        part.translateAndRotate(pose);
        var last = pose.last();
        // Il diamante prende luce anche al buio, ma non è una lampada.
        int lit = LightTexture.pack(Math.max(LightTexture.block(light), 11), LightTexture.sky(light));
        // Una faccia si accende quando sta a metà fra il sole e chi guarda: basta girarle intorno e cambia.
        Vector3f shineWay = new Vector3f(Minecraft.getInstance().gameRenderer.getMainCamera().getLookVector()).negate().add(SUN).normalize();
        for (Facet facet : facets) {
            Vector3f seen = last.normal().transform(new Vector3f(facet.normal)).normalize();
            float shine = Math.max(seen.dot(shineWay), 0), glint = (float) Math.pow(shine, 9);
            int color = glint > 0.35f ? FastColor.ARGB32.lerp(Math.min(glint, 1), 0xFF000000 | MAIN, 0xFF000000 | HOT)
                    : FastColor.ARGB32.lerp(shine, 0xFF000000 | DEEP, 0xFF000000 | MAIN);
            int alpha = (int) Mth.lerp(Math.max(glint, shine * 0.4f), 135, 250);
            color = color & 0xFFFFFF | alpha << 24;
            corner(last, buffer, lit, color, facet.a, facet.normal);
            corner(last, buffer, lit, color, facet.b, facet.normal);
            corner(last, buffer, lit, color, facet.c, facet.normal);
            corner(last, buffer, lit, color, facet.c, facet.normal);
        }
        pose.popPose();
    }

    private static void corner(PoseStack.Pose last, VertexConsumer buffer, int light, int color, Vector3f at, Vector3f normal) {
        buffer.addVertex(last, at.x, at.y, at.z).setColor(color).setUv(0.5f, 0.5f).setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light).setNormal(last, normal.x, normal.y, normal.z);
    }

    /** Ogni faccia del pezzo è una griglia di triangoli, ognuno un poco storto: è lì che nascono i riflessi. */
    private static List<Facet> facets(long seed, float x0, float y0, float z0, float x1, float y1, float z1) {
        var random = new Random(seed);
        var facets = new ArrayList<Facet>();
        float[] low = {x0 - GROWN, y0 - GROWN, z0 - GROWN}, high = {x1 + GROWN, y1 + GROWN, z1 + GROWN};
        for (int axis = 0; axis < 3; axis++) {
            int one = (axis + 1) % 3, two = (axis + 2) % 3;
            int columns = Math.max(Math.round((high[one] - low[one]) / 4), 1), rows = Math.max(Math.round((high[two] - low[two]) / 4), 1);
            for (int end = 0; end < 2; end++) {
                var grid = new Vector3f[columns + 1][rows + 1];
                for (int i = 0; i <= columns; i++) for (int k = 0; k <= rows; k++) {
                    float[] at = new float[3];
                    boolean inside = i > 0 && i < columns, within = k > 0 && k < rows;
                    at[axis] = end == 0 ? low[axis] : high[axis];
                    at[one] = Mth.lerp((float) i / columns, low[one], high[one]) + (inside ? (random.nextFloat() - 0.5f) * 1.6f : 0);
                    at[two] = Mth.lerp((float) k / rows, low[two], high[two]) + (within ? (random.nextFloat() - 0.5f) * 1.6f : 0);
                    grid[i][k] = new Vector3f(at[0] / 16, at[1] / 16, at[2] / 16);
                }
                var out = new Vector3f(axis == 0 ? 1 : 0, axis == 1 ? 1 : 0, axis == 2 ? 1 : 0).mul(end == 0 ? -1 : 1);
                for (int i = 0; i < columns; i++) for (int k = 0; k < rows; k++) {
                    facets.add(new Facet(grid[i][k], grid[i + 1][k], grid[i + 1][k + 1], tilt(out, random)));
                    facets.add(new Facet(grid[i][k], grid[i + 1][k + 1], grid[i][k + 1], tilt(out, random)));
                }
            }
        }
        return List.copyOf(facets);
    }

    private static Vector3f tilt(Vector3f out, Random random) {
        return new Vector3f(out).add((random.nextFloat() - 0.5f) * 0.9f, (random.nextFloat() - 0.5f) * 0.9f, (random.nextFloat() - 0.5f) * 0.9f).normalize();
    }
}
