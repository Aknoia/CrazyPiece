package crazypiece.fruit.yuki;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import crazypiece.combat.Borrowed;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.registries.DeferredBlock;
import crazypiece.fruit.DevilFruit;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.property.Properties;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.VoxelShape;

/** La neve dura di Monet. Lei ci passa attraverso, capitolo 686; gli altri la devono rompere. */
public final class Snow extends Borrowed {
    private static final MapCodec<Snow> CODEC = simpleCodec(Snow::new);
    /** Gli igloo a dieci strati si scavano molto più piano dei muri. */
    private static final BooleanProperty PACKED = BooleanProperty.create("packed");
    private static final float PACKED_TIMES = 5;
    public static final DeferredBlock<Snow> BLOCK = BLOCKS.registerBlock("monet_snow", Snow::new, lent(MapColor.SNOW, SoundType.SNOW, 0.6f));

    private Snow(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(PACKED, false));
    }

    static boolean raise(LivingEntity caster, BlockPos pos, boolean packed, int ticks) {
        return raise(caster, pos, BLOCK.get().defaultBlockState().setValue(PACKED, packed), ticks);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return context instanceof EntityCollisionContext body && body.getEntity() instanceof Player player && DevilFruit.of(player) == DevilFruit.YUKI
                && DevilFruit.isActive(player) ? Shapes.empty() : super.getCollisionShape(state, level, pos, context);
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        float progress = super.getDestroyProgress(state, player, level, pos);
        return state.getValue(PACKED) ? progress / PACKED_TIMES : progress;
    }

    @Override
    protected MapCodec<Snow> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PACKED);
    }
}
