package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.lowdraglib2.math.GradientColor;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import crazypiece.fruit.numa.NumaFx;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.combat.Zone;

/** Gli effetti del Numa Numa no Mi: fango lucido e pesante, bolle lente. Tutto cola, niente schizza lontano. */
final class NumaRecipes extends BodyRecipe {
    private static final HDRColor MUD = new HDRColor(0.29f, 0.23f, 0.16f, 0.8f, 1f);
    private static final HDRColor FLASH = new HDRColor(1f, 0.8f, 0.4f, 1f, 1.6f);
    private static final ResourceLocation SQUELCH = id(SoundEvents.MUD_STEP);
    private static final ResourceLocation POUR = id(SoundEvents.HONEY_BLOCK_SLIDE);
    private static final ResourceLocation BUBBLE = id(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP);

    private NumaRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    private ParticleEmitter clods(String name, IFXObject at, IShape shape, float min, float max) {
        var clods = emitter(name, at, image("numa_mud"), shape);
        clods.config.setStartSize(size(min, max));
        return clods;
    }

    private ParticleEmitter spill(String name, IFXObject at, IShape shape, int start, int count, float speed, float min, float max) {
        var spill = clods(name, at, shape, min, max);
        burst(spill.config, start, count, 0);
        spill.config.setSimulationSpace(ParticleConfig.Space.World);
        spill.config.setStartLifetime(between(10, 17));
        spill.config.setStartSpeed(between(speed * 0.3f, speed));
        weight(spill.config, 0.9f);
        return spill;
    }

    static FX bottomlessSwampCharge() {
        var r = new NumaRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.5f, 0);
        var melt = r.clods("melt", feet, disc(0.9f), 0.2f, 0.42f);
        loop(melt.config, loop, 1.6f, 9, 14);
        upward(melt.config, 0.2f, 0.7f);
        weight(melt.config, 0.12f);
        r.play(melt, 0, all);
        r.sound(feet, 0, 30, POUR, 1.2f, 0.4f);
        r.goOut(feet, all, MUD);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX bottomlessSwamp() {
        var r = new NumaRecipes();
        var feet = r.group("feet");
        r.spill("spill", r.at("low", feet, 0, 0.3f, 0), disc(0.8f), 0, 20, 3, 0.2f, 0.45f);
        r.sound(feet, 0, 24, POUR, 1.6f, 0.5f);
        r.sound(feet, 0, 14, SQUELCH, 2, 0.5f);
        return r.fx;
    }

