package com.aknoia.crazypiece.network.packets;

import com.aknoia.crazypiece.faction.UnifiedFaction;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStats.Stat;
import com.aknoia.crazypiece.stats.PlayerStats.Info;
import com.aknoia.crazypiece.stats.haki.HakiType;

import com.aknoia.crazypiece.client.network.ClientPacketHandlers;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Server -> Client. Full snapshot of the player's {@link PlayerStats} (level, exp, points, stats, bounty, Haki, faction, loyalty, Void Century race, money). */
public class PacketSyncStats {
    private final int level;
    private final int exp;
    private final int statPoints;
    private final int vitality;
    private final int strength;
    private final int defense;
    private final int agility;
    private final long bounty;
    private final int hakiLevelObservation;
    private final int hakiLevelArmament;
    private final int hakiLevelConqueror;
    private final int hakiExpObservation;
    private final int hakiExpArmament;
    private final int hakiExpConqueror;
    private final String factionId;
    private final double loyalty;
    private final String voidCenturyRace;
    private final long money;

    private static final int MAX_FACTION_ID_LENGTH = 64;

    public PacketSyncStats(PlayerStats stats) {
        this.level       = stats.getInfo(Info.LEVEL);
        this.exp         = stats.getInfo(Info.EXP);
        this.statPoints  = stats.getInfo(Info.POINTS);
        this.vitality    = stats.get(Stat.VIT);
        this.strength    = stats.get(Stat.STR);
        this.defense     = stats.get(Stat.DEF);
        this.agility     = stats.get(Stat.AGI);
        this.bounty      = stats.getBounty();
        this.hakiLevelArmament    = stats.getHakiLevel(HakiType.ARMAMENT);
        this.hakiLevelObservation = stats.getHakiLevel(HakiType.OBSERVATION);
        this.hakiLevelConqueror   = stats.getHakiLevel(HakiType.CONQUEROR);
        this.hakiExpArmament      = stats.getHakiXp(HakiType.ARMAMENT);
        this.hakiExpObservation   = stats.getHakiXp(HakiType.OBSERVATION);
        this.hakiExpConqueror     = stats.getHakiXp(HakiType.CONQUEROR);
        this.factionId            = stats.getFaction().id();
        this.loyalty              = stats.getLoyalty();
        this.voidCenturyRace      = stats.getVoidCenturyRace();
        this.money                = stats.getMoney();
    }

    public PacketSyncStats(FriendlyByteBuf buf) {
        this.level       = buf.readInt();
        this.exp         = buf.readInt();
        this.statPoints  = buf.readInt();
        this.vitality    = buf.readInt();
        this.strength    = buf.readInt();
        this.defense     = buf.readInt();
        this.agility     = buf.readInt();
        this.bounty      = buf.readLong();
        this.hakiLevelArmament    = buf.readInt();
        this.hakiLevelObservation = buf.readInt();
        this.hakiLevelConqueror   = buf.readInt();
        this.hakiExpArmament      = buf.readInt();
        this.hakiExpObservation   = buf.readInt();
        this.hakiExpConqueror     = buf.readInt();
        this.factionId            = buf.readUtf(MAX_FACTION_ID_LENGTH);
        this.loyalty              = buf.readDouble();
        this.voidCenturyRace      = buf.readUtf(PlayerStats.MAX_RACE_ID_LENGTH);
        this.money                = buf.readLong();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(level);
        buf.writeInt(exp);
        buf.writeInt(statPoints);
        buf.writeInt(vitality);
        buf.writeInt(strength);
        buf.writeInt(defense);
        buf.writeInt(agility);
        buf.writeLong(bounty);
        buf.writeInt(hakiLevelArmament);
        buf.writeInt(hakiLevelObservation);
        buf.writeInt(hakiLevelConqueror);
        buf.writeInt(hakiExpArmament);
        buf.writeInt(hakiExpObservation);
        buf.writeInt(hakiExpConqueror);
        buf.writeUtf(factionId, MAX_FACTION_ID_LENGTH);
        buf.writeDouble(loyalty);
        buf.writeUtf(voidCenturyRace, PlayerStats.MAX_RACE_ID_LENGTH);
        buf.writeLong(money);
    }

    /** Copies the synced values into the client copy of the player's stats. */
    public void applyTo(PlayerStats stats) {
        stats.setInfo(Info.LEVEL, this.level);
        stats.setInfo(Info.EXP, this.exp);
        stats.setInfo(Info.POINTS, this.statPoints);
        stats.setBounty(this.bounty);
        stats.set(Stat.VIT, this.vitality);
        stats.set(Stat.STR, this.strength);
        stats.set(Stat.DEF, this.defense);
        stats.set(Stat.AGI, this.agility);
        stats.setHaki(HakiType.ARMAMENT, this.hakiLevelArmament, this.hakiExpArmament);
        stats.setHaki(HakiType.OBSERVATION, this.hakiLevelObservation, this.hakiExpObservation);
        stats.setHaki(HakiType.CONQUEROR, this.hakiLevelConqueror, this.hakiExpConqueror);
        stats.setFaction(UnifiedFaction.fromId(this.factionId));
        stats.setLoyalty(this.loyalty);
        stats.setVoidCenturyRace(this.voidCenturyRace);
        stats.setMoney(this.money);
    }

    public void handle(Supplier<NetworkEvent.Context> ctx) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandlers.handleSyncStats(this));
        ctx.get().setPacketHandled(true);
    }
}
