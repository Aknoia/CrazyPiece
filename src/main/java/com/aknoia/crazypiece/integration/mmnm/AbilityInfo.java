package com.aknoia.crazypiece.integration.mmnm;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

/**
 * Display data of one unlocked Mine Mine no Mi ability (name, icon, description and stat lines),
 * built via reflection for the CrazyPiece ability hotbar screens.
 */
public record AbilityInfo(String id, boolean isPassive, Component name, ResourceLocation icon,
                          List<Component> description, List<Component> stats) {

    /** Stat labels (as produced by MMNM / {@link AbilityStats}) that are not shown to the player. */
    private static final Set<String> HIDDEN_LABELS = Set.of(
            "Doriki richiesto",
            "Punti arti marziali",
            "Attack raytrace distance", "Attack raytrace width",
            "Points", "Knockback", "Start radius", "Limit", "Strike tick",
            "Arc", "Piercing", "Cone",
            "Non style points", "Non style weapon points", "Non style martial points", "Non style accuracy points",
            "Weapon points", "Martial points", "Accuracy points", "Technology points",
            "Min land time", "Max air time", "Naginata Defense Guard",
            "Launch forward", "Launch speed", "Inaccuracy", "Spawn spread", "Launch",
            "Node points ma", "Poele a frire cooldown", "Repeater triggers", "Repeater interval",
            "Projectile space", "Ifrit speed", "Ifrit cooldown", "Second kick tick", "Dash ticks",
            "Knockback lift", "Kick reach", "Flip hop", "Dash speed", "Max time", "Min explosion range",
            "Repeater trigger", "Node points ac", "Throw power y", "Throw power xz"
    );

    private static boolean isHidden(String label) {
        for (String h : HIDDEN_LABELS) {
            if (h.equalsIgnoreCase(label)) return true;
        }
        return false;
    }

    /** Builds the display data of an unlocked ability; {@code null} if it is not in the registry. */
    public static AbilityInfo buildInfo(AbilityEntry entry, Player player) {
        Object core = MMNMUtils.getCoreById(entry.id());
        if (core == null) {
            MmnmReflection.warnOnce("core:" + entry.id(), "Ability {} is present in the NBT but not in the registry", entry.id());
            return null;
        }

        // Name
        Component name = null;
        Object nameObj = MMNMUtils.call(core, "getLocalizedName");
        if (nameObj instanceof Component c) name = c;
        if (name == null) {
            Object i18n = MMNMUtils.readField(core, "i18nId");
            if (i18n instanceof String key) name = Component.translatable(key);
        }
        if (name == null) {
            Object raw = MMNMUtils.readField(core, "name");
            name = Component.literal(raw != null ? raw.toString() : entry.id());
        }

        // Icon
        Object iconObj = MMNMUtils.readField(core, "icon");
        ResourceLocation icon = iconObj instanceof ResourceLocation rl ? rl : null;

        // Description
        List<Component> desc = extractDescription(core, player);

        // Static stats
        List<Component> statLines = new ArrayList<>();
        for (var e : AbilityStats.buildStats(core, entry.id()).entrySet()) {
            if (isHidden(e.getKey())) continue;
            statLines.add(AbilityStats.statLine(e.getKey(), e.getValue()));
        }

        // Stats based on player data
        for (var e : MMNMUtils.readDynamicStats(core, player).entrySet()) {
            if (isHidden(e.getKey())) continue;
            statLines.add(AbilityStats.statLine(e.getKey(), e.getValue()));
        }

        return new AbilityInfo(entry.id(), entry.isPassive(), name, icon, desc, statLines);
    }

    /** Display data of every ability the player has unlocked in MMNM. */
    public static List<AbilityInfo> getAbilitiesWithInfo(Player player) {
        List<AbilityInfo> out = new ArrayList<>();
        for (AbilityEntry entry : AbilityEntry.getUnlockedAbilities(player)) {
            AbilityInfo node = buildInfo(entry, player);
            if (node != null) out.add(node);
        }
        return out;
    }

    /** Reads the non-advanced static and dynamic description lines of the ability {@code core}. */
    public static List<Component> extractDescription(Object core, Player player) {
        List<Component> lines = new ArrayList<>();

        Object descObj = MMNMUtils.readField(core, "description");
        if (!(descObj instanceof Iterable<?> iterable)) return lines;

        for (Object line : iterable) {
            if (line == null) continue;

            // Advanced lines are skipped (MMNM shows them only in the extended tooltip)
            if (Boolean.TRUE.equals(MMNMUtils.call(line, "isAdvanced"))) continue;

            Component text = null;

            if (Boolean.TRUE.equals(MMNMUtils.call(line, "isStatic"))) {
                Object c = MMNMUtils.call(line, "getStaticTextComponent");
                if (c instanceof Component comp) text = comp;
            } else if (Boolean.TRUE.equals(MMNMUtils.call(line, "isDynamic"))) {
                text = MMNMUtils.callDynamicLine(line, player);
            }

            if (text != null) lines.add(text);
        }
        return lines;
    }
}
