package com.aknoia.crazypiece.skilltree;

import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;

import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityEffect;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.AbilityStatus;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.PointType;
import com.aknoia.crazypiece.skilltree.SkillTreeEnums.SkillTreeClasses;
import com.aknoia.crazypiece.stats.haki.HakiType;
import com.aknoia.crazypiece.util.CrazyUtils;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Server-side datapack loader for the skill-tree nodes ({@code data/<ns>/skills/**.json}).
 * Every file is validated with {@link #parseNode}; the raw JSON of the valid ones is kept and
 * sent to clients (see {@link SkillTreeDataEvents}), which parse it again with {@link #parseNode}.
 */
public class SkillNodeReloadListener extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().create();

    private static final Map<ResourceLocation, JsonObject> RAW_NODES = new LinkedHashMap<>();

    public SkillNodeReloadListener() {
        super(GSON, "skills");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> entries, ResourceManager manager, ProfilerFiller profiler) {
        Map<ResourceLocation, JsonObject> raw = new LinkedHashMap<>();

        for (var entry : entries.entrySet()) {
            try {
                JsonObject obj = entry.getValue().getAsJsonObject();
                parseNode(entry.getKey(), obj); // Validation only: invalid nodes are skipped
                raw.put(entry.getKey(), obj);
            } catch (Exception e) {
                LOGGER.error("Could not load skill node {}: {}", entry.getKey(), e);
            }
        }

        RAW_NODES.clear();
        RAW_NODES.putAll(raw);
    }

    /** Copy of the raw JSON of every valid node, keyed by file id. */
    public static Map<ResourceLocation, JsonObject> getSerializedNodes() {
        return new LinkedHashMap<>(RAW_NODES);
    }

    /**
     * Parses one skill node. Throws on missing/invalid required values (e.g. unknown enum keys).
     */
    public static SkillNode parseNode(ResourceLocation fileId, JsonObject obj) {
        String path = fileId.getPath();
        String defaultId = path.substring(path.lastIndexOf('/') + 1);
        String id = GsonHelper.getAsString(obj, "id", defaultId);

        String name     = GsonHelper.getAsString(obj, "name");
        String icon     = GsonHelper.getAsString(obj, "icon", "");
        String fallback = GsonHelper.getAsString(obj, "fallback", "minecraft:barrier");
        String desc     = GsonHelper.getAsString(obj, "desc", "");

        // Position on the skill tree
        float x = 0f, y = 0f;
        if (obj.has("position") && obj.get("position").isJsonObject()) {
            JsonObject pos = obj.getAsJsonObject("position");
            x = GsonHelper.getAsFloat(pos, "x", 0f);
            y = GsonHelper.getAsFloat(pos, "y", 0f);
        } else {
            x = GsonHelper.getAsFloat(obj, "x", 0f);
            y = GsonHelper.getAsFloat(obj, "y", 0f);
        }

        // Status
        AbilityStatus status = CrazyUtils.parseEnumNormalized(
                GsonHelper.getAsString(obj, "status", "LOCKED"),
                AbilityStatus.class,
                e -> e.key);

        // Category
        SkillTreeClasses category = CrazyUtils.parseEnumNormalized(
                GsonHelper.getAsString(obj, "category", "brawler").toUpperCase(Locale.ROOT),
                SkillTreeClasses.class,
                e -> e.key.toUpperCase(Locale.ROOT));

        // Effect type
        AbilityEffect effect = CrazyUtils.parseEnumNormalized(
                GsonHelper.getAsString(obj, "effect", "none"),
                AbilityEffect.class,
                e -> e.key);

        SkillNode node = new SkillNode(id, name, icon, fallback, x, y, status, category, desc, effect);

        // Prerequisites
        if (obj.has("prerequisites") && obj.get("prerequisites").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("prerequisites")) {
                node.prereqs.add(el.getAsString());
            }
        }

        // Stats
        if (obj.has("stats") && obj.get("stats").isJsonArray()) {
            for (JsonElement el : obj.getAsJsonArray("stats")) {
                if (!el.isJsonObject()) continue;
                JsonObject s = el.getAsJsonObject();
                String label = GsonHelper.getAsString(s, "label", "");
                String value = GsonHelper.getAsString(s, "value", "");
                node.stats.add(new StatEntry(label, value));
            }
        }

        // Unlock options
        JsonArray optionsArr = null;
        if (obj.has("unlock_options") && obj.get("unlock_options").isJsonArray()) {
            optionsArr = obj.getAsJsonArray("unlock_options");
        }

        if (optionsArr != null) {
            for (JsonElement optEl : optionsArr) {
                JsonObject optObj = optEl.getAsJsonObject();

                String neededClass = optObj.has("needed_class") && !optObj.get("needed_class").isJsonNull()
                        ? GsonHelper.getAsString(optObj, "needed_class") : null;
                String neededRace = optObj.has("needed_race") && !optObj.get("needed_race").isJsonNull()
                        ? GsonHelper.getAsString(optObj, "needed_race") : null;
                int minDoriki = GsonHelper.getAsInt(optObj, "min_doriki", 0);

                Set<HakiType> neededHaki = EnumSet.noneOf(HakiType.class);
                if (optObj.has("needed_haki")) {
                    JsonElement hakiEl = optObj.get("needed_haki");
                    if (hakiEl.isJsonArray()) {
                        for (JsonElement h : hakiEl.getAsJsonArray()) {
                            neededHaki.add(CrazyUtils.parseEnumNormalized(h.getAsString(), HakiType.class, e -> e.key));
                        }
                    } else if (hakiEl.isJsonPrimitive()) {
                        neededHaki.add(CrazyUtils.parseEnumNormalized(hakiEl.getAsString(), HakiType.class, e -> e.key));
                    }
                }

                Set<String> neededAbilities = new LinkedHashSet<>();
                for (JsonElement a : GsonHelper.getAsJsonArray(optObj, "needed_abilities", new JsonArray())) {
                    neededAbilities.add(a.getAsString());
                }

                Map<PointType, Integer> pointCosts = new LinkedHashMap<>();
                if (optObj.has("costs") && optObj.get("costs").isJsonObject()) {
                    for (Map.Entry<String, JsonElement> c : optObj.getAsJsonObject("costs").entrySet()) {
                        PointType pt = CrazyUtils.parseEnumNormalized(c.getKey(), PointType.class, e -> e.key);
                        int val = c.getValue().getAsInt();
                        if (pt != null && val > 0) pointCosts.put(pt, val);
                    }
                }
                node.options.add(new UnlockOption(neededClass, neededRace, minDoriki, neededHaki,
                        neededAbilities, pointCosts));
            }
        }

        // Mirror the first option into the legacy node fields
        if (!node.options.isEmpty()) {
            UnlockOption first = node.options.get(0);
            node.costs.clear();
            node.costs.putAll(first.costs);
            node.minDoriki = first.minDoriki;
            if (first.neededClass != null) {
                // Validation only (throws on an unknown class), as the old neededClass field did
                CrazyUtils.parseEnumNormalized(first.neededClass, SkillTreeClasses.class, e -> e.key);
            }
        }

        return node;
    }
}
