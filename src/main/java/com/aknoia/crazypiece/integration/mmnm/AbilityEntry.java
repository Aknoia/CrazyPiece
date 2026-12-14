package com.aknoia.crazypiece.integration.mmnm;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.util.CapabilityNbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;

/**
 * An ability the player has unlocked in Mine Mine no Mi, read from the player's saved NBT
 * (no compile-time reference to MMNM classes).
 */
public record AbilityEntry(String id, boolean isPassive) {
    /** NBT key of MMNM's ability capability inside {@code ForgeCaps}. */
    private static final String ABILITY_CAPABILITY_KEY = Mods.MINE_MINE_NO_MI + ":ability";

    /** Unlocked passive and active abilities (Haki excluded), passives first, without duplicates. */
    public static List<AbilityEntry> getUnlockedAbilities(Player player) {
        if (player == null) return List.of();

        CompoundTag ability = CapabilityNbt.read(player, ABILITY_CAPABILITY_KEY);

        Map<String, AbilityEntry> result = new LinkedHashMap<>();
        readIds(ability, "passive_abilities", true, result);
        readIds(ability, "unlocked_abilities", false, result);

        return new ArrayList<>(result.values());
    }

    private static void readIds(CompoundTag ability, String key, boolean isPassive, Map<String, AbilityEntry> out) {
        ListTag list = ability.getList(key, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            String id = list.getCompound(i).getString("id");
            if (id.isEmpty() || id.contains("haki")) continue;
            out.putIfAbsent(id, new AbilityEntry(id, isPassive));
        }
    }
}
