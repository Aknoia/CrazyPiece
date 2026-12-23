package crazypiece.dev;

import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.emitter.particle.FacingMode;
import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.particle.ParticleConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Gli effetti del modello leopardo. Un animale non emette luce: solchi, polvere, pelo che vola, sangue disegnato come un
 * lampo rosso, e molti suoni.
 */
final class LeopardRecipes extends BodyRecipe {
    private static final HDRColor AIR = new HDRColor(1f, 0.96f, 0.88f, 0.7f, 1.1f);
    private static final HDRColor GOLD = new HDRColor(0.9f, 0.68f, 0.28f, 0.9f, 1f);
    private static final HDRColor RED = new HDRColor(0.78f, 0.1f, 0.08f, 0.95f, 1.2f);
    private static final ResourceLocation GROWL = SoundEvents.OCELOT_DEATH.getLocation();
    private static final ResourceLocation ROAR = SoundEvents.RAVAGER_ROAR.getLocation();
    private static final ResourceLocation SWEEP = SoundEvents.PLAYER_ATTACK_SWEEP.getLocation();
    private static final ResourceLocation THUD = SoundEvents.PLAYER_ATTACK_KNOCKBACK.getLocation();
    private static final ResourceLocation JAWS = SoundEvents.EVOKER_FANGS_ATTACK.getLocation();
    private static final ResourceLocation TAIL = SoundEvents.LEASH_KNOT_PLACE.getLocation();

    private LeopardRecipes() {}

    /** Cresce a scatti: tre spinte d'aria, ognuna più alta, e il pelo che salta via. */
    static FX leopardHybrid() {
        var r = new LeopardRecipes();
        for (int i = 0; i < 3; i++) {
            r.ring("push_" + i, r.at("body_" + i, null, 0, 0.7f + i * 0.5f, 0), near(wave(AIR)), i * 4, 2 + i, 6);
        }
        r.fur(r.at("fur", null, 0, 1.2f, 0), 4, 18, 0.7f);
        r.dust("dust", r.at("ground", null, 0, 0.1f, 0), 8, 10, 0.8f);
        var voice = r.at("voice", null, 0, 1.8f, 0);
        r.sound(voice, 0, 20, GROWL, 1.4f, 0.55f);
        r.sound(voice, 7, 40, ROAR, 0.8f, 1.35f);
        r.shake(voice, 8, 0.4f, 6, 8);
        return r.fx;
    }

