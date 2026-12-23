package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.lowdraglib2.math.GradientColor;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.fruit.suna.SunaFx;
import crazypiece.combat.Zone;

/** Gli effetti del Suna Suna no Mi: grani fini che scorrono, mai nubi gonfie. Ciò che è secco diventa chiaro e crepato. */
final class SunaRecipes extends BodyRecipe {
    private static final HDRColor SAND = new HDRColor(0.85f, 0.7f, 0.42f, 1f, 1f);
    private static final HDRColor PALE = new HDRColor(0.95f, 0.88f, 0.69f, 1f, 1f);
    private static final HDRColor HAZE = new HDRColor(0.82f, 0.68f, 0.42f, 0.45f, 1f);
    private static final HDRColor WATER = new HDRColor(0.45f, 0.75f, 1f, 1f, 1.2f);
    private static final ResourceLocation POUR = id(SoundEvents.SAND_BREAK);
    private static final ResourceLocation FALL = id(SoundEvents.SAND_FALL);
    private static final ResourceLocation WIND = id(SoundEvents.ELYTRA_FLYING);

    private SunaRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    private ParticleEmitter grains(String name, IFXObject at, HDRColor color, IShape shape, float min, float max) {
        var material = near(drawn("suna_grain"));
        material.color = color;
        var grains = emitter(name, at, material, shape);
        grains.config.setStartSize(size(min * 0.45f, max * 0.45f));
        fade(grains.config);
        return grains;
    }

    /** Un getto basso: la lama è bianca in mezzo, la sabbia salta ai lati. */
    private static FX blade(int flight, float volume) {
        var r = new SunaRecipes();
        var travel = r.group("travel");
        var core = r.grains("core", travel, PALE, ball(0.12f), 0.16f, 0.3f);
        stream(core.config, flight, 16, 5, 9);
        core.config.setSimulationSpace(ParticleConfig.Space.World);
        core.config.setStartSpeed(between(0, 0.5f));
        var spray = r.grains("spray", travel, SAND, ball(0.2f), 0.08f, 0.18f);
        stream(spray.config, flight, 22, 9, 16);
        spray.config.setSimulationSpace(ParticleConfig.Space.World);
        spray.config.setStartSpeed(between(1, 3.4f));
        weight(spray.config, 0.5f);
        var dust = r.steam("dust", travel, ball(0.2f), HAZE, 0.7f);
        stream(dust.config, flight, 2.5f, 10, 18);
        dust.config.setSimulationSpace(ParticleConfig.Space.World);
        r.sound(travel, 0, 14, POUR, volume, 0.7f);
        r.sound(travel, 0, 12, id(SoundEvents.TRIDENT_RIPTIDE_1.value()), volume * 0.4f, 1.5f);
        return r.fx;
    }

    static FX desertSpada() {
        return blade(SunaFx.DESERT_SPADA.travelTicks(), 1.4f);
    }

    static FX desertLaSpada() {
        return blade(SunaFx.DESERT_LA_SPADA.travelTicks(), 0.8f);
    }

    static FX barchan() {
        var r = new SunaRecipes();
        var front = r.at("front", null, 1.9f, -0.35f, 0);
        var sickle = r.flat(r.emitter("sickle", front, image("suna_sickle"), still()));
        burst(sickle.config, 1, 1, 7);
        sickle.config.setStartSize(size(1.7f, 1.7f));
        fade(sickle.config);
        var grains = r.grains("grains", front, SAND, ball(1), 0.06f, 0.14f);
        extent(grains.config, 0.8f, 0.15f, 2.4f);
        burst(grains.config, 1, 40, 0);
        grains.config.setStartLifetime(between(8, 14));
        forward(grains.config, 2, 6);
        r.sound(front, 0, 12, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.2f, 0.7f);
        r.sound(front, 1, 12, POUR, 1.2f, 1);
        return r.fx;
    }

