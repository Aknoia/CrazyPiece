package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.GradientColor;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.fx.timeline.AudioClip;
import com.lowdragmc.photon.client.fx.timeline.Clip;
import com.lowdragmc.photon.client.fx.timeline.Signal;
import com.lowdragmc.photon.client.fx.timeline.SignalTrack;
import com.lowdragmc.photon.client.fx.timeline.TimelineSection;
import com.lowdragmc.photon.client.gameobject.EmptyFXObject;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.EmissionSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.MaterialSetting;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaDriver;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaRamp;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaTexture;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.BlendMode;
import com.lowdragmc.photon.client.gameobject.emitter.data.ValueSpace;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.RandomConstant;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.HDRConstantColor;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.curve.Curve;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.curve.ECBCurves;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Circle;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Sphere;
import com.lowdragmc.photon.client.gameobject.emitter.particle.FacingMode;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import com.lowdragmc.photon.client.gameobject.light.LightObject;
import com.lowdragmc.photon.gui.editor.view.timeline.PhotonTrackTypes;
import crazypiece.CrazyPiece;
import crazypiece.client.fx.CameraShake;
import crazypiece.fx.FxPhase;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import org.joml.Vector3f;

/** I pezzi con cui sono fatte le ricette degli effetti. */
abstract class FxRecipe {
    static final HDRColor DUST = new HDRColor(0.72f, 0.66f, 0.58f, 0.5f, 1f);
    final FX fx = new FX();
    private final String boltTexture;

    FxRecipe() {
        this("");
    }

    /** @param boltTexture l'immagine dei fulmini di questa famiglia: quattro, in due righe da due */
    FxRecipe(String boltTexture) {
        this.boltTexture = boltTexture;
    }

    IFXObject group(String name) {
        return add(new EmptyFXObject(), name, null);
    }

    ParticleEmitter emitter(String name, IFXObject parent, KilaMaterial material, IShape shape) {
        var emitter = add(new ParticleEmitter(), name, parent);
        var config = emitter.config;
        config.setLooping(false);
        config.shape.setShape(shape);
        config.renderer.getMaterials().clear();
        config.renderer.getMaterials().add(new MaterialSetting(material));
        config.renderer.setMaxParticleSize(30);
        // Fra i nostri materiali solo il fumo prende luce dal mondo.
        if (material.screenDistortion.isEnable()) config.renderer.setOrderInLayer(HAZE_LAYER);
        else if (material.lit.isEnable()) config.renderer.setOrderInLayer(SMOKE_LAYER);
        return emitter;
    }

    <T extends IFXObject> T add(T object, String name, IFXObject parent) {
        object.setName(name);
        if (parent != null) object.transform().parent(parent.transform(), false);
        fx.getFxData().objects().add(object);
        return object;
    }

    LightObject light(String name, IFXObject parent, int lifetime, NumberFunction intensity, float range) {
        var light = add(new LightObject(), name, parent);
        light.config.setLooping(false);
        light.config.setLifetime(lifetime);
        light.config.setColor(new HDRConstantColor(new HDRColor(1f, 0.5f, 0.18f, 1f, 1f)));
        light.config.setIntensity(intensity);
        light.config.setRange(NumberFunction.constant(range));
        light.config.setFlicker(0.3f);
        return light;
    }

    IFXObject at(String name, IFXObject parent, float x, float y, float z) {
        var group = group(name);
        if (parent != null) group.transform().parent(parent.transform(), false);
        group.transform().localPosition(new Vector3f(x, y, z));
        return group;
    }

    /** Un'immagine già colorata. Il nero deve coprire: i materiali di Photon sommano luce, e lì sparirebbe. */
    static KilaMaterial drawn(String texture) {
        var material = KilaPresets.GLOW.create();
        material.main.texture.texture = CrazyPiece.id("textures/fx/" + texture + ".png");
        material.main.texture.colorMode = KilaTexture.ColorMode.RGBA;
        material.blend = BlendMode.Preset.ALPHA;
        material.worldLight = false;
        material.fog = false;
        return material;
    }

