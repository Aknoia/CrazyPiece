package crazypiece.fruit.suna;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Suna Suna no Mi. */
public final class SunaFx {
    public static final FxCue DESERT_SPADA = cue("desert_spada", 6);
    public static final FxCue BARCHAN = cue("barchan", 1);
    public static final FxCue DRY_HAND = cue("dry_hand", 1);
    /** Il filo d'acqua che va dalla vittima al palmo: si riemette finché dura. */
    public static final FxCue DRAIN = cue("drain", 6);
    /** La pelle che si crepa a ogni gradino. */
    public static final FxCue PARCHED = cue("parched", 1);
    public static final FxCue SABLES_CHARGE = cue("sables_charge", 1);
    public static final FxCue SABLES = cue("sables", 1);
    public static final FxCue STORM = cue("storm", 1);
    public static final FxCue STORM_TRAIL = cue("storm_trail", 1);
    public static final FxCue GROUND_DEATH_CHARGE = cue("ground_death_charge", 1);
    public static final FxCue GROUND_DEATH = cue("ground_death", 1);
    public static final FxCue CRACKED = cue("cracked", 1);
    public static final FxCue BARREN = cue("barren", 1);
    public static final FxCue DESERT_GIRASOLE_CHARGE = cue("desert_girasole_charge", 1);
    public static final FxCue QUICKSAND = cue("quicksand", 1);
    public static final FxCue DESERT_LA_SPADA = cue("desert_la_spada", 4);
    public static final FxCue SABLES_PESADO_CHARGE = cue("sables_pesado_charge", 1);
    public static final FxCue SABLES_PESADO = cue("sables_pesado", 1);
    public static final FxCue BODY = cue("body", 1);

    public static final FxCue[] ALL = {DESERT_SPADA, BARCHAN, DRY_HAND, DRAIN, PARCHED, SABLES_CHARGE, SABLES, STORM, STORM_TRAIL,
            GROUND_DEATH_CHARGE, GROUND_DEATH, CRACKED, BARREN, DESERT_GIRASOLE_CHARGE, QUICKSAND, DESERT_LA_SPADA, SABLES_PESADO_CHARGE,
            SABLES_PESADO, BODY};

    private SunaFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("suna/" + name), 128, travel);
    }
}
