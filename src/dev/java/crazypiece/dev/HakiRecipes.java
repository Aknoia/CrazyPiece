package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Cone;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import crazypiece.haki.HakiFx;
import net.minecraft.sounds.SoundEvents;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Gli effetti dell'Ambizione. Tre firme, tutte lontane dal fuoco: nero lucido e viola per l'Armatura, onde celesti e
 * silenziose per la Percezione, fulmini neri orlati di rosso per il Re.
 */
final class HakiRecipes extends FxRecipe {
    private static final HDRColor CRIMSON = new HDRColor(1f, 0.1f, 0.16f, 1f, 2f);
    private static final HDRColor VIOLET = new HDRColor(0.6f, 0.45f, 1f, 1f, 1.6f);
    private static final HDRColor SKY = new HDRColor(0.62f, 0.82f, 1f, 1f, 1.4f);
    private static final HDRColor WHITE = new HDRColor(0.95f, 0.92f, 1f, 1f, 2f);

    private HakiRecipes() {
        super("haki_bolts");
    }

    // ---- comuni ----

    /** La volontà che esce per la prima volta. */
    static FX awaken() {
        var r = new HakiRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        r.flat(r.ring("ring", body, wave(SKY), 0, 16, 16));
        r.flat(r.ring("dark_ring", body, darkWave(), 4, 22, 18));
        r.streaks("rise", body, sparks(WHITE), disc(1.1f), 0, 24, 3, 3, 9, 0.05f, 0.12f);
        r.bolts("bolts", body, shell(1.1f), 2, 9, 0.8f, 1.9f);
        r.mist("mist", body, ball(0.6f), 0, 16, 14, 26, 1, 4, 1, 1.9f);
        r.colorLight("light", body, VIOLET, 26, curve(45, 0, 0, 0.1f, 1, 1, 0), 14);
        r.sound(body, 0, 40, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 2, 0.7f);
        r.sound(body, 2, 60, SoundEvents.BEACON_ACTIVATE.getLocation(), 1, 0.6f);
        r.shake(body, 0, 0.6f, 10, 10);
        return r.fx;
    }

    /** Il nero si stacca a scaglie e cade: il corpo resta scoperto. */
    static FX exhausted() {
        var r = new HakiRecipes();
        var body = r.at("body", null, 0, -0.8f, 0);
        var flakes = r.emitter("flakes", body, near(ink(0.95f)), ball(0.55f));
        burst(flakes.config, 0, 34, 0);
        flakes.config.setStartLifetime(between(16, 30));
        flakes.config.setStartSpeed(between(0.4f, 1.6f));
        flakes.config.setStartSize(size(0.06f, 0.17f));
        weight(flakes.config, 0.45f);
        r.mist("mist", body, ball(0.45f), 0, 12, 18, 30, 0.3f, 1.1f, 0.6f, 1.2f);
        r.sound(body, 0, 40, SoundEvents.BEACON_DEACTIVATE.getLocation(), 1, 0.8f);
        r.sound(body, 0, 20, SoundEvents.GLASS_BREAK.getLocation(), 0.5f, 0.5f);
        return r.fx;
    }

    /** Il corpo steso di chi sviene: la schiuma alla bocca, come nel manga. */
    static FX unconscious() {
        var r = new HakiRecipes();
        int windup = 1, loop = 20;
        var ground = r.at("ground", null, 0, -1.2f, 0);
        var foam = r.emitter("foam", ground, near(glow(new HDRColor(0.8f, 0.9f, 1f, 0.6f, 0.7f))), ball(0.55f));
        loop(foam.config, loop, 0.6f, 14, 24);
        upward(foam.config, 0.3f, 0.8f);
        foam.config.setStartSize(size(0.06f, 0.15f));
        fade(foam.config);
        r.play(foam, 0, windup + loop);
        r.goOut(ground, windup + loop, 6);
        r.holdSections(windup, loop);
        return r.fx;
    }

    // ---- Armatura ----

