package crazypiece.fruit.kiro;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Kiro Kiro no Mi. */
public final class KiroFx {
    public static final FxCue ONE_KILO = cue("one_kilo");
    public static final FxCue KILO_PRESS = cue("kilo_press");
    /** L'arrivo a terra: la potenza cresce con l'altezza. */
    public static final FxCue CRATER = cue("crater");
    public static final FxCue CRESCENDO_STONE = cue("crescendo_stone");
    /** Un gradino di peso in più. */
    public static final FxCue HEAVIER = cue("heavier");
    public static final FxCue KILO_GUILLOTINE = cue("kilo_guillotine");
    public static final FxCue GUILLOTINE_DROP = cue("guillotine_drop");

    public static final FxCue[] ALL = {ONE_KILO, KILO_PRESS, CRATER, CRESCENDO_STONE, HEAVIER, KILO_GUILLOTINE, GUILLOTINE_DROP};

    private KiroFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("kiro/" + name), 96, 1);
    }
}
