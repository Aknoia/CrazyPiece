package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. The CrazyPiece battle mode was turned on or off: while it is on, every player
 * can use MinePiece's guard and the Haki they own counts as active for Mine Mine no Mi.
 */
public record PacketBattleMode(boolean on) {

    public static void encode(PacketBattleMode packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.on);
    }

    public static PacketBattleMode decode(FriendlyByteBuf buf) {
        return new PacketBattleMode(buf.readBoolean());
    }

    public static void handle(PacketBattleMode packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null && Mods.isLoaded(Mods.MINE_PIECE)) MinePieceAbilities.setHotbarBattleMode(sender, packet.on);
    }
}
