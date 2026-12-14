package com.aknoia.crazypiece.stats;

import java.util.EnumMap;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * Multipliers of what players gain while playing, changed in game with
 * {@code /onepiecemod multiplier}. One value per world, for all the players, saved with the
 * overworld; a multiplier never changed is {@link #DEFAULT}.
 */
public class ProgressionMultipliers extends SavedData {
    public static final double DEFAULT = 1.0d;
    public static final double MAX = 1000.0d;

    private static final String FILE_NAME = CrazyPiece.MODID + "_multipliers";

    /** What can be multiplied; {@code id} is typed in the command and saved in the world. */
    public enum Type {
        /** Haki exp given by Mine Mine no Mi and MinePiece. */
        HAKI("haki"),
        /** Bounty gained with a kill. */
        BOUNTY("bounty"),
        /** CrazyPiece exp gained with a kill. */
        XP("xp"),
        /** Training points gained per level. */
        TP("tp");

        private final String id;

        Type(String id) {
            this.id = id;
        }

        public String id() { return id; }

        public String translationKey() {
            return "command." + CrazyPiece.MODID + ".multiplier.type." + id;
        }
    }

    private final Map<Type, Double> values = new EnumMap<>(Type.class);

    private static ProgressionMultipliers load(CompoundTag tag) {
        ProgressionMultipliers data = new ProgressionMultipliers();
        for (Type type : Type.values()) {
            if (tag.contains(type.id(), Tag.TAG_ANY_NUMERIC)) {
                data.values.put(type, clamp(tag.getDouble(type.id())));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        values.forEach((type, value) -> tag.putDouble(type.id(), value));
        return tag;
    }

    public static ProgressionMultipliers of(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(ProgressionMultipliers::load, ProgressionMultipliers::new, FILE_NAME);
    }

    /** The multiplier of the running world; {@link #DEFAULT} without a server (client side). */
    public static double get(MinecraftServer server, Type type) {
        return server == null ? DEFAULT : of(server).get(type);
    }

    /** Training points a player gains with one level. */
    public static int trainingPointsPerLevel(MinecraftServer server) {
        return (int) Math.round(PlayerStatsConfigs.TP_PER_LEVEL * get(server, Type.TP));
    }

    public double get(Type type) {
        return values.getOrDefault(type, DEFAULT);
    }

    public void set(Type type, double value) {
        values.put(type, clamp(value));
        setDirty();
    }

    public void reset() {
        values.clear();
        setDirty();
    }

    private static double clamp(double value) {
        return Double.isNaN(value) ? DEFAULT : Math.max(0.0d, Math.min(MAX, value));
    }
}
