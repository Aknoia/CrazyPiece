package crazypiece.fruit.mera;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Mera Mera. */
public final class MeraFx {
    public static final FxCue CHARGE = cue("charge", 48, 1);
    public static final FxCue HIKEN = cue("hiken", 192, 6);
    public static final FxCue KAGERO = cue("kagero", 128, 5);
    public static final FxCue ENJOMO = cue("enjomo", 160, 1);
    public static final FxCue HIGAN = cue("higan", 48, 1);
    public static final FxCue HIGAN_SHOT = cue("higan_shot", 96, 3);
    public static final FxCue HIBASHIRA = cue("hibashira", 192, 1);
    public static final FxCue SHIRANUI = cue("shiranui", 160, 5);
    public static final FxCue HOTARUBI = cue("hotarubi", 160, 1);
    public static final FxCue JUJIKA = cue("jujika", 160, 8);
    public static final FxCue ENTEI_CHARGE = new FxCue(CrazyPiece.id("mera/entei_charge"), 256, 1, true);
    public static final FxCue ENTEI = cue("entei", 256, 30);
    public static final FxCue KYOKAEN = cue("kyokaen", 128, 1);
    public static final FxCue KAEN_RYUO = cue("kaen_ryuo", 128, 1);
    public static final FxCue OTEBISHA = cue("otebisha", 160, 5);
    public static final FxCue OTEBISHA_LEFT = cue("otebisha_left", 160, 5);
    public static final FxCue FIRE_BODY = cue("fire_body", 48, 1);

    public static final FxCue[] ALL = {CHARGE, HIKEN, KAGERO, ENJOMO, HIGAN, HIGAN_SHOT, HIBASHIRA, SHIRANUI, HOTARUBI,
            JUJIKA, ENTEI_CHARGE, ENTEI, KYOKAEN, KAEN_RYUO, OTEBISHA, OTEBISHA_LEFT, FIRE_BODY};

    private MeraFx() {}

    private static FxCue cue(String name, int range, int travelTicks) {
        return new FxCue(CrazyPiece.id("mera/" + name), range, travelTicks);
    }
}
