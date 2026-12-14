package com.aknoia.crazypiece.item;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * A reusable ticket to one dimension. Used anywhere else it takes the player there and remembers where they left
 * from; used in that dimension it brings them back. Messages use the keys {@code item.crazypiece.<name>.arrived},
 * {@code .left}, {@code .unavailable} and {@code .tooltip}.
 */
public class DimensionPassItem extends Item {
    private static final int COOLDOWN_TICKS = 100;
    /** How far (in chunks) to look for ground before falling back to a platform. */
    private static final int SEARCH_RADIUS_CHUNKS = 8;
    /** Height of the emergency platform when there is no ground near the arrival point. */
    private static final int PLATFORM_Y = 80;
    private static final int SLOW_FALLING_TICKS = 200;

    private final ResourceKey<Level> destination;
    private final String name;
    private final Supplier<BlockPos> arrivalCentre;
    private final Map<MinecraftServer, BlockPos> arrivalCache = new WeakHashMap<>();

    /**
     * @param name          item name, used for the message keys and the saved return point
     * @param arrivalCentre where to start looking for ground; asked again until an arrival point is found
     */
    public DimensionPassItem(Properties props, ResourceKey<Level> destination, String name,
                             Supplier<BlockPos> arrivalCentre) {
        super(props);
        this.destination = destination;
        this.name = name;
        this.arrivalCentre = arrivalCentre;
    }

    /** False when the trip cannot work (for example the mod that fills the dimension is missing). */
    /** An exact arrival point, used as it is instead of looking for ground; null to look for ground. */
    protected BlockPos fixedArrival() {
        return null;
    }

    protected boolean available(MinecraftServer server) {
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer sp)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }

        ServerLevel target = sp.server.getLevel(destination);
        if (target == null || !available(sp.server)) {
            sp.displayClientMessage(Component.translatable("item.crazypiece." + name + ".unavailable")
                    .withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        if (level.dimension() == destination) {
            goBack(sp);
            sp.displayClientMessage(Component.translatable("item.crazypiece." + name + ".left"), true);
        } else {
            saveReturnPoint(sp);
            BlockPos arrival = findArrival(target);
            sp.teleportTo(target, arrival.getX() + 0.5, arrival.getY(), arrival.getZ() + 0.5,
                    sp.getYRot(), sp.getXRot());
            // In case the arrival is not exactly on solid ground
            sp.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, SLOW_FALLING_TICKS, 0, false, false));
            sp.displayClientMessage(Component.translatable("item.crazypiece." + name + ".arrived"), true);
        }
        sp.getCooldowns().addCooldown(this, COOLDOWN_TICKS);
        return InteractionResultHolder.success(stack);
    }

    /**
     * First dry ground found walking out from the arrival centre chunk by chunk, or a small snow platform at the
     * centre. A found point is cached per server so the search runs once.
     */
    private BlockPos findArrival(ServerLevel level) {
        BlockPos fixed = fixedArrival();
        if (fixed != null) return fixed;
        BlockPos cached = arrivalCache.get(level.getServer());
        if (cached != null) {
            return cached;
        }
        BlockPos centre = arrivalCentre.get();
        int cx0 = centre.getX() >> 4;
        int cz0 = centre.getZ() >> 4;
        for (int r = 0; r <= SEARCH_RADIUS_CHUNKS; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue; // only the ring at distance r
                    }
                    BlockPos ground = findGround(level, level.getChunk(cx0 + dx, cz0 + dz));
                    if (ground != null) {
                        arrivalCache.put(level.getServer(), ground);
                        return ground;
                    }
                }
            }
        }
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                level.setBlockAndUpdate(new BlockPos(centre.getX() + dx, PLATFORM_Y - 1, centre.getZ() + dz),
                        Blocks.SNOW_BLOCK.defaultBlockState());
            }
        }
        return new BlockPos(centre.getX(), PLATFORM_Y, centre.getZ());
    }

    /** Highest dry ground column of the chunk closest to its centre, or null if the chunk has none. */
    private static BlockPos findGround(ServerLevel level, LevelChunk chunk) {
        int minY = level.getMinBuildHeight() + 1;
        BlockPos best = null;
        int bestDist = Integer.MAX_VALUE;
        for (int x = 0; x < 16; x++) {
            for (int z = 0; z < 16; z++) {
                int y = chunk.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) + 1;
                if (y <= minY) {
                    continue;
                }
                BlockPos pos = new BlockPos(chunk.getPos().getMinBlockX() + x, y, chunk.getPos().getMinBlockZ() + z);
                if (!chunk.getFluidState(pos.below()).isEmpty()) {
                    continue; // sea, not ground
                }
                int dist = (x - 8) * (x - 8) + (z - 8) * (z - 8);
                if (dist < bestDist) {
                    bestDist = dist;
                    best = pos;
                }
            }
        }
        return best;
    }

    private String returnPointTag() {
        return "crazypiece_" + name.replace("_pass", "") + "_return";
    }

    private void saveReturnPoint(ServerPlayer sp) {
        CompoundTag r = new CompoundTag();
        r.putString("dim", sp.level().dimension().location().toString());
        r.putDouble("x", sp.getX());
        r.putDouble("y", sp.getY());
        r.putDouble("z", sp.getZ());
        CompoundTag data = sp.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        persisted.put(returnPointTag(), r);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
    }

    /** Back to the saved point; without one (or if its dimension is gone) to the world spawn. */
    private void goBack(ServerPlayer sp) {
        CompoundTag data = sp.getPersistentData();
        CompoundTag persisted = data.getCompound(Player.PERSISTED_NBT_TAG);
        String tag = returnPointTag();
        CompoundTag r = persisted.contains(tag) ? persisted.getCompound(tag) : null;
        persisted.remove(tag);
        data.put(Player.PERSISTED_NBT_TAG, persisted);
        if (r != null) {
            ResourceLocation dim = ResourceLocation.tryParse(r.getString("dim"));
            ServerLevel back = dim == null ? null : sp.server.getLevel(ResourceKey.create(Registries.DIMENSION, dim));
            if (back != null && back.dimension() != destination) {
                sp.teleportTo(back, r.getDouble("x"), r.getDouble("y"), r.getDouble("z"), sp.getYRot(), sp.getXRot());
                return;
            }
        }
        ServerLevel overworld = sp.server.overworld();
        BlockPos spawn = overworld.getSharedSpawnPos();
        sp.teleportTo(overworld, spawn.getX() + 0.5, spawn.getY(), spawn.getZ() + 0.5, sp.getYRot(), sp.getXRot());
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.crazypiece." + name + ".tooltip").withStyle(ChatFormatting.GRAY));
    }
}
