package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.faction.FactionSync;
import com.aknoia.crazypiece.faction.UnifiedFaction;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

/**
 * Client -> Server. Changes the player's faction ({@link UnifiedFaction#id()}) in every integrated
 * mod through {@link FactionSync#change}. Unknown, unavailable or unchanged factions are ignored, and
 * so is the first choice, which belongs to the character selection.
 */
public record PacketSetFaction(String factionId) {
    private static final int MAX_ID_LENGTH = 64;

    public static void encode(PacketSetFaction packet, FriendlyByteBuf buf) {
        buf.writeUtf(packet.factionId, MAX_ID_LENGTH);
    }

    public static PacketSetFaction decode(FriendlyByteBuf buf) {
        return new PacketSetFaction(buf.readUtf(MAX_ID_LENGTH));
    }

    public static void handle(PacketSetFaction packet, Supplier<NetworkEvent.Context> ctx) {
        ServerPlayer sender = ctx.get().getSender();
        if (sender == null) return;
        if (PlayerStatsProvider.get(sender).map(stats -> FactionSync.isFirstChoiceMissing(sender, stats)).orElse(true)) return;
        UnifiedFaction faction = UnifiedFaction.fromId(packet.factionId);
        if (FactionSync.change(sender, faction)) {
            sender.sendSystemMessage(Component.translatable("message.crazypiece.faction.changed",
                    Component.translatable(faction.translationKey())));
        }
    }
}
