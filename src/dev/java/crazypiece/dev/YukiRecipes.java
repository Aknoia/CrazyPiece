package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleRendererSetting;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.fruit.yuki.YukiFx;
import crazypiece.combat.Zone;

/** Gli effetti del Yuki Yuki no Mi: neve soffice e opaca, senza cristalli né riflessi, che sono di Hie. */
final class YukiRecipes extends BodyRecipe {
    private static final HDRColor SNOW = new HDRColor(0.95f, 0.97f, 1f, 0.8f, 1f);
    private static final HDRColor MIST = new HDRColor(0.85f, 0.9f, 0.97f, 0.22f, 1f);
    private static final HDRColor FLAKE = new HDRColor(1f, 1f, 1f, 1f, 1.1f);
    private static final ResourceLocation STEP = id(SoundEvents.SNOW_STEP);
    private static final ResourceLocation BREAK = id(SoundEvents.SNOW_BREAK);
    private static final ResourceLocation PLACE = id(SoundEvents.SNOW_PLACE);
    private static final ResourceLocation WIND = id(SoundEvents.ELYTRA_FLYING);

    private YukiRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    private ParticleEmitter flakes(String name, IFXObject at, IShape shape, float min, float max) {
        var flakes = emitter(name, at, image("yuki_flake"), shape);
        flakes.config.setStartSize(size(min * 0.6f, max * 0.6f));
        fade(flakes.config);
        return flakes;
    }

    /** Uno sbuffo di neve che ricade. */
    private void puff(IFXObject at, int start, int count, float radius, float size) {
        var puff = steam("puff", at, ball(radius), SNOW, size);
        burst(puff.config, start, count, 0);
        puff.config.setStartLifetime(between(9, 16));
        puff.config.setStartSpeed(between(0.8f, 2.4f));
        var bits = flakes("bits", at, ball(radius), 0.05f, 0.11f);
        burst(bits.config, start, count * 3, 0);
        bits.config.setStartLifetime(between(12, 20));
        bits.config.setStartSpeed(between(1.5f, 4));
        weight(bits.config, 0.4f);
    }

    static FX fubuki() {
        var r = new YukiRecipes();
        var body = r.at("body", null, 0, -0.8f, 0);
        r.puff(body, 0, 10, 0.8f, 1);
        r.ring("ring", body, near(wave(SNOW)), 0, 5, 10);
        r.sound(body, 0, 40, WIND, 0.8f, 1.2f);
        r.sound(body, 0, 12, BREAK, 1, 0.6f);
        return r.fx;
    }

    /** Raggio 4: fiocchi che corrono di lato e foschia rada, così chi guarda da dentro vede ancora i vicini. */
    static FX blizzard() {
        var r = new YukiRecipes();
        var center = r.group("center");
        for (int side = 0; side < 2; side++) {
            var lane = r.at("lane_" + side, center, 0, 0, 0);
            var flakes = r.flakes("flakes_" + side, lane, ball((float) Zone.DRAWN_RADIUS * 0.95f), 0.05f, 0.12f);
            stream(flakes.config, Zone.PUFF_TICKS, 5, 14, 22);
            flakes.config.setStartSpeed(between(0, 0.2f));
            flakes.config.velocityOverLifetime.setEnable(true);
            flakes.config.velocityOverLifetime.setLinear(new NumberFunction3(between(side == 0 ? 3 : 1.5f, 5), between(-1.2f, -0.3f), between(-1, side == 0 ? 1 : 3)));
        }
        var mist = r.steam("mist", center, ball((float) Zone.DRAWN_RADIUS * 0.8f), MIST, 2.6f);
        stream(mist.config, Zone.PUFF_TICKS, 0.4f, 26, 36);
        mist.config.setStartSpeed(between(0.3f, 0.9f));
        r.sound(center, 0, 22, WIND, 0.3f, 1.4f);
        return r.fx;
    }

    static FX yukiRabi() {
        var r = new YukiRecipes();
        var hands = r.at("hands", null, 0.4f, 0.4f, 0);
        r.puff(hands, 0, 5, 0.4f, 0.45f);
        r.sound(hands, 0, 10, id(SoundEvents.SNOWBALL_THROW), 1.2f, 0.6f);
        return r.fx;
    }

    static FX rabbit() {
        var r = new YukiRecipes();
        int flight = YukiFx.RABBIT.travelTicks();
        var travel = r.group("travel");
        // Sale e ricade: la strada è dritta, il coniglio sopra di essa no.
        var hop = r.at("hop", travel, 0, 0, 0);
        var rabbit = r.emitter("rabbit", hop, image("yuki_rabbit"), still());
        burst(rabbit.config, 0, 1, flight + 1);
        rabbit.config.setStartSize(size(0.55f, 0.55f));
        var trail = r.flakes("trail", travel, ball(0.12f), 0.05f, 0.1f);
        stream(trail.config, flight, 2.5f, 8, 14);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        r.sound(travel, 0, 8, id(SoundEvents.SNOWBALL_THROW), 0.7f, 0.8f);
        return r.fx;
    }

    static FX snowHit() {
        var r = new YukiRecipes();
        var hit = r.group("impact");
        r.puff(hit, 0, 6, 0.25f, 0.6f);
        r.sound(hit, 0, 10, BREAK, 1.1f, 0.8f);
        return r.fx;
    }

    static FX kamakura() {
        var r = new YukiRecipes();
        var ground = r.at("front", null, 2.3f, 0.6f, 0);
        r.puff(ground, 0, 9, 1.4f, 0.8f);
        r.sound(ground, 0, 12, PLACE, 1.6f, 0.6f);
        return r.fx;
    }

