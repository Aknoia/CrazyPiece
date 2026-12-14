package com.aknoia.crazypiece.island;

import java.util.List;
import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

/**
 * Islands taken from a downloaded One Piece world map and shipped as region files (see {@link MapIslandInstaller}),
 * each in its own sea dimension of Crazy Piece with the island around 0,0. The chunks keep the map's old format
 * (1.15/1.16): Minecraft upgrades them when they are first loaded, and every chunk outside the shipped area is
 * generated as flat sea at the same level as the map's (water up to y 50).
 */
public enum MapIsland {
    /**
     * Enies Lobby of "One Piece World Project" by The_Varian: chunks 952..1041 x 264..306 of the map, moved by
     * -982 / -285 chunks so that the middle of the waterfall hole is on 0,0. Arrival where the map's own teleporter
     * lands (the front gate).
     */
    ENIES_LOBBY("enies_lobby", new BlockPos(-367, 56, 0),
            new AABB(-480, 0, -336, 960, 256, 352), 255, true, null,
            List.of(
                    // Marines all over the island
                    new SpawnRule(mp("marine"), 12, 3, 48, null),
                    // CP9 in the Tower of Justice: one of each in the whole tower island
                    new SpawnRule(mp("lucci_cp_9"), 1, 1, 64, towerOfJustice()),
                    new SpawnRule(mp("kaku_cp_9"), 1, 1, 64, towerOfJustice()),
                    new SpawnRule(mp("jabra_cp_9"), 1, 1, 64, towerOfJustice()),
                    new SpawnRule(mp("kalifa_cp_9"), 1, 1, 64, towerOfJustice()),
                    new SpawnRule(mp("blueno_cp_9"), 1, 1, 64, towerOfJustice()))),

    /**
     * Thriller Bark of the same map: chunks 1037..1105 x 68..127, moved by -1070 / -97 chunks. Arrival next to the
     * map's teleporter, in front of the mansion. Only pirates and Thriller Bark characters live there.
     */
    THRILLER_BARK("thriller_bark", new BlockPos(-4, 87, -8),
            new AABB(-528, 0, -464, 576, 256, 496), 190, false,
            List.of(
                    // Generic pirates of each mod
                    Mods.MINE_MINE_NO_MI + ":pirate_*", Mods.MINE_PIECE + ":pirate", Mods.MINE_PIECE + ":corps_pirates",
                    Mods.TRUE_PRIME_PIECE + ":pirate*",
                    // Thriller Bark characters that exist in the mods (Absalom, Hogback and Cindry do not)
                    Mods.MINE_PIECE + ":gecko_moria", Mods.MINE_PIECE + ":perona", Mods.TRUE_PRIME_PIECE + ":perona",
                    Mods.MINE_PIECE + ":oars", Mods.MINE_PIECE + ":ryuma", Mods.MINE_PIECE + ":kumacy",
                    Mods.MINE_PIECE + ":brook", Mods.MINE_PIECE + ":kuma",
                    // Moria's zombies
                    "minecraft:zombie"),
            List.of(
                    new SpawnRule(new ResourceLocation(Mods.MINE_MINE_NO_MI, "pirate_grunt"), 6, 2, 48, null),
                    new SpawnRule(new ResourceLocation(Mods.MINE_MINE_NO_MI, "pirate_brute"), 2, 1, 48, null),
                    new SpawnRule(mp("pirate"), 6, 2, 48, null),
                    new SpawnRule(new ResourceLocation(Mods.TRUE_PRIME_PIECE, "pirate"), 4, 2, 48, null),
                    new SpawnRule(new ResourceLocation("minecraft", "zombie"), 8, 3, 48, null),
                    // One of each character on the whole island
                    new SpawnRule(mp("gecko_moria"), 1, 1, 64, thrillerBark()),
                    new SpawnRule(new ResourceLocation(Mods.TRUE_PRIME_PIECE, "perona"), 1, 1, 64, thrillerBark()),
                    new SpawnRule(mp("oars"), 1, 1, 64, thrillerBark()),
                    new SpawnRule(mp("ryuma"), 1, 1, 64, thrillerBark()),
                    new SpawnRule(mp("kumacy"), 1, 1, 64, thrillerBark()),
                    new SpawnRule(mp("brook"), 1, 1, 64, thrillerBark()))),

