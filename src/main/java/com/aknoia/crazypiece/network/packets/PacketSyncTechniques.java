package com.aknoia.crazypiece.network.packets;

import java.util.List;
import java.util.function.Supplier;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;
import com.aknoia.crazypiece.integration.minepiece.MinePieceTechnique;
import com.aknoia.crazypiece.stats.PlayerStats;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server -> Client. The MinePiece techniques of the player, the usable ones and those held back by the
 * bounty (unlocks are known only to the server).
 */
public record PacketSyncTechniques(List<MinePieceTechnique> techniques) {

    public static void encode(PacketSyncTechniques packet, FriendlyByteBuf buf) {
        buf.writeCollection(packet.techniques, (b, t) -> {
            b.writeUtf(t.id(), PlayerStats.MAX_ABILITY_ID_LENGTH);
            b.writeUtf(t.name());
            b.writeVarInt(t.cost());
            b.writeBoolean(t.physical());
            b.writeVarInt(t.requiredBountyMillions());
        });
    }

    public static PacketSyncTechniques decode(FriendlyByteBuf buf) {
        return new PacketSyncTechniques(buf.readList(b -> new MinePieceTechnique(
                b.readUtf(PlayerStats.MAX_ABILITY_ID_LENGTH), b.readUtf(), b.readVarInt(), b.readBoolean(), b.readVarInt())));
    }

    public static void handle(PacketSyncTechniques packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSyncTechniques(packet));
        ctx.get().setPacketHandled(true);
    }
}
