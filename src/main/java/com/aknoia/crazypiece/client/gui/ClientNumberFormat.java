package com.aknoia.crazypiece.client.gui;

import java.text.NumberFormat;
import java.util.Locale;

import net.minecraft.client.Minecraft;

/**
 * Number formatting for screens, following the game language chosen by the player
 * ({@code it_it} → "1.000.000", {@code en_us} → "1,000,000").
 */
public final class ClientNumberFormat {
    private ClientNumberFormat() {}

    /** The locale of the selected game language. */
    public static Locale locale() {
        String code = Minecraft.getInstance().getLanguageManager().getSelected();
        return code == null || code.isEmpty() ? Locale.ROOT : Locale.forLanguageTag(code.replace('_', '-'));
    }

    /** The number with thousands separators. */
    public static String grouped(long value) {
        return NumberFormat.getIntegerInstance(locale()).format(value);
    }
}
