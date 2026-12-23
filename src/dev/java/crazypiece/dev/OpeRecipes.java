package crazypiece.dev;

import com.lowdragmc.lowdraglib2.math.HDRColor;
import com.lowdragmc.photon.client.fx.FX;
import com.lowdragmc.photon.client.gameobject.IFXObject;
import com.lowdragmc.photon.client.gameobject.emitter.data.material.kila.KilaMaterial;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction;
import com.lowdragmc.photon.client.gameobject.emitter.data.number.NumberFunction3;
import com.lowdragmc.photon.client.gameobject.emitter.data.shape.Box;
import crazypiece.fruit.ope.OpeFx;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * Gli effetti dell'Ope Ope. La firma: geometria pulita, azzurro freddo, niente fumo. Un taglio di Law non lascia segni, quindi
 * tutto compare e sparisce in pochi tick.
 */
final class OpeRecipes extends FxRecipe {
    private static final HDRColor BLUE = new HDRColor(0.36f, 0.78f, 0.91f, 0.9f, 1.6f);
    private static final HDRColor FAINT = new HDRColor(0.36f, 0.78f, 0.91f, 0.35f, 1f);
    private static final HDRColor WHITE = new HDRColor(0.92f, 0.98f, 1f, 1f, 2f);
    private static final HDRColor VIOLET = new HDRColor(0.45f, 0.3f, 0.85f, 0.9f, 1.6f);
    private static final HDRColor RED = new HDRColor(0.85f, 0.12f, 0.16f, 0.9f, 1.5f);
    private static final ResourceLocation OPEN = SoundEvents.BEACON_ACTIVATE.getLocation();
    private static final ResourceLocation CLOSE = SoundEvents.BEACON_DEACTIVATE.getLocation();
    private static final ResourceLocation HUM = SoundEvents.BEACON_AMBIENT.getLocation();
    private static final ResourceLocation BLINK = SoundEvents.ENDERMAN_TELEPORT.getLocation();
    private static final ResourceLocation SLASH = SoundEvents.PLAYER_ATTACK_SWEEP.getLocation();
    private static final ResourceLocation CLEAN = SoundEvents.AMETHYST_BLOCK_CHIME.getLocation();
    private static final ResourceLocation THUD = SoundEvents.PLAYER_ATTACK_KNOCKBACK.getLocation();
    private static final ResourceLocation ZAP = SoundEvents.TRIDENT_THUNDER.value().getLocation();
    private static final ResourceLocation BEAT = SoundEvents.WARDEN_HEARTBEAT.getLocation();

    private OpeRecipes() {
        super("goro_bolts");
    }

