package crazypiece.fruit.suna;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import crazypiece.combat.Blows;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.Vec3;
import crazypiece.combat.Zone;

/** Terreno seccato da Ground Death, capitolo 201. È un disegno sul suolo: nessun blocco cambia, quindi non può rovinare un mondo. */
final class Barren extends Zone {
    private static final TagKey<Block> SAND = BlockTags.SAND;

    private final boolean cracksOnly;

    Barren(LivingEntity owner, Vec3 ground, double radius, boolean cracksOnly) {
        super(owner, ground.add(0, 0.04, 0), radius, cracksOnly ? 160 : 400, cracksOnly ? SunaFx.CRACKED : SunaFx.BARREN);
        this.cracksOnly = cracksOnly;
    }

    /** Vero dove si possono aprire le sabbie mobili. */
    static boolean isSandy(ServerLevel level, BlockPos ground) {
        if (level.getBlockState(ground.below()).is(SAND)) return true;
        Vec3 at = Vec3.atBottomCenterOf(ground);
        return touching(Barren.class, level, AABB.ofSize(at, 0.5, 1, 0.5)).stream().anyMatch(zone -> !zone.cracksOnly && zone.isOver(at));
    }

    private boolean isOver(Vec3 at) {
        double x = at.x - center.x, z = at.z - center.z;
        return x * x + z * z <= radius * radius && Math.abs(at.y - center.y) < 1.6;
    }

    @Override
    protected boolean contains(LivingEntity body) {
        return isOver(body.position());
    }

    @Override
    protected void touch(LivingEntity body, int age) {
        if (body == owner || DevilFruit.of(body) == DevilFruit.SUNA || age % 10 != 0) return;
        if (cracksOnly) Blows.slow(body, 15, 1);
        else Thirst.dry(owner, body, 5);
    }
}
