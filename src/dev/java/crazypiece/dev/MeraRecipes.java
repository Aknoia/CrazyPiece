package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import crazypiece.fruit.mera.MeraFx;
import net.minecraft.sounds.SoundEvents;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Gli effetti delle altre mosse della Mera Mera. X avanti, Y su, Z a destra; misure in blocchi, velocità al secondo. */
final class MeraRecipes extends FxRecipe {
    private static final HDRColor ORANGE = new HDRColor(1f, 0.55f, 0.15f, 1f, 3f);
    private static final HDRColor FIREFLY = new HDRColor(0.75f, 1f, 0.3f, 1f, 3f);

    private MeraRecipes() {}

    /** Un missile di fuoco dal palmo, con la vampa che lo spinge. */
    static FX kagero() {
        var r = new MeraRecipes();
        int flight = MeraFx.KAGERO.travelTicks();
        r.jet("muzzle", null, flame(0.5f), 24, 0.5f, 5, 9, 7, 12, 10, 20, 1.2f, 2.4f);
        var travel = r.group("travel");
        r.comet(travel, flight, 1.1f, 0.5f);
        var haze = r.trail("haze", travel, KilaPresets.HEAT_HAZE.create(), ball(0.6f), flight, 1.5f, 12, 18);
        haze.config.setStartSize(size(3, 5));
        r.light("travel_light", travel, flight, NumberFunction.constant(40), 18);

        var impact = r.group("impact");
        r.blast("blast", impact, blaze(), 1.2f, flight, 34, 8, 17, 2, 8, 2, 3.8f);
        r.sparks("sparks", impact, 1, flight, 50, 14, 30, 4, 14, 0.07f, 0.16f);
        r.shockwave("shockwave", impact, flight, 10, 8);
        r.flashLight(impact, flight, 16, 60, 22);
        r.shake(impact, flight, 0.8f, 8, 24);
        r.sound(travel, 0, 30, SoundEvents.FIRECHARGE_USE.getLocation(), 1.8f, 0.6f);
        r.sound(impact, flight, 40, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 1.4f, 1.1f);
        return r.fx;
    }

    /** L'anello di fiamme che chiude il campo per otto secondi. */
    static FX enjomo() {
        var r = new MeraRecipes();
        float radius = 14;
        var base = r.emitter("base", null, flame(0.5f), ring(radius));
        toGround(base.config, 6);
        stream(base.config, 150, 16, 14, 22);
        upward(base.config, 2, 6);
        base.config.setStartSize(size(2.2f, 3.8f));
        flameLife(base.config);

        var wall = r.emitter("wall", null, flame(0.4f), ring(radius));
        wall.transform().localPosition(new Vector3f(0, 2.5f, 0));
        stream(wall.config, 148, 13, 12, 20);
        upward(wall.config, 5, 10);
        wall.config.setStartSize(size(2.4f, 4.2f));
        flameLife(wall.config);

        var tips = r.emitter("tips", null, flame(0.35f), ring(radius));
        tips.transform().localPosition(new Vector3f(0, 5.5f, 0));
        stream(tips.config, 146, 7, 10, 18);
        upward(tips.config, 6, 12);
        tips.config.setStartSize(size(1.6f, 3));
        flameLife(tips.config);

        var embers = r.emitter("embers", null, KilaPresets.SPARKS.create(), ring(radius));
        stream(embers.config, 150, 8, 24, 48);
        upward(embers.config, 3, 9);
        embers.config.setStartSize(size(0.08f, 0.18f));

        // Una luce sola al centro lascerebbe buio il muro: quattro lungo l'anello.
        for (int i = 0; i < 4; i++) {
            var light = r.light("light", null, 155, curve(34, 0, 0, 0.05f, 1, 0.9f, 1, 1, 0), 18);
            double angle = Math.PI / 2 * i;
            light.transform().localPosition(new Vector3f(
                    (float) Math.cos(angle) * radius * 0.8f, 2.5f, (float) Math.sin(angle) * radius * 0.8f));
        }
        var at = r.group("sound");
        r.shake(at, 4, 1, 14, 40);
        r.sound(at, 0, 30, SoundEvents.FIRECHARGE_USE.getLocation(), 2.5f, 0.45f);
        r.sound(at, 5, 150, SoundEvents.FIRE_AMBIENT.getLocation(), 3f, 0.7f);
        return r.fx;
    }

