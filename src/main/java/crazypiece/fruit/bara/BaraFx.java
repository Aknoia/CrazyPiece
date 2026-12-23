package crazypiece.fruit.bara;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Bara Bara no Mi. */
public final class BaraFx {
    public static final FxCue BARA_HO = cue("bara_ho");
    /** Un pezzo che torna al suo posto. */
    public static final FxCue SNAP = cue("snap");
    /** La mano fermata da uno scudo. */
    public static final FxCue PARRIED = cue("parried");
    public static final FxCue HAND_HIT = cue("hand_hit");
    public static final FxCue KIRIHANASHI = cue("kirihanashi");
    public static final FxCue HAU_BARA_HO = cue("hau_bara_ho");
    public static final FxCue KINKYU_DASSHUTSU = cue("kinkyu_dasshutsu");
    public static final FxCue BARA_SENBEI = cue("bara_senbei");
    public static final FxCue BARA_FESTIVAL = cue("bara_festival");
    public static final FxCue KIRIMOMI_CIRCUS = cue("kirimomi_circus");
    public static final FxCue CIRCUS_CRASH = cue("circus_crash");
    public static final FxCue BARA_CAR = cue("bara_car");

    public static final FxCue[] ALL = {BARA_HO, SNAP, PARRIED, HAND_HIT, KIRIHANASHI, HAU_BARA_HO, KINKYU_DASSHUTSU, BARA_SENBEI,
            BARA_FESTIVAL, KIRIMOMI_CIRCUS, CIRCUS_CRASH, BARA_CAR};

    private BaraFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("bara/" + name), 96, 1);
    }
}
