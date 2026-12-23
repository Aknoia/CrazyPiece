package crazypiece.fruit.doku;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Doku Doku no Mi. */
public final class DokuFx {
    public static final FxCue HYDRA_CHARGE = cue("hydra_charge", 1);
    /** Una testa del drago: ne partono fino a tre. */
    public static final FxCue HYDRA = cue("hydra", 10);
    public static final FxCue POOL = cue("pool", 1);
    public static final FxCue RED_POOL = cue("red_pool", 1);
    public static final FxCue STEAM = cue("steam", 1);
    public static final FxCue DRIP = cue("drip", 1);
    public static final FxCue RED_DRIP = cue("red_drip", 1);
    public static final FxCue CHLORO_BALL = cue("chloro_ball", 12);
    public static final FxCue TEAR_GAS = cue("tear_gas", 1);
    public static final FxCue SNEEZE = cue("sneeze", 1);
    public static final FxCue VENOM_ROAD = cue("venom_road", 1);
    public static final FxCue DOKU_FUGU = cue("doku_fugu", 1);
    public static final FxCue FUGU_BALL = cue("fugu_ball", 5);
    public static final FxCue DOKU_GUMO = cue("doku_gumo", 1);
    public static final FxCue VENOM_DEMON = cue("venom_demon", 1);
    public static final FxCue DEMON = cue("demon", 1);
    public static final FxCue DEMON_HIT = cue("demon_hit", 1);

    public static final FxCue[] ALL = {HYDRA_CHARGE, HYDRA, POOL, RED_POOL, STEAM, DRIP, RED_DRIP, CHLORO_BALL, TEAR_GAS, SNEEZE, VENOM_ROAD,
            DOKU_FUGU, FUGU_BALL, DOKU_GUMO, VENOM_DEMON, DEMON, DEMON_HIT};

    private DokuFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("doku/" + name), 128, travel);
    }
}
