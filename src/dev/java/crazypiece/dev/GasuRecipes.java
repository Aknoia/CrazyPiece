package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import crazypiece.fruit.gasu.GasuFx;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaRamp;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.combat.Zone;

/** Gli effetti del Gasu Gasu no Mi: vapori viola che si arricciano, e quando brucia una fiamma azzurra. */
final class GasuRecipes extends BodyRecipe {
    private static final HDRColor VIOLET = new HDRColor(0.58f, 0.34f, 0.8f, 0.55f, 1f);
    private static final HDRColor PALE = new HDRColor(0.9f, 0.82f, 0.97f, 0.3f, 1f);
    private static final HDRColor FAINT = new HDRColor(0.86f, 0.9f, 0.98f, 0.16f, 1f);
    private static final HDRColor BLUE = new HDRColor(0.3f, 0.62f, 1f, 1f, 2f);
    private static final HDRColor WHITE = new HDRColor(0.85f, 0.95f, 1f, 1f, 2f);
    private static final ResourceLocation HISS = id(SoundEvents.FIRE_EXTINGUISH);
    private static final ResourceLocation BOOM = id(SoundEvents.GENERIC_EXPLODE.value());
    private static final ResourceLocation FLARE = id(SoundEvents.FIRECHARGE_USE);

    private GasuRecipes() {}

    /** Fiamma di gas: azzurra alla base, arancione dove finisce. */
    private static KilaMaterial gasFlame(float light) {
        var material = flame(light);
        colors(material, KilaRamp.Input.ALPHA, 0xFF101A5A, 0xFF1E4CD8, 0xFF4FA4FF, 0xFFFF9A3C, 0xFFFFE6B0);
        return material;
    }

    /** Il gas di una zona, disegnata di raggio 4: pochi vapori grandi, perché le nubi trasparenti pesano molto. */
    private void hanging(HDRColor color, HDRColor edge, int count, float size) {
        var center = group("center");
        var body = steam("body", center, ball((float) Zone.DRAWN_RADIUS * 0.7f), color, size);
        stream(body.config, Zone.PUFF_TICKS, (float) count / Zone.PUFF_TICKS, 34, 46);
        body.config.setStartSpeed(between(0.05f, 0.25f));
        var curls = steam("curls", center, shell((float) Zone.DRAWN_RADIUS * 0.85f), edge, size * 0.5f);
        stream(curls.config, Zone.PUFF_TICKS, count * 0.6f / Zone.PUFF_TICKS, 24, 34);
        curls.config.setStartSpeed(between(0.1f, 0.4f));
        rising(curls.config);
    }

    static FX poisonCloud() {
        var r = new GasuRecipes();
        r.hanging(VIOLET, PALE, 24, 3);
        r.sound(r.group("hiss"), 0, 20, HISS, 0.12f, 0.5f);
        return r.fx;
    }

    /** Si vede appena: chi non guarda bene ci cammina dentro. */
    static FX gasCloud() {
        var r = new GasuRecipes();
        r.hanging(FAINT, FAINT, 9, 2.8f);
        var glints = r.emitter("glints", r.group("glint"), sparks(BLUE), ball(3));
        stream(glints.config, Zone.PUFF_TICKS, 0.8f, 5, 10);
        glints.config.setStartSize(size(0.04f, 0.08f));
        return r.fx;
    }

    static FX gasRobe() {
        var r = new GasuRecipes();
        var hands = r.at("hands", null, 0.8f, -0.4f, 0);
        var out = r.steam("out", hands, ball(0.4f), VIOLET, 0.9f);
        burst(out.config, 0, 10, 0);
        out.config.setStartLifetime(between(12, 20));
        forward(out.config, 3, 7);
        r.sound(hands, 0, 24, HISS, 0.8f, 0.6f);
        r.sound(hands, 0, 20, id(SoundEvents.PLAYER_BREATH), 1, 0.6f);
        return r.fx;
    }

