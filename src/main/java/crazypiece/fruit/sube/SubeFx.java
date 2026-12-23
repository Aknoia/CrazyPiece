package crazypiece.fruit.sube;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Sube Sube no Mi. */
public final class SubeFx {
    public static final FxCue SUBE_SPUR = cue("sube_spur");
    /** Un colpo che scivola via. */
    public static final FxCue SLIP = cue("slip");
    public static final FxCue RUN_OVER = cue("run_over");
    public static final FxCue CRASH = cue("crash");

    public static final FxCue[] ALL = {SUBE_SPUR, SLIP, RUN_OVER, CRASH};

    private SubeFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("sube/" + name), 96, 1);
    }
}