    static FX dryHand() {
        var r = new SunaRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var palm = r.at("palm", null, 0.7f, -0.4f, 0.35f);
        var pull = r.grains("pull", palm, SAND, shell(0.5f), 0.04f, 0.08f);
        loop(pull.config, loop, 2.5f, 5, 7);
        pull.config.setStartSpeed(between(-1.8f, -1.2f));
        r.play(pull, 0, all);
        r.sound(palm, 0, 20, FALL, 1, 0.6f);
        r.goOut(palm, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX drain() {
        var r = new SunaRecipes();
        var travel = r.group("travel");
        var water = r.grains("water", travel, WATER, ball(0.1f), 0.07f, 0.15f);
        stream(water.config, SunaFx.DRAIN.travelTicks(), 5, 4, 7);
        water.config.setSimulationSpace(ParticleConfig.Space.World);
        water.config.setStartSpeed(between(0, 0.2f));
        r.sound(travel, 0, 6, id(SoundEvents.GENERIC_DRINK), 0.35f, 0.7f);
        return r.fx;
    }

    static FX parched() {
        var r = new SunaRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        var flakes = r.grains("flakes", body, PALE, shell(0.4f), 0.05f, 0.11f);
        extent(flakes.config, 1, 1.8f, 1);
        burst(flakes.config, 0, 9, 0);
        flakes.config.setStartLifetime(between(9, 15));
        weight(flakes.config, 0.35f);
        return r.fx;
    }

    /** Una palla di sabbia che gira nel palmo. */
    private static FX palmStorm(int windup, float radius) {
        var r = new SunaRecipes();
        int loop = 20, all = windup + loop;
        var palm = r.at("palm", null, 0.85f, -0.3f, 0.3f);
        var orbit = r.grains("orbit", palm, SAND, shell(radius), 0.05f, 0.11f);
        loop(orbit.config, loop, 5, 5, 8);
        orbit.config.velocityOverLifetime.setEnable(true);
        orbit.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 9, 0));
        r.play(orbit, 0, all);
        var gather = r.grains("gather", palm, PALE, shell(radius * 4), 0.04f, 0.08f);
        loop(gather.config, loop, 2, 7, 9);
        gather.config.setStartSpeed(between(-radius * 9, -radius * 7));
        r.play(gather, 0, all);
        r.sound(palm, 0, windup, WIND, 0.3f, 1.3f);
        r.goOut(palm, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX sablesCharge() {
        return palmStorm(30, 0.25f);
    }

    static FX sablesPesadoCharge() {
        return palmStorm(30, 0.38f);
    }

    static FX sables() {
        var r = new SunaRecipes();
        var hand = r.at("hand", null, 0.9f, -0.3f, 0.3f);
        var out = r.grains("out", hand, SAND, ball(0.2f), 0.06f, 0.13f);
        burst(out.config, 0, 30, 0);
        out.config.setStartLifetime(between(7, 12));
        forward(out.config, 6, 13);
        r.sound(hand, 0, 30, WIND, 0.9f, 0.8f);
        r.sound(hand, 0, 14, POUR, 1.5f, 0.6f);
        return r.fx;
    }

    /** Raggio 4 a terra, sale stretta e si allarga: i granelli girano, la polvere è poca. */
    private void column(int ticks, float perTick) {
        var foot = group("foot");
        for (int i = 0; i < 3; i++) {
            var ringAt = at("ring_" + i, foot, 0, 0.4f + i * 2.2f, 0);
            var spin = grains("spin_" + i, ringAt, i == 1 ? PALE : SAND, ring(1.8f + i), 0.3f, 0.65f);
            stream(spin.config, ticks, perTick, 9, 15);
            spin.config.setStartSpeed(between(0, 0.2f));
            spin.config.velocityOverLifetime.setEnable(true);
            spin.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 7 - i, 0));
            spin.config.velocityOverLifetime.setLinear(new NumberFunction3(NumberFunction.constant(0), between(1.5f, 4), NumberFunction.constant(0)));
        }
        for (int i = 0; i < 2; i++) {
            var dust = steam("dust_" + i, at("dust_at_" + i, foot, 0, 0.8f + i * 3, 0), ring(1.6f + i * 1.2f), HAZE, 2.6f + i);
            stream(dust.config, ticks, perTick * 0.1f, 14, 22);
            dust.config.velocityOverLifetime.setEnable(true);
            dust.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 5, 0));
            dust.config.velocityOverLifetime.setLinear(new NumberFunction3(NumberFunction.constant(0), between(1, 3), NumberFunction.constant(0)));
        }
    }

    static FX storm() {
        var r = new SunaRecipes();
        r.column(4, 9);
        r.sound(r.group("sound"), 0, 20, WIND, 0.7f, 0.9f);
        return r.fx;
    }

    static FX stormTrail() {
        var r = new SunaRecipes();
        r.column(4, 9);
        return r.fx;
    }

    static FX groundDeathCharge() {
        var r = new SunaRecipes();
        int windup = 40, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0.6f, -1.5f, 0);
        var creep = r.grains("creep", feet, SAND, disc(1.6f), 0.06f, 0.13f);
        loop(creep.config, loop, 3, 9, 14);
        upward(creep.config, 0.5f, 1.6f);
        r.play(creep, 0, all);
        r.sound(feet, 0, 40, FALL, 1.4f, 0.5f);
        r.goOut(feet, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Raggio 10: il secco corre verso il bordo. */
    static FX groundDeath() {
        var r = new SunaRecipes();
        var feet = r.group("feet");
        var low = r.at("low", feet, 0, 0.15f, 0);
        r.flat(r.ring("ring", low, near(wave(SAND)), 0, 9, 12));
        for (int i = 0; i < 3; i++) {
            var edge = r.grains("edge_" + i, low, i == 1 ? PALE : SAND, ring(3 + i * 3), 0.1f, 0.22f);
            burst(edge.config, i * 3, 26 + i * 12, 0);
            edge.config.setStartLifetime(between(10, 18));
            upward(edge.config, 1, 3.5f);
            weight(edge.config, 0.3f);
        }
        r.sound(feet, 0, 30, POUR, 1.8f, 0.5f);
        r.sound(feet, 0, 24, id(SoundEvents.DEEPSLATE_BREAK), 1.2f, 0.6f);
        r.shake(feet, 0, 0.5f, 12, 16);
        return r.fx;
    }

    private static FX ground(String texture, float grainsPerTick) {
        var r = new SunaRecipes();
        var low = r.at("low", r.group("ground"), 0, 0.02f, 0);
        var mark = r.flat(r.emitter("mark", low, image(texture), still()));
        burst(mark.config, 0, 1, Zone.PUFF_TICKS + 6);
        float wide = (float) Zone.DRAWN_RADIUS * 2.1f / 2.6f;
        mark.config.setStartSize(size(wide, wide));
        mark.config.colorOverLifetime.setEnable(true);
        mark.config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF)));
        var drift = r.grains("drift", low, SAND, disc((float) Zone.DRAWN_RADIUS * 0.9f), 0.05f, 0.1f);
        stream(drift.config, Zone.PUFF_TICKS, grainsPerTick, 12, 20);
        upward(drift.config, 0.1f, 0.6f);
        return r.fx;
    }

    static FX barren() {
        return ground("suna_barren", 0.8f);
    }

    static FX cracked() {
        return ground("suna_cracks", 0.3f);
    }

    static FX desertGirasoleCharge() {
        var r = new SunaRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.6f, -0.9f, 0.3f);
        var fall = r.grains("fall", hand, SAND, ball(0.12f), 0.05f, 0.11f);
        loop(fall.config, loop, 4, 8, 12);
        weight(fall.config, 0.6f);
        r.play(fall, 0, all);
        r.sound(hand, 0, 20, FALL, 1.2f, 0.7f);
        r.goOut(hand, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX quicksand() {
        var r = new SunaRecipes();
        var low = r.at("low", r.group("ground"), 0, 0.03f, 0);
        var funnel = r.flat(r.emitter("funnel", low, image("suna_funnel"), still()));
        burst(funnel.config, 0, 1, Zone.PUFF_TICKS + 5);
        float wide = (float) Zone.DRAWN_RADIUS * 2.1f / 2.6f;
        funnel.config.setStartSize(size(wide, wide));
        funnel.config.rotationOverLifetime.setEnable(true);
        funnel.config.rotationOverLifetime.setYaw(NumberFunction.constant(0));
        funnel.config.rotationOverLifetime.setRoll(curve(72, 0, 0, 1, 1));
        funnel.config.colorOverLifetime.setEnable(true);
        funnel.config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF)));
        var slide = r.grains("slide", low, PALE, ring((float) Zone.DRAWN_RADIUS * 0.9f), 0.08f, 0.16f);
        stream(slide.config, Zone.PUFF_TICKS, 3, 14, 18);
        slide.config.setStartSpeed(between(-4, -3));
        r.sound(low, 0, 20, FALL, 1.3f, 0.5f);
        return r.fx;
    }

    /** Raggio 6. */
    static FX sablesPesado() {
        var r = new SunaRecipes();
        var hit = r.group("impact");
        r.ring("ring", hit, near(wave(PALE)), 0, 11, 8);
        r.flat(r.ring("low_ring", r.at("low", hit, 0, -1.2f, 0), near(wave(SAND)), 1, 5, 10));
        var burst = r.grains("burst", hit, SAND, ball(0.5f), 0.12f, 0.28f);
        burst(burst.config, 0, 90, 0);
        burst.config.setStartLifetime(between(8, 15));
        burst.config.setStartSpeed(between(6, 20));
        var dust = r.steam("dust", hit, ball(1), HAZE, 2);
        burst(dust.config, 0, 12, 0);
        dust.config.setStartLifetime(between(14, 24));
        dust.config.setStartSpeed(between(3, 8));
        r.sound(hit, 0, 30, id(SoundEvents.GENERIC_EXPLODE.value()), 1.3f, 0.8f);
        r.sound(hit, 0, 24, POUR, 2, 0.5f);
        r.shake(hit, 0, 0.9f, 10, 16);
        return r.fx;
    }

    static FX body() {
        var r = new SunaRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        var out = r.grains("out", body, SAND, ball(0.35f), 0.07f, 0.15f);
        burst(out.config, 0, 30, 0);
        out.config.setStartLifetime(between(7, 13));
        out.config.setStartSpeed(between(1, 3.5f));
        weight(out.config, 0.5f);
        r.sound(body, 0, 10, FALL, 0.9f, 1.1f);
        return r.fx;
    }
}
