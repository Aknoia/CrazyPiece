package crazypiece.dev;

import org.joml.Vector2i;
import crazypiece.fruit.bomu.BomuFx;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Bomu Bomu no Mi: puntini piccoli, scoppi grandi, gialli e a punte. Nessuna fiamma resta accesa. */
final class BomuRecipes extends BodyRecipe {
    private static final HDRColor YELLOW = new HDRColor(0.95f, 0.88f, 0.36f, 1f, 1.8f);
    private static final HDRColor ORANGE = new HDRColor(1f, 0.48f, 0.1f, 1f, 1.8f);
    private static final HDRColor SOOT = new HDRColor(0.23f, 0.21f, 0.19f, 0.8f, 1f);
    private static final HDRColor BREATH = new HDRColor(0.95f, 0.95f, 0.9f, 0.3f, 1f);
    private static final ResourceLocation BOOM = id(SoundEvents.GENERIC_EXPLODE.value());
    private static final ResourceLocation FUSE = id(SoundEvents.TNT_PRIMED);
    private static final ResourceLocation SWEEP = id(SoundEvents.PLAYER_ATTACK_SWEEP);

    private BomuRecipes() {}

    /** Uno scoppio disegnato, sedici fotogrammi in fila, con altri più piccoli intorno. {@code radius} in blocchi. */
    private void boom(IFXObject at, int start, float radius, int clouds) {
        int life = Math.round(9 + radius * 1.6f);
        cloud("boom", at, still(), start, 1, life, radius * 2, radius * 2);
        cloud("pops", at, shell(radius * 0.55f), start + 2, Math.max(clouds / 3, 2), life - 3, radius * 0.6f, radius * 1.05f);
        var smoke = steam("smoke", at, shell(radius * 0.4f), SOOT, radius * 0.45f);
        burst(smoke.config, start + life / 2, clouds * 2 / 3, 0);
        smoke.config.setStartLifetime(between(14, 26));
        smoke.config.setStartSpeed(between(radius * 0.4f, radius * 1.2f));
        rising(smoke.config);
        ring("ring", at, wave(YELLOW), start, radius * 1.9f, 6);
        streaks("sparks", at, sparks(ORANGE), ball(0.2f), start, 14, 2, radius * 2, radius * 5, 0.06f, 0.14f);
        flashLight(at, start, 7, 16, radius * 3);
    }

