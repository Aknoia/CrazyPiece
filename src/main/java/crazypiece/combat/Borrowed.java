package crazypiece.combat;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.phys.shapes.CollisionContext;
import crazypiece.CrazyPiece;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.property.Properties;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.Vec3;

import java.util.function.Consumer;

/**
 * Un blocco che una mossa mette solo per un po'. Prende il posto di ciò che è vuoto e quando finisce lo rimette com'era. Il tempo lo tiene
 * il suo tick programmato, che Minecraft salva con il mondo: un crash non lascia muri eterni.
 */
public abstract class Borrowed extends Block implements Heat.Melts {
    protected static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(CrazyPiece.ID);

    protected Borrowed(Properties properties) {
        super(properties);
    }

    /** @param known i blocchi del mod: nominarli qui basta a farli nascere prima della registrazione */
    public static void register(IEventBus modBus, DeferredBlock<?>... known) {
        BLOCKS.register(modBus);
    }

    /** Non lascia oggetti, non soffoca e non fa nascere mob. */
    protected static BlockBehaviour.Properties lent(MapColor color, SoundType sound, float strength) {
        return BlockBehaviour.Properties.of().mapColor(color).strength(strength).sound(sound)
                .noOcclusion().noLootTable().pushReaction(PushReaction.BLOCK)
                .isValidSpawn((state, level, pos, type) -> false).isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false).isViewBlocking((state, level, pos) -> false);
    }

    /** Nell'aria, dove chi lancia può costruire e nessuno sta in mezzo. */
    protected static boolean raise(LivingEntity caster, BlockPos at, BlockState state, int ticks) {
        ServerLevel level = Hits.level(caster);
        BlockPos pos = at.immutable();
        if (!level.getBlockState(pos).isAir() || caster instanceof Player player && !level.mayInteract(player, pos)
                || !level.isUnobstructed(state, pos, CollisionContext.empty())) return false;
        lend(level, pos, state, ticks);
        return true;
    }

    /** I vicini non si avvisano: gelare un lago farebbe scorrere e ricalcolare tutta l'acqua intorno. */
    protected static void lend(ServerLevel level, BlockPos pos, BlockState state, int ticks) {
        level.setBlock(pos, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        level.scheduleTick(pos, state.getBlock(), ticks + level.random.nextInt(ticks / 3 + 1));
    }

    /** Il punto a terra sotto {@code at}, se è vicino. */
    public static BlockPos ground(LivingEntity caster, BlockPos at) {
        BlockPos pos = at;
        for (int down = 0; down < 6 && caster.level().getBlockState(pos.below()).getCollisionShape(caster.level(), pos.below()).isEmpty(); down++) pos = pos.below();
        return pos;
    }

    /**
     * Un muro di traverso allo sguardo, che sale una fila per volta.
     *
     * @param place mette un blocco solo
     * @return il piede del muro, al centro
     */
    public static BlockPos wall(LivingEntity caster, Vec3 at, int half, int high, int ticksPerRow, Consumer<BlockPos> place) {
        Vec3 look = Blows.ahead(caster), side = new Vec3(-look.z, 0, look.x);
        BlockPos base = ground(caster, BlockPos.containing(at));
        Ongoing.start(age -> {
            if (!caster.isAlive()) return true;
            if (age % ticksPerRow != 0) return false;
            int row = age / ticksPerRow;
            for (double across = -half; across <= half; across += 0.5) {
                place.accept(BlockPos.containing(Vec3.atBottomCenterOf(base.above(row)).add(side.scale(across))));
            }
            return row >= high - 1;
        });
        return base;
    }

    /** Che cosa c'era prima. */
    protected BlockState leftBehind(BlockState state, Level level) {
        return Blocks.AIR.defaultBlockState();
    }

    @Override
    public void melt(ServerLevel level, BlockPos pos, BlockState state) {
        level.setBlockAndUpdate(pos, leftBehind(state, level));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        melt(level, pos, state);
    }

    /** Un tick già programmato resterebbe lì e finirebbe in anticipo il blocco rifatto nello stesso posto. */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moved) {
        super.onRemove(state, level, pos, next, moved);
        if (!next.is(this) && level instanceof ServerLevel server) server.getBlockTicks().clearArea(new BoundingBox(pos));
    }

    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        return level.setBlock(pos, leftBehind(state, level), Block.UPDATE_ALL_IMMEDIATE);
    }

    @Override
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        level.setBlock(pos, leftBehind(state, level), Block.UPDATE_ALL);
        wasExploded(level, pos, explosion);
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        return neighbor.is(this);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return ItemStack.EMPTY;
    }
}