    /** Un piccolo vortice sotto la mano, che si stringe. */
    static FX roomCharge() {
        var r = new OpeRecipes();
        int windup = 30, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.5f, -0.75f, 0.35f);
        var core = r.emitter("core", hand, near(wave(BLUE)), still());
        loop(core.config, loop, 0.25f, 8, 8);
        core.config.setStartSize(size(0.9f, 0.9f));
        shrink(core.config);
        r.flat(core);
        r.play(core, 0, all);
        r.pop("glow", hand, near(glow(FAINT)), 0, all, 0.5f);
        r.sound(hand, 0, 30, HUM, 1, 1.6f);
        r.close(hand, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** La sfera la disegna {@code RoomView}: qui il lampo al centro e il suono. */
    static FX room() {
        var r = new OpeRecipes();
        var center = r.group("center");
        r.pop("flash", center, glow(BLUE), 0, 6, 3);
        r.flat(r.ring("ring", center, wave(BLUE), 0, 14, 8));
        r.sound(center, 0, 40, OPEN, 2, 1.5f);
        r.sound(center, 0, 20, CLEAN, 2, 0.6f);
        return r.fx;
    }

    static FX roomClose() {
        var r = new OpeRecipes();
        r.pop("flash", r.group("center"), glow(FAINT), 0, 6, 2);
        r.sound(r.group("center"), 0, 30, CLOSE, 1.6f, 1.6f);
        return r.fx;
    }

    static FX roomHum() {
        var r = new OpeRecipes();
        r.sound(r.group("center"), 0, 60, HUM, 0.8f, 0.6f);
        return r.fx;
    }

    static FX shambles() {
        var r = new OpeRecipes();
        var hand = r.at("hand", null, 0.7f, -0.2f, 0.3f);
        r.ring("ring", hand, near(wave(BLUE)), 0, 0.7f, 4);
        r.sound(hand, 0, 10, CLEAN, 1.2f, 1.8f);
        return r.fx;
    }

    /** Un contorno per due tick, poi c'è un altro. */
    static FX shamblesSpot() {
        var r = new OpeRecipes();
        var spot = r.group("spot");
        r.box("outline", spot, 0, 4, 2.2f, WHITE);
        r.ring("ring", spot, wave(BLUE), 0, 2.4f, 5);
        r.sound(spot, 0, 10, BLINK, 0.6f, 1.9f);
        return r.fx;
    }

    static FX shamblesMark() {
        var r = new OpeRecipes();
        var spot = r.group("spot");
        for (int i = 0; i < 3; i++) r.box("outline_" + i, spot, i * 8, 8, 2, BLUE);
        r.sound(spot, 0, 10, CLEAN, 1, 1.4f);
        return r.fx;
    }

    /** Una linea sottile che attraversa l'aria per intero. */
    static FX amputate() {
        var r = new OpeRecipes();
        var front = r.at("front", null, 3, -0.3f, 0);
        r.cut("line", front, 0, 9, WHITE, 0.3f);
        r.cut("glow", front, 0, 9, BLUE, 1);
        r.sound(front, 0, 14, SLASH, 1.4f, 1.5f);
        r.sound(front, 1, 14, CLEAN, 1.2f, 1.2f);
        return r.fx;
    }

    static FX sever() {
        var r = new OpeRecipes();
        var spot = r.group("spot");
        r.cut("line", spot, 0, 2, WHITE, 0.25f);
        r.flat(r.ring("ring", spot, near(wave(BLUE)), 1, 1.6f, 6));
        r.sound(spot, 0, 10, SoundEvents.SHEEP_SHEAR.getLocation(), 1, 1.3f);
        return r.fx;
    }

    static FX takt() {
        var r = new OpeRecipes();
        int windup = 5, loop = 20, all = windup + loop;
        var finger = r.at("finger", null, 0.6f, 0.1f, 0.35f);
        r.pop("glow", finger, near(glow(BLUE)), 0, all, 0.35f);
        r.sound(finger, 0, 20, CLEAN, 1, 0.7f);
        r.close(finger, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Il terreno lascia andare ciò che si alza. */
    static FX taktLift() {
        var r = new OpeRecipes();
        var ground = r.group("ground");
        r.flat(r.ring("ring", ground, wave(BLUE), 0, 2.6f, 8));
        r.dust("dust", ground, 0, 6, 0.6f);
        var lines = r.emitter("lines", ground, sparks(BLUE), ring(0.7f));
        burst(lines.config, 0, 10, 0);
        lines.config.setStartLifetime(between(10, 18));
        lines.config.setStartSize(size(0.05f, 0.1f));
        upward(lines.config, 3, 5);
        r.sound(ground, 0, 20, SoundEvents.ILLUSIONER_CAST_SPELL.getLocation(), 0.8f, 1.5f);
        return r.fx;
    }

    static FX taktThrow() {
        var r = new OpeRecipes();
        var hand = r.at("hand", null, 1, -0.2f, 0);
        r.across(r.ring("ring", hand, near(wave(BLUE)), 0, 2.2f, 6));
        r.sound(hand, 0, 14, SLASH, 1.4f, 0.6f);
        return r.fx;
    }

    static FX taktCrash() {
        var r = new OpeRecipes();
        var ground = r.group("ground");
        r.dust("dust", ground, 0, 16, 0.9f);
        r.flat(r.ring("ring", ground, wave(WHITE), 0, 4, 7));
        r.sound(ground, 0, 20, THUD, 1.6f, 0.6f);
        r.shake(ground, 0, 0.5f, 6, 8);
        return r.fx;
    }

    static FX mes() {
        var r = new OpeRecipes();
        var palm = r.at("palm", null, 0.9f, -0.35f, 0.25f);
        r.box("cube", palm, 0, 8, 0.45f, BLUE);
        r.sound(palm, 0, 10, SLASH, 0.8f, 1.9f);
        return r.fx;
    }

    /** Il cubo esce dalla schiena con il cuore che batte. */
    static FX heartOut() {
        var r = new OpeRecipes();
        var chest = r.group("chest");
        r.box("cube", chest, 0, 18, 0.6f, BLUE);
        for (int i = 0; i < 2; i++) {
            r.pop("beat_" + i, chest, near(glow(RED)), i * 9, 7, 0.5f);
            r.sound(chest, i * 9, 10, BEAT, 1.6f, 1.2f);
        }
        r.sound(chest, 0, 12, CLEAN, 1.4f, 0.8f);
        return r.fx;
    }

    static FX heartSqueeze() {
        var r = new OpeRecipes();
        var chest = r.group("chest");
        r.pop("pain", chest, near(glow(RED)), 0, 7, 1);
        r.ring("ring", chest, near(wave(RED)), 0, 2, 6);
        r.sound(chest, 0, 14, BEAT, 2.2f, 0.7f);
        r.shake(chest, 0, 0.4f, 6, 5);
        return r.fx;
    }

    /** Un filo dritto che buca, e un cerchio dove passa. */
    static FX injectionShot() {
        var r = new OpeRecipes();
        // Metà della lunghezza in avanti: la scatola nasce intorno al suo centro.
        var needle = r.emitter("needle", r.at("middle", r.group("reach"), 0.5f, -0.02f, 0), near(glow(WHITE)), new Box());
        burst(needle.config, 0, 70, 0);
        needle.config.setStartSpeed(NumberFunction.constant(0));
        extent(needle.config, 1, 0.01f, 0.01f);
        needle.config.setStartLifetime(between(4, 7));
        needle.config.setStartSize(size(0.12f, 0.2f));
        fade(needle.config);
        var tip = r.group("impact");
        r.across(r.ring("ring", tip, near(wave(BLUE)), OpeFx.INJECTION_SHOT.travelTicks(), 1.4f, 5));
        r.sound(r.group("start"), 0, 12, SLASH, 1.2f, 1.8f);
        r.sound(tip, OpeFx.INJECTION_SHOT.travelTicks(), 12, SoundEvents.TRIDENT_HIT.getLocation(), 1, 1.4f);
        return r.fx;
    }

    /** Due pollici, un corpo che sobbalza. */
    static FX counterShock() {
        var r = new OpeRecipes();
        var hands = r.at("hands", null, 1.3f, -0.4f, 0);
        r.pop("flash", hands, near(glow(WHITE)), 0, 5, 1.6f);
        r.bolts("bolts", hands, ball(0.5f), 0, 9, 0.5f, 1.2f);
        r.bolts("late", hands, ball(0.8f), 4, 6, 0.4f, 0.9f);
        r.across(r.ring("ring", hands, near(wave(BLUE)), 0, 2.4f, 6));
        r.colorLight("light", hands, BLUE, 7, curve(16, 0, 1, 1, 0), 8);
        r.sound(hands, 0, 20, ZAP, 0.8f, 1.9f);
        r.sound(hands, 0, 14, THUD, 1.4f, 0.8f);
        r.shake(hands, 0, 0.7f, 6, 7);
        return r.fx;
    }

    static FX radioKnife() {
        var r = new OpeRecipes();
        var front = r.at("front", null, 2.2f, -0.3f, 0);
        r.cut("line", front, 0, 5, WHITE, 0.35f);
        r.cut("glow", front, 1, 5, BLUE, 1.2f);
        r.bolts("bolts", front, ball(1), 0, 7, 0.4f, 1);
        r.sound(front, 0, 14, SLASH, 1.4f, 1.2f);
        r.sound(front, 0, 14, ZAP, 0.4f, 2);
        return r.fx;
    }

    /** Il taglio frigge finché non si richiude. */
    static FX radioSpark() {
        var r = new OpeRecipes();
        var body = r.group("body");
        r.bolts("bolts", body, shell(0.55f), 0, 4, 0.25f, 0.6f);
        r.sound(body, 0, 6, SoundEvents.FIRE_EXTINGUISH.getLocation(), 0.15f, 2);
        return r.fx;
    }

    /** Una lama corta di luce che vibra nella mano. */
    static FX gammaKnifeCharge() {
        var r = new OpeRecipes();
        int windup = 20, loop = 20, all = windup + loop;
        var hand = r.at("hand", null, 0.65f, -0.45f, 0.35f);
        var blade = r.emitter("blade", hand, near(glow(VIOLET)), new Box());
        blade.config.setStartSpeed(NumberFunction.constant(0));
        loop(blade.config, loop, 2.5f, 3, 5);
        extent(blade.config, 0.35f, 0.03f, 0.03f);
        blade.config.setStartSize(size(0.1f, 0.2f));
        r.play(blade, 0, all);
        r.pop("glow", hand, near(glow(VIOLET)), 0, all, 0.6f);
        r.sound(hand, 0, 20, HUM, 1, 2);
        r.sound(hand, windup, 20, HUM, 0.8f, 2);
        r.close(hand, all);
        r.holdSections(windup, loop);
        return r.fx;
    }

    /** Fuori quasi niente: un punto viola che entra, un attimo di silenzio, e il colpo da dentro. */
    static FX gammaKnife() {
        var r = new OpeRecipes();
        var hand = r.at("hand", null, 1.4f, -0.4f, 0);
        r.pop("point", hand, near(glow(VIOLET)), 0, 4, 0.7f);
        r.across(r.ring("ring", hand, near(wave(VIOLET)), 4, 3.4f, 7));
        r.pop("burst", hand, near(glow(VIOLET)), 4, 7, 2);
        r.colorLight("light", hand, VIOLET, 11, curve(12, 0, 0, 0.35f, 0, 0.4f, 1, 1, 0), 7);
        r.sound(hand, 0, 8, SLASH, 0.8f, 2);
        r.sound(hand, 4, 24, SoundEvents.WARDEN_SONIC_BOOM.getLocation(), 0.7f, 1.7f);
        r.shake(hand, 4, 0.8f, 8, 8);
        return r.fx;
    }

    static FX gammaShiver() {
        var r = new OpeRecipes();
        var body = r.group("body");
        r.sound(body, 2, 12, BEAT, 2, 0.5f);
        r.shake(body, 4, 1.2f, 10, 6);
        return r.fx;
    }

    // ---- pezzi ----

    /** Una sola striscia lunga e sottile: il taglio è perfetto, quindi niente scintille. */
    private void cut(String name, IFXObject parent, int at, float length, HDRColor color, float thick) {
        var cut = emitter(name, parent, near(glow(color)), still());
        burst(cut.config, at, 1, 7);
        cut.config.setStartSize(new NumberFunction3(NumberFunction.constant(length), NumberFunction.constant(0.4f * thick), NumberFunction.constant(1)));
        cut.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), NumberFunction.constant(0)));
        fade(cut.config);
    }

    /** I bordi di un quadrato, sempre di faccia: a questa distanza si legge come un cubo. */
    private void box(String name, IFXObject parent, int at, int life, float size, HDRColor color) {
        var box = emitter(name, parent, near(tinted("ope_cube", color)), still());
        burst(box.config, at, 1, life);
        box.config.setStartSize(size(size, size));
        box.config.setStartRotation(new NumberFunction3(NumberFunction.constant(0), NumberFunction.constant(0), NumberFunction.constant(0)));
        fade(box.config);
    }

    private static KilaMaterial tinted(String texture, HDRColor color) {
        var material = drawn(texture);
        material.color = color;
        return material;
    }

    /** Alla fine un ultimo punto di luce: senza, Photon scarterebbe la sezione di rilascio. */
    private void close(IFXObject parent, int releaseAt) {
        var out = emitter("close", parent, near(glow(FAINT)), still());
        stream(out.config, 4, 0.5f, 3, 5);
        out.config.setStartSize(size(0.3f, 0.5f));
        fade(out.config);
        play(out, releaseAt, 6);
    }
}
