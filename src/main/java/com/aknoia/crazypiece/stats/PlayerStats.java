package com.aknoia.crazypiece.stats;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.faction.UnifiedFaction;
import com.aknoia.crazypiece.stats.haki.HakiType;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Per-player CrazyPiece progression data: level, exp, training points, bounty, invested stat
 * points and Haki levels. Also holds the formulas turning stat points into gameplay values and
 * the NBT (de)serialization. Attached to players by {@link PlayerStatsProvider}.
 */
public class PlayerStats {
    /**
     * Non-stat progression values. {@code BOUNTY} is a long: the int accessors clamp it, use the
     * bounty methods for the exact value.
     */
    public enum Info { BOUNTY, LEVEL, EXP, POINTS }

    /** The four trainable stats. */
    public enum Stat {
        VIT("Vitality"),
        STR("Strength"),
        DEF("Defense"),
        AGI("Agility");

        private final String displayName;

        Stat(String displayName) {
            this.displayName = displayName;
        }

        /** Hardcoded English name; also accepted by the commands as an alias of the enum name. */
        public String getDisplayName() {
            return displayName;
        }

        /** The stat with the given enum name ({@code vit}) or English name ({@code vitality}), case insensitive. */
        public static Stat parse(String text) {
            for (Stat s : values()) {
                if (s.name().equalsIgnoreCase(text) || s.displayName.equalsIgnoreCase(text)) return s;
            }
            return null;
        }

        /** Translation key of the display name, e.g. {@code stat.crazypiece.vit}. */
        public String translationKey() {
            return "stat." + CrazyPiece.MODID + "." + name().toLowerCase(Locale.ROOT);
        }
    }

    /* ===================== Data ===================== */
    private int level = 1;
    private int exp = 0;
    private int trainingPoints = 0; // Spendable points
    private long bounty = 0;
    private final int[] hakiLevel = new int[HakiType.values().length];
    private final int[] hakiXp = new int[HakiType.values().length];

    /** Quest chapter reached, which sets the bounty cap ({@link BountyCaps}). */
    private int bountyChapter = BountyCaps.FIRST_CHAPTER;
    /** Bounty gained above the cap, paid out when a chapter with a higher cap is reached. */
    private long pendingBounty = 0;

    public long getBounty() { return bounty; }
    /** Sets the bounty as it is (admin command, death loss, client sync): no cap. */
    public void setBounty(long b) { bounty = Math.max(0, b); }

    /** Adds bounty up to the cap of the chapter reached; the rest is kept aside. Losses are not capped. */
    public void addBounty(long b) {
        if (b <= 0) {
            setBounty(bounty + b);
            return;
        }
        long room = Math.max(0, BountyCaps.capFor(bountyChapter) - bounty);
        long gained = Math.min(b, room);
        setBounty(bounty + gained);
        pendingBounty = saturatedAdd(pendingBounty, b - gained);
    }

    public int getBountyChapter() { return bountyChapter; }
    public long getPendingBounty() { return pendingBounty; }

    /** Raises the chapter reached (never lowers it) and pays out the kept-aside bounty up to the new cap. */
    public void reachBountyChapter(int chapter) {
        bountyChapter = Math.max(bountyChapter, Math.min(chapter, BountyCaps.LAST_CHAPTER));
        long pending = pendingBounty;
        pendingBounty = 0;
        if (pending > 0) addBounty(pending);
    }

    /** Sets the chapter reached as it is (admin command), then pays out what now fits. */
    public void setBountyChapter(int chapter) {
        bountyChapter = Math.max(BountyCaps.FIRST_CHAPTER, Math.min(chapter, BountyCaps.LAST_CHAPTER));
        reachBountyChapter(bountyChapter);
    }

    private static long saturatedAdd(long a, long b) {
        long r = a + b;
        return r < 0 ? Long.MAX_VALUE : r;
    }

    /* ===================== Ability hotbar ===================== */

    /** Number of slots of the unified ability hotbar. */
    public static final int HOTBAR_SLOTS = 10;
    /** Longest ability id accepted in a hotbar slot. */
    public static final int MAX_ABILITY_ID_LENGTH = 128;

