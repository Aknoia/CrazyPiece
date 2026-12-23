package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.model.ObjModelSource;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.MeshData;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import crazypiece.CrazyPiece;
import crazypiece.fruit.goro.GoroFx;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import org.joml.Vector3f;

/**
 * Gli effetti del Goro Goro. La firma: linee spezzate bianche orlate di celeste, che durano due o tre tick, e il tuono che
 * arriva dopo la luce.
 */
final class GoroRecipes extends FxRecipe {
    private static final HDRColor WHITE = new HDRColor(0.92f, 0.96f, 1f, 1f, 2f);
    private static final HDRColor BLUE = new HDRColor(0.43f, 0.78f, 1f, 1f, 1.8f);
    private static final HDRColor GOLD = new HDRColor(1f, 0.94f, 0.63f, 1f, 1.8f);
    private static final ResourceLocation THUNDER = SoundEvents.LIGHTNING_BOLT_THUNDER.getLocation();
    private static final ResourceLocation CRACK = SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation();
    private static final ResourceLocation HUM = SoundEvents.BEACON_AMBIENT.getLocation();

    private GoroRecipes() {
        super("goro_bolts");
    }

    /** Il corpo è già arrivato: resta solo la scia fra i due punti. */
    static FX step() {
        var r = new GoroRecipes();
        var start = r.group("start");
        r.arc(r.group("reach"), 0, 6, near(ribbon()));
        r.pop("flash", start, near(glow(WHITE)), 0, 4, 1.8f);
        r.bolts("bolts", start, shell(0.7f), 0, 9, 0.7f, 1.6f);
        var end = r.group("impact");
        r.pop("end_flash", end, near(glow(BLUE)), 0, 4, 1.4f);
        r.bolts("end_bolts", end, shell(0.8f), 0, 8, 0.6f, 1.4f);
        r.colorLight("light", start, BLUE, 7, curve(30, 0, 1, 1, 0), 10);
        r.colorLight("end_light", end, BLUE, 9, curve(30, 0, 1, 1, 0), 10);
        r.sound(start, 0, 20, CRACK, 0.8f, 1.7f);
        r.sound(end, 1, 20, SoundEvents.TRIDENT_THUNDER.value().getLocation(), 0.5f, 1.9f);
        return r.fx;
    }

