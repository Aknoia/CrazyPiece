package crazypiece.fruit.yuki;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Yuki Yuki no Mi. */
public final class YukiFx {
    public static final FxCue FUBUKI = cue("fubuki", 1);
    /** Un soffio della tormenta: lo riemette la zona. */
    public static final FxCue BLIZZARD = cue("blizzard", 1);
    public static final FxCue YUKI_RABI = cue("yuki_rabi", 9);
    public static final FxCue RABBIT = cue("rabbit", 9);
    public static final FxCue SNOW_HIT = cue("snow_hit", 1);
    public static final FxCue KAMAKURA = cue("kamakura", 1);
    public static final FxCue KAMAKURA_JUSSOUSHI_CHARGE = cue("kamakura_jussoushi_charge", 1);
    public static final FxCue KAMAKURA_JUSSOUSHI = cue("kamakura_jussoushi", 1);
    public static final FxCue YUKI_GAKI = cue("yuki_gaki", 1);
    public static final FxCue SNOW_EMBRACE = cue("snow_embrace", 1);
    /** La neve che copre chi è abbracciato: si riemette finché dura. */
    public static final FxCue COVERED = cue("covered", 1);
    public static final FxCue MANNEN_YUKI_CHARGE = cue("mannen_yuki_charge", 1);
    public static final FxCue MANNEN_YUKI = cue("mannen_yuki", 5);
    public static final FxCue TABIRA_YUKI = cue("tabira_yuki", 1);
    public static final FxCue BODY = cue("body", 1);

    public static final FxCue[] ALL = {FUBUKI, BLIZZARD, YUKI_RABI, RABBIT, SNOW_HIT, KAMAKURA, KAMAKURA_JUSSOUSHI_CHARGE, KAMAKURA_JUSSOUSHI,
            YUKI_GAKI, SNOW_EMBRACE, COVERED, MANNEN_YUKI_CHARGE, MANNEN_YUKI, TABIRA_YUKI, BODY};

    private YukiFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("yuki/" + name), 128, travel);
    }
}
