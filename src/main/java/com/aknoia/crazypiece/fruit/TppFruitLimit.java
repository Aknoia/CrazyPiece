package com.aknoia.crazypiece.fruit;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.util.CapabilityNbt;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.event.level.ExplosionEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * One of each True Prime Piece fruit per world, which True Prime Piece does not have on its own.
 * Once a player eats a fruit, nobody else can eat a copy of it, and new copies dropped in the world
 * (fruit bags, mystery fruits, mob drops) disappear, until the eater loses it. Fruits thrown by a
 * player, dropped on a player's death or spilled by a broken container are kept. Only item ids and
 * NBT are used: register it only if TPP is loaded.
 */
public final class TppFruitLimit {
    private static final int CHECK_INTERVAL_TICKS = 100;
    /** Mark (entity data) of a fruit item that must not be removed when it joins the world. */
    private static final String KEEP_TAG = CrazyPiece.MODID + "_keep_fruit";
    /** The contents of a broken container appear within about a block of it. */
    private static final double CONTAINER_SPILL_DISTANCE_SQR = 2.25;

    private record BrokenContainer(ResourceKey<Level> dimension, BlockPos pos) {}

    /** Containers broken in the current tick (cleared at its end). */
    private static final Set<BrokenContainer> BROKEN_CONTAINERS = new HashSet<>();
    /** TPP fruit of each player at the start of eating a TPP fruit item. */
    private static final Map<UUID, String> FRUIT_BEFORE = new HashMap<>();

    private TppFruitLimit() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        if (e.getEntity() instanceof ServerPlayer player && isTakenByOther(player, e.getItemStack())) {
            e.setCanceled(true);
            e.setCancellationResult(InteractionResult.FAIL);
            player.displayClientMessage(Component.translatable("message.crazypiece.fruit.unique_taken"), true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onUseStart(LivingEntityUseItemEvent.Start e) {
        if (e.getEntity() instanceof ServerPlayer player && isTakenByOther(player, e.getItem())) {
            e.setCanceled(true);
        }
    }

    /** The TPP fruit the player had when they started eating a TPP fruit item ("" for none). */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rememberFruitBefore(LivingEntityUseItemEvent.Start e) {
        if (e.isCanceled() || !(e.getEntity() instanceof ServerPlayer player) || fruitId(e.getItem()) == null) return;
        String fruit = FruitExclusivityHandler.tppFruitName(CapabilityNbt.read(player));
        FRUIT_BEFORE.put(player.getUUID(), fruit == null ? "" : fruit);
    }

    /**
     * Fired after the item did its work: True Prime Piece has already given the fruit, if it did.
     * The fruit is claimed only if the player's TPP fruit changed: when TPP refuses it (the player
     * already has one), the item stays free.
     */
    @SubscribeEvent
    public static void onUseFinish(LivingEntityUseItemEvent.Finish e) {
        if (!(e.getEntity() instanceof ServerPlayer player)) return;
        String itemId = fruitId(e.getItem());
        String before = FRUIT_BEFORE.remove(player.getUUID());
        if (itemId == null) return;
        String fruit = FruitExclusivityHandler.tppFruitName(CapabilityNbt.read(player));
        if (fruit != null && !fruit.equals(before)) {
            FruitLimitData.get(player.server).putClaim(itemId, new FruitLimitData.Claim(player.getUUID(), fruit));
        }
    }

    @SubscribeEvent
    public static void onUseStop(LivingEntityUseItemEvent.Stop e) {
        FRUIT_BEFORE.remove(e.getEntity().getUUID());
    }

    /**
     * Copies that already existed are kept when they fall on the ground: the items a player drops on
     * death, and the contents of a container that breaks. They stay as they were before the rule (they
     * exist but cannot be eaten).
     */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerDrops(LivingDropsEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer)) return;
        for (ItemEntity item : e.getDrops()) {
            if (fruitId(item.getItem()) != null) item.getPersistentData().putBoolean(KEEP_TAG, true);
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent e) {
        if (e.getLevel() instanceof ServerLevel level) rememberContainer(level, e.getPos());
    }

    @SubscribeEvent
    public static void onExplosion(ExplosionEvent.Detonate e) {
        if (!(e.getLevel() instanceof ServerLevel level)) return;
        for (BlockPos pos : e.getAffectedBlocks()) rememberContainer(level, pos);
    }

    private static void rememberContainer(ServerLevel level, BlockPos pos) {
        if (level.getBlockEntity(pos) instanceof Container) {
            BROKEN_CONTAINERS.add(new BrokenContainer(level.dimension(), pos.immutable()));
        }
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent e) {
        if (e.phase == TickEvent.Phase.END) BROKEN_CONTAINERS.clear();
    }

    @SubscribeEvent
    public static void onItemSpawn(EntityJoinLevelEvent e) {
        if (e.loadedFromDisk() || e.getLevel().isClientSide() || !(e.getEntity() instanceof ItemEntity item)) return;
        if (item.getOwner() != null) return; // thrown by a player
        String itemId = fruitId(item.getItem());
        if (itemId == null) return;
        if (item.getPersistentData().getBoolean(KEEP_TAG)) {
            item.getPersistentData().remove(KEEP_TAG);
            return;
        }
        if (fromBrokenContainer(e.getLevel(), item)) return;
        MinecraftServer server = e.getLevel().getServer();
        if (server != null && FruitLimitData.get(server).claim(itemId) != null) {
            e.setCanceled(true);
        }
    }

    /** Whether the item appears in a container broken in this tick (its contents spill around it). */
    private static boolean fromBrokenContainer(Level level, ItemEntity item) {
        if (BROKEN_CONTAINERS.isEmpty()) return false;
        for (BrokenContainer broken : BROKEN_CONTAINERS) {
            if (broken.dimension() == level.dimension()
                    && broken.pos().getCenter().distanceToSqr(item.position()) <= CONTAINER_SPILL_DISTANCE_SQR) {
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent e) {
        if (e.phase == TickEvent.Phase.END && e.player instanceof ServerPlayer player
                && player.tickCount % CHECK_INTERVAL_TICKS == 0) {
            releaseLost(player);
        }
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        if (e.getEntity() instanceof ServerPlayer player) releaseLost(player);
    }

    /** Frees the fruits this player no longer has (lost on death, removed, replaced). */
    private static void releaseLost(ServerPlayer player) {
        FruitLimitData data = FruitLimitData.get(player.server);
        String current = null;
        boolean read = false;
        for (Map.Entry<String, FruitLimitData.Claim> claim : data.claims().entrySet()) {
            if (!claim.getValue().owner().equals(player.getUUID())) continue;
            if (!read) {
                current = FruitExclusivityHandler.tppFruitName(CapabilityNbt.read(player));
                read = true;
            }
            if (!claim.getValue().fruit().equals(current)) data.removeClaim(claim.getKey());
        }
    }

    private static boolean isTakenByOther(ServerPlayer player, ItemStack stack) {
        String itemId = fruitId(stack);
        if (itemId == null) return false;
        FruitLimitData.Claim claim = FruitLimitData.get(player.server).claim(itemId);
        return claim != null && !claim.owner().equals(player.getUUID());
    }

    /** The item id if the stack is a True Prime Piece fruit, else null. */
    @Nullable
    private static String fruitId(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null || !id.getNamespace().equals(Mods.TRUE_PRIME_PIECE)) return null;
        return FruitExclusivityHandler.isFruit(id) ? id.toString() : null;
    }
}