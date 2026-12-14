package com.aknoia.crazypiece.integration.minepiece;

import net.mcreator.minepiece.init.MinepieceModGameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * Game rules of MinePiece set by CrazyPiece. MinePiece's automatic raid is turned off at every
 * server start, in new and existing worlds: raids start only by hand, with the Raid Flag (which does
 * not read this rule). An operator can turn it back on with {@code /gamerule} until the next start.
 * Registered by {@code CrazyPiece} only if MinePiece is installed.
 */
public final class MinePieceWorldDefaults {
    private MinePieceWorldDefaults() {}

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        GameRules.BooleanValue autoRaid = server.getGameRules().getRule(MinepieceModGameRules.MINEPIECE_AUTO_RAID_START);
        if (autoRaid.get()) autoRaid.set(false, server);
    }
}
