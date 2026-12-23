package crazypiece.fruit.supa;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Supa Supa no Mi. */
public final class SupaFx {
    public static final FxCue SPIDER = cue("spider", 1);
    /** Una lama che si ferma sull'acciaio. */
    public static final FxCue CLANG = cue("clang", 1);
    public static final FxCue SPARKLING_DAISY_CHARGE = cue("sparkling_daisy_charge", 1);
    public static final FxCue SPARKLING_DAISY = cue("sparkling_daisy", 7);
    public static final FxCue SPAR_CLAW = cue("spar_claw", 1);
    public static final FxCue SPIRAL_HOLLOW = cue("spiral_hollow", 1);
    /** Le seghe che mordono. */
    public static final FxCue HOLLOW_BITE = cue("hollow_bite", 1);
    public static final FxCue SPAR_BREAK = cue("spar_break", 1);
    public static final FxCue ATOMIC_SPAR = cue("atomic_spar", 7);
    public static final FxCue ATOMIC_SPURT_CHARGE = cue("atomic_spurt_charge", 1);
    public static final FxCue ATOMIC_SPURT = cue("atomic_spurt", 1);
    /** Un taglio su chi viene attraversato. */
    public static final FxCue SLICE = cue("slice", 1);

    public static final FxCue[] ALL = {SPIDER, CLANG, SPARKLING_DAISY_CHARGE, SPARKLING_DAISY, SPAR_CLAW, SPIRAL_HOLLOW, HOLLOW_BITE,
            SPAR_BREAK, ATOMIC_SPAR, ATOMIC_SPURT_CHARGE, ATOMIC_SPURT, SLICE};

    private SupaFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("supa/" + name), 96, travel);
    }
}
