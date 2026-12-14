package com.aknoia.crazypiece.network.packets;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Clears MMNM's cached client-side selection after the server resets it. */
public final class PacketResetMMNMSelection {
    public PacketResetMMNMSelection() {}
    public PacketResetMMNMSelection(FriendlyByteBuf buffer) {}

    public void toBytes(FriendlyByteBuf buffer) {}

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> ClientPacketHandlers::handleResetMmnmSelection);
        contextSupplier.get().setPacketHandled(true);
    }
}
