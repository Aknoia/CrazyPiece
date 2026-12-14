package com.aknoia.crazypiece.integration.voidcentury;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Void Century puts its guide and mission items in the inventory of players entering the world for
 * the first time. Its classes cannot be referred to, so the Void Century items a player has are
 * counted before every other login listener and the ones added meanwhile are taken away after them.
 * Registered by {@code CrazyPiece} only if Void Century is installed.
 */
public final class VoidCenturyStartingItems {
    /** Set after the first login has been checked. */
    private static final String CHECKED_TAG = CrazyPiece.MODID + "_vc_start_items_checked";
    private static final Map<UUID, Map<Item, Integer>> BEFORE = new HashMap<>();

    private VoidCenturyStartingItems() {}

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeLogin(PlayerEvent.PlayerLoggedInEvent event) {
        // Only the first login: later Void Century items come from somewhere else (other mods, datapacks)
        if (event.getEntity() instanceof ServerPlayer player && !persisted(player).getBoolean(CHECKED_TAG)) {
            BEFORE.put(player.getUUID(), count(player.getInventory()));
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Map<Item, Integer> before = BEFORE.remove(player.getUUID());
        if (before == null) return;
        CompoundTag persisted = persisted(player);
        persisted.putBoolean(CHECKED_TAG, true);
        player.getPersistentData().put(Player.PERSISTED_NBT_TAG, persisted);
        Map<Item, Integer> extra = count(player.getInventory());
        extra.replaceAll((item, now) -> now - before.getOrDefault(item, 0));
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            int surplus = extra.getOrDefault(stack.getItem(), 0);
            if (surplus <= 0) continue;
            int taken = Math.min(surplus, stack.getCount());
            stack.shrink(taken);
            extra.put(stack.getItem(), surplus - taken);
        }
    }

    /** The data kept across deaths, where the "first login done" mark is stored. */
    private static CompoundTag persisted(ServerPlayer player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** How many of each Void Century item the inventory holds. */
    private static Map<Item, Integer> count(Inventory inventory) {
        Map<Item, Integer> counts = new HashMap<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null && Mods.VOID_CENTURY.equals(id.getNamespace())) counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
        }
        return counts;
    }
}