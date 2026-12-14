package com.aknoia.crazypiece.integration.mmnm;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityCore;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityDescriptionLine;
import xyz.pixelatedw.mineminenomi.api.abilities.AbilityTooltip;
import xyz.pixelatedw.mineminenomi.api.abilities.IAbility;
import xyz.pixelatedw.mineminenomi.api.abilities.IDescriptiveAbility;

/**
 * Official description and stat lines of a Mine Mine no Mi ability, read from the ability itself,
 * so they also work for the abilities of MMNM's addons.
 * <p>
 * This class imports MMNM classes: call it ONLY if MMNM is loaded. Client side only in practice:
 * the texts are those of MMNM's own ability tooltip.
 */
public final class MmnmAbilityTooltips {
    private static final String COOLDOWN_LABEL = "cooldown";
    /** Position, in MMNM's tooltip, of the hint about the key that changes page: it does not work in our screens. */
    private static final int PAGE_HINT_INDEX = 10;

    private MmnmAbilityTooltips() {}

    /** The description and the stats of an ability; both lists may be empty. */
    public record Texts(List<Component> description, List<Component> stats) {
        public boolean isEmpty() {
            return description.isEmpty() && stats.isEmpty();
        }
    }

    /**
     * Reads the texts of {@code rawCore} (an {@code AbilityCore}). It creates an ability instance:
     * not to be called every frame.
     */
    public static Texts read(Object rawCore, Player player) {
        List<Component> description = new ArrayList<>();
        List<Component> stats = new ArrayList<>();
        if (!(rawCore instanceof AbilityCore<?> core) || player == null) return new Texts(description, stats);

        IAbility ability = null;
        try {
            ability = core.createAbility();
        } catch (RuntimeException | LinkageError ex) {
            warn(core, ex);
        }
        if (core.getDescription() != null) {
            for (AbilityDescriptionLine line : core.getDescription()) {
                // Abilities made for MMNM's older tooltips (most addons) have their stats in the "advanced" lines
                try {
                    if (line.isStatic() || ability != null) {
                        add(line.isAdvanced() ? stats : description, line.getTextComponent(player, ability));
                    }
                } catch (RuntimeException | LinkageError ex) {
                    warn(core, ex);
                }
            }
        }
        if (ability instanceof IDescriptiveAbility descriptive) {
            try {
                AbilityTooltip tooltip = new AbilityTooltip(player, ability);
                descriptive.appendDescription(player, tooltip);
                tooltip.remove(PAGE_HINT_INDEX);
                for (Component line : tooltip.generateTooltips()) add(stats, line);
            } catch (RuntimeException | LinkageError ex) {
                warn(core, ex);
            }
        }
        if (stats.isEmpty()) addCooldownConstants(core, stats);
        return new Texts(description, stats);
    }

    /** For the abilities that declare no stats: at least the cooldowns found in their class. */
    private static void addCooldownConstants(AbilityCore<?> core, List<Component> stats) {
        for (Map.Entry<String, String> stat : AbilityStats.buildStats(core, String.valueOf(core.getRegistryKey())).entrySet()) {
            if (stat.getKey().toLowerCase(Locale.ROOT).contains(COOLDOWN_LABEL)) {
                stats.add(AbilityStats.statLine(stat.getKey(), stat.getValue()));
            }
        }
    }

    private static void add(List<Component> lines, Component line) {
        if (line != null && !line.getString().isBlank()) lines.add(line);
    }

    private static void warn(AbilityCore<?> core, Throwable ex) {
        MmnmReflection.warnOnce("tooltip:" + core.getId(), "Could not read the tooltip of ability {}: {}", core.getId(), ex.toString());
    }
}