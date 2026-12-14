package com.aknoia.crazypiece.util;

import java.util.Locale;
import java.util.function.Function;

/**
 * Small generic helpers shared across the mod.
 */
public class CrazyUtils {
    /** Lower case, letters and digits only: "Armament_Haki" and "armament haki" both become "armamenthaki". */
    private static String norm(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    /**
     * Parses an enum constant leniently: case, spaces and punctuation are ignored, and both the
     * constant name and the key returned by {@code keyExtractor} are accepted.
     *
     * @throws IllegalArgumentException if {@code raw} is blank or matches no constant
     */
    public static <T extends Enum<T>> T parseEnumNormalized(String raw, Class<T> enumClass,
                                                          Function<T, String> keyExtractor) {
        if (raw == null || raw.isBlank()) {
            throw new IllegalArgumentException("Missing value for " + enumClass.getSimpleName());
        }
        String wanted = norm(raw);
        for (T constant : enumClass.getEnumConstants()) {
            if (norm(constant.name()).equals(wanted) || norm(keyExtractor.apply(constant)).equals(wanted)) {
                return constant;
            }
        }
        throw new IllegalArgumentException("Invalid value '" + raw + "' for " + enumClass.getSimpleName());
    }
}
