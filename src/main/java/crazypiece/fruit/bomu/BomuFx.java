package crazypiece.fruit.bomu;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Bomu Bomu no Mi. */
public final class BomuFx {
    public static final FxCue NOSE_FANCY_CANNON = cue("nose_fancy_cannon", 6);
    public static final FxCue NOSE_FANCY_DOUBLE = cue("nose_fancy_double", 6);
    /** Uno scoppio di raggio 3; la potenza lo ingrandisce. */
    public static final FxCue BLAST = cue("blast", 1);
    public static final FxCue KICKY_BOMB = cue("kicky_bomb", 1);
    public static final FxCue BREEZE_BREATH_BOMB = cue("breeze_breath_bomb", 1);
    public static final FxCue BREATH_SHOT = cue("breath_shot", 3);
    public static final FxCue ZENSHIN_KIBAKU = cue("zenshin_kibaku", 1);
    public static final FxCue ZENSHIN_BLAST = cue("zenshin_blast", 1);
    public static final FxCue SWALLOW_BLAST = cue("swallow_blast", 1);

    /** Le mani cariche, finché dura. */
    public static final FxCue BLAST_FISTS = cue("blast_fists", 1);
    public static final FxCue BLAST_FISTS_ON = cue("blast_fists_on", 1);

    public static final FxCue[] ALL = {NOSE_FANCY_CANNON, NOSE_FANCY_DOUBLE, BLAST, KICKY_BOMB, BREEZE_BREATH_BOMB, BREATH_SHOT,
            ZENSHIN_KIBAKU, ZENSHIN_BLAST, SWALLOW_BLAST, BLAST_FISTS, BLAST_FISTS_ON};

    private BomuFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("bomu/" + name), 128, travel);
    }
}
