package com.aknoia.crazypiece.arena;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.item.ArenaKeyItem;
import com.mojang.logging.LogUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Runs arena raids: teleports the key holder's group into the arena, counts down, spawns the
 * enemies of the selected {@link RaidType} on a ring and ends the raid when they are all dead
 * (or when every player has left).
 * <p>
 * The raid state lives in memory only (one raid at a time). A server restart cancels the raid:
 * its enemies carry {@link #RAID_ENEMY_TAG} and are removed when they load without a running
 * raid, and players found in the arena on login are told to leave with the key.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public class ArenaManager {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final int TICKS_PER_SECOND = 20;
    /** Players within this distance from the key holder join the raid. */
    private static final double GROUP_RADIUS = 10.0;
    /** Delay between the teleport and the enemy spawn (10 seconds). */
    private static final int SPAWN_DELAY_TICKS = 200;
    /** The countdown is announced every second during the last 5 seconds. */
    private static final int COUNTDOWN_ANNOUNCE_TICKS = 100;
    /** Radius of the enemy spawn ring. */
    private static final double SPAWN_RING = 12.0;
    /** Raid participants are placed on a grid of this many columns around the entry point. */
    private static final int ENTRY_COLUMNS = 3;
    /** Persistent data tag holding the position to return to when leaving the arena. */
    private static final String RETURN_POINT_TAG = "arena_return";
    /** Entity tag (saved with the entity) that marks the enemies spawned by a raid. */
    private static final String RAID_ENEMY_TAG = CrazyPiece.MODID + "_raid_enemy";

    /** Delay between the end of a raid and the teleport of everybody back (10 seconds). */
    private static final int RETURN_DELAY_TICKS = 200;

    private static boolean active = false;
    private static int countdown = -1;
    /** Ticks left before the players in the arena are sent back; -1 when nothing is planned. */
    private static int returnCountdown = -1;
    private static RaidType current;
    private static final Set<UUID> enemies = new HashSet<>();

    /** Whether a raid is running (players teleported in, enemies alive or about to spawn). */
    public static boolean isActive() {
        return active;
    }

    public static void tryStart(ServerPlayer sender, int raidId) {
        RaidType[] all = RaidType.values();
        if (raidId < 0 || raidId >= all.length) return;
        // The player must really be holding the key
        if (!(sender.getMainHandItem().getItem() instanceof ArenaKeyItem)
                && !(sender.getOffhandItem().getItem() instanceof ArenaKeyItem)) return;
        if (sender.level().dimension() == ArenaLayout.DIMENSION) return;

        if (active || returnCountdown >= 0) {
            sender.displayClientMessage(Component.translatable("message.crazypiece.arena.raid_in_progress"), true);
            return;
        }

        MinecraftServer server = sender.server;
        ServerLevel arena = server.getLevel(ArenaLayout.DIMENSION);
        if (arena == null) return;

        List<ServerPlayer> group = sender.serverLevel().getPlayers(
                p -> !p.isSpectator() && p.distanceTo(sender) <= GROUP_RADIUS);

        ArenaBuilder.ensureBuilt(arena);

        int i = 0;
        for (ServerPlayer p : group) {
            saveReturnPoint(p);
            // Small offset so players do not overlap
            double x = ArenaLayout.PLAYER_ENTRY.x + (i % ENTRY_COLUMNS) - 1;
            double z = ArenaLayout.PLAYER_ENTRY.z + (i / ENTRY_COLUMNS);
            p.teleportTo(arena, x, ArenaLayout.PLAYER_ENTRY.y, z, 0, 0);
            p.displayClientMessage(Component.translatable("message.crazypiece.arena.raid_starting",
                    Component.translatable(all[raidId].translationKey()), SPAWN_DELAY_TICKS / TICKS_PER_SECOND), false);
            i++;
        }

        current = all[raidId];
        active = true;
        countdown = SPAWN_DELAY_TICKS;
        enemies.clear();
    }

    public static void saveReturnPoint(ServerPlayer sp) {
        CompoundTag r = new CompoundTag();
        r.putString("dim", sp.level().dimension().location().toString());
        r.putDouble("x", sp.getX());
        r.putDouble("y", sp.getY());
        r.putDouble("z", sp.getZ());
        // In the persisted part of the data, which survives death
        CompoundTag data = sp.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(RETURN_POINT_TAG, r);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        data.remove(RETURN_POINT_TAG); // Old place (before 1.0.2)
    }

    /**
     * Sends the player back to the saved return point and forgets it. Without a valid return
     * point (missing, or its dimension no longer exists) the player goes to the world spawn.
     */
    public static void leaveArena(ServerPlayer sp) {
        CompoundTag data = sp.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        // Read also the old place, for players who entered with an older version
        CompoundTag r = persisted.contains(RETURN_POINT_TAG) ? persisted.getCompound(RETURN_POINT_TAG)
                : data.contains(RETURN_POINT_TAG) ? data.getCompound(RETURN_POINT_TAG) : null;
        persisted.remove(RETURN_POINT_TAG);
        data.remove(RETURN_POINT_TAG);
        if (r != null) {
            ResourceLocation dim = ResourceLocation.tryParse(r.getString("dim"));
            ServerLevel back = dim == null ? null : sp.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            if (back != null) {
                sp.teleportTo(back, r.getDouble("x"), r.getDouble("y"), r.getDouble("z"),
                        sp.getYRot(), sp.getXRot());
                return;
            }
        }

        ServerLevel overworld = sp.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        sp.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, sp.getYRot(), sp.getXRot());
    }

    /** Removes raid enemies that load while their raid is not running (e.g. after a restart). */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide() || e.getLevel().dimension() != ArenaLayout.DIMENSION) return;
        Entity ent = e.getEntity();
        if (ent.getTags().contains(RAID_ENEMY_TAG) && !(active && enemies.contains(ent.getUUID()))) {
            e.setCanceled(true);
        }
    }

    /**
     * A player who logs in inside the arena without a running raid is sent back: not everybody in
     * the group has a key to leave with.
     */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer sp && !active && sp.level().dimension() == ArenaLayout.DIMENSION) {
            sp.displayClientMessage(Component.translatable("message.crazypiece.arena.raid_interrupted"), false);
            leaveArena(sp);
        }
    }

    /** The raid state is in memory: it must not pass to the next world opened in singleplayer. */
    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent e) {
        enemies.clear();
        active = false;
        countdown = -1;
        returnCountdown = -1;
        current = null;
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        if (returnCountdown >= 0) {
            tickReturn(e.getServer());
            return;
        }
        if (!active) return;
        ServerLevel arena = e.getServer().getLevel(ArenaLayout.DIMENSION);
        if (arena == null) { reset(null); return; }

        // Everybody left the arena: cancel the raid
        if (arena.players().isEmpty()) { reset(arena); return; }

        if (countdown > 0) {
            countdown--;
            if (countdown > 0 && countdown % TICKS_PER_SECOND == 0 && countdown <= COUNTDOWN_ANNOUNCE_TICKS)
                broadcast(arena, Component.translatable("message.crazypiece.arena.enemies_in",
                        countdown / TICKS_PER_SECOND));
            if (countdown == 0) {
                countdown = -1;
                if (spawnEnemies(arena)) {
                    broadcast(arena, Component.translatable("message.crazypiece.arena.raid_started"));
                } else {
                    // Nothing to fight: cancel instead of reporting the raid as completed
                    broadcast(arena, Component.translatable("message.crazypiece.arena.no_enemies_spawned"));
                    reset(arena);
                    scheduleReturn(arena);
                }
            }
        } else if (e.getServer().getTickCount() % TICKS_PER_SECOND == 0) {
            enemies.removeIf(id -> {
                Entity en = arena.getEntity(id);
                return en == null || !en.isAlive();
            });
            if (enemies.isEmpty()) {
                broadcast(arena, Component.translatable("message.crazypiece.arena.raid_completed"));
                active = false;
                current = null;
                scheduleReturn(arena);
            }
        }
    }

    /** Everybody still in the arena goes back after {@link #RETURN_DELAY_TICKS}. */
    private static void scheduleReturn(ServerLevel arena) {
        returnCountdown = RETURN_DELAY_TICKS;
        for (ServerPlayer p : arena.players()) {
            p.displayClientMessage(Component.translatable("message.crazypiece.arena.returning",
                    RETURN_DELAY_TICKS / TICKS_PER_SECOND), false);
        }
    }

    private static void tickReturn(MinecraftServer server) {
        if (returnCountdown-- > 0) return;
        returnCountdown = -1;
        ServerLevel arena = server.getLevel(ArenaLayout.DIMENSION);
        if (arena == null) return;
        // Copy: leaving changes the list
        for (ServerPlayer p : List.copyOf(arena.players())) {
            if (!p.isSpectator()) leaveArena(p);
        }
    }

    /** Spawns the enemies of the current raid on a ring; returns false if none could be spawned. */
    private static boolean spawnEnemies(ServerLevel arena) {
        int total = 0;
        for (RaidType.Spawn s : current.getSpawns()) total += s.count();
        int n = 0;
        for (RaidType.Spawn s : current.getSpawns()) {
            for (int k = 0; k < s.count(); k++, n++) {
                double angle = 2 * Math.PI * n / total;
                double x = ArenaLayout.ENEMY_CENTER_X + Math.cos(angle) * SPAWN_RING;
                double z = ArenaLayout.ENEMY_CENTER_Z + Math.sin(angle) * SPAWN_RING;
                double y = ArenaLayout.ENEMY_FLOOR_Y;
                Entity ent = s.type().create(arena);
                if (ent == null) {
                    LOGGER.warn("Raid: create() returned null for {}", s.type());
                    continue;
                }
                ent.moveTo(x, y, z, (float) Math.toDegrees(angle) + 90f, 0f);
                if (ent instanceof Mob mob) {
                    mob.finalizeSpawn(arena, arena.getCurrentDifficultyAt(BlockPos.containing(x, y, z)),
                            MobSpawnType.EVENT, null, null);
                    mob.setPersistenceRequired();
                }
                ent.addTag(RAID_ENEMY_TAG);
                // Registered before adding, otherwise onEntityJoin would reject it
                enemies.add(ent.getUUID());
                if (!arena.addFreshEntity(ent)) enemies.remove(ent.getUUID());
            }
        }
        return !enemies.isEmpty();
    }

    private static void broadcast(ServerLevel arena, Component msg) {
        for (ServerPlayer p : arena.players())
            p.displayClientMessage(msg, true);
    }

    private static void reset(ServerLevel arena) {
        if (arena != null)
            for (UUID id : enemies) {
                Entity en = arena.getEntity(id);
                if (en != null) en.discard();
            }
        enemies.clear();
        active = false;
        countdown = -1;
        current = null;
    }
}
