package crazypiece.people;

import crazypiece.faction.PublicFace;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.util.Optional;

/** Ogni minuto guarda se al villaggio vicino a un giocatore manca qualche personaggio, e lo mette accanto alla campana. */
public final class VillagePeople implements CustomSpawner {
    private static final int EVERY_TICKS = 1200;
    /** Due campane più vicine di così sono lo stesso villaggio. */
    private static final int VILLAGE = 64;
    private static final int BELL_SEARCH = 32;
    private static final int NEAR_BELL = 9;
    private static final int TRIES = 60;
    private static final int FEAR_CHECK_TICKS = 40;
    private static final int FEAR_RANGE = 16;
    private static final long FEARED_FROM = 100_000_000;

    private int left = EVERY_TICKS;

    @Override
    public int tick(ServerLevel level, boolean enemies, boolean friends) {
        if (--left > 0) return 0;
        left = EVERY_TICKS;
        return level.players().stream().filter(player -> !player.isSpectator()).mapToInt(player -> populate(level, player)).sum();
    }

    /** Chi vede arrivare un ricercato così grosso corre in casa, come quando suona la campana. Vale anche se i mob non nascono da soli. */
    static void hideFromWanted(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel level) || level.getGameTime() % FEAR_CHECK_TICKS != 0) return;
        for (ServerPlayer player : level.players()) {
            if (player.isSpectator() || PublicFace.of(player).bounty() < FEARED_FROM) continue;
            level.getEntitiesOfClass(Villager.class, player.getBoundingBox().inflate(FEAR_RANGE), villager -> villager.hasLineOfSight(player))
                    .forEach(villager -> villager.getBrain().setMemory(MemoryModuleType.HEARD_BELL_TIME, level.getGameTime()));
        }
    }

    /** @return quanti ne ha messi */
    public static int populate(ServerLevel level, ServerPlayer near) {
        var bell = level.getPoiManager().findClosest(type -> type.is(PoiTypes.MEETING), near.blockPosition(), BELL_SEARCH, PoiManager.Occupancy.ANY);
        if (bell.isEmpty()) return 0;
        BlockPos center = bell.get();
        // Se una parte del villaggio non è caricata, chi manca può essere lì.
        if (!isLoaded(level, center)) return 0;
        var village = new AABB(center).inflate(VILLAGE);
        // Una campana da sola non è un villaggio.
        if (level.getEntitiesOfClass(Villager.class, village).isEmpty()) return 0;
        var there = level.getEntitiesOfClass(Resident.class, village).stream().map(Resident::job).toList();
        int placed = 0;
        for (Job job : Job.values()) {
            if (there.contains(job)) continue;
            var spot = findSpot(level, center, near);
            if (spot.isEmpty()) continue;
            Vec3 way = Vec3.atBottomCenterOf(center).subtract(spot.get());
            Resident.place(level, job, spot.get(), (float) Math.toDegrees(Math.atan2(-way.x, way.z)));
            placed++;
        }
        return placed;
    }

    private static boolean isLoaded(ServerLevel level, BlockPos center) {
        return ChunkPos.rangeClosed(new ChunkPos(center), VILLAGE / 16).allMatch(chunk -> level.areEntitiesLoaded(chunk.toLong()));
    }

    private static Optional<Vec3> findSpot(ServerLevel level, BlockPos center, ServerPlayer near) {
        RandomSource random = level.getRandom();
        for (int i = 0; i < TRIES; i++) {
            BlockPos column = center.offset(random.nextIntBetweenInclusive(-NEAR_BELL, NEAR_BELL), 0, random.nextIntBetweenInclusive(-NEAR_BELL, NEAR_BELL));
            BlockPos feet = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column);
            // Un tetto o un burrone non vanno bene.
            if (Math.abs(feet.getY() - center.getY()) > 3) continue;
            Vec3 spot = Vec3.atBottomCenterOf(feet);
            AABB body = People.RESIDENT.get().getDimensions().makeBoundingBox(spot);
            if (level.loadedAndEntityCanStandOn(feet.below(), near) && level.noCollision(body) && !level.containsAnyLiquid(body.expandTowards(0, -1, 0))
                    && level.getEntitiesOfClass(Resident.class, body.inflate(1.5)).isEmpty()) return Optional.of(spot);
        }
        return Optional.empty();
    }
}