    /** Il nero sale dai pugni alle spalle, con un riflesso di metallo. */
    static FX coat() {
        var r = new HakiRecipes();
        for (float side : new float[]{-0.38f, 0.38f}) {
            var arm = r.at("arm", null, 0.05f, -0.75f, side);
            var climb = r.emitter("climb", arm, near(ink(0.9f)), ball(0.16f));
            stream(climb.config, 8, 4, 7, 13);
            upward(climb.config, 0.8f, 2.4f);
            climb.config.setStartSize(size(0.16f, 0.34f));
            fade(climb.config);
            r.pop("shine", arm, near(glow(WHITE)), 7, 5, 0.9f);
            r.streaks("glints", arm, near(sparks(VIOLET)), ball(0.2f), 6, 9, 2, 0.8f, 2.6f, 0.03f, 0.06f);
        }
        var chest = r.at("chest", null, 0, -0.6f, 0);
        r.ring("ring", chest, darkWave(), 6, 3.6f, 9);
        r.colorLight("light", chest, VIOLET, 14, curve(16, 0, 0, 0.5f, 1, 1, 0), 7);
        r.sound(chest, 0, 20, SoundEvents.ARMOR_EQUIP_NETHERITE.value().getLocation(), 1.4f, 0.6f);
        r.sound(chest, 6, 20, SoundEvents.ANVIL_LAND.getLocation(), 0.3f, 1.7f);
        return r.fx;
    }

    /** Il colpo di un corpo rivestito, dato o parato. X entra nel bersaglio. */
    static FX impact() {
        var r = new HakiRecipes();
        var hit = r.group("hit");
        r.across(r.ring("ring", hit, darkWave(), 0, 3.4f, 7));
        r.across(r.ring("bright_ring", hit, wave(VIOLET), 1, 2.4f, 6));
        r.pop("flash", hit, glow(WHITE), 0, 3, 1.3f);
        r.mist("shards", hit, ball(0.12f), 0, 9, 7, 13, 2, 6, 0.14f, 0.36f);
        r.streaks("sparks", hit, sparks(WHITE), ball(0.1f), 0, 12, 2, 3, 9, 0.03f, 0.07f);
        r.colorLight("light", hit, VIOLET, 7, curve(22, 0, 1, 1, 0), 7);
        r.sound(hit, 0, 20, SoundEvents.NETHERITE_BLOCK_HIT.getLocation(), 1.6f, 0.6f);
        r.sound(hit, 0, 20, SoundEvents.PLAYER_ATTACK_CRIT.getLocation(), 0.9f, 0.6f);
        r.shake(hit, 0, 0.35f, 4, 6);
        return r.fx;
    }

