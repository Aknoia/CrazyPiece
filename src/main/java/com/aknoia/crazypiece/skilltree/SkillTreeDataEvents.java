package com.aknoia.crazypiece.skilltree;

import java.util.Map;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncSkillNodes;
import com.google.gson.JsonObject;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Loads the skill-tree nodes from datapacks ({@code data/<ns>/skills/**.json}) and sends them
 * to clients on join and on {@code /reload}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class SkillTreeDataEvents {
    private SkillTreeDataEvents() {}

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new SkillNodeReloadListener());
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        Map<ResourceLocation, JsonObject> snapshot = SkillNodeReloadListener.getSerializedNodes();
        PacketSyncSkillNodes packet = new PacketSyncSkillNodes(snapshot);

        if (event.getPlayer() != null) {
            // A single player joining
            ModNetwork.sendToPlayer(packet, event.getPlayer());
        } else {
            // /reload: every connected player
            for (ServerPlayer player : event.getPlayerList().getPlayers()) {
                ModNetwork.sendToPlayer(packet, player);
            }
        }
    }
}
