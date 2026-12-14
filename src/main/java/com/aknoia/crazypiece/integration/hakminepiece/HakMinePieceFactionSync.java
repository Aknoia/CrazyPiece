package com.aknoia.crazypiece.integration.hakminepiece;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.util.CapabilityNbt;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * HakMinePiece's faction: the double {@code organization} in its player variables
 * ({@code ForgeCaps."hakminepiece:player_variables"}; 0 = Pirate, 1 = Marine, 2 = Revolutionary).
 * Key and type were checked in a test save (2026-12-08).
 * <p>
 * NBT only (through {@link CapabilityNbt}), so no HakMinePiece class is loaded. The client copy of
 * the variables is not resynced: HakMinePiece's own screens may show the old value until relog.
 * Callers must check that HakMinePiece is installed.
 */
public final class HakMinePieceFactionSync {
    private static final String VARIABLES = Mods.HAK_MINE_PIECE + ":player_variables";
    private static final String ORGANIZATION = "organization";

    private HakMinePieceFactionSync() {}

    /** The player's {@code organization}, or {@link Double#NaN} if it cannot be read. */
    public static double getOrganization(Player player) {
        CompoundTag vars = CapabilityNbt.read(player, VARIABLES);
        return vars.contains(ORGANIZATION) ? vars.getDouble(ORGANIZATION) : Double.NaN;
    }

    /** Writes {@code organization}. Returns false if it could not be done. */
    public static boolean setOrganization(Player player, double organization) {
        CompoundTag caps = CapabilityNbt.read(player);
        if (!caps.contains(VARIABLES)) return false;
        CompoundTag vars = caps.getCompound(VARIABLES);
        vars.putDouble(ORGANIZATION, organization);
        CompoundTag changed = new CompoundTag();
        changed.put(VARIABLES, vars);
        return CapabilityNbt.write(player, changed);
    }
}
