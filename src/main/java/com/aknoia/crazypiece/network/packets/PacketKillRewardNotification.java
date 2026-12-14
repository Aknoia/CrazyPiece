package com.aknoia.crazypiece.network.packets;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client. Exp gained from a kill and the resulting level progress, for the client notification. */
public class PacketKillRewardNotification {
    private final long gainedExp;
    private final int currentExp;
    private final long expNeeded;
    private final int levelsGained;
    private final int newLevel;

    public PacketKillRewardNotification(long gainedExp, int currentExp, long expNeeded, int levelsGained, int newLevel) {
        this.gainedExp = gainedExp;
        this.currentExp = currentExp;
        this.expNeeded = expNeeded;
        this.levelsGained = levelsGained;
        this.newLevel = newLevel;
    }

    public PacketKillRewardNotification(FriendlyByteBuf buf) {
        this.gainedExp = buf.readLong();
        this.currentExp = buf.readInt();
        this.expNeeded = buf.readLong();
        this.levelsGained = buf.readInt();
        this.newLevel = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeLong(gainedExp);
        buf.writeInt(currentExp);
        buf.writeLong(expNeeded);
        buf.writeInt(levelsGained);
        buf.writeInt(newLevel);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleKillReward(this));
        ctx.get().setPacketHandled(true);
    }

    public long gainedExp() { return gainedExp; }
    public int currentExp() { return currentExp; }
    public long expNeeded() { return expNeeded; }
    public int levelsGained() { return levelsGained; }
    public int newLevel() { return newLevel; }
}