    /** Raggio 3: lampo azzurro, fiamme che si gonfiano, poi fumo. */
    static FX gasBlast() {
        var r = new GasuRecipes();
        var at = r.group("impact");
        r.pop("flash", at, glow(BLUE), 0, 3, 1.8f);
        var core = r.emitter("core", at, gasFlame(0.25f), ball(1.3f));
        burst(core.config, 0, 20, 0);
        core.config.setStartLifetime(between(10, 18));
        core.config.setStartSpeed(between(1, 5));
        core.config.setStartSize(size(1.8f, 3.2f));
        flameLife(core.config);
        var smoke = r.steam("smoke", at, shell(1.6f), new HDRColor(0.3f, 0.26f, 0.36f, 0.5f, 1f), 1.7f);
        burst(smoke.config, 6, 7, 0);
        smoke.config.setStartLifetime(between(18, 30));
        rising(smoke.config);
        r.ring("ring", at, wave(BLUE), 0, 6.5f, 7);
        r.streaks("sparks", at, sparks(BLUE), ball(0.4f), 0, 16, 2, 5, 14, 0.06f, 0.14f);
        r.colorLight("light", at, BLUE, 14, curve(18, 0, 1, 1, 0), 12);
        r.sound(at, 0, 36, BOOM, 1.6f, 1.1f);
        r.sound(at, 0, 20, FLARE, 1.3f, 0.7f);
        r.shake(at, 0, 0.7f, 8, 14);
        return r.fx;
    }

    /** Le nacchere battono, scatta la scintilla. */
    static FX gastanet() {
        var r = new GasuRecipes();
        var hands = r.at("hands", null, 0.8f, -0.25f, 0);
        var puff = r.steam("puff", hands, ball(0.15f), PALE, 0.35f);
        burst(puff.config, 0, 5, 10);
        forward(puff.config, 1, 3);
        r.pop("spark", hands, near(glow(BLUE)), 3, 4, 0.7f);
        r.streaks("sparks", hands, near(sparks(WHITE)), ball(0.05f), 3, 8, 1, 2, 5, 0.03f, 0.06f);
        r.sound(hands, 0, 6, id(SoundEvents.NOTE_BLOCK_HAT.value()), 1.6f, 1.4f);
        r.sound(hands, 3, 8, id(SoundEvents.FLINTANDSTEEL_USE), 1.4f, 1);
        return r.fx;
    }

