package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Sube Sube no Mi: riflessi di perla e linee lisce. Niente polvere: senza attrito non se ne alza. */
final class SubeRecipes extends BodyRecipe {
    private static final HDRColor PEARL = new HDRColor(1f, 0.95f, 0.88f, 0.9f, 1.5f);
    private static final HDRColor ROSE = new HDRColor(1f, 0.85f, 0.93f, 0.9f, 1.6f);

    private SubeRecipes() {}

    static FX subeSpur() {
        var r = new SubeRecipes();
        var ground = r.at("ground", null, 0, 0.08f, 0);
        r.flat(r.ring("ring", ground, wave(PEARL), 0, 3, 8));
        for (int side = -1; side <= 1; side += 2) r.rush("line_" + side, r.at("foot_" + side, null, 0, 0.1f, side * 0.15f), PEARL, 0, 8, 0.05f, 4, 12);
        r.streaks("shine", r.at("body", null, 0, 1, 0), near(sparks(ROSE)), shell(0.6f), 0, 10, 3, 0.4f, 1.2f, 0.05f, 0.11f);
        r.sound(ground, 0, 20, id(SoundEvents.HONEY_BLOCK_SLIDE), 1.2f, 1.7f);
        r.sound(ground, 0, 14, id(SoundEvents.PLAYER_ATTACK_SWEEP), 0.6f, 1.8f);
        return r.fx;
    }

    /** Il colpo corre lungo la pelle e se ne va. */
    static FX slip() {
        var r = new SubeRecipes();
        var skin = r.at("skin", null, 0.4f, 0, 0);
        r.pop("shine", skin, near(glow(PEARL)), 0, 5, 0.5f);
        r.ring("ring", skin, near(wave(ROSE)), 0, 1, 6);
        r.streaks("slide", skin, near(sparks(PEARL)), ball(0.1f), 0, 7, 2, 3, 6, 0.05f, 0.09f);
        r.sound(skin, 0, 10, id(SoundEvents.HONEY_BLOCK_SLIDE), 1, 2);
        r.sound(skin, 0, 8, id(SoundEvents.TRIDENT_HIT), 0.4f, 2);
        return r.fx;
    }

    static FX runOver() {
        var r = new SubeRecipes();
        var hit = r.group("impact");
        r.thump(hit, 0, 2.6f);
        r.rush("rush", hit, PEARL, 0, 14, 0.4f, 6, 16);
        r.sound(hit, 0, 12, id(SoundEvents.PLAYER_ATTACK_KNOCKBACK), 1.4f, 0.9f);
        r.shake(hit, 0, 0.3f, 4, 6);
        return r.fx;
    }

    /** Senza freni contro un muro. */
    static FX crash() {
        var r = new SubeRecipes();
        var body = r.at("body", null, 0.4f, 1, 0);
        r.thump(body, 0, 2.4f);
        r.dust("dust", body, 0, 10, 0.5f);
        r.sound(body, 0, 14, id(SoundEvents.PLAYER_BIG_FALL), 1.2f, 0.8f);
        r.shake(body, 0, 0.5f, 6, 6);
        return r.fx;
    }
}
