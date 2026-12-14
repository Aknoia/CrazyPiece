package com.aknoia.crazypiece.integration.voidcentury;

import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Void Century's Belly: the long {@code voidcentury_belly} in the player's persisted data (key read
 * from the string table of Void Century 6.52). Server only. Uses no Void Century class.
 * <p>
 * It is changed through Void Century's own command, which also sends the value to its HUD; if the
 * command does not work (renamed in a new version), the value is written directly.
 */
public final class VoidCenturyMoney {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String BELLY = "voidcentury_belly";
    private static final int COMMAND_PERMISSION = 2;

    private static boolean warned;

    private VoidCenturyMoney() {}

    public static long get(ServerPlayer player) {
        return Math.max(0L, persisted(player).getLong(BELLY));
    }

    /** Sets the Belly. Returns the value now stored. */
    public static long set(ServerPlayer player, long value) {
        long target = Math.max(0L, value);
        MinecraftServer server = player.getServer();
        if (server != null) {
            server.getCommands().performPrefixedCommand(
                    server.createCommandSourceStack().withSuppressedOutput().withPermission(COMMAND_PERMISSION),
                    "voidcenturybelly set " + player.getStringUUID() + " " + target);
        }
        if (get(player) != target) {
            if (!warned) {
                warned = true;
                LOGGER.warn("Void Century's belly command did not work: its Belly is written directly");
            }
            CompoundTag data = player.getPersistentData();
            CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
            persisted.putLong(BELLY, target);
            data.put(Player.PERSISTED_NBT_TAG, persisted);
        }
        return get(player);
    }

    private static CompoundTag persisted(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }
}
