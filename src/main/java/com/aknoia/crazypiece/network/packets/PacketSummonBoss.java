package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.arena.BossSummoner;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/** Client -> Server. Asks the server to summon the {@code BossSummon} with the given index where the player is. */
public class PacketSummonBoss {
    private final int summonId;

    public PacketSummonBoss(int summonId) { this.summonId = summonId; }

    public static void encode(PacketSummonBoss p, FriendlyByteBuf buf) { buf.writeVarInt(p.summonId); }

    public static PacketSummonBoss decode(FriendlyByteBuf buf) { return new PacketSummonBoss(buf.readVarInt()); }

    public static void handle(PacketSummonBoss p, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null) BossSummoner.request(sender, p.summonId);
    }
}