package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/** I pezzi degli effetti di un corpo che colpisce: aria, detriti, crepe. Chi non emette luce propria usa questi. */
abstract class BodyRecipe extends FxRecipe {
    static final HDRColor AIR = new HDRColor(1f, 0.98f, 0.94f, 0.6f, 1f);
    static final HDRColor STONE = new HDRColor(0.5f, 0.47f, 0.43f, 1f, 1f);

    static ResourceLocation id(SoundEvent sound) {
        return sound.getLocation();
    }

    /** Coi suoi colori: senza dirlo, il materiale li tingerebbe d'arancio. */
    static KilaMaterial painted(String texture) {
        var material = drawn("mark_" + texture);
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    /** Un segno sul terreno, largo {@code size} blocchi, che resta un po' e poi svanisce. */
    final void mark(String name, IFXObject parent, String texture, int at, int life, float size) {
        var mark = flat(emitter(name, parent, painted(texture), still()));
        burst(mark.config, at, 1, life);
        // Steso a terra il materiale lo disegna quasi tre volte più largo.
        mark.config.setStartSize(size(size / 2.6f, size / 2.6f));
        fade(mark.config);
    }

    /** Un'immagine girata di {@code angle} gradi, sempre di faccia. */
    final ParticleEmitter picture(String name, IFXObject parent, String texture, int at, int life, float size, float angle) {
        var picture = emitter(name, parent, near(painted(texture)), still());
        burst(picture.config, at, 1, life);
        picture.config.setStartSize(size(size, size));
        picture.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), NumberFunction.constant(angle)));
        fade(picture.config);
        return picture;
    }

    /** Linee d'aria nel verso del movimento. */
    final void rush(String name, IFXObject parent, HDRColor color, int at, int count, float radius, float min, float max) {
        var lines = emitter(name, parent, near(sparks(color)), ball(radius));
        burst(lines.config, at, count, 0);
        lines.config.setStartLifetime(between(5, 9));
        forward(lines.config, min, max);
        lines.config.setStartSize(size(0.05f, 0.1f));
        fade(lines.config);
    }

    /** Frammenti che saltano via e ricadono. */
    final void chips(String name, IFXObject parent, HDRColor color, int at, int count, float speed, float min, float max) {
        var chips = emitter(name, parent, near(sparks(color)), ball(0.25f));
        burst(chips.config, at, count, 0);
        chips.config.setSimulationSpace(ParticleConfig.Space.World);
        chips.config.setStartSpeed(between(speed * 0.4f, speed));
        chips.config.setStartLifetime(between(8, 16));
        chips.config.setStartSize(size(min, max));
        weight(chips.config, 0.8f);
        fade(chips.config);
    }

    /** Frammenti che continuano a uscire finché l'effetto è acceso. */
    final void chipping(String name, IFXObject parent, HDRColor color, IShape shape, int all, float perTick, float speed, float min, float max) {
        var chips = emitter(name, parent, near(sparks(color)), shape);
        loop(chips.config, 20, perTick, 5, 11);
        chips.config.setSimulationSpace(ParticleConfig.Space.World);
        chips.config.setStartSpeed(between(speed * 0.4f, speed));
        chips.config.setStartSize(size(min, max));
        weight(chips.config, 0.8f);
        fade(chips.config);
        play(chips, 0, all);
    }

    /** Polvere bassa intorno ai piedi, finché l'effetto è acceso. */
    final void groundDust(IFXObject parent, int all, float radius, float perTick) {
        var dust = steam("ground_dust", parent, ring(radius), DUST, 0.5f);
        toGround(dust.config, 3);
        loop(dust.config, 20, perTick, 8, 14);
        play(dust, 0, all);
    }

    /** Un colpo che spinge via: anello e aria. */
    final void thump(IFXObject at, int start, float size) {
        ring("ring", at, near(wave(AIR)), start, size, 6);
    }
}