    /**
     * Sabaody Archipelago of the same map: chunks 1398..1474 x 41..111 (with Exocet's small island to the west),
     * moved by -1436 / -76 chunks. Part of these chunks were saved by 1.20 and keep only their sections 0-15. Arrival
     * next to the map's teleporter. Pirates, Marines and the characters of the Sabaody arc.
     */
    SABAODY("sabaody", new BlockPos(90, 59, 24),
            new AABB(-608, 0, -560, 624, 256, 576), 100, false,
            List.of(
                    // Generic pirates and Marines of each mod
                    Mods.MINE_MINE_NO_MI + ":pirate_*", Mods.MINE_PIECE + ":pirate", Mods.MINE_PIECE + ":corps_pirates",
                    Mods.TRUE_PRIME_PIECE + ":pirate*",
                    Mods.MINE_MINE_NO_MI + ":marine_*", Mods.MINE_PIECE + ":marine", Mods.MINE_PIECE + ":corps_marine",
                    Mods.TRUE_PRIME_PIECE + ":marine*",
                    // World Government
                    Mods.MINE_MINE_NO_MI + ":celestial_dragon", Mods.MINE_PIECE + ":charlos",
                    Mods.MINE_MINE_NO_MI + ":pacifista", Mods.MINE_PIECE + ":pacifista",
                    Mods.MINE_PIECE + ":kizaru", Mods.TRUE_PRIME_PIECE + ":kizaru", Mods.MINE_PIECE + ":sentomaru",
                    Mods.MINE_PIECE + ":kuma",
                    // Rayleigh, Hatchan and the Supernovas that exist in the mods
                    Mods.MINE_PIECE + ":silvers_rayleigh_old", Mods.MINE_PIECE + ":hatchan", Mods.TRUE_PRIME_PIECE + ":hatchan",
                    Mods.MINE_PIECE + ":luffy_1", Mods.TRUE_PRIME_PIECE + ":monkey_d_luffy",
                    Mods.MINE_PIECE + ":zoro_1", Mods.TRUE_PRIME_PIECE + ":roronoa_zoro",
                    Mods.MINE_PIECE + ":trafalgar_d_water_law_grand_line", Mods.MINE_PIECE + ":killer",
                    Mods.MINE_PIECE + ":scratchmen_apoo", Mods.MINE_PIECE + ":x_drake", Mods.MINE_PIECE + ":urouge_san"),
            List.of(
                    new SpawnRule(new ResourceLocation(Mods.MINE_MINE_NO_MI, "pirate_grunt"), 5, 2, 48, null),
                    new SpawnRule(mp("pirate"), 5, 2, 48, null),
                    new SpawnRule(new ResourceLocation(Mods.MINE_MINE_NO_MI, "marine_grunt"), 5, 2, 48, null),
                    new SpawnRule(mp("marine"), 5, 2, 48, null),
                    new SpawnRule(new ResourceLocation(Mods.MINE_MINE_NO_MI, "celestial_dragon"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("pacifista"), 2, 1, 64, sabaody()),
                    // One of each character on the whole archipelago
                    new SpawnRule(mp("charlos"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("kizaru"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("sentomaru"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("kuma"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("silvers_rayleigh_old"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("hatchan"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("luffy_1"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("zoro_1"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("trafalgar_d_water_law_grand_line"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("killer"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("scratchmen_apoo"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("x_drake"), 1, 1, 64, sabaody()),
                    new SpawnRule(mp("urouge_san"), 1, 1, 64, sabaody())));

    /**
     * Named characters per island: at most one of each lives in the dimension at a time, whichever mod it comes from
     * (see {@link MapIslandCharacters}). Name of the character, then the mob ids or id prefixes that are that character.
     */
    private static final Map<MapIsland, Map<String, List<String>>> CHARACTERS = Map.of(
            THRILLER_BARK, Map.ofEntries(
                    Map.entry("gecko_moria", List.of(Mods.MINE_PIECE + ":gecko_moria")),
                    Map.entry("perona", List.of(Mods.MINE_PIECE + ":perona", Mods.TRUE_PRIME_PIECE + ":perona")),
                    Map.entry("oars", List.of(Mods.MINE_PIECE + ":oars")),
                    Map.entry("ryuma", List.of(Mods.MINE_PIECE + ":ryuma")),
                    Map.entry("kumacy", List.of(Mods.MINE_PIECE + ":kumacy")),
                    Map.entry("brook", List.of(Mods.MINE_PIECE + ":brook")),
                    Map.entry("kuma", List.of(Mods.MINE_PIECE + ":kuma"))),
            SABAODY, Map.ofEntries(
                    Map.entry("celestial_dragon", List.of(Mods.MINE_MINE_NO_MI + ":celestial_dragon")),
                    Map.entry("charlos", List.of(Mods.MINE_PIECE + ":charlos")),
                    Map.entry("kizaru", List.of(Mods.MINE_PIECE + ":kizaru", Mods.TRUE_PRIME_PIECE + ":kizaru")),
                    Map.entry("sentomaru", List.of(Mods.MINE_PIECE + ":sentomaru")),
                    Map.entry("kuma", List.of(Mods.MINE_PIECE + ":kuma")),
                    Map.entry("rayleigh", List.of(Mods.MINE_PIECE + ":silvers_rayleigh*")),
                    Map.entry("hatchan", List.of(Mods.MINE_PIECE + ":hatchan", Mods.TRUE_PRIME_PIECE + ":hatchan")),
                    Map.entry("luffy", List.of(Mods.MINE_PIECE + ":luffy_*", Mods.TRUE_PRIME_PIECE + ":monkey_d_luffy*")),
                    Map.entry("zoro", List.of(Mods.MINE_PIECE + ":zoro_*", Mods.TRUE_PRIME_PIECE + ":roronoa_zoro")),
                    Map.entry("law", List.of(Mods.MINE_PIECE + ":trafalgar_d_water_law_*")),
                    Map.entry("killer", List.of(Mods.MINE_PIECE + ":killer")),
                    Map.entry("apoo", List.of(Mods.MINE_PIECE + ":scratchmen_apoo")),
                    Map.entry("drake", List.of(Mods.MINE_PIECE + ":x_drake")),
                    Map.entry("urouge", List.of(Mods.MINE_PIECE + ":urouge_san"))));

    public final String id;
    public final ResourceKey<Level> dimension;
    /** Where the island's pass lands (feet position). */
    public final BlockPos arrival;
    /** The shipped area: island spawns work inside it. */
    public final AABB area;
    /** Mobs are placed below this height: Thriller Bark has a ceiling of fog (wool and glass) at y 198-200. */
    public final int spawnMaxY;
    /** True on government islands: Mine Mine no Mi's pirates and bandits never appear in the dimension. */
    public final boolean noOutlaws;
    /**
     * When not null, the only mobs that may appear in the dimension: ids ({@code mod:name}) or id prefixes
     * ({@code mod:name*}). Mobs loaded from the save and mobs with an owner (summons, pets) are always allowed.
     */
    public final List<String> onlyMobs;
    public final List<SpawnRule> spawns;

    MapIsland(String id, BlockPos arrival, AABB area, int spawnMaxY, boolean noOutlaws, List<String> onlyMobs,
              List<SpawnRule> spawns) {
        this.id = id;
        this.dimension = ResourceKey.create(Registries.DIMENSION, new ResourceLocation(CrazyPiece.MODID, id));
        this.arrival = arrival;
        this.area = area;
        this.spawnMaxY = spawnMaxY;
        this.noOutlaws = noOutlaws;
        this.onlyMobs = onlyMobs;
        this.spawns = spawns;
    }

    public static MapIsland byDimension(ResourceKey<Level> dimension) {
        for (MapIsland island : values()) {
            if (island.dimension == dimension) return island;
        }
        return null;
    }

    /** True if {@link #onlyMobs} lets this mob type in (always true without a list). */
    public boolean allows(ResourceLocation type) {
        if (onlyMobs == null) return true;
        String id = type.toString();
        for (String pattern : onlyMobs) {
            if (matches(pattern, id)) return true;
        }
        return false;
    }

    /** The named character this mob type is on this island (one at a time), or null for common mobs. */
    public String characterOf(ResourceLocation type) {
        String id = type.toString();
        for (Map.Entry<String, List<String>> character : CHARACTERS.getOrDefault(this, Map.of()).entrySet()) {
            for (String pattern : character.getValue()) {
                if (matches(pattern, id)) return character.getKey();
            }
        }
        return null;
    }

    private static boolean matches(String pattern, String id) {
        return pattern.endsWith("*") ? id.startsWith(pattern.substring(0, pattern.length() - 1)) : id.equals(pattern);
    }

    private static ResourceLocation mp(String name) {
        return new ResourceLocation(Mods.MINE_PIECE, name);
    }

    private static AABB towerOfJustice() {
        return new AABB(290, 0, -105, 495, 256, 130);
    }

    private static AABB sabaody() {
        return new AABB(-608, 0, -560, 624, 256, 576);
    }

    private static AABB thrillerBark() {
        return new AABB(-528, 0, -464, 576, 256, 496);
    }

    /**
     * Keeps up to {@code max} mobs of {@code type} around the player (within {@code radius}), adding at most
     * {@code perRound} each time. With a {@code zone} the mobs are counted and placed only inside it. Types of
     * missing mods are skipped.
     */
    public record SpawnRule(ResourceLocation type, int max, int perRound, int radius, AABB zone) {
    }
}
