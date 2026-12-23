package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Toge Toge no Mi: fori e schegge, nessuna luce. Gli aculei li disegna {@code LimbView}. */
final class TogeRecipes extends BodyRecipe {
    private static final HDRColor IVORY = new HDRColor(0.95f, 0.94f, 0.86f, 0.9f, 1f);
    private static final HDRColor STEM = new HDRColor(0.45f, 0.7f, 0.35f, 0.9f, 1f);
    private static final HDRColor WOOL = new HDRColor(0.95f, 0.93f, 0.9f, 0.8f, 1f);
    private static final HDRColor FLUSH = new HDRColor(0.85f, 0.25f, 0.2f, 0.6f, 1.1f);
    private static final ResourceLocation STAB = id(SoundEvents.ARROW_HIT);
    private static final ResourceLocation OUT = id(SoundEvents.EVOKER_FANGS_ATTACK);
    private static final ResourceLocation SWEEP = id(SoundEvents.PLAYER_ATTACK_SWEEP);

    private TogeRecipes() {}

    static FX stingerFinger() {
        var r = new TogeRecipes();
        var hand = r.at("hand", null, 0.8f, -0.3f, 0);
        r.rush("air", hand, IVORY, 1, 10, 0.2f, 14, 24);
        r.sound(hand, 0, 10, OUT, 0.9f, 1.8f);
        r.sound(hand, 2, 8, STAB, 1, 1.5f);
        return r.fx;
    }

    /** Di faccia alla parete: X è la direzione del colpo. */
    static FX holes() {
        var r = new TogeRecipes();
        var wall = r.at("wall", null, -0.06f, 0, 0);
        var holes = r.across(r.emitter("holes", wall, painted("holes"), still()));
        burst(holes.config, 0, 1, 60);
        holes.config.setStartSize(size(0.8f, 0.8f));
        fade(holes.config);
        r.chips("chips", r.at("chips_at", null, -0.2f, 0, 0), STONE, 0, 8, 3, 0.05f, 0.1f);
        r.sound(wall, 0, 10, id(SoundEvents.STONE_BREAK), 0.8f, 1.6f);
        return r.fx;
    }

    /** Il filo si impiglia. */
    static FX snag() {
        var r = new TogeRecipes();
        var front = r.at("front", null, 0.9f, -0.4f, 0);
        r.chips("fluff", front, WOOL, 0, 14, 2, 0.08f, 0.16f);
        r.sound(front, 0, 10, id(SoundEvents.WOOL_BREAK), 1.6f, 0.7f);
        return r.fx;
    }

    static FX prick() {
        var r = new TogeRecipes();
        var hit = r.group("impact");
        r.streaks("drops", hit, near(sparks(FLUSH)), ball(0.12f), 0, 7, 2, 2, 4, 0.05f, 0.09f);
        r.streaks("ivory", hit, near(sparks(IVORY)), ball(0.12f), 0, 5, 1, 3, 6, 0.05f, 0.09f);
        r.sound(hit, 0, 8, STAB, 0.8f, 1.3f);
        return r.fx;
    }