    static FX swamp() {
        var r = new NumaRecipes();
        var low = r.at("low", r.group("ground"), 0, 0.02f, 0);
        var swamp = r.flat(r.emitter("swamp", low, image("numa_swamp"), still()));
        burst(swamp.config, 0, 1, Zone.PUFF_TICKS + 6);
        float wide = (float) Zone.DRAWN_RADIUS * 2.25f / 2.6f;
        swamp.config.setStartSize(size(wide, wide));
        swamp.config.colorOverLifetime.setEnable(true);
        swamp.config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF)));
        var bubbles = r.clods("bubbles", low, disc((float) Zone.DRAWN_RADIUS * 0.85f), 0.2f, 0.45f);
        stream(bubbles.config, Zone.PUFF_TICKS, 0.4f, 12, 18);
        upward(bubbles.config, 0.1f, 0.4f);
        grow(bubbles.config);
        r.sound(low, 2, 10, BUBBLE, 0.9f, 0.4f);
        return r.fx;
    }

    /** Il fango risale lungo le gambe. */
    static FX sinking() {
        var r = new NumaRecipes();
        var feet = r.at("feet", null, 0, -1.4f, 0);
        var climb = r.clods("climb", feet, ring(0.4f), 0.2f, 0.38f);
        burst(climb.config, 0, 9, 0);
        climb.config.setStartLifetime(between(13, 16));
        upward(climb.config, 0.2f, 0.9f);
        r.sound(feet, 0, 10, SQUELCH, 0.8f, 0.6f);
        return r.fx;
    }

    /** Il petto si apre e tira. */
    static FX swampSwallow() {
        var r = new NumaRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var chest = r.at("chest", null, 0.35f, -0.55f, 0);
        var churn = r.clods("churn", chest, shell(0.45f), 0.18f, 0.36f);
        loop(churn.config, loop, 1.8f, 8, 12);
        churn.config.setStartSpeed(between(-0.5f, 0));
        r.play(churn, 0, all);
        r.sound(chest, 0, 24, POUR, 1, 0.5f);
        r.goOut(chest, all, MUD);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX swallow() {
        var r = new NumaRecipes();
        var chest = r.at("chest", null, 0.7f, -0.6f, 0);
        var in = r.clods("in", chest, shell(1.5f), 0.22f, 0.45f);
        burst(in.config, 0, 26, 0);
        in.config.setStartLifetime(between(6, 8));
        in.config.setStartSpeed(between(-4.4f, -3.2f));
        r.sound(chest, 0, 18, SQUELCH, 2, 0.4f);
        r.sound(chest, 3, 14, id(SoundEvents.PLAYER_BURP), 0.8f, 0.6f);
        return r.fx;
    }

    static FX spit() {
        var r = new NumaRecipes();
        var chest = r.at("chest", null, 0.7f, -0.5f, 0);
        var out = r.spill("out", chest, ball(0.35f), 0, 18, 1, 0.18f, 0.4f);
        forward(out.config, 2, 6);
        r.sound(chest, 0, 16, SQUELCH, 1.8f, 0.8f);
        return r.fx;
    }

    static FX swampStore() {
        var r = new NumaRecipes();
        var chest = r.at("chest", null, 0.35f, -0.55f, 0);
        var ripple = r.clods("ripple", chest, ring(0.28f), 0.12f, 0.24f);
        burst(ripple.config, 0, 12, 0);
        ripple.config.setStartLifetime(between(9, 14));
        ripple.config.setStartSpeed(between(0, 0.3f));
        weight(ripple.config, 0.2f);
        r.sound(chest, 0, 12, SQUELCH, 1, 0.9f);
        return r.fx;
    }

    /** Le canne girano nel fango della pancia. */
    static FX numaGatling() {
        var r = new NumaRecipes();
        int windup = 8, loop = 20, all = windup + loop;
        var belly = r.at("belly", null, 0.62f, -0.75f, 0);
        var barrels = r.emitter("barrels", belly, image("numa_gatling"), still());
        barrels.config.setLooping(true);
        stream(barrels.config, 2, 0.5f, 3, 3);
        barrels.config.setStartSpeed(NumberFunction.constant(0));
        barrels.config.setStartSize(size(0.3f, 0.3f));
        barrels.config.rotationOverLifetime.setEnable(true);
        barrels.config.rotationOverLifetime.setRoll(curve(60, 0, 0, 1, 1));
        r.play(barrels, 2, all - 2);
        var mud = r.clods("mud", r.at("around", null, 0.4f, -0.75f, 0), ring(0.3f), 0.12f, 0.26f);
        loop(mud.config, loop, 1.2f, 8, 12);
        weight(mud.config, 0.2f);
        r.play(mud, 0, all);
        r.sound(belly, 0, 8, id(SoundEvents.CROSSBOW_LOADING_START.value()), 1, 0.8f);
        r.goOut(belly, all, MUD);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX bullet() {
        var r = new NumaRecipes();
        int flight = NumaFx.BULLET.travelTicks();
        var travel = r.group("travel");
        var trace = r.emitter("trace", travel, near(sparks(FLASH)), still());
        stream(trace.config, flight, 6, 2, 3);
        trace.config.setSimulationSpace(ParticleConfig.Space.World);
        trace.config.setStartSize(size(0.1f, 0.14f));
        var muzzle = r.emitter("muzzle", r.at("belly", null, 0.8f, -0.75f, 0), near(sparks(FLASH)), ball(0.05f));
        burst(muzzle.config, 0, 3, 2);
        muzzle.config.setStartSize(size(0.25f, 0.4f));
        r.chips("chips", r.group("impact"), STONE, 0, 3, 2, 0.04f, 0.08f);
        r.sound(travel, 0, 5, id(SoundEvents.FIREWORK_ROCKET_BLAST), 0.7f, 1.3f);
        return r.fx;
    }

    static FX mudMask() {
        var r = new NumaRecipes();
        int flight = NumaFx.MUD_MASK.travelTicks();
        var travel = r.group("travel");
        var ball = r.clods("ball", travel, ball(0.12f), 0.3f, 0.45f);
        stream(ball.config, flight, 4, 5, 8);
        ball.config.setSimulationSpace(ParticleConfig.Space.World);
        ball.config.setStartSpeed(between(0, 0.2f));
        r.sound(travel, 0, 12, SQUELCH, 1.4f, 0.9f);
        r.sound(travel, 0, 12, POUR, 0.8f, 1.2f);
        return r.fx;
    }

    static FX mask() {
        var r = new NumaRecipes();
        var head = r.at("head", null, 0, 0, 0);
        var ball = r.clods("ball", head, still(), 0.52f, 0.52f);
        burst(ball.config, 0, 1, 12);
        var drip = r.clods("drip", head, shell(0.35f), 0.1f, 0.2f);
        burst(drip.config, 1, 4, 0);
        drip.config.setStartLifetime(between(8, 12));
        weight(drip.config, 0.4f);
        r.sound(head, 0, 8, BUBBLE, 0.8f, 0.6f);
        return r.fx;
    }

    static FX body() {
        var r = new NumaRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        r.spill("out", body, ball(0.35f), 0, 14, 2, 0.12f, 0.28f);
        r.sound(body, 0, 10, SQUELCH, 1, 0.7f);
        return r.fx;
    }
}
