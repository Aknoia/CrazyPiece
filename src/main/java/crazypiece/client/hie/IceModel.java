package crazypiece.client.hie;

import crazypiece.CrazyPiece;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Il ghiaccio a terra. L'immagine copre otto blocchi per lato e ogni blocco ne mostra il suo pezzo, così le crepe passano
 * da un blocco all'altro e la griglia non si vede. Il modello json inquadra il primo pezzo.
 */
public final class IceModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<BlockPos> WHERE = new ModelProperty<>();
    private static final int ACROSS = 8;
    private static final int STRIDE = 8;
    private static final int U = 4;

    private IceModel(BakedModel whole) {
        super(whole);
    }

    public static void register(IEventBus modBus) {
        modBus.addListener((ModelEvent.ModifyBakingResult event) -> event.getModels().replaceAll((where, model) ->
                where.id().equals(CrazyPiece.id("melting_ice")) ? new IceModel(model) : model));
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return data.derive().with(WHERE, pos.immutable()).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType type) {
        List<BakedQuad> quads = super.getQuads(state, side, random, data, type);
        BlockPos pos = data.get(WHERE);
        return pos == null ? quads : quads.stream().map(quad -> piece(quad, pos)).toList();
    }

    private static BakedQuad piece(BakedQuad quad, BlockPos pos) {
        int right = switch (quad.getDirection()) {
            case UP, DOWN, SOUTH -> pos.getX();
            case NORTH -> -pos.getX();
            case WEST -> pos.getZ();
            case EAST -> -pos.getZ();
        };
        int down = switch (quad.getDirection()) {
            case UP -> pos.getZ();
            case DOWN -> -pos.getZ();
            default -> -pos.getY();
        };
        var image = quad.getSprite();
        float du = Math.floorMod(right, ACROSS) * (image.getU1() - image.getU0()) / ACROSS;
        float dv = Math.floorMod(down, ACROSS) * (image.getV1() - image.getV0()) / ACROSS;
        int[] corners = quad.getVertices().clone();
        for (int at = U; at < corners.length; at += STRIDE) {
            corners[at] = Float.floatToRawIntBits(Float.intBitsToFloat(corners[at]) + du);
            corners[at + 1] = Float.floatToRawIntBits(Float.intBitsToFloat(corners[at + 1]) + dv);
        }
        return new BakedQuad(corners, quad.getTintIndex(), quad.getDirection(), image, quad.isShade(), quad.hasAmbientOcclusion());
    }
}