    /** L'Ambizione scorre verso il palmo teso. */
    static FX emissionCharge() {
        var r = new HakiRecipes();
        int windup = 15, loop = 20, all = windup + loop;
        var palm = r.at("palm", null, 0.95f, -0.32f, 0.3f);
        var flow = r.emitter("flow", palm, near(ink(0.8f)), shell(0.85f));
        loop(flow.config, loop, 2.4f, 7, 9);
        flow.config.setStartSpeed(between(-2.3f, -1.8f));
        flow.config.setStartSize(size(0.1f, 0.22f));
        flow.config.velocityOverLifetime.setEnable(true);
        flow.config.velocityOverLifetime.setOrbital(new NumberFunction3(5, 0, 0));
        r.play(flow, 0, all);

        var core = r.emitter("core", palm, near(ink(0.95f)), ball(0.05f));
        loop(core.config, loop, 1.2f, 4, 7);
        core.config.setStartSize(size(0.2f, 0.34f));
        r.play(core, 6, all - 6);

        var rim = r.across(r.emitter("rim", palm, near(wave(VIOLET)), still()));
        loop(rim.config, loop, 0.25f, 7, 9);
        rim.config.setStartSpeed(NumberFunction.constant(0));
        rim.config.setStartSize(size(0.9f, 1.1f));
        shrink(rim.config);
        r.play(rim, windup, loop);

        var light = r.colorLight("light", palm, VIOLET, 40, NumberFunction.constant(8), 6);
        light.config.setLooping(true);
        r.play(light, 0, all);
        r.sound(palm, 0, all, SoundEvents.BEACON_AMBIENT.getLocation(), 1.2f, 0.7f);
        r.goOut(palm, all, 5);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** L'onda che parte dal palmo: anelli scuri uno dietro l'altro, e l'aria che si piega. */
    static FX emission() {
        var r = new HakiRecipes();
        int flight = HakiFx.EMISSION.travelTicks();
        var travel = r.group("travel");
        var rings = r.across(r.emitter("rings", travel, darkWave(), still()));
        rings.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(rings.config, flight, 1.5f, 8, 11);
        rings.config.setStartSpeed(NumberFunction.constant(0));
        rings.config.setStartSize(size(2.4f, 3.6f));
        grow(rings.config);
        fade(rings.config);
        var haze = r.emitter("haze", travel, KilaPresets.HEAT_HAZE.create(), ball(0.4f));
        haze.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(haze.config, flight, 2, 8, 12);
        haze.config.setStartSpeed(NumberFunction.constant(0));
        haze.config.setStartSize(size(2.2f, 3.4f));
        var tail = r.emitter("tail", travel, ink(0.8f), ball(0.35f));
        tail.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(tail.config, flight, 9, 6, 12);
        tail.config.setStartSpeed(between(0.2f, 1.2f));
        tail.config.setStartSize(size(0.3f, 0.7f));
        fade(tail.config);

        var impact = r.group("impact");
        r.across(r.ring("ring", impact, darkWave(), flight, 7, 10));
        r.across(r.ring("bright_ring", impact, wave(VIOLET), flight + 1, 5, 9));
        r.mist("burst", impact, ball(0.3f), flight, 22, 8, 16, 3, 9, 0.4f, 0.9f);
        r.streaks("sparks", impact, sparks(WHITE), ball(0.3f), flight, 20, 2, 5, 14, 0.04f, 0.09f);
        r.colorLight("light", impact, VIOLET, flight + 12, curve(35, 0, 0, 0.24f, 0, 0.26f, 1, 1, 0), 12);
        r.shake(impact, flight, 0.7f, 7, 12);
        r.sound(travel, 0, 30, SoundEvents.PLAYER_ATTACK_SWEEP.getLocation(), 1.5f, 0.5f);
        r.sound(impact, flight, 30, SoundEvents.WARDEN_ATTACK_IMPACT.getLocation(), 1.8f, 0.7f);
        return r.fx;
    }

    /** Il rosso scende dalle spalle ai pugni, sopra il nero. */
    static FX internalCoat() {
        var r = new HakiRecipes();
        for (float side : new float[]{-0.38f, 0.38f}) {
            var arm = r.at("arm", null, 0.35f, -0.5f, side);
            var flow = r.emitter("flow", arm, near(glow(new HDRColor(1f, 0.08f, 0.12f, 0.8f, 0.8f))), ball(0.18f));
            stream(flow.config, 9, 3, 5, 10);
            flow.config.setStartSpeed(between(0.1f, 0.6f));
            flow.config.setStartSize(size(0.12f, 0.28f));
            fade(flow.config);
            r.bolts("bolts", arm, ball(0.2f), 3, 4, 0.35f, 0.7f);
        }
        var chest = r.at("chest", null, 0.2f, -0.6f, 0);
        r.ring("ring", chest, wave(CRIMSON), 4, 2.4f, 8);
        r.colorLight("light", chest, CRIMSON, 14, curve(16, 0, 0, 0.4f, 1, 1, 0), 7);
        r.sound(chest, 0, 20, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 1.5f, 1.3f);
        r.sound(chest, 3, 20, SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation(), 0.3f, 1.8f);
        return r.fx;
    }

    /** L'Ambizione entra nel bersaglio, cresce dentro ed esce dall'altra parte. X va oltre il bersaglio. */
    static FX internal() {
        var r = new HakiRecipes();
        int out = HakiFx.INTERNAL_DELAY;
        var inside = r.group("impact");
        r.across(r.ring("touch", inside, darkWave(), 0, 1.6f, 6));
        var swell = r.emitter("swell", inside, near(glow(CRIMSON)), ball(0.12f));
        stream(swell.config, out, 1.4f, 4, 6);
        swell.config.setStartSpeed(NumberFunction.constant(0));
        swell.config.setStartSize(size(0.5f, 1.1f));
        fade(swell.config);
        r.bolts("cracks", inside, ball(0.35f), 1, 7, 0.6f, 1.2f);

        var cone = new Cone();
        cone.setAngle(22);
        cone.setRadius(0.25f);
        var through = r.emitter("through", inside, ink(0.9f), cone);
        through.transform().localRotation(new Quaternionf().rotateZ((float) Math.toRadians(-90)));
        burst(through.config, out, 26, 0);
        through.config.setStartLifetime(between(7, 15));
        through.config.setStartSpeed(between(6, 20));
        through.config.setStartSize(size(0.25f, 0.7f));
        fade(through.config);
        r.across(r.ring("ring", inside, darkWave(), out, 6, 9));
        r.across(r.ring("bright_ring", inside, wave(CRIMSON), out, 4, 8));
        r.pop("flash", inside, glow(CRIMSON), out, 4, 2.2f);
        r.bolts("burst_bolts", inside, ball(0.5f), out, 8, 0.9f, 2);
        r.colorLight("light", inside, CRIMSON, 20, curve(40, 0, 0.1f, 0.38f, 0.3f, 0.42f, 1, 1, 0), 10);
        r.shake(inside, out, 0.8f, 7, 10);
        r.sound(inside, 0, 20, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 1.5f, 1.2f);
        r.sound(inside, out, 30, SoundEvents.WARDEN_ATTACK_IMPACT.getLocation(), 2, 0.5f);
        r.sound(inside, out, 20, SoundEvents.NETHERITE_BLOCK_BREAK.getLocation(), 1.5f, 0.6f);
        return r.fx;
    }

    // ---- Percezione ----

    /** I sensi si allargano: tre onde sottili che corrono sul terreno. */
    static FX observation() {
        var r = new HakiRecipes();
        var feet = r.at("feet", null, 0, -1.45f, 0);
        for (int wave = 0; wave < 3; wave++) {
            r.flat(r.ring("wave", feet, wave(SKY), wave * 5, 18 + 6 * wave, 20));
        }
        r.colorLight("light", feet, SKY, 24, curve(14, 0, 0, 0.2f, 1, 1, 0), 12);
        r.sound(feet, 0, 60, SoundEvents.AMETHYST_BLOCK_RESONATE.getLocation(), 1.5f, 0.6f);
        r.sound(feet, 0, 30, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 0.8f, 1.3f);
        return r.fx;
    }

    /** Il corpo non c'è più dove arriva il colpo: resta una scia chiara. */
    static FX dodge() {
        var r = new HakiRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        var ghost = r.emitter("ghost", body, near(glow(new HDRColor(0.6f, 0.8f, 1f, 0.5f, 0.8f))), ball(0.35f));
        ghost.config.setSimulationSpace(ParticleConfig.Space.World);
        extent(ghost.config, 0.5f, 2.2f, 0.7f);
        stream(ghost.config, 5, 6, 6, 11);
        ghost.config.setStartSpeed(NumberFunction.constant(0));
        ghost.config.setStartSize(size(0.25f, 0.55f));
        fade(ghost.config);
        r.ring("ring", body, wave(SKY), 0, 3.2f, 8);
        r.sound(body, 0, 20, SoundEvents.PLAYER_ATTACK_SWEEP.getLocation(), 1, 1.7f);
        r.sound(body, 0, 20, SoundEvents.AMETHYST_BLOCK_CHIME.getLocation(), 0.8f, 1.5f);
        return r.fx;
    }

    /** La visione di un colpo che non è ancora arrivato: una scia sottile e un segno che si chiude. */
    static FX foresight() {
        var r = new HakiRecipes();
        int flight = HakiFx.FORESIGHT.travelTicks();
        var travel = r.group("travel");
        var line = r.emitter("line", travel, near(glow(CRIMSON)), still());
        line.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(line.config, flight, 14, 9, 12);
        line.config.setStartSpeed(NumberFunction.constant(0));
        line.config.setStartSize(size(0.08f, 0.14f));
        fade(line.config);
        var impact = r.group("impact");
        // Il colpo arriva spesso davanti agli occhi: un segno più grande o più acceso coprirebbe tutta la vista.
        var faint = new HDRColor(1f, 0.1f, 0.16f, 0.8f, 0.6f);
        var mark = r.emitter("mark", impact, near(wave(faint)), still());
        burst(mark.config, flight - 2, 1, 11);
        mark.config.setStartSize(size(0.42f, 0.42f));
        shrink(mark.config);
        r.pop("point", impact, near(glow(faint)), flight, 9, 0.07f);
        r.sound(impact, 0, 20, SoundEvents.AMETHYST_BLOCK_CHIME.getLocation(), 0.7f, 0.6f);
        return r.fx;
    }

    // ---- Re conquistatore ----

    /** La pressione prima dello scoppio: la polvere si alza e i primi fulmini corrono intorno al corpo. */
    static FX conquerorCharge() {
        var r = new HakiRecipes();
        int windup = 25, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.7f, 0);
        var feet = r.at("feet", null, 0, -1.5f, 0);
        var dust = r.emitter("dust", feet, ink(0.55f), ring(1.6f));
        loop(dust.config, loop, 2.2f, 14, 24);
        upward(dust.config, 0.6f, 2);
        dust.config.setStartSize(size(0.4f, 0.9f));
        fade(dust.config);
        r.play(dust, 0, all);
        var rubble = r.emitter("rubble", feet, near(ink(1)), disc(2.4f));
        loop(rubble.config, loop, 1.6f, 16, 28);
        upward(rubble.config, 0.8f, 2.6f);
        rubble.config.setStartSize(size(0.05f, 0.14f));
        r.play(rubble, 6, all - 6);
        var first = r.crackle("first_bolts", body, shell(0.95f), loop, 0.35f, 0.6f, 1.3f);
        r.play(first, 5, windup - 5);
        var bolts = r.crackle("bolts", body, shell(1.35f), loop, 0.9f, 0.9f, 2.4f);
        r.play(bolts, windup, loop);
        var pulse = r.flat(r.emitter("pulse", feet, darkWave(), still()));
        loop(pulse.config, loop, 0.1f, 12, 12);
        pulse.config.setStartSpeed(NumberFunction.constant(0));
        pulse.config.setStartSize(size(6, 7));
        grow(pulse.config);
        fade(pulse.config);
        r.play(pulse, windup, loop);
        var light = r.colorLight("light", body, CRIMSON, 40, NumberFunction.constant(16), 11);
        light.config.setLooping(true);
        r.play(light, 4, all - 4);
        r.sound(feet, 0, all, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 2.5f, 0.6f);
        r.sound(feet, windup, loop, SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation(), 0.4f, 1.6f);
        r.goOut(body, all, 8);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Lo scoppio di volontà, disegnato per un raggio di 24 blocchi. */
    static FX conqueror() {
        var r = new HakiRecipes();
        var body = r.at("body", null, 0, 1.2f, 0);
        r.flat(r.ring("front", body, huge(darkWave()), 0, 62, 13));
        r.flat(r.ring("red_front", body, huge(wave(CRIMSON)), 1, 56, 14));
        r.flat(r.ring("second", body, huge(darkWave()), 6, 50, 15));
        r.ring("sphere", body, huge(darkWave()), 0, 34, 11);
        var haze = r.emitter("haze", body, KilaPresets.HEAT_HAZE.create(), shell(2));
        burst(haze.config, 0, 26, 0);
        haze.config.setStartLifetime(between(10, 15));
        haze.config.setStartSpeed(between(24, 40));
        haze.config.setStartSize(size(4, 7));

        // La polvere spinta via radente al terreno, in ogni direzione.
        var dust = r.emitter("dust", body, huge(ink(0.6f)), ring(2));
        dust.transform().localPosition(new Vector3f(0, -0.9f, 0));
        burst(dust.config, 0, 90, 0);
        dust.config.setStartLifetime(between(14, 26));
        dust.config.setStartSpeed(between(10, 32));
        dust.config.setStartSize(size(1, 2.6f));
        fade(dust.config);

        r.largeBolts("bolts", body, shell(5), 0, 20, 5, 11);
        r.largeBolts("far_bolts", body, shell(12), 4, 20, 6, 13);
        r.bolts("near_bolts", body, shell(1.6f), 0, 14, 1.4f, 3);
        r.colorLight("light", body, CRIMSON, 24, curve(110, 0, 0, 0.05f, 1, 0.3f, 0.35f, 0.4f, 0.7f, 1, 0), 34);
        r.shake(body, 0, 1.8f, 24, 40);
        r.sound(body, 0, 60, SoundEvents.WARDEN_SONIC_BOOM.getLocation(), 3, 0.6f);
        r.sound(body, 0, 80, SoundEvents.LIGHTNING_BOLT_THUNDER.getLocation(), 2, 0.6f);
        return r.fx;
    }

    /** Due volontà da re che si toccano: X va da una all'altra. */
    static FX kingClash() {
        var r = new HakiRecipes();
        var middle = r.group("middle");
        r.across(r.ring("wall", middle, darkWave(), 0, 20, 12));
        r.across(r.ring("red_wall", middle, wave(CRIMSON), 1, 16, 12));
        r.flat(r.ring("ground", middle, darkWave(), 3, 28, 14));
        r.pop("flash", middle, glow(WHITE), 0, 4, 5);
        r.pop("red_flash", middle, glow(CRIMSON), 1, 10, 4);
        r.mist("core", middle, ball(0.6f), 0, 26, 8, 18, 3, 11, 0.7f, 1.7f);
        r.largeBolts("bolts", middle, shell(2.2f), 0, 9, 3, 7.5f);
        r.largeBolts("late_bolts", middle, shell(4), 5, 8, 4, 9);
        r.streaks("sparks", middle, sparks(CRIMSON), ball(0.5f), 0, 44, 3, 8, 26, 0.06f, 0.14f);
        r.colorLight("light", middle, CRIMSON, 22, curve(90, 0, 1, 0.25f, 0.3f, 0.35f, 0.8f, 1, 0), 26);
        r.shake(middle, 0, 1.4f, 20, 26);
        r.sound(middle, 0, 60, SoundEvents.LIGHTNING_BOLT_THUNDER.getLocation(), 2, 0.9f);
        r.sound(middle, 0, 40, SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation(), 2, 0.6f);
        r.sound(middle, 0, 40, SoundEvents.WARDEN_ATTACK_IMPACT.getLocation(), 2, 0.4f);
        return r.fx;
    }

    static FX kingCoatStart() {
        var r = new HakiRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        r.ring("ring", body, darkWave(), 0, 7, 9);
        r.ring("red_ring", body, wave(CRIMSON), 1, 5.5f, 9);
        r.bolts("bolts", body, shell(0.9f), 0, 16, 1, 2.8f);
        r.mist("mist", body, ball(0.5f), 0, 14, 9, 18, 1.5f, 5, 0.5f, 1.2f);
        r.colorLight("light", body, CRIMSON, 14, curve(45, 0, 1, 1, 0), 14);
        r.shake(body, 0, 0.6f, 8, 12);
        r.sound(body, 0, 40, SoundEvents.LIGHTNING_BOLT_IMPACT.getLocation(), 1.2f, 0.8f);
        return r.fx;
    }

    /** Fulmini neri che non smettono di correre sul corpo. */
    static FX kingCoat() {
        var r = new HakiRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.75f, 0);
        var bolts = r.crackle("bolts", body, shell(0.7f), loop, 0.55f, 0.5f, 1.5f);
        r.play(bolts, 0, all);
        var aura = r.emitter("aura", body, near(ink(0.5f)), ball(0.5f));
        loop(aura.config, loop, 0.9f, 10, 18);
        upward(aura.config, 0.7f, 1.8f);
        aura.config.setStartSize(size(0.3f, 0.6f));
        fade(aura.config);
        r.play(aura, 0, all);
        var light = r.colorLight("light", body, CRIMSON, 40, NumberFunction.constant(7), 6);
        light.config.setLooping(true);
        r.play(light, 0, all);
        r.sound(body, 0, all, SoundEvents.BEACON_AMBIENT.getLocation(), 0.9f, 0.5f);
        r.goOut(body, all, 6);
        r.holdSections(windup, loop);
        return r.fx;
    }