    static FX doubleStinger() {
        var r = new TogeRecipes();
        int windup = 3, loop = 8, all = windup + loop;
        var front = r.at("front", null, 1.2f, -0.35f, 0);
        var air = r.emitter("air", front, near(sparks(IVORY)), ball(0.25f));
        loop(air.config, loop, 0.8f, 4, 6);
        forward(air.config, 8, 14);
        air.config.setStartSize(size(0.04f, 0.08f));
        r.play(air, 0, all);
        r.sound(front, 0, 8, OUT, 0.8f, 1.6f);
        r.sound(front, windup, 4, SWEEP, 0.6f, 1.7f);
        r.sound(front, windup + 4, 4, SWEEP, 0.6f, 1.5f);
        r.goOut(front, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX sewingStinger() {
        var r = new TogeRecipes();
        int windup = 4, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.6f, 0);
        r.sound(feet, 0, 10, OUT, 0.9f, 1.3f);
        r.goOut(feet, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Un punto della cucitura. */
    static FX stitch() {
        var r = new TogeRecipes();
        var ground = r.at("ground", null, 0, 0.06f, 0);
        r.mark("holes", ground, "holes", 0, 50, 0.7f);
        r.chips("chips", ground, STONE, 0, 5, 3, 0.05f, 0.1f);
        r.sound(ground, 0, 6, STAB, 0.6f, 1.7f);
        return r.fx;
    }

    static FX stingerHedgehog() {
        var r = new TogeRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var ground = r.at("ground", null, 0, -1.4f, 0);
        r.groundDust(ground, all, 0.5f, 0.5f);
        r.chipping("chips", ground, STONE, ring(0.5f), all, 0.6f, 3, 0.05f, 0.1f);
        r.sound(ground, 0, 10, OUT, 1, 1.1f);
        r.sound(ground, windup, 10, id(SoundEvents.GRAVEL_STEP), 1.2f, 0.7f);
        r.sound(ground, windup + 10, 10, id(SoundEvents.GRAVEL_STEP), 1.2f, 0.9f);
        r.goOut(ground, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX stingerStep() {
        var r = new TogeRecipes();
        var foot = r.at("foot", null, 1.3f, -1.5f, 0);
        r.dust("dust", foot, 3, 8, 0.5f);
        r.sound(foot, 0, 8, OUT, 0.8f, 1.5f);
        r.sound(foot, 3, 12, id(SoundEvents.PLAYER_ATTACK_KNOCKBACK), 1.2f, 0.8f);
        r.shake(foot, 3, 0.3f, 4, 5);
        return r.fx;
    }

    /** Le braccia si gonfiano a scatti. */
    static FX togeDoping() {
        var r = new TogeRecipes();
        for (int i = 0; i < 3; i++) {
            var arms = r.at("arms_" + i, null, 0, 1.35f, 0);
            r.ring("swell_" + i, arms, near(wave(FLUSH)), i * 4, 1.2f + i * 0.5f, 5);
            r.sound(arms, i * 4, 8, id(SoundEvents.LEASH_KNOT_PLACE), 1.3f, 0.9f - i * 0.15f);
        }
        var shoulders = r.at("shoulders", null, 0, 1.5f, 0);
        r.sound(shoulders, 0, 8, STAB, 1, 0.8f);
        r.sound(shoulders, 9, 16, id(SoundEvents.RAVAGER_STUNNED), 0.5f, 1.8f);
        return r.fx;
    }

    static FX stingerFlailCharge() {
        var r = new TogeRecipes();
        int windup = 12, loop = 20, all = windup + loop;
        var ground = r.at("ground", null, 0, -1.4f, 0);
        r.groundDust(ground, all, 1, 0.5f);
        r.sound(ground, 0, 12, OUT, 1, 0.8f);
        r.sound(ground, windup, 14, SWEEP, 0.7f, 0.5f);
        r.goOut(ground, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Due giri di mazza raso terra. */
    static FX stingerFlail() {
        var r = new TogeRecipes();
        var ground = r.at("ground", null, 0, 0.08f, 0);
        r.flat(r.ring("swing", r.at("waist", null, 0, 1, 0), wave(IVORY), 0, 4, 6));
        r.mark("crack", ground, "crack", 1, 60, 5);
        r.dust("dust", ground, 0, 20, 2);
        var spines = r.emitter("spines", r.at("spines_at", null, 0, 1, 0), near(sparks(STEM)), ring(1.2f));
        burst(spines.config, 0, 22, 0);
        spines.config.setStartLifetime(between(5, 9));
        spines.config.setStartSpeed(between(8, 14));
        spines.config.setStartSize(size(0.07f, 0.13f));
        fade(spines.config);
        r.sound(ground, 0, 16, SWEEP, 1.6f, 0.5f);
        r.sound(ground, 1, 20, id(SoundEvents.MACE_SMASH_GROUND), 1, 0.9f);
        r.shake(ground, 1, 0.6f, 7, 9);
        return r.fx;
    }

    static FX seaUrchinStinger() {
        var r = new TogeRecipes();
        var head = r.group("head");
        r.rush("air", head, IVORY, 0, 14, 0.5f, 10, 20);
        r.dust("dust", r.at("ground", null, -0.4f, -1.4f, 0), 0, 8, 0.4f);
        r.sound(head, 0, 10, OUT, 1, 1.2f);
        r.sound(head, 0, 12, SWEEP, 1, 0.8f);
        return r.fx;
    }
}
