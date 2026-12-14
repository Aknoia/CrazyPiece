package com.aknoia.crazypiece.network.packets;

import java.util.List;
import java.util.function.Supplier;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;
import com.aknoia.crazypiece.stats.haki.HakiProgress;
import com.aknoia.crazypiece.stats.haki.HakiRequirement;
import com.aknoia.crazypiece.stats.haki.HakiStep;
import com.aknoia.crazypiece.stats.haki.HakiType;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

/** Server -> Client. The player's haki progress, for the Haki screen. */
public record PacketSyncHaki(List<HakiProgress> progress) {

    public static void encode(PacketSyncHaki packet, FriendlyByteBuf buf) {
        buf.writeCollection(packet.progress, (b, p) -> {
            b.writeUtf(p.modId());
            b.writeEnum(p.type());
            b.writeVarInt(p.rank());
            b.writeFloat(p.exp());
            b.writeFloat(p.maxExp());
            b.writeBoolean(p.unlocked());
            b.writeCollection(p.steps(), PacketSyncHaki::encodeStep);
        });
    }

    public static PacketSyncHaki decode(FriendlyByteBuf buf) {
        return new PacketSyncHaki(buf.readList(b -> new HakiProgress(b.readUtf(), b.readEnum(HakiType.class),
                b.readVarInt(), b.readFloat(), b.readFloat(), b.readBoolean(),
                b.readList(PacketSyncHaki::decodeStep))));
    }

    private static void encodeStep(FriendlyByteBuf buf, HakiStep step) {
        buf.writeUtf(step.key());
        buf.writeCollection(step.requirements(), (b, r) -> {
            b.writeUtf(r.key());
            b.writeDouble(r.current());
            b.writeDouble(r.needed());
        });
    }

    private static HakiStep decodeStep(FriendlyByteBuf buf) {
        return new HakiStep(buf.readUtf(), buf.readList(b ->
                new HakiRequirement(b.readUtf(), b.readDouble(), b.readDouble())));
    }

    public static void handle(PacketSyncHaki packet, Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSyncHaki(packet));
        ctx.get().setPacketHandled(true);
    }
}
