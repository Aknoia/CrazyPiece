package crazypiece.dev;

import crazypiece.fruit.doru.DoruFx;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.particle.FacingMode;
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

/** Gli effetti del Doru Doru no Mi: cera lucida che esce liquida, cola e si indurisce in un attimo. */
final class DoruRecipes extends BodyRecipe {
    private static final HDRColor WAX = new HDRColor(0.96f, 0.93f, 0.84f, 0.95f, 1f);
    private static final HDRColor DUSTY = new HDRColor(1f, 0.98f, 0.92f, 0.3f, 1f);
    private static final HDRColor CANDLE = new HDRColor(1f, 0.66f, 0.25f, 1f, 1.5f);
    private static final ResourceLocation POUR = id(SoundEvents.HONEY_BLOCK_SLIDE);
    private static final ResourceLocation HARD = id(SoundEvents.CALCITE_PLACE);
    private static final ResourceLocation SPLAT = id(SoundEvents.HONEY_BLOCK_PLACE);

    private DoruRecipes() {}

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    /** Gocce che schizzano e ricadono. */
    private ParticleEmitter drops(String name, IFXObject at, IShape shape, int start, int count, float speed, float min, float max) {
        var drops = emitter(name, at, image("doru_drop"), shape);
        burst(drops.config, start, count, 0);
        drops.config.setSimulationSpace(ParticleConfig.Space.World);
        drops.config.setStartSpeed(between(speed * 0.3f, speed));
        drops.config.setStartLifetime(between(9, 16));
        drops.config.setStartSize(size(min, max));
        weight(drops.config, 0.9f);
        fade(drops.config);
        return drops;
    }

    /** Un flusso denso dall'origine al bersaglio. */
    private IFXObject flow(int flight, float width) {
        var travel = group("travel");
        var flow = emitter("flow", travel, image("doru_drop"), ball(width * 0.4f));
        stream(flow.config, flight, 8, 6, 11);
        flow.config.setSimulationSpace(ParticleConfig.Space.World);
        flow.config.setStartSpeed(between(0, 0.3f));
        flow.config.setStartSize(size(width * 0.6f, width));
        weight(flow.config, 0.3f);
        fade(flow.config);
        return travel;
    }

    static FX candleLock() {
        var r = new DoruRecipes();
        var travel = r.flow(DoruFx.CANDLE_LOCK.travelTicks(), 0.4f);
        r.sound(travel, 0, 14, POUR, 1.3f, 1);
        r.sound(travel, DoruFx.CANDLE_LOCK.travelTicks(), 10, HARD, 1.4f, 0.8f);
        return r.fx;
    }

    /** Un ceppo basso e pieno intorno alle caviglie. */
    static FX shackle() {
        var r = new DoruRecipes();
        var feet = r.at("feet", null, 0, 0.2f, 0);
        var block = r.emitter("block", feet, image("doru_drop"), ring(0.38f));
        burst(block.config, 0, 14, 23);
        block.config.setStartSize(size(0.3f, 0.36f));
        return r.fx;
    }

