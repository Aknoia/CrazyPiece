package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Bara Bara no Mi: quasi solo suoni. I pezzi sono veri e li disegnano {@code BaraView} e {@code PieceRenderer}. */
final class BaraRecipes extends BodyRecipe {
    private static final HDRColor TRAIL = new HDRColor(0.73f, 0.55f, 1f, 0.7f, 1.1f);
    private static final HDRColor SPARK = new HDRColor(1f, 0.7f, 0.3f, 1f, 1.8f);
    private static final ResourceLocation SNAP = id(SoundEvents.CHICKEN_EGG);
    private static final ResourceLocation SWEEP = id(SoundEvents.PLAYER_ATTACK_SWEEP);
    private static final ResourceLocation SAW = id(SoundEvents.GRINDSTONE_USE);

    private BaraRecipes() {}

    /** Lo schiocco del distacco. */
    private void split(IFXObject at, int start, float pitch) {
        ring("split", at, near(wave(TRAIL)), start, 0.8f, 4);
        sound(at, start, 8, SNAP, 1.3f, pitch);
    }

    static FX baraHo() {
        var r = new BaraRecipes();
        var hand = r.at("hand", null, 0.7f, -0.3f, 0.3f);
        r.split(hand, 0, 1.2f);
        r.rush("trail", hand, TRAIL, 0, 8, 0.1f, 14, 26);
        r.sound(hand, 0, 12, SWEEP, 0.9f, 1.4f);
        return r.fx;
    }

    static FX snap() {
        var r = new BaraRecipes();
        r.split(r.at("body", null, 0, -0.4f, 0), 0, 0.8f);
        return r.fx;
    }

    static FX parried() {
        var r = new BaraRecipes();
        var hand = r.group("impact");
        r.chips("sparks", hand, SPARK, 0, 9, 5, 0.04f, 0.09f);
        r.sound(hand, 0, 12, id(SoundEvents.SHIELD_BLOCK), 1, 1.1f);
        return r.fx;
    }

    static FX handHit() {
        var r = new BaraRecipes();
        var hit = r.group("impact");
        r.picture("cut", hit, "cut", 0, 5, 1.2f, -28);
        r.streaks("drops", hit, near(sparks(new HDRColor(0.8f, 0.15f, 0.12f, 0.9f, 1.2f))), ball(0.1f), 0, 6, 2, 2, 5, 0.05f, 0.09f);
        r.sound(hit, 0, 10, id(SoundEvents.PLAYER_ATTACK_STRONG), 1, 1.2f);
        return r.fx;
    }

    /** Si stacca di nuovo, a mezz'aria. */
    static FX kirihanashi() {
        var r = new BaraRecipes();
        var hand = r.group("impact");
        r.split(hand, 0, 1.6f);
        r.rush("trail", hand, TRAIL, 0, 10, 0.1f, 14, 26);
        r.sound(hand, 0, 12, SWEEP, 1.1f, 1.7f);
        return r.fx;
    }

    /** La mano corre sulle dita. */
    static FX hauBaraHo() {
        var r = new BaraRecipes();
        var ground = r.at("ground", null, 0.8f, -1.4f, 0);
        r.split(ground, 0, 1);
        r.dust("dust", ground, 1, 6, 0.3f);
        for (int i = 0; i < 6; i++) r.sound(ground, 1 + i * 2, 4, id(SoundEvents.SPIDER_STEP), 1.2f, 1.6f + i % 2 * 0.2f);
        return r.fx;
    }

    static FX kinkyuDasshutsu() {
        var r = new BaraRecipes();
        var neck = r.at("neck", null, 0, -0.2f, 0);
        r.split(neck, 0, 1.4f);
        r.sound(neck, 0, 10, SWEEP, 0.7f, 1.8f);
        r.sound(neck, 12, 8, SNAP, 1.2f, 0.8f);
        return r.fx;
    }

    /** Il disco di lame sulla pietra. */
    static FX baraSenbei() {
        var r = new BaraRecipes();
        var waist = r.at("waist", null, 0.3f, -0.9f, 0);
        r.split(waist, 0, 0.9f);
        r.chips("sparks", r.at("ground", null, 0.8f, -1.4f, 0), SPARK, 1, 18, 6, 0.04f, 0.1f);
        r.sound(waist, 0, 20, SAW, 1, 1.8f);
        r.sound(waist, 14, 18, SAW, 0.8f, 1.6f);
        return r.fx;
    }

    static FX baraFestival() {
        var r = new BaraRecipes();
        int windup = 6, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.6f, 0);
        for (int i = 0; i < 4; i++) r.sound(body, i, 6, SNAP, 1.2f, 0.9f + i * 0.2f);
        r.sound(body, windup, 10, SWEEP, 0.6f, 1.5f);
        r.sound(body, windup + 10, 10, SWEEP, 0.6f, 1.2f);
        r.goOut(body, all, new HDRColor(0.8f, 0.75f, 0.85f, 0.2f, 1f));
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX kirimomiCircus() {
        var r = new BaraRecipes();
        var body = r.at("body", null, 0, -0.5f, 0);
        for (int i = 0; i < 5; i++) r.sound(body, i * 4, 8, SWEEP, 0.9f, 0.9f + i * 0.17f);
        r.split(body, 0, 1.1f);
        return r.fx;
    }

    static FX circusCrash() {
        var r = new BaraRecipes();
        var ground = r.at("ground", null, 0, 0.07f, 0);
        r.mark("crack", ground, "crack", 0, 60, 3.4f);
        r.flat(r.ring("ring", ground, wave(AIR), 0, 5, 7));
        r.dust("dust", ground, 0, 14, 1);
        r.chips("chips", ground, STONE, 0, 14, 7, 0.07f, 0.18f);
        r.sound(ground, 0, 20, id(SoundEvents.PLAYER_BIG_FALL), 1.6f, 0.6f);
        r.sound(ground, 0, 20, id(SoundEvents.MACE_SMASH_GROUND), 1, 0.8f);
        r.shake(ground, 0, 0.7f, 8, 9);
        return r.fx;
    }

    static FX baraCar() {
        var r = new BaraRecipes();
        var ground = r.at("ground", null, 0, 0.2f, 0);
        r.dust("dust", ground, 2, 10, 0.6f);
        for (int i = 0; i < 3; i++) r.sound(ground, i * 2, 6, SNAP, 1.2f, 0.8f + i * 0.25f);
        r.sound(ground, 5, 20, id(SoundEvents.MINECART_RIDING), 0.5f, 1.6f);
        return r.fx;
    }
}
