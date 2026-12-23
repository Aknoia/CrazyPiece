package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import net.minecraft.util.Mth;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import crazypiece.fruit.supa.SupaFx;

/** Gli effetti del Supa Supa no Mi: linee d'acciaio sottili e scintille. Le lame sul corpo le disegna {@code LimbView}. */
final class SupaRecipes extends BodyRecipe {
    private static final HDRColor STEEL = new HDRColor(0.75f, 0.8f, 0.86f, 0.9f, 1.1f);
    private static final HDRColor SPARK = new HDRColor(1f, 0.66f, 0.25f, 1f, 2f);
    private static final ResourceLocation CLASH = id(SoundEvents.ANVIL_LAND);
    private static final ResourceLocation SWEEP = id(SoundEvents.PLAYER_ATTACK_SWEEP);
    private static final ResourceLocation GRIND = id(SoundEvents.GRINDSTONE_USE);
    private static final ResourceLocation SHEAR = id(SoundEvents.SHEEP_SHEAR);

    private SupaRecipes() {}

    /** Il corpo diventa metallo con un colpo d'incudine; poi niente: è fermo. */
    static FX spider() {
        var r = new SupaRecipes();
        int windup = 4, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.6f, 0);
        r.ring("ring", body, near(wave(STEEL)), 2, 1.5f, 5);
        r.sound(body, 1, 20, CLASH, 0.6f, 1.3f);
        r.sound(body, 0, 14, id(SoundEvents.ARMOR_EQUIP_NETHERITE.value()), 1.4f, 0.7f);
        r.goOut(body, all, new HDRColor(0.7f, 0.72f, 0.76f, 0.25f, 1f));
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX clang() {
        var r = new SupaRecipes();
        var skin = r.at("skin", null, 0.5f, -0.4f, 0);
        r.pop("flash", skin, near(glow(SPARK)), 0, 3, 0.5f);
        r.chips("sparks", skin, SPARK, 0, 12, 7, 0.04f, 0.09f);
        r.sound(skin, 0, 14, CLASH, 0.5f, 1.7f);
        return r.fx;
    }

