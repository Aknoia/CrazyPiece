package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/** Gli effetti del Kira Kira no Mi: schegge di riflesso e suoni di cristallo. Le facce del corpo le disegna {@code DiamondView}. */
final class KiraRecipes extends BodyRecipe {
    private static final HDRColor GEM = new HDRColor(0.5f, 0.91f, 0.82f, 1f, 1.5f);
    private static final HDRColor SHINE = new HDRColor(1f, 1f, 1f, 1f, 1.8f);
    private static final HDRColor DEEP = new HDRColor(0.17f, 0.48f, 0.47f, 1f, 1.1f);
    private static final ResourceLocation CHIME = id(SoundEvents.AMETHYST_BLOCK_CHIME);
    private static final ResourceLocation CLUSTER = id(SoundEvents.AMETHYST_CLUSTER_PLACE);

    private KiraRecipes() {}

    /** Dal petto agli arti, tre rintocchi sempre più alti. */
    static FX diamondBody() {
        var r = new KiraRecipes();
        for (int i = 0; i < 3; i++) {
            var body = r.at("body_" + i, null, 0, 1.1f, 0);
            r.streaks("glints_" + i, body, near(sparks(i == 1 ? SHINE : GEM)), shell(0.35f + i * 0.25f), i * 2, 7, 2, 0.5f, 1.6f, 0.06f, 0.13f);
            r.sound(body, i * 2, 24, CHIME, 1.6f, 0.8f + i * 0.3f);
        }
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.flat(r.ring("ring", ground, wave(GEM), 5, 2.6f, 7));
        r.sound(ground, 0, 14, CLUSTER, 1.4f, 0.6f);
        return r.fx;
    }

    static FX diamondOff() {
        var r = new KiraRecipes();
        var body = r.at("body", null, 0, 1, 0);
        r.chips("flakes", body, GEM, 0, 12, 2, 0.05f, 0.1f);
        r.sound(body, 0, 14, CHIME, 1, 0.5f);
        return r.fx;
    }

    /** Il colpo si rompe: le schegge sono sue, non del diamante. */
    static FX glance() {
        var r = new KiraRecipes();
        var skin = r.at("skin", null, 0.5f, -0.3f, 0);
        r.pop("flash", skin, near(glow(SHINE)), 0, 3, 0.6f);
        r.chips("shards", skin, SHINE, 0, 10, 6, 0.05f, 0.12f);
        r.sound(skin, 0, 10, id(SoundEvents.ANVIL_LAND), 0.35f, 1.9f);
        r.sound(skin, 0, 16, CHIME, 1.4f, 1.6f);
        return r.fx;
    }

    /** Atterra davanti all'alleato: una parete di riflessi. */
    static FX diamondShield() {
        var r = new KiraRecipes();
        r.rush("rush", r.group("start"), GEM, 0, 10, 0.4f, 5, 11);
        var wall = r.at("wall", null, 0.9f, -0.5f, 0);
        r.across(r.ring("ring", wall, near(wave(GEM)), 6, 4, 9));
        r.streaks("glints", wall, near(sparks(SHINE)), shell(1), 6, 14, 3, 0.3f, 1, 0.06f, 0.14f);
        r.sound(wall, 0, 10, id(SoundEvents.PLAYER_ATTACK_SWEEP), 0.8f, 0.6f);
        r.sound(wall, 6, 20, CLUSTER, 1.6f, 0.5f);
        r.sound(wall, 6, 24, CHIME, 1.6f, 0.9f);
        r.shake(wall, 6, 0.25f, 4, 6);
        return r.fx;
    }

