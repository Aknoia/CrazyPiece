package crazypiece.fruit.toge;

import crazypiece.move.Aim;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import crazypiece.CrazyPiece;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.phys.Vec3;

/** Dove può arrivare un aculeo: passa un blocco di pietra, non due, e si impiglia nella stoffa. */
enum Thrust {
    REACHES, TOO_THICK, SNAGGED;

    private static final TagKey<Block> CLOTH = TagKey.create(Registries.BLOCK, CrazyPiece.id("cloth"));
    private static final int THICKNESS = 1;
    private static final double STEP = 0.1;

    static Thrust between(Level level, Vec3 from, Vec3 to) {
        int solid = 0;
        BlockPos last = null;
        double length = from.distanceTo(to);
        for (double gone = 0; gone <= length; gone += STEP) {
            Vec3 point = from.lerp(to, length == 0 ? 0 : gone / length);
            BlockPos pos = BlockPos.containing(point);
            if (pos.equals(last)) continue;
            BlockState block = level.getBlockState(pos);
            if (block.is(CLOTH)) return SNAGGED;
            var shape = block.getCollisionShape(level, pos);
            // Una lastra o uno steccato conta solo se l'aculeo ci passa davvero attraverso.
            if (shape.isEmpty() || shape.toAabbs().stream().noneMatch(box -> box.move(pos).contains(point))) continue;
            last = pos;
            if (++solid > THICKNESS) return TOO_THICK;
        }
        return REACHES;
    }

    /** Il primo blocco pieno lungo la linea, dove si vede il foro. */
    static @Nullable Vec3 hole(LivingEntity caster, double reach) {
        Vec3 eye = caster.getEyePosition(), end = Aim.end(caster, eye, reach);
        return end.distanceTo(eye) < reach - 0.01 ? end : null;
    }
}