    /**
     * Ability id of each hotbar slot, namespaced by mod (e.g. {@code mineminenomi:soru});
     * empty string for an empty slot. Only ids are stored: the client rebuilds the display data.
     */
    private final String[] hotbar = emptyHotbar();

    private static String[] emptyHotbar() {
        String[] slots = new String[HOTBAR_SLOTS];
        Arrays.fill(slots, "");
        return slots;
    }

    public String getHotbarSlot(int slot) {
        return slot >= 0 && slot < HOTBAR_SLOTS ? hotbar[slot] : "";
    }

    public void setHotbarSlot(int slot, String abilityId) {
        if (slot < 0 || slot >= HOTBAR_SLOTS) return;
        hotbar[slot] = abilityId == null ? "" : abilityId;
    }

    /** Copy of all the slot ids. */
    public String[] getHotbar() {
        return hotbar.clone();
    }

    /* ===================== Faction ===================== */

    /** Faction shared by the integrated mods (kept in sync by {@code FactionSync}). */
    private UnifiedFaction faction = UnifiedFaction.NONE;

    public UnifiedFaction getFaction() { return faction; }
    public void setFaction(UnifiedFaction f) { faction = f == null ? UnifiedFaction.NONE : f; }

    /* ===================== Void Century race ===================== */

    public static final int MAX_RACE_ID_LENGTH = 32;

    /** Copy of Void Century's race id for the client (see {@code VoidCenturyRaceSync}). Not saved. */
    private String voidCenturyRace = "";

    public String getVoidCenturyRace() { return voidCenturyRace; }
    public void setVoidCenturyRace(String raceId) { voidCenturyRace = raceId == null ? "" : raceId; }

    /* ===================== Money ===================== */

    /** Unified balance of all the currencies (see {@code MoneySync}). */
    private long money = 0;
    /** False until the balance was first computed (data saved before it existed). */
    private boolean moneyReady = false;
    /** Server side: each mod's balance as we last left it, by mod id. Not synced. */
    private final Map<String, Long> moneySeen = new HashMap<>();

    public long getMoney() { return money; }
    public void setMoney(long value) { money = Math.max(0L, value); moneyReady = true; }
    public boolean isMoneyReady() { return moneyReady; }
    public long getMoneySeen(String modId) { return moneySeen.getOrDefault(modId, 0L); }
    public void setMoneySeen(String modId, long value) { moneySeen.put(modId, value); }

    /* ===================== Loyalty ===================== */

    public static final double MIN_LOYALTY = -5.0d;
    public static final double MAX_LOYALTY = 100.0d;

    /** Loyalty to the current faction (rules in {@code FactionLoyalty}). */
    private double loyalty = 0.0d;
    /**
     * True when the data was saved before loyalty existed: {@code FactionSync} then imports the
     * Mine Mine no Mi loyalty once. Not saved.
     */
    private boolean loyaltyMissing = false;

    public double getLoyalty() { return loyalty; }
    public void setLoyalty(double value) {
        loyalty = Double.isNaN(value) ? 0.0d : Math.max(MIN_LOYALTY, Math.min(MAX_LOYALTY, value));
        loyaltyMissing = false;
    }
    public boolean isLoyaltyMissing() { return loyaltyMissing; }
    public void clearLoyaltyMissing() { loyaltyMissing = false; }

    public int getHakiLevel(HakiType h) { return hakiLevel[h.ordinal()]; }
    public int getHakiXp(HakiType h)    { return hakiXp[h.ordinal()]; }
    public void setHaki(HakiType h, int level, int xp) { hakiLevel[h.ordinal()] = level; hakiXp[h.ordinal()] = xp; }

    public final int[] points = new int[Stat.values().length];

    /**
     * Named modifiers on top of the invested points. Nothing adds bonuses any more, but they are
     * still read from/written to NBT so data saved by older versions keeps working.
     */
    private final Map<Stat, List<Bonus>> bonuses = new EnumMap<>(Stat.class);

    /** A stat bonus; {@code op} is one of '+', '-', '*'. */
    public record Bonus(String name, char op, double value) {}

