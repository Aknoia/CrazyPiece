package crazypiece.dev;

import crazypiece.fruit.beta.BetaFx;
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
import crazypiece.combat.Zone;

/** Gli effetti del Beta Beta no Mi: grumi e fili densi e lucidi. Il fuoco è l'unica cosa veloce. */
final class BetaRecipes extends BodyRecipe {
    private static final HDRColor FIRE = new HDRColor(1f, 0.6f, 0.2f, 1f, 1.8f);
    private static final HDRColor SOOT = new HDRColor(0.35f, 0.33f, 0.25f, 0.6f, 1f);
    private static final HDRColor HAZE = new HDRColor(0.79f, 0.81f, 0.48f, 0.35f, 1f);
    private static final ResourceLocation SLIME = id(SoundEvents.SLIME_SQUISH);
    private static final ResourceLocation STRETCH = id(SoundEvents.HONEY_BLOCK_SLIDE);

    private BetaRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    private ParticleEmitter globs(String name, IFXObject at, IShape shape, float min, float max) {
        var globs = emitter(name, at, image("beta_glob"), shape);
        globs.config.setStartSize(size(min, max));
        return globs;
    }

    private void splash(IFXObject at, int start, int count, float speed, float min, float max) {
        var splash = globs("splash", at, ball(0.3f), min, max);
        burst(splash.config, start, count, 0);
        splash.config.setSimulationSpace(ParticleConfig.Space.World);
        splash.config.setStartLifetime(between(9, 16));
        splash.config.setStartSpeed(between(speed * 0.3f, speed));
        weight(splash.config, 0.8f);
        fade(splash.config);
    }

    /** Un filo pieno fra l'origine e il bersaglio. */
    private void strand(int flight, float width, int perTick, float life) {
        var travel = group("travel");
        var strand = globs("strand", travel, ball(0.03f), width * 0.7f, width);
        stream(strand.config, flight, perTick, life, life);
        strand.config.setSimulationSpace(ParticleConfig.Space.World);
        strand.config.setStartSpeed(NumberFunction.constant(0));
    }

    static FX betaChain() {
        var r = new BetaRecipes();
        var hand = r.at("hand", null, 0.7f, -0.3f, 0.35f);
        var out = r.globs("out", hand, ball(0.1f), 0.1f, 0.2f);
        burst(out.config, 0, 10, 0);
        out.config.setStartLifetime(between(5, 9));
        forward(out.config, 5, 12);
        r.sound(hand, 0, 14, STRETCH, 1.3f, 1.2f);
        r.sound(hand, 0, 10, SLIME, 1.1f, 0.9f);
        return r.fx;
    }

    static FX strand() {
        var r = new BetaRecipes();
        r.strand(BetaFx.STRAND.travelTicks(), 0.13f, 30, 5);
        return r.fx;
    }

    static FX stuck() {
        var r = new BetaRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        var globs = r.globs("globs", body, shell(0.42f), 0.16f, 0.32f);
        extent(globs.config, 1, 1.9f, 1);
        burst(globs.config, 0, 9, 0);
        globs.config.setStartLifetime(between(11, 14));
        globs.config.setStartSpeed(NumberFunction.constant(0));
        weight(globs.config, 0.04f);
        return r.fx;
    }