    static FX candleJacketCharge() {
        var r = new DoruRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var hands = r.at("hands", null, 0.7f, -0.35f, 0);
        var turn = r.emitter("turn", hands, image("doru_drop"), ring(0.45f));
        loop(turn.config, loop, 1.4f, 5, 8);
        turn.config.setStartSpeed(between(-0.8f, -0.2f));
        turn.config.setStartSize(size(0.12f, 0.2f));
        r.play(turn, 0, all);
        r.sound(hands, 0, 20, POUR, 0.7f, 0.8f);
        r.goOut(hands, all, WAX);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX candleJacket() {
        var r = new DoruRecipes();
        var travel = r.flow(DoruFx.CANDLE_JACKET.travelTicks(), 0.55f);
        r.sound(travel, 0, 14, POUR, 1.3f, 0.8f);
        return r.fx;
    }

    /** Il corpo lo copre la mod; qui ci sono la cera che si chiude e le gocce. */
    static FX waxed() {
        var r = new DoruRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.8f, 0);
        var drip = r.emitter("drip", body, image("doru_drop"), shell(0.45f));
        extent(drip.config, 1, 1.8f, 1);
        loop(drip.config, loop, 0.35f, 10, 14);
        drip.config.setStartSpeed(between(0, 0.05f));
        drip.config.setStartSize(size(0.1f, 0.17f));
        weight(drip.config, 0.2f);
        r.play(drip, 0, all);
        r.sound(body, 0, 10, HARD, 1.3f, 0.7f);
        r.goOut(body, all, WAX);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX waxHarpoon() {
        var r = new DoruRecipes();
        int flight = DoruFx.WAX_HARPOON.travelTicks();
        var travel = r.group("travel");
        // Disteso lungo il volo, visto di lato e da sopra.
        for (int i = 0; i < 2; i++) {
            var spear = r.emitter("spear_" + i, travel, image("doru_harpoon"), still());
            burst(spear.config, 0, 1, flight + 1);
            spear.config.setStartSize(size(1.9f, 1.9f));
            spear.config.renderer.setFacingMode(i == 0 ? FacingMode.EMITTER_TRANSFORM_XY : FacingMode.EMITTER_TRANSFORM_XZ);
        }
        var trail = r.drops("trail", travel, ball(0.1f), 0, 6, 0.4f, 0.08f, 0.14f);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        var hit = r.group("impact");
        r.drops("splash", hit, ball(0.15f), 0, 9, 3, 0.1f, 0.2f);
        r.sound(travel, 0, 10, id(SoundEvents.TRIDENT_THROW.value()), 1, 0.8f);
        r.sound(hit, 0, 10, HARD, 1.2f, 1.2f);
        return r.fx;
    }

    static FX candleWall() {
        var r = new DoruRecipes();
        var base = r.group("base");
        var rise = r.drops("rise", base, ball(1), 0, 26, 1, 0.25f, 0.5f);
        extent(rise.config, 0.5f, 0.3f, 3.5f);
        upward(rise.config, 4, 7);
        r.sound(base, 0, 16, POUR, 1.5f, 0.7f);
        r.sound(base, 5, 12, HARD, 1.6f, 0.6f);
        r.shake(base, 0, 0.2f, 6, 8);
        return r.fx;
    }

    /** La palla intera: chi c'è dentro vede fuori attraverso una dissolvenza vicino agli occhi. */
    static FX doruBall() {
        var r = new DoruRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.75f, 0);
        var material = drawn("doru_ball");
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        clearOfCamera(material);
        var shell = r.emitter("shell", body, material, still());
        shell.config.setLooping(true);
        stream(shell.config, 1, 1, 2, 2);
        shell.config.setStartSpeed(NumberFunction.constant(0));
        shell.config.setStartSize(size(1.35f, 1.35f));
        r.play(shell, 2, all - 2);
        r.drops("close", body, shell(1), 0, 12, 0.6f, 0.2f, 0.35f);
        r.sound(body, 0, 12, POUR, 1.2f, 0.8f);
        r.sound(body, windup, 8, HARD, 1.3f, 0.7f);
        r.goOut(body, all, WAX);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX doruYakata() {
        var r = new DoruRecipes();
        var feet = r.group("feet");
        for (int i = 0; i < 4; i++) {
            float turn = i * 1.5708f + 0.7854f;
            var spot = r.at("spot_" + i, feet, (float) Math.cos(turn) * 3, 0.3f, (float) Math.sin(turn) * 3);
            var grow = r.drops("grow_" + i, spot, disc(0.4f), 0, 9, 0.5f, 0.2f, 0.4f);
            upward(grow.config, 3, 6);
        }
        r.sound(feet, 0, 20, POUR, 1.5f, 0.6f);
        r.sound(feet, 4, 10, SPLAT, 1.2f, 0.8f);
        return r.fx;
    }

    static FX candleChampion() {
        var r = new DoruRecipes();
        var feet = r.group("feet");
        var body = r.at("body", feet, 0, 1, 0);
        var cover = r.drops("cover", body, shell(1), 0, 26, 0.4f, 0.25f, 0.5f);
        cover.config.setStartSpeed(between(-1.6f, -0.8f));
        r.ring("ring", feet, near(wave(WAX)), 4, 5, 8);
        r.sound(body, 0, 16, POUR, 1.6f, 0.6f);
        r.sound(body, 5, 14, id(SoundEvents.ANVIL_LAND), 0.5f, 1.3f);
        r.shake(feet, 5, 0.3f, 6, 8);
        return r.fx;
    }

    static FX plough() {
        var r = new DoruRecipes();
        var hit = r.group("impact");
        r.mark("furrow", hit, "crack", 0, 60, 5);
        r.dust("dust", hit, 0, 10, 1.2f);
        r.chips("chips", hit, STONE, 0, 16, 6, 0.08f, 0.18f);
        r.sound(hit, 0, 20, id(SoundEvents.GENERIC_EXPLODE.value()), 0.8f, 1.4f);
        r.sound(hit, 0, 14, id(SoundEvents.MACE_SMASH_GROUND), 1.4f, 0.9f);
        r.shake(hit, 0, 0.6f, 8, 12);
        return r.fx;
    }

    static FX candleServiceCharge() {
        var r = new DoruRecipes();
        int windup = 40, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0.6f, -1.2f, 0);
        var rise = r.emitter("rise", body, image("doru_drop"), disc(0.8f));
        loop(rise.config, loop, 1.2f, 9, 14);
        upward(rise.config, 1.5f, 3);
        rise.config.setStartSize(size(0.14f, 0.26f));
        fade(rise.config);
        r.play(rise, 0, all);
        r.sound(body, 0, 40, POUR, 1, 0.5f);
        r.goOut(body, all, WAX);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX candleService() {
        var r = new DoruRecipes();
        var foot = r.group("foot");
        var rise = r.drops("rise", foot, disc(1.6f), 0, 28, 1, 0.3f, 0.6f);
        upward(rise.config, 5, 9);
        r.ring("ring", r.at("low", foot, 0, 0.2f, 0), near(wave(WAX)), 2, 12, 12);
        r.sound(foot, 0, 20, POUR, 1.8f, 0.5f);
        r.sound(foot, 4, 20, HARD, 1.8f, 0.5f);
        r.shake(foot, 0, 0.4f, 10, 14);
        return r.fx;
    }

    /** Disegnata di raggio 4, la zona la porta a 7: qui le misure stanno in proporzione al candelabro, alto quattro blocchi. */
    static FX candleDust() {
        var r = new DoruRecipes();
        var center = r.group("center");
        float scale = 4f / 7;
        float[][] tips = {{0, 0}, {2, 0}, {-2, 0}, {0, 2}, {0, -2}};
        for (int i = 0; i < tips.length; i++) {
            var tip = r.at("tip_" + i, center, tips[i][0] * scale, 2.75f * scale, tips[i][1] * scale);
            var flame = r.emitter("flame_" + i, tip, smallFlame(), ball(0.03f));
            stream(flame.config, Zone.PUFF_TICKS, 0.7f, 6, 10);
            flame.config.setStartSize(size(0.22f, 0.34f));
            flameLife(flame.config);
            rising(flame.config);
        }
        r.pop("glow", r.at("top", center, 0, 2.9f * scale, 0), glow(new HDRColor(1f, 0.6f, 0.25f, 0.35f, 1f)), 0, Zone.PUFF_TICKS + 4, 1.8f);
        var dust = r.steam("dust", center, ball(3.4f), DUSTY, 1.6f);
        stream(dust.config, Zone.PUFF_TICKS, 0.35f, 26, 38);
        var flakes = r.emitter("flakes", center, near(sparks(new HDRColor(1f, 0.98f, 0.9f, 1f, 1.1f))), ball(3.8f));
        stream(flakes.config, Zone.PUFF_TICKS, 2.4f, 18, 28);
        flakes.config.setStartSize(size(0.03f, 0.07f));
        weight(flakes.config, 0.03f);
        fade(flakes.config);
        r.colorLight("light", center, CANDLE, 22, curve(14, 0, 0.8f, 0.5f, 1, 1, 0.8f), 9);
        r.sound(center, 0, 20, id(SoundEvents.CANDLE_AMBIENT), 1, 0.7f);
        return r.fx;
    }

    static FX doruKaijo() {
        var r = new DoruRecipes();
        var hand = r.at("hand", null, 0.7f, -0.2f, 0.3f);
        r.drops("drops", hand, ball(0.1f), 0, 6, 1.5f, 0.08f, 0.14f);
        r.sound(hand, 0, 10, SPLAT, 1, 1.3f);
        return r.fx;
    }

    static FX melt() {
        var r = new DoruRecipes();
        var at = r.at("body", null, 0, -0.5f, 0);
        var fall = r.drops("fall", at, ball(0.6f), 0, 22, 0.8f, 0.15f, 0.34f);
        extent(fall.config, 1, 1.4f, 1);
        r.sound(at, 0, 18, POUR, 1.3f, 1.2f);
        return r.fx;
    }
}