    /** Le punte delle dita accese mentre si spara. */
    static FX higan() {
        var r = new MeraRecipes();
        for (int side : new int[]{1, -1}) {
            var finger = r.group(side > 0 ? "right" : "left");
            finger.transform().localPosition(new Vector3f(0.85f, -0.22f, 0.35f * side));
            var flame = r.emitter("flame", finger, smallFlame(), ball(0.03f));
            loop(flame.config, 20, 1.3f, 4, 7);
            flame.config.setStartSpeed(between(0.1f, 0.5f));
            flame.config.setStartSize(size(0.14f, 0.26f));
            flameLife(flame.config);
            r.play(flame, 0, 25);
            var light = r.light("light", finger, 40, NumberFunction.constant(10), 8);
            light.config.setLooping(true);
            r.play(light, 0, 25);
            r.goOut(finger, 25, 0.05f, 4);
        }
        r.holdSections(5, 20);
        return r.fx;
    }

    /** Resta un proiettile: piccolo nel manga, ma lascia una scia lunga e scoppia dove arriva. */
    static FX higanShot() {
        var r = new MeraRecipes();
        int flight = MeraFx.HIGAN_SHOT.travelTicks();
        var travel = r.group("travel");
        var core = r.emitter("core", travel, near(glow(ORANGE)), still());
        burst(core.config, 0, 1, flight);
        core.config.setStartSize(size(0.8f, 0.8f));
        var trail = r.trail("trail", travel, flame(0.5f), ball(0.12f), flight, 12, 4, 8);
        trail.config.setStartSize(size(0.35f, 0.65f));
        flameLife(trail.config);

        var impact = r.group("impact");
        r.blast("pop", impact, flame(0.5f), 0.25f, flight, 10, 6, 11, 1, 3.5f, 0.8f, 1.5f);
        r.sparks("embers", impact, 0.15f, flight, 12, 8, 18, 3, 8, 0.05f, 0.1f);
        r.flashLight(impact, flight, 8, 18, 9);
        r.sound(travel, 0, 10, SoundEvents.BLAZE_SHOOT.getLocation(), 0.6f, 1.6f);
        return r.fx;
    }