    static FX sparklingDaisyCharge() {
        var r = new SupaRecipes();
        int windup = 12, loop = 20, all = windup + loop;
        var hands = r.at("hands", null, 0.8f, -0.25f, 0);
        r.chipping("glints", hands, STEEL, shell(0.25f), all, 0.4f, 0.7f, 0.04f, 0.08f);
        r.sound(hands, 0, 10, SHEAR, 1.2f, 0.7f);
        r.sound(hands, windup - 2, 10, SHEAR, 1.2f, 1.2f);
        r.goOut(hands, all, new HDRColor(0.8f, 0.82f, 0.86f, 0.25f, 1f));
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Petali di lama che si aprono volando. */
    static FX sparklingDaisy() {
        var r = new SupaRecipes();
        var hands = r.at("hands", null, 0.6f, -0.2f, 0);
        int flight = SupaFx.SPARKLING_DAISY.travelTicks();
        for (int row = 0; row < 2; row++) {
            for (int i = -3; i <= 3; i++) {
                float turn = (i + row * 0.5f) * 0.19f;
                var petal = r.picture("petal_" + row + "_" + (i + 3), hands, "petal", row, flight + 3, 1.6f - row * 0.4f, i * -10);
                petal.config.velocityOverLifetime.setEnable(true);
                petal.config.velocityOverLifetime.setLinear(new NumberFunction3(NumberFunction.constant(34 * Mth.cos(turn)),
                        NumberFunction.constant(row * 2), NumberFunction.constant(34 * Mth.sin(turn))));
                grow(petal.config);
            }
        }
        r.rush("air", hands, STEEL, 0, 12, 0.6f, 16, 28);
        r.sound(hands, 0, 14, SWEEP, 1.4f, 1.3f);
        r.sound(hands, 1, 14, SHEAR, 1.4f, 0.6f);
        return r.fx;
    }

    /** Cinque linee che si chiudono. */
    static FX sparClaw() {
        var r = new SupaRecipes();
        for (int i = -2; i <= 2; i++) {
            var line = r.picture("line_" + (i + 2), r.at("finger_" + (i + 2), null, 1.7f, -0.35f + i * 0.14f, 0), "cut", 2, 6, 1.5f - Math.abs(i) * 0.2f, i * 14);
            shrink(line.config);
        }
        var front = r.at("front", null, 1.7f, -0.35f, 0);
        r.sound(front, 1, 10, SHEAR, 1.4f, 1);
        r.sound(front, 1, 10, SWEEP, 0.9f, 1.4f);
        return r.fx;
    }

    /** Le seghe che girano a vuoto: lo stridio. */
    static FX spiralHollow() {
        var r = new SupaRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var arms = r.at("arms", null, 0.7f, -0.45f, 0);
        r.chipping("glints", arms, STEEL, shell(0.4f), all, 0.5f, 2, 0.04f, 0.08f);
        r.sound(arms, 0, 12, GRIND, 0.8f, 1.6f);
        r.sound(arms, windup, 20, GRIND, 0.8f, 2);
        r.goOut(arms, all, new HDRColor(0.8f, 0.82f, 0.86f, 0.25f, 1f));
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX hollowBite() {
        var r = new SupaRecipes();
        var hit = r.group("impact");
        r.pop("flash", hit, near(glow(SPARK)), 0, 3, 0.5f);
        r.streaks("sparks", hit, near(sparks(SPARK)), ball(0.1f), 0, 14, 1, 5, 11, 0.04f, 0.1f);
        r.sound(hit, 0, 8, GRIND, 0.6f, 1.9f);
        r.shake(hit, 0, 0.12f, 3, 4);
        return r.fx;
    }

    /** Dieci tagli orizzontali, uno per tick. */
    static FX sparBreak() {
        var r = new SupaRecipes();
        var front = r.at("front", null, 1.8f, -0.4f, 0);
        for (int i = 0; i < 10; i++) {
            var row = r.at("row_" + i, front, 0.1f * (i % 3), (i * 7 % 10 - 4.5f) * 0.17f, 0);
            r.picture("cut_" + i, row, "cut", i, 5, 2.6f, i % 2 == 0 ? 5 : -5);
            if (i % 2 == 0) r.sound(front, i, 6, SWEEP, 0.8f, 1.3f + i * 0.06f);
        }
        r.chips("sparks", front, SPARK, 9, 12, 6, 0.04f, 0.1f);
        r.sound(front, 9, 16, CLASH, 0.7f, 1.1f);
        r.shake(front, 9, 0.4f, 5, 6);
        return r.fx;
    }

    static FX atomicSpar() {
        var r = new SupaRecipes();
        int flight = SupaFx.ATOMIC_SPAR.travelTicks();
        var travel = r.group("travel");
        r.picture("cross", travel, "cross", 0, flight, 2.8f, 0);
        var trail = r.emitter("trail", travel, near(sparks(STEEL)), ball(0.9f));
        stream(trail.config, flight, 3, 4, 7);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        forward(trail.config, 4, 8);
        trail.config.setStartSize(size(0.05f, 0.09f));
        fade(trail.config);
        var start = r.at("start", null, 1, 0, 0);
        r.picture("open", start, "cross", 0, 5, 1.8f, 0);
        r.sound(start, 0, 16, SWEEP, 1.4f, 0.8f);
        r.sound(start, 0, 16, SHEAR, 1.4f, 0.5f);
        return r.fx;
    }

    static FX atomicSpurtCharge() {
        var r = new SupaRecipes();
        int windup = 16, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.5f, 0);
        r.chipping("sparks", feet, SPARK, ring(0.3f), all, 0.6f, 1.6f, 0.04f, 0.08f);
        r.sound(feet, 0, 12, SHEAR, 1.2f, 0.8f);
        r.sound(feet, windup, 18, GRIND, 0.6f, 1.2f);
        r.goOut(feet, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Due solchi dritti e scintille basse, per tutta la corsa. */
    static FX atomicSpurt() {
        var r = new SupaRecipes();
        for (int side = -1; side <= 1; side += 2) {
            var foot = r.at("foot_" + side, null, -0.2f, -1.55f, side * 0.14f);
            var sparks = r.emitter("sparks_" + side, foot, near(sparks(SPARK)), ball(0.05f));
            // Contate a blocchi e non a tick: se la corsa è corta, o un muro la ferma, finiscono con lei.
            stream(sparks.config, 32, 0, 6, 12);
            sparks.config.emission.setDistanceRate(NumberFunction.constant(1.6f));
            sparks.config.setSimulationSpace(ParticleConfig.Space.World);
            sparks.config.setStartSpeed(between(1, 3));
            sparks.config.setStartSize(size(0.04f, 0.1f));
            weight(sparks.config, 0.5f);
            fade(sparks.config);
        }
        var body = r.group("body");
        r.rush("air", body, STEEL, 0, 14, 0.7f, 14, 24);
        r.sound(body, 0, 20, GRIND, 1, 1.5f);
        r.sound(body, 0, 14, SWEEP, 1.2f, 0.7f);
        return r.fx;
    }

    static FX slice() {
        var r = new SupaRecipes();
        var hit = r.group("impact");
        r.picture("cut", hit, "cut", 0, 6, 2, 24);
        r.streaks("sparks", hit, near(sparks(STEEL)), ball(0.1f), 0, 7, 1, 3, 7, 0.04f, 0.09f);
        r.sound(hit, 0, 10, id(SoundEvents.PLAYER_ATTACK_STRONG), 1, 1.4f);
        return r.fx;
    }
}
