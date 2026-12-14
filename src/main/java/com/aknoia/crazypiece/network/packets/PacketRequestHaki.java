package com.aknoia.crazypiece.network.packets;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceHakiProgress;
import com.aknoia.crazypiece.integration.mmnm.MmnmHakiProgress;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.stats.haki.HakiProgress;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. Asks for the haki progress; the answer is {@link PacketSyncHaki}. The Haki is the one
 * of MinePiece; Mine Mine no Mi's is used only without it.
 */
public record PacketRequestHaki() {

    public static void encode(PacketRequestHaki packet, FriendlyByteBuf buf) {
        // No data
    }

    public static PacketRequestHaki decode(FriendlyByteBuf buf) {
        return new PacketRequestHaki();
    }

    public static void handle(PacketRequestHaki packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender == null) return;
        List<HakiProgress> progress = new ArrayList<>();
        if (Mods.isLoaded(Mods.MINE_PIECE)) {
            MinePieceHakiProgress.read(sender, progress);
        } else if (Mods.isLoaded(Mods.MINE_MINE_NO_MI)) {
            MmnmHakiProgress.read(sender, progress);
        }
        ModNetwork.sendToPlayer(new PacketSyncHaki(progress), sender);
    }
}
