package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.sounds.SoundEvents;
import org.joml.Vector3f;

/** La carica di Hiken: le fiamme si raccolgono sul pugno destro e ci restano finché non parte il colpo. */
final class ChargeRecipe extends FxRecipe {
    private static final int WINDUP = 20;
    private static final int LOOP = 20;
    private static final int RELEASE_AT = WINDUP + LOOP;
    private static final int RELEASE = 12;
    /** Il pugno teso in avanti, rispetto agli occhi: X avanti, Y su, Z a destra. */
    private static final Vector3f FIST = new Vector3f(0.75f, -0.42f, 0.36f);

    static FX create() {
        var recipe = new ChargeRecipe();
        recipe.fist();
        recipe.holdSections(WINDUP, LOOP);
        return recipe.fx;
    }

    private void fist() {
        var fist = group("fist");
        fist.transform().localPosition(new Vector3f(FIST));

        var kindle = emitter("kindle", fist, smallFlame(), ball(0.1f));
        loop(kindle.config, LOOP, 1.6f, 5, 9);
        kindle.config.setStartSpeed(between(0.1f, 0.5f));
        kindle.config.setStartSize(size(0.2f, 0.34f));
        flameLife(kindle.config);
        rising(kindle.config);
        play(kindle, 0, RELEASE_AT);

        var blaze = emitter("blaze", fist, smallFlame(), ball(0.18f));
        loop(blaze.config, LOOP, 1.1f, 7, 12);
        blaze.config.setStartSpeed(between(0.3f, 1f));
        blaze.config.setStartSize(size(0.24f, 0.4f));
        flameLife(blaze.config);
        rising(blaze.config);
        play(blaze, WINDUP, LOOP);

        // Velocità negativa: nascono lontano e corrono verso il pugno.
        var gather = emitter("gather", fist, near(KilaPresets.SPARKS.create()), shell(1.3f));
        loop(gather.config, LOOP, 5, 9, 12);
        gather.config.setStartSpeed(between(-2.6f, -2f));
        gather.config.setStartSize(size(0.025f, 0.05f));
        play(gather, 0, WINDUP);

        var ready = emitter("ready", fist, near(glow(new HDRColor(1f, 0.6f, 0.2f, 1f, 3f))), still());
        burst(ready.config, 0, 1, 5);
        ready.config.setStartSize(size(0.9f, 0.9f));
        fade(ready.config);
        play(ready, WINDUP - 2, 2);

        var embers = emitter("embers", fist, near(KilaPresets.SPARKS.create()), ball(0.2f));
        loop(embers.config, LOOP, 1.5f, 10, 22);
        embers.config.setSimulationSpace(ParticleConfig.Space.World);
        embers.config.setStartSpeed(between(0.6f, 1.8f));
        embers.config.setStartSize(size(0.025f, 0.05f));
        rising(embers.config);
        play(embers, WINDUP, LOOP);

        var puff = emitter("puff", fist, smallFlame(), ball(0.2f));
        burst(puff.config, 0, 8, 0);
        puff.config.setStartLifetime(between(6, 11));
        puff.config.setStartSpeed(between(0.8f, 2f));
        puff.config.setStartSize(size(0.3f, 0.6f));
        flameLife(puff.config);
        play(puff, RELEASE_AT, RELEASE);

        var light = light("fist_light", fist, 40, NumberFunction.constant(12), 9);
        light.config.setLooping(true);
        play(light, 0, RELEASE_AT);

        sound(fist, 0, RELEASE_AT, SoundEvents.FIRE_AMBIENT.getLocation(), 1.2f, 1.2f);
        sound(fist, WINDUP - 2, 2, SoundEvents.FIRECHARGE_USE.getLocation(), 0.5f, 1.4f);
    }
}
