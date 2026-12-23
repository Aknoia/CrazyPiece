package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import crazypiece.fruit.mera.MeraFx;
import net.minecraft.sounds.SoundEvents;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Hiken: un pugno di fiamme che vola lungo l'asse X e scoppia sul bersaglio. Le nubi grandi sono poche di proposito: si
 * coprono quasi per intero, e raddoppiarle costa il doppio senza vedersi.
 */
final class HikenRecipe extends FxRecipe {
    private static final int IMPACT_AT = MeraFx.HIKEN.travelTicks();

    static FX create() {
        var recipe = new HikenRecipe();
        recipe.muzzle();
        recipe.fist();
        recipe.impact();
        return recipe.fx;
    }

    /** La vampata che esce dal braccio. */
    private void muzzle() {
        var cone = new Cone();
        cone.setAngle(14);
        cone.setRadius(0.6f);
        var jet = emitter("muzzle", null, flame(0.45f), cone);
        jet.transform().localRotation(new Quaternionf().rotateZ((float) Math.toRadians(-90)));
        stream(jet.config, 6, 12, 8, 14);
        jet.config.setStartSpeed(between(18, 38));
        jet.config.setStartSize(size(1.5f, 2.8f));
        flameLife(jet.config);
    }

    private void fist() {
        var travel = group("travel");

        var core = emitter("core", travel, glow(new HDRColor(1f, 0.55f, 0.15f, 1f, 1.8f)), still());
        burst(core.config, 0, 1, IMPACT_AT);
        core.config.setStartSize(size(10, 10));

        // Otto blocchi per tick: le fiamme nascono lungo tutto il tratto percorso, così la colonna è continua.
        var tongues = emitter("tongues", travel, huge(flame(0.5f)), new Box());
        tongues.transform().localPosition(new Vector3f(-4, 0, 0));
        extent(tongues.config, 9, 4.5f, 4.5f);
        tongues.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(tongues.config, IMPACT_AT, 15, 8, 16);
        tongues.config.setStartSpeed(between(0.6f, 3.2f));
        tongues.config.setStartSize(size(1.8f, 3.4f));
        flameLife(tongues.config);

        var flames = emitter("flames", travel, huge(blaze()), new Box());
        flames.transform().localPosition(new Vector3f(-4, 0, 0));
        extent(flames.config, 9, 3, 3);
        flames.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(flames.config, IMPACT_AT, 11, 11, 20);
        flames.config.setStartSpeed(between(0.6f, 3.2f));
        flames.config.setStartSize(size(4.5f, 7));
        flameLife(flames.config);

        var smoke = emitter("smoke", travel, darkSmoke(), ball(1.6f));
        smoke.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(smoke.config, IMPACT_AT, 4, 28, 46);
        smoke.config.setStartSpeed(between(0.2f, 0.8f));
        smoke.config.setStartSize(size(3.2f, 5.4f));

        var embers = emitter("embers", travel, KilaPresets.SPARKS.create(), ball(2.4f));
        embers.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(embers.config, IMPACT_AT, 20, 18, 40);
        embers.config.setStartSpeed(between(1, 6));
        embers.config.setStartSize(size(0.1f, 0.24f));

        var haze = emitter("haze", travel, KilaPresets.HEAT_HAZE.create(), ball(0.4f));
        haze.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(haze.config, IMPACT_AT, 2, 14, 20);
        haze.config.setStartSize(size(5, 8));

        light("fist_light", travel, IMPACT_AT, NumberFunction.constant(80), 34);
        sound(travel, 0, 30, SoundEvents.BLAZE_SHOOT.getLocation(), 2.5f, 0.45f);
    }

    private void impact() {
        var impact = group("impact");

        var flash = emitter("flash", impact, glow(new HDRColor(1f, 0.65f, 0.3f, 1f, 3f)), still());
        burst(flash.config, IMPACT_AT, 1, 5);
        flash.config.setStartSize(size(20, 20));
        fade(flash.config);

        var fire = emitter("blast", impact, huge(blaze()), ball(3));
        burst(fire.config, IMPACT_AT, 40, 0);
        fire.config.setStartLifetime(between(14, 32));
        fire.config.setStartSpeed(between(4, 16));
        fire.config.setStartSize(size(4, 7.2f));
        flameLife(fire.config);

        var smoke = emitter("blast_smoke", impact, darkSmoke(), ball(3.4f));
        burst(smoke.config, IMPACT_AT, 13, 0);
        smoke.config.setStartLifetime(between(40, 72));
        smoke.config.setStartSpeed(between(2, 6));
        smoke.config.setStartSize(size(5, 8.5f));

        shockwave("shockwave", impact, IMPACT_AT, 32, 13);

        var embers = emitter("blast_embers", impact, KilaPresets.SPARKS.create(), ball(1.6f));
        burst(embers.config, IMPACT_AT, 150, 0);
        embers.config.setStartLifetime(between(22, 56));
        embers.config.setStartSpeed(between(8, 30));
        embers.config.setStartSize(size(0.12f, 0.3f));
        embers.config.physics.setEnable(true);
        embers.config.physics.setHasCollision(false);
        embers.config.setGravityModifier(NumberFunction.constant(0.8f));

        scorch(impact, IMPACT_AT, 7, 80);
        flashLight(impact, IMPACT_AT, 34, 150, 46);
        shake(impact, IMPACT_AT, 2.4f, 20, 60);
        sound(impact, IMPACT_AT, 50, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 4f, 0.6f);
    }
}