    public PlayerStats() {
        for (Stat s : Stat.values()) bonuses.put(s, new ArrayList<>());
    }

    public int get(Stat s) { return points[s.ordinal()]; }
    public void set(Stat s, int value) { points[s.ordinal()] = value; }
    public void add(Stat s, int value) { points[s.ordinal()] += value; }

    public void reset() {
        points[0] = 0;
        points[1] = 0;
        points[2] = 0;
        points[3] = 0;
    }

    public int totalStats() {
        int t = 0;
        for (int p : points) t += p;
        return t;
    }

    public int maxTotalStats() { return PlayerStatsConfigs.MAX_PER_STAT * Stat.values().length; }

    public int getInfo(Info i) {
        return switch (i) {
            case LEVEL -> level;
            case EXP -> exp;
            case POINTS -> trainingPoints;
            case BOUNTY -> (int) Math.min(bounty, Integer.MAX_VALUE);
        };
    }

    public void addInfo(Info i, int value) {
        switch (i) {
            case LEVEL -> this.level += value;
            case EXP -> this.exp += value;
            case POINTS -> this.trainingPoints += value;
            case BOUNTY -> addBounty(value);
        }
    }

    public void setInfo(Info i, int value) {
        switch (i) {
            case LEVEL -> this.level = value;
            case EXP -> this.exp = value;
            case POINTS -> this.trainingPoints = value;
            case BOUNTY -> setBounty(value);
        }
    }

    public long getExpNeeded() {
        return getExpNeeded(level);
    }

    public static long getExpNeeded(int level) {
        return Math.round(PlayerStatsConfigs.EXP_BASE * Math.pow(level, PlayerStatsConfigs.EXP_EXPONENT));
    }

    /**
     * Adds exp, handling multiple level-ups; each level gives {@code pointsPerLevel} training points.
     * Returns how many levels were gained.
     */
    public int addExp(long amount, int pointsPerLevel) {
        if (amount <= 0 || level >= PlayerStatsConfigs.MAX_LEVEL) return 0;
        // Computed as long: exp is an int and amount can be larger
        long total = (long) exp + amount;
        int gained = 0;
        while (level < PlayerStatsConfigs.MAX_LEVEL && total >= getExpNeeded()) {
            total -= getExpNeeded();
            level++;
            gained++;
            addInfo(Info.POINTS, pointsPerLevel);
        }
        exp = level >= PlayerStatsConfigs.MAX_LEVEL ? 0 : (int) Math.min(total, Integer.MAX_VALUE);
        return gained;
    }

    /** Training points that buying all the currently invested stat points would have cost. */
    public long investedCost() {
        long cost = 0;
        int total = totalStats();
        for (int i = 0; i < total; i++) cost += singleStatCost(i);
        return cost;
    }

    /** Effective points = invested points, modified by the bonuses. */
    public double effective(Stat s) {
        double base = get(s), flat = 0, prod = 1;
        for (Bonus b : bonuses.get(s)) {
            switch (b.op()) {
                case '+' -> flat += b.value();
                case '-' -> flat -= b.value();
                case '*' -> prod *= b.value();
            }
        }
        return base * prod + flat;
    }

    /* ===================== Stat values ===================== */

    /** Vitality: extra max health. */
    public double getHealthBonus() {
        return curveValue(effective(Stat.VIT), PlayerStatsConfigs.VIT_SCALING_MIN, PlayerStatsConfigs.VIT_SCALING_MAX, PlayerStatsConfigs.VIT_KNEE);
    }

    /** Strength: extra attack damage. */
    public double getDamageBonus() {
        return effective(Stat.STR) * PlayerStatsConfigs.STR_SCALING;
    }

    /** Defense value (see {@link #damageReduction(double)}). */
    public double getDefense() {
        return effective(Stat.DEF) * PlayerStatsConfigs.DEF_SCALING;
    }

    /** Fraction of damage removed for the given defense. Negative defense means extra damage. */
    public static double damageReduction(double defense) {
        double k = PlayerStatsConfigs.DEF_SOFTCAP * (1 - PlayerStatsConfigs.DEF_SOFTCAP_REDUCTION) / PlayerStatsConfigs.DEF_SOFTCAP_REDUCTION;

        if (defense < 0) return defense / (k - defense);
        return Math.min(defense / (k + defense), PlayerStatsConfigs.DEF_REDUCTION_CAP);
    }

