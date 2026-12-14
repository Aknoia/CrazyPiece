package com.aknoia.crazypiece.island;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The people of the {@link MapIsland}s: every 10 seconds, for each player on an island (with {@code doMobSpawning}),
 * tops up the mobs of each {@link MapIsland.SpawnRule} on dry ground near the player. Mob types come from other mods
 * by id, so a missing mod only means that its mobs do not appear. On islands with {@link MapIsland#noOutlaws} the
 * pirates and bandits of Mine Mine no Mi are kept out, whatever spawns them (biome spawns, its New World spawner,
 * spawn eggs, commands); those already saved in the dimension stay. On islands with {@link MapIsland#onlyMobs} every
 * other new mob is kept out the same way. Named characters ({@link MapIsland#characterOf}) are one at a time in the
 * whole dimension, also counting the ones in unloaded chunks: see {@link MapIslandCharacters}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class MapIslandSpawns {
    private static final int INTERVAL_TICKS = 200;
    /** Tries to find a spot for each mob. */
    private static final int ATTEMPTS = 8;
    /** Ground at or below this height is the sea floor or the bottom of the waterfall hole. */
    private static final int MIN_GROUND_Y = 51;

    private static int ticks;

    private MapIslandSpawns() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % INTERVAL_TICKS != 0) return;
        for (ServerPlayer player : event.getServer().getPlayerList().getPlayers()) {
            if (player.isSpectator()) continue;
            ServerLevel level = player.serverLevel();
            MapIsland island = MapIsland.byDimension(level.dimension());
            if (island == null || !island.area.contains(player.position())
                    || !level.getGameRules().getBoolean(GameRules.RULE_DOMOBSPAWNING)) {
                continue;
            }
            for (MapIsland.SpawnRule rule : island.spawns) {
                topUp(level, island, player, rule);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        MapIsland island = MapIsland.byDimension(level.dimension());
        if (island == null || !(event.getEntity() instanceof Mob mob)) return;
        EntityType<?> type = mob.getType();
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(type);
        if (id == null) return;
        String character = island.characterOf(id);
        if (character != null && !MapIslandCharacters.get(level).admit(level, character, mob, event.loadedFromDisk())) {
            event.setCanceled(true);
            return;
        }
        if (event.loadedFromDisk()) return;
        if (!island.allows(id) && !CrazyPiece.MODID.equals(id.getNamespace())
                && !(mob instanceof OwnableEntity owned && owned.getOwnerUUID() != null)) {
            event.setCanceled(true);
            return;
        }
        if (!island.noOutlaws || !Mods.MINE_MINE_NO_MI.equals(id.getNamespace())) return;
        String category = type.getCategory().getName();
        if ("pirates".equals(category) || "bandits".equals(category)
                || id.getPath().startsWith("pirate_") || id.getPath().startsWith("bandit_")) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof Mob mob)) return;
        MapIsland island = MapIsland.byDimension(level.dimension());
        if (island == null) return;
        ResourceLocation id = ForgeRegistries.ENTITY_TYPES.getKey(mob.getType());
        String character = id == null ? null : island.characterOf(id);
        if (character != null) MapIslandCharacters.get(level).left(character, mob);
    }

    private static void topUp(ServerLevel level, MapIsland island, ServerPlayer player, MapIsland.SpawnRule rule) {
        if (!ForgeRegistries.ENTITY_TYPES.containsKey(rule.type())) return;
        String character = island.characterOf(rule.type());
        if (character != null && MapIslandCharacters.get(level).taken(level, character)) return;
        EntityType<?> type = ForgeRegistries.ENTITY_TYPES.getValue(rule.type());
        if (type == null) return;
        AABB near = player.getBoundingBox().inflate(rule.radius());
        if (rule.zone() != null && !rule.zone().intersects(near)) return;
        AABB counted = rule.zone() != null ? rule.zone() : near;
        int missing = rule.max() - level.getEntities(type, counted, e -> e.isAlive()).size();
        RandomSource random = level.getRandom();
        for (int i = 0; i < Math.min(missing, rule.perRound()); i++) {
            BlockPos pos = findSpot(level, island, player.blockPosition(), rule, random);
            if (pos != null) type.spawn(level, pos, MobSpawnType.EVENT);
        }
    }

    /**
     * Dry ground within the rule's radius (and zone) but not right next to the player, below the island's
     * {@link MapIsland#spawnMaxY}, or null.
     */
    private static BlockPos findSpot(ServerLevel level, MapIsland island, BlockPos centre, MapIsland.SpawnRule rule,
                                     RandomSource random) {
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            int x = centre.getX() + random.nextInt(2 * rule.radius() + 1) - rule.radius();
            int z = centre.getZ() + random.nextInt(2 * rule.radius() + 1) - rule.radius();
            if (Math.abs(x - centre.getX()) < 12 && Math.abs(z - centre.getZ()) < 12) continue;
            if (!level.hasChunk(x >> 4, z >> 4)) continue;
            int top = Math.min(level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z), island.spawnMaxY);
            BlockPos pos = null;
            for (int y = top; y > MIN_GROUND_Y; y--) {
                BlockPos p = new BlockPos(x, y, z);
                if (level.getBlockState(p).isAir() && level.getBlockState(p.above()).isAir()
                        && !level.getBlockState(p.below()).isAir()) {
                    pos = p;
                    break;
                }
            }
            if (pos == null || !level.getFluidState(pos.below()).isEmpty()) continue;
            if (rule.zone() != null && !rule.zone().contains(x + 0.5, pos.getY(), z + 0.5)) continue;
            return pos;
        }
        return null;
    }
}
