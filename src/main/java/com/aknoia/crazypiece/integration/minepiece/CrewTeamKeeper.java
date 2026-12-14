package com.aknoia.crazypiece.integration.minepiece;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.aknoia.crazypiece.CrazyPiece;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Keeps MinePiece crew members in their crew team across Void Century's crew storage.
 * <p>
 * Storing a member discards the entity; vanilla then removes its UUID from its scoreboard
 * team ({@code Scoreboard.entityRemoved}) and never saves the team in the entity NBT. Void
 * Century 6.52 does not put it back on recall, so the member returns with its OWNER_UUID but
 * without the team, and MinePiece no longer counts it as crew.
 * <p>
 * Here the team of a discarded owned entity is remembered, and restored when an entity with
 * the same UUID joins a level again. {@link EntityLeaveLevelEvent} is posted from
 * {@code ServerLevel.EntityCallbacks.onTrackingEnd}, which runs before
 * {@code onDestroyed} in {@code PersistentEntitySectionManager.Callback.onRemove}, so the team
 * is still set when it is read. Only vanilla and Forge API: MinePiece's data is read by its
 * NBT key. Registered only when MinePiece is installed.
 */
public final class CrewTeamKeeper {
    /** MinePiece's key for the UUID of the player that owns a crew member. */
    private static final String OWNER_KEY = "OWNER_UUID";

    private CrewTeamKeeper() {}

    @SubscribeEvent
    public static void onLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity) || entity instanceof Player) return;
        if (entity.getRemovalReason() != Entity.RemovalReason.DISCARDED) return;
        if (entity.getPersistentData().getString(OWNER_KEY).isEmpty()) return;
        PlayerTeam team = level.getScoreboard().getPlayersTeam(entity.getStringUUID());
        if (team == null) return;
        Data.get(level.getServer()).put(entity.getUUID(), team.getName());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity) || entity instanceof Player) return;
        String teamName = Data.get(level.getServer()).take(entity.getUUID());
        if (teamName == null || entity.getPersistentData().getString(OWNER_KEY).isEmpty()) return;
        Scoreboard scoreboard = level.getScoreboard();
        String member = entity.getStringUUID();
        if (scoreboard.getPlayersTeam(member) != null) return;
        PlayerTeam team = scoreboard.getPlayerTeam(teamName);
        if (team != null) scoreboard.addPlayerToTeam(member, team);
    }

    /** Teams of discarded crew members, by entity UUID, saved with the world. */
    private static final class Data extends SavedData {
        private static final String FILE_NAME = CrazyPiece.MODID + "_crew_teams";
        private static final String TEAMS = "teams";

        private final Map<UUID, String> teams = new HashMap<>();

        static Data get(MinecraftServer server) {
            return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, FILE_NAME);
        }

        private static Data load(CompoundTag tag) {
            Data data = new Data();
            CompoundTag teams = tag.getCompound(TEAMS);
            for (String key : teams.getAllKeys()) {
                try {
                    data.teams.put(UUID.fromString(key), teams.getString(key));
                } catch (IllegalArgumentException ignored) {
                    // Not a UUID: skip the entry
                }
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            CompoundTag teamsTag = new CompoundTag();
            teams.forEach((uuid, team) -> teamsTag.putString(uuid.toString(), team));
            tag.put(TEAMS, teamsTag);
            return tag;
        }

        void put(UUID entity, String team) {
            if (!team.equals(teams.put(entity, team))) setDirty();
        }

        /** Removes and returns the team saved for this entity, or null if there is none. */
        String take(UUID entity) {
            String team = teams.remove(entity);
            if (team != null) setDirty();
            return team;
        }
    }
}
