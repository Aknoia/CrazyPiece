package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Bane Bane no Mi: poche particelle, detriti dove spinge e linee dritte. Le molle le disegna {@code LimbView}. */
final class BaneRecipes extends BodyRecipe {
    private static final HDRColor COPPER = new HDRColor(0.95f, 0.68f, 0.45f, 0.9f, 1.2f);
    private static final ResourceLocation SPRING = id(SoundEvents.SLIME_BLOCK_FALL);
    private static final ResourceLocation TWANG = id(SoundEvents.CROSSBOW_SHOOT);
    private static final ResourceLocation COIL = id(SoundEvents.CHAIN_PLACE);
    private static final ResourceLocation THUD = id(SoundEvents.PLAYER_ATTACK_KNOCKBACK);

    private BaneRecipes() {}

    static FX springSnipeCharge() {
        var r = new BaneRecipes();
        int windup = 12, loop = 20, all = windup + loop;
        var feet = r.at("feet", null, 0, -1.2f, 0);
        for (int i = 0; i < 3; i++) r.sound(feet, i * 4, 8, COIL, 1.1f, 1.4f - i * 0.25f);
        r.chipping("chips", feet, STONE, ring(0.4f), all, 0.4f, 1.6f, 0.05f, 0.1f);
        r.goOut(feet, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX springSnipe() {
        var r = new BaneRecipes();
        var start = r.at("start", null, -0.5f, -0.8f, 0);
        r.rush("lines", r.group("body"), AIR, 0, 18, 0.6f, 18, 30);
        r.dust("dust", start, 0, 12, 0.6f);
        r.chips("chips", start, STONE, 0, 14, 6, 0.06f, 0.15f);
        r.across(r.ring("ring", start, near(wave(AIR)), 0, 2.6f, 6));
        r.sound(start, 0, 12, TWANG, 1.2f, 0.7f);
        r.sound(start, 0, 12, SPRING, 1.4f, 1.3f);
        return r.fx;
    }

    static FX springHopper() {
        var r = new BaneRecipes();
        int windup = 4, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0, -0.6f, 0);
        var trail = r.emitter("trail", body, near(sparks(COPPER)), ball(0.5f));
        loop(trail.config, loop, 1.2f, 5, 9);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        trail.config.setStartSpeed(between(0.1f, 0.4f));
        trail.config.setStartSize(size(0.05f, 0.1f));
        fade(trail.config);
        r.play(trail, 0, all);
        r.sound(body, 0, 10, COIL, 1, 1);
        r.goOut(body, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** La potenza cresce con i rimbalzi: segno, detriti e suono di molla. */
    static FX bounce() {
        var r = new BaneRecipes();
        var spot = r.at("spot", null, 0, 0.1f, 0);
        r.chips("chips", spot, STONE, 0, 10, 5, 0.06f, 0.13f);
        r.dust("dust", spot, 0, 6, 0.4f);
        r.ring("ring", spot, near(wave(AIR)), 0, 2, 5);
        r.sound(spot, 0, 10, SPRING, 1.6f, 1.5f);
        r.sound(spot, 0, 10, TWANG, 0.7f, 1.5f);
        return r.fx;
    }

    static FX springHit() {
        var r = new BaneRecipes();
        var hit = r.group("impact");
        r.across(r.ring("ring", hit, near(wave(AIR)), 0, 4, 7));
        r.rush("rush", hit, COPPER, 0, 14, 0.4f, 10, 20);
        r.pop("flash", hit, near(glow(COPPER)), 0, 4, 1);
        r.sound(hit, 0, 14, THUD, 1.6f, 0.7f);
        r.sound(hit, 0, 12, SPRING, 1, 0.8f);
        r.shake(hit, 0, 0.5f, 6, 9);
        return r.fx;
    }

    static FX springDeathKnockCharge() {
        var r = new BaneRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var arm = r.at("arm", null, 0.2f, -0.4f, 0.4f);
        for (int i = 0; i < 5; i++) r.sound(arm, i * 4, 8, COIL, 1.1f, 1.5f - i * 0.17f);
        r.chipping("glints", arm, COPPER, shell(0.3f), all, 0.3f, 0.6f, 0.04f, 0.08f);
        r.goOut(arm, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Scatta in due tick. */
    static FX springDeathKnock() {
        var r = new BaneRecipes();
        var start = r.at("start", null, 0.6f, -0.3f, 0);
        r.across(r.ring("recoil", start, near(wave(AIR)), 0, 2, 5));
        r.rush("lines", start, AIR, 0, 14, 0.3f, 24, 36);
        var hit = r.group("impact");
        r.across(r.ring("wave", hit, near(wave(AIR)), 2, 6, 8));
        r.pop("flash", hit, near(glow(COPPER)), 2, 4, 1.4f);
        r.rush("rush", hit, COPPER, 2, 16, 0.5f, 14, 26);
        r.dust("dust", hit, 2, 10, 0.7f);
        r.sound(start, 0, 14, TWANG, 1.6f, 0.5f);
        r.sound(hit, 2, 18, THUD, 2, 0.5f);
        r.sound(hit, 2, 18, id(SoundEvents.MACE_SMASH_AIR), 1, 0.8f);
        r.shake(hit, 2, 0.9f, 9, 12);
        return r.fx;
    }
}
