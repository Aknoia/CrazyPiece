package crazypiece.haki;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti dell'Ambizione: nero lucido per l'Armatura, onde chiare per la Percezione, fulmini neri per il Re. */
public final class HakiFx {
    public static final FxCue AWAKEN = cue("awaken", 96, 1);
    public static final FxCue EXHAUSTED = cue("exhausted", 48, 1);

    public static final FxCue COAT = cue("coat", 64, 1);
    public static final FxCue IMPACT = cue("impact", 64, 1);
    public static final FxCue EMISSION_CHARGE = cue("emission_charge", 48, 1);
    public static final FxCue EMISSION = cue("emission", 96, 4);
    /** Quanto ci mette l'Ambizione a scoppiare dentro chi è stato colpito. */
    public static final int INTERNAL_DELAY = 4;
    public static final FxCue INTERNAL_COAT = cue("internal_coat", 64, 1);
    public static final FxCue INTERNAL = cue("internal", 64, 1);

    public static final FxCue OBSERVATION = cue("observation", 48, 1);
    public static final FxCue DODGE = cue("dodge", 64, 1);
    public static final FxCue FORESIGHT = cue("foresight", 64, 4);

    public static final FxCue CONQUEROR_CHARGE = upright("conqueror_charge", 128);
    public static final FxCue CONQUEROR = cue("conqueror", 256, 1);
    public static final FxCue KING_CLASH = cue("king_clash", 256, 1);
    public static final FxCue KING_COAT_START = cue("king_coat_start", 96, 1);
    public static final FxCue KING_COAT = upright("king_coat", 96);
    public static final FxCue UNCONSCIOUS = upright("unconscious", 48);

    public static final FxCue[] ALL = {AWAKEN, EXHAUSTED, COAT, IMPACT, EMISSION_CHARGE, EMISSION, INTERNAL_COAT, INTERNAL, OBSERVATION,
            DODGE, FORESIGHT, CONQUEROR_CHARGE, CONQUEROR, KING_CLASH, KING_COAT_START, KING_COAT, UNCONSCIOUS};

    private HakiFx() {}

    private static FxCue cue(String name, int range, int travelTicks) {
        return new FxCue(CrazyPiece.id("haki/" + name), range, travelTicks);
    }

    private static FxCue upright(String name, int range) {
        return new FxCue(CrazyPiece.id("haki/" + name), range, 1, true);
    }
}
