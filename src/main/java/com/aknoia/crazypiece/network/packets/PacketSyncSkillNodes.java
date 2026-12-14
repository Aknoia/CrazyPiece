package com.aknoia.crazypiece.network.packets;

import com.aknoia.crazypiece.client.skilltree.ClientSkillCache;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/** Server -> Client. Sends the raw JSON of every skill node (datapack sync and /reload). */
public class PacketSyncSkillNodes {
    private static final Gson GSON = new Gson();
    /** Above this size a warning is logged once. */
    private static final int WARN_SIZE_BYTES = 512 * 1024;
    private static volatile boolean warned;
    private final Map<ResourceLocation, JsonObject> rawNodes;

    public PacketSyncSkillNodes(Map<ResourceLocation, JsonObject> rawNodes) {
        this.rawNodes = rawNodes;
    }

    public static void encode(PacketSyncSkillNodes msg, FriendlyByteBuf buf) {
        int start = buf.writerIndex();
        buf.writeVarInt(msg.rawNodes.size());
        for (Map.Entry<ResourceLocation, JsonObject> entry : msg.rawNodes.entrySet()) {
            buf.writeResourceLocation(entry.getKey());
            buf.writeUtf(GSON.toJson(entry.getValue()));
        }
        int size = buf.writerIndex() - start;
        if (size > WARN_SIZE_BYTES && !warned) {
            // Server -> client packets are cut at about 1 MiB: past it the players get disconnected
            warned = true;
            LogUtils.getLogger().warn("Skill node sync packet is {} bytes ({} nodes): close to the packet size limit",
                    size, msg.rawNodes.size());
        }
    }

    public static PacketSyncSkillNodes decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Map<ResourceLocation, JsonObject> map = new LinkedHashMap<>();
        for (int i = 0; i < size; i++) {
            ResourceLocation id = buf.readResourceLocation();
            String jsonStr = buf.readUtf();
            map.put(id, JsonParser.parseString(jsonStr).getAsJsonObject());
        }
        return new PacketSyncSkillNodes(map);
    }

    public static void handle(PacketSyncSkillNodes msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSkillCache.updateFromSync(msg.rawNodes));
        ctxSupplier.get().setPacketHandled(true);
    }
}
