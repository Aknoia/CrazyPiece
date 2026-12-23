package crazypiece.client.gomu;

import crazypiece.fruit.gomu.GomuFx;
import crazypiece.fx.FxAnchor;
import crazypiece.fx.FxBurst;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Un arto di gomma mentre va e torna. Lo fa partire lo stesso pacchetto dell'effetto: il nome dice quale arto e quanto dura, il
 * bersaglio dove arriva.
 */
record Stretch(Shape shape, Vec3 target, int startedAt) {
    enum Limb { RIGHT_ARM, LEFT_ARM, BOTH_ARMS, RIGHT_LEG }

    /**
     * @param out   tick per arrivare
     * @param stay  tick fermo sul bersaglio
     * @param back  tick per tornare
     * @param width quanto è largo il pugno, 1 è normale
     */
    private record Shape(Limb limb, int out, int stay, int back, float width) {}

    private static final Map<ResourceLocation, Shape> SHAPES = Map.of(
            GomuFx.PISTOL.id(), new Shape(Limb.RIGHT_ARM, 3, 1, 5, 1),
            GomuFx.JET_PISTOL.id(), new Shape(Limb.RIGHT_ARM, 1, 2, 3, 1),
            GomuFx.GATLING_FIST.id(), new Shape(Limb.RIGHT_ARM, 1, 1, 2, 1),
            GomuFx.GATLING_FIST_LEFT.id(), new Shape(Limb.LEFT_ARM, 1, 1, 2, 1),
            GomuFx.BAZOOKA.id(), new Shape(Limb.BOTH_ARMS, 2, 2, 5, 1.15f),
            GomuFx.MUCHI.id(), new Shape(Limb.RIGHT_LEG, 1, 5, 2, 1),
            GomuFx.ROCKET.id(), new Shape(Limb.RIGHT_ARM, 3, 24, 3, 1),
            GomuFx.GIGANT_PISTOL.id(), new Shape(Limb.RIGHT_ARM, 5, 4, 5, 9),
            GomuFx.KONG_GUN.id(), new Shape(Limb.RIGHT_ARM, 2, 3, 5, 2.4f));

    /** La frusta passa da questo angolo a destra allo stesso a sinistra. */
    private static final float SWEEP = 85;
    private static final double ARRIVED = 2.2;
    private static final Map<Entity, Stretch> NOW = new WeakHashMap<>();

    static void start(FxBurst burst) {
        Shape shape = SHAPES.get(burst.cue());
        var level = Minecraft.getInstance().level;
        if (shape == null || level == null || burst.target().isEmpty() || !(burst.anchor() instanceof FxAnchor.Body body)) return;
        Entity entity = level.getEntity(body.entityId());
        if (entity == null) return;
        var width = new Shape(shape.limb, shape.out, shape.stay, shape.back, Math.max(1, shape.width * burst.power()));
        NOW.put(entity, new Stretch(width, burst.target().get(), entity.tickCount));
    }

    static @Nullable Stretch of(Entity body) {
        return NOW.get(body);
    }

    Limb limb() {
        return shape.limb;
    }

    float width() {
        return shape.width;
    }

    /** Quanta strada ha fatto, da 0 a 1; meno di zero quando è finito. */
    float reach(Entity body, float partialTick) {
        float age = body.tickCount - startedAt + partialTick;
        if (age < shape.out) return Mth.clamp(age / shape.out, 0.15f, 1);
        boolean arrived = shape.stay > 20 && body.position().distanceTo(target) < ARRIVED;
        if (age < shape.out + shape.stay && !arrived) return 1;
        float back = arrived ? 1 : (age - shape.out - shape.stay) / shape.back;
        if (back >= 1) {
            NOW.remove(body, this);
            return -1;
        }
        // Torna di scatto, come un elastico.
        return 1 - back * back;
    }

    /** Dove sta la punta. La gamba gira intorno al corpo, le braccia vanno dritte. */
    Vec3 tip(Entity body, float partialTick) {
        if (shape.limb != Limb.RIGHT_LEG) return target;
        float turned = Mth.clamp((body.tickCount - startedAt + partialTick - shape.out) / shape.stay, 0, 1);
        Vec3 hip = body.getPosition(partialTick).add(0, target.y - body.getY(), 0);
        float angle = Mth.lerp(turned, -SWEEP, SWEEP) * Mth.DEG_TO_RAD;
        return hip.add(target.subtract(hip).yRot(angle));
    }
}
