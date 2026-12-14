package com.aknoia.crazypiece.registry;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.item.ArenaKeyItem;
import com.aknoia.crazypiece.integration.voidcentury.VoidCenturyIslands;
import com.aknoia.crazypiece.item.DimensionPassItem;
import com.aknoia.crazypiece.item.SkypieaPassItem;
import com.aknoia.crazypiece.island.MapIsland;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * Item registry of the mod. Creative tab entries are in {@link ModCreativeTabs}.
 */
public class ModItems {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CrazyPiece.MODID);

    public static final RegistryObject<Item> ARENA_KEY = ITEMS.register("arena_key",
            () -> new ArenaKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static final RegistryObject<Item> SKYPIEA_PASS = ITEMS.register("skypiea_pass",
            () -> new SkypieaPassItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE)));

    public static final RegistryObject<Item> DRESSROSA_PASS = ITEMS.register("dressrosa_pass",
            () -> islandPass("dressrosa_pass", VoidCenturyIslands.Island.DRESSROSA, null));

    public static final RegistryObject<Item> WHOLE_CAKE_PASS = ITEMS.register("whole_cake_pass",
            () -> islandPass("whole_cake_pass", VoidCenturyIslands.Island.WHOLE_CAKE, null));

    /** Elbaph: arrival on the tree, at the point chosen by federico (2026-12-13). */
    public static final RegistryObject<Item> ELBAPH_PASS = ITEMS.register("elbaph_pass",
            () -> islandPass("elbaph_pass", VoidCenturyIslands.Island.ELBAPH, new BlockPos(148, 333, 25)));

    /** Enies Lobby, taken from a downloaded world map: lands at the front gate. */
    public static final RegistryObject<Item> ENIES_LOBBY_PASS = ITEMS.register("enies_lobby_pass",
            () -> mapIslandPass("enies_lobby_pass", MapIsland.ENIES_LOBBY));

    /** Thriller Bark, taken from the same map: lands in front of the mansion. */
    public static final RegistryObject<Item> THRILLER_BARK_PASS = ITEMS.register("thriller_bark_pass",
            () -> mapIslandPass("thriller_bark_pass", MapIsland.THRILLER_BARK));

    /** Sabaody Archipelago, taken from the same map: lands at the map's teleporter. */
    public static final RegistryObject<Item> SABAODY_PASS = ITEMS.register("sabaody_pass",
            () -> mapIslandPass("sabaody_pass", MapIsland.SABAODY));

    /** Pass to one of the islands shipped with the mod ({@link MapIsland}): needs no other mod. */
    private static Item mapIslandPass(String name, MapIsland island) {
        return new DimensionPassItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), island.dimension, name,
                () -> island.arrival) {
            @Override
            protected BlockPos fixedArrival() {
                return island.arrival;
            }
        };
    }

    /**
     * Pass to one of the Void Century island dimensions: useless (empty sea) without Void Century. With
     * {@code arrival} null the player lands on the ground nearest the island's centre.
     */
    private static Item islandPass(String name, VoidCenturyIslands.Island island, BlockPos arrival) {
        return new DimensionPassItem(new Item.Properties().stacksTo(1).rarity(Rarity.RARE), island.dimension, name,
                () -> VoidCenturyIslands.centre(island)) {
            @Override
            protected boolean available(MinecraftServer server) {
                return VoidCenturyIslands.available();
            }

            @Override
            protected BlockPos fixedArrival() {
                return arrival;
            }
        };
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
