package com.aknoia.crazypiece.stats.haki;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import org.slf4j.Logger;

import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.util.CapabilityNbt;
import com.mojang.logging.LogUtils;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Tells whether a player has a given Haki, reading it from the integrated mods: MinePiece
 * (attribute per Haki type) and HakMinePiece (boolean flag in its player variables, read from
 * the player's saved NBT, without referencing any HakMinePiece class). If neither mod is
 * installed the Haki is simply absent.
 */
public class HakiHelper {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String HAK_CAP = Mods.HAK_MINE_PIECE + ":player_variables";

    /** How long (in ticks) the HakMinePiece variables read from NBT are reused. */
    private static final long CACHE_TTL_TICKS = 20;

    // MinePiece: attribute per Haki type
    private static final Map<HakiType, String> MINEPIECE_ATTR = new EnumMap<>(HakiType.class);

    // HakMinePiece: boolean key in player_variables per Haki type
    private static final Map<HakiType, String> HAK_FLAG = new EnumMap<>(HakiType.class);

    static {
        MINEPIECE_ATTR.put(HakiType.ARMAMENT, "minepiece:armament_haki_level");
        MINEPIECE_ATTR.put(HakiType.OBSERVATION, "minepiece:observation_haki_level");

        // The key exists in HakMinePiece's player variables (seen in a test save, next to
        // logic_armament_haki and armament_haki_num); TODO: confirm that "true" means "has armament Haki"
        HAK_FLAG.put(HakiType.ARMAMENT, "logic_armament_haki2");
    }

    private static final Set<HakiType> WARNED = EnumSet.noneOf(HakiType.class);

    /** HakMinePiece variables read at {@code readAt} (game time). */
    private record CachedVars(CompoundTag vars, long readAt) {}

    /**
     * Cache of the HakMinePiece variables, one entry per player object. Client and integrated
     * server have different player objects, so they never share an entry; weak keys drop the
     * entries of players that are gone. Synchronized because both threads use the map.
     */
    private static final Map<Player, CachedVars> HAK_CACHE = Collections.synchronizedMap(new WeakHashMap<>());

    private static CompoundTag hakVars(Player player) {
        long now = player.level().getGameTime();
        CachedVars cached = HAK_CACHE.get(player);
        if (cached != null && Math.abs(now - cached.readAt()) < CACHE_TTL_TICKS) {
            return cached.vars();
        }
        CompoundTag vars = CapabilityNbt.read(player, HAK_CAP);
        HAK_CACHE.put(player, new CachedVars(vars, now));
        return vars;
    }

    private static double minePieceLevel(Player player, HakiType type) {
        String id = MINEPIECE_ATTR.get(type);
        if (id == null) return 0.0;
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Attribute attr = rl == null ? null : ForgeRegistries.ATTRIBUTES.getValue(rl);
        if (attr == null) return 0.0;
        AttributeInstance inst = player.getAttribute(attr);
        return inst == null ? 0.0 : inst.getValue();
    }

    private static boolean hakMinePieceHas(Player player, HakiType type) {
        String key = HAK_FLAG.get(type);
        return key != null && hakVars(player).getBoolean(key);
    }

    public static boolean hasHaki(Player player, HakiType type) {
        if (!MINEPIECE_ATTR.containsKey(type) && !HAK_FLAG.containsKey(type)) {
            if (WARNED.add(type)) {
                LOGGER.warn("Haki {} is not linked to any mod yet: treated as absent", type);
            }
            return false;
        }
        return minePieceLevel(player, type) > 0.0 || hakMinePieceHas(player, type);
    }

    public static boolean hasAllHaki(Player player, Set<HakiType> needed) {
        for (HakiType t : needed) {
            if (!hasHaki(player, t)) return false;
        }
        return true;
    }
}
