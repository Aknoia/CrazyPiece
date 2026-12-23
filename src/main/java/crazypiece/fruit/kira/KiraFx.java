package crazypiece.fruit.kira;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Kira Kira no Mi. */
public final class KiraFx {
    public static final FxCue DIAMOND_BODY = cue("diamond_body");
    /** Il diamante che torna pelle. */
    public static final FxCue DIAMOND_OFF = cue("diamond_off");
    /** Un colpo che si rompe sul diamante. */
    public static final FxCue GLANCE = cue("glance");
    public static final FxCue DIAMOND_SHIELD = cue("diamond_shield");
    public static final FxCue BRILLIANT_PUNK_CHARGE = cue("brilliant_punk_charge");
    public static final FxCue BRILLIANT_PUNK = cue("brilliant_punk");
    public static final FxCue PUNK_HIT = cue("punk_hit");

    public static final FxCue DIAMOND_QUAKE = cue("diamond_quake");
    public static final FxCue DIAMOND_KICK = cue("diamond_kick");
    public static final FxCue DIAMOND_THROW = cue("diamond_throw");
    /** Chi è stato scagliato tocca terra. */
    public static final FxCue CRASH = cue("crash");
    public static final FxCue DIAMOND_FALL = cue("diamond_fall");
    public static final FxCue FALL_LAND = cue("fall_land");

    public static final FxCue[] ALL = {DIAMOND_BODY, DIAMOND_OFF, GLANCE, DIAMOND_SHIELD, BRILLIANT_PUNK_CHARGE, BRILLIANT_PUNK, PUNK_HIT,
            DIAMOND_QUAKE, DIAMOND_KICK, DIAMOND_THROW, CRASH, DIAMOND_FALL, FALL_LAND};

    private KiraFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("kira/" + name), 96, 1);
    }
}
