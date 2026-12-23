package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import com.lowdragmc.photon.client.gameobject.emitter.data.ValueSpace;

/** Gli effetti del Kiro Kiro no Mi: un soffio quando è leggera, crepe e polvere quando pesa. */
final class KiroRecipes extends BodyRecipe {
    private static final HDRColor PINK = new HDRColor(1f, 0.72f, 0.8f, 0.8f, 1.2f);
    private static final HDRColor PUFF = new HDRColor(1f, 0.93f, 0.96f, 0.45f, 1f);
    private static final ResourceLocation CLOTH = id(SoundEvents.ENDER_DRAGON_FLAP);
    private static final ResourceLocation SMASH = id(SoundEvents.MACE_SMASH_GROUND_HEAVY);

    private KiroRecipes() {}

    /** L'ombrello si apre con un colpo di stoffa e un soffio la stacca da terra. */
    static FX oneKilo() {
        var r = new KiroRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        var puff = r.steam("puff", ground, ring(0.5f), PUFF, 0.5f);
        burst(puff.config, 0, 10, 14);
        puff.config.setStartSpeed(between(0.8f, 1.6f));
        r.flat(r.ring("ring", ground, wave(PINK), 0, 2.4f, 8));
        var breeze = r.emitter("breeze", ground, near(sparks(PINK)), disc(0.7f));
        stream(breeze.config, 10, 1, 10, 16);
        upward(breeze.config, 3, 5);
        breeze.config.setStartSize(size(0.05f, 0.09f));
        fade(breeze.config);
        r.sound(ground, 0, 14, CLOTH, 0.7f, 1.7f);
        return r.fx;
    }

    /** Linee verticali: cade più in fretta dell'aria. */
    static FX kiloPress() {
        var r = new KiroRecipes();
        var body = r.group("body");
        var lines = r.emitter("lines", body, near(sparks(AIR)), ball(0.8f));
        stream(lines.config, 16, 2, 6, 10);
        lines.config.setSimulationSpace(ParticleConfig.Space.World);
        lines.config.velocityOverLifetime.setSpace(ValueSpace.World);
        upward(lines.config, 2, 5);
        lines.config.setStartSize(size(0.05f, 0.1f));
        fade(lines.config);
        r.sound(body, 0, 10, CLOTH, 0.7f, 0.8f);
        r.sound(body, 2, 20, id(SoundEvents.MACE_SMASH_AIR), 0.6f, 0.6f);
        return r.fx;
    }

    /** Raggio 2.5 a potenza uno. Il terreno sembra cedere, ma nessun blocco cambia. */
    static FX crater() {
        var r = new KiroRecipes();
        var ground = r.at("ground", null, 0, 0.07f, 0);
        r.mark("crack", ground, "crack", 0, 80, 4.6f);
        r.flat(r.ring("ring", ground, wave(AIR), 0, 7, 8));
        r.dust("dust", ground, 0, 20, 1.6f);
        r.chips("chips", ground, STONE, 0, 24, 9, 0.08f, 0.22f);
        r.sound(ground, 0, 30, SMASH, 1.8f, 0.7f);
        r.sound(ground, 0, 20, id(SoundEvents.DEEPSLATE_BREAK), 1.8f, 0.5f);
        r.shake(ground, 0, 0.9f, 10, 14);
        return r.fx;
    }

    static FX crescendoStone() {
        var r = new KiroRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var seat = r.at("seat", null, 0, -1, 0);
        r.sound(seat, 0, 10, CLOTH, 0.5f, 1.4f);
        r.goOut(seat, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Un gradino di peso. */
    static FX heavier() {
        var r = new KiroRecipes();
        var ground = r.at("ground", null, 0, 0.06f, 0);
        r.mark("crack", ground, "crack", 0, 34, 2.6f);
        r.flat(r.ring("ring", ground, wave(PINK), 0, 3, 6));
        r.dust("dust", ground, 0, 6, 0.7f);
        r.sound(ground, 0, 12, id(SoundEvents.DEEPSLATE_BREAK), 1.3f, 0.7f);
        r.sound(ground, 0, 12, id(SoundEvents.MACE_SMASH_GROUND), 0.7f, 0.8f);
        r.shake(ground, 0, 0.25f, 5, 6);
        return r.fx;
    }

    static FX kiloGuillotine() {
        var r = new KiroRecipes();
        var body = r.at("body", null, 0, -0.8f, 0);
        r.ring("lift", body, near(wave(PINK)), 0, 1.8f, 6);
        r.sound(body, 0, 10, CLOTH, 0.8f, 1.5f);
        r.sound(body, 4, 10, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.2f, 0.5f);
        return r.fx;
    }

    /** Un solco dritto davanti e dietro, come una lama. */
    static FX guillotineDrop() {
        var r = new KiroRecipes();
        var ground = r.at("ground", null, 0, 0.07f, 0);
        r.mark("crack", ground, "crack", 0, 70, 3.4f);
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 1; i <= 3; i++) r.mark("groove_" + side + "_" + i, r.at("spot_" + side + "_" + i, ground, side * i * 1.1f, 0.005f * i, 0), "crack", i, 60, 1.7f - i * 0.3f);
        }
        r.flat(r.ring("ring", ground, wave(PINK), 0, 6, 7));
        r.dust("dust", ground, 0, 14, 1.1f);
        r.chips("chips", ground, STONE, 0, 18, 8, 0.08f, 0.2f);
        r.sound(ground, 0, 30, SMASH, 2, 0.5f);
        r.sound(ground, 0, 16, id(SoundEvents.ANVIL_LAND), 0.4f, 0.5f);
        r.shake(ground, 0, 1, 10, 12);
        return r.fx;
    }
}
