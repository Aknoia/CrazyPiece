package crazypiece.combat;

import net.minecraft.world.phys.AABB;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import crazypiece.CrazyPiece;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;

import java.util.ArrayList;
import java.util.List;

/** Dove c'è fuoco in questo momento. Chi brucia lo dice qui, chi teme il calore lo chiede qui: nessuno dei due conosce l'altro. */
public final class Heat {
    /** I danni che portano calore. */
    public static final TagKey<DamageType> DAMAGE = TagKey.create(Registries.DAMAGE_TYPE, CrazyPiece.id("heat"));
    /** Oltre questa distanza dal centro non si cercano blocchi da sciogliere: un'esplosione enorme fermerebbe il server. */
    private static final double MELTS_WITHIN = 10;
    private static final int LASTS = 2;

    private record Fire(ServerLevel level, AABB area, long until) {}

    private static final List<Fire> FIRES = new ArrayList<>();

    private Heat() {}

    /** Un blocco che il calore scioglie. */
    public interface Melts {
        void melt(ServerLevel level, BlockPos pos, BlockState state);
    }

    /** Da chiamare a ogni tick in cui il fuoco occupa quello spazio. */
    public static void spread(ServerLevel level, AABB area) {
        spark(level, area);
        AABB near = area.intersect(AABB.ofSize(area.getCenter(), 0, 0, 0).inflate(MELTS_WITHIN));
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(near.minX, near.minY, near.minZ),
                BlockPos.containing(near.maxX, near.maxY, near.maxZ))) {
            if (!level.isLoaded(pos)) continue;
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof Melts ice) ice.melt(level, pos.immutable(), state);
        }
    }

    /** Una vampata che accende ciò che è infiammabile ma non dura abbastanza da sciogliere. */
    public static void spark(ServerLevel level, AABB area) {
        long now = level.getGameTime();
        FIRES.removeIf(fire -> fire.until < now || fire.level != level);
        FIRES.add(new Fire(level, area, now + LASTS));
    }

    public static boolean isHot(ServerLevel level, AABB area) {
        long now = level.getGameTime();
        for (Fire fire : FIRES) {
            if (fire.level == level && fire.until >= now && fire.area.intersects(area)) return true;
        }
        return false;
    }
}
