package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyRaceSync;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. The Void Century side of the race picked in the character selection, sent
 * before Mine Mine no Mi's own packet. The server checks it in {@link VoidCenturyRaceSync#choose}.
 */
public record PacketChooseRace(String raceId) {
    public static void encode(PacketChooseRace packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.raceId, PlayerStats.MAX_RACE_ID_LENGTH);
    }

    public static PacketChooseRace decode(FriendlyByteBuf buf) {
        return new PacketChooseRace(buf.readUtf(PlayerStats.MAX_RACE_ID_LENGTH));
    }

    public static void handle(PacketChooseRace packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender != null) VoidCenturyRaceSync.choose(sender, packet.raceId);
    }
}
