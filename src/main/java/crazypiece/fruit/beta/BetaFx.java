package crazypiece.fruit.beta;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Beta Beta no Mi. */
public final class BetaFx {
    public static final FxCue BETA_CHAIN = cue("beta_chain", 1);
    /** Il filo teso: si riemette finché dura. */
    public static final FxCue STRAND = cue("strand", 2);
    public static final FxCue STUCK = cue("stuck", 1);
    public static final FxCue PUDDLE = cue("puddle", 1);
    public static final FxCue BETA_METEORA_CHARGE = cue("beta_meteora_charge", 1);
    public static final FxCue BETA_METEORA = cue("beta_meteora", 1);
    /** Senza nessuno attaccato vola un masso finto. */
    public static final FxCue BOULDER = cue("boulder", 14);
    public static final FxCue CRASH = cue("crash", 1);
    public static final FxCue BETA_LAUNCHER = cue("beta_launcher", 1);
    public static final FxCue GLOB = cue("glob", 6);
    public static final FxCue HANAMIZU = cue("hanamizu", 3);
    public static final FxCue BETA_IGNITE = cue("beta_ignite", 1);
    public static final FxCue BLAST = cue("blast", 1);
    public static final FxCue LAYER_HIT = cue("layer_hit", 1);
    public static final FxCue LAYER_GONE = cue("layer_gone", 1);

    public static final FxCue[] ALL = {BETA_CHAIN, STRAND, STUCK, PUDDLE, BETA_METEORA_CHARGE, BETA_METEORA, BOULDER, CRASH, BETA_LAUNCHER, GLOB,
            HANAMIZU, BETA_IGNITE, BLAST, LAYER_HIT, LAYER_GONE};

    private BetaFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("beta/" + name), 128, travel);
    }
}
