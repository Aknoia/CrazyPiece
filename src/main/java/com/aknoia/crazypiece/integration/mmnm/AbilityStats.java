package com.aknoia.crazypiece.integration.mmnm;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

/**
 * Builds the static stat sheet of a Mine Mine no Mi ability (label -> formatted value) from the
 * constants and attribute modifiers of its class, read via reflection and cached per ability id.
 */
public final class AbilityStats {
    private static final Map<String, Map<String, String>> STATS_CACHE = new ConcurrentHashMap<>();

    /** Minecraft ticks per second, to convert tick-based constants to seconds. */
    private static final double TICKS_PER_SECOND = 20.0;

    private AbilityStats() {}

    /** Returns the (cached) static stats of the ability {@code core}, keyed by display label. */
    public static Map<String, String> buildStats(Object core, String abilityId) {
        return STATS_CACHE.computeIfAbsent(abilityId, id -> {
            Map<String, String> out = new LinkedHashMap<>();
            MMNMUtils.readStaticConstants(core).forEach((name, value) ->
                    out.put(labelFor(name), formatValue(name, value)));

            // Static modifiers (e.g. "Brawler Speed Multiplier")
            MMNMUtils.readStaticModifiers(core).forEach((name, value) ->
                    out.put(name, String.valueOf(value)));

            return out;
        });
    }

    /** One tooltip line: gold {@code label: } followed by the white value. */
    public static Component statLine(String label, String value) {
        return Component.literal(label + ": ")
                .withStyle(ChatFormatting.GOLD)
                .append(Component.literal(value).withStyle(ChatFormatting.WHITE));
    }

    private static String labelFor(String name) {
        String known = MmnmDisplayData.CONSTANT_LABELS.get(name);
        if (known != null) return known;
        String s = name.toLowerCase(Locale.ROOT).replace('_', ' ');
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    private static String formatValue(String name, Object value) {
        if (!(value instanceof Number n)) return String.valueOf(value);

        boolean isTime = name.contains("COOLDOWN") || name.contains("TIME") || name.contains("DURATION") || name.contains("TICKS");
        boolean isRange = name.contains("RANGE") || name.contains("DISTANCE") || name.contains("RADIUS");

        if (isTime) return MMNMUtils.fmt(n.doubleValue() / TICKS_PER_SECOND) + MmnmDisplayData.SECONDS_SUFFIX;
        if (isRange) return MMNMUtils.fmt(n.doubleValue()) + MmnmDisplayData.BLOCKS_SUFFIX;
        if (n.doubleValue() == Math.rint(n.doubleValue())) return String.valueOf(n.longValue());

        return MMNMUtils.fmt(n.doubleValue());
    }
}
