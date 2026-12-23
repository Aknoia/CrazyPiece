package crazypiece.fruit.goro;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Goro Goro. */
public final class GoroFx {
    public static final FxCue STEP = cue("step", 128);
    public static final FxCue VARI_CHARGE = cue("vari_charge", 48);
    public static final FxCue VARI = cue("vari", 96);
    public static final FxCue KARI = cue("kari", 160);
    public static final FxCue EL_THOR_CHARGE = new FxCue(CrazyPiece.id("goro/el_thor_charge"), 64, 1, true);
    public static final FxCue EL_THOR_CALL = cue("el_thor_call", 96);
    /** Dal cielo a terra: sta in piedi qualunque cosa ci sia intorno. */
    public static final FxCue EL_THOR = cue("el_thor", 256);
    public static final FxCue EL_THOR_BEAM = cue("el_thor_beam", 192);
    public static final FxCue DRUMS = cue("drums", 96);
    public static final FxCue HINO = new FxCue(CrazyPiece.id("goro/hino"), 160, 8);
    /** Un solo passo della bestia, lungo quanto {@link GoroMoves} le fa correre in questi tick. */
    public static final FxCue KITEN = new FxCue(CrazyPiece.id("goro/kiten"), 128, 2);
    public static final FxCue JAMBOULE = new FxCue(CrazyPiece.id("goro/jamboule"), 192, 14);
    public static final FxCue AMARU_START = cue("amaru_start", 256);
    public static final FxCue AMARU = cue("amaru", 128);
    public static final FxCue BODY = cue("body", 48);
    public static final FxCue HEART = cue("heart", 96);

    public static final FxCue[] ALL = {STEP, VARI_CHARGE, VARI, KARI, EL_THOR_CHARGE, EL_THOR_CALL, EL_THOR, EL_THOR_BEAM, DRUMS, HINO,
            KITEN, JAMBOULE, AMARU_START, AMARU, BODY, HEART};

    private GoroFx() {}

    private static FxCue cue(String name, int range) {
        return new FxCue(CrazyPiece.id("goro/" + name), range, 1);
    }
}
