package crazypiece.fruit.bane;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Bane Bane no Mi. */
public final class BaneFx {
    public static final FxCue SPRING_SNIPE_CHARGE = cue("spring_snipe_charge");
    public static final FxCue SPRING_SNIPE = cue("spring_snipe");
    public static final FxCue SPRING_HOPPER = cue("spring_hopper");
    /** Ogni volta che tocca una superficie: la potenza cresce con i rimbalzi. */
    public static final FxCue BOUNCE = cue("bounce");
    /** Il pugno che chiude un volo. */
    public static final FxCue SPRING_HIT = cue("spring_hit");
    public static final FxCue SPRING_DEATH_KNOCK_CHARGE = cue("spring_death_knock_charge");
    public static final FxCue SPRING_DEATH_KNOCK = cue("spring_death_knock");

    public static final FxCue[] ALL = {SPRING_SNIPE_CHARGE, SPRING_SNIPE, SPRING_HOPPER, BOUNCE, SPRING_HIT, SPRING_DEATH_KNOCK_CHARGE,
            SPRING_DEATH_KNOCK};

    private BaneFx() {}

    private static FxCue cue(String name) {
        return new FxCue(CrazyPiece.id("bane/" + name), 96, 1);
    }
}
