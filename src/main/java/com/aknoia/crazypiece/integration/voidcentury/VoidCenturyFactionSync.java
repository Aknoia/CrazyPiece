package com.aknoia.crazypiece.integration.voidcentury;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Void Century's organization: the double {@code voidcentury_organization} in the player's
 * persisted data ({@code ForgeData.PlayerPersisted}; 0 = Pirate, 1 = Marine, 2 = Revolutionary,
 * 3 = Celestial Dragon).
 * <p>
 * Void Century's strings are encrypted in its jar: the key name comes from a plain constant next to
 * the reading code and from an earlier analysis (see {@code docs/integrations/voidcentury.md}), not
 * from a test save. Check it with {@code /data get entity @s ForgeData.PlayerPersisted}.
 * <p>
 * NBT only, so no Void Century class is loaded. Void Century copies this value into MinePiece's
 * faction tags and HakMinePiece's {@code organization} only on its own events (login, respawn, its
 * selector): {@code FactionSync} writes those itself. Callers must check that Void Century is
 * installed.
 */
public final class VoidCenturyFactionSync {
    private static final String ORGANIZATION = "voidcentury_organization";

    private VoidCenturyFactionSync() {}

    /** The player's organization, or {@link Double#NaN} if Void Century has not saved one yet. */
    public static double getOrganization(Player player) {
        CompoundTag persisted = player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
        return persisted.contains(ORGANIZATION) ? persisted.getDouble(ORGANIZATION) : Double.NaN;
    }

    public static void setOrganization(Player player, double organization) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putDouble(ORGANIZATION, organization);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
