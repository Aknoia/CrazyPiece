package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server -> Client. The saved ability ids of the unified hotbar, sent on login. The client
 * rebuilds the slots from the abilities the player has unlocked.
 */
public record PacketSyncHotbar(String[] abilityIds) {

    public static void encode(PacketSyncHotbar packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.abilityIds.length);
        for (String id : packet.abilityIds) {
            buf.writeUtf(id, PlayerStats.MAX_ABILITY_ID_LENGTH);
        }
    }

    public static PacketSyncHotbar decode(FriendlyByteBuf buf) {
        int count = Math.min(buf.readVarInt(), PlayerStats.HOTBAR_SLOTS);
        String[] ids = new String[count];
        for (int i = 0; i < count; i++) {
            ids[i] = buf.readUtf(PlayerStats.MAX_ABILITY_ID_LENGTH);
        }
        return new PacketSyncHotbar(ids);
    }

    public static void handle(PacketSyncHotbar packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSyncHotbar(packet));
        ctx.get().setPacketHandled(true);
    }
}
