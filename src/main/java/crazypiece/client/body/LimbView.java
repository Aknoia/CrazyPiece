package crazypiece.client.body;

import net.minecraft.client.player.AbstractClientPlayer;
import crazypiece.client.ArmLayer;
import crazypiece.fruit.bane.BaneFx;
import crazypiece.fruit.bomu.BomuFx;
import crazypiece.CrazyPiece;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import com.zigythebird.playeranimcore.api.firstPerson.FirstPersonMode;
import crazypiece.fruit.Form;
import crazypiece.fruit.Forms;
import crazypiece.fx.FxCue;
import crazypiece.fx.FxHolds;
import crazypiece.fx.FxSlot;
import crazypiece.fruit.hie.HieFx;
import net.neoforged.bus.api.IEventBus;
import crazypiece.fruit.kiro.KiroFx;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Quaternionf;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import crazypiece.fruit.supa.SupaFx;
import crazypiece.fruit.toge.TogeFx;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Gli arti che diventano altro: lame per Mr. 1, aculei per Miss Doublefinger, molle per Bellamy, e gli oggetti che compaiono solo
 * durante una mossa. Che cosa mostrare lo dicono gli effetti accesi e i gesti appena cominciati.
 */
public final class LimbView extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> implements ArmLayer {
    private static final int DARK_STEEL = 0xFF3D4652, STEEL_AIR = 0x90E4EDF6, ICE_AIR = 0xF0F6FDFF;
    private static final int GREEN = 0xFF33502A, STEM = 0xFF8BCF6B, IVORY = 0xFFF3F0DC;
    private static final int SPRING = 0xFFD98E5F, SPRING_SHADE = 0xFF5A3218, SPRING_SKIN = 0xFFF6D6B8;
    private static final int PINK = 0xFFFFB3C7, WHITE = 0xFFFFFFFF, WOOD = 0xFF8A3B57;
    private static final int GUN = 0xFF3B3530, GRIP = 0xFF6E4A2C;
    private static final ResourceLocation PLAIN = ResourceLocation.withDefaultNamespace("textures/misc/white.png");
    private static final ResourceLocation STEEL_SKIN = CrazyPiece.id("textures/entity/steel_skin.png");
    private static final int GESTURE = 14;
    /** La spada di ghiaccio cresce, taglia e si rompe: l'ultimo tick è quello in cui l'effetto la manda in schegge. */
    private static final int SABER_LASTS = 9, SABER_GROWS = 2;

