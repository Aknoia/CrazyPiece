package com.aknoia.crazypiece.integration.voidcentury;

import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import com.aknoia.crazypiece.CrazyPiece;
import com.aknoia.crazypiece.integration.Mods;
import com.aknoia.crazypiece.integration.mmnm.MineMineNoMiBridge;
import com.aknoia.crazypiece.network.ModNetwork;
import com.aknoia.crazypiece.network.packets.PacketSyncStats;
import com.aknoia.crazypiece.stats.PlayerStats;
import com.aknoia.crazypiece.stats.PlayerStatsProvider;
import com.mojang.logging.LogUtils;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Void Century's race: the string {@code voidcentury_race} in the player's persisted data. It is
 * read from there, and changed through Void Century's own command, which also applies the size,
 * the passives and the technique page. The client gets it with {@link PacketSyncStats}.
 */
@Mod.EventBusSubscriber(modid = CrazyPiece.MODID)
public final class VoidCenturyRaceSync {
    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String RACE = "voidcentury_race";
    private static final int COMMAND_PERMISSION = 2;
    private static final int CHECK_INTERVAL_TICKS = 20;

    private VoidCenturyRaceSync() {}

    /** Server side: the id of the player's Void Century race, or {@code ""} if not chosen yet. */
    private static String getRaceId(Player player) {
        return player.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG).getString(RACE);
    }

    /**
     * Server side: the player's Void Century race, if it is one of {@link VoidCenturyRace} and Mine
     * Mine no Mi says human; else null.
     */
    @Nullable
    public static VoidCenturyRace getChosenRace(Player player) {
        if (!Mods.isLoaded(Mods.VOID_CENTURY) || !MineMineNoMiBridge.isHuman(player)) return null;
        return VoidCenturyRace.fromId(getRaceId(player));
    }

    /**
     * Server side: applies the race picked in our selection, only while the Mine Mine no Mi race is
     * still to be chosen. {@link VoidCenturyRace#HUMAN_ID} stands for every Mine Mine no Mi race: it
     * only takes away one of the races of {@link VoidCenturyRace}, any other one is left alone.
     */
    public static void choose(ServerPlayer player, String raceId) {
        if (!Mods.isLoaded(Mods.VOID_CENTURY) || !MineMineNoMiBridge.isLoaded()
                || !MineMineNoMiBridge.isRaceMissing(player)) return;
        boolean human = VoidCenturyRace.HUMAN_ID.equals(raceId);
        if (human ? VoidCenturyRace.fromId(getRaceId(player)) == null : VoidCenturyRace.fromId(raceId) == null) return;

        MinecraftServer server = player.getServer();
        if (server == null) return;
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput().withPermission(COMMAND_PERMISSION),
                "voidcentury race " + player.getGameProfile().getName() + " " + raceId);
        if (!raceId.equals(getRaceId(player))) {
            LOGGER.warn("Void Century did not set the race {} for {}", raceId, player.getGameProfile().getName());
        }
        sync(player);
    }

    /**
     * Client side: the Void Century race to show as the player's race, or null if it is the Mine
     * Mine no Mi one. Void Century's race counts only when Mine Mine no Mi says human.
     */
    @Nullable
    public static VoidCenturyRace getShownRace(Player player) {
        if (!Mods.isLoaded(Mods.VOID_CENTURY) || !MineMineNoMiBridge.isHuman(player)) return null;
        // LazyOptional.map throws if the mapper returns null: look the id up outside of it
        return VoidCenturyRace.fromId(PlayerStatsProvider.get(player).map(PlayerStats::getVoidCenturyRace).orElse(""));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) return;
        if (player.tickCount % CHECK_INTERVAL_TICKS != 0 || !Mods.isLoaded(Mods.VOID_CENTURY)) return;
        sync(player);
    }

    /** Sends the race to the client if it changed (our selection, Void Century's menu or command). */
    private static void sync(ServerPlayer player) {
        PlayerStatsProvider.get(player).ifPresent(stats -> {
            String race = getRaceId(player);
            if (race.length() > PlayerStats.MAX_RACE_ID_LENGTH || race.equals(stats.getVoidCenturyRace())) return;
            stats.setVoidCenturyRace(race);
            ModNetwork.sendToPlayer(new PacketSyncStats(stats), player);
        });
    }
}
