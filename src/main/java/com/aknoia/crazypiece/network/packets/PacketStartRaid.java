package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.arena.ArenaManager;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client -> Server. Asks the server to start the raid with the given index. */
public class PacketStartRaid {
    private final int raidId;

    public PacketStartRaid(int raidId) { this.raidId = raidId; }

    public static void encode(PacketStartRaid p, FriendlyByteBuf buf) { buf.writeVarInt(p.raidId); }

    public static PacketStartRaid decode(FriendlyByteBuf buf) { return new PacketStartRaid(buf.readVarInt()); }

    public static void handle(PacketStartRaid p, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null) ArenaManager.tryStart(sender, p.raidId);
    }
}
