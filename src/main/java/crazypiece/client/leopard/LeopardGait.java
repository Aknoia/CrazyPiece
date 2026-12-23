package crazypiece.client.leopard;

import crazypiece.client.sculpture.Motion;
import crazypiece.client.sculpture.SculptedModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Come si muove il leopardo intero: passo, galoppo, balzo e la preda sbranata. Le sue zampe sono le braccia e le gambe del giocatore,
 * che Minecraft rimette ogni volta dove le ha un uomo: qui tornano al loro posto.
 */
public final class LeopardGait implements Motion {
    private static final float STRIDE = 0.9f;
    /** Piano ogni zampa va per conto suo, veloce vanno a coppie. */
    private static final float WALK_APART = 2.6f;
    private static final float TAKE_OFF = 4;
    private static final float MAUL = 20, TEAR = 4;

    private static final Map<LivingEntity, Float> GROUNDED = new WeakHashMap<>();
    private static final Map<LivingEntity, Integer> MAULS = new WeakHashMap<>();

    static void maul(LivingEntity who) {
        MAULS.put(who, who.tickCount);
    }

    @Override
    public void move(SculptedModel<?> body, Moment now) {
        var who = now.who();
        if (who.onGround() || who.isInWater()) GROUNDED.put(who, now.age());
        float air = Mth.clamp((now.age() - GROUNDED.getOrDefault(who, now.age())) / TAKE_OFF, 0, 1);
        Integer began = MAULS.get(who);
        float tearing = began == null ? -1 : now.age() - began;
        float maul = tearing < 0 || tearing > MAUL ? 0 : Math.min(1, Math.min(tearing, MAUL - tearing) / 3);
        float claw = Mth.sin(tearing / TEAR * Mth.PI);

        float swing = now.walk() * 0.5f, run = now.speed() * (1 - maul), apart = (1 - now.speed()) * WALK_APART;
        // Il tronco gira sui fianchi: davanti si alza nel balzo e addosso alla preda.
        body.body.resetPose();
        body.body.xRot = -0.1f * air - 0.32f * maul - 0.05f * run * (1 + Mth.sin(swing)) * (1 - air);
        body.body.y -= run * (1 - air) * (1 + Mth.cos(swing * 2)) * 0.4f;
        for (ModelPart part : new ModelPart[]{body.head, body.rightArm, body.leftArm, body.rightLeg, body.leftLeg}) follow(part, body.body);
        body.head.yRot = Mth.clamp(Mth.wrapDegrees(body.head.yRot * Mth.RAD_TO_DEG), -60, 60) * Mth.DEG_TO_RAD;
        body.head.xRot = Mth.clamp(body.head.xRot, -0.75f, 0.75f) + 0.25f * maul;
        body.head.zRot = 0.3f * maul * claw;

        leg(body, "right_arm", swing, run, air, -1.08f, -0.14f, 0.52f, maul * (-1.05f + 0.55f * claw));
        leg(body, "left_arm", swing + 0.5f + apart, run, air, -0.9f, -0.14f, 0.52f, maul * (-1.05f - 0.55f * claw));
        leg(body, "right_leg", swing + 2.6f, run, air, 0.77f, 0.35f, 0.7f, 0);
        leg(body, "left_leg", swing + 3.1f - apart, run, air, 0.6f, 0.35f, 0.7f, 0);

        turn(body, "jaw", 0.22f * air + maul * (0.45f + 0.2f * claw), 0);
        turn(body, "ear_right", 0, 0.5f * Math.max(air, maul));
        turn(body, "ear_left", 0, -0.5f * Math.max(air, maul));
    }

    /** Le zampe e la testa non pendono dal tronco nel modello: lo seguono qui. */
    private static void follow(ModelPart part, ModelPart trunk) {
        var rest = part.getInitialPose();
        var from = trunk.getInitialPose();
        float y = rest.y - from.y, z = rest.z - from.z, cos = Mth.cos(trunk.xRot), sin = Mth.sin(trunk.xRot);
        part.x = rest.x;
        part.y = trunk.y + y * cos - z * sin;
        part.z = trunk.z + y * sin + z * cos;
    }

    /** @param leap quanto si tende nel balzo la zampa, il pezzo sotto e il piede */
    private static void leg(SculptedModel<?> body, String name, float phase, float run, float air, float leap, float leapLow, float leapPaw, float strike) {
        ModelPart leg = body.bone(name), low = body.bone(name + "_low"), paw = body.bone(name + "_paw");
        // Si piega solo mentre torna avanti: è lì che il piede è alzato.
        float fold = Math.max(0, Mth.sin(phase)) * run;
        leg.xRot = Mth.lerp(air, Mth.cos(phase) * STRIDE * run, leap) + strike;
        leg.yRot = leg.zRot = 0;
        low.xRot = Mth.lerp(air, fold * 0.8f, leapLow);
        paw.xRot = Mth.lerp(air, fold * 0.5f, leapPaw) - strike * 0.3f;
    }

    private static void turn(SculptedModel<?> body, String name, float x, float y) {
        ModelPart part = body.bone(name);
        part.xRot = part.getInitialPose().xRot + x;
        part.yRot = part.getInitialPose().yRot + y;
    }
}