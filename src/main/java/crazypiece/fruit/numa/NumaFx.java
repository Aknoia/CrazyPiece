package crazypiece.fruit.numa;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Numa Numa no Mi. */
public final class NumaFx {
    public static final FxCue BOTTOMLESS_SWAMP_CHARGE = cue("bottomless_swamp_charge", 1);
    public static final FxCue BOTTOMLESS_SWAMP = cue("bottomless_swamp", 1);
    public static final FxCue SWAMP = cue("swamp", 1);
    public static final FxCue SINKING = cue("sinking", 1);
    public static final FxCue SWAMP_SWALLOW = cue("swamp_swallow", 1);
    public static final FxCue SWALLOW = cue("swallow", 1);
    public static final FxCue SPIT = cue("spit", 1);
    public static final FxCue SWAMP_STORE = cue("swamp_store", 1);
    public static final FxCue NUMA_GATLING = cue("numa_gatling", 1);
    public static final FxCue BULLET = cue("bullet", 2);
    public static final FxCue MUD_MASK = cue("mud_mask", 4);
    public static final FxCue MASK = cue("mask", 1);
    public static final FxCue BODY = cue("body", 1);

    public static final FxCue[] ALL = {BOTTOMLESS_SWAMP_CHARGE, BOTTOMLESS_SWAMP, SWAMP, SINKING, SWAMP_SWALLOW, SWALLOW, SPIT, SWAMP_STORE,
            NUMA_GATLING, BULLET, MUD_MASK, MASK, BODY};

    private NumaFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("numa/" + name), 128, travel);
    }
}