    // ---- pezzi ----

    /** Fumo nero e denso, come inchiostro. */
    private static KilaMaterial ink(float alpha) {
        var material = darkSmoke();
        material.color = new HDRColor(0.035f, 0.025f, 0.055f, alpha, 1f);
        return material;
    }

    private static KilaMaterial darkWave() {
        var material = drawn("haki_ring");
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        clearOfCamera(material);
        return material;
    }

    private void mist(String name, IFXObject parent, IShape shape, int at, int count, float minLife, float maxLife,
                      float minSpeed, float maxSpeed, float minSize, float maxSize) {
        var mist = emitter(name, parent, near(ink(0.85f)), shape);
        burst(mist.config, at, count, 0);
        mist.config.setStartLifetime(between(minLife, maxLife));
        mist.config.setStartSpeed(between(minSpeed, maxSpeed));
        mist.config.setStartSize(size(minSize, maxSize));
        fade(mist.config);
    }

    /** Senza nulla dentro, Photon scarterebbe la sezione di rilascio. */
    private void goOut(IFXObject parent, int releaseAt, int count) {
        var out = emitter("go_out", parent, near(ink(0.6f)), ball(0.3f));
        burst(out.config, 0, count, 0);
        out.config.setStartLifetime(between(6, 14));
        out.config.setStartSpeed(between(0.4f, 1.4f));
        out.config.setStartSize(size(0.1f, 0.3f));
        fade(out.config);
        play(out, releaseAt, 8);
    }
}