    private LimbView(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers event) -> {
            for (var skin : event.getSkins()) {
                if (event.getSkin(skin) instanceof PlayerRenderer renderer) renderer.addLayer(new LimbView(renderer));
            }
        });
    }

    private static boolean held(Entity body, FxCue cue) {
        return FxHolds.shows(body, FxSlot.MOVE, cue);
    }

    private static boolean did(Entity body, FxCue cue, int lasts) {
        return Recent.age(body, cue, 0, lasts) >= 0;
    }

    private static boolean hasSpringLegs(Entity body) {
        return held(body, BaneFx.SPRING_SNIPE_CHARGE) || held(body, BaneFx.SPRING_HOPPER) || did(body, BaneFx.SPRING_SNIPE, 12);
    }

    @Override
    public void beforeBody(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model) {
        Form form = Forms.of(player);
        if (held(player, TogeFx.STINGER_HEDGEHOG)) model.setAllVisible(false);
        if (hasSpringLegs(player)) model.leftLeg.visible = model.leftPants.visible = model.rightLeg.visible = model.rightPants.visible = false;
        if (hasSpringArm(player)) model.rightArm.visible = model.rightSleeve.visible = false;
        if (form == Form.TOGE_DOPED) {
            for (ModelPart arm : new ModelPart[]{model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) arm.xScale = arm.zScale = 1.4f;
        }
        if (form == Form.KIRO_LIGHT) {
            float sway = Mth.sin(player.tickCount * 0.12f) * 0.06f;
            pose(model.rightArm, model.rightSleeve, -3.05f + sway, 0, 0.1f);
            pose(model.leftArm, model.leftSleeve, 0.15f, 0, -0.35f - sway);
            pose(model.rightLeg, model.rightPants, 0.12f + sway, 0, 0.05f);
            pose(model.leftLeg, model.leftPants, -0.18f - sway, 0, -0.05f);
        }
        if (form == Form.SUBE_SLIDE || form == Form.SUBE_COAST) {
            pose(model.rightArm, model.rightSleeve, -0.35f, 0, 1.05f);
            pose(model.leftArm, model.leftSleeve, 0.35f, 0, -1.05f);
            pose(model.rightLeg, model.rightPants, -0.45f, 0, 0.12f);
            pose(model.leftLeg, model.leftPants, 0.35f, 0, -0.12f);
        }
    }

    private static void pose(ModelPart limb, ModelPart over, float x, float y, float z) {
        limb.setRotation(x, y, z);
        over.copyFrom(limb);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing,
                       float limbSwingAmount, float partialTick, float age, float headYaw, float headPitch) {
        if (player.isInvisible()) return;
        var model = getParentModel();
        boolean arms = FirstPersonMode.isFirstPersonPass();
        saber(pose, buffers, light, player, model, partialTick);
        steel(pose, buffers, light, player, model, partialTick, arms);
        spikes(pose, buffers, light, player, model, partialTick, arms);
        springs(pose, buffers, light, player, model, partialTick, arms);
        if (!arms) umbrella(pose, buffers, light, player, model);
        if (held(player, BomuFx.BREEZE_BREATH_BOMB)) on(pose, model.rightArm, () -> revolver(new Solid(pose, buffers, light)));
        float fuse = Recent.age(player, BomuFx.ZENSHIN_KIBAKU, partialTick, 21);
        // Il corpo brilla a scatti sempre più fitti, prima dello scoppio.
        if (!arms && fuse >= 0 && Mth.sin(fuse * fuse * 0.09f) > 0) tint(pose, buffers, model, LightTexture.FULL_BRIGHT, 0xB0FFB347);
        Form form = Forms.of(player);
        if (form == Form.BOMU_FISTS) {
            int glow = (int) (70 + 50 * Mth.sin((player.tickCount + partialTick) * 0.6f)) << 24 | 0xFF8A1E;
            VertexConsumer heat = buffers.getBuffer(RenderType.entityTranslucent(PLAIN));
            for (ModelPart arm : new ModelPart[]{model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) {
                arm.render(pose, heat, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, glow);
            }
        }
        if (!arms && (form == Form.SUBE_SLIDE || form == Form.SUBE_COAST)) tint(pose, buffers, model, light, 0x40FFF1E0);
        for (ModelPart arm : new ModelPart[]{model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) arm.xScale = arm.zScale = 1;
    }

    private static void tint(PoseStack pose, MultiBufferSource buffers, PlayerModel<?> model, int light, int color) {
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityTranslucent(PLAIN)), light, OverlayTexture.NO_OVERLAY, color);
    }

    private static void on(PoseStack pose, ModelPart part, Runnable drawing) {
        pose.pushPose();
        part.translateAndRotate(pose);
        drawing.run();
        pose.popPose();
    }

    private static Vector3f px(float x, float y, float z) {
        return new Vector3f(x / 16, y / 16, z / 16);
    }

    // ---- Hie Hie

    private static void saber(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<?> model, float partialTick) {
        float age = Recent.age(player, HieFx.ICE_SABER, partialTick, SABER_LASTS);
        if (age < 0) return;
        Vector3f root = px(-1, 8, 0), tip = px(-1, 8 + 30 * Math.min(age / SABER_GROWS, 1), 0);
        BladeTrail.draw(pose, buffers, player, "saber", age, model.rightArm, root, tip, ICE_AIR);
        // Da mano destra verso sinistra: il filo sta dal lato in cui va.
        on(pose, model.rightArm, () -> new Solid(pose, buffers, LightTexture.FULL_BRIGHT, Solid.ICE).blade(root, tip, new Vector3f(1, 0, 0), 0.2f));
    }

    // ---- Supa Supa

    private static void steel(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<?> model,
                              float partialTick, boolean armsOnly) {
        boolean spider = held(player, SupaFx.SPIDER), hollow = held(player, SupaFx.SPIRAL_HOLLOW);
        boolean skates = held(player, SupaFx.ATOMIC_SPURT_CHARGE) || did(player, SupaFx.ATOMIC_SPURT, 28);
        boolean claw = did(player, SupaFx.SPAR_CLAW, GESTURE) || held(player, SupaFx.SPARKLING_DAISY_CHARGE) || did(player, SupaFx.SPARKLING_DAISY, 10);
        boolean blades = did(player, SupaFx.SPAR_BREAK, 16) || did(player, SupaFx.ATOMIC_SPAR, GESTURE);
        if (!spider && !hollow && !skates && !claw && !blades) return;
        VertexConsumer metal = buffers.getBuffer(RenderType.entityTranslucent(STEEL_SKIN));
        if (spider && !armsOnly) {
            model.renderToBuffer(pose, metal, light, OverlayTexture.NO_OVERLAY, -1);
        } else {
            // La manica della skin sta sopra il braccio: va coperta anche lei.
            for (ModelPart arm : new ModelPart[]{model.rightArm, model.rightSleeve, model.leftArm, model.leftSleeve}) arm.render(pose, metal, light, OverlayTexture.NO_OVERLAY, -1);
        }
        if (spider) {
            var plain = new Solid(pose, buffers, light);
            for (ModelPart arm : new ModelPart[]{model.rightArm, model.leftArm}) {
                float middle = arm == model.rightArm ? -1 : 1;
                on(pose, arm, () -> plain.box(DARK_STEEL, middle - 2.1f, 3.9f, -2.1f, middle + 2.1f, 4.2f, 2.1f));
            }
            return;
        }
        float swing = Math.max(Recent.age(player, SupaFx.SPAR_BREAK, partialTick, 16), Recent.age(player, SupaFx.ATOMIC_SPAR, partialTick, GESTURE));
        var solid = new Solid(pose, buffers, light, Solid.STEEL);
        float turn = (player.tickCount + partialTick) * 1.3f;
        for (int side = -1; side <= 1; side += 2) {
            int out = side;
            float middle = side < 0 ? -1 : 1;
            ModelPart arm = side < 0 ? model.rightArm : model.leftArm;
            on(pose, arm, () -> {
                if (hollow) {
                    for (int i = 0; i < 3; i++) {
                        solid.saw(i % 2 == 0 ? WHITE : 0xFFB4BEC8, WHITE, px(middle, 4.5f + i * 2, 0), new Vector3f(0, 1, 0), 0.12f, 0.36f - i * 0.03f, turn * out + i * 0.4f);
                    }
                } else if (claw) {
                    for (int i = 0; i < 4; i++) {
                        float x = middle - 1.5f + i;
                        solid.blade(px(x, 9.5f, -0.5f), px(x + (i - 1.5f) * 0.7f, 20, -2.5f), new Vector3f(0, 0, -1), 0.09f);
                    }
                } else if (blades) {
                    solid.blade(px(middle + out * 2, 1, 0), px(middle + out * 2.5f, 22, 0), new Vector3f(out, 0, 0), 0.22f);
                }
            });
            if (blades) BladeTrail.draw(pose, buffers, player, side < 0 ? "right" : "left", swing, arm, px(middle + out * 2, 1, 0), px(middle + out * 3.5f, 22, 0), STEEL_AIR);
            if (!skates || armsOnly) continue;
            on(pose, side < 0 ? model.rightLeg : model.leftLeg,
                    () -> solid.blade(px(0, 12, 4), px(0, 12.5f, -8), new Vector3f(0, 1, 0), 0.2f));
        }
    }

    // ---- Toge Toge

    private static void spikes(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<?> model,
                               float partialTick, boolean armsOnly) {
        boolean stingers = held(player, TogeFx.DOUBLE_STINGER), flail = held(player, TogeFx.STINGER_FLAIL_CHARGE) || did(player, TogeFx.STINGER_FLAIL, GESTURE);
        float fingers = grown(Recent.age(player, TogeFx.STINGER_FINGER, partialTick, 12), 12);
        float foot = grown(Recent.age(player, TogeFx.STINGER_STEP, partialTick, 12), 12);
        float crown = grown(Recent.age(player, TogeFx.SEA_URCHIN_STINGER, partialTick, 16), 16);
        boolean stilts = held(player, TogeFx.SEWING_STINGER), ball = held(player, TogeFx.STINGER_HEDGEHOG);
        if (!stingers && !flail && !stilts && !ball && fingers + foot + crown == 0) return;
        var solid = new Solid(pose, buffers, light);
        for (int side = -1; side <= 1; side += 2) {
            float middle = side < 0 ? -1 : 1;
            on(pose, side < 0 ? model.rightArm : model.leftArm, () -> {
                if (stingers) solid.spike(STEM, IVORY, px(middle, 6, 0), px(middle, 30, 0), 0.19f);
                if (fingers > 0) for (int i = 0; i < 5; i++) {
                    float x = middle - 1.6f + i * 0.8f;
                    solid.spike(STEM, IVORY, px(x, 9.5f, i % 2 - 0.5f), px(x + (i - 2) * 1.6f * fingers, 10 + 34 * fingers, 0), 0.035f);
                }
                if (flail) bristle(solid, px(middle, 8, 0), 0.2f, 0.62f, 26);
            });
            if (armsOnly) continue;
            boolean right = side < 0;
            on(pose, right ? model.rightLeg : model.leftLeg, () -> {
                if (stilts) solid.spike(STEM, IVORY, px(0, 9, 0), px(0, 34, 0), 0.13f);
                if (foot > 0 && right) for (int i = 0; i < 9; i++) {
                    float x = i % 3 - 1, z = i / 3 - 1;
                    solid.spike(STEM, IVORY, px(x * 1.3f, 11.8f, z * 1.3f), px(x * 2, 12 + 7 * foot, z * 2), 0.05f);
                }
            });
        }
        if (armsOnly) return;
        if (crown > 0) on(pose, model.head, () -> bristle(solid, px(0, -5, 0), 0.2f, 0.35f + 0.6f * crown, 34));
        if (!ball) return;
        pose.pushPose();
        pose.translate(0, 0.85f, 0);
        pose.mulPose(new Quaternionf().rotateX(-(player.tickCount + partialTick) * 0.55f));
        solid.box(GREEN, -6, -6, -6, 6, 6, 6);
        pose.mulPose(new Quaternionf().rotateY(0.78f));
        solid.box(GREEN, -6, -6, -6, 6, 6, 6);
        bristle(solid, new Vector3f(), 0.38f, 0.95f, 70);
        pose.popPose();
    }

    /** Esce in due tick e rientra in sei. */
    private static float grown(float age, float lasts) {
        return age < 0 ? 0 : Math.min(Math.min(age / 2, (lasts - age) / 6), 1);
    }

    /** Aculei tutto intorno, sparsi in modo uniforme. */
    private static void bristle(Solid solid, Vector3f center, float inner, float outer, int count) {
        for (int i = 0; i < count; i++) {
            float y = 1 - 2 * (i + 0.5f) / count, flat = Mth.sqrt(1 - y * y), turn = i * 2.39996f;
            var way = new Vector3f(Mth.cos(turn) * flat, y, Mth.sin(turn) * flat);
            solid.spike(STEM, IVORY, new Vector3f(way).mul(inner).add(center), new Vector3f(way).mul(outer).add(center), 0.055f);
        }
    }

    // ---- Bane Bane

    private static boolean hasSpringArm(Entity body) {
        return held(body, BaneFx.SPRING_DEATH_KNOCK_CHARGE) || body instanceof LivingEntity living && Forms.of(living) == Form.BANE_LOADED
                || did(body, BaneFx.SPRING_DEATH_KNOCK, 9);
    }

    private static void springs(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<?> model,
                                float partialTick, boolean armsOnly) {
        boolean legs = hasSpringLegs(player) && !armsOnly, arm = hasSpringArm(player);
        if (!legs && !arm) return;
        var solid = new Solid(pose, buffers, light);
        if (legs) {
            boolean pressed = held(player, BaneFx.SPRING_SNIPE_CHARGE);
            float length = pressed ? 7 : 14 + 2 * Mth.sin((player.tickCount + partialTick) * 1.9f);
            for (ModelPart leg : new ModelPart[]{model.rightLeg, model.leftLeg}) on(pose, leg, () -> {
                solid.coil(SPRING, SPRING_SHADE, px(0, 0, 0), px(0, length, 0), 0.13f, 5, 0.03f);
                solid.box(SPRING_SHADE, -2, length, -4, 2, length + 2.5f, 2);
            });
        }
        if (!arm) return;
        float shot = Recent.age(player, BaneFx.SPRING_DEATH_KNOCK, partialTick, 9);
        var gesture = Recent.of(player, BaneFx.SPRING_DEATH_KNOCK);
        if (shot >= 0 && gesture != null && gesture.target() != null) {
            Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            Vector3f root = px(model.rightArm.x, model.rightArm.y, model.rightArm.z);
            Vector3f tip = new Matrix4f(pose.last().pose()).invert().transformPosition(gesture.target().subtract(camera).toVector3f());
            tip = new Vector3f(root).lerp(tip, shot < 2 ? shot / 2 : Math.max(1 - (shot - 4) / 5, 0.15f));
            solid.coil(SPRING, SPRING_SHADE, root, tip, 0.15f, 9, 0.035f);
            fist(solid, tip);
            return;
        }
        on(pose, model.rightArm, () -> springArm(solid));
    }

    private static void springArm(Solid solid) {
        solid.coil(SPRING, SPRING_SHADE, px(-1, 0, 0), px(-1, 6, 0), 0.24f, 5, 0.035f);
        fist(solid, px(-1, 9, 0));
    }

    /**
     * Prima del braccio in prima persona, che Minecraft disegna senza gli strati del corpo.
     *
     * @return vero se al suo posto c'è già altro
     */
    public static boolean beforeArm(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, ModelPart arm, ModelPart sleeve) {
        arm.yScale = sleeve.yScale = 1;
        arm.xScale = arm.zScale = sleeve.xScale = sleeve.zScale = Forms.of(player) == Form.TOGE_DOPED ? 1.4f : 1;
        if (arm.x > 0 || !hasSpringArm(player)) return false;
        arm.setRotation(0, 0, 0.1f);
        on(pose, arm, () -> springArm(new Solid(pose, buffers, light)));
        return true;
    }

    private static void fist(Solid solid, Vector3f center) {
        float x = center.x * 16, y = center.y * 16, z = center.z * 16;
        solid.box(SPRING_SKIN, x - 3, y - 3, z - 3, x + 3, y + 3, z + 3);
        for (int i = -1; i <= 1; i++) solid.box(SPRING_SHADE, x - 3.1f, y + i * 1.7f - 0.15f, z - 3.1f, x + 3.1f, y + i * 1.7f + 0.15f, z - 2.9f);
    }

    // ---- oggetti che non esistono fuori dalla mossa

    private static void umbrella(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<?> model) {
        boolean open = Forms.of(player) == Form.KIRO_LIGHT, closed = did(player, KiroFx.KILO_PRESS, 30) || Forms.of(player) == Form.KIRO_HEAVY;
        if (!open && !closed) return;
        var solid = new Solid(pose, buffers, light);
        on(pose, model.rightArm, () -> {
            // Il braccio è alzato: il manico continua oltre la mano.
            pose.translate(-1 / 16f, 9 / 16f, 0);
            pose.mulPose(new Quaternionf().rotateX(Mth.PI));
            solid.box(WOOD, -0.5f, -22, -0.5f, 0.5f, 3, 0.5f);
            if (open) solid.umbrella(PINK, WHITE, px(0, -23, 0), 1.15f, 0.42f);
            else solid.spike(PINK, WHITE, px(0, -4, 0), px(0, -24, 0), 0.12f);
        });
    }

    private static void revolver(Solid solid) {
        solid.box(GRIP, -1.7f, 8.5f, -1, -0.3f, 11, 2.5f);
        solid.box(GUN, -1.9f, 10, -2.2f, -0.1f, 13, 0);
        solid.box(GUN, -1.5f, 12, -2, -0.5f, 19, -0.9f);
    }
}
