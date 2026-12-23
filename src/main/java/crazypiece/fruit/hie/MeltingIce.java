package crazypiece.fruit.hie;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import crazypiece.combat.Borrowed;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import crazypiece.combat.Hits;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.property.Properties;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.OptionalInt;

/**
 * Il ghiaccio di Kuzan. Prende il posto solo di aria e acqua ferma, ricorda quale delle due c'era e la rimette quando si
 * scioglie. Il tempo lo tiene il suo tick programmato, che Minecraft salva con il mondo: un crash non lascia ghiaccio eterno.
 */
public final class MeltingIce extends Borrowed {
    enum Kind implements StringRepresentable {
        /** Acqua gelata: torna acqua. */
        SEA("sea"),
        /** Uno strato sottile sul suolo. */
        FROST("frost"),
        /** Un blocco nato nell'aria. */
        SOLID("solid");

        private final String name;

        Kind(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }

    private static final MapCodec<MeltingIce> CODEC = simpleCodec(MeltingIce::new);
    private static final EnumProperty<Kind> KIND = EnumProperty.create("kind", Kind.class);
    private static final VoxelShape THIN = Block.box(0, 0, 0, 16, 1, 16);
    /** Quanto si cerca il terreno sopra e sotto i piedi. */
    private static final int ABOVE = 3;
    private static final int BELOW = 5;
    private static final int WAITS_FOR_FEET = 40;

    public static final DeferredBlock<MeltingIce> BLOCK = BLOCKS.registerBlock("melting_ice", MeltingIce::new,
            lent(MapColor.ICE, SoundType.GLASS, 0.5f).friction(0.98f));

    private MeltingIce(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(KIND, Kind.SOLID));
    }

    /**
     * Gela la superficie di una colonna: l'acqua diventa ghiaccio, il suolo si copre di brina.
     *
     * @param feet  altezza da cui cercare
     * @param ticks dopo quanto si scioglie
     * @return l'altezza a cui si cammina; vuoto se lì non c'è una superficie da gelare
     */
    static OptionalInt cover(LivingEntity caster, int x, int feet, int z, int ticks) {
        ServerLevel level = Hits.level(caster);
        boolean open = false;
        var pos = new BlockPos.MutableBlockPos();
        for (int y = feet + ABOVE; y >= feet - BELOW; y--) {
            BlockState state = level.getBlockState(pos.set(x, y, z));
            if (isKind(state, Kind.FROST)) return OptionalInt.of(y);
            if (state.getFluidState().isEmpty() && state.getCollisionShape(level, pos).isEmpty()) {
                open = true;
                continue;
            }
            if (!open) continue;
            if (state.is(Blocks.WATER)) return place(caster, pos, Kind.SEA, ticks) ? OptionalInt.of(y + 1) : OptionalInt.empty();
            if (!state.isFaceSturdy(level, pos, Direction.UP)) return OptionalInt.empty();
            if (!state.is(BLOCK)) place(caster, pos.above(), Kind.FROST, ticks);
            return OptionalInt.of(y + 1);
        }
        return OptionalInt.empty();
    }

    /** @return falso se lì c'è altro, o se chi lancia non può costruire in quel punto */
    static boolean place(LivingEntity caster, BlockPos at, Kind kind, int ticks) {
        ServerLevel level = Hits.level(caster);
        BlockPos pos = at.immutable();
        BlockState before = level.getBlockState(pos);
        boolean free = kind == Kind.SEA ? before.is(Blocks.WATER) && before.getFluidState().isSource()
                : before.isAir() || kind == Kind.SOLID && isKind(before, Kind.FROST);
        if (!free || caster instanceof Player player && !level.mayInteract(player, pos)) return false;
        BlockState ice = BLOCK.get().defaultBlockState().setValue(KIND, kind);
        if (kind == Kind.SOLID && !level.isUnobstructed(ice, pos, CollisionContext.empty())) return false;
        lend(level, pos, ice, ticks);
        return true;
    }

    static boolean isKind(BlockState state, Kind kind) {
        return state.is(BLOCK) && state.getValue(KIND) == kind;
    }

    @Override
    protected BlockState leftBehind(BlockState ice, Level level) {
        return ice.getValue(KIND) == Kind.SEA && !level.dimensionType().ultraWarm()
                ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState();
    }

    /** Non si scioglie sotto i piedi di chi ci sta sopra. */
    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(KIND) == Kind.SEA && !level.getEntitiesOfClass(LivingEntity.class, new AABB(pos.above()).deflate(0.05)).isEmpty()) {
            level.scheduleTick(pos, this, WAITS_FOR_FEET);
        } else {
            melt(level, pos, state);
        }
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return state.getValue(KIND) == Kind.FROST;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(KIND) == Kind.FROST ? THIN : super.getShape(state, level, pos, context);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        return neighbor.is(this) && (neighbor.getValue(KIND) != Kind.FROST || state.getValue(KIND) == Kind.FROST);
    }

    @Override
    protected MapCodec<MeltingIce> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(KIND);
    }
}