    /** Agility: chance (0..DODGE_CAP) to dodge an attack. */
    public double getDodgeChance() {
        double eff = Math.max(0, effective(Stat.AGI) * PlayerStatsConfigs.AGI_SCALING);
        return PlayerStatsConfigs.DODGE_CAP * eff / (eff + PlayerStatsConfigs.AGI_HALF);
    }

    /* ===================== Scaling curve ===================== */

    /**
     * Total value for {@code value} points when the per-point scaling grows from {@code min} to
     * {@code max} with t^2 up to {@code knee}, then stays at {@code max}.
     */
    public static double curveValue(double value, double min, double max, double knee) {
        if (value <= 0) return value * min;
        double ramp = Math.min(value, knee);
        double result = min * ramp + ((max - min) * ramp * ramp * ramp) / (3 * knee * knee);
        if (value > knee) result += max * (value - knee);
        return result;
    }

    /* ===================== Buying stat points ===================== */

    /** Buys up to {@code value} points of {@code type} with the available training points. Returns the points bought. */
    public int upgradeStats(Stat type, int value) {
        Purchase p = planPurchase(type, value, trainingPoints);
        if (p.points() <= 0) return 0;
        trainingPoints -= p.cost();
        apply(type, p.points());
        return p.points();
    }

    /**
     * Training-point cost of the NEXT point, given the total points already spent: always
     * {@link PlayerStatsConfigs#STAT_POINT_COST}.
     */
    public int singleStatCost(int simulatedTotal) {
        return PlayerStatsConfigs.STAT_POINT_COST;
    }

    /** Preview of the cost of the next {@code value} points, ignoring the available training points. */
    public Purchase previewPurchase(Stat type, int value) {
        return planPurchase(type, value, Integer.MAX_VALUE);
    }

    public record Purchase(int points, long cost) {}

    /**
     * Tries to buy {@code requested} points of {@code stat} with {@code availableTp}.
     * Each point costs {@link #singleStatCost}. Does NOT modify anything: to apply, call {@code apply(stat, result.points())} and subtract
     * {@code result.cost()} from the training points.
     */
    public Purchase planPurchase(Stat stat, int requested, int availableTp) {
        int room = Math.min(requested, PlayerStatsConfigs.MAX_PER_STAT - get(stat)); // per-stat cap
        room = Math.min(room, maxTotalStats() - totalStats());                       // total cap

        int bought = 0;
        long cost = 0;
        int total = totalStats();
        while (bought < room) {
            long next = singleStatCost(total + bought);
            if (cost + next > availableTp) break;
            cost += next;
            bought++;
        }
        return new Purchase(bought, cost);
    }

    public void apply(Stat stat, int amount) {
        points[stat.ordinal()] += amount;
    }

    /* ===================== NBT ===================== */

    public void saveNBT(CompoundTag tag) {
        tag.putIntArray("CrazyPieceStats", points);
        tag.putInt("Level", level);
        tag.putInt("Exp", exp);
        tag.putLong("Bounty", bounty);
        tag.putInt("BountyChapter", bountyChapter);
        tag.putLong("PendingBounty", pendingBounty);
        tag.putInt("TrainingPoints", trainingPoints);
        tag.putIntArray("HakiLevel", hakiLevel);
        tag.putIntArray("HakiXp", hakiXp);

        CompoundTag all = new CompoundTag();
        for (Stat s : Stat.values()) {
            ListTag list = new ListTag();
            for (Bonus b : bonuses.get(s)) {
                CompoundTag t = new CompoundTag();
                t.putString("Name", b.name());
                t.putString("Op", String.valueOf(b.op()));
                t.putDouble("Value", b.value());
                list.add(t);
            }
            all.put(s.name(), list);
        }
        tag.put("CrazyPieceBonuses", all);

        ListTag hotbarTag = new ListTag();
        for (String id : hotbar) hotbarTag.add(StringTag.valueOf(id));
        tag.put("AbilityHotbar", hotbarTag);

        tag.putString("Faction", faction.id());
        tag.putDouble("Loyalty", loyalty);

        if (moneyReady) {
            tag.putLong("Money", money);
            CompoundTag seen = new CompoundTag();
            moneySeen.forEach(seen::putLong);
            tag.put("MoneySeen", seen);
        }
    }

