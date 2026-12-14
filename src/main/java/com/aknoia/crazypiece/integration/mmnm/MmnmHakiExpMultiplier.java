package com.aknoia.crazypiece.integration.mmnm;

import com.aknoia.crazypiece.stats.ProgressionMultipliers;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.api.enums.StatChangeSource;
import xyz.pixelatedw.mineminenomi.api.events.stats.HakiExpEvent;

/**
 * Applies the world's haki multiplier to the haki exp players gain in Mine Mine no Mi. Losses, its
 * {@code /hakiexp} command and the exp given back after death are left as they are.
 * <p>
 * Imports MMNM classes: registered on the Forge bus by {@code CrazyPiece} only when MMNM is
 * installed.
 */
public final class MmnmHakiExpMultiplier {
    private MmnmHakiExpMultiplier() {}

    @SubscribeEvent
    public static void onHakiExpGain(HakiExpEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getHakiExp() <= 0.0f) return;
        if (event.getSource() == StatChangeSource.COMMAND || event.getSource() == StatChangeSource.DEATH) return;

        double multiplier = ProgressionMultipliers.get(player.getServer(), ProgressionMultipliers.Type.HAKI);
        event.setHakiExp((float) (event.getHakiExp() * multiplier));
    }
}
