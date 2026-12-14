package com.aknoia.crazypiece.island;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The named characters living in one island dimension (saved with the dimension): for each character the UUID of
 * its one mob and where it was last seen. Counting only the loaded mobs is not enough: a character that walked into
 * an unloaded chunk would be spawned again by the island, by its mod's biome spawns or by a spawn egg, and the copies
 * would pile up. So a new copy is refused while the recorded one exists, and when chunks load an extra copy saved
 * earlier is dropped.
 */
public final class MapIslandCharacters extends SavedData {
    private static final String NAME = "crazypiece_island_characters";

    private record Living(UUID uuid, BlockPos pos) {
    }

    private final Map<String, Living> living = new HashMap<>();

    public static MapIslandCharacters get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(MapIslandCharacters::load, MapIslandCharacters::new, NAME);
    }

    private static MapIslandCharacters load(CompoundTag tag) {
        MapIslandCharacters data = new MapIslandCharacters();
        for (String character : tag.getAllKeys()) {
            CompoundTag entry = tag.getCompound(character);
            if (entry.hasUUID("uuid")) {
                data.living.put(character, new Living(entry.getUUID("uuid"), BlockPos.of(entry.getLong("pos"))));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        living.forEach((character, l) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("uuid", l.uuid());
            entry.putLong("pos", l.pos().asLong());
            tag.put(character, entry);
        });
        return tag;
    }

    /**
     * Whether {@code mob} may join as {@code character}; if so it becomes the recorded one. A mob loaded from the
     * save takes over when the recorded one is not loaded (if both exist, the other is dropped when it loads); a new
     * mob takes over only when the recorded one is gone (its chunk is loaded and it is not there).
     */
    public boolean admit(ServerLevel level, String character, Entity mob, boolean fromSave) {
        Living current = living.get(character);
        if (current == null || current.uuid().equals(mob.getUUID())) {
            record(character, mob);
            return true;
        }
        Entity other = level.getEntity(current.uuid());
        if (other != null && other.isAlive()) return false;
        if (fromSave || stale(level, current)) {
            record(character, mob);
            return true;
        }
        return false;
    }

    /** True while the character's recorded mob may still exist (loaded, or in a chunk that is not loaded). */
    public boolean taken(ServerLevel level, String character) {
        Living current = living.get(character);
        if (current == null) return false;
        Entity other = level.getEntity(current.uuid());
        if (other != null && other.isAlive()) return true;
        if (stale(level, current)) {
            living.remove(character);
            setDirty();
            return false;
        }
        return true;
    }

    /** The mob left the dimension: unloaded with its chunk (kept, with its position) or gone (dead, removed, moved). */
    public void left(String character, Entity mob) {
        Living current = living.get(character);
        if (current == null || !current.uuid().equals(mob.getUUID())) return;
        Entity.RemovalReason reason = mob.getRemovalReason();
        if (reason != null && reason.shouldSave()) {
            living.put(character, new Living(current.uuid(), mob.blockPosition()));
        } else {
            living.remove(character);
        }
        setDirty();
    }

    private void record(String character, Entity mob) {
        living.put(character, new Living(mob.getUUID(), mob.blockPosition()));
        setDirty();
    }

    /** The recorded mob's chunk is loaded with its entities but the mob is not there. */
    private static boolean stale(ServerLevel level, Living current) {
        return level.isPositionEntityTicking(current.pos()) && level.getEntity(current.uuid()) == null;
    }
}
