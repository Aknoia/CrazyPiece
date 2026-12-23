package crazypiece.fruit.moku;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Moku Moku no Mi. */
public final class MokuFx {
    public static final FxCue WHITE_BLOW = cue("white_blow", 4);
    /** Il pugno che arriva, e l'urto contro il muro. */
    public static final FxCue SMOKE_HIT = cue("smoke_hit", 1);
    public static final FxCue WHITE_OUT = cue("white_out", 1);
    /** Il braccio di fumo teso verso chi è preso, e le fasce che lo stringono: si riemettono finché dura. */
    public static final FxCue SMOKE_ARM = cue("smoke_arm", 4);
    public static final FxCue WRAP = cue("wrap", 1);
    public static final FxCue WHITE_SNAKE = cue("white_snake", 1);
    /** Un tratto del corpo del serpente. */
    public static final FxCue SNAKE_PUFF = cue("snake_puff", 1);
    public static final FxCue WHITE_VINE = cue("white_vine", 1);
    public static final FxCue VINE_SPIRAL = cue("vine_spiral", 1);
    public static final FxCue WHITE_LAUNCHER_CHARGE = cue("white_launcher_charge", 1);
    public static final FxCue WHITE_LAUNCHER = cue("white_launcher", 1);
    public static final FxCue BODY = cue("body", 1);

    public static final FxCue[] ALL = {WHITE_BLOW, SMOKE_HIT, WHITE_OUT, SMOKE_ARM, WRAP, WHITE_SNAKE, SNAKE_PUFF, WHITE_VINE,
            VINE_SPIRAL, WHITE_LAUNCHER_CHARGE, WHITE_LAUNCHER, BODY};

    private MokuFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("moku/" + name), 128, travel);
    }
}
