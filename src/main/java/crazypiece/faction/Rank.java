package crazypiece.faction;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import crazypiece.data.WorldConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.jetbrains.annotations.Nullable;

/**
 * I gradini di ogni fazione, in ordine. Nomi e ordine sono regole della mod; soglia e livello minimo si cambiano dalla
 * configurazione. Un rango dice anche la fazione, quindi i due non possono contraddirsi.
 */
public enum Rank implements StringRepresentable {
    ROOKIE("rookie", Faction.PIRATES, 0, 0),
    WANTED("wanted", Faction.PIRATES, 1, 0),
    SUPERNOVA("supernova", Faction.PIRATES, 100_000_000, 25),
    FLEET_COMMANDER("fleet_commander", Faction.PIRATES, 500_000_000, 35, Entry.TRIAL, 0),
    EMPEROR("emperor", Faction.PIRATES, 1_000_000_000, 45, Entry.TRIAL, 4),
    PIRATE_KING("pirate_king", Faction.PIRATES, 0, 50, Entry.CLOSED, 1),

    RECRUIT("recruit", Faction.MARINES, 0, 0),
    SEAMAN("seaman", Faction.MARINES, 20, 0),
    PETTY_OFFICER("petty_officer", Faction.MARINES, 60, 0),
    ENSIGN("ensign", Faction.MARINES, 150, 10),
    LIEUTENANT("lieutenant", Faction.MARINES, 300, 15),
    CAPTAIN("captain", Faction.MARINES, 600, 20),
    COMMODORE("commodore", Faction.MARINES, 1000, 25),
    REAR_ADMIRAL("rear_admiral", Faction.MARINES, 1600, 30),
    VICE_ADMIRAL("vice_admiral", Faction.MARINES, 2500, 35, Entry.TRIAL, 0),
    ADMIRAL("admiral", Faction.MARINES, 4000, 45, Entry.TRIAL, 3),
    FLEET_ADMIRAL("fleet_admiral", Faction.MARINES, 6000, 50, Entry.TRIAL, 1),

    SYMPATHIZER("sympathizer", Faction.REVOLUTIONARIES, 0, 0),
    SOLDIER("soldier", Faction.REVOLUTIONARIES, 30, 0),
    OFFICER("officer", Faction.REVOLUTIONARIES, 300, 15),
    VICE_COMMANDER("vice_commander", Faction.REVOLUTIONARIES, 1000, 25),
    ARMY_COMMANDER("army_commander", Faction.REVOLUTIONARIES, 2500, 35, Entry.TRIAL, 5),
    CHIEF_OF_STAFF("chief_of_staff", Faction.REVOLUTIONARIES, 5000, 45, Entry.TRIAL, 1),
    SUPREME_COMMANDER("supreme_commander", Faction.REVOLUTIONARIES, 0, 50, Entry.CLOSED, 1),

    NOVICE("novice", Faction.BOUNTY_HUNTERS, 0, 0),
    EXPERT("expert", Faction.BOUNTY_HUNTERS, 10_000_000, 15),
    RENOWNED("renowned", Faction.BOUNTY_HUNTERS, 100_000_000, 30),
    LEGENDARY("legendary", Faction.BOUNTY_HUNTERS, 1_000_000_000, 45),

    WORLD_NOBLE("world_noble", Faction.CELESTIAL_DRAGONS, 0, 0, Entry.LOTTERY, 3),
    HOLY_KNIGHT("holy_knight", Faction.CELESTIAL_DRAGONS, 50_000_000, 35, Entry.TRIAL, 0),
    KNIGHTS_COMMANDER("knights_commander", Faction.CELESTIAL_DRAGONS, 200_000_000, 45, Entry.TRIAL, 1),
    ELDER_STAR("elder_star", Faction.CELESTIAL_DRAGONS, 500_000_000, 50, Entry.TRIAL, 5);

    /** Come ci si arriva quando soglia e livello bastano. {@code CLOSED} aspetta la fase 10, che porta chi quel posto lo ha già. */
    public enum Entry { ALONE, TRIAL, LOTTERY, CLOSED }

    public static final Codec<Rank> CODEC = StringRepresentable.fromEnum(Rank::values);
    public static final StreamCodec<ByteBuf, Rank> STREAM_CODEC = ByteBufCodecs.idMapper(id -> values()[id], Rank::ordinal);
    /** Il ricercato più grosso che un cacciatore deve aver preso per essere Rinomato. */
    private static final long RENOWNED_PREY = 50_000_000;

    private final String name;
    private final Faction faction;
    private final long neededByDefault;
    private final int levelByDefault;
    private final Entry entry;
    private final int seatsByDefault;
    private ModConfigSpec.LongValue needed;
    private ModConfigSpec.IntValue minLevel;
    private ModConfigSpec.IntValue seats;

    Rank(String name, Faction faction, long needed, int minLevel) {
        this(name, faction, needed, minLevel, Entry.ALONE, 0);
    }

    /** @param seats quanti giocatori possono averlo insieme; 0 se non c'è limite */
    Rank(String name, Faction faction, long needed, int minLevel, Entry entry, int seats) {
        this.name = name;
        this.faction = faction;
        this.neededByDefault = needed;
        this.levelByDefault = minLevel;
        this.entry = entry;
        this.seatsByDefault = seats;
    }

    static void defineConfig() {
        for (Faction faction : Faction.values()) {
            WorldConfig.section("ranks." + faction.getSerializedName(), builder -> {
                for (Rank rank : faction.ranks()) {
                    if (rank.entry == Entry.CLOSED) continue;
                    rank.needed = builder.comment("Merit, bounty or Belly needed.").defineInRange(rank.name + "Needed", rank.neededByDefault, 0, Long.MAX_VALUE);
                    rank.minLevel = builder.comment("Lowest level.").defineInRange(rank.name + "Level", rank.levelByDefault, 0, 500);
                    if (rank.seatsByDefault > 0) {
                        rank.seats = builder.comment("How many players can hold it at once.").defineInRange(rank.name + "Seats", rank.seatsByDefault, 1, 100);
                    }
                }
            });
        }
    }

    public Faction faction() {
        return faction;
    }

    public Entry entry() {
        return entry;
    }

    /** Quanti giocatori possono averlo insieme; 0 se non c'è limite. */
    public int seats() {
        return seats == null ? seatsByDefault : WorldConfig.read(seats);
    }

    public long needed() {
        return needed == null ? neededByDefault : WorldConfig.read(needed);
    }

    public int minLevel() {
        return minLevel == null ? levelByDefault : WorldConfig.read(minLevel);
    }

    public long prey() {
        return this == RENOWNED ? RENOWNED_PREY : 0;
    }

    /** Il gradino sotto; {@code null} per il primo. */
    public @Nullable Rank below() {
        return ordinal() > 0 && values()[ordinal() - 1].faction == faction ? values()[ordinal() - 1] : null;
    }

    public @Nullable Rank above() {
        return ordinal() + 1 < values().length && values()[ordinal() + 1].faction == faction ? values()[ordinal() + 1] : null;
    }

    /** Da 1. */
    public int grade() {
        Rank below = below();
        return below == null ? 1 : below.grade() + 1;
    }

    public Component title() {
        return Component.translatable("rank.crazypiece." + name);
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
