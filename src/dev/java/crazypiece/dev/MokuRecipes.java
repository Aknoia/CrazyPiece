package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.IShape;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaPresets;
import com.lowdragmc.photon.client.gameobject.emitter.data.MaterialSetting;
import crazypiece.fruit.moku.MokuFx;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleEmitter;
import org.joml.Quaternionf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Moku Moku no Mi: fumo bianco e denso, con il bordo netto quando stringe. */
final class MokuRecipes extends BodyRecipe {
    private static final HDRColor SMOKE = new HDRColor(0.9f, 0.9f, 0.93f, 0.62f, 1f);
    private static final HDRColor DENSE = new HDRColor(0.97f, 0.97f, 1f, 0.9f, 1f);
    private static final HDRColor SHADE = new HDRColor(0.6f, 0.62f, 0.68f, 0.5f, 1f);
    private static final ResourceLocation PUFF = id(SoundEvents.FIRE_EXTINGUISH);
    private static final ResourceLocation WHOOSH = id(SoundEvents.PLAYER_ATTACK_SWEEP);
    private static final ResourceLocation WOOL = id(SoundEvents.WOOL_PLACE);

    private MokuRecipes() {}

    private ParticleEmitter puffs(String name, IFXObject at, IShape shape, HDRColor color, int start, int count, float size, float min, float max) {
        var puffs = steam(name, at, shape, color, size);
        puffs.config.renderer.getMaterials().clear();
        var material = KilaPresets.EXPLOSION_SMOKE.create();
        material.color = color;
        near(material);
        puffs.config.renderer.getMaterials().add(new MaterialSetting(material));
        burst(puffs.config, start, count, 0);
        puffs.config.setStartLifetime(between(min, max));
        return puffs;
    }

    private static KilaMaterial image(String name) {
        var material = near(drawn(name));
        material.color = new HDRColor(1f, 1f, 1f, 1f, 1f);
        return material;
    }