    static FX puddle() {
        var r = new BetaRecipes();
        var low = r.at("low", r.group("ground"), 0, 0.02f, 0);
        var puddle = r.flat(r.emitter("puddle", low, image("beta_puddle"), still()));
        burst(puddle.config, 0, 1, Zone.PUFF_TICKS + 6);
        float wide = (float) Zone.DRAWN_RADIUS * 2.2f / 2.6f;
        puddle.config.setStartSize(size(wide, wide));
        puddle.config.colorOverLifetime.setEnable(true);
        puddle.config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF)));
        return r.fx;
    }

    /** Il filo gira sopra la testa come una mazza. */
    static FX betaMeteoraCharge() {
        var r = new BetaRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var above = r.at("above", null, 0, 1.1f, 0);
        var whirl = r.globs("whirl", above, ring(1.7f), 0.18f, 0.32f);
        loop(whirl.config, loop, 4, 8, 10);
        whirl.config.setStartSpeed(NumberFunction.constant(0));
        whirl.config.velocityOverLifetime.setEnable(true);
        whirl.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 9, 0));
        r.play(whirl, 0, all);
        r.sound(above, 0, 30, STRETCH, 1, 0.6f);
        r.goOut(above, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX betaMeteora() {
        var r = new BetaRecipes();
        var body = r.at("body", null, 0.6f, 0.4f, 0);
        r.splash(body, 0, 14, 5, 0.12f, 0.26f);
        r.sound(body, 0, 20, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.4f, 0.5f);
        r.sound(body, 0, 20, STRETCH, 1.4f, 0.8f);
        return r.fx;
    }

    static FX boulder() {
        var r = new BetaRecipes();
        int flight = BetaFx.BOULDER.travelTicks();
        var travel = r.group("travel");
        var rock = r.emitter("rock", travel, image("beta_boulder"), still());
        burst(rock.config, 0, 1, flight + 1);
        rock.config.setStartSize(size(2.1f, 2.1f));
        rock.config.rotationOverLifetime.setEnable(true);
        rock.config.rotationOverLifetime.setRoll(curve(540, 0, 0, 1, 1));
        var trail = r.globs("trail", travel, ball(0.6f), 0.15f, 0.35f);
        stream(trail.config, flight, 5, 8, 14);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        trail.config.setStartSpeed(between(0, 0.3f));
        weight(trail.config, 0.5f);
        fade(trail.config);
        r.sound(travel, 0, 24, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.2f, 0.4f);
        return r.fx;
    }

    /** Raggio 3.5. */
    static FX crash() {
        var r = new BetaRecipes();
        var hit = r.group("impact");
        r.chips("chips", hit, STONE, 0, 26, 7, 0.08f, 0.2f);
        r.splash(hit, 0, 22, 7, 0.16f, 0.38f);
        r.thump(hit, 0, 4.5f);
        r.sound(hit, 0, 24, id(SoundEvents.GENERIC_EXPLODE.value()), 0.8f, 0.7f);
        r.sound(hit, 0, 16, SLIME, 1.6f, 0.5f);
        r.shake(hit, 0, 0.8f, 9, 16);
        return r.fx;
    }

    static FX betaLauncher() {
        var r = new BetaRecipes();
        int windup = 4, loop = 20, all = windup + loop;
        var hands = r.at("hands", null, 0.7f, -0.25f, 0);
        var ooze = r.globs("ooze", hands, ball(0.22f), 0.12f, 0.24f);
        loop(ooze.config, loop, 1.6f, 5, 8);
        ooze.config.setStartSpeed(between(0, 0.4f));
        r.play(ooze, 0, all);
        r.goOut(hands, all, HAZE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX glob() {
        var r = new BetaRecipes();
        int flight = BetaFx.GLOB.travelTicks();
        var travel = r.group("travel");
        var glob = r.globs("glob", travel, still(), 0.3f, 0.3f);
        burst(glob.config, 0, 1, flight + 1);
        var tail = r.globs("tail", travel, ball(0.05f), 0.1f, 0.16f);
        stream(tail.config, flight, 2, 4, 6);
        tail.config.setSimulationSpace(ParticleConfig.Space.World);
        tail.config.setStartSpeed(NumberFunction.constant(0));
        r.sound(travel, 0, 6, SLIME, 0.5f, 1.4f);
        return r.fx;
    }

    /** Due getti sottili. */
    static FX hanamizu() {
        var r = new BetaRecipes();
        int flight = BetaFx.HANAMIZU.travelTicks();
        var travel = r.group("travel");
        for (int side = -1; side <= 1; side += 2) {
            var jet = r.globs("jet_" + side, r.at("side_" + side, travel, 0, -0.1f, side * 0.09f), ball(0.02f), 0.1f, 0.14f);
            stream(jet.config, flight, 40, 6, 7);
            jet.config.setSimulationSpace(ParticleConfig.Space.World);
            jet.config.setStartSpeed(NumberFunction.constant(0));
        }
        r.sound(travel, 0, 12, id(SoundEvents.PANDA_SNEEZE), 1.2f, 0.6f);
        r.sound(travel, 0, 10, id(SoundEvents.TRIDENT_THROW.value()), 0.6f, 1.4f);
        return r.fx;
    }

    static FX betaIgnite() {
        var r = new BetaRecipes();
        var hand = r.at("hand", null, 0.55f, -0.2f, 0.25f);
        var flame = r.emitter("flame", hand, near(sparks(FIRE)), ball(0.05f));
        stream(flame.config, 8, 4, 4, 7);
        upward(flame.config, 0.6f, 1.6f);
        flame.config.setStartSize(size(0.1f, 0.18f));
        fade(flame.config);
        var spit = r.globs("spit", r.at("mouth", null, 0.3f, -0.1f, 0), ball(0.03f), 0.08f, 0.12f);
        burst(spit.config, 4, 5, 0);
        spit.config.setStartLifetime(between(3, 5));
        forward(spit.config, 2, 4);
        r.sound(hand, 0, 8, id(SoundEvents.FLINTANDSTEEL_USE), 1.4f, 1);
        r.sound(hand, 6, 14, id(SoundEvents.FIRECHARGE_USE), 1, 1.2f);
        return r.fx;
    }

    /** Raggio 3. */
    static FX blast() {
        var r = new BetaRecipes();
        var hit = r.group("impact");
        var fire = r.steam("fire", hit, ball(0.8f), FIRE, 1.4f);
        burst(fire.config, 0, 12, 0);
        fire.config.setStartLifetime(between(5, 10));
        fire.config.setStartSpeed(between(2, 7));
        var soot = r.steam("soot", hit, ball(1), SOOT, 1.5f);
        burst(soot.config, 2, 8, 0);
        soot.config.setStartLifetime(between(14, 24));
        soot.config.setStartSpeed(between(1, 3));
        r.splash(hit, 0, 14, 8, 0.12f, 0.3f);
        r.thump(hit, 0, 3.6f);
        r.sound(hit, 0, 26, id(SoundEvents.GENERIC_EXPLODE.value()), 1.1f, 1.1f);
        r.shake(hit, 0, 0.6f, 8, 14);
        return r.fx;
    }

    static FX layerHit() {
        var r = new BetaRecipes();
        var body = r.at("body", null, 0, -0.5f, 0);
        r.splash(body, 0, 8, 3, 0.1f, 0.2f);
        r.sound(body, 0, 10, SLIME, 1, 0.7f);
        return r.fx;
    }

    static FX layerGone() {
        var r = new BetaRecipes();
        var body = r.at("body", null, 0, -0.5f, 0);
        r.splash(body, 0, 26, 5, 0.14f, 0.34f);
        r.sound(body, 0, 14, id(SoundEvents.SLIME_BLOCK_BREAK), 1.6f, 0.5f);
        return r.fx;
    }
}
