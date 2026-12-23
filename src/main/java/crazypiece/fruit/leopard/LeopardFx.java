package crazypiece.fruit.leopard;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del modello leopardo. */
public final class LeopardFx {
    public static final FxCue LEOPARD_HYBRID = cue("leopard_hybrid");
    public static final FxCue LEOPARD_BEAST = cue("leopard_beast");
    public static final FxCue CLAWS_RIGHT = cue("claws_right");
    public static final FxCue CLAWS_LEFT = cue("claws_left");
    public static final FxCue CLAWS_CROSS = cue("claws_cross");
    /** L'odore della preda: lo vede solo chi la insegue. */
    public static final FxCue SCENT = cue("scent");
    public static final FxCue POUNCE_CHARGE = cue("pounce_charge");
    public static final FxCue POUNCE = cue("pounce");
    public static final FxCue POUNCE_LAND = cue("pounce_land");
    public static final FxCue BITE = cue("bite");
    /** Ogni strappo dei denti. */
    public static final FxCue BITE_TEAR = cue("bite_tear");
    public static final FxCue TAIL_GRIP = cue("tail_grip");
    /** Dice ai client chi avvolge la coda. */
    public static final FxCue TAIL_WRAP = cue("tail_wrap");

    public static final FxCue KAMIE_BUSHIN = cue("kamie_bushin");
    /** I muscoli lasciati andare. */
    public static final FxCue KAIJO = cue("kaijo");
    public static final FxCue MAUL = cue("maul");
    public static final FxCue MAUL_THROW = cue("maul_throw");

    public static final FxCue DASH = cue("dash");
    public static final FxCue DASH_SLASH = cue("dash_slash");
    public static final FxCue WHEEL = cue("wheel");
    public static final FxCue WHEEL_LAND = cue("wheel_land");

    public static final FxCue[] ALL = {LEOPARD_HYBRID, LEOPARD_BEAST, CLAWS_RIGHT, CLAWS_LEFT, CLAWS_CROSS, SCENT, POUNCE_CHARGE, POUNCE,
            POUNCE_LAND, BITE, BITE_TEAR, TAIL_GRIP, TAIL_WRAP, KAMIE_BUSHIN, KAIJO, MAUL, MAUL_THROW, DASH, DASH_SLASH, WHEEL, WHEEL_LAND};

    private LeopardFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("leopard/" + name), 96, 1);
    }
}