    KilaMaterial bolt() {
        var material = drawn(boltTexture);
        material.main.flipbook = true;
        material.main.columns = 2;
        material.main.rows = 2;
        material.main.randomStart = true;
        material.main.fps = 9;
        material.main.frameBlend = false;
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1.5f);
        return near(material);
    }

    ParticleEmitter bolts(String name, IFXObject parent, IShape shape, int at, int count, float min, float max) {
        return struck(emitter(name, parent, bolt(), shape), at, count, min, max);
    }

    /** Da vicino coprirebbero lo schermo di chi li scatena. */
    void largeBolts(String name, IFXObject parent, IShape shape, int at, int count, float min, float max) {
        struck(emitter(name, parent, huge(bolt()), shape), at, count, min, max);
    }

    static ParticleEmitter struck(ParticleEmitter bolts, int at, int count, float min, float max) {
        delay(bolts.config, at);
        stream(bolts.config, 6, count / 6f, 3, 6);
        return jagged(bolts, min, max);
    }

    ParticleEmitter crackle(String name, IFXObject parent, IShape shape, int loop, float perTick, float min, float max) {
        var bolts = emitter(name, parent, bolt(), shape);
        loop(bolts.config, loop, perTick, 2, 5);
        return jagged(bolts, min, max);
    }

    static ParticleEmitter jagged(ParticleEmitter bolts, float min, float max) {
        bolts.config.setStartSpeed(NumberFunction.constant(0));
        bolts.config.setStartSize(size(min, max));
        bolts.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(0, 360)));
        return bolts;
    }

    static KilaMaterial wave(HDRColor color) {
        var material = KilaPresets.SHOCKWAVE.create();
        material.color = color;
        material.fog = false;
        clearOfCamera(material);
        return material;
    }

    static KilaMaterial sparks(HDRColor color) {
        var material = KilaPresets.SPARKS.create();
        material.color = color;
        return material;
    }

    /** Parallelo al terreno. */
    ParticleEmitter flat(ParticleEmitter ring) {
        ring.config.renderer.setRenderMode(ParticleRendererSetting.Mode.Horizontal);
        return ring;
    }

    /** Di traverso rispetto a X, come un cerchio che il colpo attraversa. */
    ParticleEmitter across(ParticleEmitter ring) {
        ring.config.renderer.setFacingMode(FacingMode.EMITTER_TRANSFORM_YZ);
        return ring;
    }

    void pop(String name, IFXObject parent, KilaMaterial material, int at, int life, float size) {
        var pop = emitter(name, parent, material, still());
        burst(pop.config, at, 1, life);
        pop.config.setStartSize(size(size, size));
        fade(pop.config);
    }

    void streaks(String name, IFXObject parent, KilaMaterial material, IShape shape, int at, int count, int life,
                         float minSpeed, float maxSpeed, float minSize, float maxSize) {
        var streaks = emitter(name, parent, material, shape);
        burst(streaks.config, at, count, 0);
        streaks.config.setStartLifetime(between(life * 3, life * 6));
        streaks.config.setStartSpeed(between(minSpeed, maxSpeed));
        streaks.config.setStartSize(size(minSize, maxSize));
        fade(streaks.config);
    }

    LightObject colorLight(
            String name, IFXObject parent, HDRColor color, int life, NumberFunction intensity, float range) {
        var light = light(name, parent, life, intensity, range);
        light.config.setColor(new HDRConstantColor(color));
        return light;
    }

    /** Un segno che si chiude sul punto. */
    static void shrink(ParticleConfig config) {
        config.sizeOverLifetime.setEnable(true);
        config.sizeOverLifetime.setSize(uniform(curve(1, 0, 1, 1, 0.15f)));
        fade(config);
    }

    void sound(IFXObject at, int start, int length, ResourceLocation sound, float volume, float pitch) {
        var track = PhotonTrackTypes.AUDIO.create().targetId(at.id());
        track.clips().add(new AudioClip(start, length, 1).sound(sound).category(SoundSource.PLAYERS)
                .volume(NumberFunction.constant(volume)).pitch(NumberFunction.constant(pitch)));
        fx.getFxData().timeline().tracks().add(track);
    }

    /** Le tre sezioni che un effetto continuo deve avere. */
    void holdSections(int windup, int loop) {
        var timeline = fx.getFxData().timeline();
        timeline.sections().add(new TimelineSection(FxPhase.WINDUP.section(), 0));
        timeline.sections().add(new TimelineSection(FxPhase.LOOP.section(), windup).repeat(TimelineSection.FOREVER));
        timeline.sections().add(new TimelineSection("release", windup + loop));
        timeline.releaseSection("release").releaseNow(true);
    }

    /** L'oggetto è acceso solo in questo tratto della timeline; ciò che ha già emesso finisce da sé. */
    void play(IFXObject object, int start, int length) {
        var track = PhotonTrackTypes.CONTROL.create();
        track.clips().add(new Clip(start, length, 1).targetId(object.id()).exitMode(Clip.ExitMode.DRAIN));
        fx.getFxData().timeline().tracks().add(track);
    }

    static void loop(ParticleConfig config, int duration, float perTick, float minLife, float maxLife) {
        stream(config, duration, perTick, minLife, maxLife);
        config.setLooping(true);
    }

    static void rising(ParticleConfig config) {
        weight(config, -0.12f);
    }

    static void weight(ParticleConfig config, float gravity) {
        config.setGravityModifier(NumberFunction.constant(gravity));
        config.physics.setEnable(true);
        config.physics.setHasCollision(false);
    }

    static void delay(ParticleConfig config, int ticks) {
        config.setStartDelay(NumberFunction.constant(ticks));
    }

    /** Scuote la camera di chi è entro {@code range} blocchi dall'oggetto. */
    void shake(IFXObject at, int start, float force, int ticks, float range) {
        var data = new CompoundTag();
        data.putString("at", at.getName());
        data.putFloat("force", force);
        data.putInt("ticks", ticks);
        data.putFloat("range", range);
        var track = (SignalTrack) PhotonTrackTypes.SIGNAL.create().displayName(CameraShake.CHANNEL);
        track.signals().add(new Signal(start, CameraShake.SHAKE).data(data));
        fx.getFxData().timeline().tracks().add(track);
    }

    /** Fuochi bassi che restano sul terreno, qualunque forma abbia. È solo grafica: i blocchi non bruciano. */
    void scorch(IFXObject parent, int at, float radius, int ticks) {
        var fires = emitter("scorch", parent, flame(0.45f), disc(radius));
        toGround(fires.config, radius + 4);
        delay(fires.config, at);
        stream(fires.config, ticks, Math.min(radius * 0.9f, 10), 12, 22);
        upward(fires.config, 0.6f, 2);
        // Sul bersaglio l'effetto può essere inclinato: il fuoco sale comunque dritto.
        fires.config.velocityOverLifetime.setSpace(ValueSpace.World);
        fires.config.setStartSize(size(0.8f, 1.5f));
        flameLife(fires.config);
    }

    /** Il lampo dell'impatto, che poi cala. La luce non ha un ritardo proprio: resta a zero fino al colpo. */
    void flashLight(IFXObject impact, int at, int fadeTicks, float intensity, float range) {
        int life = at + fadeTicks;
        float hit = (float) at / life;
        light("light", impact, life, curve(intensity, hit, 0, hit + 0.02f, 1, 1, 0), range);
    }

    /** Le particelle nascono sul terreno, anche in pendenza. */
    static void toGround(ParticleConfig config, float maxDrop) {
        config.setSimulationSpace(ParticleConfig.Space.World);
        config.shape.getGroundSnap().setEnable(true);
        config.shape.getGroundSnap().setSearchAbove(3);
        config.shape.getGroundSnap().setMaxDistance(maxDrop);
        config.shape.getGroundSnap().setDiscardWithoutGround(true);
    }

    /** Sale dritto, qualunque sia la forma da cui nasce. */
    static void upward(ParticleConfig config, float min, float max) {
        config.setStartSpeed(between(0, 0.4f));
        config.velocityOverLifetime.setEnable(true);
        config.velocityOverLifetime.setLinear(new NumberFunction3(
                NumberFunction.constant(0), between(min, max), NumberFunction.constant(0)));
    }

    static void extent(ParticleConfig config, float x, float y, float z) {
        config.shape.setScale(new NumberFunction3(x, y, z));
    }

    void shockwave(String name, IFXObject parent, int at, float size, int life) {
        var material = KilaPresets.SHOCKWAVE.create();
        material.color = new HDRColor(1f, 0.45f, 0.12f, 1f, 0.7f);
        material.fog = false;
        clearOfCamera(material);
        ring(name, parent, material, at, size, life);
    }

    /** Un'immagine sola che si allarga e svanisce. */
    ParticleEmitter ring(String name, IFXObject parent, KilaMaterial material, int at, float size, int life) {
        var ring = emitter(name, parent, material, still());
        burst(ring.config, at, 1, life);
        ring.config.setStartSize(size(size, size));
        grow(ring.config);
        fade(ring.config);
        return ring;
    }

    static void stream(ParticleConfig config, int duration, float perTick, float minLife, float maxLife) {
        config.setDuration(duration);
        config.emission.setEmissionRate(NumberFunction.constant(perTick));
        config.setStartLifetime(between(minLife, maxLife));
    }

    static void burst(ParticleConfig config, int delay, int count, int lifetime) {
        var burst = new EmissionSetting.Burst();
        burst.setCount(NumberFunction.constant(count));
        config.setDuration(2);
        config.setStartDelay(NumberFunction.constant(delay));
        config.setStartLifetime(NumberFunction.constant(lifetime));
        config.setStartSpeed(NumberFunction.constant(0));
        config.emission.setEmissionRate(NumberFunction.constant(0));
        config.emission.getBursts().add(burst);
    }

    /** Si gonfia, poi si consuma: nel materiale FIRE l'alfa comanda la dissoluzione. */
    static void flameLife(ParticleConfig config) {
        config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(0, 360)));
        config.sizeOverLifetime.setEnable(true);
        config.sizeOverLifetime.setSize(uniform(curve(1, 0, 0.5f, 0.35f, 1, 1, 0.55f)));
        fade(config);
    }

    static void grow(ParticleConfig config) {
        config.sizeOverLifetime.setEnable(true);
        config.sizeOverLifetime.setSize(uniform(curve(1, 0, 0.1f, 0.4f, 0.75f, 1, 1)));
    }

    static void fade(ParticleConfig config) {
        config.colorOverLifetime.setEnable(true);
        config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xE0FFFFFF, 0x00FFFFFF)));
    }

    /** Il calore distorce la scena già disegnata, quindi va per primo; poi il fumo; le fiamme sopra, o il fumo le spegne. */
    static final int HAZE_LAYER = -2;
    static final int SMOKE_LAYER = -1;

    static KilaMaterial flame() {
        return flame(0.6f);
    }

    /** In prima persona le particelle addosso alla camera sbiancherebbero lo schermo. */
    static void clearOfCamera(KilaMaterial material) {
        material.cameraFade.setEnable(true);
        material.cameraFade.near = 1.5f;
        material.cameraFade.range = 3f;
    }

    /**
     * Lingue di fiamma. Copre in parte ciò che ha dietro: cento fiamme sovrapposte restano arancioni, mentre la sola luce
     * sommata diventerebbe una macchia bianca. {@code light} da 0 a 1 dice quanta luce si somma.
     */
    static KilaMaterial flame(float light) {
        var material = KilaPresets.FIRE.create();
        material.blend = BlendMode.Preset.PREMULTIPLIED;
        material.additive = light;
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1.1f);
        // Dove tocca il terreno la fiamma sfuma, invece di essere tagliata di netto.
        material.depth.setEnable(true);
        colors(material, KilaRamp.Input.ALPHA, 0xFF2A0000, 0xFFB01800, 0xFFFF640C, 0xFFFFA42C, 0xFFFFE08A);
        material.ramp.offset.bind(KilaDriver.Source.LIFE, -0.4f);
        clearOfCamera(material);
        return material;
    }

    /** Il corpo di un fuoco enorme: nubi che si gonfiano, gialle appena nate, poi arancioni, rosse e infine fumo. */
    static KilaMaterial blaze() {
        var material = KilaPresets.EXPLOSION_SMOKE.create();
        material.additive = 0.35f;
        material.worldLight = false;
        material.lit.setEnable(false);
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1.25f);
        colors(material, KilaRamp.Input.LUMINANCE, 0xFF140A08, 0xFF7A1602, 0xFFFF4C06, 0xFFFF9420, 0xFFFFDC78);
        material.ramp.offset.value = 0.08f;
        material.ramp.offset.bind(KilaDriver.Source.LIFE, -0.6f);
        clearOfCamera(material);
        return material;
    }

    /** I colori dal punto più freddo al più caldo. */
    static void colors(KilaMaterial material, KilaRamp.Input input, int... colors) {
        material.ramp.setEnable(true);
        material.ramp.input = input;
        var gradient = new GradientColor(colors);
        material.ramp.gradient.getRgbP().clear();
        material.ramp.gradient.getRgbP().addAll(gradient.getRgbP());
        material.ramp.gradient.getAP().clear();
        material.ramp.gradient.getAP().addAll(gradient.getAP());
    }

    /** Fiamme vicine agli occhi: con meno luce resta visibile l'arancione invece di una palla bianca. */
    static KilaMaterial smallFlame() {
        return near(flame(0.5f));
    }

    /** Per ciò che sta fra le mani: la dissolvenza vicino alla camera deve essere molto più corta. */
    static KilaMaterial near(KilaMaterial material) {
        material.cameraFade.setEnable(true);
        material.cameraFade.near = 0.15f;
        material.cameraFade.range = 0.4f;
        return material;
    }

    /** Per le mosse enormi: chi le lancia sta dentro al fuoco e deve comunque vedere fuori. */
    static KilaMaterial huge(KilaMaterial material) {
        material.cameraFade.setEnable(true);
        material.cameraFade.near = 3.5f;
        material.cameraFade.range = 6;
        return material;
    }

    static KilaMaterial glow(HDRColor color) {
        var material = KilaPresets.GLOW.create();
        material.color = color;
        clearOfCamera(material);
        return material;
    }

    static KilaMaterial darkSmoke() {
        var material = KilaPresets.EXPLOSION_SMOKE.create();
        material.color = new HDRColor(0.2f, 0.17f, 0.16f, 0.75f, 1f);
        clearOfCamera(material);
        return material;
    }

    static Sphere ball(float radius) {
        var sphere = new Sphere();
        sphere.setRadius(radius);
        return sphere;
    }

    /** Solo la superficie della sfera. */
    static Sphere shell(float radius) {
        var sphere = ball(radius);
        sphere.setRadiusThickness(0);
        return sphere;
    }

    static Circle ring(float radius) {
        var circle = new Circle();
        circle.setRadius(radius);
        circle.setRadiusThickness(0);
        return circle;
    }

    static Circle disc(float radius) {
        var circle = new Circle();
        circle.setRadius(radius);
        return circle;
    }

    static Sphere still() {
        return ball(0);
    }

    static NumberFunction between(float min, float max) {
        return new RandomConstant(min, max);
    }

    static NumberFunction3 size(float min, float max) {
        return uniform(between(min, max));
    }

    static NumberFunction3 uniform(NumberFunction value) {
        return new NumberFunction3(value, value, value);
    }

    /** Curva a tratti dritti fra coppie (tempo, valore), con valori da 0 a {@code max}. */
    static Curve curve(float max, float... points) {
        var data = new float[(points.length / 2 - 1) * 8];
        for (int i = 0; i + 3 < points.length; i += 2) {
            float x0 = points[i], y0 = points[i + 1], x1 = points[i + 2], y1 = points[i + 3];
            System.arraycopy(new float[]{x0, y0, x0 + (x1 - x0) / 3, y0 + (y1 - y0) / 3,
                    x0 + (x1 - x0) * 2 / 3, y0 + (y1 - y0) * 2 / 3, x1, y1}, 0, data, i * 4, 8);
        }
        return new Curve(0, max, 0, max, "", "", new ECBCurves(data));
    }

    // ---- fumo e polvere ----

    static void forward(ParticleConfig config, float min, float max) {
        config.setStartSpeed(between(0, 0.3f));
        config.velocityOverLifetime.setEnable(true);
        config.velocityOverLifetime.setLinear(new NumberFunction3(between(min, max), NumberFunction.constant(0), NumberFunction.constant(0)));
    }

    ParticleEmitter steam(String name, IFXObject parent, IShape shape, HDRColor color, float size) {
        KilaMaterial material = KilaPresets.EXPLOSION_SMOKE.create();
        material.color = color;
        clearOfCamera(material);
        var steam = emitter(name, parent, material, shape);
        steam.config.setStartSpeed(between(0.2f, 0.8f));
        steam.config.setStartSize(size(size * 0.7f, size * 1.3f));
        steam.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(0, 360)));
        grow(steam.config);
        fade(steam.config);
        return steam;
    }

    void dust(String name, IFXObject parent, int at, int count, float radius) {
        var dust = steam(name, parent, ball(radius), DUST, 0.5f + radius * 0.35f);
        burst(dust.config, at, count, 0);
        dust.config.setSimulationSpace(ParticleConfig.Space.World);
        dust.config.setStartSpeed(between(0.5f, 1.5f + radius));
        dust.config.setStartLifetime(between(10, 22));
    }

    /** Senza nulla dentro, Photon scarterebbe la sezione di rilascio. */
    void goOut(IFXObject parent, int releaseAt, HDRColor color) {
        var out = steam("go_out", parent, ball(0.2f), color, 0.35f);
        stream(out.config, 5, 0.8f, 8, 14);
        play(out, releaseAt, 7);
    }
}
