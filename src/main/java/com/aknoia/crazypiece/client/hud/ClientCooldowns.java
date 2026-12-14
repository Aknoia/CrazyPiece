package com.aknoia.crazypiece.client.hud;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;

/**
 * Cooldowns received from the server ({@code PacketSyncCooldown}) for the abilities whose mod does
 * not sync them. Only the end time is stored, so nothing has to be ticked.
 */
public final class ClientCooldowns {
    /** Differences up to this many ticks are network jitter: ignored, or the seconds would flicker. */
    private static final int JITTER_TICKS = 5;

    /** Ability id -> game time at which its cooldown ends. */
    private static final Map<String, Long> END_TIMES = new HashMap<>();

    private ClientCooldowns() {}

    public static void set(String abilityId, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        long end = mc.level.getGameTime() + ticks;
        Long previous = END_TIMES.get(abilityId);
        if (previous != null && Math.abs(previous - end) <= JITTER_TICKS) return;
        END_TIMES.put(abilityId, end);
    }

    /** Remaining ticks of the ability with the given full id; 0 if it is ready. */
    public static float getRemainingTicks(String abilityId, float partialTick) {
        Long end = END_TIMES.get(abilityId);
        Minecraft mc = Minecraft.getInstance();
        if (end == null || mc.level == null) return 0.0f;
        return Math.max(0.0f, end - mc.level.getGameTime() - partialTick);
    }

    public static void clear() {
        END_TIMES.clear();
    }
}
