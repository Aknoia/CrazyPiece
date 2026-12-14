package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client -> Server. Asks for the MinePiece techniques usable now; the answer is {@link PacketSyncTechniques}. */
public record PacketRequestTechniques() {

    public static void encode(PacketRequestTechniques packet, FriendlyByteBuf buf) {
        // No data
    }

    public static PacketRequestTechniques decode(FriendlyByteBuf buf) {
        return new PacketRequestTechniques();
    }

    public static void handle(PacketRequestTechniques packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null && Mods.isLoaded(Mods.MINE_PIECE)) MinePieceAbilities.sendTechniques(sender);
    }
}