    static FX brilliantPunkCharge() {
        var r = new KiraRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var shoulder = r.at("shoulder", null, 0.4f, -0.45f, 0.3f);
        r.chipping("glints", shoulder, SHINE, shell(0.35f), all, 0.6f, 0.8f, 0.05f, 0.1f);
        var ground = r.at("ground", null, 0, -1.4f, 0);
        r.groundDust(ground, all, 0.6f, 0.4f);
        for (int i = 0; i < 3; i++) r.sound(shoulder, i * 7, 16, CHIME, 1.2f, 0.6f + i * 0.2f);
        r.goOut(ground, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il peso che si mette in moto. */
    static FX brilliantPunk() {
        var r = new KiraRecipes();
        var body = r.at("body", null, 0.3f, -0.6f, 0);
        r.rush("trail", body, GEM, 0, 14, 0.6f, 4, 10);
        r.rush("trail_late", body, SHINE, 6, 14, 0.6f, 12, 22);
        r.dust("dust", r.at("ground", null, -0.4f, -1.4f, 0), 0, 14, 0.7f);
        for (int i = 0; i < 4; i++) r.sound(body, i * 4, 8, id(SoundEvents.IRON_GOLEM_STEP), 1.2f, 0.6f + i * 0.1f);
        r.sound(body, 0, 24, CHIME, 1.2f, 0.7f);
        r.shake(body, 0, 0.3f, 12, 6);
        return r.fx;
    }

    static FX punkHit() {
        var r = new KiraRecipes();
        var hit = r.group("impact");
        r.across(r.ring("wave", hit, near(wave(SHINE)), 0, 4.6f, 7));
        r.ring("wave_wide", hit, near(wave(GEM)), 1, 6, 9);
        r.chips("shards", hit, GEM, 0, 20, 9, 0.08f, 0.2f);
        r.chips("dark", hit, DEEP, 0, 8, 7, 0.08f, 0.16f);
        r.rush("rush", hit, SHINE, 0, 14, 0.5f, 10, 22);
        r.sound(hit, 0, 20, id(SoundEvents.ANVIL_LAND), 0.8f, 0.6f);
        r.sound(hit, 0, 20, id(SoundEvents.AMETHYST_CLUSTER_BREAK), 1.8f, 0.6f);
        r.sound(hit, 0, 16, id(SoundEvents.PLAYER_ATTACK_KNOCKBACK), 1.6f, 0.5f);
        r.shake(hit, 0, 0.8f, 8, 12);
        return r.fx;
    }

    /** Il pugno affonda, poi tre onde a tempo con il danno: {@code SPEED} blocchi per tick, una ogni cinque. */
    static FX diamondQuake() {
        var r = new KiraRecipes();
        int lands = 6;
        var ground = r.at("ground", null, 0, 0.1f, 0);
        var fist = r.at("fist", null, 0.8f, 0.1f, 0);
        r.mark("crack", fist, "crack", lands, 70, 5);
        r.chips("shards", fist, GEM, lands, 18, 8, 0.07f, 0.17f);
        r.chips("rubble", fist, STONE, lands, 14, 7, 0.08f, 0.2f);
        r.pop("flash", fist, near(glow(SHINE)), lands, 4, 1.4f);
        for (int i = 0; i < 3; i++) {
            int at = lands + i * 5;
            r.flat(r.ring("wave_" + i, ground, wave(i == 1 ? SHINE : GEM), at, 8, 8));
            var dust = r.steam("dust_" + i, ground, ring(1.5f + i * 2.5f), DUST, 0.8f);
            toGround(dust.config, 3);
            burst(dust.config, at + 1 + i, 12, 0);
            dust.config.setStartLifetime(between(8, 16));
            upward(dust.config, 0.6f, 1.6f);
            r.sound(ground, at, 16, id(SoundEvents.WARDEN_HEARTBEAT), 1.8f, 0.6f + i * 0.1f);
            r.shake(ground, at, 0.8f - i * 0.2f, 6, 14);
        }
        r.sound(fist, lands, 20, id(SoundEvents.ANVIL_LAND), 0.8f, 0.5f);
        r.sound(fist, lands, 20, id(SoundEvents.GENERIC_EXPLODE.value()), 0.8f, 0.7f);
        r.sound(fist, 0, 16, CHIME, 1.2f, 0.7f);
        return r.fx;
    }

    static FX diamondKick() {
        var r = new KiraRecipes();
        var foot = r.at("foot", null, 1.5f, -0.7f, 0);
        r.across(r.ring("ring", foot, near(wave(SHINE)), 4, 2.8f, 6));
        r.across(r.ring("ring_far", r.at("far", null, 2.6f, -0.7f, 0), near(wave(GEM)), 5, 4, 7));
        r.rush("rush", foot, GEM, 4, 16, 0.35f, 10, 20);
        r.chips("shards", foot, GEM, 4, 8, 5, 0.05f, 0.11f);
        r.dust("dust", r.at("ground", null, -0.2f, -1.4f, 0), 3, 8, 0.5f);
        r.sound(foot, 0, 12, CHIME, 1, 1.1f);
        r.sound(foot, 3, 12, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.2f, 0.6f);
        r.shake(foot, 4, 0.35f, 5, 6);
        return r.fx;
    }

    /** Lo solleva, un attimo fermo, poi via. */
    static FX diamondThrow() {
        var r = new KiraRecipes();
        var body = r.at("body", null, 0.2f, 0.3f, 0);
        r.streaks("glints", body, near(sparks(SHINE)), shell(0.5f), 2, 10, 2, 0.4f, 1.2f, 0.06f, 0.13f);
        r.dust("dust", r.at("ground", null, 0, -1.4f, 0), 5, 10, 0.7f);
        r.rush("rush", body, GEM, 9, 16, 0.5f, 12, 24);
        r.across(r.ring("ring", r.at("out", null, 1.2f, 0.4f, 0), near(wave(SHINE)), 9, 3.4f, 7));
        r.sound(body, 0, 12, id(SoundEvents.ARMOR_EQUIP_DIAMOND.value()), 1.4f, 0.6f);
        r.sound(body, 2, 20, CHIME, 1.2f, 0.7f);
        r.sound(body, 9, 14, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.5f, 0.5f);
        r.shake(body, 9, 0.35f, 5, 6);
        return r.fx;
    }

    static FX crash() {
        var r = new KiraRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.mark("crack", ground, "crack", 0, 60, 3.4f);
        r.flat(r.ring("ring", ground, wave(AIR), 0, 3.5f, 7));
        r.chips("rubble", ground, STONE, 0, 14, 7, 0.08f, 0.18f);
        r.dust("dust", ground, 0, 18, 1.1f);
        r.sound(ground, 0, 20, id(SoundEvents.GENERIC_EXPLODE.value()), 0.7f, 1.1f);
        r.sound(ground, 0, 14, id(SoundEvents.PLAYER_ATTACK_KNOCKBACK), 1.6f, 0.5f);
        r.shake(ground, 0, 0.6f, 7, 12);
        return r.fx;
    }

    /** Su insieme: la scia di riflessi resta nell'aria. */
    static FX diamondFall() {
        var r = new KiraRecipes();
        var feet = r.at("feet", null, 0, -1.4f, 0);
        r.flat(r.ring("jump", feet, near(wave(AIR)), 4, 4, 7));
        r.dust("dust", feet, 4, 18, 0.9f);
        var body = r.at("body", null, 0.3f, -0.6f, 0);
        var trail = r.emitter("trail", body, near(sparks(GEM)), ball(0.6f));
        delay(trail.config, 4);
        stream(trail.config, 22, 2, 7, 14);
        trail.config.setSimulationSpace(ParticleConfig.Space.World);
        trail.config.setStartSpeed(between(0, 0.5f));
        trail.config.setStartSize(size(0.06f, 0.14f));
        fade(trail.config);
        r.sound(body, 0, 12, id(SoundEvents.ARMOR_EQUIP_DIAMOND.value()), 1.4f, 0.7f);
        r.sound(body, 4, 24, CHIME, 1.4f, 0.8f);
        r.sound(body, 4, 14, id(SoundEvents.PLAYER_ATTACK_SWEEP), 1.4f, 0.5f);
        r.shake(body, 4, 0.3f, 4, 6);
        return r.fx;
    }

    /** Il peso di due corpi, uno dei quali di diamante. */
    static FX fallLand() {
        var r = new KiraRecipes();
        var ground = r.at("ground", null, 0.6f, 0.1f, 0);
        r.mark("crack", ground, "crack", 0, 80, 6);
        r.flat(r.ring("ring", ground, wave(SHINE), 0, 4.5f, 8));
        r.flat(r.ring("ring_wide", ground, wave(GEM), 2, 6.5f, 10));
        r.chips("shards", ground, GEM, 0, 20, 9, 0.08f, 0.2f);
        r.chips("rubble", ground, STONE, 0, 16, 8, 0.09f, 0.2f);
        r.dust("dust", ground, 0, 22, 1.7f);
        r.sound(ground, 0, 24, id(SoundEvents.GENERIC_EXPLODE.value()), 1.1f, 0.8f);
        r.sound(ground, 0, 20, id(SoundEvents.ANVIL_LAND), 0.8f, 0.5f);
        r.sound(ground, 0, 20, CLUSTER, 1.8f, 0.5f);
        r.shake(ground, 0, 1.1f, 10, 16);
        return r.fx;
    }
}
