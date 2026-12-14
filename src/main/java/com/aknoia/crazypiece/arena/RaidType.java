package com.aknoia.crazypiece.arena;

import java.util.List;
import java.util.Locale;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.world.entity.EntityType;

/**
 * The raids that can be started in the arena, with the enemies each one spawns.
 */
public enum RaidType {
    SKELETON_HORDE("Skeleton Horde", List.of(
            new Spawn(EntityType.SKELETON, 6),
            new Spawn(EntityType.WITHER_SKELETON, 2))),
    ZOMBIE_SIEGE("Zombie Siege", List.of(
            new Spawn(EntityType.ZOMBIE, 10),
            new Spawn(EntityType.HUSK, 4))),
    ILLAGER_RAID("Illager Raid", List.of(
            new Spawn(EntityType.PILLAGER, 5),
            new Spawn(EntityType.VINDICATOR, 4),
            new Spawn(EntityType.RAVAGER, 1)));

    /** {@code count} enemies of the given type. */
    public record Spawn(EntityType<?> type, int count) {}

    private final String displayName;
    private final List<Spawn> spawns;

    RaidType(String displayName, List<Spawn> spawns) {
        this.displayName = displayName;
        this.spawns = spawns;
    }

    /** English display name. Prefer {@link #translationKey()} for anything shown to players. */
    public String getDisplayName() { return displayName; }

    /** Translation key of the raid name, e.g. {@code raid.crazypiece.skeleton_horde}. */
    public String translationKey() {
        return "raid." + CrazyPiece.MODID + "." + name().toLowerCase(Locale.ROOT);
    }

    public List<Spawn> getSpawns() { return spawns; }
}
