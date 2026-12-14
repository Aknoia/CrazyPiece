package com.aknoia.crazypiece.integration.voidcentury;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * Void Century's style: the string {@code voidcentury_style} in the player's persisted data. Void
 * Century only uses it to know that the style was chosen (the techniques are MinePiece's) and has no
 * command for it, so it is written directly. No Void Century class is used.
 */
public final class VoidCenturyStyle {
    private static final String STYLE = "voidcentury_style";

    private VoidCenturyStyle() {}

    public static void set(ServerPlayer player, String styleId) {
        CompoundTag data = player.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.putString(STYLE, styleId);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}