    static FX kamakuraJussoushiCharge() {
        var r = new YukiRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var hands = r.at("hands", null, 0.6f, 0.2f, 0);
        var gather = r.flakes("gather", hands, shell(1.5f), 0.05f, 0.1f);
        loop(gather.config, loop, 3, 9, 11);
        gather.config.setStartSpeed(between(-3, -2.4f));
        r.play(gather, 0, all);
        r.sound(hands, 0, 30, WIND, 0.3f, 1.5f);
        r.goOut(hands, all, SNOW);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Dieci anelli che si chiudono uno sull'altro mentre i blocchi salgono. */
    static FX kamakuraJussoushi() {
        var r = new YukiRecipes();
        var center = r.group("center");
        for (int i = 0; i < 5; i++) {
            float high = i * 0.8f, wide = (float) Math.sqrt(16 - high * high);
            var level = r.at("level_" + i, center, 0, high, 0);
            var puffs = r.steam("shell_" + i, level, ring(wide), SNOW, 0.9f);
            burst(puffs.config, i, 9, 0);
            puffs.config.setStartLifetime(between(8, 14));
            r.sound(level, i, 8, PLACE, 1.3f, 0.6f + i * 0.08f);
        }
        return r.fx;
    }

    static FX yukiGaki() {
        var r = new YukiRecipes();
        var base = r.group("base");
        var rise = r.steam("rise", base, ball(1), SNOW, 0.9f);
        extent(rise.config, 0.6f, 0.4f, 5);
        burst(rise.config, 0, 22, 0);
        rise.config.setStartLifetime(between(10, 18));
        upward(rise.config, 2.5f, 5);
        for (int i = 0; i < 5; i++) r.sound(base, i * 2, 8, PLACE, 1.4f, 0.55f + i * 0.06f);
        r.shake(base, 0, 0.2f, 8, 10);
        return r.fx;
    }

    static FX snowEmbrace() {
        var r = new YukiRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0.5f, -0.6f, 0);
        var fall = r.flakes("fall", body, ball(0.9f), 0.04f, 0.09f);
        loop(fall.config, loop, 2.5f, 12, 18);
        weight(fall.config, 0.12f);
        r.play(fall, 0, all);
        r.sound(body, 0, 20, WIND, 0.2f, 1.6f);
        r.goOut(body, all, SNOW);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX covered() {
        var r = new YukiRecipes();
        var body = r.at("body", null, 0, -0.9f, 0);
        var cover = r.steam("cover", body, shell(0.45f), SNOW, 0.5f);
        extent(cover.config, 1, 2, 1);
        stream(cover.config, 10, 0.9f, 12, 16);
        cover.config.setStartSpeed(between(0, 0.1f));
        r.sound(body, 0, 8, STEP, 0.7f, 0.6f);
        return r.fx;
    }

    static FX mannenYukiCharge() {
        var r = new YukiRecipes();
        int windup = 16, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.6f, 0);
        var swell = r.steam("swell", body, shell(0.8f), SNOW, 0.7f);
        loop(swell.config, loop, 1.6f, 8, 13);
        r.play(swell, 0, all);
        r.sound(body, 0, 20, STEP, 1, 0.5f);
        r.goOut(body, all, SNOW);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX mannenYuki() {
        var r = new YukiRecipes();
        int flight = YukiFx.MANNEN_YUKI.travelTicks();
        var travel = r.group("travel");
        var neck = r.steam("neck", travel, ball(0.45f), SNOW, 1.3f);
        stream(neck.config, flight, 6, 12, 18);
        neck.config.setSimulationSpace(ParticleConfig.Space.World);
        neck.config.setStartSpeed(between(0, 0.3f));
        var jaws = r.emitter("jaws", travel, image("yuki_jaws"), still());
        burst(jaws.config, 0, 1, flight + 9);
        jaws.config.setStartSize(size(2.6f, 2.6f));
        jaws.config.sizeOverLifetime.setEnable(true);
        jaws.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 0.3f, 0.3f, 1, 0.8f, 1, 1, 0.7f)));
        fade(jaws.config);
        r.sound(travel, 0, 20, id(SoundEvents.RAVAGER_ROAR), 0.6f, 1.5f);
        r.sound(travel, flight, 12, id(SoundEvents.EVOKER_FANGS_ATTACK), 1.2f, 0.8f);
        r.shake(travel, flight, 0.4f, 6, 8);
        return r.fx;
    }

    static FX tabiraYuki() {
        var r = new YukiRecipes();
        var front = r.at("front", null, 1.6f, -0.3f, 0);
        var blade = r.emitter("blade", front, image("yuki_blade"), still());
        blade.config.renderer.setRenderMode(ParticleRendererSetting.Mode.Horizontal);
        burst(blade.config, 1, 1, 6);
        blade.config.setStartSize(size(1.5f, 1.5f));
        fade(blade.config);
        var bits = r.flakes("bits", front, ball(1), 0.04f, 0.09f);
        extent(bits.config, 0.6f, 0.1f, 1.8f);
        burst(bits.config, 1, 24, 0);
        bits.config.setStartLifetime(between(8, 14));
        forward(bits.config, 1, 4);
        r.sound(front, 0, 12, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.2f, 1.3f);
        r.sound(front, 1, 8, id(SoundEvents.TRIDENT_THROW.value()), 0.6f, 1.6f);
        return r.fx;
    }

    static FX body() {
        var r = new YukiRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        r.puff(body, 0, 5, 0.35f, 0.55f);
        r.sound(body, 0, 10, BREAK, 0.7f, 1);
        return r.fx;
    }
}
