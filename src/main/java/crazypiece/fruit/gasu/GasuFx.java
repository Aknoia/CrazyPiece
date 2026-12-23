package crazypiece.fruit.gasu;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Gasu Gasu no Mi. */
public final class GasuFx {
    public static final FxCue GAS_ROBE = cue("gas_robe", 1);
    /** Un soffio della nube velenosa e uno di quella che sta per scoppiare: li riemette la zona. */
    public static final FxCue POISON_CLOUD = cue("poison_cloud", 1);
    public static final FxCue GAS_CLOUD = cue("gas_cloud", 1);
    /** Il gas che si accende, raggio 3. */
    public static final FxCue GAS_BLAST = cue("gas_blast", 1);
    public static final FxCue GASTANET = cue("gastanet", 1);
    public static final FxCue KARAKUNI = cue("karakuni", 1);
    public static final FxCue MIOK_GAS_CHARGE = cue("miok_gas_charge", 1);
    public static final FxCue MIOK_GAS = cue("miok_gas", 1);
    /** La lama accesa, finché dura. */
    public static final FxCue BLUE_SWORD = cue("blue_sword", 1);
    public static final FxCue BLUE_SWORD_ON = cue("blue_sword_on", 1);
    public static final FxCue GASTILLE_CHARGE = cue("gastille_charge", 1);
    public static final FxCue GASTILLE = cue("gastille", 4);
    public static final FxCue BODY = cue("body", 1);

    public static final FxCue[] ALL = {GAS_ROBE, POISON_CLOUD, GAS_CLOUD, GAS_BLAST, GASTANET, KARAKUNI, MIOK_GAS_CHARGE, MIOK_GAS,
            BLUE_SWORD, BLUE_SWORD_ON, GASTILLE_CHARGE, GASTILLE, BODY};

    private GasuFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("gasu/" + name), 128, travel);
    }
}
