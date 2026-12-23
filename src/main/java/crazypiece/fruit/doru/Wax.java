package crazypiece.fruit.doru;

import net.minecraft.core.BlockPos;
import crazypiece.combat.Borrowed;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.common.property.Properties;
import net.minecraft.world.level.block.SoundType;

/** La cera indurita di Galdino, dura come l'acciaio: le esplosioni non la rompono, il fuoco sì. */
public final class Wax extends Borrowed {
    private static final MapCodec<Wax> CODEC = simpleCodec(Wax::new);
    public static final DeferredBlock<Wax> BLOCK = BLOCKS.registerBlock("galdino_wax", Wax::new,
            lent(MapColor.TERRACOTTA_WHITE, SoundType.STONE, 5).explosionResistance(1200));

    private Wax(Properties properties) {
        super(properties);
    }

    static boolean raise(LivingEntity caster, BlockPos pos, int ticks) {
        return raise(caster, pos, BLOCK.get().defaultBlockState(), ticks);
    }

    @Override
    protected MapCodec<Wax> codec() {
        return CODEC;
    }
}
