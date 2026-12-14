package com.aknoia.crazypiece.integration.mmnm;

import static com.aknoia.crazypiece.integration.mmnm.MmnmReflection.call;
import static com.aknoia.crazypiece.integration.mmnm.MmnmReflection.unwrap;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.SharedStyle;
import com.aknoia.crazypiece.skilltree.UnlockOption;
import com.aknoia.crazypiece.stats.haki.HakiHelper;
import com.mojang.logging.LogUtils;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Reflection-only bridge to Mine Mine no Mi: this class has no compile-time reference to MMNM,
 * so it is safe to load (and to call {@link #isLoaded()}) when MMNM is not installed.
 * Direct API access lives in {@link MmnmAbilities}; hardcoded display texts live in
 * {@link MmnmDisplayData}.
 */
public final class MineMineNoMiBridge {
    private static final Logger LOGGER = LogUtils.getLogger();

    public static final String ROOT = MmnmReflection.ROOT;

    /** Character creator category: faction. */
    private static final int CATEGORY_FACTION = 0;
    /** Character creator category: race. */
    private static final int CATEGORY_RACE = 1;
    /** Character creator category: fighting style. */
    private static final int CATEGORY_FIGHTING_STYLE = 2;

    private static final String HUMAN_RACE = Mods.MINE_MINE_NO_MI + ":human";

    /** MMNM's character creator packet uses 1-based indices (0 = nothing selected). */
    private static final int PACKET_INDEX_OFFSET = 1;
    /** Sub-race index sent with the character creator packet (none). */
    private static final int NO_SUB_RACE = 0;

    /** Fallback used by MMNM when the training points limit cannot be read. */
    private static final int DEFAULT_TRAINING_POINTS_LIMIT = 20;

    private static final String ABILITY_CAPABILITY = ROOT + "data.entity.ability.AbilityCapability";
    private static final String STATS_CAPABILITY = ROOT + "data.entity.stats.EntityStatsCapability";

    private MineMineNoMiBridge() {}

    public record AbilityStat(String label, String value) {}

    /**
     * @param core          the MMNM {@code AbilityCore}, for {@link MmnmAbilityTooltips#read}
     * @param fallbackStats hardcoded stats, for the abilities whose official texts cannot be read
     */
    public record ChoiceAbility(String name, ResourceLocation icon, Object core, List<AbilityStat> fallbackStats) {}

    public static boolean isLoaded() {
        return Mods.isLoaded(Mods.MINE_MINE_NO_MI);
    }

    /** Returns the display names of the player's faction, race and fighting style. */
    public static String[] getProfile(Player player) {
        Object stats = getStats(player);
        if (stats == null) {
            return new String[]{MmnmDisplayData.MISSING_VALUE, MmnmDisplayData.MISSING_VALUE, MmnmDisplayData.MISSING_VALUE};
        }
        return new String[]{
                optionalName(call(stats, "getFaction")),
                optionalName(call(stats, "getRace")),
                optionalName(call(stats, "getFightingStyle"))
        };
    }

    /** Returns, for faction, race and fighting style, whether the player still has to choose it. */
    public static boolean[] getMissing(Player player) {
        Object stats = getStats(player);
        if (stats == null) return new boolean[]{true, true, true};
        return new boolean[]{
                !bool(call(stats, "hasFaction")),
                !bool(call(stats, "hasRace")),
                !bool(call(stats, "hasFightingStyle"))
        };
    }

    public static boolean isRaceMissing(Player player) {
        return getMissing(player)[CATEGORY_RACE];
    }

    /** Whether the player chose the human race. */
    public static boolean isHuman(Player player) {
        if (!isLoaded()) return false;
        return HUMAN_RACE.equals(String.valueOf(call(unwrap(call(getStats(player), "getRace")), "getRegistryName")));
    }

    /** Index in {@code choices} (the race options) of the human race, or -1. */
    public static int humanIndex(List<Object> choices) {
        for (int i = 0; i < choices.size(); i++) {
            if (HUMAN_RACE.equals(String.valueOf(call(choices.get(i), "getRegistryName")))) return i;
        }
        return -1;
    }

    /** Returns the selectable registry entries of a character creator category, in MMNM's book order. */
    public static List<Object> getChoices(int category) {
        String fieldName = switch (category) {
            case CATEGORY_FACTION -> "FACTIONS";
            case CATEGORY_RACE -> "RACES";
            default -> "FIGHTING_STYLES";
        };
        try {
            Class<?> registryClass = Class.forName(ROOT + "api.WyRegistry");
            Object supplier = registryClass.getField(fieldName).get(null);
            Object registry = ((Supplier<?>) supplier).get();
            Object raw = call(registry, "getValues");
            List<Object> values = new ArrayList<>((Collection<?>) raw);
            values.removeIf(value -> !bool(call(value, "isInBook"))
                    || (category == CATEGORY_RACE && !bool(call(value, "isMainRace"))));
            values.sort((a, b) -> compare(a, b));
            return values;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            return List.of();
        }
    }

    public static String displayName(Object entry) {
        Object name = call(entry, "getName");
        if (name != null) return String.valueOf(name);
        Object component = call(entry, "getLabel");
        if (component != null) {
            Object text = call(component, "getString");
            return text == null ? component.toString() : text.toString();
        }
        Object key = call(entry, "getRegistryName");
        return key == null ? MmnmDisplayData.UNKNOWN_NAME : key.toString();
    }

    /** Registry id of a character creator entry (e.g. {@code mineminenomi:brawler}), or {@code ""}. */
    public static String entryId(Object entry) {
        Object id = call(entry, "getRegistryName");
        return id == null ? "" : id.toString();
    }

    public static ResourceLocation icon(Object entry) {
        Object info = call(entry, "getSelectionInfo");
        Object icon = call(info, "getIcon");
        return icon instanceof ResourceLocation location ? location : null;
    }

    /** Returns the same top/bottom selection abilities displayed by MMNM's character creator. */
    public static List<ChoiceAbility> choiceAbilities(Object entry, boolean passive) {
        Object info = call(entry, "getSelectionInfo");
        Object raw = call(info, passive ? "getBottomAbilities" : "getTopAbilities");
        if (!(raw instanceof Iterable<?> iterable)) return List.of();
        List<ChoiceAbility> abilities = new ArrayList<>();
        for (Object supplier : iterable) {
            Object core = call(supplier, "get");
            if (core == null) continue;
            Object component = call(core, "getLocalizedName");
            Object localized = call(component, "getString");
            String name = localized == null ? String.valueOf(component) : localized.toString();
            Object rawId = call(core, "getRegistryName");
            String id = rawId == null ? "" : rawId.toString();
            Object rawIcon = call(core, "getIcon");
            ResourceLocation icon = rawIcon instanceof ResourceLocation location ? location : null;
            String norm = MmnmReflection.normalizeAfterFirstColon(id);
            if (norm.isEmpty()) norm = MmnmReflection.normalizeAfterFirstColon(name);
            List<AbilityStat> stats = MmnmDisplayData.ABILITY_STATS.getOrDefault(norm,
                    MmnmDisplayData.ABILITY_STATS.getOrDefault(MmnmReflection.normalizeAfterFirstColon(name), List.of()));
            // Fallback icon from the normalised id/name; none if both are empty (no "textures/abilities/.png")
            if (icon == null && !norm.isEmpty()) {
                icon = ResourceLocation.tryBuild(CrazyPiece.MODID, "textures/abilities/" + norm + ".png");
            }
            abilities.add(new ChoiceAbility(name, icon, core, stats));
        }
        return abilities;
    }

    /** Character creator entries do not provide faction prose, so supply the in-game faction summaries here. */
    public static String factionDescription(Object faction) {
        Object rawId = call(faction, "getRegistryName");
        String id = rawId == null ? "" : rawId.toString().toLowerCase(Locale.ROOT);
        if (id.endsWith(":pirate") || id.contains("pirat")) return MmnmDisplayData.FACTION_PIRATE;
        if (id.endsWith(":marine") || id.contains("marin")) return MmnmDisplayData.FACTION_MARINE;
        if (id.endsWith(":bounty_hunter") || id.contains("bounty")) return MmnmDisplayData.FACTION_BOUNTY_HUNTER;
        if (id.endsWith(":revolutionary_army") || id.contains("revolut")) return MmnmDisplayData.FACTION_REVOLUTIONARY;
        if (id.endsWith(":civilian") || id.contains("civil")) return MmnmDisplayData.FACTION_CIVILIAN;
        return MmnmDisplayData.FACTION_DEFAULT;
    }

    /** Compact, live data exposed by the selected MMNM registry entry. */
    public static List<String> choiceDetails(Object entry, int category) {
        List<String> lines = new ArrayList<>();
        if (category == CATEGORY_RACE) {
            Object subRaces = call(entry, "getSubRaces");
            if (subRaces instanceof Iterable<?> iterable) {
                List<String> names = new ArrayList<>();
                for (Object ref : iterable) {
                    Object race = call(ref, "get");
                    if (race != null) names.add(displayName(race));
                }
                if (!names.isEmpty()) lines.add(MmnmDisplayData.SUB_RACES_PREFIX + String.join(", ", names));
            }
        } else if (category == CATEGORY_FIGHTING_STYLE) {
            Object affinity = call(entry, "getTrainingAffinity");
            if (affinity != null) lines.add(MmnmDisplayData.TRAINING_AFFINITY_PREFIX + affinity);
        }
        return lines;
    }

    /** Index in {@code choices} of the player's current selection for the category, or -1. */
    public static int getCurrentChoice(Player player, int category, List<Object> choices) {
        Object stats = getStats(player);
        String getter = switch (category) {
            case CATEGORY_FACTION -> "getFaction";
            case CATEGORY_RACE -> "getRace";
            default -> "getFightingStyle";
        };
        Object selected = unwrap(call(stats, getter));
        if (selected == null) return -1;
        Object id = call(selected, "getRegistryName");
        for (int i = 0; i < choices.size(); i++) {
            if (Objects.equals(id, call(choices.get(i), "getRegistryName"))) return i;
        }
        return -1;
    }

    /** Sends MMNM's own character creator packet with the given (0-based) choice indices. */
    public static void submitChoices(int faction, int race, int style) {
        try {
            Class<?> packet = Class.forName(ROOT + "packets.client.CFinishCCPacket");
            Object message = packet.getConstructor(int.class, int.class, int.class, int.class)
                    .newInstance(faction + PACKET_INDEX_OFFSET, race + PACKET_INDEX_OFFSET,
                            style + PACKET_INDEX_OFFSET, NO_SUB_RACE);
            sendToServer(message);
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Mine Mine no Mi character selection packet unavailable", ex);
        }
    }

    /** Clears only the initial MMNM character choices and syncs them to clients. */
    public static boolean resetSelection(Player player) {
        if (!isLoaded()) return false;
        Object stats = getStats(player);
        if (stats == null) return false;
        clearSelection(stats);
        try {
            syncStats(player);
            return true;
        } catch (ReflectiveOperationException ex) {
            throw new IllegalStateException("Could not sync reset Mine Mine no Mi selection", ex);
        }
    }

    /** Sends MMNM's entity stats of the player to the player and to everyone tracking them. */
    private static void syncStats(Player player) throws ReflectiveOperationException {
        Class<?> syncPacket = Class.forName(ROOT + "packets.server.SSyncEntityStatsPacket");
        Object packet = syncPacket.getConstructor(LivingEntity.class).newInstance(player);
        Class<?> network = Class.forName(ROOT + "init.ModNetwork");
        for (Method method : network.getMethods()) {
            Class<?>[] params = method.getParameterTypes();
            if (Modifier.isStatic(method.getModifiers()) && method.getName().equals("sendToAllTrackingAndSelf")
                    && params.length == 2 && params[0].isAssignableFrom(packet.getClass())
                    && params[1].isAssignableFrom(player.getClass())) {
                method.invoke(null, packet, player);
                return;
            }
        }
        throw new NoSuchMethodException("ModNetwork.sendToAllTrackingAndSelf");
    }

    /**
     * Registry id of the MMNM faction of a player or an MMNM NPC (e.g. {@code mineminenomi:pirate}),
     * or {@code ""} if none.
     */
    public static String getFactionId(LivingEntity entity) {
        if (!isLoaded()) return "";
        Object faction = unwrap(call(getStats(entity), "getFaction"));
        Object id = call(faction, "getRegistryName");
        return id == null ? "" : id.toString();
    }

    /** The player's MMNM loyalty, or {@link Double#NaN} if it cannot be read. */
    public static double getLoyalty(Player player) {
        if (!isLoaded()) return Double.NaN;
        return call(getStats(player), "getLoyalty") instanceof Number n ? n.doubleValue() : Double.NaN;
    }

    /**
     * Server side: writes {@code loyalty} into MMNM (so its rank-locked abilities follow the
     * CrazyPiece loyalty) and syncs the stats to clients, only if the value differs. Uses
     * {@code setLoyalty}, which fires no MMNM event.
     */
    public static void enforceLoyalty(Player player, double loyalty) {
        if (!isLoaded()) return;
        Object stats = getStats(player);
        if (stats == null) return;
        double current = call(stats, "getLoyalty") instanceof Number n ? n.doubleValue() : Double.NaN;
        if (Double.compare(current, loyalty) == 0) return;
        call(stats, "setLoyalty", loyalty);
        try {
            syncStats(player);
        } catch (ReflectiveOperationException | RuntimeException ex) {
            MmnmReflection.warnOnce("loyalty-sync", "Could not sync the Mine Mine no Mi loyalty: {}", ex.toString());
        }
    }

    /**
     * Server side: sets the player's MMNM faction by registry id, resets the loyalty (MMNM ranks
     * depend on it, so it must not carry over to the new faction) and syncs the stats to clients.
     * Unlike MMNM's character creator, nothing else (race, style, abilities) is touched.
     *
     * @return false if MMNM, the player's stats or the faction are unavailable
     */
    public static boolean setFaction(Player player, String factionId) {
        if (!isLoaded()) return false;
        Object stats = getStats(player);
        ResourceLocation id = ResourceLocation.tryParse(factionId);
        if (stats == null || id == null) return false;
        try {
            Class<?> registryClass = Class.forName(ROOT + "api.WyRegistry");
            Object registry = ((Supplier<?>) registryClass.getField("FACTIONS").get(null)).get();
            Object faction = call(registry, "getValue", id);
            // A registry with a default value returns it for unknown ids: check the id
            if (faction == null || !id.equals(call(faction, "getRegistryName"))) {
                MmnmReflection.warnOnce("faction:" + id, "Mine Mine no Mi faction {} not found", id);
                return false;
            }
            call(stats, "setFaction", faction);
            call(stats, "setLoyalty", 0.0d);
            syncStats(player);
            return true;
        } catch (ReflectiveOperationException | RuntimeException ex) {
            LOGGER.warn("Could not set the Mine Mine no Mi faction {} of {}", id, player.getGameProfile().getName(), ex);
            return false;
        }
    }

    /** MMNM's stats sync omits null optional fields, so clear stale client-side selections explicitly. */
    public static void clearClientSelection(Player player) {
        if (!isLoaded()) return;
        Object stats = getStats(player);
        if (stats == null) return;
        clearSelection(stats);
    }

    private static void clearSelection(Object stats) {
        call(stats, "setFaction", (Object) null);
        call(stats, "setRace", (Object) null);
        call(stats, "setSubRace", (Object) null);
        call(stats, "setFightingStyle", (Object) null);
    }

    public static List<Object> getAbilityNodes(Player player) {
        Object data = MmnmReflection.getCapability(ABILITY_CAPABILITY, player);
        Object nodes = call(data, "getNodes");
        if (!(nodes instanceof Iterable<?> iterable)) return List.of();
        List<Object> result = new ArrayList<>();
        iterable.forEach(result::add);
        return result;
    }

    public static boolean nodeUnlocked(Object node, Player player) {
        return bool(call(node, "isUnlocked", player));
    }

    public static boolean nodeUnlockable(Object node, Player player) {
        return bool(call(node, "canUnlock", player));
    }

    public static int getDoriki(Player player) {
        Object stats = getStats(player);
        if (stats == null) return 0;
        Object val = call(stats, "getDoriki");
        return val instanceof Number n ? n.intValue() : 0;
    }

    public static int getSpentTrainingPoints(Player player) {
        Object stats = getStats(player);
        if (stats == null) return 0;
        Object val = call(stats, "getSpentTrainingPoints");
        return val instanceof Number n ? n.intValue() : 0;
    }

    public static int getTrainingPointsLimit(Player player) {
        try {
            Class<?> helper = Class.forName(ROOT + "api.helpers.AbilityHelper");
            for (Method m : helper.getMethods()) {
                if (m.getName().equals("getTrainingPointsLimit") && m.getParameterCount() == 1) {
                    Object val = m.invoke(null, player);
                    return val instanceof Number n ? n.intValue() : DEFAULT_TRAINING_POINTS_LIMIT;
                }
            }
        } catch (Exception ignored) {
            // Fall back to the default limit
        }
        return DEFAULT_TRAINING_POINTS_LIMIT;
    }

    /** Training points of the given MMNM {@code TrainingPointType} (matched by constant name, ignoring case). */
    public static int getTrainingPoints(Player player, String typeName) {
        Object stats = getStats(player);
        if (stats == null) return 0;
        try {
            Class<?> enumClass = Class.forName(ROOT + "api.enums.TrainingPointType");
            for (Object constant : enumClass.getEnumConstants()) {
                if (constant.toString().equalsIgnoreCase(typeName)) {
                    Object val = call(stats, "getTrainingPoints", constant);
                    return val instanceof Number n ? n.intValue() : 0;
                }
            }
        } catch (Exception ignored) {
            // Treat as no points
        }
        return 0;
    }

    /** Key of the skill tree matching the player's MMNM fighting style or race, or {@code ""}. */
    public static String getPrimaryTreeKey(Player player) {
        Object stats = getStats(player);
        if (stats == null) return "";
        // No tree of its own; falling back to the race's one would show its first node as already unlocked
        if (SharedStyle.fromMmnmId(entryId(unwrap(call(stats, "getFightingStyle")))) == SharedStyle.MUSICIAN) return "";
        if (bool(call(stats, "isBrawler"))) return "brawler";
        if (bool(call(stats, "isSwordsman"))) return "swordsman";
        if (bool(call(stats, "isSniper"))) return "sniper";
        if (bool(call(stats, "isDoctor"))) return "doctor";
        if (bool(call(stats, "isWeatherWizard"))) return "weather";
        if (bool(call(stats, "isBlackLeg"))) return "blackleg";
        if (bool(call(stats, "isFishman"))) return "fishman";
        if (bool(call(stats, "isCyborg"))) return "cyborg";
        if (bool(call(stats, "isMink"))) return "electro";
        if (bool(call(stats, "isHuman"))) return "rokushiki";
        return "";
    }

    /**
     * Finds the player's live MMNM ability node matching an ability id or name. An exact match of
     * the id or of the name wins; otherwise a node whose name contains the other one (or the other
     * way round) is taken only if it is the only one, so that a short name ("Punch") does not pick
     * another ability ("Jet Punch").
     */
    public static Object findLiveNode(Player player, String idOrName) {
        if (player == null || idOrName == null) return null;
        String normalizedTarget = MmnmReflection.normalizeAfterLastColon(idOrName);
        if (normalizedTarget.isEmpty()) return null;
        Object loose = null;
        int looseCount = 0;
        for (Object node : getAbilityNodes(player)) {
            String name = MmnmReflection.normalizeAfterLastColon(nodeName(node));
            Object core = getNodeCore(node, player);
            String id = core != null ? MmnmReflection.normalizeAfterLastColon(String.valueOf(call(core, "getId"))) : "";
            if (id.equals(normalizedTarget) || name.equals(normalizedTarget)) return node;
            if (!name.isEmpty() && (normalizedTarget.contains(name) || name.contains(normalizedTarget))) {
                loose = node;
                looseCount++;
            }
        }
        return looseCount == 1 ? loose : null;
    }

    private static Object getNodeCore(Object node, Player player) {
        Object data = MmnmReflection.getCapability(ABILITY_CAPABILITY, player);
        Object pair = call(data, "getCoreIndexPair", node);
        return call(pair, "getLeft");
    }

    public static String nodeName(Object node) {
        Object component = call(node, "getLocalizedName");
        Object text = call(component, "getString");
        return text == null ? String.valueOf(component) : text.toString();
    }

    /**
     * Asks the server to unlock the node, using MMNM's own unlock packet.
     *
     * @return true if the packet was sent; false if the node is not registered in the player's
     *         ability data or the MMNM packet is unavailable (nothing is sent)
     */
    public static boolean unlockNode(Player player, Object node) {
        try {
            Object data = MmnmReflection.getCapability(ABILITY_CAPABILITY, player);
            Object pair = call(data, "getCoreIndexPair", node);
            Object core = call(pair, "getLeft");
            Object index = call(pair, "getRight");
            if (core == null || !(index instanceof Number n)) return false;
            Class<?> packet = Class.forName(ROOT + "packets.client.ability.node.CUnlockAbilityNodePacket");
            Class<?> coreType = Class.forName(ROOT + "api.abilities.AbilityCore");
            Object message = packet.getConstructor(coreType, int.class).newInstance(core, n.intValue());
            sendToServer(message);
            return true;
        } catch (ReflectiveOperationException ex) {
            LOGGER.warn("Mine Mine no Mi ability unlock packet unavailable", ex);
            return false;
        }
    }

    private static Object getStats(LivingEntity entity) {
        return MmnmReflection.getCapability(STATS_CAPABILITY, entity);
    }

    /**
     * Reads an MMNM capability through its static {@code get(LivingEntity)} accessor.
     *
     * @param owner fully qualified name of the capability class
     */
    public static Object getCapability(String owner, Player player) {
        return MmnmReflection.getCapability(owner, player);
    }

    private static String optionalName(Object value) {
        Object unwrapped = unwrap(value);
        return unwrapped == null ? MmnmDisplayData.MISSING_VALUE : displayName(unwrapped);
    }

    private static boolean bool(Object value) {
        return value instanceof Boolean b && b;
    }

    private static int compare(Object a, Object b) {
        // MMNM's entries implement Comparable<ICharacterCreatorEntry>, so the
        // compareTo parameter is the shared interface rather than the concrete
        // Faction/Race/FightingStyle class. Calling it directly preserves the
        // same bookOrder used by CharacterCreatorScreen and CFinishCCPacket.
        if (a instanceof Comparable<?> comparable) {
            try {
                @SuppressWarnings("unchecked")
                Comparable<Object> entry = (Comparable<Object>) comparable;
                return entry.compareTo(b);
            } catch (ClassCastException ignored) {
                // Fall through for a registry entry with an incompatible
                // Comparable implementation.
            }
        }
        return displayName(a).compareToIgnoreCase(displayName(b));
    }

    private static void sendToServer(Object packet) throws ReflectiveOperationException {
        Class<?> network = Class.forName(ROOT + "init.ModNetwork");
        for (Method method : network.getMethods()) {
            if (Modifier.isStatic(method.getModifiers()) && method.getName().equals("sendToServer")
                    && method.getParameterCount() == 1
                    && method.getParameterTypes()[0].isAssignableFrom(packet.getClass())) {
                method.invoke(null, packet);
                return;
            }
        }
        throw new NoSuchMethodException("ModNetwork.sendToServer");
    }

    /**
     * Whether the player has unlocked the ability or already meets its unlock check: the same rule the
     * Blitz addon uses for the Haki abilities its techniques need.
     */
    public static boolean hasOrCanUnlockAbility(Player player, String id) {
        Object core = MMNMUtils.getCoreById(id);
        if (player == null || core == null) return false;
        Object data = MmnmReflection.getCapability(ABILITY_CAPABILITY, player);
        return bool(call(data, "hasUnlockedAbility", core)) || bool(call(core, "canUnlock", player));
    }

    /** Display name of an ability, or its id if Mine Mine no Mi does not have it. */
    public static String abilityName(String id) {
        return call(MMNMUtils.getCoreById(id), "getLocalizedName") instanceof Component name ? name.getString() : id;
    }

    /** Whether the player meets every MMNM-side requirement of a skill tree unlock option. */
    public static boolean isUnlockOptionSatisfied(Player player, UnlockOption opt) {
        if (player == null || opt == null) return false;

        // 1. Required class / fighting style
        if (opt.neededClass != null && !opt.neededClass.isBlank()) {
            String currentStyle = getCurrentFightingStyleKey(player);
            if (currentStyle == null || !MmnmReflection.normalizeAfterLastColon(opt.neededClass)
                    .equals(styleClassKey(currentStyle))) {
                return false;
            }
        }

        // 2. Required race
        if (opt.neededRace != null && !opt.neededRace.isBlank()) {
            String currentRace = getCurrentRaceKey(player);
            if (currentRace == null || !MmnmReflection.normalizeAfterLastColon(opt.neededRace)
                    .equals(MmnmReflection.normalizeAfterLastColon(currentRace))) {
                return false;
            }
        }

        // 3. Required Doriki
        if (opt.minDoriki > 0 && getDoriki(player) < opt.minDoriki) {
            return false;
        }

        // 4. Required Haki
        if (!HakiHelper.hasAllHaki(player, opt.neededHaki)) {
            return false;
        }

        // 5. Required abilities
        for (String ability : opt.neededAbilities) {
            if (!hasOrCanUnlockAbility(player, ability)) return false;
        }

        // 6. Required training points (e.g. accuracy, technology, martial, weapon_mastery)
        for (Map.Entry<String, Integer> entry : opt.costs.entrySet()) {
            int owned = getTrainingPoints(player, toTrainingPointEnumName(entry.getKey()));
            if (owned < entry.getValue()) {
                return false;
            }
        }

        return true;
    }

    private static String getCurrentRaceKey(Player player) {
        Object stats = getStats(player);
        if (stats == null) return "";
        Object race = unwrap(call(stats, "getRace"));
        if (race == null) return "";
        Object regName = call(race, "getRegistryName");
        return regName != null ? regName.toString() : displayName(race);
    }

    /**
     * Skill tree class key ({@code needed_class}, normalized) of a fighting style id. Most ids match the key once
     * normalized ({@code mineminenomi:black_leg} -> {@code blackleg}); these do not.
     */
    private static final Map<String, String> STYLE_CLASS_KEYS = Map.of(
            "artofweather", "weather",  // mineminenomi:art_of_weather
            "axestyle", "axe",          // blitzutility:axe_style
            "bisentostyle", "bisento",  // blitzutility:bisento_style
            "nitoryustyle", "nitoryu",  // blitzutility:nitoryu_style
            "okamakenpo", "okama");     // blitzutility:okama_kenpo

    /** Skill tree class key of a fighting style registry entry ({@code art_of_weather} -> {@code weather}). */
    public static String styleClassKeyOf(Object styleEntry) {
        return styleClassKey(entryId(styleEntry));
    }

    private static String styleClassKey(String styleId) {
        String key = MmnmReflection.normalizeAfterLastColon(styleId);
        return STYLE_CLASS_KEYS.getOrDefault(key, key);
    }

    private static String getCurrentFightingStyleKey(Player player) {
        Object stats = getStats(player);
        if (stats == null) return "";
        Object style = unwrap(call(stats, "getFightingStyle"));
        if (style != null) {
            Object regName = call(style, "getRegistryName");
            if (regName != null) return regName.toString();
        }
        return getPrimaryTreeKey(player);
    }

    /** Maps a skill tree cost key to the name of the matching MMNM {@code TrainingPointType} constant. */
    public static String toTrainingPointEnumName(String costKey) {
        if (costKey == null) return "";
        return switch (MmnmReflection.normalizeAfterLastColon(costKey)) {
            case "accuracy", "accuracypoints" -> "ACCURACY";
            case "martial", "martialarts", "martialpoints", "martialartspoints" -> "MARTIAL_ARTS";
            case "technology", "technologypoints" -> "TECHNOLOGY";
            case "weaponmastery", "weapon_mastery", "weaponmasterypoints" -> "WEAPON_MASTERY";
            default -> costKey.toUpperCase(Locale.ROOT);
        };
    }
}
