package crazypiece.client.gui;

/**
 * I colori dell'interfaccia e che cosa significano. Gli unici altri sono quello di ogni sezione della schermata e quello di
 * ogni frutto, che stanno accanto a ciò che colorano.
 */
public final class Ink {
    /** Fondo dello schermo, e testo sopra i colori pieni. */
    public static final int BASE = 0xFF05080E;
    public static final int PANEL = 0xFF0A101C;
    public static final int ROW = 0xFF151C2B;
    /** Parte bassa dei bordi. */
    public static final int VIOLET = 0xFF6A4FD8;
    public static final int TEXT = 0xFFF2F6FB;
    public static final int MUTED = 0xFFA3AFC2;
    /** Spiegazioni e cose bloccate. */
    public static final int OFF = 0xFF7C879A;
    /** Ciò che conta: da spendere, scelto, da confermare. Mai decorazione. */
    public static final int GOLD = 0xFFFFD34E;
    public static final int GOOD = 0xFF5FE39A;
    public static final int BAD = 0xFFFF6B62;
    public static final int FOOD = 0xFFFFA84A;
    public static final int STEEL = 0xFF9CC9FF;
    public static final int VIGOR = 0xFF7BDB5C;
    public static final int HAKI = 0xFFB796FF;

    private Ink() {}

    /** @param amount da 0, tutto {@code from}, a 1, tutto {@code to} */
    public static int mix(int from, int to, float amount) {
        int mixed = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            mixed |= Math.round((from >>> shift & 255) * (1 - amount) + (to >>> shift & 255) * amount) << shift;
        }
        return mixed;
    }

    /** @param opacity da 0 a 1 */
    public static int fade(int color, float opacity) {
        return color & 0xFFFFFF | Math.round(255 * opacity) << 24;
    }
}
