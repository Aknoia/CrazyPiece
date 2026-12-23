package crazypiece.fruit.doru;

import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.core.BlockPos;
import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import crazypiece.combat.PerBody;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Il candelabro del Tokudai Candle Service, capitoli 121 e 126: la sua polvere fa statue di chi resta. Se cade, tutto torna liquido. */
final class Candelabra extends Zone {
    private static final int LASTS = 300;
    private static final int STATUE_AFTER = 80, PLAYER_STATUE_AFTER = 140;
    private static final int HIGH = 3;

    private final Map<LivingEntity, Integer> covered = PerBody.map();
    private final List<BlockPos> wax = new ArrayList<>();
    private final BlockPos foot;

    Candelabra(LivingEntity owner, BlockPos foot) {
        super(owner, Vec3.atBottomCenterOf(foot).add(0, 1.5, 0), 7, LASTS, DoruFx.CANDLE_DUST);
        this.foot = foot;
        for (int y = 0; y <= HIGH; y++) raise(foot.above(y));
        for (Direction way : Direction.Plane.HORIZONTAL) {
            raise(foot.above(HIGH - 1).relative(way));
            raise(foot.above(HIGH - 1).relative(way, 2));
            raise(foot.above(HIGH).relative(way, 2));
        }
    }

    private void raise(BlockPos pos) {
        if (Wax.raise(owner, pos, LASTS)) wax.add(pos);
    }

    /** Falso se non c'era posto nemmeno per il fusto. */
    boolean stands() {
        for (int y = 0; y < HIGH; y++) if (!level.getBlockState(foot.above(y)).is(Wax.BLOCK)) return false;
        return true;
    }

    void melt() {
        for (BlockPos pos : wax) if (level.getBlockState(pos).is(Wax.BLOCK)) level.removeBlock(pos, false);
        wax.clear();
    }

    @Override
    protected void pass(int age) {
        if (!stands() || age >= LASTS - 1) {
            melt();
            close();
            return;
        }
        // Chi esce torna pulito poco a poco.
        covered.replaceAll((body, much) -> contains(body) ? much : much - 2);
        covered.values().removeIf(much -> much <= 0);
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner || DevilFruit.of(body) == DevilFruit.DORU || body instanceof WaxDouble || body instanceof ArmorStand || Waxed.isWaxed(body)
                || body instanceof Player player && player.getAbilities().invulnerable) return;
        int limit = body instanceof Player ? PLAYER_STATUE_AFTER : STATUE_AFTER, much = covered.merge(body, 1, Integer::sum);
        if (much % 10 == 0) Blows.slow(body, 15, much * 4 / limit);
        if (much < limit) return;
        covered.remove(body);
        Waxed.cover(owner, body, 200);
    }
}