    /** Cade sulle quattro zampe. */
    static FX leopardBeast() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.fur(r.at("fur", null, 0, 0.8f, 0), 0, 16, 0.6f);
        r.flat(r.ring("ring", ground, wave(AIR), 3, 4, 7));
        r.dust("dust", ground, 3, 12, 0.9f);
        r.sound(ground, 0, 20, GROWL, 1.6f, 0.45f);
        r.sound(ground, 3, 10, THUD, 1, 0.6f);
        return r.fx;
    }

    static FX clawsRight() {
        return slash(28, 1.1f, 1.7f);
    }

    static FX clawsLeft() {
        return slash(152, 1, 1.7f);
    }

    /** Il terzo colpo: le due mani insieme, a croce. */
    static FX clawsCross() {
        var r = new LeopardRecipes();
        var front = r.at("front", null, 1.8f, -0.4f, 0);
        r.marks("right", front, 28, 2.3f, 0);
        r.marks("left", front, 152, 2.3f, 0);
        r.sound(front, 0, 12, SWEEP, 1.3f, 0.75f);
        r.sound(front, 0, 12, GROWL, 0.8f, 0.7f);
        r.shake(front, 1, 0.4f, 5, 6);
        return r.fx;
    }

    private static FX slash(float angle, float pitch, float size) {
        var r = new LeopardRecipes();
        var front = r.at("front", null, 1.7f, -0.35f, 0);
        r.marks("marks", front, angle, size, 0);
        r.sound(front, 0, 12, SWEEP, 1, pitch);
        return r.fx;
    }

    /** I tre solchi paralleli, di faccia a chi colpisce. */
    private void marks(String name, IFXObject parent, float angle, float size, int at) {
        var marks = emitter(name, parent, near(drawn("leopard_slash")), still());
        burst(marks.config, at, 1, 6);
        marks.config.setStartSize(size(size, size));
        marks.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), NumberFunction.constant(angle)));
        grow(marks.config);
        fade(marks.config);
    }

    /** Una scia rossa che sale dalla preda: la vede solo chi caccia. */
    static FX scent() {
        var r = new LeopardRecipes();
        var prey = r.group("prey");
        var trail = r.steam("trail", prey, ball(0.3f), new HDRColor(0.8f, 0.12f, 0.1f, 0.4f, 1.2f), 0.4f);
        burst(trail.config, 0, 4, 0);
        trail.config.setStartLifetime(between(12, 20));
        upward(trail.config, 0.8f, 1.8f);
        return r.fx;
    }

    /** Basso sulle zampe, le unghie nella terra. */
    static FX pounceCharge() {
        var r = new LeopardRecipes();
        int windup = 12, loop = 20, all = windup + loop;
        var ground = r.at("ground", null, -0.4f, -1, 0);
        var dust = r.steam("scrape", ground, ring(0.4f), DUST, 0.4f);
        toGround(dust.config, 3);
        loop(dust.config, loop, 0.4f, 8, 14);
        r.play(dust, 0, all);
        r.sound(ground, 0, 20, GROWL, 0.9f, 0.4f);
        r.goOut(ground, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    static FX pounce() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, -0.6f, -1.2f, 0);
        r.dust("dust", ground, 0, 16, 0.7f);
        var lines = r.emitter("lines", r.group("start"), near(sparks(AIR)), ball(0.8f));
        burst(lines.config, 0, 14, 0);
        lines.config.setStartLifetime(between(5, 9));
        forward(lines.config, 12, 20);
        lines.config.setStartSize(size(0.05f, 0.1f));
        r.sound(ground, 0, 20, ROAR, 0.7f, 1.6f);
        r.sound(ground, 0, 10, SWEEP, 1, 0.6f);
        return r.fx;
    }

    /** Il peso intero dell'animale sulla preda. */
    static FX pounceLand() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.flat(r.ring("ring", ground, wave(AIR), 0, 5, 8));
        r.dust("dust", ground, 0, 18, 1);
        r.sound(ground, 0, 14, THUD, 1.6f, 0.6f);
        r.sound(ground, 0, 14, SoundEvents.RAVAGER_STEP.getLocation(), 1.5f, 0.7f);
        r.shake(ground, 0, 0.6f, 7, 9);
        return r.fx;
    }

    static FX bite() {
        var r = new LeopardRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var mouth = r.at("mouth", null, 0.6f, -0.1f, 0);
        r.sound(mouth, 0, 10, JAWS, 1, 1.3f);
        r.sound(mouth, windup, 20, GROWL, 0.7f, 0.5f);
        r.goOut(mouth, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Uno strappo: gocce rosse dove sono i denti. */
    static FX biteTear() {
        var r = new LeopardRecipes();
        var wound = r.group("impact");
        r.pop("flash", wound, near(glow(RED)), 0, 4, 0.7f);
        r.streaks("drops", wound, near(sparks(RED)), ball(0.12f), 0, 9, 3, 2, 5, 0.06f, 0.13f);
        r.sound(wound, 0, 8, JAWS, 0.8f, 1.6f);
        r.shake(wound, 0, 0.15f, 3, 4);
        return r.fx;
    }

    static FX tailGrip() {
        var r = new LeopardRecipes();
        int windup = 3, loop = 20, all = windup + loop;
        var body = r.at("body", null, -0.4f, -0.8f, 0);
        r.sound(body, 0, 10, SWEEP, 0.9f, 1.3f);
        r.goOut(body, all, DUST);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** La coda che stringe: la disegna {@code LeopardView}, qui c'è il suono. */
    static FX tailWrap() {
        var r = new LeopardRecipes();
        r.sound(r.group("impact"), 0, 8, TAIL, 0.7f, 0.7f);
        return r.fx;
    }

    /** I muscoli si stringono: gli anelli d'aria partono larghi e si chiudono sul corpo. */
    static FX kamieBushin() {
        var r = new LeopardRecipes();
        for (int i = 0; i < 3; i++) {
            var ring = r.ring("squeeze_" + i, r.at("body_" + i, null, 0, 0.5f + i * 0.6f, 0), near(wave(AIR)), i * 2, 3, 7);
            r.flat(ring);
            ring.config.sizeOverLifetime.setEnable(true);
            ring.config.sizeOverLifetime.setSize(uniform(curve(1, 0, 1, 0.8f, 0.25f, 1, 0.2f)));
        }
        r.fur(r.at("fur", null, 0, 1.1f, 0), 5, 10, 0.4f);
        var voice = r.at("voice", null, 0, 1.4f, 0);
        r.sound(voice, 0, 20, TAIL, 1.2f, 0.5f);
        r.sound(voice, 5, 14, SWEEP, 1, 1.7f);
        return r.fx;
    }

    /** Il contrario: il corpo torna grosso in un colpo solo. */
    static FX kaijo() {
        var r = new LeopardRecipes();
        r.ring("push", r.at("body", null, 0, 1.2f, 0), near(wave(AIR)), 0, 5, 7);
        r.flat(r.ring("ground_ring", r.at("ground", null, 0, 0.1f, 0), wave(AIR), 0, 6, 8));
        r.dust("dust", r.at("feet", null, 0, 0.1f, 0), 0, 14, 0.9f);
        var voice = r.at("voice", null, 0, 1.8f, 0);
        r.sound(voice, 0, 30, ROAR, 0.9f, 1.1f);
        r.shake(voice, 0, 0.5f, 6, 8);
        return r.fx;
    }

    static FX maul() {
        var r = new LeopardRecipes();
        var front = r.at("front", null, 1.4f, 0, 0);
        for (int i = 0; i < 4; i++) {
            r.marks("marks_" + i, front, i % 2 == 0 ? 28 : 152, 1.3f + i * 0.15f, i * 4 + 1);
            r.sound(front, i * 4 + 1, 8, SWEEP, 0.8f, 1.4f - i * 0.1f);
        }
        r.dust("dust", r.at("ground", null, 1.2f, -0.6f, 0), 1, 12, 0.7f);
        r.sound(front, 0, 24, GROWL, 1.4f, 0.4f);
        return r.fx;
    }

    /** L'ultimo strappo, e la preda che vola via. */
    static FX maulThrow() {
        var r = new LeopardRecipes();
        var wound = r.group("impact");
        r.pop("flash", wound, near(glow(RED)), 0, 5, 1.1f);
        r.streaks("drops", wound, near(sparks(RED)), ball(0.2f), 0, 14, 4, 3, 7, 0.07f, 0.15f);
        r.ring("ring", wound, near(wave(AIR)), 0, 2.6f, 6);
        r.sound(wound, 0, 20, ROAR, 0.8f, 1.5f);
        r.sound(wound, 0, 10, THUD, 1.4f, 0.7f);
        r.shake(wound, 0, 0.5f, 5, 7);
        return r.fx;
    }

    /** Raso terra: linee d'aria e polvere dietro. */
    static FX dash() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, -0.4f, -1.3f, 0);
        r.dust("dust", ground, 0, 14, 0.6f);
        var lines = r.emitter("lines", r.group("body"), near(sparks(GOLD)), ball(0.7f));
        stream(lines.config, 6, 3, 4, 8);
        lines.config.setSimulationSpace(ParticleConfig.Space.World);
        forward(lines.config, 6, 12);
        lines.config.setStartSize(size(0.05f, 0.11f));
        fade(lines.config);
        r.sound(ground, 0, 14, GROWL, 0.9f, 1.3f);
        r.sound(ground, 0, 10, SWEEP, 1.1f, 0.7f);
        return r.fx;
    }

    /** L'artigliata in fondo allo scatto: i solchi più grandi di tutti. */
    static FX dashSlash() {
        var r = new LeopardRecipes();
        var front = r.at("front", null, 1.9f, -0.35f, 0);
        r.marks("marks", front, 24, 3, 1);
        r.marks("echo", r.at("echo_at", null, 2.4f, -0.35f, 0), 24, 2.4f, 3);
        r.sound(front, 1, 12, SWEEP, 1.4f, 0.8f);
        r.sound(front, 1, 14, ROAR, 0.6f, 1.7f);
        r.shake(front, 2, 0.35f, 5, 6);
        return r.fx;
    }

    /** Il salto e la ruota: un anello d'aria intorno al corpo che gira. */
    static FX wheel() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, 0, -1.8f, 0);
        r.dust("dust", ground, 0, 14, 0.8f);
        r.flat(r.ring("jump", ground, near(wave(AIR)), 0, 3, 6));
        var body = r.at("body", null, 0, -0.7f, 0);
        for (int i = 0; i < 3; i++) {
            var spin = r.ring("spin_" + i, body, near(wave(AIR)), 2 + i * 4, 3, 5);
            spin.config.renderer.setFacingMode(FacingMode.EMITTER_TRANSFORM_XY);
            r.sound(body, 2 + i * 4, 8, SWEEP, 0.9f, 0.9f + i * 0.2f);
        }
        r.sound(body, 0, 20, ROAR, 0.7f, 1.4f);
        return r.fx;
    }

    /** Artigli e peso a terra insieme. */
    static FX wheelLand() {
        var r = new LeopardRecipes();
        var ground = r.at("ground", null, 0, 0.1f, 0);
        r.mark("crack", ground, "crack", 0, 60, 4.6f);
        r.flat(r.ring("ring", ground, wave(AIR), 0, 4, 8));
        r.flat(r.ring("ring_late", ground, wave(GOLD), 2, 2.8f, 7));
        r.dust("dust", ground, 0, 24, 1.6f);
        r.sound(ground, 0, 20, THUD, 2, 0.5f);
        r.sound(ground, 0, 20, SoundEvents.GENERIC_EXPLODE.value().getLocation(), 0.6f, 1.2f);
        r.sound(ground, 1, 20, ROAR, 0.9f, 1.1f);
        r.shake(ground, 0, 0.9f, 9, 12);
        return r.fx;
    }

    private void fur(IFXObject parent, int at, int count, float radius) {
        var fur = emitter("fur", parent, near(sparks(GOLD)), shell(radius));
        burst(fur.config, at, count, 0);
        fur.config.setSimulationSpace(ParticleConfig.Space.World);
        fur.config.setStartSpeed(between(1.5f, 4));
        fur.config.setStartLifetime(between(10, 20));
        fur.config.setStartSize(size(0.06f, 0.14f));
        weight(fur.config, 0.5f);
        fade(fur.config);
    }
}
