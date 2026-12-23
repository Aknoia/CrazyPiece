package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaRamp;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import crazypiece.fruit.gomu.GomuFx;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Gli effetti del Gomu Gomu. La firma: quasi niente particelle. L'arto lo disegna {@code StretchLayer}; qui ci sono l'aria che
 * si sposta, la polvere, il vapore e i suoni della gomma.
 */
final class GomuRecipes extends FxRecipe {
    private static final HDRColor AIR = new HDRColor(0.96f, 0.96f, 0.96f, 0.8f, 1.1f);
    private static final HDRColor FAINT = new HDRColor(0.9f, 0.9f, 0.92f, 0.3f, 0.8f);
    private static final HDRColor PINK = new HDRColor(1f, 0.78f, 0.74f, 0.34f, 1f);
    private static final HDRColor WHITE_STEAM = new HDRColor(0.97f, 0.97f, 0.98f, 0.32f, 1f);
    private static final ResourceLocation RUBBER = SoundEvents.SLIME_SQUISH.getLocation();
    private static final ResourceLocation STRETCH = SoundEvents.SLIME_BLOCK_STEP.getLocation();
    private static final ResourceLocation SMACK = SoundEvents.PLAYER_ATTACK_STRONG.getLocation();
    private static final ResourceLocation THUD = SoundEvents.PLAYER_ATTACK_KNOCKBACK.getLocation();
    private static final ResourceLocation BLAST = SoundEvents.GENERIC_EXPLODE.value().getLocation();
    private static final ResourceLocation PUFF = SoundEvents.FIRE_EXTINGUISH.getLocation();
    private static final ResourceLocation SWEEP = SoundEvents.PLAYER_ATTACK_SWEEP.getLocation();

    private GomuRecipes() {}

    static FX pistolCharge() {
        return pull(16, 1.1f);
    }

    static FX bazookaCharge() {
        return pull(16, 0.8f);
    }

