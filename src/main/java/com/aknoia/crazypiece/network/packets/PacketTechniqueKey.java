package com.aknoia.crazypiece.network.packets;

import java.util.function.Supplier;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/**
 * Server -> Client. A MinePiece technique was started from the hotbar, or the use key released:
 * MinePiece needs its key procedures to run on the client too.
 */
public record PacketTechniqueKey(boolean pressed) {

    public static void encode(PacketTechniqueKey packet, FriendlyByteBuf buf) {
        buf.writeBoolean(packet.pressed);
    }

    public static PacketTechniqueKey decode(FriendlyByteBuf buf) {
        return new PacketTechniqueKey(buf.readBoolean());
    }

    public static void handle(PacketTechniqueKey packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleTechniqueKey(packet));
        ctx.get().setPacketHandled(true);
    }
}
