package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. Stores the ability id of one slot of the unified hotbar in the player's
 * {@link PlayerStats}, so the hotbar survives restarts. An empty id clears the slot.
 * <p>
 * The slot only remembers the player's choice: the ability is checked again when it is used
 * ({@link PacketUseAbility}), so no unlock check is needed here.
 */
public record PacketSetHotbarSlot(int slot, String abilityId) {

    public static void encode(PacketSetHotbarSlot packet, FriendlyByteBuf buf) {
        buf.writeVarInt(packet.slot);
        buf.writeUtf(packet.abilityId, PlayerStats.MAX_ABILITY_ID_LENGTH);
    }

    public static PacketSetHotbarSlot decode(FriendlyByteBuf buf) {
        return new PacketSetHotbarSlot(buf.readVarInt(), buf.readUtf(PlayerStats.MAX_ABILITY_ID_LENGTH));
    }

    public static void handle(PacketSetHotbarSlot packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender == null) return;
        if (packet.slot < 0 || packet.slot >= PlayerStats.HOTBAR_SLOTS) return;
        String id = packet.abilityId;
        if (!id.isEmpty() && ResourceLocation.tryParse(id) == null) return;

        PlayerStatsProvider.get(sender).ifPresent(stats -> stats.setHotbarSlot(packet.slot, id));
    }
}
