package com.aknoia.crazypiece.integration.tpp;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import net.mcreator.trueprimepiecetwo.network.TrueprimepiecetwoModVariables;
import net.minecraft.world.entity.player.Player;

/**
 * True Prime Piece's masteries, read from its player variables (synced to the client by TPP).
 * Each style and fruit has a level ({@code <key>mastery}) and an exp bar ({@code <key>xpcurrent} /
 * {@code <key>xpmax}): when the bar is full the level goes up by 1 and the next bar needs 100 more.
 * <p>
 * This class imports TPP classes: use it ONLY after checking
 * {@code Mods.isLoaded(Mods.TRUE_PRIME_PIECE)}.
 */
public final class TppMastery {
    /** The fighting styles, in the order they are shown. */
    public static final List<String> STYLES = List.of("basecombat", "oness", "twoss", "blackleg");
    /** TPP fruit names whose mastery has another key. */
    private static final Map<String, String> FRUIT_KEYS = Map.of("doku", "venom", "seiryu", "dragon");
    /** TPP's values for the current sword style, by style key. */
    private static final Map<String, List<String>> STYLE_NAMES = Map.of(
            "oness", List.of("Oness", "1ss"),
            "twoss", List.of("Twoss", "2ss"),
            "blackleg", List.of("Blackleg"));

    /**
     * @param key     style key (see {@link #STYLES}) or fruit key
     * @param fruit   TPP's name of the fruit, or null for a style
     * @param active  the style is the player's current one
     */
    public record Entry(String key, @Nullable String fruit, int level, double exp, double maxExp, boolean active) {}

    private TppMastery() {}

    /** Level TPP gives every player before the style is learned (Base Combat is everybody's). */
    private static final Map<String, Integer> STARTING_LEVEL = Map.of("oness", 1, "twoss", 0, "blackleg", 1);

    /**
     * Base Combat, the sword or leg style the player has learned (TPP keeps only the current one, plus
     * those with progress from before) and, if the player has a TPP fruit with a mastery, that fruit.
     * Empty without TPP data.
     */
    public static List<Entry> read(Player player) {
        List<Entry> entries = new ArrayList<>();
        TrueprimepiecetwoModVariables.PlayerVariables vars = player
                .getCapability(TrueprimepiecetwoModVariables.PLAYER_VARIABLES_CAPABILITY, null).orElse(null);
        if (vars == null) return entries;
        for (String style : STYLES) {
            Entry entry = entry(vars, style, null, STYLE_NAMES.getOrDefault(style, List.of()).contains(vars.swordstyle));
            if (entry != null && isLearned(entry)) entries.add(entry);
        }
        String fruit = vars.devilfruit == null ? "" : vars.devilfruit.replace("\"", "");
        if (!fruit.isEmpty()) {
            String lower = fruit.toLowerCase(Locale.ROOT);
            Entry entry = entry(vars, FRUIT_KEYS.getOrDefault(lower, lower), fruit, false);
            if (entry != null) entries.add(entry);
        }
        return entries;
    }

    /** Current style, or one with progress: the others are only TPP's starting values. */
    private static boolean isLearned(Entry entry) {
        Integer start = STARTING_LEVEL.get(entry.key());
        return start == null || entry.active() || entry.exp() > 0 || entry.level() > start;
    }

    @Nullable
    private static Entry entry(TrueprimepiecetwoModVariables.PlayerVariables vars, String key, @Nullable String fruit, boolean active) {
        try {
            Class<?> type = vars.getClass();
            double level = number(type.getField(key + "mastery"), vars);
            double exp = number(type.getField(key + "xpcurrent"), vars);
            double max = number(type.getField(key + "xpmax"), vars);
            return new Entry(key, fruit, (int) level, exp, max, active);
        } catch (ReflectiveOperationException e) {
            return null; // no mastery for this key
        }
    }

    private static double number(Field field, Object vars) throws IllegalAccessException {
        return field.getDouble(vars);
    }
}