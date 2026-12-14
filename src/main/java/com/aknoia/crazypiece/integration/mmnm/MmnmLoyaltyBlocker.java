package com.aknoia.crazypiece.integration.mmnm;

import net.minecraftforge.eventbus.api.SubscribeEvent;
import xyz.pixelatedw.mineminenomi.api.events.stats.LoyaltyEvent;

/**
 * CrazyPiece owns the loyalty ({@code faction/FactionLoyalty}): every loyalty change Mine Mine no
 * Mi computes by itself (kills, daily gain, death, stealing, slaves, its {@code /loyalty} command,
 * betrayal) is cancelled. The CrazyPiece value is written into MMNM with
 * {@link MineMineNoMiBridge#enforceLoyalty}, which fires no event.
 * <p>
 * Imports MMNM classes: registered on the Forge bus by {@code CrazyPiece} only when MMNM is
 * installed.
 */
public final class MmnmLoyaltyBlocker {
    private MmnmLoyaltyBlocker() {}

    @SubscribeEvent
    public static void onLoyaltyChange(LoyaltyEvent.Pre event) {
        event.setCanceled(true);
    }
}
