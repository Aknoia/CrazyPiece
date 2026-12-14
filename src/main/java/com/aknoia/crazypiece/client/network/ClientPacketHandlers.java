package com.aknoia.crazypiece.client.network;

import com.aknoia.crazypiece.client.hud.AbilityHotbarOverlay;
import com.aknoia.crazypiece.client.hud.ClientCooldowns;
import com.aknoia.crazypiece.client.screens.AbilityHotbarScreen;
import com.aknoia.crazypiece.client.screens.HakiScreen;
import com.aknoia.crazypiece.client.screens.StatsScreen;
import com.aknoia.crazypiece.config.CrazyConfig;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilities;
import com.aknoia.crazypiece.integration.minepiece.MinePieceAbilityProvider;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.network.packets.PacketKillRewardNotification;
import com.aknoia.crazypiece.network.packets.PacketSyncCooldown;
import com.aknoia.crazypiece.network.packets.PacketSyncHaki;
import com.aknoia.crazypiece.network.packets.PacketSyncHotbar;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;
import com.aknoia.crazypiece.network.packets.PacketSyncTechniques;
import com.aknoia.crazypiece.network.packets.PacketTechniqueKey;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

/**
 * Client-side bodies of the server -> client packets.
 * <p>
 * Packet classes are loaded on the dedicated server too, so they must never reference
 * client-only classes such as {@link Minecraft}. They call into this class through
 * {@code DistExecutor.unsafeRunWhenOn(Dist.CLIENT, ...)} instead.
 */
public final class ClientPacketHandlers {
    private ClientPacketHandlers() {}

    private static Player player() {
        return Minecraft.getInstance().player;
    }

    public static void handleSyncStats(PacketSyncStats msg) {
        Player player = player();
        if (player == null) return;
        player.getCapability(PlayerStatsProvider.PLAYER_STATS).ifPresent(msg::applyTo);
        // The stats screen changes its values only on the server's answer (no optimistic update)
        if (Minecraft.getInstance().screen instanceof StatsScreen screen) {
            screen.onStatsSynced();
        }
    }

    public static void handleSyncHotbar(PacketSyncHotbar msg) {
        AbilityHotbarOverlay.loadSaved(msg.abilityIds());
    }

    public static void handleSyncHaki(PacketSyncHaki msg) {
        if (Minecraft.getInstance().screen instanceof HakiScreen screen) {
            screen.setProgress(msg.progress());
        }
    }

    public static void handleSyncCooldown(PacketSyncCooldown msg) {
        ClientCooldowns.set(msg.abilityId(), msg.ticks());
    }

    public static void handleSyncTechniques(PacketSyncTechniques msg) {
        Player player = player();
        if (player == null) return;
        MinePieceAbilityProvider.setTechniques(msg.techniques());
        AbilityHotbarOverlay.resolveSavedSlots(player);
        if (Minecraft.getInstance().screen instanceof AbilityHotbarScreen screen) {
            screen.onAbilitiesChanged();
        }
    }

    public static void handleTechniqueKey(PacketTechniqueKey msg) {
        Player player = player();
        if (player != null && Mods.isLoaded(Mods.MINE_PIECE)) {
            MinePieceAbilities.applyKeyOnClient(player, msg.pressed());
        }
    }

    public static void handleResetMmnmSelection() {
        Player player = player();
        if (player != null) MineMineNoMiBridge.clearClientSelection(player);
    }

    public static void handleKillReward(PacketKillRewardNotification msg) {
        Player player = player();
        if (player == null) return;

        if (CrazyConfig.showExpAnnouncement) {
            // "+N EXP" in aqua, followed by the gray "(current / needed)" progress
            player.sendSystemMessage(Component.translatable("message.crazypiece.kill_reward.exp", msg.gainedExp())
                    .withStyle(ChatFormatting.AQUA)
                    .append(Component.literal(" (" + msg.currentExp() + " / " + msg.expNeeded() + ")")
                            .withStyle(ChatFormatting.GRAY)));
            if (msg.levelsGained() > 0) {
                player.sendSystemMessage(Component.translatable("message.crazypiece.kill_reward.level_up",
                        Component.literal(String.valueOf(msg.newLevel())).withStyle(ChatFormatting.WHITE)));
            }
        }
    }
}