    /** Scariche fra le due mani, sempre più grandi. */
    static FX variCharge() {
        var r = new GoroRecipes();
        int windup = 40, loop = 20, all = windup + loop;
        var hands = r.at("hands", null, 0.75f, -0.4f, 0);
        r.play(r.crackle("small", hands, ball(0.22f), loop, 0.7f, 0.3f, 0.6f), 0, windup);
        r.play(r.crackle("large", hands, ball(0.3f), loop, 1.3f, 0.45f, 1.1f), windup / 2, all - windup / 2);
        r.orb(hands, all, 0.3f);
        r.sound(hands, 0, all, HUM, 1, 1.9f);
        r.goOut(hands, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** La scarica passa dalle mani al corpo di chi le tocca. */
    static FX vari() {
        var r = new GoroRecipes();
        var reach = r.group("reach");
        r.arc(reach, 0, 9, near(ribbon()));
        r.arc(reach, 1, 7, near(ribbon()));
        var hit = r.group("impact");
        r.bolts("bolts", hit, shell(0.75f), 0, 16, 0.7f, 1.7f);
        r.bolts("late_bolts", hit, shell(0.85f), 6, 8, 0.5f, 1.2f);
        r.pop("flash", hit, near(glow(WHITE)), 0, 5, 1.7f);
        r.streaks("sparks", hit, sparks(GOLD), ball(0.3f), 0, 16, 2, 3, 9, 0.04f, 0.09f);
        r.colorLight("light", hit, BLUE, 12, curve(35, 0, 1, 0.4f, 0.4f, 0.5f, 0.9f, 1, 0), 10);
        r.sound(hit, 0, 20, CRACK, 1.3f, 1.3f);
        r.sound(hit, 5, 30, THUNDER, 0.5f, 1.8f);
        r.shake(hit, 0, 0.5f, 7, 8);
        return r.fx;
    }

    /** L'aria diventa così calda da scoppiare: prima la luce, poi il tuono. */
    static FX kari() {
        var r = new GoroRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        r.flat(r.ring("front", body, huge(wave(WHITE)), 0, 15, 8));
        r.flat(r.ring("second", body, huge(wave(BLUE)), 3, 14, 10));
        r.ring("sphere", body, huge(wave(BLUE)), 0, 12, 8);
        r.pop("flash", body, huge(glow(WHITE)), 0, 5, 8);
        r.bolts("near_bolts", body, shell(1.4f), 0, 10, 1.2f, 2.4f);
        r.largeBolts("bolts", body, shell(3.4f), 0, 16, 2.4f, 5);
        var haze = r.emitter("haze", body, KilaPresets.HEAT_HAZE.create(), shell(1));
        burst(haze.config, 0, 14, 0);
        haze.config.setStartLifetime(between(8, 14));
        haze.config.setStartSpeed(between(7, 12));
        haze.config.setStartSize(size(2, 4));
        r.colorLight("light", body, BLUE, 14, curve(70, 0, 1, 0.3f, 0.25f, 0.4f, 0.6f, 1, 0), 18);
        r.sound(body, 0, 20, CRACK, 1.5f, 1);
        r.sound(body, 4, 60, THUNDER, 1.6f, 1.2f);
        r.shake(body, 0, 1.1f, 12, 16);
        return r.fx;
    }

    /** Il braccio alzato chiama il fulmine: una scarica scende verso la mano, la polvere si alza. */
    static FX elThorCharge() {
        var r = new GoroRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var above = r.at("above", null, 0, 1.35f, 0);
        r.play(r.crackle("bolts", above, ball(0.45f), loop, 0.9f, 0.6f, 1.6f), 0, all);
        r.play(r.crackle("body_bolts", r.at("body", null, 0, -0.7f, 0), shell(0.9f), loop, 0.4f, 0.5f, 1.2f), 10, all - 10);
        r.orb(above, all, 0.75f);
        var feet = r.at("feet", null, 0, -1.5f, 0);
        var pulse = r.flat(r.emitter("pulse", feet, wave(BLUE), still()));
        loop(pulse.config, loop, 0.12f, 12, 12);
        pulse.config.setStartSpeed(NumberFunction.constant(0));
        pulse.config.setStartSize(size(4.5f, 5));
        grow(pulse.config);
        fade(pulse.config);
        r.play(pulse, 0, all);
        r.sound(above, 0, all, HUM, 1.6f, 1.6f);
        r.goOut(above, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Dalla mano parte una scarica verso il cielo: è lui a chiamare la colonna. */
    static FX elThorCall() {
        var r = new GoroRecipes();
        r.arc(r.group("reach"), 0, 5, near(ribbon()));
        var hand = r.group("hand");
        r.bolts("bolts", hand, ball(0.3f), 0, 8, 0.6f, 1.3f);
        r.pop("flash", hand, near(glow(WHITE)), 0, 4, 1.2f);
        r.colorLight("light", hand, BLUE, 7, curve(28, 0, 1, 1, 0), 10);
        r.sound(hand, 0, 20, CRACK, 1, 1.5f);
        return r.fx;
    }

    /** Un cerchio dice dove cade, poi la colonna: tre scariche, ognuna con il suo lampo. Raggio 3, altezza 30. */
    static FX elThor() {
        var r = new GoroRecipes();
        int strike = 6, pulses = 3, gap = 4, over = strike + pulses * gap;
        var ground = r.at("ground", null, 0, 0.15f, 0);
        var mark = r.flat(r.ring("mark", ground, wave(BLUE), 0, 6.4f, strike + 2));
        shrink(mark.config);
        r.bolts("warning", ground, disc(1.4f), 0, 6, 0.6f, 1.4f);

        var column = r.group("column");
        r.pillar(column, strike, pulses, gap, 2.4f);
        for (int i = 0; i < pulses; i++) {
            r.flat(r.ring("wave_" + i, ground, huge(wave(i == 0 ? WHITE : BLUE)), strike + i * gap, 11 + i * 2, 8));
        }
        r.pop("flash", ground, huge(glow(WHITE)), strike, 5, 10);
        r.largeBolts("ground_bolts", ground, ring(2.8f), strike, 16, 2, 4.4f);
        r.largeBolts("late_bolts", ground, ring(3.2f), over, 8, 1.4f, 3);
        r.streaks("sparks", ground, sparks(GOLD), disc(2), strike, 36, 3, 6, 20, 0.06f, 0.14f);
        var smoke = r.emitter("smoke", ground, huge(darkSmoke()), disc(2.6f));
        burst(smoke.config, strike + 2, 16, 0);
        smoke.config.setStartLifetime(between(20, 34));
        upward(smoke.config, 0.8f, 2.6f);
        smoke.config.setStartSize(size(1, 2));
        fade(smoke.config);
        r.burn(ground, strike, 5.5f, 50);
        r.colorLight("light", ground, BLUE, over + 6,
                curve(130, 0, 0, 0.24f, 0, 0.26f, 1, 0.4f, 0.4f, 0.43f, 0.9f, 0.57f, 0.35f, 0.6f, 0.8f, 1, 0), 34);
        r.sound(ground, 0, 20, HUM, 2, 2);
        r.sound(ground, strike, 40, CRACK, 3, 0.7f);
        r.sound(ground, strike + 3, 90, THUNDER, 4, 0.8f);
        r.shake(ground, strike, 1.8f, 18, 30);
        return r.fx;
    }

    /** La stessa colonna, stesa dalla mano verso il punto guardato. */
    static FX elThorBeam() {
        var r = new GoroRecipes();
        int strike = 6, pulses = 3, gap = 4;
        var hand = r.at("hand", null, 0.9f, 0, 0);
        r.pop("gather", hand, near(glow(BLUE)), 0, strike, 0.9f);
        r.bolts("hand_bolts", hand, ball(0.4f), 0, 10, 0.6f, 1.4f);
        var reach = r.group("reach");
        for (int i = 0; i < pulses; i++) {
            r.shape("beam", reach, "bolt", strike + i * gap, 1, 3, new Vector3f(1, 4.5f, 4.5f), huge(ribbon()), true);
            r.shape("arc", reach, "bolt", strike + i * gap, 2, 3, new Vector3f(1, 2, 2), huge(ribbon()), true);
        }
        var end = r.group("impact");
        r.pop("flash", end, huge(glow(WHITE)), strike, 5, 5);
        r.largeBolts("bolts", end, shell(1.4f), strike, 14, 1.6f, 3.6f);
        r.colorLight("light", end, BLUE, strike + 14, curve(80, 0, 0, 0.29f, 0, 0.31f, 1, 1, 0), 22);
        r.colorLight("hand_light", hand, BLUE, strike + 12, curve(45, 0, 0.1f, 0.3f, 0.2f, 0.33f, 1, 1, 0), 14);
        r.sound(hand, strike, 40, CRACK, 2.5f, 0.8f);
        r.sound(hand, strike + 3, 80, THUNDER, 3, 0.9f);
        r.shake(hand, strike, 1.2f, 14, 12);
        return r.fx;
    }

    /** I quattro tamburi sulla schiena: uno dopo l'altro si accendono. */
    static FX drums() {
        var r = new GoroRecipes();
        int life = 22;
        var back = r.at("back", null, -0.42f, -0.35f, 0);
        var skin = drawn("goro_drum");
        near(skin);
        skin.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        skin.doubleSided = true;
        float[][] places = {{0.5f, 0.72f}, {0.5f, -0.72f}, {-0.3f, 0.85f}, {-0.3f, -0.85f}};
        for (int i = 0; i < places.length; i++) {
            var place = r.at("drum_place", back, 0, places[i][0], places[i][1]);
            var drum = r.across(r.emitter("drum", place, skin, still()));
            burst(drum.config, 0, 1, life);
            drum.config.setStartSize(size(0.5f, 0.5f));
            fade(drum.config);
            r.bolts("bolts", place, ball(0.15f), i, 3, 0.4f, 0.9f);
        }
        r.across(r.ring("beat", back, near(wave(BLUE)), 1, 3, 8));
        r.colorLight("light", back, BLUE, 12, curve(20, 0, 1, 1, 0), 7);
        r.sound(back, 0, 20, SoundEvents.NOTE_BLOCK_BASEDRUM.value().getLocation(), 2.5f, 0.6f);
        r.sound(back, 2, 20, SoundEvents.NOTE_BLOCK_BASEDRUM.value().getLocation(), 2, 0.8f);
        return r.fx;
    }

    /** L'aquila vola, batte le ali e scoppia dove arriva. */
    static FX hino() {
        var r = new GoroRecipes();
        int flight = GoroFx.HINO.travelTicks();
        var travel = r.group("travel");
        r.creature("eagle", travel, flight, 1.15f);
        r.wake(travel, flight, 0.9f, 1.2f);
        r.blast(flight, 2.5f, 1.2f);
        r.sound(travel, 0, 30, SoundEvents.PHANTOM_SWOOP.getLocation(), 2, 1.5f);
        r.sound(travel, 0, 20, CRACK, 0.8f, 1.6f);
        return r.fx;
    }

    /** Un passo della bestia: il prossimo effetto la riprende dove questo la lascia. */
    static FX kiten() {
        var r = new GoroRecipes();
        int flight = GoroFx.KITEN.travelTicks();
        var travel = r.group("travel");
        r.creature("beast", travel, flight + 1, 1.15f);
        r.wake(travel, flight, 0.7f, 1.1f);
        var paws = r.at("paws", null, 0, -0.45f, 0);
        r.bolts("ground_bolts", paws, disc(0.7f), 0, 5, 0.6f, 1.3f);
        r.burn(paws, 0, 1.4f, 24);
        r.colorLight("light", paws, BLUE, 6, curve(24, 0, 1, 1, 0), 9);
        r.sound(paws, 0, 10, CRACK, 0.6f, 1.9f);
        return r.fx;
    }

    /** Il drago attraversa tutto: la testa arriva in fondo e il corpo la segue. */
    static FX jamboule() {
        var r = new GoroRecipes();
        int flight = GoroFx.JAMBOULE.travelTicks();
        var travel = r.group("travel");
        r.creature("dragon", travel, flight, 1.4f);
        r.wake(travel, flight, 1.6f, 2);
        r.blast(flight, 4, 2);
        r.sound(travel, 0, 30, SoundEvents.ENDER_DRAGON_GROWL.getLocation(), 1.2f, 1.7f);
        r.sound(travel, 0, 40, THUNDER, 1.5f, 1.3f);
        return r.fx;
    }

    /** Il corpo esplode in un pilastro e ne esce il gigante. */
    static FX amaruStart() {
        var r = new GoroRecipes();
        var ground = r.at("ground", null, 0, 0.15f, 0);
        r.pillar(r.group("column"), 0, 3, 4, 2.2f);
        r.flat(r.ring("front", ground, huge(wave(WHITE)), 0, 20, 11));
        r.flat(r.ring("second", ground, huge(wave(BLUE)), 5, 16, 11));
        r.pop("flash", r.at("chest", null, 0, 2, 0), huge(glow(WHITE)), 0, 7, 9);
        r.largeBolts("bolts", r.at("middle", null, 0, 2.2f, 0), shell(2.4f), 0, 22, 2, 5);
        r.streaks("sparks", ground, sparks(GOLD), disc(1.6f), 0, 36, 3, 6, 18, 0.06f, 0.14f);
        r.burn(ground, 0, 6, 60);
        r.colorLight("light", ground, BLUE, 20, curve(120, 0, 1, 0.3f, 0.4f, 0.35f, 0.9f, 1, 0), 32);
        r.sound(ground, 0, 40, CRACK, 3, 0.6f);
        r.sound(ground, 3, 90, THUNDER, 4, 0.6f);
        r.shake(ground, 0, 1.6f, 20, 28);
        return r.fx;
    }

    /** Finché dura: scariche che corrono sul gigante, alto due volte e mezzo una persona. */
    static FX amaru() {
        var r = new GoroRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -1.7f, 0);
        var skin = shell(0.9f);
        var bolts = r.crackle("bolts", body, skin, loop, 1.1f, 1, 2.6f);
        extent(bolts.config, 1, 2.2f, 1.2f);
        r.play(bolts, 0, all);
        var mane = r.crackle("mane", r.at("head", null, -0.2f, 0.75f, 0), ball(0.6f), loop, 0.6f, 0.9f, 2);
        r.play(mane, 0, all);
        var light = r.colorLight("light", body, BLUE, 40, NumberFunction.constant(26), 14);
        light.config.setLooping(true);
        r.play(light, 0, all);
        r.sound(body, 0, all, HUM, 2, 1.4f);
        r.goOut(body, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il colpo passa e il corpo si richiude. */
    static FX body() {
        var r = new GoroRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        r.bolts("bolts", body, shell(0.45f), 0, 8, 0.5f, 1.2f);
        r.pop("flash", body, near(glow(BLUE)), 0, 3, 0.9f);
        r.colorLight("light", body, BLUE, 5, curve(14, 0, 1, 1, 0), 6);
        r.sound(body, 0, 10, CRACK, 0.35f, 1.9f);
        return r.fx;
    }

    /** Il cuore riparte: due battiti, poi la scossa. */
    static FX heart() {
        var r = new GoroRecipes();
        var chest = r.at("chest", null, 0, -0.45f, 0);
        r.pop("flash", chest, near(glow(WHITE)), 0, 6, 2);
        r.ring("ring", chest, wave(BLUE), 0, 8, 10);
        r.flat(r.ring("ground", r.at("feet", null, 0, -1.4f, 0), wave(GOLD), 2, 10, 11));
        r.bolts("bolts", chest, shell(0.7f), 0, 18, 0.8f, 2.2f);
        r.bolts("late_bolts", chest, shell(0.9f), 8, 8, 0.6f, 1.4f);
        r.colorLight("light", chest, BLUE, 18, curve(60, 0, 1, 0.3f, 0.2f, 0.4f, 0.7f, 1, 0), 16);
        r.sound(chest, 0, 20, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 3, 1.2f);
        r.sound(chest, 0, 20, CRACK, 1.6f, 1.1f);
        r.sound(chest, 8, 20, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 2.5f, 1.3f);
        r.shake(chest, 0, 0.8f, 8, 10);
        return r.fx;
    }

    // ---- pezzi ----

    /** Il nastro su cui sono disegnate le forme: si somma alla scena, ma non oltre il bianco. */
    private static KilaMaterial ribbon() {
        var material = drawn("goro_ribbon");
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1.6f);
        material.doubleSided = true;
        return material;
    }

    /** Una forma di {@link GoroShapes}, ripetuta ogni {@code life} tick con una versione diversa. */
    private void shape(String name, IFXObject parent, String model, int at, int times, int life, Vector3f scale,
                       KilaMaterial material, boolean spin) {
        for (int i = 0; i < times; i++) {
            var shape = emitter(name, parent, material, still());
            shape.config.renderer.setRenderMode(ParticleRendererSetting.Mode.Model);
            shape.config.renderer.setModel(new MeshData(new ObjModelSource(
                    CrazyPiece.id("models/fx/goro/" + model + "_" + (at + i) % GoroShapes.VARIANTS + ".obj"))));
            shape.config.renderer.setUseBlockUV(false);
            shape.config.renderer.setShade(false);
            burst(shape.config, at + i * life, 1, life);
            shape.config.setStartSize(new NumberFunction3(scale.x, scale.y, scale.z));
            if (spin) shape.config.setStartRotation(new NumberFunction3(between(0, 360), NumberFunction.constant(0), NumberFunction.constant(0)));
        }
    }

    /** Un arco dall'origine al bersaglio, dentro un gruppo {@code reach}. */
    private void arc(IFXObject reach, int at, int ticks, KilaMaterial material) {
        shape("arc", reach, "bolt", at, Math.ceilDiv(ticks, 2), 2, new Vector3f(1, 1, 1), material, true);
    }

    private void creature(String model, IFXObject travel, int ticks, float scale) {
        shape(model, travel, model, 0, Math.ceilDiv(ticks, 2), 2, new Vector3f(scale), huge(ribbon()), false);
    }

    /** Ogni scarica accende la colonna, che si assottiglia prima della prossima. */
    private void pillar(IFXObject parent, int at, int pulses, int gap, float radius) {
        for (int i = 0; i < pulses; i++) {
            shape("pillar", parent, "column", at + i * gap, 1, 2, new Vector3f(radius, 1, radius), huge(ribbon()), false);
            shape("thin", parent, "column", at + i * gap + 2, 1, 2, new Vector3f(radius * 0.55f, 1, radius * 0.55f), huge(ribbon()), false);
        }
    }

    /** Le scariche che una creatura si lascia dietro. */
    private void wake(IFXObject travel, int flight, float radius, float size) {
        var wake = emitter("wake", travel, bolt(), ball(radius));
        wake.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(wake.config, flight, 2.2f, 3, 6);
        jagged(wake, size * 0.6f, size * 1.4f);
        var light = colorLight("travel_light", travel, BLUE, flight, NumberFunction.constant(40), 14);
        light.config.setFlicker(0.5f);
    }

    private void blast(int at, float radius, float force) {
        var end = group("impact");
        pop("flash", end, huge(glow(WHITE)), at, 5, radius * 2);
        ring("ring", end, huge(wave(BLUE)), at, radius * 2.4f, 9);
        largeBolts("bolts", end, shell(radius * 0.55f), at, 16, radius * 0.6f, radius * 1.3f);
        streaks("sparks", end, sparks(GOLD), ball(0.4f), at, 22, 2, 5, 15, 0.05f, 0.11f);
        burn(end, at, radius, 30);
        float hit = at / (at + 12f);
        colorLight("light", end, BLUE, at + 12, curve(70, 0, 0, hit, 0, hit + 0.02f, 1, 1, 0), radius * 6);
        sound(end, at, 30, CRACK, 1.2f + force, 0.9f);
        sound(end, at + 3, 60, THUNDER, 1 + force, 1.1f);
        shake(end, at, 0.5f + force / 3, 10, 14);
    }

    /** Le scariche che restano a correre sul terreno bruciato. */
    private void burn(IFXObject parent, int at, float radius, int ticks) {
        var embers = emitter("embers", parent, bolt(), disc(radius * 0.6f));
        toGround(embers.config, radius + 3);
        delay(embers.config, at + 3);
        stream(embers.config, ticks, Math.min(radius * 0.09f, 0.45f), 2, 5);
        jagged(embers, 0.5f, 1.1f);
    }

    /** Un nucleo acceso che pulsa finché dura la carica. */
    private void orb(IFXObject parent, int ticks, float size) {
        var orb = emitter("orb", parent, near(glow(BLUE)), still());
        loop(orb.config, 20, 0.5f, 3, 5);
        orb.config.setStartSpeed(NumberFunction.constant(0));
        orb.config.setStartSize(size(size * 0.8f, size * 1.4f));
        fade(orb.config);
        play(orb, 0, ticks);
        var light = colorLight("light", parent, BLUE, 40, NumberFunction.constant(14), 8);
        light.config.setLooping(true);
        play(light, 0, ticks);
    }

    /** Senza nulla dentro, Photon scarterebbe la sezione di rilascio. */
    private void goOut(IFXObject parent, int releaseAt) {
        var out = bolts("go_out", parent, ball(0.4f), 0, 4, 0.3f, 0.8f);
        play(out, releaseAt, 8);
    }
}