    public void loadNBT(CompoundTag tag) {
        // Stat points
        int[] p = tag.getIntArray("CrazyPieceStats");
        for (int i = 0; i < points.length; i++) points[i] = i < p.length ? p[i] : 0;

        // Progression
        level = tag.getInt("Level");
        exp = tag.getInt("Exp");
        bounty = tag.getLong("Bounty");
        bountyChapter = tag.contains("BountyChapter") ? tag.getInt("BountyChapter") : BountyCaps.FIRST_CHAPTER;
        pendingBounty = tag.getLong("PendingBounty");
        trainingPoints = tag.getInt("TrainingPoints");
        int[] l = tag.getIntArray("HakiLevel"), x = tag.getIntArray("HakiXp");
        for (int i = 0; i < hakiLevel.length; i++) {
            hakiLevel[i] = i < l.length ? l[i] : 0;
            hakiXp[i]    = i < x.length ? x[i] : 0;
        }

        // Stat bonuses
        CompoundTag all = tag.getCompound("CrazyPieceBonuses");
        for (Stat s : Stat.values()) {
            List<Bonus> list = bonuses.get(s);
            list.clear();
            ListTag nbtList = all.getList(s.name(), Tag.TAG_COMPOUND);
            for (int i = 0; i < nbtList.size(); i++) {
                CompoundTag t = nbtList.getCompound(i);
                String op = t.getString("Op");
                list.add(new Bonus(
                        t.getString("Name"),
                        op.isEmpty() ? '+' : op.charAt(0),
                        t.getDouble("Value")));
            }
        }

        // Ability hotbar (missing in data saved by older versions: all slots empty)
        ListTag hotbarTag = tag.getList("AbilityHotbar", Tag.TAG_STRING);
        for (int i = 0; i < HOTBAR_SLOTS; i++) {
            hotbar[i] = i < hotbarTag.size() ? hotbarTag.getString(i) : "";
        }

        // Faction (missing in data saved by older versions: none)
        faction = UnifiedFaction.fromId(tag.getString("Faction"));

        // Loyalty (missing in data saved by older versions: imported from MMNM on login)
        setLoyalty(tag.getDouble("Loyalty"));
        loyaltyMissing = !tag.contains("Loyalty");

        // Money (missing in data saved by older versions: the sum of the mods' balances on login)
        moneyReady = tag.contains("Money");
        money = Math.max(0L, tag.getLong("Money"));
        moneySeen.clear();
        CompoundTag seen = tag.getCompound("MoneySeen");
        for (String key : seen.getAllKeys()) moneySeen.put(key, seen.getLong(key));
    }

    public void copyFrom(PlayerStats other) {
        System.arraycopy(other.points, 0, points, 0, points.length);
        level  = other.level;
        exp    = other.exp;
        bounty = other.bounty;
        bountyChapter = other.bountyChapter;
        pendingBounty = other.pendingBounty;
        trainingPoints = other.trainingPoints;
        System.arraycopy(other.hakiLevel, 0, hakiLevel, 0, hakiLevel.length);
        System.arraycopy(other.hakiXp, 0, hakiXp, 0, hakiXp.length);
        System.arraycopy(other.hotbar, 0, hotbar, 0, hotbar.length);
        faction = other.faction;
        voidCenturyRace = other.voidCenturyRace;
        loyalty = other.loyalty;
        loyaltyMissing = other.loyaltyMissing;
        money = other.money;
        moneyReady = other.moneyReady;
        moneySeen.clear();
        moneySeen.putAll(other.moneySeen);

        for (Stat s : Stat.values()) {
            bonuses.get(s).clear();
            bonuses.get(s).addAll(other.bonuses.get(s));
        }
    }
}
