package crazypiece.fruit.ope;

import crazypiece.CrazyPiece;
import crazypiece.fx.FxCue;

/** Gli effetti dell'Ope Ope. La sfera della Room e le parti staccate le disegna il client da sé, da ciò che il server dice. */
public final class OpeFx {
    public static final FxCue ROOM_CHARGE = cue("room_charge", 1);
    public static final FxCue ROOM = cue("room", 1);
    public static final FxCue ROOM_CLOSE = cue("room_close", 1);
    /** Il ronzio basso di una stanza aperta. */
    public static final FxCue ROOM_HUM = cue("room_hum", 1);
    /** Il gesto delle due dita. */
    public static final FxCue SHAMBLES = cue("shambles", 1);
    /** Il contorno nei due posti scambiati. */
    public static final FxCue SHAMBLES_SPOT = cue("shambles_spot", 1);
    /** Il primo bersaglio scelto: lo vede solo chi opera. */
    public static final FxCue SHAMBLES_MARK = cue("shambles_mark", 1);
    public static final FxCue AMPUTATE = cue("amputate", 1);
    /** Il taglio pulito dove una parte si stacca. */
    public static final FxCue SEVER = cue("sever", 1);
    public static final FxCue TAKT = cue("takt", 1);
    public static final FxCue TAKT_LIFT = cue("takt_lift", 1);
    public static final FxCue TAKT_THROW = cue("takt_throw", 1);
    public static final FxCue TAKT_CRASH = cue("takt_crash", 1);
    public static final FxCue MES = cue("mes", 1);
    public static final FxCue HEART_OUT = cue("heart_out", 1);
    public static final FxCue HEART_SQUEEZE = cue("heart_squeeze", 1);
    public static final FxCue INJECTION_SHOT = cue("injection_shot", 2);
    public static final FxCue COUNTER_SHOCK = cue("counter_shock", 1);
    public static final FxCue RADIO_KNIFE = cue("radio_knife", 1);
    public static final FxCue RADIO_SPARK = cue("radio_spark", 1);
    public static final FxCue GAMMA_KNIFE_CHARGE = cue("gamma_knife_charge", 1);
    public static final FxCue GAMMA_KNIFE = cue("gamma_knife", 1);
    /** Il colpo sentito da dentro: solo per chi opera e chi lo subisce. */
    public static final FxCue GAMMA_SHIVER = cue("gamma_shiver", 1);

    public static final FxCue[] ALL = {ROOM_CHARGE, ROOM, ROOM_CLOSE, ROOM_HUM, SHAMBLES, SHAMBLES_SPOT, SHAMBLES_MARK, AMPUTATE, SEVER, TAKT,
            TAKT_LIFT, TAKT_THROW, TAKT_CRASH, MES, HEART_OUT, HEART_SQUEEZE, INJECTION_SHOT, COUNTER_SHOCK, RADIO_KNIFE, RADIO_SPARK,
            GAMMA_KNIFE_CHARGE, GAMMA_KNIFE, GAMMA_SHIVER};

    private OpeFx() {}

    private static FxCue cue(String name, int travelTicks) {
        return new FxCue(CrazyPiece.id("ope/" + name), 96, travelTicks);
    }
}
