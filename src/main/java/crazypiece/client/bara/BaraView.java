package crazypiece.client.bara;

import net.minecraft.world.phys.AABB;
import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.client.ArmLayer;
import crazypiece.fruit.bara.BaraFx;
import crazypiece.fruit.bara.BaraPiece;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.neoforged.neoforge.common.NeoForge;
import crazypiece.combat.PerBody;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import crazypiece.client.body.Recent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import crazypiece.client.body.Solid;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Il corpo di Buggy quando gli manca qualcosa: il moncone pieno, la testa che salta, il nugolo di pezzi, la macchinina. */
public final class BaraView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final int HEAD_JUMP = 14;
    private static final int CIRCUS = 26;
    private static final int TYRE = 0xFF1E1A22, HUB = 0xFFE5383B, AXLE = 0xFF2B2D6E;
    /** In prima persona i pezzi più vicini di così coprirebbero lo schermo. */
    private static final float CLEAR = 1.6f;

    /** Un pezzo del nugolo e la sua strada. */
    private record Shard(SkinCells.Cell cell, float homeX, float homeY, float homeZ, float radius, float height, float turn, float speed) {}

    private static final List<Shard> SWARM = swarm();
    /** Da quando ognuno è in pezzi. */
    private static final Map<Entity, Integer> SCATTERED = PerBody.map();

    private BaraView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new BaraView(renderer));
            }
        });
        // La mano destra non è lì: nemmeno in prima persona.
        NeoForge.EVENT_BUS.addListener((RenderHandEvent event) -> {
            var player = Minecraft.getInstance().player;
            if (player == null || event.getHand() != InteractionHand.MAIN_HAND) return;
            if (isAway(player, BaraPiece.Kind.HAND) || Forms.of(player) == Form.BARA_CAR || FxHolds.shows(player, FxSlot.MOVE, BaraFx.BARA_FESTIVAL)) event.setCanceled(true);
        });
    }

    /** Testa e mani intere, il resto minuto: così si riconosce chi è, e i pezzi sono un centinaio. */
    private static List<Shard> swarm() {
        var random = new Random(20);
        var shards = new ArrayList<Shard>();
        for (SkinCells.Part part : SkinCells.Part.values()) {
            if (part == SkinCells.Part.HEAD) continue;
            boolean arm = part == SkinCells.Part.RIGHT_ARM || part == SkinCells.Part.LEFT_ARM;
            int low = arm ? 9 : part.high;
            if (arm) shards.add(shard(new SkinCells.Cell(part, 0, 9, 0, 4, 12, 4), random));
            for (int x = 0; x < part.wide; x += 2) for (int y = 0; y < low; y += 3) for (int z = 0; z < part.deep; z += 2) {
                shards.add(shard(new SkinCells.Cell(part, x, y, z, x + 2, Math.min(y + 3, part.high), z + 2), random));
            }
        }
        return List.copyOf(shards);
    }

    private static Shard shard(SkinCells.Cell cell, Random random) {
        SkinCells.Part part = cell.part();
        return new Shard(cell, part.homeX + (cell.x0() + cell.x1()) / 2f - part.wide / 2f, part.homeY + (cell.y0() + cell.y1()) / 2f,
                (cell.z0() + cell.z1()) / 2f - part.deep / 2f, 0.9f + 3.9f * Mth.sqrt(random.nextFloat()), random.nextFloat() * 2.3f - 1.1f,
                random.nextFloat() * Mth.TWO_PI, 0.1f + random.nextFloat() * 0.12f);
    }

    private static boolean isAway(Entity player, BaraPiece.Kind kind) {
        return BaraPiece.of(player, kind) != null;
    }

    private static boolean isScattered(AbstractClientPlayer player) {
        boolean scattered = FxHolds.shows(player, FxSlot.MOVE, BaraFx.BARA_FESTIVAL);
        if (scattered) SCATTERED.putIfAbsent(player, player.tickCount);
        else SCATTERED.remove(player);
        return scattered;
    }

    @Override
    public void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        if (isScattered(player) || Forms.of(player) == Form.BARA_CAR) {
            model.setAllVisible(false);
            return;
        }
        boolean circus = Recent.age(player, BaraFx.KIRIMOMI_CIRCUS, 0, CIRCUS) >= 0;
        if (isAway(player, BaraPiece.Kind.HAND) || circus) {
            model.rightArm.visible = model.rightSleeve.visible = false;
        }
        if (circus) model.leftArm.visible = model.leftSleeve.visible = false;
        if (isAway(player, BaraPiece.Kind.LEGS)) model.rightLeg.visible = model.rightPants.visible = model.leftLeg.visible = model.leftPants.visible = false;
        float jump = Recent.age(player, BaraFx.KINKYU_DASSHUTSU, 0, HEAD_JUMP);
        if (jump >= 0) model.head.y = model.hat.y = model.head.y - 16 * Mth.sin(jump / HEAD_JUMP * Mth.PI);
    }

    /** Senza la mano non si vede nemmeno ciò che impugna: quello della mano lontana lo disegna lei. */
    public static boolean lacksHand(LivingEntity body, HumanoidArm side) {
        if (!(body instanceof AbstractClientPlayer player)) return false;
        return isScattered(player) || Forms.of(player) == Form.BARA_CAR || Recent.age(player, BaraFx.KIRIMOMI_CIRCUS, 0, CIRCUS) >= 0
                || side == HumanoidArm.RIGHT && isAway(player, BaraPiece.Kind.HAND);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        var model = getParentModel();
        if (player.isInvisible()) return;
        Integer scattered = SCATTERED.get(player);
        if (scattered != null) {
            festival(pose, buffers, light, player, player.tickCount - scattered + partialTick);
        } else if (Forms.of(player) == Form.BARA_CAR) {
            if (!FirstPersonMode.isFirstPersonPass()) car(pose, buffers, light, player, limbSwing);
        } else {
            VertexConsumer skin = null;
            boolean legless = isAway(player, BaraPiece.Kind.LEGS), headless = Recent.age(player, BaraFx.KINKYU_DASSHUTSU, 0, HEAD_JUMP) >= 0;
            if (isAway(player, BaraPiece.Kind.HAND)) {
                skin = buffers.getBuffer(SkinCells.skinOf(player));
                pose.pushPose();
                model.rightArm.translateAndRotate(pose);
                pose.translate(-1 / 16f, (PieceRenderer.ELBOW / 2f - 2) / 16, 0);
                SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.rows(SkinCells.Part.RIGHT_ARM, 0, PieceRenderer.ELBOW));
                pose.popPose();
            }
            if (legless || headless) {
                // Le due sezioni: una fetta sottile del busto, piena.
                skin = skin == null ? buffers.getBuffer(SkinCells.skinOf(player)) : skin;
                pose.pushPose();
                model.body.translateAndRotate(pose);
                pose.translate(0, (legless ? 11.55f : 0.45f) / 16, 0);
                SkinCells.draw(pose.last(), skin, light, new SkinCells.Cell(SkinCells.Part.BODY, 0, legless ? 10 : 1, 0, 8, legless ? 11 : 2, 4));
                pose.popPose();
            }
            circus(pose, buffers, light, player, partialTick);
        }
    }

    private static void festival(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float age) {
        VertexConsumer skin = buffers.getBuffer(SkinCells.skinOf(player));
        boolean own = FirstPersonMode.isFirstPersonPass();
        float open = Mth.clamp(age / 8, 0, 1);
        open = 1 - (1 - open) * (1 - open);
        for (Shard shard : SWARM) {
            float turn = shard.turn + age * shard.speed;
            float x = Mth.lerp(open, shard.homeX / 16, Mth.cos(turn) * shard.radius);
            float z = Mth.lerp(open, shard.homeZ / 16, Mth.sin(turn) * shard.radius);
            float y = Mth.lerp(open, shard.homeY / 16, 0.55f + shard.height + Mth.sin(age * 0.15f + shard.turn * 3) * 0.2f);
            if (own && x * x + z * z < CLEAR * CLEAR) continue;
            draw(pose, skin, light, shard.cell, x, y, z, turn * 1.7f * open, shard.turn * 2 * open);
        }
        if (own) return;
        // I piedi restano a terra: è il limite del frutto.
        for (SkinCells.Part leg : new SkinCells.Part[]{SkinCells.Part.RIGHT_LEG, SkinCells.Part.LEFT_LEG}) {
            draw(pose, skin, light, SkinCells.Cell.rows(leg, 9, 12), leg.homeX / 16, 22.5f / 16, 0, 0, 0);
        }
        draw(pose, skin, light, SkinCells.Cell.whole(SkinCells.Part.HEAD), 0, Mth.lerp(open, -4, -14) / 16, 0, Mth.sin(age * 0.2f) * 0.4f * open, 0);
    }

    private static void draw(PoseStack pose, VertexConsumer skin, int light, SkinCells.Cell cell, float x, float y, float z, float yaw, float roll) {
        pose.pushPose();
        pose.translate(x, y, z);
        if (yaw != 0 || roll != 0) pose.mulPose(new Quaternionf().rotationYXZ(yaw, roll, 0));
        SkinCells.draw(pose.last(), skin, light, cell);
        pose.popPose();
    }

    /** Busto come telaio, testa davanti, braccia e gambe piegate ai lati, quattro ruote. */
    private static void car(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float rolled) {
        pose.pushPose();
        // Il corpo è rimpicciolito perché passi basso, la macchinina no.
        pose.translate(0, 1.5f, 0);
        pose.scale(1.7f, 1.7f, 1.7f);
        VertexConsumer skin = buffers.getBuffer(SkinCells.skinOf(player));
        pose.pushPose();
        pose.translate(0, -6 / 16f, 0.05f);
        pose.mulPose(new Quaternionf().rotationX(Mth.HALF_PI));
        SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.whole(SkinCells.Part.BODY));
        pose.popPose();
        draw(pose, skin, light, SkinCells.Cell.whole(SkinCells.Part.HEAD), 0, -10 / 16f, -5 / 16f, 0, 0);
        for (int side = -1; side <= 1; side += 2) {
            pose.pushPose();
            pose.translate(side * 5.5f / 16, -5 / 16f, 0.1f);
            pose.mulPose(new Quaternionf().rotationX(Mth.HALF_PI));
            pose.scale(0.7f, 0.8f, 0.7f);
            SkinCells.draw(pose.last(), skin, light, SkinCells.Cell.whole(side < 0 ? SkinCells.Part.RIGHT_ARM : SkinCells.Part.LEFT_ARM));
            pose.popPose();
        }
        var solid = new Solid(pose, buffers, light);
        float turn = rolled * 1.2f;
        for (int end = -1; end <= 1; end += 2) {
            float z = end * 0.33f;
            solid.box(AXLE, -8, -3.4f, z * 16 - 0.6f, 8, -2.4f, z * 16 + 0.6f);
            for (int side = -1; side <= 1; side += 2) {
                for (int slice = 0; slice < 3; slice++) {
                    var center = new Vector3f(side * (0.46f + slice * 0.05f), -0.18f, z);
                    solid.saw(TYRE, TYRE, center, new Vector3f(1, 0, 0), 0.06f, 0.2f, turn);
                    solid.saw(HUB, HUB, new Vector3f(center).add(side * 0.012f, 0, 0), new Vector3f(1, 0, 0), 0, 0.09f, turn);
                }
            }
        }
        pose.popPose();
    }

    /** I pezzi che portano in alto la vittima, in una spirale intorno a lei. */
    private static void circus(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float partialTick) {
        float age = Recent.age(player, BaraFx.KIRIMOMI_CIRCUS, partialTick, CIRCUS);
        var gesture = Recent.of(player, BaraFx.KIRIMOMI_CIRCUS);
        if (age < 0 || gesture == null || gesture.target() == null) return;
        LivingEntity victim = null;
        for (var near : player.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(gesture.target(), 4, 26, 4), body -> body != player)) {
            if (victim == null || near.position().subtract(gesture.target()).horizontalDistance() < victim.position().subtract(gesture.target()).horizontalDistance()) victim = near;
        }
        if (victim == null) return;
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        Vec3 middle = victim.getPosition(partialTick).add(0, victim.getBbHeight() / 2, 0);
        Vector3f center = new Matrix4f(pose.last().pose()).invert().transformPosition(middle.subtract(camera).toVector3f());
        VertexConsumer skin = buffers.getBuffer(SkinCells.skinOf(player));
        for (int i = 0; i < 26; i++) {
            Shard shard = SWARM.get(i * 7 % SWARM.size());
            float turn = i * 0.8f + age * 0.5f, reach = Math.min(age / 4, 1), up = (i / 26f - 0.5f) * 2.2f;
            float x = Mth.lerp(reach, 0, center.x + Mth.cos(turn) * 0.75f), z = Mth.lerp(reach, 0, center.z + Mth.sin(turn) * 0.75f);
            draw(pose, skin, light, shard.cell, x, Mth.lerp(reach, 0.3f, center.y + up), z, turn, turn);
        }
        for (int side = -1; side <= 1; side += 2) {
            SkinCells.Part arm = side < 0 ? SkinCells.Part.RIGHT_ARM : SkinCells.Part.LEFT_ARM;
            draw(pose, skin, light, SkinCells.Cell.rows(arm, 8, 12), center.x + side * 0.32f, center.y + 0.1f, center.z, 0, side * 0.4f);
        }
    }
}