    private void cloud(String name, IFXObject at, IShape shape, int start, int count, int life, float min, float max) {
        var material = drawn("bomu_blast");
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        clearOfCamera(material);
        var cloud = emitter(name, at, material, shape);
        burst(cloud.config, start, count, life);
        cloud.config.setStartSize(size(min, max));
        cloud.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(-25, 25)));
        cloud.config.uvAnimation.setEnable(true);
        cloud.config.uvAnimation.setTiles(new Vector2i(4, 4));
        cloud.config.uvAnimation.setFrameOverTime(curve(15.9f, 0, 0, 1, 1));
    }

    /** Le mani cariche: scintille di miccia, finché dura. */
    static FX blastFists() {
        var r = new BomuRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0.15f, -0.75f, 0);
        for (int side = -1; side <= 1; side += 2) {
            r.chipping("fuse_" + side, r.at("hand_" + side, body, 0, 0, side * 0.42f), ORANGE, ball(0.12f), all, 0.45f, 1.2f, 0.04f, 0.08f);
        }
        r.sound(body, windup, 18, FUSE, 0.25f, 1.7f);
        r.goOut(body, all, SOOT);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** I pugni si battono e si accendono. */
    static FX blastFistsOn() {
        var r = new BomuRecipes();
        var hands = r.at("hands", null, 0.6f, 1.15f, 0);
        r.boom(hands, 4, 0.6f, 6);
        r.sound(hands, 0, 14, FUSE, 1.2f, 1.2f);
        r.sound(hands, 4, 20, BOOM, 0.8f, 1.9f);
        r.shake(hands, 4, 0.2f, 4, 5);
        return r.fx;
    }
    static FX blast() {
        var r = new BomuRecipes();
        var hit = r.group("impact");
        r.boom(hit, 0, 3, 9);
        r.sound(hit, 0, 30, BOOM, 1.4f, 1.3f);
        r.shake(hit, 0, 0.5f, 6, 12);
        return r.fx;
    }

    /** Dito al naso e schiocco: vola un puntino che quasi non si vede. */
    static FX noseFancyCannon() {
        var r = new BomuRecipes();
        r.pellet(BomuFx.NOSE_FANCY_CANNON.travelTicks(), 0.09f, 1);
        return r.fx;
    }

    static FX noseFancyDouble() {
        var r = new BomuRecipes();
        r.pellet(BomuFx.NOSE_FANCY_DOUBLE.travelTicks(), 0.12f, 0.8f);
        return r.fx;
    }

    private void pellet(int flight, float size, float pitch) {
        var hand = at("hand", null, 0.7f, -0.15f, 0);
        ring("flick", hand, near(wave(AIR)), 0, 0.5f, 4);
        var travel = group("travel");
        var pellet = emitter("pellet", travel, near(glow(YELLOW)), still());
        burst(pellet.config, 0, 1, flight);
        pellet.config.setStartSize(size(size, size));
        sound(hand, 0, 8, id(SoundEvents.CHICKEN_EGG), 1, 1.7f * pitch);
        sound(hand, 0, 8, SWEEP, 0.4f, 1.9f * pitch);
    }

    /** Il calcio e lo scoppio sono la stessa cosa: poco raggio, tanta aria. */
    static FX kickyBomb() {
        var r = new BomuRecipes();
        var hit = r.group("impact");
        r.boom(hit, 2, 1.3f, 5);
        r.across(r.ring("air", hit, near(wave(AIR)), 2, 4.5f, 7));
        r.rush("rush", hit, YELLOW, 2, 12, 0.3f, 10, 20);
        r.sound(hit, 0, 8, SWEEP, 1, 0.8f);
        r.sound(hit, 2, 24, BOOM, 1.2f, 1.7f);
        r.shake(hit, 2, 0.6f, 6, 8);
        return r.fx;
    }

    /** Il respiro entra nel tamburo, poi la mano resta ferma a mirare. */
    static FX breezeBreathBomb() {
        var r = new BomuRecipes();
        int windup = 10, loop = 20, all = windup + loop;
        var mouth = r.at("mouth", null, 0.45f, -0.2f, 0);
        var breath = r.steam("breath", mouth, ball(0.05f), BREATH, 0.22f);
        stream(breath.config, windup, 1, 5, 8);
        forward(breath.config, 1.5f, 2.5f);
        r.play(breath, 0, windup);
        r.sound(mouth, 0, 12, id(SoundEvents.PLAYER_BREATH), 1, 1.3f);
        r.sound(mouth, 8, 8, id(SoundEvents.CROSSBOW_LOADING_END.value()), 1, 1.5f);
        r.goOut(mouth, all, BREATH);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Un colpo che nessuno vede: solo l'aria che trema. */
    static FX breathShot() {
        var r = new BomuRecipes();
        int flight = BomuFx.BREATH_SHOT.travelTicks();
        var hand = r.at("hand", null, 0.9f, -0.2f, 0.3f);
        r.ring("muzzle", hand, near(wave(AIR)), 0, 0.3f, 4);
        var travel = r.group("travel");
        var tremble = r.emitter("tremble", travel, near(wave(new HDRColor(1f, 1f, 1f, 0.22f, 1f))), still());
        stream(tremble.config, flight, 3, 4, 6);
        tremble.config.setSimulationSpace(ParticleConfig.Space.World);
        tremble.config.setStartSize(size(0.4f, 0.6f));
        fade(tremble.config);
        r.sound(hand, 0, 10, id(SoundEvents.FIREWORK_ROCKET_LAUNCH), 0.7f, 1.8f);
        return r.fx;
    }

    /** L'abbraccio: la miccia che sfrigola e accelera. */
    static FX zenshinKibaku() {
        var r = new BomuRecipes();
        var body = r.at("body", null, 0.3f, -0.6f, 0);
        for (int i = 0; i < 5; i++) {
            int at = new int[]{0, 7, 12, 16, 19}[i];
            r.pop("glow_" + i, body, near(glow(ORANGE)), at, 3, 1 + i * 0.3f);
            r.sound(body, at, 6, id(SoundEvents.NOTE_BLOCK_HAT.value()), 1.2f, 0.8f + i * 0.25f);
        }
        var smoke = r.steam("smoke", body, shell(0.5f), SOOT, 0.3f);
        stream(smoke.config, 20, 0.6f, 8, 12);
        r.sound(body, 0, 22, FUSE, 1.3f, 1.3f);
        return r.fx;
    }

    static FX zenshinBlast() {
        var r = new BomuRecipes();
        var body = r.at("body", null, 0, 1.2f, 0);
        r.boom(body, 0, 6, 16);
        var ground = r.at("ground", null, 0, 0.08f, 0);
        r.flat(r.ring("ground_ring", ground, wave(ORANGE), 0, 13, 9));
        r.mark("crack", ground, "crack", 0, 60, 6);
        r.dust("dust", ground, 1, 16, 2.4f);
        r.sound(body, 0, 40, BOOM, 2.4f, 0.8f);
        r.shake(body, 0, 1.2f, 12, 20);
        return r.fx;
    }

    /** La pancia si gonfia, scoppio sordo, fumo dalla bocca. */
    static FX swallowBlast() {
        var r = new BomuRecipes();
        var gulp = r.steam("gulp", r.group("impact"), ball(0.2f), SOOT, 0.3f);
        burst(gulp.config, 0, 4, 8);
        var belly = r.at("belly", null, 0.1f, -0.8f, 0);
        r.pop("glow", belly, near(glow(ORANGE)), 8, 5, 1.1f);
        r.ring("ring", belly, near(wave(AIR)), 8, 1.8f, 6);
        var mouth = r.at("mouth", null, 0.4f, -0.15f, 0);
        var smoke = r.steam("smoke", mouth, ball(0.08f), SOOT, 0.35f);
        delay(smoke.config, 12);
        stream(smoke.config, 14, 0.8f, 12, 20);
        rising(smoke.config);
        r.sound(mouth, 0, 8, id(SoundEvents.GENERIC_DRINK), 1.2f, 0.7f);
        r.sound(belly, 8, 24, BOOM, 0.6f, 0.5f);
        r.sound(mouth, 14, 14, id(SoundEvents.PLAYER_BURP), 1, 0.7f);
        return r.fx;
    }
}