    /** La gomma tesa: si sente più di quanto si veda. */
    private static FX pull(int windup, float pitch) {
        var r = new GomuRecipes();
        int loop = 20, all = windup + loop;
        var back = r.at("back", null, -0.9f, -0.3f, 0.3f);
        for (int i = 0; i < 4; i++) r.sound(back, i * windup / 4, 8, STRETCH, 0.7f, pitch + i * 0.18f);
        r.goOut(back, all, WHITE_STEAM);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX pistol() {
        return punch(GomuFx.PISTOL.travelTicks(), 1.6f, 6, 0.35f, 1.2f);
    }

    static FX jetPistol() {
        var r = new GomuRecipes();
        r.blow(GomuFx.JET_PISTOL.travelTicks(), 2, 8, 0.5f, 1.5f);
        var start = r.steam("start", r.group("start"), ball(0.3f), PINK, 0.6f);
        burst(start.config, 0, 6, 0);
        start.config.setStartLifetime(between(10, 18));
        return r.fx;
    }

    static FX bazooka() {
        var r = new GomuRecipes();
        r.blow(GomuFx.BAZOOKA.travelTicks(), 3, 14, 0.8f, 0.8f);
        r.sound(r.group("hit"), 0, 1, THUD, 0.01f, 1);
        return r.fx;
    }

    private static FX punch(int flight, float ring, int dust, float shake, float pitch) {
        var r = new GomuRecipes();
        r.blow(flight, ring, dust, shake, pitch);
        return r.fx;
    }

    /** Un cerchio d'aria al polso quando parte, uno sul bersaglio quando arriva. */
    private void blow(int flight, float size, int dust, float shake, float pitch) {
        var wrist = at("wrist", null, 2.2f, -0.35f, 0.3f);
        across(ring("wrist_ring", wrist, near(wave(FAINT)), 0, size * 0.4f, 4));
        var hit = group("impact");
        across(ring("hit_ring", hit, near(wave(AIR)), flight, size, 6));
        dust("dust", hit, flight, dust, size * 0.35f);
        sound(wrist, 0, 10, RUBBER, 1, pitch);
        sound(hit, flight, 14, SMACK, 1.2f, pitch * 0.85f);
        shake(hit, flight, shake, 5, 7);
    }

    /** Le braccia che non si riescono a seguire: pugni sfocati verso il bersaglio. */
    static FX gatling() {
        var r = new GomuRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var body = r.at("body", null, 0.9f, -0.3f, 0);
        var material = drawn("gomu_fist");
        material.color = new HDRColor(1f, 1f, 1f, 0.5f, 1f);
        var fists = r.emitter("fists", body, near(material), ball(0.55f));
        loop(fists.config, loop, 1.6f, 5, 8);
        forward(fists.config, 14, 20);
        fists.config.setStartSize(size(0.2f, 0.34f));
        fade(fists.config);
        r.play(fists, windup, loop);
        var lines = r.emitter("lines", body, near(sparks(AIR)), ball(0.7f));
        loop(lines.config, loop, 1, 4, 7);
        forward(lines.config, 16, 24);
        lines.config.setStartSize(size(0.05f, 0.1f));
        r.play(lines, windup, loop);
        for (int i = 0; i < 5; i++) r.sound(body, windup + i * 4, 4, i % 2 == 0 ? RUBBER : SMACK, 0.6f, 1.3f + i * 0.05f);
        r.goOut(body, all, WHITE_STEAM);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Ogni pugno vero sposta appena l'aria. */
    static FX gatlingFist() {
        var r = new GomuRecipes();
        r.across(r.ring("ring", r.group("impact"), near(wave(AIR)), 1, 0.8f, 4));
        return r.fx;
    }

    /** Il piede passa a mezzo cerchio e alza la polvere. */
    static FX muchi() {
        var r = new GomuRecipes();
        var body = r.group("start");
        r.dust("dust", body, 2, 16, 3.2f);
        r.flat(r.ring("arc", body, wave(FAINT), 1, 11, 5));
        r.sound(body, 0, 12, STRETCH, 1, 0.8f);
        r.sound(body, 1, 12, SWEEP, 1.4f, 0.7f);
        return r.fx;
    }

    static FX rocket() {
        var r = new GomuRecipes();
        var hand = r.group("impact");
        r.dust("grab", hand, GomuFx.ROCKET.travelTicks(), 5, 0.2f);
        r.sound(hand, GomuFx.ROCKET.travelTicks(), 8, SoundEvents.LEASH_KNOT_PLACE.getLocation(), 1.2f, 0.8f);
        var body = r.group("start");
        r.sound(body, 0, 8, STRETCH, 1, 0.9f);
        r.sound(body, GomuFx.ROCKET.travelTicks(), 20, RUBBER, 1.3f, 0.6f);
        return r.fx;
    }

    /** L'aria calciata si apre sotto i piedi. */
    static FX airKick() {
        var r = new GomuRecipes();
        var feet = r.at("feet", null, -0.6f, -1.6f, 0);
        r.across(r.ring("ring", feet, wave(AIR), 0, 3, 7));
        var steam = r.steam("steam", feet, ball(0.4f), WHITE_STEAM, 0.9f);
        burst(steam.config, 0, 8, 0);
        steam.config.setStartLifetime(between(10, 18));
        r.sound(feet, 0, 12, RUBBER, 1.6f, 0.5f);
        r.sound(feet, 0, 12, BLAST, 0.5f, 1.8f);
        return r.fx;
    }

    static FX fusen() {
        var r = new GomuRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var belly = r.at("belly", null, 0, -0.6f, 0);
        r.sound(belly, 0, 14, SoundEvents.PUFFER_FISH_BLOW_UP.getLocation(), 1.6f, 0.7f);
        r.sound(belly, windup + 4, 10, STRETCH, 0.4f, 0.6f);
        // L'aria esce tutta dalla bocca.
        var breath = r.steam("breath", r.at("mouth", null, 0.4f, -0.1f, 0), ball(0.1f), WHITE_STEAM, 0.5f);
        stream(breath.config, 8, 2, 10, 18);
        forward(breath.config, 3, 7);
        r.play(breath, all, 8);
        r.sound(belly, all, 14, SoundEvents.PUFFER_FISH_BLOW_OUT.getLocation(), 1.6f, 0.9f);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Morde il pollice e soffia: l'aria corre lungo il braccio. */
    static FX gigantPistolCharge() {
        var r = new GomuRecipes();
        int windup = 40, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.45f, -0.15f, 0);
        var steam = r.steam("steam", hand, ball(0.25f), WHITE_STEAM, 0.45f);
        loop(steam.config, loop, 0.6f, 10, 18);
        r.play(steam, 0, all);
        for (int i = 0; i < 4; i++) {
            r.sound(hand, i * 10, 10, SoundEvents.PUFFER_FISH_BLOW_UP.getLocation(), 1 + i * 0.2f, 1.1f - i * 0.17f);
            r.ring("pulse_" + i, r.at("arm", null, 0.1f, -0.3f, 0.5f), near(wave(AIR)), i * 10, 0.8f + i * 0.5f, 8);
        }
        r.goOut(hand, all, WHITE_STEAM);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Una nave intera non lo ferma: schiaccia il terreno e l'aria. */
    static FX gigantPistol() {
        var r = new GomuRecipes();
        int flight = GomuFx.GIGANT_PISTOL.travelTicks();
        var travel = r.group("travel");
        var wake = r.steam("wake", travel, ball(1.4f), WHITE_STEAM, 1.6f);
        wake.config.setSimulationSpace(ParticleConfig.Space.World);
        stream(wake.config, flight, 3, 10, 20);
        var hit = r.group("impact");
        r.across(r.ring("ring", hit, huge(wave(AIR)), flight, 11, 9));
        r.across(r.ring("ring_late", hit, huge(wave(AIR)), flight + 3, 7, 9));
        r.dust("dust", hit, flight, 34, 2);
        r.crack(hit, flight, 7);
        r.sound(travel, 0, 20, RUBBER, 2, 0.5f);
        r.sound(hit, flight, 40, BLAST, 2.5f, 0.6f);
        r.sound(hit, flight, 20, THUD, 2, 0.5f);
        r.shake(hit, flight, 1.6f, 14, 20);
        return r.fx;
    }

    /** Il pugno a terra, le vene che pompano, il vapore. */
    static FX gearSecond() {
        var r = new GomuRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.flat(r.ring("ring", ground, wave(AIR), 6, 5, 9));
        var steam = r.steam("steam", ground, ring(0.7f), PINK, 1.1f);
        burst(steam.config, 6, 22, 0);
        steam.config.setStartLifetime(between(16, 30));
        upward(steam.config, 1.4f, 3.6f);
        r.sound(ground, 0, 12, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 2, 1.3f);
        r.sound(ground, 6, 12, SoundEvents.WARDEN_HEARTBEAT.getLocation(), 2, 1.8f);
        r.sound(ground, 6, 24, PUFF, 1.2f, 0.7f);
        r.shake(ground, 6, 0.4f, 6, 8);
        return r.fx;
    }

    /** Poco, perché resta acceso a lungo e chi lo usa deve vedere. */
    static FX gearSecondAura() {
        var r = new GomuRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        var body = r.at("body", null, -0.1f, -0.7f, 0);
        var steam = r.steam("steam", body, shell(0.45f), PINK, 0.55f);
        steam.config.setSimulationSpace(ParticleConfig.Space.World);
        loop(steam.config, loop, 0.45f, 12, 22);
        upward(steam.config, 0.8f, 1.8f);
        r.play(steam, 0, all);
        r.goOut(body, all, PINK);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Soffia nel braccio indurito e il corpo si gonfia di colpo. */
    static FX gearFourth() {
        var r = new GomuRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        var body = r.at("body", null, 0, 1.2f, 0);
        r.ring("burst", body, huge(wave(AIR)), 8, 9, 9);
        r.flat(r.ring("ring", ground, huge(wave(AIR)), 8, 12, 11));
        var steam = r.steam("steam", body, shell(0.8f), WHITE_STEAM, 1.4f);
        burst(steam.config, 8, 26, 0);
        steam.config.setStartSpeed(between(2, 5));
        steam.config.setStartLifetime(between(14, 28));
        r.dust("dust", ground, 8, 18, 1.4f);
        r.sound(body, 0, 12, SoundEvents.PUFFER_FISH_BLOW_UP.getLocation(), 2, 0.6f);
        r.sound(body, 8, 30, BLAST, 1.6f, 0.8f);
        r.sound(body, 8, 20, SoundEvents.ANVIL_LAND.getLocation(), 0.6f, 0.6f);
        r.shake(body, 8, 1, 10, 14);
        return r.fx;
    }

    /** La fascia di vapore bianco dietro le spalle. */
    static FX gearFourthAura() {
        var r = new GomuRecipes();
        int windup = 1, loop = 20, all = windup + loop;
        for (int side = -1; side <= 1; side += 2) {
            var shoulder = r.at("shoulder", null, -0.35f, -0.15f, side * 0.4f);
            var material = near(flame(0.35f));
            colors(material, KilaRamp.Input.ALPHA, 0xFF9AA0B0, 0xFFD8DCE6, 0xFFFFFFFF);
            var flames = r.emitter("flames", shoulder, material, ball(0.12f));
            loop(flames.config, loop, 0.5f, 8, 13);
            upward(flames.config, 1, 2.2f);
            flames.config.setStartSize(size(0.35f, 0.6f));
            flameLife(flames.config);
            r.play(flames, 0, all);
        }
        r.goOut(r.group("body"), all, WHITE_STEAM);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il pugno rientra nel braccio: i cerchi si stringono. */
    static FX kongGunCharge() {
        var r = new GomuRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var fist = r.at("fist", null, -0.2f, -0.2f, 0.7f);
        for (int i = 0; i < 3; i++) {
            var ring = r.emitter("press_" + i, fist, near(wave(AIR)), still());
            burst(ring.config, i * 6, 1, 8);
            ring.config.setStartSize(size(2, 2));
            shrink(ring.config);
            r.sound(fist, i * 6, 8, STRETCH, 1.2f, 1.2f - i * 0.25f);
        }
        r.goOut(fist, all, WHITE_STEAM);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX kongGun() {
        var r = new GomuRecipes();
        int flight = GomuFx.KONG_GUN.travelTicks();
        r.blow(flight, 6, 24, 1.5f, 0.6f);
        var hit = r.group("impact");
        r.across(r.ring("ring_late", hit, huge(wave(AIR)), flight + 2, 9, 9));
        r.crack(hit, flight, 4.5f);
        r.sound(hit, flight, 30, BLAST, 2, 0.75f);
        return r.fx;
    }

    static FX boing() {
        var r = new GomuRecipes();
        var body = r.at("body", null, 0, -0.6f, 0);
        r.ring("ring", body, near(wave(AIR)), 0, 1.3f, 5);
        r.sound(body, 0, 10, RUBBER, 1, 1.5f);
        return r.fx;
    }

    // ---- pezzi ----

    /** Solo se il colpo arriva vicino al terreno. */
    private void crack(IFXObject parent, int at, float size) {
        var crack = flat(emitter("crack", parent, drawn("gomu_crack"), still()));
        toGround(crack.config, 4);
        burst(crack.config, at, 1, 70);
        crack.config.setStartSize(size(size, size));
        fade(crack.config);
    }
}
