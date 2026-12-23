package crazypiece.fruit.toge;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Toge Toge no Mi. */
public final class TogeFx {
    public static final FxCue STINGER_FINGER = cue("stinger_finger");
    /** I fori che gli aculei lasciano su una parete. */
    public static final FxCue HOLES = cue("holes");
    /** Gli aculei impigliati nella stoffa. */
    public static final FxCue SNAG = cue("snag");
    public static final FxCue PRICK = cue("prick");
    public static final FxCue DOUBLE_STINGER = cue("double_stinger");
    public static final FxCue SEWING_STINGER = cue("sewing_stinger");
    public static final FxCue STITCH = cue("stitch");
    public static final FxCue STINGER_HEDGEHOG = cue("stinger_hedgehog");
    public static final FxCue STINGER_STEP = cue("stinger_step");
    public static final FxCue TOGE_DOPING = cue("toge_doping");
    public static final FxCue STINGER_FLAIL_CHARGE = cue("stinger_flail_charge");
    public static final FxCue STINGER_FLAIL = cue("stinger_flail");
    public static final FxCue SEA_URCHIN_STINGER = cue("sea_urchin_stinger");

    public static final FxCue[] ALL = {STINGER_FINGER, HOLES, SNAG, PRICK, DOUBLE_STINGER, SEWING_STINGER, STITCH, STINGER_HEDGEHOG,
            STINGER_STEP, TOGE_DOPING, STINGER_FLAIL_CHARGE, STINGER_FLAIL, SEA_URCHIN_STINGER};

    private TogeFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("toge/" + name), 96, 1);
    }
}
