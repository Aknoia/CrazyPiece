package com.aknoia.crazypiece.integration.voidcentury;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Takes away the race selection item that Void Century gives on the first login: its screen is
 * closed anyway ({@code VoidCenturyRaceScreenBlocker}), the race is chosen in our selection.
 * <p>
 * Void Century hides the item's id, so it is recognised by what happens during the login: before
 * Void Century's handler we note the player's persisted keys and Void Century items; after it, if
 * a new persisted key about the race item appeared, the Void Century items added meanwhile are the
 * gift and are removed. Without Mine Mine no Mi our selection is missing, so the item stays.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class VoidCenturyRaceItemRemover {
    /** Part of the persisted key Void Century sets when it gives the item ({@code voidcentury_race_item_given}). */
    private static final String GIVEN_KEY_PART = "race_item";

    private record Snapshot(Set<String> keys, Map<Item, Integer> items) {}

    private static final Map<UUID, Snapshot> BEFORE = new HashMap<>();

    private VoidCenturyRaceItemRemover() {}

    private static boolean active() {
        return Mods.isLoaded(Mods.VOID_CENTURY) && MineMineNoMiBridge.isLoaded();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!active() || !(event.getEntity() instanceof ServerPlayer player)) return;
        BEFORE.put(player.getUUID(), new Snapshot(new HashSet<>(persisted(player).getAllKeys()), voidCenturyItems(player)));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        Snapshot before = BEFORE.remove(player.getUUID());
        if (before == null || !active()) return;

        boolean given = persisted(player).getAllKeys().stream()
                .anyMatch(key -> !before.keys().contains(key) && key.contains(GIVEN_KEY_PART));
        if (!given) return;

        Map<Item, Integer> added = voidCenturyItems(player);
        added.replaceAll((item, count) -> count - before.items().getOrDefault(item, 0));
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            Item item = stack.getItem();
            int extra = added.getOrDefault(item, 0);
            if (stack.isEmpty() || extra <= 0) continue;
            int taken = Math.min(extra, stack.getCount());
            stack.shrink(taken);
            added.put(item, extra - taken);
        }
        inventory.setChanged();
    }

    private static net.minecraft.nbt.CompoundTag persisted(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** Count of each Void Century item in the player's inventory. */
    private static Map<Item, Integer> voidCenturyItems(Player player) {
        Map<Item, Integer> counts = new HashMap<>();
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) continue;
            ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (id != null && Mods.VOID_CENTURY.equals(id.getNamespace())) counts.merge(stack.getItem(), stack.getCount(), Integer::sum);
        }
        return counts;
    }
}
