package crazypiece.fruit.numa;

import net.minecraft.core.BlockPos;
import net.minecraft.world.damagesource.DamageTypes;
import crazypiece.fruit.DevilFruit;
import net.minecraft.core.Direction;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.util.Mth;
import crazypiece.fruit.RogiaBody;

/** Il corpo di Caribou è palude: i colpi ci passano dentro. Chiuso in uno spazio stretto, come il barile dei capitoli 604 e 606, non si trasforma. */
public final class NumaBody {
    private NumaBody() {}

    public static void register(IEventBus gameBus) {
        Belly.register(gameBus);
        Store.registerEvents(gameBus);
        new RogiaBody(DevilFruit.NUMA, NumaFx.BODY, source -> source.is(DamageTypes.LAVA), source -> false).register(gameBus);
    }

    /** Vero in uno spazio di un blocco: muri sui quattro lati e un tetto. */
    public static boolean isShutIn(LivingEntity owner) {
        var level = owner.level();
        BlockPos feet = owner.blockPosition();
        int tall = Mth.ceil(owner.getBbHeight());
        if (!isWall(level, feet.above(tall))) return false;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            for (int up = 0; up < tall; up++) if (!isWall(level, feet.above(up).relative(side))) return false;
        }
        return true;
    }

    private static boolean isWall(Level level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }
}
