package crazypiece.dev;

import crazypiece.fruit.doku.DokuFx;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.color.Gradient;
import com.lowdragmc.lowdraglib2.math.GradientColor;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.combat.Zone;

/** Gli effetti del Doku Doku no Mi: liquido viola denso che gocciola e lascia pozze lucide. Il rosso è solo del Venom Demon. */
final class DokuRecipes extends BodyRecipe {
    private static final HDRColor VIOLET = new HDRColor(0.5f, 0.2f, 0.66f, 0.6f, 1f);
    private static final HDRColor PINK = new HDRColor(0.85f, 0.6f, 0.94f, 0.4f, 1f);
    private static final HDRColor RED = new HDRColor(0.75f, 0.08f, 0.14f, 0.7f, 1f);
    private static final ResourceLocation SLIME = id(SoundEvents.SLIME_SQUISH);
    private static final ResourceLocation POUR = id(SoundEvents.HONEY_BLOCK_SLIDE);
    private static final ResourceLocation BUBBLES = id(SoundEvents.BUBBLE_COLUMN_BUBBLE_POP);

    private DokuRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    /** Per ciò che cola lungo tutto il corpo: chi ci sta dentro non deve averlo davanti agli occhi. */
    private static KilaMaterial coat(String name) {
        var material = image(name);
        clearOfCamera(material);
        return material;
    }

    private ParticleEmitter drops(String name, IFXObject at, String texture, IShape shape, int start, int count, float speed, float min, float max) {
        return drops(name, at, image(texture), shape, start, count, speed, min, max);
    }

    private ParticleEmitter drops(String name, IFXObject at, KilaMaterial material, IShape shape, int start, int count, float speed, float min, float max) {
        var drops = emitter(name, at, material, shape);
        burst(drops.config, start, count, 0);
        drops.config.setSimulationSpace(ParticleConfig.Space.World);
        drops.config.setStartSpeed(between(speed * 0.3f, speed));
        drops.config.setStartLifetime(between(9, 17));
        drops.config.setStartSize(size(min, max));
        weight(drops.config, 0.9f);
        fade(drops.config);
        return drops;
    }

