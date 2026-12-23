package crazypiece.client.gui;

import net.minecraft.Util;

/** Un numero che raggiunge il suo valore in un attimo invece di saltarci. Il primo valore è subito quello giusto. */
public final class Glide {
    private static final float MILLIS = 60;

    private float shown = Float.NaN;
    private long last;

    public float to(float wanted) {
        long now = Util.getMillis();
        shown = Float.isNaN(shown) || Math.abs(wanted - shown) < 0.002f ? wanted
                : shown + (wanted - shown) * (1 - (float) Math.exp((last - now) / MILLIS));
        last = now;
        return shown;
    }
}
