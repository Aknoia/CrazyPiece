package crazypiece.fruit.hie;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Hie Hie no Mi. */
public final class HieFx {
    public static final FxCue ICE_AGE_CHARGE = new FxCue(CrazyPiece.id("hie/ice_age_charge"), 64, 1, true);
    /** Raggio 24 alla potenza 1; il fronte arriva in fondo in {@link HieMoves#ICE_AGE_TICKS} tick a ogni potenza. */
    public static final FxCue ICE_AGE = cue("ice_age", 192, 1);
    public static final FxCue ICE_TIME = cue("ice_time", 64, 1);
    public static final FxCue FROZEN = new FxCue(CrazyPiece.id("hie/frozen"), 64, 1, true);
    public static final FxCue FROZEN_BALL = new FxCue(CrazyPiece.id("hie/frozen_ball"), 96, 1, true);
    public static final FxCue SHATTER = cue("shatter", 96, 1);
    public static final FxCue STEAM = cue("steam", 96, 1);
    /** Un tratto dell'onda. */
    public static final FxCue ICE_TIME_CAPSULE = cue("ice_time_capsule", 96, 1);
    public static final FxCue ICE_SABER = cue("ice_saber", 64, 1);
    public static final FxCue ICE_BALL = cue("ice_ball", 96, 5);
    public static final FxCue PARTISAN_CHARGE = cue("partisan_charge", 64, 1);
    /** Una lancia sola. */
    public static final FxCue PARTISAN = cue("partisan", 128, 8);
    public static final FxCue PHEASANT_BEAK_CHARGE = cue("pheasant_beak_charge", 96, 1);
    /** Un tratto del volo: il prossimo effetto riprende il fagiano dove questo lo lascia. */
    public static final FxCue PHEASANT_BEAK = cue("pheasant_beak", 160, 4);
    public static final FxCue PHEASANT_END = cue("pheasant_end", 192, 1);
    /** Il braccio che manda avanti lance e fagiano. */
    public static final FxCue COMMAND = cue("command", 48, 1);
    public static final FxCue BODY = cue("body", 48, 1);

    public static final FxCue[] ALL = {ICE_AGE_CHARGE, ICE_AGE, ICE_TIME, FROZEN, FROZEN_BALL, SHATTER, STEAM, ICE_TIME_CAPSULE,
            ICE_SABER, ICE_BALL, PARTISAN_CHARGE, PARTISAN, PHEASANT_BEAK_CHARGE, PHEASANT_BEAK, PHEASANT_END, COMMAND, BODY};

    private HieFx() {}

    private static FxCue cue(String name, int range, int travelTicks) {
        return new FxCue(CrazyPiece.id("hie/" + name), range, travelTicks);
    }
}