    static FX hydraCharge() {
        var r = new DokuRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var back = r.at("back", null, -0.5f, 0.1f, 0);
        for (int i = -1; i <= 1; i++) {
            var head = r.at("head_" + i, back, -0.2f, 0.9f - Math.abs(i) * 0.3f, i * 0.9f);
            var rise = r.emitter("rise_" + i, head, image("doku_drop"), ball(0.22f));
            loop(rise.config, loop, 1.1f, 7, 11);
            rise.config.setStartSize(size(0.25f, 0.42f));
            rise.config.setStartSpeed(between(0, 0.4f));
            weight(rise.config, 0.25f);
            r.play(rise, i == 0 ? 0 : 12, all - (i == 0 ? 0 : 12));
        }
        r.sound(back, 0, 30, POUR, 1, 0.5f);
        r.goOut(back, all, VIOLET);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Una testa sola: un collo pieno di veleno e le fauci in punta. */
    static FX hydra() {
        var r = new DokuRecipes();
        int flight = DokuFx.HYDRA.travelTicks();
        var travel = r.group("travel");
        var neck = r.steam("neck", travel, ball(0.3f), VIOLET, 1.1f);
        stream(neck.config, flight, 5, 14, 22);
        neck.config.setSimulationSpace(ParticleConfig.Space.World);
        neck.config.setStartSpeed(between(0, 0.2f));
        var drip = r.emitter("drip", travel, image("doku_drop"), ball(0.4f));
        stream(drip.config, flight, 5, 10, 18);
        drip.config.setSimulationSpace(ParticleConfig.Space.World);
        drip.config.setStartSize(size(0.2f, 0.45f));
        weight(drip.config, 0.6f);
        fade(drip.config);
        var head = r.emitter("head", travel, image("doku_dragon"), still());
        burst(head.config, 0, 1, flight + 2);
        head.config.setStartSize(size(1.25f, 1.25f));
        var hit = r.group("impact");
        r.drops("splash", hit, "doku_drop", ball(0.5f), 0, 18, 6, 0.18f, 0.4f);
        r.sound(travel, 0, 20, POUR, 1.4f, 0.6f);
        r.sound(travel, 0, 20, id(SoundEvents.ENDER_DRAGON_GROWL), 0.25f, 1.6f);
        r.sound(hit, 0, 14, SLIME, 1.5f, 0.5f);
        return r.fx;
    }

    /** Raggio 4, distesa: due immagini girate che si danno il cambio, così resta piena fra un soffio e l'altro. */
    private static FX pool(String texture, String drop, HDRColor fume) {
        var r = new DokuRecipes();
        var ground = r.group("ground");
        var low = r.at("low", ground, 0, 0.02f, 0);
        var pool = r.flat(r.emitter("pool", low, image(texture), still()));
        burst(pool.config, 0, 1, Zone.PUFF_TICKS + 6);
        float wide = (float) Zone.DRAWN_RADIUS * 2.2f / 2.6f;
        pool.config.setStartSize(size(wide, wide));
        pool.config.colorOverLifetime.setEnable(true);
        pool.config.colorOverLifetime.setColor(new Gradient(new GradientColor(0xFFFFFFFF, 0xFFFFFFFF, 0xFFFFFFFF, 0x00FFFFFF)));
        var bubbles = r.emitter("bubbles", low, image(drop), disc((float) Zone.DRAWN_RADIUS * 0.8f));
        stream(bubbles.config, Zone.PUFF_TICKS, 0.25f, 8, 13);
        upward(bubbles.config, 0.5f, 1.2f);
        bubbles.config.setStartSize(size(0.2f, 0.4f));
        fade(bubbles.config);
        var fumes = r.steam("fumes", low, disc((float) Zone.DRAWN_RADIUS * 0.7f), fume, 1.4f);
        stream(fumes.config, Zone.PUFF_TICKS, 0.12f, 18, 26);
        upward(fumes.config, 0.4f, 0.9f);
        r.sound(ground, 0, 10, BUBBLES, 0.8f, 0.6f);
        return r.fx;
    }

    static FX pool() {
        return pool("doku_pool", "doku_drop", PINK);
    }

    static FX redPool() {
        return pool("doku_red_pool", "doku_red_drop", new HDRColor(0.9f, 0.3f, 0.3f, 0.35f, 1f));
    }

    static FX steam() {
        var r = new DokuRecipes();
        var at = r.group("at");
        var steam = r.steam("steam", at, disc(1.6f), PINK, 1);
        burst(steam.config, 0, 10, 0);
        steam.config.setStartLifetime(between(14, 24));
        upward(steam.config, 1, 2.4f);
        r.sound(at, 0, 14, id(SoundEvents.FIRE_EXTINGUISH), 1, 0.9f);
        return r.fx;
    }

    private static FX drip(String drop) {
        var r = new DokuRecipes();
        var body = r.at("body", null, 0, -0.4f, 0);
        var drip = r.drops("drip", body, drop, shell(0.4f), 0, 7, 0.4f, 0.1f, 0.18f);
        extent(drip.config, 1, 1.6f, 1);
        r.sound(body, 0, 8, SLIME, 0.35f, 0.7f);
        return r.fx;
    }

    static FX drip() {
        return drip("doku_drop");
    }

    static FX redDrip() {
        return drip("doku_red_drop");
    }

    /** Si gonfia in bocca, poi vola piano. */
    static FX chloroBall() {
        var r = new DokuRecipes();
        int flight = DokuFx.CHLORO_BALL.travelTicks();
        var travel = r.group("travel");
        var bubble = r.emitter("bubble", travel, image("doku_bubble"), still());
        burst(bubble.config, 0, 1, flight + 1);
        bubble.config.setStartSize(size(0.8f, 0.8f));
        grow(bubble.config);
        var hit = r.group("impact");
        var gas = r.steam("gas", hit, ball(0.6f), PINK, 1.6f);
        burst(gas.config, 0, 12, 0);
        gas.config.setStartLifetime(between(14, 24));
        gas.config.setStartSpeed(between(2, 5));
        r.sound(travel, 0, 12, id(SoundEvents.PLAYER_BREATH), 1, 1.5f);
        r.sound(hit, 0, 10, BUBBLES, 2, 0.7f);
        r.sound(hit, 0, 18, id(SoundEvents.FIRE_EXTINGUISH), 0.8f, 1.3f);
        return r.fx;
    }

    static FX tearGas() {
        var r = new DokuRecipes();
        var center = r.group("center");
        var gas = r.steam("gas", center, ball((float) Zone.DRAWN_RADIUS * 0.75f), PINK, 2.6f);
        stream(gas.config, Zone.PUFF_TICKS, 0.8f, 28, 38);
        gas.config.setStartSpeed(between(0.1f, 0.4f));
        r.sound(center, 0, 18, id(SoundEvents.FIRE_EXTINGUISH), 0.12f, 1.5f);
        return r.fx;
    }

    static FX sneeze() {
        var r = new DokuRecipes();
        var face = r.at("face", null, 0.4f, 0, 0);
        var tears = r.emitter("tears", face, near(sparks(new HDRColor(0.6f, 0.85f, 1f, 1f, 1.2f))), ball(0.15f));
        burst(tears.config, 0, 8, 0);
        tears.config.setStartLifetime(between(6, 12));
        tears.config.setStartSpeed(between(0.6f, 1.8f));
        tears.config.setStartSize(size(0.04f, 0.08f));
        weight(tears.config, 0.6f);
        r.sound(face, 0, 8, id(SoundEvents.PANDA_SNEEZE), 0.8f, 0.8f);
        return r.fx;
    }

    static FX venomRoad() {
        var r = new DokuRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        r.drops("splash", body, "doku_drop", ball(0.5f), 0, 18, 5, 0.2f, 0.45f);
        r.sound(body, 0, 14, POUR, 1.4f, 1.1f);
        r.sound(body, 0, 10, SLIME, 1.2f, 0.7f);
        return r.fx;
    }

    /** Gonfio come un pesce palla: la bolla di veleno sta intorno al corpo, con gli aghi. */
    static FX dokuFugu() {
        var r = new DokuRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.75f, 0);
        var material = drawn("doku_bubble");
        material.color = new HDRColor(1f, 1f, 1f, 0.9f, 1f);
        clearOfCamera(material);
        var bubble = r.emitter("bubble", body, material, still());
        bubble.config.setLooping(true);
        stream(bubble.config, 1, 1, 2, 2);
        bubble.config.setStartSpeed(NumberFunction.constant(0));
        bubble.config.setStartSize(size(1.35f, 1.35f));
        r.play(bubble, 1, all - 1);
        var ooze = r.emitter("ooze", body, image("doku_drop"), shell(1.05f));
        loop(ooze.config, loop, 1.2f, 7, 12);
        ooze.config.setStartSpeed(between(0, 0.3f));
        ooze.config.setStartSize(size(0.12f, 0.24f));
        weight(ooze.config, 0.4f);
        r.play(ooze, 0, all);
        r.sound(body, 0, 12, id(SoundEvents.PUFFER_FISH_BLOW_UP), 1.4f, 0.6f);
        r.goOut(body, all, VIOLET);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX fuguBall() {
        var r = new DokuRecipes();
        int flight = DokuFx.FUGU_BALL.travelTicks();
        var travel = r.group("travel");
        var ball = r.emitter("ball", travel, image("doku_drop"), ball(0.12f));
        stream(ball.config, flight, 4, 5, 9);
        ball.config.setSimulationSpace(ParticleConfig.Space.World);
        ball.config.setStartSize(size(0.4f, 0.65f));
        fade(ball.config);
        r.drops("splash", r.group("impact"), "doku_drop", ball(0.3f), 0, 12, 4, 0.15f, 0.3f);
        r.sound(travel, 0, 10, id(SoundEvents.PUFFER_FISH_STING), 1.4f, 0.7f);
        r.sound(r.group("splash_sound"), flight, 8, SLIME, 1, 0.8f);
        return r.fx;
    }

    /** Esce dalla bocca e resta bassa davanti a lui. */
    static FX dokuGumo() {
        var r = new DokuRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var front = r.at("front", null, 4.5f, -0.9f, 0);
        var fog = r.steam("fog", front, ball(3.4f), VIOLET, 2);
        extent(fog.config, 1, 0.35f, 1);
        loop(fog.config, loop, 1.3f, 16, 24);
        fog.config.setStartSpeed(between(0.1f, 0.4f));
        r.play(fog, windup, all - windup);
        var mouth = r.at("mouth", null, 0.5f, -0.15f, 0);
        var out = r.steam("out", mouth, ball(0.1f), VIOLET, 0.6f);
        loop(out.config, loop, 1.4f, 9, 13);
        forward(out.config, 4, 8);
        r.play(out, 0, all);
        r.sound(mouth, 0, 25, id(SoundEvents.PLAYER_BREATH), 1.4f, 0.5f);
        r.sound(mouth, windup, 20, id(SoundEvents.FIRE_EXTINGUISH), 0.2f, 0.5f);
        r.goOut(mouth, all, VIOLET);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX venomDemon() {
        var r = new DokuRecipes();
        var feet = r.group("feet");
        var rise = r.drops("rise", feet, coat("doku_red_drop"), disc(1), 0, 34, 1, 0.3f, 0.7f);
        upward(rise.config, 5, 11);
        r.ring("ring", r.at("middle", feet, 0, 1, 0), near(wave(RED)), 0, 7, 10);
        r.sound(feet, 0, 30, POUR, 1.8f, 0.4f);
        r.sound(feet, 0, 40, id(SoundEvents.WARDEN_ROAR), 0.7f, 0.8f);
        r.shake(feet, 0, 0.7f, 14, 18);
        return r.fx;
    }

    static FX demon() {
        var r = new DokuRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, 0.3f, 0);
        var ooze = r.emitter("ooze", body, coat("doku_red_drop"), shell(0.9f));
        extent(ooze.config, 1, 1.9f, 1);
        loop(ooze.config, loop, 1.6f, 12, 18);
        ooze.config.setStartSpeed(between(0, 0.1f));
        ooze.config.setStartSize(size(0.15f, 0.32f));
        weight(ooze.config, 0.5f);
        r.play(ooze, 0, all);
        r.sound(body, windup, 20, SLIME, 0.4f, 0.4f);
        r.goOut(body, all, RED);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX demonHit() {
        var r = new DokuRecipes();
        var hit = r.group("impact");
        r.drops("splash", hit, "doku_red_drop", ball(0.4f), 0, 20, 6, 0.2f, 0.5f);
        r.thump(hit, 0, 3.4f);
        r.sound(hit, 0, 14, SLIME, 1.6f, 0.4f);
        r.sound(hit, 0, 12, id(SoundEvents.PLAYER_ATTACK_STRONG), 1.2f, 0.6f);
        r.shake(hit, 0, 0.5f, 6, 9);
        return r.fx;
    }
}
