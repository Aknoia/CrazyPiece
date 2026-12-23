package crazypiece.fruit.doru;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti del frutto Doru Doru no Mi. */
public final class DoruFx {
    public static final FxCue CANDLE_LOCK = cue("candle_lock", 6);
    /** Il ceppo intorno ai piedi, finché dura: si riemette. */
    public static final FxCue SHACKLE = cue("shackle", 1);
    public static final FxCue CANDLE_JACKET_CHARGE = cue("candle_jacket_charge", 1);
    public static final FxCue CANDLE_JACKET = cue("candle_jacket", 4);
    /** Chi è chiuso nella cera. */
    public static final FxCue WAXED = cue("waxed", 1);
    public static final FxCue WAX_HARPOON = cue("wax_harpoon", 5);
    public static final FxCue CANDLE_WALL = cue("candle_wall", 1);
    public static final FxCue DORU_BALL = cue("doru_ball", 1);
    public static final FxCue DORU_YAKATA = cue("doru_yakata", 1);
    public static final FxCue CANDLE_CHAMPION = cue("candle_champion", 1);
    public static final FxCue PLOUGH = cue("plough", 1);
    public static final FxCue CANDLE_SERVICE_CHARGE = cue("candle_service_charge", 1);
    public static final FxCue CANDLE_SERVICE = cue("candle_service", 1);
    /** Un soffio di polvere di cera, con le candele accese: lo riemette la zona. */
    public static final FxCue CANDLE_DUST = cue("candle_dust", 1);
    public static final FxCue DORU_KAIJO = cue("doru_kaijo", 1);
    public static final FxCue MELT = cue("melt", 1);

    public static final FxCue[] ALL = {CANDLE_LOCK, SHACKLE, CANDLE_JACKET_CHARGE, CANDLE_JACKET, WAXED, WAX_HARPOON, CANDLE_WALL, DORU_BALL,
            DORU_YAKATA, CANDLE_CHAMPION, PLOUGH, CANDLE_SERVICE_CHARGE, CANDLE_SERVICE, CANDLE_DUST, DORU_KAIJO, MELT};

    private DoruFx() {}

    private static FxCue cue(String name, int travel) {
        return new FxCue(CrazyPiece.id("doru/" + name), 128, travel);
    }
}
