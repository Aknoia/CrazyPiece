package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. The use key was released after using a MinePiece technique: many of them
 * depend on how long the key is held.
 */
public record PacketReleaseAbility() {

    public static void encode(PacketReleaseAbility packet, FriendlyByteBuf buf) {
        // No data
    }

    public static PacketReleaseAbility decode(FriendlyByteBuf buf) {
        return new PacketReleaseAbility();
    }

    public static void handle(PacketReleaseAbility packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null && Mods.isLoaded(Mods.MINE_PIECE)) MinePieceAbilities.releaseKey(sender);
    }
}
