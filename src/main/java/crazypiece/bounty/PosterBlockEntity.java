package crazypiece.bounty;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Tiene ciò che è stampato. Vuoto solo se il blocco è stato messo con un comando. */
public final class PosterBlockEntity extends BlockEntity {
    private @Nullable Poster poster;

    PosterBlockEntity(BlockPos pos, BlockState state) {
        super(Poster.ENTITY.get(), pos, state);
    }

    public @Nullable Poster poster() {
        return poster;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (poster != null) tag.put("poster", Poster.CODEC.encodeStart(NbtOps.INSTANCE, poster).getOrThrow());
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        poster = Poster.CODEC.parse(NbtOps.INSTANCE, tag.get("poster")).result().orElse(null);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("poster");
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        poster = input.get(Poster.COMPONENT);
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder components) {
        super.collectImplicitComponents(components);
        components.set(Poster.COMPONENT, poster);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
