package crazypiece.dev;

import crazypiece.CrazyPiece;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import crazypiece.fruit.hie.HieFx;
import crazypiece.fruit.hie.HieMoves;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.MeshData;
import net.minecraft.util.Mth;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.ObjModelSource;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Gli effetti del Hie Hie, stile Cristallo, scelto da federico: solidi sfaccettati blu profondo con venature bianche, che
 * crescono di scatto e poi stanno fermi, scintille, nebbia bassa e il rumore del vetro.
 */
final class HieRecipes extends FxRecipe {
    private static final HDRColor WHITE = new HDRColor(0.95f, 0.98f, 1f, 1f, 1.4f);
    private static final HDRColor SKY = new HDRColor(0.66f, 0.87f, 0.94f, 1f, 1.4f);
    private static final ResourceLocation CREAK = SoundEvents.PLAYER_HURT_FREEZE.getLocation();
    private static final ResourceLocation GLASS = SoundEvents.GLASS_BREAK.getLocation();
    private static final ResourceLocation CHIME = SoundEvents.AMETHYST_BLOCK_CHIME.getLocation();
    private static final ResourceLocation SNOW = SoundEvents.POWDER_SNOW_BREAK.getLocation();

    private HieRecipes() {}

    /** Il gelo esce dai piedi: cristalli che spuntano e nebbia che si allarga. */
    static FX iceAgeCharge() {
        var r = new HieRecipes();
        int windup = 40, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.6f, 0);
        for (int i = 0; i < 4; i++) {
            var sprout = r.crystals("sprout", feet, i, ring(0.8f + i * 0.45f), 0.35f + i * 0.12f, 0.6f + i * 0.15f);
            stream(sprout.config, loop, 0.25f + i * 0.08f, 24, 34);
            sprout.config.setLooping(true);
            r.play(sprout, i * 10, all - i * 10);
        }
        var mist = r.mist("mist", feet, disc(1.6f), 1.1f);
        loop(mist.config, loop, 0.5f, 20, 32);
        r.play(mist, 0, all);
        r.play(r.falling("flakes", feet, disc(2), loop, 0.6f), 0, all);
        r.sound(feet, 0, 20, CREAK, 0.8f, 0.7f);
        r.sound(feet, 20, 20, CREAK, 1, 0.6f);
        r.goOut(feet, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il fronte: cristalli che spuntano ad anelli sempre più lontani, insieme ai blocchi veri. */
    static FX iceAge() {
        var r = new HieRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        int fronts = 8;
        for (int i = 1; i <= fronts; i++) {
            float radius = 24f * i / fronts;
            int at = HieMoves.ICE_AGE_TICKS * i / fronts - 1;
            var front = r.crystals("front_" + i, ground, i, ring(radius), 0.7f, 1.7f);
            toGround(front.config, 8);
            burst(front.config, at, 4 + i * 4, 0);
            front.config.setStartLifetime(between(26, 44));
            var mist = r.mist("mist_" + i, ground, ring(radius), 2.6f);
            toGround(mist.config, 8);
            burst(mist.config, at, 3 + i * 2, 0);
            mist.config.setStartLifetime(between(26, 46));
        }
        r.flat(r.ring("wave", ground, huge(wave(WHITE)), 0, 14, 10));
        r.flakes("flakes", ground, disc(6), 0, 40, 0.5f, 3);
        r.sound(ground, 0, 40, CREAK, 3, 0.5f);
        r.sound(ground, 4, 40, GLASS, 2.5f, 0.5f);
        r.sound(ground, 14, 40, CREAK, 3, 0.7f);
        r.sound(ground, 26, 40, CHIME, 2, 0.6f);
        r.shake(ground, 0, 0.7f, 16, 20);
        return r.fx;
    }

    /** La mano tocca e il gelo si allarga dal punto toccato. */
    static FX iceTime() {
        var r = new HieRecipes();
        var hit = r.group("impact");
        r.pop("flash", hit, near(glow(SKY)), 0, 6, 1.1f);
        r.flakes("flakes", hit, shell(0.4f), 0, 26, 0.4f, 1.6f);
        r.shards("chips", hit, shell(0.5f), 0, 9, 0.6f, 1.8f, 0.12f, 0.28f);
        var mist = r.mist("mist", hit, ball(0.4f), 0.9f);
        burst(mist.config, 0, 8, 0);
        mist.config.setStartLifetime(between(16, 28));
        r.sound(hit, 0, 20, CREAK, 1.4f, 1.1f);
        r.sound(hit, 3, 20, CHIME, 1.2f, 1.5f);
        return r.fx;
    }

    /** Il guscio lo disegna {@link crazypiece.client.hie.FrozenView}: qui ci sono i cristalli ai piedi e il freddo che ne esce. */
    static FX frozen() {
        var r = new HieRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.6f, 0);
        for (int i = 0; i < HieShapes.VARIANTS; i++) {
            var foot = r.crystals("foot", feet, i, ring(0.5f), 0.35f, 0.65f);
            burst(foot.config, 0, 3, 36);
        }
        r.cold(r.at("body", null, 0, -0.8f, 0), all, loop, 0.6f);
        r.goOut(feet, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** La sfera intorno a chi è chiuso dentro. */
    static FX frozenBall() {
        var r = new HieRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.75f, 0);
        var ball = r.solid("ball", body, "ball", ice(0.5f), 1.35f);
        r.play(ball, 0, all);
        r.cold(body, all, loop, 1.4f);
        r.goOut(body, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il ghiaccio va in pezzi. */
    static FX shatter() {
        var r = new HieRecipes();
        var hit = r.group("impact");
        r.shards("large", hit, shell(0.45f), 0, 22, 2.5f, 6, 0.25f, 0.6f);
        r.shards("small", hit, shell(0.5f), 0, 26, 3, 8, 0.1f, 0.22f);
        r.flakes("flakes", hit, shell(0.5f), 0, 24, 1, 4);
        r.pop("flash", hit, near(glow(WHITE)), 0, 4, 1.8f);
        r.ring("ring", hit, near(wave(SKY)), 0, 4, 7);
        r.sound(hit, 0, 20, GLASS, 2, 0.8f);
        r.sound(hit, 1, 20, GLASS, 1.4f, 1.3f);
        r.shake(hit, 0, 0.6f, 7, 9);
        return r.fx;
    }

    /** Fuoco contro ghiaccio: resta vapore. */
    static FX steam() {
        var r = new HieRecipes();
        var hit = r.group("impact");
        var steam = r.mist("steam", hit, ball(0.6f), 1.3f);
        burst(steam.config, 0, 18, 0);
        steam.config.setStartLifetime(between(18, 34));
        upward(steam.config, 1.2f, 3.4f);
        r.shards("drops", hit, shell(0.4f), 0, 6, 1, 2.5f, 0.08f, 0.18f);
        r.sound(hit, 0, 30, SoundEvents.FIRE_EXTINGUISH.getLocation(), 1.6f, 0.9f);
        return r.fx;
    }

    /** Un tratto dell'onda: una cresta che spunta, resta un momento e rientra. */
    static FX iceTimeCapsule() {
        var r = new HieRecipes();
        var ground = r.group("ground");
        for (int i = 0; i < 2; i++) {
            var crest = r.model("crest", ground, "crest_" + i, ice(0.92f), still());
            burst(crest.config, i * 2, 1, 16);
            crest.config.setStartSize(size(0.75f, 1.05f));
            sprout(crest.config);
        }
        var mist = r.mist("mist", ground, disc(1), 1.2f);
        burst(mist.config, 0, 3, 0);
        mist.config.setStartLifetime(between(14, 24));
        r.shards("chips", ground, disc(0.8f), 0, 4, 1.5f, 3, 0.08f, 0.2f);
        r.sound(ground, 0, 12, SNOW, 1.2f, 0.8f);
        r.sound(ground, 0, 12, CREAK, 0.4f, 1.2f);
        return r.fx;
    }

    /** La lama la disegna {@code LimbView} nella mano; qui ci sono la brina, il suono e la rottura. */
    static FX iceSaber() {
        var r = new HieRecipes();
        var hand = r.at("hand", null, 0.25f, -0.35f, 0);
        // La brina resta dove la lama è appena passata.
        for (int i = 0; i < 6; i++) {
            float turn = (60 - 24 * i) * Mth.DEG_TO_RAD;
            r.flakes("frost_" + i, r.at("arc_" + i, null, 1.9f * Mth.cos(turn), -0.3f, 1.9f * Mth.sin(turn)), ball(0.3f), 3 + i, 4, 0.2f, 0.8f);
        }
        r.shards("break", r.at("end", null, 1.1f, -0.3f, -1.6f), ball(0.6f), 9, 18, 1, 3.5f, 0.12f, 0.3f);
        r.sound(hand, 3, 12, SoundEvents.PLAYER_ATTACK_SWEEP.getLocation(), 1.2f, 1.3f);
        r.sound(hand, 9, 20, GLASS, 1.2f, 1.5f);
        return r.fx;
    }

    /** Un grumo di gelo vola e si apre intorno al bersaglio. */
    static FX iceBall() {
        var r = new HieRecipes();
        int flight = HieFx.ICE_BALL.travelTicks();
        var travel = r.group("travel");
        var core = r.model("core", travel, "ball", ice(0.85f), still());
        burst(core.config, 0, 1, flight);
        core.config.setStartSize(size(0.3f, 0.3f));
        r.wake(travel, flight, 0.3f, 0.7f);
        var hit = r.group("impact");
        r.pop("flash", hit, near(glow(SKY)), flight, 5, 2);
        r.flakes("flakes", hit, shell(1.2f), flight, 26, 0.3f, 1.2f);
        r.sound(travel, 0, 12, SoundEvents.SNOWBALL_THROW.getLocation(), 1.5f, 0.7f);
        r.sound(hit, flight, 20, CREAK, 1.8f, 0.8f);
        r.sound(hit, flight + 2, 20, CHIME, 1.4f, 0.9f);
        return r.fx;
    }

    /** Le lance si formano una alla volta, negli stessi posti da cui poi partono. */
    static FX partisanCharge() {
        var r = new HieRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var body = r.group("body");
        for (int i = 0; i < 6; i++) {
            int from = i == 0 ? 0 : 6 * i - 3;
            var place = r.at("place", body, 0, 0.9f - 0.3f * (i / 2), (i % 2 == 0 ? 1 : -1) * (0.7f + 0.5f * (i / 2)));
            r.play(r.solid("spear", place, "spear", ice(0.95f), 0.8f), from, all - from);
            r.flakes("birth", place, ball(0.3f), from, 6, 0.2f, 0.8f);
            r.sound(place, from, 14, CHIME, 0.8f, 1 + i * 0.12f);
        }
        r.goOut(body, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Una lancia: vola dritta e si pianta. */
    static FX partisan() {
        var r = new HieRecipes();
        int flight = HieFx.PARTISAN.travelTicks();
        var travel = r.group("travel");
        var spear = r.model("spear", travel, "spear", ice(0.95f), still());
        burst(spear.config, 0, 1, flight);
        spear.config.setStartSize(size(1, 1));
        r.wake(travel, flight, 0.12f, 0.45f);
        var hit = r.group("impact");
        r.shards("shards", hit, ball(0.2f), flight, 14, 2, 6, 0.12f, 0.34f);
        r.flakes("flakes", hit, ball(0.3f), flight, 10, 1, 3);
        r.pop("flash", hit, near(glow(SKY)), flight, 4, 1);
        r.sound(travel, 0, 12, SoundEvents.TRIDENT_THROW.value().getLocation(), 1.2f, 1.4f);
        r.sound(hit, flight, 20, GLASS, 1.4f, 1);
        return r.fx;
    }

    /** Il fagiano prende forma sopra la testa, sempre più grande. */
    static FX pheasantBeakCharge() {
        var r = new HieRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var above = r.at("above", null, 0.6f, 1.7f, 0);
        for (int i = 0; i < 3; i++) {
            int from = i * 10;
            r.play(r.solid("bird_" + i, above, "pheasant", ice(0.9f), 0.2f + i * 0.13f), from, i == 2 ? all - from : 10);
            r.flakes("grow_" + i, above, shell(0.5f + i * 0.3f), from, 14, 0.3f, 1.2f);
            r.sound(above, from, 16, CREAK, 0.8f, 1.3f - i * 0.25f);
        }
        r.play(r.falling("flakes", above, disc(1.4f), loop, 0.7f), 0, all);
        r.goOut(above, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Un tratto del volo. */
    static FX pheasantBeak() {
        var r = new HieRecipes();
        int flight = HieFx.PHEASANT_BEAK.travelTicks();
        var travel = r.group("travel");
        var bird = r.model("bird", travel, "pheasant", huge(ice(0.93f)), still());
        burst(bird.config, 0, 1, flight + 1);
        bird.config.setStartSize(size(1, 1));
        r.wake(travel, flight, 1.4f, 1.8f);
        r.shards("chips", travel, ball(1.4f), 0, 3, 0.3f, 1.2f, 0.12f, 0.3f);
        r.sound(travel, 0, 16, SoundEvents.PHANTOM_FLAP.getLocation(), 1.6f, 0.7f);
        r.sound(travel, 0, 16, CREAK, 0.5f, 0.8f);
        return r.fx;
    }

    /** Lo schianto: guglie di ghiaccio, schegge e nebbia. */
    static FX pheasantEnd() {
        var r = new HieRecipes();
        var hit = r.group("impact");
        r.shards("large", hit, shell(1.2f), 0, 30, 4, 11, 0.4f, 1);
        r.shards("small", hit, shell(1), 0, 34, 4, 12, 0.12f, 0.3f);
        for (int i = 0; i < HieShapes.VARIANTS; i++) {
            var spires = r.crystals("spires", hit, i, disc(3), 1.8f, 3.4f);
            toGround(spires.config, 6);
            burst(spires.config, 0, 4, 50);
        }
        var mist = r.mist("mist", hit, shell(1.6f), 3);
        burst(mist.config, 0, 20, 0);
        mist.config.setStartLifetime(between(24, 44));
        mist.config.setStartSpeed(between(1, 4));
        r.ring("ring", hit, huge(wave(WHITE)), 0, 13, 9);
        r.pop("flash", hit, huge(glow(SKY)), 0, 5, 6);
        r.flakes("flakes", hit, shell(1.5f), 0, 40, 1, 6);
        r.sound(hit, 0, 40, GLASS, 4, 0.5f);
        r.sound(hit, 2, 40, CREAK, 3, 0.5f);
        r.sound(hit, 0, 40, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 1.2f, 1.4f);
        r.shake(hit, 0, 1.4f, 14, 22);
        return r.fx;
    }

    /** Un soffio di gelo dalla mano che comanda. */
    static FX command() {
        var r = new HieRecipes();
        r.flakes("flakes", r.at("hand", null, 0.8f, -0.25f, 0), ball(0.2f), 0, 8, 0.4f, 1.4f);
        return r.fx;
    }

    /** Il colpo lo manda in pezzi, e i pezzi tornano al loro posto. */
    static FX body() {
        var r = new HieRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        r.shards("shards", body, shell(0.35f), 0, 12, 1.2f, 3, 0.14f, 0.32f);
        r.flakes("flakes", body, shell(0.5f), 2, 12, 0.2f, 0.9f);
        r.sound(body, 0, 12, GLASS, 0.6f, 1.4f);
        return r.fx;
    }

    // ---- pezzi ----

    /** Copre ciò che ha dietro e prende la luce del mondo, come un oggetto vero. */
    private static KilaMaterial ice(float alpha) {
        var material = drawn("hie_ice");
        material.color = new HDRColor(1f, 1f, 1f, alpha * 0.9f, 1.35f);
        material.doubleSided = true;
        material.depthWrite = true;
        material.worldLight = true;
        return near(material);
    }

    private ParticleEmitter model(String name, IFXObject parent, String model, KilaMaterial material, IShape shape) {
        var emitter = emitter(name, parent, material, shape);
        emitter.config.renderer.setRenderMode(ParticleRendererSetting.Mode.Model);
        emitter.config.renderer.setModel(new MeshData(new ObjModelSource(CrazyPiece.id("models/fx/hie/" + model + ".obj"))));
        emitter.config.renderer.setUseBlockUV(false);
        emitter.config.renderer.setShade(false);
        emitter.config.setStartSpeed(NumberFunction.constant(0));
        return emitter;
    }

    /** Una forma ferma finché dura l'effetto continuo: vite brevi in fila, così sparisce appena lui finisce. */
    private ParticleEmitter solid(String name, IFXObject parent, String model, KilaMaterial material, float size) {
        var solid = model(name, parent, model, material, still());
        burst(solid.config, 0, 1, 5);
        solid.config.setDuration(5);
        solid.config.setLooping(true);
        solid.config.setStartSize(size(size, size));
        return solid;
    }

    /** Ciuffi che spuntano di scatto, ognuno girato a modo suo. Quanti e quando lo dice chi chiama. */
    private ParticleEmitter crystals(String name, IFXObject parent, int variant, IShape shape, float min, float max) {
        var crystals = model(name, parent, "crystals_" + variant % HieShapes.VARIANTS, ice(0.92f), shape);
        crystals.config.setStartSize(size(min, max));
        crystals.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), between(0, 360), NumberFunction.constant(0)));
        sprout(crystals.config);
        return crystals;
    }

    /** Cresce in un attimo, poi sta fermo: il ghiaccio non si muove. */
    private static void sprout(ParticleConfig config) {
        config.sizeOverLifetime.setEnable(true);
        config.sizeOverLifetime.setSize(uniform(curve(1.12f, 0, 0, 0.09f, 1, 0.14f, 0.9f, 0.8f, 0.9f, 1, 0)));
    }

    private void shards(String name, IFXObject parent, IShape shape, int at, int count, float minSpeed, float maxSpeed, float minSize, float maxSize) {
        for (int i = 0; i < HieShapes.VARIANTS; i++) {
            var shards = model(name, parent, "shard_" + i, ice(0.95f), shape);
            burst(shards.config, at, Math.ceilDiv(count, HieShapes.VARIANTS), 0);
            shards.config.setSimulationSpace(ParticleConfig.Space.World);
            shards.config.setStartLifetime(between(12, 24));
            shards.config.setStartSpeed(between(minSpeed, maxSpeed));
            // Schegge molto diverse fra loro: tutte uguali sembrano coriandoli.
            shards.config.setStartSize(size(minSize * 0.5f, maxSize * 1.35f));
            shards.config.setStartRotation(new NumberFunction3(between(0, 360), between(0, 360), between(0, 360)));
            weight(shards.config, 0.55f);
            shards.config.sizeOverLifetime.setEnable(true);
            shards.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 1, 0.7f, 1, 1, 0)));
        }
    }

    private static KilaMaterial flake() {
        var material = drawn("hie_flake");
        material.color = new HDRColor(1f, 1f, 1f, 1f, 2.2f);
        return near(material);
    }

    private void flakes(String name, IFXObject parent, IShape shape, int at, int count, float minSpeed, float maxSpeed) {
        var flakes = emitter(name, parent, flake(), shape);
        burst(flakes.config, at, count, 0);
        flakes.config.setSimulationSpace(ParticleConfig.Space.World);
        flakes.config.setStartLifetime(between(14, 30));
        flakes.config.setStartSpeed(between(minSpeed, maxSpeed));
        flutter(flakes);
    }

    private ParticleEmitter falling(String name, IFXObject parent, IShape shape, int loop, float perTick) {
        var flakes = emitter(name, parent, flake(), shape);
        loop(flakes.config, loop, perTick, 18, 30);
        upward(flakes.config, 0.2f, 0.9f);
        flutter(flakes);
        return flakes;
    }

    private static void flutter(ParticleEmitter flakes) {
        flakes.config.setStartSize(size(0.05f, 0.26f));
        flakes.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(0, 360)));
        weight(flakes.config, 0.04f);
        fade(flakes.config);
    }

    /** Nebbia chiara e bassa. */
    private ParticleEmitter mist(String name, IFXObject parent, IShape shape, float size) {
        var material = KilaPresets.EXPLOSION_SMOKE.create();
        material.color = new HDRColor(0.55f, 0.82f, 1f, 0.28f, 1.1f);
        clearOfCamera(material);
        var mist = emitter(name, parent, material, shape);
        mist.config.setStartSpeed(between(0.1f, 0.5f));
        mist.config.setStartSize(size(size * 0.7f, size * 1.3f));
        mist.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), between(0, 360)));
        grow(mist.config);
        fade(mist.config);
        return mist;
    }

    /** Il freddo che esce da qualcosa di fermo. */
    private void cold(IFXObject parent, int all, int loop, float radius) {
        var mist = mist("mist", parent, shell(radius), 0.5f);
        loop(mist.config, loop, 0.18f, 16, 26);
        weight(mist.config, 0.03f);
        play(mist, 0, all);
        play(falling("flakes", parent, shell(radius), loop, 0.2f), 0, all);
    }

    /** Ciò che una cosa in volo si lascia dietro. */
    private void wake(IFXObject travel, int flight, float radius, float size) {
        var mist = mist("wake", travel, ball(radius), size);
        mist.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(mist.config, flight, 1, 12, 22);
        var flakes = emitter("wake_flakes", travel, flake(), ball(radius));
        flakes.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(flakes.config, flight, 1.6f, 12, 24);
        flakes.config.setStartSpeed(between(0, 0.4f));
        flutter(flakes);
    }

    /** Senza nulla dentro, Photon scarterebbe la sezione di rilascio. */
    private void goOut(IFXObject parent, int releaseAt) {
        var out = emitter("go_out", parent, flake(), ball(0.4f));
        stream(out.config, 6, 1, 8, 14);
        out.config.setStartSpeed(between(0.2f, 0.8f));
        flutter(out);
        play(out, releaseAt, 8);
    }
}