    /** Una scia piena fra l'origine e il bersaglio. */
    private void arm(int flight, float width, int perTick, float life) {
        var travel = group("travel");
        var arm = steam("arm", travel, ball(width * 0.3f), SMOKE, width);
        stream(arm.config, flight, perTick, life * 0.7f, life);
        arm.config.setSimulationSpace(ParticleConfig.Space.World);
        arm.config.setStartSpeed(between(0, 0.2f));
        arm.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 0.7f, 0.2f, 1, 1, 0.5f)));
    }

    static FX whiteBlow() {
        var r = new MokuRecipes();
        int flight = MokuFx.WHITE_BLOW.travelTicks();
        r.arm(flight, 0.85f, 10, 14);
        var travel = r.group("travel");
        var fist = r.emitter("fist", travel, image("moku_fist"), still());
        burst(fist.config, 0, 1, flight + 1);
        fist.config.setStartSize(size(0.6f, 0.6f));
        var hand = r.at("hand", null, 0.6f, -0.35f, 0.35f);
        r.puffs("muzzle", hand, ball(0.15f), SMOKE, 0, 5, 0.4f, 6, 10);
        r.sound(hand, 0, 14, WHOOSH, 1.1f, 0.7f);
        r.sound(hand, 0, 16, PUFF, 0.5f, 0.8f);
        return r.fx;
    }

    static FX smokeHit() {
        var r = new MokuRecipes();
        var hit = r.group("impact");
        var out = r.puffs("out", hit, shell(0.3f), DENSE, 0, 9, 0.75f, 8, 15);
        out.config.setStartSpeed(between(1.5f, 4));
        r.puffs("shade", hit, shell(0.5f), SHADE, 1, 4, 0.8f, 10, 16);
        r.thump(hit, 0, 2.4f);
        r.sound(hit, 0, 12, id(SoundEvents.PLAYER_ATTACK_KNOCKBACK), 1.1f, 0.8f);
        r.sound(hit, 0, 14, PUFF, 0.5f, 0.6f);
        r.shake(hit, 0, 0.3f, 5, 7);
        return r.fx;
    }

    static FX whiteOut() {
        var r = new MokuRecipes();
        for (int side = -1; side <= 1; side += 2) {
            var hand = r.at("hand_" + side, null, 0.6f, -0.35f, side * 0.45f);
            var out = r.puffs("out_" + side, hand, ball(0.15f), DENSE, 0, 7, 0.5f, 7, 12);
            forward(out.config, 4, 9);
        }
        r.sound(r.group("body"), 0, 16, WHOOSH, 1, 0.6f);
        r.sound(r.group("body"), 0, 20, PUFF, 0.7f, 0.7f);
        return r.fx;
    }

    static FX smokeArm() {
        var r = new MokuRecipes();
        r.arm(MokuFx.SMOKE_ARM.travelTicks(), 0.6f, 9, 14);
        return r.fx;
    }

    /** Tre fasce strette intorno al corpo. */
    static FX wrap() {
        var r = new MokuRecipes();
        for (int i = 0; i < 3; i++) {
            var band = r.at("band_" + i, null, 0, -0.35f - i * 0.45f, 0);
            band.transform().localRotation(new Quaternionf().rotateX(1.5708f + (i - 1) * 0.25f));
            var turns = r.steam("turns_" + i, band, ring(0.5f), DENSE, 0.3f);
            stream(turns.config, 8, 1.5f, 9, 12);
            turns.config.setStartSpeed(between(0, 0.05f));
        }
        r.sound(r.group("sound"), 0, 8, WOOL, 0.5f, 0.7f);
        return r.fx;
    }

    static FX whiteSnake() {
        var r = new MokuRecipes();
        var hand = r.at("hand", null, 0.6f, -0.35f, -0.4f);
        var out = r.puffs("out", hand, ball(0.2f), DENSE, 0, 8, 0.55f, 8, 14);
        forward(out.config, 3, 8);
        r.sound(hand, 0, 24, PUFF, 0.8f, 0.5f);
        r.sound(hand, 0, 16, WHOOSH, 0.9f, 0.5f);
        return r.fx;
    }

    /** La testa è più chiara e più grossa, il corpo resta indietro e svanisce. */
    static FX snakePuff() {
        var r = new MokuRecipes();
        var at = r.group("head");
        var body = r.steam("body", at, ball(0.12f), SMOKE, 0.8f);
        burst(body.config, 0, 2, 0);
        body.config.setStartLifetime(between(20, 26));
        body.config.setStartSpeed(between(0, 0.1f));
        body.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 1, 0.5f, 0.8f, 1, 0.3f)));
        var head = r.emitter("face", at, image("moku_snake"), still());
        burst(head.config, 0, 1, 2);
        head.config.setStartSize(size(0.7f, 0.7f));
        return r.fx;
    }

    static FX whiteVine() {
        var r = new MokuRecipes();
        int windup = 4, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.6f, -0.3f, 0.35f);
        var out = r.steam("out", hand, ball(0.12f), DENSE, 0.4f);
        loop(out.config, loop, 1.2f, 6, 10);
        forward(out.config, 2, 5);
        r.play(out, 0, all);
        r.sound(hand, 0, 20, PUFF, 0.5f, 0.6f);
        r.goOut(hand, all, SMOKE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Una spirale che sale intorno al corpo. */
    static FX vineSpiral() {
        var r = new MokuRecipes();
        for (int i = 0; i < 8; i++) {
            float turn = i * 0.785f;
            var step = r.at("step_" + i, null, (float) Math.cos(turn) * 0.65f, -1.6f + i * 0.26f, (float) Math.sin(turn) * 0.65f);
            r.puffs("coil_" + i, step, ball(0.05f), DENSE, i, 2, 0.45f, 10, 13).config.setStartSpeed(between(0, 0.1f));
        }
        r.sound(r.group("sound"), 0, 8, WOOL, 0.6f, 0.6f);
        return r.fx;
    }

    static FX whiteLauncherCharge() {
        var r = new MokuRecipes();
        int windup = 16, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.9f, 0);
        var rise = r.steam("rise", body, ring(0.6f), SMOKE, 0.6f);
        loop(rise.config, loop, 1.6f, 8, 14);
        rising(rise.config);
        r.play(rise, 0, all);
        r.sound(body, 0, 20, PUFF, 0.6f, 0.4f);
        r.goOut(body, all, SMOKE);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Un tick di nube al posto del corpo: chi si lancia li lascia dietro di sé. */
    static FX whiteLauncher() {
        var r = new MokuRecipes();
        var body = r.at("body", null, 0, -0.7f, 0);
        var cloud = r.steam("cloud", body, ball(0.45f), DENSE, 1.1f);
        burst(cloud.config, 0, 4, 0);
        cloud.config.setSimulationSpace(ParticleConfig.Space.World);
        cloud.config.setStartLifetime(between(8, 14));
        r.sound(body, 0, 4, WHOOSH, 0.35f, 0.5f);
        return r.fx;
    }

    static FX body() {
        var r = new MokuRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        r.puffs("part", body, ball(0.35f), DENSE, 0, 7, 0.6f, 8, 14).config.setStartSpeed(between(0.8f, 2));
        r.sound(body, 0, 10, PUFF, 0.35f, 1);
        return r.fx;
    }
}
