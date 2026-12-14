package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server -> Client. Remaining cooldown, in ticks, of one ability whose mod keeps it only on the
 * server (True Prime Piece). The client counts it down by itself to draw it on the hotbar.
 */
public record PacketSyncCooldown(String abilityId, int ticks) {

    public static void encode(PacketSyncCooldown packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.abilityId, PlayerStats.MAX_ABILITY_ID_LENGTH);
        buf.writeVarInt(packet.ticks);
    }

    public static PacketSyncCooldown decode(FriendlyByteBuf buf) {
        return new PacketSyncCooldown(buf.readUtf(PlayerStats.MAX_ABILITY_ID_LENGTH), buf.readVarInt());
    }

    public static void handle(PacketSyncCooldown packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSyncCooldown(packet));
        ctx.get().setPacketHandled(true);
    }
}
