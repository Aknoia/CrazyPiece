package crazypiece.money;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/** Come si scrive una cifra. Il separatore lo decide la lingua di chi legge, quindi è un testo tradotto anche lui. */
public final class Belly {
    private Belly() {}

    /** {@code 30.000.000 Belly}. */
    public static MutableComponent text(long amount) {
        return Component.translatable("money.crazypiece.belly", number(amount));
    }

    /** Solo la cifra. */
    public static MutableComponent number(long amount) {
        String digits = Long.toString(amount);
        MutableComponent text = Component.empty();
        int from = 0;
        for (int to = (digits.length() - 1) % 3 + 1; to <= digits.length(); to += 3) {
            if (from > 0) text.append(Component.translatable("money.crazypiece.separator"));
            text.append(digits.substring(from, to));
            from = to;
        }
        return text;
    }
}