    /** L'aria corre via dal bordo e i suoni si spengono: si vede quello che manca. */
    static FX karakuni() {
        var r = new GasuRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.7f, 0);
        var edge = r.steam("edge", body, shell(8), PALE, 1.6f);
        loop(edge.config, loop, 1.1f, 14, 22);
        edge.config.setStartSpeed(between(-1.4f, -0.6f));
        r.play(edge, 0, all);
        var drawn = r.emitter("drawn", body, sparks(new HDRColor(0.92f, 0.9f, 1f, 0.7f, 1.2f)), shell(6.5f));
        loop(drawn.config, loop, 3, 12, 16);
        drawn.config.setStartSpeed(between(-7, -5));
        drawn.config.setStartSize(size(0.03f, 0.07f));
        r.play(drawn, 0, all);
        for (int i = 0; i < 2; i++) {
            var pulse = r.ring("pulse_" + i, body, wave(PALE), 0, 15, 18);
            pulse.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 1, 1, 0.1f)));
            r.play(pulse, windup + i * 10, 2);
        }
        r.sound(body, 0, 25, id(SoundEvents.PLAYER_BREATH), 1.4f, 0.5f);
        r.sound(body, windup, 20, id(SoundEvents.ELYTRA_FLYING), 0.25f, 0.5f);
        r.goOut(body, all, PALE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX miokGasCharge() {
        var r = new GasuRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0.4f, -0.5f, 0);
        var spread = r.steam("spread", body, ball(0.5f), FAINT, 1.1f);
        loop(spread.config, loop, 1.2f, 12, 22);
        forward(spread.config, 1.5f, 4);
        r.play(spread, 0, all);
        r.sound(body, 0, 30, HISS, 0.5f, 0.45f);
        r.goOut(body, all, PALE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il fiammifero acceso fra le dita. */
    static FX miokGas() {
        var r = new GasuRecipes();
        var hand = r.at("hand", null, 0.7f, -0.15f, 0.3f);
        var match = r.emitter("match", hand, smallFlame(), ball(0.02f));
        stream(match.config, 26, 1, 4, 7);
        match.config.setStartSize(size(0.1f, 0.18f));
        flameLife(match.config);
        rising(match.config);
        r.sound(hand, 0, 10, id(SoundEvents.FLINTANDSTEEL_USE), 1.4f, 1.5f);
        r.sound(hand, 26, 8, FLARE, 0.8f, 1.6f);
        return r.fx;
    }

    /** La lama è una fiamma sola, stretta e lunga, dalla mano destra. */
    static FX blueSword() {
        var r = new GasuRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.65f, -0.55f, 0.42f);
        var blade = r.emitter("blade", hand, near(gasFlame(0.55f)), ball(0.03f));
        loop(blade.config, loop, 5, 5, 7);
        forward(blade.config, 5, 6);
        blade.config.setStartSize(size(0.16f, 0.26f));
        flameLife(blade.config);
        r.play(blade, 0, all);
        var core = r.emitter("core", hand, near(sparks(WHITE)), ball(0.02f));
        loop(core.config, loop, 4, 4, 5);
        forward(core.config, 5, 6);
        core.config.setStartSize(size(0.05f, 0.08f));
        r.play(core, 0, all);
        r.sound(hand, windup, 20, id(SoundEvents.FIRE_AMBIENT), 0.5f, 1.8f);
        r.goOut(hand, all, PALE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX blueSwordOn() {
        var r = new GasuRecipes();
        var hand = r.at("hand", null, 0.8f, -0.4f, 0.4f);
        r.pop("flash", hand, near(glow(BLUE)), 2, 6, 1);
        r.streaks("sparks", hand, near(sparks(BLUE)), ball(0.1f), 2, 10, 1, 2, 5, 0.03f, 0.07f);
        r.sound(hand, 0, 8, id(SoundEvents.FLINTANDSTEEL_USE), 1.4f, 1.2f);
        r.sound(hand, 2, 16, FLARE, 0.9f, 1.5f);
        return r.fx;
    }

    static FX gastilleCharge() {
        var r = new GasuRecipes();
        int windup = 24, loop = 20, all = windup + loop;
        var mouth = r.at("mouth", null, 0.55f, -0.2f, 0);
        var gather = r.steam("gather", mouth, shell(1.1f), VIOLET, 0.25f);
        loop(gather.config, loop, 1.6f, 7, 9);
        gather.config.setStartSpeed(between(-2.6f, -2));
        r.play(gather, 0, all);
        r.pop("ready", mouth, near(glow(BLUE)), windup - 2, 8, 0.8f);
        r.sound(mouth, 0, 24, id(SoundEvents.PLAYER_BREATH), 1.3f, 0.7f);
        r.sound(mouth, windup - 2, 10, HISS, 0.6f, 1.6f);
        r.goOut(mouth, all, PALE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX gastille() {
        var r = new GasuRecipes();
        int flight = GasuFx.GASTILLE.travelTicks();
        var travel = r.group("travel");
        var beam = r.emitter("beam", travel, gasFlame(0.35f), ball(0.12f));
        stream(beam.config, flight, 24, 8, 12);
        beam.config.setSimulationSpace(ParticleConfig.Space.World);
        beam.config.setStartSize(size(1, 1.6f));
        flameLife(beam.config);
        var trail = r.steam("trail", travel, ball(0.2f), VIOLET, 0.8f);
        stream(trail.config, flight, 5, 14, 22);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        r.pop("head", travel, glow(BLUE), 0, flight, 0.9f);
        var mouth = r.at("mouth", null, 0.6f, -0.2f, 0);
        r.across(r.ring("muzzle", mouth, near(wave(BLUE)), 0, 1.6f, 6));
        r.sound(mouth, 0, 24, FLARE, 1.6f, 0.8f);
        r.sound(mouth, 0, 24, HISS, 0.8f, 0.9f);
        r.shake(mouth, 0, 0.25f, 4, 6);
        return r.fx;
    }

    static FX body() {
        var r = new GasuRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        var part = r.steam("part", body, ball(0.35f), VIOLET, 0.7f);
        burst(part.config, 0, 7, 0);
        part.config.setStartLifetime(between(8, 14));
        part.config.setStartSpeed(between(0.8f, 2));
        r.sound(body, 0, 10, HISS, 0.3f, 1.4f);
        return r.fx;
    }
}