    /** Enkai raccoglie il fuoco ai piedi, poi la colonna sale alta come un palazzo e si apre a fungo. */
    static FX hibashira() {
        var r = new MeraRecipes();
        int rise = 6;
        float top = 22;
        var gather = r.emitter("enkai", null, flame(0.45f), ring(10));
        stream(gather.config, rise, 18, 7, 10);
        gather.config.setStartSpeed(between(-26, -18));
        gather.config.setStartSize(size(1.4f, 2.6f));
        flameLife(gather.config);

        var column = r.emitter("column", null, huge(blaze()), disc(4.2f));
        delay(column.config, rise);
        stream(column.config, 30, 12, 12, 17);
        upward(column.config, 24, 34);
        column.config.setStartSize(size(3.4f, 5.6f));
        flameLife(column.config);

        // Le lingue che si avvitano intorno alla colonna.
        var coil = r.emitter("coil", null, huge(flame(0.5f)), ring(5));
        delay(coil.config, rise);
        stream(coil.config, 28, 7, 12, 18);
        upward(coil.config, 18, 26);
        coil.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 6, 0));
        coil.config.setStartSize(size(1.8f, 3.2f));
        flameLife(coil.config);

        var cap = r.emitter("cap", null, blaze(), disc(4));
        cap.transform().localPosition(new Vector3f(0, top, 0));
        delay(cap.config, rise + 12);
        stream(cap.config, 24, 6, 14, 24);
        cap.config.setStartSpeed(between(6, 14));
        cap.config.setStartSize(size(4, 6.5f));
        flameLife(cap.config);

        var smoke = r.emitter("smoke", null, darkSmoke(), disc(6));
        smoke.transform().localPosition(new Vector3f(0, top + 1, 0));
        delay(smoke.config, rise + 14);
        stream(smoke.config, 24, 1.5f, 40, 65);
        smoke.config.setStartSpeed(between(3, 7));
        smoke.config.setStartSize(size(5, 8));

        var embers = r.emitter("embers", null, KilaPresets.SPARKS.create(), disc(6));
        delay(embers.config, rise);
        stream(embers.config, 30, 12, 24, 48);
        upward(embers.config, 10, 28);
        embers.config.setStartSize(size(0.1f, 0.24f));

        r.scorch(null, rise, 6, 70);
        r.shockwave("shockwave", null, rise, 22, 11);
        for (float height : new float[]{2, 13}) {
            var light = r.light("light", null, 48, curve(95, 0, 0, 0.13f, 0.2f, 0.2f, 1, 0.8f, 0.9f, 1, 0), 32);
            light.transform().localPosition(new Vector3f(0, height, 0));
        }
        var at = r.group("sound");
        r.shake(at, rise, 2, 32, 48);
        r.sound(at, rise, 60, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 3f, 0.7f);
        r.sound(at, rise, 60, SoundEvents.FIRECHARGE_USE.getLocation(), 2.5f, 0.4f);
        return r.fx;
    }

    /** Due lance lunghe, una per lato, che poi divampano nel bersaglio. */
    static FX shiranui() {
        var r = new MeraRecipes();
        int flight = MeraFx.SHIRANUI.travelTicks();
        for (int side : new int[]{1, -1}) {
            var travel = r.group("travel");
            var offset = new Vector3f(0, 0, 1.1f * side);
            var lance = r.trail("lance", travel, flame(0.5f), new Box(), flight, 34, 6, 12);
            lance.transform().localPosition(new Vector3f(offset));
            extent(lance.config, 9, 0.2f, 0.2f);
            lance.config.setStartSpeed(between(0, 0.4f));
            lance.config.setStartSize(size(0.7f, 1.2f));
            flameLife(lance.config);

            // La punta: poche fiamme larghe, davanti all'asta.
            var head = r.emitter("head", travel, flame(0.6f), ball(0.35f));
            head.transform().localPosition(new Vector3f(3.5f, 0, 1.1f * side));
            stream(head.config, flight, 8, 3, 6);
            head.config.setStartSize(size(1.2f, 1.9f));
            flameLife(head.config);

            var core = r.emitter("core", travel, glow(ORANGE), new Box());
            core.transform().localPosition(new Vector3f(offset));
            extent(core.config, 8, 0, 0);
            burst(core.config, 0, 16, flight);
            core.config.setStartSize(size(0.5f, 0.5f));

            var embers = r.trail("embers", travel, KilaPresets.SPARKS.create(), ball(0.4f), flight, 14, 14, 30);
            embers.transform().localPosition(new Vector3f(offset));
            embers.config.setStartSpeed(between(0.6f, 2.6f));
            embers.config.setStartSize(size(0.07f, 0.15f));
        }
        var impact = r.group("impact");
        r.blast("burn", impact, blaze(), 1.4f, flight, 44, 10, 22, 2, 7, 1.8f, 3.4f);
        r.sparks("sparks", impact, 0.6f, flight, 70, 16, 36, 5, 16, 0.08f, 0.18f);
        r.flashLight(impact, flight, 18, 70, 24);
        r.shake(impact, flight, 0.9f, 9, 28);
        var at = r.group("sound");
        r.sound(at, 0, 30, SoundEvents.TRIDENT_THROW.value().getLocation(), 1.8f, 0.6f);
        r.sound(at, 0, 30, SoundEvents.BLAZE_SHOOT.getLocation(), 1.6f, 0.8f);
        r.sound(impact, flight, 40, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 1.4f, 1.1f);
        return r.fx;
    }

    /** Uno sciame di lucciole intorno al bersaglio; al tick 26 diventano fuoco e si chiudono su di lui. */
    static FX hotarubi() {
        var r = new MeraRecipes();
        int ignite = 26;
        var impact = r.group("impact");
        for (float radius : new float[]{3.5f, 6.5f}) {
            var fireflies = r.emitter("fireflies", impact, KilaPresets.GLOW.create(), shell(radius));
            ((KilaMaterial) fireflies.config.renderer.getMaterials().getFirst().getMaterial()).color = FIREFLY;
            stream(fireflies.config, 9, radius > 5 ? 17 : 8, ignite - 7, ignite - 3);
            fireflies.config.setStartSpeed(between(-0.6f, 0.6f));
            fireflies.config.setStartSize(size(0.26f, 0.55f));
            fireflies.config.velocityOverLifetime.setEnable(true);
            fireflies.config.velocityOverLifetime.setOrbital(new NumberFunction3(
                    between(-0.5f, 0.5f), between(0.8f, 2f), NumberFunction.constant(0)));
        }
        // Prima di chiudersi ogni lucciola si gonfia e vira all'arancione, come nel manga.
        var swell = r.emitter("swell", impact, glow(ORANGE), shell(6));
        burst(swell.config, ignite - 7, 90, 8);
        swell.config.setStartSize(size(0.8f, 1.5f));
        grow(swell.config);
        fade(swell.config);

        var closing = r.emitter("hidaruma", impact, flame(0.5f), shell(6.5f));
        burst(closing.config, ignite - 4, 90, 0);
        closing.config.setStartLifetime(between(8, 13));
        closing.config.setStartSpeed(between(-16, -10));
        closing.config.setStartSize(size(1.3f, 2.4f));
        flameLife(closing.config);

        r.blast("blast", impact, blaze(), 1.8f, ignite, 60, 12, 26, 3, 12, 2.6f, 4.8f);
        r.blast("smoke", impact, darkSmoke(), 2, ignite + 2, 12, 28, 46, 1.5f, 4, 3, 5);
        r.sparks("sparks", impact, 1.2f, ignite, 110, 18, 42, 6, 20, 0.09f, 0.22f);
        r.shockwave("shockwave", impact, ignite, 18, 10);
        r.scorch(impact, ignite, 5, 60);
        r.light("light", impact, 50, curve(85, 0, 0.08f, 0.4f, 0.12f, 0.52f, 1, 1, 0), 26);
        r.shake(impact, ignite, 1.6f, 14, 36);
        r.sound(impact, 0, 20, SoundEvents.AMETHYST_BLOCK_CHIME.getLocation(), 2.5f, 1.3f);
        r.sound(impact, ignite, 60, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 2.4f, 0.9f);
        return r.fx;
    }

    /** Una croce di fiamme che vola di piatto e lascia una croce alta come una casa dove colpisce. */
    static FX jujika() {
        var r = new MeraRecipes();
        int flight = MeraFx.JUJIKA.travelTicks();
        var travel = r.group("travel");
        r.cross(travel, flight, 9);
        var trail = r.trail("trail", travel, blaze(), ball(0.4f), flight, 7, 7, 13);
        trail.config.setStartSize(size(0.9f, 1.8f));
        flameLife(trail.config);
        r.light("travel_light", travel, flight, NumberFunction.constant(45), 22);

        var impact = r.group("impact");
        for (boolean upright : new boolean[]{true, false}) {
            var bar = r.emitter(upright ? "burn_up" : "burn_side", impact, flame(0.45f), new Box());
            // I bracci si incrociano in alto: chi mira ai piedi del nemico non deve seppellirne metà.
            bar.transform().localPosition(new Vector3f(0, upright ? 6.5f : 9, 0));
            extent(bar.config, 0.8f, upright ? 17 : 0.8f, upright ? 0.8f : 13);
            delay(bar.config, flight);
            stream(bar.config, 18, 18, 10, 18);
            bar.config.setStartSpeed(between(0.5f, 2.2f));
            bar.config.setStartSize(size(2.2f, 3.8f));
            flameLife(bar.config);
        }
        r.blast("blast", impact, blaze(), 1, flight, 30, 8, 16, 3, 9, 2, 3.6f);
        r.sparks("sparks", impact, 1.6f, flight, 100, 18, 40, 6, 20, 0.09f, 0.2f);
        r.shockwave("shockwave", impact, flight, 18, 10);
        r.scorch(impact, flight, 5, 60);
        r.flashLight(impact, flight, 28, 90, 30);
        r.shake(impact, flight, 1.5f, 13, 36);
        r.sound(travel, 0, 30, SoundEvents.BLAZE_SHOOT.getLocation(), 1.8f, 0.6f);
        r.sound(impact, flight, 60, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 2.4f, 0.8f);
        return r.fx;
    }

    /** Spirali di fuoco salgono da Ace e si raccolgono in un sole, dodici blocchi sopra di lui. */
    static FX enteiCharge() {
        var r = new MeraRecipes();
        int windup = 50, loop = 20, all = windup + loop;
        var sun = r.group("sun");
        sun.transform().localPosition(new Vector3f(0, 12, 0));

        var spiral = r.emitter("spiral", null, huge(flame(0.45f)), ring(9));
        spiral.transform().localPosition(new Vector3f(0, -1, 0));
        loop(spiral.config, loop, 9, 16, 22);
        upward(spiral.config, 9, 13);
        spiral.config.velocityOverLifetime.setOrbital(new NumberFunction3(0, 5, 0));
        spiral.config.velocityOverLifetime.setRadial(NumberFunction.constant(-7));
        spiral.config.setStartSize(size(1.2f, 2.4f));
        flameLife(spiral.config);
        r.play(spiral, 0, all);

        var seed = r.emitter("seed", sun, flame(0.4f), shell(2));
        loop(seed.config, loop, 6, 9, 15);
        seed.config.setStartSpeed(between(0.2f, 1));
        seed.config.setStartSize(size(2.2f, 3.6f));
        flameLife(seed.config);
        r.play(seed, 4, 22);

        var middle = r.emitter("middle", sun, blaze(), shell(3.8f));
        loop(middle.config, loop, 9, 9, 15);
        middle.config.setStartSpeed(between(0.2f, 1.2f));
        middle.config.setStartSize(size(2.8f, 4.6f));
        flameLife(middle.config);
        r.play(middle, 18, 24);

        var body = r.emitter("body", sun, blaze(), shell(5.6f));
        loop(body.config, loop, 15, 10, 16);
        body.config.setStartSpeed(between(0.2f, 1.6f));
        body.config.setStartSize(size(3.4f, 5.6f));
        flameLife(body.config);
        r.play(body, 34, all - 34);

        var core = r.emitter("core", sun, glow(new HDRColor(1f, 0.42f, 0.08f, 1f, 0.35f)), still());
        loop(core.config, 5, 0.2f, 10, 10);
        core.config.setStartSpeed(NumberFunction.constant(0));
        core.config.setStartSize(size(16, 16));
        r.play(core, 36, all - 36);

        var gather = r.emitter("gather", sun, KilaPresets.SPARKS.create(), shell(16));
        loop(gather.config, loop, 12, 14, 18);
        gather.config.setStartSpeed(between(-20, -16));
        gather.config.setStartSize(size(0.14f, 0.32f));
        r.play(gather, 0, all);

        var light = r.light("light", sun, 40, NumberFunction.constant(110), 44);
        light.config.setLooping(true);
        r.play(light, 0, all);
        r.sound(sun, 0, all, SoundEvents.FIRE_AMBIENT.getLocation(), 4f, 0.5f);
        r.sound(sun, 34, 36, SoundEvents.FIRECHARGE_USE.getLocation(), 3f, 0.4f);
        r.goOut(sun, all, 5, 40);
        r.shake(sun, 34, 0.7f, 20, 40);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il sole scagliato, e l'esplosione che inghiotte un villaggio. */
    static FX entei() {
        var r = new MeraRecipes();
        int flight = MeraFx.ENTEI.travelTicks();
        var travel = r.group("travel");
        var core = r.emitter("core", travel, huge(glow(new HDRColor(1f, 0.42f, 0.08f, 1f, 0.8f))), still());
        burst(core.config, 0, 1, flight);
        core.config.setStartSize(size(18, 18));
        var body = r.emitter("body", travel, huge(blaze()), shell(5.8f));
        stream(body.config, flight, 12, 7, 12);
        body.config.setStartSpeed(between(0.2f, 1.6f));
        body.config.setStartSize(size(3.6f, 6));
        flameLife(body.config);
        var trail = r.trail("trail", travel, huge(blaze()), ball(4.5f), flight, 6, 10, 20);
        trail.config.setStartSize(size(3, 5.6f));
        flameLife(trail.config);
        var smoke = r.trail("smoke", travel, darkSmoke(), ball(4), flight, 2, 30, 52);
        smoke.config.setStartSize(size(4.5f, 8));
        r.light("travel_light", travel, flight, NumberFunction.constant(130), 50);

        var impact = r.group("impact");
        var flash = r.emitter("flash", impact, glow(new HDRColor(1f, 0.65f, 0.3f, 1f, 2.5f)), still());
        burst(flash.config, flight, 1, 9);
        flash.config.setStartSize(size(52, 52));
        fade(flash.config);
        r.blast("blast", impact, huge(blaze()), 7, flight, 80, 18, 44, 6, 26, 6, 11);
        // La cupola che resta in piedi mentre l'onda si allarga.
        var dome = r.emitter("dome", impact, huge(blaze()), shell(12));
        delay(dome.config, flight + 3);
        stream(dome.config, 20, 5.5f, 16, 30);
        dome.config.setStartSpeed(between(1, 5));
        dome.config.setStartSize(size(5, 8.5f));
        flameLife(dome.config);
        r.blast("blast_smoke", impact, darkSmoke(), 9, flight + 4, 26, 60, 110, 3, 10, 8, 13);
        r.sparks("sparks", impact, 5, flight, 260, 34, 90, 14, 46, 0.18f, 0.5f);
        r.shockwave("shockwave", impact, flight, 70, 20);
        r.shockwave("shockwave_late", impact, flight + 6, 46, 18);
        r.scorch(impact, flight, 16, 130);
        r.light("light", impact, flight + 60, curve(220, (float) flight / (flight + 60), 0, 0.42f, 1, 1, 0), 70);
        r.shake(impact, flight, 4, 42, 110);
        r.sound(travel, 0, 60, SoundEvents.BLAZE_SHOOT.getLocation(), 4f, 0.3f);
        r.sound(impact, flight, 120, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 8f, 0.4f);
        r.sound(impact, flight + 4, 120, SoundEvents.LIGHTNING_BOLT_THUNDER.getLocation(), 6f, 0.5f);
        return r.fx;
    }

    /** Un muro di fuoco enorme che gira davanti a chi lo tiene; al centro resta rado, per vederci attraverso. */
    static FX kyokaen() {
        var r = new MeraRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var mirror = r.group("mirror");
        mirror.transform().localPosition(new Vector3f(5, 1.5f, 0));
        // Il cerchio nasce orizzontale: così sta di fronte allo sguardo.
        mirror.transform().localRotation(new Quaternionf().rotateZ((float) Math.toRadians(-90)));

        var rim = r.emitter("rim", mirror, near(flame(0.4f)), ring(6));
        loop(rim.config, loop, 15, 9, 15);
        rim.config.setStartSpeed(between(-0.8f, 0.8f));
        rim.config.setStartSize(size(1.8f, 3.2f));
        flameLife(rim.config);
        spin(rim.config, 4);
        r.play(rim, 0, all);

        var arms = r.emitter("arms", mirror, near(flame(0.35f)), ring(4));
        loop(arms.config, loop, 7, 8, 13);
        arms.config.setStartSpeed(between(-0.5f, 0.5f));
        arms.config.setStartSize(size(1.3f, 2.4f));
        flameLife(arms.config);
        spin(arms.config, 5);
        r.play(arms, 0, all);

        var veil = r.emitter("veil", mirror, near(flame(0.25f)), disc(3.4f));
        loop(veil.config, loop, 2.5f, 7, 11);
        veil.config.setStartSpeed(NumberFunction.constant(0));
        veil.config.setStartSize(size(0.8f, 1.6f));
        flameLife(veil.config);
        spin(veil.config, 5);
        r.play(veil, windup, loop);

        var embers = r.emitter("embers", mirror, near(KilaPresets.SPARKS.create()), ring(6.4f));
        loop(embers.config, loop, 6, 12, 24);
        embers.config.setStartSpeed(between(1, 5));
        embers.config.setStartSize(size(0.08f, 0.16f));
        spin(embers.config, 3);
        r.play(embers, 0, all);

        var light = r.light("light", mirror, 40, NumberFunction.constant(55), 24);
        light.config.setLooping(true);
        r.play(light, 0, all);
        r.sound(mirror, 0, all, SoundEvents.FIRE_AMBIENT.getLocation(), 3f, 0.7f);
        r.sound(mirror, 0, 20, SoundEvents.FIRECHARGE_USE.getLocation(), 2f, 0.5f);
        r.goOut(mirror, all, 5, 40);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Le fiamme sull'artiglio durante la presa, poi il soffio del drago che scaraventa via. */
    static FX kaenRyuo() {
        var r = new MeraRecipes();
        int throwAt = 10;
        var claw = r.group("claw");
        claw.transform().localPosition(new Vector3f(1.1f, -0.25f, 0.2f));
        for (int finger = -1; finger <= 1; finger++) {
            var talon = r.emitter("talon", claw, smallFlame(), ball(0.08f));
            talon.transform().localPosition(new Vector3f(0, 0.24f * finger, 0.1f * Math.abs(finger)));
            stream(talon.config, throwAt, 3, 5, 9);
            talon.config.setStartSpeed(between(0.3f, 1.2f));
            talon.config.setStartSize(size(0.3f, 0.55f));
            flameLife(talon.config);
        }
        // Le fiamme si avvitano intorno alla presa, mentre il nemico gira.
        var whirl = r.emitter("whirl", claw, flame(0.45f), ring(1.8f));
        stream(whirl.config, throwAt, 6, 6, 10);
        whirl.config.setStartSize(size(0.7f, 1.3f));
        flameLife(whirl.config);
        spin(whirl.config, 12);

        var breath = r.jet("dragon", claw, blaze(), 13, 0.6f, 9, 16, 9, 16, 18, 40, 2, 4);
        delay(breath.config, throwAt);
        var heart = r.jet("heart", claw, flame(0.6f), 5, 0.3f, 8, 8, 8, 13, 26, 44, 1.4f, 2.6f);
        delay(heart.config, throwAt);
        var embers = r.jet("embers", claw, KilaPresets.SPARKS.create(), 20, 0.5f, 8, 16, 16, 34, 14, 36, 0.08f, 0.18f);
        delay(embers.config, throwAt);
        r.shockwave("shockwave", claw, throwAt, 14, 9);
        r.light("light", claw, throwAt + 20, curve(80, 0, 0.2f, 0.3f, 0.25f, 0.36f, 1, 1, 0), 26);
        r.shake(claw, throwAt, 1.8f, 14, 30);
        r.sound(claw, 0, 20, SoundEvents.FIRECHARGE_USE.getLocation(), 1.4f, 1);
        r.sound(claw, throwAt, 60, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 2.2f, 0.9f);
        r.sound(claw, throwAt, 60, SoundEvents.ENDER_DRAGON_GROWL.getLocation(), 0.8f, 1.3f);
        return r.fx;
    }

    static FX otebisha() {
        return jetFrom(1);
    }

    static FX otebishaLeft() {
        return jetFrom(-1);
    }

    /** Un getto teso che parte dalla mano destra o sinistra. */
    private static FX jetFrom(int side) {
        var r = new MeraRecipes();
        int flight = MeraFx.OTEBISHA.travelTicks();
        var hand = r.group("hand");
        hand.transform().localPosition(new Vector3f(0.6f, -0.3f, 0.4f * side));
        r.jet("muzzle", hand, flame(0.5f), 9, 0.3f, 9, 9, 8, 13, 18, 36, 1.2f, 2.4f);

        var travel = r.group("travel");
        r.comet(travel, flight, 1.3f, 0.5f);
        r.light("travel_light", travel, flight, NumberFunction.constant(50), 22);

        var impact = r.group("impact");
        r.blast("blast", impact, blaze(), 1.6f, flight, 46, 10, 22, 3, 10, 2.4f, 4.4f);
        r.blast("smoke", impact, darkSmoke(), 1.6f, flight + 2, 8, 26, 42, 1, 3, 2.6f, 4.4f);
        r.sparks("sparks", impact, 1, flight, 70, 16, 38, 5, 18, 0.08f, 0.2f);
        r.shockwave("shockwave", impact, flight, 14, 9);
        r.scorch(impact, flight, 3.5f, 50);
        r.flashLight(impact, flight, 18, 80, 26);
        r.shake(impact, flight, 1.2f, 11, 32);
        r.sound(hand, 0, 30, SoundEvents.BLAZE_SHOOT.getLocation(), 1.8f, side > 0 ? 0.7f : 0.55f);
        r.sound(impact, flight, 60, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 1.8f, 1);
        return r.fx;
    }

    /** Il corpo diventa fiamma per un attimo dove passa un colpo. */
    static FX fireBody() {
        var r = new MeraRecipes();
        var body = r.group("body");
        body.transform().localPosition(new Vector3f(0, -0.6f, 0));
        r.blast("flames", body, flame(0.6f), 0.35f, 0, 12, 6, 12, 0.3f, 1.4f, 0.4f, 0.8f);
        r.sparks("embers", body, 0.35f, 0, 10, 8, 18, 0.6f, 2, 0.04f, 0.08f);
        r.sound(body, 0, 15, SoundEvents.FIRECHARGE_USE.getLocation(), 0.4f, 1.6f);
        return r.fx;
    }

    /** Le scintille di quando si lascia il tasto: senza nulla dentro, Photon scarterebbe la sezione di rilascio. */
    private void goOut(IFXObject parent, int releaseAt, float radius, int count) {
        var out = emitter("go_out", parent, near(KilaPresets.SPARKS.create()), ball(radius));
        burst(out.config, 0, count, 0);
        out.config.setStartLifetime(between(6, 14));
        out.config.setStartSpeed(between(0.5f, 2));
        out.config.setStartSize(size(0.04f, 0.08f));
        play(out, releaseAt, 8);
    }

    /** Una testa di fuoco in volo con la sua coda: la misura è circa metà del diametro. */
    private void comet(IFXObject travel, int flight, float radius, float brightness) {
        var core = emitter("core", travel, glow(new HDRColor(1f, 0.55f, 0.15f, 1f, 2f)), still());
        burst(core.config, 0, 1, flight);
        core.config.setStartSize(size(radius * 3.4f, radius * 3.4f));
        // A questa velocità fra un tick e l'altro passano più di sei blocchi: si nasce lungo tutto il tratto, o la coda si spezza.
        var body = trail("body", travel, blaze(), new Box(), flight, 14, 9, 18);
        body.transform().localPosition(new Vector3f(-3, 0, 0));
        extent(body.config, 7, radius, radius);
        body.config.setStartSpeed(between(0.2f, 1.2f));
        body.config.setStartSize(size(radius * 2, radius * 3.2f));
        flameLife(body.config);
        var head = trail("head", travel, flame(brightness), new Box(), flight, 12, 6, 12);
        head.transform().localPosition(new Vector3f(-3, 0, 0));
        extent(head.config, 7, radius * 1.4f, radius * 1.4f);
        head.config.setStartSpeed(between(0.3f, 1.8f));
        head.config.setStartSize(size(radius * 1.3f, radius * 2.3f));
        flameLife(head.config);
        var smoke = trail("trail_smoke", travel, darkSmoke(), ball(radius * 0.5f), flight, 2, 24, 40);
        smoke.config.setStartSize(size(radius * 1.4f, radius * 2.4f));
        var embers = trail("embers", travel, KilaPresets.SPARKS.create(), ball(radius), flight, 12, 14, 32);
        embers.config.setStartSpeed(between(0.6f, 3.5f));
        embers.config.setStartSize(size(0.07f, 0.16f));
    }

    private void cross(IFXObject parent, int flight, float size) {
        for (boolean upright : new boolean[]{true, false}) {
            var bar = emitter(upright ? "bar_up" : "bar_side", parent, flame(0.5f), new Box());
            extent(bar.config, 0.3f, upright ? size : 0.3f, upright ? 0.3f : size);
            stream(bar.config, flight, 30, 3, 6);
            bar.config.setStartSpeed(between(0, 0.3f));
            bar.config.setStartSize(size(0.9f, 1.5f));
            flameLife(bar.config);
        }
    }

    /** Un cono di particelle in avanti. */
    private ParticleEmitter jet(String name, IFXObject parent, KilaMaterial material, float angle, float radius,
                                int duration, float perTick, float minLife, float maxLife,
                                float minSpeed, float maxSpeed, float minSize, float maxSize) {
        var cone = new Cone();
        cone.setAngle(angle);
        cone.setRadius(radius);
        var jet = emitter(name, parent, material, cone);
        jet.transform().localRotation(new Quaternionf().rotateZ((float) Math.toRadians(-90)));
        stream(jet.config, duration, perTick, minLife, maxLife);
        jet.config.setStartSpeed(between(minSpeed, maxSpeed));
        jet.config.setStartSize(size(minSize, maxSize));
        flameLife(jet.config);
        return jet;
    }

    /** Ciò che un oggetto in volo si lascia dietro. */
    private ParticleEmitter trail(String name, IFXObject travel, KilaMaterial material, IShape shape,
                                  int flight, float perTick, float minLife, float maxLife) {
        var trail = emitter(name, travel, material, shape);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(trail.config, flight, perTick, minLife, maxLife);
        trail.config.setStartSpeed(between(0.1f, 0.8f));
        return trail;
    }

    private void blast(String name, IFXObject parent, KilaMaterial material, float radius, int at, int count,
                       float minLife, float maxLife, float minSpeed, float maxSpeed, float minSize, float maxSize) {
        var blast = emitter(name, parent, material, ball(radius));
        burst(blast.config, at, count, 0);
        blast.config.setStartLifetime(between(minLife, maxLife));
        blast.config.setStartSpeed(between(minSpeed, maxSpeed));
        blast.config.setStartSize(size(minSize, maxSize));
        flameLife(blast.config);
    }

    private void sparks(String name, IFXObject parent, float radius, int at, int count, float minLife, float maxLife,
                        float minSpeed, float maxSpeed, float minSize, float maxSize) {
        var sparks = emitter(name, parent, KilaPresets.SPARKS.create(), ball(radius));
        burst(sparks.config, at, count, 0);
        sparks.config.setStartLifetime(between(minLife, maxLife));
        sparks.config.setStartSpeed(between(minSpeed, maxSpeed));
        sparks.config.setStartSize(size(minSize, maxSize));
        weight(sparks.config, 0.7f);
    }

    private static void spin(ParticleConfig config, float radiansPerSecond) {
        config.velocityOverLifetime.setEnable(true);
        config.velocityOverLifetime.setOrbital(new NumberFunction3(0, radiansPerSecond, 0));
    }
}
