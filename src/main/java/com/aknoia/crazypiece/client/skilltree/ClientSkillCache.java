package com.aknoia.crazypiece.client.skilltree;

import com.aknoia.crazypiece.client.screens.SkillTreeScreen;
import com.aknoia.crazypiece.skilltree.SkillNode;
import com.aknoia.crazypiece.skilltree.SkillNodeReloadListener;
import com.google.gson.JsonObject;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side copy of the skill tree nodes, filled from the server sync packet.
 * <p>
 * On every sync the raw JSON nodes are parsed, their prerequisites are linked and the
 * skill tree screen layout is rebuilt.
 */
public class ClientSkillCache {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, SkillNode> NODES = new LinkedHashMap<>();

    public static Map<ResourceLocation, SkillNode> getNodes() {
        return NODES;
    }

    public static void updateFromSync(Map<ResourceLocation, JsonObject> raw) {
        Map<ResourceLocation, SkillNode> parsed = new LinkedHashMap<>();

        raw.forEach((id, json) -> {
            try {
                parsed.put(id, SkillNodeReloadListener.parseNode(id, json));
            } catch (Exception e) {
                LOGGER.error("Invalid client skill node {}: {}", id, e.getMessage());
            }
        });

        for (SkillNode n : parsed.values()) {
            n.rebuildPrerequisites();
        }

        NODES.clear();
        NODES.putAll(parsed);

        SkillTreeScreen.buildSkillTrees();
    }
}
